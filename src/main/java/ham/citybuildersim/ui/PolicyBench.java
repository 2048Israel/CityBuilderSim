package ham.citybuildersim.ui;

import ham.citybuildersim.ChartModel;
import ham.citybuildersim.FloorView;
import ham.citybuildersim.Game;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.Node;
import javafx.scene.control.Labeled;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Policy in the game's own window, for PolicyPagesCheck: each page opened by the screen's own door, a hub tile or a link pressed as a
 * player's hand presses it, what the hub says of the city (its needs and its tiles) as the screen's pure methods give it, and what
 * does not fit on a page in the width it has.
 *
 * <p>WHY. A page fails by being cut, and a figure by saying what the model does not hold: neither throws, and KeptBench, which
 * compares a page with itself, sees neither. The measure of a page is MoneyBench's (its faults(), which this bench holds and does
 * not change), and the window is its FrameBench's, so a Policy page is measured as the Bank's and Trade's are. Every method here
 * is one more door or one more reading of the same window; a later slice that draws another page adds its own.
 */
public final class PolicyBench {

    /** One thing the hub puts to the player, as PolicyScreen.needs() says it: the screen's own record, copied out of the package. */
    public record NeedView(String tone, String figure, String sentence, String line, String area, String dial, String doorArea, String doorPage, boolean row) { }

    /** One area's tile, as PolicyScreen.tiles() says it. */
    public record TileView(String area, String title, String figure, String unit, String line, String more, int badge, String badgeTone) { }

    /** The Bank's bench, held for its measure of a page (faults(), words()): its window is this bench's. */
    public final MoneyBench money;
    public final FrameBench frame;
    private final Game g;

    public PolicyBench(Game g) throws Exception {
        this.g = g;
        money = new MoneyBench(g);
        frame = money.frame;
    }

    /* ----- what the screen lists ----- */

    /** The four taxes' names, profit to property. */
    public static final List<String> TAX_NAMES = List.of(PolicyScreen.TAX_NAMES);

    /** A quarter of a point, the step of every income rate and of a sector's own move off one (PolicyScreen.STEP_INCOME). */
    public static final double STEP_INCOME = PolicyScreen.STEP_INCOME;

    /** The areas the hub has a tile and the head a chip for, in order. */
    public static List<String> areas() { return List.of(PolicyScreen.AREAS); }

    /** The areas reachable only by their old doors. */
    public static List<String> oldDoors() { return List.of(PolicyScreen.OLD_DOORS); }

    /** The pages of an area, in their tabs' order. */
    public static List<String> pagesOf(String area) { return List.of(PolicyScreen.pagesOf(area)); }

    /** Where an old name lands: the area and page, as open() asks. */
    public static String[] homeOf(String area, String page) { return PolicyScreen.homeOf(area, page); }

    /* ----- where the window stands ----- */

    /** Where Policy stands: "hub", "Taxes/Profit", or the screen on show in brackets when it is not Policy's. */
    public String at() throws Exception {
        return FollowBench.fx(() -> {
            PolicyScreen s = frame.ui.policyScreen;
            if (!"showPolicyMenu".equals(frame.ui.currentScreen)) return "(" + frame.ui.currentScreen + ")";
            return s.policyArea == null ? "hub" : s.policyArea + "/" + s.policyPage;
        });
    }

    /** Whether an old door's names are set on The dials now (UX22: Money's policy rate, its reform, and Money with no page): open() lands there, on no Policy page. */
    public static boolean onTheDials(String area, String page) { return PolicyScreen.onTheDials(area, page); }

    /** ...and the row of The dials such a name lands on (MoneyBench.RATE or MoneyBench.REFORM). */
    public static String dialsRow(String page) { return PolicyScreen.dialsRow(page); }

    /** Where the Bank tab stands ("central/The dials"), whatever screen is on show: where a door out of Policy to the central bank went. */
    public String bankAt() throws Exception { return money.bankAt(); }

    /**
     * Where the Land office stands, whatever screen is on show (UX21 moved Zoning there from Policy): "Buy ground", or "Zoning/The ground" and
     * "Zoning/zone:Agriculture" on its Zoning tab (the forest law is on the ground's page there). Where a door out of Policy to the ground went.
     */
    public String landAt() throws Exception {
        return FollowBench.fx(() -> {
            LandScreen s = frame.ui.landScreen;
            return !s.zoningTab ? LandScreen.TABS[0] : "Zoning/" + (s.zoningPage == null ? ZoningScreen.THE_GROUND : s.zoningPage);
        });
    }

    /** Whether an old door's area is Zoning, which is the Land office's now (UX21): open() lands there, on no Policy page. */
    public static boolean onTheLand(String area) { return PolicyScreen.ZONING.equals(area); }

    /** Whether the top of a dial's card on The dials stands in the window of the page's scroller: where a door that names the dial lands. */
    public boolean dialInView(String key) throws Exception { return money.dialInView(key); }

    /** Range keys actually installed on the visible slider readings. */
    public List<String> rangeTips() throws Exception {
        return frame.read(() -> {
            List<String> tips = new ArrayList<>();
            walkPage(n -> {
                if (n instanceof Slider && PagePictures.shown(n)
                        && n.getProperties().get("kept.reading") instanceof Labeled reading && PagePictures.shown(reading)) {
                    javafx.scene.control.Tooltip tip = Kept.tipOf(reading);
                    if (tip != null) tips.add(tip.getText());
                }
            });
            return tips;
        });
    }

    /** Where Services stands, its area and page ("Education/After school"), whatever screen is on show: where a door out of Policy went. */
    public String servicesAt() throws Exception {
        return FollowBench.fx(() -> frame.ui.servicesScreen.serviceArea + "/" + frame.ui.servicesScreen.servicePage);
    }

    /** Every word on the page, in order: the panel's, then the cards docked beside it while a page is docked (UX23, slice 18: Who pays, a promise's page). */
    public List<String> words() throws Exception {
        List<String> out = new ArrayList<>(money.words());
        out.addAll(money.dockedWords());
        return out;
    }

    /** Every word in the panel alone: the page under the dock. */
    public List<String> sheetWords() throws Exception { return money.words(); }

    /** Every word of the docked cards, in order; none with nothing docked. */
    public List<String> dockedWords() throws Exception { return money.dockedWords(); }

    /** The page whose cards are docked beside the panel (the dock's own key), or null with none. */
    public String docked() throws Exception { return money.docked(); }

    /** The dock's page keys: Who pays', and a promise's by its page name. */
    public static final String WHO_DOCK = PolicyScreen.WHO_DOCK, PROMISE_DOCK = PolicyScreen.PROMISE_DOCK;

    /** The dock's head, its first words ("Taxes › Who pays"); "" with none docked. */
    public String dockHead() throws Exception {
        return FollowBench.fx(() -> {
            String[] at = {""};
            if (frame.ui.frame.dock.showing()) FrameBench.walk(frame.ui.frame.dock.box, n -> { if (at[0].isEmpty() && n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) at[0] = l.getText(); });
            return at[0];
        });
    }

    /** The dock's × pressed, as a hand presses it; false with none docked. */
    public boolean closeDock() throws Exception {
        boolean[] done = {false};
        act(() -> {
            if (!frame.ui.frame.dock.showing()) return;
            FrameBench.walk(frame.ui.frame.dock.box, n -> {
                if (!done[0] && n instanceof Labeled l && "×".equals(l.getText()) && l.getOnMouseClicked() != null) {
                    done[0] = true;
                    FrameBench.click(l);
                }
            });
        });
        return done[0];
    }

    /** The keys of the list's rows marked open (the promise whose page is docked), top to bottom. */
    public List<String> whomOpen() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (n.getProperties().get(PolicyScreen.WHOM_OF) instanceof String key && Boolean.TRUE.equals(n.getProperties().get(PolicyScreen.WHOM_OPEN)) && PagePictures.shown(n)) out.add(key);
            });
            return out;
        });
    }

    /** Where the dock is scrolled to: {px from the top, its run, its window}; null with none docked. */
    public double[] dockScroll() throws Exception {
        return FollowBench.fx(() -> {
            PageDock dock = frame.ui.frame.dock;
            if (!dock.showing()) return null;
            double run = Math.max(0, dock.box.getHeight() - dock.scroller.getViewportBounds().getHeight());
            return new double[] {dock.scroller.getVvalue() * run, run, dock.scroller.getViewportBounds().getHeight()};
        });
    }

    /** The dock scrolled to a pixel (as the wheel does: its value is a fraction of the run), and laid out. */
    public void dockScrollTo(double px) throws Exception {
        act(() -> {
            PageDock dock = frame.ui.frame.dock;
            double run = Math.max(1, dock.box.getHeight() - dock.scroller.getViewportBounds().getHeight());
            dock.scroller.setVvalue(Math.max(0, Math.min(1, px / run)));
        });
    }

    /** How many nodes are the ones they had across a month played and drawn: {the panel's, those kept, the dock's, those kept}. */
    public int[] monthKeeps() throws Exception {
        java.util.Set<Node> before = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        act(() -> walkPage(before::add));
        act(() -> {
            g.toggleNextMonth();
            frame.ui.redraw();
        });
        int[] out = {0, 0, 0, 0};
        act(() -> {
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                out[0]++;
                if (before.contains(n)) out[1]++;
            });
            if (frame.ui.frame.dock.showing()) FrameBench.walk(frame.ui.frame.dock.box, n -> {
                out[2]++;
                if (before.contains(n)) out[3]++;
            });
        });
        return out;
    }

    /** A label of the docked cards with exactly these words pressed as a hand presses it (the nearest node at or above it with a click of its own); false with none. */
    private boolean pressDockedExact(String words) throws Exception {
        boolean[] done = {false};
        act(() -> {
            if (!frame.ui.frame.dock.showing()) return;
            Node[] at = {null};
            FrameBench.walk(frame.ui.frame.dock.box, n -> { if (at[0] == null && n instanceof Labeled l && words.equals(l.getText()) && PagePictures.shown(n)) at[0] = l; });
            Node n = at[0];
            while (n != null && n.getOnMouseClicked() == null) n = n.getParent();
            if (n == null) return;
            FrameBench.click(n);
            done[0] = true;
        });
        return done[0];
    }

    /** A tab of either text strip on Taxes, including one in the dock. */
    private boolean taxTab(String words) throws Exception {
        boolean[] done = {false};
        act(() -> walkPage(n -> {
            if (!done[0] && n instanceof javafx.scene.control.Button button && words.equals(button.getText())
                    && n.getParent().getProperties().containsKey("policy.tax.tabs")) {
                done[0] = true;
                button.fire();
            }
        }));
        return done[0];
    }

    /** The page's nodes as the player sees it: the panel's sheet, then the cards docked beside it while a page is docked. */
    private void walkPage(java.util.function.Consumer<Node> each) {
        FrameBench.walk(frame.ui.frame.sheet, each);
        if (frame.ui.frame.dock.showing()) FrameBench.walk(frame.ui.frame.dock.box, each);
    }

    /** What is wrong with the page in the width it has: what stands past its side, words cut short, words over words (MoneyBench's own measure). */
    public List<String> faults() throws Exception { return money.faults(); }

    /** ...the same with the page's first long words held to a letter's width: what the fault finder must see. */
    public List<String> faultsNarrowed() throws Exception { return money.faultsNarrowed(); }

    /** The tray's own words and a hair's room either way: two parts closer than this are not taken to lie over each other. */
    private static final double HAIR = 1;

    /**
     * The staged tray on show (Pieces.stagedTray, TXS1-T), in the panel or wide: what of it, or of the page column it stands in,
     * reaches past either side of the sheet ({@link Frame#PANEL_WIDTH} in the panel), which of its words are cut short, and which of
     * its parts lies over another - each of its words, each (i) and icon, each chip, each bar, each button (REV-TXS1-T: the bars and
     * the (i)s were left out, and only the right side was read). "no tray" when none shows. The tray is found by its caption,
     * STAGED, and is the highest box above it that holds no scroller beside it: the page's own, whose content is the page's fit and
     * faults()'s (the window's scroller holds the tray too, so the largest is not the one).
     */
    public List<String> trayFaults() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            Node sheet = frame.ui.frame.sheet;
            Node caption = trayCaption();
            if (caption == null) {
                out.add("no tray");
                return out;
            }
            Node tray = caption;
            javafx.scene.control.ScrollPane sp = null;
            while (tray.getParent() != null && (sp = scrollerBeside(tray.getParent(), caption)) == null) tray = tray.getParent();
            if (sp == null) {
                out.add("no page scroller beside the tray");
                return out;
            }
            final javafx.scene.control.ScrollPane body = sp;
            javafx.scene.Parent column = tray.getParent();
            javafx.geometry.Bounds side = sheet.localToScene(sheet.getLayoutBounds());
            double left = side.getMinX();
            double right = "panel".equals(frame.ui.frame.modeName()) ? left + Frame.PANEL_WIDTH : side.getMaxX();
            if (column != null) {
                // The page column and all it holds but the page's own content (the page's fit is faults()'s): the head's tabs, the scroller, the tray.
                FrameBench.walk(column, n -> {
                    if (!n.isVisible() || n != body && holds(body, n)) return;
                    javafx.geometry.Bounds b = n.localToScene(n.getLayoutBounds());
                    if (b.getWidth() <= 0) return;
                    if (b.getMaxX() > right + HAIR) out.add("past the side by " + Math.round(b.getMaxX() - right) + ": " + n.getClass().getSimpleName() + words(n));
                    if (b.getMinX() < left - HAIR) out.add("past the left side by " + Math.round(left - b.getMinX()) + ": " + n.getClass().getSimpleName() + words(n));
                });
            }
            final Node root = tray;
            FrameBench.walk(tray, n -> {
                if (!n.isVisible() || !(n instanceof Labeled l) || l.getText() == null || l.getText().isBlank()) return;
                for (Node k : l.getChildrenUnmodifiable()) {
                    if (k instanceof javafx.scene.text.Text t && !t.getText().replace("\n", " ").strip().equals(l.getText().replace("\n", " ").strip())) {
                        out.add("cut short: \"" + t.getText() + "\" of \"" + l.getText() + "\"");
                    }
                }
            });
            List<Node> parts = trayParts(root, root);
            for (int i = 0; i < parts.size(); i++) {
                for (int j = i + 1; j < parts.size(); j++) {
                    Node a = parts.get(i), c = parts.get(j);
                    if (a.getParent() instanceof javafx.scene.text.TextFlow && a.getParent() == c.getParent()) continue;
                    javafx.geometry.Bounds p = seen(a), q = seen(c);
                    if (p == null || q == null) continue;
                    double w = Math.min(p.getMaxX(), q.getMaxX()) - Math.max(p.getMinX(), q.getMinX());
                    double h = Math.min(p.getMaxY(), q.getMaxY()) - Math.max(p.getMinY(), q.getMinY());
                    if (w > HAIR && h > HAIR) out.add("over each other: " + a.getClass().getSimpleName() + words(a) + " and " + c.getClass().getSimpleName() + words(c));
                }
            }
            return out;
        });
    }

    /** The tray's caption on show, STAGED; null with none. */
    private Node trayCaption() {
        Node[] caption = {null};
        FrameBench.walk(frame.ui.frame.sheet, n -> {
            if (caption[0] == null && n instanceof Labeled l && "STAGED".equals(l.getText()) && n.isVisible()) caption[0] = n;
        });
        return caption[0];
    }

    /**
     * What under `up` is drawn as one thing, in the tray rooted at `root`: a chip (a child of the changes' flow, the caption's own row
     * aside), a bar, a button, each whole; else each word, (i) and icon. Nothing inside a whole is taken again.
     */
    private static List<Node> trayParts(Node up, Node root) {
        List<Node> out = new ArrayList<>();
        FrameBench.walk(up, n -> {
            if (!n.isVisible() || inWhole(n, up)) return;
            boolean words = n instanceof javafx.scene.text.Text t && t.getText() != null && !t.getText().isBlank();
            boolean mark = (n instanceof javafx.scene.shape.Shape || n instanceof javafx.scene.image.ImageView) && n.getLayoutBounds().getWidth() > 0;
            if (whole(n) || words || mark) out.add(n);
        });
        return out;
    }

    /** Whether the tray draws this as one thing: a chip, a bar, a button. */
    private static boolean whole(Node n) {
        return chip(n) || n instanceof Pieces.SegmentBar || n instanceof Pieces.ActionButton || n instanceof javafx.scene.control.ButtonBase;
    }

    /** Whether this is one of the tray's chips: a child of the changes' flow, the caption's row aside, or of the open fold's. */
    private static boolean chip(Node n) {
        Object part = n.getParent() == null ? null : n.getParent().getProperties().get(Pieces.TRAY_PART);
        return (Pieces.TRAY_CHANGES.equals(part) || Pieces.TRAY_FOLDED.equals(part)) && !words(n).contains("STAGED");
    }

    /**
     * A part's scene bounds as the eye has them: inside the open fold, cut to the fold's view, since what it scrolls out of view is not
     * on show (REV-TXS1-T delta 2); null with nothing of it on show.
     */
    private static javafx.geometry.Bounds seen(Node n) {
        javafx.geometry.Bounds b = n.localToScene(n.getLayoutBounds());
        for (Node at = n.getParent(); at != null; at = at.getParent()) {
            if (!Pieces.TRAY_FOLD.equals(at.getProperties().get(Pieces.TRAY_PART))) continue;
            javafx.geometry.Bounds v = at.localToScene(at.getLayoutBounds());
            double x0 = Math.max(b.getMinX(), v.getMinX()), y0 = Math.max(b.getMinY(), v.getMinY());
            double x1 = Math.min(b.getMaxX(), v.getMaxX()), y1 = Math.min(b.getMaxY(), v.getMaxY());
            return x1 > x0 && y1 > y0 ? new javafx.geometry.BoundingBox(x0, y0, x1 - x0, y1 - y0) : null;
        }
        return b;
    }

    /** Whether something between `n` and `up` (`up` not counted) is a whole. */
    private static boolean inWhole(Node n, Node up) {
        for (Node at = n.getParent(); at != null && at != up; at = at.getParent()) if (whole(at)) return true;
        return false;
    }

    /** The scene bounds of everything a part of the tray draws: what its words, marks, chips, bars and buttons cover together; null with none on show. */
    private static javafx.geometry.Bounds drawn(Node part) {
        double x0 = Double.MAX_VALUE, y0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, y1 = -Double.MAX_VALUE;
        List<Node> inside = whole(part) ? List.of(part) : trayParts(part, part);
        for (Node n : inside) {
            javafx.geometry.Bounds b = seen(n);
            if (b == null || b.getWidth() <= 0 || b.getHeight() <= 0) continue;
            x0 = Math.min(x0, b.getMinX());
            y0 = Math.min(y0, b.getMinY());
            x1 = Math.max(x1, b.getMaxX());
            y1 = Math.max(y1, b.getMaxY());
        }
        return x0 > x1 ? null : new javafx.geometry.BoundingBox(x0, y0, x1 - x0, y1 - y0);
    }

    /**
     * The tray's order (REV-TXS1-T): THE BUDGET there, and what it draws - its words, its bars, its (i) - between the changes and the
     * buttons, below the one and above the other stacked, or right of the one and left of the other in the row; Apply and Discard
     * there, and inside the window's view, never pushed under its foot into the outer scroll. Empty when all holds; "no tray" with none.
     */
    public List<String> trayOrder() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            Node caption = trayCaption();
            if (caption == null) {
                out.add("no tray");
                return out;
            }
            Node tray = caption;
            while (tray != null && !(tray instanceof Pieces.TrayPane)) tray = tray.getParent();
            if (tray == null) {
                out.add("no tray pane above STAGED");
                return out;
            }
            Node[] changes = {null}, fold = {null}, budget = {null}, apply = {null}, discard = {null};
            FrameBench.walk(tray, n -> {
                if (!n.isVisible()) return;
                Object part = n.getProperties().get(Pieces.TRAY_PART);
                if (Pieces.TRAY_CHANGES.equals(part)) changes[0] = n;
                if (Pieces.TRAY_FOLD.equals(part)) fold[0] = n;
                if (Pieces.TRAY_BUDGET.equals(part)) budget[0] = n;
                if (n instanceof Pieces.ActionButton) {
                    if (apply[0] == null && words(n).contains("Apply")) apply[0] = n;
                    else if (discard[0] == null && (words(n).contains("Discard") || words(n).contains("Leave it as it is"))) discard[0] = n;
                }
            });
            // The open fold is the changes' too: THE BUDGET between it and the buttons as well.
            javafx.geometry.Bounds c = changes[0] == null ? null : union(drawn(changes[0]), fold[0] == null ? null : drawn(fold[0]));
            javafx.geometry.Bounds m = budget[0] == null ? null : drawn(budget[0]);
            javafx.geometry.Bounds a = apply[0] == null ? null : drawn(apply[0]), d = discard[0] == null ? null : drawn(discard[0]);
            if (c == null) out.add("no changes");
            if (m == null) out.add("no budget");
            if (a == null) out.add("no Apply");
            if (d == null) out.add("no Discard");
            if (!out.isEmpty()) return out;
            double buttonsTop = Math.min(a.getMinY(), d.getMinY()), buttonsLeft = Math.min(a.getMinX(), d.getMinX());
            boolean stacked = m.getMinY() >= c.getMaxY() - HAIR && m.getMaxY() <= buttonsTop + HAIR;
            boolean row = m.getMinX() >= c.getMaxX() - HAIR && m.getMaxX() <= buttonsLeft + HAIR;
            if (!stacked && !row) {
                out.add(String.format("THE BUDGET not between the changes and the buttons: changes x %.0f-%.0f y %.0f-%.0f, budget x %.0f-%.0f y %.0f-%.0f, buttons from x %.0f y %.0f",
                        c.getMinX(), c.getMaxX(), c.getMinY(), c.getMaxY(), m.getMinX(), m.getMaxX(), m.getMinY(), m.getMaxY(), buttonsLeft, buttonsTop));
            }
            javafx.scene.control.ScrollPane outer = frame.ui.menuScroller;
            javafx.geometry.Bounds view = outer.localToScene(outer.getLayoutBounds());
            double foot = Math.min(view.getMaxY(), tray.getScene().getHeight());
            for (javafx.geometry.Bounds b : new javafx.geometry.Bounds[] {a, d}) {
                if (b.getMaxY() > foot + HAIR) out.add("a button under the window's foot by " + Math.round(b.getMaxY() - foot));
            }
            return out;
        });
    }

    /** Two boxes as one, either null: the other. */
    private static javafx.geometry.Bounds union(javafx.geometry.Bounds a, javafx.geometry.Bounds b) {
        if (a == null || b == null) return a == null ? b : a;
        double x0 = Math.min(a.getMinX(), b.getMinX()), y0 = Math.min(a.getMinY(), b.getMinY());
        return new javafx.geometry.BoundingBox(x0, y0, Math.max(a.getMaxX(), b.getMaxX()) - x0, Math.max(a.getMaxY(), b.getMaxY()) - y0);
    }

    /** The tray on show's width and the least its row needs (Pieces.TrayPane): narrower than the second, it is stacked. Null with no tray. */
    public double[] trayWidths() throws Exception {
        return FollowBench.fx(() -> {
            Node at = trayCaption();
            while (at != null && !(at instanceof Pieces.TrayPane)) at = at.getParent();
            return at instanceof Pieces.TrayPane t ? new double[] {t.getWidth(), t.rowWidth()} : null;
        });
    }

    /**
     * The tray on show given this width, as a sheet that narrow would give it, and laid again: its width and its row's need after. A
     * window does not narrow the wide sheet so far today (the strip holds the window's content to about 1,380 px: a 900 px window left
     * the tray 1,254), so the width is given to the tray itself; the next draw gives it the page's again. Null with no tray.
     */
    public double[] trayGiven(double width) throws Exception {
        return FollowBench.fx(() -> {
            Node at = trayCaption();
            while (at != null && !(at instanceof Pieces.TrayPane)) at = at.getParent();
            if (!(at instanceof Pieces.TrayPane t)) return null;
            t.setMaxWidth(width);
            // Laid till it settles: the page's scroller takes the tray's height through a binding, a pass after the tray takes it (PolicyScreen.frameOver).
            for (int i = 0; i < 3; i++) {
                t.getScene().getRoot().applyCss();
                t.getScene().getRoot().layout();
            }
            return new double[] {t.getWidth(), t.rowWidth()};
        });
    }

    /** The chips the tray shows, the earlier changes' "+N earlier" among them, by their words; empty with no tray. */
    public List<String> trayChips() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            Node caption = trayCaption();
            if (caption == null) return out;
            Node flow = caption;
            while (flow != null && !Pieces.TRAY_CHANGES.equals(flow.getProperties().get(Pieces.TRAY_PART))) flow = flow.getParent();
            if (!(flow instanceof javafx.scene.Parent p)) return out;
            for (Node n : p.getChildrenUnmodifiable()) if (n.isVisible() && chip(n)) out.add(words(n).replace("\"", "").strip());
            return out;
        });
    }

    /** The earlier changes' chip on show ("+N earlier"); null with none. */
    private Node earlierChip() {
        Node[] at = {null};
        FrameBench.walk(frame.ui.frame.sheet, n -> {
            if (at[0] == null && n.isVisible() && Pieces.TRAY_EARLIER.equals(n.getProperties().get(Pieces.TRAY_PART))) at[0] = n;
        });
        return at[0];
    }

    /** The earlier changes' chip's tooltip, as it stands on the chip now ("Also staged:", then a line a change); null with no chip or no tooltip on it. */
    public String trayEarlierTip() throws Exception {
        return FollowBench.fx(() -> {
            Node chip = earlierChip();
            javafx.scene.control.Tooltip t = chip == null ? null : Kept.tipOf(chip);
            return t == null ? null : t.getText();
        });
    }

    /** The earlier changes' chip clicked, as a hand clicks it: the fold opens, or shuts. False with no such chip. */
    public boolean pressEarlier() throws Exception {
        boolean[] did = {false};
        act(() -> {
            Node chip = earlierChip();
            if (chip == null) return;
            javafx.event.Event.fireEvent(chip, FrameBench.mouse(chip, javafx.scene.input.MouseEvent.MOUSE_CLICKED, false));
            did[0] = true;
        });
        return did[0];
    }

    /** The chips the open fold holds, by their words, in its order (the order moved); empty with the fold shut or no tray. */
    public List<String> trayFold() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (n.isVisible() && n.getParent() != null && Pieces.TRAY_FOLDED.equals(n.getParent().getProperties().get(Pieces.TRAY_PART))) {
                    out.add(words(n).replace("\"", "").strip());
                }
            });
            return out;
        });
    }

    /** The open fold scrolled to this share of its travel, 0 its top and 1 its foot, as the wheel leaves it: the fold alone laid out again. False with the fold shut or nothing in it to scroll. */
    public boolean scrollFold(double share) throws Exception {
        return FollowBench.fx(() -> {
            javafx.scene.control.ScrollPane[] f = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (f[0] == null && n.isVisible() && n instanceof javafx.scene.control.ScrollPane sp && Pieces.TRAY_FOLD.equals(sp.getProperties().get(Pieces.TRAY_PART))) f[0] = sp;
            });
            if (f[0] == null || f[0].getContent() == null || f[0].getContent().getLayoutBounds().getHeight() <= f[0].getViewportBounds().getHeight()) return false;
            f[0].setVvalue(f[0].getVmin() + share * (f[0].getVmax() - f[0].getVmin()));
            f[0].layout();
            return true;
        });
    }

    /** The open fold's chips some of which the eye sees in its view now, by their words, in its order; empty with the fold shut. */
    public List<String> trayFoldInView() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (n.isVisible() && n.getParent() != null && Pieces.TRAY_FOLDED.equals(n.getParent().getProperties().get(Pieces.TRAY_PART)) && seen(n) != null) {
                    out.add(words(n).replace("\"", "").strip());
                }
            });
            return out;
        });
    }

    /** The × of the tray's chip with these words clicked, among the newest or in the open fold: that change taken out of the set. False with no such chip. */
    public boolean removeTrayChip(String words) throws Exception {
        boolean[] did = {false};
        act(() -> {
            Node[] x = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (x[0] != null || !n.isVisible() || !chip(n) || !words.equals(words(n).replace("\"", "").strip())) return;
                FrameBench.walk(n, k -> { if (x[0] == null && k instanceof Labeled l && "×".equals(l.getText())) x[0] = k; });
            });
            if (x[0] == null) return;
            javafx.event.Event.fireEvent(x[0], FrameBench.mouse(x[0], javafx.scene.input.MouseEvent.MOUSE_CLICKED, false));
            did[0] = true;
        });
        return did[0];
    }

    /** A scroller on show under `up` that does not hold `n`: the page's, beside the tray `n` is in. Null with none. */
    private static javafx.scene.control.ScrollPane scrollerBeside(Node up, Node n) {
        javafx.scene.control.ScrollPane[] found = {null};
        FrameBench.walk(up, k -> {
            if (found[0] == null && k instanceof javafx.scene.control.ScrollPane s && k.isVisible() && !holds(s, n)
                    && !Pieces.TRAY_FOLD.equals(s.getProperties().get(Pieces.TRAY_PART))) found[0] = s;
        });
        return found[0];
    }

    /** Whether `up` is `n` or holds it. */
    private static boolean holds(Node up, Node n) {
        for (Node at = n; at != null; at = at.getParent()) if (at == up) return true;
        return false;
    }

    /** A node's words for a fault's line: a Text's or a label's own, or the first a box holds. */
    private static String words(Node n) {
        String[] said = {null};
        FrameBench.walk(n, k -> {
            if (said[0] != null) return;
            if (k instanceof javafx.scene.text.Text t && t.getText() != null && !t.getText().isBlank()) said[0] = t.getText();
            else if (k instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) said[0] = l.getText();
        });
        return said[0] == null ? "" : " \"" + said[0] + "\"";
    }

    /**
     * Whether the tray on show lays its parts side by side (the wide sheet's row: the budget and the buttons beside the changes) or
     * stacked (the panel's: the changes, then the budget, then Apply and Discard side by side): its Apply's top against its first
     * chip's bottom. Null with no tray, or none of the two.
     */
    public Boolean trayStacked() throws Exception {
        return FollowBench.fx(() -> {
            Node[] chip = {null}, apply = {null}, discard = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (!n.isVisible()) return;
                if (chip[0] == null && chip(n)) chip[0] = n;
                if (n instanceof Pieces.ActionButton) {
                    if (apply[0] == null && words(n).contains("Apply")) apply[0] = n;
                    else if (discard[0] == null && (words(n).contains("Discard") || words(n).contains("Leave it as it is"))) discard[0] = n;
                }
            });
            if (chip[0] == null || apply[0] == null || discard[0] == null) return null;
            javafx.geometry.Bounds c = chip[0].localToScene(chip[0].getLayoutBounds()), a = apply[0].localToScene(apply[0].getLayoutBounds()),
                    d = discard[0].localToScene(discard[0].getLayoutBounds());
            boolean below = a.getMinY() >= c.getMaxY() - HAIR;
            boolean sideBySide = Math.abs(a.getMinY() - d.getMinY()) <= HAIR && d.getMinX() >= a.getMaxX() - HAIR;
            return below && sideBySide;
        });
    }

    /** Zoning's page for a zone of this sector (ZoningScreen.zonePage), for open("Zoning", page). */
    public static String zonePage(String sector) { return ZoningScreen.zonePage(sector); }

    /** Every scroll pane on show in the window, the sheet's first: its size, its run and where it stands (what a failing scroll says of itself). */
    public List<String> scrollers() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            javafx.scene.control.ScrollPane sheet = frame.ui.menuScroller;
            if (sheet != null) out.add(String.format("sheet %.0f x %.0f run %.1f at %.1f", sheet.getWidth(), sheet.getHeight(), Frame.run(sheet), Frame.scrollPx(sheet)));
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (n instanceof javafx.scene.control.ScrollPane sp && sp != sheet && PagePictures.shown(sp)) {
                    out.add(String.format("%.0f x %.0f run %.1f at %.1f", sp.getWidth(), sp.getHeight(), Frame.run(sp), Frame.scrollPx(sp)));
                }
            });
            return out;
        });
    }

    /**
     * The page's own scroller: the largest scroll pane in the sheet's content, {place in pixels from its top, its run, its window's height}; null with none.
     * The sheet's own scroller is not it: a toast's room under the page can give the sheet a run of its own (FrameBench.scroll() reads that one).
     */
    public double[] pageScroll() throws Exception {
        return FollowBench.fx(() -> {
            javafx.scene.control.ScrollPane sp = pageScroller();
            return sp == null ? null : new double[] {Frame.scrollPx(sp), Frame.run(sp), sp.getViewportBounds().getHeight()};
        });
    }

    /** The page's own scroller put at this many pixels from its top. */
    public void pageScrollTo(double px) throws Exception {
        act(() -> {
            javafx.scene.control.ScrollPane sp = pageScroller();
            double run = sp == null ? 0 : Frame.run(sp);
            if (run > 0) sp.setVvalue(sp.getVmin() + Math.min(1, px / run) * (sp.getVmax() - sp.getVmin()));
        });
    }

    private javafx.scene.control.ScrollPane pageScroller() {
        javafx.scene.control.ScrollPane sheet = frame.ui.menuScroller;
        if (sheet == null || sheet.getContent() == null) return null;
        javafx.scene.control.ScrollPane[] best = {null};
        double[] area = {0};
        FrameBench.walk(sheet.getContent(), n -> {
            if (n instanceof javafx.scene.control.ScrollPane sp && PagePictures.shown(sp) && sp.getWidth() * sp.getHeight() > area[0]) {
                area[0] = sp.getWidth() * sp.getHeight();
                best[0] = sp;
            }
        });
        return best[0];
    }

    /* ----- doors ----- */

    /** An area and page opened by the screen's own hand, as every door on the tab opens one (the page null: the area's first). */
    public void open(String area, String page) throws Exception {
        act(() -> {
            frame.ui.frame.file();
            frame.ui.policyScreen.open(area, page);
        });
    }

    /** The hub, at its top. */
    public void openHub() throws Exception {
        act(() -> {
            frame.ui.frame.file();
            frame.ui.policyScreen.openHub();
        });
    }

    /** A hub tile pressed: the whole card is the door, so the press goes to the card that holds the area's title and its figure. */
    public void pressTile(String area) throws Exception {
        act(() -> {
            Node tile = tileNode(area);
            if (tile == null) throw new IllegalArgumentException("no tile for " + area + " on the page");
            FrameBench.click(tile);
        });
    }

    /** The words a tile of the hub says, in order. */
    public List<String> tileWords(String area) throws Exception {
        return FollowBench.fx(() -> {
            Node tile = tileNode(area);
            return tile == null ? List.<String>of() : labelsOf(tile);
        });
    }

    /** A decision of the hub's latest, or any other words that are a door, pressed: the nearest node at or above the words with a click of its own. */
    public void press(String words) throws Exception {
        boolean[] onSheet = {false};
        FollowBench.fx(() -> {
            FrameBench.walk(frame.ui.frame.sheet, n -> { if (n instanceof Labeled l && words.equals(l.getText()) && PagePictures.shown(n)) onSheet[0] = true; });
            return null;
        });
        if (onSheet[0] || !pressDockedExact(words)) frame.pageButton(words);
    }

    /** A chip of a strip (Who pays' switch of the four taxes) pressed as its button is: it hears the action, not a click on the node, so press() does not find it. False with none of those words. */
    public boolean pressChip(String words) throws Exception { return money.pageChip(words) || taxTab(words); }

    private Node tileNode(String area) {
        PolicyScreen.Tile want = null;
        for (PolicyScreen.Tile t : frame.ui.policyScreen.tiles()) if (t.area().equals(area)) want = t;
        if (want == null) return null;
        List<String> says = List.of(want.title(), want.figure());
        Node[] at = {null};
        FrameBench.walk(frame.ui.frame.sheet, n -> {
            if (at[0] == null && n instanceof VBox v && v.getOnMouseClicked() != null && PagePictures.shown(v) && labelsOf(v).containsAll(says)) at[0] = v;
        });
        return at[0];
    }

    private static List<String> labelsOf(Node under) {
        List<String> out = new ArrayList<>();
        FrameBench.walk(under, n -> {
            if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank() && PagePictures.shown(n)) out.add(l.getText());
        });
        return out;
    }

    /* ----- the hub as the screen reads it ----- */

    /** What needs a decision, bad first, as the screen's pure needs() lists it. */
    public List<NeedView> needs() throws Exception {
        return FollowBench.fx(() -> {
            List<NeedView> out = new ArrayList<>();
            for (PolicyScreen.Need n : frame.ui.policyScreen.needs()) {
                out.add(new NeedView(n.tone(), n.figure(), n.sentence(), n.line(), n.area(), n.dial(), n.door().area(), n.door().page(), n.row()));
            }
            return out;
        });
    }

    /** The five tiles, with each one's badge, as the screen's pure tiles() gives them. */
    public List<TileView> tiles() throws Exception {
        return FollowBench.fx(() -> {
            List<TileView> out = new ArrayList<>();
            for (PolicyScreen.Tile t : frame.ui.policyScreen.tiles()) {
                out.add(new TileView(t.area(), t.title(), t.figure(), t.unit(), t.line(), t.more(), t.badge(), t.badgeTone()));
            }
            return out;
        });
    }

    /** The latest decisions as the hub's card draws them, top to bottom, each as its month's words, a space and its label: "m15 Profit tax to 16%". */
    public List<String> decisionsOnPage() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (!(n instanceof HBox row) || row.getOnMouseClicked() == null || !PagePictures.shown(row)) return;
                List<String> said = labelsOf(row);
                if (said.size() == 2 && said.get(0).matches("m[\\d,]+")) out.add(said.get(0) + " " + said.get(1));
            });
            return out;
        });
    }

    /* ----- a dial staged and applied, as the tray's Apply does it ----- */

    /** The dial of this name on the page staged this many of its own steps from where it stands (held inside its ends), and the page drawn with its tray; whether it moved. */
    public boolean stage(String dial, int steps) throws Exception {
        boolean[] moved = {false};
        act(() -> {
            PolicyScreen s = frame.ui.policyScreen;
            for (PolicyScreen.Lever lever : List.copyOf(s.policyLevers.values())) {
                if (!dial.equals(lever.name())) continue;
                double to = Math.max(lever.min(), Math.min(lever.max(), lever.current() + steps * lever.step()));
                if (Math.abs(to - lever.current()) > 1e-12) {
                    s.stage(lever.key(), to);
                    moved[0] = true;
                }
            }
            frame.ui.redraw();
        });
        return moved[0];
    }

    /** The tray's Apply pressed: the button that says "Apply it" (one change staged) or "Apply all N". */
    public void apply(int staged) throws Exception { pressAction(staged == 1 ? "Apply it" : "Apply all " + staged); }

    /**
     * An action button (Pieces.ActionButton), in the sheet or dock, pressed as a hand presses it: the press, the release and the click through the scene. The
     * button hears the click by a handler of its own, not by a click on the node, so FrameBench.pageButton does not find it.
     */
    public void pressAction(String words) throws Exception {
        act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (at[0] == null && n instanceof Labeled l && words.equals(l.getText()) && PagePictures.shown(n)) at[0] = l;
            });
            if (at[0] == null && frame.ui.frame.dock.showing()) FrameBench.walk(frame.ui.frame.dock.box, n -> {
                if (at[0] == null && n instanceof Labeled l && words.equals(l.getText()) && PagePictures.shown(n)) at[0] = l;
            });
            Node button = at[0];
            while (button != null && !(button instanceof Pieces.ActionButton)) button = button.getParent();
            if (button == null) throw new IllegalArgumentException("no action button " + words);
            javafx.event.Event.fireEvent(button, FrameBench.mouse(button, javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
            javafx.event.Event.fireEvent(button, FrameBench.mouse(button, javafx.scene.input.MouseEvent.MOUSE_RELEASED, false));
            javafx.event.Event.fireEvent(button, FrameBench.mouse(button, javafx.scene.input.MouseEvent.MOUSE_CLICKED, false));
        });
    }

    /* ----- Taxes (UX23): its dials and Who pays' rows, as the page draws them ----- */

    /** One dial of the page as the screen's Lever has it, with how the page reads its ends and its value, and what is staged on it (NaN: nothing). */
    public record LeverView(String key, String name, double min, double max, double step, double current, String readMin, String readMax,
                            String readCurrent, double staged) { }

    /** A payer as drawn, including the reading on the inline dial and any struck-through rate. */
    public record RowView(String name, String base, String figure, String rate, String previous, boolean open,
                          String credit, boolean dial, boolean tick, boolean reset) {
        public boolean refund() { return !credit.isEmpty(); }
    }

    /** A payer's allocated text room against its longest unbroken word, measured in its actual font. */
    public record PayerNameRoom(String name, double room, double wordWidth) { }

    /** Every payer name in the dock, including the refund rows: no word may be forced to break into fragments. */
    public List<PayerNameRoom> payerNameRooms() throws Exception {
        return FollowBench.fx(() -> {
            List<javafx.scene.control.Label> names = new ArrayList<>();
            PageDock dock = frame.ui.frame.dock;
            if (!dock.showing()) return List.of();
            FrameBench.walk(dock.box, n -> {
                if (n instanceof javafx.scene.control.Label label && PagePictures.shown(label)
                        && label.getProperties().get("policy.payer.name") instanceof String) names.add(label);
            });
            // The pre-mend layout has no semantic tag: its existing payer rows identify the same name label for the red control.
            if (names.isEmpty()) FrameBench.walk(dock.box, n -> {
                if (!(n instanceof HBox row) || row.getMinHeight() != 40 || !PagePictures.shown(row)) return;
                javafx.scene.control.Label[] first = {null};
                FrameBench.walk(row, child -> {
                    if (first[0] == null && child instanceof javafx.scene.control.Label label && PagePictures.shown(label)) first[0] = label;
                });
                if (first[0] != null) names.add(first[0]);
            });
            List<PayerNameRoom> out = new ArrayList<>();
            for (javafx.scene.control.Label label : names) {
                double longest = 0;
                for (String word : label.getText().split("\\s+")) {
                    javafx.scene.text.Text text = new javafx.scene.text.Text(word);
                    text.setFont(label.getFont());
                    longest = Math.max(longest, text.getLayoutBounds().getWidth());
                }
                out.add(new PayerNameRoom(label.getText(), Math.max(0, label.getWidth() - label.getInsets().getLeft() - label.getInsets().getRight()), longest));
            }
            return out;
        });
    }

    /** The dial of this key on the page (null when it is not drawn). */
    public LeverView lever(String key) throws Exception {
        return FollowBench.fx(() -> {
            PolicyScreen s = frame.ui.policyScreen;
            PolicyScreen.Lever l = s.policyLevers.get(key);
            if (l == null) return null;
            Double staged = s.policyStaged.get(key);
            return new LeverView(l.key(), l.name(), l.min(), l.max(), l.step(), l.current(), l.read().apply(l.min()), l.read().apply(l.max()),
                    l.read().apply(l.current()), staged == null ? Double.NaN : staged);
        });
    }

    /** The keys of every dial the page registered. */
    public List<String> leverKeys() throws Exception { return FollowBench.fx(() -> new ArrayList<>(frame.ui.policyScreen.policyLevers.keySet())); }

    /** What the tray lists as staged, in the order moved. */
    public List<String> trayWords() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            for (PolicyScreen.TrayItem t : frame.ui.policyScreen.trayItems()) out.add(t.words());
            return out;
        });
    }

    /** A dial of this key staged at this value, and the page drawn with its tray. */
    public void stageAt(String key, double value) throws Exception {
        act(() -> {
            frame.ui.policyScreen.stage(key, value);
            frame.ui.redraw();
        });
    }

    /** Each dial staged at its value, in the map's order, and the page drawn once with its tray. */
    public void stageAll(java.util.Map<String, Double> values) throws Exception {
        act(() -> {
            for (java.util.Map.Entry<String, Double> e : values.entrySet()) frame.ui.policyScreen.stage(e.getKey(), e.getValue());
            frame.ui.redraw();
        });
    }

    /** These changes staged with no draw of their own: the next draw (a path's button pressed) shows them. */
    public void stageQuiet(java.util.Map<String, Double> values) throws Exception {
        FollowBench.fx(() -> {
            for (java.util.Map.Entry<String, Double> e : values.entrySet()) frame.ui.policyScreen.stage(e.getKey(), e.getValue());
            return null;
        });
    }

    /** An owned snapshot of the proposal, in staging order, so a scoped fixture can put it back exactly. */
    public java.util.Map<String, Double> stagedValues() throws Exception {
        return FollowBench.fx(() -> new java.util.LinkedHashMap<>(frame.ui.policyScreen.policyStaged));
    }

    /** The tax Who pays shows. */
    public String whoTax() throws Exception { return FollowBench.fx(() -> frame.ui.policyScreen.whoTax); }

    /** Whether the three income rates have parted (there is no Unlink door now: the together row reads "three rates" while they stand apart). */
    public boolean unlinked() throws Exception {
        return FollowBench.fx(() -> frame.ui.policyScreen.policy().incomeRatesSplit());
    }

    /* ----- YOUR TAXES (TXS1): a row each for the four taxes, and the three together, as the page draws them ----- */

    /** The first row's name among the rows of YOUR TAXES: the three income taxes together. */
    public static final String TOGETHER = PolicyScreen.TOGETHER_ROW;

    /** One row of YOUR TAXES: its tax ("together" for the first), the words under its name, the rate it reads, whether it is marked open, and whether its − and its + are on. */
    public record TaxRowView(String tax, String words, String reading, boolean open, boolean downOn, boolean upOn) { }

    /** The rows of YOUR TAXES as drawn, top to bottom: All three, Profit, Sales, Wage, Property. */
    public List<TaxRowView> yourTaxes() throws Exception {
        return FollowBench.fx(() -> {
            List<TaxRowView> out = new ArrayList<>();
            walkPage(n -> {
                if (!(n instanceof HBox row) || !(row.getProperties().get(PolicyScreen.TAX_ROW_OF) instanceof String tax) || !PagePictures.shown(row)) return;
                String[] said = {"", ""};
                boolean[] on = {false, false};
                FrameBench.walk(row, m -> {
                    if (m instanceof Labeled l && PagePictures.shown(m)) {
                        if (Boolean.TRUE.equals(l.getProperties().get(PolicyScreen.TAX_ROW_WORDS))) said[0] = l.getText();
                        if (Boolean.TRUE.equals(l.getProperties().get(PolicyScreen.TAX_ROW_READING))) said[1] = l.getText();
                    }
                    if (m instanceof javafx.scene.control.Slider s && s.getProperties().get("kept.reading") instanceof Labeled read) said[1] = read.getText();
                    if (m instanceof javafx.scene.control.Button b && ("−".equals(b.getText()) || "+".equals(b.getText())))
                        on["−".equals(b.getText()) ? 0 : 1] = !b.isDisabled();
                });
                out.add(new TaxRowView(tax, said[0], said[1], Boolean.TRUE.equals(row.getProperties().get(PolicyScreen.TAX_ROW_OPEN)), on[0], on[1]));
            });
            return out;
        });
    }

    /** The row of this tax ("together" for the first) on the page, or null. */
    private Node taxRowNode(String tax) {
        Node[] at = {null};
        walkPage(n -> {
            if (at[0] == null && n instanceof HBox row && tax.equals(row.getProperties().get(PolicyScreen.TAX_ROW_OF)) && PagePictures.shown(row)) at[0] = row;
        });
        return at[0];
    }

    /** The − (sign below nought) or the + of a tax's row pressed as its button is, and the page drawn again; a button that is off does nothing, as it would for a hand. */
    public void pressTaxStep(String tax, int sign) throws Exception {
        act(() -> {
            Node row = taxRowNode(tax);
            if (row == null) throw new IllegalArgumentException("no row " + tax + " on the page");
            javafx.scene.control.Button[] at = {null};
            FrameBench.walk(row, m -> {
                if (m instanceof javafx.scene.control.Button b && (sign < 0 ? "−" : "+").equals(b.getText())) at[0] = b;
            });
            if (at[0] == null) throw new IllegalArgumentException("no " + (sign < 0 ? "−" : "+") + " on the " + tax + " row");
            at[0].fire();
        });
    }

    /** A tax's row pressed anywhere but on its buttons, as a player's hand presses it (the together row opens or shuts its card). */
    public void openTaxRow(String tax) throws Exception {
        act(() -> {
            Node row = taxRowNode(tax);
            if (row == null) throw new IllegalArgumentException("no row " + tax + " on the page");
            FrameBench.click(row);
        });
    }

    /** The "By sector ›" ("By pay band ›") button of a tax's row pressed. */
    public void pressBySector(String tax) throws Exception {
        act(() -> {
            Node row = taxRowNode(tax);
            if (row == null) throw new IllegalArgumentException("no row " + tax + " on the page");
            javafx.scene.control.Button[] at = {null};
            FrameBench.walk(row, m -> {
                if (m instanceof javafx.scene.control.Button b && Boolean.TRUE.equals(b.getProperties().get(PolicyScreen.TAX_ROW_BY))) at[0] = b;
            });
            if (at[0] == null) throw new IllegalArgumentException("no door to who pays on the " + tax + " row");
            at[0].fire();
        });
    }

    /** The ladder's slider on the dial card with this title, as drawn (in the sheet or the dock), or null with no such card. */
    private javafx.scene.control.Slider dialSlider(String card) {
        Node[] title = {null};
        walkPage(n -> { if (title[0] == null && n instanceof Labeled l && card.equals(l.getText()) && PagePictures.shown(n)) title[0] = n; });
        for (Node at = title[0]; at != null; at = at.getParent()) {
            javafx.scene.control.Slider[] bar = {null};
            FrameBench.walk(at, n -> { if (bar[0] == null && n instanceof javafx.scene.control.Slider s) bar[0] = s; });
            if (bar[0] != null) return bar[0];
        }
        return null;
    }

    /** The − and the + beside that ladder, or null. */
    private javafx.scene.control.Button[] dialStepButtons(String card) {
        javafx.scene.control.Slider bar = dialSlider(card);
        if (bar == null || !(bar.getParent() instanceof HBox row)) return null;
        List<javafx.scene.control.Button> steps = new ArrayList<>();
        for (Node c : row.getChildren()) if (c instanceof javafx.scene.control.Button b) steps.add(b);
        return steps.size() == 2 ? steps.toArray(new javafx.scene.control.Button[0]) : null;
    }

    /** A dial card's thumb where a drag passes a value, not let go: the page's words then. Nothing is staged; the next draw puts the thumb back. */
    public List<String> dragDial(String card, double to) throws Exception {
        act(() -> {
            javafx.scene.control.Slider bar = dialSlider(card);
            if (bar == null) throw new IllegalArgumentException("no dial card " + card + " with a ladder on the page");
            bar.setValue(to);
        });
        return words();
    }

    /** Where a dial card's thumb stands, or NaN with no such card. */
    public double dialAt(String card) throws Exception {
        return FollowBench.fx(() -> {
            javafx.scene.control.Slider bar = dialSlider(card);
            return bar == null ? Double.NaN : bar.getValue();
        });
    }

    /** Whether the − and the + of a dial card's ladder are on, or null with no such card. */
    public boolean[] dialStepsOn(String card) throws Exception {
        return FollowBench.fx(() -> {
            javafx.scene.control.Button[] steps = dialStepButtons(card);
            return steps == null ? null : new boolean[] {!steps[0].isDisabled(), !steps[1].isDisabled()};
        });
    }

    /** The − (sign below nought) or the + of a dial card's ladder pressed as its button is, and the page drawn again; one that is off does nothing, as it would for a hand. */
    public void pressDialStep(String card, int sign) throws Exception {
        act(() -> {
            javafx.scene.control.Button[] steps = dialStepButtons(card);
            if (steps == null) throw new IllegalArgumentException("no dial card " + card + " with a ladder on the page");
            steps[sign < 0 ? 0 : 1].fire();
        });
    }

    /** The visible payers. Read the actual controls, including the bank's lack of one. */
    public List<RowView> payerRows() throws Exception {
        return FollowBench.fx(() -> {
            List<RowView> out = new ArrayList<>();
            walkPage(n -> {
                if (!(n instanceof HBox row) || !row.getProperties().containsKey("policy.payer") || !PagePictures.shown(row)) return;
                String[] text = {"", "", "", "", "", ""};
                boolean[] parts = new boolean[3];
                FrameBench.walk(row, child -> {
                    if (child instanceof javafx.scene.control.Slider s && s.getProperties().get("kept.reading") instanceof Labeled reading) {
                        parts[0] = true;
                        text[3] = reading.getText();
                        if (s.getParent() instanceof HBox line) for (Node tick : line.getChildren()) {
                            if (!tick.isManaged() && tick.isMouseTransparent() && tick.getLayoutBounds().getHeight() > 0) {
                                double at = s.getLayoutX() + Ladder.Marks.INSET
                                        - s.getMin() / (s.getMax() - s.getMin()) * (s.getWidth() - 2 * Ladder.Marks.INSET);
                                parts[1] = Math.abs(tick.getLayoutX() + tick.getLayoutBounds().getWidth() / 2 - at) < 2;
                            }
                        }
                    }
                    if (child instanceof javafx.scene.text.Text t && t.isStrikethrough()) text[4] = t.getText();
                    if (!(child instanceof Labeled label)) return;
                    if (label.getProperties().containsKey("policy.payer.name")) text[0] = label.getText();
                    if (label.getProperties().containsKey("policy.payer.amount")) text[2] = label.getText();
                    if (label.getText() != null && label.getText().contains("points")) text[1] = label.getText();
                    if (label.getText() != null && label.getText().contains(" credit · ")) text[5] = label.getText();
                    if ("Reset".equals(label.getText())) parts[2] = true;
                });
                out.add(new RowView(text[0], text[1], text[2], text[3], text[4],
                        Boolean.TRUE.equals(row.getProperties().get("policy.payer.open")),
                        text[5], parts[0], parts[1], parts[2]));
            });
            return out;
        });
    }

    /** The figures in the drawn before/after line, separate from the header's rates and the tray. */
    public List<String> effectFigures(String label) throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            walkPage(n -> {
                if (n instanceof Labeled l && label.equals(l.getText()) && PagePictures.shown(l)
                        && l.getParent() instanceof HBox left && left.getParent() instanceof HBox line
                        && line.getChildren().size() == 2 && line.getChildren().get(1) instanceof HBox figures) {
                    for (Node child : figures.getChildren()) if (child instanceof Labeled figure) out.add(figure.getText());
                }
            });
            return out;
        });
    }

    /** The actual payer control, looked up again after its ledger group changes. */
    private Slider payerDial(String key) {
        Slider[] dial = {null};
        walkPage(row -> {
            if (key.equals(row.getProperties().get("policy.payer")) && PagePictures.shown(row)) {
                FrameBench.walk(row, n -> { if (n instanceof Slider s) dial[0] = s; });
            }
        });
        return dial[0];
    }

    public Slider payerDial(String key, boolean hold) throws Exception {
        return FollowBench.fx(() -> {
            Slider s = payerDial(key);
            if (hold && s != null) {
                javafx.event.Event.fireEvent(s, FrameBench.mouse(s, javafx.scene.input.MouseEvent.MOUSE_PRESSED, true));
                s.setValue(s.getValue() + s.getBlockIncrement());
            }
            return s;
        });
    }

    /** Move the same pressed slider, without sending a release or redrawing the page. */
    public boolean dragHeld(String key, Slider original, double thumb) throws Exception {
        return FollowBench.fx(() -> {
            if (original == null || original != payerDial(key) || !Kept.held(original)) return false;
            original.setValue(thumb);
            return Math.abs(original.getValue() - thumb) < 1e-9;
        });
    }

    public boolean releaseHeld(String key, Slider original, double thumb) throws Exception {
        return FollowBench.fx(() -> {
            boolean same = original != null && original == payerDial(key) && Kept.held(original)
                    && Math.abs(original.getValue() - thumb) < 1e-9;
            if (same) javafx.event.Event.fireEvent(original, FrameBench.mouse(original, javafx.scene.input.MouseEvent.MOUSE_RELEASED, false));
            return same;
        });
    }

    /** Press the actual Reset of this payer, even when several are set. */
    public void resetPayer(String key) throws Exception {
        act(() -> {
            javafx.scene.control.Button[] reset = {null};
            walkPage(row -> {
                if (key.equals(row.getProperties().get("policy.payer"))) FrameBench.walk(row, n -> {
                    if (n instanceof javafx.scene.control.Button b && "Reset".equals(b.getText())) reset[0] = b;
                });
            });
            if (reset[0] == null) throw new IllegalArgumentException("no Reset for " + key);
            reset[0].fire();
        });
    }

    /** The actual window edges too. A row can fit its parent and still be outside the window. */
    public boolean taxesInWindow() throws Exception {
        return FollowBench.fx(() -> {
            var f = frame.ui.frame;
            List<Node> parts = new ArrayList<>(List.of(f.sheet));
            if (f.dock.showing()) parts.add(f.dock.scroller);
            for (Node n : parts) {
                var bounds = n.localToScene(n.getLayoutBounds());
                if (bounds.getMinX() < -1 || bounds.getMinY() < -1 || bounds.getMaxX() > n.getScene().getWidth() + 1
                        || bounds.getMaxY() > n.getScene().getHeight() + 1) return false;
            }
            return true;
        });
    }

    /* ----- Wages and Credit (UX23): the lines and the sliders as the page draws them ----- */

    /** Whether the page reached by these names is an old door's, drawn wide (PolicyScreen.oldDoorPage). */
    public static boolean oldDoorPage(String area, String page) { return PolicyScreen.oldDoorPage(area, page); }

    /**
     * One mark of a line: its value, the colour it is drawn in, its name, and where it stands (the centre of its tick as laid out); its name's box as laid
     * out (left, top, width, height), whether the name is drawn, and its tick's tooltip, which carries a name with no room (null: none). WGB1.
     */
    public record MarkView(double at, String colour, String name, double x, double left, double top, double width, double height, boolean shown, String tip) { }

    /**
     * The minimum wage's effect rows at a real floor `floor` in a city, as the card draws them (REV-WGB1): each row's label, its figure before and after as
     * the row's own writer prints them, and whether it is drawn moved. Pure: no JavaFX.
     */
    public static List<String[]> floorRows(Game g, double floor) {
        List<String[]> rows = new ArrayList<>();
        for (Pieces.Effect e : PolicyScreen.floorEffects(g).apply(floor)) {
            rows.add(new String[] {e.label(), e.fmt().apply(e.before()), e.fmt().apply(e.after()), String.valueOf(e.moved())});
        }
        return rows;
    }

    /** The floor card's caveat, as its (i) says it (PolicyScreen.FLOOR_CAVEAT). */
    public static String floorCaveat() { return PolicyScreen.FLOOR_CAVEAT; }

    /** The Wages page's floor figures as printed (PolicyScreen.FloorFigures, REV-WGB1): each names its date where the setting and next month's floor differ. */
    public record FloorFigures(String floor, String floorCaption, String going, String goingCaption, String paidCaption, String averageHead, String dialHead,
            String knob, String moves) { }

    /** ...in a city with the floor dial at a real floor `floor` (the floor in force: nothing staged). Pure: no JavaFX. */
    public static FloorFigures floorFigures(Game g, double floor) {
        FloorView view = FloorView.of(g, floor);
        PolicyScreen.FloorFigures f = PolicyScreen.floorFigures(view, floor != g.getLabourMarket().getMinimumWage(), g.getLabourMarket().getMinimumWage());
        return new FloorFigures(f.floor(), f.floorCaption(), f.going(), f.goingCaption(), f.paidCaption(), f.averageHead(), f.dialHead(), f.knob(), f.moves());
    }

    /** Whether the page dates a floor set at `set` against `next` in today's money, in a city (PolicyScreen.datesDiffer(): money, shares and zones). */
    public static boolean datesDiffer(Game g, double set, double next) {
        return PolicyScreen.datesDiffer(FloorView.of(g, g.getLabourMarket().getMinimumWage()), set, next);
    }

    /**
     * A line with these zones (each from its edge to the next, the last to `max`) and names, laid out alone at `width` (REV-WGB1): each zone's edges,
     * whether its name is drawn, its width as written and its bar's tooltip. On the FX thread.
     */
    public static List<ZoneView> layZones(double min, double max, double[] edges, String[] names, double width) throws Exception {
        return FollowBench.fx(() -> {
            List<PolicyScreen.Line.Zone> zones = new ArrayList<>();
            for (int i = 0; i < edges.length; i++) zones.add(new PolicyScreen.Line.Zone(edges[i], i + 1 < edges.length ? edges[i + 1] : max, Palette.CONTROL, names[i]));
            PolicyScreen.Line line = new PolicyScreen.Line();
            line.set(min, max, zones, List.of(), Double.NaN, "", false, width);
            javafx.scene.layout.Pane root = new javafx.scene.layout.Pane(line);
            new javafx.scene.Scene(root, width + 20, 200);
            root.applyCss();
            root.layout();
            List<ZoneView> out = new ArrayList<>();
            for (int i = 0; i < zones.size(); i++) {
                double[] x = line.zoneX(i);
                out.add(new ZoneView(zones.get(i).from(), zones.get(i).to(), zones.get(i).name(), x[0], x[1], line.zoneNameShown(i), line.zoneNameWidth(i), line.zoneTip(i)));
            }
            return out;
        });
    }

    /** The name of the wage line's zone a figure in today's money stands in, in a city (PolicyScreen.wageZone(): FloorView's one boundary). */
    public static String wageZone(Game g, double at) {
        return PolicyScreen.wageZone(FloorView.of(g, g.getLabourMarket().getMinimumWage()), at);
    }

    /** The Wages page's knob on its wage line: where it stands, its words, and the name of the zone it stands in (REV-WGB1). */
    public record KnobView(double at, String words, String zone) { }

    /**
     * The wage line's knob in a city with the floor dial at a real floor `floor` (the floor in force: nothing staged), as the page places it
     * (PolicyScreen.wageKnob(), wageZones()): the floor the month will strike, never the raw setting. Pure: no JavaFX.
     */
    public static KnobView wageKnob(Game g, double floor) {
        FloorView view = FloorView.of(g, floor);
        double at = PolicyScreen.wageKnob(view, floor != g.getLabourMarket().getMinimumWage());
        boolean moved = floor != g.getLabourMarket().getMinimumWage();
        return new KnobView(at, PolicyScreen.wageKnobWords(view, moved), PolicyScreen.wageZone(view, at));
    }

    /** The room a line keeps between two names in a row, and the most rows of names it holds (PolicyScreen.LINE_NAME_GAP, LINE_ROWS). */
    public static double lineNameGap() { return PolicyScreen.LINE_NAME_GAP; }
    public static int lineRows() { return PolicyScreen.LINE_ROWS; }

    /** Line i's marks as laid out. */
    private static List<MarkView> marksOf(PolicyScreen.Line l) {
        List<MarkView> marks = new ArrayList<>();
        for (int i = 0; i < l.marks().size(); i++) {
            double[] box = l.nameBox(i);
            marks.add(new MarkView(l.marks().get(i).at(), l.marks().get(i).colour(), l.marks().get(i).name(), l.tickX(i), box[0], box[1], box[2], box[3],
                    l.nameShown(i), l.tickTip(i)));
        }
        return marks;
    }

    /**
     * A line on its own (WGB1): marks at these values with these names, in this order, on a scale from min to max, laid out at this width in a scene of its
     * own as the page lays a line, and its marks read back. The check gives it marks close together in every order.
     */
    public static List<MarkView> layLine(double min, double max, double[] at, String[] names, double width) throws Exception {
        return layLine(min, max, at, names, width, Double.NaN);
    }

    /** ...with the knob at `knob` (NaN: none), as every line the page draws carries one (REV-WGB1: the bench laid its lines without). */
    public static List<MarkView> layLine(double min, double max, double[] at, String[] names, double width, double knob) throws Exception {
        return FollowBench.fx(() -> marksOf(lineOf(min, max, at, names, width, knob)));
    }

    /** Such a line built, in a scene of its own, its CSS applied and laid out. On the FX thread. */
    private static PolicyScreen.Line lineOf(double min, double max, double[] at, String[] names, double width, double knob) {
        List<PolicyScreen.Line.Mark> marks = new ArrayList<>();
        for (int i = 0; i < at.length; i++) marks.add(new PolicyScreen.Line.Mark(at[i], Palette.TEXT_MUTED, names[i]));
        PolicyScreen.Line line = new PolicyScreen.Line();
        line.set(min, max, List.of(), marks, knob, Double.isNaN(knob) ? "" : "the knob", false, width);
        javafx.scene.layout.Pane root = new javafx.scene.layout.Pane(line);
        new javafx.scene.Scene(root, width + 20, 200);
        root.applyCss();
        root.layout();
        return line;
    }

    /** Where the mouse was pointed on a line (the middle of a tick), where its knob stands, and the tooltip the mouse reaches there (null: none). */
    public record HoverView(double tickX, double knobX, String tip) { }

    /**
     * The mouse over tick i of such a line (REV-WGB1): the tooltip of the node the scene picks at the tick's middle, or of the nearest parent carrying
     * one up to the line. Picked as Parent picks: its children last drawn first, a hidden or mouse-transparent node passed over with all it holds, the
     * deepest that holds the point. A knob drawn over the tick that took the mouse would keep the name the tick carries out of reach.
     */
    public static HoverView hoverTick(double min, double max, double[] at, String[] names, double width, double knob, int tick) throws Exception {
        return FollowBench.fx(() -> {
            PolicyScreen.Line line = lineOf(min, max, at, names, width, knob);
            Node hit = picked(line, line.tickX(tick), line.tickMidY(tick));
            String tip = null;
            for (Node n = hit; n != null && tip == null; n = n == line ? null : n.getParent()) {
                javafx.scene.control.Tooltip t = Kept.tipOf(n);
                if (t != null) tip = t.getText();
            }
            return new HoverView(line.tickX(tick), line.knobX(), tip);
        });
    }

    /** The node a parent picks at a point in its own coordinates (see hoverTick()); null when none of its children holds it. */
    static Node picked(javafx.scene.Parent p, double x, double y) {
        List<Node> kids = p.getChildrenUnmodifiable();
        for (int i = kids.size() - 1; i >= 0; i--) {
            Node c = kids.get(i);
            if (!c.isVisible() || c.isMouseTransparent()) continue;
            javafx.geometry.Point2D local = c.parentToLocal(x, y);
            if (c instanceof javafx.scene.Parent cp) {
                Node deeper = picked(cp, local.getX(), local.getY());
                if (deeper != null) return deeper;
            }
            if (c.contains(local)) return c;
        }
        return null;
    }

    /** One zone of a line: its ends as values and as laid out (left and right edge). */
    public record ZoneView(double from, double to, String name, double left, double right, boolean shown, double nameWidth, String tip) { }

    /** A line as drawn: whose it is ("floor" or the bank rule's name), its scale, its width, the knob (value and where it stands), its marks and zones, and whether its track is amber. */
    public record LineView(String id, double min, double max, double width, double knob, double knobX, List<MarkView> marks, List<ZoneView> zones, boolean amber) {
        /** Where a value stands across this line's width, as the line's scale puts it. */
        public double expectX(double v) {
            double f = max > min ? Math.max(0, Math.min(1, (v - min) / (max - min))) : 0;
            return PolicyScreen.Line.INSET + f * (width - 2 * PolicyScreen.Line.INSET);
        }
    }

    /** Every line the page shows. */
    public List<LineView> lines() throws Exception {
        return FollowBench.fx(() -> {
            List<LineView> out = new ArrayList<>();
            walkPage(n -> {
                if (!(n instanceof PolicyScreen.Line l) || !PagePictures.shown(n)) return;
                List<MarkView> marks = marksOf(l);
                List<ZoneView> zones = new ArrayList<>();
                for (int i = 0; i < l.zones().size(); i++) {
                    double[] x = l.zoneX(i);
                    zones.add(new ZoneView(l.zones().get(i).from(), l.zones().get(i).to(), l.zones().get(i).name(), x[0], x[1], l.zoneNameShown(i), l.zoneNameWidth(i),
                            l.zoneTip(i)));
                }
                out.add(new LineView(String.valueOf(l.getProperties().get(l.getProperties().containsKey("rule") ? "rule" : "line")), l.min(), l.max(), l.getWidth(),
                        l.knob(), l.knobX(), marks, zones, l.amber()));
            });
            return out;
        });
    }

    /** One slider of the page: its ends, its step, where it stands and the reading beside it. */
    public record SliderView(double min, double max, double step, double value, String reading) { }

    /** Every slider the page shows, in the order the page draws them. */
    public List<SliderView> sliders() throws Exception {
        return FollowBench.fx(() -> {
            List<SliderView> out = new ArrayList<>();
            walkPage(n -> {
                if (!(n instanceof javafx.scene.control.Slider s) || !PagePictures.shown(n)) return;
                Object reading = s.getProperties().get("kept.reading");
                out.add(new SliderView(s.getMin(), s.getMax(), s.getBlockIncrement(), s.getValue(), reading instanceof javafx.scene.control.Label l ? l.getText() : ""));
            });
            return out;
        });
    }

    /** A dial of the page staged at a value by its key, as the floor's Ladder does it (the floor keeps its own Apply), and the page drawn. */
    public void stageFloor(double value) throws Exception {
        act(() -> {
            frame.ui.policyScreen.stage("floor", value);
            frame.ui.redraw();
        });
    }

    /** Whether something is staged under the key. */
    public boolean staged(String key) throws Exception { return FollowBench.fx(() -> frame.ui.policyScreen.isStaged(key)); }

    /** The staged floor taken out again. */
    public void unstageFloor() throws Exception {
        act(() -> {
            frame.ui.policyScreen.unstage("floor");
            frame.ui.redraw();
        });
    }
    /* ----- History, as a decision's door opens it ----- */

    /** Whether History is the screen on show. */
    public boolean historyShowing() throws Exception { return FollowBench.fx(() -> frame.ui.isShowing("showHistoryMenu")); }

    /** The first and last month History's big chart shows. */
    public int[] historyWindow() throws Exception {
        return FollowBench.fx(() -> {
            ChartModel w = frame.ui.historyScreen.chartWindow;
            return new int[] {w.firstMonthShown(), w.lastMonthShown()};
        });
    }

    /** History's big chart put to show these months, as a hand's range does, so that a door that opens it at a month has a window to move. */
    public void historyWindowTo(int first, int last) throws Exception {
        FollowBench.fx(() -> {
            ChartModel w = frame.ui.historyScreen.chartWindow;
            List<Integer> axis = g.getHistorySave().getMonth();
            w.setData(axis.get(0), axis.get(axis.size() - 1));
            w.setExact(first, last);
            return null;
        });
    }

    /* ----- Promises (UX23): the list by whom and the flow, as the page draws them ----- */

    /** One row of the list by whom as the screen's pure whom() says it: the key, the sub-page, the icon, the alarm level it is coloured by, its words, its dials and its cost last month. */
    public record WhomView(String key, String page, String icon, int level, String figure, String says, String line, List<String[]> dials, double cost) { }

    /** The six rows as the screen works them out, worst first. */
    public List<WhomView> whom() throws Exception {
        return FollowBench.fx(() -> {
            List<WhomView> out = new ArrayList<>();
            for (PolicyScreen.Whom w : frame.ui.policyScreen.whom()) out.add(new WhomView(w.key(), w.page(), w.icon(), w.level(), w.figure(), w.says(), w.line(), w.dials(), w.cost()));
            return out;
        });
    }

    /** The keys of the rows on the page, top to bottom: the order they are drawn in. */
    public List<String> whomDrawn() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                Object key = n.getProperties().get(PolicyScreen.WHOM_OF);
                if (key != null && PagePictures.shown(n)) out.add((String) key);
            });
            return out;
        });
    }

    /** Every word on one row of the list, in order. */
    public List<String> rowWords(String key) throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (out.isEmpty() && key.equals(n.getProperties().get(PolicyScreen.WHOM_OF)) && PagePictures.shown(n)) out.addAll(labelsOf(n));
            });
            return out;
        });
    }

    /** The row of this key pressed, as a player's hand presses it: the card is the door. */
    public void pressRow(String key) throws Exception {
        act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (at[0] == null && key.equals(n.getProperties().get(PolicyScreen.WHOM_OF)) && PagePictures.shown(n)) at[0] = n;
            });
            if (at[0] == null) throw new IllegalArgumentException("no row " + key + " on the page");
            FrameBench.click(at[0]);
        });
    }

    /** The view the switch shows. */
    public String promisesView() throws Exception { return FollowBench.fx(() -> frame.ui.policyScreen.promisesView); }

    /** What the Sankey on the page holds: the keys of its nodes, the keys of those drawn as a box, the keys of its doors and the doors. */
    public record FlowView(List<String> nodes, List<String> boxes, java.util.Map<String, String> doors, int ribbons) { }

    /** The flow drawn on the page, or null when there is none (the switch on By whom, or a month with nothing paid). */
    public FlowView flow() throws Exception {
        return FollowBench.fx(() -> {
            SankeyPane[] at = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> { if (at[0] == null && n instanceof SankeyPane p && PagePictures.shown(p)) at[0] = p; });
            if (at[0] == null) return null;
            List<String> nodes = new ArrayList<>(), boxes = new ArrayList<>();
            java.util.Map<String, String> doors = new java.util.LinkedHashMap<>();
            for (ham.citybuildersim.Sankey.Node n : at[0].sankey().nodes()) {
                nodes.add(n.key());
                doors.put(n.key(), n.door());
                if (at[0].boxNode(n.key()) != null) boxes.add(n.key());
            }
            return new FlowView(nodes, boxes, doors, at[0].laidOut() == null ? 0 : at[0].laidOut().ribbons().size());
        });
    }

    /** A node of the flow clicked once, as the pointer would: its door opens. */
    public void pressNode(String key) throws Exception {
        act(() -> {
            SankeyPane[] at = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> { if (at[0] == null && n instanceof SankeyPane p && PagePictures.shown(p)) at[0] = p; });
            if (at[0] == null) throw new IllegalArgumentException("no flow on the page");
            KeptBench.sankeyClick(at[0], key, 1);
        });
    }

    /* ----- Research (UX23): the one page as it draws it ----- */

    /** One problem in reach as drawn: its code, every word on its row (its name, what it touches and its arrival), and every tooltip or (i) popover text under it. */
    public record ProblemView(String code, List<String> words, List<String> tips) { }

    /** One lever's line as drawn: the key it is staged under, every word on it, and whether its dial is shut (disabled, greyed). */
    public record LeverLine(String key, List<String> words, boolean shut) { }

    /** One field's card as drawn: its field, the path of its icon, every word on it, its problems and its lever lines, in order. */
    public record FieldCard(String field, String icon, List<String> words, List<ProblemView> problems, List<LeverLine> levers) { }

    /** The alarm's ways in as drawn: the pill's words and where it goes ("Build/Education", or "prize" for the scroll to the first prize line). */
    public record Way(String words, String door) { }

    /** The page as drawn: whether the alarm is on it, its ways in, the field cards top to bottom and the timeline's lanes (the fields), top to bottom. */
    public record ResearchPageView(boolean alarm, List<Way> ways, List<FieldCard> fields, List<String> lanes) { }

    /** The Research page on show, read from the nodes the screen marked (ResearchScreen's FIELD_OF and the others). */
    public ResearchPageView researchPage() throws Exception {
        return FollowBench.fx(() -> {
            boolean[] alarm = {false};
            List<Way> ways = new ArrayList<>();
            List<FieldCard> fields = new ArrayList<>();
            List<String> lanes = new ArrayList<>();
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (!PagePictures.shown(n)) return;
                java.util.Map<Object, Object> props = n.getProperties();
                if (props.get(ResearchScreen.ALARM_OF) != null) alarm[0] = true;
                if (props.get(ResearchScreen.WAY_OF) != null) {
                    List<String> said = labelsOf(n);
                    ways.add(new Way(said.isEmpty() ? "" : said.get(0), (String) props.get(ResearchScreen.WAY_OF)));
                }
                if (props.get(ResearchScreen.LANE_OF) != null) lanes.add((String) props.get(ResearchScreen.LANE_OF));
                if (props.get(ResearchScreen.FIELD_OF) != null) fields.add(fieldCard(n, (String) props.get(ResearchScreen.FIELD_OF)));
            });
            return new ResearchPageView(alarm[0], ways, fields, lanes);
        });
    }

    private static FieldCard fieldCard(Node card, String field) {
        String[] icon = {null};
        List<ProblemView> problems = new ArrayList<>();
        List<LeverLine> levers = new ArrayList<>();
        FrameBench.walk(card, m -> {
            if (!PagePictures.shown(m)) return;
            if (icon[0] == null && m instanceof javafx.scene.shape.SVGPath path) icon[0] = path.getContent();
            Object problem = m.getProperties().get(ResearchScreen.PROBLEM_OF), lever = m.getProperties().get(ResearchScreen.LEVER_OF);
            if (problem != null) problems.add(new ProblemView((String) problem, labelsOf(m), tipsOf(m)));
            if (lever != null) {
                boolean[] shut = {false};
                FrameBench.walk(m, k -> shut[0] |= k instanceof Slider && k.isDisable());
                levers.add(new LeverLine((String) lever, labelsOf(m), shut[0]));
            }
        });
        return new FieldCard(field, icon[0], labelsOf(card), problems, levers);
    }

    /** Every tooltip (Kept.tipOf) and every (i) popover text under a node, in walk order (each popover opened and put away). */
    private static List<String> tipsOf(Node under) {
        List<String> out = new ArrayList<>();
        FrameBench.walk(under, n -> {
            if (!PagePictures.shown(n)) return;
            javafx.scene.control.Tooltip t = Kept.tipOf(n);
            if (t != null && t.getText() != null && !t.getText().isBlank()) out.add(t.getText());
            if (n instanceof javafx.scene.shape.SVGPath path && Icons.INFO.equals(path.getContent())) {
                Node button = n;
                while (button != null && button != under && button.getOnMouseClicked() == null) button = button.getParent();
                if (button != null && button.getOnMouseClicked() != null) {
                    Pieces.closePopover();
                    FrameBench.click(button);
                    for (javafx.stage.Window w : javafx.stage.Window.getWindows()) {
                        if (w instanceof javafx.stage.Popup pop && pop.isShowing()) {
                            for (Node c : pop.getContent()) out.addAll(labelsOf(c));
                        }
                    }
                    Pieces.closePopover();
                }
            }
        });
        return out;
    }

    /** The words on the page that take more than one line: a label that wraps whose height is over a line and a half of its own font's (the muted prose under a figure is one line at most). */
    public List<String> wrappedWords() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            walkPage(n -> {
                if (!(n instanceof javafx.scene.control.Label l) || !l.isWrapText() || l.getText() == null || l.getText().isBlank() || !PagePictures.shown(n)) return;
                javafx.scene.text.Text one = new javafx.scene.text.Text("Ag");
                one.setFont(l.getFont());
                if (l.getHeight() - l.getInsets().getTop() - l.getInsets().getBottom() > 1.5 * one.getLayoutBounds().getHeight()) out.add(l.getText());
            });
            return out;
        });
    }

    /** What the hub's row of this area has beside it as its second way in: its words and its door ("A school" and "Build/Education"), or null where it has none. */
    public String needsLink(String area) throws Exception {
        return FollowBench.fx(() -> {
            for (PolicyScreen.Need n : frame.ui.policyScreen.needs()) {
                if (area.equals(n.area()) && n.also() != null) return n.also().words() + " -> " + n.also().door().area() + "/" + n.also().door().page();
            }
            return null;
        });
    }

    /* ----- the pulses ----- */

    private void act(Runnable r) throws Exception {
        FollowBench.fx(() -> {
            r.run();
            return null;
        });
        for (int i = 0; i < 3; i++) {
            Thread.sleep(30);
            FollowBench.fx(() -> {
                javafx.scene.Scene sc = frame.ui.frame.sheet.getScene();
                if (sc != null) {
                    sc.getRoot().applyCss();
                    sc.getRoot().layout();
                }
                return null;
            });
        }
    }
}
