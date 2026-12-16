package ham.citybuildersim.ui;

import ham.citybuildersim.Auction;
import ham.citybuildersim.Borrowing;
import ham.citybuildersim.MoneyDraft;
import ham.citybuildersim.CallTree;
import ham.citybuildersim.CityCalendar;
import ham.citybuildersim.Currency;
import ham.citybuildersim.Debt;
import ham.citybuildersim.DebtManager;
import ham.citybuildersim.DebtQuote;
import ham.citybuildersim.ForeignAccounts;
import ham.citybuildersim.Formats;
import ham.citybuildersim.Game;
import ham.citybuildersim.MoneyReform;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;
import java.util.function.UnaryOperator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.Money.pct2;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * The borrow screen (UX15): an amount, a term, a kind and one button, with the quote and what it does to the city beside them.
 *
 * WHY. Finances' Borrow was a page of two long cards: five instruments as paragraphs, the amount set by a row of steps, the quote in a
 * card beside it and the auction, the ladder and the bank's room under both, so that borrowing at all was a scroll and eight reads.
 * Jerus, 2026-11-29: "a new much better borrow screen, that shows the info, but is also very intuitive and easy to borrow fast, yet all
 * availbe options iwth icons and stuff"; he picked two of the mockups in docs/studies/ux15: ★A, the page - this class's page() - and B,
 * the ticket (BorrowTicket), "i love ticket.png image for its wuick borrow". Both are drawn from the pieces here and both stand on
 * {@link Borrowing}: one ask (the fields FinancesScreen keeps of it), one quote, one door that books it (at speed, today's, within a tolerance).
 *
 * Every figure is the model's: the quote DebtManager's and Game's through Borrowing.quote(), what it does to the city
 * Borrowing.effect(), the presets Borrowing.presets(), the terms Borrowing.terms(). Nothing is worked out here but how it is written.
 * The page is the panel's narrow form, its quote docked at the panel's right over the map (Frame.borrowDock); wide, the quote is the
 * page's second column. What is rarely set - the highest yield, the finer steps, the bids, the ladder - is under More.
 */
final class BorrowScreen {

    /** The docked quote's width. */
    static final double QUOTE_WIDTH = 392;

    /** The gap between the page's parts. */
    static final double GAP = 16;

    /** How tall a term's bar is drawn at the most and at the least. */
    private static final double BAR = 34, BAR_LEAST = 6;

    /** A floater's margins are drawn against no less than this (25 basis points), so a margin near nothing stays a low bar. */
    private static final double MARGIN_SCALE = 0.0025;

    private final UserInterface ui;
    private final FinancesScreen fin;

    BorrowScreen(UserInterface ui, FinancesScreen fin) {
        this.ui = ui;
        this.fin = fin;
    }

    /* =====================================================================
       THE ASK, AND ONE LOOK AT IT
       ===================================================================== */

    /** The preset pressed last, what it stood at and the ask it set: lit while both still stand. */
    private record Picked(String preset, double figure, double ask) { }
    private Picked picked;

    /** What the last press of Borrow said, under the button until the next press or the next ask; null for nothing. A month leaves it: at speed one lands before it is read. */
    String said;
    /** Whether that was a refusal: the quote had moved, or nothing was raised. */
    private boolean refused;
    /** The ask it was said of. */
    private Borrowing.Ask saidOf;
    /** The button is off until then (System.nanoTime()): a press that booked nothing has just put another quote under the pointer. 0 for never. */
    private long idleUntil;

    /** How long the button is off after a press that booked nothing (ms): the second press of a hand already on its way books no quote unread. */
    static final double IDLE_MS = 800;

    /** The ask as it stands, as the market can take it (Borrowing.fitted()): what both surfaces show, quote and book. */
    Borrowing.Ask ask() {
        return Borrowing.fitted(ui.game, new Borrowing.Ask(fin.borrowType, fin.borrowAbroad ? fin.borrowMoney : null, fin.borrowTerm,
                fin.borrowAsk.amount(), fin.borrowCap, fin.borrowCallable, fin.borrowHold));
    }

    /** One look at the ask: its kind, whether the window abroad is shut to it, its quote (null: nothing asked), the sale at auction (null abroad) and what it does to the city (with no quote that sells, the city as it is: what the strip reads, so its figures are the quote's before). Its sum is the draft the ask was drawn from: a press books that, never the draft as it stands later (REV-CUR1 delta 5). */
    record Look(Borrowing.Ask ask, FinancesScreen.Instrument kit, boolean shut, DebtQuote quote, Auction.Result sale, Borrowing.Effect effect, MoneyDraft sum) {
        boolean sells()  { return Borrowing.sells(quote); }
        boolean raises() { return Borrowing.raises(quote); }

        /** The months the paper runs: a line reopened, the months it has left. */
        int months() { return sale != null && !sale.isEmpty() ? sale.ask().months() : ask.months(); }
    }

    /** The look the last draw was made from, for the checks: what is on the screen. */
    Look shown;

    Look look() {
        Game g = ui.game;
        Borrowing.Ask ask = ask();
        if (said != null && !ask.equals(saidOf)) said = null;
        boolean shut = ask.abroad() && !Borrowing.abroad(g).offered();
        DebtQuote quote = shut ? null : Borrowing.quote(g, ask);
        Auction.Result sale = ask.abroad() || quote == null ? null : quote.auction();
        shown = new Look(ask, FinancesScreen.instrument(ask.kind()), shut, quote, sale, Borrowing.effect(g, ask, quote), fin.borrowAsk);
        return shown;
    }

    /** A figure in the ask's money. */
    static String in(Borrowing.Ask ask, double thousands) {
        return ask.abroad() ? FinancesScreen.inMoney(ask.money(), thousands) : Money.money(thousands);
    }

    private static DoubleFunction<String> in(Borrowing.Ask ask) { return v -> in(ask, v); }

    /** The moneys' units (CUR1): the model keeps every foreign figure in its money's founding unit, and this screen shows and reads them in today's. */
    private MoneyReform mr() { return ui.game.getMoneyReform(); }

    /** A figure of the ask's money, founding to today's unit: abroad it is a foreign money's, at home the city's own, which the model divides itself. */
    private double today(Borrowing.Ask ask, double thousands) { return ask.abroad() ? mr().shownIn(ask.money(), thousands) : thousands; }

    /** in() of a figure in today's unit: what the page shows. (in() itself writes the founding figure the bench hands it.) */
    private String shown(Borrowing.Ask ask, double thousands) { return in(ask, today(ask, thousands)); }

    /** The amount asked, in today's unit of the money asked in: what the box shows as the ask. */
    private double askToday() { return fin.borrowAbroad ? mr().shownIn(fin.borrowMoney, fin.borrowAsk.amount()) : fin.borrowAsk.amount(); }

    /** An amount typed in today's unit of the money asked in, in the model's founding one (NaN, a word not read, stays NaN). */
    private double typedAmount(double amount) { return fin.borrowAbroad ? mr().typedIn(fin.borrowMoney, amount) : amount; }

    /** The mark of the ask's money. */
    static String mark(Borrowing.Ask ask) {
        return ask.abroad() ? FinancesScreen.markOf(ask.money()).trim() : Money.sign();
    }

    /** The ask as its box writes it: "555.7B", no mark; empty with nothing asked. */
    static String amountText(double amount) {
        return amount > 0 ? Currency.marked("", Money.money(amount)) : "";
    }

    /** The ask to the last unit, "D$555,678,901,234". */
    private String exact(Borrowing.Ask ask) {
        String own = Money.write(String.format("%,.0f", Money.toDollars(today(ask, ask.amount()))));
        return ask.abroad() ? Currency.marked(FinancesScreen.markOf(ask.money()), own) : own;
    }

    /**
     * A whole ask taken from outside the screen (UX16: Build's funding page's "More ways to borrow"): its kind, term, amount, cap and the
     * rest become the screen's, as take() takes them, but undrawn: the caller opens Borrow next, and that draws it (REV-UX16: take()'s
     * redraw drew Finances' last page for nothing first).
     */
    void askFor(Borrowing.Ask a, int epoch) { adopt(a, epoch); }

    /** The ask moved to `to`'s: what was typed and said is dropped, and the surface on show is drawn on it. */
    private void take(Borrowing.Ask to, int epoch) {
        adopt(to, epoch);
        redraw();
    }

    /** The ask moved to `to`'s, what was typed and said dropped; nothing drawn. `epoch` is the money its amount was worked out in (MoneyDraft). */
    private void adopt(Borrowing.Ask to, int epoch) {
        fin.borrowType = to.kind();
        fin.borrowTerm = to.term();
        fin.borrowAbroad = to.abroad();
        if (to.abroad()) fin.borrowMoney = to.money();
        fin.borrowAsk = new MoneyDraft(Double.isFinite(to.amount()) ? Math.max(0, to.amount()) : 0, Kept.pressedIn(epoch));
        fin.borrowCap = to.cap();
        fin.borrowCallable = to.callable();
        fin.borrowHold = to.hold();
        // The page's own name follows, so a redraw of it, a crumb and a door stand where the ask does.
        if ("Borrow".equals(fin.financeArea)) fin.financePage = to.abroad() ? "Abroad" : "At home";
        unsay();
    }

    /** The ask changed in all but its amount, which keeps its money. */
    private void change(UnaryOperator<Borrowing.Ask> how) { take(how.apply(ask()), fin.borrowAsk.epoch()); }

    /** What was typed and not set, what the box refused and what the last press said, all dropped. */
    private void unsay() {
        fin.askTyped = null;
        fin.askRefused = null;
        said = null;
    }

    private void say(String words, boolean refusal) {
        said = words;
        refused = refusal;
        saidOf = ask();
    }

    /** The surface on show drawn again: the ticket over the map, or the page. */
    void redraw() {
        if (onTicket()) ui.frame.ticket.draw();
        else fin.showFinanceMenu();
    }

    private boolean onTicket() { return ui.frame != null && ui.frame.ticket.showing(); }

    /** The box the ask is typed into, as last drawn. */
    private TextField askBox;

    /** A sum typed into the ask's box, in the money its digits were begun in (Kept.drafted(): REV-CUR1 delta 7). */
    private MoneyDraft askDraft(double amount) { return askBox == null ? ui.game.draft(amount) : Kept.drafted(askBox, amount); }

    /** The amount set by a step, a preset or clear. */
    void setAmount(MoneyDraft amount) { take(ask().with(amount.amount()), amount.epoch()); }

    /** What a step starts from: what is typed and not yet set, when it reads as an amount, else the ask. */
    MoneyDraft base() {
        double typed = fin.askTyped == null ? Double.NaN : typedAmount(FinancesScreen.askFromWords(fin.askTyped));
        return Double.isNaN(typed) ? fin.borrowAsk : askDraft(typed);
    }

    /** The amount scaled, or moved by a step of its own size. */
    private void scale(double by) { MoneyDraft b = base(); setAmount(b.with(b.amount() * by)); }
    /** A step worked out in `epoch`: the draw that showed it, or now. */
    private void step(double by, int epoch) { MoneyDraft s = base().plus(by, epoch); setAmount(s.with(Math.max(0, s.amount()))); }

    /** A preset pressed: its ask set, and the preset lit while its figure stands. `epoch` is the draw that worked the preset out. */
    void press(Borrowing.Preset p, int epoch) {
        Borrowing.Ask ask = ask();
        double amount = Borrowing.asking(ui.game, ask, p);
        picked = new Picked(p.key(), p.amount(), amount);
        setAmount(new MoneyDraft(amount, Kept.pressedIn(epoch)));
    }

    private boolean lit(Borrowing.Preset p, Borrowing.Ask ask) {
        return p.offered() && picked != null && picked.preset().equals(p.key()) && picked.figure() == p.amount() && picked.ask() == ask.amount();
    }

    /** A kind picked: its term the nearest to the one asked in years, a bill's six months and from a bill ten years. The amount stays. */
    void pickKind(String kind) {
        Borrowing.Ask a = ask();
        if (a.kind().equals(kind)) return;
        int term = "Note".equals(kind) ? 6 : "Note".equals(a.kind()) ? 10 : a.term();
        take(new Borrowing.Ask(kind, a.money(), Borrowing.nearestTerm(kind, term), a.amount(), a.cap(), a.callable(), a.hold()), fin.borrowAsk.epoch());
    }

    void pickTerm(int term) {
        change(a -> new Borrowing.Ask(a.kind(), a.money(), term, a.amount(), a.cap(), a.callable(), a.hold()));
    }

    void pickCallable(boolean on) {
        change(a -> new Borrowing.Ask(a.kind(), a.money(), a.term(), a.amount(), a.cap(), on, a.hold()));
    }

    void pickHold(boolean on) {
        change(a -> new Borrowing.Ask(a.kind(), a.money(), a.term(), a.amount(), a.cap(), a.callable(), on));
    }

    /** The money picked, null the city's own at home: the amount is carried across at the month's rates. A money from home opens abroad. */
    void pickMoney(String money) {
        Borrowing.Ask a = ask();
        if (java.util.Objects.equals(money, a.money())) return;
        double carried = Borrowing.carried(ui.game, a, money);
        picked = null;
        take(new Borrowing.Ask(fin.borrowType, money, fin.borrowTerm, carried, a.cap(), a.callable(), a.hold()), fin.borrowAsk.epoch());
    }

    /** At home or abroad: abroad in the money last borrowed in there. */
    void pickWhere(boolean abroad) {
        pickMoney(abroad ? fin.borrowMoney : null);
    }

    /** A door onto the page at home or abroad (FinancesScreen.open()): the amount, where the other was on show, is carried across. */
    void arrive(boolean abroad) {
        if (ui.game != null && fin.borrowAbroad != abroad) {
            fin.borrowAsk = fin.borrowAsk.with(Borrowing.carried(ui.game, ask(), abroad ? fin.borrowMoney : null));
            fin.borrowAbroad = abroad;
            picked = null;
            unsay();
        }
        said = null;
    }

    /** Another city opened (FinancesScreen.leaveCity()), not a replay's other month of one: nothing asked, nothing typed, nothing said, the choices the screen opens with. Whether More is open is the player's, and stays. */
    void leaveCity() {
        fin.borrowType = "Term";
        fin.borrowTerm = 10;
        fin.borrowAsk = MoneyDraft.NONE;
        fin.borrowHold = false;
        fin.borrowAbroad = false;
        fin.borrowMoney = Currency.FOREIGN_CODE;
        fin.borrowCallable = false;
        fin.borrowCap = Auction.Cap.DEFAULT;
        fin.askTypedOver = 0;
        picked = null;
        shown = null;
        refused = false;
        saidOf = null;
        idleUntil = 0;
        // The page's own name follows the ask, as in take().
        if ("Borrow".equals(fin.financeArea)) fin.financePage = "At home";
        unsay();
    }

    /** Whether the button is off for the beat after a press that booked nothing. */
    private boolean idle() { return idleUntil != 0 && System.nanoTime() < idleUntil; }

    /** A press that booked nothing: what it says, and the button off for a beat, then drawn on again. */
    private void refuse(String words) {
        say(words, true);
        idleUntil = System.nanoTime() + (long) (IDLE_MS * 1e6);
        javafx.animation.PauseTransition beat = new javafx.animation.PauseTransition(javafx.util.Duration.millis(IDLE_MS + 20));
        beat.setOnFinished(e -> ui.redrawSoon());
        beat.play();
        redraw();
    }

    /**
     * Borrow pressed: the quote on show booked - or, where a month turned under the press, today's, when it is no worse for the city within
     * a tolerance (Borrowing.issue()), and it says so. Issued, the page goes to the receipt and the ticket says what came in. Past the
     * tolerance nothing is booked and today's is on show with the words. An amount typed and not yet set is taken first: its quote is drawn,
     * and the next press borrows it.
     */
    void book(Look at, int press) {
        if (idle()) return;
        if (fin.askTyped != null && fin.askTypedOver == fin.borrowAsk.amount() && !fin.askTyped.trim().equals(amountText(askToday()))) {
            takeTyped(fin.askTyped.trim());
            refuse(fin.askRefused != null ? fin.askRefused : fin.borrowAsk.amount() > 0 ? TYPED : "Nothing is asked: nothing was borrowed.");
            return;
        }
        Borrowing.Booked b = Borrowing.issue(ui.game, at.sum().pressedIn(press), at.ask(), at.quote());   // the draft its quote was drawn with, as its press took it (REV-CUR1 delta 5)
        boolean ticket = onTicket();
        if (!b.issued()) {
            refuse(b.words() == null ? "Nothing issued." : b.words().trim());
            return;
        }
        ui.sound.play(Sound.Effect.BOND);     // (SND1) paper sold on the Borrow page
        String moved = b.stale() ? movedWords(at.quote(), b.quote()) : null;
        fin.borrowAsk = MoneyDraft.NONE;
        picked = null;
        unsay();
        if (ticket) {
            say("Borrowed: " + shown(at.ask(), b.quote().cashReceived()) + " received, " + shown(at.ask(), b.quote().faceValue()) + " owed." + (moved == null ? "" : " " + moved), false);
            ui.redraw();
        } else {
            fin.showDebtResultMenu(b.quote(), at.ask().abroad(), at.ask().money(), b.words(), moved);
        }
    }

    /** What a press says that took an amount typed and not yet set. */
    static final String TYPED = "What you typed is asked for now, and this is its quote: press again to borrow it.";

    /** What is said of a sale booked at today's quote and not the one pressed. */
    static String movedWords(DebtQuote shown, DebtQuote now) {
        return "The quote moved as you pressed: booked at " + FinancesScreen.pct3(now.marketRate()) + " a year, where the button's was " + FinancesScreen.pct3(shown.marketRate()) + ".";
    }

    /* =====================================================================
       THE PAGE (★A)
       ===================================================================== */

    /** Whether the page is drawn in the panel, its quote docked over the map: the frame's form for it. */
    private boolean docked() { return ui.frame != null && ui.frame.inPanel(); }

    /** The page drawn: what FinancesScreen.drawPage() runs for Borrow, inside the page's own scope. */
    void draw(boolean abroad) {
        fin.borrowAbroad = abroad;
        Look at = look();
        boolean narrow = docked();
        VBox page = Kept.scope("page", () -> {
            VBox p = Kept.column(GAP);
            p.setFillWidth(true);
            Pieces.pad(p, ROOM);
            if (narrow) controls(p, at);
            else p.getChildren().add(Kept.scope("wide", () -> {
                VBox left = Kept.scope("left", () -> {
                    VBox l = Kept.column(GAP);
                    controls(l, at);
                    return l;
                });
                VBox right = Kept.scope("quote", () -> quoteCard(at, false));
                GridPane two = equalColumns(2, GAP);
                GridPane.setValignment(right, javafx.geometry.VPos.TOP);
                GridPane.setFillHeight(right, false);
                two.add(left, 0, 0);
                two.add(right, 1, 0);
                return two;
            }));
            if (!at.shut()) p.getChildren().add(Kept.scope("more", () -> more(at, narrow)));
            if (ui.frame != null) p.getChildren().add(Kept.scope("ticket", () -> door("Quick borrow: the ticket over the map", Palette.ACCENT, ui::openBorrowTicket)));
            return p;
        });
        VBox frame = Kept.column(Palette.GAP, Kept.scope("strip", () -> strip(at)));
        frame.getChildren().addAll(fin.alertBands());
        fin.frameOver(frame, page);
        if (narrow) {
            Kept.draw(ui.frame.borrowPool, () -> Kept.set(ui.frame.borrowDock.getChildren(), List.of(Kept.scope("quote", () -> quoteCard(at, true)))));
        }
    }

    /** The room round the page: every wide page's (Pieces.widePage()), and a little over its first title. */
    private static final Insets ROOM = new Insets(4, 18, UserInterface.PAGE_FOOT, 18);

    /** HOW MUCH, FOR HOW LONG, WHAT KIND and WHERE; with the window abroad shut, why it is and what is owed there. */
    private void controls(VBox p, Look at) {
        Borrowing.Ask ask = at.ask();
        if (at.shut()) {
            p.getChildren().add(Kept.scope("shut", () -> FinancesScreen.cardOn(FinancesScreen.cardStyle(Palette.BAD),
                    FinancesScreen.caption("THE WINDOW ABROAD IS SHUT", null),
                    FinancesScreen.words(Borrowing.abroad(ui.game).why() + ". Everything already borrowed still falls due on schedule - a "
                            + "shut window stops new lending, not old obligations.", Palette.SIZE_BODY + 1, Palette.BAD_TEXT))));
            p.getChildren().add(Kept.scope("where", () -> where(at)));
            if (ui.game.getDebtManager().hasForeignDebt()) p.getChildren().add(Kept.scope("door", fin::foreignDoor));
            return;
        }
        p.getChildren().addAll(
                Kept.scope("much", () -> howMuch(at)),
                Kept.scope("long", () -> howLong(at)),
                Kept.scope("kind", () -> whatKind(at)),
                Kept.scope("where", () -> where(at)));
        if (ask.abroad() && ui.game.getDebtManager().hasForeignDebt()) p.getChildren().add(Kept.scope("door", fin::foreignDoor));
    }

    /* ----- the strip: what the city has and owes ----- */

    /**
     * CASH, OWED, THE RATE and NEXT DUE, each with a line under it, and the coupon under the four; all but the cash open their pages. What is
     * owed, its share of a year's output, the rate and the rating are the look's own, struck with the quote, so the strip and the quote's
     * "before" are one figure (an overdraft moves them between the months' ends).
     */
    private Node strip(Look at) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        Borrowing.Effect now = at.effect();
        GridPane grid = equalColumns(4, 0);
        Debt soonest = fin.soonest();
        grid.add(cell("CASH", Money.money(g.getCash()), g.getCash() < 0 ? Palette.BAD : Palette.TEXT_HEAD,
                g.hasTreasuryMonth() ? "banked " + Money.signed(g.getTreasuryChange(), false) + " last month" : "no month closed yet",
                false, null, null), 0, 0);
        grid.add(cell("OWED", Money.money(now.debtBefore()), Palette.TEXT_HEAD,
                now.debtBefore() < Money.NOTHING ? "nothing owed" : OWED + (now.measured() ? ", " + FinancesScreen.pc1(now.ratioBefore()) + " of a year's output" : ", no output to compare"),
                true, "The book: every piece of paper, and what each would cost to retire", () -> fin.open("The book", null, null)), 1, 0);
        grid.add(cell("YOUR RATE", pct2(now.rateBefore()), ledger.atCeiling() ? Palette.BAD : Palette.TEXT_HEAD,
                "rated " + now.ratingBefore() + "\nfloor " + pct2(ledger.floorRate()),
                true, "Your rate: what it is made of", () -> fin.open("The position", "Your rate", null)), 2, 0);
        grid.add(cell("NEXT DUE", soonest == null ? "nothing" : Money.money(soonest.getOustandingPrincipal()),
                soonest == null ? Palette.TEXT_SPENT : fin.urgency(soonest.getMaturityMonth() - g.getMonth()),
                soonest == null ? "no city debt" : CityCalendar.formatShort(soonest.getMaturityMonth()) + "\n" + CityCalendar.until(g.getMonth(), soonest.getMaturityMonth()),
                true, "The ladder: every payment the city's paper still asks", () -> fin.open(null, null, FinancesScreen.LADDER)), 3, 0);
        VBox box = Kept.column(0, grid, Kept.scope("coupon", this::coupon));
        box.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    /** Which debt the strip's OWED is, and the quote's: all of it, where Finances' own OWED is the paper at face. */
    static final String OWED = "all that is owed";

    /** The coupon the city pays already, under the four: in cash next month, its share of a month's take, and what pays at maturity instead. */
    private Node coupon() {
        Label name = Kept.label("COUPON");
        name.setMinWidth(Region.USE_PREF_SIZE);
        name.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.MONEY));
        Label figure = Kept.label(Money.money(ui.game.getDebtManager().getMonthlyCoupon()));
        figure.setMinWidth(Region.USE_PREF_SIZE);
        figure.setStyle(BuildScreen.figureAt(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        Label note = FinancesScreen.words(fin.couponNote(), Palette.SIZE_LABEL, Palette.TEXT_LABEL);
        HBox.setHgrow(note, Priority.ALWAYS);
        HBox row = Kept.row(8, name, figure, note);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 5 10 6 10; -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 1 0 0 0; -fx-cursor: hand;");
        Kept.give(row.onMouseClickedProperty(), e -> fin.open("The position", "Debt service", null));
        tip(row, "Debt service: what the paper costs against what the city takes in");
        return row;
    }

    private Node cell(String name, String figure, String tone, String note, boolean edge, String tip, Runnable go) {
        return Kept.scope("cell:" + name, () -> {
            Label n = Kept.label(name);
            n.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.MONEY));
            Label v = Kept.label(figure);
            v.setMinWidth(0);
            v.setStyle(BuildScreen.figureAt(14, tone));
            Label under = FinancesScreen.words(note, Palette.SIZE_LABEL, Palette.TEXT_LABEL);
            VBox c = Kept.column(2, n, v, under);
            c.setMinWidth(0);
            c.setStyle("-fx-padding: 8 8 8 10;" + (edge ? " -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 0 1;" : "")
                    + (go == null ? "" : " -fx-cursor: hand;"));
            if (go != null) {
                Kept.give(c.onMouseClickedProperty(), e -> go.run());
                tip(c, tip);
            }
            return c;
        });
    }

    /* ----- how much ----- */

    private Node howMuch(Look at) {
        Borrowing.Ask ask = at.ask();
        Label clear = Kept.scope("clear", () -> ask.amount() > 0 || fin.askTyped != null ? stepChip("clear", () -> setAmount(MoneyDraft.NONE), true) : null);
        VBox box = Kept.column(8, head("HOW MUCH", FinancesScreen.askTypedInfo(ask.abroad() ? ask.money() : Currency.FOREIGN_CODE),
                "lots of " + shown(ask, Borrowing.lot(ui.game, ask)) + " · Enter sets what is typed", clear));
        double lead = leadStep(ask);
        HBox row = Kept.row(8);
        row.getChildren().add(Kept.scope("less", () -> stepButton(Icons.MINUS, "Less by " + shown(ask, lead), () -> step(-leadStep(ask()), ui.game.moneyEpoch()))));
        Node amount = Kept.scope("box", () -> amountBox(at, false));
        HBox.setHgrow(amount, Priority.ALWAYS);
        row.getChildren().add(amount);
        row.getChildren().add(Kept.scope("more", () -> stepButton(Icons.PLUS, "More by " + shown(ask, lead), () -> step(leadStep(ask()), ui.game.moneyEpoch()))));
        row.setAlignment(Pos.CENTER_LEFT);
        box.getChildren().add(row);
        if (fin.askRefused != null) box.getChildren().add(Kept.scope("refused", () -> FinancesScreen.words(fin.askRefused, Palette.SIZE_LABEL + 1, Palette.BAD)));
        box.getChildren().add(Kept.scope("presets", () -> presets(at)));
        return box;
    }

    /** One unit of the amount's leading digit, never under a lot (MagnitudeSteps): what − and + move it by. */
    private double leadStep(Borrowing.Ask ask) {
        return ham.citybuildersim.MagnitudeSteps.of(base().amount(), Borrowing.lot(ui.game, ask))[0];
    }

    private Node stepButton(String svg, String words, Runnable go) {
        StackPane b = Kept.stack(icon(svg, Palette.TEXT_BODY, 16));
        b.setMinSize(40, 52);
        prefSize(b, 40, 52);
        b.setMaxSize(40, 52);
        press(b, "-fx-background-color: " + Palette.CONTROL + "; -fx-background-radius: 8; -fx-border-radius: 8;", Palette.EDGE, Palette.TEXT_LABEL, go);
        tip(b, words);
        return b;
    }

    /**
     * The amount's box: the money's mark, the field, and at its right the amount to the last unit (with nothing asked, how to type it).
     * The field shows the ask in short ("555.7B") and takes what is typed in the same words; Enter sets it, and so does leaving it.
     * What it shows of the ask and was not touched is never read back, so leaving it moves nothing.
     */
    Node amountBox(Look at, boolean small) {
        Borrowing.Ask ask = at.ask();
        boolean after = !ask.abroad() && Currency.writing().signAfter();
        Label mark = Kept.label(mark(ask));
        mark.setMinWidth(Region.USE_PREF_SIZE);
        mark.setStyle(Palette.mono().isEmpty() ? "" : "-fx-font-family: " + Palette.mono() + "; -fx-font-size: " + (small ? 16 : 18) + "px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");

        if (fin.askTyped != null && fin.askTypedOver != fin.borrowAsk.amount()) fin.askTyped = null;
        String text = fin.askTyped != null ? fin.askTyped : amountText(today(ask, ask.amount()));
        TextField field = Kept.of(TextField.class, TextField::new);
        Kept.text(field, text);
        askBox = field;
        field.setPromptText("type an amount");
        field.setMinWidth(60);
        field.setPrefWidth(small ? 120 : 160);
        field.setMaxWidth(Double.MAX_VALUE);
        field.setStyle(Palette.Fonts.monoSemiBold() + " -fx-font-size: " + (small ? 22 : 26) + "px; -fx-text-fill: " + Palette.TEXT_HEAD + ";"
                + " -fx-prompt-text-fill: " + Palette.TEXT_SPENT + "; -fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 0 0 0 2;");
        field.setFocusTraversable(false);
        HBox.setHgrow(field, Priority.ALWAYS);
        Kept.give(field.onActionProperty(), e -> commit(field, true));
        // Kept: the field is the one the last draw made, so its listeners go on once; they read the field and the screen when they fire.
        if (Kept.isNew(field)) {
            field.textProperty().addListener((o, was, now) -> {
                if (Kept.drawing()) return;
                fin.askTyped = now == null ? "" : now;
                fin.askTypedOver = fin.borrowAsk.amount();
            });
            field.focusedProperty().addListener((o, was, now) -> {
                if (now) return;
                javafx.application.Platform.runLater(() -> {
                    if (field.getScene() != null && !field.isFocused()) commit(field, false);
                });
            });
        }
        // A press that moved the ask while the field has the focus: a kept draw never sets a field under the typing (Kept.text), and what is
        // typed always reaches askTyped, so a focused field that says something else is one a press has changed. Set here, the caret at its end.
        if (field.isFocused() && !text.equals(field.getText())) {
            field.setText(text);
            field.positionCaret(text.length());
        }
        fin.askBoxDrawn(field);

        Label hint = Kept.label(ask.amount() > 0 && fin.askTyped == null ? exact(ask) : "type it:\n40B, 2.5T, 750M");
        hint.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED) + " -fx-text-alignment: right;");
        hint.setMinWidth(Region.USE_PREF_SIZE);
        hint.setMouseTransparent(true);
        HBox box = Kept.row(8);
        if (after) box.getChildren().setAll(field, mark, hint);
        else box.getChildren().setAll(mark, field, hint);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setMinHeight(small ? 48 : 52);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setStyle("-fx-padding: 4 14 4 14; -fx-background-color: " + Palette.FIELD + "; -fx-background-radius: 8; -fx-border-radius: 8; -fx-cursor: text;"
                + " -fx-border-color: " + (fin.askRefused != null ? Palette.BAD : Palette.ACCENT) + ";");
        Kept.give(box.onMouseClickedProperty(), e -> {
            if (!field.isFocused()) {
                field.requestFocus();
                field.selectAll();
            }
        });
        return box;
    }

    /**
     * What is in the field, set as the ask - or, when it cannot be read, said under it with the ask left as it was; emptied, nothing is
     * asked. Enter draws at once; leaving the field asks the window for a redraw, which waits for the mouse button to come up
     * (UserInterface.redrawSoon()), so the press that took the focus away still lands on what it was aimed at. A press of Borrow takes it
     * too (book()).
     */
    private void commit(TextField field, boolean enter) {
        boolean changed = takeTyped(field.getText() == null ? "" : field.getText().trim());
        // Set: a page built anew under it takes no focus back (FinancesScreen.showFinanceMenu()).
        if (fin.askField == field) fin.askField = null;
        if (enter) redraw();
        else if (changed) ui.redrawSoon();
    }

    /** What is typed taken as the ask, or refused; true when the ask or what the box says moved. */
    private boolean takeTyped(String typed) {
        if (fin.askTyped == null || typed.equals(amountText(askToday()))) {
            boolean changed = fin.askTyped != null || fin.askRefused != null;
            fin.askTyped = null;
            fin.askRefused = null;
            return changed;
        }
        double amount = typed.isEmpty() ? 0 : typedAmount(FinancesScreen.askFromWords(typed));
        if (Double.isNaN(amount)) {
            String words = FinancesScreen.askRefusal(typed);
            boolean changed = !words.equals(fin.askRefused);
            fin.askRefused = words;
            fin.askTyped = typed;
            fin.askTypedOver = fin.borrowAsk.amount();
            return changed;
        }
        fin.borrowAsk = askDraft(amount);   // typed into the box: in the money its digits were begun in
        unsay();
        return true;
    }

    /** The amounts worth asking for, each with its figure; one that is nothing today dashed, with why. */
    Node presets(Look at) {
        Borrowing.Ask ask = at.ask();
        FlowPane flow = Kept.flow(8, 8);
        for (Borrowing.Preset p : Borrowing.presets(ui.game, ask)) flow.getChildren().add(Kept.scope("preset:" + p.key(), () -> presetChip(p, ask)));
        return flow;
    }

    private Node presetChip(Borrowing.Preset p, Borrowing.Ask ask) {
        int epoch = ui.game.moneyEpoch();   // the preset's figure is this draw's money (REV-CUR1 delta 4, 3)
        boolean on = lit(p, ask), offered = p.offered();
        HBox chip = Kept.row(6);
        if (offered) chip.getChildren().add(Kept.scope("mark", () -> icon(Icons.QUICK, on ? Palette.ACCENT : Palette.TEXT_LABEL, 12)));
        Label name = Kept.label(p.name());
        name.setMinWidth(Region.USE_PREF_SIZE);
        name.setStyle(Palette.words(Palette.SIZE_BODY, offered ? Palette.TEXT_HEAD : Palette.TEXT_SPENT));
        Label figure = Kept.label(offered ? shown(ask, p.amount()) : "none");
        figure.setMinWidth(Region.USE_PREF_SIZE);
        figure.setStyle(BuildScreen.figureAt(Palette.SIZE_LABEL, offered ? Palette.TEXT_LABEL : Palette.TEXT_SPENT));
        chip.getChildren().addAll(name, figure);
        chip.setAlignment(Pos.CENTER_LEFT);
        String shape = "-fx-padding: 4 11 4 10; -fx-background-radius: 14; -fx-border-radius: 14;";
        if (offered) {
            press(chip, shape + " -fx-background-color: " + (on ? Palette.PINNED : Palette.PANEL) + ";", on ? Palette.ACCENT : Palette.EDGE,
                    on ? Palette.ACCENT : Palette.TEXT_LABEL, () -> press(p, epoch));
            tip(chip, "gap".equals(p.key()) ? "Asks for enough that what comes in, after the price and the fee, covers " + shown(ask, p.amount()) + "."
                    : "Asks for " + shown(ask, p.amount()) + ".");
        } else {
            chip.setStyle(shape + " -fx-background-color: transparent; -fx-border-color: " + Palette.EDGE + "; -fx-border-style: segments(4, 3);");
            tip(chip, FinancesScreen.upFirst(p.none()) + ".");
        }
        return chip;
    }

    /* ----- for how long ----- */

    private Node howLong(Look at) {
        Borrowing.Ask ask = at.ask();
        List<Borrowing.TermChoice> terms = Borrowing.terms(ui.game, ask, at.quote());
        VBox box = Kept.column(8, head("FOR HOW LONG", FinancesScreen.TERMS_INFO, termsSay(ask), null));
        box.getChildren().add(Kept.scope("tiles:" + ask.kind(), () -> {
            GridPane grid = equalColumns(terms.size(), 6);
            double most = Borrowing.margin(ask) ? MARGIN_SCALE : 0;
            for (Borrowing.TermChoice t : terms) if (Double.isFinite(t.fair())) most = Math.max(most, t.fair());
            for (int i = 0; i < terms.size(); i++) {
                Borrowing.TermChoice t = terms.get(i);
                double scale = most;
                grid.add(Kept.scope("term:" + t.term(), () -> termTile(t, ask, scale)), i, 0);
            }
            return grid;
        }));
        return box;
    }

    /** What the figures on the terms are: "each term's fair yield, with this ask on the books". */
    String termsSay(Borrowing.Ask ask) {
        String what = ask.abroad() ? "rate in " + FinancesScreen.moneyWords(ask.money()) : Borrowing.margin(ask) ? "fair margin" : Borrowing.real(ask) ? "fair real coupon" : "fair yield";
        return "each term's " + what + (ask.amount() > 0 ? ", with this ask on the books" : ", today");
    }

    /** What the box says of an entry it could not read; null for none. */
    String refusal() { return fin.askRefused; }

    /** A term's figure: a yield, a floater's margin over the dial, a linker's real coupon. */
    static String termFigure(Borrowing.TermChoice t, Borrowing.Ask ask) {
        return Borrowing.margin(ask) ? FinancesScreen.marginWords(t.fair()) : Borrowing.real(ask) ? "real " + pct2(t.fair()) : pct2(t.fair());
    }

    static String termName(Borrowing.Ask ask, int term) { return term + ("Note".equals(ask.kind()) ? " mo" : " y"); }

    private Node termTile(Borrowing.TermChoice t, Borrowing.Ask ask, double most) {
        boolean on = t.term() == ask.term();
        Label figure = Kept.label(termFigure(t, ask));
        figure.setMinWidth(0);
        figure.setStyle(BuildScreen.figureAt(Palette.SIZE_BODY, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
        Region bar = Kept.region();
        double height = most > 0 ? BAR_LEAST + (BAR - BAR_LEAST) * Math.max(0, Math.min(1, t.fair() / most)) : BAR_LEAST;
        bar.setMinHeight(height);
        bar.setPrefHeight(height);
        bar.setMaxHeight(height);
        bar.setMaxWidth(58);
        bar.setStyle("-fx-background-color: " + (on ? Palette.MONEY : Palette.CONTROL_EDGE) + "; -fx-background-radius: 3 3 0 0;");
        Label name = Kept.label(termName(ask, t.term()));
        name.setStyle(Palette.strong(Palette.SIZE_BODY, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
        VBox tile = Kept.column(4, figure, bar, name);
        tile.setAlignment(Pos.BOTTOM_CENTER);
        tile.setMinHeight(BAR + 46);
        tile.setMaxWidth(Double.MAX_VALUE);
        choice(tile, "-fx-padding: 6 4 6 4;", on, () -> { if (!on) pickTerm(t.term()); });
        tip(tile, termWords(t, ask));
        return tile;
    }

    /** A term in a sentence: what prices the paper there, the line it would reopen, the inflation a linker prices in, and what the central bank's holdings take off it. */
    String termWords(Borrowing.TermChoice t, Borrowing.Ask ask) {
        DebtManager ledger = ui.game.getDebtManager();
        String when = t.term() + ("Note".equals(ask.kind()) ? " months" : " years") + ": ";
        if (ask.abroad()) return when + pct2(t.fair()) + " a year in " + FinancesScreen.moneyWords(ask.money());
        String words = Borrowing.margin(ask) ? "fair " + FinancesScreen.marginWords(t.fair()) + " over the policy rate, " + pct2(ledger.getPolicyRate()) + " today"
                : Borrowing.real(ask) ? "fair real coupon " + FinancesScreen.pct3(t.fair()) + ", pricing in " + FinancesScreen.pc1(t.inflation()) + " a year of inflation"
                : "fair " + FinancesScreen.pct3(t.fair());
        double off = ledger.compression(t.months());
        return when + words + (ask.amount() > 0 ? ", for this amount" : ", today")
                + (t.reopens() != null ? ", reopening the " + FinancesScreen.pieceName(t.reopens()) : "")
                + (off > 1e-6 ? String.format(", %.2f points off for the central bank", off * 100) : "") + ".";
    }

    /* ----- what kind ----- */

    /** A kind's icon. */
    static String kindIcon(String kind) {
        return switch (kind) {
            case "Note"   -> Icons.BILL;
            case "Serial" -> Icons.AMORTIZING;
            case "Float"  -> Icons.FLOATING;
            case "Linked" -> Icons.LINKED;
            default       -> Icons.BOND;
        };
    }

    /** A kind's name, one of it. */
    static String kindName(String kind) {
        return switch (kind) {
            case "Note"   -> "Bill";
            case "Serial" -> "Amortizing";
            case "Float"  -> "Floating";
            case "Linked" -> "Linked";
            default       -> "Bond";
        };
    }

    /** What a kind is, after its terms: "1–12 months, at a discount". */
    static String kindLine(String kind, boolean abroad) {
        FinancesScreen.Instrument kit = FinancesScreen.instrument(kind);
        return kit.range() + ", " + switch (kind) {
            case "Note"   -> "at a discount";
            case "Serial" -> "repaid in slices";
            case "Float"  -> "on the dial";
            case "Linked" -> "follows prices";
            default       -> abroad ? "at the world's price" : "the face at the end";
        };
    }

    private Node whatKind(Look at) {
        Borrowing.Ask ask = at.ask();
        VBox box = Kept.column(8, head("WHAT KIND", null, "the icon is the kind; its line says what it means", null));
        GridPane grid = equalColumns(Borrowing.KINDS.size(), 6);
        List<Borrowing.Choice> kinds = Borrowing.kinds(ask);
        for (int i = 0; i < kinds.size(); i++) {
            Borrowing.Choice c = kinds.get(i);
            Node tile = Kept.scope("kind:" + c.key(), () -> kindTile(c, ask));
            GridPane.setFillHeight(tile, true);
            grid.add(tile, i, 0);
        }
        box.getChildren().add(grid);
        box.getChildren().add(Kept.scope("callable", () -> callableRow(at)));
        return box;
    }

    private Node kindTile(Borrowing.Choice c, Borrowing.Ask ask) {
        boolean on = c.key().equals(ask.kind()), offered = c.offered();
        Label name = Kept.label(kindName(c.key()));
        name.setStyle(Palette.strong(Palette.SIZE_BODY + 1, offered ? Palette.TEXT_HEAD : Palette.TEXT_SPENT));
        Label line = FinancesScreen.words(kindLine(c.key(), ask.abroad()), Palette.SIZE_LABEL, offered ? Palette.TEXT_LABEL : Palette.TEXT_SPENT);
        line.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        VBox tile = Kept.column(4, icon(kindIcon(c.key()), on ? Palette.MONEY : offered ? Palette.TEXT_LABEL : Palette.TEXT_SPENT, 22), name, line);
        tile.setAlignment(Pos.TOP_CENTER);
        tile.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        if (offered) choice(tile, "-fx-padding: 9 4 9 4;", on, () -> pickKind(c.key()));
        else spent(tile, "-fx-padding: 9 4 9 4;");
        tip(tile, offered ? (ask.abroad() ? FinancesScreen.abroadBlurb(FinancesScreen.instrument(c.key()), ask.money()) : FinancesScreen.instrument(c.key()).blurb())
                : c.why());
        return tile;
    }

    /** Callable: a switch, its icon and what it means - on, from when the call is and what it adds to the coupon. */
    private Node callableRow(Look at) {
        Borrowing.Ask ask = at.ask();
        Borrowing.Choice c = Borrowing.callable(ask);
        boolean on = ask.callable() && c.offered();
        StackPane knob = Kept.stack();
        knob.setMinSize(14, 14);
        prefSize(knob, 14, 14);
        knob.setMaxSize(14, 14);
        knob.setStyle("-fx-background-color: " + (on ? Palette.TEXT_HEAD : c.offered() ? Palette.TEXT_LABEL : Palette.TEXT_SPENT) + "; -fx-background-radius: 7;");
        StackPane track = Kept.stack(knob);
        track.setMinSize(32, 18);
        prefSize(track, 32, 18);
        track.setMaxSize(32, 18);
        track.setAlignment(on ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        track.setStyle("-fx-padding: 0 2 0 2; -fx-background-radius: 9; -fx-background-color: " + (on ? Palette.ACCENT_FILL : Palette.CONTROL) + ";");
        Label name = Kept.label("Callable");
        name.setMinWidth(Region.USE_PREF_SIZE);
        name.setStyle(Palette.strong(Palette.SIZE_BODY + 1, c.offered() ? Palette.TEXT_HEAD : Palette.TEXT_SPENT));
        Label words = FinancesScreen.words(callWords(at), Palette.SIZE_LABEL + 1, c.offered() ? Palette.TEXT_LABEL : Palette.TEXT_MUTED);
        HBox.setHgrow(words, Priority.ALWAYS);
        words.setMaxWidth(Double.MAX_VALUE);
        HBox row = Kept.row(8, track, icon(Icons.CALLABLE, c.offered() ? Palette.TEXT_LABEL : Palette.TEXT_SPENT, 14), name, words,
                infoButton(FinancesScreen.CALLABLE_SALE_INFO, true));
        row.setAlignment(Pos.CENTER_LEFT);
        if (c.offered()) {
            row.setStyle("-fx-cursor: hand;");
            Kept.give(row.onMouseClickedProperty(), e -> pickCallable(!on));
        } else {
            row.setStyle("");
        }
        return row;
    }

    /** What the call is, in a line: the quote's own once there is one, why it cannot be, or what it would be. */
    String callWords(Look at) {
        Borrowing.Ask ask = at.ask();
        Borrowing.Choice c = Borrowing.callable(ask);
        if (!c.offered()) return "a bond of ten years or more, sold at home";
        DebtQuote q = at.quote();
        if (ask.called() && q != null && q.callable()) {
            return String.format("at %.0f from ", CallTree.CALL_PRICE) + CityCalendar.formatShort(q.firstCallMonth()) + ": the call adds "
                    + FinancesScreen.bp(ui.game.callSpread(q)) + " to the coupon";
        }
        return String.format("the city may call it at %.0f from year %d on; the coupon pays for the right", CallTree.CALL_PRICE, CallTree.firstCallYears(ask.term()));
    }

    /* ----- where ----- */

    private Node where(Look at) {
        Borrowing.Ask ask = at.ask();
        VBox box = Kept.column(8, head("WHERE", FinancesScreen.whichMoneyInfo(), "at home the auction; abroad the world's price, in its money", null));
        Borrowing.Choice abroad = Borrowing.abroad(ui.game);
        GridPane two = equalColumns(2, 4);
        two.add(Kept.scope("home", () -> segment(Icons.HOMES, "At home · " + Money.sign(), !ask.abroad(), true, () -> pickWhere(false), "Sold at auction at home, owed in the city's own money.")), 0, 0);
        two.add(Kept.scope("abroad", () -> segment(Icons.TRADE, "Abroad", ask.abroad(), abroad.offered(), () -> pickWhere(true),
                abroad.offered() ? "Sold to the world at its price, owed in one of its moneys." : abroad.why() + ".")), 1, 0);
        two.setStyle("-fx-padding: 3; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        box.getChildren().add(two);
        if (!at.shut()) box.getChildren().add(Kept.scope("moneys", () -> moneys(at)));
        if (ask.abroad() && !at.shut()) {
            box.getChildren().add(Kept.scope("risk", () -> risk(ask)));
            box.getChildren().add(Kept.scope("hold", () -> hold(ask)));
        }
        return box;
    }

    private Node segment(String svg, String words, boolean on, boolean offered, Runnable go, String tip) {
        String ink = on ? Palette.TEXT_HEAD : offered ? Palette.TEXT_LABEL : Palette.TEXT_SPENT;
        Label l = Kept.label(words, icon(svg, on ? Palette.MONEY : ink, 14));
        l.setGraphicTextGap(8);
        l.setAlignment(Pos.CENTER);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setMinHeight(30);
        l.setStyle(Palette.strong(Palette.SIZE_BODY + 1, ink) + " -fx-cursor: hand; -fx-background-radius: 6; -fx-border-radius: 6;"
                + (on ? " -fx-background-color: " + Palette.PINNED + "; -fx-border-color: " + Palette.ACCENT + ";" : " -fx-background-color: transparent; -fx-border-color: transparent;"));
        Kept.give(l.onMouseClickedProperty(), e -> { if (!on) go.run(); });
        tip(l, tip);
        return l;
    }

    /** The eight moneys with their rates at the term asked, the one borrowed in lit; at home they are quiet, and a press borrows abroad in that one. */
    Node moneys(Look at) {
        Borrowing.Ask ask = at.ask();
        boolean open = Borrowing.abroad(ui.game).offered();
        FlowPane flow = Kept.flow(6, 6);
        for (Borrowing.MoneyChoice m : Borrowing.moneys(ui.game, ask)) flow.getChildren().add(Kept.scope("money:" + m.code(), () -> moneyChip(m, ask, open)));
        return flow;
    }

    private Node moneyChip(Borrowing.MoneyChoice m, Borrowing.Ask ask, boolean open) {
        boolean on = m.code().equals(ask.money()), offered = m.offered() && open;
        boolean quiet = !ask.abroad();
        Label name = Kept.label(FinancesScreen.markOf(m.code()).trim());
        name.setMinWidth(Region.USE_PREF_SIZE);
        name.setStyle(Palette.strong(Palette.SIZE_BODY, on ? Palette.TEXT_HEAD : offered && !quiet ? Palette.TEXT_BODY : offered ? Palette.TEXT_LABEL : Palette.TEXT_SPENT));
        Label rate = Kept.label(m.offered() ? pct2(m.rate()) : "no rate");
        rate.setMinWidth(Region.USE_PREF_SIZE);
        rate.setStyle(BuildScreen.figureAt(Palette.SIZE_LABEL, on ? Palette.TEXT_HEAD : offered && !quiet ? Palette.TEXT_LABEL : offered ? Palette.TEXT_MUTED : Palette.TEXT_SPENT));
        HBox chip = Kept.row(6, name, rate);
        chip.setAlignment(Pos.CENTER_LEFT);
        String shape = "-fx-padding: 4 10 4 10; -fx-background-radius: 14; -fx-border-radius: 14;";
        String money = ForeignAccounts.MONEY_NAME[Math.max(0, ForeignAccounts.moneyIndex(m.code()))];
        if (offered) {
            press(chip, shape + " -fx-background-color: " + (on ? Palette.PINNED : quiet ? "transparent" : Palette.PANEL) + ";", on ? Palette.ACCENT : Palette.EDGE,
                    on ? Palette.ACCENT : Palette.TEXT_LABEL, () -> { if (!on) pickMoney(m.code()); });
            // A kind abroad has none of is a bond's there, at its own term (Borrowing.fitted()).
            Borrowing.Ask there = Borrowing.fitted(ui.game, new Borrowing.Ask(ask.kind(), m.code(), ask.term(), 0, ask.cap(), false, ask.hold()));
            tip(chip, (quiet ? "Borrow abroad in " + money + ": " : FinancesScreen.upFirst(money) + ": ") + pct2(m.rate()) + " a year, a "
                    + kindName(there.kind()).toLowerCase(java.util.Locale.ROOT) + " " + termWords(there) + (ask.amount() > 0 ? " with this ask on the books" : "")
                    + " - its central bank's rate, the city's country premium and the term premium.");
        } else {
            chip.setStyle(shape + " -fx-background-color: transparent; -fx-border-color: " + Palette.EDGE + "; -fx-border-style: segments(4, 3);");
            tip(chip, m.offered() ? Borrowing.abroad(ui.game).why() + "." : m.why());
        }
        return chip;
    }

    /** What owing in that money risks, in the model's figures: today's rate, what a fall of the city's money does, and what is already owed in it. */
    private Node risk(Borrowing.Ask ask) {
        DebtManager ledger = ui.game.getDebtManager();
        String code = ask.money();
        int k = Math.max(0, ForeignAccounts.moneyIndex(code));
        String name = ForeignAccounts.MONEY_NAME[k];
        VBox box = Kept.column(4);
        box.getChildren().add(FinancesScreen.muted("Today " + fin.perMoney(code, mr().shownLocalPer(code, ledger.rateOf(code))) + ". Owed in " + ForeignAccounts.MONEY_PLURAL[k]
                + ", whatever the " + Money.ours() + " does: when " + name + " costs 10% more " + Money.ours() + ", every coupon and the face cost 10% more."));
        if (ledger.hasForeignDebtIn(code)) {
            box.getChildren().add(Kept.scope("owed", () -> FinancesScreen.muted("Already owed in " + FinancesScreen.moneyWords(code) + ": "
                    + FinancesScreen.inMoney(code, mr().shownIn(code, ledger.getForeignPrincipalIn(code))) + ", which is " + Money.money(ledger.getForeignPrincipalLocalIn(code)) + " as the books carry it.")));
        }
        if (ui.game.getWorldMoneys() == null) box.getChildren().add(Kept.scope("noWorld", () -> FinancesScreen.muted("The other seven moneys come with the world; this city has none.")));
        return box;
    }

    /** Spend what comes in, or keep it as reserves. */
    private Node hold(Borrowing.Ask ask) {
        String in = FinancesScreen.moneyWords(ask.money());
        HBox row = Kept.row(6);
        row.setAlignment(Pos.CENTER_LEFT);
        Label what = Kept.label("The " + in + ":");
        what.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL));
        what.setMinWidth(Region.USE_PREF_SIZE);
        row.getChildren().addAll(what,
                Kept.scope("spend", () -> stepChip("Convert and spend", () -> pickHold(false), false, !ask.hold())),
                Kept.scope("keep", () -> stepChip("Hold as reserves", () -> pickHold(true), false, ask.hold())),
                infoButton(FinancesScreen.dollarsInfo(ask.money()), true));
        return row;
    }

    /* ----- more ----- */

    /** The rarer settings, one press away: the row that opens them, and they under it. */
    private Node more(Look at, boolean narrow) {
        boolean open = fin.borrowMore;
        Borrowing.Ask ask = at.ask();
        Label name = Kept.label("More");
        name.setMinWidth(Region.USE_PREF_SIZE);
        name.setStyle(Palette.strong(Palette.SIZE_BODY + 1, Palette.TEXT_HEAD));
        Label says = FinancesScreen.words(ask.abroad() ? "finer steps · the ladder this would build"
                : "finer steps · highest yield (" + capWords(ask.cap()) + ") · the bids · the ladder", Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
        HBox.setHgrow(says, Priority.ALWAYS);
        says.setMaxWidth(Double.MAX_VALUE);
        HBox row = Kept.row(10, icon(Icons.SLIDERS, Palette.TEXT_LABEL, 14), name, says, icon(open ? Icons.UP : Icons.DOWN, Palette.TEXT_LABEL, 14));
        row.setAlignment(Pos.CENTER_LEFT);
        press(row, "-fx-padding: 9 12 9 12; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 8; -fx-border-radius: 8;", Palette.EDGE, Palette.TEXT_LABEL, () -> {
            fin.borrowMore = !open;
            redraw();
        });
        VBox box = Kept.column(GAP, row);
        box.setMaxWidth(Double.MAX_VALUE);
        if (open) box.getChildren().addAll(Kept.scope("inside", () -> inside(at, narrow)));
        return box;
    }

    static String capWords(Auction.Cap cap) {
        return switch (cap.mode()) {
            case TAIL  -> "fair + " + FinancesScreen.bp(cap.value());
            case YIELD -> FinancesScreen.pct3(cap.value());
            case FILL  -> "fill it";
        };
    }

    private List<Node> inside(Look at, boolean narrow) {
        Borrowing.Ask ask = at.ask();
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        List<Node> out = new ArrayList<>();
        out.add(Kept.scope("steps", () -> FinancesScreen.card(FinancesScreen.caption("FINER STEPS", FinancesScreen.PROCEEDS_INFO + " " + FinancesScreen.LOTS_INFO), steps(ask),
                FinancesScreen.muted("lots of " + shown(ask, Borrowing.lot(g, ask)) + " · nothing under "
                        + shown(ask, ask.abroad() ? g.minimumIssueSizeIn(ask.money()) : g.minimumIssueSize())))));
        if (!ask.abroad()) {
            double fair = at.sale() != null ? at.sale().ask().fair()
                    : ledger.fairYield(Borrowing.auctionKind(ask.kind()), ask.months(), ask.amount());
            out.add(Kept.scope("cap", () -> FinancesScreen.card(fin.capControls(fair).toArray(new Node[0]))));
            out.add(Kept.scope("line", () -> FinancesScreen.muted(fin.lineNote(ask))));
            out.add(Kept.scope("auction", () -> fin.auctionCard(at.sale(), callLine(at), narrow)));
            if (at.sale() != null && at.sale().shortSale()) {
                Node red = Kept.scope("short", () -> fin.shortCard(at.sale()));
                if (red != null) out.add(red);
            }
        }
        if (at.sells()) {
            out.add(Kept.scope("ladder", () -> {
                DebtManager.Ladder ladder = ledger.ladder(g.getMonth(), at.quote().schedule(ask.abroad() ? ledger.rateOf(ask.money()) : 1));
                return FinancesScreen.card(FinancesScreen.caption("THE LADDER THIS WOULD BUILD", FinancesScreen.LADDER_INFO, hint("the ghosts are this issue")),
                        fin.ladderChart(ladder, at.kit().colour(), "this issue", 200), fin.ladderKey(ladder, at.kit().colour(), "this issue"));
            }));
        }
        out.add(Kept.scope("pointer", fin::settingsPointer));
        return out;
    }

    /** ÷10 and ×10, and one unit of the amount's leading digit and a tenth of it each way. */
    private Node steps(Borrowing.Ask ask) {
        int drawn = ui.game.moneyEpoch();   // the steps are this draw's money (REV-CUR1 delta 4)
        double base = base().amount();
        double[] by = ham.citybuildersim.MagnitudeSteps.of(base, Borrowing.lot(ui.game, ask));
        FlowPane steps = Kept.flow(6, 6);
        if (base > 0) {
            steps.getChildren().add(Kept.scope("÷10", () -> stepChip("÷10", () -> scale(.1), false)));
            for (double s : by) steps.getChildren().add(Kept.scope("−" + s, () -> stepChip("−" + shown(ask, s), () -> step(-s, drawn), false)));
        }
        for (int i = by.length - 1; i >= 0; i--) {
            double s = by[i];
            steps.getChildren().add(Kept.scope("+" + s, () -> stepChip("+" + shown(ask, s), () -> step(s, drawn), false)));
        }
        if (base > 0) steps.getChildren().add(Kept.scope("×10", () -> stepChip("×10", () -> scale(10), false)));
        return steps;
    }

    /* =====================================================================
       THE QUOTE
       ===================================================================== */

    /** What the paper is called: "10-year bond", "6-month bill", "10-year callable bond". */
    static String paperName(Borrowing.Ask ask) {
        return ask.term() + switch (ask.kind()) {
            case "Note"   -> "-month bill";
            case "Serial" -> "-year amortizing bond";
            case "Float"  -> "-year floating-rate note";
            case "Linked" -> "-year inflation-linked bond";
            default       -> (ask.called() ? "-year callable bond" : "-year bond");
        };
    }

    /** ...and where: ", at home", ", in euros". */
    static String paperWords(Borrowing.Ask ask) {
        return paperName(ask) + (ask.abroad() ? ", in " + FinancesScreen.moneyWords(ask.money()) : ", at home");
    }

    /** "for 10 years", "for 6 months". */
    static String termWords(Borrowing.Ask ask) {
        return "for " + span(ask);
    }

    /** "10 years", "1 month": the term asked. */
    static String span(Borrowing.Ask ask) {
        return span(ask, ask.months());
    }

    /** ...and what the paper quoted runs: a line reopened has its own months left, "9 years 4 months". */
    static String span(Look at) {
        return span(at.ask(), at.months());
    }

    /** A bill's months are months, a bond's years and the months over them. */
    static String span(Borrowing.Ask ask, int months) {
        int years = "Note".equals(ask.kind()) ? 0 : months / 12, over = months - 12 * years;
        String m = over + (over == 1 ? " month" : " months");
        return years == 0 ? m : years + (years == 1 ? " year" : " years") + (over == 0 ? "" : " " + m);
    }

    /** The quote's colour: how the sale went - good at fair, amber with a tail, red short or at the highest yield; the world's price is good. */
    private static String tone(Look at) {
        return !at.sells() ? Palette.TEXT_SPENT : at.sale() == null ? Palette.GOOD : FinancesScreen.tailTone(at.sale());
    }

    /**
     * THE QUOTE: the rate, what the treasury receives, each month's cost and the interest in all; what it does to the city; who buys it; and
     * the button, which books exactly this. Docked, what is over the button scrolls where the window is short, and the button stays.
     */
    private VBox quoteCard(Look at, boolean dock) {
        VBox card = Kept.column(0);
        card.getChildren().add(Kept.scope("head", () -> {
            HBox row = Kept.row(8, dot(tone(at)), caps("THE QUOTE", Palette.TEXT_HEAD));
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            Label what = Kept.label(paperWords(at.ask()), icon(kindIcon(at.ask().kind()), Palette.MONEY, 14));
            what.setGraphicTextGap(7);
            what.setMinWidth(0);
            what.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL));
            row.getChildren().addAll(gap, what);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setMinHeight(38);
            row.setStyle("-fx-padding: 0 16 0 16; -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 1 0;");
            return row;
        }));
        VBox body = Kept.scope("body", () -> {
            VBox b = Kept.column(0);
            b.setFillWidth(true);
            b.setStyle("-fx-padding: 12 16 4 16;");
            String why = nothing(at);
            if (why != null) b.getChildren().add(Kept.scope("none", () -> FinancesScreen.words(why, Palette.SIZE_BODY + 1,
                    at.ask().amount() > 0 ? Palette.BAD_TEXT : Palette.TEXT_MUTED)));
            else quoted(b, at);
            return b;
        });
        if (dock) {
            ScrollPane scroll = Kept.of(QuoteScroll.class, QuoteScroll::new);
            if (scroll.getContent() != body) scroll.setContent(body);
            scroll.setFitToWidth(true);
            scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scroll.setMinHeight(0);
            scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");
            VBox.setVgrow(scroll, Priority.SOMETIMES);
            card.getChildren().add(scroll);
        } else {
            card.getChildren().add(body);
        }
        if (at.sells()) {
            card.getChildren().add(Kept.scope("foot", () -> {
                VBox f = Kept.column(6, borrowButton(at));
                f.getChildren().add(Kept.scope("says", () -> footWords(at)));
                f.setStyle("-fx-padding: 10 16 12 16;");
                f.setMinHeight(Region.USE_PREF_SIZE);
                return f;
            }));
        } else if (said != null) {
            card.getChildren().add(Kept.scope("said", () -> {
                VBox f = Kept.column(0, footWords(at));
                f.setStyle("-fx-padding: 0 16 12 16;");
                return f;
            }));
        }
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 10; -fx-border-radius: 10; -fx-border-color: " + Palette.EDGE + ";"
                + (dock ? " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 16, 0, 0, 3);" : ""));
        return card;
    }

    /** The docked quote's body: as tall as its content at the dock's width while the window has the room, and scrolling where it has not. */
    static final class QuoteScroll extends ScrollPane {
        @Override protected double computePrefHeight(double width) {
            return getContent() == null ? 0 : getContent().prefHeight(QUOTE_WIDTH - 2);
        }
    }

    /** Why there is no quote to press: nothing asked, the window abroad shut, no bid, a tiny sale; null where one sells. */
    String nothing(Look at) {
        if (at.sells()) return null;
        if (at.shut()) return "The window abroad is shut: " + Borrowing.abroad(ui.game).why() + ".";
        if (!(at.ask().amount() > 0)) return FinancesScreen.NO_ASK;
        Auction.Result sale = at.sale();
        if (sale != null && !sale.isEmpty()) {
            if (sale.sold() > 0) return at.quote().summary();
            return sale.cap().fill() ? "No bidder's rule takes any of this at any yield: nothing would be sold."
                    : String.format("No bidder bids anything at or under %s, the highest yield you will take: nothing would be sold. Raise it, or choose Fill it (under More on the whole page).",
                            FinancesScreen.pct3(sale.ceiling()));
        }
        return "Nothing would be sold.";
    }

    private void quoted(VBox b, Look at) {
        Borrowing.Ask ask = at.ask();
        DebtQuote q = at.quote();
        Label rate = Kept.label(FinancesScreen.pct3(q.marketRate()));
        rate.setMinWidth(Region.USE_PREF_SIZE);
        rate.setStyle(BuildScreen.figureAt(32, Palette.TEXT_HEAD));
        Label year = Kept.label("a year");
        year.setStyle(Palette.words(Palette.SIZE_SECTION, Palette.TEXT_LABEL));
        HBox top = Kept.row(6, rate, year);
        top.setAlignment(Pos.BASELINE_LEFT);
        b.getChildren().addAll(top, Kept.scope("how", () -> FinancesScreen.wordsStyled(howWords(at),
                BuildScreen.wordsAt(Palette.SIZE_BODY, Palette.TEXT_LABEL) + " -fx-padding: 0 0 8 0;")));
        String warn = warning(at);
        if (warn != null) b.getChildren().add(Kept.scope("short", () -> {
            Label l = Kept.label(warn);
            l.setWrapText(true);
            l.setMinWidth(0);
            l.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.BAD_TEXT) + " -fx-padding: 0 0 8 0;");
            return l;
        }));
        b.getChildren().add(Kept.scope("receive", () -> line("You receive", shown(ask, q.cashReceived()), Palette.GOOD, receiveWords(at))));
        b.getChildren().add(Kept.scope("month", () -> line("Each month", q.monthlyInterest() > 0 ? shown(ask, q.monthlyInterest()) : "none", Palette.TEXT_HEAD, monthWords(at))));
        b.getChildren().add(Kept.scope("all", () -> line("Interest in all", shown(ask, q.totalCost()), Palette.TEXT_HEAD, allWords(at))));

        Borrowing.Effect e = at.effect();
        b.getChildren().add(Kept.scope("city", () -> section("WHAT IT DOES TO THE CITY", null)));
        b.getChildren().add(Kept.scope("debt", () -> move("Debt", Money.money(e.debtBefore()), Money.money(e.debtAfter()), Palette.TEXT_HEAD, null)));
        b.getChildren().add(Kept.scope("ratio", () -> move("Debt to GDP", ratio(e, e.ratioBefore()), ratio(e, e.ratioAfter()), Palette.TEXT_HEAD,
                e.measured() ? "the debt against a year's output, " + Money.money(e.gdp()) : "no output to set it against yet")));
        b.getChildren().add(Kept.scope("rate", () -> move("The rate", pct2(e.rateBefore()), pct2(e.rateAfter()), Palette.TEXT_HEAD, rateWords(e))));
        b.getChildren().add(Kept.scope("rating", () -> move("Rating", e.ratingBefore(), e.ratingAfter(), UserInterface.ratingColour(e.ratingAfter()), null)));
        b.getChildren().add(Kept.scope("buyers", () -> buyers(at)));
    }

    static String ratio(Borrowing.Effect e, double ratio) { return e.measured() ? FinancesScreen.pc1(ratio) : "—"; }

    /** What the borrowing does to the standing rate, in basis points. */
    private static String rateWords(Borrowing.Effect e) {
        double moved = (e.rateAfter() - e.rateBefore()) * 10_000;
        return "the city's own rate with this priced in: " + (Math.abs(moved) < 1 ? "under 1 bp " + (moved < 0 ? "less" : "more")
                : String.format("%.0f bp %s", Math.abs(moved), moved < 0 ? "less" : "more"));
    }

    /** How the sale went, and what the paper is: "Stops at fair, covered 1.58×. 1% coupon, a new line · yields 1.033%. Sold at 99.683 for each 100." */
    private String howWords(Look at) {
        Auction.Result r = at.sale();
        if (r == null) {
            return "The world's rate in " + FinancesScreen.moneyWords(at.ask().money()) + " " + termWords(at.ask()) + ", at " + fin.perMoney(at.ask().money(), mr().shownLocalPer(at.ask().money(), ui.game.getDebtManager().rateOf(at.ask().money())))
                    + ". Sold at its price, not at auction.";
        }
        String stops = r.tail() > 1e-9 ? "Stops " + FinancesScreen.bp(r.tail()) + " over fair" : "Stops at fair";
        return stops + ", covered " + Formats.times(r.cover()) + ". " + FinancesScreen.upFirst(fin.settlesAt(r)) + "."
                + (r.ask().kind() == Auction.Kind.BILL ? "" : String.format(" Sold at %.3f for each 100.", r.pricePer100()));
    }

    /** A sale the bids do not cover, or one that raises nothing after its fee; null where neither. */
    private String warning(Look at) {
        Auction.Result r = at.sale();
        Borrowing.Ask ask = at.ask();
        if (!at.raises()) return "Nothing is raised after the fixed cost" + (r == null ? "." : " of " + Money.money(r.ask().fee()) + ".");
        if (r == null || !r.shortSale()) return null;
        return ("Note".equals(ask.kind())
                ? String.format("Raises %s of the %s asked: the bids do not reach the face that needs, at %s.", shown(ask, at.quote().cashReceived()), shown(ask, ask.amount()), FinancesScreen.pct3(r.ceiling()))
                : String.format("Sells %s of the %s asked: the bids do not reach more at %s.", shown(ask, r.sold()), shown(ask, r.ask().face()), FinancesScreen.pct3(r.ceiling())))
                + " " + (r.cap().fill() ? "Make it smaller, or sell it in more than one piece." : "Raise the highest yield (under More on the whole page), or make it smaller.");
    }

    /** What the cash is for, and when it is owed back. */
    private String receiveWords(Look at) {
        Borrowing.Ask ask = at.ask();
        DebtQuote q = at.quote();
        int due = ui.game.getMonth() + at.months();
        boolean rounded = !"Note".equals(ask.kind()) && (at.sale() == null || !at.sale().shortSale()) && Math.abs(q.faceValue() - ask.amount()) > ask.amount() * .0005;
        boolean off = "Note".equals(ask.kind()) && (at.sale() == null || !at.sale().shortSale()) && Math.abs(q.cashReceived() - ask.amount()) > ask.amount() * .005;
        String when = CityCalendar.formatShort(due);
        String owed = switch (ask.kind()) {
            case "Serial" -> "owed back in yearly slices, the last in " + when;
            case "Linked" -> "owed back, or the indexed principal if that is more, in " + when;
            default -> "owed back in " + when;
        };
        return "for " + shown(ask, q.faceValue()) + " of face" + (rounded ? ": the ask, rounded to lots" : off
                ? ": " + shown(ask, Math.abs(q.cashReceived() - ask.amount())) + (q.cashReceived() > ask.amount() ? " more" : " less") + " than asked, for whole lots" : "")
                + "; " + owed
                + (ask.abroad() ? ". " + Money.money(q.cashReceived() * ui.game.localPer(ask.money())) + (ask.hold() ? " of reserves" : " converted") : "");
    }

    private String monthWords(Look at) {
        DebtQuote q = at.quote();
        if (!(q.monthlyInterest() > 0)) return "it pays no coupon: the cost is the discount";
        return switch (at.ask().kind()) {
            case "Serial" -> "the coupon at first, falling as the slices are repaid";
            case "Float"  -> "at today's policy rate; it moves with the dial";
            case "Linked" -> "at today's index; it follows prices";
            default       -> "the coupon, " + FinancesScreen.couponWords(q.coupon()) + " a year on the face";
        };
    }

    private static String allWords(Look at) {
        Borrowing.Ask ask = at.ask();
        String over = "over the " + span(at);
        return switch (ask.kind()) {
            case "Note"   -> over + ": the discount and the fixed cost";
            case "Float"  -> over + ", at today's dial: every coupon and the fixed cost";
            case "Linked" -> over + ", before any indexation";
            default       -> over + ": every coupon, and the price against 100";
        };
    }

    /** WHO BUYS IT: the sale's buyers on a bar with their shares; abroad, the world at its price. */
    private Node buyers(Look at) {
        VBox box = Kept.column(6, section("WHO BUYS IT", at.sale() == null ? "the world, at its price" : "the auction, run on the bidders as they stand"));
        if (at.sale() == null) return box;
        Auction.Fill f = at.sale().fills();
        double[] faces = { f.households(), f.firms(), f.world(), f.bank() };
        double sold = at.sale().sold();
        List<Segment> segments = new ArrayList<>();
        for (int i = 0; i < faces.length; i++) segments.add(FinancesScreen.seg(faces[i], FinancesScreen.AuctionChart.WHO_COLOURS[i], FinancesScreen.AuctionChart.WHO[i] + " " + Money.money(faces[i])));
        box.getChildren().add(segmentBar(segments, sold, List.of(), 0, 9));
        FlowPane key = Kept.flow(12, 4);
        for (int i = 0; i < faces.length; i++) key.getChildren().add(keySwatch(FinancesScreen.AuctionChart.WHO_COLOURS[i],
                FinancesScreen.AuctionChart.WHO[i] + " " + FinancesScreen.pc(sold > 0 ? faces[i] / sold : 0)));
        box.getChildren().add(key);
        return box;
    }

    /** The call's line for the auction's card; null for paper that cannot be called. */
    private String callLine(Look at) {
        DebtQuote q = at.quote();
        return q == null || !q.callable() ? null : "from " + CityCalendar.formatShort(q.firstCallMonth()) + " · the call adds "
                + FinancesScreen.bp(ui.game.callSpread(q)) + " to the coupon";
    }

    /** The button: "Borrow D$598.1B for 10 years", which books the quote on show. */
    Button borrowButton(Look at) {
        boolean raises = at.raises();
        boolean partial = at.sale() != null && at.sale().shortSale();
        Button go = Kept.of(Button.class, Button::new);
        go.setText(!raises ? "Nothing is raised" : (partial ? "Sell what the bids cover: " : "Borrow ") + shown(at.ask(), at.quote().cashReceived()) + (partial ? "" : " for " + span(at)));
        if (raises) Kept.give(go.graphicProperty(), Kept.scope("note", () -> icon(Icons.BANKNOTE, Palette.TEXT_HEAD, 16)));
        go.setGraphicTextGap(10);
        Kept.give(go.disableProperty(), !raises || idle());
        go.setWrapText(true);
        go.setMinHeight(44);
        go.setMaxWidth(Double.MAX_VALUE);
        go.setFocusTraversable(false);
        // No month lands while it is held down: what is booked is what was on it.
        if (Kept.isNew(go)) go.getProperties().put(UserInterface.HOLDS_CLOCK, true);
        go.setStyle(Palette.strong(Palette.SIZE_SECTION, Palette.TEXT_HEAD) + " -fx-background-color: " + Palette.ACCENT_FILL + "; -fx-background-radius: 8; -fx-cursor: hand;");
        int epoch = ui.game.moneyEpoch();   // the quote's money: past a reform it is refused (REV-CUR1 delta 3, A), and so is a press taken before one (delta 5)
        Kept.armed(go);
        Kept.give(go.onActionProperty(), e -> { int in = Kept.pressedIn(e, epoch); if (!ui.game.inMoneyOf(in, () -> book(at, in))) ui.redraw(); });
        return go;
    }

    /** Under the button at rest: what it commits, and how far the quote may move under the press. */
    static final String REST = String.format("What is quoted is what is booked. If it moves as you press, today's is, at no more than %.2f points a year worse.", 100 * Borrowing.PRESS_TOLERANCE);

    /** Under the button: what the last press said, or what the button does. */
    private Label footWords(Look at) {
        Label l = Kept.label(said != null ? said : REST);
        l.setWrapText(true);
        l.setMinWidth(0);
        l.setAlignment(Pos.CENTER);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setStyle(Palette.words(Palette.SIZE_LABEL, said == null ? Palette.TEXT_MUTED : refused ? Palette.WARN : Palette.GOOD));
        return l;
    }

    /* ----- the quote in four lines, for the ticket ----- */

    /** The ticket's quote: the rate and what is received, the month and the interest in all, debt to GDP and the rating, and the button. */
    VBox quoteShort(Look at) {
        VBox box = Kept.column(6);
        box.getChildren().add(Kept.scope("head", () -> {
            HBox row = Kept.row(8, dot(tone(at)), caps("THE QUOTE", Palette.TEXT_HEAD));
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        }));
        String why = nothing(at);
        if (why != null) {
            box.getChildren().add(Kept.scope("none", () -> FinancesScreen.words(at.ask().amount() > 0 || at.shut() ? why
                    : "Pick an amount and the quote appears here. Nothing is committed until you press the button.", Palette.SIZE_BODY + 1,
                    at.ask().amount() > 0 ? Palette.BAD_TEXT : Palette.TEXT_MUTED)));
            if (said != null) box.getChildren().add(Kept.scope("said", () -> footWords(at)));
            return box;
        }
        Borrowing.Ask ask = at.ask();
        DebtQuote q = at.quote();
        Borrowing.Effect e = at.effect();
        Label rate = Kept.label(FinancesScreen.pct3(q.marketRate()));
        rate.setMinWidth(Region.USE_PREF_SIZE);
        rate.setStyle(BuildScreen.figureAt(26, Palette.TEXT_HEAD));
        HBox top = Kept.row(6, rate, quiet("a year · you receive"), strongFigure(shown(ask, q.cashReceived()), Palette.TEXT_HEAD));
        top.setAlignment(Pos.BASELINE_LEFT);
        box.getChildren().add(top);
        VBox lines = Kept.column(2,
                pairs(q.monthlyInterest() > 0 ? new String[] { "each month", shown(ask, q.monthlyInterest()), shortMonth(ask) } : new String[] { "no coupon: the cost is the discount" }),
                pairs("interest in all", shown(ask, q.totalCost()), "over " + span(at)),
                pairs("debt to GDP", ratio(e, e.ratioBefore()) + " → " + ratio(e, e.ratioAfter())),
                Kept.scope("rating", () -> {
                    HBox row = Kept.row(5, quiet("rating"), strongFigure(e.ratingBefore() + " → " + e.ratingAfter(), UserInterface.ratingColour(e.ratingAfter())));
                    row.setAlignment(Pos.BASELINE_LEFT);
                    return row;
                }));
        box.getChildren().add(lines);
        String warn = warning(at);
        if (warn != null) box.getChildren().add(Kept.scope("short", () -> FinancesScreen.words(warn, Palette.SIZE_LABEL, Palette.BAD_TEXT)));
        Region push = Kept.region();
        VBox.setVgrow(push, Priority.ALWAYS);
        box.getChildren().add(push);
        box.getChildren().add(Kept.scope("go", () -> borrowButton(at)));
        if (said != null) box.getChildren().add(Kept.scope("said", () -> footWords(at)));
        return box;
    }

    private static String shortMonth(Borrowing.Ask ask) {
        return switch (ask.kind()) {
            case "Serial" -> "at first, then falling";
            case "Float"  -> "at today's dial";
            case "Linked" -> "at today's index";
            default       -> "";
        };
    }

    /** Words and figures in a line: the second part is a figure. */
    private HBox pairs(String... parts) {
        HBox row = Kept.row(5);
        for (int i = 0; i < parts.length; i++) if (!parts[i].isEmpty()) row.getChildren().add(i == 1 ? strongFigure(parts[i], Palette.TEXT_HEAD) : quiet(parts[i]));
        row.setAlignment(Pos.BASELINE_LEFT);
        return row;
    }

    private static Label quiet(String words) {
        Label l = Kept.label(words);
        l.setMinWidth(0);
        l.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL));
        return l;
    }

    private static Label strongFigure(String text, String tone) {
        Label l = Kept.label(text);
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle(BuildScreen.figureAt(Palette.SIZE_BODY, tone));
        return l;
    }

    /* ----- the pieces ----- */

    /** A part's title, its (i), and at the right what it says or an act. */
    private static Node head(String title, String info, String says, Node act) {
        HBox row = Kept.row(6, caps(title, Palette.TEXT_LABEL));
        if (info != null) row.getChildren().add(infoButton(info, true));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        row.getChildren().add(gap);
        if (says != null) {
            Label l = Kept.label(says);
            l.setMinWidth(0);
            l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            row.getChildren().add(l);
        }
        if (act != null) row.getChildren().add(act);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinHeight(18);
        return row;
    }

    static Label caps(String words, String tone) {
        Label l = Kept.label(words);
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, tone));
        return l;
    }

    private static Region dot(String tone) {
        Region d = Kept.region();
        d.setMinSize(8, 8);
        prefSize(d, 8, 8);
        d.setMaxSize(8, 8);
        d.setStyle("-fx-background-color: " + tone + "; -fx-background-radius: 4;");
        return d;
    }

    /** A title inside the quote, over a hairline, with what it says after it. */
    private static Node section(String title, String says) {
        HBox row = Kept.row(6, caps(title, Palette.TEXT_LABEL));
        if (says != null) {
            Label l = Kept.label("· " + says);
            l.setMinWidth(0);
            l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            row.getChildren().add(l);
        }
        row.setAlignment(Pos.BASELINE_LEFT);
        row.setStyle("-fx-padding: 10 0 2 0;");
        return row;
    }

    /** A line of the quote: its name, its figure at the right, and what it means under them. */
    private static Node line(String name, String figure, String tone, String under) {
        Label v = Kept.label(figure);
        v.setMinWidth(Region.USE_PREF_SIZE);
        v.setStyle(BuildScreen.figureAt(13, tone));
        return row(name, v, under);
    }

    /** ...that is a before and an after. */
    private static Node move(String name, String was, String now, String tone, String under) {
        Label before = Kept.label(was + " →");
        before.setMinWidth(Region.USE_PREF_SIZE);
        before.setStyle(BuildScreen.figureAt(12, Palette.TEXT_LABEL));
        Label after = Kept.label(now);
        after.setMinWidth(Region.USE_PREF_SIZE);
        after.setStyle(BuildScreen.figureAt(13, tone));
        HBox both = Kept.row(6, before, after);
        both.setAlignment(Pos.BASELINE_RIGHT);
        return row(name, both, under);
    }

    private static Node row(String name, Node figure, String under) {
        Label n = Kept.label(name);
        n.setMinWidth(0);
        n.setStyle(Palette.words(Palette.SIZE_BODY + 1, Palette.TEXT_LABEL));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox top = Kept.row(8, n, gap, figure);
        top.setAlignment(Pos.BASELINE_LEFT);
        VBox box = Kept.column(1, top);
        if (under != null) box.getChildren().add(Kept.scope("under", () -> FinancesScreen.words(under, Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        box.setStyle("-fx-padding: 5 0 5 0; -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 1 0 0 0;");
        return box;
    }

    /** A choice's ground: lit where it is the one chosen. */
    static void choice(Region r, String padding, boolean on, Runnable go) {
        press(r, padding + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-background-color: " + (on ? Palette.PINNED : Palette.PANEL) + ";",
                on ? Palette.ACCENT : Palette.EDGE, on ? Palette.ACCENT : Palette.TEXT_LABEL, go);
    }

    /** ...and one that is not on offer. */
    static void spent(Region r, String padding) {
        r.setStyle(padding + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-background-color: transparent; -fx-border-color: " + Palette.EDGE + "; -fx-border-style: segments(4, 3);");
    }

    /** A press: its look at rest and under the pointer, and what it does. */
    static void press(Region r, String rest, String edge, String over, Runnable go) {
        String plain = rest + " -fx-cursor: hand; -fx-border-color: " + edge + ";", hover = rest + " -fx-cursor: hand; -fx-border-color: " + over + ";";
        r.setStyle(r.isHover() ? hover : plain);
        Kept.give(r.onMouseEnteredProperty(), e -> r.setStyle(hover));
        Kept.give(r.onMouseExitedProperty(), e -> r.setStyle(plain));
        Kept.armed(r);
        Kept.give(r.onMouseClickedProperty(), e -> Kept.letGo(r, go));   // a sum it sets is stamped with its press (Kept, THE PRESS)
    }

    static void tip(Node n, String words) {
        Tooltip t = Kept.tip(n, words, 300);
        t.setWrapText(true);
        t.setMaxWidth(POPOVER_WIDTH);
    }
}
