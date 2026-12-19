package ham.citybuildersim;

import ham.citybuildersim.ui.FinancesBench;
import ham.citybuildersim.ui.FinancesBench.Head;
import ham.citybuildersim.ui.FinancesBench.Line;
import ham.citybuildersim.ui.FinancesBench.Table;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.LeastWindow;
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
 *   3. EACH TABLE ADDS UP: the rows of a column that has a total sum to it, and the total is the model's: the book,
 *      the fund's holdings, what it did. (Every issue's table moved to the Bank with the bond market in UX22: MoneyPagesCheck section 10 has it.)
 *
 *   4. A HEADLINE EQUALS ITS ROW: the book's five its totals row, a line's five its row (the bond market's and a bond's: MoneyPagesCheck 10), the
 *      fund's worth, cash and made its table's, a security's its holding.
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
 *   9. FOUND, NOT SCROLLED FOR: words typed on the holdings keep the rows that have them and no others (the bond market's box: MoneyPagesCheck 10).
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
 *
 *  17. THE BANK'S LOANS ARE A CARD OF THE FUND'S PAGE (LP4), in the panel and laid wide: the card stands after the month's card in the panel
 *      and after WHAT IT HOLDS laid wide, and on the loans' own page under the position; each kind's row says what the fund holds of it and the
 *      month's sale (what the bank offered, what the fund bought at what price, what went abroad) as FundView.packageDesk() has them, in the words
 *      FundScreen's own methods write for them; the rule's room is said, and with none the card says its rule buys no insured loans now; the
 *      ticket's kind chip, a step chip and the Order button place the fund's order of that kind and hold its cash, and Cancel withdraws it; an
 *      order placed through the model shows on its kind's row alone, an order of any kind on a line of its own with no Cancel, a ticket with
 *      nothing chosen or no free cash places nothing, and a month played takes every order away from the fund and from the card.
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
        loans();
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
            // GDV2: the played months may take the paper abroad off the books - a bank resolved past a year of the take forces the default
            // on it (Game.checkForeignSolvency()) - so a town left owing nothing abroad owes one line abroad again.
            FollowBench.fx(() -> { if (!(g.getDebtManager().getForeignPrincipal() > 0)) abroad(); return null; });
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
        abroad();
    }

    /** UX22: one owed abroad, since the position's Who holds it draws the dollar debt and what is behind it only for paper abroad. */
    static void abroad() {
        double lot = Math.max(g.minimumIssueSize(), 1);
        LongTermBond abroad = new LongTermBond(lot * 2, 240, g.getMonth(), .045);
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
        check("the city owes paper abroad, so Who holds it draws the dollar debt and what is behind it", g.getDebtManager().getForeignPrincipal() > 0);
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
            check("the position: what the books carry the paper at is written under what is owed", b.says("Carrying value " + Money.money(ledger.getCarryingValue())));
            is("the position", "net", g.getNetPositionAtCarrying(), Money.signed(g.getNetPositionAtCarrying(), false));
            is("the position", "ofGdp", ledger.getAllPrincipal() / annual, null);
            check("the position: the debt against output is under a year of it", b.says("GDP " + Money.money(annual) + " a year"));
            card("debt service", "the next twelve months' share of the take", b.says(FinancesBench.percent(ledger.dueWithin(12) / (revenue * 12))));
            card("debt service", "12-month payments and monthly revenue", b.says("Due over 12 months " + Money.money(ledger.dueWithin(12))
                    + " · Monthly revenue " + Money.money(revenue)));
            row("debt service", "Monthly cash coupons", Money.money(ledger.getMonthlyCoupon()));
            row("debt service", "Interest expense on issued debt", Money.money(na.getInterestExpense()));
            double owedAll = ledger.getDomesticPrincipal() + ledger.getForeignPrincipal();
            card("who holds it", "all that is owed", b.says(Money.money(owedAll) + " outstanding"));
            card("who holds it", "what is owed abroad", b.says("Foreign debt " + Money.money(ledger.getForeignPrincipal()) + " · "));
            row("who holds it", "Reserves held", Money.money(g.getForeignAccounts().getReserves()));
            card("your rate", "what the city borrows at", b.says(Money.pct2(g.getInterestRate())));
            card("your rate", "the dial it is built on", b.says(Money.pct2(ledger.floorRate())));
            card("your rate", "what its debt adds", b.says(String.format("%.2f pts", ledger.creditSpread() * 100)));
            under("your rate", "10-YEAR ZERO", Money.pct2(ledger.curveRate(120)));
            under("your rate", "REAL 10-YEAR", Money.pct2(ledger.fairRealCoupon(120, 0)));
            under("your rate", "10-YEAR BREAKEVEN", Money.pct2(ledger.breakevenInflation(120, 0)));
            on("finances-the-book", wide);
            BookDesk desk = g.bookDesk();
            money("the book", "face", desk.face());
            money("the book", "carried", desk.carried());
            money("the book", "worth", desk.worth());
            money("the book", "coupon", desk.coupon());
            money("the book", "point", desk.valueOfAPoint());
            for (String page : fundPages()) {
                on(page, wide);
                money(page, "fund.worth", g.fundValue());
                money(page, "fund.cash", g.getFund().getCash());
            }
        }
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
        on("finances-the-city-s-fund-portfolio", true);
        Table held = tableWith("unrealized");
        close("the fund's WORTH is its totals row's", b.head("fund.worth").raw(), held.total().raw().get("worth"));
        close("the fund's CASH is its row's", b.head("fund.cash").raw(), row(held, "cash").raw().get("worth"));
        FundView.Position p = null;
        for (FundView.Position q : FundView.positions(g)) if (q.isShare() && (p == null || q.value() > p.value())) p = q;
        check("a holding's row opens its page", p != null && b.pressRow(p.key()));
        Line h = row(held, p.key());
        close("a security's YOU HOLD is its holding's worth", b.head("sec.worth").raw(), h.raw().get("worth"));
        // MA3: the head's PRICE is the quote and the row's the city's mark, which are one unless the quote is a last trade a year old,
        // when the city's holding is marked at fair value (FundScreen's notes say so on both). MA3's played fund holds most in a share so marked.
        Exchange ex = g.getExchange();
        close("a security's PRICE is its quote", b.head("sec.price").raw(), ex.price(p.company()));
        close("...and its holding's price the city's mark" + (ex.markedAtFair(p.company()) ? ", at fair value, its quote a year old" : ", its quote"),
                h.raw().get("price"), ex.cityMark(p.company()));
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
            check("...and writes its start, " + form, b.says("Value · " + CityCalendar.formatShort(w.fromMonth())) && b.says(Money.money(w.start())));
            check("...its end, " + form, b.says("Value · " + CityCalendar.formatShort(w.toMonth())) && b.says(Money.money(w.end())));
            check("fixture: something was put in, and something paid out, " + form, Money.something(w.putIn()) && Money.something(w.takenOut()), w.toString());
            check("...what was put in, " + form, b.says("Contributions") && b.says(Money.signed(w.putIn(), false)));
            check("...what was paid out, " + form, b.says("Withdrawals and transfers") && b.says(Money.signed(-w.takenOut(), false)));
            check("...and what was made, " + form, b.says("Net gain") && b.says(Money.money(Math.abs(w.made()))));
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
        check("...against what comes in a month, in the card's own words", b.says("Due over 12 months " + Money.money(g.getDebtManager().dueWithin(12))
                + " · Monthly revenue " + Money.money(na.getTotalRevenue())));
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
        check("it has the same title, and nothing is put against a take that has not come", b.says(first) && b.says("No revenue this month."));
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
        String never = "No deposits yet";
        for (boolean wide : new boolean[] {false, true}) {
            on("finances-the-city-s-fund-portfolio", wide);
            check("fixture: a town whose fund never had anything, and it says so" + (wide ? ", wide" : ", in the panel"), !Money.something(g.getFund().getPutIn()) && b.says(never));
            // (17, LP4) The loans' card on a fund worth nothing: no room because there is no worth, never that it holds its share already.
            FundView.PackageDesk desk = FundView.packageDesk(g);
            check("the bank's loans on a fund worth nothing: its rule has no room because the fund is worth nothing, not because it holds its share" + (wide ? ", wide" : ", in the panel"),
                    !(desk.worth() > 0) && desk.room() == 0 && b.says(wordOf("loansNoRoom", desk)) && b.says("zero fund value") && !b.says("loans at or above"),
                    desk.worth() + " worth, " + desk.room() + " room");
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
        on("finances", false);
        List<String> doors = b.doors();
        // UX22 (moved from "seven doors"): the hub's doors are the four things the city can do; the position and the book are one click from the balance sheet.
        check("the hub has four doors: what the city can do", doors.equals(List.of("Borrow at home", "Borrow abroad", "Buy back", "The city's fund")), doors.toString());
        double[] at = b.doorsAndRest("PAYMENT SCHEDULE");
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
        check("the hub's ISSUED DEBT opens the book", b.pressFigure("ISSUED DEBT") && b.at().startsWith("The book"), b.at());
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
            check("the balance names carrying value and shows face and market values" + form,
                    b.says("CARRYING VALUE") && b.says("Face value " + b.money(ledger.getAllPrincipal()))
                    && b.says("Market value " + b.money(ledger.getTotalMarketValue())), b.words().toString());
            says(form, blocks, "treasury", b.money(cb.treasury()));
            says(form, blocks, "fund", cb.fundWorth() > 0 ? b.money(cb.fundWorth()) : "empty");
            int at = 0;
            for (CityBalance.Line l : cb.byLine()) says(form, blocks, "line:" + at++, b.money(l.carried()));
            check(form + ": a block a line of the book (" + cb.byLine().size() + ")", blocks.stream().filter(k -> k.key().startsWith("line:")).count() == cb.byLine().size());
            if (cb.byLine().isEmpty()) check(form + ": an empty book identifies the absence of debt issues", block(blocks, "none") != null && b.says("No issues outstanding"));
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
        String[][] orders = {{"rollover", "DEBT ROLLOVER"}, {"cap", "ROLLOVER YIELD LIMIT"}, {"rescue", "BANK RESOLUTION"}};
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "laid wide" : "in the panel";
            b.closeStanding();
            on("finances", wide);
            check("the hub's doors, " + form + ": the four", b.doors().equals(List.of(doors[0][0], doors[1][0], doors[2][0], doors[3][0])), b.doors().toString());
            check("...Buy back says the cash it pays from, " + b.money(g.getCash()), b.says(b.money(g.getCash())) && b.says("Treasury balance"));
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
                case MANUAL -> "Rollover · Manual";
                case SAME_STRUCTURE -> Rollover.LIKE_FOR_LIKE;
                case TWELVE_MONTH_BILL -> "month bills";
            }), chips.isEmpty() ? "" : chips.get(0)[1]);
            check("...the rescue's chip says its setting in words", chips.size() == 3 && chips.get(2)[1].contains(g.canResolveBank() ? "failed" : g.getRescueMode() == TreasuryFund.RescueMode.AUTOMATIC ? "Automatic" : "Manual"),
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
                if ("rescue".equals(order[0])) {
                    String freeze = "New lending stops until earnings restore enough capital or you resolve the bank here or in Bank.";
                    check("the manual option shows the lending freeze and both ways to reopen, " + form, wide ? b.says(freeze) : b.dockSays(freeze));
                }
                check("the open " + order[0] + " chip is kept through a redraw, " + form, wide ? b.says(order[1]) : "finances-hub".equals(b.docked()) && b.dockSays(order[1]));
                b.pressStanding(order[0]);
                check("pressing the " + order[0] + " chip again closes its card, " + form, b.docked() == null && !b.says(order[1]));
            }
            // One at a time: another chip's press takes the card's place.
            b.pressStanding("rollover");
            b.pressStanding("rescue");
            check("a second chip takes the first one's place, " + form, wide ? b.says("BANK RESOLUTION") && !b.says("DEBT ROLLOVER")
                    : b.dockedCards() == 1 && b.dockSays("BANK RESOLUTION") && !b.dockSays("DEBT ROLLOVER"));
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
    static final String MARKET_PATH = "EXPECTED POLICY RATE";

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

            // The shorter panel now fits the top of Rate at 864. Exercise the jump at the minimum height.
            if (!wide) b.frame.size(LeastWindow.WIDE, LeastWindow.HIGH);
            // The wide page continues past Rate into charts. Start below it there, above it in the panel.
            for (int i = 0; i < chips.size(); i++) {
                String chip = chips.get(i), card = cards.get(i);
                boolean last = i == chips.size() - 1;
                b.scrollPage(last && !wide ? 0 : 1);
                if (i == 0 || last) check("fixture: the " + card + " card is out of the window before its chip is pressed" + form, !inView(card), String.valueOf(b.cardTop(card)));
                check("the " + chip + " chip is drawn and presses" + form, b.pressButton(chip));
                check("...and the " + card + " card's top is in the window" + form, inView(card), b.cardTop(card) + " under the window's top of " + b.pageHeights()[0]);
            }
            if (!wide) b.frame.size(WINDOWS[1][0], WINDOWS[1][1]);

            // Each old page's name, opened from outside, is the one page scrolled to the card it named.
            // The card each old name names is pinned here, the page's own tab that became it, not read off the screen's mapping (a
            // mutation that sent "Home & abroad" to the rate card stayed green while the check asked the screen which card it meant).
            java.util.Map<String, String> named = java.util.Map.of("Debt service", "#service", "Home & abroad", "#holders", "Your rate", "#rate");
            for (String old : FinancesBench.POSITION_OLD_PAGES) {
                String card = named.get(old);
                check("the screen sends \"" + old + "\" to " + (card == null ? "the page's top" : "the " + card + " card") + form,
                        java.util.Objects.equals(card, FinancesBench.cardOfOldPage(old)), String.valueOf(FinancesBench.cardOfOldPage(old)));
                b.openFromOutside(FinancesBench.POSITION, old, wide);
                check("a door that names \"" + old + "\" opens the one page" + form, b.at().equals(ON_POSITION), b.at());
                check("...and " + (card == null ? "it stays at the top" : "lands on the " + card + " card"), card == null ? b.scrolled() == 0 : inView(card),
                        card == null ? String.valueOf(b.scrolled()) : b.cardTop(card) + " under the window's top");
            }

            on("finances-the-position-overview", wide);
            check("what the market expects the dial to do is not on the page, nor docked beside it" + form, !b.says(MARKET_PATH) && !b.dockSays(MARKET_PATH));
            if (wide) check("laid wide it docks nothing, and the ten-year rate taken apart stands in the page's own column", b.docked() == null && b.dockedCards() == 0 && b.says("10-YEAR RATE COMPONENTS"));
            else check("in the panel the ten-year rate taken apart is docked beside it", FinancesBench.POSITION_DOCK.equals(b.docked()) && b.dockedCards() == 1
                    && b.dockSays("10-YEAR RATE COMPONENTS"), String.valueOf(b.docked()));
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
            if (wide) check("laid wide the ticket stands in the page's own column, and docks nothing", b.docked() == null && b.dockedCards() == 0 && b.says(title + " · BUY BACK"),
                    String.valueOf(b.docked()));
            else check("in the panel the ticket is docked beside it: " + FinancesBench.BOOK_DOCK, FinancesBench.BOOK_DOCK.equals(b.docked()) && b.dockedCards() == 1
                    && b.dockSays(title + " · BUY BACK") && !b.says(" · BUY BACK"), b.docked() + ", " + b.dockedCards() + " cards");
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
            check("...side by side on one ticket, fair first" + form, b.ticketSays("At fair value") && b.ticketSays("At accepted prices"));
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

    /** A buy larger than free cash, at both steps of review and with either input unit. */
    static void limitedBuy() throws Exception {
        String key = FundLedger.bondKey(g.getBondMarket().getBonds().get(0).id());
        double free = g.fundCashFree();
        FundView.Quote fill = FundView.quote(g, new FundView.Order(key, true, true, free, 0));
        check("fixture: the fund can buy a positive face value with free cash", free > 0 && fill != null && fill.units() > 0);
        if (fill == null) return;
        for (boolean byAmount : new boolean[]{true, false}) for (boolean review : new boolean[]{false, true}) {
            double ask = 2 * (byAmount ? free : fill.units());
            java.util.Map<String, String> values = b.fundBuy(key, ask, byAmount, review);
            check("cash-limited buy shows only the order that can be placed and the position it would leave, by amount "
                    + byAmount + ", review " + review, Money.money(free).equals(values.get("Order limited to free cash"))
                    && (Money.money(fill.units()) + " face value · " + Money.money(fill.money())).equals(values.get("Buy"))
                    && (Money.money(fill.unitsAfter()) + " face value").equals(values.get("Position after fill"))
                    && (Money.money(free) + " → " + Money.money(fill.cashAfter())).equals(values.get("Free cash"))
                    && values.get("Action").startsWith(review ? "Place order · buy " : "Review · buy ")
                    && values.get("Action").contains(Money.money(free)), values.toString());
        }
    }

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
        limitedBuy();
        TreasuryFund dial = new TreasuryFund();
        for (double rate : new double[]{0, TreasuryFund.WITHDRAWAL_STEP, TreasuryFund.MAX_WITHDRAWAL_STEPS * TreasuryFund.WITHDRAWAL_STEP}) {
            dial.setWithdrawal(rate);
            double paid = dial.dueOn(1200, 1200);
            String expected = paid == 0 ? "None" : paid == 1200 * TreasuryFund.IDLE_TRANSFER_SHARE
                    ? "1/" + Math.round(1 / TreasuryFund.IDLE_TRANSFER_SHARE) + " monthly" : Money.pct2(paid / 1200) + " monthly";
            check("excess cash at " + Money.pct2(rate) + " matches the payment " + paid + " on 1200", expected.equals(FinancesBench.excessTransfer(dial)), FinancesBench.excessTransfer(dial));
            dial.setWithdrawalRule(TreasuryFund.WithdrawalRule.WHAT_IT_EARNS);
            check("Income ignores the dormant rate of " + Money.pct2(rate), dial.dueOn(1200, 1200) == 0 && "None".equals(FinancesBench.excessTransfer(dial)));
            dial.setWithdrawalRule(TreasuryFund.WithdrawalRule.SHARE_OF_WORTH);
        }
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
            check("the page opens on a verdict" + form, v != null && (v.title().startsWith("Treasury transfer ") || v.title().equals("No treasury transfer last month")), v == null ? "none" : v.title());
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
                // A counter too small to be money (Money.something) is no step of the waterfall, so it is no part of what the steps foot to either.
                if (!Money.something(a)) continue;
                expected.add(a);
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
            if (wide) check("laid wide the rules stand in the page's own column and dock nothing", b.docked() == null && b.dockedCards() == 0 && b.says("FUND RULES") && b.rulesSay("PAY IN"),
                    String.valueOf(b.docked()));
            else check("in the panel the rules are docked beside it: " + FinancesBench.FUND_DOCK, FinancesBench.FUND_DOCK.equals(b.docked()) && b.dockedCards() == 1
                    && b.dockSays("FUND RULES") && !b.says("FUND RULES") && b.dockSays("PAY IN") && b.dockSays("ANNUAL CONTRIBUTION"), b.docked() + ", " + b.dockedCards() + " cards");
            check("the switch has the two rules, % of value first" + form, b.settings().containsAll(FinancesBench.FUND_RULES) && FinancesBench.FUND_RULES.equals(List.of("% of value", "Income")));
            check("the model starts on A share of its worth, with the steps dial drawn" + form, rule() == TreasuryFund.WithdrawalRule.SHARE_OF_WORTH && b.rulesSay("MONTHLY WITHDRAWAL") && b.rulesSay("ESTIMATE"));
            check("...and what it owes is the model's figure, " + Money.money(g.fundTransferDue()) + form, Money.money(g.fundTransferDue()).equals(b.fundOwes("due")) && b.fundOwes("earned") == null,
                    b.fundOwes("due") + " / " + b.fundOwes("earned"));

            b.press(FinancesBench.FUND_RULES.get(1));
            check("pressing What it earns sets the model's rule" + form, rule() == TreasuryFund.WithdrawalRule.WHAT_IT_EARNS, String.valueOf(rule()));
            double owed = fund.earnedOwed();
            check("fixture: What it earns owes something" + form, owed > 0, String.valueOf(owed));
            check("...what it owes is the model's figure, " + Money.money(g.fundTransferDue()) + ", the month's dividends and coupons" + form,
                    same(g.fundTransferDue(), owed) && Money.money(g.fundTransferDue()).equals(b.fundOwes("due")) && Money.money(owed).equals(b.fundOwes("earned")),
                    b.fundOwes("due") + " / " + b.fundOwes("earned") + " against " + Money.money(owed));
            if (FundView.portfolio(g).transferShort() == 0)
                check("Income reports the active rule in the transfer tile" + form, "Current rule · Income".equals(b.transferNote()), b.transferNote());
            check("...and the steps dial is drawn only under A share of its worth" + form, !b.rulesSay("MONTHLY WITHDRAWAL") && !b.rulesSay("ESTIMATE"));
            if (!wide) check("...the rules still docked" + form, FinancesBench.FUND_DOCK.equals(b.docked()) && b.dockedCards() == 1);

            b.press(FinancesBench.FUND_RULES.get(0));
            check("pressing A share of its worth sets it back" + form, rule() == TreasuryFund.WithdrawalRule.SHARE_OF_WORTH, String.valueOf(rule()));
            check("...with its steps dial and what it owes, the model's figure, " + Money.money(g.fundTransferDue()) + form,
                    b.rulesSay("MONTHLY WITHDRAWAL") && b.rulesSay("ESTIMATE") && Money.money(g.fundTransferDue()).equals(b.fundOwes("due")) && b.fundOwes("earned") == null, b.fundOwes("due") + " / " + b.fundOwes("earned"));

            // The chart flags the rescue where the fund drew on it: a mark a resolution.
            check("the worth's chart is given a mark for each of the bank's rescues (" + fund.getResolutions().size() + ")" + form, FinancesBench.fundRescueMarks(g) == fund.getResolutions().size());
            fits("the city's fund" + form);
        }

        // The rules at the laptop's size (UX22, PageDock): the card is taller than the room between the alert row and the bottom console, which
        // stands over the dock's column, so the dock scrolls in the room it has: no word squeezed to one line and cut, no button under the console.
        out.println("\n--- 16: the docked rules at the laptop's size, in the panel ---");
        b.frame.size(WINDOWS[1][0], WINDOWS[1][1]);
        setRule(TreasuryFund.WithdrawalRule.SHARE_OF_WORTH);
        b.fundSearchClear();
        on(ONE_FUND, false);
        double top = b.consoleTop();
        double[] window = b.dockWindow();
        check("fixture: the rules are docked and the console stands over the dock's column, at 1536 x 864", FinancesBench.FUND_DOCK.equals(b.docked()) && !Double.isNaN(top), b.docked() + ", console's top " + top);
        check("fixture: the rules card is taller than the room above the console, so the dock has to scroll (" + Math.round(window[2]) + " px of cards in " + Math.round(window[3]) + ")",
                window[2] > window[3], window[2] + " of cards in " + window[3]);
        check("the dock's window is the room, not the cards' own height: it ends above the console, with its gap between", window[1] <= top - FinancesBench.CONSOLE_ABOVE + 1,
                "the window ends at " + window[1] + ", the console's top is " + top);
        check("...and is no taller than the room it has", Math.abs((window[1] - window[0]) - Math.min(window[2], window[3])) <= 1, (window[1] - window[0]) + " against " + Math.min(window[2], window[3]));
        List<String> cut = b.dockFaults();
        check("the docked rules card has every word whole at 1536 x 864: nothing cut, over other words or past the dock's side", cut.isEmpty(), cut.toString());
        check("PAY IN, DRAW OUT's Pay in button is reachable: scrolled to, it lies inside the dock's window and above the console's top", b.dockReach("Pay in") == null, String.valueOf(b.dockReach("Pay in")));
        check("...and its Draw out button", b.dockReach("Draw out") == null, String.valueOf(b.dockReach("Draw out")));
        b.scrollDock(.6);
        double held = b.dockOffset();
        quietly(() -> { b.frame.month(); return null; });
        check("the dock's scroll holds through a month's redraw: the pixel it stood at", held > 0 && Math.abs(b.dockOffset() - held) <= 1, held + " px before, " + b.dockOffset() + " after");
        on("finances", false);
        on(ONE_FUND, false);
        check("...and goes back to the top when the page is docked again after another", b.dockScrolled() == 0, String.valueOf(b.dockScrolled()));
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);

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
                    case "Rules & cash" -> check("...with its rules open" + form, wide ? b.says("FUND RULES") : FinancesBench.FUND_DOCK.equals(b.docked()) && b.dockSays("FUND RULES"), b.docked());
                    default -> check("...scrolled to the " + (old.equals("Activity") ? "month" : "holdings") + form, b.scrolled() > 0, String.valueOf(b.scrolled()));
                }
            }
        }
    }

    /* =====================================================================
       17: THE BANK'S LOANS, A CARD OF THE FUND'S PAGE (LP4)
       ===================================================================== */

    /** The card's title, and the titles of the cards it stands after: the month's in the panel, what the fund holds laid wide. */
    static final String LOANS_TITLE = "THE BANK'S LOANS", MONTH_TITLE = "CASH FLOW LAST MONTH", HOLDS_TITLE = "ASSET ALLOCATION";

    /** The month's sale the fixture gives the bank's book, in thousands: insured offered 800, of which the fund bought 300 at 102.32 and investors abroad 500; uninsured offered 400, all of it abroad; cards none. */
    static final double OFFERED_INSURED = 800, FUND_INSURED = 300, ABROAD_INSURED = 500, PRICE_INSURED = 102.32, OFFERED_UNINSURED = 400;

    /** What the fixture's fund holds of each kind (insured, uninsured, cards), a share of its worth. */
    static final double[] HELD_SHARES = {.010, .005, .002};

    /** One of FundScreen's own word methods, read through reflection (the class is the window's package's): the words the card writes for these figures. */
    static String wordOf(String method, Object... args) throws Exception {
        for (java.lang.reflect.Method m : Class.forName("ham.citybuildersim.ui.FundScreen").getDeclaredMethods()) {
            if (!m.getName().equals(method) || m.getParameterCount() != args.length) continue;
            m.setAccessible(true);
            return String.valueOf(m.invoke(null, args));
        }
        throw new IllegalArgumentException("FundScreen has no " + method + " of " + args.length + " arguments");
    }

    /** The words of the loans' card on show, from its title to the page's foot; none while it is not drawn. */
    static List<String> loansCard() throws Exception {
        List<String> all = b.words();
        int at = all.indexOf(LOANS_TITLE);
        return at < 0 ? List.of() : new ArrayList<>(all.subList(at, all.size()));
    }

    /** One kind's row of the card: from its name to the next kind's, the order of any kind or the ticket's first option. */
    static List<String> loansRow(List<String> card, LoanPackage.Kind kind) throws Exception {
        int from = card.indexOf(wordOf("loansName", kind));
        if (from < 0) return List.of();
        int to = card.size();
        for (int i = from + 1; i < card.size() && to == card.size(); i++) {
            String w = card.get(i);
            boolean next = w.startsWith("Any type next month") || w.equals(wordOf("loansShort", LoanPackage.Kind.INSURED));
            for (LoanPackage.Kind k : LoanPackage.Kind.values()) next |= w.equals(wordOf("loansName", k));
            if (next) to = i;
        }
        return card.subList(from, to);
    }

    /** The ticket's figure: the word after the switch's last option. */
    static String loansFigure(List<String> card) {
        int at = card.indexOf("Cards");
        return at < 0 || at + 1 >= card.size() ? null : card.get(at + 1);
    }

    /** Whether a row says an order of its kind waits. */
    static boolean ordered(List<String> row) { return row.stream().anyMatch(w -> w.startsWith("Pending next month")); }

    /** What the fund has ordered of loans, of any kind and of each. */
    static double orders(TreasuryFund fund) {
        double sum = fund.getPackageOrder();
        for (LoanPackage.Kind k : LoanPackage.Kind.values()) sum += fund.getPackageOrder(k);
        return sum;
    }

    static void walkNodes(javafx.scene.Node n, java.util.function.Consumer<javafx.scene.Node> each) {
        each.accept(n);
        if (n instanceof javafx.scene.Parent p) for (javafx.scene.Node k : p.getChildrenUnmodifiable()) walkNodes(k, each);
    }

    static boolean visible(javafx.scene.Node n) {
        for (javafx.scene.Node at = n; at != null; at = at.getParent()) if (!at.isVisible()) return false;
        return true;
    }

    /** A label of the loans' card pressed as a click presses it, the first whose words are these (or start so); false while none is drawn. The window's own handlers do the rest. */
    static boolean pressLoans(String words, boolean starts) throws Exception {
        boolean[] done = {false};
        FollowBench.fx(() -> {
            javafx.scene.Parent[] card = {null};
            for (javafx.stage.Window w : javafx.stage.Window.getWindows()) {
                if (w.getScene() == null) continue;
                walkNodes(w.getScene().getRoot(), n -> {
                    if (card[0] == null && visible(n) && n instanceof javafx.scene.control.Labeled l && LOANS_TITLE.equals(l.getText())
                            && l.getParent() != null && l.getParent().getParent() != null) card[0] = l.getParent().getParent();
                });
            }
            if (card[0] == null) return null;
            javafx.scene.control.Labeled[] at = {null};
            walkNodes(card[0], n -> {
                if (at[0] == null && visible(n) && n instanceof javafx.scene.control.Labeled l && l.getText() != null
                        && (starts ? l.getText().startsWith(words) : l.getText().equals(words))) at[0] = l;
            });
            if (at[0] == null) return null;
            javafx.event.Event.fireEvent(at[0], new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_CLICKED, 2, 2, 2, 2,
                    javafx.scene.input.MouseButton.PRIMARY, 1, false, false, false, false, false, false, false, true, false, true, null));
            done[0] = true;
            return null;
        });
        Thread.sleep(FrameBench.ARRIVE_MS);
        return done[0];
    }

    /** The fund's free cash made at least six of the ticket's steps, from the treasury. */
    static void loansCash(double step) throws Exception {
        if (g.fundCashFree() >= 6 * step) return;
        cash(Math.max(g.getCash(), 100 * step));
        FollowBench.fx(() -> { g.fundPayIn(6 * step); return null; });
    }

    /** The bank's book with its month's sale as the fixture says it (OFFERED_INSURED...): a state the loans' card has to say, whatever the city's bank sold. */
    static void sale(LoanPackage.Book book) {
        int fund = LoanPackage.Buyer.FUND.ordinal(), abroad = LoanPackage.Buyer.ABROAD.ordinal();
        int insured = LoanPackage.Kind.INSURED.ordinal(), uninsured = LoanPackage.Kind.UNINSURED.ordinal();
        book.monthOffered[insured] = OFFERED_INSURED;
        book.monthSoldTo[insured][fund] = FUND_INSURED;
        book.monthSoldTo[insured][abroad] = ABROAD_INSURED;
        book.monthPrice[insured][fund] = PRICE_INSURED;
        book.monthOffered[uninsured] = OFFERED_UNINSURED;
        book.monthSoldTo[uninsured][abroad] = OFFERED_UNINSURED;
    }

    /** A package of a kind the fund holds, at this balance. */
    static void held(LoanPackage.Book book, LoanPackage.Kind kind, double balance) {
        LoanPackage.Sold p = new LoanPackage.Sold();
        p.id = book.nextId++;
        p.kind = kind;
        p.buyer = LoanPackage.Buyer.FUND;
        p.balance = balance;
        book.live.add(p);
    }

    /** The card on show says the desk's figures: the rule's room, a row a kind with its holding, its sale and its order, the order of any kind, and the free cash. */
    static void loansSaid(String state, String form) throws Exception {
        FundView.PackageDesk desk = FundView.packageDesk(g);
        List<String> card = loansCard();
        check("THE BANK'S LOANS is drawn" + state + form, !card.isEmpty());
        close("the desk's room is the book's rule: " + Money.money(desk.room()) + state + form, desk.room(), g.getBank().packages().fundRoom(g.fundValue()));
        check("the desk's share is the rule's, " + LoanPackage.FUND_SHARE + state + form, desk.ruleShare() == LoanPackage.FUND_SHARE);
        if (desk.room() > 0) {
            check("the rule's room is said, " + Money.money(desk.room()) + ", with what it is made of" + state + form, card.contains(wordOf("loansRoomTitle"))
                    && card.contains(Money.money(desk.room())) && card.contains(wordOf("loansRoomNote", g, desk)) && !card.contains(wordOf("loansNoRoom", desk)),
                    card.size() > 4 ? card.subList(0, 4).toString() : card.toString());
        } else {
            check("with no room the card says its rule buys no insured loans now" + state + form, card.contains(wordOf("loansNoRoom", desk))
                    && !card.contains(wordOf("loansRoomTitle")), card.size() > 4 ? card.subList(0, 4).toString() : card.toString());
        }
        for (FundView.PackageKind k : desk.kinds()) {
            List<String> row = loansRow(card, k.kind());
            String name = wordOf("loansName", k.kind()), sale = wordOf("loansSale", g, k);
            check(name + ": the row says what the fund holds, " + Money.money(k.held()) + state + form, !row.isEmpty() && row.contains(wordOf("loansHeld", g, k))
                    && row.stream().anyMatch(w -> w.contains(Money.money(k.held()))), row.toString());
            boolean sold = k.offered() > 0;
            boolean says = row.contains(sale) && (sold
                    ? sale.contains(Money.money(k.offered())) && sale.contains(Money.money(k.abroadBought()))
                            && (k.fundBought() > 0 ? sale.contains(Money.money(k.fundBought())) && sale.contains(String.format("%.2f", k.fundPrice())) : sale.contains("none"))
                    : !sale.contains(Money.money(k.abroadBought())) && !sale.contains("fund ") && sale.equals("No offers this month"));
            check(name + ": the row says the month's sale, " + (sold ? "offered " + Money.money(k.offered()) + ", the fund " + (k.fundBought() > 0 ? "bought " + Money.money(k.fundBought())
                    + " at " + String.format("%.2f", k.fundPrice()) : "bought none") + ", abroad " + Money.money(k.abroadBought()) : "none offered") + state + form, says, sale);
            double order = k.order();
            check(name + ": " + (order > 0 ? "the fund's order of " + Money.money(order) + " is written, with its Cancel" : "no order is written") + state + form,
                    order > 0 ? row.contains(wordOf("loansOrder", g, order)) && row.stream().anyMatch(w -> w.startsWith("Cancel")) : !ordered(row), row.toString());
        }
        check((desk.anyOrder() > 0 ? "an order of any kind, " + Money.money(desk.anyOrder()) + ", has its line" : "no order of any kind is written") + state + form,
                desk.anyOrder() > 0 ? card.contains(wordOf("loansAnyOrder", g, desk.anyOrder())) : card.stream().noneMatch(w -> w.startsWith("Any type next month")));
        check("the ticket says the free cash for an order, " + Money.money(desk.cashFree()) + state + form, card.contains(wordOf("loansFree", g, desk.cashFree())));
        String past = wordOf("loansPastTheRule", desk);
        check("the ticket says an order is held to the free cash, not to the rule's room, so it can take the fund past its share of its worth (REV-LP4)" + state + form,
                card.contains(past) && past.contains("Free cash reserved now for next month.")
                        && past.contains("Manual orders can exceed the " + Math.round(100 * LoanPackage.FUND_SHARE) + "% loan limit.")
                        && past.contains("Automatic insured loan purchases stop at the limit."), past);
    }

    static void loans() throws Exception {
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        out.println("\n--- 17: fixture ---");
        TreasuryFund fund = g.getFund();
        LoanPackage.Book book = g.getBank().packages();
        double step = ham.citybuildersim.ui.KeptBench.fundMoneyStep();
        check("fixture: the fund has no order for loans waiting, of a kind or of any", orders(fund) == 0, String.valueOf(orders(fund)));
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", laid wide" : ", in the panel";
            out.println("\n--- 17: the bank's loans, a card of the fund's page" + form + " ---");
            loansCash(step);
            LoanPackage.Book was = book.forSave();
            List<FundView.PackageKind> asFound = FundView.packageDesk(g).kinds();
            check("fixture: the fund has free cash for orders, three of the ticket's steps (" + Money.money(3 * step) + ") and more" + form, g.fundCashFree() >= 3 * step,
                    String.valueOf(g.fundCashFree()));
            b.fundSearchClear();
            on(ONE_FUND, wide);

            // Where it stands: after the month's card in the panel, after what the fund holds laid wide.
            List<String> all = b.words();
            int at = all.indexOf(LOANS_TITLE), after = all.indexOf(wide ? HOLDS_TITLE : MONTH_TITLE);
            check("THE BANK'S LOANS stands on the one page, after " + (wide ? HOLDS_TITLE : MONTH_TITLE) + "'s card" + form, at >= 0 && after >= 0 && after < at, at + " after " + after);
            if (wide) check("...and before the card of the kinds the fund has held, laid wide", at >= 0 && all.indexOf("LIFETIME RETURNS BY ASSET") > at, String.valueOf(all.indexOf("LIFETIME RETURNS BY ASSET")));
            loansSaid(", as the city stands", form);

            // The bank's month as the fixture gives it: every shape of sale, the fund holding some of each kind, and room under the rule.
            b.frame.change(() -> {
                book.reset();
                double worth = g.fundValue();
                for (LoanPackage.Kind k : LoanPackage.Kind.values()) held(book, k, worth * HELD_SHARES[k.ordinal()]);
                sale(book);
            });
            FundView.PackageDesk room = FundView.packageDesk(g);
            check("fixture: the bank offered insured loans and uninsured, the fund bought some of the first and none of the second, nothing was offered of cards, and the rule has room" + form,
                    room.of(LoanPackage.Kind.INSURED).offered() > 0 && room.of(LoanPackage.Kind.INSURED).fundBought() > 0 && room.of(LoanPackage.Kind.UNINSURED).offered() > 0
                            && room.of(LoanPackage.Kind.UNINSURED).fundBought() == 0 && room.of(LoanPackage.Kind.CARDS).offered() == 0 && room.room() > 0, room.toString());
            loansSaid(", with a month of every shape of sale", form);
            List<String> faults = b.faults();
            check("fits: the card with its figures, nothing past the page's side, cut, over other words or under the least type" + form, faults.isEmpty(),
                    faults.size() + ": " + String.join("; ", faults.subList(0, Math.min(3, faults.size()))));
            loansOrders(form, step);

            // The loans' own page: the card under the position, where a security has its ticket.
            check("a block opens the loans' own page" + form, b.pressFundBlock(FundLedger.PACKAGES_KEY) && FundLedger.PACKAGES_KEY.equals(b.fundSecurity()), String.valueOf(b.fundSecurity()));
            if (FundLedger.PACKAGES_KEY.equals(b.fundSecurity())) {
                List<String> page = b.words();
                int position = page.indexOf("YOUR POSITION"), card = page.indexOf(LOANS_TITLE);
                check("...it has THE BANK'S LOANS in its right column, under the position card" + form, position >= 0 && card > position, card + " after " + position);
                loansSaid(", on the loans' own page", form);
                b.fundBack();
                check("...and Back lands on the one page" + form, b.fundSecurity() == null && b.at().equals(FinancesBench.FUND + " › Portfolio"), b.at());
            }

            // The rule has no room once the fund holds more than its share of its worth in loans.
            b.frame.change(() -> held(book, LoanPackage.Kind.INSURED, g.fundValue() * 2));
            FundView.PackageDesk none = FundView.packageDesk(g);
            check("fixture: the fund holds more of its worth in loans than the rule's share, so the rule has no room" + form,
                    none.room() == 0 && none.worth() * LoanPackage.FUND_SHARE < g.getBank().packages().heldBy(LoanPackage.Buyer.FUND), none.toString());
            loansSaid(", with the rule's room used", form);

            // The city's own book back, and orders on it through the model, to a month played.
            b.frame.change(() -> book.restore(was.forSave()));
            check("the bank's book is put back as it was: each kind's sale and holding the city's own" + form, FundView.packageDesk(g).kinds().equals(asFound), FundView.packageDesk(g).kinds().toString());
            loansAndMonth(form, step);
        }
    }

    /** The ticket: a kind chip, a step chip and the Order button place the fund's order of that kind and hold its cash; Cancel withdraws it. */
    static void loansOrders(String form, double step) throws Exception {
        TreasuryFund fund = g.getFund();
        LoanPackage.Kind cards = LoanPackage.Kind.CARDS;
        String kindWords = wordOf("loansWords", cards);
        check("the ticket's switch has the three kinds" + form, b.settings().containsAll(List.of("Insured", "Uninsured", "Cards")), b.settings().toString());
        check("the ticket starts with nothing chosen: the figure is " + Money.money(0) + form, Money.money(0).equals(loansFigure(loansCard())), String.valueOf(loansFigure(loansCard())));
        double free0 = g.fundCashFree(), order0 = fund.getPackageOrder(cards);
        boolean nothing = pressLoans("Choose an amount", false);
        check("with nothing chosen the button says so, and pressing it places no order" + form, nothing && orders(fund) == 0, "pressed " + nothing + ", " + orders(fund) + " ordered");
        b.press("Cards");
        boolean stepped = pressLoans("+", true);
        List<String> card = loansCard();
        check("a step chip puts its step in the figure, " + Money.money(step) + form, stepped && Money.money(step).equals(loansFigure(card)), String.valueOf(loansFigure(card)));
        check("...and the button, with the Cards chip pressed, names the kind: Order " + Money.money(step) + " of " + kindWords + form,
                card.stream().anyMatch(w -> w.startsWith("Order ") && w.contains(Money.money(step)) && w.endsWith(" of " + kindWords)), card.toString());
        String shown = loansFigure(card);
        boolean placed = pressLoans("Order " + shown + " of " + kindWords, false);
        double rose = fund.getPackageOrder(cards) - order0;
        check("pressing Order places the fund's order of cards by the amount the figure showed (" + shown + ")" + form, placed && rose > 0 && Money.money(rose).equals(shown) && same(rose, step),
                rose + " against " + step);
        close("...and the fund's free cash fell by it" + form, free0 - g.fundCashFree(), rose);
        card = loansCard();
        check("...the figure is back to nothing" + form, Money.money(0).equals(loansFigure(card)), String.valueOf(loansFigure(card)));
        check("the card shows \"Your order for next month\" on the cards' row and on no other" + form, ordered(loansRow(card, cards))
                && !ordered(loansRow(card, LoanPackage.Kind.INSURED)) && !ordered(loansRow(card, LoanPackage.Kind.UNINSURED)));
        loansSaid(", with an order of cards", form);
        boolean cancelled = pressLoans("Cancel", true);
        check("Cancel withdraws it: the order is " + Money.money(0) + " and its line is gone" + form, cancelled && fund.getPackageOrder(cards) == 0 && !ordered(loansRow(loansCard(), cards)),
                fund.getPackageOrder(cards) + " ordered");
        close("...and its cash is free again" + form, g.fundCashFree(), free0);
        b.press("Insured");
    }

    /** Orders placed through the model show on their kind's row and on a line of any kind's; a month played takes them all away. */
    static void loansAndMonth(String form, double step) throws Exception {
        TreasuryFund fund = g.getFund();
        LoanPackage.Kind insured = LoanPackage.Kind.INSURED;
        b.frame.change(() -> g.fundBuyPackages(insured, step));
        List<String> card = loansCard();
        check("an order placed through the model, " + Money.money(step) + " of insured mortgages, shows on the insured row and on no other" + form, same(fund.getPackageOrder(insured), step)
                && ordered(loansRow(card, insured)) && !ordered(loansRow(card, LoanPackage.Kind.UNINSURED)) && !ordered(loansRow(card, LoanPackage.Kind.CARDS)), card.toString());
        b.frame.change(() -> g.fundBuyPackages(step / 2));
        card = loansCard();
        FundView.PackageDesk desk = FundView.packageDesk(g);
        check("an order of any kind, " + Money.money(desk.anyOrder()) + ", shows on a line of its own, and has no Cancel" + form, same(desk.anyOrder(), step / 2)
                && card.contains(wordOf("loansAnyOrder", g, desk.anyOrder())) && card.stream().filter(w -> w.startsWith("Cancel")).count() == 1, card.toString());
        // The rest of the free cash goes into an order of any kind, so that the ticket has none to place.
        b.frame.change(() -> g.fundBuyPackages(g.fundCashFree()));
        double before = orders(fund);
        boolean held = pressLoans("No free cash ·", true) || pressLoans("Choose an amount", false);
        check("with no free cash to order with the button holds, and pressing it places nothing" + form, held && same(orders(fund), before), orders(fund) + " against " + before);
        if (!(g.fundCashFree() > 0)) check("...it says the fund's free cash is " + Money.money(0) + form, loansCard().stream().anyMatch(w -> w.equals("No free cash · " + Money.money(0))));
        quietly(() -> { b.frame.month(); return null; });
        card = loansCard();
        check("a month played takes every order from the fund, of any kind and of each" + form, orders(fund) == 0, String.valueOf(orders(fund)));
        check("...and from the card: no row has its order, no line is any kind's, no Cancel stands" + form,
                !card.isEmpty() && card.stream().noneMatch(w -> w.startsWith("Pending next month") || w.startsWith("Any type next month") || w.startsWith("Cancel")), card.toString());
        loansSaid(", after a month's sale", form);
    }
}
