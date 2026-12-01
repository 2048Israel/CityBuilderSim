package ham.citybuildersim.ui;

import ham.citybuildersim.Auction;
import ham.citybuildersim.Borrowing;
import ham.citybuildersim.DebtQuote;
import ham.citybuildersim.Game;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Labeled;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;

/**
 * The borrow screen in the game's own window, for BorrowScreenCheck (UX15): its page in the panel and wide, the ticket over the map,
 * read as the player reads them - the words on show - and pressed as the player presses them.
 *
 * <p>WHY. BorrowCheck proves the model behind the screen; nothing proved that what the screen writes is that model's, or that a press on
 * its tiles asks for what the tile says. This is FrameBench's window with the two surfaces' readings: their words in order, the press
 * that finds a word and clicks what it stands on, and the words a quote must be written with, made from a quote the harness strikes
 * itself.
 */
public final class BorrowBench {

    /** Where a quote is read and a choice pressed: the page in the panel (its quote docked over the map), the page wide, the ticket. */
    public enum On { PANEL, WIDE, TICKET }

    /** The window the surfaces stand in. */
    public final FrameBench frame;
    private final UserInterface ui;

    public BorrowBench(Game g) throws Exception {
        frame = new FrameBench(g);
        ui = frame.ui;
    }

    private static <T> T fx(Callable<T> c) throws Exception { return FollowBench.fx(c); }

    /** Two pulses and their layout: enough for a draw, the window's own arrival left out (FrameBench.act()). */
    private void settle() throws Exception {
        for (int i = 0; i < 2; i++) {
            Thread.sleep(20);
            fx(() -> {
                Scene sc = ui.frame.ground.getScene();
                sc.getRoot().applyCss();
                sc.getRoot().layout();
                return null;
            });
        }
    }

    private void act(Runnable r) throws Exception {
        fx(() -> { r.run(); return null; });
        settle();
    }

    /* ----- the ways in ----- */

    /** A surface opened: Finances > Borrow as the rail's pages open, in the panel or wide; the ticket by the method the console calls. */
    public void open(On on) throws Exception {
        fx(() -> {
            if (on == On.TICKET) {
                ui.openBorrowTicket();
            } else {
                ui.financesScreen.open("Borrow", ui.financesScreen.borrowAbroad ? "Abroad" : "At home", null);
                ui.frame.widen(on == On.WIDE);
            }
            return null;
        });
        Thread.sleep(FrameBench.ARRIVE_MS);
        settle();
    }

    /** Finances' hub. */
    public void hub() throws Exception {
        fx(() -> { ui.financesScreen.open(null, null, null); return null; });
        Thread.sleep(FrameBench.ARRIVE_MS);
        settle();
    }

    /* ----- what is on show ----- */

    private Node root(On on) { return on == On.TICKET ? ui.frame.ticket.box : ui.frame.sheet; }

    private Node quoteRoot(On on) { return on == On.PANEL ? ui.frame.borrowDock : root(on); }

    private static List<String> words(Node n) {
        List<String> out = new ArrayList<>();
        FrameBench.walk(n, k -> { if (k instanceof Labeled l && l.getText() != null && !l.getText().isEmpty() && PagePictures.shown(k)) out.add(l.getText()); });
        return out;
    }

    /** The words on a surface, in order: the page's controls, or the ticket whole. */
    public List<String> says(On on) throws Exception { return fx(() -> words(root(on))); }

    /** The words of its quote, in order: the dock's, the wide page's, the ticket's. */
    public List<String> quoteSays(On on) throws Exception { return fx(() -> words(quoteRoot(on))); }

    /** What the amount's box holds on a surface; null with no box. */
    public String amount(On on) throws Exception { return fx(() -> field(on) == null ? null : field(on).getText()); }

    private TextField field(On on) {
        TextField[] at = {null};
        FrameBench.walk(root(on), k -> { if (at[0] == null && k instanceof TextField t && PagePictures.shown(k)) at[0] = t; });
        return at[0];
    }

    /** The ask as the screen holds it. */
    public Borrowing.Ask ask() throws Exception { return fx(() -> ui.financesScreen.borrowScreen.ask()); }

    /** The quote on show, as the last draw struck it; null for none. */
    public DebtQuote shown() throws Exception {
        return fx(() -> ui.financesScreen.borrowScreen.shown == null ? null : ui.financesScreen.borrowScreen.shown.quote());
    }

    /** Whether More stands open on the page. */
    public boolean more() throws Exception { return fx(() -> ui.financesScreen.borrowMore); }

    /** The ticket's box in the scene, {x, y, width, height}; null while it is not shown. */
    public double[] ticketBox() throws Exception { return fx(() -> FrameBench.box(ui.frame.ticket.box)); }

    /** ...the docked quote's. */
    public double[] dockBox() throws Exception { return fx(() -> FrameBench.box(ui.frame.borrowDock)); }

    /** ...the needs bar's. */
    public double[] needsBox() throws Exception { return fx(() -> FrameBench.box(ui.frame.needs.box)); }

    /** ...a surface's button's. */
    public double[] buttonBox(On on) throws Exception {
        return fx(() -> { Button b = button(on); return b == null ? null : FrameBench.box(b); });
    }

    /** The words a surface and its quote cannot show whole: cut short with an ellipsis. */
    public List<String> cut(On on) throws Exception {
        return fx(() -> {
            List<String> out = new ArrayList<>();
            for (Node at : on == On.PANEL ? List.of(root(on), quoteRoot(on)) : List.of(root(on))) {
                FrameBench.walk(at, k -> {
                    if (!(k instanceof Labeled l) || l.getText() == null || l.getText().isEmpty() || !PagePictures.shown(k)) return;
                    for (Node c : l.getChildrenUnmodifiable()) {
                        if (c instanceof javafx.scene.text.Text t && !t.getText().equals(l.getText()) && t.getText().endsWith("...")) out.add(l.getText());
                    }
                });
            }
            return out;
        });
    }

    /** Whether the ticket is out over the map. */
    public boolean ticketOut() throws Exception { return fx(() -> ui.frame.ticket.showing()); }

    /** How far the toasts stand lifted over the stage's foot. */
    public double toastsLifted() throws Exception { return fx(() -> ui.toastsLifted()); }

    /* ----- the hand ----- */

    /** What carries these words pressed as the mouse presses it: the node on the surface that says them and has a hand, or stands on one - the last, as the amount names its money too. */
    public void press(On on, String says) throws Exception {
        act(() -> {
            List<Node> all = hands(root(on), says);
            if (all.isEmpty()) throw new IllegalArgumentException("nothing to press says " + says + " among " + words(root(on)));
            FrameBench.click(all.get(all.size() - 1));
        });
    }

    /** Whether those words stand on something that can be pressed: a choice not on offer has no hand. */
    public boolean pressable(On on, String says) throws Exception { return fx(() -> !hands(root(on), says).isEmpty()); }

    private static List<Node> hands(Node root, String says) {
        List<Node> out = new ArrayList<>();
        FrameBench.walk(root, k -> {
            if (!(k instanceof Labeled l) || !says.equals(l.getText()) || !PagePictures.shown(k)) return;
            Node n = k;
            while (n != null && n != root && n.getOnMouseClicked() == null) n = n.getParent();
            if (n != null && n != root && !out.contains(n)) out.add(n);
        });
        return out;
    }

    /** Borrow pressed on a surface: its button, as a click fires it. False when no button is there or it is off. */
    public boolean borrow(On on) throws Exception {
        boolean[] did = {false};
        act(() -> {
            Button b = button(on);
            did[0] = b != null && !b.isDisabled();
            if (did[0]) b.fire();
        });
        return did[0];
    }

    private Button button(On on) {
        Button[] at = {null};
        FrameBench.walk(quoteRoot(on), k -> {
            if (k instanceof Button b && PagePictures.shown(k) && b.getText() != null
                    && (b.getText().startsWith("Borrow ") || b.getText().startsWith("Sell what") || b.getText().equals("Nothing is raised"))) at[0] = b;
        });
        return at[0];
    }

    /** Borrow pressed as it was drawn, after `between` has run and before any draw: the button's hand on a city that moved under it. */
    public void borrowAfter(On on, Runnable between) throws Exception {
        act(() -> {
            Button b = button(on);
            javafx.event.EventHandler<ActionEvent> was = b.getOnAction();
            between.run();
            was.handle(new ActionEvent(b, b));
        });
    }

    /** An amount typed in a surface's box and Enter pressed. */
    public void type(On on, String words) throws Exception {
        act(() -> {
            TextField f = field(on);
            f.requestFocus();
            f.setText(words);
            f.getOnAction().handle(new ActionEvent(f, f));
        });
    }

    /** The ask set to the last bit by the screen's own picks, and the surface on show drawn. */
    public void set(Borrowing.Ask ask) throws Exception {
        act(() -> {
            BorrowScreen s = ui.financesScreen.borrowScreen;
            ui.financesScreen.borrowCap = ask.cap();
            s.setAmount(0);
            s.pickMoney(ask.money());
            s.pickKind(ask.kind());
            s.pickTerm(ask.term());
            s.pickCallable(ask.callable());
            s.pickHold(ask.hold());
            s.setAmount(ask.amount());
        });
    }

    /** The amount set to the last bit, the choices as they stand: no box can write it. */
    public void amount(double thousands) throws Exception { act(() -> ui.financesScreen.borrowScreen.setAmount(thousands)); }

    /** The highest yield the player takes, set as the cap's chips set it. */
    public void cap(Auction.Cap cap) throws Exception { act(() -> { ui.financesScreen.borrowCap = cap; ui.redraw(); }); }

    /** The city changed by the model's own hand, and the window drawn: a month, a window shut. */
    public void change(Runnable r) throws Exception { act(() -> { r.run(); ui.redraw(); }); }

    /** What one more draw in the same month sets again on the docked quote, or on the ticket (KeptBench.redrawSets()): a line each, none where it sets nothing. */
    public List<String> setsAgain(On on) throws Exception {
        return fx(() -> KeptBench.redrawSets(on == On.TICKET ? ui.frame.ticket.box : ui.frame.borrowDock, ui::redraw, Set.of()).first());
    }

    /** The close mark at the ticket's head pressed. */
    public void closeTicket() throws Exception {
        act(() -> {
            Node[] at = {null};
            FrameBench.walk(ui.frame.ticket.box, k -> {
                if (at[0] == null && k instanceof Labeled l && (l.getText() == null || l.getText().isEmpty()) && k.getOnMouseClicked() != null && PagePictures.shown(k)) at[0] = k;
            });
            FrameBench.click(at[0]);
        });
    }

    /** The window on another city, as a load lands: what the screens keep of the last one put back. */
    public void anotherCity() throws Exception {
        fx(() -> {
            PagePictures.call(ui, "leaveTheLastCity");
            PagePictures.call(ui, "anotherCity");
            return null;
        });
        settle();
    }

    /** A replay's other month of the city on show (UserInterface.replayAnotherMonth()): the frame's nodes let go, and the window drawn. */
    public void replayMonth() throws Exception {
        act(() -> {
            ui.frame.forget(true);
            ui.redraw();
        });
    }

    /* ----- what a choice is called, and what a quote must be written with ----- */

    public static String kindTile(String kind) { return BorrowScreen.kindName(kind); }
    public static String termTile(Borrowing.Ask ask, int term) { return BorrowScreen.termName(ask, term); }
    public static String termFigure(Borrowing.TermChoice t, Borrowing.Ask ask) { return BorrowScreen.termFigure(t, ask); }
    public static String moneyChip(String code) { return FinancesScreen.markOf(code).trim(); }
    public static String homeSegment() { return "At home · " + Money.sign(); }
    public static String homeTile() { return Money.sign(); }
    public static String percent(double rate) { return Money.pct2(rate); }
    public static String in(Borrowing.Ask ask, double thousands) { return BorrowScreen.in(ask, thousands); }
    public static String amountText(double amount) { return BorrowScreen.amountText(amount); }
    public static String noAsk() { return FinancesScreen.NO_ASK; }
    public static String refusal(String typed) { return FinancesScreen.askRefusal(typed); }

    /** The quote's lines on the page, each its name and what stands beside it, from a quote and what it does to the city as the harness struck them. */
    public static List<List<String>> pageLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e) {
        return List.of(
                List.of(FinancesScreen.pct3(q.marketRate()), "a year"),
                List.of("You receive", BorrowScreen.in(a, q.cashReceived())),
                List.of("Each month", q.monthlyInterest() > 0 ? BorrowScreen.in(a, q.monthlyInterest()) : "none"),
                List.of("Interest in all", BorrowScreen.in(a, q.totalCost())),
                List.of("Debt", Money.money(e.debtBefore()) + " →", Money.money(e.debtAfter())),
                List.of("Debt to GDP", BorrowScreen.ratio(e, e.ratioBefore()) + " →", BorrowScreen.ratio(e, e.ratioAfter())),
                List.of("The rate", Money.pct2(e.rateBefore()) + " →", Money.pct2(e.rateAfter())),
                List.of("Rating", e.ratingBefore() + " →", e.ratingAfter()),
                List.of("Borrow " + BorrowScreen.in(a, q.cashReceived()) + " " + BorrowScreen.termWords(a)));
    }

    /** ...and on the ticket. */
    public static List<List<String>> ticketLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e) {
        return List.of(
                List.of(FinancesScreen.pct3(q.marketRate()), "a year · you receive", BorrowScreen.in(a, q.cashReceived())),
                q.monthlyInterest() > 0 ? List.of("each month", BorrowScreen.in(a, q.monthlyInterest())) : List.of("no coupon: the cost is the discount"),
                List.of("interest in all", BorrowScreen.in(a, q.totalCost())),
                List.of("debt to GDP", BorrowScreen.ratio(e, e.ratioBefore()) + " → " + BorrowScreen.ratio(e, e.ratioAfter())),
                List.of("rating", e.ratingBefore() + " → " + e.ratingAfter()),
                List.of("Borrow " + BorrowScreen.in(a, q.cashReceived()) + " " + BorrowScreen.termWords(a)));
    }

    /** The stage put away. */
    public void shut() throws Exception { frame.shut(); }
}
