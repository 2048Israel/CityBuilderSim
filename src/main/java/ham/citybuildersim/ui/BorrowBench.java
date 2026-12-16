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

    /** A change to the model with no draw after it, as a skip leaves the city before a page is opened by hand. */
    public void behind(Runnable r) throws Exception { act(r); }

    /** Borrow drawn by its own screen alone, no redraw of the window around it (the frame's widening is one): a tab opened by hand. */
    public void openBare() throws Exception { act(() -> ui.financesScreen.open("Borrow", ui.financesScreen.borrowAbroad ? "Abroad" : "At home", null)); }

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
        frame.arrive();
        settle();
    }

    /** Finances' hub. */
    public void hub() throws Exception {
        fx(() -> { ui.financesScreen.open(null, null, null); return null; });
        frame.arrive();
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

    /** The words a surface and its quote cannot show whole: cut short with either ellipsis, or emptied. */
    public List<String> cut(On on) throws Exception {
        return fx(() -> {
            List<String> out = new ArrayList<>();
            for (Node at : on == On.PANEL ? List.of(root(on), quoteRoot(on)) : List.of(root(on))) {
                FrameBench.walk(at, k -> {
                    if (!(k instanceof Labeled l) || l.getText() == null || l.getText().isEmpty() || !PagePictures.shown(k)) return;
                    for (Node c : l.getChildrenUnmodifiable()) {
                        if (c instanceof javafx.scene.text.Text t && cut(l, t)) out.add(l.getText());
                    }
                });
            }
            return out;
        });
    }

    /** Whether the skin draws less than the control's words. */
    static boolean cut(Labeled l, javafx.scene.text.Text drawn) {
        String text = drawn.getText();
        return !text.equals(l.getText()) && (text.isEmpty() || text.endsWith(l.getEllipsisString()) || text.endsWith("…"));
    }

    /** Whether the ticket is out over the map. */
    public boolean ticketOut() throws Exception { return fx(() -> ui.frame.ticket.showing()); }

    /** How far the toasts stand lifted over the stage's foot. */
    public double toastsLifted() throws Exception { return fx(() -> ui.toastsLifted()); }

    /** How far the console lifts the toasts where it reaches their corner (0 where it does not; UXE1): what they stand over with the ticket closed. */
    public double consoleLift() throws Exception { return fx(() -> ui.frame.ticket.underToasts()); }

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

    /** Whether a surface's button can be pressed now; false with none. */
    public boolean canBorrow(On on) throws Exception { return fx(() -> { Button b = button(on); return b != null && !b.isDisabled(); }); }

    /** A surface's button waited for until it can be pressed, its beat over: how long that took (ms), or -1 past `most`. */
    public long waitForButton(On on, long most) throws Exception {
        long from = System.nanoTime();
        while ((System.nanoTime() - from) / 1_000_000 < most) {
            if (canBorrow(on)) return (System.nanoTime() - from) / 1_000_000;
            Thread.sleep(20);
        }
        return -1;
    }

    /** What a press that booked nothing says, when it took an amount typed; how long the button is off after one (ms). */
    public static String typedWords() { return BorrowScreen.TYPED; }
    public static double idleMs() { return BorrowScreen.IDLE_MS; }

    /** What a surface says of a sale booked at another quote than the one pressed. */
    public static String movedWords(DebtQuote shown, DebtQuote booked) { return BorrowScreen.movedWords(shown, booked); }

    /** The clock run at a speed of the ladder, or stopped at 0. */
    public void clock(double speed) throws Exception {
        fx(() -> {
            for (int i = 0; i < UserInterface.SPEEDS.length; i++) if (UserInterface.SPEEDS[i] == speed) ui.speedIndex = i;
            ui.clockRunning = speed > 0;
            return null;
        });
        if (speed == 0) settle();
    }

    /** The clock's fastest rung. */
    public static double topSpeed() { return UserInterface.SPEED_TOP; }

    private Button held;

    /** The mouse put down on a surface's button, as it is drawn: what the press will book, or null where it is off. */
    public DebtQuote handDown(On on) throws Exception {
        return fx(() -> {
            held = button(on);
            if (held == null || held.isDisabled()) return null;
            javafx.event.Event.fireEvent(held, hand(held, javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
            return ui.financesScreen.borrowScreen.shown.quote();
        });
    }

    /** ...and let go, on the same button: whether it booked - the amount asked is spent. */
    public boolean handUp() throws Exception {
        boolean did = fx(() -> {
            if (held == null || !(ui.financesScreen.borrowAsk.amount() > 0)) return false;
            javafx.event.Event.fireEvent(held, hand(held, javafx.scene.input.MouseEvent.MOUSE_RELEASED, false));
            return ui.financesScreen.borrowAsk.amount() == 0;
        });
        fx(() -> null);
        return did;
    }

    public static String money(double thousands) { return Money.money(thousands); }

    /** What the strip says of the debt it names. */
    public static String owedWords() { return BorrowScreen.OWED; }

    /** A speed as the harness writes it, "50x". */
    public static String speed(double speed) { return (int) speed + "x"; }

    /** The button the hand presses: the primary, the other alone while a RIGHT hold is under way (REV-CUR1 delta 7, 1). */
    static javafx.scene.input.MouseButton handButton = javafx.scene.input.MouseButton.PRIMARY;

    static javafx.scene.input.MouseEvent hand(Node n, javafx.event.EventType<javafx.scene.input.MouseEvent> type, boolean down) {
        javafx.geometry.Bounds b = n.getLayoutBounds();
        boolean right = handButton == javafx.scene.input.MouseButton.SECONDARY;
        return new javafx.scene.input.MouseEvent(type, b.getCenterX(), b.getCenterY(), 0, 0, handButton, 1,
                false, false, false, false, down && !right, false, down && right, true, false, true, null);
    }

    /** Every node a surface's quote - and the ticket whole - is drawn on, as they stand. */
    public List<Node> nodes(On on) throws Exception {
        return fx(() -> {
            List<Node> out = new ArrayList<>();
            FrameBench.walk(quoteRoot(on), out::add);
            return out;
        });
    }

    /** A node's kind and what it says, for a check's words. */
    public static String name(Node n) { return n.getClass().getSimpleName() + (n instanceof Labeled l ? " " + l.getText() : ""); }

    /** An amount typed in a surface's box, and left there: no Enter. */
    public void typeOnly(On on, String words) throws Exception {
        act(() -> {
            TextField f = field(on);
            f.requestFocus();
            f.setText(words);
        });
    }

    /**
     * Borrow pressed as it was drawn, after `between` has run and before any draw - the button's hand on a city that moved under it -, and
     * again at once, as a hand's second click lands. Whether the button was off for that one.
     */
    public boolean borrowAfter(On on, Runnable between) throws Exception {
        boolean[] off = {false};
        act(() -> {
            Button b = button(on);
            javafx.event.EventHandler<ActionEvent> was = b.getOnAction();
            between.run();
            was.handle(new ActionEvent(b, b));
            Button again = button(on);
            off[0] = again != null && again.isDisabled();
            if (again != null) again.fire();
        });
        return off[0];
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
            s.setAmount(ham.citybuildersim.MoneyDraft.NONE);
            s.pickMoney(ask.money());
            s.pickKind(ask.kind());
            s.pickTerm(ask.term());
            s.pickCallable(ask.callable());
            s.pickHold(ask.hold());
            s.setAmount(ui.game.draft(ask.amount()));
        });
    }

    /** The amount set to the last bit, the choices as they stand: no box can write it. */
    public void amount(double thousands) throws Exception { act(() -> ui.financesScreen.borrowScreen.setAmount(ui.game.draft(thousands))); }

    /** The highest yield the player takes, set as the cap's chips set it. */
    public void cap(Auction.Cap cap) throws Exception { act(() -> { ui.financesScreen.borrowCap = cap; ui.redraw(); }); }

    /** The city changed by the model's own hand, and the window drawn: a month, a window shut. */
    public void change(Runnable r) throws Exception { act(() -> { r.run(); ui.redraw(); }); }

    /** The money typed and not yet sent, as a hand leaves it (REV-CUR1 13, delta 2 4): a Borrow ask and its typing, a Trade amount, a staged Policy lever, the fund's transfer, ticket and loans, and a buyback's face and limit. */
    public void draft(double thousands) throws Exception {
        act(() -> {
            ui.financesScreen.borrowAsk = ui.game.draft(thousands);
            ui.financesScreen.askTyped = "123";
            ui.financesScreen.askTypedOver = thousands;
            ui.financesScreen.askRefused = "not an amount";
            ui.tradeScreen.tradeExchange = ui.game.draft(thousands);
            ui.policyScreen.stage("fare", 1);
            ui.financesScreen.fundAsk = ui.game.draft(thousands);
            ui.financesScreen.fundScreen.amount = ui.game.draft(thousands);
            ui.financesScreen.fundScreen.loansAmount = ui.game.draft(thousands);
            ui.financesScreen.closeFace = new FinancesScreen.FaceDraft("123", ui.game.moneyEpoch());
            ui.financesScreen.closeMaxText = "99";
        });
    }

    /** What is left of it: the ask, the typing, the refusal under the box, the Trade amount, whether a lever stands staged, the fund's transfer, ticket and loans, and the buyback's face and limit as typed. */
    public record Drafts(double ask, String typed, String refused, double exchange, boolean staged,
                         double fundAsk, double ticket, double loans, String face, String limit) { }

    public Drafts drafts() throws Exception {
        return fx(() -> new Drafts(ui.financesScreen.borrowAsk.amount(), ui.financesScreen.askTyped, ui.financesScreen.askRefused,
                ui.tradeScreen.tradeExchange.amount(), ui.policyScreen.isStaged("fare"), ui.financesScreen.fundAsk.amount(), ui.financesScreen.fundScreen.amount.amount(),
                ui.financesScreen.fundScreen.loansAmount.amount(), ui.financesScreen.closeFace.text(), ui.financesScreen.closeMaxText));
    }

    /**
     * Policy's currency page with the peg staged a step weaker than it stands (REV-CUR1 delta 2, 5), the foot's apply button held down while the clock
     * runs at this speed for this long, then let go as the pointer does (pressed, released, clicked): the month the page opened at, the month a
     * month first landed at, the month at the press, the month at the release, the peg staged, and the peg after.
     */
    public double[] holdPegFoot(double speed, long ms) throws Exception {
        double want = fx(() -> ui.game.getForeignAccounts().getPegPerAnchor() * (1 + PolicyScreen.PEG_STEP));
        act(() -> {
            ui.policyScreen.open(PolicyScreen.MONEY, PolicyScreen.CURRENCY_PAGE);
            ui.policyScreen.stage(PolicyScreen.XR_PEG, want);
            ui.redraw();
        });
        int from = fx(() -> ui.game.getMonth());
        clock(speed);
        for (int k = 0; k < 200 && fx(() -> ui.game.getMonth()) == from; k++) Thread.sleep(25);
        double landed = fx(() -> ui.game.getMonth());
        Pieces.ActionButton[] go = {null};
        double down = fx(() -> {
            FrameBench.walk(ui.frame.ground.getScene().getRoot(), n -> {
                if (go[0] == null && n instanceof Pieces.ActionButton b && b.press() != null && b.press().main() != null
                        && b.press().main().startsWith("Devalue the peg") && PagePictures.shown(n)) go[0] = b;
            });
            if (go[0] == null) return Double.NaN;
            javafx.event.Event.fireEvent(go[0], hand(go[0], javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
            return (double) ui.game.getMonth();
        });
        Thread.sleep(ms);
        double up = fx(() -> {
            int at = ui.game.getMonth();
            if (go[0] != null) {
                javafx.event.Event.fireEvent(go[0], hand(go[0], javafx.scene.input.MouseEvent.MOUSE_RELEASED, false));
                javafx.event.Event.fireEvent(go[0], hand(go[0], javafx.scene.input.MouseEvent.MOUSE_CLICKED, false));
            }
            return at;
        });
        clock(0);
        return new double[] { from, landed, down, up, want, fx(() -> ui.game.getForeignAccounts().getPegPerAnchor()) };
    }

    /* ----- A REFORM UNDER A HELD PRESS (REV-CUR1 delta 3, A, 2026-12-14) ----- */

    /** The book's buyback ticket on a line, in the panel, all on offer asked. */
    public void bookBuyback(ham.citybuildersim.Debt line) throws Exception {
        act(() -> { ui.frame.showGround(); ui.pressRail("population"); ui.financesScreen.openLine(line); });
    }

    /** ...or the console's buyback form on it, over the map. */
    public void consoleBuyback(ham.citybuildersim.Debt line) throws Exception {
        act(() -> { ui.frame.showGround(); ui.frame.console.buyback(line); ui.redraw(); });
    }

    /**
     * The first security the market lists whose ticket, at its review buying this much, can place it (a month of the fund's own rule can
     * fill a company to its cap): its key, or null where none can.
     */
    public String fundAtReview(double amount) throws Exception {
        List<String> keys = fx(() -> FundScreen.found(ui.game, "", "All").stream().map(FundScreen.Found::key).toList());
        for (String key : keys) {
            act(() -> {
                ui.financesScreen.open(FundScreen.AREA, null, null);
                FundScreen f = ui.financesScreen.fundScreen;
                f.openSecurity(key);
                f.buy = true;
                f.byAmount = true;
                f.amount = ui.game.draft(amount);
                f.review = true;
                ui.redraw();
            });
            if (fx(() -> first(null, BorrowBench::placeIt) != null)) return key;
        }
        return null;
    }

    /** The fund ticket's action buttons on the stage, each its words and whether it is on show, for a check's words. */
    public String fundButtons() throws Exception {
        return fx(() -> {
            List<String> out = new ArrayList<>();
            for (Node r : roots()) if (r != null) FrameBench.walk(r, n -> {
                if (n instanceof Pieces.ActionButton b && b.press() != null && b.press().main() != null)
                    out.add(b.press().main() + (PagePictures.shown(n) ? "" : " (hidden)"));
            });
            FundScreen f = ui.financesScreen.fundScreen;
            return out + " screen=" + ui.currentScreen + " area=" + ui.financesScreen.financeArea + " review=" + f.review + " amount=" + f.amount + " security=" + f.security;
        });
    }

    /** The orders the fund waits to place at its next step. */
    public int fundWaiting() throws Exception { return fx(() -> ui.game.getFund().getHandOrders().size()); }

    /** Policy's currency page, where the peg's steps are. */
    public void currencyPage() throws Exception { act(() -> { ui.policyScreen.open(PolicyScreen.MONEY, PolicyScreen.CURRENCY_PAGE); ui.redraw(); }); }

    /** Whether a peg stands staged. */
    public boolean pegStaged() throws Exception { return fx(() -> ui.policyScreen.isStaged(PolicyScreen.XR_PEG)); }

    /** The buyback's face typed in its box on the book's ticket, the box keeping the focus: no Enter. */
    public void typeFace(String words) throws Exception {
        act(() -> {
            TextField f = ui.financesScreen.closeFaceField;
            if (f == null) return;   // no ticket drawn: the check's fixture line says so
            f.requestFocus();
            f.setText(words);
        });
    }

    /** That box as it stands: whether it has the focus, and what it says. */
    public boolean faceFocused() throws Exception { return fx(() -> ui.financesScreen.closeFaceField != null && ui.financesScreen.closeFaceField.isFocused()); }
    public String faceBox() throws Exception { return fx(() -> ui.financesScreen.closeFaceField == null ? null : ui.financesScreen.closeFaceField.getText()); }

    private static boolean buyBack(Node n) { return n instanceof Button b && b.getText() != null && b.getText().startsWith("Buy back ") && !b.isDisabled(); }
    private static boolean placeIt(Node n) { return n instanceof Pieces.ActionButton b && b.press() != null && b.press().main() != null && b.press().main().startsWith("Place it:"); }
    private static boolean pegStep(Node n) { return n instanceof Labeled l && l.getText() != null && l.getText().startsWith("+ ") && l.getText().endsWith("devalue"); }

    private Node book() { return ui.frame.dock.showing() ? ui.frame.dock.box : ui.rootMenu; }
    private Node scene() { return ui.frame.ground.getScene().getRoot(); }

    /** Every root the window draws a page in, searched where no root is named: the scene, the dock, the sheet, the ticket and the menu. */
    private Node[] roots() { return new Node[] { scene(), ui.frame.dock.box, ui.frame.sheet, ui.frame.ticket.box, ui.rootMenu }; }

    /** Each held press: the book's Buy back, the console's, the fund's Place it, and the peg's devalue step; null where it is not on show, else the money's epoch at the press, once the reform crossed under the hand, and at the release. */
    public int[] holdBookBuyBack() throws Exception { return holdAcrossReform(this::book, BorrowBench::buyBack); }
    public int[] holdConsoleBuyBack() throws Exception { return holdAcrossReform(() -> ui.frame.console.card, BorrowBench::buyBack); }
    public int[] holdPlaceIt() throws Exception { return holdAcrossReform(null, BorrowBench::placeIt); }
    public int[] holdPegStep() throws Exception { return holdAcrossReform(null, BorrowBench::pegStep); }

    /** The same presses in the money they were drawn in, as a click: whether one was on show. */
    public boolean placeIt() throws Exception { return pressOn(null, BorrowBench::placeIt); }
    public boolean pegStep() throws Exception { return pressOn(null, BorrowBench::pegStep); }

    /**
     * The clock run at its top speed until the money's epoch moves from `from` (a reform the harness armed), `tries` looks of 25 ms at
     * most, and stopped in the pulse the reform's month lands in: a timer started after the window's own runs after it in each pulse, so
     * no second month lands behind the reform (its end would settle the reform's line, Inbox.takeMonth()) before the harness looks.
     */
    private void untilReformed(int from, int tries) throws Exception {
        javafx.animation.AnimationTimer[] stop = {null};
        fx(() -> {
            stop[0] = new javafx.animation.AnimationTimer() {
                @Override public void handle(long now) {
                    if (ui.game.moneyEpoch() == from) return;
                    ui.clockRunning = false;
                    stop();
                }
            };
            stop[0].start();
            return null;
        });
        try {
            clock(topSpeed());
            for (int k = 0; k < tries && fx(() -> ui.game.moneyEpoch()) == from; k++) Thread.sleep(25);
        } finally {
            fx(() -> { stop[0].stop(); return null; });
        }
    }

    /** The clock run at its top speed until the money's epoch moves (a reform the harness armed), and stopped: the epoch before and after. */
    public int[] runToReform() throws Exception {
        int from = fx(() -> ui.game.moneyEpoch());
        untilReformed(from, 400);
        clock(0);
        return new int[] { from, fx(() -> ui.game.moneyEpoch()) };
    }

    private Node first(java.util.function.Supplier<Node> root, java.util.function.Predicate<Node> which) {
        Node[] at = {null};
        for (Node r : root == null ? roots() : new Node[] { root.get() }) {
            if (at[0] == null && r != null) FrameBench.walk(r, n -> { if (at[0] == null && which.test(n) && PagePictures.shown(n)) at[0] = n; });
        }
        return at[0];
    }

    private boolean pressOn(java.util.function.Supplier<Node> root, java.util.function.Predicate<Node> which) throws Exception {
        boolean did = fx(() -> {
            Node n = first(root, which);
            if (n == null) return false;
            javafx.event.Event.fireEvent(n, hand(n, javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
            javafx.event.Event.fireEvent(n, hand(n, javafx.scene.input.MouseEvent.MOUSE_RELEASED, false));
            javafx.event.Event.fireEvent(n, hand(n, javafx.scene.input.MouseEvent.MOUSE_CLICKED, false));
            return true;
        });
        settle();
        return did;
    }

    /**
     * How a held press crosses its reform (REV-CUR1 delta 5): the mouse alone; Space pressed and let go with the hand still down, the clock
     * stopped and the page drawn again under it; and an arrow pressed and let go mid-hold, its press taken by the clock's speed and its
     * release on the focus, then Space. SECOND (delta 6, 1): Space, then the other button pressed, let go and clicked with the first
     * still down. RIGHT (REV-CUR1 delta 7, 1): the other button alone, pressed and held across the reform, let go and clicked after it.
     */
    public enum Hold {
        MOUSE, SPACE, KEYS, SECOND, RIGHT;
        /** The ways a press of the hand's own button crosses a reform: RIGHT is swept apart, on what hears the other button. */
        public static final List<Hold> CROSSING = List.of(MOUSE, SPACE, KEYS, SECOND);
    }

    private Hold holding = Hold.MOUSE;
    private Runnable reformNow, between;
    /** What finds the control the last hold pressed, on the page as it stands (freshPressPasses()). */
    private java.util.function.Supplier<Node> lastFind;
    /** The node the hand is on in the hold under way (crossReform()), and whether, a button, it stood armed once the reform had landed. */
    private Node holdingDown;
    private Boolean armedAtReform;

    /**
     * Whether the button the last hold pressed stood armed once the reform had landed under the hand, before the release (REV-CUR1 delta 6,
     * A: a reform cancels every live press, and a button let go stands up); null where it was no button, or the page took it away.
     */
    public Boolean armedAtReform() { return armedAtReform; }

    /**
     * The way the holds that follow cross their reform; `reformNow`, run where the press holds the clock (HOLDS_CLOCK: no month lands under
     * it), lands the reform at once; `between`, if any, runs once the reform has landed, before the release.
     */
    public void holding(Hold h, Runnable reformNow, Runnable between) {
        holding = h;
        this.reformNow = reformNow;
        this.between = between;
    }

    /**
     * The mouse put down on the first node on show that answers, the reform landed (the clock run at its top speed until the money's epoch
     * moves, a reform the harness armed for the next month; at once where the press holds the clock), and let go as the pointer does
     * (pressed, released, clicked), in the way holding() says: the press's figures were drawn in the money before the reform.
     */
    private int[] holdAcrossReform(java.util.function.Supplier<Node> root, java.util.function.Predicate<Node> which) throws Exception {
        Node[] at = {null};
        List<Node> stood = new ArrayList<>();
        boolean[] holds = {false};
        lastFind = () -> first(root, which);
        int from = fx(() -> {
            at[0] = first(root, which);
            if (at[0] != null) {
                holdingDown = at[0];
                holds[0] = holdsClock(at[0]);
                if (holding == Hold.RIGHT) handButton = javafx.scene.input.MouseButton.SECONDARY;
                try { down(at[0]); } finally { handButton = javafx.scene.input.MouseButton.PRIMARY; }
                stood.addAll(stoodIn(at[0]));
            }
            return ui.game.moneyEpoch();
        });
        if (at[0] == null) return null;
        int crossed = crossReform(from, holds[0]);
        // The hand lets go a moment after its other gestures, not in the same turn: what they queued has run by then (Kept.off()'s marks).
        act(() -> beforeRelease(at[0], stood));
        int to = fx(() -> {
            if (holding == Hold.RIGHT) handButton = javafx.scene.input.MouseButton.SECONDARY;
            try { release(at[0], stood, true); } finally { handButton = javafx.scene.input.MouseButton.PRIMARY; }
            ui.clockRunning = false;
            return ui.game.moneyEpoch();
        });
        settle();
        return new int[] { from, crossed, to };
    }

    /** The mouse down on `n` as the pointer puts it, the focus to it where it takes focus (else off any box); in KEYS, an arrow then pressed and let go. */
    private void down(Node n) {
        javafx.event.Event.fireEvent(n, hand(n, javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
        if (n.isFocusTraversable()) n.requestFocus();
        else scene().requestFocus();
        if (holding == Hold.KEYS) arrow();
    }

    /** RIGHT pressed and let go at the focus, as the keyboard sends it: the scene takes the press for the clock's speed, the release goes on to the focus. */
    private void arrow() {
        key(javafx.scene.input.KeyEvent.KEY_PRESSED, javafx.scene.input.KeyCode.RIGHT);
        key(javafx.scene.input.KeyEvent.KEY_RELEASED, javafx.scene.input.KeyCode.RIGHT);
    }

    private void key(javafx.event.EventType<javafx.scene.input.KeyEvent> type, javafx.scene.input.KeyCode code) {
        Node f = ui.frame.ground.getScene().getFocusOwner();
        String ch = code == javafx.scene.input.KeyCode.SPACE ? " " : "";
        javafx.event.Event.fireEvent(f != null ? f : scene(), new javafx.scene.input.KeyEvent(type, ch, ch, code, false, false, false, false));
    }

    /** The reform landed with the hand down: at once where the press holds the clock, else the clock at its top speed until the money's epoch moves. */
    private int crossReform(int from, boolean holds) throws Exception {
        armedAtReform = null;
        if (holds && reformNow != null) {
            act(() -> {   // the window drawn after it, as a month draws it
                reformNow.run();
                ui.redraw();
            });
        } else {
            untilReformed(from, 2400);   // a minute: a month under load
        }
        // The clock stopped with the reform, and what the harness reads between taken in the same frame: no month lands before the release.
        return fx(() -> {
            ui.clockRunning = false;
            int crossed = ui.game.moneyEpoch();   // the reform's, not the release's: a press that runs moves the epoch itself
            armedAtReform = holdingDown instanceof javafx.scene.control.ButtonBase k && k.getScene() != null ? k.isArmed() : null;
            holdingDown = null;
            if (between != null) between.run();
            return crossed;
        });
    }

    /**
     * Just before the release, the hand still down: MOUSE and RIGHT stop the clock; SPACE, KEYS and SECOND press and let go Space at the focus (the
     * clock stops, the page is drawn again under the hand); SECOND then clicks the other button on what was pressed.
     */
    private void beforeRelease(Node at, List<Node> stood) {
        if (holding == Hold.MOUSE || holding == Hold.RIGHT) {
            ui.clockRunning = false;
            return;
        }
        ui.clockRunning = true;   // as it ran when the reform landed: Space stops it
        key(javafx.scene.input.KeyEvent.KEY_PRESSED, javafx.scene.input.KeyCode.SPACE);
        key(javafx.scene.input.KeyEvent.KEY_RELEASED, javafx.scene.input.KeyCode.SPACE);
        if (holding == Hold.SECOND) second(at, stood);
    }

    /**
     * The other button pressed, let go and clicked with the first still down (REV-CUR1 delta 6, 1), where JavaFX sends them while a press
     * is in progress: to the node pressed while it is on show, else to the nearest it stood in that still is.
     */
    static void second(Node pressed, List<Node> stoodIn) {
        Node to = pressed;
        if (pressed.getScene() == null) {
            to = null;
            for (Node a : stoodIn) if (a.getScene() != null) { to = a; break; }
            if (to == null) return;
        }
        javafx.geometry.Bounds b = to.getLayoutBounds();
        for (javafx.event.EventType<javafx.scene.input.MouseEvent> t : List.of(javafx.scene.input.MouseEvent.MOUSE_PRESSED,
                javafx.scene.input.MouseEvent.MOUSE_RELEASED, javafx.scene.input.MouseEvent.MOUSE_CLICKED)) {
            javafx.event.Event.fireEvent(to, new javafx.scene.input.MouseEvent(t, b.getCenterX(), b.getCenterY(), 0, 0, javafx.scene.input.MouseButton.SECONDARY, 1,
                    false, false, false, false, true, false, t == javafx.scene.input.MouseEvent.MOUSE_PRESSED, true, t == javafx.scene.input.MouseEvent.MOUSE_RELEASED, true, null));
        }
    }

    /**
     * `n` pressed afresh as the pointer presses it (pressed, released, clicked), a bench filter on it - added after the page's own, it hears
     * them last - taking each there so that nothing runs: whether all three reached it unswallowed.
     */
    static boolean passes(Node n) {
        int[] heard = {0};
        javafx.event.EventHandler<javafx.scene.input.MouseEvent> last = e -> {
            javafx.event.EventType<? extends javafx.scene.input.MouseEvent> t = e.getEventType();
            if (t != javafx.scene.input.MouseEvent.MOUSE_PRESSED && t != javafx.scene.input.MouseEvent.MOUSE_RELEASED && t != javafx.scene.input.MouseEvent.MOUSE_CLICKED) return;
            if (!e.isConsumed()) heard[0]++;
            e.consume();
        };
        n.addEventFilter(javafx.scene.input.MouseEvent.ANY, last);
        try {
            javafx.event.Event.fireEvent(n, hand(n, javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
            javafx.event.Event.fireEvent(n, hand(n, javafx.scene.input.MouseEvent.MOUSE_RELEASED, false));
            javafx.event.Event.fireEvent(n, hand(n, javafx.scene.input.MouseEvent.MOUSE_CLICKED, false));
        } finally {
            n.removeEventFilter(javafx.scene.input.MouseEvent.ANY, last);
        }
        return heard[0] == 3;
    }

    /**
     * The control the last hold pressed, found again on the page as it stands, pressed afresh (passes()): whether the press, its release and
     * its click reach it (REV-CUR1 delta 6: every control works normally after a reform); null where it is not on show.
     */
    public Boolean freshPressPasses() throws Exception {
        Boolean ok = fx(() -> {
            Node n = lastFind == null ? null : lastFind.get();
            return n == null ? null : passes(n);
        });
        settle();
        return ok;
    }

    /**
     * The control the last hold pressed, found again on the page as it stands, pressed afresh by the mouse and let go on it a moment later
     * (a dial's thumb dragged two steps between): what a press does once a reform is over (REV-CUR1 delta 6: every control works normally
     * afterwards); false where it is not on show.
     */
    public boolean pressAfresh() throws Exception {
        Node[] at = {null};
        List<Node> stood = new ArrayList<>();
        boolean on = fx(() -> {
            at[0] = lastFind == null ? null : lastFind.get();
            if (at[0] == null) return false;
            javafx.event.Event.fireEvent(at[0], hand(at[0], javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
            if (at[0].isFocusTraversable()) at[0].requestFocus();
            else scene().requestFocus();
            stood.addAll(stoodIn(at[0]));
            if (at[0] instanceof javafx.scene.control.Slider s) {
                double by = 2 * s.getBlockIncrement();
                s.setValueChanging(true);
                s.setValue(s.getValue() + by <= s.getMax() ? s.getValue() + by : s.getValue() - by);
            }
            return true;
        });
        if (!on) return false;
        settle();
        act(() -> {
            boolean dial = at[0] instanceof javafx.scene.control.Slider;
            if (dial) ((javafx.scene.control.Slider) at[0]).setValueChanging(false);
            release(at[0], stood, !dial);
        });
        return true;
    }

    /**
     * The release of a press on `pressed`, and the click the scene makes of it (`click`), where JavaFX 21 sends them (REV-CUR1 delta 6, 7):
     * to it while it is on show, else to the nearest node it stood in at the press that still is. Probed (FxRelease, the notes): a button
     * taken off the page under the hand never hears its release; its old parent does, and the scene's filters with it.
     */
    static void release(Node pressed, List<Node> stoodIn, boolean click) {
        Node to = pressed;
        if (pressed.getScene() == null) {
            to = null;
            for (Node a : stoodIn) if (a.getScene() != null) { to = a; break; }
            if (to == null) return;
        }
        javafx.event.Event.fireEvent(to, hand(to, javafx.scene.input.MouseEvent.MOUSE_RELEASED, false));
        if (click) javafx.event.Event.fireEvent(to, hand(to, javafx.scene.input.MouseEvent.MOUSE_CLICKED, false));
    }

    /** The nodes `n` stands in as a press takes it, nearest first. */
    static List<Node> stoodIn(Node n) {
        List<Node> out = new ArrayList<>();
        for (Node a = n.getParent(); a != null; a = a.getParent()) out.add(a);
        return out;
    }

    /** Whether the press on `n` holds the clock (UserInterface.HOLDS_CLOCK on it or what it stands on). */
    private static boolean holdsClock(Node n) {
        for (Node k = n; k != null; k = k.getParent()) if (k.hasProperties() && Boolean.TRUE.equals(k.getProperties().get(UserInterface.HOLDS_CLOCK))) return true;
        return false;
    }

    /* ----- a sum put back after a reform (REV-CUR1 delta 4) ----- */

    /**
     * Each press that puts a sum back, held while the next month's reform lands and let go on the page drawn before it: Borrow's "a
     * month's spending" preset, the fund ticket's "by quantity" and "by amount", its "Pay in" link and the vault's first step to cover; null where it is
     * not on show, else the money's epoch at the press, once the reform crossed under the hand, and at the release.
     */
    public int[] holdPreset() throws Exception { return holdAcrossReform(null, BorrowBench::monthPreset); }
    public int[] holdByQuantity() throws Exception { return holdAcrossReform(null, BorrowBench::byQuantity); }
    public int[] holdByAmount() throws Exception { return holdAcrossReform(null, BorrowBench::byAmount); }
    public int[] holdPayIn() throws Exception { return holdAcrossReform(null, BorrowBench::payInLink); }
    public int[] holdVaultStep() throws Exception { return holdAcrossReform(null, BorrowBench::vaultStep); }
    /** The same presses let go at once, in the money they were drawn in: whether each was on show. */
    public boolean pressPreset() throws Exception { return pressOn(null, BorrowBench::monthPreset); }
    public boolean pressByAmount() throws Exception { return pressOn(null, BorrowBench::byAmount); }
    public boolean pressPayIn() throws Exception { return pressOn(null, BorrowBench::payInLink); }
    public boolean pressVaultStep() throws Exception { return pressOn(null, BorrowBench::vaultStep); }

    private static boolean monthPreset(Node n) {
        return n instanceof javafx.scene.layout.HBox h && h.getOnMouseClicked() != null
                && h.getChildren().stream().anyMatch(k -> k instanceof Labeled l && "a month's spending".equals(l.getText()));
    }
    private static boolean byQuantity(Node n) { return n instanceof Button b && "by quantity".equals(b.getText()); }
    private static boolean byAmount(Node n) { return n instanceof Button b && "by amount".equals(b.getText()); }
    private static boolean payInLink(Node n) {
        return n instanceof javafx.scene.layout.HBox h && h.getOnMouseClicked() != null
                && h.getChildren().stream().anyMatch(k -> k instanceof Labeled l && "Pay in".equals(l.getText()));
    }
    private static boolean vaultStep(Node n) {
        return n instanceof Labeled l && l.getOnMouseClicked() != null && l.getText() != null && l.getText().startsWith("to ") && l.getText().contains(" months  ");
    }

    /* ----- the press sweep (REV-CUR1 delta 5): every money control held across a reform, in each of holding()'s ways ----- */

    /**
     * Borrow's button, the fund's Pay in and Draw out, its order of the bank's loans, the exchange's button, the peg's apply at the
     * currency foot, the reform's Issue, a buyback's "a quarter" and the order ticket's first + step, each held while a reform lands:
     * null where it is not on show, else the money's epoch at the press, once the reform crossed under the hand, and at the release.
     */
    public int[] holdBorrow() throws Exception { return holdAcrossReform(null, BorrowBench::borrowButton); }
    public int[] holdFundPayIn() throws Exception { return holdAcrossReform(null, n -> goSays(n, "Pay in ")); }
    public int[] holdFundDrawOut() throws Exception { return holdAcrossReform(null, n -> goSays(n, "Draw out ")); }
    public int[] holdLoans() throws Exception { return holdAcrossReform(null, n -> goSays(n, "Order ")); }
    public int[] holdExchange() throws Exception { return holdAcrossReform(null, n -> goSays(n, "Buy ") || goSays(n, "Sell ")); }
    public int[] holdPegApply() throws Exception { return holdAcrossReform(null, n -> goSays(n, "Devalue the peg")); }
    public int[] holdIssueCurrency() throws Exception { return holdAcrossReform(null, n -> goSays(n, "Issue the new ")); }
    public int[] holdQuarter() throws Exception { return holdAcrossReform(null, n -> n instanceof Labeled l && "a quarter".equals(l.getText()) && n.getOnMouseClicked() != null); }
    public int[] holdTicketStep() throws Exception { return holdAcrossReform(this::ticketCard, BorrowBench::ticketStep); }

    /**
     * The Issue held while the page is drawn again under the hand with `factor` staged in place of the one it was pressed for, no reform
     * between (Space or a month draws the page as it stands), then let go as the pointer does: null with no Issue on show, else the unit's
     * ratio across the release and 1 where the press's own button was drawn again in place (a fresh go handed to the button held).
     */
    public double[] issueRestaged(double factor) throws Exception {
        Node[] at = {null};
        List<Node> stood = new ArrayList<>();
        double unit = fx(() -> {
            at[0] = first(null, n -> goSays(n, "Issue the new "));
            if (at[0] != null) down(at[0]);
            if (at[0] != null) stood.addAll(stoodIn(at[0]));
            return ui.game.getDenomination().getUnit();
        });
        if (at[0] == null) return null;
        act(() -> {
            ui.policyScreen.stage("reform", factor);
            ui.redraw();
        });
        double inPlace = fx(() -> {
            double kept = at[0].getScene() != null ? 1 : 0;
            release(at[0], stood, true);
            return kept;
        });
        settle();
        return new double[] { fx(() -> ui.game.getDenomination().getUnit()) / unit, inPlace };
    }

    /**
     * A key pressed on the Issue and let go after the focus moved on (its release never comes back to the button), `factor` staged and
     * the page drawn again, then the Issue clicked: null with no Issue on show, else the unit's ratio across the click.
     */
    public Double issueAfterStrayKey(double factor) throws Exception {
        Node[] at = {null};
        double unit = fx(() -> {
            at[0] = first(null, n -> goSays(n, "Issue the new "));
            if (at[0] == null) return 0.0;
            at[0].requestFocus();
            javafx.event.Event.fireEvent(at[0], new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "", "",
                    javafx.scene.input.KeyCode.SHIFT, true, false, false, false));
            scene().requestFocus();
            javafx.event.Event.fireEvent(scene(), new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_RELEASED, "", "",
                    javafx.scene.input.KeyCode.SHIFT, false, false, false, false));
            ui.policyScreen.stage("reform", factor);
            ui.redraw();
            return ui.game.getDenomination().getUnit();
        });
        if (at[0] == null) return null;
        settle();
        if (!pressOn(null, n -> goSays(n, "Issue the new "))) return null;
        return fx(() -> ui.game.getDenomination().getUnit()) / unit;
    }

    /** The order ticket's own card: the nearest container of its button that holds a + step (the page has other + chips). */
    private Node ticketCard() {
        for (Node k = first(null, BorrowBench::ticketPress); k != null; k = k.getParent()) {
            boolean[] has = {false};
            FrameBench.walk(k, n -> { if (ticketStep(n) && PagePictures.shown(n)) has[0] = true; });
            if (has[0]) return k;
        }
        return null;
    }
    /** The exchange's button with nothing asked, which chooses an amount (Look.CHOOSE), held the same way. */
    public int[] holdExchangeChoose() throws Exception {
        return holdAcrossReform(null, n -> n instanceof Pieces.ActionButton b && b.press() != null && b.press().look() == Pieces.Look.CHOOSE
                && b.press().main() != null && b.press().main().startsWith("Buy "));
    }

    /** The same presses let go at once, in the money they were drawn in: whether each was on show. */
    public boolean pressBorrow() throws Exception { return pressOn(null, BorrowBench::borrowButton); }
    public boolean pressFundPayIn() throws Exception { return pressOn(null, n -> goSays(n, "Pay in ")); }
    public boolean pressExchange() throws Exception { return pressOn(null, n -> goSays(n, "Buy ") || goSays(n, "Sell ")); }
    public boolean pressIssueCurrency() throws Exception { return pressOn(null, n -> goSays(n, "Issue the new ")); }

    /** A buyback's "a half" pressed in its own money: part of the line asked. */
    public boolean pressHalf() throws Exception { return pressOn(null, n -> n instanceof Labeled l && "a half".equals(l.getText()) && n.getOnMouseClicked() != null); }

    /* ----- a draft kept across a reform, the page opened again (MKT1's review, delta 6) ----- */

    /** The pages a draft is typed on, opened again with nothing typed: Trade's exchange, the fund's transfer, a security's ticket or the loans. */
    public void exchangePage() throws Exception { act(() -> { ui.tradeScreen.open(TradeScreen.VAULT, TradeScreen.EXCHANGE_CARD); ui.redraw(); }); }
    public void fundRules() throws Exception { act(() -> { ui.financesScreen.fundScreen.go("Rules & cash"); ui.redraw(); }); }
    public void fundSecurity(String key) throws Exception {
        act(() -> { ui.financesScreen.open(FundScreen.AREA, null, null); ui.financesScreen.fundScreen.openSecurity(key); ui.redraw(); });
    }

    /** The book's Buy back, and a go button by its words, pressed as a click presses them: whether one was on show. */
    public boolean pressBookBuyBack() throws Exception { return pressOn(this::book, BorrowBench::buyBack); }
    public boolean pressGo(String start) throws Exception { return pressOn(null, n -> goSays(n, start)); }

    /* ----- the bank's offer and the call (REV-CUR1 delta 6, 4 and 5) ----- */

    /** The commercial bank's Capital page, where its offer to the city stands. */
    public void bankCapital() throws Exception { act(() -> { ui.bankScreen.openPage(BankScreen.CAPITAL); ui.redraw(); }); }

    /** Whether a node answering `which` is on show. */
    public boolean shown(java.util.function.Predicate<Node> which) throws Exception { return fx(() -> first(null, which) != null); }

    /** The first node on show answering `which` held across a reform, as the holds above. */
    public int[] holdAny(java.util.function.Predicate<Node> which) throws Exception { return holdAcrossReform(null, which); }

    /** What every button whose words start so says, "(held)" where it is disabled, "(not on show)" where it is not: what a fixture saw. */
    public List<String> buttonsSaying(String start) throws Exception {
        return fx(() -> {
            List<String> out = new ArrayList<>();
            for (Node r : roots()) if (r != null) FrameBench.walk(r, n -> {
                if (n instanceof Button b && b.getText() != null && b.getText().startsWith(start))
                    out.add(b.getText() + (b.isDisabled() ? " (held)" : "") + (PagePictures.shown(n) ? "" : " (not on show)"));
            });
            return out;
        });
    }

    /** A live button whose words start so: the offer's "Accept", a callable line's "Call it". */
    public static java.util.function.Predicate<Node> buttonSays(String start) {
        return n -> n instanceof Button b && b.getText() != null && b.getText().startsWith(start) && !b.isDisabled();
    }

    /** The window drawn again in place, on the FX thread: inside an action (watched()), as a handler that redraws its page. */
    public void redrawHere() { ui.redraw(); }

    /**
     * `moves` run by an action fired on the window's page, as a key fires a button (REV-CUR1 delta 7): what the watch set down for it
     * (Kept.ungated()), what it had seen before cleared first.
     */
    public List<String> watched(Runnable moves) throws Exception {
        List<String> seen = fx(() -> {
            Kept.ungated();
            Node root = scene();
            javafx.event.EventHandler<javafx.event.ActionEvent> run = e -> moves.run();
            root.addEventHandler(javafx.event.ActionEvent.ACTION, run);
            try {
                javafx.event.Event.fireEvent(root, new javafx.event.ActionEvent());
            } finally {
                root.removeEventHandler(javafx.event.ActionEvent.ACTION, run);
            }
            return Kept.ungated();
        });
        settle();
        return seen;
    }

    /**
     * Button `button` put down on the page's root and let go off the window, so its release never reaches it (REV-CUR1 delta 7's
     * gesture): whether the window holds the button down after.
     */
    public boolean loseRelease(javafx.scene.input.MouseButton button) throws Exception {
        boolean held = fx(() -> {
            Node root = scene();
            handButton = button;
            try {
                javafx.event.Event.fireEvent(root, hand(root, javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
            } finally {
                handButton = javafx.scene.input.MouseButton.PRIMARY;
            }
            return Kept.buttonsDown().contains(button);
        });
        settle();
        return held;
    }

    /**
     * Key `code` put down on the page as the game loses the focus to another program, which takes its release, and the focus back
     * (REV-CUR1 delta 7's gesture): whether the window took the focus both ways.
     */
    public boolean loseKeyRelease(javafx.scene.input.KeyCode code) throws Exception {
        java.lang.reflect.Method focus = javafx.stage.Window.class.getDeclaredMethod("setFocused", boolean.class);
        focus.setAccessible(true);
        boolean lost = fx(() -> {
            javafx.stage.Window w = scene().getScene().getWindow();
            focus.invoke(w, true);
            javafx.event.Event.fireEvent(scene(), new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
            focus.invoke(w, false);
            return !w.isFocused();
        });
        settle();
        boolean back = fx(() -> {
            focus.invoke(scene().getScene().getWindow(), true);
            return scene().getScene().getWindow().isFocused();
        });
        settle();
        return lost && back;
    }

    /** Key `code` pressed and let go on the page: the epoch of the gesture its press is delivered in (Kept.gesture()). */
    public int keyGesture(javafx.scene.input.KeyCode code) throws Exception {
        return fx(() -> {
            int[] seen = {Integer.MIN_VALUE};
            javafx.event.EventHandler<javafx.scene.input.KeyEvent> look = e -> { if (e.getCode() == code) seen[0] = Kept.gesture(); };
            Node root = scene();
            root.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, look);
            try {
                javafx.event.Event.fireEvent(root, new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
                javafx.event.Event.fireEvent(root, new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_RELEASED, "", "", code, false, false, false, false));
            } finally {
                root.removeEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, look);
            }
            return seen[0];
        });
    }

    /**
     * The fund's page on show, wide, and drawn with the clock stopped (a month a figure can follow), then a month run and the page drawn again,
     * the reform the harness armed landing in it (REV-CUR1 delta 7, 12), read in the same turn, before any count ticks: whether the
     * worth's words differ across the month, whether the worth before it is on show (a count from the old figure starts there), and
     * whether the worth now is.
     */
    public boolean[] fundWorthAcrossMonth() throws Exception {
        act(() -> {
            ui.clockRunning = false;
            ui.financesScreen.open(FundScreen.AREA, null, null);
            ui.frame.widen(true);   // the worth's own figure, the one that counts up, is the wide page's
            ui.redraw();
        });
        frame.arrive();
        settle();
        return fx(() -> {
            String before = FundScreen.d(ui.game, ui.game.fundValue());
            ui.game.simulateMonths(1);
            ui.redraw();
            String now = FundScreen.d(ui.game, ui.game.fundValue());
            java.util.Set<String> shown = new java.util.HashSet<>();
            FrameBench.walk(scene(), n -> { if (n instanceof Labeled l && l.getText() != null) shown.add(l.getText()); });
            return new boolean[] { !before.equals(now), shown.contains(before), shown.contains(now) };
        });
    }

    /** The policy rate staged on the central bank's dials, a step up, beside whatever else is staged (REV-CUR1 delta 7, 11). */
    public void stagePolicyRate() throws Exception {
        act(() -> {
            ui.policyScreen.stage("policy", ui.game.getDebtManager().getPolicyRate() + .0025);
            ui.redraw();
        });
    }

    /** Whether Policy holds `key` staged. */
    public boolean staged(String key) throws Exception { return fx(() -> ui.policyScreen.isStaged(key)); }

    /* ----- a press whose release was lost, and a box edited across a reform (REV-CUR1 delta 6, 2 and 3) ----- */

    private static boolean quarter(Node n) { return n instanceof Labeled l && "a quarter".equals(l.getText()) && n.getOnMouseClicked() != null; }

    /**
     * The book's Buy back on a line, all of it asked, pressed and its release lost - heard by the window, not the button; where
     * `focusLeaves`, the window's focus gone mid-press and back, the release never heard at all - then "a quarter" chosen and Buy back
     * pressed again: a real click, or, where the focus left, its action fired as a key fires it. Whether each was on show.
     */
    public boolean buyBackAfterLostRelease(ham.citybuildersim.Debt line, boolean focusLeaves) throws Exception { return buyBackAfterLostRelease(line, focusLeaves, focusLeaves); }

    /** ...Buy back pressed again by a real click, or, where `fired`, its action fired as a key fires it (REV-CUR1 delta 7, 3: the focus kept, the release lost). */
    public boolean buyBackAfterLostRelease(ham.citybuildersim.Debt line, boolean focusLeaves, boolean fired) throws Exception {
        bookBuyback(line);
        boolean pressed = fx(() -> {
            Node n = first(this::book, BorrowBench::buyBack);
            if (n == null) return false;
            javafx.event.Event.fireEvent(n, hand(n, javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
            if (focusLeaves) {
                focused(true);
                focused(false);
                focused(true);
            } else {
                Node r = scene();
                javafx.event.Event.fireEvent(r, hand(r, javafx.scene.input.MouseEvent.MOUSE_RELEASED, false));
            }
            return true;
        });
        settle();
        if (!pressed || !pressOn(this::book, BorrowBench::quarter)) return false;
        boolean again = fx(() -> {
            Node n = first(this::book, BorrowBench::buyBack);
            if (n == null) return false;
            if (fired) {
                ((Button) n).fire();
            } else {
                javafx.event.Event.fireEvent(n, hand(n, javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
                javafx.event.Event.fireEvent(n, hand(n, javafx.scene.input.MouseEvent.MOUSE_RELEASED, false));
                javafx.event.Event.fireEvent(n, hand(n, javafx.scene.input.MouseEvent.MOUSE_CLICKED, false));
            }
            return true;
        });
        settle();
        return again;
    }

    /** The window's focus set, as the system sets it moving to another window and back. */
    private void focused(boolean on) {
        try {
            Class.forName("com.sun.javafx.stage.WindowHelper").getMethod("setFocused", javafx.stage.Window.class, boolean.class)
                    .invoke(null, ui.frame.ground.getScene().getWindow(), on);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * A box held down with the mouse while the next month's reform lands (REV-CUR1 delta 6, 3), a digit typed before the release, then
     * let go and Enter pressed: what the box says once the digit is in, and what it says after Enter. Null with no box.
     */
    public String[] editAcrossReform(java.util.function.Supplier<TextField> box) throws Exception {
        TextField[] at = {null};
        List<Node> stood = new ArrayList<>();
        boolean[] holds = {false};
        int from = fx(() -> {
            at[0] = box.get();
            if (at[0] != null) {
                holds[0] = holdsClock(at[0]);
                javafx.event.Event.fireEvent(at[0], hand(at[0], javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
                at[0].requestFocus();
                at[0].end();
                stood.addAll(stoodIn(at[0]));
            }
            return ui.game.moneyEpoch();
        });
        if (at[0] == null) return null;
        crossReform(from, holds[0]);
        String typed = fx(() -> {
            Node f = ui.frame.ground.getScene().getFocusOwner();
            Node to = f != null ? f : scene();
            javafx.event.Event.fireEvent(to, new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "5", "5", javafx.scene.input.KeyCode.DIGIT5, false, false, false, false));
            javafx.event.Event.fireEvent(to, new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_TYPED, "5", "", javafx.scene.input.KeyCode.UNDEFINED, false, false, false, false));
            javafx.event.Event.fireEvent(to, new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_RELEASED, "5", "5", javafx.scene.input.KeyCode.DIGIT5, false, false, false, false));
            String now = box.get() == null ? null : box.get().getText();
            release(at[0], stood, true);
            key(javafx.scene.input.KeyEvent.KEY_PRESSED, javafx.scene.input.KeyCode.ENTER);
            key(javafx.scene.input.KeyEvent.KEY_RELEASED, javafx.scene.input.KeyCode.ENTER);
            ui.clockRunning = false;
            return now;
        });
        settle();
        return new String[] { typed, fx(() -> box.get() == null ? null : box.get().getText()) };
    }

    /** `words` put in a box as typing puts them, the focus on it, no Enter: what it says then. */
    public String put(java.util.function.Supplier<TextField> box, String words) throws Exception {
        return fx(() -> {
            TextField f = box.get();
            if (f == null) return null;
            f.requestFocus();
            f.setText(words);
            f.end();
            return f.getText();
        });
    }

    private static void digit(Node at, javafx.event.EventType<javafx.scene.input.KeyEvent> type) {
        boolean typed = type == javafx.scene.input.KeyEvent.KEY_TYPED;
        javafx.event.Event.fireEvent(at, new javafx.scene.input.KeyEvent(type, "5", typed ? "" : "5",
                typed ? javafx.scene.input.KeyCode.UNDEFINED : javafx.scene.input.KeyCode.DIGIT5, false, false, false, false));
    }

    /**
     * A digit key pressed in a box and held while the next month's reform lands, its repeats coming after, then let go (REV-CUR1 delta
     * 6, A): what the box says as the reform drew it, and after the repeats. Null with no box.
     */
    public String[] heldKeyAcrossReform(java.util.function.Supplier<TextField> box) throws Exception {
        TextField[] at = {null};
        int from = fx(() -> {
            at[0] = box.get();
            if (at[0] == null) return -1;
            at[0].requestFocus();
            at[0].end();
            digit(at[0], javafx.scene.input.KeyEvent.KEY_PRESSED);
            digit(at[0], javafx.scene.input.KeyEvent.KEY_TYPED);
            return ui.game.moneyEpoch();
        });
        if (at[0] == null) return null;
        crossReform(from, false);
        String[] out = fx(() -> {
            Node f = ui.frame.ground.getScene().getFocusOwner();
            Node to = f != null ? f : at[0];
            String drawn = box.get() == null ? null : box.get().getText();
            for (int i = 0; i < 2; i++) {
                digit(to, javafx.scene.input.KeyEvent.KEY_PRESSED);
                digit(to, javafx.scene.input.KeyEvent.KEY_TYPED);
            }
            digit(to, javafx.scene.input.KeyEvent.KEY_RELEASED);
            ui.clockRunning = false;
            return new String[] { drawn, box.get() == null ? null : box.get().getText() };
        });
        settle();
        return out;
    }

    /**
     * Policy's wage floor dial clicked with the other button alone on its track, far from its thumb (REV-CUR1 delta 6, 1): whether a
     * floor stands staged after, and whether the thumb moved; null with no dial.
     */
    public boolean[] rightClickFloor() throws Exception {
        act(() -> { ui.policyScreen.open(PolicyScreen.WAGES, PolicyScreen.FLOOR_PAGE); ui.redraw(); });
        boolean[] out = fx(() -> {
            javafx.scene.control.Slider[] s = {null};
            FrameBench.walk(scene(), n -> { if (s[0] == null && n instanceof javafx.scene.control.Slider k && PagePictures.shown(k)) s[0] = k; });
            if (s[0] == null) return null;
            Node track = s[0].lookup(".track");
            Node to = track != null ? track : s[0];
            double was = s[0].getValue();
            javafx.geometry.Bounds b = to.getLayoutBounds();
            boolean low = s[0].getValue() - s[0].getMin() < (s[0].getMax() - s[0].getMin()) / 2;
            javafx.geometry.Point2D at = to.localToScene(b.getMinX() + (low ? .9 : .1) * b.getWidth(), b.getCenterY());
            for (javafx.event.EventType<javafx.scene.input.MouseEvent> t : List.of(javafx.scene.input.MouseEvent.MOUSE_PRESSED,
                    javafx.scene.input.MouseEvent.MOUSE_RELEASED, javafx.scene.input.MouseEvent.MOUSE_CLICKED)) {
                javafx.event.Event.fireEvent(to, new javafx.scene.input.MouseEvent(t, at.getX(), at.getY(), 0, 0, javafx.scene.input.MouseButton.SECONDARY, 1,
                        false, false, false, false, false, false, t == javafx.scene.input.MouseEvent.MOUSE_PRESSED, true, t == javafx.scene.input.MouseEvent.MOUSE_RELEASED, true, null));
            }
            return new boolean[] { false, s[0].getValue() != was };
        });
        settle();
        if (out != null) out[0] = fx(() -> ui.policyScreen.isStaged("floor"));
        return out;
    }

    /** Borrow's amount box on the page, and the buyback's face box. */
    public TextField borrowBox() { return field(On.PANEL); }
    public TextField faceField() { return ui.financesScreen.closeFaceField; }

    /** What every Buy back on show says, and "(held)" where it is disabled: what a fixture saw. */
    public java.util.List<String> buyBackSays() throws Exception {
        return fx(() -> {
            java.util.List<String> out = new java.util.ArrayList<>();
            for (Node r : roots()) if (r != null) FrameBench.walk(r, n -> {
                if (n instanceof Button b && b.getText() != null && b.getText().startsWith("Buy back") && PagePictures.shown(n)) out.add(b.getText() + (b.isDisabled() ? " (held)" : ""));
            });
            return out;
        });
    }

    /** What every action button on show says, its look first: what a fixture saw. */
    public java.util.List<String> goWords() throws Exception {
        return fx(() -> {
            java.util.List<String> out = new java.util.ArrayList<>();
            for (Node r : roots()) if (r != null) FrameBench.walk(r, n -> {
                if (n instanceof Pieces.ActionButton b && b.press() != null && PagePictures.shown(n)) out.add(b.press().look() + " " + b.press().main());
            });
            return out;
        });
    }

    /** Whether a live action button on show begins with these words. */
    public boolean goShown(String start) throws Exception { return fx(() -> first(null, n -> goSays(n, start)) != null); }

    private static boolean borrowButton(Node n) {
        return n instanceof Button b && b.getText() != null && (b.getText().startsWith("Borrow ") || b.getText().startsWith("Sell what the bids cover"));
    }
    private static boolean goSays(Node n, String start) {
        return n instanceof Pieces.ActionButton b && b.press() != null && b.press().look() == Pieces.Look.GO && b.press().main() != null && b.press().main().startsWith(start);
    }
    private static boolean ticketStep(Node n) {
        return n instanceof Labeled l && n.getOnMouseClicked() != null && l.getText() != null && l.getText().startsWith("+") && !l.getText().endsWith("devalue");
    }

    /** The fund's transfer ("Rules & cash") with this much asked: its Pay in and Draw out on show. */
    public void fundTransfer(double ask) throws Exception {
        act(() -> {
            ui.financesScreen.fundScreen.go("Rules & cash");
            ui.financesScreen.fundAsk = ui.game.draft(ask);
            ui.redraw();
        });
    }

    /** The fund's loans from the bank, this much on the ticket. */
    public void fundLoans(double amount) throws Exception {
        act(() -> {
            ui.financesScreen.open(FundScreen.AREA, null, null);
            ui.financesScreen.fundScreen.openSecurity(ham.citybuildersim.FundLedger.PACKAGES_KEY);
            ui.financesScreen.fundScreen.loansAmount = ui.game.draft(amount);
            ui.redraw();
        });
    }

    /** Trade's exchange buying this much of the vault's money. */
    public void exchange(double amount) throws Exception {
        act(() -> {
            TradeScreen t = ui.tradeScreen;
            t.tradeBuying = true;
            t.tradeMoney = null;
            t.tradeExchange = ui.game.draft(amount);
            t.open(TradeScreen.VAULT, TradeScreen.EXCHANGE_CARD);
            ui.redraw();
        });
    }

    /** The central bank's dials, the currency reform's factor picked. */
    public void reformPicked(double factor) throws Exception {
        act(() -> {
            ui.bankScreen.openCentral(CentralBankScreen.DIALS);
            ui.policyScreen.stage("reform", factor);
            ui.redraw();
        });
    }

    /** Whether a wage floor stands staged on Policy. */
    public boolean floorStaged() throws Exception { return fx(() -> ui.policyScreen.isStaged("floor")); }

    /** Policy's currency page with the peg staged a step weaker than it stands: the foot's apply button on show. */
    public void pegFoot() throws Exception {
        double want = fx(() -> ui.game.getForeignAccounts().getPegPerAnchor() * (1 + PolicyScreen.PEG_STEP));
        act(() -> {
            ui.policyScreen.open(PolicyScreen.MONEY, PolicyScreen.CURRENCY_PAGE);
            ui.policyScreen.stage(PolicyScreen.XR_PEG, want);
            ui.redraw();
        });
    }

    /** The fund's order ticket on a security, buying by amount, with this much asked. */
    public void fundTicketAt(String key, double figure) throws Exception { fundTicket(key, figure, true, false); }

    /** Whether the vault's step to cover is on show. */
    public boolean vaultStepShown() throws Exception { return fx(() -> first(null, BorrowBench::vaultStep) != null); }

    /** Trade's vault page, where the steps to cover are. */
    public void vaultPage() throws Exception { act(() -> { ui.tradeScreen.open(TradeScreen.VAULT); ui.redraw(); }); }

    /** The fund's ticket on a security, buying by amount, by amount or by quantity, at its first press or at its review: whether its button is on show. */
    public boolean fundTicket(String key, double figure, boolean byAmount, boolean review) throws Exception {
        act(() -> {
            ui.financesScreen.open(FundScreen.AREA, null, null);
            FundScreen f = ui.financesScreen.fundScreen;
            f.openSecurity(key);
            f.buy = true;
            f.byAmount = byAmount;
            f.amount = ui.game.draft(figure);
            f.review = review;
            ui.redraw();
        });
        return fx(() -> first(null, BorrowBench::ticketPress) != null);
    }

    /** The fund ticket's button pressed as a click presses it, whatever it says: whether it was on show. */
    public boolean pressTicket() throws Exception { return pressOn(null, BorrowBench::ticketPress); }

    /** What the fund ticket's button says now, or null. */
    public String ticketSays() throws Exception {
        return fx(() -> { Node n = first(null, BorrowBench::ticketPress); return n == null ? null : ((Pieces.ActionButton) n).press().main(); });
    }

    private static boolean ticketPress(Node n) {
        if (!(n instanceof Pieces.ActionButton b) || b.press() == null || b.press().main() == null) return false;
        String m = b.press().main();
        return m.startsWith("Place it:") || m.startsWith("Review:") || m.equals("Choose an amount") || m.startsWith("The fund's free cash is");
    }

    /** Whether the fund's order is at its review. */
    public boolean fundReview() throws Exception { return fx(() -> ui.financesScreen.fundScreen.review); }

    /** Policy's wage floor page opened and drawn. */
    public void floorPage() throws Exception { act(() -> { ui.policyScreen.open(PolicyScreen.WAGES, PolicyScreen.FLOOR_PAGE); ui.redraw(); }); }

    /** The first dial on show: on the floor's page, its dial. */
    private Node firstDial() {
        Node[] s = {null};
        FrameBench.walk(scene(), n -> { if (s[0] == null && n instanceof javafx.scene.control.Slider && PagePictures.shown(n)) s[0] = n; });
        return s[0];
    }

    /** The floor's dial dragged two steps and let go as the hand does, no reform under it (pressAfresh()): whether a floor stands staged. */
    public boolean stageFloor() throws Exception {
        floorPage();
        lastFind = this::firstDial;
        return pressAfresh() && floorStaged();
    }

    /**
     * The floor's dial given the focus, `code` pressed on it and held while the next month's reform lands, then let go (REV-CUR1 delta 6,
     * A: a key held on a control is input in flight): the epochs at the press and once the reform crossed under it, and 1 if a floor
     * stands staged after the release; null with no dial.
     */
    public int[] keyHeldOnFloorAcrossReform(javafx.scene.input.KeyCode code) throws Exception {
        floorPage();
        lastFind = this::firstDial;
        Node[] at = {null};
        int from = fx(() -> {
            at[0] = firstDial();
            if (at[0] == null) return -1;
            at[0].requestFocus();
            javafx.event.Event.fireEvent(at[0], new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
            return ui.game.moneyEpoch();
        });
        if (at[0] == null) return null;
        int crossed = crossReform(from, false);
        act(() -> javafx.event.Event.fireEvent(at[0], new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_RELEASED, "", "", code, false, false, false, false)));
        return new int[] { from, crossed, floorStaged() ? 1 : 0 };
    }

    /**
     * Policy's wage floor dial pressed, dragged two steps and held while the next month's reform lands, then let go in the way holding()
     * says (REV-CUR1 delta 4, 6; delta 5, 6: in KEYS the clock's speed changed mid-drag, its arrow let go on the dial; in SPACE and KEYS
     * Space pressed and let go before the thumb is, the page drawn again under the hand): the epochs at the press and once the reform crossed under the
     * hand, and 1 if a floor stands staged; null with no dial.
     */
    public int[] holdFloorAcrossReform() throws Exception {
        javafx.scene.control.Slider[] at = {null};
        act(() -> { ui.policyScreen.open(PolicyScreen.WAGES, PolicyScreen.FLOOR_PAGE); ui.redraw(); });
        List<Node> stood = new ArrayList<>();
        lastFind = () -> {
            Node[] s = {null};
            FrameBench.walk(scene(), n -> { if (s[0] == null && n instanceof javafx.scene.control.Slider && PagePictures.shown(n)) s[0] = n; });
            return s[0];
        };
        int from = fx(() -> {
            at[0] = (javafx.scene.control.Slider) lastFind.get();
            if (at[0] == null) return -1;
            javafx.scene.control.Slider s = at[0];
            javafx.event.Event.fireEvent(s, hand(s, javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
            s.requestFocus();
            stood.addAll(stoodIn(s));
            double by = 2 * s.getBlockIncrement();
            s.setValueChanging(true);
            s.setValue(s.getValue() + by <= s.getMax() ? s.getValue() + by : s.getValue() - by);
            if (holding == Hold.KEYS) arrow();
            return ui.game.moneyEpoch();
        });
        if (at[0] == null) return null;
        int crossed = crossReform(from, false);
        fx(() -> {
            // The hand drags on across the track after the reform: a press taken before it moves no thumb (Kept, THE REFORM).
            Node track = at[0].lookup(".track");
            if (track != null) {
                javafx.geometry.Bounds tb = track.getLayoutBounds();
                boolean low = at[0].getValue() - at[0].getMin() < (at[0].getMax() - at[0].getMin()) / 2;
                javafx.geometry.Point2D far = track.localToScene(tb.getMinX() + (low ? .95 : .05) * tb.getWidth(), tb.getCenterY());
                javafx.event.Event.fireEvent(track, new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_DRAGGED, far.getX(), far.getY(), 0, 0,
                        javafx.scene.input.MouseButton.PRIMARY, 1, false, false, false, false, true, false, false, true, false, true, null));
            }
            beforeRelease(at[0], stood);
            return null;
        });
        settle();   // the hand lets go a moment later
        int to = fx(() -> {
            ui.clockRunning = false;
            at[0].setValueChanging(false);
            release(at[0], stood, false);
            return ui.game.moneyEpoch();
        });
        settle();
        int staged = fx(() -> ui.policyScreen.isStaged("floor") ? 1 : 0);
        // Where the thumb stands once let go, and where a page drawn afresh puts it: one, where they agree.
        double shown = fx(() -> at[0].getValue());
        act(() -> ui.redraw());
        double drawn = fx(() -> lastFind.get() instanceof javafx.scene.control.Slider s ? s.getValue() : Double.NaN);
        return new int[] { from, crossed, staged, Math.abs(shown - drawn) <= 1e-9 * Math.max(1, Math.abs(drawn)) ? 1 : 0 };
    }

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

    /** What the paper of a quote runs, in words: the months its sale says - a line reopened, those it has left -, a bill's in months. */
    public static String runs(Borrowing.Ask a, DebtQuote q) {
        int months = q.auction() == null || q.auction().isEmpty() ? a.months() : q.auction().ask().months();
        String over = months % 12 == 0 ? "" : " " + (months % 12) + (months % 12 == 1 ? " month" : " months");
        if ("Note".equals(a.kind()) || months < 12) return months + (months == 1 ? " month" : " months");
        return months / 12 + (months < 24 ? " year" : " years") + over;
    }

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
                List.of("Borrow " + BorrowScreen.in(a, q.cashReceived()) + " for " + runs(a, q)));
    }

    /** ...and on the ticket. */
    public static List<List<String>> ticketLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e) {
        return List.of(
                List.of(FinancesScreen.pct3(q.marketRate()), "a year · you receive", BorrowScreen.in(a, q.cashReceived())),
                q.monthlyInterest() > 0 ? List.of("each month", BorrowScreen.in(a, q.monthlyInterest())) : List.of("no coupon: the cost is the discount"),
                List.of("interest in all", BorrowScreen.in(a, q.totalCost())),
                List.of("debt to GDP", BorrowScreen.ratio(e, e.ratioBefore()) + " → " + BorrowScreen.ratio(e, e.ratioAfter())),
                List.of("rating", e.ratingBefore() + " → " + e.ratingAfter()),
                List.of("Borrow " + BorrowScreen.in(a, q.cashReceived()) + " for " + runs(a, q)));
    }

    /**
     * `n` of `t` bought as the Build page's go places a run (BuildScreen.placeInTurn(), its receipt noted), in the gesture's money: each
     * receipt's total in today's money as the card reads it, newest first.
     */
    public List<Double> buyWithReceipt(ham.citybuildersim.BuildingsTemplate t, long n) throws Exception {
        fx(() -> {
            ui.buildScreen.placeInTurn(java.util.Map.of(t, n), new BuildScreen.RunFrom("Build", java.util.EnumSet.noneOf(ham.citybuildersim.BuildingType.class), false));
            return null;
        });
        return receiptTotals();   // its own wait on the FX thread, outside the one above
    }

    /** The receipts' totals in today's money, newest first, as the card reads them. */
    public List<Double> receiptTotals() throws Exception {
        return fx(() -> {
            List<Double> out = new ArrayList<>();
            for (BuildScreen.Receipt r : ui.buildScreen.receipts) out.add(ui.buildScreen.paidToday(r)[0]);
            return out;
        });
    }

    /** The stage put away. */
    public void shut() throws Exception { frame.shut(); }
}
