package ham.citybuildersim;

import ham.citybuildersim.ui.Danger;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.KeptBench;
import ham.citybuildersim.ui.MoneyBench;
import ham.citybuildersim.ui.MoneyBench.Dial;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * The Bank, the central bank and Trade hold in the panel: every page fits, every dial says the value the model holds and no other,
 * and what is in danger is coloured by the model's own lines (ui/BankPanel, ui/CentralDials, ui/Danger, ui/TradePanel).
 *
 * WHY (UX12, 2026-12-01). Study UX1's audit 4 (docs/studies/ux1): sixteen Bank pages with one alert on each, nine central bank tabs
 * holding about two pages, its dials on three pages drawn three ways, an equity of minus 214% in grey and a profit in green beside a
 * return of minus 405%. The pages were 1,480 px wide and the panel is 560. A page fails there by being cut and a control by saying
 * what the model does not hold; neither throws.
 *
 * WHAT THIS HAS TO PROVE, on the playtest's young town in the real window (ui.MoneyBench):
 *
 *   1. NOTHING YET IS ONE LINE. In a city a month old the central bank's Holdings is one line with a door to the dial and no table, its
 *      income of nothing one line, and neither Holdings nor History is a chip until it has something; a door to it still lands on it.
 *
 *   2. IT FITS, in the panel and wide, at 1920 x 1080 and at the laptop's 1536 x 864, after a month, in a city of millions, with its banks in
 *      danger, on a peg and in a band: every page of the two tabs opens in the panel, nothing stands past its side, no words are cut
 *      short and none lie over others.
 *
 *   3. THE DIALS, each one control. Its ends and its step are the model's, its thumb and its reading the value the model holds, on the
 *      step or off it; one step moves the model one step (a staged dial its staged value alone, until Apply), a drag says what it will
 *      set and sets it, and a step past an end is not offered. A choice lights the one in force and no other. What the rule or the law
 *      refuses has no control or a shut one: a tied rate has no slider, gold with no price is shut, the auction share while the law
 *      forbids buying. "Leave it as it is" and Apply drop the card's own staging and nothing else's.
 *
 *   4. THE DOORS. The policy rate's door, the figures' and every dial's land with the dial's card in view; a page named as it was before
 *      (the nine tabs) lands on a page there is; the alerts' links land on the bank's pages.
 *
 *   5. DANGER, from both sides of each of the model's lines (Danger), and on the pages: the central bank's equity, its loss, inflation
 *      off its target, trust, the advances at their ceiling, the two ratios, the bank's profit and the money from abroad.
 *
 *   6. ONE ALERT, ONCE: with the bank under its minimum no page of the central bank or of Trade says it in a card, and the page that
 *      measures it says it beside its gauge; with it failed, its rescue is a card on the choice, the Overview and Capital & owners, and
 *      one line with a door to it on the bank's other pages.
 *
 *   7. KEPT: a redraw of the same month makes no node of a page in the panel, a month keeps nine in ten, and the page is equal to one
 *      built new.
 *
 * {@code -Dmoney.only=3,5} runs the named sections alone.
 */
public class MoneyPagesCheck {

    static int fails = 0;
    static PrintStream out = System.out;

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("  %-128s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }

    /** The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. */
    static final double[][] WINDOWS = {{1920, 1080}, {1536, 864}};

    /** How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). */
    static final int MONTHS = 14, MOST = 60;

    /** Two of the model's figures are the same to this: a double's own rounding. */
    static final double SAME = 1e-9;

    /** How many of a page's faults a failing line prints. */
    static final int SHOWN = 4;

    static Game g;
    static MoneyBench b;

    public static void main(String[] args) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("MoneyPagesCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try {
            run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "MoneyPagesCheck: all OK" : "MoneyPagesCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    static boolean runs(int section) {
        String only = System.getProperty("money.only", "");
        return only.isEmpty() || List.of(only.split(",")).contains(String.valueOf(section));
    }

    static void run() throws Exception {
        found(1);
        if (runs(1)) nothingYet();
        found(MONTHS);
        out.printf("the playtest's young town at month %d, %d people%n", g.getMonth(), (long) g.getCohorts().total());
        if (runs(2)) fits();
        if (runs(3)) dials();
        if (runs(4)) doors();
        if (runs(5)) danger();
        if (runs(6)) onceOnly();
        b.frame.shut();
        if (runs(7)) kept();
    }

    /** The playtest's young town, this many months on, in a window of its own. */
    static void found(int months) throws Exception {
        if (b != null) b.frame.shut();
        GameFiles files = GameFiles.scratch("moneypagescheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        quietly(() -> {
            g = FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            FollowBench.fx(() -> {
                LongPlaytest.probePlay(g, months);
                while (months >= MONTHS && !g.getPriceIndex().hasRate() && g.getMonth() < MOST) LongPlaytest.probePlay(g, g.getMonth() + 1);
                return null;
            });
            b = new MoneyBench(g);
        });
    }

    interface Work { void run() throws Exception; }

    /** What the model prints while a month is played is kept out of the check's. */
    static void quietly(Work work) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            work.run();
        } finally {
            System.setOut(real);
        }
    }

    static void month() throws Exception { quietly(() -> b.frame.month()); }

    /** The model changed by its own hand, and the page drawn. */
    static void change(Runnable r) throws Exception { b.frame.change(r); }

    /* ===== 1. nothing yet ===== */

    static void nothingYet() throws Exception {
        out.println("--- 1. what has nothing on it is one line ---");
        CentralBank cb = g.getCentralBank();
        check("fixture: the town is " + g.getMonth() + " month old and its central bank holds none of its paper and has bought none",
                cb.getPaperHeld() == 0 && cb.getBoughtPaperLifetime() == 0 && cb.getBoughtAtIssueLifetime() == 0);
        b.open("central/Overview");
        List<String> words = b.words();
        check("Holdings is no chip with nothing held", !words.contains("Holdings"), words.toString());
        check("History is no chip before there is a history", g.getHistorySave().months() >= 2 == words.contains("History"));
        b.open(MoneyBench.HOLDS);
        check("a door to Holdings lands on it all the same", MoneyBench.HOLDS.equals(b.bankAt()), b.bankAt());
        words = b.words();
        check("Holdings with nothing held says so in one line, with the dial's door",
                words.contains("It holds none of the city's paper, and has never bought any.") && words.stream().anyMatch(w -> w.startsWith("Its share of the term paper")), words.toString());
        check("...and no line of it is $0", words.stream().noneMatch("$0"::equals), words.toString());
        // The income statement: a central bank that has earned and paid nothing.
        double[] was = cb.toSaveArray();
        Runnable back = put(cb, new double[was.length]);
        b.open(MoneyBench.INCOME);
        words = b.words();
        check("fixture: it has earned and paid nothing", cb.getStruckProfit() == 0 && cb.getLossCarried() == 0 && cb.getRemittedLifetime() == 0);
        check("an income of nothing is one line and no statement", words.contains("Nothing earned or paid yet.") && !words.contains("The central bank"), words.toString());
        change(back);
        b.open(MoneyBench.INCOME);
        check("...and one with a month to it is the statement", b.words().contains("The central bank"), b.words().toString());
        check("...and the dials are there all the same", lands(MoneyBench.RATE));
    }

    /** The central bank put as an array says; what it returns puts it back (its two dials are kept outside the array). */
    static Runnable put(CentralBank cb, double[] to) throws Exception {
        double[] was = cb.toSaveArray();
        double share = cb.getTargetShare(), months = cb.getAdvancesCeilingMonths();
        change(() -> restore(cb, to, share, months));
        return () -> restore(cb, was, share, months);
    }

    static void restore(CentralBank cb, double[] to, double share, double months) {
        cb.restore(to);
        cb.restoreTargetShare(share);
        cb.setAdvancesCeilingMonths(months);
    }

    /* ===== 2. it fits ===== */

    static void fits() throws Exception {
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            out.printf("--- 2. every page at %.0f x %.0f ---%n", w[0], w[1]);
            for (String page : b.pages()) {
                b.open(page);
                check(page + ": opens in the panel", b.inPanel());
                whole(page);
                b.wide();
                check(page + ": Wide lays it over the map", !b.inPanel());
                whole(page + " wide");
                b.panel();
            }
        }
        b.open("bank/Profit");
        check("what the fit is worth: words held to a letter's width are seen as cut", b.faultsNarrowed().stream().anyMatch(f -> f.startsWith("cut")));
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        out.println("--- 2. ...and after a month ---");
        for (String page : b.pages()) {
            b.open(page);
            month();
            whole(page + " after a month");
        }
        everyPage("a city of millions", true, () -> {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (TIMES - 1), true);
        });
        everyPage("...its banks in danger", false, () -> {
            Bank bank = g.getBank();
            bank.setCash(bank.getCash() + .5 * bank.minimumEquity() - bank.equity());
            CentralBank cb = g.getCentralBank();
            double[] s = cb.toSaveArray();
            s[CURRENCY] += 2 * Math.abs(cb.equity()) + 1e9;
            s[TREASURY] += 1e9;
            restore(cb, s, .4, 0);
            g.getCapitalFlows().setStockForTest(Math.max(1e6, g.getForeignAccounts().getReserves() * 100));
            g.getCapitalFlows().startStopForTest("the fixture's");
        });
        check("fixture: the bank is under its minimum and the central bank owes more than it holds", g.getBank().payoutStance() == Bank.Payout.UNDER_MINIMUM && g.getCentralBank().equity() < 0,
                g.getBank().payoutStance() + " " + g.getCentralBank().equity());
        everyPage("...its currency on a peg, a month on", true, () -> g.setCurrencyRegime(ForeignAccounts.Regime.PEG));
        everyPage("...and in a band", true, () -> g.setCurrencyRegime(ForeignAccounts.Regime.BAND));
        found(MONTHS);
    }

    /** How many of each of its buildings the city of millions has. */
    static final int TIMES = 10_000;

    /** The city put as it is told (with a month played on it, or as it stands), and every page of it in the panel and wide at the laptop's window. */
    static void everyPage(String city, boolean played, Runnable put) throws Exception {
        out.println("--- 2. " + city + " ---");
        quietly(() -> b.frame.change(put));
        if (played) month();
        b.frame.size(WINDOWS[1][0], WINDOWS[1][1]);
        for (String page : b.pages()) {
            b.open(page);
            whole(city + ", " + page);
            b.wide();
            whole(city + ", " + page + " wide");
            b.panel();
        }
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
    }

    static void whole(String page) throws Exception {
        List<String> f = b.faults();
        check(page + ": nothing past its side, cut short or over other words", f.isEmpty(), f.size() + ": " + f.subList(0, Math.min(SHOWN, f.size())));
    }

    /* ===== 3. the dials ===== */

    /** A dial of the model's: what it holds, and the words for a value of it. */
    interface Held { double now(); }
    interface Says { String of(double v); }

    static void dials() throws Exception {
        DebtManager market = g.getDebtManager();
        CentralBank cb = g.getCentralBank();
        ForeignAccounts fx = g.getForeignAccounts();
        b.open(MoneyBench.DIALS);

        out.println("--- 3. the policy rate: staged, then applied ---");
        check("fixture: the rate is the city's own", !market.isTied());
        change(() -> market.takeTheDial(.04));
        stands("the policy rate", MoneyBench.RATE, null, DebtManager.MIN_POLICY_RATE, DebtManager.MAX_POLICY_RATE, MoneyBench.rateStep(), market::getPolicyRate, MoneyBench::pct2);
        double was = market.getPolicyRate();
        b.step(MoneyBench.RATE, null, true);
        Dial d = b.dial(MoneyBench.RATE, null);
        check("the policy rate: a step up is staged and moves nothing of the model's", market.getPolicyRate() == was
                && b.staged("policy") != null && Math.abs(b.staged("policy") - was - MoneyBench.rateStep()) < SAME, b.staged("policy") + " of " + was);
        check("...its reading is the staged value, and the line under it the city's", MoneyBench.pct2(was + MoneyBench.rateStep()).equals(d.reads())
                && d.ends().contains("it is " + MoneyBench.pct2(was)), d.reads() + " / " + d.ends());
        b.stage(MoneyBench.regimeKey(), (fx.getRegime().ordinal() + 1) % 3);
        Double regime = b.staged(MoneyBench.regimeKey());
        check("...Leave it as it is drops it", b.press(MoneyBench.RATE, "Leave it as it is") && b.staged("policy") == null && market.getPolicyRate() == was);
        check("...and nothing else that is staged", regime != null && regime.equals(b.staged(MoneyBench.regimeKey())));
        b.step(MoneyBench.RATE, null, false);
        check("...Apply sets it, by the player's hand", b.press(MoneyBench.RATE, "Set the policy rate to") && Math.abs(market.getPolicyRate() - was + MoneyBench.rateStep()) < SAME
                && b.staged("policy") == null && !market.isAutopilot(), MoneyBench.pct2(market.getPolicyRate()));
        check("...and nothing else that is staged goes", regime != null && regime.equals(b.staged(MoneyBench.regimeKey())));
        b.dropStaged();
        String said = b.drag(MoneyBench.RATE, null, .05123);
        check("...a drag says the step it will stage, and stages it", b.staged("policy") != null && said.equals(MoneyBench.pct2(b.staged("policy")))
                && onStep(b.staged("policy"), MoneyBench.rateStep()), said + " " + b.staged("policy"));
        b.dropStaged();
        change(() -> market.setPolicyRate(.03337));
        d = b.dial(MoneyBench.RATE, null);
        check("...a rate off the step (the rule's) is read as the model holds it", d.reads().equals(MoneyBench.pct2(market.getPolicyRate())) && Math.abs(d.thumb() - market.getPolicyRate()) < SAME, d.reads());
        ends("the policy rate", MoneyBench.RATE, null, DebtManager.MIN_POLICY_RATE, DebtManager.MAX_POLICY_RATE, v -> market.setPolicyRate(v));

        out.println("--- 3. who holds it ---");
        for (boolean ruled : new boolean[] {true, false}) {
            b.chip(MoneyBench.RATE, null, ruled ? MoneyBench.rule() : MoneyBench.you());
            List<String> chips = b.chips(MoneyBench.RATE, null);
            check("\"" + (ruled ? MoneyBench.rule() : MoneyBench.you()) + "\" pressed sets it, and it alone is lit", market.isAutopilot() == ruled
                    && chips.equals(List.of((ruled ? "" : "*") + MoneyBench.you(), (ruled ? "*" : "") + MoneyBench.rule())), chips.toString());
        }
        change(() -> market.setPolicyRate(.04));

        out.println("--- 3. the target, the term paper and the advances: at once ---");
        atOnce("the target", MoneyBench.TARGET, null, DebtManager.MIN_INFLATION_TARGET, DebtManager.MAX_INFLATION_TARGET, MoneyBench.targetStep(),
                market::getInflationTarget, market::setInflationTarget, DebtManager::targetWords);
        atOnce("its share of the term paper", MoneyBench.HOLDINGS, null, 0, CentralBank.MAX_QE_SHARE, MoneyBench.holdingsStep(),
                cb::getTargetShare, cb::setTargetShare, MoneyBench::share);
        atOnce("how far it advances the treasury", MoneyBench.ADVANCES, null, 0, CentralBank.MAX_ADVANCES_CEILING, MoneyBench.advancesStep(),
                cb::getAdvancesCeilingMonths, cb::setAdvancesCeilingMonths, MoneyBench::months);

        out.println("--- 3. how strictly ---");
        check("no slider on it: a choice of five", b.sliders(MoneyBench.STRICT) == 0);
        for (DebtManager.Strictness s : DebtManager.Strictness.values()) {
            b.chip(MoneyBench.STRICT, null, s.words);
            List<String> want = new ArrayList<>();
            for (DebtManager.Strictness k : DebtManager.Strictness.values()) want.add((k == s ? "*" : "") + k.words);
            check("\"" + s.words + "\" pressed sets it, and it alone is lit", market.getStrictness() == s && b.chips(MoneyBench.STRICT, null).equals(want), b.chips(MoneyBench.STRICT, null).toString());
        }

        out.println("--- 3. its holdings' rules ---");
        HoldingsRules rules = cb.holdingsRules();
        for (HoldingsRules.Dial k : HoldingsRules.Dial.values()) {
            if (k == HoldingsRules.Dial.QT_MODE || k == HoldingsRules.Dial.DIRECT_PURCHASES) {
                for (double v : new double[] {k.max, k.min}) {
                    b.chip(MoneyBench.HOLDINGS_RULES, k.label, HoldingsRules.reading(k, v));
                    List<String> want = List.of((v == k.min ? "*" : "") + HoldingsRules.reading(k, k.min), (v == k.max ? "*" : "") + HoldingsRules.reading(k, k.max));
                    check(k.label + ": \"" + HoldingsRules.reading(k, v) + "\" pressed sets it, and it alone is lit", rules.get(k) == v
                            && b.chips(MoneyBench.HOLDINGS_RULES, k.label).equals(want), b.chips(MoneyBench.HOLDINGS_RULES, k.label).toString());
                }
                continue;
            }
            change(() -> rules.set(HoldingsRules.Dial.DIRECT_PURCHASES, HoldingsRules.Dial.DIRECT_PURCHASES.max));
            check("fixture: the law allows direct purchases", rules.directPurchasesAllowed());
            atOnce(k.label, MoneyBench.HOLDINGS_RULES, k.label, k.min, k.max, k.step, () -> rules.get(k), v -> rules.set(k, v), v -> HoldingsRules.reading(k, v));
        }
        change(() -> rules.set(HoldingsRules.Dial.DIRECT_PURCHASES, HoldingsRules.Dial.DIRECT_PURCHASES.min));
        HoldingsRules.Dial auction = HoldingsRules.Dial.AUCTION_SHARE;
        d = b.dial(MoneyBench.HOLDINGS_RULES, auction.label);
        was = rules.get(auction);
        check("the law forbidding direct purchases shuts the auction share, and says why", !rules.directPurchasesAllowed() && d.shut() && !d.less() && !d.more()
                && b.cardWords(MoneyBench.HOLDINGS_RULES).contains("Closed while the law forbids direct purchases."));

        out.println("--- 3. the commercial bank's rules ---");
        BankRules of = g.getBank().rules();
        for (BankRules.Dial k : BankRules.Dial.values()) {
            atOnce(k.label, MoneyBench.BANK_RULES, k.label, k.min, k.max, k.step, () -> of.get(k), v -> of.set(k, v), v -> BankRules.reading(k, v));
            change(() -> of.set(k, k.initial));
        }

        out.println("--- 3. the currency: staged, then applied ---");
        ForeignAccounts.Regime now = fx.getRegime(), other = now == ForeignAccounts.Regime.FLOAT ? ForeignAccounts.Regime.LEAN : ForeignAccounts.Regime.FLOAT;
        check("no slider on it: a choice of five", b.sliders(MoneyBench.CURRENCY) == 0);
        regimes("the currency", now);
        b.chip(MoneyBench.CURRENCY, null, other.words);
        check("another way pressed is staged and moves nothing of the model's", fx.getRegime() == now && b.staged(MoneyBench.regimeKey()) != null
                && b.staged(MoneyBench.regimeKey()).intValue() == other.ordinal());
        regimes("...the one staged", other);
        b.step(MoneyBench.RATE, null, true);
        check("...Leave it as it is drops it, and not the rate that is staged", b.press(MoneyBench.CURRENCY, "Leave it as it is") && b.staged(MoneyBench.regimeKey()) == null
                && fx.getRegime() == now && b.staged("policy") != null);
        b.dropStaged();
        // A money staged for a peg the city is not entering goes with another way picked, as on Policy (WN4b).
        b.chip(MoneyBench.CURRENCY, null, ForeignAccounts.Regime.PEG.words);
        b.stage(MoneyBench.anchorKey(), 1);
        b.chip(MoneyBench.CURRENCY, null, other.words);
        check("...a money staged for a peg it is not entering goes with another way picked", b.staged(MoneyBench.anchorKey()) == null);
        check("...the one in force pressed again leaves nothing staged", pressed(now) && b.staged(MoneyBench.regimeKey()) == null);
        double[] day = new double[ForeignAccounts.MONEYS];
        for (int k = 0; k < day.length; k++) day[k] = fx.hasRate(k) ? fx.getMoneyUsd(k) : 0;
        check("fixture: gold has a price", day[ForeignAccounts.GOLD] > 0);
        double ounce = day[ForeignAccounts.GOLD];
        day[ForeignAccounts.GOLD] = 0;
        change(() -> fx.setMoneyRates(day));
        boolean priced = fx.hasRate(ForeignAccounts.GOLD) && fx.getMoneyUsd(ForeignAccounts.GOLD) > 0;
        List<String> chips = b.chips(MoneyBench.CURRENCY, null);
        check("gold with no price this month is shut, and says so", !priced && chips.contains("x" + ForeignAccounts.Regime.GOLD.words)
                && b.cardWords(MoneyBench.CURRENCY).contains("Gold has no price this month, so it cannot be entered."), chips.toString());
        b.chip(MoneyBench.CURRENCY, null, ForeignAccounts.Regime.GOLD.words);
        check("...a press on it stages nothing", b.staged(MoneyBench.regimeKey()) == null);
        day[ForeignAccounts.GOLD] = ounce;
        change(() -> fx.setMoneyRates(day));
        b.chip(MoneyBench.CURRENCY, null, ForeignAccounts.Regime.PEG.words);
        boolean applied = b.press(MoneyBench.CURRENCY, "Peg the");
        check("a peg applied is in force, and lit", applied && fx.getRegime() == ForeignAccounts.Regime.PEG && b.staged(MoneyBench.regimeKey()) == null, String.valueOf(fx.getRegime()));
        regimes("...", fx.getRegime());

        out.println("--- 3. a rate tied to another's ---");
        check("fixture: the peg ties the rate", market.isTied());
        check("a tied rate has no slider and no step: it says whose rate it is tied to", b.sliders(MoneyBench.RATE) == 0
                && b.cardWords(MoneyBench.RATE).stream().anyMatch(w -> w.startsWith("No dial: it is tied to")), b.cardWords(MoneyBench.RATE).toString());
        change(() -> g.setCurrencyRegime(now));
        check("...and has its slider again off it", !market.isTied() && b.sliders(MoneyBench.RATE) == 1);
    }

    static boolean pressed(ForeignAccounts.Regime r) throws Exception {
        b.chip(MoneyBench.CURRENCY, null, r.words);
        return true;
    }

    /** One way of the five is lit: the one named. */
    static void regimes(String what, ForeignAccounts.Regime lit) throws Exception {
        List<String> got = b.chips(MoneyBench.CURRENCY, null);
        List<String> lits = got.stream().filter(s -> s.startsWith("*")).toList();
        check(what + ": " + lit.words + " is lit and no other, of the " + ForeignAccounts.Regime.values().length, lits.equals(List.of("*" + lit.words))
                && got.size() == ForeignAccounts.Regime.values().length, got.toString());
    }

    static boolean onStep(double v, double step) { return Math.abs(v / step - Math.rint(v / step)) < 1e-6; }

    /** A dial stands as the model has it: its ends, its step, its thumb and its reading. */
    static void stands(String what, String card, String under, double min, double max, double step, Held held, Says says) throws Exception {
        Dial d = b.dial(card, under);
        if (d == null) {
            check(what + ": has its slider", false);
            return;
        }
        check(what + ": its ends are " + says.of(min) + " and " + says.of(max) + ", its step " + step, d.min() == min && d.max() == max && Math.abs(d.step() - step) < SAME,
                d.min() + " " + d.max() + " " + d.step());
        check("...and it stands at and reads what the model holds", Math.abs(d.thumb() - held.now()) < SAME && d.reads().equals(says.of(held.now())), d.reads() + " at " + d.thumb() + ", the model " + held.now());
    }

    /** At an end of the model's the step past it is not offered, and the other is. */
    static void ends(String what, String card, String under, double min, double max, java.util.function.DoubleConsumer set) throws Exception {
        change(() -> set.accept(min));
        Dial low = b.dial(card, under);
        change(() -> set.accept(max));
        Dial high = b.dial(card, under);
        check("..." + what + " at its least offers no step down, at its most none up", !low.less() && low.more() && high.less() && !high.more(),
                low.less() + " " + low.more() + " " + high.less() + " " + high.more());
    }

    /** A dial set at once: as the model has it, one step at a time, dragged, off its step, and at its ends. */
    static void atOnce(String what, String card, String under, double min, double max, double step, Held held, java.util.function.DoubleConsumer set, Says says) throws Exception {
        double first = held.now(), mid = min + Math.rint((max - min) / step / 2) * step;
        stands(what, card, under, min, max, step, held, says);
        change(() -> set.accept(mid));
        b.step(card, under, true);
        double up = held.now();
        Dial d = b.dial(card, under);
        check("...a step up is the model's, one step, and what it reads", Math.abs(up - mid - step) < SAME && d.reads().equals(says.of(up)), mid + " to " + up + ", " + d.reads());
        b.step(card, under, false);
        b.step(card, under, false);
        double down = held.now();
        d = b.dial(card, under);
        check("...and two down", Math.abs(down - mid + step) < SAME && d.reads().equals(says.of(down)), up + " to " + down + ", " + d.reads());
        double between = min + (max - min) * .3137;
        String said = b.drag(card, under, between);
        double let = held.now();
        check("...a drag says the step it will set, and sets that", said.equals(says.of(let)) && onStep(let - min, step) && Math.abs(let - between) <= step / 2 + SAME
                && b.dial(card, under).reads().equals(says.of(let)), said + ", the model " + let);
        double off = mid + step * .4;
        change(() -> set.accept(off));
        d = b.dial(card, under);
        check("...a value off the step is read as the model holds it", d.reads().equals(says.of(held.now())) && Math.abs(d.thumb() - held.now()) < SAME, d.reads() + ", the model " + held.now());
        ends(what, card, under, min, max, set);
        change(() -> set.accept(first));
    }

    /* ===== 4. the doors ===== */

    /** A door that names a dial's card lands with the card in view. */
    static boolean lands(String dial) throws Exception {
        b.open("central/Overview");
        b.openDial(dial);
        return MoneyBench.DIALS.equals(b.bankAt()) && b.dialInView(dial);
    }

    static void doors() throws Exception {
        out.println("--- 4. the doors land on the page, and on the dial they name ---");
        for (boolean wide : new boolean[] {false, true}) {
            for (String dial : List.of(MoneyBench.RATE, MoneyBench.TARGET, MoneyBench.STRICT, MoneyBench.HOLDINGS, MoneyBench.ADVANCES, MoneyBench.CURRENCY,
                    MoneyBench.HOLDINGS_RULES, MoneyBench.BANK_RULES)) {
                b.open("central/Overview");
                if (wide) b.wide();
                b.openDial(dial);
                check("a door to \"" + dial.substring(dial.indexOf(':') + 1) + "\" lands with its card in view, " + (wide ? "wide" : "in the panel"),
                        MoneyBench.DIALS.equals(b.bankAt()) && b.dialInView(dial) && b.inPanel() == !wide, b.bankAt());
                if (wide) b.panel();
            }
        }
        for (String[] old : new String[][] {{"Overview", "Overview"}, {"Policy", null}, {"Income statement", null}, {"Balance sheet", "Balance sheet"}, {"Money made", null}, {"Reserves", null},
                {"Holdings", "Holdings"}, {"Trust", null}, {"History", "History"}, {"Its books", "Income"}}) {
            b.openCentral(old[0]);
            String at = b.bankAt();
            check("a door to \"" + old[0] + "\" lands on a page there is" + (old[1] == null ? "" : ", its own"), KeptBench.centralPages().contains(at.substring("central/".length()))
                    && (old[1] == null || at.equals("central/" + old[1])), at);
        }
        for (String[] a : new String[][] {{"alert: the bank", "bank/Overview"}, {"alert: the bank's capital", "bank/Capital & owners"}, {"alert: lending", "bank/Lending"}}) {
            b.open("trade/Overview");
            b.door(a[0]);
            check("the " + a[0].replace("alert: ", "alerts' link to ") + " lands on " + a[1], a[1].equals(b.bankAt()), b.bankAt());
        }
        // The figures at the top of every page of the central bank are doors: the rate's is the dial's.
        b.open("central/Balance sheet");
        b.frame.pageButton("POLICY RATE");
        check("the rate's figure opens its dial", MoneyBench.DIALS.equals(b.bankAt()) && b.dialInView(MoneyBench.RATE), b.bankAt());
    }

    /* ===== 5. danger ===== */

    /** A line of the model's from both sides: the colour each side has. */
    static void line(String what, String under, String wantUnder, String over, String wantOver) {
        check(what, under.equals(wantUnder) && over.equals(wantOver), name(under) + " and " + name(over) + ", for " + name(wantUnder) + " and " + name(wantOver));
    }

    static String name(String tone) {
        return tone.equals(MoneyBench.BAD) ? "red" : tone.equals(MoneyBench.WARN) ? "amber" : tone.equals(MoneyBench.GOOD) ? "green" : tone.equals(MoneyBench.NONE) ? "white" : tone;
    }

    /** A figure of the page's top row is in its tone. */
    static void shown(String what, String page, String label, String tone) throws Exception {
        b.open(page);
        for (boolean wide : new boolean[] {false, true}) {
            if (wide) b.wide();
            String at = b.figureTone(label);
            check(what + ": " + name(tone) + " at the top of " + page + (wide ? ", wide" : ", in the panel"), tone.equals(at), name(at));
            if (wide) b.panel();
        }
    }

    static void danger() throws Exception {
        out.println("--- 5. what is in danger is coloured by the model's own lines ---");
        CentralBank cb = g.getCentralBank();
        Bank bank = g.getBank();
        PriceIndex px = g.getPriceIndex();
        Expectations e = g.getExpectations();
        DebtManager market = g.getDebtManager();
        CapitalFlows hot = g.getCapitalFlows();
        ForeignAccounts fx = g.getForeignAccounts();

        // The central bank's equity: M0 raised past what it holds, and under it.
        double[] s = cb.toSaveArray();
        double[] poor = s.clone(), rich = s.clone();
        poor[CURRENCY] += Math.max(0, cb.equity()) + 1000;
        rich[CURRENCY] += Math.min(0, cb.equity()) - 1000;
        Runnable back = put(cb, poor);
        String red = Danger.equity(cb);
        check("fixture: the central bank owes more than it holds", cb.equity() < 0);
        shown("an equity under nothing", "central/Balance sheet", "Equity", MoneyBench.BAD);
        shown("...and on every other page", "central/The dials", "Equity", MoneyBench.BAD);
        change(back);
        back = put(cb, rich);
        check("fixture: ...and less", cb.equity() > 0);
        line("the central bank's equity is red under nothing and white over it", red, MoneyBench.BAD, Danger.equity(cb), MoneyBench.NONE);
        change(back);
        line("its month is red for a loss and never green", Danger.centralProfit(-1), MoneyBench.BAD, Danger.centralProfit(1), MoneyBench.NONE);

        // Inflation off its target, by the lines trust is judged by.
        double hair = 1e-6, amber = Expectations.TOLERANCE, far = Expectations.TOLERANCE + Expectations.MISS_SCALE;
        line("inflation off its target turns amber past Expectations.TOLERANCE", Danger.off(amber - hair), MoneyBench.NONE, Danger.off(amber + hair), MoneyBench.WARN);
        line("...and red past MISS_SCALE more", Danger.off(far - hair), MoneyBench.WARN, Danger.off(far + hair), MoneyBench.BAD);
        double target = market.getInflationTarget();
        double[] prices = px.toSaveArray();
        check("fixture: a year of prices is known", px.hasRate());
        for (double[] at : new double[][] {{0, 0}, {amber + .005, 1}, {far + .01, 2}, {-(far + .01), 2}}) {
            change(() -> yearOf(px, prices, target + at[0]));
            String tone = at[1] == 0 ? MoneyBench.NONE : at[1] == 1 ? MoneyBench.WARN : MoneyBench.BAD;
            check(String.format("fixture: inflation %+.1f points off its target", at[0] * 100), Math.abs(px.inflation() - target - at[0]) < 1e-9, String.valueOf(px.inflation()));
            check("...is " + name(tone), Danger.inflation(px, target).equals(tone), name(Danger.inflation(px, target)));
            shown(String.format("...%+.1f points off", at[0] * 100), "central/Overview", "Inflation", tone);
        }
        double[] young = prices.clone();
        young[MONTHS_SEEN] = 3;
        change(() -> px.restore(young));
        check("...and no danger before a year of prices", !px.hasRate() && Danger.inflation(px, target).equals(MoneyBench.NONE));
        change(() -> px.restore(prices));

        // Trust.
        double[] mind = e.toSaveArray();
        for (double[] at : new double[][] {{CityNeeds.TRUST_RED - .01, 1}, {CityNeeds.TRUST_RED + .01, 0}, {Expectations.KMIN, 1}}) {
            double[] to = mind.clone();
            to[0] = at[0];
            change(() -> e.restore(to));
            String tone = at[1] == 1 ? MoneyBench.WARN : MoneyBench.NONE;
            check(String.format("trust at %.0f%% is %s", at[0] * 100, name(tone)), Danger.trust(e).equals(tone), name(Danger.trust(e)));
            shown(String.format("trust at %.0f%%", at[0] * 100), "central/Overview", "Trust", tone);
        }
        change(() -> e.restore(mind));

        // The treasury's advances at their ceiling.
        double months = cb.getAdvancesCeilingMonths();
        double[] lent = s.clone();
        lent[TREASURY] = Math.max(1, cb.trailingRevenue());
        back = put(cb, lent);
        change(() -> cb.setAdvancesCeilingMonths(CentralBank.MAX_ADVANCES_CEILING));
        String under = Danger.advances(cb);
        boolean free = !cb.ceilingBound();
        change(() -> cb.setAdvancesCeilingMonths(0));
        check("fixture: the advances are at their ceiling, and were under it", cb.ceilingBound() && free);
        line("the treasury's advances are red at their ceiling", under, MoneyBench.NONE, Danger.advances(cb), MoneyBench.BAD);
        change(back);
        change(() -> cb.setAdvancesCeilingMonths(months));
        line("a rule past the dial's least is past it, on it is not", String.valueOf(Danger.pastTheDial(DebtManager.MIN_POLICY_RATE)), "false", String.valueOf(Danger.pastTheDial(DebtManager.MIN_POLICY_RATE - hair)), "true");
        line("...and past its most", String.valueOf(Danger.pastTheDial(DebtManager.MAX_POLICY_RATE)), "false", String.valueOf(Danger.pastTheDial(DebtManager.MAX_POLICY_RATE + hair)), "true");

        // The commercial bank: each ratio against its own minimum and target, caused by its cash.
        double cash = bank.getCash();
        check("fixture: the town has a bank", bank.getBranches() > 0);
        for (double[] at : new double[][] {{.5, 2}, {1.05, 1}, {2.5, 0}}) {
            // Equity moves with cash one for one: the cash that puts it at this share of the minimum's.
            change(() -> bank.setCash(cash + (at[0] <= 1.05 ? at[0] * bank.minimumEquity() : at[0] * bank.targetEquity()) - equityAt(bank, cash)));
            String cap = bank.capitalRatio() < bank.capitalMinimum() ? MoneyBench.BAD : bank.capitalRatio() < bank.capitalTarget() ? MoneyBench.WARN : MoneyBench.NONE;
            String lev = bank.leverageRatio() < bank.leverageMinimum() ? MoneyBench.BAD : bank.leverageRatio() < bank.leverageTarget() ? MoneyBench.WARN : MoneyBench.NONE;
            check(String.format("the bank at %.2f of its %s, %s: its two ratios are by their own minimum and target (%s, %s)", at[0], at[0] <= 1.05 ? "minimum" : "target", bank.payoutStance(), name(cap), name(lev)),
                    Danger.capital(bank).equals(cap) && Danger.leverage(bank).equals(lev));
            if (at[1] == 2) check("...and one of them is red", cap.equals(MoneyBench.BAD) || lev.equals(MoneyBench.BAD));
            if (at[1] == 0) check("...and neither is", cap.equals(MoneyBench.NONE) && lev.equals(MoneyBench.NONE));
            boolean well = bank.payoutStance() == Bank.Payout.PAYING || bank.payoutStance() == Bank.Payout.RETURNING;
            check("...a profit of it is " + (well ? "green" : "no green") + ", and a loss red", Danger.profit(bank, 1).equals(well ? MoneyBench.GOOD : MoneyBench.NONE) && Danger.profit(bank, -1).equals(MoneyBench.BAD));
            shown("...its profit this month", "bank/Profit", "PROFIT", Danger.profit(bank, bank.getNetIncome()));
        }
        change(() -> bank.setCash(cash));

        // The money from abroad.
        double[] flows = hot.toSaveArray();
        change(() -> hot.setStockForTest(0));
        String none = Danger.foreignFunding(hot, fx);
        double line = fx.getReserves() / CapitalFlows.PANIC_BACKING;
        if (line > 0) {
            change(() -> hot.setStockForTest(line * .99));
            String covered = Danger.foreignFunding(hot, fx);
            change(() -> hot.setStockForTest(line * 1.01));
            line("money from abroad is amber once the vault holds less against it than PANIC_BACKING", covered, MoneyBench.NONE, Danger.foreignFunding(hot, fx), MoneyBench.WARN);
        } else {
            change(() -> hot.setStockForTest(1));
            line("money from abroad with no vault against it is amber", none, MoneyBench.NONE, Danger.foreignFunding(hot, fx), MoneyBench.WARN);
        }
        change(() -> hot.startStopForTest("the fixture's"));
        line("...and red while it is leaving", none, MoneyBench.NONE, Danger.foreignFunding(hot, fx), MoneyBench.BAD);
        change(() -> hot.restore(flows));
    }

    /** Slots of CentralBank.toSaveArray() and PriceIndex.toSaveArray(), asserted by the fixtures they cause. */
    static final int TREASURY = 1, CURRENCY = 4, MONTHS_SEEN = 4, YEAR = 5;

    /** A price index whose year's rise is this. */
    static void yearOf(PriceIndex px, double[] saved, double rise) {
        px.restore(saved);
        double[] to = saved.clone();
        int seen = (int) Math.round(saved[MONTHS_SEEN]);
        // The index itself is restruck by restore() from the month before; the month a year back is the next slot's.
        double index = saved[YEAR + Math.floorMod(seen - 1, PriceIndex.WINDOW)];
        to[YEAR + Math.floorMod(seen, PriceIndex.WINDOW)] = index / (1 + rise);
        px.restore(to);
    }

    /** The bank's equity at a cash, by the model: its equity now less what its cash is over it. */
    static double equityAt(Bank bank, double cash) { return bank.equity() - (bank.getCash() - cash); }

    /* ===== 6. one alert, once ===== */

    static void onceOnly() throws Exception {
        out.println("--- 6. the bank under its minimum: said once, where it is measured ---");
        Bank bank = g.getBank();
        double cash = bank.getCash();
        change(() -> bank.setCash(cash + .5 * bank.minimumEquity() - equityAt(bank, cash)));
        check("fixture: the bank is under its minimum", bank.payoutStance() == Bank.Payout.UNDER_MINIMUM, String.valueOf(bank.payoutStance()));
        for (String page : b.pages()) {
            if (!page.startsWith("central/") && !page.startsWith("trade/")) continue;
            b.open(page);
            check(page + " has no card of it", b.words().stream().noneMatch(w -> w.contains("under the minimum") || w.contains("under its minimum")), b.words().toString());
        }
        b.open("bank/Capital & owners");
        check("Capital & owners says it beside its gauge", b.words().contains("UNDER ITS MINIMUM"), b.words().toString());
        out.println("--- 6. the bank failed: its rescue is whole where a door lands, and one line everywhere else ---");
        change(() -> bank.setCash(cash - 1.1 * equityAt(bank, cash)));
        check("fixture: the bank has failed", bank.isInsolvent() && bank.getBranches() > 0, String.valueOf(bank.equity()));
        for (String page : b.pages()) {
            if (!page.startsWith("bank")) continue;
            b.open(page);
            List<String> says = b.words();
            int cards = count(says, RESCUE), times = count(says, FAILED);
            check(page + (WHOLE.contains(page) ? " has the rescue's card, once" : " has the failure's line once and no card"),
                    times == 1 && cards == (WHOLE.contains(page) ? 1 : 0), times + " and " + cards + " of " + says);
            if (WHOLE.contains(page)) continue;
            check("...and the line is the door to the page with the card", b.press(FAILED) && "bank/Capital & owners".equals(b.bankAt()) && count(b.words(), RESCUE) == 1, b.bankAt());
        }
        for (String page : b.pages()) {
            if (!page.startsWith("central/") && !page.startsWith("trade/")) continue;
            b.open(page);
            check(page + " has neither", count(b.words(), RESCUE) + count(b.words(), FAILED) == 0, b.words().toString());
        }
        change(() -> bank.setCash(cash));
    }

    /** The pages that draw the bank's action cards whole, a word of the rescue's card alone, and the failure's title. */
    static final List<String> WHOLE = List.of("bank", "bank/Overview", "bank/Capital & owners");
    static final String RESCUE = "OF IT, THE CAPITAL TO REOPEN", FAILED = "The bank has failed";

    static int count(List<String> words, String said) { return java.util.Collections.frequency(words, said); }

    /* ===== 7. kept ===== */

    static void kept() throws Exception {
        out.println("--- 7. a page in the panel is kept, and equal to one built new ---");
        KeptBench bench = FollowBench.fx(() -> new KeptBench(g));
        FollowBench.fx(() -> {
            bench.narrow(true);
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        List<KeptBench.Page> pages = FollowBench.fx(() -> {
            List<KeptBench.Page> all = new ArrayList<>();
            all.add(bench.central("the Bank's choice", null));
            all.add(bench.bank());
            for (String p : KeptBench.bankPages()) all.add(bench.bank("the Bank's " + p, "in", p, false));
            all.add(bench.bank("the Bank's Profit statement", "in", "Profit", true));
            all.add(bench.bank("the Bank's Balance sheet statement", "in", "Balance sheet", true));
            for (String p : KeptBench.centralPages()) all.add(bench.central("the central bank's " + p, p));
            for (String p : KeptBench.tradePages()) all.add(bench.trade("Trade's " + p, p));
            List<Integer> partners = bench.tradePartners(1);
            if (!partners.isEmpty()) all.add(bench.tradeNation("a partner's page", partners.get(0)));
            return all;
        });
        check("every page of the two tabs is here (" + pages.size() + ")", pages.size() >= b.pages().size());
        for (KeptBench.Page p : pages) {
            KeptCheck.arrive(bench, p);
            Object[] r = FollowBench.fx(() -> {
                KeptCheck.month(g);
                bench.drawKept(p);
                bench.passes();
                int[] month = bench.counts(p);
                java.util.Set<javafx.scene.Node> before = bench.nodesOnPage();
                bench.drawKept(p);
                bench.passes();
                int again = bench.counts(p)[0];
                java.util.Set<javafx.scene.Node> after = new java.util.HashSet<>(bench.nodesOnPage());
                after.removeAll(before);
                return new Object[] {again, month[0], month[1], KeptCheck.againstNew(bench, p), after.size()};
            });
            check(p.name() + ": a redraw of the same month leaves every node of it, a month hands back nine in ten (" + r[2] + " of " + ((int) r[1] + (int) r[2]) + ")",
                    (int) r[0] == 0 && (int) r[4] == 0 && (int) r[1] * 10L <= (int) r[1] + (int) r[2], r[0] + " made again, " + r[4] + " other, " + r[1] + " made by the month");
            check("...and it is equal to the page built new", r[3] == null, String.valueOf(r[3]));
        }
        // The panel and the wide page share no node: there and back, equal to one built new.
        for (KeptBench.Page p : pages) {
            KeptCheck.arrive(bench, p);
            String differs = FollowBench.fx(() -> {
                bench.narrow(false);
                bench.drawKept(p);
                bench.passes();
                String wide = KeptCheck.againstNew(bench, p);
                bench.narrow(true);
                bench.drawKept(p);
                bench.passes();
                String panel = KeptCheck.againstNew(bench, p);
                return wide != null ? "wide: " + wide : panel;
            });
            check(p.name() + ": wide and back in the panel, equal to one built new", differs == null, differs);
        }
    }
}
