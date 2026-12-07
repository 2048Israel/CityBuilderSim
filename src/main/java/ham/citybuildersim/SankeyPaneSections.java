package ham.citybuildersim;

import ham.citybuildersim.ui.KeptBench;
import ham.citybuildersim.ui.SankeyPane;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Pane;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static ham.citybuildersim.KeptCheck.fx;
import static ham.citybuildersim.SankeyCheck.check;
import static ham.citybuildersim.SankeyCheck.out;

/**
 * SankeyCheck's sections 4 and 5: ui.SankeyPane on the page, kept across the clock's redraw, and its camera.
 *
 * WHY (UX24, 2026-12-03). The pane needs the toolkit and a city with pages; sections 1 to 3 need neither, so these two stand
 * in a class of their own and SankeyCheck runs them last. They borrow KeptCheck's picture months (picturesKept, againstNewHeld)
 * rather than copy them, so the pane is held to what the refinery's and the industries' pictures are held to.
 */
final class SankeyPaneSections {

    private SankeyPaneSections() {
    }

    /** The zooms every width is footed at: fit, 200% and 400%. */
    static final double[] ZOOMS = {1, 2, 4};

    /** The zooms the hairline count is read at, fit to the most: it never rises along them. */
    static final double[] HAIRLINE_ZOOMS = {1, 1.25, 1.5625, 2, 2.5, 3, 4, 5, 6, 8};

    /** A px, for a box in view. */
    static final double PX = .5;

    /** Sections 4 and 5, the toolkit started (SankeyCheck.main starts it). */
    static void run() throws Exception {
        Game g = town();
        KeptBench bench = fx(() -> new KeptBench(g));
        List<String> busiest = busiest(g);
        String key = busiest.get(0), other = busiest.get(1);
        String name = g.getSectors().byKey(key).label();
        String books = KeptBench.sectorPages().get(1);
        KeptBench.Page river = fx(() -> bench.tradeRiverPage("Trade's month on the river"));
        KeptBench.Page picture = fx(() -> bench.sectors("the books' Picture of " + name, key, books, false));
        out.printf("the pane's town at month %d: Trade's river, and %s's books' Picture (%d links; %s's the other)%n", g.getMonth(), name,
                links(g, g.getSectors().byKey(key)), other);
        int was = KeptCheck.fails;
        if (SankeyCheck.runs(4)) kept(g, bench, river, picture);
        if (SankeyCheck.runs(5)) camera(g, bench, river, picture, key, other, books);
        if (SankeyCheck.runs(5)) tagOwnership();
        if (SankeyCheck.runs(5)) presentation(g);
        SankeyCheck.fails += KeptCheck.fails - was;
    }

    /** The playtest's young town, founded on scratch of its own (section 3's became the city of millions). */
    static Game town() throws Exception {
        PrintStream real = System.out;
        System.setOut(SankeyCheck.QUIET);
        try {
            return LongPlaytest.probeTodayCity(GameFiles.scratch("sankeycheck-pane"), null);
        } finally {
            System.setOut(real);
        }
    }

    /** The links of a sector's money Sankey this month, as The books' Picture draws it (SectorScreen.moneyCard's own call). */
    static int links(Game g, Sector s) {
        SectorBooks books = g.getSectorBooks();
        return SectorStatements.sankey(s.statementFormat(), books.get(s), books.previous(s), books.debt(s.key()), SectorFlow.of(g, s)).links().size();
    }

    /** The sectors whose books' Picture draws the most links this month, the most first. */
    static List<String> busiest(Game g) {
        List<Sector> all = new ArrayList<>(g.getSectors().all());
        all.sort((a, b) -> Integer.compare(links(g, b), links(g, a)));
        List<String> keys = new ArrayList<>();
        for (Sector s : all) keys.add(s.key());
        return keys;
    }

    /** The first Sankey on the page, or null. */
    static Pane pane(KeptBench bench) {
        List<Pane> on = bench.sankeyPanes();
        return on.isEmpty() ? null : on.get(0);
    }

    /* =====================================================================
       4. THE PANE IS KEPT
       ===================================================================== */

    static void kept(Game g, KeptBench bench, KeptBench.Page river, KeptBench.Page picture) throws Exception {
        out.println("--- 4. the pane is kept: the same SankeyPane across the clock's redraw, nothing painted on a month its Sankey did not move, "
                + "the scroll held ---");
        KeptCheck.picturesKept(g, bench, river, "Trade's river", KeptBench::sankeyPanes, true);
        KeptCheck.picturesKept(g, bench, picture, "the books' Picture Sankey", KeptBench::sankeyPanes, true);
        for (KeptBench.Page page : List.of(river, picture)) {
            Object[] r = fx(() -> {
                bench.home(page);
                bench.drawKept(page);
                bench.passes();
                bench.settle();
                ScrollPane sp = bench.pageScroller();
                if (sp == null) return null;
                double room = sp.getContent().getLayoutBounds().getHeight() - sp.getViewportBounds().getHeight();
                sp.setVvalue(.6);
                bench.passes();
                double put = sp.getVvalue();
                Pane before = pane(bench);
                KeptCheck.month(g);
                bench.drawKept(page);
                bench.passes();
                // The scroller keeps the pixel it is at when the content grows or shrinks, so its fraction may move: a reset would be 0.
                boolean stayed = bench.pageScroller() == sp && sp.getVvalue() > 0;
                return new Object[]{room, put, stayed, sp.getVvalue(), before != null && pane(bench) == before};
            });
            check(page.name() + ": the page has its scroller", r != null);
            if (r == null) continue;
            out.printf("  %s: %.0f px to scroll, put at %.2f, at %.2f after a month%n", page.name(), (double) r[0], (double) r[1], (double) r[3]);
            check(page.name() + ": the scroll stays where it was put across a month's redraw", (boolean) r[2] && (double) r[1] > .1,
                    String.format("put %.2f, then %.2f", (double) r[1], (double) r[3]));
            check(page.name() + ": ...and the same SankeyPane is handed back", (boolean) r[4]);
        }
    }

    /* =====================================================================
       5. THE CAMERA
       ===================================================================== */

    static void camera(Game g, KeptBench bench, KeptBench.Page river, KeptBench.Page picture, String key, String other, String books)
            throws Exception {
        out.println("--- 5. the camera: a zoomed, panned redraw equals a page built new, every width foots at fit, 200% and 400%, the hairlines "
                + "only open, fit on open, a double-click focuses ---");
        hairlineFixture();
        for (KeptBench.Page page : List.of(river, picture)) {
            String what = page.name();
            KeptCheck.arrive(bench, page);

            // Fit on open: the camera at 1 and every box inside the view.
            String fit = fx(() -> fitFault(pane(bench)));
            check(what + ": the Sankey opens at fit, every box in view", fit == null, fit);

            // A zoom and a pan, held across a month's redraw and a page built new.
            Object[] z = fx(() -> {
                Pane p = pane(bench);
                SankeyPane s = (SankeyPane) p;
                s.zoomAt(s.viewWidth() * .3, s.viewHeight() * .5, 2.5);
                s.camera().set(s.camera().zoom(), s.camera().x() + 37, s.camera().y() + 21);
                bench.drawKept(page);
                bench.passes();
                String put = s.camera().toString();
                KeptCheck.month(g);
                bench.drawKept(page);
                bench.passes();
                String month = s.camera().toString();
                boolean same = pane(bench) == p;
                String d = KeptCheck.againstNewHeld(bench, page, false);
                String fresh = s.camera().toString();
                return new Object[]{put, month, same, d, fresh};
            });
            out.printf("  %s: the camera put at %s, %s after a month, %s after a page built new%n", what, z[0], z[1], z[4]);
            check(what + ": a redraw at a zoom and a pan hands back the same pane", (boolean) z[2]);
            check(what + ": ...the camera does not move across the clock's redraw", z[0].equals(z[1]), z[0] + " then " + z[1]);
            check(what + ": ...and the page equals a page built new at the same camera", z[3] == null, z[3]);
            check(what + ": ...whose camera is the screen's, unmoved", z[0].equals(z[4]), z[0] + " then " + z[4]);

            // Every width foots at fit, 200% and 400%, as painted; hairline() is the layout's own at each.
            List<String> foot = new ArrayList<>(), own = new ArrayList<>();
            for (double zoom : ZOOMS) {
                String[] r = fx(() -> {
                    SankeyPane s = (SankeyPane) pane(bench);
                    s.camera().set(zoom, 0, 0);
                    bench.drawKept(page);
                    bench.passes();
                    Sankey.Layout L = s.laidOut();
                    List<String> faults = SankeyCheck.layoutFaults(s.sankey(), L);
                    if (Math.abs(L.width() - s.viewWidth() * zoom) > PX) faults.add(0, "laid out " + L.width() + " wide, not the view's at the zoom");
                    return new String[]{faults.isEmpty() ? null : faults.get(0), ownFault(L)};
                });
                if (r[0] != null) foot.add(zoom + "x: " + r[0]);
                if (r[1] != null) own.add(zoom + "x: " + r[1]);
            }
            check(what + ": every width foots as painted at fit, 200% and 400%", foot.isEmpty(), foot);
            check(what + ": ...and hairline() is the bands each layout draws at MIN_PX, its count and its sum", own.isEmpty(), own);
            String rises = fx(() -> {
                SankeyPane s = (SankeyPane) pane(bench);
                return hairlineRise(s.sankey(), s.viewWidth(), s.viewHeight());
            });
            check(what + ": the hairline count never rises as the zoom rises, fit to " + Math.round(SankeyPane.MOST_ZOOM * 100) + "%",
                    rises == null, rises);

            // A double-click on the smallest box puts it in view, zoomed in on.
            String[] focus = fx(() -> {
                SankeyPane s = (SankeyPane) pane(bench);
                s.camera().fit();
                bench.drawKept(page);
                bench.passes();
                Sankey.Box least = null;
                for (Sankey.Box b : s.laidOut().boxes()) if (least == null || b.h() < least.h()) least = b;
                if (least == null) return new String[]{"no box", ""};
                KeptBench.sankeyClick(s, least.key(), 2);
                bench.passes();
                String fault = inView(s, least.key());
                if (fault == null && s.camera().zoom() <= 1 && least.h() < s.viewHeight() * .25) fault = "not zoomed on";
                return new String[]{fault, least.key() + " (" + Math.round(least.h()) + " px at fit), " + s.camera()};
            });
            out.println("  " + what + ": a double-click on " + focus[1]);
            check(what + ": a double-click on a node puts that node in view, zoomed in on", focus[0] == null, focus[0]);

            // Fit on open again: the river's chip, another business's page and back.
            String back = page == river
                    ? fx(() -> {
                        bench.tradeRiverChip();
                        bench.drawKept(page);
                        bench.passes();
                        return fitFault(pane(bench));
                    })
                    : fx(() -> {
                        bench.sectorsOpen(other, books, false);
                        bench.drawKept(page);
                        bench.passes();
                        bench.sectorsOpen(key, books, false);
                        bench.drawKept(page);
                        bench.passes();
                        return fitFault(pane(bench));
                    });
            check(what + (page == river ? ": the river's chip picked while zoomed opens it at fit again"
                    : ": another business's page and back opens it at fit again"), back == null, back);
        }
    }

    /** Null where the pane stands at fit with every box inside its view, else what is not. */
    static String fitFault(Pane p) {
        if (!(p instanceof SankeyPane s)) return "no Sankey on the page";
        if (s.camera().zoom() != 1 || s.camera().x() != 0 || s.camera().y() != 0) return "the camera at " + s.camera();
        for (Sankey.Box b : s.laidOut().boxes()) {
            String f = inView(s, b.key());
            if (f != null) return f;
        }
        return null;
    }

    /** Null where this node's box, as painted, stands inside the view at the camera, else where it stands. */
    static String inView(SankeyPane s, String key) {
        Sankey.Box b = s.laidOut().box(key);
        if (b == null) return key + " is not laid out";
        double x = b.x() - s.camera().x(), y = b.y() - s.camera().y();
        boolean in = x >= -PX && x + b.w() <= s.viewWidth() + PX && y >= -PX && y + b.h() <= s.viewHeight() + PX;
        return in ? null : String.format("%s stands at (%.1f, %.1f) %.1f by %.1f in a view %.0f by %.0f", key, x, y, b.w(), b.h(),
                s.viewWidth(), s.viewHeight());
    }

    /** Null where hairline() counts and sums exactly the bands under MIN_PX at the layout's scale, each drawn MIN_PX thick. */
    static String ownFault(Sankey.Layout L) {
        int n = 0;
        double sum = 0;
        for (Sankey.Ribbon r : L.ribbons()) {
            if (r.link().amount() * L.scale() >= Sankey.MIN_PX) continue;
            n++;
            sum += r.link().amount();
            if (Math.abs(r.thickness() - Sankey.MIN_PX) > 1e-9) return r.link().from() + " to " + r.link().to() + " is " + r.thickness() + " px";
        }
        Sankey.Hairline h = L.hairline();
        return h.count() == n && Math.abs(h.sum() - sum) <= 1e-9 * Math.max(1, sum) ? null
                : "hairline() says " + h.count() + " and " + h.sum() + ", the layout draws " + n + " and " + sum;
    }

    /** Null where the hairline count does not rise along HAIRLINE_ZOOMS, else where it does. */
    static String hairlineRise(Sankey s, double w, double h) {
        int was = Integer.MAX_VALUE;
        double at = 0;
        for (double z : HAIRLINE_ZOOMS) {
            int n = s.layout(w * z, h * z).hairline().count();
            if (n > was) return n + " at " + z + "x after " + was + " at " + at + "x";
            was = n;
            at = z;
        }
        return null;
    }

    /** A real rendered, model-free transition that used to leave Label.graphic detached from its skin. */
    static void tagOwnership() throws Exception {
        KeptBench.SankeyTagOwnership r = fx(KeptBench::sankeyTagOwnership);
        check("an iconless first-column refund tag comes and goes with unique tag keys", r.condition(), r);
        check("...the same Sankey pane survives all three transitions", r.samePane(), r);
        check("...all four graphics remain attached to their owning labels at every transition",
                java.util.Arrays.equals(r.graphics(), new int[]{4, 4, 4})
                        && java.util.Arrays.equals(r.detached(), new int[]{0, 0, 0}),
                java.util.Arrays.toString(r.graphics()) + " attached counts, detached " + java.util.Arrays.toString(r.detached()));
        check("...kept and fresh signatures agree after each transition", r.signatures(), r);
        check("...kept and fresh pixels are identical after each transition", r.pixels(), r);
    }

    /** The real river retains its ordinary presentation while the chain opts in. */
    static void presentation(Game g) throws Exception {
        KeptBench.SankeyPresentation r = fx(() -> KeptBench.sankeyPresentation(g));
        out.println("presentation counts: " + r);
        check("TradeRiver fires globe and unrelated box/label conditions", r.globes() > 0 && r.unrelatedBoxes() > 0 && r.unrelatedLabels() > 0, r);
        check("ordinary TradeRiver globe boxes are not hatched", r.hatched() == 0, r.hatched());
        check("ordinary node hover never dims unrelated boxes or labels", r.dimBoxes() == 0 && r.dimLabels() == 0,
                r.dimBoxes() + " boxes, " + r.dimLabels() + " labels");
        check("ordinary node hover still lights and dims ribbons", r.litRibbons() > 0 && r.dimRibbons() > 0 && r.ribbons(), r);
        check("ChainPane still hatches globe boxes", r.chainHatches(), r);
        check("ChainPane still lights selected paths and abroad node marks", r.chainLights(), r);
        check("all ordinary factories reset reused chain styling and ChainPane restores it", r.transitions(), r);
        check("reused and fresh ordinary drawers have equal signatures", r.fresh(), r);
    }

    /** A Sankey with a band too thin to see at fit: the zoom opens it, and the pane's count is its layout's. */
    static void hairlineFixture() throws Exception {
        Sankey s = Sankey.builder(Sankey.Unit.MONEY)
                .node(SankeyCheck.node("a", 0)).node(SankeyCheck.node("b", 0)).node(SankeyCheck.node("m", 1)).node(SankeyCheck.node("z", 2))
                .flow("a", "m", 1000).flow("b", "m", 3).flow("m", "z", 1003).build();
        Object[] r = fx(() -> {
            SankeyPane p = SankeyPane.of(s, SankeyPane.PANEL, SankeyPane.TALL, null);
            new Scene(p);
            int[] counts = new int[ZOOMS.length];
            List<String> foot = new ArrayList<>();
            for (int i = 0; i < ZOOMS.length; i++) {
                p.camera().set(ZOOMS[i], 0, 0);
                p.set(s, SankeyPane.PANEL);
                counts[i] = p.laidOut().hairline().count();
                List<String> f = SankeyCheck.layoutFaults(p.sankey(), p.laidOut());
                if (!f.isEmpty()) foot.add(ZOOMS[i] + "x: " + f.get(0));
            }
            return new Object[]{counts, foot, hairlineRise(p.sankey(), p.viewWidth(), p.viewHeight())};
        });
        int[] counts = (int[]) r[0];
        out.printf("  a band of 3 beside 1,000: %d hairline(s) at fit, %d at 200%%, %d at 400%%%n", counts[0], counts[1], counts[2]);
        check("a band too thin at fit is a hairline, and the camera opens it by 400%", counts[0] == 1 && counts[2] == 0,
                java.util.Arrays.toString(counts));
        check("...its pane foots at every zoom", ((List<?>) r[1]).isEmpty(), r[1]);
        check("...and its hairline count never rises as the zoom rises", r[2] == null, r[2]);
    }
}
