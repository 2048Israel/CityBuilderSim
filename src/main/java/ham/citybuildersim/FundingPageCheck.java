package ham.citybuildersim;

import ham.citybuildersim.GapFunding.Way;
import ham.citybuildersim.ui.BorrowBench;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.FundingBench;
import ham.citybuildersim.ui.FundingBench.Press;
import ham.citybuildersim.ui.KeptBench;
import ham.citybuildersim.ui.Palette;
import ham.citybuildersim.ui.Pieces;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The two funding pages are wired to the model behind them: Build's page and the land office's, in the game's own window
 * (ui/BuildScreen, ui/LandScreen; ui/FundingBench).
 *
 * WHY (UX16, 2026-12-03). Jerus, 2026-11-27, on the page "buy on credit" opens: "should also be updated and show a few more options", and
 * "a quick (change duration) dropdown". GapFundingCheck proves the model - GapFunding's ways and terms, the overdraft's room, what the cash
 * covers - and a screen can still be wrong where a model is right: a card quoted at another term than the one it names, a dropdown that
 * moves a field and not the page, a button that books what is no longer shown, an overdraft pressed with no room, a door that opens the
 * borrow screen on another ask. Every figure a card shows is the model's for the term it names, and every button books exactly what its
 * card shows - on both pages.
 *
 * What this has to prove (BorrowCheck's trading town, its bidders handed what fills a sale, a house run short by half, five plots short by
 * half; each page in a window of its own):
 *
 *   1. The press opens today's page: a short run, a short purchase, is not placed and books nothing; the cards stand at GapFunding's
 *      default terms and their quotes are the old page's to the bit (Game's own, and the land office's LandMap.card()'s), written on the page.
 *   2. The dropdown: each term picked, through the chips the player presses, re-quotes its card at that term - GapFunding.paper() at the
 *      page's cap, to the bit, written on the page - and the other card keeps its own; the pick survives the page drawn again as a month's
 *      redraw draws it; a new press opens at today's terms again; the land office's map card stays at today's whatever its page's
 *      dropdowns say.
 *   3. Each card's button books exactly its card's quote, at a term off the default: the principal up by its face, the cash by its cash
 *      less the order paid, the coupon a month by its own, the city's debt by its face, to the cent; and the order is placed.
 *   4. The overdraft: the card's figures are GapFunding.overdraft()'s; its button places the order with the cash under by what the card
 *      says it adds, the city's debt up by it, nothing issued, and nothing else goes under; with the room short, or the ceiling reached,
 *      its button is held and a press places nothing.
 *   5. Only what the cash covers: its press places exactly what the model says the cash covers, nothing borrowed, and on Build what is
 *      left of a cut order is back on its card when the run came from the cards.
 *   6. More ways to borrow: its press shows Finances' Borrow page with the borrow screen's ask GapFunding.moreAsk() for the page's gap and
 *      the bond's term the dropdown names.
 *   7. The months after each press close in the money audit, to its tolerance.
 *   8. The line under each paper card (WGB1, Jerus's borrowing screenshots of 2026-12-14): the stop set against the same paper at the
 *      same term with nothing asked - Borrow's fair yield for the term at no face, to the bit - so the points it lays on the ask are the
 *      ask's and not the term's; it says when a shorter term is the saving, or when to ask for less, and its colour is the ask's cost.
 *   9. A press drawn before a reform and let go after it (REV-CUR1 delta 4, 1 and 2): Build's, the land office's and the map's bond and
 *      bill issue nothing and place nothing, the pair refused together, and the inbox says why; "More ways to borrow" carries no ask.
 *  10. THE PRESS SWEEP (REV-CUR1 delta 5): each funding press - Build's and the office's paper cards, the vault's dollar loans, the map's
 *      bond and its note's chip - held across a reform, the mouse alone, Space under the hand, an arrow and Space, books nothing, places
 *      nothing and tells; the map's own controls (Select every offer, Fit, Back, All the ways to pay) and More ways work after a reform.
 */
public final class FundingPageCheck {

    static int fails = 0;
    static int asserted = 0;
    static PrintStream out;
    static PrintStream quiet;

    /** The model's unit is a thousand, so a cent is a hundred-thousandth of it. */
    static final double CENT = BorrowCheck.CENT;

    /** How many of the order the fixture asks for: several, so the cash can cover some and not all. */
    static final long ORDER = GapFundingCheck.ORDER;

    /** Jerus's terms off the default, for the books: a bond of 10 years and a bill of 12 months (each is one the dropdown offers, and neither is today's). */
    static final int BOND_TERM = 10;
    static final int BILL_TERM = 12;

    /** The months played after each press, for section 7. */
    static final int MONTHS = 2;

    static void check(String label, boolean ok) {
        asserted++;
        if (!ok) fails++;
        out.printf("  %-118s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void cent(String label, double actual, double expected) {
        asserted++;
        boolean ok = Math.abs(actual - expected) <= Math.max(CENT, 1e-12 * Math.abs(expected));
        if (!ok) fails++;
        out.printf("  %-118s %s%n", label, ok ? "OK" : String.format("FAIL  %,.9f, expected %,.9f", actual, expected));
    }

    static void bit(String label, double actual, double expected) {
        asserted++;
        boolean ok = Double.compare(actual, expected) == 0;
        if (!ok) fails++;
        out.printf("  %-118s %s%n", label, ok ? "OK" : String.format("FAIL  %.17g, expected %.17g", actual, expected));
    }

    /** A step that may fail to run at all: the section it is in is reported failed, and the next section runs. */
    interface Work<T> { T run() throws Exception; }

    public static void main(String[] args) {
        out = System.out;
        quiet = new PrintStream(OutputStream.nullOutputStream());
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("FundingPageCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        // The town is BorrowCheck's, built through DebtMoneysCheck's quiet months; what the model and the window print stays out of the log.
        BorrowCheck.out = out;
        BorrowCheck.quiet = quiet;
        DebtMoneysCheck.out = out;
        DebtMoneysCheck.quiet = quiet;
        GapFundingCheck.out = out;
        GapFundingCheck.quiet = quiet;
        System.setOut(quiet);
        out.println("=== FundingPageCheck: the two funding pages are wired to GapFunding (UX16) ===");
        GameFiles files = GameFiles.scratch("fundingpagecheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        section("1", FundingPageCheck::today);
        section("2", FundingPageCheck::dropdown);
        section("3", FundingPageCheck::eachBooks);
        section("4", FundingPageCheck::overdraft);
        section("5", FundingPageCheck::cashCovers);
        section("6", FundingPageCheck::more);
        section("7", FundingPageCheck::audit);
        section("8", FundingPageCheck::askLine);
        section("9", FundingPageCheck::reformed);
        section("10", FundingPageCheck::sweep);
        out.printf("%nFundingPageCheck: %d assertions, %d failed%n", asserted, fails);
        System.exit(fails == 0 ? 0 : 1);
    }

    static void section(String n, Work<Void> work) {
        try {
            work.run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
            out.println("  section " + n + " did not run to its end: " + t + "                                  FAIL");
        }
    }

    /* ----- the fixtures: a town and its window, a page opened on a short order ----- */

    /** A town and the window on it. */
    record Win(Game g, FundingBench b) {
        GapFundingCheck.Books books() { return GapFundingCheck.Books.of(g); }
    }

    static Win open(String label) throws Exception {
        Game g = FollowBench.fx(() -> BorrowCheck.town(label));
        return new Win(g, new FundingBench(g));
    }

    /** Finished and building, of this building: what a placed order adds to. */
    static long built(Game g, BuildingsTemplate t) {
        BuildingManager m = g.getBuildingManager();
        return m.countByName(t.getName()) + m.underConstructionByName(t.getName());
    }

    /** One funding page, as the harness meets it: how a press opens it, what its screen computes, and what the model says of the same order. */
    abstract static class Page {
        final Win w;
        final Game g;
        final FundingBench b;
        /** What the page is called in a line, and the screen it is on. */
        final String name, screen;

        Page(Win w, String name, String screen) {
            this.w = w;
            this.g = w.g();
            this.b = w.b();
            this.name = name;
            this.screen = screen;
        }

        /** A new press on the order: the page opens, the order is not placed. */
        abstract void opens() throws Exception;
        /** The paper cards the screen computes now, the bond's first. */
        abstract List<FundingBench.Card> cards() throws Exception;
        /** What the order is short of, by the model. */
        abstract double gap();
        /** What the order costs, by the model: the run's invoice, the plots' price. */
        abstract double invoice();
        /** The cap the page's previews are quoted at. */
        abstract Auction.Cap cap() throws Exception;
        /** The terms the page holds: {the bill's months, the bond's years}. */
        abstract int[] terms() throws Exception;
        /** Which dropdown is unfolded. */
        abstract Way unfolded() throws Exception;
        /** The overdraft card's quote, as the screen computes it. */
        abstract GapFunding.Quote overdraft() throws Exception;
        /** How much of the order stands placed: houses ordered, plots bought. */
        abstract long placed();
        /** How much was asked. */
        abstract long total();
        /** The old page's quote for this paper, at today's term. */
        abstract DebtQuote old(Way way) throws Exception;
        /** Whether another short order is refused, nothing booked. */
        abstract boolean refusesAnother() throws Exception;
        /** What the card of that way runs when pressed, as the page works it out now; on the land page, `map` the map's card's (REV-CUR1 delta 4). */
        abstract Runnable action(Way way, boolean map) throws Exception;

        /** Whether the page's funding is on show: Build's page is a screen of its own. */
        boolean onPage() throws Exception { return b.screen().equals(screen); }

        void close() throws Exception { b.shut(); }
    }

    /** Build's page: a run of ORDER houses placed as the card's Build places it. */
    static final class BuildPage extends Page {
        final BuildingsTemplate house;
        final LinkedHashMap<BuildingsTemplate, Long> run;
        boolean cards = true;

        BuildPage(Win w, BuildingsTemplate house, LinkedHashMap<BuildingsTemplate, Long> run) {
            super(w, "Build's page", "showBuildFunding");
            this.house = house;
            this.run = run;
        }

        @Override void opens() throws Exception {
            if (b.place(run, house, cards)) throw new IllegalStateException("the press placed a run the cash does not cover");
        }
        @Override List<FundingBench.Card> cards() throws Exception { return b.buildCards(run, house); }
        @Override double gap() { return g.buildFundingGap(run); }
        @Override double invoice() { return g.buildRunInvoice(run); }
        @Override Auction.Cap cap() throws Exception { return b.buildCap(); }
        @Override int[] terms() throws Exception { return b.buildTerms(); }
        @Override Way unfolded() throws Exception { return b.buildOpen(); }
        @Override GapFunding.Quote overdraft() throws Exception { return b.buildOverdraft(run); }
        @Override Runnable action(Way way, boolean map) throws Exception { return b.buildAction(run, house, way); }
        @Override long placed() { return built(g, house); }
        @Override long total() { return ORDER; }
        @Override DebtQuote old(Way way) throws Exception {
            // The page of before: Game's own quote at today's term and the page's cap, as BuildScreen.runOffers() quoted it.
            return way == Way.BOND ? g.quoteLongBondForCash(gap(), Game.BUILD_BOND_YEARS, g.issueLot("Term"), cap())
                    : g.quoteTBill(gap(), Game.BUILD_NOTE_MONTHS, g.issueLot("Note"), cap());
        }
        @Override boolean refusesAnother() throws Exception {
            GapFundingCheck.Books before = w.books();
            Game.BuildResult r = b.on(() -> g.buildStack(house, 1, false));
            return r == Game.BuildResult.NEEDS_FUNDING && w.books().same(before);
        }
    }

    /** The land office's page: five plots bought as the map's card's Buy buys them. */
    static final class LandPage extends Page {
        final List<Integer> ids;

        LandPage(Win w, List<Integer> ids) {
            super(w, "the land office's page", "showLandMenu");
            this.ids = new java.util.ArrayList<>(ids);
        }

        /** The plots again where a fresh press of the sweep bought any (REV-CUR1 delta 7, 9: the press after a reform buys): the next ones offered. */
        void fresh() {
            if (ids.stream().noneMatch(id -> bought(g, id))) return;
            List<Integer> next = g.nextLandParcels(ids.size());
            ids.clear();
            ids.addAll(next);
        }

        /** The funding unfolds in the land office (UX21 S7b: it was a screen of its own): the office on show with these plots' funding open on it. */
        @Override boolean onPage() throws Exception { return b.screen().equals(screen) && ids.equals(b.landFunding()); }
        @Override void opens() throws Exception { b.openLand(ids); }
        @Override List<FundingBench.Card> cards() throws Exception { return b.landCards(ids); }
        @Override double gap() { return g.landCashGap(ids); }
        @Override double invoice() { return g.landPriceLocal(ids); }
        @Override Auction.Cap cap() { return Auction.Cap.DEFAULT; }
        @Override int[] terms() throws Exception { return b.landTerms(); }
        @Override Way unfolded() throws Exception { return b.landOpen(); }
        @Override GapFunding.Quote overdraft() throws Exception { return b.landOverdraft(ids); }
        @Override Runnable action(Way way, boolean map) throws Exception { return b.landAction(ids, way, map); }
        @Override long placed() { return ids.stream().filter(id -> bought(g, id)).count(); }
        @Override long total() { return ids.size(); }
        @Override DebtQuote old(Way way) {
            // The page of before: the map card's own loans (LandMap.card()), which the funding page offered at today's terms.
            LandMap.Card c = LandMap.card(g, ids);
            return way == Way.BOND ? c.bond() : c.note();
        }
        @Override boolean refusesAnother() throws Exception {
            GapFundingCheck.Books before = w.books();
            int n = b.on(() -> g.buyLandParcels(g.nextLandParcels(1)));
            return n == 0 && w.books().same(before);
        }
    }

    /** True when this plot is no longer on the shelf: it was bought. */
    static boolean bought(Game g, int id) {
        return g.getLandManager().getMarket().find(id) == null;
    }

    /** A page on a short order, its window open: the cash covers this share of the order's invoice. */
    static Page page(boolean land, String label, double share) throws Exception {
        Win w = open(label);
        if (land) {
            List<Integer> ids = w.g().nextLandParcels(5);
            double price = w.g().landPriceLocal(ids);
            w.b().change(() -> w.g().setCashForTest(price * share));
            return new LandPage(w, ids);
        }
        BuildingsTemplate h = GapFundingCheck.house(w.g());
        LinkedHashMap<BuildingsTemplate, Long> run = GapFundingCheck.run(h, ORDER);
        w.b().on(() -> GapFundingCheck.shortOf(w.g(), run, share));
        return new BuildPage(w, h, run);
    }

    /** The work taking a page, and handing nothing back. */
    interface PageWork { void run(Page p) throws Exception; }

    /** Both pages, one after the other, each closed when its work is done. */
    static void bothPages(String label, double share, PageWork work) throws Exception {
        for (boolean land : new boolean[] {false, true}) {
            Page p = page(land, label + (land ? "-land" : "-build"), share);
            try {
                work.run(p);
            } finally {
                p.close();
            }
        }
    }

    /* ----- what the harness reads of a card ----- */

    static FundingBench.Card cardOf(List<FundingBench.Card> cards, Way way) {
        for (FundingBench.Card c : cards) if (c.way() == way) return c;
        throw new IllegalStateException("no " + way + " card among " + cards.size());
    }

    static Press pressOf(Way way) {
        return way == Way.BOND ? Press.BOND : Press.BILL;
    }

    /** What a card's dropdown chip says: the term picked and a folded arrow. */
    static String chip(Way way, int term) {
        return FundingBench.termWords(way, term) + " ▾";
    }

    /** The card as the page draws it: its name, rate line, ending, and the face and the cash it brings, each on the sheet. */
    static boolean shows(List<String> says, FundingBench.Card c) {
        return says.contains(c.name()) && says.contains(c.rate()) && says.contains(c.ending())
                && says.contains(FundingBench.money(c.quote().faceValue())) && says.contains(FundingBench.money(c.quote().cashReceived()));
    }

    /** Whether one line on the sheet carries every one of these figures. */
    static boolean line(List<String> says, String... parts) {
        outer:
        for (String s : says) {
            for (String p : parts) if (!s.contains(p)) continue outer;
            return true;
        }
        return false;
    }

    static int slot(Way way) {
        return way == Way.BILL ? 0 : 1;
    }

    /* ----- 1. the press opens today's page ----- */

    static Void today() throws Exception {
        out.println("--- 1. the press opens today's page: today's terms, the old page's quotes, nothing booked ---");
        bothPages("fp-today", .5, p -> {
            String on = p.name + ": ";
            GapFundingCheck.Books before = p.w.books();
            long was = p.placed();
            p.opens();
            check(on + "fixture: the order is short of the cash, by a gap the model sums", p.gap() > 0 && p.g.getCash() < p.invoice());
            check(on + "the press opens the funding page, and places nothing", p.onPage() && p.placed() == was);
            check(on + "...and books nothing: the cash, the paper, the coupon, the debt and the month are as they were", p.w.books().same(before));
            if (p instanceof BuildPage) {
                check(on + "fixture: the cap is automatic building's, the page's own until its chips move it", p.cap().equals(p.g.getAutoBuilder().getCap()));
            }
            List<FundingBench.Card> cards = p.cards();
            check(on + "two paper cards, the bond's first and the bill's second", cards.size() == 2 && cards.get(0).way() == Way.BOND && cards.get(1).way() == Way.BILL);
            List<String> says = p.b.says();
            for (FundingBench.Card c : cards) {
                int today = GapFunding.defaultTerm(c.way());
                String named = GapFunding.name(c.way(), today);
                check(on + "the " + named + "'s card opens at today's term, and says it", c.term() == today && c.name().equals(named));
                check(on + named + ": its quote is the old page's, to the bit", Borrowing.same(c.quote(), p.old(c.way())));
                GapFunding.Quote q = GapFunding.paper(p.g, c.way(), p.gap(), today, p.cap());
                check(on + named + ": ...and GapFunding.paper()'s at today's term and the page's cap", Borrowing.same(c.quote(), q.paper()));
                check(on + named + ": the page draws it, its figures and its dropdown at today's term", shows(says, c) && says.contains(chip(c.way(), today)));
            }
            int[] terms = p.terms();
            check(on + "the terms the page holds are today's, and no dropdown is unfolded",
                    terms[slot(Way.BILL)] == GapFunding.defaultTerm(Way.BILL) && terms[slot(Way.BOND)] == GapFunding.defaultTerm(Way.BOND) && p.unfolded() == null);
            fileAskLines(p, cards, says);
        });
        return null;
    }

    /* ----- 2. the dropdown ----- */

    static Void dropdown() throws Exception {
        out.println("--- 2. the dropdown: each term picked quotes its card at that term, and the pick is kept ---");
        bothPages("fp-pick", .5, p -> {
            String on = p.name + ": ";
            p.opens();
            GapFundingCheck.Books before = p.w.books();
            int[] now = {GapFunding.defaultTerm(Way.BILL), GapFunding.defaultTerm(Way.BOND)};
            for (Way way : List.of(Way.BOND, Way.BILL)) {
                Way other = way == Way.BOND ? Way.BILL : Way.BOND;
                p.b.unfold(way);
                List<String> unfolded = p.b.says();
                boolean all = true;
                for (int t : GapFunding.terms(way)) all &= unfolded.contains(FundingBench.termWords(way, t));
                check(on + "the " + way + " card's dropdown unfolds on its chip, and shows every term GapFunding offers", all && p.unfolded() == way);
                p.b.unfold(way);
                check(on + "...and its chip folds it again", p.unfolded() == null);
                for (int term : GapFunding.terms(way)) {
                    int prev = now[slot(way)];
                    p.b.pick(way, term);
                    now[slot(way)] = term;
                    String named = GapFunding.name(way, term);
                    List<FundingBench.Card> cards = p.cards();
                    FundingBench.Card c = cardOf(cards, way);
                    GapFunding.Quote q = GapFunding.paper(p.g, way, p.gap(), term, p.cap());
                    List<String> says = p.b.says();
                    check(on + named + ": picked, the card names it and the page holds it, the dropdown folded", c.term() == term && c.name().equals(named)
                            && p.terms()[slot(way)] == term && p.unfolded() == null);
                    check(on + named + ": its quote is GapFunding.paper() at that term and the page's cap, to the bit", Borrowing.same(c.quote(), q.paper()));
                    check(on + named + ": its rate line writes the quote's yield and the model's month's cost",
                            c.rate().contains(FundingBench.pct2(q.paper().marketRate())) && c.rate().contains(FundingBench.money(q.monthly())));
                    check(on + named + ": the page draws it, its figures and its dropdown at that term", shows(says, c) && says.contains(chip(way, term)));
                    if (prev != term) {
                        check(on + named + ": fixture: its quote differs from the " + GapFunding.name(way, prev) + "'s, so a card left at the term before fails the check above",
                                !Borrowing.same(c.quote(), GapFunding.paper(p.g, way, p.gap(), prev, p.cap()).paper()));
                    }
                    FundingBench.Card o = cardOf(cards, other);
                    check(on + named + ": the " + other + " card keeps the term it had (" + now[slot(other)] + "), and its quote", o.term() == now[slot(other)]
                            && Borrowing.same(o.quote(), GapFunding.paper(p.g, other, p.gap(), now[slot(other)], p.cap()).paper()));
                }
            }
            check(on + "picking every term booked nothing: the cash, the paper, the debt and the month", p.w.books().same(before));

            // Off today's, the pick survives the page drawn again as a month's redraw draws it.
            int bond = GapFunding.BOND_YEARS[GapFunding.BOND_YEARS.length - 1], bill = GapFunding.BILL_MONTHS[0];
            p.b.pick(Way.BOND, bond);
            p.b.pick(Way.BILL, bill);
            p.b.redraw();
            List<FundingBench.Card> again = p.cards();
            List<String> says = p.b.says();
            check(on + "drawn again, the page still holds the terms picked (" + bond + " years, " + bill + " months)", p.terms()[slot(Way.BOND)] == bond
                    && p.terms()[slot(Way.BILL)] == bill && p.onPage());
            check(on + "...its cards are at them, quoted as the model quotes them", cardOf(again, Way.BOND).term() == bond && cardOf(again, Way.BILL).term() == bill
                    && Borrowing.same(cardOf(again, Way.BOND).quote(), GapFunding.paper(p.g, Way.BOND, p.gap(), bond, p.cap()).paper())
                    && Borrowing.same(cardOf(again, Way.BILL).quote(), GapFunding.paper(p.g, Way.BILL, p.gap(), bill, p.cap()).paper()));
            check(on + "...and its dropdowns say them", says.contains(chip(Way.BOND, bond)) && says.contains(chip(Way.BILL, bill)));

            if (p instanceof LandPage lp) {
                // The map's card is the one-click order's: today's terms, to the bit, whatever the page's dropdowns say.
                List<FundingBench.Card> map = lp.b.mapCards(lp.ids);
                boolean today = map.size() == 2;
                for (FundingBench.Card c : map) {
                    int term = GapFunding.defaultTerm(c.way());
                    today &= c.term() == term && c.name().equals(GapFunding.name(c.way(), term)) && Borrowing.same(c.quote(), lp.old(c.way()))
                            && Borrowing.same(c.quote(), GapFunding.paper(lp.g, c.way(), lp.gap(), term, lp.cap()).paper());
                }
                check(on + "the map's card stays at today's terms, its quotes LandMap.card()'s, with the page's dropdowns at " + bond + " years and " + bill + " months", today);
            }

            // A new press opens at today's terms again.
            p.opens();
            int[] terms = p.terms();
            List<FundingBench.Card> fresh = p.cards();
            List<String> freshSays = p.b.says();
            check(on + "a new press opens at today's two terms again, nothing unfolded", terms[slot(Way.BILL)] == GapFunding.defaultTerm(Way.BILL)
                    && terms[slot(Way.BOND)] == GapFunding.defaultTerm(Way.BOND) && p.unfolded() == null);
            boolean today = true;
            for (FundingBench.Card c : fresh) {
                int term = GapFunding.defaultTerm(c.way());
                today &= c.term() == term && Borrowing.same(c.quote(), GapFunding.paper(p.g, c.way(), p.gap(), term, p.cap()).paper())
                        && freshSays.contains(chip(c.way(), term));
            }
            check(on + "...its cards, their quotes and its dropdowns at today's", today);
        });
        return null;
    }

    /* ----- 3. each card's button books what its card shows ----- */

    static Void eachBooks() throws Exception {
        out.println("--- 3. each card's button books exactly its card's quote, at a term off the default, and places the order ---");
        for (boolean land : new boolean[] {false, true}) {
            for (Way way : List.of(Way.BOND, Way.BILL)) {
                int term = way == Way.BOND ? BOND_TERM : BILL_TERM;
                Page p = page(land, "fp-books-" + way + (land ? "-land" : "-build"), .5);
                try {
                    String on = p.name + ", " + GapFunding.name(way, term) + ": ";
                    p.opens();
                    p.b.pick(way, term);
                    FundingBench.Card c = cardOf(p.cards(), way);
                    DebtQuote q = c.quote();
                    check(on + "fixture: it is a term off the default, the dropdown offers it, and the card is quoted at it",
                            term != GapFunding.defaultTerm(way) && GapFunding.offered(way, term) && c.term() == term && q.duration() == term);
                    check(on + "fixture: the card's quote raises the gap, so its button is live", q.cashReceived() >= p.gap()
                            && !p.b.buttons().get(pressOf(way).ordinal()).held());
                    GapFundingCheck.Books before = p.w.books();
                    double invoice = p.invoice();
                    long was = p.placed();
                    p.b.press(pressOf(way));
                    GapFundingCheck.Books after = p.w.books();
                    cent(on + "the principal is up by the card's face", after.principal() - before.principal(), q.faceValue());
                    cent(on + "the cash is up by the card's cash, less the order paid", after.cash() - before.cash(), q.cashReceived() - invoice);
                    cent(on + "the coupon a month is up by the card's monthly interest", after.coupon() - before.coupon(), q.monthlyInterest());
                    cent(on + "the city's debt is up by the card's face", after.debt() - before.debt(), q.faceValue());
                    check(on + "the order is placed: all " + p.total() + ", and the funding page is left", p.placed() - was == p.total() && !p.onPage());
                    played(p, way == Way.BOND ? BOND : BILL);
                } finally {
                    p.close();
                }
            }
        }
        return null;
    }

    /* ----- 4. the overdraft ----- */

    /** The central bank's ceiling set so that its room holds the order twice over: months of the trailing revenue, as GapFundingCheck sets it. */
    static void roomFor(Page p, double adds) throws Exception {
        CentralBank cb = p.g.getCentralBank();
        p.b.change(() -> cb.setAdvancesCeilingMonths(Math.min(CentralBank.MAX_ADVANCES_CEILING,
                (cb.getAdvancesToTreasury() + adds) / Math.max(1e-9, cb.ceilingAt(1)))));
    }

    static Void overdraft() throws Exception {
        out.println("--- 4. the overdraft: the card is the model's, its button books what it adds, and held it books nothing ---");
        bothPages("fp-overdraft", .5, p -> {
            String on = p.name + ": ";
            double invoice = p.invoice();
            roomFor(p, invoice);
            p.opens();
            GapFunding.Quote m = GapFunding.overdraft(p.g, invoice);
            GapFunding.Quote s = p.overdraft();
            check(on + "fixture: the order is short, and the overdraft's room holds what it adds", p.gap() > 0 && m.covers() && m.gap() > 0);
            bit(on + "the card adds what the model says: GapFunding.overdraft()'s", s.gap(), m.gap());
            cent(on + "...which is the order's invoice past the cash", s.gap(), invoice - p.g.getCash());
            bit(on + "its room is the model's", s.room(), m.room());
            cent(on + "...the central bank's: discretionaryRoom() past the cash", s.room(), p.g.discretionaryRoom() - Math.max(0, p.g.getCash()));
            bit(on + "its rate is the advances' at the policy rate", s.rate(), CentralBank.advanceRate(p.g.getDebtManager().getPolicyRate()));
            bit(on + "its month's cost is the advances' interest on what it adds", s.monthly(), CentralBank.interestOn(m.gap(), p.g.getDebtManager().getPolicyRate()));
            List<String> says = p.b.says();
            check(on + "the page draws the card: what it adds, the room left, and the rate with the month's cost",
                    says.contains(FundingBench.money(s.gap())) && says.contains(FundingBench.money(s.room()))
                    && line(says, FundingBench.pct2(s.rate()), FundingBench.money(s.monthly())));
            FundingBench.Look look = p.b.buttons().get(Press.OVERDRAFT.ordinal());
            check(on + "its button is live: it is not held", !look.held());
            GapFundingCheck.Books before = p.w.books();
            long was = p.placed();
            p.b.press(Press.OVERDRAFT);
            GapFundingCheck.Books after = p.w.books();
            cent(on + "pressed, the cash is under by what the card said it adds", after.cash(), -s.gap());
            cent(on + "the city's debt is up by that, to the cent", after.debt() - before.debt(), s.gap());
            check(on + "no paper was issued for it: the principal and the coupon are as they were",
                    Double.compare(after.principal(), before.principal()) == 0 && Double.compare(after.coupon(), before.coupon()) == 0);
            check(on + "the order is placed: all " + p.total() + ", and the funding page is left", p.placed() - was == p.total() && !p.onPage());
            check(on + "once placed, nothing else goes under: another short order is refused, nothing booked", p.refusesAnother());
            played(p, OVERDRAFT);
        });

        bothPages("fp-overdraft-short", .5, p -> {
            String on = p.name + ", the room short: ";
            double invoice = p.invoice();
            CentralBank cb = p.g.getCentralBank();
            // The room set to half of what the order adds: some room, not enough.
            p.b.change(() -> cb.setAdvancesCeilingMonths((cb.getAdvancesToTreasury() + p.g.overdraftDrawn(invoice) / 2) / Math.max(1e-9, cb.ceilingAt(1))));
            p.opens();
            GapFunding.Quote m = GapFunding.overdraft(p.g, invoice);
            GapFunding.Quote s = p.overdraft();
            check(on + "fixture: the overdraft has room, but less than the order adds", m.room() > 0 && m.room() < m.gap() && !m.covers());
            bit(on + "the card's room is the model's", s.room(), m.room());
            bit(on + "...and what it adds", s.gap(), m.gap());
            FundingBench.Look look = p.b.buttons().get(Press.OVERDRAFT.ordinal());
            check(on + "its button is held, and says by how much the room is short", look.held() && look.main().contains(FundingBench.money(m.gap() - m.room())));
            GapFundingCheck.Books before = p.w.books();
            long was = p.placed();
            p.b.press(Press.OVERDRAFT);
            check(on + "pressed, nothing is placed, nothing moves, and the funding page stays", p.placed() == was && p.w.books().same(before) && p.onPage());

            p.b.change(() -> cb.setAdvancesCeilingMonths(0));
            GapFunding.Quote none = p.overdraft();
            check(on + "fixture: the ceiling at nothing leaves no room, and the model says it does not cover", p.g.overdraftRoom() == 0 && none.room() == 0
                    && !GapFunding.overdraft(p.g, invoice).covers());
            FundingBench.Look held = p.b.buttons().get(Press.OVERDRAFT.ordinal());
            check(on + "its button is held", held.held());
            p.b.press(Press.OVERDRAFT);
            check(on + "...and pressed, nothing is placed, nothing moves", p.placed() == was && p.w.books().same(before) && p.onPage());
        });
        return null;
    }

    /* ----- 5. only what the cash covers ----- */

    static Void cashCovers() throws Exception {
        out.println("--- 5. only what the cash covers: exactly what the model says it covers, nothing borrowed ---");
        // Build, a run of one order from its card: the count typed is cut, and what is left is put back on the card.
        {
            BuildPage p = (BuildPage) page(false, "fp-cash-build", .5);
            try {
                String on = p.name + ": ";
                BuildingsTemplate h = p.house;
                LinkedHashMap<BuildingsTemplate, Long> covered = p.g.buildRunCovered(p.run);
                long n = covered.getOrDefault(h, 0L);
                p.b.order(h.getName(), ORDER);
                p.opens();
                check(on + "fixture: the cash covers some of the order and not all (" + n + " of " + ORDER + ")", n > 0 && n < ORDER);
                double coveredInvoice = p.g.buildRunInvoice(covered), cash = p.g.getCash();
                FundingBench.Look look = p.b.buttons().get(Press.CASH.ordinal());
                check(on + "its button is live, and says the count and the price the model gives", !look.held() && look.main().contains(n + " of " + ORDER)
                        && look.main().contains(FundingBench.money(coveredInvoice)) && look.main().equals(p.b.coveredWords(p.run, covered)));
                GapFundingCheck.Books before = p.w.books();
                long was = p.placed();
                p.b.press(Press.CASH);
                check(on + "pressed, exactly what the model says the cash covers is placed (" + n + ")", p.placed() - was == n);
                cent(on + "the cash is what it was less what was covered", p.g.getCash(), cash - coveredInvoice);
                check(on + "nothing borrowed: the paper and the debt are as they were, and the cash is not below nothing",
                        Double.compare(p.g.getDebtManager().getAllPrincipal(), before.principal()) == 0
                        && Double.compare(p.g.getCityDebt(), before.debt()) == 0 && p.g.getCash() >= 0);
                check(on + "what is left of the cut order is back on its card: " + (ORDER - n) + " of " + ORDER, p.b.ordered(h.getName()) == ORDER - n);
                played(p, CASH);
            } finally {
                p.close();
            }
        }
        // ...and from where the run is not a card's (the order bar, the console), nothing is put back on any card.
        {
            BuildPage p = (BuildPage) page(false, "fp-cash-build-bar", .5);
            try {
                String on = p.name + ", not from a card: ";
                p.cards = false;
                long n = p.g.buildRunCovered(p.run).getOrDefault(p.house, 0L);
                p.opens();
                long was = p.placed();
                p.b.press(Press.CASH);
                check(on + "the cash's share is placed all the same (" + n + ")", n > 0 && p.placed() - was == n);
                check(on + "...and no card is given the rest back", p.b.ordered(p.house.getName()) == 0);
            } finally {
                p.close();
            }
        }
        // Two orders: the first whole, the second cut; the first is off its card, the second's rest back on it.
        {
            Win w = open("fp-cash-build-two");
            try {
                String on = "Build's page, two orders: ";
                BuildingsTemplate a = GapFundingCheck.house(w.g()), b2 = TreasuryCheck.template(w.g(), "Studio Apartments");
                LinkedHashMap<BuildingsTemplate, Long> both = new LinkedHashMap<>();
                both.put(a, 2L);
                both.put(b2, ORDER);
                double first = w.g().buildRunInvoice(GapFundingCheck.run(a, 2));
                w.b().change(() -> w.g().setCashForTest(first + (w.g().buildRunInvoice(both) - first) / 2));
                LinkedHashMap<BuildingsTemplate, Long> cut = w.g().buildRunCovered(both);
                long cutB = cut.getOrDefault(b2, 0L);
                check(on + "fixture: both orders can go ahead, the first is covered whole and the second cut",
                        w.g().buildRunAhead(both) == both.size() && cut.getOrDefault(a, 0L) == 2 && cutB > 0 && cutB < ORDER);
                w.b().order(a.getName(), 2);
                w.b().order(b2.getName(), ORDER);
                boolean placed = w.b().place(both, a, true);
                check(on + "fixture: the press opens the funding page", !placed && w.b().screen().equals("showBuildFunding"));
                double cash = w.g().getCash(), invoice = w.g().buildRunInvoice(cut);
                long wasA = built(w.g(), a), wasB = built(w.g(), b2);
                FundingBench.Look look = w.b().buttons().get(Press.CASH.ordinal());
                check(on + "its button says the orders and the price the model gives", !look.held() && look.main().contains(cut.size() + " orders")
                        && look.main().contains(FundingBench.money(invoice)));
                GapFundingCheck.Books before = w.books();
                w.b().press(Press.CASH);
                check(on + "pressed, the first order is placed whole and the second cut, as the model says", built(w.g(), a) - wasA == 2 && built(w.g(), b2) - wasB == cutB);
                cent(on + "the cash is what it was less what was covered", w.g().getCash(), cash - invoice);
                check(on + "nothing borrowed, the cash not below nothing", Double.compare(w.g().getDebtManager().getAllPrincipal(), before.principal()) == 0
                        && Double.compare(w.g().getCityDebt(), before.debt()) == 0 && w.g().getCash() >= 0);
                check(on + "the first is off its card, the second's rest back on it (" + (ORDER - cutB) + " of " + ORDER + ")",
                        w.b().ordered(a.getName()) == 0 && w.b().ordered(b2.getName()) == ORDER - cutB);
            } finally {
                w.b().shut();
            }
        }
        // The land office: the first plots in turn the cash pays for, bought as the office buys them.
        {
            Win w = open("fp-cash-land");
            try {
                LandPage p = new LandPage(w, w.g().nextLandParcels(5));
                String on = p.name + ": ";
                double firstTwo = w.g().landPriceLocal(p.ids.subList(0, 2));
                w.b().change(() -> w.g().setCashForTest(firstTwo + w.g().landPriceLocal(p.ids.subList(2, 3)) / 2));
                List<Integer> covered = w.g().landCovered(p.ids);
                check(on + "fixture: the cash covers the first two plots of five, and the third is past it", covered.equals(p.ids.subList(0, 2)) && p.ids.size() > 2);
                p.opens();
                double cash = w.g().getCash(), price = w.g().landPriceLocal(covered);
                FundingBench.Look look = w.b().buttons().get(Press.CASH.ordinal());
                check(on + "its button is live, and says the plots the model gives", !look.held() && look.main().contains(covered.size() + " of " + p.ids.size() + " plots"));
                GapFundingCheck.Books before = w.books();
                w.b().press(Press.CASH);
                boolean exactly = true;
                for (int id : p.ids) exactly &= bought(w.g(), id) == covered.contains(id);
                check(on + "pressed, exactly the plots the model says the cash covers are bought, and no others", exactly && p.placed() == covered.size());
                cent(on + "the cash is what it was less their price", w.g().getCash(), cash - price);
                check(on + "nothing borrowed: the paper and the debt are as they were, and the cash is not below nothing",
                        Double.compare(w.g().getDebtManager().getAllPrincipal(), before.principal()) == 0
                        && Double.compare(w.g().getCityDebt(), before.debt()) == 0 && w.g().getCash() >= 0);
                check(on + "funding folds cleanly after buying only what the cash covers", w.b().landFunding() == null);
                played(p, CASH);
            } finally {
                w.b().shut();
            }
        }
        // REV-LND1-A #1 & #5: stale land funding drops bought plots, never issues a loan for missing plots, and KeptBench stages no funding on an overdrawn water-only shelf.
        {
            Win w = open("fp-cash-land-stale");
            try {
                LandPage p = new LandPage(w, w.g().nextLandParcels(5));
                String on = p.name + ": ";
                double firstTwo = w.g().landPriceLocal(p.ids.subList(0, 2));
                w.b().change(() -> w.g().setCashForTest(firstTwo + w.g().landPriceLocal(p.ids.subList(2, 3)) / 2));
                List<Integer> covered = w.g().landCovered(p.ids);
                List<Integer> rest = p.ids.subList(2, 5);
                p.opens();
                Runnable staleBond = w.b().landAction(p.ids, Way.BOND, false);
                w.b().on(() -> w.g().buyLandParcels(covered));
                check(on + "when two of five funded plots are bought, funding shrinks to the remaining three (" + w.b().landFunding() + ")",
                        rest.equals(w.b().landFunding()));
                FundingBench.Look refreshedBond = w.b().buttons().get(Press.BOND.ordinal());
                check(on + "refreshed bond button offers the remaining three plots, not five (" + refreshedBond.main() + ")",
                        refreshedBond.main().startsWith("Buy 3 plots"));
                GapFundingCheck.Books beforeStale = w.books();
                w.b().letGo(staleBond);
                check(on + "a stale loan button whose plots are no longer all listed issues no debt and buys nothing",
                        w.books().same(beforeStale) && p.placed() == covered.size());
                w.b().press(Press.BOND);
                check(on + "the refreshed bond buys all three remaining plots and closes funding (" + p.placed() + " of 5)",
                        p.placed() == p.ids.size() && w.b().landFunding() == null);

                // Finding 5: KeptBench.landFundingIds() returns null on an overdrawn all-water shelf (never an empty list).
                Game overdrawnWater = LandCheck.dollarCity("fp-overdrawn-water");
                overdrawnWater.setCashForTest(-500);
                overdrawnWater.getLandManager().getMarket().putOffers(List.of(
                        new LandParcel(901, 0, 0, 0, 0, 0, 0, 0,
                                new double[] { 0.1008, 0, 0, 0.1008, 0 }, new int[CityLand.KINDS], new double[CityLand.KINDS], 1.5, 1)));
                List<Integer> keptIds = w.b().on(() -> new KeptBench(overdrawnWater).landFundingIds());
                check(on + "KeptBench.landFundingIds() returns null on an overdrawn all-water shelf (" + keptIds + ")",
                        keptIds == null);
            } finally {
                w.b().shut();
            }
        }
        return null;
    }

    /* ----- 6. more ways to borrow ----- */

    static Void more() throws Exception {
        out.println("--- 6. \"more ways to borrow\": the borrow screen's ask is GapFunding's, for the page's gap and the bond's term ---");
        bothPages("fp-more", .5, p -> {
            String on = p.name + ": ";
            p.opens();
            int years = GapFunding.BOND_YEARS[GapFunding.BOND_YEARS.length - 1];
            p.b.pick(Way.BOND, years);
            double gap = p.gap();
            Borrowing.Ask want = GapFunding.moreAsk(p.g, gap, years, p.cap());
            Borrowing.Ask was = p.b.borrowAsk();
            check(on + "fixture: the bond's dropdown is at " + years + " years, not today's, and the borrow screen holds another ask", years != GapFunding.defaultTerm(Way.BOND)
                    && p.terms()[slot(Way.BOND)] == years && !was.equals(want));
            check(on + "fixture: the ask at the dropdown's term is not the ask at today's, so a door that ignored the dropdown would fail below",
                    !want.equals(GapFunding.moreAsk(p.g, gap, GapFunding.defaultTerm(Way.BOND), p.cap())));
            GapFundingCheck.Books before = p.w.books();
            p.b.door("More ways to borrow");
            Borrowing.Ask ask = p.b.borrowAsk();
            check(on + "the press shows Finances' Borrow page, at home", p.b.financesPage().equals("Borrow / At home"));
            check(on + "the borrow screen's ask is GapFunding.moreAsk() for the page's gap, the bond's term and the page's cap", ask.equals(want));
            check(on + "...a bond at home, at the term the dropdown named", "Term".equals(ask.kind()) && ask.money() == null && ask.term() == years);
            DebtQuote shown = p.b.borrowShown();
            check(on + "its sale raises the gap: the quote the screen shows brings in at least " + FundingBench.money(gap), shown != null && shown.cashReceived() >= gap);
            check(on + "the door booked nothing", p.w.books().same(before));
        });
        return null;
    }

    /* ----- 7. the months after close in the money audit ----- */

    /** What each press was followed by: the months played after it, and whether each closed in the audit. */
    static final Map<String, Boolean> audited = new LinkedHashMap<>();

    /** The press kinds sections 3 to 5 follow with months, in the words they are filed under. */
    static final String BOND = "the bond's button", BILL = "the bill's button", OVERDRAFT = "the overdraft's button", CASH = "only what the cash covers";

    /** Months played on the town after a press of this kind, each audited, filed for section 7. */
    static void played(Page p, String kind) throws Exception {
        for (int m = 1; m <= MONTHS; m++) {
            p.b.on(() -> { BorrowCheck.press(p.g); return null; });
            audited.put(p.name + " > " + kind + ", month " + m, BorrowCheck.closes(p.g));
        }
    }

    static Void audit() {
        out.println("--- 7. the months after each press close in the money audit ---");
        for (Map.Entry<String, Boolean> e : audited.entrySet()) check("the month after closes in the money audit: " + e.getKey(), e.getValue());
        List<String> filed = new ArrayList<>(audited.keySet());
        for (String page : List.of("Build's page", "the land office's page")) {
            for (String kind : List.of(BOND, BILL, OVERDRAFT, CASH)) {
                boolean every = true;
                for (int m = 1; m <= MONTHS; m++) {
                    final int month = m;
                    every &= filed.stream().anyMatch(k -> k.startsWith(page + " > " + kind + ", month " + month));
                }
                check("fixture: " + page + " " + kind + " was pressed and followed by " + MONTHS + " months", every);
            }
        }
        return null;
    }

    /* ----- 8. the credit line under each card (WGB1) ----- */

    /** A credit line's "+X pts for asking this much", read back off the page: 0 for "unchanged by this ask", NaN when it says neither. */
    static double askedOf(String line) {
        Matcher m = Pattern.compile("\\+([0-9]+\\.[0-9]+) pts for asking this much").matcher(line);
        return m.find() ? Double.parseDouble(m.group(1)) : line.contains("unchanged by this ask") ? 0 : Double.NaN;
    }

    /** The colour a credit line should be in, by what the size of the ask costs: DebtQuote's two dials, Palette's three verdicts. */
    static String askVerdict(double askedPoints) {
        return askedPoints >= DebtQuote.ASK_DEAR_POINTS ? Palette.BAD : askedPoints >= DebtQuote.ASK_NOTICED_POINTS ? Palette.WARN : Palette.GOOD;
    }

    /** Section 8's verdicts on each page's credit lines, filed while section 1 has the page open (no town of its own: the suite's budget). */
    static final Map<String, Boolean> askLines = new LinkedHashMap<>();

    /** Files section 8's verdicts on the page open now: each paper card's credit line against the same paper at the same term with nothing asked. */
    static void fileAskLines(Page p, List<FundingBench.Card> cards, List<String> says) throws Exception {
        String on = p.name + ": ";
        List<String> lines = new ArrayList<>();
        for (String s : says) if (s.startsWith("Market rate:")) lines.add(s);
        askLines.put(on + "fixture: one credit line a paper card, in the cards' order", lines.size() == cards.size() && cards.size() == 2);
        if (lines.size() != cards.size()) return;
        for (int i = 0; i < cards.size(); i++) {
            FundingBench.Card c = cards.get(i);
            DebtQuote q = c.quote();
            String drawn = lines.get(i), at = on + c.name() + ": ";
            Auction.Ask ask = q.auction().ask();
            DebtQuote.Baseline base = p.g.askBaseline(q, GapFunding.termsInMonths(c.way()));
            double nothing = base.nothing(), asked = q.askPoints(nothing), term = q.termPoints(nothing);
            askLines.put(at + "the same paper with nothing asked is Borrow's fair yield for its months at no face, to the bit",
                    Double.compare(nothing, p.g.getDebtManager().fairYield(ask.kind(), ask.months(), 0)) == 0 && Double.compare(nothing, p.g.rateAskingNothing(q)) == 0);
            askLines.put(at + "...and the stop less the short end is the ask's cost and the term's, nothing else",
                    Math.abs((q.marketRate() - q.rateBefore()) * 100 - asked - term) < 1e-9);
            if (c.way() == Way.BOND) {
                askLines.put(at + "fixture: the bond's term costs a tenth of a point or more over the short end, which the old line laid on the ask", term >= 0.10);
            }
            askLines.put(at + "the points the line lays on the ask are the stop less that, to the hundredth (the short end's "
                    + String.format("%.2f", (q.marketRate() - q.rateBefore()) * 100) + " until WGB1)", Math.abs(askedOf(drawn) - (asked < 0.005 ? 0 : asked)) < 0.0051);
            boolean apart = !String.format("%.2f", nothing * 100).equals(String.format("%.2f", q.rateBefore() * 100));
            askLines.put(at + "...and the line does not set the stop against the short end", !apart || !drawn.startsWith(String.format("Market rate: %.2f%% →", q.rateBefore() * 100)));
            askLines.put(at + "the line drawn is the quote's own, DebtQuote.creditImpact() at the card's baseline (Game.askBaseline())", drawn.equals(q.creditImpact(base)));
            // REV-WGB1: a shorter term is named only where the card offers one that costs less, and it is the cheapest of them.
            int shortest = Integer.MAX_VALUE;
            for (int m : GapFunding.termsInMonths(c.way())) shortest = Math.min(shortest, m);
            int askedMonths = "Note".equals(q.instrument()) ? q.duration() : q.duration() * 12;
            askLines.put(at + "the cheaper term the line may name is one of the card's own and shorter than this one, or none",
                    base.shorterTerm() == 0 || (base.shorterTerm() < askedMonths && java.util.Arrays.stream(GapFunding.termsInMonths(c.way())).anyMatch(m -> m == base.shorterTerm())
                            && base.shorter() < nothing));
            if (askedMonths <= shortest) {
                askLines.put(at + "the card's shortest term: no cheaper term to name", base.shorterTerm() == 0 && !drawn.contains(" pts less"));
            }
            if (asked >= DebtQuote.ASK_DEAR_POINTS) {
                askLines.put(at + "the ask is dear, and the line says to ask for less", drawn.contains("ask for less"));
            } else if (term >= 0.005 && term > asked) {
                askLines.put(at + "the term costs more than the ask: the line gives what its months add over the short rate (" + DebtQuote.lengthWords(ask.months())
                                + ", the auction's months), and names a cheaper term only where the card has one",
                        drawn.contains(DebtQuote.lengthWords(ask.months()) + " ") && drawn.contains(String.format("%.2f pts over the short rate", term)) && !drawn.contains("ask for less")
                                && drawn.contains(" pts less") == (base.shorterTerm() > 0));
            }
            String style = p.b.styleOf(drawn);
            askLines.put(at + "its colour is what the size of the ask costs (" + askVerdict(asked) + "), not the rate's", style != null && style.contains(askVerdict(asked)));
        }
    }

    static Void askLine() throws Exception {
        out.println("--- 8. the line under each card sets the stop against the same paper at the same term with nothing asked (WGB1) ---");
        check("fixture: section 1 filed the credit lines of both pages",
                askLines.keySet().stream().anyMatch(k -> k.startsWith("Build")) && askLines.keySet().stream().anyMatch(k -> k.startsWith("the land office")));
        for (Map.Entry<String, Boolean> e : askLines.entrySet()) check(e.getKey(), e.getValue());

        out.println("  (the line's words, on quotes made up for them)");
        DebtQuote bond = new DebtQuote("Term", 20, 1_000, .0854, .0611, 1_000, 990, 7, 500, null, .085);
        DebtQuote.Baseline screenshot = DebtQuote.Baseline.of(.0851);
        check("the screenshot's bond: 8.51% with nothing asked, the ask 0.03, the term the rest - and the line says so, with no shorter term to name",
                bond.creditImpact(screenshot).equals("Market rate: 8.51% → 8.54%  (+0.03 pts for asking this much; 20 years add 2.40 pts over the short rate)"));
        check("...in the good colour: the ask costs under the noticed points", Pieces.askColour(bond, .0851, null).equals(Palette.GOOD));
        check("...and where the card offers 5 years at 7.00% with nothing asked, the line names it and what it saves (REV-WGB1)",
                bond.creditImpact(new DebtQuote.Baseline(.0851, 60, .0700)).equals(
                        "Market rate: 8.51% → 8.54%  (+0.03 pts for asking this much; 20 years add 2.40 pts over the short rate: 5 years cost 1.51 pts less)"));
        Auction.Ask reopened = new Auction.Ask(Auction.Kind.BOND, 216, 1_000, .0851, .085, 0, null);
        DebtQuote line = new DebtQuote("Term", 20, 1_000, .0854, .0611, 1_000, 990, 7, 500,
                new Auction.Result(reopened, Auction.Cap.DEFAULT, Double.NaN, .0854, 0, 1, 1_000, false, .085, 99, 990, null), .085);
        check("a 20-year line reopened with 216 months left: the line names the auction's 18 years, not the card's 20 (REV-WGB1)",
                line.termMonths() == 216 && line.creditImpact(screenshot).equals("Market rate: 8.51% → 8.54%  (+0.03 pts for asking this much; 18 years add 2.40 pts over the short rate)"));
        double dear = bond.marketRate() - (DebtQuote.ASK_DEAR_POINTS + .01) / 100;
        check("an ask past the dear points: the line tells the player to ask for less, and the term's words give way",
                bond.creditImpact(new DebtQuote.Baseline(dear, 60, .0700)).endsWith("for asking this much: ask for less and it falls)")
                        && !bond.creditImpact(new DebtQuote.Baseline(dear, 60, .0700)).contains("pts less"));
        check("...in the bad colour", Pieces.askColour(bond, dear, null).equals(Palette.BAD));
        double noticed = bond.marketRate() - (DebtQuote.ASK_NOTICED_POINTS + .01) / 100;
        check("an ask between the noticed and the dear points is in the warning colour", Pieces.askColour(bond, noticed, null).equals(Palette.WARN));
        check("an ask that moves nothing: unchanged by this ask, and the term's cost",
                bond.creditImpact(DebtQuote.Baseline.of(.0854)).equals("Market rate: 8.54%, unchanged by this ask (20 years add 2.43 pts over the short rate)"));
        DebtQuote bill = new DebtQuote("Note", 6, 1_000, .0640, .0611, 1_000, 970, 0, 30, null, 0);
        check("a 6-month bill whose ask costs more than its term: the ask's points, no word of the term",
                bill.creditImpact(DebtQuote.Baseline.of(.0625)).equals("Market rate: 6.25% → 6.40%  (+0.15 pts for asking this much)"));
        DebtQuote three = new DebtQuote("Note", 3, 1_000, .0630, .0611, 1_000, 985, 0, 15, null, 0);
        check("a 3-month bill whose term costs more than its ask, the shortest the card offers: what 3 months add, and no shorter term named",
                three.creditImpact(DebtQuote.Baseline.of(.0629)).equals("Market rate: 6.29% → 6.30%  (+0.01 pts for asking this much; 3 months add 0.18 pts over the short rate)"));
        DebtQuote flat = new DebtQuote("Note", 1, 1_000, .0611, .0611, 1_000, 995, 0, 5, null, 0);
        check("a month's bill on a flat end: unchanged, and nothing said of a term", flat.creditImpact(DebtQuote.Baseline.of(.0611)).equals("Market rate: 6.11%, unchanged by this ask"));
        check("dollar paper, with no auction to ask nothing of: the rate alone, in the rate's colour",
                bond.creditImpact(DebtQuote.Baseline.NONE).equals("Market rate: 8.54%") && bond.creditImpact(null).equals("Market rate: 8.54%")
                        && "tone".equals(Pieces.askColour(bond, Double.NaN, "tone")));
        return null;
    }

    /* ----- 9. a press drawn before a reform (REV-CUR1 delta 4, 1 and 2) ----- */

    /** A reform of a hundred to one, the page drawn again after it, as the month's draw draws it. */
    static void reform(Page p) throws Exception { p.b.change(() -> p.g.reformCurrencyForTest(100)); }

    static boolean refusedIn(Game g) { return g.getInbox().live(Inbox.MONEY_REFUSED) != null; }

    static Void reformed() throws Exception {
        out.println("--- 9. a press drawn before a reform and let go after it issues nothing and places nothing; More ways carries no ask ---");
        for (boolean land : new boolean[] {false, true}) {
            for (Way way : List.of(Way.BOND, Way.BILL)) {
                for (boolean map : land ? new boolean[] {false, true} : new boolean[] {false}) {
                    Page p = page(land, "fp-reform-" + way + (land ? (map ? "-map" : "-land") : "-build"), .5);
                    try {
                        String on = p.name + (map ? ", the map's card" : "") + ", the " + way.name().toLowerCase(java.util.Locale.ROOT) + ": ";
                        p.opens();
                        Runnable press = p.action(way, map);
                        check(on + "fixture: the card's press is drawn, its button live", press != null && !p.b.buttons().get(pressOf(way).ordinal()).held());
                        if (press == null) continue;
                        reform(p);
                        // The city can pay outright now, so only the pair's refusal holds the order back, not the cash.
                        p.b.change(() -> p.g.setCashForTest(p.g.getCash() + 2 * p.invoice()));
                        check(on + "fixture: after the reform the city has the cash for the order itself", p.gap() <= 0);
                        GapFundingCheck.Books before = p.w.books();
                        long was = p.placed();
                        p.b.letGo(press);
                        check(on + "let go after the reform, it issues nothing in the old money: the books as they were", p.w.books().same(before));
                        check(on + "...and places nothing, the pair refused together", p.placed() == was);
                        check(on + "...and the inbox says the money was reformed", refusedIn(p.g));
                    } finally {
                        p.close();
                    }
                }
            }
        }
        // The land office's dollar loans, paid from the vault: the dollar gap as drawn.
        for (boolean bond : new boolean[] {true, false}) {
            LandPage p = (LandPage) page(true, "fp-reform-vault-" + (bond ? "bond" : "note"), .5);
            try {
                String on = p.name + ", the vault's dollar " + (bond ? "bond" : "note") + ": ";
                p.b.change(() -> {
                    p.g.setLandPaidFromVault(true);
                    for (int i = 0; i < 16; i++) p.g.sellForeignCurrency(1e30);
                });
                p.opens();
                Runnable press = p.b.landDollarAction(p.ids, bond);
                check(on + "fixture: the vault is short of the plots and the window abroad is open, so the loan is offered", press != null);
                if (press == null) continue;
                reform(p);
                GapFundingCheck.Books before = p.w.books();
                long was = p.placed();
                p.b.letGo(press);
                check(on + "let go after the reform, it issues nothing and buys nothing", p.w.books().same(before) && p.placed() == was);
                check(on + "...and the inbox says the money was reformed", refusedIn(p.g));
            } finally {
                p.close();
            }
        }
        bothPages("fp-reform-more", .5, p -> {
            String on = p.name + ", More ways to borrow: ";
            p.opens();
            Runnable door = p.b.doorAction("More ways to borrow");
            check(on + "fixture: the door is drawn", door != null);
            if (door == null) return;
            reform(p);
            p.b.letGo(door);
            Borrowing.Ask ask = p.b.borrowAsk();
            check(on + "let go after the reform, it shows Finances' Borrow page", p.b.financesPage().equals("Borrow / At home"));
            if (p instanceof LandPage) {
                // The land office reads its gap at the press, in the money of the press.
                Borrowing.Ask want = GapFunding.moreAsk(p.g, p.gap(), p.terms()[slot(Way.BOND)], p.cap());
                check(on + "...the office reads the gap at the press: the ask is today's (" + ask.amount() + "), nothing refused", ask.equals(want) && !refusedIn(p.g));
            } else {
                check(on + "...Build's gap was drawn before the reform: no ask in the old money (" + ask.amount() + ")", ask.amount() == 0);
                check(on + "...and the inbox says the money was reformed", refusedIn(p.g));
            }
        });
        return null;
    }

    /* ----- 10. the press sweep on the funding pages, and the map's own controls (REV-CUR1 delta 5) ----- */

    static String words(BorrowBench.Hold way) {
        return switch (way) {
            case MOUSE -> "the mouse alone";
            case SPACE -> "Space pressed under the hand";
            case KEYS -> "an arrow let go mid-hold, then Space";
            case SECOND -> "Space, then the other button clicked mid-hold";
            case RIGHT -> "the other button alone, held";
        };
    }

    /** The order short again, by half: what the reform before left covered or not, the page opened afresh in today's money. */
    static void shortAgain(Page p) throws Exception {
        if (p instanceof LandPage l) {
            l.fresh();
            p.b.change(() -> p.g.setCashForTest(p.g.landPriceLocal(l.ids) * .5));
        }
        else p.b.on(() -> GapFundingCheck.shortOf(p.g, ((BuildPage) p).run, .5));
        p.g.getInbox().reset();
        p.opens();
    }

    /** The order short again (shortAgain()), and the words of `way`'s button: a paper card's, or the overdraft's with its room set to hold the order. */
    static String buttonOf(Page p, Way way) throws Exception {
        shortAgain(p);
        if (way != Way.OVERDRAFT) return cardOf(p.cards(), way).button();
        roomFor(p, p.invoice());
        p.opens();
        return p.b.buttons().get(Press.OVERDRAFT.ordinal()).main();
    }

    /**
     * One press of the sweep held across a reform and let go: it books nothing, places nothing, and the inbox says the money was reformed;
     * then the control, found again by `afresh` on the page as it stands, takes a fresh press (REV-CUR1 delta 6: it works normally after).
     */
    static void heldRefused(String on, Page p, BorrowBench.Hold way, java.util.function.Predicate<javafx.scene.Node> which, java.util.function.LongSupplier placed,
            java.util.concurrent.Callable<java.util.function.Predicate<javafx.scene.Node>> afresh) throws Exception {
        // The reform lands under the hand: one zero off, its own lines cleared (the window says it was reformed as it draws it), the books read as it left them.
        GapFundingCheck.Books[] mid = {null};
        long was = placed.getAsLong();
        boolean[] toldHeld = {false};
        int[] held = p.b.hold(way, which, () -> {
            p.g.reformCurrencyForTest(10);
            p.g.getInbox().reset();
            mid[0] = GapFundingCheck.Books.of(p.g);
        }, () -> toldHeld[0] = refusedIn(p.g));
        check(on + "fixture: held while a reform landed", held != null && held[1] > held[0]);
        if (held == null) return;
        check(on + "its release issues nothing in the old money: the books as the reform left them", mid[0] != null && p.w.books().same(mid[0]));
        check(on + "...and places nothing", placed.getAsLong() == was);
        check(on + "...and the inbox said so while the hand was still down", toldHeld[0]);
        check(on + "...and the inbox says the money was reformed", refusedIn(p.g));
        java.util.function.Predicate<javafx.scene.Node> again = afresh.call();
        // ...and does its work: a press, a release and a click reaching a dead handler would pass, so the books or the purchase must move (REV-CUR1 delta 7, 9).
        long before = placed.getAsLong();
        GapFundingCheck.Books pre = GapFundingCheck.Books.of(p.g);
        Boolean passes = again == null ? null : p.b.passes(again);
        boolean clicked = Boolean.TRUE.equals(passes) && p.b.click(again);   // passes() takes the events where they land, so nothing runs: then a real click
        boolean worked = placed.getAsLong() > before || !GapFundingCheck.Books.of(p.g).same(pre);
        check(on + "...and afterwards a fresh press on it issues or buys in the new money (" + passes + ", " + clicked + ", placed " + before + " then " + placed.getAsLong() + ")",
                clicked && worked);
    }

    /**
     * Build's "Buy land" (REV-CUR1 delta 7, 1): a label that hears either button; held with the other alone across a reform, its
     * release bought the plot the page drew again. The press's epoch is taken as it went down, whichever button: the buy is refused.
     */
    static void bestOffer() throws Exception {
        for (BorrowBench.Hold hold : List.of(BorrowBench.Hold.MOUSE, BorrowBench.Hold.RIGHT)) {
            BuildPage p = (BuildPage) page(false, "fp-sweep-best-" + hold, .5);
            try {
                String on = "Build's \"Buy land\", " + words(hold) + ": ";
                p.b.change(() -> p.g.setCashForTest(Math.max(p.g.getCash(), 1e12)));
                p.g.getInbox().reset();
                p.b.buildIdle(p.house);
                java.util.function.Predicate<javafx.scene.Node> best = FundingBench.chipSays("Buy land · ");
                heldRefused(on, p, hold, best, () -> (long) p.g.getLandManager().getOwnedSqFt(), () -> {
                    p.b.buildIdle(p.house);
                    return best;
                });
            } finally {
                p.close();
            }
        }
    }

    static Void sweep() throws Exception {
        out.println("--- 10. the press sweep: each funding press held across a reform - the mouse alone, Space under the hand, an arrow and Space,"
                + " the other button mid-hold - refuses, tells, books nothing, and takes a fresh press after; the map's own controls work after one ---");
        // Build's and the office's paper cards, held through their real buttons.
        for (boolean land : new boolean[] {false, true}) {
            for (Way way : List.of(Way.BOND, Way.BILL, Way.OVERDRAFT)) {
                Page p = page(land, "fp-sweep-" + way + (land ? "-land" : "-build"), .5);
                try {
                    for (BorrowBench.Hold hold : BorrowBench.Hold.CROSSING) {
                        String on = p.name + ", the " + way.name().toLowerCase(java.util.Locale.ROOT) + "'s card, " + words(hold) + ": ";
                        heldRefused(on, p, hold, FundingBench.paper(buttonOf(p, way)), p::placed, () -> FundingBench.paper(buttonOf(p, way)));
                    }
                } finally {
                    p.close();
                }
            }
        }
        // The office's dollar bond and note, paid from the vault.
        for (boolean bond : new boolean[] {true, false}) {
            LandPage p = (LandPage) page(true, "fp-sweep-vault-" + (bond ? "bond" : "note"), .5);
            try {
                p.b.change(() -> {
                    p.g.setLandPaidFromVault(true);
                    for (int i = 0; i < 16; i++) p.g.sellForeignCurrency(1e30);
                });
                for (BorrowBench.Hold hold : BorrowBench.Hold.CROSSING) {
                    String on = p.name + ", the vault's dollar " + (bond ? "bond" : "note") + ", " + words(hold) + ": ";
                    shortAgain(p);   // the plots and the cash again: the fresh press of the way before bought the last
                    String says = null;
                    for (FundingBench.Card c : p.cards()) if (c.way() == null && c.name().contains(bond ? "dollar bond" : "dollar note")) says = c.button();
                    check(on + "fixture: the loan is offered", says != null);
                    if (says != null) heldRefused(on, p, hold, FundingBench.paper(says), p::placed, () -> {
                        p.opens();
                        for (FundingBench.Card c : p.cards()) if (c.way() == null && c.name().contains(bond ? "dollar bond" : "dollar note")) return FundingBench.paper(c.button());
                        return null;
                    });
                }
            } finally {
                p.close();
            }
        }
        // The map's card: its bond's button and its note's chip, each the real node (REV-CUR1 delta 5, 5: the chip told nothing).
        for (boolean note : new boolean[] {false, true}) {
            LandPage p = (LandPage) page(true, "fp-sweep-map-" + (note ? "note" : "bond"), .5);
            try {
                for (BorrowBench.Hold hold : note ? List.of(BorrowBench.Hold.values()) : BorrowBench.Hold.CROSSING) {
                    String on = "the map's card, its " + (note ? "note's chip" : "bond's button") + ", " + words(hold) + ": ";
                    check(on + "fixture: the land office's tools are on the map", p.b.mapTools());
                    check(on + "fixture: \"Select every offer\" puts the offers on the card", p.b.click(FundingBench.chipSays("Select every offer")));
                    List<Integer> picks = p.b.mapPicks();
                    p.b.change(() -> p.g.setCashForTest(p.g.landPriceLocal(picks) * .5));
                    p.g.getInbox().reset();
                    List<String> presses = p.b.mapPresses(4_000);
                    List<FundingBench.Card> loans = p.b.mapCards(picks);
                    boolean offered = !picks.isEmpty() && loans.size() > (note ? 1 : 0) && presses.stream().anyMatch(w -> w.startsWith("Issue a "));
                    check(on + "fixture: short, the card offers its loans (" + picks.size() + " offers, " + presses + ")", offered);
                    if (!offered) continue;
                    String noteName = note ? loans.get(1).name() + " · " : null;
                    java.util.function.Predicate<javafx.scene.Node> which = note ? FundingBench.chipSays(noteName)
                            : FundingBench.paper("Issue a ", " and buy");
                    heldRefused(on, p, hold, which, () -> picks.stream().filter(id -> bought(p.g, id)).count(), () -> {
                        p.b.mapPresses(4_000);
                        List<FundingBench.Card> now = p.b.mapCards(picks);
                        return !note ? FundingBench.paper("Issue a ", " and buy") : now.size() > 1 ? FundingBench.chipSays(now.get(1).name() + " · ") : null;
                    });
                    p.b.click(FundingBench.chipSays("Back to the land office"));
                }
            } finally {
                p.close();
            }
        }
        bestOffer();
        // The map's head (REV-CUR1 delta 5, 1): Select every offer, Fit and Back carry no money, built once, and work after a reform, the map
        // reopened too; so do the card's "All the ways to pay" and the page's "More ways to borrow".
        LandPage p = (LandPage) page(true, "fp-sweep-head", .5);
        try {
            for (int round = 0; round < 2; round++) {
                String on = round == 0 ? "after a reform, " : "after another, the map reopened, ";
                check(on + "fixture: the land office's tools are on the map", p.b.mapTools());
                p.b.change(() -> p.g.reformCurrencyForTest(10));
                boolean every = p.b.click(FundingBench.chipSays("Select every offer"));
                check(on + "\"Select every offer\" puts the offers on the card (" + p.b.mapPicks().size() + ")", every && !p.b.mapPicks().isEmpty());
                double[] view = p.b.mapView();
                if (view != null) p.b.mapLookAt(view[0] + 4_000, view[1] + 4_000, view[2] * 4);
                double[] away = p.b.mapView();
                boolean fit = p.b.click(FundingBench.chipSays("Fit"));
                double[] fitted = p.b.mapView();
                check(on + "\"Fit\" brings the view back (" + Arrays.toString(away) + " to " + Arrays.toString(fitted) + ")", fit && away != null && !Arrays.equals(away, fitted));
                List<Integer> picks = p.b.mapPicks();
                p.b.change(() -> p.g.setCashForTest(p.g.landPriceLocal(picks) * .5));
                p.b.mapPresses(4_000);
                boolean ways = p.b.click(FundingBench.chipSays("All the ways to pay"));
                check(on + "the card's \"All the ways to pay\" opens the office's funding for the offers (" + p.b.landFunding() + ")", ways && picks.equals(p.b.landFunding()));
                check(on + "fixture: the land office's tools are on the map again", p.b.mapTools());
                boolean back = p.b.click(FundingBench.chipSays("Back to the land office"));
                check(on + "\"Back to the land office\" puts the map away", back && !p.b.onMap());
            }
            // A press on Back held across a reform is aborted with every other (REV-CUR1 delta 6, A): its release does nothing, the inbox
            // says so, and the next click on it works.
            for (BorrowBench.Hold hold : BorrowBench.Hold.CROSSING) {
                String on = "\"Back to the land office\" held across a reform, " + words(hold) + ": ";
                check(on + "fixture: the land office's tools are on the map", p.b.mapTools());
                p.g.getInbox().reset();
                int[] held = p.b.hold(hold, FundingBench.chipSays("Back to the land office"), () -> p.g.reformCurrencyForTest(10));
                check(on + "fixture: held while a reform landed", held != null && held[1] > held[0]);
                check(on + "its release does nothing: the map stays", p.b.onMap());
                check(on + "...and the inbox says the money was reformed", refusedIn(p.g));
                check(on + "...and a click after puts the map away", p.b.click(FundingBench.chipSays("Back to the land office")) && !p.b.onMap());
            }
        } finally {
            p.close();
        }
        bothPages("fp-sweep-more", .5, q -> {
            q.opens();
            q.b.change(() -> q.g.reformCurrencyForTest(10));
            q.opens();
            q.b.door("More ways to borrow");
            check(q.name + ", after a reform, \"More ways to borrow\" shows Finances' Borrow page (" + q.b.financesPage() + ")", q.b.financesPage().equals("Borrow / At home"));
        });
        // The watch round every input (Kept.ungated(), REV-CUR1 delta 7): no press here moved the money without passing the gate.
        List<String> seen = ham.citybuildersim.ui.Kept.ungated();
        check("no press, key or action so far moved the city's money without passing the gate (" + seen + ")", seen.isEmpty());
        return null;
    }
}
