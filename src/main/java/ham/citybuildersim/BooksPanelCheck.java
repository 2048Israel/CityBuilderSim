package ham.citybuildersim;

import ham.citybuildersim.ui.BooksBench;
import ham.citybuildersim.ui.FollowBench;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sectors and Government hold in the panel: what a business keeps and what the government takes in are read there, every
 * headline is the sum of the rows under it, and nothing runs out, is cut or is written over.
 *
 * WHY (UX10, 2026-12-01). Study UX1's audit of the two tabs (docs/studies/ux1/audit-3-sectors-government-finances.md):
 * a list that gave a third of itself to businesses with nothing built and its smallest type to why one was losing; a
 * deficit of 111% of revenue written in green; "tax take 4.7%" over rows that summed to 8.6%; pills that ran out past
 * their card and a button over the figure beside it. The pages were 1,480 px wide and the panel is 560.
 *
 * WHAT THIS HAS TO PROVE, on the playtest's young town in the real window (ui.BooksBench), and from 2 on the same town
 * with a building stocked in every business that had none, fourteen months later:
 *
 *   1. THE LIST (UX21): three tabs; the gate that holds most of the plants and the investors' shared word each said once and on
 *      no row; a row a business with something standing or on site, its figures the model's, in the three orders; the rest folded by
 *      why, each an icon that opens its books; what a plant runs at in the size a player reads;
 *      and KEPT the sum of every business's.
 *   2. THE GOVERNMENT'S HEADLINES ARE THEIR ROWS': Revenue's and Spending's headline, the total under their rows, the
 *      Overview's head and its flow card's are getTotalRevenue() and getTotalExpenses() and the rows' sum, and a
 *      headline's share of GDP is its rows' shares summed; the balance is revenue less spending and the gains the books carry, each on a line; NET INCOME
 *      and its steps are the balance and the balance and its steps are CASH CHANGE; REVENUE is the last twelve months' on
 *      every page that says it; DEBT is the debt card's; and (UX20) the new pages say the model's: the flow's head and its closing band, the walk's three, each tax's
 *      rate and the non-taxes apart, Spending's lines, the debt's statement, and Sectors' The economy, whose four tiles are GDP's four parts,
 *      whose imports are the accounts' and whose alarms stand by their conditions.
 *   3. A DEFICIT IS NEVER GREEN, nor a month's surplus in a year that was a deficit: every balance and level NEEDS YOU
 *      has, and a city that stops taxing.
 *   4. GDP FROM ANYWHERE: the top strip's GDP, Government's AGAINST THE ECONOMY and Finances' debt against output open Sectors' The economy.
 *   5. ONE BUSINESS (UX21): three pages by their tabs, The month, The books and Investors; today's five page names stay doors (Operations
 *      lands on The month, Income, Balance sheet and Cash & debt on The books at their statement); the investors' status line is on
 *      Investors alone; the head says its family, the group "as on Build" and the Build door; four figures - KEPT, MARGIN, CASH in days,
 *      OWES with the rate - in the model's words; The month has the six gates as tiles, the binding one lit, and a row for each building
 *      the business owns; what it owns its total assets, and no pill with nothing in it - with a plant and without one.
 *      Investors (S5c): the word at its head with its Construction door, a row for each building with its gate in both forms, four figures
 *      for shareholders the record's (SectorBooks.shareFigures()), the share as a ladder of five marks the register's and the exchange's,
 *      who holds it as a key that comes to the whole, and Order book opening the rows and the history in place.
 *   6. THE STATEMENT VIEW CARRIES EVERY LINE (UX21): for every business with a plant, on both towns, in the panel and wide,
 *      every shown row of profit or loss, financial position, cash flows and changes in equity is on The books' Statement
 *      view under its label with this month's and last month's figure; the sheet balances; a chip lands on each statement.
 *   7. THE PICTURE (UX21): the page's Sankey is SectorStatements.sankey(), its revenue, cost and profit nodes the income
 *      statement's rows where the flow foots (SankeyCheck section 8 holds the footing on played months); every band's door
 *      opens the Statement view at its statement; the sheet card and the cash card say the model's figures; its switch reads
 *      Picture | Statement (UX22's words, as the bank's Its books) and Investors' Summary | Statement, in the panel and wide.
 *   8. A DRAW LEAVES THE PAGE: Revenue's assessed claims are in a fold a player opens, and no line of the developer's.
 *   9. IT FITS: in the panel nothing past the page or its card, no words cut, no words over words, on every page of the
 *      two tabs and Sectors' The economy (wide too), every business's, its statements' and Freight's divisions', folded and with every fold open.
 *  10. ...and WIDE, where the audit found them: Investors with a piece to fit (the pill was over VALUE ADDED), and The
 *      books' Picture.
 *  11. THE LADDER REDRAWN IS THE LADDER BUILT NEW (HF1): a share's ladder redrawn the month a mark went off the book holds
 *      no bounds of the month before in its hidden tick, label or band (KeptCheck read the Investors pages apart by them).
 *
 * {@code -Dpanel.only=1,4} runs the named sections alone.
 */
public class BooksPanelCheck {

    static PrintStream out = System.out;
    static int fails = 0;

    /** How many of a page's faults a failing line prints. */
    static final int FAULTS_SHOWN = Integer.getInteger("panel.max", 4);

    /** A row's share of GDP is written to two places: what one may be off by, and a headline's to one. */
    static final double ROW_OFF = .005, HEADLINE_OFF = .05;

    /** Two sums of a budget's doubles are the same to this (founding thousands: under a cent). */
    static final double SAME = 1e-6;

    /** A part of what a business owns that is too small for a line has none: what its eight parts may come to. */
    static final double OWNED_OFF = 8 * BooksBench.NOTHING;

    /** What the city itself runs in the stocked town: lines of Spending, and more than one month's taxes. */
    static final String[][] CITY_BUILDS = {{"Elementary School", "3"}, {"High School", "1"}, {"Police Station", "2"}};

    /** What the stocked town borrows (founding thousands). */
    static final double BORROWS = 2000;

    /** An exchange gain the books carry (founding thousands). */
    static final double GAIN = 40;

    /** ...a gain on the city's own paper come to it unclaimed, which no month of the town has (founding thousands). */
    static final double CUSTODY = 25;

    /** How many folds of a page are opened, which is more than any page has. */
    static final int FOLDS = 40;

    static final List<String> GOV_PAGES = List.of("Overview", "Revenue", "Spending");
    static final List<String> PAGES = List.of("Operations", "Income", "Balance sheet", "Cash & debt", "Investors");

    static Game g;
    static BooksBench b;

    public static void main(String[] args) throws Exception {
        String cannot = BooksBench.startJavaFx();
        if (cannot != null) {
            out.println("BooksPanelCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try {
            BooksBench.governmentReadings(BooksPanelCheck::check);
            BooksBench.sectorReadings(BooksPanelCheck::check);
            ladderRedrawn();
            town();
            theList();
            books("the young town");
            stocked();
            theHeadlines();
            theTone();
            gdp();
            oneBusiness();
            investors();
            books("the stocked town");
            itFits();
            wide();
            aDraw();
            dividendFromTheTill();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "BooksPanelCheck: all OK" : "BooksPanelCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.println((ok ? "  OK   " : "  FAIL ") + label + (ok || detail == null || detail.isEmpty() ? "" : "  [" + detail + "]"));
    }

    static boolean runs(int section) {
        String only = System.getProperty("panel.only", "");
        return only.isBlank() || List.of(only.split(",")).contains(String.valueOf(section));
    }

    /** The Investors dividend strip on the stocked city's books. Run last because it spends the fixture's till. */
    static void dividendFromTheTill() throws Exception {
        if (!runs(5)) return;
        long start = System.nanoTime();
        out.println("--- 5. Investors: the dividend a share when the till was spent down ---");
        String key = Sectors.REAL_ESTATE;
        EconomyManager economy = g.getEconomyManager();
        Equity equity = g.getEquity();
        int company = Equity.indexOf(key);
        double shares = equity.getShares(company);
        double floor = equity.noValue() * shares;
        double due = g.dividendDueFor(key);
        check("fixture: Real Estate has shares and a dividend due above its share floor", shares > 0 && due > floor,
                "due " + due + ", floor " + floor);
        if (!(shares > 0 && due > floor)) return;

        var payDividends = Game.class.getDeclaredMethod("payDividends");
        payDividends.setAccessible(true);
        var creditDepositInterest = Game.class.getDeclaredMethod("creditSectorDepositInterest", double.class);
        creditDepositInterest.setAccessible(true);
        var mortgageInvestor = Game.class.getDeclaredMethod("mortgageInvestor", String.class, String[].class);
        mortgageInvestor.setAccessible(true);
        Investor payer = (Investor) mortgageInvestor.invoke(g, key, new String[1]);
        OutwardInvestment abroad = g.getOutwardInvestment();
        double scale = Math.scalb(1.0, Math.getExponent(due) + 6);
        double bill = .02 * scale;
        double roundoff = quietly(() -> FollowBench.fx(() -> {
            abroad.recall(key, Double.MAX_VALUE, economy);
            equity.startMonth();
            economy.clearEquityFlows();
            economy.setSectorCash(key, .01 * scale);
            payer.borrow(bill - payer.getCash(), g.getMonth());
            payer.spendAfterFundingShortfall(bill);
            return economy.getSectorCash(key);
        }));
        check("fixture: a mortgage for an invoice's shortfall leaves a positive rounding residue and nothing to recall",
                roundoff > 0 && roundoff < floor && abroad.localValue(key) == 0 && abroad.paperOf(key) == 0, "residue " + roundoff);
        double afterInterest = quietly(() -> FollowBench.fx(() -> {
            creditDepositInterest.invoke(g, g.getSectorDeposits() * .002);
            return economy.getSectorCash(key);
        }));
        double interest = economy.getDepositInterestPaid(key);
        check("fixture: the deposit interest step credits positive interest to the residue", interest > 0
                && afterInterest > roundoff && afterInterest == roundoff + interest,
                "residue " + roundoff + ", interest " + interest + ", till " + afterInterest);
        quietly(() -> FollowBench.fx(() -> {
            payDividends.invoke(g);
            g.getSectorBooks().takeMonth(g);
            return null;
        }));
        b.sector(key, "Investors", false);
        String strip = b.at("sector.shares.figures");
        check("the dividend leaves the residue and its interest in the till and pays nothing", economy.getDividendsPaid(key) == 0
                && economy.getSectorCash(key) == afterInterest, "paid " + economy.getDividendsPaid(key) + ", till " + economy.getSectorCash(key));
        check("no household, foreign holder, bank desk or city fund received a dividend from this company",
                equity.getDividendThisMonth(company) == 0 && equity.getDividendDeskThisMonth(company) == 0
                        && equity.getDividendCityThisMonth(company) == 0,
                "households and abroad " + equity.getDividendThisMonth(company) + ", desk " + equity.getDividendDeskThisMonth(company)
                        + ", city " + equity.getDividendCityThisMonth(company));
        check("the dividend a share says $0 after the till was spent down", strip != null && strip.contains("DIVIDEND PER SHARE | $0 |"), strip);

        quietly(() -> FollowBench.fx(() -> {
            equity.startMonth();
            economy.clearEquityFlows();
            economy.setSectorCash(key, bill);
            payer.spendAfterFundingShortfall(bill);
            double[] pocket = abroad.toSaveArray();
            pocket[0] = 1;  // Local money at parity so the receipt equals the earlier residue exactly.
            pocket[7 + 3 * List.of(Sectors.KEYS).indexOf(key)] = roundoff;
            abroad.restore(pocket);
            payDividends.invoke(g);
            g.getSectorBooks().takeMonth(g);
            return null;
        }));
        b.sector(key, "Investors", false);
        strip = b.at("sector.shares.figures");
        String words = BooksBench.shareWords(roundoff / shares, "$");
        check("an equal genuine receipt recalled into an exactly emptied till pays out in full",
                roundoff > 0 && economy.getDividendsPaid(key) == roundoff && economy.getSectorCash(key) == 0,
                "receipt " + roundoff + ", paid " + economy.getDividendsPaid(key));
        check("that small dividend a share is visible in Investors", !words.equals("$0")
                && strip != null && strip.contains("DIVIDEND PER SHARE | " + words + " |"), strip);

        quietly(() -> FollowBench.fx(() -> {
            equity.startMonth();
            economy.clearEquityFlows();
            double transfer = Math.min(shares / 5, equity.getForeignShares(company));
            equity.moveForeign(company, -transfer);
            equity.moveCity(company, transfer);
            economy.setSectorCash(key, due / 2);
            payDividends.invoke(g);
            g.getSectorBooks().takeMonth(g);
            return null;
        }));
        b.sector(key, "Investors", false);
        strip = b.at("sector.shares.figures");
        double paid = economy.getDividendsPaid(key);
        check("fixture: both the city fund and other holders earn a dividend", equity.getDividendCityThisMonth(company) > 0
                && equity.getDividendThisMonth(company) > 0, "city " + equity.getDividendCityThisMonth(company));
        check("the dividend a share includes the fund's part of what the company paid", paid > 0
                && g.getSectorBooks().shares(key).dividend() == paid && strip != null
                && strip.contains("DIVIDEND PER SHARE | " + BooksBench.shareWords(paid / shares, "$") + " |"), strip);
        if (b.words().contains("Order book ▾")) b.press("Order book ▾");
        boolean opened = b.press("Order book ▸");
        List<String> bookWords = b.words();
        int dividend = bookWords.indexOf("DIVIDEND");
        String gross = BooksBench.sectorMoney(paid);
        String homeAndForeign = BooksBench.sectorMoney(equity.getDividendThisMonth(company));
        check("fixture: the company's gross dividend and the household and foreign shares look different in the order book",
                !gross.equals(homeAndForeign), gross + " gross, " + homeAndForeign + " household and foreign");
        check("the expanded order book shows the entire dividend the company paid this month", opened && dividend >= 0
                && dividend + 2 < bookWords.size() && bookWords.get(dividend + 1).equals(gross) && bookWords.get(dividend + 2).equals("This month"),
                dividend < 0 ? "opened " + opened + ", no dividend figure" : bookWords.subList(dividend, Math.min(dividend + 3, bookWords.size())).toString());
        out.printf("   The three dividend cases took %.3f s%n", (System.nanoTime() - start) / 1e9);
    }

    /** 11: the ladder redrawn with marks gone off the book against the ladder drawn new with those marks; no city needed. */
    static void ladderRedrawn() throws Exception {
        if (!runs(11)) return;
        out.println("--- 11. the ladder redrawn the month a mark went off the book is the ladder built new: a hidden tick, label or band holds no bounds ---");
        List<String> bid = BooksBench.ladderRedrawnAgainstNew("bid");
        check("the bid gone off the book: the ladder redrawn is the ladder built new, part for part, shown or hidden, at the same bounds", bid.isEmpty(), bid.toString());
        List<String> two = BooksBench.ladderRedrawnAgainstNew("ask", "last");
        check("...and with the ask and the last gone off it", two.isEmpty(), two.toString());
        List<String> none = BooksBench.ladderRedrawnAgainstNew();
        check("...and with every mark still on the book (the bench's own control)", none.isEmpty(), none.toString());
    }

    /** Run with the game's narration discarded. */
    static <T> T quietly(java.util.concurrent.Callable<T> c) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try { return c.call(); } finally { System.setOut(real); }
    }

    /** The playtest's young town, with nothing built in a third of its businesses. */
    static void town() throws Exception {
        GameFiles files = GameFiles.scratch("booksPanel");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.save(files);
        quietly(() -> {
            g = FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            b = new BooksBench(g);
            return null;
        });
    }

    /** ...then a building in every business with none, and fourteen months: a year of its own to compare with. */
    static void stocked() throws Exception {
        quietly(() -> FollowBench.fx(() -> {
            for (Sector s : g.getSectors().all()) {
                List<BuildingsTemplate> own = g.getBuildingManager().getTemplatesBySector(s.key());
                if (!own.isEmpty() && s.buildingsStanding() == 0) g.getBuildingManager().addStack(own.get(0), 1, true);
            }
            for (String[] own : CITY_BUILDS) {
                g.getBuildingManager().addStack(g.getBuildingManager().getTemplateByName(own[0]), Long.parseLong(own[1]), true);
            }
            for (int i = 0; i < 14; i++) g.toggleNextMonth();
            // ...and paper sold, so what is owed and what it costs are something.
            g.handleLongBondLogic(BORROWS, 10, g.issueLot("Term"), Auction.Cap.FILL, false);
            g.toggleNextMonth();
            return null;
        }));
        b.redraw();
        if (!runs(1)) return;
        out.println("--- 1, the same town stocked: every business with a building has a row ---");
        b.sectors();
        list("stocked");
        orders("stocked");
        chainBoth("stocked");
        check("fixture: over both cities, a break that is all abroad and one that is only part of it (" + sawAll + " and " + sawPart + ")", sawAll > 0 && sawPart > 0, "");
    }

    static NationalAccounts na() { return g.getEconomyManager().getNationalAccounts(); }

    /* ============================== 1. the list ============================== */

    static void theList() throws Exception {
        if (!runs(1)) return;
        out.println("--- 1. the list: three tabs, the gate and the shared word said once, a row a business with something standing, the rest folded by why ---");
        b.sectors();
        check("the list opens in the panel on The list", b.inPanel() && b.showing().startsWith("showSectorMenu") && BooksBench.sectorTabs().get(1).equals(b.sectorsTab()),
                b.showing() + " on " + b.sectorsTab());
        list("as it stands");
        orders("as it stands");
        chainDefault();
        chainBoth("as it stands");
        chainEmpty();
        tabs();
        b.sectors();
        b.wide();
        check("wide: the same rows, and the three tabs over them", rowKeys().equals(keysOf(shown(SectorsView.Order.FAMILY))) && b.words().containsAll(BooksBench.sectorTabs()),
                rowKeys() + " for " + keysOf(shown(SectorsView.Order.FAMILY)));
        b.panel();
    }

    /** The sectors with something standing or on site are the list's rows; the model's reading of the books, in an order. */
    static List<SectorsView.Row> shown(SectorsView.Order order) {
        List<SectorsView.Row> out = new ArrayList<>();
        for (SectorsView.Row r : SectorsView.sorted(SectorsView.rows(g), order)) if (aRow(r)) out.add(r);
        return out;
    }

    static boolean aRow(SectorsView.Row r) { return r.standing() > 0 || r.onSite() > 0; }

    static List<String> keysOf(List<SectorsView.Row> rows) {
        List<String> keys = new ArrayList<>();
        for (SectorsView.Row r : rows) keys.add(r.sector().key());
        return keys;
    }

    /** The keys of the rows drawn, in the order drawn. */
    static List<String> rowKeys() throws Exception {
        List<String> drawn = new ArrayList<>();
        for (String row : b.all("sectors.row.")) drawn.add(row.substring("sectors.row.".length(), row.indexOf(" | ")));
        return drawn;
    }

    static String pct(double share) { return Formats.INSTANCE.percentage(share, "%.0f%%"); }

    /** What a row says it runs at, from the row's own getters: the grocers' handed over, a landlord's homes let, a plant's rate, or what is on site with nothing standing. */
    static String runsOf(SectorsView.Row r) {
        if (r.standing() <= 0) return r.onSite() + " on site";
        if (r.sector() instanceof ham.citybuildersim.sectors.Retail shops) return "handed over " + pct(shops.getHouseholdShare()) + " of what was asked";
        return Double.isFinite(r.let()) ? pct(r.let()) + " of its homes let" : "running at " + pct(r.runsAt());
    }

    /** What a row says it moved on last month (the model counts in thousands). */
    static String moveOf(SectorsView.Row r) {
        double move = r.kept() - r.keptBefore();
        return !r.compared() ? "" : Math.abs(move * 1000) < .5 ? "no change" : (move > 0 ? "+" : "−") + BooksBench.sectorMoney(Math.abs(move));
    }

    /** The list as drawn is SectorsView's: rows with their figures, the gate and the word said once, the rest folded by why. */
    static void list(String when) throws Exception {
        List<SectorsView.Row> all = SectorsView.rows(g), rows = shown(SectorsView.Order.FAMILY), bare = new ArrayList<>();
        for (SectorsView.Row r : all) if (!aRow(r)) bare.add(r);
        check(when + ": fixture: sectors with something standing, and sectors with nothing", rows.size() >= 2 && bare.size() >= 2, rows.size() + " and " + bare.size());
        check(when + ": a row a business with something standing or on site, by family", rowKeys().equals(keysOf(rows)), rowKeys() + " for " + keysOf(rows));

        SectorsView.Gate gate = SectorsView.heldMost(all);
        String wrong = "";
        for (SectorsView.Row r : rows) {
            String k = r.sector().key();
            if (!BooksBench.sectorMoney(r.kept()).equals(b.at("sectors.kept." + k))) wrong += " " + k + " kept " + b.at("sectors.kept." + k);
            if (!String.format("%,.0f", r.workers()).equals(b.at("sectors.workers." + k))) wrong += " " + k + " workers " + b.at("sectors.workers." + k);
            if (!runsOf(r).equals(b.at("sectors.runs." + k))) wrong += " " + k + " runs " + b.at("sectors.runs." + k) + " for " + runsOf(r);
            String move = b.at("sectors.move." + k);
            if (!moveOf(r).equals(move == null ? "" : move)) wrong += " " + k + " move " + move + " for " + moveOf(r);
            String says = r.standing() > 0 && r.gate() >= 0 && (gate == null || r.gate() != gate.throttle())
                    ? "· " + SectorFlow.THROTTLES[r.gate()] + " " + pct(r.gateRatio()) : null;
            if (!java.util.Objects.equals(says, b.at("sectors.gate." + k))) wrong += " " + k + " gate " + b.at("sectors.gate." + k) + " for " + says;
            if (!java.util.Objects.equals(r.news(), b.at("sectors.news." + k))) wrong += " " + k + " news " + b.at("sectors.news." + k) + " for " + r.news();
        }
        check(when + ": a row's runs at, workers, kept, move, its own gate and its news are the row's", wrong.isEmpty(), wrong);
        check(when + ": fixture: a row that moved and a row with news", rows.stream().anyMatch(r -> !moveOf(r).isEmpty()) && rows.stream().anyMatch(r -> r.news() != null),
                rows.stream().filter(r -> r.news() != null).count() + " with news");

        String red = "", small = "";
        for (SectorsView.Row r : rows) {
            String k = r.sector().key();
            String style = b.styleOf("sectors.kept." + k, b.at("sectors.kept." + k));
            if (style == null || style.contains(BooksBench.BAD) != (r.kept() * 1000 <= -.5)) red += " " + k;
            if (b.sizeOf(b.at("sectors.runs." + k)) < BooksBench.READING) small += " " + k;
        }
        check(when + ": what a business lost is red, and what one kept is not", red.isEmpty(), red);
        check(when + ": what a plant runs at is in the size a player reads", small.isEmpty(), small);
        double sum = 0;
        for (SectorsView.Row r : all) sum += r.kept();
        check(when + ": NET INCOME is what every business kept, summed", BooksBench.sectorMoney(sum).equals(after("NET INCOME")), after("NET INCOME") + " for " + BooksBench.sectorMoney(sum));
        SectorsView.Figures figures = SectorsView.figures(g.getSectorBooks(), SectorsView.marketOrder(g), g.getDenomination());
        String losing = String.valueOf(figures.losing().size());
        check(when + ": NET INCOME is what the businesses kept", after("NET INCOME").startsWith(BooksBench.sectorMoney(figures.kept())), after("NET INCOME") + " for " + BooksBench.sectorMoney(figures.kept()));
        check(when + ": LOSS-MAKING is how many lost", after("LOSS-MAKING").equals(losing) || after("LOSS-MAKING").equals(losing + " of " + SectorsView.marketOrder(g).size()), after("LOSS-MAKING") + " for " + losing);

        // The gate that holds most of the plants is said once, on top, and on no row.
        List<String> words = b.words();
        if (gate == null) {
            check(when + ": no gate holds most of the plants, so none is said on top", b.at("sectors.gate") == null, b.at("sectors.gate"));
        } else {
            String top = gate.name() + " " + pct(gate.ratio()) + " · under " + gate.sectors().size() + " sectors";
            check(when + ": the gate that holds most is said on top, once: " + top, b.at("sectors.gate") != null && b.at("sectors.gate").startsWith(top)
                    && words.stream().filter(w -> w.equals(top)).count() == 1, b.at("sectors.gate"));
            check(when + ": ...and on no row", words.stream().noneMatch(w -> w.startsWith("· " + gate.name() + " ")), gate.name());
        }
        check(when + ": fixture: a gate holds most of the plants", gate != null, String.valueOf(gate));
        // ...and the investors' shared word.
        SectorsView.Cause cause = SectorsView.sharedCause(g, all);
        if (cause == null) {
            check(when + ": no word is shared, so none is said on top", b.at("sectors.cause") == null, b.at("sectors.cause"));
        } else {
            String top = cause.word() + " · " + cause.sectors().size() + " sectors";
            List<String> keys = new ArrayList<>();
            for (Sector s : cause.sectors()) keys.add("sectors.cause." + s.key());
            check(when + ": the shared word is said on top, once, with its sectors' icons: " + top, b.at("sectors.cause") != null && b.at("sectors.cause").startsWith(top)
                    && words.stream().filter(w -> w.equals(top)).count() == 1 && b.idsIn("sectors.cause", "sectors.cause.").equals(keys), b.at("sectors.cause"));
            boolean onRow = false;
            for (String row : b.all("sectors.row.")) for (String part : row.split(" \\| ")) onRow |= part.equals(cause.word());
            check(when + ": ...and on no row", !onRow, cause.word());
        }
        check(when + ": fixture: the investors share a word", cause != null, String.valueOf(cause));

        // Nothing standing: one line a reason, each bare sector in exactly one, each icon a door to its sector's page.
        List<SectorsView.Fold> folds = SectorsView.folds(g, all);
        List<String> shownFolds = new ArrayList<>(), should = new ArrayList<>(), keysBare = new ArrayList<>();
        for (SectorsView.Fold f : folds) {
            for (Sector s : f.sectors()) should.add("sectors.bare." + s.key());
            shownFolds.addAll(b.idsIn("sectors.fold." + f.reason(), "sectors.bare."));
            String line = b.at("sectors.fold." + f.reason());
            String shown = SectorsView.NOTHING_STOPS.equals(f.reason()) ? "ready" : f.reason();
            check(when + ": the fold \"" + shown + "\" says its reason and its " + f.sectors().size(), line != null && line.startsWith(shown + " | " + f.sectors().size()), line);
        }
        for (SectorsView.Row r : bare) keysBare.add("sectors.bare." + r.sector().key());
        List<String> everyBare = new ArrayList<>();
        for (String row : b.all("sectors.bare.")) everyBare.add(row.substring(0, row.indexOf(" | ")));
        java.util.Collections.sort(everyBare);
        java.util.Collections.sort(keysBare);
        check(when + ": every bare sector is in exactly one fold, and a fold's icons are its sectors", shownFolds.equals(should) && everyBare.equals(keysBare),
                shownFolds + " for " + should);
        check(when + ": the rows and the folded are every business", rows.size() + bare.size() == g.getSectors().all().size(), rows.size() + " + " + bare.size());
        check(when + ": no business with something standing is folded", bare.stream().allMatch(r -> r.standing() == 0 && r.onSite() == 0));
        if (!bare.isEmpty()) {
            Sector s = bare.get(0).sector();
            b.click("sectors.bare." + s.key());
            check(when + ": an icon in a fold opens its sector's books", s.key().equals(b.sectorOpen()), String.valueOf(b.sectorOpen()));
            b.sectors();
        }
        if (!rows.isEmpty()) {
            Sector s = rows.get(0).sector();
            if (s != g.getSectors().freight()) {
                b.click("sectors.row." + s.key());
                check(when + ": a row opens its sector's books", s.key().equals(b.sectorOpen()), String.valueOf(b.sectorOpen()));
                b.sectors();
            }
        }
        String freight = "sectors.row." + g.getSectors().freight().key();
        if (b.at(freight) != null) {
            b.click(freight);
            check(when + ": the Freight row opens Infrastructure's Freight page", b.showing().startsWith("showInfrastructureMenu") && "Freight".equals(b.infrastructurePage()),
                    b.showing() + " on " + b.infrastructurePage());
            b.sectors();
        }
    }

    /** The three sorts: the rows in the order the model sorts them, Build's families as heads only by family. */
    static void orders(String when) throws Exception {
        List<String> family = null;
        int differ = 0;
        for (SectorsView.Order o : SectorsView.Order.values()) {
            b.sectorsOrder(o);
            List<String> should = keysOf(shown(o)), heads = new ArrayList<>(), want = new ArrayList<>();
            check(when + ": sorted " + o + ", the rows are the model's order", rowKeys().equals(should), rowKeys() + " for " + should);
            for (String h : b.all("sectors.family.")) heads.add(h.substring("sectors.family.".length(), h.indexOf(" | ")));
            String last = null;
            for (SectorsView.Row r : shown(o)) {
                String fam = r.family() == null ? "Other" : r.family();
                if (!fam.equals(last)) want.add(fam);
                last = fam;
            }
            check(when + ": sorted " + o + ", " + (o == SectorsView.Order.FAMILY ? "the rows stand under Build's families" : "there are no family heads"),
                    o == SectorsView.Order.FAMILY ? heads.equals(want) && !heads.isEmpty() : heads.isEmpty(), heads + " for " + want);
            if (o == SectorsView.Order.FAMILY) family = should;
            else if (!should.equals(family)) differ++;
        }
        check(when + ": the other two orders change the rows' order", differ == 2, differ + " of 2");
        List<String> words = b.words();
        check(when + ": the three sorts are chips", words.containsAll(BooksBench.sectorSorts()), words.toString());
        for (SectorsView.Order o : SectorsView.Order.values()) {
            check(when + ": a click on \"" + BooksBench.sectorSorts().get(o.ordinal()) + "\" sorts so", b.press(BooksBench.sectorSorts().get(o.ordinal()))
                    && rowKeys().equals(keysOf(shown(o))), rowKeys().toString());
        }
        b.sectorsOrder(SectorsView.Order.FAMILY);
    }

    /** The three tabs: The economy its page (UX20), the chain a page of its own, the list back; each with the three tabs over it. */
    static void tabs() throws Exception {
        List<String> tabs = BooksBench.sectorTabs();
        check("the three tabs are chips at the head of the list", b.words().containsAll(tabs), b.words().toString());
        check("The chain opens By stage by its chip, the three tabs still over it", b.press(tabs.get(2)) && b.press("By stage") && b.chainViewsPicked().equals(List.of("By stage"))
                && tabs.get(2).equals(b.sectorsTab()) && b.words().contains("SUPPLY CHAIN")
                && b.words().containsAll(tabs) && b.all("sectors.row.").isEmpty(), b.sectorsTab());
        check("...and The list is back under its tab", b.press(tabs.get(1)) && tabs.get(1).equals(b.sectorsTab()) && !b.all("sectors.row.").isEmpty(), b.sectorsTab());
        check("The economy opens its page, the three tabs over it, and The list is back under its tab", b.press(tabs.get(0)) && b.showing().equals("showSectorMenu|" + tabs.get(0))
                && tabs.get(0).equals(b.sectorsTab()) && b.words().containsAll(tabs) && b.press(tabs.get(1)) && tabs.get(1).equals(b.sectorsTab()) && !b.all("sectors.row.").isEmpty(), b.showing());
    }

    /* ------------------------------ the chain, under its tab ------------------------------ */

    /** How many breaks, over the cities read so far, are all abroad and how many are only part: the fixture the break's words are held on. */
    static int sawAll = 0, sawPart = 0;

    /** UX26 opens The chain on its Picture, in Wide; no view chip has been pressed yet. */
    static void chainDefault() throws Exception {
        check("The chain's first tab press opens Picture in Wide", b.press(BooksBench.sectorTabs().get(2))
                && b.chainViewsPicked().equals(List.of("Picture")) && b.chainPictureOnShow() && !b.inPanel(),
                b.chainViewsPicked() + ", picture " + b.chainPictureOnShow() + ", panel " + b.inPanel());
        chainFigures("Picture default");
        chainBreaks("Picture default", ChainView.of(g), "Picture", true);
    }

    /** UX26 replaces the chain's old four headlines on both views with these three sale-record figures and notes. */
    static void chainFigures(String when) throws Exception {
        ChainView.Chain picture = ChainView.picture(g);
        ChainView.Figures f = picture.figures();
        List<String> words = b.words().stream().map(w -> w.replace("\n", " ")).toList();
        check(when + ": fixture: the sale record buys and sells abroad", picture.recorded() && f.imported() > 0 && f.exported() > 0 && f.bought() > f.imported(), f.toString());
        check(when + ": IMPORTED is the sale record's imports, with its share of all the businesses bought",
                after("IMPORTED").equals(BooksBench.sectorMoney(f.imported())) && words.contains(f.importedNote()), after("IMPORTED") + " / " + words);
        check(when + ": EXPORTED is the sale record's exports, with its largest good's share",
                after("EXPORTED").equals(BooksBench.sectorMoney(f.exported())) && words.contains(f.exportedNote()), after("EXPORTED") + " / " + words);
        check(when + ": THE BALANCE is the sale record's balance, sold abroad less bought",
                after("THE BALANCE").equals(BooksBench.sectorMoney(f.balance())) && words.contains("Exports less imports"), after("THE BALANCE") + " / " + words);
    }

    /** The chain in the panel and then wide: the same page at the two widths. */
    static void chainBoth(String when) throws Exception {
        b.sectors();
        chain(when, false);
        b.sectors();
        b.press(BooksBench.sectorTabs().get(2));
        b.wide();
        chain(when + ", wide", true);
        b.panel();
        b.sectors();
    }

    /** Back on the same chain view and width after a door took the page away: the rail lands on The list, so the tab and view are pressed again. */
    static void backToChain(String view, boolean wide) throws Exception {
        b.sectors();
        b.press(BooksBench.sectorTabs().get(2));
        boolean picked = b.press(view);
        if (wide) b.wide(); else b.panel();
        check("back to the chain: " + view + " opens by its chip", picked && b.chainViewsPicked().equals(List.of(view))
                && b.chainPictureOnShow() == "Picture".equals(view), b.chainViewsPicked() + ", picture " + b.chainPictureOnShow());
        check("back to the chain: " + view + " is " + (wide ? "wide" : "in the panel"), b.inPanel() != wide, String.valueOf(b.inPanel()));
    }

    /** What a row says it ran at as a share, from the row's own getters (the bar's fill under the list's row too): the grocers' handed over, a landlord's homes let, a plant's rate. */
    static double fillOf(SectorsView.Row r) {
        if (r.sector() instanceof ham.citybuildersim.sectors.Retail shops && shops.isSaleCounted()) return shops.getHouseholdShare();
        return Double.isFinite(r.let()) ? r.let() : r.runsAt();
    }

    /** The ids (whole) of the nodes on the page whose ids start so, in the order drawn. */
    static List<String> idsOf(String prefix) throws Exception {
        List<String> ids = new ArrayList<>();
        for (String line : b.all(prefix)) ids.add(line.contains(" | ") ? line.substring(0, line.indexOf(" | ")) : line);
        return ids;
    }

    /** The investors' word as the chain's break says it: "Holding: " goes. */
    static String said(ChainView.Break k) {
        String word = k.word() == null ? "" : k.word().startsWith("Holding: ") ? k.word().substring("Holding: ".length()) : k.word();
        return k.gateWord() + (word.isBlank() ? "" : " · " + word);
    }

    /** By stage as drawn is ChainView's: the sale-record figures, a row a standing link, an icon a bare one and a line a break. */
    static void chain(String when, boolean wide) throws Exception {
        List<String> tabs = BooksBench.sectorTabs();
        check(when + ": The chain opens by its tab, the three tabs over it", b.press(tabs.get(2)) && tabs.get(2).equals(b.sectorsTab()) && b.words().containsAll(tabs), b.sectorsTab());
        check(when + ": By stage opens by its chip", b.press("By stage") && b.chainViewsPicked().equals(List.of("By stage")) && !b.chainPictureOnShow(), b.chainViewsPicked().toString());
        if (wide) b.wide(); else b.panel();
        check(when + ": By stage is " + (wide ? "wide" : "in the panel"), b.inPanel() != wide, String.valueOf(b.inPanel()));
        chainFigures(when + ", By stage");
        ChainView.Chain chain = ChainView.of(g);
        List<SectorsView.Row> rows = SectorsView.rows(g);
        List<String> words = new ArrayList<>();
        for (String w : b.words()) words.add(w.replace("\n", " "));

        // The original stage model still has the same bought and sold sums beneath the new headlines.
        ChainView.Side bought = chain.bought(), sold = chain.sold();
        check(when + ": fixture: the town buys and sells abroad", bought.abroad() > 0 && sold.abroad() > 0 && bought.total() > bought.abroad(), bought + " " + sold);

        // The views' switch is drawn only with two views or more.
        List<String> views = BooksBench.chainViews();
        check(when + ": the views' switch is " + (views.size() > 1 ? "drawn, a chip a view" : "not drawn with one view (" + views + ")"),
                views.size() > 1 ? words.containsAll(views) : views.stream().noneMatch(words::contains), views.toString());

        // The heads, and the words read as sentences.
        List<String> heads = List.of("SUPPLY CHAIN", "← WHAT IT BOUGHT", "WHAT IT SOLD →", "SUPPLY GAPS", "in the city", "abroad", "a month");
        check(when + ": the chain's heads and its key are said", words.containsAll(heads), heads.stream().filter(h -> !words.contains(h)).toList().toString());
        String raw = "";
        for (String w : words) if (w.contains("NaN") || w.contains("null") || w.contains("Infinity") || w.contains("chain.") || w.matches(".*[A-Z]+_[A-Z]+.*")) raw += " \"" + w + "\"";
        check(when + ": no label is a raw name or a number that is not one", raw.isEmpty(), raw);

        // A row each for the links with something standing, stage by stage in the market order, and none for a bare one.
        List<ChainView.Stage> stages = ChainView.businessStages();
        check(when + ": By stage keeps exactly the original four business stages", stages.equals(List.of(ChainView.Stage.GROUND, ChainView.Stage.WORKS, ChainView.Stage.MAKERS, ChainView.Stage.SHOPS)), stages.toString());
        List<String> want = new ArrayList<>(), bareKeys = new ArrayList<>();
        for (ChainView.Stage st : stages) {
            for (ChainView.Link l : ChainView.inStage(chain, st)) (l.standing() ? want : bareKeys).add(l.sector().key());
        }
        List<String> drawn = new ArrayList<>();
        for (String id : idsOf("chain.row.")) drawn.add(id.substring("chain.row.".length()));
        check(when + ": a row a link with something standing, stage by stage in market order (" + want.size() + ")", drawn.equals(want), drawn + " for " + want);
        check(when + ": fixture: sectors stand and sectors do not", want.size() >= 3 && bareKeys.size() >= 2, want.size() + " standing, " + bareKeys.size() + " bare");
        check(when + ": no row for a sector with nothing standing", bareKeys.stream().noneMatch(drawn::contains), bareKeys.toString());

        String wrong = "", notMuted = "", bars = "";
        for (ChainView.Stage st : stages) {
            for (ChainView.Link l : ChainView.inStage(chain, st)) {
                if (!l.standing()) continue;
                String k = l.sector().key();
                SectorsView.Row r = rows.stream().filter(x -> x.sector() == l.sector()).findFirst().orElseThrow();
                String in = BooksBench.sectorMoney(l.bought().total()), out = BooksBench.sectorMoney(l.sold().total());
                if (!in.equals(b.at("chain.bought." + k))) wrong += " " + k + " bought " + b.at("chain.bought." + k) + " for " + in;
                if (!out.equals(b.at("chain.sold." + k))) wrong += " " + k + " sold " + b.at("chain.sold." + k) + " for " + out;
                String kept = "kept " + BooksBench.sectorMoney(r.kept()) + (r.standing() > 0 ? " · " + pct(fillOf(r)) : "");
                if (!kept.equals(b.at("chain.kept." + k))) wrong += " " + k + " kept " + b.at("chain.kept." + k) + " for " + kept;
                String name = b.at("chain.row." + k);
                if (name == null || !name.contains(l.sector().label())) wrong += " " + k + " name";
                for (boolean side : new boolean[] {true, false}) {
                    ChainView.Side money = side ? l.bought() : l.sold();
                    String id = (side ? "chain.bought." : "chain.sold.") + k, text = side ? in : out;
                    String style = b.styleOf(id, text);
                    if (style == null || style.contains(BooksBench.SPENT) != (money.total() <= 0)) notMuted += " " + id;
                    if (b.barsIn("chain.side." + (side ? "bought." : "sold.") + k) != (money.total() > 0 ? 1 : 0)) bars += " " + id;
                }
            }
        }
        check(when + ": a row's bought, sold and kept with what it ran at are the model's", wrong.isEmpty(), wrong);
        check(when + ": a side that is $0 is muted and has no bar, and one with something has one bar", notMuted.isEmpty() && bars.isEmpty(), notMuted + " /" + bars);
        check(when + ": fixture: a side of $0 and a side with money", chain.links().stream().anyMatch(l -> l.standing() && l.bought().total() <= 0 || l.standing() && l.sold().total() <= 0)
                && chain.links().stream().anyMatch(l -> l.standing() && l.bought().total() > 0), "");

        // Each stage's line, and an icon on it for each bare sector, with how many and why.
        String lines = "", icons = "";
        for (ChainView.Stage st : stages) {
            String line = b.at("chain.stage." + st);
            if (line == null || !line.startsWith(st.label().toUpperCase(java.util.Locale.ROOT))) lines += " " + st + " " + line;
            List<String> should = new ArrayList<>();
            for (Sector x : ChainView.bare(chain, st)) should.add("chain.bare." + x.key());
            List<String> reasons = ChainView.bareReasons(g, chain, st);
            String why = should.isEmpty() ? null : should.size() + ": " + String.join(", ", reasons.subList(0, Math.min(2, reasons.size())));
            if (!should.equals(b.idsIn("chain.stage." + st, "chain.bare.")) || !java.util.Objects.equals(why, b.at("chain.why." + st))) {
                icons += " " + st + " " + b.idsIn("chain.stage." + st, "chain.bare.") + " \"" + b.at("chain.why." + st) + "\" for " + should + " \"" + why + "\"";
            }
        }
        check(when + ": a line a stage, in its words in capitals", lines.isEmpty(), lines);
        check(when + ": each bare sector is an icon on its stage's line, with how many and the first two reasons, and a stage with none has none", icons.isEmpty(), icons);

        chainBreaks(when + ", By stage", chain, "By stage", wide);

        // By stage's doors: a row and a bare sector's icon each open their sector.
        if (!bareKeys.isEmpty()) {
            b.click("chain.bare." + bareKeys.get(0));
            check(when + ": an icon on a stage's line opens its sector's books", bareKeys.get(0).equals(b.sectorOpen()), String.valueOf(b.sectorOpen()));
            backToChain("By stage", wide);
        }
        String first = want.stream().filter(k -> !k.equals(g.getSectors().freight().key())).findFirst().orElse(null);
        if (first != null) {
            b.click("chain.row." + first);
            check(when + ": a row opens its sector's books", first.equals(b.sectorOpen()), String.valueOf(b.sectorOpen()));
            backToChain("By stage", wide);
        }
        if (want.contains(g.getSectors().freight().key())) {
            b.click("chain.row." + g.getSectors().freight().key());
            check(when + ": the Freight row opens Infrastructure's Freight page", b.showing().startsWith("showInfrastructureMenu") && "Freight".equals(b.infrastructurePage()),
                    b.showing() + " on " + b.infrastructurePage());
            backToChain("By stage", wide);
        }
        check(when + ": ...and The list is back under its tab", b.press(tabs.get(1)) && tabs.get(1).equals(b.sectorsTab()), b.sectorsTab());
    }

    /** The unchanged break list and its maker door on Picture and By stage, returning to the same view and width. */
    static void chainBreaks(String when, ChainView.Chain chain, String view, boolean wide) throws Exception {
        check(when + ": SUPPLY GAPS is said", b.words().contains("SUPPLY GAPS"), b.chainViewsPicked().toString());
        // Where the chain breaks: a line a break, in the model's order, each with its figure.
        List<String> breaks = new ArrayList<>();
        for (ChainView.Break k : chain.breaks()) breaks.add("chain.break." + k.good().name());
        check(when + ": a line a break, in ChainView's order (" + breaks.size() + ")", idsOf("chain.break.").equals(breaks), idsOf("chain.break.") + " for " + breaks);
        check(when + ": fixture: the chain breaks somewhere", breaks.size() >= 3, String.valueOf(breaks.size()));
        String off = "";
        for (ChainView.Break k : chain.breaks()) {
            String n = k.good().name();
            String good = k.name() + " · " + BooksBench.sectorMoney(k.abroad()) + " a month, " + (k.allAbroad() ? "all abroad" : pct(k.abroadShare()) + " abroad");
            if (!good.equals(b.at("chain.good." + n))) off += " " + n + " good \"" + b.at("chain.good." + n) + "\" for \"" + good + "\"";
            if (!said(k).equals(b.at("chain.gate." + n))) off += " " + n + " gate \"" + b.at("chain.gate." + n) + "\" for \"" + said(k) + "\"";
            if (!(k.maker().label() + " ›").equals(b.at("chain.maker." + n))) off += " " + n + " maker " + b.at("chain.maker." + n);
        }
        check(when + ": a break says its good, what is paid abroad and its share, the gate the maker meets and the maker", off.isEmpty(), off);
        for (ChainView.Break k : chain.breaks()) {
            if (k.allAbroad()) sawAll++;
            else sawPart++;
        }

        ChainView.Break k = chain.breaks().stream().findFirst().orElse(null);
        boolean door = k != null && idsOf("chain.break.").contains("chain.break." + k.good().name());
        if (door) b.click("chain.break." + k.good().name());
        check(when + ": a break opens its maker's books: " + (k == null ? "no break in fixture" : k.maker().label()),
                door && k.maker().key().equals(b.sectorOpen()), String.valueOf(b.sectorOpen()));
        backToChain(view, wide);
    }

    /** With no month recorded the chain says so and draws no row: every business's month taken away, then put back. */
    static void chainEmpty() throws Exception {
        List<String> tabs = BooksBench.sectorTabs();
        java.util.Map<String, SectorBooks.SectorMonth> held = new java.util.LinkedHashMap<>();
        for (String key : Sectors.KEYS) held.put(key, swap(key, null));
        try {
            b.sectors();
            b.press(tabs.get(2));
            check("empty books: By stage opens by its chip", b.press("By stage") && b.chainViewsPicked().equals(List.of("By stage")), b.chainViewsPicked().toString());
            check("empty books: the books are empty", g.getSectorBooks().isEmpty(), "");
            check("empty books: the chain says \"Nothing recorded yet\" and draws no row, no stage and no break", b.words().contains("Nothing recorded yet") && b.all("chain.row.").isEmpty()
                    && b.all("chain.stage.").isEmpty() && b.all("chain.break.").isEmpty(), b.words().toString());
            b.press(tabs.get(1));
        } finally {
            for (var e : held.entrySet()) if (e.getValue() != null) swap(e.getKey(), e.getValue());
            b.sectors();
        }
        check("the books are back, and the chain's rows with them", !g.getSectorBooks().isEmpty() && b.press(tabs.get(2)) && b.press("By stage") && !b.all("chain.row.").isEmpty() && b.press(tabs.get(1)), "");
    }

    /** A business's month put in another's place (null takes it away, as a business with nothing recorded), and the month that stood there. */
    @SuppressWarnings("unchecked")
    static SectorBooks.SectorMonth swap(String key, SectorBooks.SectorMonth month) throws Exception {
        java.lang.reflect.Field f = SectorBooks.class.getDeclaredField("now");
        f.setAccessible(true);
        Map<String, SectorBooks.SectorMonth> now = (Map<String, SectorBooks.SectorMonth>) f.get(g.getSectorBooks());
        return FollowBench.fx(() -> month == null ? now.remove(key) : now.put(key, month));
    }

    /** The gain on the city's own paper come to it, as the accounts have it for the month. */
    static void custody(double gain) throws Exception {
        java.lang.reflect.Field f = NationalAccounts.class.getDeclaredField("custody");
        f.setAccessible(true);
        double[] to = na().getCustodyDisclosures();
        to[3] = gain;
        FollowBench.fx(() -> { f.set(na(), to); return null; });
    }

    /** ...and as History has it for the last month, with what stood there. */
    @SuppressWarnings("unchecked")
    static double custodyInHistory(double gain) throws Exception {
        java.lang.reflect.Field f = HistorySave.class.getDeclaredField("custodyDebtGain");
        f.setAccessible(true);
        List<Double> series = (List<Double>) f.get(g.getHistorySave());
        return FollowBench.fx(() -> series.set(series.size() - 1, gain));
    }

    /** The figure under a caption on the page: the next words after it. */
    static String after(String caption) throws Exception {
        List<String> words = b.words();
        int at = words.indexOf(caption);
        return at < 0 || at + 1 >= words.size() ? "no " + caption : words.get(at + 1);
    }

    /* ============================== 2. the government's headlines ============================== */

    static final Pattern SHARE_OF_GDP = Pattern.compile("([−-]?[0-9.]+)% of (?:annual |annualised )?GDP");

    static double shareIn(String words) {
        Matcher m = SHARE_OF_GDP.matcher(words);
        return m.find() ? Double.parseDouble(m.group(1).replace('−', '-')) : Double.NaN;
    }

    static void theHeadlines() throws Exception {
        if (!runs(2)) return;
        out.println("--- 2. the government's headlines are their rows': revenue, spending, the balance, the walk, the tax take, the debt, the economy ---");
        check("fixture: a year of the city's own to compare with, taxes taken in, money paid out and paper owed on",
                b.year()[0] > 0 && na().getTotalRevenue() > 0 && na().getTotalExpenses() > 0 && g.getDebtManager().getAllPrincipal() > 0,
                b.year()[0] + " a year, " + na().getTotalRevenue() + " in, " + na().getTotalExpenses() + " out, " + g.getDebtManager().getAllPrincipal() + " owed");
        listed("Revenue", na().getTotalRevenue(), "taken in");
        listed("Spending", na().getTotalExpenses(), "paid out");

        // Two of the gains the books carry, moved here (a month of the town has neither): the balance takes them and the bars do not.
        FollowBench.fx(() -> { na().setDebtExchangeGain(GAIN); return null; });
        custody(CUSTODY);
        b.government("Overview");
        double revenue = na().getTotalRevenue(), spending = na().getTotalExpenses(), balance = na().getBalance();
        double gains = na().getRetiredGain() + na().getDebtExchangeGain() + na().getCustodyDebtGain();
        check("the balance is what came in less what was paid out and the gains the books carry",
                Math.abs(balance - (revenue - spending + gains)) <= SAME * Math.max(1, Math.abs(revenue)), balance + " for " + (revenue - spending + gains));
        check("...a gain on a line of its own under the bars", said("Exchange gain (loss) on foreign debt ").contains(BooksBench.signed(GAIN)), said("Exchange gain"));
        check("...and the one on its own paper come to it", said("Unclaimed debt gain (loss) ").contains(BooksBench.signed(CUSTODY)), said("Unclaimed debt gain"));
        String word = balance == 0 ? "BALANCED" : balance > 0 ? "SURPLUS" : "DEFICIT";
        check("the strip's verdict is the balance's, figure and word", BooksBench.signed(balance).equals(after(word)), word + " " + after(word));
        check("...and the block's", word.equals(b.at("gov.verdict")), b.at("gov.verdict"));
        double kept = revenue - spending;
        String past = (kept >= 0 ? "kept " : "short ") + BooksBench.money(Math.abs(kept));
        check("what the two bars leave is their difference", b.words().contains(past), past);
        for (String end : new String[] {"NET INCOME", word, "CASH CHANGE"}) {
            String at = b.at("gov.anchor." + end);
            check("the walk passes " + end + " at the strip's figure", at != null && at.contains(after(end)), at + " for " + after(end));
        }
        // Footed with the gains in: none of them is cash, so each is a step on the way to CASH CHANGE.
        double[] steps = b.steps();
        check("NET INCOME and its steps come to the balance", Math.abs(g.getIncome() + steps[0] - balance) <= SAME * Math.max(1, Math.abs(revenue)),
                g.getIncome() + " + " + steps[0] + " for " + balance);
        check("the balance and its steps come to CASH CHANGE", Math.abs(balance + steps[1] - g.getTreasuryChange()) <= SAME * Math.max(1, Math.abs(g.getTreasuryClosing())),
                balance + " + " + steps[1] + " for " + g.getTreasuryChange());
        String bridge = "Adjustments";
        boolean fold = b.press(bridge);
        check("...the gain on its own paper a step of it, in the bridge's fold", fold && after("Unclaimed debt gain (loss)").equals(BooksBench.signed(-CUSTODY)),
                after("Unclaimed debt gain (loss)"));
        b.press(bridge);
        String treasury = "Treasury transactions", line = "Noncash gain (loss) on unclaimed debt";
        boolean opened = b.press(treasury);
        check("...and a line of the treasury's month", opened && after(line).equals(BooksBench.signed(-CUSTODY)), after(line));
        b.press(treasury);
        check("NET INCOME is the header's figure, CASH CHANGE the cash's", after("NET INCOME").equals(BooksBench.signed(g.getIncome()))
                && after("CASH CHANGE").equals(BooksBench.signed(g.getTreasuryChange())), after("NET INCOME") + ", " + after("CASH CHANGE"));
        overviewSays(revenue, spending, balance);

        // Spending has the gains under its total, and its year leaves them out as the month does: a year's balance has them in it.
        b.government("Spending");
        check("Spending's gains stand under its total, the exchange's and its own paper's", after("Exchange gain (loss) on foreign debt").equals(BooksBench.signed(GAIN))
                && after("Unclaimed debt gain (loss)").equals(BooksBench.signed(CUSTODY)), after("Exchange gain (loss) on foreign debt")
                + ", " + after("Unclaimed debt gain (loss)"));
        FollowBench.fx(() -> { na().setDebtExchangeGain(0); return null; });
        custody(0);
        double[] twelve = b.twelve();
        double gainsOfYear = 0, big = Math.abs(twelve[0]) / 2;
        for (String k : List.of("retiredGain", "debtExchange", "custodyDebtGain")) gainsOfYear += g.getHistorySave().recentTotal(k, (int) twelve[2], g.getMonth());
        double before = custodyInHistory(big);
        double paid = twelve[0] - twelve[1] + gainsOfYear - before + big;
        b.redraw();
        check("the year's paid out is what came in less the balance and the gains the balance has, its own paper's with them",
                said("the last twelve months ").startsWith("the last twelve months " + BooksBench.money(paid) + " "), said("the last twelve months ") + " for " + BooksBench.money(paid));
        b.government("Overview");
        String against = b.at("gov.economy");
        check("...which is AGAINST THE ECONOMY's Paid out", against != null && against.contains("Paid out | " + String.format("%.2f%%", paid / b.year()[0] * 100)), against);
        custodyInHistory(before);
        b.redraw();

        // The tax take is one figure wherever it is said: the strip's, Revenue's year, and the economy card's bar.
        double take = b.year()[1] * 100;
        check("REVENUE is the last twelve months' take over the year's output", after("REVENUE / GDP").equals(String.format("%.1f%%", take)), after("REVENUE / GDP") + " for " + take);
        String economy = b.at("gov.economy");
        check("...which is AGAINST THE ECONOMY's Taken in", economy != null && economy.contains("Taken in | " + String.format("%.2f%%", take)), economy);
        String owed = after("DEBT");
        check("DEBT is every piece of paper's principal", owed.equals(BooksBench.money(g.getDebtManager().getAllPrincipal())), owed);

        b.government("Revenue");
        String year = said("the last twelve months ");
        check("...and Revenue's line for the year says it", Math.abs(shareIn(year) - take) <= HEADLINE_OFF + 1e-9, year + " for " + take);

        b.government("Spending");
        String debt = b.at("gov.debt");
        double principal = g.getDebtManager().getAllPrincipal();
        check("THE DEBT on Spending is DEBT", debt != null && (BooksBench.nothing(principal) ? debt.contains("No notes, bonds or term loans.") : debt.contains(owed)), debt);

        revenueRows();
        levyRates();
        spendingRows();
        debtSays();
        theEconomy();
    }

    /* ----- UX20: what Government's new pages and Sectors' The economy say, against the model ----- */

    /** TXR1: put collections on all four lines so the check reads their rendered rate cells. */
    static void levyRates() throws Exception {
        long start = System.nanoTime();
        TaxPolicy policy = g.getEconomyManager().getTaxPolicy();
        NationalAccounts accounts = na();
        double duty = policy.getFuelDuty(), level = policy.getExpectedLevel();
        double collectedDuty = accounts.getFuelDuty(), port = accounts.getPortDues();
        double gains = accounts.getCapitalGainsTax(), dividends = accounts.getDividendTax();
        Currency writing = Currency.writing();
        Currency cad = new Currency("Canadian dollar", "Canadian dollars", "CAD", "CAD", "CAD");
        try {
            accounts.setFuelDuty(4);
            accounts.setPortDues(5);
            accounts.setInvestmentTaxes(6, 7);
            policy.setFuelDuty(.000026);
            policy.setExpectedLevel(1);
            Currency.use(cad);
            String litre = BooksBench.unitPrice(policy.chargedFuelDuty()) + "/L";
            b.government("Revenue");
            for (var levy : Map.of("Fuel duty", litre, "Port dues", BooksBench.times(policy.getPortDues()),
                    "Capital gains tax", BooksBench.pct0(policy.getCapitalGainsInclusion()) + " incl.",
                    "Dividend tax", "per holder").entrySet()) {
                String row = b.at("gov.row." + levy.getKey());
                check(levy.getKey() + " is collected this month and its Revenue row shows " + levy.getValue(),
                        row != null && List.of(row.split(" \\| ")).contains(levy.getValue()), row);
            }
            b.wide();
            check("Wide Revenue fits the entire duty per litre with a three-letter currency sign",
                    litre.contains("CAD") && b.wideRevenueRateFits("Fuel duty", litre), litre);
        } finally {
            Currency.use(writing);
            policy.setExpectedLevel(level);
            policy.setFuelDuty(duty);
            accounts.setFuelDuty(collectedDuty);
            accounts.setPortDues(port);
            accounts.setInvestmentTaxes(gains, dividends);
            b.panel();
        }
        out.printf("   The four posted levy rows took %.3f s%n", (System.nanoTime() - start) / 1e9);
    }

    /** A tax's rate as a row writes it: two decimals and a per cent, and nothing else in the cell. */
    static final Pattern RATE = Pattern.compile("[0-9]+\\.[0-9]{2}%");

    /**
     * The Overview's month, with the gains the books carry in it: BudgetLines' lines come to what the head and the flow card say, the flow
     * closes on the balance and the gains join it, and the walk's three tiles are the model's own figures.
     */
    static void overviewSays(double revenue, double spending, double balance) throws Exception {
        double in = 0, out = 0;
        for (BudgetLines.Line l : BudgetLines.revenue(na())) in += l.amount();
        for (BudgetLines.Line l : BudgetLines.spending(na())) out += l.amount();
        check("the head's taken in and paid out are BudgetLines' lines summed, the accounts' totals, and the head says them",
                Math.abs(in - revenue) <= SAME * Math.max(1, Math.abs(revenue)) && Math.abs(out - spending) <= SAME * Math.max(1, Math.abs(spending))
                        && b.words().contains(BooksBench.money(in) + " revenue") && b.words().contains(BooksBench.money(out) + " spending"),
                in + " in for " + revenue + ", " + out + " out for " + spending);
        String head = BooksBench.money(in) + " in, " + BooksBench.money(out) + " out";
        check("the flow card's head is the same two figures", b.words().contains(head), head);
        double kept = revenue - spending;
        List<BudgetLines.Line> gains = BudgetLines.gains(na());
        boolean alone = kept >= 0;
        for (BudgetLines.Line l : gains) alone &= l.amount() >= 0;
        check("fixture: a month that kept money, with gains the balance carries and no cash paid", alone && gains.stream().anyMatch(l -> l.amount() > 0), kept + " kept, " + gains);
        String closing = balance == 0 ? "Balanced" : balance > 0 ? "Surplus" : "Deficit";
        check("the flow closes on the balance: " + closing + " and its figure", nextTo(closing, BooksBench.money(Math.abs(balance))), closing + " for " + BooksBench.money(Math.abs(balance)));
        check("...the gains join it, each by its name and figure", nextTo("Exchange gain", BooksBench.money(GAIN)) && nextTo("Own paper gain", BooksBench.money(CUSTODY)),
                said("Exchange gain") + ", " + said("Own paper gain"));
        // The walk's line, NET INCOME, the budget and CASH CHANGE: each the model's own figure.
        String earned = String.valueOf(b.at("gov.anchor.NET INCOME")), budget = String.valueOf(b.at("gov.anchor." + (balance == 0 ? "BALANCED" : balance > 0 ? "SURPLUS" : "DEFICIT"))),
                banked = String.valueOf(b.at("gov.anchor.CASH CHANGE"));
        check("the walk's NET INCOME is the header's income", List.of(earned.split(" \\| ")).contains(BooksBench.signed(g.getIncome())), earned);
        check("...its budget tile is the balance", List.of(budget.split(" \\| ")).contains(BooksBench.signed(balance)), budget);
        check("...and CASH CHANGE is what the treasury grew by, from what it opened with to what it closed with", g.hasTreasuryMonth()
                && List.of(banked.split(" \\| ")).contains(BooksBench.signed(g.getTreasuryChange()))
                && banked.contains(BooksBench.money(g.getTreasuryOpening()) + " → " + BooksBench.money(g.getTreasuryClosing())), banked);
    }

    /** Revenue: the taxes first, each with its rate (TaxPolicy's getters), and what is not a tax apart under its own head. */
    static void revenueRows() throws Exception {
        b.government("Revenue");
        TaxPolicy p = g.getEconomyManager().getTaxPolicy();
        Map<String, Double> rates = Map.of("Business tax", p.getProfitTaxRate(), "Sales tax", p.getSalesTaxRate(), "Wage tax", p.getWageTaxRate(),
                "Property tax", p.getPropertyTaxRate(), "Pension contributions", p.getContributionRate(), "EI premiums", p.getEiPremiumRate(),
                "Health premiums", p.getHealthPremiumRate());
        List<String> drawn = new ArrayList<>();
        for (String row : b.all("gov.row.")) drawn.add(row.substring("gov.row.".length(), row.indexOf(" | ")));
        String wrong = "", mixed = "";
        int rated = 0, apart = 0;
        boolean sawRest = false;
        for (String name : drawn) {
            boolean tax = BudgetLines.TAXES.contains(name);
            if (tax && sawRest) mixed += " " + name + " (a tax) after a line that is not one";
            sawRest |= !tax;
            apart += tax ? 0 : 1;
            List<String> cells = List.of(String.valueOf(b.at("gov.row." + name)).split(" \\| "));
            boolean hasRate = cells.stream().anyMatch(w -> RATE.matcher(w).matches());
            if (tax && rates.containsKey(name)) {
                rated++;
                String want = String.format("%.2f%%", rates.get(name) * 100);
                if (!cells.contains(want)) wrong += " " + name + " should say " + want + ": " + cells;
            }
            if (!tax && hasRate) wrong += " " + name + " is not a tax and has a rate: " + cells;
        }
        check("fixture: taxes with a rate to read and lines that are not taxes, both with something in them (" + rated + " rated, " + apart + " apart)", rated >= 2 && apart >= 2, drawn.toString());
        check("every tax with a dial has its rate in its row, as TaxPolicy has it, and no line that is not a tax has one", wrong.isEmpty(), wrong);
        check("the taxes stand first and what is not a tax apart, after them", mixed.isEmpty(), mixed + " in " + drawn);
        double taxes = BudgetLines.taxes(na()), rest = BudgetLines.notTaxes(na());
        check("the taxes and what is not a tax are what was taken in", Math.abs(taxes + rest - na().getTotalRevenue()) <= SAME * Math.max(1, Math.abs(na().getTotalRevenue())),
                taxes + " + " + rest + " for " + na().getTotalRevenue());
        check("the taxes' head says what the taxes took in", nextTo("TAXES", BooksBench.money(taxes)), BooksBench.money(taxes));
        String restHead = BooksBench.money(rest);
        check("...and what is not a tax has a head of its own with its figure", nextTo("OTHER REVENUE", restHead), restHead);
    }

    /** Spending: BudgetLines' lines a row each with its figure, those with nothing in them one line, and Infrastructure's cost as a line. */
    static void spendingRows() throws Exception {
        b.government("Spending");
        List<BudgetLines.Line> lines = BudgetLines.spending(na());
        Map<String, Double> shown = b.lines("Spending");
        boolean same = new ArrayList<>(shown.keySet()).equals(BudgetLines.SPENDING) && new ArrayList<>(shown.values()).equals(BudgetLines.spendingAmounts(na()));
        check("Spending's lines are BudgetLines' (its names and its figures, in its order)", same, shown.toString());
        String wrong = "";
        List<String> none = new ArrayList<>();
        for (BudgetLines.Line l : lines) {
            if (BooksBench.nothing(l.amount())) { none.add(l.name()); continue; }
            String row = b.at("gov.row." + l.name());
            if (row == null || !List.of(row.split(" \\| ")).contains(BooksBench.money(l.amount()))) wrong += " " + l.name() + " for " + BooksBench.money(l.amount()) + ": " + row;
        }
        check("every line of BudgetLines with something in it is a row with its figure (" + (lines.size() - none.size()) + ")", wrong.isEmpty() && lines.size() > none.size(), wrong);
        String nothing = "nothing this month: " + String.join(" · ", none);
        check("...and those with nothing in them are one line that names them (" + none.size() + ")", none.isEmpty() ? said("nothing this month").startsWith("no ") : b.words().contains(nothing), said("nothing this month"));
        String infra = "Roads, transit and ports " + BooksBench.signed(g.getEconomyManager().getInfrastructureNet()) + " a month";
        check("Infrastructure's cost is a line, EconomyManager's own figure", b.words().contains(infra), infra);
    }

    /** THE DEBT as a statement: what is owed, and the month's cost in lines that come to the budget's interest line. */
    static void debtSays() throws Exception {
        b.government("Spending");
        NationalAccounts a = na();
        List<String> cells = List.of(String.valueOf(b.at("gov.debt")).split(" \\| "));
        check("THE DEBT says what is owed, the face of all of it", figureAfter(cells, "Total face value").equals(BooksBench.money(g.getDebtManager().getAllPrincipal())), cells.toString());
        check("...its cost's first line is the coupons paid in cash", figureAfter(cells, "Coupons paid in cash").equals(BooksBench.money(a.getInterestPaidInCash())), cells.toString());
        double notCash = a.getInterestNotCash();
        String wearing = notCash > 0 ? "Discount amortisation" : "Premium amortisation";
        check("...the discount or premium wearing off is a line only when it is something, with its figure",
                BooksBench.nothing(notCash) ? !cells.contains(wearing) : figureAfter(cells, wearing).equals(BooksBench.money(notCash)), cells.toString());
        check("...and its last line is the budget's interest on the city's paper", figureAfter(cells, "Interest on the city's paper").equals(BooksBench.money(a.getInterestExpense())), cells.toString());
        check("...which the cash coupons and the wearing off come to", Math.abs(a.getInterestPaidInCash() + notCash - a.getInterestExpense()) <= SAME * Math.max(1, Math.abs(a.getInterestExpense())),
                a.getInterestPaidInCash() + " + " + notCash + " for " + a.getInterestExpense());
    }

    /** The words after one entry of a node's cells, or a note of what is missing. */
    static String figureAfter(List<String> cells, String caption) {
        int at = cells.indexOf(caption);
        return at < 0 || at + 1 >= cells.size() ? "no " + caption : cells.get(at + 1);
    }

    /** The private figures of the accounts that make GDP and its imports, by their field's names. */
    static final String[] GDP_FIELDS = {"consumptionGoods", "consumptionHousing", "investmentConstruction", "investmentInventories", "investmentValuables",
            "government", "exports", "importsFood", "importsMaterials", "importsRawMaterial", "gdp"};

    /** A figure of the accounts put as a case needs it, and the figure that stood there. */
    static double account(String field, double value) throws Exception {
        java.lang.reflect.Field f = NationalAccounts.class.getDeclaredField(field);
        f.setAccessible(true);
        double was = f.getDouble(na());
        FollowBench.fx(() -> { f.setDouble(na(), value); return null; });
        return was;
    }

    /**
     * Sectors' The economy: its four tiles are the accounts' four parts and their parts are theirs, the four come to GDP, the month's bar and
     * the imports are the accounts' too, and the two alarms stand by their conditions: construction put up is half the month's output or
     * more (EconomyPage.CONSTRUCTION_HEAVY), and net exports are below nothing.
     */
    static void theEconomy() throws Exception {
        b.economy();
        NationalAccounts a = na();
        double[] parts = {a.getConsumption(), a.getInvestment(), a.getGovernment(), a.getNetExports()};
        String[] names = {"Consumption", "Investment", "Government", "Net exports"};
        String tileText = String.valueOf(b.at("sectors.economy.tiles"));
        List<String> tiles = List.of(tileText.split(" \\| "));
        double sum = 0;
        for (int i = 0; i < parts.length; i++) {
            sum += parts[i];
            int at = tiles.indexOf(names[i]);
            String figure = i == 3 ? BooksBench.signed(parts[i]) : BooksBench.money(parts[i]);
            check("The economy's " + names[i] + " tile is the accounts'", at >= 0 && at + 1 < tiles.size() && tiles.get(at + 1).equals(figure), tiles + " for " + figure);
        }
        check("the four parts are GDP", Math.abs(sum - a.getGdp()) <= SAME * Math.max(1, Math.abs(a.getGdp())), sum + " for " + a.getGdp());
        check("...and each tile's own parts are the accounts': the shops and rent, construction and stock, exports and imports",
                tileText.contains("the shops " + BooksBench.money(a.getConsumptionGoods()) + ", rent " + BooksBench.money(a.getConsumptionHousing()))
                        && tileText.contains("construction " + BooksBench.money(a.getInvestmentConstruction()) + ", stock " + BooksBench.signed(a.getInvestmentInventories()))
                        && tileText.contains("exports " + BooksBench.money(a.getExports()) + ", imports " + BooksBench.money(a.getTotalImports())), tileText);
        String figures = String.valueOf(b.at("sectors.economy.figures")), year = String.valueOf(b.at("sectors.economy.year"));
        // GDV2: GDP shown over twelve months on screens (Jerus, 2026-12-18).
        check("the page's figure is GDP: the year's, in the year's line, and the figures give it a person", figures.contains("PER PERSON | " + ham.citybuildersim.ui.Money.moneyFull(g.getGdpPerPerson()))
                && year.contains(BooksBench.money(b.year()[0]) + " | Annual |"), figures + " / " + year);
        double onYear = a.getAnnualGrowth();
        check("...and the figures' year on the year before is the accounts' (a dash while fewer than twenty-four months are recorded)",
                Double.isNaN(onYear) ? figures.contains("NOMINAL, A YEAR | —") : figures.contains("NOMINAL, A YEAR | ") && !figures.contains("NOMINAL, A YEAR | —"),
                onYear + " in " + figures);
        check("...and the year it makes is a year of output", year.contains(BooksBench.money(b.year()[0]) + " | Annual |"), year + " for " + BooksBench.money(b.year()[0]));
        String[] called = {"consumption", "investment", "government", "net exports"};
        String bar = String.valueOf(b.at("sectors.economy.bar"));
        double less = 0;
        boolean all = true;
        for (int i = 0; i < parts.length; i++) {
            less -= Math.min(0, parts[i]);
            all &= bar.contains(called[i] + " " + BooksBench.money(parts[i]));
        }
        check("the bar's key has the four parts", all, bar);
        boolean below = less > 0;
        check(below ? "what is past the bar's mark is the parts below nothing" : "no part is below nothing, and the bar has no mark",
                bar.contains("the tick: GDP, " + BooksBench.money(a.getGdp())) == below
                        && bar.contains("Negative GDP components " + BooksBench.money(less) + " · GDP " + BooksBench.money(a.getGdp())) == below, bar);
        // The imports, by who buys them: the accounts' three lines, the biggest first, and what they come to in the head.
        String importText = String.valueOf(b.at("sectors.economy.imports"));
        List<String> rows = List.of(importText.split(" \\| "));
        String[] buyers = {"The builders' materials", "Everyone else", "The shops' food"};
        double[] bought = {a.getImportsMaterials(), a.getImportsRawMaterial(), a.getImportsFood()};
        String wrong = "";
        for (int i = 0; i < buyers.length; i++) {
            int at = rows.indexOf(buyers[i]);
            String want = BooksBench.nothing(bought[i]) ? "No activity" : BooksBench.money(bought[i]);
            if (at < 0 || at + 1 >= rows.size() || !rows.get(at + 1).equals(want)) wrong += " " + buyers[i] + " for " + want + ": " + rows;
        }
        check("who buys abroad: the builders' materials, everyone else's and the shops' food are the accounts' three imports", wrong.isEmpty(), wrong);
        check("...the biggest first", inOrder(buyers, bought, rows), rows.toString());
        check("...and the head says what the three come to", b.words().contains(BooksBench.money(a.getTotalImports()) + " of imports"), BooksBench.money(a.getTotalImports()));
        alarms();
    }

    /** Whether the buyers stand in the rows from the biggest figure down (a tie in either order). */
    static boolean inOrder(String[] buyers, double[] bought, List<String> rows) {
        double last = Double.POSITIVE_INFINITY;
        List<Integer> order = new ArrayList<>(List.of(0, 1, 2));
        order.sort((x, y) -> rows.indexOf(buyers[x]) - rows.indexOf(buyers[y]));
        for (int i : order) {
            if (bought[i] > last + SAME) return false;
            last = bought[i];
        }
        return true;
    }

    /** Four months of output made to order, each a way the two alarms are on or off; the accounts' own month put back after. */
    static void alarms() throws Exception {
        NationalAccounts a = na();
        double[] was = new double[GDP_FIELDS.length];
        for (int i = 0; i < GDP_FIELDS.length; i++) was[i] = readField(GDP_FIELDS[i]);
        // {construction, exports, imports}: the town not mostly building and selling as much as it buys, exactly on the line, a hair under it,
        // building and trading at a surplus, short of sales abroad with little built, and both together. The rest of GDP is fixed: 80 spent, 20 government.
        double line = BooksBench.CONSTRUCTION_HEAVY / (1 - BooksBench.CONSTRUCTION_HEAVY) * (80 + 20 + 10);
        double[][] cases = {{10, 50, 40}, {200, 50, 40}, {line, 50, 40}, {line - .01, 50, 40}, {10, 40, 70}, {10, 40, 40}, {200, 40, 70}};
        boolean[] seen = new boolean[4];
        String wrong = "";
        try {
            for (double[] c : cases) {
                double exports = c[1], imports = c[2];
                double[] set = {60, 20, c[0], 0, 0, 20, exports, imports / 4, imports / 2, imports / 4};
                for (int i = 0; i < set.length; i++) account(GDP_FIELDS[i], set[i]);
                double gdp = 60 + 20 + c[0] + 20 + (exports - imports);
                account("gdp", gdp);
                b.redraw();
                boolean building = a.getGdp() > 0 && a.getInvestmentConstruction() >= BooksBench.CONSTRUCTION_HEAVY * a.getGdp(), short_ = a.getNetExports() < 0;
                seen[(building ? 2 : 0) + (short_ ? 1 : 0)] = true;
                String text = String.valueOf(b.at("sectors.economy.alarms")), at = " (construction " + c[0] + " of " + gdp + ", net exports " + (exports - imports) + ")";
                if (text.contains(" · Construction") != building) wrong += " the building alarm is " + !building + at;
                else if (building && !text.contains(BooksBench.money(c[0]) + " | Monthly GDP " + BooksBench.money(gdp) + " · Construction")) wrong += " building's words" + at;
                if (text.contains("Net exports · Trade deficit") != short_) wrong += " the trade alarm is " + !short_ + at;
                else if (short_ && !(text.contains(BooksBench.money(a.getNetExports()) + " | Net exports · Trade deficit")
                        && text.contains("Materials " + BooksBench.money(a.getImportsMaterials()))
                        && text.contains("Food " + BooksBench.money(a.getImportsFood())))) wrong += " trade's words" + at;
                if (text.contains("No construction alert or trade deficit") != (!building && !short_)) wrong += " the all-well line is " + (building || short_) + at;
            }
        } finally {
            for (int i = 0; i < GDP_FIELDS.length; i++) account(GDP_FIELDS[i], was[i]);
            b.redraw();
        }
        check("fixture: months with each of the four ways the two alarms can stand (neither, trade, building, both)", seen[0] && seen[1] && seen[2] && seen[3], java.util.Arrays.toString(seen));
        check("the alarms stand by their conditions: construction at half the month's output or more, and net exports below nothing, each with its words, and neither is one line saying so", wrong.isEmpty(), wrong);
    }

    /** One of the accounts' private figures. */
    static double readField(String field) throws Exception {
        java.lang.reflect.Field f = NationalAccounts.class.getDeclaredField(field);
        f.setAccessible(true);
        return f.getDouble(na());
    }

    /** One of the two lists: its headline, its rows, its total, the Overview's head and the flow card's. */
    static void listed(String page, double total, String verb) throws Exception {
        b.government(page);
        Map<String, Double> lines = b.lines(page);
        double sum = 0, annual = b.year()[0];
        for (double v : lines.values()) sum += v;
        check(page + ": the lines come to the total", Math.abs(sum - total) <= SAME * Math.max(1, Math.abs(total)), sum + " for " + total);
        String lead = String.valueOf(b.at("gov.lead")), foot = String.valueOf(b.at("gov.total"));
        check(page + ": the headline is the total", lead.startsWith(BooksBench.money(total) + " | " + verb), lead);
        check(page + ": the rows' total is the headline", foot.contains(BooksBench.money(total)), foot);
        int rows = 0, something = 0;
        double shares = 0;
        String wrong = "";
        for (Map.Entry<String, Double> e : lines.entrySet()) {
            String row = b.at("gov.row." + e.getKey());
            if (BooksBench.nothing(e.getValue())) { if (row != null) wrong += " " + e.getKey() + " has a row for nothing"; continue; }
            something++;
            if (row == null) { wrong += " no row for " + e.getKey(); continue; }
            rows++;
            if (!List.of(row.split(" \\| ")).contains(BooksBench.money(e.getValue()))) wrong += " " + e.getKey() + ": " + row;
            double share = shareIn(row);
            shares += share;
            if (Math.abs(share - e.getValue() * 12 / annual * 100) > ROW_OFF + 1e-9) wrong += " " + e.getKey() + " is " + share + "% of GDP for " + e.getValue() * 12 / annual * 100;
        }
        check(page + ": every line with something in it is a row with its amount and its share, and no other is (" + something + ")", something > 0 && wrong.isEmpty(), wrong);
        double head = shareIn(lead);
        check(page + ": the headline's share of GDP is its rows' shares summed", Math.abs(head - shares) <= HEADLINE_OFF + rows * ROW_OFF, head + "% for " + shares + "%");
        b.government("Overview");
        String key = BooksBench.money(total) + ("Revenue".equals(page) ? " revenue" : " spending");
        check(page + ": the Overview's head says so", b.words().contains(key), key);
        String flow = BooksBench.money(na().getTotalRevenue()) + " in, " + BooksBench.money(na().getTotalExpenses()) + " out";
        String mine = "Revenue".equals(page) ? BooksBench.money(total) + " in, " : ", " + BooksBench.money(total) + " out";
        check(page + ": and its flow card's head", b.words().contains(flow) && flow.contains(mine), mine + " in " + flow);
    }

    /** Whether words stand on the page with a figure within the next two after them. */
    static boolean nextTo(String words, String figure) throws Exception {
        List<String> all = b.words();
        for (int i = 0; i < all.size(); i++) {
            if (!all.get(i).equals(words)) continue;
            for (int j = i + 1; j <= i + 2 && j < all.size(); j++) if (all.get(j).equals(figure)) return true;
        }
        return false;
    }

    /** The first line on the page that starts so. */
    static String said(String start) throws Exception {
        for (String w : b.words()) if (w.startsWith(start)) return w;
        return "no \"" + start + "\"";
    }

    /* ============================== 3. the tone ============================== */

    static void theTone() throws Exception {
        if (!runs(3)) return;
        out.println("--- 3. a deficit is never green, nor a month's surplus in a year that was a deficit ---");
        String green = "";
        int cases = 0, good = 0;
        for (double month : new double[] {-900, -5, -.0001, 0, .0001, 5, 900}) {
            for (double year : new double[] {Double.NaN, -9000, -1, 0, 1, 9000}) {
                for (int level : new int[] {0, 1, 2}) {
                    cases++;
                    boolean is = BooksBench.balanceGreen(month, year, level);
                    if (!is) continue;
                    good++;
                    if (month < 0 || year < 0 || level > 0) green += " [" + month + " in a year of " + year + " at level " + level + "]";
                }
            }
        }
        check("of " + cases + " months, years and levels, green is a surplus in a year that was not a deficit and that NEEDS YOU does not warn of (" + good + ")",
                good > 0 && green.isEmpty(), green);

        // ...and drawn: a city that stops taxing, and owes nothing (NEEDS YOU's green, which the word was written in).
        quietly(() -> FollowBench.fx(() -> {
            TaxPolicy t = g.getEconomyManager().getTaxPolicy();
            t.setProfitTaxRate(0);
            t.setSalesTaxRate(0);
            t.setWageTaxRate(0);
            t.setIncomeTaxRate(0);
            t.setPropertyTaxRate(0);
            return null;
        }));
        for (int i = 0; i < 2; i++) quietly(() -> { b.month(); return null; });
        check("fixture: the city runs a deficit", na().getBalance() < 0, String.valueOf(na().getBalance()));
        b.government("Overview");
        String style = b.styleOf("gov.verdict", "DEFICIT");
        check("DEFICIT is drawn, and not in green", style != null && !style.contains(BooksBench.GOOD), style);
        check("...and the strip over the pages says DEFICIT", b.words().contains("DEFICIT") && !b.words().contains("SURPLUS"));
        check("...and Overview with it still fits", b.faults().isEmpty(), faults());
    }

    /* ============================== 4. GDP ============================== */

    static void gdp() throws Exception {
        if (!runs(4)) return;
        out.println("--- 4. the top strip's GDP opens Sectors' The economy, and so do Government's and Finances' doors to it ---");
        b.sectors();
        b.tile("GDP");
        check("a click on the top strip's GDP opens Sectors' The economy", "showSectorMenu|The economy".equals(b.showing()), b.showing());
        check("...beside the map", b.inPanel());
        String figures = String.valueOf(b.at("sectors.economy.figures")), year = String.valueOf(b.at("sectors.economy.year"));
        // GDV2: GDP shown over twelve months on screens (Jerus, 2026-12-18).
        check("...which says the year's GDP and the year's a person", figures.contains("PER PERSON | " + ham.citybuildersim.ui.Money.moneyFull(g.getGdpPerPerson()))
                && year.contains(BooksBench.money(b.year()[0]) + " | Annual |"), figures + " / " + year);
        b.sectors();
        b.government("Overview");
        b.tile("GDP");
        check("...and from Government's own Overview", "showSectorMenu|The economy".equals(b.showing()), b.showing());
        b.government("Overview");
        boolean door = b.press("The economy");
        check("...and Government's AGAINST THE ECONOMY has its door to it", door && "showSectorMenu|The economy".equals(b.showing()), door + " " + b.showing());
        b.finances("The position", "Your rate");
        b.wide();
        door = b.press("The economy");
        check("...and so has Finances' debt against a year of output, wide", door && "showSectorMenu|The economy".equals(b.showing()), door + " " + b.showing());
        b.panel();
    }

    /* ============================== 5. one business ============================== */

    /** Today's five page names, which stay doors, and where each lands: the page of the three, and the statement of The books it lands at (null for none). */
    static final String[][] DOORS = {{"Operations", "The month", null}, {"Income", "The books", "Income"}, {"Balance sheet", "The books", "Balance sheet"},
            {"Cash & debt", "The books", "Cash & debt"}, {"Investors", "Investors", null}};

    static void oneBusiness() throws Exception {
        if (!runs(5)) return;
        out.println("--- 5. one business: three pages by their tabs, today's five names as doors, the status line on Investors alone, the four figures the model's ---");
        List<String> tabs = BooksBench.sectorPageNames();
        check("a business has three pages: The month, The books and Investors", tabs.equals(List.of("The month", "The books", "Investors")), tabs.toString());
        check("...and The books has the three old names for doors to their statement", BooksBench.sectorStatements().equals(List.of("Income", "Balance sheet", "Cash & debt")),
                BooksBench.sectorStatements().toString());
        String opens = "", mapped = "", banners = "", doors = "", pills = "", owns = "", figures = "", heads = "", month = "", books = "", views = "";
        int pages = 0, seen = 0;
        Sector sample = null, binder = null;
        for (Sector s : g.getSectors().all()) {
            SectorBooks.SectorMonth now = g.getSectorBooks().get(s), then = g.getSectorBooks().previous(s);
            // Each tab opens its page, from another page of the same business.
            for (String tab : tabs) {
                b.sector(s.key(), tab.equals(tabs.get(0)) ? tabs.get(2) : tabs.get(0), false);
                b.press(tab);
                if (!b.showing().equals("showSectorMenu|" + tab)) opens += " " + s.key() + " " + tab + " " + b.showing();
            }
            for (String[] d : DOORS) {
                b.sector(s.key(), d[0], false);
                pages++;
                String shown = b.showing();
                if (!shown.equals("showSectorMenu|" + d[1]) || (d[2] != null && !d[2].equals(b.booksAt()))) mapped += " " + s.key() + " " + d[0] + " " + shown + " " + b.booksAt();
                // ...the investors' status line is Investors', and one banner there.
                int said = b.all("sectors.investors").size();
                if (said != (d[1].equals(tabs.get(2)) ? 1 : 0)) banners += " " + s.key() + " " + d[0] + " " + said;
                // ...the tab's own words are "Investors", and a second node saying so is a second door.
                List<String> ways = b.doorsSaying("Investors");
                if (ways.size() != 1) doors += " " + s.key() + " " + d[0] + " " + ways;
                int empty = b.emptyPills();
                if (empty > 0) pills += " " + s.key() + " " + d[0] + " " + empty;
                figures += figuresOf(s, now, then, d[0]);
                if (d[1].equals(tabs.get(1)) && !now.isEmpty()) books += booksOf(s, d[2]);
                if (d[1].equals(tabs.get(0))) {
                    heads += headOf(s);
                    month += monthOf(s);
                    if (s == g.getSectors().construction()) {
                        List<String> words = b.words();
                        SectorFlow.Flow flow = SectorFlow.of(g, s);
                        check("WRD1-C 20 Construction names both capacity measures beside their figures",
                                words.contains("Plant capacity used") && words.contains(Formats.INSTANCE.count(flow.points())
                                + " building points/month · Available work points used " + pct(flow.busy())));
                        int link = words.indexOf("Sector flows · " + g.getCurrency().symbol());
                        check("WRD1-C 23 the sector flow link has a unit and no explanatory line",
                                link >= 0 && link + 1 < words.size() && words.get(link + 1).equals("Open wide"));
                    }
                    if (s instanceof ham.citybuildersim.sectors.Retail shops) {
                        List<String> words = b.words();
                        boolean ordered = shops.getWantedDemand() > 0;
                        check("WRD1-C 26 Retail distinguishes orders from grocery need",
                                words.contains("No orders at this price") == (shops.isSaleCounted() && !ordered)
                                && words.contains("All orders filled") == (shops.isSaleCounted() && ordered && shops.getProductsSold() >= shops.getWantedDemand())
                                && !words.contains("Demand met"));
                    }
                }
            }
            if (binder == null && othersLeast(s) > .02 && !buildingsOf(s).isEmpty()) binder = s;
            if (sample == null && !SectorFlow.plant(s).none() && !Double.isFinite(SectorFlow.plant(s).let()) && !buildingsOf(s).isEmpty() && !now.isEmpty()) sample = s;
            double owned = b.owned(s);
            if (Math.abs(owned - now.totalAssets()) > OWNED_OFF + SAME * Math.abs(now.totalAssets())) owns += " " + s.key() + " " + owned + " for " + now.totalAssets();
        }
        check("each tab opens its page (" + tabs.size() * g.getSectors().all().size() + ")", opens.isEmpty(), opens);
        check("today's five names are doors: Operations lands on The month, Income, Balance sheet and Cash & debt on The books at their statement, Investors on itself (" + pages + ")",
                pages > 0 && mapped.isEmpty(), mapped);
        check("the investors' status line is drawn once, on Investors, and on no other page (" + pages + ")", banners.isEmpty(), banners);
        check("the head says who it is: its name, its family, \"as on Build\" under a swatch, and the Build door", heads.isEmpty(), heads);
        check("the four figures are NET INCOME, MARGIN, CASH and DEBT, in the model's words, and RUNNING AT is not among them", figures.isEmpty(), figures);
        check("The month has the six gates as tiles, the binding one marked, a row for each building it owns, in order", month.isEmpty(), month);
        check("The books draws its Picture - the money, what it owns, the cash - and a door lands the scroll on its card", books.isEmpty(), books);
        // ...in the Statement view too, wide and beside the map; and of a business with nothing recorded, which says one line and no card.
        for (Sector s : g.getSectors().all()) {
            for (String p : List.of("Income", "Investors")) {
                b.sector(s.key(), p, true);
                for (boolean wide : new boolean[] {false, true}) {
                    if (wide) b.wide();
                    seen++;
                    int said = b.all("sectors.investors").size();
                    if (said != (p.equals("Investors") ? 1 : 0)) views += " " + s.key() + " " + p + (wide ? " wide " : " ") + said;
                }
                b.panel();
            }
        }
        check("...and on the statements, in the panel and wide (" + seen + ")", seen > 0 && views.isEmpty(), views);
        Sector retail = g.getSectors().retail();
        b.sector(retail.key(), "Investors", true);
        boolean branches = b.at("sectors.investors") != null && b.at("sectors.investors").contains("Bank branches · ");
        b.sector(retail.key(), "Investors", false);
        check("Retail's bank branches are said on both of Investors' views, or on neither",
                branches == (b.at("sectors.investors") != null && b.at("sectors.investors").contains("Bank branches · ")), b.at("sectors.investors"));
        SectorBooks.SectorMonth was = swap(retail.key(), null);
        String empty = "";
        for (String p : PAGES) {
            for (boolean wide : new boolean[] {false, true}) {
                b.sector(retail.key(), p, false);
                if (wide) b.wide();
                boolean said = b.words().stream().anyMatch(w -> w.contains("Nothing recorded yet"));
                int one = b.all("sectors.investors").size();
                if (!said || one != (p.equals("Investors") ? 1 : 0)) empty += " " + p + (wide ? " wide " : " ") + said + " " + one;
            }
            b.panel();
        }
        swap(retail.key(), was);
        check("a business with nothing recorded says so on every page, its investors' banner on Investors alone, in the panel and wide", empty.isEmpty(), empty);
        check("Investors is reached by its tab, and by no second door", doors.isEmpty(), doors);
        check("no pill holds a dash and nothing else", pills.isEmpty(), pills);
        check("what a business owns, line by line, is its total assets", owns.isEmpty(), owns);
        check("fixture: a business with a plant and a building to draw the month on (" + (sample == null ? "none" : sample.key()) + ")", sample != null);
        if (sample == null) return;
        // ...wide: the same head, figures, tiles and rows, and the figures are doors to their statement.
        b.sector(sample.key(), "Operations", false);
        b.wide();
        SectorBooks.SectorMonth sNow = g.getSectorBooks().get(sample), sThen = g.getSectorBooks().previous(sample);
        String wideFaults = headOf(sample) + figuresOf(sample, sNow, sThen, "Operations wide") + monthOf(sample);
        check(sample.label() + ": the same on the wide page", wideFaults.isEmpty(), wideFaults);
        b.panel();
        b.sector(sample.key(), "Operations", false);
        check("a figure is a door: NET INCOME opens The books at Income", b.press("NET INCOME") && b.showing().equals("showSectorMenu|The books") && "Income".equals(b.booksAt()), b.showing() + " " + b.booksAt());
        b.sector(sample.key(), "Operations", false);
        check("...CASH at Cash & debt", b.press("CASH") && b.showing().equals("showSectorMenu|The books") && "Cash & debt".equals(b.booksAt()), b.showing() + " " + b.booksAt());
        // ...and the gate that binds is lit: the road let down to half the least of the plant's other gates, on a plant that stands (the ratio is put back).
        check("fixture: a plant whose other five gates are all open enough to let the road be the least (" + (binder == null ? "none" : binder.key()) + ")", binder != null);
        if (binder == null) return;
        Sector sector = binder;
        double road = sector.getRoadRatio();
        final double down = othersLeast(sector) / 2;
        FollowBench.fx(() -> { sector.setRoadRatio(down); return null; });
        try {
            SectorFlow.Plant held = SectorFlow.plant(sector);
            b.sector(sector.key(), "Operations", false);
            List<String> ids = idsOf("sector.hold.");
            boolean roads = held.lowest() == 3 && ids.contains("sector.hold.roads.binds") && ids.stream().filter(i -> i.endsWith(".binds")).count() == 1;
            check("fixture: with the road let down below every other gate the roads bind, and their tile alone is lit", roads, held.lowest() + " " + ids);
            check("...and the line under the tiles says it and its door", BooksBench.holdsWords(sector).startsWith("Road limit")
                    && String.valueOf(b.at("sector.holds")).contains(BooksBench.holdsWords(sector)), b.at("sector.holds"));
            List<String> words = b.words();
            int flow = -1, holds = -1, builds = -1;
            for (int i = 0; i < words.size(); i++) {
                if (flow < 0 && words.get(i).startsWith("INPUTS AND OUTPUTS")) flow = i;
                if (holds < 0 && words.get(i).equals("PRODUCTION CONSTRAINTS")) holds = i;
                if (builds < 0 && words.get(i).equals("BUILDINGS")) builds = i;
            }
            check("...the month's flow, then what holds the plant, then its buildings", flow >= 0 && holds > flow && builds > holds, flow + " " + holds + " " + builds);
            check("...and the Roads door opens Infrastructure's Roads", b.press("Roads ›") && "Roads".equals(b.infrastructurePage()), b.infrastructurePage());
        } finally {
            FollowBench.fx(() -> { sector.setRoadRatio(road); return null; });
        }
        b.sector(sector.key(), "Operations", false);
        b.click("sector.building");
        check("a row of ITS BUILDINGS opens Build", !b.showing().startsWith("showSectorMenu"), b.showing());
    }

    /* ============================== 5. Investors (S5c) ============================== */

    /**
     * Investors, in the panel and wide, for every business with a month on its books: the word at the page's head with its Construction door, a row
     * for each of BuildCard.sectorBuildings() with its gate in both forms, the four figures the record's (which is the raw getters' arithmetic),
     * the ladder's marks the register's and the exchange's, and who holds it as a key that comes to the whole. A business with no share counted
     * (the young town's: a company not listed, or none that has traded) draws neither the four figures nor the ladder, and says so.
     */
    static void investors() throws Exception {
        if (!runs(5)) return;
        out.println("--- 5. Investors: the word at its head, the buildings with their gates in both forms, the four figures the record's, the ladder's marks the getters' ---");
        Exchange market = g.getExchange();
        Equity register = g.getEquity();
        BuildingManager bm = g.getBuildingManager();
        String record = "", head = "", rows = "", figs = "", ladder = "", held = "", twice = "", gone = "", fits = "", bans = "";
        int pages = 0, listed = 0, five = 0, fewer = 0, none = 0, builds = 0;
        Sector folded = null;
        // ...a book with a bid, an ask and a trade at once, which this town's has not: the first empty book is given a trade and an order a side, taken off again after.
        OrderBook.Clearing anyone = new OrderBook.Clearing() {
            @Override public double capacity(String who, OrderBook.Side side, double price) { return Double.MAX_VALUE; }
            @Override public void settle(String buyer, String seller, double quantity, double price) { }
        };
        Sector laddered = null;
        OrderBook rung = null;
        for (Sector s : g.getSectors().all()) {
            int c = Equity.indexOf(s.key());
            if (laddered != null || c < 0 || register.getShares(c) <= 0 || g.getSectorBooks().get(s).isEmpty()) continue;
            OrderBook book = market.bookOf(c);
            double at = market.fair(c);
            if (!book.bids().isEmpty() || !book.asks().isEmpty() || !(at > 0)) continue;
            final Sector chosen = s;
            FollowBench.fx(() -> {
                book.submit("a seller", OrderBook.Side.SELL, at, 1, g.getMonth(), anyone);
                book.submit("a buyer", OrderBook.Side.BUY, at, 1, g.getMonth(), anyone);
                book.submit("fixture bid", OrderBook.Side.BUY, at * .97, 1, g.getMonth(), anyone);
                book.submit("fixture ask", OrderBook.Side.SELL, at * 1.03, 1, g.getMonth(), anyone);
                return chosen;
            });
            laddered = s;
            rung = book;
        }
        for (Sector s : g.getSectors().all()) {
            SectorBooks.SectorMonth now = g.getSectorBooks().get(s);
            if (now.isEmpty()) continue;
            int company = Equity.indexOf(s.key());
            SectorBooks.Shares sh = g.getSectorBooks().shares(s.key());
            SectorBooks.ShareFigures f = SectorBooks.shareFigures(sh, now);
            boolean shares = f != null && company >= 0;
            boolean ladders = company >= 0 && register.getShares(company) > 0;
            // ...the record against the raw getters' own arithmetic.
            if (f != null) {
                double eps = now.netIncome() / sh.shares(), book = now.equity() / sh.shares();
                boolean same = f.shares() == sh.shares() && f.price() == sh.price() && f.fair() == sh.fair() && near(f.earnings(), eps) && near(f.dividend(), sh.dividend() / sh.shares())
                        && near(f.book(), book) && near(f.marketValue(), sh.outstanding() * sh.price())
                        && near(f.payout(), now.netIncome() > 0 ? now.dividendsPaid() / now.netIncome() : Double.NaN)
                        && near(f.priceToEarnings(), eps > 0 ? sh.price() / (eps * 12) : Double.NaN) && near(f.priceToBook(), book > 0 ? sh.price() / book : Double.NaN)
                        && near(f.yield(), sh.price() > 0 ? sh.dividendYear() / sh.price() : Double.NaN);
                if (!same) record += " " + s.key() + " " + f;
            }
            if (!shares) none++;
            else listed++;
            List<BuildCard.Investors> weighed = BuildCard.sectorBuildings(g, s);
            List<BuildingsTemplate> mine = new ArrayList<>();
            List<BuildCard.Investors> shown = new ArrayList<>();
            for (BuildCard.Investors inv : weighed) {
                for (BuildingsTemplate t : bm.getTemplates()) if (t.getName().equals(inv.building())) { mine.add(t); shown.add(inv); break; }
            }
            for (boolean wide : new boolean[] {false, true}) {
                b.sector(s.key(), "Investors", false);
                if (wide) b.wide();
                pages++;
                String form = " " + s.key() + (wide ? " wide" : " panel");
                List<String> words = b.words();
                int ban = words.indexOf("BORROWING BAN");
                int months = g.getEconomyManager().getBusinessDebtManager().getBlockedMonths(s.key());
                String term = months == 0 ? "None" : months + (months == 1 ? " month left" : " months left");
                if (ban < 0 || ban + 1 >= words.size() || !words.get(ban + 1).equals(term) || words.contains("CREDIT AVAILABLE")) bans += form;
                // The word first, with its door, then the buildings, then the four figures, then the share.
                String said = b.at("sectors.investors");
                String first = said == null ? null : said.split(" \\| ")[0];
                int word = first == null ? -1 : words.indexOf(first);
                int buildingsAt = indexStarting(words, "BUILDING CONSTRAINTS"), figuresAt = indexStarting(words, "EARNINGS PER SHARE"),
                        shareAt = indexStarting(words, "SHARES");
                boolean door = said != null && said.contains("Construction") && b.at("sector.construction") != null;
                boolean ordered = word >= 0 && word < buildingsAt && (!shares || buildingsAt < figuresAt && figuresAt < shareAt) && (shares || figuresAt < 0)
                        && (ladders ? buildingsAt < shareAt : shareAt < 0);
                if (!door || !ordered) head += form + " word " + word + " door " + door + " buildings " + buildingsAt + " figures " + figuresAt + " share " + shareAt;
                if (words.stream().anyMatch(w -> w.equals("SHAREHOLDERS") || w.equals("FOR ITS SHAREHOLDERS")) || words.stream().filter(w -> w.startsWith("SHARES")).count() > (ladders ? 1 : 0)) {
                    twice += form;
                }
                // A row for each building, its gate in the words of the build card, in both forms.
                List<String> got = b.all("sector.invest.row"), gates = b.all("sector.invest.gate");
                builds += shown.size();
                if (got.size() != shown.size() || gates.size() != shown.size()) rows += form + " " + got.size() + " rows and " + gates.size() + " gates for " + shown.size();
                else {
                    for (int i = 0; i < shown.size(); i++) {
                        BuildCard.Investors inv = shown.get(i);
                        BuildingsTemplate t = mine.get(i);
                        String gate = inv.own() == null ? "Eligible" : b.gateWords(inv.own());
                        String row = got.get(i);
                        if (!row.contains(t.getName()) || !row.contains(gate) || !row.contains(b.addsWords(t, inv)) || !row.contains(BooksBench.buildingCount(bm.getQuantity(t.getId()), inv.onSite()))
                                || !gates.get(i).contains(gate)) {
                            rows += form + " " + t.getName() + " [" + gate + "] in " + row;
                        }
                    }
                }
                // The four figures, the record's in the screen's words.
                String strip = b.at("sector.shares.figures");
                if (shares) {
                    List<String> want = List.of("EARNINGS PER SHARE", BooksBench.shareWords(f.earnings(), "$"), "DIVIDEND PER SHARE", BooksBench.shareWords(f.dividend(), "$"),
                            "Monthly total " + BooksBench.sectorMoney(sh.dividend()), "PRICE / EARNINGS", BooksBench.shareWords(f.priceToEarnings(), "x"),
                            "PRICE / BOOK", BooksBench.shareWords(f.priceToBook(), "x"), "Book value " + BooksBench.shareWords(f.book(), "$") + " per share");
                    String lost = "";
                    if (strip == null) lost = " none drawn";
                    else for (String w : want) if (!strip.contains(w)) lost += " \"" + w + "\"";
                    if (!lost.isEmpty()) figs += form + ":" + lost + " in " + strip;
                } else if (strip != null) figs += form + " drawn for a share not counted: " + strip;
                // The ladder: the five marks, each with the getter's figure; a mark the book has not is not drawn.
                String rungs = b.at("sector.ladder");
                if (ladders) {
                    double price = market.price(company);
                    double[] at = { market.bestBid(company) > 0 ? market.bestBid(company) : Double.NaN, market.bestAsk(company) > 0 ? market.bestAsk(company) : Double.NaN, price,
                            market.hasTraded(company) ? market.bookOf(company).lastPrice() : Double.NaN, market.fair(company) };
                    String[] name = { "bid", "ask", "quote", "last", "fair value" };
                    List<String> marks = b.ladderMarks();
                    String lost = marks.size() == 5 ? "" : " " + marks.size() + " marks";
                    int drawn = 0;
                    for (int i = 0; rungs != null && i < 5; i++) {
                        boolean on = Double.isFinite(at[i]);
                        boolean says = rungs.contains(name[i] + " " + BooksBench.unitPrice(at[i]));
                        if (on) drawn++;
                        if (on != says) lost += " " + name[i] + (on ? " missing" : " drawn for none");
                        if (marks.size() == 5 && !marks.get(i).equals(name[i] + "=" + at[i])) lost += " mark " + marks.get(i);
                    }
                    if (rungs == null) lost += " no ladder";
                    String returns = b.at("sector.share.returns");
                    String wantReturns = BooksBench.returnsWords(market.expectedReturn(company, price), market.yieldAt(register, company, price), register.boughtBackShare(company));
                    if (!wantReturns.equals(returns)) lost += " returns " + returns + " for " + wantReturns;
                    if (!wide) { if (drawn == 5) five++; else fewer++; }
                    if (!lost.isEmpty()) ladder += form + ":" + lost + " in " + rungs;
                    // ...who holds it, as one bar's key that comes to the whole.
                    String key = b.at("sector.share.held");
                    double sum = 0;
                    int parts = 0;
                    if (key != null) {
                        java.util.regex.Matcher m = Pattern.compile("(\\d+(?:\\.\\d+)?)%").matcher(key);
                        while (m.find()) { sum += Double.parseDouble(m.group(1)); parts++; }
                    }
                    if (parts != 3 || Math.abs(sum - 100) > 1.5 || key == null || !key.contains("households") || !key.contains("abroad") || !key.contains("desk")) held += form + " " + parts + " parts " + sum + " in " + key;
                    if (folded == null && wide == false) folded = s;
                } else if (rungs != null || b.at("sector.share.held") != null) gone += form + " ladder drawn with no shares";
                // ...the page with a bid, an ask and a trade on it fits, folded and with its folds open: nothing past the page, no words over words.
                if (s == laddered) {
                    List<String> shut = b.faults();
                    b.openFolds(FOLDS);
                    List<String> open = b.faults();
                    if (b.words().stream().anyMatch(w -> w.contains("Order book ▾"))) b.press("Order book");
                    if (!shut.isEmpty() || !open.isEmpty()) fits += form + " " + shut.subList(0, Math.min(FAULTS_SHOWN, shut.size())) + " open " + open.subList(0, Math.min(FAULTS_SHOWN, open.size()));
                }
                if (wide) b.panel();
            }
        }
        final OrderBook given = rung;
        if (given != null) FollowBench.fx(() -> { given.withdraw("fixture bid"); given.withdraw("fixture ask"); return null; });
        check("fixture: businesses with a month on their books (" + pages / 2 + "), their shares counted for " + listed + " and not for " + none, pages > 0);
        check("fixture: a share whose book has a bid, an ask and a trade at once draws all five marks (" + (laddered == null ? "no empty book to give them" : laddered.key()) + ")",
                laddered == null || five > 0, five + " with all five");
        check("the record is the raw getters' arithmetic: earnings, dividend, payout, book, price to earnings, price to book, yield, market value (" + listed + ")", record.isEmpty(), record);
        check("the investors' word is the page's head with its Construction door, then the buildings, the four figures, the share (" + pages + ")", head.isEmpty(), head);
        check("WRD1-C 4 Investors shows only the borrowing ban and its duration in both forms", bans.isEmpty(), bans);
        check("a row for each building the investors weigh (" + builds + "), its name, how many stand, what it adds and its gate in the build card's words, in both forms", rows.isEmpty(), rows);
        check("the four figures are the record's, in the words the screen says them in; a share not counted draws none (" + listed + " of " + (listed + none) + ")", figs.isEmpty(), figs);
        check("the ladder has its five marks, each the register's and the exchange's own figure, and the return, yield and buy-back line (" + five + " with all five, " + fewer + " with fewer)", ladder.isEmpty(), ladder);
        check("who holds it is one key of three parts that comes to the whole", held.isEmpty(), held);
        check("the page with all five marks on its ladder fits in the panel and wide, folded and with its folds open", fits.isEmpty(), fits);
        check("its owners' card and the old shareholders' card are not drawn a second time; no ladder without shares", twice.isEmpty() && gone.isEmpty(), twice + gone);
        out.println("  (this fixture: " + five + " ladders with all five marks, " + fewer + " with a mark the book has not: the young town's books rest no orders, so the one it was given is " + (laddered == null ? "none" : laddered.key()) + ")");
        if (folded == null) return;
        // The fold: Order book opens the order book's rows and the share's history in place, in both forms, and closes again.
        String fold = "";
        for (boolean wide : new boolean[] {false, true}) {
            b.sector(folded.key(), "Investors", false);
            if (wide) b.wide();
            boolean opened = b.press("Order book");
            List<String> words = b.words();
            boolean book = words.stream().anyMatch(w -> w.contains("highest bids") || w.contains("No bids")) && words.stream().anyMatch(w -> w.contains("lowest asks") || w.contains("No asks"))
                    && words.stream().anyMatch(w -> w.equals("QUOTE")) && words.stream().anyMatch(w -> w.contains("Order book ▾"));
            boolean closed = b.press("Order book") && b.words().stream().noneMatch(w -> w.equals("QUOTE") || w.contains("highest bids") || w.contains("lowest asks"));
            if (!opened || !book || !closed) fold += " " + folded.key() + (wide ? " wide " : " panel ") + opened + " " + book + " " + closed;
            if (wide) b.panel();
        }
        check("Order book opens the strip of figures, the order book and the history in place, and closes again (" + folded.key() + ")", fold.isEmpty(), fold);
        b.sector(folded.key(), "Investors", false);
        check("the Construction door opens Build's construction page", b.press("Construction") && b.showing().startsWith("showConstruction"), b.showing());
    }

    /** Two figures are the same to rounding, or both nothing (NaN). */
    static boolean near(double a, double c) { return Double.isNaN(a) ? Double.isNaN(c) : Math.abs(a - c) <= SAME * (1 + Math.abs(c)); }

    /** The first line of words that starts so, or -1. */
    static int indexStarting(List<String> words, String start) {
        for (int i = 0; i < words.size(); i++) if (words.get(i).startsWith(start)) return i;
        return -1;
    }

    /** The least of a plant's gates other than the roads' (the road is the fourth of the six); 0 for a business with no plant standing, and for the landlords, whose ring is their homes let. */
    static double othersLeast(Sector s) {
        SectorFlow.Plant p = SectorFlow.plant(s);
        if (p.none() || Double.isFinite(p.let())) return 0;
        double least = Double.POSITIVE_INFINITY;
        for (int i = 0; i < p.ratios().length; i++) if (i != 3) least = Math.min(least, p.ratios()[i]);
        return least;
    }

    /** The building templates a business owns, as the model says it (Sectors.ownerOf()), in the catalogue's order. */
    static List<BuildingsTemplate> buildingsOf(Sector s) {
        List<BuildingsTemplate> mine = new ArrayList<>();
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (g.getSectors().ownerOf(t) == s) mine.add(t);
        return mine;
    }

    /** What is wrong with the four figures on the page on show for a business, in the getters' words (empty when nothing is). */
    static String figuresOf(Sector s, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, String page) throws Exception {
        String f = b.at("sector.figures");
        if (f == null) return " " + s.key() + " " + page + ": no figures";
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        List<String> want = List.of(BooksBench.sectorMoney(now.netIncome()), BooksBench.keptNote(now, then), BooksBench.marginWords(now.margin()), BooksBench.marginNote(),
                BooksBench.sectorMoney(now.cash()), BooksBench.cashNote(now), BooksBench.owesFigure(now),
                BooksBench.owesNote(credit.isBorrowingBlocked(s.key()), credit.getBlockedMonths(s.key()), credit.getRate(s.key())));
        String lost = "";
        for (String w : want) if (!f.contains(w)) lost += " \"" + w + "\"";
        for (String label : List.of("NET INCOME", "MARGIN", "CASH", "DEBT")) if (!f.contains(label)) lost += " " + label;
        for (String gone : List.of("RUNNING AT", "UTILISATION", "HANDED OVER")) if (f.contains(gone)) lost += " (still says " + gone + ")";
        if (Pattern.compile("\\bLET\\b").matcher(f).find()) lost += " (still says LET)";
        return lost.isEmpty() ? "" : " " + s.key() + " " + page + ":" + lost + " in " + f;
    }

    /** What is wrong with a business's head on the page on show: its name, its family where it has one, the group "as on Build" and the Build door. */
    static String headOf(Sector s) throws Exception {
        String cat = BuildCard.categoryOf(g, s), group = BuildCard.groupOf(g, s);
        boolean family = cat != null && !cat.equalsIgnoreCase(s.label());
        String on = group != null ? group : cat, name = b.at("sector.name"), kin = b.at("sector.family"), who = b.at("sector.who");
        String bad = "";
        if (name == null || !name.contains(s.label())) bad += " its name " + name;
        if (family != (kin != null) || (family && !kin.contains(cat))) bad += " its family " + kin + " for " + cat;
        if (who == null || (on != null && !who.contains(on + " · Build"))) bad += " who it is " + who + " for " + on;
        if (cat != null && b.words().stream().noneMatch(w -> w.contains("Build · " + cat))) bad += " no Build door to " + cat;
        return bad.isEmpty() ? "" : " " + s.key() + ":" + bad;
    }

    /** What is wrong with The month's six tiles and its building rows on the page on show for a business. */
    static String monthOf(Sector s) throws Exception {
        SectorFlow.Plant p = SectorFlow.plant(s);
        List<String> want = new ArrayList<>();
        if (!p.none() && !Double.isFinite(p.let())) {
            int low = p.lowest();
            boolean binds = low >= 0 && p.ratios()[low] < SectorsView.GATE_SAID;
            for (int i = 0; i < SectorFlow.THROTTLES.length; i++) want.add("sector.hold." + SectorFlow.THROTTLES[i] + (binds && i == low ? ".binds" : ""));
        }
        String bad = "";
        List<String> have = idsOf("sector.hold.");
        if (!have.equals(want)) bad += " tiles " + have + " for " + want;
        if (!want.isEmpty() && !String.valueOf(b.at("sector.holds")).contains(BooksBench.holdsWords(s))) bad += " line " + b.at("sector.holds");
        List<BuildingsTemplate> mine = buildingsOf(s);
        List<String> rows = new ArrayList<>();
        for (String line : b.all("sector.building")) if (line.startsWith("sector.building | ")) rows.add(line);
        if (rows.size() != mine.size()) bad += " rows " + rows.size() + " for " + mine.size();
        else for (int i = 0; i < mine.size(); i++) {
            BuildingsTemplate t = mine.get(i);
            BuildingsStacks stack = g.getBuildingManager().getStack(t);
            String count = BooksBench.buildingCount(g.getBuildingManager().getQuantity(t.getId()), stack == null ? 0 : stack.getUnderConstruction());
            String added = b.valueAddedWords(t);
            if (!rows.get(i).contains(t.getName()) || !rows.get(i).contains(count) || (added != null && !rows.get(i).contains(added))
                    || (added == null && rows.get(i).contains("Value added"))) bad += " row " + rows.get(i) + " for " + t.getName() + " " + count + " " + added;
        }
        return bad.isEmpty() ? "" : " " + s.key() + ":" + bad;
    }


    /** What is wrong with The books on the page on show, in the Picture: its three cards in their order, and the scroll landed where the door said. */
    static String booksOf(Sector s, String landed) throws Exception {
        List<String> want = List.of("sector.books.picture", "sector.books.money", "sector.books.owns", "sector.books.cash");
        List<String> have = idsOf("sector.books.");
        String at = b.booksLanded();
        boolean placed = landed == null || landed.equals(at);
        return have.equals(want) && placed ? "" : " " + s.key() + " " + landed + ": " + have + " for " + want + ", scroll at " + at;
    }

    /* ============================== 6. the Statement view carries every line ============================== */

    /** Sections 6 and 7 on one city: the Statement view's lines (6), then the Picture (7). */
    static void books(String city) throws Exception {
        statements(city);
        thePicture(city);
    }

    /** Whether a row's parts, as drawn, say its label, then this month's figure and then last month's. */
    static boolean says(List<String> parts, String label, String now, String then) {
        int at = parts.indexOf(label);
        if (at < 0) return false;
        List<String> rest = parts.subList(at + 1, parts.size());
        int n = rest.indexOf(now);
        return n >= 0 && (then == null || rest.subList(n + 1, rest.size()).contains(then));
    }

    /** What is missing on the page from the four statements of a business: every row that is shown() and not left off, under its label with the figures StatementView writes. */
    static String linesOf(Sector s, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, int[] count) throws Exception {
        SectorBooks books = g.getSectorBooks();
        SectorStatements.Table income = SectorStatements.income(s.statementFormat(), now, then, books.debt(s.key()));
        SectorStatements.Table sheet = SectorStatements.sheet(now, then, books.debt(s.key()), books.debtBefore(s.key()));
        SectorStatements.Table cash = SectorStatements.cashFlow(now, then), equity = SectorStatements.equity(now, then);
        String bad = "";
        double cover = SectorStatements.interestCover(income);
        if (Double.isFinite(cover)) {
            String name = cover < 1 ? "Interest cover · Shortfall" : "Interest cover";
            if (java.util.Collections.frequency(b.words(), name) != 2) bad += " WRD1-C 19 " + s.key() + " expected " + name + " on both ratios";
        }
        for (SectorStatements.Table t : equity == null ? List.of(income, sheet, cash) : List.of(income, sheet, cash, equity)) {
            Formats.Unit unit = SectorStatements.unit(t);
            for (SectorStatements.Row r : t.rows()) {
                if (!r.shown() || BooksBench.leftOff(r, t)) continue;
                count[0]++;
                List<List<String>> on = b.rowsSaying(r.label());
                String nowFigure = BooksBench.figureOf(r.now(), unit);
                String thenFigure = t == equity ? null : BooksBench.figureOf(t.thenKnown() ? r.then() : Double.NaN, unit);
                boolean found = false;
                for (List<String> parts : on) found |= r.kind() == SectorStatements.Kind.HEAD || says(parts, r.label(), nowFigure, thenFigure);
                if (!found) bad += " " + s.key() + " " + t.title() + " / " + r.label() + " " + nowFigure + " " + thenFigure + " in " + on;
            }
        }
        // ...and the sheet balances on its face: assets are liabilities and equity, as the model's own check says.
        double assets = sheet.now(SectorStatements.TOTAL_ASSETS), claims = sheet.now(SectorStatements.TOTAL_CLAIMS);
        if (Math.abs(assets - claims) > SAME * Math.max(1, Math.abs(assets))) bad += " " + s.key() + " the sheet: assets " + assets + " against " + claims;
        return bad;
    }

    static void statements(String city) throws Exception {
        if (!runs(6)) return;
        out.println("--- 6. the Statement view carries every line of the four statements, " + city + ", in the panel and wide ---");
        String bad = "", fits = "", chips = "";
        int[] count = {0};
        int pages = 0;
        for (boolean wide : new boolean[] {false, true}) {
            for (Sector s : g.getSectors().all()) {
                SectorBooks.SectorMonth now = g.getSectorBooks().get(s), then = g.getSectorBooks().previous(s);
                if (now.isEmpty() || SectorFlow.plant(s).none()) continue;
                b.sector(s.key(), "The books", true);
                if (wide) b.wide();
                pages++;
                fits += (wide ? over(s.key() + " statement folded") : faultsOf(s.key() + " statement folded"));
                // ...the cash flows and the changes in equity open in place (a fold each), and every note too.
                int folds = b.openFolds(FOLDS);
                bad += linesOf(s, now, then, count);
                fits += (wide ? over(s.key() + " statement open " + folds) : faultsOf(s.key() + " statement open " + folds));
                List<String> chipWords = BooksBench.statementChips();
                for (int c = 0; c < chipWords.size(); c++) if (!b.chip(chipWords.get(c)) || !BooksBench.chipTargets().get(c).equals(b.booksLanded())) chips += " " + s.key() + " " + chipWords.get(c) + " " + b.booksLanded();
                if (wide) b.panel();
            }
        }
        check("fixture: businesses with a plant and a month on their books, in two forms, and rows on their statements (" + pages + " pages, " + count[0] + " rows)", pages > 0 && count[0] > 0);
        check(city + ": every shown row of profit or loss, financial position, cash flows and changes in equity is on its page under its label with this month's and last month's figure, and the sheet balances",
                bad.isEmpty(), bad);
        check(city + ": a chip to each of the four statements and the notes, each landing the scroll on its own", chips.isEmpty(), chips);
        check(city + ": the Statement view fits, folded and open: nothing past its page, cut or over another", fits.isEmpty(), fits);
    }

    /* ============================== 7. the Picture ============================== */

    static boolean near(double a, double b, double of) { return Math.abs(a - b) <= 1e-6 * Math.max(1, Math.abs(of)) + ham.citybuildersim.Sankey.Unit.MONEY.tolerance; }

    static void thePicture(String city) throws Exception {
        if (!runs(7)) return;
        out.println("--- 7. the Picture: the Sankey's revenue, costs and profit are the statement's rows, every band's door opens its statement, the two cards' figures the model's, " + city + " ---");
        String nodes = "", doors = "", cards = "", fits = "", switches = "", margins = "";
        int pages = 0, bands = 0, footed = 0, switched = 0;
        for (boolean wide : new boolean[] {false, true}) {
            for (Sector s : g.getSectors().all()) {
                SectorBooks.SectorMonth now = g.getSectorBooks().get(s), then = g.getSectorBooks().previous(s);
                if (now.isEmpty() || SectorFlow.plant(s).none()) continue;
                SectorBooks books = g.getSectorBooks();
                SectorStatements.Table inc = SectorStatements.income(s.statementFormat(), now, then, books.debt(s.key()));
                b.sector(s.key(), "The books", false);
                if (wide) b.wide();
                pages++;
                fits += wide ? over(s.key() + " Picture") : faultsOf(s.key() + " Picture");
                ham.citybuildersim.Sankey k = b.sankey();
                if (!wide) {
                    // ...the Sankey's nodes are the statement's rows (the revenue a refund and the coupon abroad are sources too).
                    SectorFlow.Flow flow = SectorFlow.of(g, s);
                    ham.citybuildersim.Sankey model = SectorStatements.sankey(s.statementFormat(), now, then, books.debt(s.key()), flow);
                    // ...where the flow's sales foot to the statement's revenue line (SankeyCheck's premise): the nodes then are the rows.
                    boolean foots = Math.abs(flow.revenueMoney() - inc.now(SectorStatements.REVENUE)) <= ham.citybuildersim.Sankey.Unit.MONEY.tolerance;
                    if (foots) footed++;
                    if (k == null || !model.nodes().equals(k.nodes())) nodes += " " + s.key() + " the page's Sankey is not the model's";
                    // ...what the bands into the revenue node come to (a loss's closing band is not one) is the revenue line, the rows that are money in (a refunded sales tax, the coupon abroad, a cost paid back) and a sale paid back, which is out.
                    double expected = inc.now(SectorStatements.REVENUE) + Math.max(0, inc.now(SectorStatements.SALES_TAX)) + Math.max(0, inc.now(SectorStatements.FOREIGN_INCOME));
                    for (String id : List.of(SectorStatements.INPUTS, SectorStatements.PAYROLL, SectorStatements.ELECTRICITY, SectorStatements.WATER, SectorStatements.MAINTENANCE,
                            SectorStatements.PROPERTY_TAX, SectorStatements.INTEREST, SectorStatements.BORROWING_COSTS, SectorStatements.TAX)) {
                        SectorStatements.Row r = inc.row(id);
                        if (r != null && r.shown() && Double.isFinite(r.now()) && r.now() > 0) expected += r.now();
                    }
                    double soldBack = 0;
                    for (ham.citybuildersim.Sankey.Link l : model.links()) if (l.from().equals(SectorStatements.BOOKS_REVENUE) && l.to().startsWith("sold-back:")) soldBack += l.amount();
                    double into = -soldBack;
                    for (ham.citybuildersim.Sankey.Link l : model.links()) if (l.to().equals(SectorStatements.BOOKS_REVENUE) && l.kind() != ham.citybuildersim.Sankey.Kind.CLOSING) into += l.amount();
                    if (foots && model.node(SectorStatements.BOOKS_REVENUE) != null && !near(into, expected, expected)) nodes += " " + s.key() + " revenue " + into + " for the rows " + expected;
                    for (String id : List.of(SectorStatements.SALES_TAX, SectorStatements.INPUTS, SectorStatements.PAYROLL, SectorStatements.ELECTRICITY, SectorStatements.WATER,
                            SectorStatements.MAINTENANCE, SectorStatements.PROPERTY_TAX, SectorStatements.INTEREST, SectorStatements.BORROWING_COSTS, SectorStatements.TAX)) {
                        ham.citybuildersim.Sankey.Node n = model.node(SectorStatements.BOOKS_COST + id);
                        SectorStatements.Row r = inc.row(id);
                        if (foots && n != null && r != null && r.now() < 0 && !near(model.value(n.key()), -r.now(), r.now())) nodes += " " + s.key() + " " + id + " " + model.value(n.key()) + " for " + r.now();
                    }
                    double profit = inc.now(SectorStatements.PROFIT);
                    double margin = SectorStatements.of(profit, now.revenue());
                    if (Double.isFinite(margin) && now.revenue() > 0) {
                        String value = String.format("%s %.1f%% of revenue", margin >= 0 ? "Profit" : "Loss", Math.abs(margin) * 100);
                        if (!String.valueOf(b.at("sector.books.money")).contains(value)) margins += " " + s.key() + " lacks " + value;
                    }
                    String key = profit >= 0 ? SectorStatements.BOOKS_PROFIT : SectorStatements.BOOKS_LOSS;
                    if (foots && model.node(key) != null && !near(model.value(key), Math.abs(profit), profit)) nodes += " " + s.key() + " profit " + model.value(key) + " for " + profit;
                    // ...every band's door opens the Statement view at its statement.
                    java.util.Set<String> seen = new java.util.LinkedHashSet<>();
                    if (k != null) for (ham.citybuildersim.Sankey.Node n : k.nodes()) if (n.door() != null) seen.add(n.door());
                    for (String door : seen) {
                        bands++;
                        boolean cash = door.startsWith(SectorStatements.DOOR_CASH);
                        b.door(door);
                        if (!b.statementOn() || !(cash ? "Cash & debt" : "Income").equals(b.booksLanded())) doors += " " + s.key() + " " + door + " " + b.statementOn() + " " + b.booksLanded();
                        b.sector(s.key(), "The books", false);
                    }
                }
                // ...the two cards say the model's figures.
                String owns = String.valueOf(b.at("sector.books.owns")), cash = String.valueOf(b.at("sector.books.cash"));
                double roe = SectorStatements.returnOnEquity(now, then), dte = SectorStatements.debtToEquity(now);
                SectorStatements.Table flows = SectorStatements.cashFlow(now, then);
                double days = SectorStatements.daysOfCash(now);
                String[] wants = { Double.isFinite(roe) ? BooksBench.pctWords(roe) : "—", Double.isFinite(dte) ? String.format("%.2f", dte) : "—" };
                for (String w : wants) if (!owns.contains(w)) cards += " " + s.key() + " owns lacks " + w;
                if (!owns.contains(BooksBench.money(now.totalAssets()))) cards += " " + s.key() + " owns lacks " + BooksBench.money(now.totalAssets());
                for (String w : new String[] { BooksBench.money(flows.now(SectorStatements.FREE_CASH)), BooksBench.money(SectorStatements.paidToOwners(now)),
                        Double.isFinite(days) ? String.format("%,.0f days", days) : "—", BooksBench.money(now.cash()) }) {
                    if (!cash.contains(w)) cards += " " + s.key() + " cash lacks " + w;
                }
                // ...the switch says the Picture's word (UX22's, as the bank's Its books), and Investors' its Summary, in both views, on one business a form.
                if (switched < (wide ? 2 : 1)) {
                    switched++;
                    for (boolean statement : new boolean[] {false, true}) {
                        for (String p : List.of("The books", "Investors")) {
                            b.sector(s.key(), p, statement);
                            if (wide) b.wide();
                            String want = p.equals("The books") ? BooksBench.PICTURE : BooksBench.SUMMARY, said = b.switchFirst();
                            if (!want.equals(said)) switches += " " + s.key() + (wide ? " wide " : " ") + p + (statement ? " statement" : "") + " says " + said;
                        }
                    }
                    b.sector(s.key(), "The books", false);
                }
                if (wide) b.panel();
            }
        }
        check("fixture: businesses with a plant and a month on their books, bands with a door, and businesses whose flow foots to the revenue line (" + pages + " pages, " + bands + " doors, " + footed + " footing)", pages > 0 && bands > 0 && footed > 0);
        check(city + ": the Picture's Sankey is the model's, its revenue, costs and profit nodes the statement's rows", nodes.isEmpty(), nodes);
        check("WRD1-C 9 the income card shows profit or loss as a percentage of revenue in " + city, margins.isEmpty(), margins);
        check(city + ": every band's door opens the Statement view and lands on its statement", doors.isEmpty(), doors);
        check(city + ": the sheet card and the cash card say the model's figures", cards.isEmpty(), cards);
        check(city + ": the Picture has no words over others, none cut and none past a card, in the panel and wide", fits.isEmpty(), fits);
        check(city + ": The books' switch reads " + BooksBench.PICTURE + " | Statement and Investors' " + BooksBench.SUMMARY + " | Statement, in the panel and wide, in both views (" + switched + " businesses)", switched == 2 && switches.isEmpty(), switches);
    }

    /* ============================== 6. it fits ============================== */

    static void itFits() throws Exception {
        if (!runs(9)) return;
        out.println("--- 9. in the panel nothing past its page or its card, nothing cut, nothing over another, folded and open ---");
        check("the pages walked are the tab's own three (Output left for Sectors' The economy)", GOV_PAGES.equals(BooksBench.govPages()), BooksBench.govPages().toString());
        for (String p : GOV_PAGES) {
            b.government(p);
            fits("Government's " + p);
            int folds = b.openFolds(FOLDS);
            if (folds > 0) fits("Government's " + p + " with its " + folds + " folds open");
        }
        b.economy();
        fits("Sectors' The economy");
        int econ = b.openFolds(FOLDS);
        if (econ > 0) fits("Sectors' The economy with its " + econ + " folds open");
        b.wide();
        String wideBad = over("Sectors' The economy");
        check("Sectors' The economy fits wide: no words over others, none cut, none past a card", wideBad.isEmpty(), wideBad);
        b.panel();
        b.sectors();
        fits("the list");
        for (SectorsView.Order o : SectorsView.Order.values()) {
            b.sectorsOrder(o);
            fits("the list, sorted " + o);
        }
        b.sectorsOrder(SectorsView.Order.FAMILY);
        b.press(BooksBench.sectorTabs().get(2));
        check("chain fit: By stage opens by its chip", b.press("By stage") && b.chainViewsPicked().equals(List.of("By stage")), b.chainViewsPicked().toString());
        b.panel();
        fits("the chain, By stage");
        b.press(BooksBench.sectorTabs().get(1));
        for (Sector s : g.getSectors().all()) {
            String bad = "";
            int pages = 0, folds = 0;
            for (String p : List.of("Operations", "The books", "Investors")) {
                for (boolean statement : new boolean[] {false, true}) {
                    if (statement && "Operations".equals(p)) continue;
                    b.sector(s.key(), p, statement);
                    pages++;
                    bad += faultsOf(p + (statement ? " statement" : ""));
                    int opened = b.openFolds(FOLDS);
                    folds += opened;
                    if (opened > 0) bad += faultsOf(p + (statement ? " statement" : "") + " open");
                }
            }
            check(s.label() + ": its " + pages + " pages, folded and with " + folds + " folds open", bad.isEmpty(), bad);
        }
        Sector freight = g.getSectors().byKey("freight");
        if (freight != null) {
            b.sector("freight", "Operations", false);
            for (FreightView.Division d : FreightView.Division.values()) {
                b.division(d.label());
                fits("Freight's " + d.label());
            }
        }
    }

    static void fits(String what) throws Exception {
        check(what + " fits" + (b.inPanel() ? "" : " (not in the panel)"), b.inPanel() && b.faults().isEmpty(), faults());
    }

    static String faultsOf(String page) throws Exception {
        List<String> f = b.faults();
        String in = b.inPanel() ? "" : " " + page + " is not in the panel";
        return in + (f.isEmpty() ? "" : " {" + page + ": " + f.size() + ": " + String.join("; ", f.subList(0, Math.min(FAULTS_SHOWN, f.size()))) + "}");
    }

    static String faults() throws Exception {
        List<String> f = b.faults();
        return f.size() + " faults: " + String.join("; ", f.subList(0, Math.min(FAULTS_SHOWN, f.size())));
    }

    /* ============================== 7. wide ============================== */

    static void wide() throws Exception {
        if (!runs(10)) return;
        out.println("--- 10. wide: Investors with a piece to fit, and The books' Picture, have no words over others ---");
        int pills = 0, unfit = 0;
        String bad = "";
        for (Sector s : g.getSectors().all()) {
            boolean unfitted = FollowBench.fx(() -> {
                boolean any = false;
                for (BuildingsTemplate t : g.getBuildingManager().getTemplatesBySector(s.key())) {
                    BuildingsStacks st = g.getBuildingManager().getStack(t);
                    if (st == null || st.getQuantity() == 0 || t.getEquipment().isEmpty()) continue;
                    for (Equipment piece : t.getEquipment()) st.setUnfitted(piece.getId(), st.getQuantity());
                    any = true;
                }
                return any;
            });
            b.sector(s.key(), "Investors", false);
            b.wide();
            if (unfitted) {
                boolean drawn = false;
                for (String w : b.words()) drawn |= w.startsWith("Fit ");
                unfit++;
                if (drawn) pills++;
            }
            bad += over(s.key() + " Investors");
            b.sector(s.key(), "The books", false);
            b.wide();
            bad += over(s.key() + " The books");
        }
        check("fixture: pages with a piece to fit and its pill drawn (" + pills + " of " + unfit + " businesses with a piece unfitted)", pills >= 2, String.valueOf(pills));
        check("no words over others, none cut and none past a card, on either page of any business, wide", bad.isEmpty(), bad);
        b.panel();
        String narrow = "";
        for (Sector s : g.getSectors().all()) {
            b.sector(s.key(), "Investors", false);
            narrow += faultsOf(s.key());
        }
        check("...nor in the panel with the pieces to fit", narrow.isEmpty(), narrow);
    }

    static String over(String page) throws Exception {
        String in = b.inPanel() ? " " + page + " is not wide" : "";
        List<String> f = new ArrayList<>(b.faults());
        return in + (f.isEmpty() ? "" : " {" + page + ": " + f.size() + ": " + String.join("; ", f.subList(0, Math.min(FAULTS_SHOWN, f.size()))) + "}");
    }

    /* ============================== 8. a draw ============================== */

    static void aDraw() throws Exception {
        if (!runs(8)) return;
        out.println("--- 8. Revenue's assessed claims are a player's fold, and no line of the developer's ---");
        FollowBench.fx(() -> { na().setCapitalTaxClaims(0, 0, 0, 0); return null; });
        claims("nothing assessed", na().getCustodyDisclosures()[6] != 0);
        FollowBench.fx(() -> { na().setCapitalTaxClaims(40, 25, 3, 2); return null; });
        claims("a gain assessed and not all of it paid", true);
        b.openFolds(FOLDS);
        for (double v : new double[] {40, 25, 3, 2}) check("...and the fold says " + BooksBench.money(v), b.words().contains(BooksBench.money(v)));
        check("...and fits", b.faults().isEmpty(), faults());
    }

    static void claims(String when, boolean fold) throws Exception {
        b.government("Revenue");
        boolean debug = false;
        for (String w : b.words()) debug |= w.startsWith("Capital gains: assessed") || w.contains("noncash");
        check(when + ": no developer's line stands on Revenue", !debug);
        check(when + ": the claims are " + (fold ? "behind a fold" : "not drawn"), (foldSaying("Tax claims and unclaimed assets") != null) == fold, foldSaying("Tax claims and unclaimed assets"));
    }

    static String foldSaying(String word) throws Exception {
        for (String w : b.words()) if ((w.contains("▸") || w.contains("▾")) && w.contains(word)) return w;
        return null;
    }
}
