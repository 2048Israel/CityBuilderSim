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
 *   1. THE LIST: a row a business, those losing money first and the worst of them at the top, in red; the rest in Build's
 *      market order; those with nothing standing on one line that opens; what a plant runs at in the size a player reads;
 *      and KEPT the sum of every business's.
 *   2. THE GOVERNMENT'S HEADLINES ARE THEIR ROWS': Revenue's and Spending's headline, the total under their rows, the
 *      ring's centre and the Overview's bar are getTotalRevenue() and getTotalExpenses() and the rows' sum, and a
 *      headline's share of GDP is its rows' shares summed; the balance is revenue less spending and the gains the books carry, each on a line; EARNED
 *      and its steps are the balance and the balance and its steps are BANKED; TAX TAKE is the last twelve months' on
 *      every page that says it; OWED is the debt card's; the output's four parts are GDP.
 *   3. A DEFICIT IS NEVER GREEN, nor a month's surplus in a year that was a deficit: every balance and level NEEDS YOU
 *      has, and a city that stops taxing.
 *   4. GDP FROM ANYWHERE: the top strip's GDP opens Government's Output, whose figure it is.
 *   5. ONE BUSINESS: its investors' banner once on every page, its Investors page opened by its tab alone, what it owns
 *      its total assets, and no pill with nothing in it - with a plant and without one.
 *   6. IT FITS: in the panel nothing past the page or its card, no words cut, no words over words, on every page of the
 *      two tabs, every business's, its statements' and Freight's divisions', folded and with every fold open.
 *   7. ...and WIDE, where the audit found them: Investors with a piece to fit (the pill was over VALUE ADDED), and Cash &
 *      debt's gauge (its labels met).
 *   8. A DRAW LEAVES THE PAGE: Revenue's assessed claims are in a fold a player opens, and no line of the developer's.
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

    static final List<String> GOV_PAGES = List.of("Overview", "Revenue", "Spending", "Output");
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
            town();
            theList();
            stocked();
            theHeadlines();
            theTone();
            gdp();
            oneBusiness();
            itFits();
            wide();
            aDraw();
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
        rows("stocked");
        redOf("stocked");
        check("stocked: the line for those with nothing built is drawn only while there are some",
                (b.at("sectors.nothing") == null) == b.ranked().get(2).isEmpty(), b.at("sectors.nothing"));
    }

    static NationalAccounts na() { return g.getEconomyManager().getNationalAccounts(); }

    /* ============================== 1. the list ============================== */

    static void theList() throws Exception {
        if (!runs(1)) return;
        out.println("--- 1. the list: a row a business, the losing first and in red, nothing built on one line, the reason at reading size ---");
        b.sectors();
        check("the list opens in the panel", b.inPanel() && b.showing().startsWith("showSectorMenu"), b.showing());
        List<List<String>> ranked = b.ranked();
        check("fixture: businesses losing money, businesses that are not, and businesses with nothing built",
                ranked.get(0).size() >= 2 && ranked.get(1).size() >= 2 && ranked.get(2).size() >= 2, ranked.toString());
        rows("as it stands");
        redOf("as it stands");
        List<String> bare = ranked.get(2);
        String standing = "";
        for (String k : bare) if (g.getSectors().byKey(k).buildingsStanding() > 0) standing += " " + k;
        check("no business with a building standing is folded", standing.isEmpty(), standing);
        check("the businesses with nothing built are one line that counts them, and says what they kept",
                b.at("sectors.nothing") != null && b.at("sectors.nothing").endsWith(BooksBench.nothingWords(bare.size(), keptBy(bare))), b.at("sectors.nothing"));
        check("...in no words at nothing", !BooksBench.nothingWords(2, 0).contains("kept"), BooksBench.nothingWords(2, 0));
        // One of them given the month of a business that kept something: what is folded is in KEPT, so it is said on the line.
        String earner = ranked.get(1).get(0);
        for (String k : ranked.get(1)) if (g.getSectorBooks().get(k).netIncome() > g.getSectorBooks().get(earner).netIncome()) earner = k;
        SectorBooks.SectorMonth lent = g.getSectorBooks().get(earner), was = swap(bare.get(0), lent);
        b.redraw();
        check("...and a folded business that kept " + BooksBench.sectorMoney(lent.netIncome()) + " is in the line's figure, as it is in KEPT",
                lent.netIncome() > 0 && b.at("sectors.nothing").endsWith(BooksBench.nothingWords(bare.size(), keptBy(bare))) && b.at("sectors.nothing").contains(" · kept "),
                b.at("sectors.nothing"));
        rows("one of the folded earning");
        swap(bare.get(0), was);
        b.redraw();
        check("...and none of them is a row until it is opened", b.all("sectors.bare.").isEmpty());
        b.click("sectors.nothing");
        check("...which a click on it opens, a line each", b.all("sectors.bare.").size() == bare.size(), b.all("sectors.bare.").size() + " lines");
        check("...and the list with it open still fits", b.faults().isEmpty(), faults());
        b.click("sectors.nothing");
        check("...and a click folds it again", b.all("sectors.bare.").isEmpty());
        check("one business is \"1 sector\"", BooksBench.nothingWords(1, 0).startsWith("1 sector "), BooksBench.nothingWords(1, 0));
    }

    /** What these kept, summed. */
    static double keptBy(List<String> keys) {
        double sum = 0;
        for (String k : keys) sum += g.getSectorBooks().get(k).netIncome();
        return sum;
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

    /** The rows drawn are the ranking's, each with its figure, and the strip's figure is their sum. */
    static void rows(String when) throws Exception {
        List<List<String>> ranked = b.ranked();
        List<String> should = new ArrayList<>();
        for (List<String> l : ranked.subList(0, 2)) for (String k : l) should.add(k);
        List<String> drawn = new ArrayList<>();
        for (String row : b.all("sectors.row.")) drawn.add(row.substring("sectors.row.".length(), row.indexOf(" | ")));
        check(when + ": a row a business, in the ranking's order", drawn.equals(should), drawn + " for " + should);
        check(when + ": the rows and the folded are every business",
                drawn.size() + ranked.get(2).size() == g.getSectors().all().size(), drawn.size() + " + " + ranked.get(2).size());
        double last = Double.NEGATIVE_INFINITY, sum = 0;
        boolean worstFirst = true;
        for (String k : ranked.get(0)) {
            double kept = g.getSectorBooks().get(k).netIncome();
            worstFirst &= kept >= last && kept < 0;
            last = kept;
        }
        check(when + ": the losing are in front, the worst of them at the top", worstFirst);
        boolean market = true;
        List<String> order = b.marketOrder();
        for (int i = 1; i < ranked.get(1).size(); i++) market &= order.indexOf(ranked.get(1).get(i - 1)) < order.indexOf(ranked.get(1).get(i));
        check(when + ": the rest keep Build's market order", market);
        String wrong = "";
        for (String k : should) {
            String words = BooksBench.sectorMoney(g.getSectorBooks().get(k).netIncome()) + "/mo";
            if (!words.equals(b.at("sectors.kept." + k))) wrong += " " + k + ": " + b.at("sectors.kept." + k) + " for " + words;
        }
        check(when + ": a row's figure is what the business kept", wrong.isEmpty(), wrong);
        for (Sector s : g.getSectors().all()) sum += g.getSectorBooks().get(s).netIncome();
        check(when + ": KEPT is what every business kept, summed", BooksBench.sectorMoney(sum).equals(after("KEPT")), after("KEPT") + " for " + BooksBench.sectorMoney(sum));
    }

    /** Red where it lost and only there; the reason at the size a player reads. */
    static void redOf(String when) throws Exception {
        List<List<String>> ranked = b.ranked();
        String wrong = "";
        for (int at = 0; at < 2; at++) {
            for (String k : ranked.get(at)) {
                String style = b.styleOf("sectors.kept." + k, b.at("sectors.kept." + k));
                if (style == null || style.contains(BooksBench.BAD) != (at == 0)) wrong += " " + k;
            }
        }
        check(when + ": what a business lost is red, and what one kept is not", wrong.isEmpty(), wrong);
        String small = "";
        int reasons = 0;
        for (String row : b.all("sectors.row.")) {
            for (String words : row.split(" \\| ")) {
                if (!words.contains("workers") && !words.startsWith("· ")) continue;
                reasons++;
                if (b.sizeOf(words) < BooksBench.READING) small += " \"" + words + "\" at " + b.sizeOf(words);
            }
        }
        check("what a plant runs at, and what cuts it, are in the size a player reads (" + reasons + " lines)", reasons > 0 && small.isEmpty(), small);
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
        out.println("--- 2. the government's headlines are their rows': revenue, spending, the balance, the walk, the tax take, the debt, the output ---");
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
        check("...and the one on its own paper come to it", said("Gain (loss) on its own paper come to it ").contains(BooksBench.signed(CUSTODY)), said("Gain (loss) on its own"));
        String word = balance >= 0 ? "SURPLUS" : "DEFICIT";
        check("the strip's verdict is the balance's, figure and word", BooksBench.signed(balance).equals(after(word)), word + " " + after(word));
        check("...and the block's", word.equals(b.at("gov.verdict")), b.at("gov.verdict"));
        double kept = revenue - spending;
        String past = (kept >= 0 ? "kept " : "short ") + BooksBench.money(Math.abs(kept));
        check("what the two bars leave is their difference", b.words().contains(past), past);
        for (String end : new String[] {"EARNED", word, "BANKED"}) {
            String at = b.at("gov.anchor." + end);
            check("the walk passes " + end + " at the strip's figure", at != null && at.contains(after(end)), at + " for " + after(end));
        }
        // Footed with the gains in: none of them is cash, so each is a step on the way to BANKED.
        double[] steps = b.steps();
        check("EARNED and its steps come to the balance", Math.abs(g.getIncome() + steps[0] - balance) <= SAME * Math.max(1, Math.abs(revenue)),
                g.getIncome() + " + " + steps[0] + " for " + balance);
        check("the balance and its steps come to BANKED", Math.abs(balance + steps[1] - g.getTreasuryChange()) <= SAME * Math.max(1, Math.abs(g.getTreasuryClosing())),
                balance + " + " + steps[1] + " for " + g.getTreasuryChange());
        check("...the gain on its own paper a step of it", after("Gain (loss) on its own paper come to it").equals(BooksBench.signed(-CUSTODY)),
                after("Gain (loss) on its own paper come to it"));
        String treasury = "the treasury's month, line by line", line = "Gain (loss) on its own paper come to it unclaimed (no cash)";
        boolean opened = b.press(treasury);
        check("...and a line of the treasury's month", opened && after(line).equals(BooksBench.signed(-CUSTODY)), after(line));
        b.press(treasury);
        check("EARNED is the header's figure, BANKED the cash's", after("EARNED").equals(BooksBench.signed(g.getIncome()))
                && after("BANKED").equals(BooksBench.signed(g.getTreasuryChange())), after("EARNED") + ", " + after("BANKED"));

        // Spending has the gains under its total, and its year leaves them out as the month does: a year's balance has them in it.
        b.government("Spending");
        check("Spending's gains stand under its total, the exchange's and its own paper's", after("Exchange gain (loss) on foreign debt").equals(BooksBench.signed(GAIN))
                && after("Gain (loss) on its own paper come to it").equals(BooksBench.signed(CUSTODY)), after("Exchange gain (loss) on foreign debt")
                + ", " + after("Gain (loss) on its own paper come to it"));
        FollowBench.fx(() -> { na().setDebtExchangeGain(0); return null; });
        custody(0);
        double[] twelve = b.twelve();
        double gainsOfYear = 0, big = Math.abs(twelve[0]) / 2;
        for (String k : List.of("retiredGain", "debtExchange", "custodyDebtGain")) gainsOfYear += g.getHistorySave().recentTotal(k, (int) twelve[2]);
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
        check("TAX TAKE is the last twelve months' take over the year's output", after("TAX TAKE").equals(String.format("%.1f%%", take)), after("TAX TAKE") + " for " + take);
        String economy = b.at("gov.economy");
        check("...which is AGAINST THE ECONOMY's Taken in", economy != null && economy.contains("Taken in | " + String.format("%.2f%%", take)), economy);
        String owed = after("OWED");
        check("OWED is every piece of paper's principal", owed.equals(BooksBench.money(g.getDebtManager().getAllPrincipal())), owed);

        b.government("Revenue");
        String year = said("the last twelve months ");
        check("...and Revenue's line for the year says it", Math.abs(shareIn(year) - take) <= HEADLINE_OFF + 1e-9, year + " for " + take);

        b.government("Spending");
        String debt = b.at("gov.debt");
        double principal = g.getDebtManager().getAllPrincipal();
        check("THE DEBT on Spending is OWED", debt != null && (BooksBench.nothing(principal) ? debt.contains("The city owes nothing.") : debt.contains(owed)), debt);

        b.government("Output");
        NationalAccounts a = na();
        double[] parts = {a.getConsumption(), a.getInvestment(), a.getGovernment(), a.getNetExports()};
        String[] names = {"CONSUMPTION", "INVESTMENT", "GOVERNMENT", "NET EXPORTS"};
        double sum = 0;
        for (int i = 0; i < parts.length; i++) {
            sum += parts[i];
            String card = b.at("gov.part." + names[i]), figure = i == 3 ? BooksBench.signed(parts[i]) : BooksBench.money(parts[i]);
            check("the output's " + names[i] + " is the accounts'", card != null && card.contains(figure), card + " for " + figure);
        }
        check("the four parts are GDP", Math.abs(sum - a.getGdp()) <= SAME * Math.max(1, Math.abs(a.getGdp())), sum + " for " + a.getGdp());
        check("the page's figure is GDP", String.valueOf(b.at("gov.gdp")).contains("GDP this month | " + BooksBench.money(a.getGdp())), b.at("gov.gdp"));
        String[] called = {"Consumption", "Investment", "Government", "Net exports"};
        String bar = String.valueOf(b.at("gov.bar"));
        double less = 0;
        boolean all = true;
        for (int i = 0; i < parts.length; i++) {
            less -= Math.min(0, parts[i]);
            all &= bar.contains(called[i] + " " + BooksBench.signed(parts[i]));
        }
        check("the bar's key has the four parts", all, bar);
        check(less > 0 ? "what is past the bar's mark is the parts below nothing" : "no part is below nothing, and the bar has no mark",
                bar.contains("GDP " + BooksBench.money(a.getGdp()) + " ends at the mark: " + BooksBench.money(less) + " past it") == less > 0, bar);
    }

    /** One of the two lists: its headline, its rows, its total, the Overview's ring and bar. */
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
        String ring = String.valueOf(b.at("gov.ring." + page));
        check(page + ": the Overview's ring says so", ring.contains(verb) && ring.contains(BooksBench.money(total)), ring);
        String bar = "Revenue".equals(page) ? "Taken in" : "Paid out";
        check(page + ": and its bar", nextTo(bar, BooksBench.money(total)), bar + " for " + BooksBench.money(total));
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
        out.println("--- 4. the top strip's GDP opens Government's Output ---");
        b.sectors();
        b.tile("GDP");
        check("a click on the top strip's GDP opens Government's Output", "showGovernmentMenu|Output".equals(b.showing()), b.showing());
        check("...beside the map", b.inPanel());
        check("...which says the month's GDP", String.valueOf(b.at("gov.gdp")).contains(BooksBench.money(na().getGdp())), b.at("gov.gdp"));
        b.sectors();
        b.government("Overview");
        b.tile("GDP");
        check("...and from Government's own Overview", "showGovernmentMenu|Output".equals(b.showing()), b.showing());
    }

    /* ============================== 5. one business ============================== */

    static void oneBusiness() throws Exception {
        if (!runs(5)) return;
        out.println("--- 5. one business: its banner once, Investors by its tab, what it owns, no empty pill ---");
        String twice = "", doors = "", pills = "", owns = "", views = "";
        int pages = 0, seen = 0;
        for (Sector s : g.getSectors().all()) {
            for (String p : PAGES) {
                b.sector(s.key(), p, false);
                pages++;
                int banners = b.all("sectors.investors").size();
                if (banners != 1) twice += " " + s.key() + " " + p + " " + banners;
                // ...the tab's own words are "Investors", and a second node saying so is a second door.
                List<String> ways = b.doorsSaying("Investors");
                if (ways.size() != 1) doors += " " + s.key() + " " + p + " " + ways;
                int empty = b.emptyPills();
                if (empty > 0) pills += " " + s.key() + " " + p + " " + empty;
            }
            SectorBooks.SectorMonth now = g.getSectorBooks().get(s);
            double owned = b.owned(s);
            if (Math.abs(owned - now.totalAssets()) > OWNED_OFF + SAME * Math.abs(now.totalAssets())) owns += " " + s.key() + " " + owned + " for " + now.totalAssets();
        }
        check("its investors' banner is drawn once on every page (" + pages + ")", pages > 0 && twice.isEmpty(), twice);
        // ...in the Statement view too, wide and beside the map; and of a business with nothing recorded, which says one line and no card.
        for (Sector s : g.getSectors().all()) {
            for (String p : List.of("Income", "Investors")) {
                b.sector(s.key(), p, true);
                for (boolean wide : new boolean[] {false, true}) {
                    if (wide) b.wide();
                    seen++;
                    int banners = b.all("sectors.investors").size();
                    if (banners != 1) views += " " + s.key() + " " + p + (wide ? " wide " : " ") + banners;
                }
                b.panel();
            }
        }
        check("...and on the statements, in the panel and wide (" + seen + ")", seen > 0 && views.isEmpty(), views);
        Sector retail = g.getSectors().retail();
        b.sector(retail.key(), "Investors", true);
        boolean branches = b.at("sectors.investors") != null && b.at("sectors.investors").contains("its bank branches");
        b.sector(retail.key(), "Investors", false);
        check("Retail's bank branches are said on both of Investors' views, or on neither",
                branches == (b.at("sectors.investors") != null && b.at("sectors.investors").contains("its bank branches")), b.at("sectors.investors"));
        SectorBooks.SectorMonth was = swap(retail.key(), null);
        String empty = "";
        for (String p : PAGES) {
            for (boolean wide : new boolean[] {false, true}) {
                b.sector(retail.key(), p, false);
                if (wide) b.wide();
                boolean said = b.words().stream().anyMatch(w -> w.contains("Nothing recorded yet"));
                int banners = b.all("sectors.investors").size();
                if (!said || banners != 1) empty += " " + p + (wide ? " wide " : " ") + said + " " + banners;
            }
            b.panel();
        }
        swap(retail.key(), was);
        check("a business with nothing recorded has its investors' banner on every page, in the panel and wide", empty.isEmpty(), empty);
        check("Investors is reached by its tab, and by no second door", doors.isEmpty(), doors);
        check("no pill holds a dash and nothing else", pills.isEmpty(), pills);
        check("what a business owns, line by line, is its total assets", owns.isEmpty(), owns);
    }

    /* ============================== 6. it fits ============================== */

    static void itFits() throws Exception {
        if (!runs(6)) return;
        out.println("--- 6. in the panel nothing past its page or its card, nothing cut, nothing over another, folded and open ---");
        for (String p : GOV_PAGES) {
            b.government(p);
            fits("Government's " + p);
            int folds = b.openFolds(FOLDS);
            if (folds > 0) fits("Government's " + p + " with its " + folds + " folds open");
        }
        b.sectors();
        fits("the list");
        b.sectorsMore(true);
        fits("the list, Show more");
        b.sectorsMore(false);
        for (Sector s : g.getSectors().all()) {
            String bad = "";
            int pages = 0, folds = 0;
            for (String p : PAGES) {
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
        if (!runs(7)) return;
        out.println("--- 7. wide: Investors with a piece to fit, and Cash & debt's gauge, have no words over others ---");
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
            b.sector(s.key(), "Cash & debt", false);
            b.wide();
            bad += over(s.key() + " Cash & debt");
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
        check(when + ": the claims are " + (fold ? "behind a fold" : "not drawn"), (foldSaying("gains tax and unclaimed property") != null) == fold, foldSaying("gains tax"));
    }

    static String foldSaying(String word) throws Exception {
        for (String w : b.words()) if ((w.contains("▸") || w.contains("▾")) && w.contains(word)) return w;
        return null;
    }
}
