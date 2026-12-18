package ham.citybuildersim.ui;

import ham.citybuildersim.Auction;
import ham.citybuildersim.Borrowing;
import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.BuildingType;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.DebtQuote;
import ham.citybuildersim.GapFunding;
import ham.citybuildersim.Game;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Labeled;
import javafx.scene.input.MouseEvent;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Predicate;

/**
 * The two funding pages in the game's own window, for FundingPageCheck (UX16): Build's page, which every short run opens, and the land
 * office's, which every short purchase does - read as the player reads them (the words on show) and pressed as the player presses them (the
 * cards' buttons, the term dropdowns' chips, the door to the borrow screen).
 *
 * <p>WHY. GapFundingCheck proves the model behind the pages; nothing proved that the cards are drawn from it, or that a button books what
 * its card shows. This is FrameBench's window with the pages' own handles: what each screen computes for a card (BuildScreen.runOffers(),
 * LandScreen.offers() and cardOffers()), where it opens (placeRun(), buyOrFund()), the terms it holds, and the words of the sheet.
 */
public final class FundingBench {

    /** The buttons a funding page carries, in the order they stand on it: the bond's card, the bill's, the overdraft's, and "only what the cash covers". */
    public enum Press { BOND, BILL, OVERDRAFT, CASH }

    /** One paper card as its screen computes it: its way and term, its name, quote, rate line, ending and the button's words. */
    public record Card(GapFunding.Way way, int term, String name, DebtQuote quote, String rate, String ending, String button) { }

    /** One action button as it stands on the page: its words, the line under them, and whether it is held (no press does anything). */
    public record Look(String main, String sub, boolean held) { }

    /** The window the pages stand in. */
    public final FrameBench frame;
    private final UserInterface ui;

    public FundingBench(Game g) throws Exception {
        frame = new FrameBench(g);
        ui = frame.ui;
    }

    private static <T> T fx(Callable<T> c) throws Exception { return FollowBench.fx(c); }

    /** Three pulses and their layout: enough for a page to be drawn again, the window's own arrival left out (FrameBench.act()). */
    private void settle() throws Exception {
        for (int i = 0; i < 3; i++) {
            Thread.sleep(40);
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

    /* ----- the city, changed by the model's own hand ----- */

    /** The city changed on the FX thread, and the page on show drawn again as a month's redraw draws it. */
    public void change(Runnable r) throws Exception { act(() -> { r.run(); ui.redraw(); }); }

    /** ...and what the work returns. */
    public <T> T on(Callable<T> work) throws Exception {
        Object[] got = {null};
        act(() -> {
            try { got[0] = work.call(); } catch (RuntimeException e) { throw e; } catch (Exception e) { throw new IllegalStateException(e); }
            ui.redraw();
        });
        @SuppressWarnings("unchecked") T t = (T) got[0];
        return t;
    }

    /** The page on show drawn again, as the clock does after a month. */
    public void redraw() throws Exception { act(() -> ui.redraw()); }

    /** The screen on show (UserInterface.currentScreen). */
    public String screen() throws Exception { return frame.screen(); }

    /* ----- Build's page ----- */

    /** Where a run of this building is placed from, as its card's Build places it (`cards`) or as the order bar and the console do (not). */
    private static BuildScreen.RunFrom from(BuildingsTemplate t, boolean cards) {
        BuildAdvice.Category c = BuildAdvice.categoryOf(t);
        return new BuildScreen.RunFrom(c == null ? BuildAdvice.OVERVIEW : c.name(), c == null ? EnumSet.noneOf(BuildingType.class) : c.types(), cards);
    }

    /** A run placed as a press places it (BuildScreen.placeRun()): short, the funding page opens at today's terms and nothing is placed; true when every order was. */
    public boolean place(Map<BuildingsTemplate, Long> run, BuildingsTemplate first, boolean cards) throws Exception {
        boolean[] placed = {false};
        act(() -> placed[0] = ui.buildScreen.placeRun(run, from(first, cards)));
        return placed[0];
    }

    /** Build's page of `t`'s category with no card picked: its foot says what limits a build, and offers the best plot ("Buy the best: ...", BuildScreen.idle()). */
    public void buildIdle(BuildingsTemplate t) throws Exception {
        act(() -> {
            ui.buildScreen.panel.picked = null;
            ui.buildScreen.openCategory(BuildAdvice.categoryOf(t).name());
        });
    }

    /** The count typed on a building's card (BuildScreen.orderQty), as the player's stepper leaves it. */
    public void order(String name, long n) throws Exception { act(() -> ui.buildScreen.orderQty.put(name, n)); }

    /** ...what it is now: 0 for none. */
    public long ordered(String name) throws Exception { return fx(() -> ui.buildScreen.orderQty.getOrDefault(name, 0L)); }

    /** The two paper cards the page offers for the run, as the screen computes them now (BuildScreen.runOffers()): the bond's first, then the bill's. */
    public List<Card> buildCards(Map<BuildingsTemplate, Long> run, BuildingsTemplate first) throws Exception {
        return fx(() -> {
            List<Card> out = new ArrayList<>();
            for (BuildScreen.RunOffer o : ui.buildScreen.runOffers(run, from(first, true))) {
                out.add(new Card(o.way(), o.term(), o.name(), o.quote(), o.rate(), o.ending(), o.action().main()));
            }
            return out;
        });
    }

    /** The overdraft card's quote, as the screen computes it (BuildScreen.runOverdraft()). */
    public GapFunding.Quote buildOverdraft(Map<BuildingsTemplate, Long> run) throws Exception { return fx(() -> ui.buildScreen.runOverdraft(run)); }

    /** What "only what the cash covers" says for the run cut to `covered` (BuildScreen.coveredWords()). */
    public String coveredWords(Map<BuildingsTemplate, Long> run, Map<BuildingsTemplate, Long> covered) throws Exception {
        return fx(() -> ui.buildScreen.coveredWords(run, covered));
    }

    /** The cap the page's previews are quoted at (BuildScreen.fundingCap()). */
    public Auction.Cap buildCap() throws Exception { return fx(() -> ui.buildScreen.fundingCap()); }

    /** The terms the page holds: the bill's months and the bond's years. */
    public int[] buildTerms() throws Exception { return fx(() -> new int[] {ui.buildScreen.fundBillMonths, ui.buildScreen.fundBondYears}); }

    /** Which paper card's dropdown is unfolded on Build's page; null for neither. */
    public GapFunding.Way buildOpen() throws Exception { return fx(() -> ui.buildScreen.fundTermOpen); }

    /* ----- the land office's page ----- */

    /** The plots bought as the map's card's Buy buys them (LandScreen.buyOrFund()), from the land office: short, the funding page opens at today's terms and nothing is bought. */
    public void openLand(List<Integer> ids) throws Exception {
        act(() -> {
            ui.landScreen.showLandMenu();
            ui.landScreen.buyOrFund(ids);
        });
    }

    /** The loans the funding page offers for the plots, as the screen computes them now (LandScreen.offers()): the bond's first, then the bill's. */
    public List<Card> landCards(List<Integer> ids) throws Exception { return fx(() -> cards(ui.landScreen.offers(ids))); }

    /** The loans the map's card offers (LandScreen.cardOffers()): the same two, at today's terms whatever the page's dropdowns say. */
    public List<Card> mapCards(List<Integer> ids) throws Exception { return fx(() -> cards(ui.landScreen.cardOffers(ids))); }

    private static List<Card> cards(List<LandScreen.Offer> offers) {
        List<Card> out = new ArrayList<>();
        for (LandScreen.Offer o : offers) out.add(new Card(o.way(), o.term(), o.name(), o.quote(), o.rate(), o.ending(), o.action().main()));
        return out;
    }

    /** The overdraft card's quote for the plots, as the screen computes it (LandScreen.overdraft()). */
    public GapFunding.Quote landOverdraft(List<Integer> ids) throws Exception { return fx(() -> ui.landScreen.overdraft(ids)); }

    /** The terms the land page holds: the bill's months and the bond's years. */
    public int[] landTerms() throws Exception { return fx(() -> new int[] {ui.landScreen.landBillMonths, ui.landScreen.landBondYears}); }

    /** Which paper card's dropdown is unfolded on the land page; null for neither. */
    public GapFunding.Way landOpen() throws Exception { return fx(() -> ui.landScreen.landTermOpen); }

    /** The plots whose funding is unfolded on the land office's page (LandScreen.fundingIds); null when none is. */
    public List<Integer> landFunding() throws Exception { return fx(() -> ui.landScreen.fundingIds); }

    /* ----- what is on show ----- */

    /** The style of the first line on the sheet that says exactly `text`, null when none does (WGB1: the offer card's credit line's colour). */
    public String styleOf(String text) throws Exception {
        return fx(() -> {
            String[] at = {null};
            FrameBench.walk(ui.frame.sheet, k -> {
                if (at[0] == null && k instanceof Labeled l && text.equals(l.getText()) && PagePictures.shown(k)) at[0] = String.valueOf(l.getStyle());
            });
            return at[0];
        });
    }

    /** The words on the sheet, in order. */
    public List<String> says() throws Exception {
        return fx(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(ui.frame.sheet, k -> {
                if (k instanceof Labeled l && l.getText() != null && !l.getText().isEmpty() && PagePictures.shown(k)) out.add(l.getText());
            });
            return out;
        });
    }

    /**
     * Where the funding's buttons stand: on Build's page the whole sheet, on the land office's the funding block unfolded in the plot's row (UX21 S7b: the office
     * carries the Buy buttons of its rows too, which the funding page did not), found as the parent of the Cancel that folds it.
     */
    private Node fundingRoot() {
        if (!"showLandMenu".equals(ui.currentScreen)) return ui.frame.sheet;
        Node[] at = {null};
        FrameBench.walk(ui.frame.sheet, k -> {
            if (at[0] != null || !(k instanceof Button b) || !"Cancel".equals(b.getText()) || !PagePictures.shown(k) || b.getParent() == null) return;
            boolean[] ways = {false};
            FrameBench.walk(b.getParent(), n -> { if (n instanceof Labeled l && l.getText() != null && l.getText().startsWith("WAYS TO PAY")) ways[0] = true; });
            if (ways[0]) at[0] = b.getParent();
        });
        return at[0] == null ? ui.frame.sheet : at[0];
    }

    private List<Pieces.ActionButton> actionButtons() {
        List<Pieces.ActionButton> out = new ArrayList<>();
        FrameBench.walk(fundingRoot(), k -> { if (k instanceof Pieces.ActionButton a && PagePictures.shown(k)) out.add(a); });
        return out;
    }

    /** Every action button on the page, in the order they stand. */
    public List<Look> buttons() throws Exception {
        return fx(() -> {
            List<Look> out = new ArrayList<>();
            for (Pieces.ActionButton a : actionButtons()) out.add(new Look(a.press().main(), a.press().sub(), a.press().look() == Pieces.Look.HELD));
            return out;
        });
    }

    /* ----- the hand ----- */

    /** A button pressed as a click presses it: the press and the release through the scene's filters, then the click. A held button does nothing. */
    public void press(Press which) throws Exception {
        act(() -> {
            List<Pieces.ActionButton> all = actionButtons();
            if (all.size() <= which.ordinal()) throw new IllegalStateException("no " + which + " button among " + all.size());
            Node b = all.get(which.ordinal());
            for (javafx.event.EventType<MouseEvent> type : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED)) {
                Event.fireEvent(b, FrameBench.mouse(b, type, type == MouseEvent.MOUSE_PRESSED));
            }
        });
    }

    /** What carries these words pressed as the mouse presses it: the node on the sheet that says them and has a hand, or stands on one. */
    public void door(String says) throws Exception {
        act(() -> {
            Node[] at = {null};
            FrameBench.walk(ui.frame.sheet, k -> {
                if (at[0] != null || !(k instanceof Labeled l) || !says.equals(l.getText()) || !PagePictures.shown(k)) return;
                Node n = k;
                while (n != null && n != ui.frame.sheet && n.getOnMouseClicked() == null) n = n.getParent();
                if (n != null && n != ui.frame.sheet) at[0] = n;
            });
            if (at[0] == null) throw new IllegalArgumentException("nothing to press says " + says);
            FrameBench.click(at[0]);
        });
    }

    private Button chip(Predicate<String> says) {
        Button[] at = {null};
        FrameBench.walk(ui.frame.sheet, k -> {
            if (at[0] == null && k instanceof Button b && b.getText() != null && PagePictures.shown(k) && says.test(b.getText())) at[0] = b;
        });
        return at[0];
    }

    /** The dropdown on this card's chip: its caption, "6 months" or "20 years". */
    public static String termWords(GapFunding.Way way, int term) { return term + (way == GapFunding.Way.BILL ? " months" : " years"); }

    /** The card's term dropdown unfolded, as a press on its chip unfolds it (a press on it folds it again). */
    public void unfold(GapFunding.Way way) throws Exception {
        String unit = termWords(way, 0).substring(1);
        act(() -> {
            Button b = chip(t -> (t.endsWith(" ▾") || t.endsWith(" ▴")) && t.contains(unit));
            if (b == null) throw new IllegalStateException("no dropdown for " + way);
            b.fire();
        });
    }

    /** A term picked in the card's dropdown, through the chips the player presses: unfold it, then press the term. */
    public void pick(GapFunding.Way way, int term) throws Exception {
        unfold(way);
        String name = termWords(way, term);
        act(() -> {
            Button b = chip(t -> t.equals(name));
            if (b == null) throw new IllegalStateException("no term " + name + " on the unfolded dropdown");
            b.fire();
        });
    }

    /* ----- a press drawn before a reform (REV-CUR1 delta 4, 1 and 2) ----- */

    /** What Build's card of that way runs when pressed, as the page works it out now (its issue, then the build), for a release later. */
    public Runnable buildAction(Map<BuildingsTemplate, Long> run, BuildingsTemplate first, GapFunding.Way way) throws Exception {
        return fx(() -> {
            for (BuildScreen.RunOffer o : ui.buildScreen.runOffers(run, from(first, true))) if (o.way() == way) return o.issue();
            return null;
        });
    }

    /** ...the land office's card of that way, or the map's (LandScreen.cardOffers(): what MapView's Buy on a loan runs). */
    public Runnable landAction(List<Integer> ids, GapFunding.Way way, boolean map) throws Exception {
        return fx(() -> {
            for (LandScreen.Offer o : map ? ui.landScreen.cardOffers(ids) : ui.landScreen.offers(ids)) if (o.way() == way) return o.issue();
            return null;
        });
    }

    /** The land office's dollar bond (or note) paid from the vault, as the page works it out now: what its press runs, or null where it is not offered. */
    public Runnable landDollarAction(List<Integer> ids, boolean bond) throws Exception {
        return fx(() -> {
            for (LandScreen.Offer o : ui.landScreen.offers(ids)) if (o.way() == null && o.name().contains(bond ? "dollar bond" : "dollar note")) return o.issue();
            return null;
        });
    }

    /** What carries these words does when clicked, as drawn now: the handler itself, so a page drawn again before the release does not renew it. */
    public Runnable doorAction(String says) throws Exception {
        return fx(() -> {
            Node[] at = {null};
            FrameBench.walk(ui.frame.sheet, k -> {
                if (at[0] != null || !(k instanceof Labeled l) || !says.equals(l.getText()) || !PagePictures.shown(k)) return;
                Node n = k;
                while (n != null && n != ui.frame.sheet && n.getOnMouseClicked() == null) n = n.getParent();
                if (n != null && n != ui.frame.sheet) at[0] = n;
            });
            if (at[0] == null) return null;
            Node n = at[0];
            javafx.event.EventHandler<? super MouseEvent> h = n.getOnMouseClicked();
            return () -> h.handle(FrameBench.mouse(n, MouseEvent.MOUSE_CLICKED, false));
        });
    }

    /** A press kept from an earlier draw let go now, as the hand lets go of it. */
    public void letGo(Runnable press) throws Exception { act(press); }

    /* ----- a press held across a reform, and the map's own controls (REV-CUR1 delta 5) ----- */

    private MapView map() { return ui.landScreen.mapView(); }

    private Node root() { return ui.frame.ground.getScene().getRoot(); }

    /** The first node on show in the window that answers. */
    private Node first(Predicate<Node> which) {
        Node[] at = {null};
        FrameBench.walk(root(), k -> { if (at[0] == null && PagePictures.shown(k) && which.test(k)) at[0] = k; });
        return at[0];
    }

    /** A live action button whose words carry each of these: a paper card's, as its card says them; the map card's bond, "Issue a" and "and buy". */
    public static Predicate<Node> paper(String... words) {
        return n -> n instanceof Pieces.ActionButton a && a.press() != null && a.press().look() != Pieces.Look.HELD && a.press().main() != null
                && java.util.Arrays.stream(words).allMatch(a.press().main()::contains);
    }

    /** A label with a hand on the map's head or its card whose words start so: "Select every offer", "Fit", "Back to the land office". */
    public static Predicate<Node> chipSays(String start) {
        return n -> n instanceof Labeled l && n.getOnMouseClicked() != null && l.getText() != null && l.getText().startsWith(start);
    }

    /** The node pressed as the pointer presses it, the focus to it where it takes focus (else off any box); in KEYS an arrow then pressed and let go at the focus. */
    private void down(Node n, BorrowBench.Hold way) {
        if (way == BorrowBench.Hold.RIGHT) {   // the other button alone (REV-CUR1 delta 7, 1)
            BorrowBench.handButton = javafx.scene.input.MouseButton.SECONDARY;
            try { Event.fireEvent(n, BorrowBench.hand(n, MouseEvent.MOUSE_PRESSED, true)); } finally { BorrowBench.handButton = javafx.scene.input.MouseButton.PRIMARY; }
        } else {
            Event.fireEvent(n, FrameBench.mouse(n, MouseEvent.MOUSE_PRESSED, true));
        }
        if (n.isFocusTraversable()) n.requestFocus();
        else root().requestFocus();
        if (way == BorrowBench.Hold.KEYS) {
            key(javafx.scene.input.KeyEvent.KEY_PRESSED, javafx.scene.input.KeyCode.RIGHT);
            key(javafx.scene.input.KeyEvent.KEY_RELEASED, javafx.scene.input.KeyCode.RIGHT);
        }
    }

    private void key(javafx.event.EventType<javafx.scene.input.KeyEvent> type, javafx.scene.input.KeyCode code) {
        Node f = ui.frame.ground.getScene().getFocusOwner();
        String ch = code == javafx.scene.input.KeyCode.SPACE ? " " : "";
        Event.fireEvent(f != null ? f : root(), new javafx.scene.input.KeyEvent(type, ch, ch, code, false, false, false, false));
    }

    /**
     * The first node on show that answers held while `reform` lands (the window drawn again after it, as a month draws it), then let go
     * as holding says: the mouse alone; Space pressed and let go with the hand still down (the clock stopped, the page drawn again under
     * it); an arrow pressed and let go mid-hold, then Space. Null where nothing answers, else the money's epoch at the press, once the reform
     * landed under the hand, and at the release.
     */
    public int[] hold(BorrowBench.Hold way, Predicate<Node> which, Runnable reform) throws Exception { return hold(way, which, reform, null); }

    /** ...with `whileHeld` run on the FX thread as the hand is about to let go: what the page and the inbox say with the press still down. */
    public int[] hold(BorrowBench.Hold way, Predicate<Node> which, Runnable reform, Runnable whileHeld) throws Exception {
        Node[] at = {null};
        List<Node> stood = new ArrayList<>();
        int from = fx(() -> {
            at[0] = first(which);
            if (at[0] != null) {
                down(at[0], way);
                stood.addAll(BorrowBench.stoodIn(at[0]));
            }
            return ui.game.moneyEpoch();
        });
        if (at[0] == null) return null;
        act(() -> {
            reform.run();
            ui.redraw();
        });
        int crossed = fx(() -> ui.game.moneyEpoch());   // the reform's, not the release's: a press that runs moves the epoch itself
        fx(() -> {
            if (way != BorrowBench.Hold.MOUSE && way != BorrowBench.Hold.RIGHT) {
                ui.clockRunning = true;   // as it ran when the month's reform landed: Space stops it
                key(javafx.scene.input.KeyEvent.KEY_PRESSED, javafx.scene.input.KeyCode.SPACE);
                key(javafx.scene.input.KeyEvent.KEY_RELEASED, javafx.scene.input.KeyCode.SPACE);
                if (way == BorrowBench.Hold.SECOND) BorrowBench.second(at[0], stood);
            }
            return null;
        });
        settle();   // the hand lets go a moment after its other gestures: what they queued has run by then (Kept.off()'s marks)
        int to = fx(() -> {
            if (whileHeld != null) whileHeld.run();
            if (way == BorrowBench.Hold.RIGHT) BorrowBench.handButton = javafx.scene.input.MouseButton.SECONDARY;
            try {
                BorrowBench.release(at[0], stood, true);   // where JavaFX sends it: the nearest node still on show, if the press's was taken off
            } finally {
                BorrowBench.handButton = javafx.scene.input.MouseButton.PRIMARY;
            }
            ui.clockRunning = false;
            return ui.game.moneyEpoch();
        });
        settle();
        return new int[] { from, crossed, to };
    }

    /** The first node on show that answers pressed afresh (BorrowBench.passes()): whether its press, release and click reach it; null where none is on show. */
    public Boolean passes(Predicate<Node> which) throws Exception {
        Boolean ok = fx(() -> {
            Node n = first(which);
            return n == null ? null : BorrowBench.passes(n);
        });
        settle();
        return ok;
    }

    /** The first node on show that answers pressed as a click presses it, in the money it was drawn in: whether one was on show. */
    public boolean click(Predicate<Node> which) throws Exception {
        boolean[] did = {false};
        act(() -> {
            Node n = first(which);
            if (n == null) return;
            for (javafx.event.EventType<MouseEvent> type : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED)) {
                Event.fireEvent(n, FrameBench.mouse(n, type, type == MouseEvent.MOUSE_PRESSED));
            }
            did[0] = true;
        });
        return did[0];
    }

    /** The land office's tools on the map, as its Expand opens them (MapView.expand()): whether they are on. */
    public boolean mapTools() throws Exception {
        act(() -> {
            ui.landScreen.showLandMenu();
            map().expand();
        });
        return fx(() -> map().landTools());
    }

    /** Whether the land office's tools are on the map. */
    public boolean onMap() throws Exception { return fx(() -> map().landTools()); }

    /** The parcels in the active map pick, empty when nothing is picked (LND1-B). */
    public List<Integer> mapPicks() throws Exception {
        return fx(() -> map().hasPick() ? List.copyOf(map().pickIds()) : List.of());
    }

    /**
     * Clicks the actual rendered largest "Pick it for me" button node in the Land office panel and waits
     * deterministically for draft pricing and ground fields to finish before sampling parcel IDs (REV-LND1-B #23).
     */
    public List<Integer> pickLargestQuick() throws Exception {
        long until = System.currentTimeMillis() + 6_000;
        while (fx(() -> map().quickPicksPending()) && System.currentTimeMillis() < until) Thread.sleep(25);
        boolean clicked = fx(() -> {
            List<Node> btns = new ArrayList<>();
            FrameBench.walk(ui.frame.sheet, n -> {
                if (PagePictures.shown(n) && n instanceof javafx.scene.layout.VBox box && !box.isDisabled()
                        && box.getOnMouseClicked() != null && !box.getChildren().isEmpty()
                        && box.getChildren().get(0) instanceof javafx.scene.control.Labeled l
                        && l.getText() != null && l.getText().startsWith("+")) {
                    btns.add(box);
                }
            });
            if (btns.isEmpty()) return false;
            Node largest = btns.get(btns.size() - 1);
            for (javafx.event.EventType<MouseEvent> type : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED)) {
                Event.fireEvent(largest, FrameBench.mouse(largest, type, type == MouseEvent.MOUSE_PRESSED));
            }
            return true;
        });
        if (!clicked) return List.of();
        boolean ready = false;
        long waitEnd = System.currentTimeMillis() + 6_000;
        while (System.currentTimeMillis() < waitEnd) {
            ready = fx(() -> {
                MapView mv = map();
                if (mv.pickPricing()) return false;
                List<Integer> ids = mv.pickIds();
                return !ids.isEmpty() && mv.pickFields(ids) != null;
            });
            if (ready) break;
            Thread.sleep(25);
        }
        if (!ready) throw new IllegalStateException("Quick-pick draft pricing or fields did not settle within 6s");
        act(() -> {});
        return mapPicks();
    }

    /** Closes the Land office panel back onto plain ground (LND1-B). */
    public void leaveLandOffice() throws Exception { act(() -> ui.frame.showGround()); }

    /** What the panel's Buy / funding buttons say once fields are ready (MWT2). */
    public List<String> mapPresses(long waitMs) throws Exception {
        List<String> out = new ArrayList<>();
        for (long until = System.currentTimeMillis() + waitMs; ; Thread.sleep(40)) {
            out.clear();
            fx(() -> {
                FrameBench.walk(ui.frame.sheet, n -> {
                    if (PagePictures.shown(n) && n instanceof Pieces.ActionButton b && b.press() != null && b.press().main() != null) out.add(b.press().main());
                });
                return null;
            });
            if (!out.isEmpty() || System.currentTimeMillis() > until) return out;
        }
    }

    /** The map's view on the plane, {x, y, scale}; null on the globe. */
    public double[] mapView() throws Exception {
        return fx(() -> {
            ham.citybuildersim.MapFrame f = map().planeFrame();
            return f == null ? null : new double[] { f.centreX(), f.centreY(), f.scale() };
        });
    }

    /** The map's view put on a point at a scale. */
    public void mapLookAt(double x, double y, double scale) throws Exception { act(() -> map().lookAt(x, y, scale)); }

    /* ----- Finances' Borrow page ----- */

    /** The page Finances shows: its area and page, "Borrow / At home". */
    public String financesPage() throws Exception { return fx(() -> ui.financesScreen.financeArea + " / " + ui.financesScreen.financePage); }

    /** The ask the borrow screen holds (BorrowScreen.ask()). */
    public Borrowing.Ask borrowAsk() throws Exception { return fx(() -> ui.financesScreen.borrowScreen.ask()); }

    /** The quote the borrow screen showed at its last draw; null for none. */
    public DebtQuote borrowShown() throws Exception {
        return fx(() -> ui.financesScreen.borrowScreen.shown == null ? null : ui.financesScreen.borrowScreen.shown.quote());
    }

    /** The window's money as the pages write it. */
    public static String money(double thousands) { return Money.money(thousands); }

    public static String pct2(double rate) { return Money.pct2(rate); }

    /** Closes the window: its nodes leave the scene (FrameBench.shut()). */
    public void shut() throws Exception { frame.shut(); }
}
