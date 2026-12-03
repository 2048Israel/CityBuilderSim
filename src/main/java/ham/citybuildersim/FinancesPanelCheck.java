package ham.citybuildersim;

import ham.citybuildersim.ui.FinancesBench;
import ham.citybuildersim.ui.FinancesBench.Head;
import ham.citybuildersim.ui.FinancesBench.Line;
import ham.citybuildersim.ui.FinancesBench.Table;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.Money;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Finances holds in the panel and on the wide sheet: every page opens in both and fits, every figure at a page's head is
 * the model's and the row's it stands over, every table adds up to its totals row, and what the fund made is what its
 * chart shows.
 *
 * WHY (UX11, 2026-12-01). Study UX1's audit of Finances (docs/studies/ux1/audit-3-sectors-government-finances.md): pages drawn for
 * 1,480 px, the six doors at the hub's foot, twelve chips for 173 bonds, settings drawn as tabs, "+5.9% over 10Y" beside a
 * line that fell, a debt service whose headline was one measure in one city and another in the next, and two rates called
 * THE RATE. A headline that contradicts its table throws nothing; it has to be read off the page and held to its row.
 *
 * WHAT THIS HAS TO PROVE, on a town of today in the real window (ui.FinancesBench), its paper on the book, two businesses'
 * bonds out, the fund with shares, bonds and cash:
 *
 *   1. EVERY PAGE OPENS IN THE PANEL and laid wide: the path names it, the figures given to its head are all drawn, and
 *      nothing is past the sheet's side, cut to an ellipsis, over other words or under the least type. At 1920 x 1080 and
 *      at the laptop's 1536 x 864; and a month lands on each.
 *
 *   2. EACH HEADLINE IS ITS GETTER, and the words it is drawn in are the getter's own: page by page, figure by figure. Its note
 *      is written, whole where there is room, and what it means is said on hovering, in both forms (section 1's walk).
 *
 *   3. EACH TABLE ADDS UP: the rows of a column that has a total sum to it, and the total is the model's: the book, every
 *      issue (by business, by due date, a business opened), the fund's holdings, what it did.
 *
 *   4. A HEADLINE EQUALS ITS ROW: the book's five its totals row, a line's five its row, the bond market's its totals row, a
 *      bond's its row, the fund's worth, cash and made its table's, a security's its holding.
 *
 *   5. WHAT THE FUND MADE IS WHAT ITS CHART SHOWS: over each range the worth at its start, what was put in, what was taken
 *      out and what was made come to the worth at its end, the made is the return's own, and the page writes all five; the
 *      chart opens on the worth alone. A fund emptied before the chart's window is not told that nothing was ever paid in.
 *
 *   6. DEBT SERVICE IS ONE MEASURE IN EVERY CITY: the same label first with paper and with none, on the take and with none.
 *
 *   7. TWO RATES ARE TWO NAMES: what the city borrows at is YOUR RATE and what the central bank sets is POLICY RATE, on every
 *      page with either; no page of Finances has a figure called THE RATE; no page of the fund says "the dial".
 *
 *   8. SETTINGS ARE SETTINGS, the doors are first: the pages' choices are options of a setting; Pay in and Draw out stand
 *      in the first screenful of Rules and cash in both forms; the hub's four doors (seven until UX22) stand over its ladder in the panel,
 *      and each opens its page.
 *
 *   9. FOUND, NOT SCROLLED FOR: words typed on the issues, on the bond's book and on the holdings keep the rows that have
 *      them and no others; a year is the year a bond falls due, on both of the bonds' tables; a bond's row opens its book; a word
 *      nothing has says so.
 *
 *  10. A LINE AND A COLUMN NOT WRITTEN FOR: a table takes a row with more figures than it has columns, one with fewer, a
 *      name longer than its column and a group of columns of its own, and fits.
 *
 *  11. A DOOR'S PAGE HAS WHAT THE DOOR NAMED, in the panel: a column of the ladder opens the book on its year's lines, every
 *      one of them, "later" on every line from its first year, and a year with none on the next; the hub's OWED and COUPON
 *      open the book and the debt service, as the wide strip's do.
 *
 *  12. BY THE KEYBOARD: every option of the hub's standing orders, opened from their chips (UX22), is one Tab stops at and
 *      Enter picks, in both forms; a table's row opens on Enter; Enter in a box opens the first row it has found.
 *
 *  13. THE HUB IS THE CITY'S BALANCE SHEET (UX22, mockups 9 and 10 of study UX19C): each block of what it owns and owes says
 *      Game.cityBalance()'s figure, by line and by holder; the red block of the gap is there exactly when the net is below
 *      nothing and says it; the service band's two lines stand at CityNeeds' 12% and 25%; the four doors open the pages they
 *      name; each standing order's chip opens its card beside the panel (laid wide, under the chips) and closes it.
 *
 *  14. THE POSITION IS ONE PAGE (UX22, mockup 3 of study UX19C), in the panel and laid wide: it has one page, its cards stand in the
 *      mockup's order under a head of the cash, what is owed, the net and the debt against output; each jump chip, pressed, scrolls
 *      its card into the page's window; each old page name a door opens it by (Debt service, Home & abroad, Your rate) lands on that
 *      card; the market's path for the dial is not on it; the ten-year rate taken apart is docked beside the panel and, laid wide,
 *      stands in the page's own column.
 *
 *  15. THE BOOK IS ONE PAGE, AND A LINE'S TICKET IS DOCKED (UX22, mockup 4 of study UX19C), in the panel and laid wide: the book has one
 *      page; every line of Game.bookDesk() has its card, saying the desk's figure for what closing it at fair would book; a card
 *      pressed opens its line's ticket where the page stands, docked beside the panel (laid wide, in the page's own column); the ticket's
 *      figures, its fair and the holders' asks are the quote's; its "what the cash pays" says Game.bookCashCovers() with the cash
 *      covering all of the close and part of it; Buy back does what Close it now did (Game.buyBack(), the treasury paying the price);
 *      a month keeps the ticket, its close box shuts it, and a door that opened a line's page or Close it now lands on the ticket.
 */
public class FinancesPanelCheck {

    static int fails = 0;
    static PrintStream out = System.out;

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-120s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }

    /** Two sums of money are the same to this share of the larger: the sums' own rounding. */
    static final double SAME = 1e-9;

    static boolean same(double a, double b) { return Double.isNaN(a) && Double.isNaN(b) || Math.abs(a - b) <= SAME * Math.max(1, Math.max(Math.abs(a), Math.abs(b))); }

    static void close(String label, double a, double b) { check(label, same(a, b), a + " against " + b); }

    /** The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. */
    static final double[][] WINDOWS = {{1920, 1080}, {1536, 864}};

    /** The month the town is played to before its fixtures. */
    static final int PLAYED = 72;

    /** How many months it plays with them, so the fund has months of its own. */
    static final int AFTER = 15;

    public static void main(String[] args) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("FinancesPanelCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try {
            run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "FinancesPanelCheck: all OK" : "FinancesPanelCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    static Game g;
    static FinancesBench b;

    static void run() throws Exception {
        fresh();
        out.printf("a town of today at month %d, %d people: %d lines on the book, %d bonds of %d businesses, %d holdings%n", g.getMonth(), (long) g.getCohorts().total(),
                g.bookDesk().lines().size(), g.getBondMarket().getBonds().size(), g.getBondMarket().byIssuer().size(), FundView.positions(g).size());
        fixture();
        walk();
        getters();
        tables();
        rows();
        made();
        service();
        rates();
        settings();
        found();
        strange();
        doors();
        keyboard();
        onePage();
        book();
        sheet();
        oneFund();
    }

    /* =====================================================================
       THE CITY
       ===================================================================== */

    /** A town of today played PLAYED months, its paper, its businesses' bonds and its fund put there, and AFTER months played with them. */
    static void fresh() throws Exception {
        if (b != null) b.frame.shut();
        GameFiles files = GameFiles.scratch("financespanelcheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        quietly(() -> {
            g = FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            LongPlaytest.probePlay(g, PLAYED);
            FollowBench.fx(() -> { paper(); return null; });
            FollowBench.fx(() -> { bonds(); return null; });
            FollowBench.fx(() -> { fund(); return null; });
            LongPlaytest.probePlay(g, PLAYED + AFTER);
            // The rule buys with every idle dollar it finds a seller for, so a fund left alone may hold no cash: a little more is paid in.
            FollowBench.fx(() -> { g.fundPayIn(Math.max(0, g.getCash()) * .02); return null; });
            b = new FinancesBench(g);
            return null;
        });
    }

    static void quietly(java.util.concurrent.Callable<Void> what) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            what.call();
        } finally {
            System.setOut(real);
        }
    }

    /** The city's paper: a line falling due inside the year, two far off, and one owed abroad. */
    static void paper() {
        int m = g.getMonth();
        double lot = Math.max(g.minimumIssueSize(), 1);
        g.getDebtManager().getDebt().add(new LongTermBond(lot * 3, 1200, m, .04));
        g.getDebtManager().getDebt().add(new LongTermBond(lot * 5, 360, m, .055));
        g.getDebtManager().getDebt().add(new LongTermBond(lot * 2, 30, m, .03));
        // UX22: one owed abroad, since the position's Who holds it draws the dollar debt and what is behind it only for paper abroad.
        LongTermBond abroad = new LongTermBond(lot * 2, 240, m, .045);
        abroad.foreign = true;
        g.getDebtManager().getDebt().add(abroad);
    }

    /** Two businesses' bonds: one with one, one with three, held by the world. */
    static void bonds() {
        BondMarket market = g.getBondMarket();
        BondMarket.State s = market.toState();
        if (s.bonds == null) s.bonds = new ArrayList<>();
        int id = Math.max(1, s.nextId), m = g.getMonth();
        double[] faces = {400_000, 250_000, 90_000, 30_000};
        String[] issuers = {Sectors.RETAIL, Sectors.CONSTRUCTION, Sectors.CONSTRUCTION, Sectors.CONSTRUCTION};
        int[] due = {96, 120, 60, 110};
        for (int i = 0; i < faces.length; i++) {
            CorporateBond c = new CorporateBond(id++, issuers[i], faces[i], .05 + .01 * i, m - 6, m + due[i]);
            c.world = faces[i];
            s.bonds.add(c);
        }
        s.nextId = id;
        market.restore(s);
    }

    /** The fund: money in, a part of two bonds bought by hand off the world, shares asked for at the market. */
    static void fund() {
        g.fundPayIn(Math.max(0, g.getCash()) * .25);
        double purse = g.getFund().getCash();
        BondMarket market = g.getBondMarket();
        for (CorporateBond c : market.getBonds()) {
            double part = Math.min(c.world() * .2, purse * .05);
            if (part <= 0) continue;
            market.tradeForCheck(c, BondMarket.WORLD, OrderBook.Side.SELL, 1, part);
            market.tradeForCheck(c, BondMarket.FUND_HAND, OrderBook.Side.BUY, 1, part);
        }
        for (int i = 0; i < 4; i++) g.fundBuyShares(i, purse * .05);
    }

    static void fixture() {
        out.println("\n--- the fixture ---");
        check("the city owes paper on three lines or more", g.bookDesk().lines().size() >= 3);
        check("two businesses have bonds out, one of them several", g.getBondMarket().byIssuer().size() >= 2 && g.getBondMarket().byIssuer().stream().anyMatch(i -> i.bonds() > 1));
        List<FundView.Position> held = FundView.positions(g);
        check("the fund holds a bond", held.stream().anyMatch(p -> !p.isShare()));
        check("the fund holds shares", held.stream().anyMatch(FundView.Position::isShare));
        check("the fund has cash", g.getFund().getCash() > 0);
        check("the fund has a year of months", FundView.rangeReturn(g.getHistorySave(), g.getMonth() - 12, g.getMonth()).recorded());
    }

    /* =====================================================================
       1: EVERY PAGE, IN BOTH FORMS
       ===================================================================== */

    static void walk() throws Exception {
        out.println("\n--- 1: every page opens in the panel and laid wide, and fits ---");
        List<String> pages = b.pages();
        out.println("  " + pages.size() + " pages: " + pages);
        check("the walk has the hub and every area's pages, the position's one (UX22: three of its four tabs are cards now)", pages.size() >= FinancesBench.pagesWalked(), pages.size() + " of " + FinancesBench.pagesWalked() + ": " + pages);
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            String at = String.format("%.0f x %.0f", w[0], w[1]);
            for (String page : pages) {
                b.open(page);
                check(page + " is in the panel, at " + at, Math.abs(b.frame.sheetBox()[2] - FrameBench.panelWidth()) < 1.5 && !b.frame.dimmed(), java.util.Arrays.toString(b.frame.sheetBox()));
                fits(page + " in the panel, " + at);
                b.wide();
                check(page + " laid wide is wider than the panel, at " + at, b.frame.sheetBox()[2] > FrameBench.panelWidth() + 200);
                fits(page + " wide, " + at);
            }
        }
        for (String page : pages) {
            b.open(page);
            told(page + " in the panel");
            b.wide();
            told(page + " wide");
        }
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        for (String page : pages) {
            b.open(page);
            String was = b.at();
            quietly(() -> { b.frame.month(); return null; });
            check("a month lands on " + page + " and it is the page still", was.equals(b.at()), was + " / " + b.at());
            fits(page + " in the panel, a month on");
        }
        b.again();
    }

    static void told(String what) throws Exception {
        List<String> untold = b.untold();
        check("its figures' notes are written and their meanings said: " + what, untold.isEmpty(), untold.toString());
    }

    static void fits(String what) throws Exception {
        List<String> faults = b.faults();
        check("fits: " + what, faults.isEmpty(), faults.size() + ": " + String.join("; ", faults.subList(0, Math.min(3, faults.size()))));
        int given = b.headsGiven(), drawn = b.heads().size();
        check("every figure of its head is drawn: " + what, given >= 1 && drawn == given, drawn + " of " + given);
    }

    /* =====================================================================
       2: EACH HEADLINE IS ITS GETTER
       ===================================================================== */

    /** A headline is its getter's figure, and the words it is drawn in are that figure's. */
    static void is(String page, String id, double model, String words) throws Exception {
        Head h = b.head(id);
        check(page + ": " + id + " is the model's", h != null && same(h.raw(), model), h == null ? "not drawn" : h.raw() + " against " + model);
        if (h != null && words != null) check(page + ": " + id + " is written as the model's figure is", h.shown().equals(words), h.shown() + " against " + words);
    }

    static void money(String page, String id, double model) throws Exception { is(page, id, model, Money.money(model)); }

    /** A figure of a card of the position's one page (UX22) is written as the model's: the page says it. */
    static void card(String card, String what, boolean said) { check(card + ": " + what + " is written as the model's figure is", said); }

    /** ...a figure on a row of a card: the row's own words, and the figure at its right. */
    static void row(String card, String label, String model) throws Exception {
        String shown = b.rowValue(label);
        check(card + ": " + label + " is the model's figure", model.equals(shown), shown + " against " + model);
    }

    /** ...a figure under its name on a card. */
    static void under(String card, String name, String model) throws Exception {
        String shown = b.under(name);
        check(card + ": " + name + " is the model's figure", model.equals(shown), shown + " against " + model);
    }

    static void rate(String page, String id, double model) throws Exception { is(page, id, model, Money.pct2(model)); }

    static void getters() throws Exception {
        for (boolean wide : new boolean[] {false, true}) {
            out.println("\n--- 2: each headline is its getter" + (wide ? ", laid wide" : ", in the panel") + " ---");
            DebtManager ledger = g.getDebtManager();
            NationalAccounts na = g.getEconomyManager().getNationalAccounts();
            double revenue = na.getTotalRevenue(), annual = na.getAnnualGdp();
            on("finances", wide);
            money("the hub", "treasury", g.getCash());
            money("the hub", "owed", ledger.getAllPrincipal());
            rate("the hub", "yourRate", g.getInterestRate());
            money("the hub", "coupon", ledger.getMonthlyCoupon());
            on("finances-the-position-overview", wide);
            // UX22: the position is one page. Its head says the cash, what is owed (at face; the carried is its note), the net and the debt against
            // output; the figures of the three tabs that are cards now (debt service, home and abroad, your rate) are written on their cards.
            money("the position", "treasury", g.getCash());
            money("the position", "owed", ledger.getAllPrincipal());
            check("the position: what the books carry the paper at is written under what is owed", b.says("at face · carried " + Money.money(ledger.getCarryingValue())));
            is("the position", "net", g.getNetPositionAtCarrying(), Money.signed(g.getNetPositionAtCarrying(), false));
            is("the position", "ofGdp", ledger.getAllPrincipal() / annual, null);
            check("the position: the debt against output is under a year of it", b.says("of " + Money.money(annual) + " a year"));
            card("debt service", "the next twelve months' share of the take", b.says(FinancesBench.percent(ledger.dueWithin(12) / (revenue * 12))));
            card("debt service", "what falls due in them against a month's take", b.says("of the next twelve months' take: " + Money.money(ledger.dueWithin(12))
                    + " falls due, against " + Money.money(revenue) + " a month coming in"));
            row("debt service", "A month's coupon, in cash", Money.money(ledger.getMonthlyCoupon()));
            row("debt service", "Interest on the city's paper", Money.money(na.getInterestExpense()));
            double owedAll = ledger.getDomesticPrincipal() + ledger.getForeignPrincipal();
            card("who holds it", "all that is owed", b.says(Money.money(owedAll) + " owed"));
            card("who holds it", "what is owed abroad", b.says("abroad " + Money.money(ledger.getForeignPrincipal()) + " · "));
            row("who holds it", "Reserves held", Money.money(g.getForeignAccounts().getReserves()));
            card("your rate", "what the city borrows at", b.says(Money.pct2(g.getInterestRate())));
            card("your rate", "the dial it is built on", b.says(Money.pct2(ledger.floorRate())));
            card("your rate", "what its debt adds", b.says(String.format("%.2f pts", ledger.creditSpread() * 100)));
            under("your rate", "10-YEAR", Money.pct2(ledger.curveRate(120)));
            under("your rate", "REAL 10-YEAR", Money.pct2(ledger.fairRealCoupon(120, 0)));
            under("your rate", "INFLATION PRICED", Money.pct2(ledger.breakevenInflation(120, 0)));
            on("finances-money", wide);
            money("money", "m2", g.getM2());
            money("money", "m0", g.getCentralBank().m0());
            money("money", "assets", g.getCentralBank().totalAssets());
            money("money", "equity", g.getCentralBank().equity());
            on("finances-the-book", wide);
            BookDesk desk = g.bookDesk();
            money("the book", "face", desk.face());
            money("the book", "carried", desk.carried());
            money("the book", "worth", desk.worth());
            money("the book", "coupon", desk.coupon());
            money("the book", "point", desk.valueOfAPoint());
            on("finances-the-bond-market-every-issue", wide);
            BondMarket market = g.getBondMarket();
            money("the bond market", "bonds.face", market.totalFace());
            rate("the bond market", "bonds.coupon", market.averageCoupon());
            is("the bond market", "bonds.issuers", market.byIssuer().size(), String.valueOf(market.byIssuer().size()));
            is("the bond market", "bonds.share", market.totalFace() / g.getEconomyManager().getBusinessDebtManager().getEverythingOwed(), null);
            on("finances-the-bond-market-a-bond", wide);
            CorporateBond open = largest();
            money("a bond's book", "bond.face", open.face());
            rate("a bond's book", "bond.coupon", open.coupon());
            is("a bond's book", "bond.worth", market.modelPrice(open, g.getMonth()), null);
            rate("a bond's book", "bond.yield", market.modelYield(open, g.getMonth()));
            for (String page : fundPages()) {
                on(page, wide);
                money(page, "fund.worth", g.fundValue());
                money(page, "fund.cash", g.getFund().getCash());
            }
        }
    }

    static CorporateBond largest() {
        CorporateBond most = null;
        for (CorporateBond c : g.getBondMarket().getBonds()) if (most == null || c.face() > most.face()) most = c;
        return most;
    }

    /** A page of the walk by the start of its name, opened in the form asked. */
    static void on(String start, boolean wide) throws Exception {
        String name = null;
        for (String p : b.pages()) if (name == null && (p.equals(start) || p.startsWith(start))) name = p;
        for (String p : b.pages()) if (p.equals(start)) name = p;
        if (name == null) throw new IllegalArgumentException("no page starts with " + start + " among " + b.pages());
        b.open(name);
        if (wide) b.wide();
    }

    static List<String> fundPages() {
        List<String> names = new ArrayList<>();
        for (String p : b.pages()) if (p.startsWith("finances-the-city-s-fund")) names.add(p);
        return names;
    }

    /* =====================================================================
       3: EACH TABLE ADDS UP
       ===================================================================== */

    /** The widest table on the page on show. */
    static Table table() throws Exception {
        Table most = null;
        for (Table t : b.tables()) if (most == null || t.columns().size() > most.columns().size()) most = t;
        return most;
    }

    /** The table on show that has this column: the fund's one page has the holdings' and the record's, and the widest is neither's alone. */
    static Table tableWith(String column) throws Exception {
        for (Table t : b.tables()) if (t.columns().contains(column)) return t;
        return null;
    }

    static Line row(Table t, String id) {
        if (t != null) for (Line l : t.lines()) if (l.id().equals(id)) return l;
        return null;
    }

    /** A column's rows sum to its totals row, and the totals row is the model's. */
    static void adds(String what, Table t, String column, double model) {
        boolean there = t != null && t.total() != null && t.columns().contains(column);
        check(what + ": " + column + "'s rows sum to its total", there && same(t.sums().get(column), t.total().raw().get(column)),
                there ? t.sums().get(column) + " against " + t.total().raw().get(column) : "no such total");
        check(what + ": " + column + "'s total is the model's", there && same(t.total().raw().get(column), model), there ? t.total().raw().get(column) + " against " + model : "no such total");
    }

    static void tables() throws Exception {
        out.println("\n--- 3: each table adds up to its totals row ---");
        BookDesk desk = g.bookDesk();
        on("finances-the-book", true);
        Table book = table();
        adds("the book", book, "face", desk.face());
        adds("the book", book, "carried", desk.carried());
        adds("the book", book, "worth", desk.worth());
        check("the book has a row for every line", book.rows() == desk.lines().size(), book.rows() + " of " + desk.lines().size());

        BondMarket market = g.getBondMarket();
        on("finances-the-bond-market-every-issue", true);
        issues("every issue, by business", market.byIssuer().size());
        BondMarket.Issuer many = null;
        for (BondMarket.Issuer i : market.byIssuer()) if (i.bonds() > 1) many = i;
        check("a business with several bonds has a row that opens", b.pressRow("bonds:" + many.issuer()));
        Table opened = table();
        double inside = 0;
        int n = 0;
        for (Line l : opened.lines()) if (l.inside()) {
            inside += l.raw().get("face");
            n++;
        }
        check("...its bonds are rows inside it, and come to what it owes", n == many.bonds() && same(inside, many.face()), n + " rows, " + inside + " against " + many.face());
        issues("every issue, a business open", market.byIssuer().size());
        b.pressRow("bonds:" + many.issuer());
        b.press("By due date");
        issues("every issue, by due date", market.getBonds().size());
        int was = 0;
        boolean ordered = true;
        for (Line l : table().lines()) {
            CorporateBond c = market.bond(Integer.parseInt(l.id().substring("bond:".length())));
            ordered &= c.maturityMonth() >= was;
            was = c.maturityMonth();
        }
        check("by due date the rows stand in the order they fall due", ordered);
        b.press("By business");

        on("finances-the-city-s-fund-portfolio", true);
        Table held = tableWith("unrealized");
        adds("the fund's holdings", held, "worth", g.fundValue());
        double cost = 0, unrealized = 0;
        for (FundView.Position p : FundView.positions(g)) {
            cost += Double.isNaN(p.acb()) ? 0 : p.acb();
            unrealized += Double.isNaN(p.unrealized()) ? 0 : p.unrealized();
        }
        adds("the fund's holdings", held, "cost", cost);
        adds("the fund's holdings", held, "unrealized", unrealized);
        check("what it holds and its shares of the fund come to one", same(held.sums().get("share"), 1), String.valueOf(held.sums().get("share")));

        // UX22: the record is on the fund's one page, under the holdings, in the same wide form.
        Table did = tableWith("realized");
        check("what the fund did is a table with lines", did != null && did.rows() > 0);
        if (did != null && did.total() != null) close("what the fund did: its lines' realized come to the total", did.sums().get("realized"), did.total().raw().get("realized"));
    }

    static void issues(String what, int rows) throws Exception {
        BondMarket m = g.getBondMarket();
        Table t = table();
        adds(what, t, "face", m.totalFace());
        adds(what, t, "households", m.faceHeldByHouseholds());
        adds(what, t, "bank", m.faceHeldByBank());
        adds(what, t, "companies", m.faceHeldByCompanies());
        adds(what, t, "world", m.faceHeldByWorld());
        adds(what, t, "city", m.faceHeldByCity());
        check(what + ": a row each", t != null && t.rows() == rows, t == null ? "" : t.rows() + " of " + rows);
    }

    /* =====================================================================
       4: A HEADLINE EQUALS ITS ROW
       ===================================================================== */

    static void rows() throws Exception {
        out.println("\n--- 4: a headline equals the row it stands over ---");
        on("finances-the-book", true);
        Table book = table();
        for (String id : List.of("face", "carried", "worth")) close("the book's " + id + " is its totals row's", b.head(id).raw(), book.total().raw().get(id));
        on("finances-line", true);
        // UX22: a line's page is the book's ticket now: its figures are the line's own (the desk's, BookDesk.Line), and the book's table has the same line in a row.
        Debt open = b.ticketLine();
        check("a line's ticket stands open on the walk's line page", open != null);
        BookDesk.Line model = null;
        for (BookDesk.Line l : g.bookDesk().lines()) if (l.debt() == open) model = l;
        Line its = null;
        for (Line l : book.lines()) if (!l.section() && model != null && same(l.raw().get("face"), model.face()) && same(l.raw().get("worth"), model.worth())) its = l;
        check("a line's face and worth are one of the book's rows", its != null);
        if (its != null) {
            check("the ticket says the line's face, worth and carried as the model has them", b.ticketPart("fig:face").equals(Money.money(model.face()))
                    && b.ticketPart("fig:worth").equals(Money.money(model.worth())) && b.ticketPart("fig:carried").equals(Money.money(model.carried())),
                    b.ticketPart("fig:face") + " / " + b.ticketPart("fig:worth") + " / " + b.ticketPart("fig:carried"));
            close("...its carried is the row's", model.carried(), its.raw().get("carried"));
            close("...and its yield", open instanceof InflationLinkedBond ? model.realYield() : model.yield(), its.raw().get("yield"));
            check("...the ticket says its yield", b.ticketPart("fig:yield").equals(Money.pct2(open instanceof InflationLinkedBond ? model.realYield() : model.yield())), b.ticketPart("fig:yield"));
        }
        on("finances-the-bond-market-every-issue", true);
        close("the bond market's OUTSTANDING is its totals row's", b.head("bonds.face").raw(), table().total().raw().get("face"));
        check("the bond market's ISSUERS is its rows", b.head("bonds.issuers").raw() == table().rows());
        b.press("By due date");
        Line bond = row(table(), "bond:" + largest().id());
        b.press("By business");
        on("finances-the-bond-market-a-bond", true);
        check("the largest bond has a row of the issues", bond != null);
        if (bond != null) {
            close("a bond's OWED is its row's", b.head("bond.face").raw(), bond.raw().get("face"));
            close("a bond's COUPON is its row's", b.head("bond.coupon").raw(), bond.raw().get("coupon"));
            close("a bond's WORTH is its row's", b.head("bond.worth").raw(), bond.raw().get("worth"));
            close("a bond's YIELD is its row's", b.head("bond.yield").raw(), bond.raw().get("yield"));
            close("a bond's LAST TRADED is its row's", b.head("bond.last").raw(), bond.raw().get("last"));
        }
        on("finances-the-city-s-fund-portfolio", true);
        Table held = tableWith("unrealized");
        close("the fund's WORTH is its totals row's", b.head("fund.worth").raw(), held.total().raw().get("worth"));
        close("the fund's CASH is its row's", b.head("fund.cash").raw(), row(held, "cash").raw().get("worth"));
        FundView.Position p = null;
        for (FundView.Position q : FundView.positions(g)) if (q.isShare() && (p == null || q.value() > p.value())) p = q;
        check("a holding's row opens its page", p != null && b.pressRow(p.key()));
        Line h = row(held, p.key());
        close("a security's YOU HOLD is its holding's worth", b.head("sec.worth").raw(), h.raw().get("worth"));
        close("a security's PRICE is its holding's", b.head("sec.price").raw(), h.raw().get("price"));
        close("a security's UNREALIZED is its holding's", b.head("sec.unrealized").raw(), h.raw().get("unrealized"));
    }

    /* =====================================================================
       5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS
       ===================================================================== */

    static void made() throws Exception {
        out.println("\n--- 5: what the fund made is what its chart shows ---");
        HistorySave h = g.getHistorySave();
        double[] worth = h.aligned("fundValue");
        int now = g.getMonth();
        int read = 0;
        for (int back : new int[] {1, 3, 6, 12}) {
            FundView.RangeReturn r = FundView.rangeReturn(h, now - back, now);
            FundView.RangeWalk w = FundView.rangeWalk(h, r);
            if (w == null) continue;
            read++;
            close("over " + back + " months: start, in, out and made come to the end", w.start() + w.putIn() - w.takenOut() + w.made(), w.end());
            close("...and the made is the return's", w.made(), r.gain());
            close("...and the end is the chart's last point", w.end(), worth[h.getMonth().indexOf(r.toMonth())]);
        }
        check("a walk was read over three ranges or more", read >= 3, String.valueOf(read));
        for (boolean wide : new boolean[] {false, true}) {
            on("finances-the-city-s-fund-portfolio", wide);
            FundView.RangeWalk w = b.fundWalk();
            String form = wide ? "wide" : "the panel";
            check("the page has its range's walk, " + form, w != null);
            if (w == null) continue;
            check("...and writes its start, " + form, b.says("Worth in " + CityCalendar.formatShort(w.fromMonth())) && b.says(Money.money(w.start())));
            check("...its end, " + form, b.says("Worth in " + CityCalendar.formatShort(w.toMonth())) && b.says(Money.money(w.end())));
            check("fixture: something was put in, and something paid out, " + form, Money.something(w.putIn()) && Money.something(w.takenOut()), w.toString());
            check("...what was put in, " + form, b.says("Put in since") && b.says(Money.signed(w.putIn(), false)));
            check("...what was paid out, " + form, b.says("Paid out since, to the budget and by hand") && b.says(Money.signed(-w.takenOut(), false)));
            check("...and what was made, " + form, b.says("Made since") && b.says(Money.money(Math.abs(w.made()))));
            check("the chart opens on the worth alone, " + form, b.fundChartLines().equals(List.of("fundValue")), b.fundChartLines().toString());
        }
    }

    /* =====================================================================
       6: DEBT SERVICE, ONE MEASURE
       ===================================================================== */

    static void service() throws Exception {
        out.println("\n--- 6: debt service is one measure in every city ---");
        // UX22: the position is one page, and the debt service its first card: the head that said this measure first is the card's title and its large figure now.
        on("finances-the-position-overview", false);
        String first = FinancesBench.DEBT_SERVICE_TITLE;
        check("the debt service card leads with its one title", b.says(first));
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        double year = g.getDebtManager().dueWithin(12) / (na.getTotalRevenue() * 12);
        check("...and writes coupons and principal due in the next twelve months over twelve months of the take", b.says(FinancesBench.percent(year)), FinancesBench.percent(year));
        check("...against what comes in a month, in the card's own words", b.says("of the next twelve months' take: " + Money.money(g.getDebtManager().dueWithin(12))
                + " falls due, against " + Money.money(na.getTotalRevenue()) + " a month coming in"));
        Game kept = g;
        FinancesBench was = b;
        GameFiles files = GameFiles.scratch("financespanelcheck-young");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        b.frame.shut();
        quietly(() -> {
            g = FollowBench.fx(() -> { Game bare = new Game(files); bare.run(); return bare; });
            b = new FinancesBench(g);
            return null;
        });
        on("finances-the-position-overview", false);
        check("fixture: a city just founded, where nothing has come in", !(g.getEconomyManager().getNationalAccounts().getTotalRevenue() > 0));
        check("it has the same title, and nothing is put against a take that has not come", b.says(first) && b.says("Nothing came in this month"));
        fits("debt service of a city just founded");
        quietly(() -> { for (int i = 0; i < 2; i++) b.frame.month(); return null; });
        on("finances-the-position-overview", false);
        check("...and two months on", b.says(first));
        b.frame.shut();
        quietly(() -> {
            g = FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            b = new FinancesBench(g);
            return null;
        });
        on("finances-the-position-overview", false);
        check("a town with little paper has the same title", b.says(first));
        for (String page : b.pages()) {
            b.open(page);
            fits(page + " of a town with little paper, in the panel");
            b.wide();
            fits(page + " of a town with little paper, wide");
        }
        emptied();
        b.frame.shut();
        b = null;
        fresh();
    }

    /* =====================================================================
       7: TWO RATES, TWO NAMES
       ===================================================================== */

    /** How long after the fund is emptied its chart is read, and over how many months: the window starts after the emptying. */
    static final int AFTER_EMPTIED = 14, SHOWN = 12;

    /** Section 5's last part, on the town of section 6 that never had a fund: one put in and taken out again, before the chart's window. */
    static void emptied() throws Exception {
        out.println("\n--- 5: a fund emptied before its chart's window ---");
        String never = "Nothing has been paid in";
        for (boolean wide : new boolean[] {false, true}) {
            on("finances-the-city-s-fund-portfolio", wide);
            check("fixture: a town whose fund never had anything, and it says so" + (wide ? ", wide" : ", in the panel"), !Money.something(g.getFund().getPutIn()) && b.says(never));
        }
        int at = g.getMonth();
        quietly(() -> {
            FollowBench.fx(() -> {
                g.fundPayIn(Math.max(0, g.getCash()) * .1);
                g.fundDrawOut(g.getFund().getCash());
                return null;
            });
            for (int i = 0; i < AFTER_EMPTIED; i++) b.frame.month();
            return null;
        });
        check("fixture: it was put in and taken out, and holds nothing", Money.something(g.getFund().getPutIn()) && Money.something(g.getFund().getTakenOut()) && !Money.something(g.fundValue()),
                g.getFund().getPutIn() + " in, " + g.getFund().getTakenOut() + " out, " + g.fundValue() + " in it");
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            on("finances-the-city-s-fund-portfolio", wide);
            b.fundRange(SHOWN);
            int from = b.fundFrom();
            check("fixture: the chart's window starts after it" + form, from > at + 1 && g.getMonth() - from <= SHOWN, "month " + from + " on, emptied at " + at);
            check("it is not told that nothing was paid in" + form, !b.says(never));
            check("...and its chart is there, with its older months" + form, b.fundChartLines().contains("fundValue"), b.fundChartLines().toString());
            fits("a fund emptied" + form);
        }
    }

    static void rates() throws Exception {
        out.println("\n--- 7: two rates are two names ---");
        check("the console's rate is the policy rate, by its name", b.consoleSays("POLICY RATE"));
        for (String page : b.pages()) {
            for (boolean wide : new boolean[] {false, true}) {
                b.open(page);
                if (wide) b.wide();
                for (Head h : b.heads()) {
                    if (h.id().equals("yourRate")) check(page + ": what the city borrows at is YOUR RATE", h.label().equals("YOUR RATE") && same(h.raw(), g.getInterestRate()));
                    if (h.id().equals("policyRate")) check(page + ": what the central bank sets is POLICY RATE", h.label().equals("POLICY RATE") && same(h.raw(), g.getDebtManager().getPolicyRate()));
                }
                List<String> words = b.words();
                check(page + (wide ? ", wide" : "") + ": no figure is called THE RATE", !words.contains("THE RATE"));
                if (page.startsWith("finances-the-city-s-fund")) {
                    String dial = null;
                    for (String w : words) if (w.toLowerCase(java.util.Locale.ROOT).matches("(?s).*\\bdial\\b.*")) dial = w;
                    check(page + (wide ? ", wide" : "") + ": the dial is the policy rate's word, not the fund's", dial == null, String.valueOf(dial));
                }
            }
        }
    }

    /* =====================================================================
       8: SETTINGS AND DOORS
       ===================================================================== */

    /** How far down a 1080 window the first screenful of a page runs (px from the sheet's top). */
    static final double FIRST = 900;

    static void settings() throws Exception {
        out.println("\n--- 8: settings are settings, the doors are first ---");
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "wide" : "the panel";
            // UX22: the fund's four pages are one: Pay in and Draw out are in the rules' card, docked beside the panel or in the wide page's own column;
            // what Search looks through is the holdings' box's chips; what Activity shows is the record's chips, which are the wide page's (the panel has the month's waterfall).
            on("finances-the-city-s-fund-portfolio", wide);
            double in = b.downRules("PAY IN"), draw = b.downRules("DRAW OUT");
            check("Pay in and Draw out are in the first screenful, " + form, in > 0 && draw > 0 && in < FIRST && draw < FIRST, in + ", " + draw);
            check("what Search looks through is a setting, " + form, b.settings().containsAll(List.of("All", "Shares", "Bonds", "Held")), b.settings().toString());
            if (wide) check("what Activity shows is a setting, " + form, b.settings().containsAll(List.of("All", "Trades", "Income")), b.settings().toString());
            else check("the panel has the month as a waterfall in the place of Activity's record, " + form, b.fundWaterfall() != null);
        }
        on("finances-the-bond-market-every-issue", true);
        check("how the issues are laid is a setting", b.settings().containsAll(List.of("By business", "By due date")), b.settings().toString());
        on("finances", false);
        List<String> doors = b.doors();
        // UX22 (moved from "seven doors"): the hub's doors are the four things the city can do; the position and the book are one click from the balance sheet.
        check("the hub has four doors: what the city can do", doors.equals(List.of("Borrow at home", "Borrow abroad", "Buy back", "The city's fund")), doors.toString());
        double[] at = b.doorsAndRest("WHEN IT FALLS DUE");
        check("...over the ladder and every card under it", at[0] > 0 && at[1] > at[0], at[0] + " and " + at[1]);
        for (String door : doors) {
            on("finances", false);
            b.door(door);
            check("\"" + door + "\" opens its page", !b.at().startsWith("null"), b.at());
        }
    }

    /* =====================================================================
       9: FOUND
       ===================================================================== */

    static void found() throws Exception {
        out.println("\n--- 9: found, not scrolled for ---");
        BondMarket market = g.getBondMarket();
        on("finances-the-bond-market-every-issue", true);
        String number = "#" + largest().id();
        b.type(number);
        Table t = table();
        check("a bond's number finds its row", row(t, "bond:" + largest().id()) != null);
        int has = 0;
        for (CorporateBond c : market.getBonds()) if ((c.issuer() + " #" + c.id()).contains(number)) has++;
        check("...and only the rows that have it", t.rows() == has, t.rows() + " of " + has);
        check("...with no totals row, whose totals are the whole market's", t.total() == null);
        b.type("no business is called this");
        check("a word no bond has says so", b.says("No bond has"));
        // A year is the year a bond falls due, on both tables; the year all of them were sold finds none but those due in it.
        CorporateBond one = market.getBonds().get(0);
        int sold = CityCalendar.yearOf(one.issueMonth());
        check("fixture: a bond sold in a year it does not fall due in", CityCalendar.yearOf(one.maturityMonth()) != sold);
        for (String page : new String[] {"finances-the-bond-market-every-issue", "finances-the-bond-market-a-bond"}) {
            on(page, true);
            for (int year : new int[] {sold, CityCalendar.yearOf(one.maturityMonth())}) {
                int due = 0;
                for (CorporateBond c : market.getBonds()) if (CityCalendar.yearOf(c.maturityMonth()) == year) due++;
                b.type(String.valueOf(year));
                int got = b.tables().isEmpty() ? 0 : table().rows();
                check("\"" + year + "\" finds the bonds that fall due in it, " + page, got == due, got + " of " + due);
            }
            String coupon = Money.pct2(one.coupon());
            int same = 0;
            for (CorporateBond c : market.getBonds()) if (Money.pct2(c.coupon()).contains(coupon)) same++;
            b.type(coupon);
            int found = b.tables().isEmpty() ? 0 : table().rows();
            check("\"" + coupon + "\" finds the bonds of that coupon, " + page, found == same, found + " of " + same);
            b.type("");
        }
        on("finances-the-bond-market-every-issue", true);
        check("no words is the whole table again", table().rows() == market.byIssuer().size());
        on("finances-the-bond-market-a-bond", true);
        CorporateBond small = null;
        for (CorporateBond c : market.getBonds()) if (small == null || c.face() < small.face()) small = c;
        b.type("#" + small.id());
        check("a bond typed in the picker has a row, and its row opens its book", b.pressRow("bond:" + small.id()));
        check("...the figures over it that bond's", b.head("bond.face") != null && same(b.head("bond.face").raw(), small.face()));
        on("finances-the-bond-market-a-bond", false);
        check("in the panel the picker lists nothing until a word is typed", b.tables().isEmpty());
        b.type("#" + largest().id());
        check("...and the bond asked for then", b.tables().size() == 1 && row(table(), "bond:" + largest().id()) != null);
        check("...whose row opens its book there too", b.pressRow("bond:" + largest().id()) && same(b.head("bond.face").raw(), largest().face()));
        fits("a bond's book in the panel, one picked");
        on("finances-the-city-s-fund-portfolio", true);
        FundView.Position p = FundView.positions(g).get(0);
        b.typeInHoldings(p.name());
        Table held = tableWith("unrealized");
        check("a holding's name finds its row", row(held, p.key()) != null || held.lines().stream().anyMatch(l -> l.name().contains(p.name())), p.name());
        check("...and the table is shorter for it", held.rows() < FundView.positions(g).size() + 1);
        b.typeInHoldings("");
    }

    /* =====================================================================
       10: A LINE AND A COLUMN NOT WRITTEN FOR
       ===================================================================== */

    static void strange() throws Exception {
        out.println("\n--- 10: a line and a column not written for ---");
        Table t = b.strange();
        check("a table takes a group and a column not written for", t.columns().contains("strange") && t.groups().contains("A GROUP NOT WRITTEN FOR"));
        check("...a row with fewer figures than columns, and one with more", t.rows() == 3);
        close("...and its column still adds up to its rows", t.sums().get("figure"), 6);
        List<String> faults = b.faults();
        check("...and it fits", faults.isEmpty(), faults.toString());
    }

    /* =====================================================================
       11: A DOOR'S PAGE HAS WHAT THE DOOR NAMED
       ===================================================================== */

    /** The terms in months of the lines section 11 adds, a year apart: more than the six nearest, inside the ladder's twelve years. */
    static final int[] YEARLY = {42, 54, 66, 78, 90, 102, 114};

    static void doors() throws Exception {
        out.println("\n--- 11: a door's page has what the door named, in the panel ---");
        FollowBench.fx(() -> {
            for (int term : YEARLY) g.getDebtManager().getDebt().add(new LongTermBond(Math.max(g.minimumIssueSize(), 1), term, g.getMonth(), .05));
            return null;
        });
        DebtManager.Ladder ladder = g.getDebtManager().ladder(g.getMonth());
        List<BookDesk.Line> lines = g.bookDesk().lines();
        int withLines = 0, without = 0, beyond = 0;
        for (int i = 0; i <= ladder.years().size(); i++) {
            boolean later = i == ladder.years().size();
            if (later && ladder.later() == null) continue;
            int year = later ? ladder.later().fromYear() : ladder.years().get(i).fromYear();
            List<Debt> due = new ArrayList<>();
            int first = -1;
            for (int k = 0; k < lines.size(); k++) {
                int falls = CityCalendar.yearOf(lines.get(k).debt().getMaturityMonth());
                if (!(later ? falls >= year : falls == year)) continue;
                due.add(lines.get(k).debt());
                if (first < 0) first = k;
            }
            on("finances", false);
            b.column(i);
            String what = later ? "later, from " + year : String.valueOf(year);
            check("the column of " + what + " opens the book", b.at().startsWith("The book"), b.at());
            List<String> listed = b.listed();
            if (due.isEmpty()) {
                without++;
                check("...which says no line falls due in it", b.says("No line falls due in " + year));
            } else {
                withLines++;
                if (first >= 6) beyond++;
                List<String> missing = new ArrayList<>();
                for (Debt d : due) if (!listed.contains(FinancesBench.lineName(d))) missing.add(FinancesBench.lineName(d));
                check("...which names every line that falls due in it (" + due.size() + ")", missing.isEmpty(), missing.toString());
                check("...and none that does not", lines.stream().map(BookDesk.Line::debt).filter(d -> !due.contains(d)).map(FinancesBench::lineName)
                        .filter(n -> due.stream().map(FinancesBench::lineName).noneMatch(n::equals)).noneMatch(listed::contains), listed.toString());
            }
            fits("the book opened on " + what + ", in the panel");
        }
        check("fixture: a year with lines and a year with none", withLines > 0 && without > 0, withLines + " with, " + without + " without");
        check("fixture: a year whose lines are past the six nearest", beyond > 0, lines.size() + " lines");
        on("finances", false);
        check("the hub's OWED opens the book", b.pressFigure("OWED") && b.at().startsWith("The book"), b.at());
        on("finances", false);
        check("the hub's COUPON opens the position at its debt service card", b.pressFigure("COUPON") && b.at().equals(ON_POSITION) && inView(DEBT_SERVICE_CARD), b.at());
        on("finances-the-book-every-piece", false);
        check("the book opened by its own door lists every line again (UX22: it said THE NEAREST TO FALL DUE, six lines)", b.says("EVERY LINE"));

        // Laid wide, the table is at the year the panel listed (REV-UX11, second pass, a).
        FollowBench.fx(() -> {
            for (int k = 0; k < AROUND; k++) {
                g.getDebtManager().getDebt().add(new LongTermBond(Math.max(g.minimumIssueSize(), 1), YEARLY[0] - 1 - k % 24, g.getMonth(), .04));
                g.getDebtManager().getDebt().add(new LongTermBond(Math.max(g.minimumIssueSize(), 1), YEARLY[YEARLY.length - 1] + 24 + k, g.getMonth(), .04));
            }
            return null;
        });
        ladder = g.getDebtManager().ladder(g.getMonth());
        int end = YEARLY[YEARLY.length - 1], last = CityCalendar.yearOf(g.getMonth() + end), place = -1;
        for (int i = 0; i < ladder.years().size(); i++) if (ladder.years().get(i).fromYear() == last) place = i;
        Debt named = null;
        for (BookDesk.Line l : g.bookDesk().lines()) if (named == null && CityCalendar.yearOf(l.debt().getMaturityMonth()) == last) named = l.debt();
        String row = FinancesBench.lineName(named);
        on("finances-the-book-every-piece", true);
        FinancesBench.InView top = b.inView(row);
        check("fixture: the wide table opened by its own door has the first line of " + last + " under its window", top != null && !top.in() && top.scrolled() == 0, String.valueOf(top));
        b.scrollPage(1);
        FinancesBench.InView foot = b.inView(row);
        check("...and over it at the foot of its page", foot != null && !foot.in() && foot.under() < 0, String.valueOf(foot));
        on("finances", false);
        b.column(place);
        check("the column of " + last + " has the panel's book on it", b.says("FALLING DUE IN " + last));
        b.wide();
        FinancesBench.InView now = b.inView(row);
        check("...and Wide has the table scrolled to its first line", now != null && now.in() && now.scrolled() > 0, String.valueOf(now));

        // A year that is over is let go of (b).
        int year = CityCalendar.yearOf(g.getMonth());
        on("finances", false);
        b.column(0);
        check("fixture: the first column is the year being played", ladder.years().get(0).fromYear() == year, ladder.years().get(0).fromYear() + " / " + year);
        check("the column of " + year + " has the panel's book on it", b.says("FALLING DUE IN " + year) || b.says("THE NEXT AFTER " + year));
        int months = 0;
        while (CityCalendar.yearOf(g.getMonth()) == year && months < 12) {
            quietly(() -> { b.frame.month(); return null; });
            months++;
            if (CityCalendar.yearOf(g.getMonth()) == year)
                check("...and in its own months still", b.says("FALLING DUE IN " + year) || b.says("THE NEXT AFTER " + year));
        }
        check("...and once " + year + " is over it lists every line again (" + months + " months on)",
                b.says("EVERY LINE") && !b.says("No line falls due in") && !b.says("IN " + year), b.at());
    }

    /** The lines section 11 puts before the year it has the wide table scroll to, and after it: each more than the window holds. */
    static final int AROUND = 30;

    /* =====================================================================
       12: BY THE KEYBOARD
       ===================================================================== */

    static void keyboard() throws Exception {
        out.println("\n--- 12: by the keyboard ---");
        Rollover.Mode rolls = g.getRolloverMode();
        TreasuryFund.RescueMode saves = g.getRescueMode();
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            java.util.Set<Rollover.Mode> modes = java.util.EnumSet.noneOf(Rollover.Mode.class);
            java.util.Set<TreasuryFund.RescueMode> rescues = java.util.EnumSet.noneOf(TreasuryFund.RescueMode.class);
            // UX22: the two settings stand behind chips now, each opened from its own and closed after (the dock beside the panel, or under the chips laid wide).
            for (String order : new String[] {"rollover", "cap", "rescue"}) {
                on("finances", wide);
                b.pressStanding(order);
                for (String option : b.rowOptions()) {
                    check("Tab stops at \"" + option + "\" of the " + order + " order" + form, b.enter(option));
                    modes.add(g.getRolloverMode());
                    rescues.add(g.getRescueMode());
                }
            }
            check("Enter picks every mode of the rollover" + form, modes.size() == Rollover.Mode.values().length, modes.toString());
            check("...and every way a failed bank is met" + form, rescues.size() == TreasuryFund.RescueMode.values().length, rescues.toString());
        }
        FollowBench.fx(() -> {
            g.setRolloverMode(rolls);
            g.setRescueMode(saves);
            return null;
        });
        CorporateBond small = null;
        for (CorporateBond c : g.getBondMarket().getBonds()) if (small == null || c.face() < small.face()) small = c;
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            on("finances-the-bond-market-a-bond", wide);
            b.type("#" + small.id());
            b.enterBox();
            check("Enter in the picker's box opens the first bond found" + form, b.head("bond.face") != null && same(b.head("bond.face").raw(), small.face()));
            b.type("#" + largest().id());
            check("a found bond's row opens its book on Enter" + form, b.enterRow("bond:" + largest().id()) && same(b.head("bond.face").raw(), largest().face()));
        }
        on("finances-the-city-s-fund-portfolio", true);
        FundView.Position p = FundView.positions(g).get(0);
        b.typeInHoldings(p.name());
        b.enterHoldingsBox();
        check("Enter in the holdings' box opens the first holding found", b.head("sec.price") != null, b.at());
    }

    /* =====================================================================
       13: THE HUB IS THE CITY'S BALANCE SHEET (UX22)
       ===================================================================== */

    static FinancesBench.Block block(List<FinancesBench.Block> blocks, String key) {
        for (FinancesBench.Block k : blocks) if (k.key().equals(key)) return k;
        return null;
    }

    /** A block of the window says this figure, written as the screen writes it. */
    static void says(String form, List<FinancesBench.Block> blocks, String key, String figure) {
        FinancesBench.Block k = block(blocks, key);
        check(form + ": the " + key + " block says " + figure, k != null && k.shown().equals(figure), String.valueOf(k));
    }

    static void sheet() throws Exception {
        out.println("\n--- 13: the hub is the city's balance sheet (UX22) ---");
        check("fixture: something came in this month, so the hub has a band to draw", g.getEconomyManager().getNationalAccounts().getTotalRevenue() > 0);
        // The city as the fixture left it, then made to stand on the other side of nothing: owing past what it owns, or owning past what it owes.
        boolean hole = g.cityBalance().net() < 0;
        balance(hole ? "owing past all it owns" : "owning past what it owes");
        if (hole) {
            FollowBench.fx(() -> { g.getDebtManager().getDebt().clear(); return null; });
        } else {
            FollowBench.fx(() -> {
                double lot = Math.max(g.minimumIssueSize(), 1);
                g.getDebtManager().getDebt().add(new LongTermBond(Math.max(2 * g.cityBalance().owns(), lot * 3), 1200, g.getMonth(), .04));
                return null;
            });
        }
        b.again();
        check("fixture: the city now stands on the other side of nothing", (g.cityBalance().net() < 0) != hole, "net " + g.cityBalance().net());
        balance(hole ? "owning past what it owes" : "owing past all it owns");
        doorsAndOrders();
    }

    /** Every block of the balance sheet, the band and what each opens, for the city as it stands, in the panel and laid wide. */
    static void balance(String state) throws Exception {
        CityBalance cb = g.cityBalance();
        DebtManager ledger = g.getDebtManager();
        double revenue = g.getEconomyManager().getNationalAccounts().getTotalRevenue();
        for (boolean wide : new boolean[] {false, true}) {
            String form = state + ", " + (wide ? "laid wide" : "in the panel");
            b.closeStanding();
            on("finances", wide);
            List<FinancesBench.Block> blocks = b.blocks();
            says(form, blocks, "owns-total", b.money(cb.owns()));
            says(form, blocks, "owes-total", b.money(cb.owes()));
            says(form, blocks, "treasury", b.money(cb.treasury()));
            says(form, blocks, "fund", cb.fundWorth() > 0 ? b.money(cb.fundWorth()) : "empty");
            int at = 0;
            for (CityBalance.Line l : cb.byLine()) says(form, blocks, "line:" + at++, b.money(l.carried()));
            check(form + ": a block a line of the book (" + cb.byLine().size() + ")", blocks.stream().filter(k -> k.key().startsWith("line:")).count() == cb.byLine().size());
            if (cb.byLine().isEmpty()) check(form + ": a book with nothing in it says nothing is owed", block(blocks, "none") != null);
            // The gap: red where it owes past both, and exactly then.
            FinancesBench.Block net = block(blocks, "net");
            check(form + ": the red block is there exactly when the net is below nothing", (net != null && net.red()) == (cb.net() < 0), cb.net() + " against " + net);
            if (cb.net() < 0) {
                check(form + ": ...and says the gap, " + b.money(-cb.net()), net != null && net.shown().equals(b.signedMoney(cb.net())) && net.shown().contains(b.money(-cb.net())), String.valueOf(net));
            } else if (cb.net() > 0) {
                check(form + ": a green block says the net where it owns past what it owes", net != null && !net.red() && net.shown().equals(b.signedMoney(cb.net())), String.valueOf(net));
            }
            // By holder: the same total cut by who holds it, kept through a redraw.
            b.press("By holder");
            blocks = b.blocks();
            int held = 0;
            for (CityBalance.Held h : cb.byHolder()) {
                if (!(h.carried() > 0)) continue;
                held++;
                says(form + ", by holder", blocks, "holder:" + h.holder().name(), b.money(h.carried()));
            }
            List<FinancesBench.Block> asHolders = blocks;
            check(form + ": a block a holder that holds something (" + held + ") and no block of a line", asHolders.stream().filter(k -> k.key().startsWith("holder:")).count() == held
                    && asHolders.stream().noneMatch(k -> k.key().startsWith("line:")));
            on("finances", wide);
            check(form + ": By holder stays through a redraw", b.blocks().stream().anyMatch(k -> k.key().startsWith("holder:")) || held == 0);
            b.press("By line");
            check(form + ": ...and By line puts the lines back", cb.byLine().isEmpty() || block(b.blocks(), "line:0") != null);
            // The band: the model's two lines at their shares of its width, the two marks at what they mark, a click on it the Debt service page.
            FinancesBench.Band band = b.band();
            check(form + ": the hub draws the service band", band != null && band.lines().size() == 2 && band.marks().size() == 2);
            if (band != null && band.lines().size() == 2 && band.marks().size() == 2) {
                double[] shares = {CityNeeds.SERVICE_FELT, CityNeeds.SERVICE_CONSTRAINED};
                for (int i = 0; i < 2; i++) {
                    double[] line = band.lines().get(i);
                    check(form + ": the band's line " + (i + 1) + " is the model's " + shares[i] + " of the take", line[0] == shares[i], String.valueOf(line[0]));
                    check(form + ": ...drawn at " + shares[i] + " of the band that runs to " + FinancesBench.SERVICE_TOP + ", of its width",
                            Math.abs(line[1] - shares[i] / FinancesBench.SERVICE_TOP) < .005, line[1] + " of " + band.width());
                }
                double[] marked = {ledger.getMonthlyCoupon() / revenue, ledger.dueWithin(12) / (revenue * 12)};
                for (int i = 0; i < 2; i++) {
                    double[] mark = band.marks().get(i);
                    check(form + ": the band's " + (i == 0 ? "year" : "month") + " mark is the take's share the Debt service page has", Math.abs(mark[0] - marked[i == 0 ? 1 : 0]) < 1e-9, mark[0] + " against " + marked[i == 0 ? 1 : 0]);
                }
            }
            b.pressBand();
            check(form + ": the band opens the position at its debt service card", b.at().equals(ON_POSITION) && inView(DEBT_SERVICE_CARD), b.at());
            // The blocks open what the sheet says they do.
            String[][] opens = {{"owes-total", "The book"}, {"treasury", "The position"}, {"fund", "The city's fund"}, {"owns-total", "The position"}};
            for (String[] open : opens) {
                on("finances", wide);
                b.pressBlock(open[0]);
                check(form + ": the " + open[0] + " block opens " + open[1], b.at().startsWith(open[1]), b.at());
            }
            if (!cb.byLine().isEmpty()) {
                on("finances", wide);
                b.pressBlock("line:0");
                check(form + ": a line's block opens the book on its line", b.at().startsWith("The book"), b.at());
            }
        }
    }

    /** The four doors open the pages they name; each standing order's chip opens its card beside the panel, or under the chips laid wide, and closes it. */
    static void doorsAndOrders() throws Exception {
        String[][] doors = {{"Borrow at home", "Borrow › At home"}, {"Borrow abroad", "Borrow › Abroad"}, {"Buy back", "The book"}, {"The city's fund", "The city's fund"}};
        String[][] orders = {{"rollover", "ROLLING WHAT FALLS DUE"}, {"cap", "THE HIGHEST YIELD IT WILL TAKE"}, {"rescue", "WHEN THE BANK FAILS"}};
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "laid wide" : "in the panel";
            b.closeStanding();
            on("finances", wide);
            check("the hub's doors, " + form + ": the four", b.doors().equals(List.of(doors[0][0], doors[1][0], doors[2][0], doors[3][0])), b.doors().toString());
            check("...Buy back says the cash it pays from, " + b.money(g.getCash()), b.says(b.money(g.getCash())) && b.says("the cash a buyback pays from"));
            check("...and the fund says what it is worth", b.says(g.fundValue() > 0 ? b.money(g.fundValue()) : "empty"));
            for (String[] door : doors) {
                on("finances", wide);
                b.door(door[0]);
                check("the door \"" + door[0] + "\" opens " + door[1] + ", " + form, b.at().startsWith(door[1]), b.at());
            }
            // The standing orders: three chips, each saying its setting, none drawn as a tab or a card on the hub until pressed.
            b.closeStanding();
            on("finances", wide);
            List<String[]> chips = b.standingChips();
            check("the hub has the three standing orders as chips, " + form, chips.size() == 3 && chips.get(0)[0].equals("rollover") && chips.get(1)[0].equals("cap") && chips.get(2)[0].equals("rescue"),
                    chips.stream().map(c -> c[0] + "=" + c[1]).toList().toString());
            check("...the rollover's chip says its setting in words", chips.size() == 3 && chips.get(0)[1].contains(switch (g.getRolloverMode()) {
                case MANUAL -> "by hand";
                case SAME_STRUCTURE -> "same structure";
                case TWELVE_MONTH_BILL -> "month bills";
            }), chips.isEmpty() ? "" : chips.get(0)[1]);
            check("...the rescue's chip says its setting in words", chips.size() == 3 && chips.get(2)[1].contains(g.canResolveBank() ? "failed" : g.getRescueMode() == TreasuryFund.RescueMode.AUTOMATIC ? "automatic" : "button"),
                    chips.isEmpty() ? "" : chips.get(2)[1]);
            for (String[] order : orders) check("no card of " + order[1] + " stands on the hub until its chip is pressed, " + form, !b.says(order[1]) && b.docked() == null);
            for (String[] order : orders) {
                b.pressStanding(order[0]);
                if (wide) {
                    check("the " + order[0] + " chip opens its card under the chips, laid wide, and docks nothing", b.says(order[1]) && b.docked() == null && b.dockedCards() == 0
                            && b.downPage(order[1]) > b.downPage("rules in force"), b.downPage(order[1]) + " under " + b.downPage("rules in force"));
                } else {
                    check("the " + order[0] + " chip opens its card in the dock beside the panel", "finances-hub".equals(b.docked()) && b.dockedCards() == 1 && b.dockSays(order[1]), String.valueOf(b.docked()) + ", " + b.dockedCards() + " cards");
                    check("...and not on the page", !b.says(order[1]));
                }
                on("finances", wide);
                check("the open " + order[0] + " chip is kept through a redraw, " + form, wide ? b.says(order[1]) : "finances-hub".equals(b.docked()) && b.dockSays(order[1]));
                b.pressStanding(order[0]);
                check("pressing the " + order[0] + " chip again closes its card, " + form, b.docked() == null && !b.says(order[1]));
            }
            // One at a time: another chip's press takes the card's place.
            b.pressStanding("rollover");
            b.pressStanding("rescue");
            check("a second chip takes the first one's place, " + form, wide ? b.says("WHEN THE BANK FAILS") && !b.says("ROLLING WHAT FALLS DUE")
                    : b.dockedCards() == 1 && b.dockSays("WHEN THE BANK FAILS") && !b.dockSays("ROLLING WHAT FALLS DUE"));
            if (!wide) {
                on("finances-the-position-overview", false);
                // UX22: the position docks a card of its own (the ten-year rate taken apart), so what a page that is not the hub must not do is keep the hub's.
                check("a page that is not the hub does not keep the hub's card docked", !"finances-hub".equals(b.docked()), String.valueOf(b.docked()));
                on("finances", false);
                check("...and the hub's open card is back when it is opened again", "finances-hub".equals(b.docked()));
            }
        }
        b.closeStanding();
    }

    /* =====================================================================
       14: THE POSITION IS ONE PAGE (UX22)
       ===================================================================== */

    /** Where the bench says the position's one page is, and the key of its first card, the debt service. */
    static final String ON_POSITION = FinancesBench.POSITION + " › " + FinancesBench.POSITION_PAGE;
    static final String DEBT_SERVICE_CARD = FinancesBench.POSITION_CARDS.get(0);

    /** The title the page used to say on its Your rate tab for the market's path: it is the central bank's page now. */
    static final String MARKET_PATH = "WHAT THE MARKET EXPECTS THE DIAL TO DO";

    /** Whether a card's top stands in the page's own window: under its top and over its foot. */
    static boolean inView(String card) throws Exception {
        double top = b.cardTop(card), window = b.pageHeights()[0];
        return top >= -1 && top < window;
    }

    static void onePage() throws Exception {
        b.frame.size(WINDOWS[1][0], WINDOWS[1][1]);
        List<String> chips = FinancesBench.POSITION_CHIPS, cards = FinancesBench.POSITION_CARDS;
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", laid wide" : ", in the panel";
            out.println("\n--- 14: the position is one page, its chips land on its cards (UX22)" + form + " ---");
            on("finances-the-position-overview", wide);
            check("the position has one page" + form, FinancesBench.positionPages().equals(List.of(FinancesBench.POSITION_PAGE)), FinancesBench.positionPages().toString());
            long walked = b.pages().stream().filter(p -> p.startsWith("finances-the-position")).count();
            check("...and the walk lists it once" + form, walked == 1, b.pages().toString());
            check("its cards stand in the mockup's order, the debt service, who holds the paper, your rate" + form, b.cards().equals(cards), b.cards().toString());
            List<String> ids = new ArrayList<>();
            for (Head h : b.heads()) ids.add(h.id());
            check("its head is the cash, what is owed, the net and the debt against output" + form, ids.equals(List.of("treasury", "owed", "net", "ofGdp")), ids.toString());
            check("each jump chip wears its icon" + form, b.chipsWithIcons().equals(List.of(true, true, true)), b.chipsWithIcons().toString());
            double[] size = b.pageHeights();
            check("fixture: the page is taller than its window at this size" + form, size[1] > size[0] + 100, size[0] + " px of window, " + size[1] + " px of page");

            // Each chip pressed from the far end of the page, so the press has somewhere to scroll from.
            for (int i = 0; i < chips.size(); i++) {
                String chip = chips.get(i), card = cards.get(i);
                boolean last = i == chips.size() - 1;
                b.scrollPage(last ? 0 : 1);
                if (i == 0 || last) check("fixture: the " + card + " card is out of the window before its chip is pressed" + form, !inView(card), String.valueOf(b.cardTop(card)));
                check("the " + chip + " chip is drawn and presses" + form, b.pressButton(chip));
                check("...and the " + card + " card's top is in the window" + form, inView(card), b.cardTop(card) + " under the window's top of " + b.pageHeights()[0]);
            }

            // Each old page's name, opened from outside, is the one page scrolled to the card it named.
            for (String old : FinancesBench.POSITION_OLD_PAGES) {
                String card = FinancesBench.cardOfOldPage(old);
                b.openFromOutside(FinancesBench.POSITION, old, wide);
                check("a door that names \"" + old + "\" opens the one page" + form, b.at().equals(ON_POSITION), b.at());
                check("...and " + (card == null ? "it stays at the top" : "lands on the " + card + " card"), card == null ? b.scrolled() == 0 : inView(card),
                        card == null ? String.valueOf(b.scrolled()) : b.cardTop(card) + " under the window's top");
            }

            on("finances-the-position-overview", wide);
            check("what the market expects the dial to do is not on the page, nor docked beside it" + form, !b.says(MARKET_PATH) && !b.dockSays(MARKET_PATH));
            if (wide) check("laid wide it docks nothing, and the ten-year rate taken apart stands in the page's own column", b.docked() == null && b.dockedCards() == 0 && b.says("THE 10-YEAR RATE, TAKEN APART"));
            else check("in the panel the ten-year rate taken apart is docked beside it", FinancesBench.POSITION_DOCK.equals(b.docked()) && b.dockedCards() == 1
                    && b.dockSays("THE 10-YEAR RATE, TAKEN APART"), String.valueOf(b.docked()));
            fits("the position" + form);
        }
    }

    /* =====================================================================
       15: THE BOOK IS ONE PAGE, AND A LINE'S TICKET IS DOCKED (UX22)
       ===================================================================== */

    /** The line the auction takes the most of, which the ticket's figures and its action are tried on: null when no line has anything on offer. */
    static Debt takable() {
        Debt best = null;
        double most = 0;
        for (BookDesk.Line l : g.bookDesk().lines()) {
            Buyback.Result q = g.quoteBuybackAtRest(l.debt(), g.buybackOfferable(l.debt()), Double.NaN);
            if (q.takenFace() > 0 && q.paid() > most) {
                most = q.paid();
                best = l.debt();
            }
        }
        return best;
    }

    static void cash(double amount) throws Exception { FollowBench.fx(() -> { g.setCashForTest(amount); return null; }); }

    static void book() throws Exception {
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        Debt pick = takable();
        out.println("\n--- 15: fixture ---");
        check("fixture: the book has a line the auction takes something of, and several others", pick != null && g.bookDesk().lines().size() >= 3);
        if (pick == null) return;
        double treasury = g.getCash();
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", laid wide" : ", in the panel";
            out.println("\n--- 15: the book is one page, and a line's ticket is docked (UX22)" + form + " ---");
            Debt line = takable();
            String title = FinancesBench.lineName(line).toUpperCase(java.util.Locale.ROOT);
            cash(treasury);
            on("finances-the-book", wide);
            long walked = b.pages().stream().filter(p -> p.startsWith("finances-the-book")).count();
            check("the book has one page" + form, FinancesBench.bookPages().equals(List.of("Every piece")) && walked == 1, FinancesBench.bookPages() + ", " + walked + " in the walk");
            List<BookDesk.Line> lines = g.bookDesk().lines();
            List<FinancesBench.LineCard> cards = b.lineCards();
            List<Debt> drawn = new ArrayList<>();
            for (FinancesBench.LineCard c : cards) drawn.add(c.debt());
            check("every line of the book has its card, once (" + lines.size() + ")" + form, cards.size() == lines.size()
                    && lines.stream().allMatch(l -> drawn.stream().filter(d -> d == l.debt()).count() == 1), cards.size() + " cards");
            int wrongName = 0, wrongCost = 0, unsaid = 0;
            for (BookDesk.Line l : lines) {
                for (FinancesBench.LineCard c : cards) if (c.debt() == l.debt()) {
                    if (!c.named()) wrongName++;
                    if (!c.shown().equals(b.gain(l.ifClosedNow(), l.ifClosedNowShare()))) wrongCost++;
                    if (!c.said()) unsaid++;
                }
            }
            check("every card says its line's name" + form, wrongName == 0, wrongName + " without");
            check("...and what closing it at fair would book is the desk's figure for the line, drawn on the card" + form, wrongCost == 0 && unsaid == 0, wrongCost + " wrong, " + unsaid + " not drawn");
            check("no ticket stands before a card is pressed" + form, b.ticketLine() == null && !b.ticketShown() && b.docked() == null && b.dockedCards() == 0);

            // A card pressed opens its ticket where the page stands.
            String at = b.at();
            b.scrollPage(.5);
            double placed = b.scrolled();
            b.pressLineCard(line);
            check("a card pressed opens its line's ticket" + form, b.ticketLine() == line && b.ticketShown());
            check("...on the book's one page, as it stood" + form, b.at().equals(at) && Math.abs(b.scrolled() - placed) < .02, b.at() + " at " + b.scrolled() + " from " + placed);
            if (wide) check("laid wide the ticket stands in the page's own column, and docks nothing", b.docked() == null && b.dockedCards() == 0 && b.says(title + " · CLOSE IT"),
                    String.valueOf(b.docked()));
            else check("in the panel the ticket is docked beside it: " + FinancesBench.BOOK_DOCK, FinancesBench.BOOK_DOCK.equals(b.docked()) && b.dockedCards() == 1
                    && b.dockSays(title + " · CLOSE IT") && !b.says(" · CLOSE IT"), b.docked() + ", " + b.dockedCards() + " cards");
            fits("the book with its ticket open" + form);
            long lit = b.lineCards().stream().filter(FinancesBench.LineCard::on).count();
            check("...and its card is the one lit" + form, lit == 1 && b.lineCards().stream().filter(FinancesBench.LineCard::on).allMatch(c -> c.debt() == line), lit + " lit");

            // The ticket's figures are the model's: the line's own, fair against the holders' asks, and who is taken from.
            BookDesk.Line l = null;
            for (BookDesk.Line k : g.bookDesk().lines()) if (k.debt() == line) l = k;
            double offer = g.buybackOfferable(line);
            Buyback.Result q = g.quoteBuybackAtRest(line, offer, Double.NaN);
            check("the ticket's figures are the line's: face, worth, carried" + form, b.ticketPart("fig:face").equals(Money.money(l.face())) && b.ticketPart("fig:worth").equals(Money.money(l.worth()))
                    && b.ticketPart("fig:carried").equals(Money.money(l.carried())), b.ticketPart("fig:face") + " / " + b.ticketPart("fig:worth") + " / " + b.ticketPart("fig:carried"));
            check("the ticket's fair is the quote's gain at fair" + form, b.gain(q.gainAtFair(), q.gainAtFairShare()).equals(b.ticketPart("fair")), b.ticketPart("fair") + " against " + b.gain(q.gainAtFair(), q.gainAtFairShare()));
            check("...and the holders' asks are its gain at what they ask" + form, b.gain(q.gainOnCarrying(), q.gainOnCarryingShare()).equals(b.ticketPart("asks")), b.ticketPart("asks") + " against " + b.gain(q.gainOnCarrying(), q.gainOnCarryingShare()));
            check("...side by side on one ticket, fair first" + form, b.ticketSays("At fair") && b.ticketSays("At the holders' asks"));
            check("...and says what each holder is paid" + form, (q.bankFace() <= 0 || b.ticketSays(b.money(q.bankPaid()))) && (q.householdFace() <= 0 || b.ticketSays(b.money(q.householdPaid())))
                    && (q.firmFace() <= 0 || b.ticketSays(b.money(q.firmPaid()))) && (q.worldFace() <= 0 || b.ticketSays(b.money(q.worldPaid()))));
            check("...and the price, " + b.money(q.paid()) + form, b.ticketSays(b.money(q.paid())));

            // What the cash pays, with the cash covering all of it and then part of it.
            double all = q.paid() * 10, part = q.paid() * .25;
            for (double have : new double[] {all, part}) {
                cash(have);
                b.openLineFromOutside(line, wide);
                double share = g.bookCashCovers(line);
                String covers = have == all ? "all of it" : "a part of it";
                check("fixture: the cash covers " + covers + form, have == all ? share == 1.0 : share > 0 && share < 1, String.valueOf(share));
                check("the ticket's \"" + FinancesBench.CASH_PAYS + "\" says Game.bookCashCovers(), " + FinancesBench.wholePercent(share) + ", with the cash covering " + covers + form,
                        (FinancesBench.CASH_PAYS + " · " + FinancesBench.wholePercent(share)).equals(b.ticketPart("cash")), b.ticketPart("cash"));
                String pays = b.money(have) + " of " + b.money(q.paid()) + " · " + FinancesBench.wholePercent(BookDesk.cashCovers(have, q));
                check("...and the cash against the cost says " + pays + form, pays.equals(b.ticketPart("pays")), b.ticketPart("pays"));
                check("...and the action is " + (have == all ? "on" : "off, for the cash does not pay it") + form, b.ticketOn("buy") == (have == all));
                if (have == part) {
                    check("pressing the chip sets the face to what the cash pays" + form, b.pressTicket("cash") && !b.ticketFace().isBlank());
                    check("...and then the cash pays all of what the ticket asks, and the action is on" + form, b.ticketOn("buy")
                            && ("100%".equals(FinancesBench.wholePercent(1)) && b.ticketPart("pays").endsWith("100%")), b.ticketPart("pays"));
                }
            }

            // The action does what Close it now did: Game.buyBack() on the ticket's face and limit, the treasury paying the price.
            cash(all);
            b.openLineFromOutside(line, wide);
            check("fixture: the face box is emptied, all on offer asked for" + form, b.pressTicket("all") && b.ticketFace().isBlank(), b.ticketFace());
            Buyback.Result sold = g.quoteBuybackAtRest(line, g.buybackOfferable(line), Double.NaN);
            double cashBefore = g.getCash(), owedBefore = g.getDebtManager().getAllPrincipal();
            check("Buy back is pressed" + form, b.pressTicket("buy"));
            close("...the treasury paid the quote's price" + form, cashBefore - g.getCash(), sold.paid());
            close("...and what the city owes fell by the face taken" + form, owedBefore - g.getDebtManager().getAllPrincipal(), sold.takenFace());
            boolean gone = !g.getDebtManager().getDebt().contains(line);
            check("...and the ticket " + (gone ? "went with the line" : "stands on what is left") + form, gone ? b.ticketLine() == null : b.ticketLine() == line);
            cash(treasury);
        }

        // The ticket is kept, closed, and opened from outside.
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", laid wide" : ", in the panel";
            Debt line = takable();
            on("finances-the-book", wide);
            b.pressLineCard(line);
            quietly(() -> { b.frame.month(); return null; });
            check("a month lands on the ticket and it is open still" + form, b.ticketLine() == line && b.ticketShown() && (wide || FinancesBench.BOOK_DOCK.equals(b.docked())));
            check("its close box shuts it and docks nothing" + form, b.pressTicket("close") && b.ticketLine() == null && !b.ticketShown() && b.docked() == null);
            b.openLineFromOutside(line, wide);
            check("a door that opens a line (the hub's blocks, a table row, NEXT DUE) lands on the book with its ticket open" + form, b.at().equals(FinancesBench.BOOK + " › Every piece") && b.ticketLine() == line, b.at());
            b.openFromOutside(FinancesBench.BOOK, "Close it now", wide);
            check("the old Close it now page's name lands on the book with the ticket open" + form, b.at().equals(FinancesBench.BOOK + " › Every piece") && b.ticketLine() == line, b.at());
            b.openFromOutside(FinancesBench.BOOK, "Buy back", wide);
            check("Government's door, The book › Buy back, lands on the book" + form, b.at().equals(FinancesBench.BOOK + " › Every piece"), b.at());
        }
        on("finances", false);
        FinancesBench.Block hub = null;
        for (FinancesBench.Block k : b.blocks()) if (hub == null && k.key().startsWith("line:")) hub = k;
        if (hub != null) {
            b.pressBlock(hub.key());
            check("the hub's block of a line opens the book on that line's ticket", b.at().startsWith(FinancesBench.BOOK) && b.ticketLine() != null && FinancesBench.BOOK_DOCK.equals(b.docked()), b.at() + ", " + b.docked());
        }

    }

    /* =====================================================================
       16: THE CITY'S FUND IS ONE PAGE, ITS RULES DOCKED (UX22)
       ===================================================================== */

    /** The fund's one page, as the walk names it. */
    static final String ONE_FUND = "finances-the-city-s-fund-portfolio";

    /** How far a block's area may stand from its worth's share of the pane (px along its two sides: a pixel each way). */
    static final double TILE_PX = 1.0;

    static TreasuryFund.WithdrawalRule rule() throws Exception { return FollowBench.fx(() -> g.getFundWithdrawalRule()); }

    static void setRule(TreasuryFund.WithdrawalRule rule) throws Exception { FollowBench.fx(() -> { g.setFundWithdrawalRule(rule); return null; }); }

    static void oneFund() throws Exception {
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        TreasuryFund fund = g.getFund();
        out.println("\n--- 16: fixture ---");
        setRule(TreasuryFund.WithdrawalRule.SHARE_OF_WORTH);
        // The month the fund is paid something in, so What it earns owes something: dividends and coupons come with the months.
        quietly(() -> { for (int i = 0; i < 6 && !(fund.getMonthDividends() + fund.getMonthCoupons() > 0); i++) b.frame.month(); return null; });
        check("fixture: the fund was paid dividends or coupons in the month, so What it earns owes something", fund.getMonthDividends() + fund.getMonthCoupons() > 0,
                fund.getMonthDividends() + " of dividends, " + fund.getMonthCoupons() + " of coupons");
        // The rule buys with every idle dollar it finds a seller for, so the months played above may have left the fund no cash: a little more is paid in, for the cash block.
        // (Section 15 left the treasury at what its tickets needed: it is given cash to pay in from.)
        cash(Math.max(g.getCash(), 100_000));
        FollowBench.fx(() -> { g.fundPayIn(g.getCash() * .1); return null; });
        // (Section 5 emptied the fund and played on, so what it holds now is what its rule has bought since.)
        check("fixture: it holds shares, several of them, and cash", FundView.positions(g).stream().filter(FundView.Position::isShare).count() >= 2
                && fund.getCash() > 0, fund.getCash() + " in its cash, " + g.getCash() + " in the treasury, " + FundView.positions(g).size() + " holdings");
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", laid wide" : ", in the panel";
            out.println("\n--- 16: the city's fund is one page, its rules docked (UX22)" + form + " ---");
            setRule(TreasuryFund.WithdrawalRule.SHARE_OF_WORTH);
            b.fundSearchClear();
            on(ONE_FUND, wide);
            long walked = b.pages().stream().filter(p -> p.startsWith("finances-the-city-s-fund")).count();
            check("the fund has one page" + form, FinancesBench.fundPages().equals(List.of("Portfolio")) && walked == 1, FinancesBench.fundPages() + ", " + walked + " in the walk");

            // The verdict says what the fund is doing, in no danger colour, with the model's figures.
            FundView.Portfolio pf = FundView.portfolio(g);
            FinancesBench.Verdict v = b.fundVerdict();
            check("the page opens on a verdict" + form, v != null && v.title().startsWith("It "), v == null ? "none" : v.title());
            if (v != null) {
                check("the verdict is neutral: no green, amber or red, though the fund has made " + Money.signed(pf.gain(), false) + form, !v.danger() && Money.something(pf.gain()));
                check("...and says what went out and what came in, the model's figures" + form,
                        v.line().contains(Money.money(pf.transferLastMonth())) && v.line().contains(Money.money(pf.incomeLastMonth())), v.line());
            }

            // The holdings as a treemap: a block each, sized by worth, and the cash.
            FinancesBench.Tiling map = b.fundTreemap();
            check("the holdings are a treemap" + form, map != null && map.width() > 0 && map.height() > 0);
            if (map != null) {
                java.util.Map<String, Double> model = new java.util.TreeMap<>();
                double total = 0;
                for (FundView.Position p : FundView.positions(g)) if (p.value() > 0) { model.put(p.key(), p.value()); total += p.value(); }
                if (pf.cash() > 0) { model.put(FinancesBench.FUND_CASH, pf.cash()); total += pf.cash(); }
                java.util.Map<String, Double> drawn = new java.util.TreeMap<>();
                for (FinancesBench.Tile t : map.tiles()) drawn.put(t.key(), t.worth());
                check("its blocks are the fund's holdings and its cash, a block each (" + model.size() + ")" + form, drawn.keySet().equals(model.keySet()) && map.tiles().size() == model.size(),
                        drawn.size() + " blocks for " + model.size());
                int off = 0, wrong = 0;
                double covered = 0;
                String worst = "";
                for (FinancesBench.Tile t : map.tiles()) {
                    Double worth = model.get(t.key());
                    if (worth == null || !same(worth, t.worth())) wrong++;
                    double want = (worth == null ? 0 : worth) / total * map.width() * map.height();
                    covered += t.area();
                    if (Math.abs(t.area() - want) > (t.width() + t.height()) * TILE_PX) { off++; worst = t.key() + " " + t.area() + " px² for " + want; }
                }
                check("each block is drawn for the model's worth" + form, wrong == 0, wrong + " wrong");
                check("each block's area is its worth's share of the pane, within a pixel each way" + form, off == 0, off + " off, " + worst);
                check("...and the blocks fill the pane" + form, Math.abs(covered - map.width() * map.height()) <= (map.width() + map.height()) * TILE_PX, covered + " of " + map.width() * map.height());
            }

            // Search is the box over them: what it lists is what the Search tab found.
            check("no result is listed before words are typed or a chip pressed" + form, b.fundFound().isEmpty());
            FundView.Position pick = FundView.positions(g).get(0);
            b.typeInSearch(pick.name());
            List<String> shown = b.fundFound(), wanted = new ArrayList<>();
            for (FundView.Hit h : FundView.search(g, pick.name(), "All")) wanted.add(h.key());
            check("typing a holding's name lists the hits the Search tab found, in its order" + form,
                    !shown.isEmpty() && shown.equals(wanted.subList(0, Math.min(wanted.size(), FinancesBench.FUND_RESULTS))), shown + " against " + wanted);
            check("...the holding among them" + form, shown.contains(pick.key()));
            check("a result opens its security's page" + form, b.pressFundResult(pick.key()) && pick.key().equals(b.fundSecurity()), String.valueOf(b.fundSecurity()));
            b.fundBack();
            check("...and Back lands on the one page" + form, b.fundSecurity() == null && b.at().equals(FinancesBench.FUND + " › Portfolio"), b.at());
            b.fundSearchClear();
            b.press("Bonds");
            List<String> bonds = new ArrayList<>();
            for (FundView.Hit h : FundView.search(g, "", "Bonds")) bonds.add(h.key());
            check("the Bonds chip lists the bonds the Search tab did" + form, !b.fundFound().isEmpty() && b.fundFound().equals(bonds.subList(0, Math.min(bonds.size(), FinancesBench.FUND_RESULTS))));
            b.fundSearchClear();
            // A block opens its holding's page too.
            check("a block opens its security's page" + form, b.pressFundBlock(pick.key()) && pick.key().equals(b.fundSecurity()), String.valueOf(b.fundSecurity()));
            b.fundBack();
            check("the cash block is no door" + form, !b.pressFundBlock(FinancesBench.FUND_CASH) && b.fundSecurity() == null);

            // The month as a waterfall: the fund's counters, in and out.
            List<FinancesBench.Fall> fall = b.fundWaterfall();
            double[] amounts = {fund.getMonthDividends(), fund.getMonthLendingFees(), fund.getMonthCoupons(), fund.getMonthPrincipal(), fund.getMonthSold(),
                    -(fund.getTransferPaid() + fund.getTransferPaidLate()), -fund.getMonthBought()};
            List<Double> expected = new ArrayList<>();
            double in = 0, outgo = 0;
            for (double a : amounts) {
                if (Money.something(a)) expected.add(a);
                if (a > 0) in += a; else outgo -= a;
            }
            check("the month is a waterfall" + form, fall != null && !fall.isEmpty());
            if (fall != null) {
                boolean same = fall.size() == expected.size();
                for (int i = 0; same && i < fall.size(); i++) same = same(fall.get(i).amount(), expected.get(i));
                check("its steps are the fund's own counters for the month, each a step" + form, same, fall + " against " + expected);
                double sum = 0;
                for (FinancesBench.Fall f : fall) sum += f.amount();
                check("...and foot to the month's change: what came in less what went out (" + Money.signed(in - outgo, false) + ")" + form, same(sum, in - outgo), sum + " against " + (in - outgo));
            }

            // The rules, docked beside the panel, or in the wide page's own column.
            if (wide) check("laid wide the rules stand in the page's own column and dock nothing", b.docked() == null && b.dockedCards() == 0 && b.says("ITS RULES") && b.rulesSay("PAY IN"),
                    String.valueOf(b.docked()));
            else check("in the panel the rules are docked beside it: " + FinancesBench.FUND_DOCK, FinancesBench.FUND_DOCK.equals(b.docked()) && b.dockedCards() == 1
                    && b.dockSays("ITS RULES") && !b.says("ITS RULES") && b.dockSays("PAY IN") && b.dockSays("THE YEARLY SHARE"), b.docked() + ", " + b.dockedCards() + " cards");
            check("the switch has the two rules, A share of its worth first" + form, b.settings().containsAll(FinancesBench.FUND_RULES) && FinancesBench.FUND_RULES.get(0).equals("A share of its worth"));
            check("the model starts on A share of its worth, with the steps dial drawn" + form, rule() == TreasuryFund.WithdrawalRule.SHARE_OF_WORTH && b.rulesSay("WHAT IT WOULD DO"));
            check("...and what it owes is the model's figure, " + Money.money(g.fundTransferDue()) + form, Money.money(g.fundTransferDue()).equals(b.fundOwes("due")) && b.fundOwes("earned") == null,
                    b.fundOwes("due") + " / " + b.fundOwes("earned"));

            b.press(FinancesBench.FUND_RULES.get(1));
            check("pressing What it earns sets the model's rule" + form, rule() == TreasuryFund.WithdrawalRule.WHAT_IT_EARNS, String.valueOf(rule()));
            double owed = fund.earnedOwed();
            check("fixture: What it earns owes something" + form, owed > 0, String.valueOf(owed));
            check("...what it owes is the model's figure, " + Money.money(g.fundTransferDue()) + ", the month's dividends and coupons" + form,
                    same(g.fundTransferDue(), owed) && Money.money(g.fundTransferDue()).equals(b.fundOwes("due")) && Money.money(owed).equals(b.fundOwes("earned")),
                    b.fundOwes("due") + " / " + b.fundOwes("earned") + " against " + Money.money(owed));
            check("...and the steps dial is drawn only under A share of its worth" + form, !b.rulesSay("WHAT IT WOULD DO"));
            if (!wide) check("...the rules still docked" + form, FinancesBench.FUND_DOCK.equals(b.docked()) && b.dockedCards() == 1);

            b.press(FinancesBench.FUND_RULES.get(0));
            check("pressing A share of its worth sets it back" + form, rule() == TreasuryFund.WithdrawalRule.SHARE_OF_WORTH, String.valueOf(rule()));
            check("...with its steps dial and what it owes, the model's figure, " + Money.money(g.fundTransferDue()) + form,
                    b.rulesSay("WHAT IT WOULD DO") && Money.money(g.fundTransferDue()).equals(b.fundOwes("due")) && b.fundOwes("earned") == null, b.fundOwes("due") + " / " + b.fundOwes("earned"));

            // The chart flags the rescue where the fund drew on it: a mark a resolution.
            check("the worth's chart is given a mark for each of the bank's rescues (" + fund.getResolutions().size() + ")" + form, FinancesBench.fundRescueMarks(g) == fund.getResolutions().size());
            fits("the city's fund" + form);
        }

        // The four old pages' names, as a door asks for them: the one page, scrolled to the part, the rules' dock open.
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", laid wide" : ", in the panel";
            out.println("\n--- 16: the old pages' names land on the one page" + form + " ---");
            for (String old : List.of("Portfolio", "Search", "Activity", "Rules & cash", "Holdings", "By hand")) {
                b.fundSearchClear();
                b.openFundFromOutside(old, wide);
                check("a door that names \"" + old + "\" opens the one page" + form, b.at().equals(FinancesBench.FUND + " › Portfolio") && FinancesBench.fundPageOf(old).equals("Portfolio"), b.at());
                switch (old) {
                    case "Portfolio" -> check("...at its top" + form, b.scrolled() == 0, String.valueOf(b.scrolled()));
                    case "Rules & cash" -> check("...with its rules open" + form, wide ? b.says("ITS RULES") : FinancesBench.FUND_DOCK.equals(b.docked()) && b.dockSays("ITS RULES"), b.docked());
                    default -> check("...scrolled to the " + (old.equals("Activity") ? "month" : "holdings") + form, b.scrolled() > 0, String.valueOf(b.scrolled()));
                }
            }
        }
    }
}
