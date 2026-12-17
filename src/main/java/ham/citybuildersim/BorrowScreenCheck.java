package ham.citybuildersim;

import ham.citybuildersim.ui.BorrowBench;
import ham.citybuildersim.ui.BorrowBench.On;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import javafx.scene.input.KeyCode;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The borrow screen writes the model's figures and books them: its page (in the panel and wide) and the ticket over the map, in the
 * game's own window (ui/BorrowScreen, ui/BorrowTicket).
 *
 * WHY (UX15, 2026-12-01). Jerus, 2026-11-29: "a new much better borrow screen, that shows the info, but is also very intuitive and easy
 * to borrow fast, yet all availbe options iwth icons and stuff", and "i love ticket.png image for its wuick borrow". Two surfaces are
 * drawn from one model (Borrowing, BorrowCheck's), and a screen can still be wrong where a model is right: a tile that asks for another
 * term, a line that writes the wrong figure, a button that books what is no longer shown, a ticket that covers what stands beside it.
 *
 * WHAT THIS HAS TO PROVE, on a trading town three months old in the real window, 1920x1080 where the screen has it (ui.BorrowBench):
 *
 *   1. EVERY OPTION IS PRESSED AND QUOTED. On each surface, each kind's tile, each term's, Callable, Abroad and each money's chip
 *      pressed ask for what they say; the quote on show is written from Game's own quote for those terms - the rate, what is received,
 *      each month, the interest in all - and from the city's own debt, its debt to GDP, its rate and its rating before and after; and
 *      the figure on every term and money is the quote's for it; and no word is cut short.
 *
 *   2. THE BUTTON BOOKS WHAT IS SHOWN, on each surface, for every kind, a callable bond and paper abroad spent and held: the cash, the
 *      debt, its share of GDP, the rate, the rating and the pieces are to the cent what the quote said, and the surface says it. The
 *      month after closes in the money audit.
 *
 *   3. ONE SCREEN, TWO DOORS. The ask on the ticket is the page's and the page's the ticket's, through the ticket's link, the page's
 *      door, Finances' hub's and the method a console calls.
 *
 *   4. A QUOTE THAT MOVED UNDER THE PRESS is booked at today's where that is no worse within Borrowing.PRESS_TOLERANCE, and says so. Past it
 *      nothing is booked: it says so until the next press, a month or not, shows today's, and the button is off for a beat, so a hand's
 *      second click books no quote unread; the press after it books.
 *
 *   5. THE AMOUNT: every preset sets the model's figure, what is typed is asked for, what cannot be read is refused and leaves the ask,
 *      and emptied nothing is asked. Typed and not entered when Borrow is pressed, it is asked for and its quote shown, and nothing is booked.
 *
 *   6. WHAT IS NOT TO BE HAD has no press and says why: the home kinds abroad, the call on a bond too short for one, the window shut, an
 *      ask past every bid, which offers what they cover, and a sale that raises nothing.
 *
 *   7. WHERE THEY STAND. The quote is docked beside the panel with its button whole in the window, and inside the page when it is wide;
 *      the ticket is inside the stage, clear of the needs bar and of the construction panel, at that size, 1536x864 and 1280x720, with no word
 *      cut short, and the toasts over it. Esc, its mark and a page close it; the menu only hides it.
 *
 *   8. A DRAW IN THE SAME MONTH sets no style, text, graphic, padding or width again, on the docked quote (the page in the window is
 *      KeptCheck 92's) or on the ticket; and the months the clock lands keep every node of either.
 *
 *   9. ANOTHER CITY starts with nothing asked and the ticket closed, More as the player left it; a replay's other month of the city keeps
 *      the ask and the ticket.
 *
 *  10. THE PRESS AT SPEED. The window's own clock at 10x, 20x and 50x, the mouse down on Borrow and up again: no month lands between them,
 *      a press books nothing only where today's quote is past the tolerance of the one drawn, and most book.
 *  11. A REFORM DROPS THE MONEY TYPED and not yet sent, each draft on a line of its own: Borrow's, Trade's, a staged lever, the fund's
 *      transfer, ticket and loans, and a buyback's face (REV-CUR1 13, delta 2 4); another nation's drop alone keeps them (delta 3, A).
 *  12. A STAGED PEG HELD DOWN lands no month until it is let go, as Borrow does (REV-CUR1 delta 2, 5).
 *  13. A REFORM UNDER A HELD PRESS refuses what was drawn in the old money (REV-CUR1 delta 3, A): the book's and the console's Buy back
 *      buy nothing and the inbox says why, the fund's Place it places nothing, the peg's step stages nothing (the last two doing their
 *      work when pressed in the money they were drawn in); and a focused buyback box holds none of the old digits.
 *  14. A SUM PUT BACK AFTER A REFORM by a press held across it is dropped and the inbox says why (REV-CUR1 delta 4): Borrow's preset, the fund
 *      ticket's "by amount" and "Pay in", the vault's step to cover; a reform clears the review, "Choose an amount" opens none; the wage
 *      floor's dial, the page drawn again under the hand, stages nothing.
 *  15. THE PRESS SWEEP (REV-CUR1 delta 5): every money control the screens arm, held while a reform lands - the mouse alone, Space pressed
 *      under the hand, an arrow let go mid-hold then Space - moves no money and puts back no sum, and its press tells the inbox why.
 *      A button held while the page is drawn again, no reform between, runs at its release the go it was pressed with.
 *      A key let go after the focus moved on leaves no press behind: the next click runs the go the page shows.
 */
public class BorrowScreenCheck {

    /** An ask this many times the one that sells whole is past every bid. */
    static final double FLOOD = 100_000;

    static int fails = 0;
    static final PrintStream out = System.out;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("  %-118s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void check(String label, boolean ok, String said) {
        check(label, ok);
        if (!ok) out.println("    " + said);
    }

    public static void main(String[] args) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("BorrowScreenCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try {
            run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "BorrowScreenCheck: all OK" : "BorrowScreenCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** What the model prints while a month is played or a sale booked is kept out of the check's. */
    interface Work { void run() throws Exception; }

    static void quietly(Work work) throws Exception {
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try { work.run(); } finally { System.setOut(out); }
    }

    static Game g;
    static BorrowBench b;

    /** The bidders handed what fills a sale, and the window abroad open. */
    static void ready() {
        BorrowCheck.open(g);
        BorrowCheck.rich(g);
    }

    /** Each surface's lines of one quote that are not on it, as the harness struck the quote: none where it writes the model's figures. */
    static List<List<String>> missing(On on, Borrowing.Ask a, DebtQuote q) throws Exception {
        Borrowing.Effect e = Borrowing.effect(g, a, q);
        List<String> words = b.quoteSays(on);
        List<List<String>> out = new ArrayList<>();
        for (List<String> line : on == On.TICKET ? BorrowBench.ticketLines(a, q, e) : BorrowBench.pageLines(a, q, e)) {
            if (Collections.indexOfSubList(words, line) < 0) out.add(line);
        }
        return out;
    }

    /** The effect's before is the city's own getters now. */
    static boolean now(Borrowing.Effect e) {
        return e.debtBefore() == g.getCityDebt() && e.ratioBefore() == g.getDebtToGdp() && e.ratioAfter() == g.debtToGdp(e.debtAfter())
                && e.ratingBefore().equals(g.getCreditRating()) && Math.abs(e.rateBefore() - g.getInterestRate()) < 1e-12;
    }

    /* ----- 1. every option pressed and quoted ----- */

    /** What went wrong with the options pressed on one surface, the first few. */
    static class Tally {
        int options;
        final List<String> wrong = new ArrayList<>();
        void note(String what) { wrong.add(what); }
        String first() { return String.join("\n    ", wrong.subList(0, Math.min(5, wrong.size()))); }
    }

    /** The option on show is the one pressed for, and is written as Game quotes it. */
    static void option(On on, Tally t, String kind, String money, int term, boolean callable) throws Exception {
        Borrowing.Ask a = b.ask();
        t.options++;
        String name = BorrowCheck.name(a);
        if (!a.kind().equals(kind) || !java.util.Objects.equals(a.money(), money) || a.term() != term || a.callable() != callable) {
            t.note("pressed for " + kind + " " + term + " in " + money + (callable ? " callable" : "") + ", asks " + name);
            return;
        }
        DebtQuote q = BorrowCheck.games(g, a);
        if (!(a.amount() > 0) || !Borrowing.raises(q)) {
            t.note(name + " raises nothing here: the fixture's");
            return;
        }
        if (!Borrowing.same(q, b.shown())) t.note(name + ": the quote drawn is not Game's");
        if (!now(Borrowing.effect(g, a, q))) t.note(name + ": the city before is not the city's own getters");
        List<List<String>> missing = missing(on, a, q);
        if (!missing.isEmpty()) t.note(name + " does not say " + missing + " but " + b.quoteSays(on));
        if (!b.cut(on).isEmpty()) t.note(name + " cuts short " + b.cut(on));
        List<String> says = b.says(on);
        for (Borrowing.TermChoice c : Borrowing.terms(g, a, q)) {
            if (!says.contains(BorrowBench.termFigure(c, a))) t.note(name + ": no term says " + BorrowBench.termFigure(c, a));
        }
        if (a.abroad()) {
            for (Borrowing.MoneyChoice m : Borrowing.moneys(g, a)) {
                if (Collections.indexOfSubList(says, List.of(BorrowBench.moneyChip(m.code()), BorrowBench.percent(m.rate()))) < 0) {
                    t.note(name + ": no chip says " + BorrowBench.moneyChip(m.code()) + " " + BorrowBench.percent(m.rate()));
                }
            }
        }
    }

    /** Every option on one surface: the kinds, their terms and the call at home, then every money's bills and bonds. */
    static Tally options(On on) throws Exception {
        Tally t = new Tally();
        b.open(on);
        b.set(new Borrowing.Ask("Term", null, 10, 0, Auction.Cap.DEFAULT, false, false));
        ready();
        for (String kind : Borrowing.KINDS) {
            if (!b.ask().kind().equals(kind)) b.press(on, BorrowBench.kindTile(kind));
            Borrowing.Ask a = b.ask();
            b.amount(4 * Borrowing.minimum(g, a));
            for (int term : Borrowing.terms(kind)) {
                if (b.ask().term() != term) b.press(on, BorrowBench.termTile(a, term));
                option(on, t, kind, null, term, false);
                if (!"Term".equals(kind) || !CallTree.canBeCallable(term)) continue;
                b.press(on, "Callable");
                option(on, t, kind, null, term, true);
                b.press(on, "Callable");
            }
        }
        b.press(on, BorrowBench.kindTile("Term"));
        b.press(on, "Abroad");
        for (String code : WorldMoneys.EIGHT) {
            if (!code.equals(b.ask().money())) b.press(on, BorrowBench.moneyChip(code));
            for (String kind : List.of("Note", "Term")) {
                if (!b.ask().kind().equals(kind)) b.press(on, BorrowBench.kindTile(kind));
                Borrowing.Ask a = b.ask();
                b.amount(4 * Borrowing.minimum(g, a));
                int[] terms = Borrowing.terms(kind);
                // The panel every term in every money; the wide page and the ticket, the same pieces, every term in dollars and the longest in the rest.
                for (int term : on == On.PANEL || "USD".equals(code) ? terms : new int[] {terms[terms.length - 1]}) {
                    if (b.ask().term() != term) b.press(on, BorrowBench.termTile(a, term));
                    option(on, t, kind, code, term, false);
                }
            }
        }
        if (on == On.TICKET) b.press(on, BorrowBench.homeTile());
        else b.press(on, BorrowBench.homeSegment());
        if (b.ask().abroad()) t.note("At home pressed, still asked abroad");
        return t;
    }

    /* ----- 2. the button books what is shown ----- */

    static Borrowing.Ask home(String kind, int term, boolean callable) { return BorrowCheck.home(g, kind, term, Auction.Cap.DEFAULT, callable); }
    static Borrowing.Ask abroad(String kind, String money, int term, boolean hold) { return BorrowCheck.abroad(g, kind, money, term, hold); }

    /** The ask set, read and Borrow pressed: null where the books are what the quote on show said, else what is not. */
    static String press(On on, Borrowing.Ask a) throws Exception {
        ready();
        b.open(on);
        b.set(a);
        if (!b.ask().equals(a)) return "asked " + b.ask();
        DebtQuote q = BorrowCheck.games(g, a);
        if (!missing(on, a, q).isEmpty()) return "does not say " + missing(on, a, q);
        Borrowing.Effect e = Borrowing.effect(g, a, q);
        int pieces = g.getDebtManager().getDebt().size();
        double owed = a.abroad() ? g.getDebtManager().getForeignPrincipalIn(a.money()) : g.getDebtManager().getAllPrincipal();
        boolean[] pressed = {false};
        quietly(() -> pressed[0] = b.borrow(on));
        if (!pressed[0]) return "has no button";
        List<String> wrong = new ArrayList<>();
        double cent = BorrowCheck.CENT;
        if (Math.abs(g.getCash() - e.cashAfter()) > Math.max(cent, 1e-11 * Math.abs(e.cashAfter()))) wrong.add("cash " + g.getCash() + " not " + e.cashAfter());
        if (Math.abs(g.getCityDebt() - e.debtAfter()) > Math.max(cent, 1e-11 * e.debtAfter())) wrong.add("debt " + g.getCityDebt() + " not " + e.debtAfter());
        if (Math.abs(g.getDebtToGdp() - e.ratioAfter()) > 1e-12 * Math.max(1, e.ratioAfter())) wrong.add("ratio " + g.getDebtToGdp() + " not " + e.ratioAfter());
        if (Math.abs(g.getInterestRate() - e.rateAfter()) > 1e-12) wrong.add("rate " + g.getInterestRate() + " not " + e.rateAfter());
        if (!g.getCreditRating().equals(e.ratingAfter())) wrong.add("rating " + g.getCreditRating() + " not " + e.ratingAfter());
        double now = a.abroad() ? g.getDebtManager().getForeignPrincipalIn(a.money()) : g.getDebtManager().getAllPrincipal();
        if (Math.abs(now - owed - q.faceValue()) > Math.max(cent, 1e-11 * now)) wrong.add("owed " + now + " not " + (owed + q.faceValue()));
        if (g.getDebtManager().getDebt().size() != pieces + 1 && a.abroad()) wrong.add("no piece more abroad");
        if (b.ask().amount() != 0) wrong.add("the amount is still asked");
        if (on == On.TICKET) {
            String says = "Borrowed: " + BorrowBench.in(a, q.cashReceived()) + " received, " + BorrowBench.in(a, q.faceValue()) + " owed.";
            if (!b.says(on).contains(says)) wrong.add("does not say " + says + " but " + b.says(on));
        } else if (!b.frame.screen().equals("DebtResult") && b.says(On.WIDE).stream().noneMatch(w -> w.contains(BorrowBench.in(a, q.faceValue())))) {
            wrong.add("no receipt, on " + b.frame.screen());
        }
        return wrong.isEmpty() ? null : wrong.toString();
    }

    /** Whether Borrow pressed brings in what that quote says. */
    static boolean pressBooks(On on, DebtQuote q) throws Exception {
        double cash = g.getCash();
        quietly(() -> b.borrow(on));
        return Math.abs(g.getCash() - cash - q.cashReceived()) < Math.max(BorrowCheck.CENT, 1e-11 * Math.abs(cash));
    }

    static void books(On on) throws Exception {
        List<Borrowing.Ask> asks = List.of(home("Note", 6, false), home("Term", 10, false), home("Term", 20, true), home("Serial", 10, false),
                home("Float", 5, false), home("Linked", 10, false), abroad("Term", "EUR", 10, false), abroad("Note", "JPY", 12, true));
        List<String> wrong = new ArrayList<>();
        for (Borrowing.Ask a : asks) {
            String said = press(on, a);
            if (said != null) wrong.add(BorrowCheck.name(a) + " " + said);
        }
        check(on + ": " + asks.size() + " sales pressed, each booked as its quote on show said, to the cent", wrong.isEmpty(), String.join("\n    ", wrong));
        month();
        check("...and the month after closes in the money audit", BorrowCheck.closes(g));
    }

    /** Whether the page's strip writes the city as the quote's effect has it before the sale, says which debt that is, and what it pays already. */
    static boolean strip(On on, Borrowing.Effect e) throws Exception {
        List<String> says = b.says(on);
        int owed = Collections.indexOfSubList(says, List.of("OWED", BorrowBench.money(e.debtBefore())));
        int rate = Collections.indexOfSubList(says, List.of("YOUR RATE", BorrowBench.percent(e.rateBefore())));
        return owed >= 0 && says.get(owed + 2).startsWith(BorrowBench.owedWords()) && rate >= 0 && says.get(rate + 2).startsWith("rated " + e.ratingBefore() + "\n")
                && Collections.indexOfSubList(says, List.of("COUPON", BorrowBench.money(g.getDebtManager().getMonthlyCoupon()))) >= 0;
    }

    /** Cash publishes the market before the draw. A saved older market still distinguishes the strip's priced and standing rates. */
    static void overdrawnStrip(On on) throws Exception {
        b.open(on);
        b.set(home("Term", 10, false));
        DebtManager ledger = g.getDebtManager();
        double wealth = g.getCash();
        double overdrawn = -.4 * g.getEconomyManager().getNationalAccounts().getAnnualisedGdp();
        double[] standing = ledger.marketToSave();
        try {
            double[] posted = FollowBench.fx(() -> {
                g.setCashForTest(overdrawn);
                return ledger.marketToSave();
            });
            double[] live = BorrowCheck.liveMarket(g);
            double[] expected = standing.clone();
            System.arraycopy(live, 0, expected, 0, live.length);
            check(on + ": overdrawn cash publishes a larger overdraft and higher rate before the draw",
                    posted[2] > standing[2] && posted[4] > standing[4]);
            check(on + ": the posted market matches the live inputs and rate and keeps the struck expectations",
                    sameMarket(posted, expected), Arrays.toString(posted) + " vs " + Arrays.toString(expected));
            b.frame.redraw();
            check(on + ": drawing the overdrawn city leaves every posted market field intact",
                    sameMarket(posted, ledger.marketToSave()));

            // Draw at the old cash balance first so the probe cannot reuse the overdrawn strip.
            b.change(() -> g.setCashForTest(wealth));
            b.change(() -> {
                g.setCashForTest(overdrawn);
                ledger.restoreMarket(standing);
            });
            Borrowing.Ask ask = b.ask();
            DebtQuote quote = b.shown();
            Borrowing.Effect e = Borrowing.effect(g, ask, quote);
            check(on + ": fixture: overdrawn, the rate the books are priced at is not the standing one",
                    !BorrowBench.percent(e.rateBefore()).equals(BorrowBench.percent(g.getInterestRate())));
            check(on + ": ...and the strip's debt, rate and rating are the quote's before",
                    strip(on, e) && missing(on, ask, quote).isEmpty(), b.says(on).toString());
            check(on + ": drawing the quote leaves every saved market field intact",
                    sameMarket(standing, ledger.marketToSave()));
            b.set(ask.with(0));
            check(on + ": ...and with nothing asked", strip(on, Borrowing.effect(g, b.ask(), null)), b.says(on).toString());
            check(on + ": drawing with nothing asked leaves every saved market field intact",
                    sameMarket(standing, ledger.marketToSave()));
        } finally {
            b.change(() -> {
                g.setCashForTest(wealth);
                ledger.restoreMarket(standing);
            });
        }
    }

    static boolean sameMarket(double[] a, double[] b) {
        return Arrays.equals(Arrays.stream(a).mapToLong(Double::doubleToRawLongBits).toArray(),
                Arrays.stream(b).mapToLong(Double::doubleToRawLongBits).toArray());
    }

    /** A line reopened is quoted for the months it has left, by name on each surface. */
    static void reopened() throws Exception {
        month();
        ready();
        for (On on : On.values()) {
            b.open(on);
            b.set(home("Term", 10, false));
            Borrowing.Ask a = b.ask();
            DebtQuote q = BorrowCheck.games(g, a);
            Debt line = null;
            for (Borrowing.TermChoice c : Borrowing.terms(g, a, q)) if (c.term() == a.term()) line = c.reopens();
            int left = line == null ? -1 : line.getMaturityMonth() - g.getMonth();
            check(on + ": fixture: a ten-year bond sold now reopens a line with less than its ten years left", left > 108 && left < a.months(), String.valueOf(left));
            String runs = "9 years " + (left - 108) + (left == 109 ? " month" : " months");
            List<String> says = b.quoteSays(on);
            check(on + ": ...and its interest in all and its button say how long that is", says.stream().anyMatch(w -> w.startsWith("over the " + runs) || w.equals("over " + runs))
                    && says.contains("Borrow " + BorrowBench.in(a, q.cashReceived()) + " for " + runs) && says.stream().noneMatch(w -> w.contains("10 years") && !w.contains("year 10")), runs + " " + says);
        }
    }

    static void month() throws Exception {
        quietly(() -> b.change(() -> {
            BorrowCheck.open(g);
            g.toggleNextMonth();
            BorrowCheck.open(g);
        }));
    }

    /** A press the city moved under: the ask, the quote pressed and today's, the books at the press, and whether the button was off for the click after it. */
    record Moved(Borrowing.Ask ask, DebtQuote old, DebtQuote now, double cash, double debt, int pieces, boolean off) { }

    /** A floating-rate note asked for on a surface - its rate follows the dial - the dial moved under the press of it, and the press. */
    static Moved moved(On on, double dial) throws Exception {
        ready();
        b.open(on);
        b.set(home("Float", 5, false));
        Borrowing.Ask a = b.ask();
        DebtQuote old = b.shown();
        DebtQuote[] now = {null};
        double[] books = new double[2];
        int pieces = g.getDebtManager().getDebt().size();
        boolean[] off = {false};
        quietly(() -> off[0] = b.borrowAfter(on, () -> {
            g.getDebtManager().setPolicyRate(dial);
            now[0] = BorrowCheck.games(g, a);
            books[0] = g.getCash();
            books[1] = g.getCityDebt();
        }));
        return new Moved(a, old, now[0], books[0], books[1], pieces, off[0]);
    }

    /* ----- the press at speed ----- */

    /** Presses a speed is tried with on each surface, and how long the mouse is down for one (ms): longer than a month at the top speed. */
    static final int PRESSES = 6;
    static final long HELD_MS = 150;

    /** Presses at a speed: at least `book` of them must book, and one that does not must have been past the tolerance, as BorrowCheck works it out. */
    static void atSpeed(On on, double speed, int book) throws Exception {
        int booked = 0, under = 0, moved = 0;
        List<String> wrong = new ArrayList<>();
        for (int i = 0; i < PRESSES; i++) {
            ready();
            b.open(on);
            b.waitForButton(on, 2_000);
            b.set(home("Term", 10, false));
            int from = g.getMonth();
            b.clock(speed);
            // Pressed while the clock runs, a month landed and at no month's beat.
            for (int k = 0; k < 200 && FollowBench.fx(() -> g.getMonth()) == from; k++) Thread.sleep(25);
            Thread.sleep(20 + 37 * i);
            DebtQuote pressed = b.handDown(on);
            int down = FollowBench.fx(() -> g.getMonth());
            double cash = FollowBench.fx(() -> g.getCash());
            Thread.sleep(HELD_MS);
            int up = FollowBench.fx(() -> g.getMonth());
            Borrowing.Ask ask = b.ask();
            DebtQuote today = FollowBench.fx(() -> BorrowCheck.games(g, ask));
            boolean[] did = {false};
            did[0] = b.handUp();
            b.clock(0);
            if (up != down) under++;
            if (down > from) moved++;
            if (did[0]) booked++;
            else if (pressed == null || BorrowCheck.stands(ask, today, pressed)) wrong.add("nothing booked at month " + down + ": " + b.quoteSays(on));
        }
        check(on + " at " + BorrowBench.speed(speed) + ": fixture: the clock was running: months landed before " + moved + " of " + PRESSES + " presses", moved >= PRESSES / 2);
        check(on + " at " + BorrowBench.speed(speed) + ": no month lands while Borrow is held down", under == 0, under + " of " + PRESSES);
        check(on + " at " + BorrowBench.speed(speed) + ": " + booked + " of " + PRESSES + " presses book, and one that does not was past the tolerance", booked >= book && wrong.isEmpty(),
                String.join("\n    ", wrong));
    }

    /* ----- what stands where ----- */

    static boolean inside(double[] box, double[] in) {
        return box != null && box[0] >= in[0] - .5 && box[1] >= in[1] - .5 && box[0] + box[2] <= in[0] + in[2] + .5 && box[1] + box[3] <= in[1] + in[3] + .5;
    }

    static boolean apart(double[] a, double[] c) {
        return a == null || c == null || a[0] + a[2] <= c[0] + .5 || c[0] + c[2] <= a[0] + .5 || a[1] + a[3] <= c[1] + .5 || c[1] + c[3] <= a[1] + .5;
    }

    static String box(double[] d) { return d == null ? "none" : String.format("%.0f,%.0f %.0fx%.0f", d[0], d[1], d[2], d[3]); }

    static void stands(String at) throws Exception {
        double[] stage = b.frame.groundBox();
        Borrowing.Ask a = home("Term", 10, false);
        ready();

        b.open(On.PANEL);
        b.set(a);
        double[] dock = b.dockBox(), sheet = b.frame.sheetBox(), button = b.buttonBox(On.PANEL);
        check(at + ": the page stands in the panel and its quote beside it, over the map, whole in the stage", "panel".equals(b.frame.mode()) && dock != null
                && dock[0] >= sheet[0] + sheet[2] && inside(dock, stage), b.frame.mode() + " sheet " + box(sheet) + " dock " + box(dock));
        check(at + ": ...its button whole inside it", inside(button, dock), box(button) + " in " + box(dock));
        check(at + ": ...clear of the needs bar", apart(dock, b.needsBox()), box(dock) + " and " + box(b.needsBox()));
        check(at + ": ...and no word of either is cut short", b.cut(On.PANEL).isEmpty(), b.cut(On.PANEL).toString());

        b.open(On.WIDE);
        double[] wide = b.buttonBox(On.WIDE);
        check(at + ": wide, the quote is the page's own second column and nothing is docked", "wide".equals(b.frame.mode()) && b.dockBox() == null && wide != null
                && wide[0] > b.frame.sheetBox()[0] + b.frame.sheetBox()[2] / 2 - 40, b.frame.mode() + " dock " + box(b.dockBox()) + " button " + box(wide));
        check(at + ": ...and no word is cut short", b.cut(On.WIDE).isEmpty(), b.cut(On.WIDE).toString());

        b.open(On.TICKET);
        for (String money : new String[] {null, "EUR"}) {
            b.set(money == null ? a : abroad("Term", money, 10, false));
            String where = at + (money == null ? ": the ticket at home" : ": the ticket abroad");
            double[] ticket = b.ticketBox(), go = b.buttonBox(On.TICKET);
            check(where + " lies over the plain map, whole in the stage", "ground".equals(b.frame.mode()) && inside(ticket, stage), b.frame.mode() + " " + box(ticket));
            check(where + " keeps its button inside it", inside(go, ticket), box(go) + " in " + box(ticket));
            check(where + " is clear of the needs bar", apart(ticket, b.needsBox()), box(ticket) + " and " + box(b.needsBox()));
            check(where + " cuts no word short", b.cut(On.TICKET).isEmpty(), b.cut(On.TICKET).toString());
            check(where + " has the toasts over it", b.toastsLifted() >= stage[1] + stage[3] - ticket[1] - 17, b.toastsLifted() + " over " + box(ticket));
        }
        b.set(a);
    }

    /** Every check, in the order the header lists them. */
    static void run() throws Exception {
        GameFiles files = GameFiles.scratch("borrowscreencheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        BorrowCheck.out = out;
        BorrowCheck.quiet = new PrintStream(OutputStream.nullOutputStream());
        DebtMoneysCheck.quiet = BorrowCheck.quiet;
        quietly(() -> {
            g = FollowBench.fx(() -> BorrowCheck.town("borrow-screen"));
            b = new BorrowBench(g);
        });
        double[] win = b.frame.window();
        out.printf("the window at %.0fx%.0f, a trading town at month %d%n", win[0], win[1], g.getMonth());

        out.println("--- 1. every option is pressed, and quoted as Game quotes it ---");
        for (On on : On.values()) {
            Tally t = options(on);
            check(on + ": " + t.options + " options asked for by their tiles, each quote on show Game's own for those terms, line for line", t.options > (on == On.PANEL ? 100 : 40) && t.wrong.isEmpty(), t.first());
        }

        for (On on : List.of(On.PANEL, On.WIDE)) overdrawnStrip(on);

        out.println("--- 2. the button books what is shown ---");
        for (On on : On.values()) books(on);
        reopened();

        out.println("--- 3. one screen, two doors ---");
        ready();
        b.open(On.TICKET);
        Borrowing.Ask serial = home("Serial", 20, false);
        b.set(serial);
        b.press(On.TICKET, "the whole page ›");
        check("the ticket's link opens the page on the same ask, and the ticket is closed", b.ask().equals(serial) && "panel".equals(b.frame.mode()) && !b.ticketOut()
                && List.of("Finances", "Borrow").equals(b.frame.crumbs()), b.frame.mode() + " " + b.frame.crumbs() + " " + b.ask());
        check("...the same quote on it", missing(On.PANEL, serial, BorrowCheck.games(g, serial)).isEmpty());
        check("...the same amount in its box", BorrowBench.amountText(serial.amount()).equals(b.amount(On.PANEL)), b.amount(On.PANEL));
        b.press(On.PANEL, BorrowBench.kindTile("Linked"));
        Borrowing.Ask linked = b.ask();
        b.press(On.PANEL, "Quick borrow: the ticket over the map ›");
        check("the page's door opens the ticket over the map on what the page was asking", "Linked".equals(linked.kind()) && b.ask().equals(linked) && b.ticketOut() && "ground".equals(b.frame.mode())
                && missing(On.TICKET, linked, BorrowCheck.games(g, linked)).isEmpty(), b.frame.mode() + " " + b.ask());
        b.press(On.TICKET, "Abroad");
        Borrowing.Ask away = b.ask();
        b.press(On.TICKET, "the whole page ›");
        check("asked abroad on the ticket, the page opens abroad", away.abroad() && b.ask().equals(away) && missing(On.PANEL, away, BorrowCheck.games(g, away)).isEmpty(), b.ask().toString());
        b.hub();
        List<String> hub = b.says(On.WIDE);
        int issued = Collections.indexOfSubList(hub, List.of("ISSUED DEBT", BorrowBench.money(g.getDebtManager().getAllPrincipal())));
        check("Finances names issued debt at face value, where Borrow counts all debt",
                issued >= 0 && issued + 2 < hub.size() && hub.get(issued + 2).startsWith("Face value · "), hub.toString());
        b.press(On.PANEL, "Quick borrow ›");
        check("Finances' own page has the ticket's door", b.ticketOut() && b.ask().equals(away));
        check("...where the ticket keeps its money chips", b.pressable(On.TICKET, BorrowBench.moneyChip("CHF")));

        out.println("--- 4. a quote that moved under the press ---");
        for (On on : List.of(On.PANEL, On.TICKET)) {
            double dial = g.getDebtManager().getPolicyRate();
            // Past the tolerance.
            Moved up = moved(on, dial + .01);
            check(on + ": fixture: the dial a point up moves the quote past the tolerance: the month's cost", !BorrowCheck.stands(up.ask, up.now, up.old)
                    && up.now.monthlyInterest() > up.old.monthlyInterest() + Borrowing.PRESS_TOLERANCE * up.old.faceValue() / 12);
            check(on + ": ...and the press books nothing, nor the second click on its heels: the button is off", up.off && g.getCash() == up.cash && g.getCityDebt() == up.debt
                    && g.getDebtManager().getDebt().size() == up.pieces);
            check(on + ": ...it says so, and shows today's", b.quoteSays(on).contains(Borrowing.STALE) && missing(on, up.ask, up.now).isEmpty(), b.quoteSays(on).toString());
            month();
            ready();
            b.change(() -> { });
            check(on + ": ...still, a month later", b.quoteSays(on).contains(Borrowing.STALE), b.quoteSays(on).toString());
            long waited = b.waitForButton(on, 10_000);
            check(on + ": ...the button comes back by itself", waited >= 0);
            DebtQuote fresh = BorrowCheck.games(g, up.ask);
            double cash = g.getCash();
            quietly(() -> b.borrow(on));
            check(on + ": ...and the next press books the quote then on show", Math.abs(g.getCash() - cash - fresh.cashReceived()) < BorrowCheck.CENT);
            check(on + ": ...and the words are gone", !b.says(on == On.PANEL ? On.WIDE : on).contains(Borrowing.STALE));
            // Within it, and better.
            for (double by : new double[] {.0005, -.01}) {
                double from = g.getDebtManager().getPolicyRate();
                Moved m = moved(on, from + by);
                String what = on + ": the dial " + (by > 0 ? "five hundredths of a point up" : "a point down");
                check(what + ", fixture: the quote moved, " + (by > 0 ? "the rate up within the tolerance" : "the rate down"), !Borrowing.same(m.old, m.now)
                        && (by > 0 ? m.now.marketRate() > m.old.marketRate() && m.now.marketRate() <= m.old.marketRate() + Borrowing.PRESS_TOLERANCE : m.now.marketRate() < m.old.marketRate()));
                check(what + ": today's is booked, to the cent", Math.abs(g.getCash() - m.cash - m.now.cashReceived()) < BorrowCheck.CENT && g.getDebtManager().getDebt().size() >= m.pieces,
                        (g.getCash() - m.cash) + " not " + m.now.cashReceived() + " " + b.quoteSays(on));
                String words = BorrowBench.movedWords(m.old, m.now);
                check(what + ": ...and it says so", b.says(on == On.PANEL ? On.WIDE : on).stream().anyMatch(w -> w.endsWith(words)), b.says(on == On.PANEL ? On.WIDE : on).toString());
            }
            g.getDebtManager().setPolicyRate(dial);
        }

        out.println("--- 5. the amount ---");
        for (On on : List.of(On.PANEL, On.TICKET)) {
            ready();
            b.open(on);
            b.set(home("Term", 10, false));
            b.change(() -> g.setCashForTest(-1_000));
            int offered = 0;
            List<String> wrong = new ArrayList<>();
            for (Borrowing.Preset p : Borrowing.presets(g, b.ask())) {
                if (!p.offered()) {
                    if (b.pressable(on, p.name())) wrong.add(p.key() + " is none and can be pressed");
                    continue;
                }
                offered++;
                double asking = Borrowing.asking(g, b.ask(), p);
                String figure = BorrowBench.in(b.ask(), p.amount());
                if (Collections.indexOfSubList(b.says(on), List.of(p.name(), figure)) < 0) wrong.add(p.key() + " does not say " + figure);
                b.press(on, p.name());
                if (b.ask().amount() != asking) wrong.add(p.key() + " asks " + b.ask().amount() + " not " + asking);
                if (!BorrowBench.amountText(asking).equals(b.amount(on))) wrong.add(p.key() + " writes " + b.amount(on));
            }
            check(on + ": " + offered + " presets, each the model's figure and set to it by a press", offered >= 4 && wrong.isEmpty(), wrong.toString());
            b.type(on, "2.5M");
            check(on + ": what is typed is asked for", b.ask().amount() == 2_500 && "2.5M".equals(b.amount(on)), b.ask().amount() + " " + b.amount(on));
            b.type(on, "a lot");
            check(on + ": what cannot be read is refused, and leaves the ask", b.ask().amount() == 2_500 && b.says(on).contains(BorrowBench.refusal("a lot")), b.says(on).toString());
            // Typed, not entered, and Borrow pressed: asked for, quoted, not booked.
            Borrowing.Ask whole = home("Term", 10, false);
            ready();
            b.set(whole);
            double cash = g.getCash();
            b.typeOnly(on, BorrowBench.amountText(2 * whole.amount()));
            quietly(() -> b.borrow(on));
            check(on + ": an amount typed and not entered when Borrow is pressed is asked for, and quoted, and nothing is booked", g.getCash() == cash
                    && Math.abs(b.ask().amount() - 2 * whole.amount()) < .01 * whole.amount() && b.quoteSays(on).contains(BorrowBench.typedWords())
                    && missing(on, b.ask(), BorrowCheck.games(g, b.ask())).isEmpty(), b.ask() + " " + b.quoteSays(on));
            check(on + ": ...and the press after it books that", b.waitForButton(on, 10_000) >= 0 && pressBooks(on, BorrowCheck.games(g, b.ask())));
            b.open(on);
            b.set(whole);
            cash = g.getCash();
            b.typeOnly(on, "a lot");
            quietly(() -> b.borrow(on));
            check(on + ": ...typed and not to be read, it is refused and nothing is booked", g.getCash() == cash && b.ask().equals(whole)
                    && b.says(on).contains(BorrowBench.refusal("a lot")), b.says(on).toString());
            b.waitForButton(on, 10_000);
            b.type(on, "");
            check(on + ": emptied, nothing is asked and there is no quote", b.ask().amount() == 0 && b.shown() == null && !b.borrow(on));
            b.change(() -> g.setCashForTest(Founding.WEALTHY_CASH));
        }
        b.open(On.PANEL);
        b.set(home("Term", 10, false).with(0));
        check("...and the page says what to do", b.quoteSays(On.PANEL).contains(BorrowBench.noAsk()), b.quoteSays(On.PANEL).toString());

        out.println("--- 6. what is not to be had ---");
        for (On on : List.of(On.PANEL, On.TICKET)) {
            ready();
            b.open(on);
            b.set(abroad("Term", "USD", 10, false));
            boolean none = true;
            for (String kind : List.of("Serial", "Float", "Linked")) none &= !b.pressable(on, BorrowBench.kindTile(kind));
            check(on + ": abroad, the three kinds sold at home alone cannot be pressed, nor can the call", none && !b.pressable(on, "Callable"));
            b.set(home("Term", 5, false));
            check(on + ": a bond too short for a call cannot be asked callable", !b.pressable(on, "Callable"));
            b.set(home("Term", 10, true));
            check(on + ": a bond that can be is sold callable, and pressed to five years it is not", b.ask().called());
            b.press(on, BorrowBench.termTile(b.ask(), 5));
            Borrowing.Ask five = b.ask();
            check(on + ": ...and quoted as what it is", !five.called() && missing(on, five, BorrowCheck.games(g,
                    new Borrowing.Ask("Term", null, 5, five.amount(), five.cap(), false, false))).isEmpty());
            Borrowing.Ask flood = home("Term", 10, false);
            b.set(flood.with(flood.amount() * FLOOD));
            flood = b.ask();
            DebtQuote some = BorrowCheck.games(g, flood);
            check(on + ": fixture: an ask past every bid sells some of it", Borrowing.raises(some) && some.auction().shortSale());
            String sells = "Sells " + BorrowBench.in(flood, some.auction().sold()) + " of the " + BorrowBench.in(flood, some.auction().ask().face()) + " asked";
            check(on + ": ...and the quote says so before the button, which offers what the bids cover",
                    b.quoteSays(on).contains("Sell what the bids cover: " + BorrowBench.in(flood, some.cashReceived()))
                            && b.quoteSays(on).stream().anyMatch(w -> w.startsWith(sells)), b.quoteSays(on).toString());
            double held = g.getCash();
            quietly(() -> b.borrow(on));
            check(on + ": ...and books it", Math.abs(g.getCash() - held - some.cashReceived()) < Math.max(BorrowCheck.CENT, 1e-11 * Math.abs(held)));
            ready();
            b.open(on);
            b.set(abroad("Term", "USD", 10, false));
            b.change(() -> g.getDebtManager().setTrade(0, 0));
            String why = g.getDebtManager().foreignWindowReason();
            check(on + ": the window abroad shut, there is nothing to press and the market's reason is said", why != null && b.buttonBox(on) == null
                    && b.quoteSays(on).stream().anyMatch(w -> w.contains(why)), why + " " + b.quoteSays(on));
            b.change(() -> BorrowCheck.open(g));
            double[] expects = g.getExpectations().toSaveArray(), dear = expects.clone();
            dear[3] *= 1_000;
            b.set(abroad("Note", "USD", 12, false));
            b.amount(Borrowing.lot(g, b.ask()));
            b.change(() -> g.getExpectations().restore(dear));
            double cash = g.getCash();
            check(on + ": a sale that does not cover its own fixed cost has its button off", Borrowing.sells(b.shown()) && !Borrowing.raises(b.shown()) && !b.borrow(on) && g.getCash() == cash
                    && b.quoteSays(on).contains("Nothing is raised"), b.quoteSays(on).toString());
            b.change(() -> g.getExpectations().restore(expects));
            b.set(home("Term", 10, false));
        }

        out.println("--- 7. where they stand ---");
        stands(String.format("%.0fx%.0f", win[0], win[1]));
        check("the ticket is out: Esc closes it, and the map is as it was", b.ticketOut());
        b.frame.key(KeyCode.ESCAPE);
        // Back down to what stands under their corner with the ticket closed: the console where it reaches it (UXE1), else the foot.
        double lift = b.consoleLift();
        check("...closed, the toasts back down to the console's lift, CROWN where it reaches their corner, else none (" + lift + ")", !b.ticketOut() && b.ticketBox() == null
                && (lift == 0 || lift == ham.citybuildersim.ui.EdgeBench.CROWN) && b.toastsLifted() == lift && "ground".equals(b.frame.mode()));
        b.open(On.TICKET);
        b.closeTicket();
        check("its mark closes it", !b.ticketOut() && b.ticketBox() == null);
        b.open(On.TICKET);
        b.frame.menu();
        check("the menu hides it", b.ticketBox() == null);
        b.frame.open("ground", null, null);
        check("...and back on the map it is there again", b.ticketOut() && b.ticketBox() != null, b.frame.mode() + " " + b.frame.screen());
        b.frame.cinematic(true);
        check("the bare map (Cinematic) hides it", b.ticketBox() == null);
        b.frame.cinematic(false);
        check("...and it is there again after", b.ticketOut() && b.ticketBox() != null);
        b.frame.open("finances", null, null);
        check("a page opened over the map closes it", b.ticketBox() == null);
        b.frame.close();
        check("...for good", b.ticketBox() == null && !b.ticketOut());
        b.open(On.TICKET);
        b.frame.building();
        double[] ticket = b.ticketBox();
        check("the construction panel open, the ticket stands clear of it and in the stage", b.frame.constructionOpen() && ticket != null
                && inside(ticket, b.frame.groundBox()) && ticket[0] + ticket[2] <= b.needsBox()[0] + .5, box(ticket) + " in " + box(b.frame.groundBox()) + " and the needs "
                + box(b.needsBox()));
        b.frame.building();
        // Jerus's laptop at Windows' 125%, and the smallest window the charts are checked in (ChartFitCheck), where the strip is wider than it.
        for (double[] size : new double[][] {{1536, 864}, {1280, 720}}) {
            b.frame.size(size[0], size[1]);
            stands(String.format("%.0fx%.0f", size[0], size[1]));
        }
        b.frame.size(win[0], win[1]);

        out.println("--- 8. a draw in the same month sets nothing again ---");
        for (On on : List.of(On.PANEL, On.TICKET)) {
            ready();
            b.open(on);
            Borrowing.Ask flood = home("Term", 10, false);
            for (Borrowing.Ask a : List.of(home("Term", 10, true), home("Float", 5, false), abroad("Term", "USD", 10, true), flood.with(flood.amount() * FLOOD), flood.with(0))) {
                b.set(a);
                List<String> again = b.setsAgain(on);
                check(on + ": " + (a.amount() > 0 ? BorrowCheck.name(a) : "nothing asked") + (a.amount() > flood.amount() ? " past every bid" : "")
                        + ", drawn again, sets no style, text, graphic, padding or width", again.isEmpty(), String.join("\n    ", again));
            }
        }

        for (On on : List.of(On.PANEL, On.TICKET)) {
            ready();
            b.open(on);
            b.set(home("Term", 10, false));
            List<javafx.scene.Node> was = b.nodes(on);
            int from = g.getMonth();
            quietly(() -> {
                b.clock(20);
                for (int i = 0; i < 400 && FollowBench.fx(() -> g.getMonth()) < from + 2; i++) Thread.sleep(25);
                b.clock(0);
            });
            java.util.Set<javafx.scene.Node> now = Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            now.addAll(b.nodes(on));
            List<String> gone = new ArrayList<>();
            for (javafx.scene.Node n : was) if (!now.contains(n)) gone.add(BorrowBench.name(n));
            check(on + ": the clock landed " + (g.getMonth() - from) + " months and the " + was.size() + " nodes of it are the nodes they were", g.getMonth() >= from + 2 && was.size() > 40
                    && gone.isEmpty(), gone.toString());
        }

        out.println("--- 9. another city starts with nothing asked ---");
        ready();
        b.open(On.TICKET);
        b.set(abroad("Note", "EUR", 12, true));
        check("fixture: a bill is asked for abroad, on the ticket", b.ask().abroad() && b.ask().amount() > 0 && b.ticketOut());
        // A replay steps one city through its months: what was asked in one is what the next's presses are made on (NGR1).
        Borrowing.Ask asked = b.ask();
        b.replayMonth();
        check("a replay's other month of it: the ask and the ticket stand, and the quote on it is Game's own", b.ask().equals(asked) && b.ticketOut()
                && missing(On.TICKET, asked, Borrowing.quote(g, asked)).isEmpty(), b.ask() + " " + b.quoteSays(On.TICKET));
        boolean more = b.more();
        quietly(() -> b.anotherCity());
        check("another city: nothing asked, at home, a ten-year bond, not callable, spent, at the tail's cap, and the ticket closed",
                b.ask().equals(new Borrowing.Ask("Term", null, 10, 0, Auction.Cap.DEFAULT, false, false)) && !b.ticketOut(), b.ask().toString());
        check("...and More as the player left it", b.more() == more);

        out.println("--- 10. the press at speed ---");
        for (On on : List.of(On.PANEL, On.TICKET)) for (double[] at : new double[][] {{10, 5}, {20, 4}, {BorrowBench.topSpeed(), 3}}) {
            System.setOut(new PrintStream(OutputStream.nullOutputStream()));
            try { atSpeed(on, at[0], (int) at[1]); } finally { System.setOut(out); }
        }

        out.println("--- 11. a reform drops the money typed and not yet sent ---");
        ready();
        b.open(On.PANEL);
        b.draft(500);
        b.change(() -> { });
        BorrowBench.Drafts kept = b.drafts();
        check("a draw in the same units keeps the ask, its typing and refusal, the Trade amount, the staged lever, the fund's three and the buyback's two",
                kept.ask() == 500 && "123".equals(kept.typed()) && kept.refused() != null && kept.exchange() == 500 && kept.staged()
                        && kept.fundAsk() == 500 && kept.ticket() == 500 && kept.loans() == 500 && "123".equals(kept.face()) && "99".equals(kept.limit()), kept.toString());
        quietly(() -> b.change(() -> g.getMoneyReform().step(g.getMonth() + 1, true, 0, java.util.Map.of("ZWL", 1e4))));
        BorrowBench.Drafts abroad = b.drafts();
        check("fixture: another nation's money dropped four zeros", g.getMoneyReform().zerosOf("ZWL") == 4);
        check("...which none of them was typed in: every draft is kept", abroad.ask() == 500 && "123".equals(abroad.typed()) && abroad.exchange() == 500
                && abroad.staged() && abroad.fundAsk() == 500 && abroad.ticket() == 500 && abroad.loans() == 500 && "123".equals(abroad.face()), abroad.toString());
        boolean[] reformed = new boolean[1];
        quietly(() -> b.change(() -> reformed[0] = g.reformCurrencyForTest(100)));
        check("fixture: the city reformed by a hundred", reformed[0]);
        BorrowBench.Drafts gone = b.drafts();
        // One line a site (REV-CUR1 delta 2, 12): each is red with its own clearing taken out.
        check("the reform and the draw after it: no Borrow ask, typing or refusal", gone.ask() == 0 && gone.typed() == null && gone.refused() == null, gone.toString());
        check("...no Trade amount", gone.exchange() == 0, gone.toString());
        check("...no staged lever", !gone.staged(), gone.toString());
        check("...no transfer to or from the fund", gone.fundAsk() == 0, gone.toString());
        check("...no order on the fund's ticket", gone.ticket() == 0, gone.toString());
        check("...no loans for the fund to buy", gone.loans() == 0, gone.toString());
        check("...and no buyback face or limit typed, none to send in the new unit", "".equals(gone.face()) && "".equals(gone.limit()), gone.toString());
        b.draft(5);
        b.change(() -> { });
        BorrowBench.Drafts again = b.drafts();
        check("typed in the new unit, a draw keeps them again", again.ask() == 5 && "123".equals(again.typed()) && again.exchange() == 5 && again.staged()
                && again.fundAsk() == 5 && again.ticket() == 5 && again.loans() == 5 && "123".equals(again.face()), again.toString());
        // A page drawn after a reform by another way than the clock's (a tab opened) reads the units first (REV-CUR1 delta 3, A).
        boolean[] behind = new boolean[1];
        quietly(() -> b.behind(() -> behind[0] = g.reformCurrencyForTest(10)));
        check("fixture: the city reformed by ten, no page drawn after it", behind[0]);
        b.openBare();
        BorrowBench.Drafts opened = b.drafts();
        check("a page opened after it drops what was typed before it", opened.ask() == 0 && !opened.staged() && opened.exchange() == 0, opened.toString());
        b.draft(7);
        b.change(() -> { });
        BorrowBench.Drafts typed = b.drafts();
        check("...and keeps through the next redraw what is typed on it, in the new unit", typed.ask() == 7 && typed.staged() && typed.exchange() == 7, typed.toString());

        out.println("--- 12. no month lands while a staged peg is held down ---");
        quietly(() -> b.change(() -> g.setCurrencyRegime(ForeignAccounts.Regime.PEG)));
        check("fixture: the city is pegged", g.getForeignAccounts().getRegime() == ForeignAccounts.Regime.PEG);
        double[] held = b.holdPegFoot(BorrowBench.topSpeed(), 4 * HELD_MS);
        check("fixture: a month landed with the Money page open and the clock running", held[1] > held[0] && !Double.isNaN(held[2]), Arrays.toString(held));
        check("no month lands between the press on the peg's button and its release, as on Borrow's", held[2] == held[3], Arrays.toString(held));
        check("...and the release applies the peg drawn", Math.abs(held[5] - held[4]) <= 1e-9 * held[4], Arrays.toString(held));

        out.println("--- 13. a reform under a held press refuses what was drawn in the old money ---");
        heldAcrossReform();
        out.println("--- 14. a sum put back after a reform: a preset, the ticket's by amount, Pay in, the vault's step, the review, the floor ---");
        // A town of its own: the sections before have dropped this one's money to its unit's ceiling (Denomination.canLop()), where no reform lands.
        b.shut();
        quietly(() -> {
            g = FollowBench.fx(() -> BorrowCheck.town("borrow-screen-14"));
            b = new BorrowBench(g);
        });
        putBackAcrossReform();
        out.println("--- 15. the press sweep: every money control held across a reform - the mouse alone, Space under the hand, an arrow and Space, the other button mid-hold - refuses, tells, moves nothing, and takes a fresh press after ---");
        pressSweep();
        out.println("--- 16. a draft left across a reform, by its button or the month, its page opened again: the press spends none of it, and the inbox says so ---");
        draftsAcrossReform();
        out.println("--- 17. the watch: an input that moves money without passing the gate is set down, none of the above did; the one line counts a staged rate; no count from the old money; a release lost leaves no press after a reform stale; another city's window leaves this one's drafts; a receipt reads in today's money ---");
        watched();
        b.shut();
    }

    /* ----- 17. the watch (REV-CUR1 delta 7, 2026-12-15) ----- */

    /**
     * The watch the window keeps round every input (Kept.ungated()): a press, a key or an action that moved the city's money with no
     * money-moving call passing the gate is set down. None of sections 1 to 16 was; a handler moving money bare is, and one moving it
     * through a Gated call in its gesture's epoch is not. Then the one line counts a rate staged beside the reform's own Issue, and
     * the fund's worth is drawn in the new money at once, never counted up from the old figure.
     */
    static void watched() throws Exception {
        List<String> seen = ham.citybuildersim.ui.Kept.ungated();
        check("no press, key or action in sections 1 to 16 moved the city's money without passing the gate (" + seen + ")", seen.isEmpty());
        double free = g.fundCashFree();
        // ...a redraw in the same action too: a draw reads every draft, and those reads are no gate (REV-CUR1 delta 8, 3).
        List<String> bare = b.watched(() -> {
            g.setCashForTest(g.getCash() + 1_000);
            b.redrawHere();
        });
        check("fixture: an action that moves the cash bare, the window redrawn in it, is set down (" + bare + ")", bare.size() == 1 && bare.get(0).startsWith("ACTION"));
        List<String> gated = b.watched(() -> g.fundPayIn(ham.citybuildersim.ui.Kept.draft(1_000)));
        check("...and one that pays the fund in through the gate, in its gesture's epoch, is not (" + gated + ", the fund's cash " + free + " then " + g.fundCashFree() + ")",
                gated.isEmpty() && g.fundCashFree() > free);

        // An order put in bare holds the fund's cash and moves none yet: the watch counts the orders waiting and the cash they hold.
        int waiting = g.getFund().getHandOrders().size();
        List<String> order = b.watched(() -> g.fundBuyShares(0, Math.min(500, g.fundCashFree()), 0));
        check("an action that puts in a fund order bare is set down (" + order + ", orders waiting " + waiting + " then " + g.getFund().getHandOrders().size() + ")",
                order.size() == 1 && g.getFund().getHandOrders().size() == waiting + 1);
        List<String> cancelled = b.watched(() -> g.fundCancelOrder(ham.citybuildersim.ui.Kept.gesture(), waiting));
        check("...and its cancellation through the gate is not (" + cancelled + ")", cancelled.isEmpty() && g.getFund().getHandOrders().size() == waiting);

        // The reform's own Issue pressed with the policy rate staged beside it (REV-CUR1 delta 7, 11): the rate goes, and the one line says so.
        roomForReforms();
        why = "";
        boolean[] shown = {false};
        quietly(() -> {
            b.change(BorrowScreenCheck::pricesRisen);
            b.reformPicked(10);
            b.stagePolicyRate();
            shown[0] = b.goShown("Issue the new ");
        });
        check("fixture: the reform's Issue on show, the policy rate staged beside it", shown[0] && b.staged("policy"));
        g.getInbox().reset();
        int from = g.moneyEpoch();
        boolean[] issued = {false};
        quietly(() -> issued[0] = b.pressIssueCurrency());
        check("the reform's Issue pressed with the policy rate staged: the money reformed (" + from + " to " + g.moneyEpoch() + ")", issued[0] && g.moneyEpoch() > from);
        check("...the staged rate went with it, and the inbox's one line says so", !b.staged("policy") && refused());

        // The fund's worth across a month a reform lands in (REV-CUR1 delta 7, 12): drawn in the new money at once, never counted from the old.
        roomForReforms();
        quietly(() -> b.change(() -> g.fundPayIn(Math.max(1_000, g.getCash() / 20))));
        g.reformTheMoneysNextMonthForTest(1);
        int was = g.moneyEpoch();
        boolean[][] worth = {null};
        quietly(() -> worth[0] = b.fundWorthAcrossMonth());
        check("fixture: the fund's worth across a month a reform landed in, its words moved", worth[0] != null && g.moneyEpoch() > was && worth[0][0]);
        check("...the page shows the worth in the new money at once, not the old figure a count would start from (" + Arrays.toString(worth[0]) + ")",
                worth[0] != null && !worth[0][1] && worth[0][2]);

        // A button whose release the window never heard (let go off it), then a reform: a press begun after it borrows in the new money.
        // The oldest button down once set every press's epoch, so a lost release refused every press after the next reform (KeptCheck, delta 7).
        roomForReforms();
        why = "";
        quietly(() -> { b.open(On.PANEL); b.amount(Math.max(1_000, g.getCash() / 20)); });
        boolean[] lost = {false};
        quietly(() -> lost[0] = b.loseRelease(javafx.scene.input.MouseButton.SECONDARY));
        check("fixture: the other button put down off the controls, its release never reaching the window", lost[0]);
        g.reformCurrencyForTest(10);
        drawn();
        g.getInbox().reset();
        quietly(() -> { b.open(On.PANEL); b.amount(Math.max(1_000, g.getCash() / 20)); });
        long refusals = g.refusals();
        double owed = g.getDebtManager().getAllPrincipal();
        boolean[] pressed = {false};
        quietly(() -> pressed[0] = b.pressBorrow());
        check("...the money reformed, a fresh press on Borrow's button borrows in the new money (refusals " + (g.refusals() - refusals) + ", owed "
                + owed + " then " + g.getDebtManager().getAllPrincipal() + ")", pressed[0] && g.refusals() == refusals && g.getDebtManager().getAllPrincipal() > owed, why);

        // A key whose release went to another program (the game lost the focus with it down), then a reform: that key pressed after it
        // begins in the new money. Kept as down, its first press's epoch stood for every press of it after (the window's focus, delta 7).
        roomForReforms();
        boolean[] keyLost = {false};
        quietly(() -> keyLost[0] = b.loseKeyRelease(javafx.scene.input.KeyCode.F7));
        check("fixture: a key down on the page as the game lost the focus to another program, and the focus back", keyLost[0]);
        g.reformCurrencyForTest(10);
        drawn();
        int[] began = {Integer.MIN_VALUE};
        quietly(() -> began[0] = b.keyGesture(javafx.scene.input.KeyCode.F7));
        check("...the money reformed, the key pressed afresh begins in the new money (epoch " + began[0] + " of " + g.moneyEpoch() + ")", began[0] == g.moneyEpoch());

        // A receipt keeps the unit it was paid in (REV-CUR1 delta 8, 4): a house bought, a reform of 10, another bought; in the same list the
        // older receipt reads in today's money, a tenth of what it read, not ten times the newer one.
        roomForReforms();
        BuildingsTemplate house = GapFundingCheck.house(g);
        List<List<Double>> totals = new ArrayList<>();
        quietly(() -> totals.add(b.buyWithReceipt(house, 1)));
        double unitThen = g.getDenomination().getUnit();
        g.reformCurrencyForTest(10);
        drawn();
        double factor = g.getDenomination().getUnit() / unitThen;
        quietly(() -> totals.add(b.buyWithReceipt(house, 1)));
        List<Double> t0 = totals.isEmpty() ? List.of() : totals.get(0), t1 = totals.size() < 2 ? List.of() : totals.get(1);
        check("fixture: a house bought before a reform of 10 and one after, each with its receipt (" + t0 + ", " + t1 + "; the unit x" + factor + ")",
                !t0.isEmpty() && t1.size() >= 2 && Math.abs(factor - 10) < 1e-9);
        check("...the older receipt reads in today's money, a tenth of what it read (" + (t1.size() < 2 ? null : t1.get(1)) + " of " + (t0.isEmpty() ? null : t0.get(0)) + ")",
                t1.size() >= 2 && !t0.isEmpty() && Math.abs(t1.get(1) * factor - t0.get(0)) <= 1e-9 * Math.abs(t0.get(0)));

        // Another city's window made since, its money reformed apart: this city's page drawn, an amount typed into it is in this city's money.
        // The presses read the last window made, so a draft typed here took the other city's epoch and the next draw dropped it (KeptCheck, delta 7).
        Game[] other = {null};
        BorrowBench[] ob = {null};
        quietly(() -> {
            other[0] = FollowBench.fx(() -> BorrowCheck.town("borrow-screen-17-other"));
            ob[0] = new BorrowBench(other[0]);
        });
        other[0].reformCurrencyForTest(10);
        if (other[0].moneyEpoch() == g.moneyEpoch()) other[0].reformCurrencyForTest(10);
        check("fixture: another city's window made since, its money's epoch apart from this one's (" + other[0].moneyEpoch() + " and " + g.moneyEpoch() + ")",
                other[0].moneyEpoch() != g.moneyEpoch());
        long refusedBefore = g.refusals();
        BorrowBench.Drafts[] kept = {null};
        quietly(() -> {
            ob[0].open(On.PANEL);   // the other city's page drawn last
            b.openBare();           // this one's drawn by its own screen, no redraw of the window round it (KeptCheck's benches draw so)
            b.type(On.PANEL, "2.5M");
            b.change(() -> { });
            kept[0] = b.drafts();
        });
        check("...this city's page drawn and an amount typed into it, the next draw keeps it (asked " + (kept[0] == null ? "nothing" : kept[0].ask())
                + ", refusals " + (g.refusals() - refusedBefore) + ")", kept[0] != null && kept[0].ask() == 2_500 && g.refusals() == refusedBefore, why);
        quietly(() -> ob[0].shut());
    }

    /* ----- 16. a draft left across a reform, its page opened again (MKT1's review on main's screens, 2026-12-14) ----- */

    /** What the page opened again shows of the old draft: true when none of it. */
    interface Cleared { boolean of(BorrowBench.Drafts d) throws Exception; }

    /**
     * A draft as the player leaves it: typed on its page, the page left, then opened again and pressed; what the press spends. A buyback's
     * press has none to read: an empty face is all on offer, the page as it opens fresh, and its button says so (`spent` null); it buys
     * that, in the new money. Policy's staged changes go with any other page opened (PolicyScreen.open()), so they meet a reform on their own page (`onShow`).
     */
    record Left(String name, Shown set, Shown reopen, Cleared cleared, Shown press, Reading spent, boolean onShow) {
        Left(String name, Shown set, Shown reopen, Cleared cleared, Shown press, Reading spent) { this(name, set, reopen, cleared, press, spent, false); }
    }

    /** Each draft the screens keep, typed and left while the money reforms by its button or by the month: reset, told, and the press after spends none of it. */
    static void draftsAcrossReform() throws Exception {
        Debt[] line = {null};
        String[] key = {null};
        List<Left> drafts = List.of(
                new Left("Borrow's amount", () -> { b.open(On.PANEL); b.amount(Math.max(1_000, g.getCash() / 20)); return b.canBorrow(On.PANEL); },
                        () -> { b.open(On.PANEL); return true; }, d -> d.ask() == 0, () -> b.pressBorrow(), () -> g.getDebtManager().getAllPrincipal()),
                new Left("a domestic buyback's half", () -> {
                            line[0] = lineToBuy();
                            if (line[0] == null) return false;
                            b.bookBuyback(line[0]);
                            return b.pressHalf() && !b.drafts().face().isBlank();
                        }, () -> { b.bookBuyback(line[0]); return true; }, d -> d.face().isBlank() && b.faceBox().isBlank(), null, null),
                new Left("a reserve purchase of a hundredth of the cash", () -> { b.exchange(g.getCash() / 100); return b.goShown("Buy "); },
                        () -> { b.exchangePage(); return true; }, d -> d.exchange() == 0, () -> b.pressExchange(), () -> g.getForeignAccounts().getReservesUsd()),
                new Left("the fund's transfer", () -> { b.fundTransfer(g.getCash() / 20); return b.goShown("Pay in "); },
                        () -> { b.fundRules(); return true; }, d -> d.fundAsk() == 0, () -> b.pressFundPayIn(), () -> g.fundCashFree()),
                new Left("the fund's loan package", () -> { if (!fundCash()) return false; b.fundLoans(g.fundCashFree() / 4); return b.goShown("Order "); },
                        () -> { b.fundSecurity(FundLedger.PACKAGES_KEY); return true; }, d -> d.loans() == 0, () -> b.pressGo("Order "), () -> g.fundCashFree()),
                new Left("the fund's order, by amount", () -> { key[0] = fundKey(); return key[0] != null && b.fundTicket(key[0], g.fundCashFree() / 50, true, false); },
                        () -> { b.fundSecurity(key[0]); return true; }, d -> d.ticket() == 0, () -> b.pressTicket() | b.placeIt(), () -> g.getFund().getHandOrders().size()),
                new Left("the fund's order at its review", () -> { key[0] = fundKey(); return key[0] != null && b.fundReview(); },
                        () -> { b.fundSecurity(key[0]); return true; }, d -> d.ticket() == 0 && !b.fundReview(), () -> b.placeIt(), () -> g.getFund().getHandOrders().size()),
                new Left("Policy's staged wage floor", () -> b.stageFloor(), () -> { b.change(() -> { }); return true; }, d -> !b.floorStaged(),
                        () -> b.pressGo("Set the floor to "), () -> g.getLabourMarket().getMinimumWage(), true));
        for (boolean byMonth : new boolean[] {false, true}) {
            for (Left d : drafts) {
                roomForReforms();
                String on = d.name() + ", " + (byMonth ? "the month's own reform" : "the city's reform by a hundred") + ": ";
                why = "";
                boolean[] set = {false};
                quietly(() -> set[0] = d.set().put());
                if (!set[0]) { check(on + "fixture: typed", false, why); continue; }
                if (!d.onShow()) b.currencyPage();
                g.getInbox().reset();
                int from = g.moneyEpoch();
                if (byMonth) {
                    g.reformTheMoneysNextMonthForTest(1);
                    quietly(() -> b.runToReform());
                } else quietly(() -> b.change(() -> g.reformCurrencyForTest(100)));
                check(on + "fixture: the money reformed, the page " + (d.onShow() ? "on show" : "away"), g.moneyEpoch() != from);
                quietly(() -> d.reopen().put());
                BorrowBench.Drafts left = b.drafts();
                check(on + (d.onShow() ? "the page drawn again" : "the page opened again") + " shows none of it, nor a review of it", d.cleared().of(left), left + " " + b.goWords() + " " + b.buyBackSays());
                if (d.press() != null) {
                    double before = d.spent().read();
                    quietly(() -> d.press().put());
                    double after = d.spent().read();
                    check(on + "...its press spends nothing (" + before + " then " + after + ")", same(before, after));
                } else if (line[0] != null) {
                    // A blank face is all on offer, as its button now says: the press after the reform buys that in the new money, more than
                    // the half typed before it (REV-CUR1 delta 7: the reviewer's blank buyback).
                    quietly(() -> b.change(() -> g.setCashForTest(Math.max(g.getCash(), 1e12))));
                    quietly(() -> b.bookBuyback(line[0]));
                    double offered = g.buybackOfferable(line[0]), owed = g.getDebtManager().getAllPrincipal();   // a line bought whole leaves the book
                    List<String> says = b.buyBackSays();
                    boolean[] pressed = {false};
                    quietly(() -> pressed[0] = b.pressBookBuyBack());
                    double taken = owed - g.getDebtManager().getAllPrincipal();
                    check(on + "...its press buys what its button now says, all on offer in the new money, more than the half typed (" + taken + " of " + offered + "; " + says + ")",
                            pressed[0] && taken > .5 * offered && taken <= offered * (1 + 1e-9));
                }
                check(on + "...and the inbox says the amounts were reset", refused());
            }
        }
    }

    /* ----- 13. a reform under a held press (REV-CUR1 delta 3, A) ----- */

    /** The line the treasury could buy most of at rest, as FinancesPanelCheck picks it. */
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

    /** The buybacks the decision log holds. */
    static long boughtBack() { return g.getDecisions().entries().stream().filter(e -> e.label().startsWith("Bought back")).count(); }

    /** Whether the inbox says the money was reformed under a press. */
    static boolean refused() { return g.getInbox().live(Inbox.MONEY_REFUSED) != null; }

    interface Held { int[] run() throws Exception; }

    /** A press held while the next month's real reform lands (one zero off the city's money, Game.reformTheMoneysNextMonthForTest()). */
    static int[] across(Held press) throws Exception {
        int[][] held = {null};
        g.reformTheMoneysNextMonthForTest(1);
        quietly(() -> held[0] = press.run());
        return held[0];
    }

    static boolean reformed(int[] held) { return held != null && held[1] > held[0]; }

    static void heldAcrossReform() throws Exception {
        ready();
        Debt line = takable();
        check("fixture: a line the treasury can buy back", line != null);
        if (line == null) return;
        for (boolean console : new boolean[] {false, true}) {
            String where = console ? "the console's Buy back" : "the book's Buy back";
            Debt piece = takable();
            if (piece == null) { check("fixture: a line left to buy back for " + where, false); continue; }
            double price = g.quoteBuybackAtRest(piece, g.buybackOfferable(piece), Double.NaN).paid();
            quietly(() -> b.change(() -> g.setCashForTest(Math.max(g.getCash(), 100 * price))));
            if (console) b.consoleBuyback(piece); else b.bookBuyback(piece);
            long bought = boughtBack();
            int[] held = across(console ? b::holdConsoleBuyBack : b::holdBookBuyBack);
            check("fixture: " + where + " held down while a reform landed", reformed(held), Arrays.toString(held));
            check("...its release buys nothing back in the old money", boughtBack() == bought, (boughtBack() - bought) + " bought");
            check("...and the inbox says the money was reformed", refused());
        }

        double fundCash = g.fundCashFree();
        if (fundCash < 1_000) quietly(() -> b.change(() -> g.fundPayIn(Math.min(g.getCash() / 2, 1e6))));
        double ask = g.fundCashFree() / 50;
        String key = b.fundAtReview(ask);
        check("fixture: a security on the fund's ticket at its review, " + ask + " asked of " + g.fundCashFree() + " free", key != null && ask > 0);
        int waiting = b.fundWaiting();
        int[] held = across(b::holdPlaceIt);
        check("fixture: the fund's Place it held down while a reform landed", reformed(held), Arrays.toString(held));
        check("...its release places no order in the old money", b.fundWaiting() == waiting, (b.fundWaiting() - waiting) + " placed");
        check("...and the inbox says the money was reformed", refused());
        b.fundAtReview(g.fundCashFree() / 50);
        String before = b.fundButtons();
        boolean pressed = b.placeIt();
        check("fixture: pressed in the money it was drawn in, Place it places its order", pressed && b.fundWaiting() == waiting + 1,
                (pressed ? "pressed, " : "not found, ") + b.fundWaiting() + " waiting; " + before);

        // A month can break the peg (its vault runs dry), so it is set again before each press.
        quietly(() -> b.change(() -> g.setCurrencyRegime(ForeignAccounts.Regime.PEG)));
        b.currencyPage();
        held = across(b::holdPegStep);
        check("fixture: the peg's devalue step held down while a reform landed", reformed(held), Arrays.toString(held) + " " + g.getForeignAccounts().getRegime());
        check("...its release stages no peg in the old money", !b.pegStaged());
        quietly(() -> b.change(() -> g.setCurrencyRegime(ForeignAccounts.Regime.PEG)));
        b.currencyPage();
        check("fixture: pressed in the money it was drawn in, the step stages the peg", b.pegStep() && b.pegStaged(), String.valueOf(g.getForeignAccounts().getRegime()));

        Debt last = takable();
        if (last == null) { check("fixture: a line left to buy back for the focused box", false); return; }
        b.bookBuyback(last);
        b.typeFace("123");
        check("fixture: the buyback's face typed in its box, and the box focused", b.faceFocused() && "123".equals(b.faceBox()), b.faceBox());
        g.reformTheMoneysNextMonthForTest(1);
        int[][] ran = {null};
        quietly(() -> ran[0] = b.runToReform());
        check("fixture: a reform landed with the box focused", reformed(ran[0]), Arrays.toString(ran[0]));
        check("the focused box is let go: it holds none of the old digits, as the quote", "".equals(b.faceBox()), b.faceBox());
    }

    /* ----- 14. a sum put back after a reform (REV-CUR1 delta 4, 3 to 6) ----- */

    /** A draw of the page on show, as the next frame makes it: a draft stale by then is dropped and the inbox says why. */
    static void drawn() throws Exception { quietly(() -> b.change(() -> { })); }

    static void putBackAcrossReform() throws Exception {
        ready();
        // Borrow's "a month's spending": pressed in its own money it asks that month's spending; held across a reform it asks nothing.
        b.open(On.PANEL);
        b.amount(0);
        boolean pressed = b.pressPreset();
        double asked = b.drafts().ask();
        check("fixture: Borrow's \"a month's spending\" pressed in the money it was drawn in asks it (" + asked + ")", pressed && asked > 0);
        b.amount(0);
        int[] held = across(b::holdPreset);
        drawn();
        check("fixture: the preset held down while a reform landed", reformed(held), Arrays.toString(held));
        check("...its release asks nothing in the old money (" + b.drafts().ask() + ")", b.drafts().ask() == 0);
        check("...and the inbox says the money was reformed", refused());

        // The fund ticket's "by amount", from a quantity: units at the order's price, worked out in the money it was drawn in.
        if (g.fundCashFree() < 1_000) quietly(() -> b.change(() -> g.fundPayIn(Math.min(g.getCash() / 2, 1e6))));
        String key = b.fundAtReview(g.fundCashFree() / 50);
        check("fixture: a security the fund can buy", key != null);
        if (key == null) return;
        b.fundTicket(key, 10, false, false);
        pressed = b.pressByAmount();
        double ticket = b.drafts().ticket();
        check("fixture: \"by amount\" pressed in the money it was drawn in turns 10 units into their price (" + ticket + ")", pressed && ticket > 0);
        b.fundTicket(key, 10, false, false);
        held = across(b::holdByAmount);
        drawn();
        check("fixture: \"by amount\" held down while a reform landed", reformed(held), Arrays.toString(held));
        check("...its release puts back no sum in the old money (" + b.drafts().ticket() + ")", b.drafts().ticket() == 0);
        check("...and the inbox says the money was reformed", refused());

        // Its "Pay in" link: the shortfall as drawn, carried to the fund's transfer.
        quietly(() -> b.change(() -> g.fundDrawOut(g.fundCashFree())));
        boolean shown = b.fundTicket(key, 1_000, true, false);
        pressed = b.pressPayIn();
        double payIn = b.drafts().fundAsk();
        check("fixture: with no free cash in the fund, \"Pay in\" carries the shortfall to the transfer (" + payIn + ")", shown && pressed && payIn > 0);
        b.fundTicket(key, 1_000, true, false);
        held = across(b::holdPayIn);
        drawn();
        check("fixture: \"Pay in\" held down while a reform landed", reformed(held), Arrays.toString(held));
        check("...its release carries no shortfall in the old money (" + b.drafts().fundAsk() + ")", b.drafts().fundAsk() == 0);
        check("...and the inbox says the money was reformed", refused());

        // The vault's step to cover: the sum to buy, worked out at the draw.
        quietly(() -> b.change(() -> {
            g.setCurrencyRegime(ForeignAccounts.Regime.FLOAT);
            for (int i = 0; i < 2 * ForeignAccounts.MONEY_PLURAL.length; i++) g.sellForeignCurrency(1e30);
        }));
        b.vaultPage();
        check("fixture: the reserves sold, the vault offers a step to cover", b.vaultStepShown());
        pressed = b.pressVaultStep();
        double exchange = b.drafts().exchange();
        check("fixture: the step pressed in the money it was drawn in opens the exchange at its sum (" + exchange + ")", pressed && exchange > 0);
        b.vaultPage();
        held = across(b::holdVaultStep);
        drawn();
        check("fixture: the vault's step held down while a reform landed", reformed(held), Arrays.toString(held));
        check("...its release opens the exchange at no sum in the old money (" + b.drafts().exchange() + ")", b.drafts().exchange() == 0);
        check("...and the inbox says the money was reformed", refused());

        // The ticket's review (5): a reform clears the amount and the review with it; "Choose an amount" opens no review.
        quietly(() -> b.change(() -> g.fundPayIn(Math.min(g.getCash() / 2, 1e6))));
        key = b.fundAtReview(g.fundCashFree() / 50);
        check("fixture: an order at its review", key != null && b.fundReview());
        if (key == null) return;
        int waiting = b.fundWaiting();
        g.reformTheMoneysNextMonthForTest(1);
        int[][] ran = {null};
        quietly(() -> ran[0] = b.runToReform());
        check("fixture: a reform landed with the order at its review", reformed(ran[0]), Arrays.toString(ran[0]));
        check("a reform clears the reviewed order's amount and its review", b.drafts().ticket() == 0 && !b.fundReview(), b.ticketSays());
        b.fundTicket(key, 0, true, true);
        String says = b.ticketSays();
        b.pressTicket();
        check("fixture: an order at its review with no amount says \"Choose an amount\" (" + says + ")", "Choose an amount".equals(says));
        check("...and the press chooses one without reviewing it (" + b.ticketSays() + ")", b.drafts().ticket() > 0 && !b.fundReview());
        b.pressTicket();
        check("...so the next press reviews the order and places nothing", b.fundReview() && b.fundWaiting() == waiting, b.ticketSays() + ", " + (b.fundWaiting() - waiting) + " placed");

        // Policy's wage floor (6): dragged, held while a reform lands, Space pressed mid-drag draws the page again, then let go.
        b.holding(BorrowBench.Hold.SPACE, null, null);
        try {
            held = across(b::holdFloorAcrossReform);
        } finally {
            b.holding(BorrowBench.Hold.MOUSE, null, null);
        }
        check("fixture: the wage floor's dial held while a reform landed, the page drawn again under the hand", held != null && reformed(held),
                Arrays.toString(held));
        check("...its release stages no floor in the old money", held != null && held[2] == 0);
        check("...and its thumb, dragged on after the reform, stands where the new money draws it", held != null && held[3] == 1);
    }

    /* ----- 15. the press sweep (REV-CUR1 delta 5) ----- */

    interface Shown { boolean put() throws Exception; }
    interface Reading { double read() throws Exception; }

    /**
     * One money control of the sweep: what it is, what puts it on show (false where this city cannot), its hold, and what it must leave
     * as the reform left it: the city's money it moves, read straight off the model, or, for a control that puts a sum back (`draft`),
     * that sum after a draw, which is nothing; `landed`, if any, puts back what the reform took from the fixture once it has landed (the
     * founding's prices for the Issue, the bank's ask).
     */
    record Swept(String name, Shown show, Held hold, Reading reading, boolean draft, Runnable landed) {
        Swept(String name, Shown show, Held hold, Reading reading, boolean draft) { this(name, show, hold, reading, draft, null); }
    }

    static int sweepTowns;

    /** What a fixture saw, said where it fails. */
    static String why = "";

    /** A town of the sweep's own, fresh: ready, the fund with free cash, a line to buy back. */
    static void sweepTown() throws Exception {
        if (b != null) b.shut();
        quietly(() -> {
            g = FollowBench.fx(() -> BorrowCheck.town("borrow-screen-15-" + (++sweepTowns)));
            b = new BorrowBench(g);
        });
        ready();
    }

    /**
     * How far the sweep's reforms may take a town's money below its own: a real reform follows prices up and takes zeros off, the sweep's
     * take them with no rise, so past this a wage or a peg is a few millionths and a dial's step rounds to nothing.
     */
    static final double SWEEP_UNIT_LIMIT = 1e4;

    /**
     * This town while its money has room for two more reforms (Denomination.canLop(): the reform's, and the Issue's were it let through)
     * and is within SWEEP_UNIT_LIMIT of its own, else a fresh one.
     */
    static void roomForReforms() throws Exception {
        if (!g.getDenomination().canLop(100) || g.getDenomination().getUnit() >= SWEEP_UNIT_LIMIT) sweepTown();
        ready();
    }

    /** The fund with free cash to order with. */
    static boolean fundCash() throws Exception {
        if (g.fundCashFree() < 1_000) quietly(() -> b.change(() -> g.fundPayIn(Math.min(g.getCash() / 2, 1e6))));
        return g.fundCashFree() > 0;
    }

    /** A line the treasury can buy back, ten-year paper issued first where the town has none, and the cash to pay for all of it. */
    static Debt lineToBuy() throws Exception {
        Debt line = settled();
        if (line == null) {
            // Paper sold lately is bought back whole or not at all until its buyers have paid (FinancesScreen.closeWhyNot()): two months on.
            Borrowing.Ask ask = new Borrowing.Ask("Term", null, 10, Math.max(1_000, g.getCash() / 10), Auction.Cap.DEFAULT, false, false);
            quietly(() -> b.change(() -> {
                Borrowing.issue(g, ask, Borrowing.quote(g, ask));
                g.simulateMonths(2);
            }));
            line = settled();
        }
        if (line == null) return null;
        double price = g.quoteBuybackAtRest(line, g.buybackOfferable(line), Double.NaN).paid();
        quietly(() -> b.change(() -> g.setCashForTest(Math.max(g.getCash(), 100 * price))));
        return line;
    }

    /** The line a part of which the treasury can buy back now: holders offer it, and its buyers have paid for all of it. */
    static Debt settled() {
        Debt best = null;
        double most = 0;
        for (BookDesk.Line l : g.bookDesk().lines()) {
            Debt d = l.debt();
            if (d.unsettledFace() > 0 || d.getSettleDue() > 0) continue;
            Buyback.Result q = g.quoteBuybackAtRest(d, g.buybackOfferable(d), Double.NaN);
            if (q.takenFace() > 0 && q.paid() > most) {
                most = q.paid();
                best = d;
            }
        }
        return best;
    }

    /** A buyback's ticket, the book's or the console's, with half the line asked by its own chip. */
    static boolean partBuyback(boolean console) throws Exception {
        Debt line = lineToBuy();
        if (line == null) return false;
        if (console) b.consoleBuyback(line); else b.bookBuyback(line);
        boolean half = b.pressHalf();
        why = "half " + half + ", face \"" + b.drafts().face() + "\", " + b.buyBackSays();
        return half && !b.drafts().face().isBlank();
    }

    /** A security the fund can buy, its ticket opened. */
    static String fundKey() throws Exception { return fundCash() ? b.fundAtReview(g.fundCashFree() / 50) : null; }

    /** Prices put past where the reform unlocks (Denomination.UNLOCK_AT), as MoneyPagesCheck puts them: the reform's row has its button. */
    static void pricesRisen() {
        PriceIndex px = g.getPriceIndex();
        double[] risen = px.toSaveArray();
        int seen = Math.max(1, (int) Math.round(risen[4]));   // a town whose index has seen no month yet takes this one
        risen[4] = seen;
        risen[5 + Math.floorMod(seen - 1, PriceIndex.WINDOW)] = Denomination.UNLOCK_AT * 1.2;
        px.restore(risen);
    }

    /** The bank's offer's three buttons, and a callable line's call (REV-CUR1 delta 6, 4 and 5). */
    static final java.util.function.Predicate<javafx.scene.Node> OFFER_BOND = BorrowBench.buttonSays("Issue the " + Game.BUILD_BOND_YEARS + "-year bond and accept"),
            OFFER_BILL = BorrowBench.buttonSays("Issue the " + Game.BUILD_NOTE_MONTHS + "-month bill and accept"),
            ACCEPT = BorrowBench.buttonSays("Accept "), CALL = BorrowBench.buttonSays("Call it");

    /**
     * The bank asking for capital with the treasury holding `share` of it, as MoneyReformCheck.offer() asks, and the paper that would pay for
     * the rest selling: the households cover an issue only at a yield of 1 / HOUSEHOLD_PAPER_APPETITE, which a curve struck low leaves
     * above the cap (Pieces.coverCash() then holds the card's button). The expectations are raised a half point at a time until both sell.
     */
    static void offerThatSells(double share) {
        MoneyReformCheck.offer(g, share);
        DebtManager d = g.getDebtManager();
        for (int i = 0; i < 12 && share < 1 && unsold(); i++) d.strikeExpectations(d.getStruckInflation() + .005, d.getStruckExpected() + .005);
    }

    /** True while the bond or the bill that would cover the bank's ask comes up short at auction. */
    static boolean unsold() {
        double gap = g.preferredOfferShortBy();
        return g.quoteLongBondForCash(gap, Game.BUILD_BOND_YEARS, g.issueLot("Term")).isShort()
                || g.quoteTBill(gap, Game.BUILD_NOTE_MONTHS, g.issueLot("Note")).isShort();
    }

    /** The bank asking the city for capital, the treasury holding `share` of it (MoneyReformCheck.offer()), and its Capital page open: whether `which` is on show. */
    static boolean bankOffer(double share, java.util.function.Predicate<javafx.scene.Node> which) throws Exception {
        quietly(() -> b.change(() -> offerThatSells(share)));
        b.bankCapital();
        why = "pending " + g.isPreferredOfferPending() + ", asks " + g.preferredOfferSize() + ", short by " + g.preferredOfferShortBy()
                + "; the bank: " + g.getBank().getBranches() + " branches, equity " + g.getBank().equity() + " of " + g.getBank().minimumEquity() + ", " + g.getBank().payoutStance()
                + "; " + b.buttonsSaying("Issue the ") + b.buttonsSaying("Accept ")
                + "; the paper " + (unsold() ? "short" : "sells");
        return b.shown(which);
    }

    /** What taking the bank's offer moves: the preferred the city holds, and the paper it issued to pay for it. */
    static double offerTaken() { return g.getBank().preferredOutstanding() + g.getDebtManager().getAllPrincipal(); }

    /** A callable line the treasury can call now, as MoneyReformCheck makes one, the cash to pay for it, and its book open on it: whether its Call it is on show. */
    static boolean callable() throws Exception {
        Debt[] line = {null};
        quietly(() -> b.change(() -> {
            DebtManager d = g.getDebtManager();
            d.strikeExpectations(d.getStruckInflation() + .015, d.getStruckExpected() + .015);
            line[0] = d.addCallableBond(1_000, 60, g.getMonth(), d.curve().parYield(60), g.getMonth());
            g.setCashForTest(Math.max(g.getCash(), 1e7));
        }));
        why = "callable " + g.canCall(line[0]);
        if (!g.canCall(line[0])) return false;
        b.bookBuyback(line[0]);
        return b.shown(CALL);
    }

    /** The swept controls that hear the other button: a chip or a link, its click any button's. */
    static final java.util.Set<String> RIGHT_HEARD = java.util.Set.of("Borrow's \"a month's spending\"", "the ticket's \"Pay in\"", "the vault's step to cover",
            "a buyback's \"a quarter\"");

    /** Each money control the screens arm, the city's money it moves or the sum it puts back. */
    static List<Swept> swept() {
        return List.of(
                new Swept("Borrow's button", () -> { b.open(On.PANEL); b.amount(Math.max(1_000, g.getCash() / 20)); return b.canBorrow(On.PANEL); },
                        () -> b.holdBorrow(), () -> g.getDebtManager().getAllPrincipal(), false),
                new Swept("the book's Buy back, half the line asked", () -> partBuyback(false), () -> b.holdBookBuyBack(), () -> boughtBack(), false),
                new Swept("the console's Buy back, half the line asked", () -> partBuyback(true), () -> b.holdConsoleBuyBack(), () -> boughtBack(), false),
                new Swept("the fund's Place it", () -> fundKey() != null, () -> b.holdPlaceIt(), () -> g.getFund().getHandOrders().size(), false),
                new Swept("the fund's Pay in", () -> { b.fundTransfer(g.getCash() / 20); return b.goShown("Pay in "); }, () -> b.holdFundPayIn(), () -> g.fundCashFree(), false),
                new Swept("the fund's Draw out", () -> { if (!fundCash()) return false; b.fundTransfer(g.fundCashFree() / 4); return b.goShown("Draw out "); },
                        () -> b.holdFundDrawOut(), () -> g.fundCashFree(), false),
                new Swept("the fund's order of the bank's loans", () -> { if (!fundCash()) return false; b.fundLoans(g.fundCashFree() / 4); return b.goShown("Order "); },
                        () -> b.holdLoans(), () -> g.fundCashFree(), false),
                new Swept("the exchange's button", () -> { b.exchange(g.getCash() / 50); return b.goShown("Buy "); }, () -> b.holdExchange(),
                        () -> g.getForeignAccounts().getReservesUsd(), false),
                new Swept("the peg's apply at the currency foot", () -> {
                    quietly(() -> b.change(() -> g.setCurrencyRegime(ForeignAccounts.Regime.PEG)));
                    b.pegFoot();
                    return b.goShown("Devalue the peg");
                }, () -> b.holdPegApply(), () -> g.getForeignAccounts().getPegPerAnchor(), false),
                new Swept("the reform's Issue", () -> { quietly(() -> b.change(BorrowScreenCheck::pricesRisen)); b.reformPicked(10); why = "can reform " + g.canReformCurrency() + " at " + g.getPriceIndex().getIndex() + ", " + b.goWords(); return b.goShown("Issue the new "); },
                        () -> b.holdIssueCurrency(), () -> g.getDenomination().getUnit(), false, BorrowScreenCheck::pricesRisen),
                new Swept("the bank's offer, its bond's Issue and accept", () -> bankOffer(.5, OFFER_BOND), () -> b.holdAny(OFFER_BOND), BorrowScreenCheck::offerTaken, false,
                        () -> offerThatSells(.5)),
                new Swept("the bank's offer, its bill's Issue and accept", () -> bankOffer(.5, OFFER_BILL), () -> b.holdAny(OFFER_BILL), BorrowScreenCheck::offerTaken, false,
                        () -> offerThatSells(.5)),
                new Swept("the bank's offer, its Accept with the cash", () -> bankOffer(3, ACCEPT), () -> b.holdAny(ACCEPT), BorrowScreenCheck::offerTaken, false,
                        () -> offerThatSells(3)),
                new Swept("a callable line's Call it", BorrowScreenCheck::callable, () -> b.holdAny(CALL), () -> g.getDebtManager().getAllPrincipal(), false),
                new Swept("Borrow's \"a month's spending\"", () -> { b.open(On.PANEL); b.amount(0); return true; }, () -> b.holdPreset(), () -> b.drafts().ask(), true),
                new Swept("the ticket's \"by amount\"", () -> { String k = fundKey(); return k != null && b.fundTicket(k, 10, false, false); },
                        () -> b.holdByAmount(), () -> b.drafts().ticket(), true),
                new Swept("the ticket's first + step", () -> { String k = fundKey(); return k != null && b.fundTicket(k, 0, true, false); },
                        () -> b.holdTicketStep(), () -> b.drafts().ticket(), true),
                new Swept("the ticket's \"Pay in\"", () -> {
                    String k = fundKey();
                    if (k == null) return false;
                    quietly(() -> b.change(() -> g.fundDrawOut(g.fundCashFree())));
                    return b.fundTicket(k, 1_000, true, false);
                }, () -> b.holdPayIn(), () -> b.drafts().fundAsk(), true),
                new Swept("the exchange's button with nothing asked", () -> { b.exchange(0); return true; }, () -> b.holdExchangeChoose(), () -> b.drafts().exchange(), true),
                new Swept("the vault's step to cover", () -> {
                    quietly(() -> b.change(() -> {
                        g.setCurrencyRegime(ForeignAccounts.Regime.FLOAT);
                        for (int i = 0; i < 2 * ForeignAccounts.MONEY_PLURAL.length; i++) g.sellForeignCurrency(1e30);
                    }));
                    b.vaultPage();
                    return b.vaultStepShown();
                }, () -> b.holdVaultStep(), () -> b.drafts().exchange(), true),
                new Swept("a buyback's \"a quarter\"", () -> { Debt line = lineToBuy(); if (line == null) return false; b.bookBuyback(line); return true; },
                        () -> b.holdQuarter(), () -> b.drafts().face().isBlank() ? 0 : 1, true),
                new Swept("the peg's devalue step", () -> {
                    quietly(() -> b.change(() -> g.setCurrencyRegime(ForeignAccounts.Regime.PEG)));
                    b.currencyPage();
                    return true;
                }, () -> b.holdPegStep(), () -> b.pegStaged() ? 1 : 0, true),
                new Swept("Policy's wage floor dial (the Ladder every dial is)", () -> true, () -> b.holdFloorAcrossReform(), () -> b.floorStaged() ? 1 : 0, true));
    }

    /**
     * Whether two readings of the same figure agree, to a part in a billion of the larger: relative, since a peg after many reforms is a
     * small fraction of a unit and a part of one would swallow its move.
     */
    static boolean same(double a, double b) { return a == b || Math.abs(a - b) <= 1e-9 * Math.max(Math.abs(a), Math.abs(b)); }

    /** The digits of what a box or a draft says, its marks dropped: "1,234" is "1234". */
    static String digits(String s) { return s == null ? "" : s.replaceAll("[^0-9]", ""); }

    static String words(BorrowBench.Hold way) {
        return switch (way) {
            case MOUSE -> "the mouse alone";
            case SPACE -> "Space pressed under the hand";
            case KEYS -> "an arrow let go mid-hold, then Space";
            case SECOND -> "Space, then the other button clicked mid-hold";
            case RIGHT -> "the other button alone, held";
        };
    }

    /**
     * Every money control held while a reform lands, in each way a press can cross it (REV-CUR1 delta 5): the mouse alone, Space pressed
     * with the hand still down (the clock stops and the page is drawn again under it), and an arrow pressed and let go mid-hold (its
     * press the clock's speed's, its release on the control) then Space. Each refuses: it moves no money, puts back no sum, and the inbox
     * says the money was reformed, as the window drew the reform (REV-CUR1 delta 6, A); then, on show again, it takes a fresh press. SECOND
     * clicks the other button mid-hold after Space (delta 6, 1). A press that holds the clock has the reform land at once under it.
     */
    static void pressSweep() throws Exception {
        sweepTown();
        sweepControls(swept(), BorrowBench.Hold.CROSSING);
        // The chips and links that hear either button, held with the other alone (REV-CUR1 delta 7, 1): the press's epoch is the other button's.
        List<Swept> heard = swept().stream().filter(s -> RIGHT_HEARD.contains(s.name())).toList();
        check("fixture: the sweep holds each control that hears the other button (" + heard.size() + ")", heard.size() == RIGHT_HEARD.size());
        sweepControls(heard, List.of(BorrowBench.Hold.RIGHT));
        heldGo();
        lostRelease();
        boxesAcrossReform();
        heldKey();
        otherButton();
        keyOnDial();
    }

    /** Each of `controls` held across a reform in each of `ways`, as pressSweep() says. */
    static void sweepControls(List<Swept> controls, List<BorrowBench.Hold> ways) throws Exception {
        int swept = 0;
        for (BorrowBench.Hold way : ways) {
            for (Swept s : controls) {
                roomForReforms();
                String on = s.name() + ", " + words(way) + ": ";
                why = "";
                boolean[] shown = {false};
                quietly(() -> shown[0] = s.show().put());
                if (!shown[0]) { check(on + "fixture: on show", false, why); continue; }
                g.getInbox().reset();
                double[] mid = {Double.NaN};
                boolean[] toldAtReform = {false};
                b.holding(way, () -> g.reformCurrencyForTest(10), () -> {
                    // The reform has landed, and the window has said so as it drew it (REV-CUR1 delta 6, A): that line stands.
                    toldAtReform[0] = refused();
                    if (s.landed() != null) s.landed().run();
                    try { if (!s.draft()) mid[0] = s.reading().read(); } catch (Exception e) { throw new IllegalStateException(e); }
                });
                int[][] held = {null};
                g.reformTheMoneysNextMonthForTest(1);
                try {
                    quietly(() -> held[0] = s.hold().run());
                } finally {
                    b.holding(BorrowBench.Hold.MOUSE, null, null);
                }
                drawn();
                check(on + "fixture: held while a reform landed", reformed(held[0]), Arrays.toString(held[0]) + " " + why);
                if (held[0] != null && held[0].length > 3) check(on + "...its thumb, dragged on after the reform, stands where the new money draws it", held[0][3] == 1);
                double after = s.reading().read();
                if (s.draft()) check(on + "puts back no sum (" + after + ")", after == 0);
                else check(on + "moves no money (" + mid[0] + " then " + after + ")", same(mid[0], after));
                check(on + "...the inbox said so as the reform was drawn, the hand still down", toldAtReform[0]);
                Boolean armed = b.armedAtReform();
                if (armed != null) check(on + "...and the button stood up as it landed, the hand still down", !armed);
                check(on + "...and the inbox says the money was reformed", refused());
                boolean[] again = {false};
                quietly(() -> again[0] = s.show().put());
                Boolean passes = b.freshPressPasses();
                check(on + "...and afterwards, on show again (" + again[0] + "), a fresh press on it goes through (" + passes + ")", Boolean.TRUE.equals(passes), why);
                double before = s.reading().read();
                boolean[] pressed = {false};
                quietly(() -> pressed[0] = b.pressAfresh());
                double now = s.reading().read();
                check(on + "...and does its work in the new money (" + before + " then " + now + ")",
                        pressed[0] && !same(before, now), why);
                swept++;
            }
        }
        out.printf("  %d presses swept, %d controls in %d ways, over %d towns%n", swept, controls.size(), ways.size(), sweepTowns);
    }

    /** A held press's own go, the page drawn under the hand with no reform, and a key let go after the focus moved on. */
    static void heldGo() throws Exception {

        // The press's own go, with no reform under it: a page drawn under the hand hands the held button its new go as the press ends.
        roomForReforms();
        why = "";
        double[][] restaged = {null};
        quietly(() -> {
            b.change(BorrowScreenCheck::pricesRisen);
            b.reformPicked(10);
            if (b.goShown("Issue the new ")) restaged[0] = b.issueRestaged(100);
        });
        check("the Issue held while the page is drawn again with a hundred staged: fixture, its button drawn again in place",
                restaged[0] != null && restaged[0][1] == 1, Arrays.toString(restaged[0]));
        check("...and the release issues the ten it was pressed for (" + (restaged[0] == null ? "none" : restaged[0][0]) + ")",
                restaged[0] != null && Math.abs(restaged[0][0] - 10) < 1e-9);

        // A key let go after the focus moved on leaves no press behind: the button takes the page's new go.
        roomForReforms();
        Double[] stray = {null};
        quietly(() -> {
            b.change(BorrowScreenCheck::pricesRisen);
            b.reformPicked(10);
            if (b.goShown("Issue the new ")) stray[0] = b.issueAfterStrayKey(100);
        });
        check("a key pressed on the Issue and let go after the focus moved on leaves no press: the click issues the hundred staged since ("
                + stray[0] + ")", stray[0] != null && Math.abs(stray[0] - 100) < 1e-9);

    }

    /** Buy back after its release was lost, by the window or with its focus (REV-CUR1 delta 6, 2). */
    static void lostRelease() throws Exception {
        sweepTown();   // a town of its own: the sweep's reforms have taken its lines to the last cent
        // A press whose release was lost - heard by the window and not the button, or never, the window's focus gone - is over: the
        // handler the next draw gave the button is the one its next press runs (REV-CUR1 delta 6, 2).
        // ...and one let go off it with the focus kept, Buy back then fired by its action as a key fires it (REV-CUR1 delta 7, 3).
        for (int way = 0; way < 3; way++) {
            boolean focus = way == 1, fired = way > 0;
            String on = focus ? "Buy back held as the window's focus went and came back"
                    : "Buy back let go off it, its release lost" + (fired ? ", the focus kept" : "");
            String then = ", then \"a quarter\" chosen and Buy back " + (fired ? "fired" : "clicked");
            ready();
            Debt line = lineToBuy();
            check(on + ": fixture, a line to buy back", line != null);
            if (line == null) continue;
            double offered = g.buybackOfferable(line), face = line.getOustandingPrincipal();
            boolean[] ran = {false};
            quietly(() -> ran[0] = b.buyBackAfterLostRelease(line, focus, fired));
            double taken = face - line.getOustandingPrincipal();
            check(on + then + ": fixture, each on show", ran[0], b.buyBackSays().toString());
            check(on + then + ": a quarter is bought, not all (" + taken + " of " + offered + ")", taken > 0 && taken < .5 * offered);
        }

    }

    /** Borrow's amount box and the buyback's face box edited across a reform (REV-CUR1 delta 6, 3). */
    static void boxesAcrossReform() throws Exception {
        // A box held with the mouse while a reform lands, a digit typed before the release (REV-CUR1 delta 6, 3): drawn again at once in the
        // new money, it holds the digit without the old digits, Enter stamps none of them, and the inbox says the amounts were reset.
        for (boolean face : new boolean[] {false, true}) {
            String on = face ? "the buyback's face box" : "Borrow's amount box";
            roomForReforms();
            String[] before = {null};
            quietly(() -> {
                if (face) {
                    Debt line = lineToBuy();
                    if (line == null) return;
                    b.bookBuyback(line);
                    before[0] = b.put(b::faceField, "1234");
                } else {
                    b.open(On.PANEL);
                    before[0] = b.put(b::borrowBox, "1234");
                }
            });
            check(on + ": fixture, digits typed in it (" + before[0] + ")", before[0] != null && !digits(before[0]).isEmpty());
            if (before[0] == null || digits(before[0]).isEmpty()) continue;
            g.getInbox().reset();
            g.reformTheMoneysNextMonthForTest(1);
            int from = g.moneyEpoch();
            String[][] got = {null};
            quietly(() -> got[0] = b.editAcrossReform(face ? b::faceField : b::borrowBox));
            check(on + ": fixture, held while a reform landed", g.moneyEpoch() > from && got[0] != null);
            if (got[0] == null) continue;
            check(on + ", a digit typed before the release: the box holds it, none of the old digits (" + got[0][0] + ")",
                    got[0][0] != null && got[0][0].contains("5") && !digits(got[0][0]).contains(digits(before[0])));
            String kept = face ? b.drafts().face() : String.valueOf(b.drafts().typed()) + " " + b.amount(On.PANEL);
            check(on + "...and Enter stamps none of them (" + got[0][1] + "; " + kept + ")",
                    got[0][1] != null && !digits(got[0][1]).contains(digits(before[0])) && !digits(kept).contains(digits(before[0])));
            check(on + "...and the inbox says the money was reformed", refused());
        }

    }

    /** A digit key held in a box across a reform (REV-CUR1 delta 6, A). */
    static void heldKey() throws Exception {
        // A digit key held down in a box while a reform lands (delta 6, A): its repeats type nothing into the box drawn again.
        roomForReforms();
        quietly(() -> b.open(On.PANEL));
        g.getInbox().reset();
        g.reformTheMoneysNextMonthForTest(1);
        int keyFrom = g.moneyEpoch();
        String[][] key = {null};
        quietly(() -> key[0] = b.heldKeyAcrossReform(b::borrowBox));
        check("a digit key held in Borrow's box: fixture, a reform landed under it", g.moneyEpoch() > keyFrom && key[0] != null);
        check("...its repeats type nothing into the box drawn again (" + Arrays.toString(key[0]) + ")", key[0] != null && java.util.Objects.equals(key[0][0], key[0][1]));
        check("...and the inbox says the money was reformed", refused());

    }

    /** A key held on the floor's dial across a reform (REV-CUR1 delta 6, A). */
    static void keyOnDial() throws Exception {
        // End held on the floor's dial while the month's reform lands (delta 6, A): a key held on a control is input in flight, told as the
        // reform is drawn with the key still down; its release stages nothing, and the dial's next drag stages a floor.
        roomForReforms();
        g.getInbox().reset();
        g.reformTheMoneysNextMonthForTest(1);
        boolean[] toldAt = {false};
        int[][] end = {null};
        b.holding(BorrowBench.Hold.MOUSE, null, () -> toldAt[0] = refused());
        try {
            quietly(() -> end[0] = b.keyHeldOnFloorAcrossReform(javafx.scene.input.KeyCode.END));
        } finally {
            b.holding(BorrowBench.Hold.MOUSE, null, null);
        }
        check("End held on Policy's wage floor dial: fixture, a reform landed under it", end[0] != null && end[0][1] != end[0][0], Arrays.toString(end[0]));
        check("...the inbox said so as the reform was drawn, the key still down", toldAt[0]);
        check("...its release stages no floor in the old money", end[0] != null && end[0][2] == 0);
        boolean[] next = {false};
        quietly(() -> next[0] = b.pressAfresh() && b.floorStaged());
        check("...and the dial's next drag stages a floor", next[0]);
    }

    /** The floor's dial clicked with the other button alone (REV-CUR1 delta 6, 1). */
    static void otherButton() throws Exception {
        // The floor's dial clicked with the other button alone (delta 6, 1): it moves no thumb and stages nothing.
        check("fixture: no floor staged", !b.floorStaged());
        boolean[][] right = {null};
        quietly(() -> right[0] = b.rightClickFloor());
        check("Policy's wage floor dial clicked with the other button alone on its track moves no thumb and stages nothing ("
                + Arrays.toString(right[0]) + ")", right[0] != null && !right[0][0] && !right[0][1]);
    }

}
