package ham.citybuildersim;

import ham.citybuildersim.ui.AlertsBench;
import ham.citybuildersim.ui.ConstructionBench;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.KeptBench;
import ham.citybuildersim.ui.Money;
import ham.citybuildersim.ui.Palette;
import ham.citybuildersim.ui.PolicyBench;
import javafx.animation.Animation;
import javafx.application.Platform;
import javafx.scene.layout.Pane;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/**
 * The People page kept between redraws (study UP4, docs/studies/spec-screens-in-place.md): each
 * month's redraw run over last month's nodes ends exactly where a page built new would, and costs
 * a fraction of it.
 *
 * WHY THIS EXISTS. A kept page (ui.Kept) runs the screen's own drawing code every month over the
 * nodes it made the month before. What can go wrong is what a node carries from one month into the
 * next: a value set under a condition that no longer holds, a list added to, a listener added
 * twice, a picture told only half its new figures. None of it shows on the month it is written;
 * all of it shows as a page that is not the page the city would draw. So this draws the page both
 * ways at every month of a played stretch and compares them - every node's words, style, the
 * values code set, handlers, tooltip and place, and at some months every pixel. What it costs is
 * KeptTimingCheck's since FS4, so that this harness is correctness alone (its sections 5, 10, 13, 20,
 * 24, 28, 32, 39, 43, 52, 68, 81 and 90 are there, under their numbers, on this harness's city).
 *
 * It needs the JavaFX toolkit but no window: the page is laid out on a scene of its own
 * (ui.KeptBench). Where the toolkit cannot start (the cloud has no display) it says so in one line
 * and exits 0.
 *
 * What it has to prove (FS5: the detailed premises live beside their sections and in their assertion labels):
 *
 * The kept law is common to every page: the same top nodes, no allocation on an unchanged draw,
 * HANDED_BACK of the nodes drawn again, and equality to a page built new. The signature includes
 * words, styles, values, handlers, tooltips and layout. Pixels use SHADE_LEVELS and SHADED_SHARE.
 * A deliberately spoiled figure must differ, and the following kept redraw must repair it.
 * Choices exercise folds, views, controls and model actions; opened folds must add to the page.
 * Controls keep the same node and the player's typed or dragged value until release commits it.
 * Hover looks persist under a still pointer and clear when it leaves; tooltips keep their identity.
 * KBP1 blocks and KRT1 layout differences are traced with the model and clock held still:
 * recurring faults stay hard, and permitted nonrepeating readings are printed and counted.
 *
 * Sections (each method gives its fixture and each assertion gives the complete law):
 *   1-4. People: retention, signatures, pictures and reshaping.
 *   6-9. Chrome: header and rail retention, signatures, pictures and changing screens.
 *  11-12. The header and the three panels kept and equal to freshly built panels.
 *  14-19. City History: kept pages, signatures, pictures, charts, controls and changing views; 14b (UX23-C) the big
 *         chart's picker, open and searched, kept across a month.
 *  21-23. Infrastructure: kept pages, equality and reshaping.
 *  25-27. Services: kept pages, equality and reshaping.
 *  29-31. Land: kept pages, equality and reshaping.
 *  33-34. Land's shortfall pages and controls keep the player's hand.
 *  35-38. Build: kept pages, equality, pictures and changing choices on caused building states.
 *  40-42. Construction: kept pages, equality and reshaping, with works deliberately on site.
 *  44-45. Build's refused orders, funding pages and held controls.
 *  46-49. Sectors: kept pages, signatures, pictures and reshaping of the businesses and statements.
 *  50-51. Industry pictures retain identity, repaint only changed figures, and count up by speed.
 *  53-54. Sectors' controls and hover; the clock redraws the screen shown.
 *  55-57. Bank: kept pages, signatures, pictures, statements, folds and views, wide and in the panel; KBP1 traced held still.
 *  58-60. Finances: kept pages, equality and choices; the fixture books every kind of paper.
 *  61-63. Fund: kept pages, equality, portfolios, lots, tickets, search and activity.
 *         A new lot settles through the book; its page and both reviews are watched past settlement.
 *  64-67. Money pictures, count-up, held boxes, hover and tooltips.
 *  69-71. Government: kept pages, equality, folds, lines and policy doors.
 *  72-74. Trade: kept pages, equality, nations, folds, controls and the currency warning's bound; in the panel too (UX12).
 *  75-77. Policy: kept pages, equality and all choices, with a zone caused when needed.
 *  78-80. Policy's held dials, Trade's count-up, and the three screens' hover and tooltip identity.
 *  82-84. Household money: kept pages, pictures, signatures, cells, folds and views.
 *  85-87. Rankings: kept pages, pictures, signatures and every choice; the read awaits its worker.
 *  88-89. The clock never rebuilds a rail screen; Household money and Rankings keep hover and tooltips.
 *  91. Door cards set their hand style once per draw, whole.
 *  92-93. Unchanged pages set no property twice; real show methods retain their page and pool.
 *  94-96. Research equipment and grants: kept pages, signatures, pictures, folds and choices.
 *  97-98. Research wording and count-up at the clock's speed.
 *  99-101. Research's one page (figures, field cards, dials, what is counted): equality and reshaping on caused research states.
 * 102. Optional state and constraints reset once; handlers, cursors and held thumbs survive redraws.
 *      Retired pages and comparison roots release; objects leave KEPT_HEAP_SHARE's suite-heap margin,
 *      with software canvas render targets measured separately, without moving the heap dial.
 * 103. Caused FB2 regressions: buyback resolution, header geometry, bar labels, Partners and Search,
 *      and Government's recurring lines retained after one-off lines fill a parked scope.
 * 104-106. Bank's choice and the central bank's pages: kept pages, equality, pictures and reshaping (CBK1), wide and in the panel.
 * 107. Build's pages wide and their filters, sorts and folds, after every other page (UX7).
 * 114. UX23's docked pages (slice 18): Who pays, a promise's page, Pull down's picker with its find box and its staging card, each docked beside the panel, drawn, a month played and drawn
 *      again: the same nodes (none new) and the dock's scroll at its pixel (PageDock).
 * 115. HO5's households' homes: THEIR HOMES on Household money (four figures, stage rows, two sentences) and the families' two books on Lending (THE FAMILIES' CARDS, THE FAMILIES'
 *      MORTGAGES), wide and in the panel, on a city with owners and both books: the page says the view's words, a month played and redrawn keeps the nodes and the scroll and equals a page built new.
 * 108-112. UX21's redrawn pages (S8a): Sectors' three tabs and the list's orders, a sector's The month and Investors (the share's ladder and its Order book fold) wide and in the panel,
 *      Infrastructure's four modes, the land office's Buy ground with a row's funding unfolded, and its Zoning tab with the picker open.
 *
 * WHY (FS5): the old header repeated several hundred lines of these methods' premises and labels;
 * this section map keeps the assertions discoverable while paying for the new checks machinery.
 */
public class KeptCheck {

    static int fails = 0;

    static void check(String label, boolean ok) {
        checks++;
        if (!ok) fails++;
        System.out.printf("%-72s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** The same, with what was found printed under a failure (R3b, sections 99 to 101). */
    static void check(String label, boolean ok, String found) {
        check(label, ok);
        if (!ok && found != null) System.out.println("       found: " + found);
    }

    /** The months the city is played to before the page is watched: a city with a history, households of every shape, a full ladder. */
    static final int CITY_MONTHS = 600;

    /** The months watched, kept against new: two years and a month, so a January and a year's turn are among them. */
    static final int MONTHS = 25;

    /** Where a month's log goes while month() runs it: nowhere. */
    private static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    static <T> T fx(Callable<T> c) throws Exception {
        FutureTask<T> t = new FutureTask<>(c);
        Platform.runLater(t);
        return t.get(10, TimeUnit.MINUTES);
    }

    /** The toolkit started, or why not (then this harness has nothing to run on): the one start, FollowBench's (GB5). */
    static String startJavaFx() { return FollowBench.startJavaFx(); }

    /** What is done after every month played, with the log off, while a fixture has to be held through the months (KP3: the city's sites); null for nothing. */
    static Runnable afterMonth;

    /** A month, as the clock runs it, its log kept off this harness's output. */
    static void month(Game g) {
        PrintStream real = System.out;
        System.setOut(QUIET);
        try {
            g.toggleNextMonth();
            if (afterMonth != null) afterMonth.run();
        } finally {
            System.setOut(real);
        }
    }

    /** A call made with the game's narration kept off this harness's output (a purchase tells the log what it bought). */
    static <T> T quietly(Callable<T> call) throws Exception {
        PrintStream real = System.out;
        System.setOut(QUIET);
        try {
            return call.call();
        } finally {
            System.setOut(real);
        }
    }

    /** The first line where two signatures part, or null when they are the same. */
    static String firstDifference(List<String> kept, List<String> fresh) {
        int n = Math.min(kept.size(), fresh.size());
        for (int i = 0; i < n; i++) {
            if (!kept.get(i).equals(fresh.get(i))) {
                // Shown from where the two lines part, so a long line's difference is not cut off.
                int k = 0;
                String a = kept.get(i), b = fresh.get(i);
                while (k < a.length() && k < b.length() && a.charAt(k) == b.charAt(k)) k++;
                int from = Math.max(0, k - 60);
                String head = from > 0 ? "..." : "";
                // Where the node is: the start of the line (its depth, class, words and style), which a long line's tail does not show.
                String start = from > 0 ? "\n      node:  " + a.substring(0, Math.min(from, 110)) + (from > 110 ? "..." : "") : "";
                // ...and how many more lines part (a wrapped label's height parts one line, a node made or lost parts the rest), the next of them in full.
                int more = 0, next = -1;
                for (int j = i + 1; j < n; j++) {
                    if (kept.get(j).equals(fresh.get(j))) continue;
                    more++;
                    if (next < 0) next = j;
                }
                String rest = more == 0 ? "" : "\n      " + more + " more line(s) part, the next " + next + ":\n      kept:  " + clip(kept.get(next).strip())
                        + "\n      fresh: " + clip(fresh.get(next).strip());
                return "line " + i + " (from character " + from + ")" + start + "\n      kept:  " + head + clip(a.substring(from))
                        + "\n      fresh: " + head + clip(b.substring(from)) + rest;
            }
        }
        if (kept.size() != fresh.size()) return "kept has " + kept.size() + " lines, fresh " + fresh.size();
        return null;
    }

    /** A snapshot (width, height, then ARGB) written as a PNG, for -Dkeptcheck.out=DIR: the two pages a pixel check found apart. */
    static void png(int[] px, java.nio.file.Path to) throws java.io.IOException {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(px[0], px[1], java.awt.image.BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, px[0], px[1], px, 2, px[0]);
        java.nio.file.Files.createDirectories(to.getParent());
        javax.imageio.ImageIO.write(img, "png", to.toFile());
    }

    /**
     * The most a pixel of the kept page may differ from the new page's, in any channel, out of 255:
     * the edge of a small shape a kept picture moved to another place on the page is shaded by the
     * renderer's cached outline a level or two apart from a shape drawn there new (People's
     * household tiles, reused by their shape wherever the sort puts them, measured up to 30 and 58
     * on single edge pixels of the half-filled dots of a moved tile at months 617 and 630). A wrong
     * figure, colour or bar is far past it in level or in count.
     */
    static final int SHADE_LEVELS = 64;

    /** ...and at most this share of the page's pixels may differ at all (114 and 110 of 2.8 million measured). */
    static final double SHADED_SHARE = 0.001;

    /** Whether two snapshots are the same picture: the same size, no pixel past SHADE_LEVELS, few past none. */
    static boolean alike(int[] a, int[] b) {
        if (a[0] != b[0] || a[1] != b[1]) return false;
        int n = 0;
        for (int i = 2; i < a.length; i++) {
            if (a[i] == b[i]) continue;
            n++;
            for (int s = 0; s < 32; s += 8) if (Math.abs(((a[i] >> s) & 255) - ((b[i] >> s) & 255)) > SHADE_LEVELS) return false;
        }
        return n <= SHADED_SHARE * (a.length - 2);
    }

    /** Where two snapshots part: their sizes, or how many pixels differ and the box round them. */
    static String pixelDifference(int[] a, int[] b) {
        if (a[0] != b[0] || a[1] != b[1]) return a[0] + "x" + a[1] + " against " + b[0] + "x" + b[1];
        int w = a[0], h = a[1], n = 0, x0 = w, y0 = h, x1 = -1, y1 = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (a[2 + y * w + x] != b[2 + y * w + x]) {
                    n++;
                    x0 = Math.min(x0, x);
                    y0 = Math.min(y0, y);
                    x1 = Math.max(x1, x);
                    y1 = Math.max(y1, y);
                }
            }
        }
        return n + " pixels, in " + x0 + "," + y0 + " to " + x1 + "," + y1;
    }

    static String clip(String s) {
        return s.length() > 300 ? s.substring(0, 300) + "..." : s;
    }

    static double median(List<Double> v) {
        List<Double> s = new ArrayList<>(v);
        Collections.sort(s);
        return s.isEmpty() ? Double.NaN : s.get(s.size() / 2);
    }

    /** The screens the chrome is shown on, one a month: the tab lit on the rail follows, and the last is a game menu (no clock, no rail). */
    static final String[] CHROME_SCREENS = {"showPopulationInfoMenu", "showLandMenu", "showSectorMenu", "showBankMenu",
            "showHistoryMenu", "showPolicyMenu", "showMainMenu"};

    /** Sections 6 to 10 (UP2): real refreshHeader/refreshTabRail, kept and fresh on their own scenes. */
    static void chrome(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 6: the chrome is kept ---");
        fx(() -> {
            bench.clock(true, null);
            bench.speed(3);
            bench.screen(CHROME_SCREENS[0]);
            return null;
        });
        int[] first = fx(() -> {
            bench.drawChromeKept();
            bench.chromePasses();
            return bench.chromeCounts();
        });
        int firstMade = first[0] + first[2] + first[4];
        System.out.printf("  the first draw made %d nodes through Kept (the header's %d, the envelope's %d, the rail's %d)%n",
                firstMade, first[0], first[2], first[4]);
        int sameTops = 0, quiet = 0, madeMost = 0;
        Redraws chromeMonths = new Redraws(first[0] + first[1] + first[2] + first[3] + first[4] + first[5]);
        long back = 0;
        for (int m = 1; m <= MONTHS; m++) {
            Object[] r = fx(() -> {
                List<javafx.scene.Node> before = bench.chromeTops();
                month(g);
                bench.drawChromeKept();
                bench.chromePasses();
                int[] c = bench.chromeCounts();
                bench.drawChromeKept();
                bench.chromePasses();
                int[] unchanged = bench.chromeCounts();
                check("an unchanged chrome draw creates no node", unchanged[0] + unchanged[2] + unchanged[4] == 0);
                return new Object[]{before.equals(bench.chromeTops()), c[0] + c[2] + c[4], c[1] + c[3] + c[5]};
            });
            if ((boolean) r[0]) sameTops++;
            if ((int) r[1] == 0) quiet++;
            madeMost = Math.max(madeMost, (int) r[1]);
            back += (int) r[2];
            chromeMonths.add((int) r[1], (int) r[2]);
        }
        System.out.printf("  %d months: %d nodes handed back a month on average; months that made no node: %d; the most made in one: %d%n",
                MONTHS, back / MONTHS, quiet, madeMost);
        check("each month's redraw keeps the nodes the header and the rail drew (the same top nodes, " + sameTops + " of " + MONTHS + ")",
                sameTops == MONTHS);
        System.out.println("  " + chromeMonths.quietLine());
        check("each month hands back nine in ten of the nodes it draws again, or more (" + chromeMonths.counts() + ")",
                chromeMonths.holds(HANDED_BACK));
        // FS4: the levers the header and the rail answer to, pulled one at a time with no month landing - the clock stopped with a line
        // saying why, the speed's rung, the screen on show (and a game menu, with no clock and no rail), a notice raised - each redraw
        // handing back nine in ten of what it draws again; and each put back the same way.
        Notice lever = new Notice("keptcheck-lever", "Kept check lever", List.of("a lever"), g.getMonth());
        String[][] levers = {{"the clock stopped, saying why", "stop"}, {"the speed's rung moved", "speed"},
                {"another screen on show", "screen"}, {"a game menu on show", "menu"}, {"a notice raised", "notice"},
                {"the notice put away", "unnotice"}, {"the clock running again, the first screen back", "back"}};
        Redraws pulled = new Redraws(fx(() -> {
            int[] c = bench.chromeCounts();
            return c[0] + c[1] + c[2] + c[3] + c[4] + c[5];
        }));
        for (String[] l : levers) {
            int[] c = fx(() -> {
                switch (l[1]) {
                    case "stop" -> bench.clock(false, "Kept check: a lever stopped the clock");
                    case "speed" -> bench.speed(7);
                    case "screen" -> bench.screen(CHROME_SCREENS[2]);
                    case "menu" -> bench.screen(CHROME_SCREENS[CHROME_SCREENS.length - 1]);
                    case "notice" -> g.getInbox().all().add(lever);
                    case "unnotice" -> g.getInbox().all().remove(lever);
                    default -> {
                        bench.clock(true, null);
                        bench.speed(3);
                        bench.screen(CHROME_SCREENS[0]);
                    }
                }
                bench.drawChromeKept();
                bench.chromePasses();
                return bench.chromeCounts();
            });
            pulled.add(c[0] + c[2] + c[4], c[1] + c[3] + c[5]);
            System.out.printf("  %s: %d made, %d handed back%n", l[0], c[0] + c[2] + c[4], c[1] + c[3] + c[5]);
        }
        check("each lever the chrome answers to, pulled with no month landing, hands back nine in ten of the nodes it draws again, or more ("
                + pulled.counts() + ")", pulled.holds(HANDED_BACK));

        System.out.println("\n--- 7 and 8: the kept chrome against a chrome built new, in every state ---");
        List<Integer> shotAt = List.of(1, MONTHS / 2, MONTHS);
        int differ = 0, shotsSame = 0, shotsAlike = 0, envelopeDiffer = 0;
        String firstDiffer = null;
        Notice a = new Notice("keptcheck-a", "Kept check A", List.of("a"), g.getMonth());
        Notice b = new Notice("keptcheck-b", "Kept check B", List.of("b"), g.getMonth());
        for (int m = 1; m <= MONTHS; m++) {
            final int at = m;
            Object[] r = fx(() -> {
                // The states change among the months: the clock running and stopped (stopped itself, or not), the speed's rung,
                // the screen on show (so the tab lit), and a notice raised, read and put away.
                boolean running = at % 4 == 0 || at % 4 == 2;
                bench.clock(running, at % 4 == 1 ? "Kept check: a notice stopped the clock" : null);
                bench.speed(at % 9);
                bench.screen(CHROME_SCREENS[at % CHROME_SCREENS.length]);
                month(g);
                bench.drawChromeKept();
                // ...and the inbox changes after the draw, as a notice read elsewhere does: the envelope is drawn on its own.
                switch (at % 6) {
                    case 1 -> g.getInbox().all().add(a);
                    case 2 -> g.getInbox().all().add(b);
                    case 3 -> g.getInbox().markRead(a, g.getMonth());
                    case 4 -> g.getInbox().markRead(b, g.getMonth());
                    case 5 -> {
                        g.getInbox().all().remove(a);
                        g.getInbox().all().remove(b);
                    }
                    default -> { }
                }
                bench.drawEnvelope();
                bench.chromePasses();
                List<String> kept = bench.chromeSignature();
                int[][] keptPx = shotAt.contains(at) ? bench.chromePixels() : null;
                bench.showFreshChrome();
                List<String> fresh = bench.chromeSignature();
                int[][] freshPx = shotAt.contains(at) ? bench.chromePixels() : null;
                bench.restoreKeptChrome();
                return new Object[]{firstDifference(kept, fresh), keptPx, freshPx};
            });
            if (r[0] != null) {
                differ++;
                if (firstDiffer == null) firstDiffer = "month " + g.getMonth() + " (" + at + "), " + r[0];
            }
            if (r[1] != null) {
                int[][] k = (int[][]) r[1], f = (int[][]) r[2];
                for (int i = 0; i < 2; i++) {
                    if (java.util.Arrays.equals(k[i], f[i])) shotsSame++;
                    if (alike(k[i], f[i])) shotsAlike++;
                    else System.out.println("  " + (i == 0 ? "header" : "rail") + " pixels differ at month " + g.getMonth() + ": " + pixelDifference(k[i], f[i]));
                    if (!java.util.Arrays.equals(k[i], f[i]) && System.getProperty("keptcheck.out") != null) {
                        String to = System.getProperty("keptcheck.out");
                        png(k[i], java.nio.file.Path.of(to, "chrome-kept-" + i + "-m" + g.getMonth() + ".png"));
                        png(f[i], java.nio.file.Path.of(to, "chrome-new-" + i + "-m" + g.getMonth() + ".png"));
                    }
                }
            }
        }
        g.getInbox().all().remove(a);
        g.getInbox().all().remove(b);
        if (firstDiffer != null) System.out.println("  first difference: " + firstDiffer);
        check("the kept chrome's signature equals the new chrome's at every month, through every state (" + differ + " differ)", differ == 0);

        System.out.println("\n--- 8: and its pixels ---");
        System.out.printf("  %d of %d pictures the very same pixels%n", shotsSame, shotAt.size() * 2);
        check("the kept header and rail are the same pictures as the new ones at " + shotAt.size() + " months, to SHADE_LEVELS ("
                + shotsAlike + " of " + shotAt.size() * 2 + ")", shotsAlike == shotAt.size() * 2);

        Object[] spoilt = fx(() -> {
            bench.clock(true, null);
            bench.speed(3);
            bench.screen(CHROME_SCREENS[0]);
            bench.drawChromeKept();
            bench.chromePasses();
            String was = bench.spoilHeader();
            bench.chromePasses();
            List<String> kept = bench.chromeSignature();
            int[][] keptPx = bench.chromePixels();
            bench.showFreshChrome();
            List<String> fresh = bench.chromeSignature();
            int[][] freshPx = bench.chromePixels();
            bench.restoreKeptChrome();
            bench.drawChromeKept();
            bench.chromePasses();
            List<String> mended = bench.chromeSignature();
            return new Object[]{was, firstDifference(kept, fresh), alike(keptPx[0], freshPx[0]), firstDifference(mended, fresh)};
        });
        check("one figure made wrong in the kept header (\"" + spoilt[0] + "\") parts its signature from the new chrome's",
                spoilt[0] != null && spoilt[1] != null);
        check("...and its picture", !(boolean) spoilt[2]);
        check("...and the next kept draw sets it right again", spoilt[3] == null);

        // What the rebuild did by being a rebuild, put back by hand: the focus, and the look under a still pointer.
        Object[] hand = fx(() -> {
            boolean had = bench.focusPlay();
            bench.drawChromeKept();
            boolean kept = bench.headerHasFocus();
            return new Object[]{had, kept};
        });
        if (!(boolean) hand[0]) System.out.println("  the scene would not give the play button the focus here: the focus check is skipped");
        else check("a header node that had the focus loses it at the next kept draw, as the rebuild took it", !(boolean) hand[1]);

        String[] looks = fx(() -> {
            bench.screen(CHROME_SCREENS[0]);
            bench.drawChromeKept();
            bench.chromePasses();
            // The rail's first button (Build; People is the lit tab) and the first tile, each with the pointer put over it.
            javafx.scene.Node button = bench.railChild(0);
            javafx.scene.Node tile = ((javafx.scene.Parent) bench.headerChild(2)).getChildrenUnmodifiable().get(0);
            String buttonRest = button.getStyle(), tileRest = tile.getStyle();
            button.getOnMouseEntered().handle(null);
            tile.getOnMouseEntered().handle(null);
            String buttonHover = button.getStyle(), tileHover = tile.getStyle();
            button.getOnMouseExited().handle(null);
            tile.getOnMouseExited().handle(null);
            KeptBench.hover(button, true);
            KeptBench.hover(tile, true);
            bench.drawChromeKept();
            String buttonUnder = bench.railChild(0).getStyle(), tileUnder = ((javafx.scene.Parent) bench.headerChild(2)).getChildrenUnmodifiable().get(0).getStyle();
            KeptBench.hover(button, false);
            KeptBench.hover(tile, false);
            bench.drawChromeKept();
            String buttonAway = bench.railChild(0).getStyle(), tileAway = ((javafx.scene.Parent) bench.headerChild(2)).getChildrenUnmodifiable().get(0).getStyle();
            return new String[]{buttonRest, buttonHover, buttonUnder, buttonAway, tileRest, tileHover, tileUnder, tileAway};
        });
        check("a rail button drawn again under the pointer keeps its hover look, and loses it when the pointer goes",
                !looks[0].equals(looks[1]) && looks[2].equals(looks[1]) && looks[3].equals(looks[0]));
        check("...and so does a header tile", !looks[4].equals(looks[5]) && looks[6].equals(looks[5]) && looks[7].equals(looks[4]));

        System.out.println("\n--- 9: a city opened forgets the chrome ---");
        int[] again = fx(() -> {
            bench.clock(true, null);
            bench.speed(3);
            bench.drawChromeKept();
            int[] quietCounts = bench.chromeCounts();
            bench.forgetChrome();
            bench.drawChromeKept();
            int[] afterCounts = bench.chromeCounts();
            return new int[]{quietCounts[0] + quietCounts[2] + quietCounts[4], afterCounts[0] + afterCounts[2] + afterCounts[4],
                    afterCounts[1] + afterCounts[3] + afterCounts[5]};
        });
        System.out.printf("  a draw before: %d nodes made; the draw after the forgetting: %d made, %d handed back%n", again[0], again[1], again[2]);
        check("before the forgetting a draw makes few nodes, after it every node is new (" + again[1] + " made, " + again[2] + " handed back)",
                again[0] * 10 <= firstMade && again[2] == 0 && again[1] * 10 >= firstMade * 9L);

        boolean nested = fx(KeptBench::nestedDrawsKeepEach);
        check("a draw within another pool's draw gives each pool its own nodes (the envelope inside the header)", nested);
    }

    /** The panels' states, month by month: the city panel's mode, and which of its sections are open. */
    static void panelStates(KeptBench bench, int at) {
        switch (at % 5) {
            case 0 -> { bench.cityMode(true, false); bench.sectionsAll(true); }
            case 1 -> bench.cityMode(false, false);
            case 2 -> { bench.cityMode(true, false); bench.sectionsAll(false); bench.section("econ", true); bench.section("labour", true); }
            case 3 -> { bench.cityMode(true, false); bench.sectionsAll(false); }
            default -> bench.cityMode(true, true);      // the panel on NEEDS YOU: Summary, whatever is stored
        }
        bench.section("land", at % 2 == 0);              // one section folded and unfolded among the months
    }

    /**
     * Sections 11 to 13: the city panel and the construction panel kept (UP2, slice 2b), each on a scene of its own, beside the
     * header and the rail of 6 to 10. The inbox's list, a third panel, went with UX23: no click drops it down (the Letters are a tab of Alerts).
     */
    static void panels(Game g, KeptBench bench) throws Exception {
        // Buildings to put on site, by the model's own call: three templates that take construction points.
        List<BuildingsTemplate> picks = new ArrayList<>();
        BuildingManager buildings = g.getBuildingManager();
        for (int i = 0; i <= buildings.getMaxTemplateId() && picks.size() < 3; i++) {
            BuildingsTemplate t = buildings.getTemplate(i);
            if (t != null && t.getConstructionPoints() > 0) picks.add(t);
        }
        // The model's own calls cause what the played city may not have: a building opened and one demolished in the stretch.
        System.out.println("\n--- 11: the panels are kept ---");
        int sitesNow = g.getBuildingManager().getUnderConstruction();
        fx(() -> {
            g.getBuildLog().record("Kept Works", 2, g.getMonth());
            g.getDemolitionLog().record("Kept Mill", 3, "Industry", g.getMonth(), 12_000);
            buildings.addStack(picks.get(0), 20_000, false);
            buildings.addStack(picks.get(1), 20_000, false);
            bench.cityMode(true, false);
            bench.sectionsAll(true);
            return null;
        });
        int[] first = fx(() -> {
            bench.drawPanelsKept();
            bench.panelPasses();
            return bench.panelCounts();
        });
        int firstMade = first[0] + first[2];
        System.out.printf("  the first draw made %d nodes through Kept (the city panel's %d, the construction panel's %d);"
                + " %d building(s) under construction%n", firstMade, first[0], first[2], sitesNow);
        int sameTops = 0, quiet = 0, madeMost = 0, withSites = 0;
        Redraws panelMonths = new Redraws(first[0] + first[1] + first[2] + first[3]);
        long back = 0, madeAll = 0;
        for (int m = 1; m <= MONTHS; m++) {
            final int at = m;
            Object[] r = fx(() -> {
                List<javafx.scene.Node> before = bench.panelTops();
                // The logs keep an entry two years: one is put in again now and then, so the stretch has them throughout.
                if (at % 12 == 0) {
                    g.getBuildLog().record("Kept Works", 2, g.getMonth());
                    g.getDemolitionLog().record("Kept Mill", 3, "Industry", g.getMonth(), 12_000);
                }
                month(g);
                bench.drawPanelsKept();
                bench.panelPasses();
                int[] c = bench.panelCounts();
                return new Object[]{before.equals(bench.panelTops()), c[0] + c[2], c[1] + c[3],
                        g.getBuildingManager().getUnderConstruction() > 0};
            });
            if ((boolean) r[0]) sameTops++;
            if ((int) r[1] == 0) quiet++;
            madeMost = Math.max(madeMost, (int) r[1]);
            madeAll += (int) r[1];
            back += (int) r[2];
            if ((boolean) r[3]) withSites++;
            panelMonths.add((int) r[1], (int) r[2]);
        }
        System.out.printf("  %d months: %d nodes handed back a month on average; months that made no node: %d; the most made in one: %d,"
                + " %d in all; months with a building under construction: %d%n", MONTHS, back / MONTHS, quiet, madeMost, madeAll, withSites);
        check("each month's redraw keeps the nodes the two panels drew (the same top nodes, " + sameTops + " of " + MONTHS + ")",
                sameTops == MONTHS);
        System.out.println("  " + panelMonths.quietLine());
        check("each month hands back nine in ten of the nodes it draws again, or more (" + panelMonths.counts() + ")", panelMonths.holds(HANDED_BACK));
        // FS4: a log gains a row when a building opens (the inbox's, a notice raised, was the third panel's, which UX23 took away). Caused here
        // with no month landing, by the model's own call: the redraw shows the row, its words on the panels that were not there before, and hands
        // back nine in ten of what it draws again (the read of a played stretch's openings, "few" against the first draw, went with it). Shown, not
        // made: a build log at its forty rows drops its oldest as it gains one, and its kept scopes hand every node back, rightly.
        String[][] rows = {{"a building's opening recorded in the build log", "log", "Kept Row Works"}};
        for (String[] row : rows) {
            int[] c = fx(() -> {
                int[] was = bench.panelCounts();
                int before = was[0] + was[1] + was[2] + was[3];
                boolean there = bench.panelSignature().stream().anyMatch(line -> line.contains(row[2]));
                g.getBuildLog().record(row[2], 1, g.getMonth());
                bench.drawPanelsKept();
                bench.panelPasses();
                int[] now = bench.panelCounts();
                boolean shown = bench.panelSignature().stream().anyMatch(line -> line.contains(row[2]));
                return new int[]{before, now[0] + now[2], now[1] + now[3], !there && shown ? 1 : 0};
            });
            Redraws one = new Redraws(c[0]);
            one.add(c[1], c[2]);
            check(row[0] + ": the redraw shows its row (\"" + row[2] + "\", " + c[1] + " made) and hands back nine in ten of the nodes it draws again ("
                    + one.counts() + ")", c[3] == 1 && one.holds(HANDED_BACK));
        }

        System.out.println("\n--- 12: the kept panels against panels built new, in every state ---");
        List<Integer> shotAt = List.of(2, 9, MONTHS);
        int differ = 0, shotsSame = 0, shotsAlike = 0;
        String firstDiffer = null;
        for (int m = 1; m <= MONTHS; m++) {
            final int at = m;
            Object[] r = fx(() -> {
                panelStates(bench, at);
                // A building put on site in the stretch, and the logs: a demolition and a building opened now and then.
                if (at == 8) buildings.addStack(picks.get(2), 20_000, false);
                if (at % 7 == 3) g.getDemolitionLog().record("Kept Mill " + at, 1 + at % 3, at % 2 == 0 ? "City order" : "Industry", g.getMonth(), at % 2 == 0 ? 0 : 7_500);
                if (at % 5 == 2) g.getBuildLog().record("Kept Works " + at, 1 + at % 4, g.getMonth());
                month(g);
                bench.drawPanelsKept();
                bench.panelPasses();
                List<String> kept = bench.panelSignature();
                int[][] keptPx = shotAt.contains(at) ? bench.panelPixels() : null;
                bench.showFreshPanels();
                List<String> fresh = bench.panelSignature();
                int[][] freshPx = shotAt.contains(at) ? bench.panelPixels() : null;
                bench.restoreKeptPanels();
                return new Object[]{firstDifference(kept, fresh), keptPx, freshPx};
            });
            if (r[0] != null) {
                differ++;
                if (firstDiffer == null) firstDiffer = "month " + g.getMonth() + " (" + at + "), " + r[0];
            }
            if (r[1] != null) {
                int[][] k = (int[][]) r[1], f = (int[][]) r[2];
                for (int i = 0; i < 2; i++) {
                    if (java.util.Arrays.equals(k[i], f[i])) shotsSame++;
                    if (alike(k[i], f[i])) shotsAlike++;
                    else System.out.println("  panel " + i + " pixels differ at month " + g.getMonth() + ": " + pixelDifference(k[i], f[i]));
                    if (!java.util.Arrays.equals(k[i], f[i]) && System.getProperty("keptcheck.out") != null) {
                        String to = System.getProperty("keptcheck.out");
                        png(k[i], java.nio.file.Path.of(to, "panel-kept-" + i + "-m" + g.getMonth() + ".png"));
                        png(f[i], java.nio.file.Path.of(to, "panel-new-" + i + "-m" + g.getMonth() + ".png"));
                    }
                }
            }
        }
        if (firstDiffer != null) System.out.println("  first difference: " + firstDiffer);
        check("the kept panels' signatures equal the new panels' at every month, through every state (" + differ + " differ)", differ == 0);
        System.out.printf("  %d of %d pictures the very same pixels%n", shotsSame, shotAt.size() * 2);
        check("the kept panels are the same pictures as the new ones at " + shotAt.size() + " months, to SHADE_LEVELS ("
                + shotsAlike + " of " + shotAt.size() * 2 + ")", shotsAlike == shotAt.size() * 2);

        Object[] spoilt = fx(() -> {
            bench.cityMode(true, false);
            bench.sectionsAll(true);
            bench.drawPanelsKept();
            bench.panelPasses();
            String was = bench.spoilPanel();
            bench.panelPasses();
            List<String> kept = bench.panelSignature();
            int[][] keptPx = bench.panelPixels();
            bench.showFreshPanels();
            List<String> fresh = bench.panelSignature();
            int[][] freshPx = bench.panelPixels();
            bench.restoreKeptPanels();
            bench.drawPanelsKept();
            bench.panelPasses();
            List<String> mended = bench.panelSignature();
            return new Object[]{was, firstDifference(kept, fresh), alike(keptPx[0], freshPx[0]), firstDifference(mended, fresh)};
        });
        check("one figure made wrong in the kept city panel (\"" + spoilt[0] + "\") parts its signature from the new panels'",
                spoilt[0] != null && spoilt[1] != null);
        check("...and its picture", !(boolean) spoilt[2]);
        check("...and the next kept draw sets it right again", spoilt[3] == null);

        // What the rebuild did by being a rebuild, put back by hand: the scroll, the look under a still pointer, the focus.
        double[] scroll = fx(() -> {
            bench.cityMode(true, false);
            bench.sectionsAll(true);
            bench.drawPanelsKept();
            bench.panelPasses();
            javafx.scene.control.ScrollPane before = bench.cityScroller();
            before.setVvalue(.5);
            bench.panelPasses();
            double at = before.getVvalue();
            month(g);
            bench.drawPanelsKept();
            bench.panelPasses();
            return new double[]{bench.cityScroller() == before ? 1 : 0, at, bench.cityScroller().getVvalue()};
        });
        check("the city panel's scroller is kept and stays where it was put (" + String.format("%.2f", scroll[1]) + " then "
                + String.format("%.2f", scroll[2]) + ")", scroll[0] == 1 && scroll[1] > .1 && Math.abs(scroll[2] - scroll[1]) < .05);

        String[] looks = fx(() -> {
            bench.cityMode(false, false);       // Summary: rows that go to the tab that owns the number
            bench.drawPanelsKept();
            bench.panelPasses();
            javafx.scene.Node row = bench.firstHoverInCityPanel();
            if (row == null) return new String[]{"", "", "", ""};
            String rest = row.getStyle();
            row.getOnMouseEntered().handle(null);
            String hover = row.getStyle();
            row.getOnMouseExited().handle(null);
            KeptBench.hover(row, true);
            bench.drawPanelsKept();
            String under = bench.firstHoverInCityPanel().getStyle();
            KeptBench.hover(row, false);
            bench.drawPanelsKept();
            return new String[]{rest, hover, under, bench.firstHoverInCityPanel().getStyle()};
        });
        check("a summary row drawn again under the pointer keeps its hover look, and loses it when the pointer goes",
                !looks[0].isEmpty() && !looks[0].equals(looks[1]) && looks[2].equals(looks[1]) && looks[3].equals(looks[0]));

    }

    /** A hand on City History's choices: what it does to the bench, and why it cannot be shown (null when it can). */
    @FunctionalInterface
    interface Hand {
        String on(KeptBench bench) throws Exception;
    }

    /**
     * One choice that reshapes the page: its name and the hand that makes it; `opens` for a fold opened, which has to add to the page (KP2);
     * `acts` for a choice that makes the model act (KP3: automatic building turned on orders what the Overview advises, so the next month
     * puts other buildings in its advice tiles and its status lines): the page it leaves is another page and not the same one redrawn, so
     * the share of its nodes handed back is printed and not asserted - the redraw after it is equal to a page built new all the same.
     * An optional baseline closes the tested choice in this same month before its strict adds-to-page comparison.
     */
    record Choice(String name, Hand hand, boolean opens, boolean acts, Hand baseline) {
        Choice(String name, Hand hand, boolean opens, boolean acts) {
            this(name, hand, opens, acts, null);
        }

        Choice(String name, Hand hand, boolean opens) {
            this(name, hand, opens, false);
        }

        Choice(String name, Hand hand) {
            this(name, hand, false, false);
        }
    }

    /** A choice that makes the model act (see Choice.acts). */
    static Choice acting(String name, Hand hand) {
        return new Choice(name, hand, false, true);
    }

    /** The first of these lines picked and not in the preset the page opens on: a line to tick and untick. */
    static final String TICKED = "unemployment";

    /**
     * Sections 14 to 20: City History kept (KP1). The same city, played on; the bench draws the page
     * kept from its pool and built new (the pools swapped for empty ones), the two charts shared by both.
     */
    static void history(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 14: City History is kept ---");
        // The first draw makes the page; it is laid out (to where the scroller's width settles the charts' size) before the months start.
        int firstMade = fx(() -> {
            bench.drawHistoryKept();
            for (int i = 0; i < 3; i++) bench.passes();
            return bench.historyCounts()[0];
        });
        List<javafx.scene.Node> charts = fx(bench::historyCharts);
        List<javafx.scene.Node> chartParents = fx(() -> {
            List<javafx.scene.Node> parents = new ArrayList<>();
            for (javafx.scene.Node c : charts) parents.add(c.getParent());
            return parents;
        });
        List<javafx.scene.Node> legend = fx(bench::historyLegend), ranges = fx(bench::historyRanges);
        System.out.printf("  the first draw made %d nodes through Kept; the page holds %d charts, a legend of %d chips and %d range buttons%n",
                firstMade, charts.size(), legend.size(), ranges.size());
        check("the page holds the big chart alone, no pinned pair (" + charts.size() + " chart)", charts.size() == 1);
        int watched = fx(bench::watchGraphics);
        int sameTop = 0, quiet = 0, madeMost = 0, chartsKept = 0, chipsKept = 0, graphicMoves = 0;
        Redraws historyMonths = new Redraws(firstMade);
        long handedBack = 0;
        for (int m = 1; m <= MONTHS; m++) {
            Object[] r = fx(() -> {
                List<javafx.scene.Node> before = bench.historyTop();
                month(g);
                bench.drawHistoryKept();
                bench.passes();
                int[] c = bench.historyCounts();
                bench.drawHistoryKept();
                bench.passes();
                check("an unchanged History draw creates no node", bench.historyCounts()[0] == 0);
                boolean chartsStay = bench.historyCharts().equals(charts);
                for (int i = 0; chartsStay && i < charts.size(); i++) {
                    chartsStay = charts.get(i).getScene() != null && charts.get(i).getParent() == chartParents.get(i);
                }
                boolean chipsStay = bench.historyLegend().equals(legend) && bench.historyRanges().equals(ranges);
                return new Object[]{before.equals(bench.historyTop()), c[0], c[1], chartsStay, chipsStay, bench.graphicMoves()};
            });
            if ((boolean) r[0]) sameTop++;
            if ((int) r[1] == 0) quiet++;
            madeMost = Math.max(madeMost, (int) r[1]);
            handedBack += (int) r[2];
            historyMonths.add((int) r[1], (int) r[2]);
            if ((boolean) r[3]) chartsKept++;
            if ((boolean) r[4]) chipsKept++;
            graphicMoves += (int) r[5];
        }
        System.out.printf("  %d months: %d nodes handed back a month on average; months that made no node: %d; the most made in one: %d%n",
                MONTHS, handedBack / MONTHS, quiet, madeMost);
        check("each month's redraw keeps the page it drew (the same top nodes, " + sameTop + " of " + MONTHS + ")", sameTop == MONTHS);
        System.out.println("  " + historyMonths.quietLine());
        check("each month hands back nine in ten of the nodes it draws again, or more (" + historyMonths.counts() + ")", historyMonths.holds(HANDED_BACK));
        check("the big chart stays in the scene, in the same box, after every redraw (" + chartsKept + " of " + MONTHS + ")",
                chartsKept == MONTHS);
        check("the legend's chips and the range buttons are the same nodes after every redraw (" + chipsKept + " of " + MONTHS + ")",
                chipsKept == MONTHS);
        check("no label's graphic is taken off the scene and put back by a kept redraw (" + watched + " watched, " + graphicMoves + " moves)",
                watched >= 3 && graphicMoves == 0);

        // UX23-C: the big chart's picker, opened and searched, is part of the chart's kept head; a month leaves it open,
        // its search as typed and every node it holds the one it was. Closed again after, so 15 and 16 compare the page as before.
        System.out.println("\n--- 14b: the big chart's picker, open and searched, is kept across a month (UX23-C) ---");
        final String typed = "price";
        fx(() -> {
            bench.historyPicker(true, typed);
            for (int i = 0; i < 2; i++) { bench.drawHistoryKept(); bench.passes(); }
            return null;
        });
        List<javafx.scene.Node> picker = fx(bench::historyPickerNodes);
        List<String> pickerRows = fx(bench::historyPickerRows);
        int pickerMonths = 3, pickerKept = 0, pickerOpen = 0, pickerQuiet = 0;
        for (int m = 1; m <= pickerMonths; m++) {
            Object[] r = fx(() -> {
                month(g);
                bench.drawHistoryKept();
                bench.passes();
                bench.drawHistoryKept();
                bench.passes();
                int made = bench.historyCounts()[0] + Math.max(0, bench.historyChartMade());
                boolean same = bench.historyPickerNodes().equals(picker) && bench.historyPickerRows().equals(pickerRows);
                for (javafx.scene.Node n : picker) same &= n.getScene() != null;
                return new Object[]{same, bench.historyPickerShown() && typed.equals(bench.historyPickerTyped()), made};
            });
            if ((boolean) r[0]) pickerKept++;
            if ((boolean) r[1]) pickerOpen++;
            if ((int) r[2] == 0) pickerQuiet++;
        }
        System.out.printf("  the open picker holds %d nodes and %d rows for \"%s\"%n", picker.size(), pickerRows.size(), typed);
        check("the open picker finds some series for \"" + typed + "\" (" + pickerRows.size() + " rows)", !pickerRows.isEmpty());
        check("the picker stays open with its search as typed across every month (" + pickerOpen + " of " + pickerMonths + ")",
                pickerOpen == pickerMonths);
        check("the open picker's box, topics, groups and rows are the same nodes, on the scene, after every month (" + pickerKept + " of "
                + pickerMonths + ")", pickerKept == pickerMonths);
        check("an unchanged redraw with the picker open creates no node, on the page or in the chart (" + pickerQuiet + " of " + pickerMonths + ")", pickerQuiet == pickerMonths);
        fx(() -> {
            bench.historyPicker(false, "");
            for (int i = 0; i < 2; i++) { bench.drawHistoryKept(); bench.passes(); }
            return null;
        });
        // A month landing while the player types a month into the big chart's From box: History's real redraw (which
        // hands the focus to its page unless someone is typing) leaves the box, what is typed and the focus as they were.
        final String half = "Mar 19";
        Object[] from = fx(() -> {
            boolean onRange = bench.historyWindowOnRange();
            bench.historyFromFocus(half);
            Object[] was = bench.historyFromState();
            month(g);
            bench.showHistory();
            bench.passes();
            Object[] now = bench.historyFromState();
            bench.historyFromBlur();
            bench.showHistory();
            bench.passes();
            return new Object[]{was, now, bench.historyFromShown(), bench.historyFromState(), onRange, bench.historyWindowOnRange()};
        });
        Object[] fromWas = (Object[]) from[0], fromNow = (Object[]) from[1], fromAfter = (Object[]) from[3];
        check("a month landing while the player types in the big chart's From box keeps the box, what is typed (\""
                + (fromNow == null ? null : fromNow[1]) + "\") and the focus",
                fromWas != null && fromNow != null && fromWas[0] == fromNow[0] && half.equals(fromNow[1]) && (boolean) fromNow[2]);
        check("...and left holding a month that is not one, it commits nothing: it shows the window's first month (\""
                + (fromAfter == null ? null : fromAfter[1]) + "\"), the window as it was on its range or not",
                fromAfter != null && from[2] != null && from[2].equals(fromAfter[1]) && !(boolean) fromAfter[2]
                        && from[4].equals(from[5]));
        // The box only focused, nothing typed, while a month lands on a ten-year window, which follows the newest month: the
        // box still shows the month it took the focus at, and left so it commits nothing (UX23-C's review: the window left
        // its range), so the window still follows.
        Object[] still = fx(() -> {
            int was = bench.historyRangeOn();
            bench.historyRange(120);
            bench.showHistory();
            bench.passes();
            String before = bench.historyFromShown();
            bench.historyFromFocus(null);
            month(g);
            bench.showHistory();
            bench.passes();
            Object[] held = bench.historyFromState();
            String moved = bench.historyFromShown();
            bench.historyFromBlur();
            bench.showHistory();
            bench.passes();
            Object[] after = bench.historyFromState();
            boolean onRange = bench.historyWindowOnRange();
            bench.historyRange(was);
            bench.showHistory();
            bench.passes();
            return new Object[]{before, held, moved, after, onRange};
        });
        Object[] stillHeld = (Object[]) still[1], stillAfter = (Object[]) still[3];
        check("a From box only focused across a month that moves the ten-year window (" + still[0] + " to " + still[2]
                + ") still shows the month it was focused at (\"" + (stillHeld == null ? null : stillHeld[1]) + "\")",
                still[0] != null && !still[0].equals(still[2]) && stillHeld != null && still[0].equals(stillHeld[1]));
        check("...and left untouched it commits nothing: the window still follows its range and the box shows its first month (\""
                + (stillAfter == null ? null : stillAfter[1]) + "\")",
                (boolean) still[4] && stillAfter != null && still[2].equals(stillAfter[1]) && !(boolean) stillAfter[2]);

        System.out.println("\n--- 15 and 16: the kept page, month after month, against a page built new, and its pixels ---");
        List<Integer> shotAt = List.of(1, MONTHS / 2, MONTHS);
        int differ = 0, shotsSame = 0, shotsAlike = 0;
        String firstDiffer = null;
        for (int m = 1; m <= MONTHS; m++) {
            final int at = m;
            Object[] r = fx(() -> {
                month(g);
                bench.drawHistoryKept();
                bench.passes();
                bench.settle();
                bench.finishPageAnimations();
                List<String> kept = bench.signature();
                int[] keptPx = shotAt.contains(at) ? bench.pixels() : null;
                bench.showFreshHistory();
                bench.settle();
                bench.finishPageAnimations();
                List<String> fresh = bench.signature();
                int[] freshPx = shotAt.contains(at) ? bench.pixels() : null;
                bench.restoreKeptHistory();
                return new Object[]{firstDifference(kept, fresh), keptPx, freshPx};
            });
            if (r[0] != null) {
                differ++;
                if (firstDiffer == null) firstDiffer = "month " + g.getMonth() + ", " + r[0];
            }
            if (r[1] != null) {
                int[] a = (int[]) r[1], b = (int[]) r[2];
                if (java.util.Arrays.equals(a, b)) shotsSame++;
                if (alike(a, b)) shotsAlike++;
                if (!java.util.Arrays.equals(a, b)) {
                    System.out.println("  pixels differ at month " + g.getMonth() + ": " + pixelDifference(a, b));
                    String to = System.getProperty("keptcheck.out");
                    if (to != null) {
                        png(a, java.nio.file.Path.of(to, "history-kept-m" + g.getMonth() + ".png"));
                        png(b, java.nio.file.Path.of(to, "history-new-m" + g.getMonth() + ".png"));
                    }
                }
            }
        }
        if (firstDiffer != null) System.out.println("  first difference: " + firstDiffer);
        check("the kept page's signature equals the new page's at every month (" + differ + " differ)", differ == 0);
        System.out.printf("  %d of %d months the very same pixels%n", shotsSame, shotAt.size());
        check("the kept page and the new page are the same picture at " + shotAt.size() + " months, to SHADE_LEVELS ("
                + shotsAlike + ")", shotsAlike == shotAt.size());

        // The fixture that causes a difference: one figure on the kept page made wrong by hand.
        Object[] spoilt = fx(() -> {
            bench.drawHistoryKept();
            bench.passes();
            String was = bench.spoilHistory();
            bench.settle();
            List<String> kept = bench.signature();
            int[] keptPx = bench.pixels();
            bench.showFreshHistory();
            bench.settle();
            List<String> fresh = bench.signature();
            int[] freshPx = bench.pixels();
            bench.restoreKeptHistory();
            bench.drawHistoryKept();
            bench.settle();
            List<String> mended = bench.signature();
            return new Object[]{was, firstDifference(kept, fresh), alike(keptPx, freshPx), firstDifference(mended, fresh)};
        });
        check("one figure made wrong on the kept page (\"" + spoilt[0] + "\") parts its signature from the new page's",
                spoilt[0] != null && spoilt[1] != null);
        check("...and its picture", !(boolean) spoilt[2]);
        check("...and the next kept draw sets it right again", spoilt[3] == null);

        System.out.println("\n--- 17: what reshapes the page ---");
        int[] bounds = fx(bench::historyBounds);
        double[] episode = fx(bench::historyEpisodeSpan);
        String population = "population";
        String peopleGroup = fx(() -> bench.historyGroupOf(population));
        List<Choice> choices = new ArrayList<>(List.of(
                new Choice("a line picked", b -> { b.historyPick(TICKED, true); return null; }),
                new Choice("a line unpicked", b -> { b.historyPick(TICKED, false); return null; }),
                new Choice("a preset (the budget)", b -> { b.historyPreset(3); return null; }),
                new Choice("another preset (the people)", b -> { b.historyPreset(2); return null; }),
                // The picker is the big chart's own (UX23-C): opened under its toolbar, its groups and its search are part of the chart's kept head.
                new Choice("the big chart's picker opened", b -> { b.historyPicker(true, null); return null; }),
                new Choice("a picker group closed", b -> { b.historyGroup(peopleGroup, false); return null; }),
                new Choice("a picker group opened", b -> { b.historyGroup(peopleGroup, true); return null; }),
                new Choice("a word typed in the picker's search", b -> { b.historyPicker(true, "rate"); return null; }),
                new Choice("the picker's search cleared", b -> { b.historyPicker(true, ""); return null; }),
                new Choice("the big chart's picker closed", b -> { b.historyPicker(false, null); return null; }),
                new Choice("the hard times' fold opened", b -> { b.historyFold("hard times", true); return null; }),
                new Choice("the hard times' fold closed", b -> { b.historyFold("hard times", false); return null; }),
                new Choice("the goods' fold opened", b -> { b.historyFold("goods", true); return null; }),
                new Choice("the goods' fold closed", b -> { b.historyFold("goods", false); return null; }),
                new Choice("the log scale on", b -> {
                    b.historyPickOnly(population);
                    return nullIfOffered(b.historyLog(true), "log");
                }),
                new Choice("the log scale off", b -> { b.historyLog(false); return null; }),
                new Choice("real GDP alone, in layers", b -> {
                    b.historyPickOnly("realGdp");
                    b.historyLayers(true);
                    return null;
                }),
                new Choice("the layers off", b -> { b.historyLayers(false); return null; }),
                new Choice("a line hidden in the legend", b -> {
                    // The legend shows the lines of the last draw: draw the preset's before a chip is pressed.
                    b.historyPreset(0);
                    b.drawHistoryKept();
                    b.passes();
                    return b.historyLegendClick(0) && b.historyHidden() == 1 ? null : "the legend's chip did not hide its line";
                }),
                new Choice("the line shown again", b -> b.historyLegendClick(0) && b.historyHidden() == 0 ? null : "the chip did not show its line"),
                new Choice("a range on the chart", b -> { b.historyRange(ham.citybuildersim.ChartModel.ALL); return null; }),
                new Choice("the first range on the chart", b -> { b.historyRange(ham.citybuildersim.ChartModel.RANGES[0]); return null; })));
        if (episode != null) {
            choices.add(new Choice("the window moved to an episode's span", b -> { b.historyWindow(episode[0], episode[1]); return null; }));
        } else {
            System.out.println("  this city has no named episode: the window is not moved to one");
        }
        choices.addAll(List.of(
                new Choice("the window moved by hand", b -> {
                    b.historyWindow(bounds[0] + 50, bounds[0] + 150);
                    return null;
                }),
                // The page has no pin since UX23: a line taken off the chart now is "clear all", which leaves the chart with nothing picked.
                new Choice("every line taken off the chart (clear all)", b -> { b.historyPickOnly(); return null; }),
                new Choice("a preset picked after it", b -> { b.historyPreset(0); return null; }),
                new Choice("the chart's full screen on", b -> { b.historyFull(true); return null; }),
                new Choice("the chart's full screen off", b -> { b.historyFull(false); return null; }),
                new Choice("the year book's card shown", b -> { b.historyBook("The year book was written (KeptCheck's card)."); return null; }),
                new Choice("the year book's card put away", b -> { b.historyBook(null); return null; })));
        for (Choice c : choices) {
            String d = fx(() -> {
                String premise = c.hand().on(bench);
                if (premise != null) return "the choice could not be made: " + premise;
                month(g);
                bench.drawHistoryKept();
                bench.passes();
                bench.settle();
                bench.finishPageAnimations();
                List<String> kept = bench.signature();
                bench.showFreshHistory();
                bench.settle();
                bench.finishPageAnimations();
                List<String> fresh = bench.signature();
                bench.restoreKeptHistory();
                // ...and a month later, the page drawn over the reshaped one.
                month(g);
                bench.drawHistoryKept();
                bench.passes();
                bench.settle();
                bench.finishPageAnimations();
                List<String> kept2 = bench.signature();
                bench.showFreshHistory();
                bench.settle();
                bench.finishPageAnimations();
                List<String> fresh2 = bench.signature();
                bench.restoreKeptHistory();
                String a = firstDifference(kept, fresh), b = firstDifference(kept2, fresh2);
                return a != null ? a : b;
            });
            if (d != null) System.out.println("  " + c.name() + ": " + d);
            check(c.name() + ": the redraw and the next equal a page built new", d == null);
        }

        crosshair(g, bench);
        countUp(g, bench);
    }

    /** Months landed until the figure has moved (at most twelve): whether it did. */
    private static boolean landUntil(Game g, java.util.function.BooleanSupplier moved) {
        for (int i = 0; i < 12; i++) {
            month(g);
            if (moved.getAsBoolean()) return true;
        }
        return false;
    }

    /** The choice's refusal, as the premise it could not meet, or null when the chart is offered. */
    private static String nullIfOffered(String refusal, String what) {
        return refusal == null ? null : "the " + what + " scale is refused: " + refusal;
    }

    /** Section 18: ChartModel owns the window; kept charts retain the crosshair and hovered legend chip that fresh detachment clears. */
    static void crosshair(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 18: the crosshair and the window survive a month ---");
        int range = ham.citybuildersim.ChartModel.DEFAULT_RANGE;
        // The window on its range follows the newest month, and one put by hand stays where it was put.
        Object[] win = fx(() -> {
            bench.historyPreset(0);
            bench.historyRange(range);
            bench.drawHistoryKept();
            bench.passes();
            int[] end = bench.historyBounds(), on = bench.historyWindow();
            month(g);
            bench.drawHistoryKept();
            bench.passes();
            int[] end2 = bench.historyBounds(), followed = bench.historyWindow();
            // Put by hand, a stretch ending before the newest month.
            bench.historyWindow(end2[1] - 240, end2[1] - 120);
            bench.drawHistoryKept();
            bench.passes();
            int[] put = bench.historyWindow();
            month(g);
            bench.drawHistoryKept();
            bench.passes();
            int[] end3 = bench.historyBounds(), stayed = bench.historyWindow();
            return new Object[]{end, on, end2, followed, put, end3, stayed};
        });
        int[] end = (int[]) win[0], on = (int[]) win[1], end2 = (int[]) win[2], followed = (int[]) win[3],
                put = (int[]) win[4], end3 = (int[]) win[5], stayed = (int[]) win[6];
        System.out.printf("  on its range: months %d-%d of %d, then %d-%d of %d; put by hand: %d-%d, then %d-%d of %d%n",
                on[0], on[1], end[1], followed[0], followed[1], end2[1], put[0], put[1], stayed[0], stayed[1], end3[1]);
        check("a month landed (the history grew by one)", end2[1] == end[1] + 1 && end3[1] == end2[1] + 1);
        check("a window on the newest month follows it across a kept redraw", on[1] == end[1] && followed[1] == end2[1]);
        check("a window put by hand, ending before the newest month, stays where it was across a kept redraw",
                put[1] < end2[1] && stayed[0] == put[0] && stayed[1] == put[1]);

        // The crosshair: a move of the pointer fired on the big chart's plot (a MOUSE_MOVED event, not a setter).
        Object[] cross = fx(() -> {
            bench.historyRange(range);
            bench.drawHistoryKept();
            bench.passes();
            boolean over = bench.historyHoverPlot();
            month(g);
            bench.drawHistoryKept();
            bench.passes();
            boolean afterKept = bench.historyHovering();
            bench.showFreshHistory();
            boolean afterNew = bench.historyHovering();
            bench.restoreKeptHistory();
            return new Object[]{over, afterKept, afterNew};
        });
        check("the pointer over the big chart's plot shows its crosshair", (boolean) cross[0]);
        check("the crosshair is still there after a kept redraw", (boolean) cross[1]);
        check("...and a page built new, which takes the chart off the scene, clears it", !(boolean) cross[2]);

        // A legend chip under the pointer: the same chip, the same tooltip, still under it.
        Object[] chip = fx(() -> {
            bench.drawHistoryKept();
            bench.passes();
            javafx.scene.Node under = bench.historyLegend().get(0);
            Object tip = KeptBench.tooltipOf(under);
            KeptBench.hover(under, true);
            month(g);
            bench.drawHistoryKept();
            bench.passes();
            javafx.scene.Node now = bench.historyLegend().get(0);
            boolean kept = now == under && under.isHover() && KeptBench.tooltipOf(under) == tip && tip != null;
            bench.showFreshHistory();
            javafx.scene.Node fresh = bench.historyLegend().get(0);
            boolean freshIsNew = fresh != under && !fresh.isHover();
            bench.restoreKeptHistory();
            KeptBench.hover(under, false);
            return new Object[]{tip != null, kept, freshIsNew};
        });
        check("a legend chip has a tooltip to keep", (boolean) chip[0]);
        check("a legend chip under the pointer is still the same chip, still under it, with the same tooltip, after a kept redraw",
                (boolean) chip[1]);
        check("...and a page built new has a chip of its own, with no pointer on it", (boolean) chip[2]);
    }

    /** Section 19: real People/History show methods count up paused or through COUNT_UP_TOP, and set figures immediately above it. */
    static void countUp(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 19: the count-up only at 1x-10x ---");
        double[] ladder = KeptBench.speedLadder();
        double top = KeptBench.countUpTop();
        StringBuilder wrongPeople = new StringBuilder(), wrongReading = new StringBuilder();
        int countingRungs = 0;
        for (double speed : ladder) if (speed <= top) countingRungs++;
        System.out.printf("  the ladder has %d rungs, %d of them at or under COUNT_UP_TOP (%.0fx)%n", ladder.length, countingRungs, top);

        // People: the headcount on LIVING HERE.
        fx(() -> {
            bench.clock(true, null);
            bench.speed(0);
            bench.screen("showHistoryMenu");
            bench.forgetPeople();
            bench.showPeople();
            return null;
        });
        for (int rung = 0; rung <= ladder.length; rung++) {
            // The last pass is the clock stopped, at the top rung: a month stepped by hand counts at any speed.
            boolean paused = rung == ladder.length;
            int at = paused ? ladder.length - 1 : rung;
            boolean expect = paused || ladder[at] <= top;
            String result = fx(() -> {
                bench.clock(!paused, null);
                bench.speed(at);
                bench.showPeople();
                bench.finishPageAnimations();
                Animation before = bench.peopleCount();
                if (!landUntil(g, bench::headcountMoved)) return "no month in twelve moved the headcount";
                bench.showPeople();
                Animation after = bench.peopleCount();
                boolean started = after != null && after != before;
                return started == expect ? null : (started ? "counted" : "did not count") + " at " + ladder[at] + "x"
                        + (paused ? " paused" : "") + ", where it " + (expect ? "should" : "should not");
            });
            if (result != null) wrongPeople.append(wrongPeople.length() == 0 ? "" : "; ").append(result);
        }
        if (wrongPeople.length() > 0) System.out.println("  People: " + wrongPeople);
        check("a month landing on People starts the headcount's count-up exactly at the rungs countsUp() allows, and when paused ("
                + (ladder.length + 1) + " clocks)", wrongPeople.length() == 0);

        // City History: the figure of the population's card ("WHAT EACH LINE DID"; the page has no pin since UX23) - a line that moves most
        // months, whose last month the redraw counts on to (HistoryScreen.readingCard, through SectorScreen.countUp). The chart's window is
        // on its range, so the card's last month is the newest.
        fx(() -> {
            bench.clock(true, null);
            bench.speed(0);
            bench.historyPickOnly("population");
            bench.historyRange(ham.citybuildersim.ChartModel.DEFAULT_RANGE);
            bench.forgetHistory();
            bench.showHistory();
            return null;
        });
        for (int rung = 0; rung <= ladder.length; rung++) {
            boolean paused = rung == ladder.length;
            int at = paused ? ladder.length - 1 : rung;
            boolean expect = paused || ladder[at] <= top;
            String result = fx(() -> {
                bench.clock(!paused, null);
                bench.speed(at);
                bench.showHistory();
                bench.finishPageAnimations();
                Animation before = bench.readingCount();
                if (!landUntil(g, bench::headcountMoved)) return "no month in twelve moved the headcount";
                bench.showHistory();
                Animation after = bench.readingCount();
                boolean started = after != null && after != before;
                return started == expect ? null : (started ? "counted" : "did not count") + " at " + ladder[at] + "x"
                        + (paused ? " paused" : "") + ", where it " + (expect ? "should" : "should not");
            });
            if (result != null) wrongReading.append(wrongReading.length() == 0 ? "" : "; ").append(result);
        }
        if (wrongReading.length() > 0) System.out.println("  City History: " + wrongReading);
        check("a month landing on City History starts the line card's count-up exactly at the rungs countsUp() allows, and when paused ("
                + (ladder.length + 1) + " clocks)", wrongReading.length() == 0);

        // A count-up still running when the clock has been sped past the top: the next month sets the figure at once and stops it.
        String stopped = fx(() -> {
            int slow = 0;
            while (ladder[slow] > top) slow++;
            bench.clock(true, null);
            bench.speed(slow);
            bench.showHistory();
            bench.finishPageAnimations();
            if (!landUntil(g, bench::headcountMoved)) return "no month in twelve moved the headcount";
            bench.showHistory();
            Animation running = bench.readingCount();
            if (running == null || running.getStatus() == Animation.Status.STOPPED) return "no count-up was running to stop";
            bench.speed(ladder.length - 1);
            if (!landUntil(g, bench::headcountMoved)) return "no month in twelve moved the headcount";
            bench.showHistory();
            String[] figures = bench.readingFigures("population");
            boolean left = running.getStatus() == Animation.Status.STOPPED && java.util.Objects.equals(figures[0], figures[1]);
            return left ? null : "the line card's count-up is " + running.getStatus() + " and the figure reads " + figures[0] + ", not " + figures[1];
        });
        if (stopped != null) System.out.println("  " + stopped);
        check("a count-up running when a month lands past COUNT_UP_TOP is stopped, and the figure is the month's", stopped == null);
    }

    /* =====================================================================
       INFRASTRUCTURE, SERVICES AND THE LAND OFFICE (KP2), sections 21 to 35: each page kept, shown as a page
       built new shows it, kept right through what reshapes it (its cost KeptTimingCheck's); then the controls and the hover.
       ===================================================================== */

    /** The share of a page's nodes a month's redraw hands back, at least: nine in ten (the People page's rule). */
    static final double HANDED_BACK = 0.9;

    /** Main's floor for changing content; REV-FS5: a nonrepeating block is still subject to a hard retention law. */
    static final double KP6_HANDED_BACK = .75;

    /**
     * Kept's rule as a share, the same on any city (FS4): a redraw hands back HANDED_BACK of the nodes it draws again, that is of the
     * smaller of the last draw and this one, summed over the redraws watched. WHY: the rule was read against the first draw over a
     * played stretch, so what the stretch did to the page was counted as the pool's: the construction page handed back 499 of 559 on
     * HS1's city, a page that had shrunk and made no node, and Construction's statement 89.8% on R1c's, a page that had grown. A row a
     * month adds or takes away is the page's own change, which the city's path decides; a node made new in place of one the last draw
     * had is the pool's, and only that lowers the share. A page drawn from a pool let go hands back none of what it draws again.
     */
    static final class Redraws {
        long kept, again;
        int redraws, quiet, madeMost;
        private long last;

        /** From a first draw of `first` nodes. */
        Redraws(long first) {
            last = first;
        }

        /** One redraw: the nodes it made and the nodes it handed back. */
        void add(int made, int handed) {
            long now = made + (long) handed;
            kept += handed;
            again += Math.min(last, now);
            last = now;
            redraws++;
            if (made == 0) quiet++;
            madeMost = Math.max(madeMost, made);
        }

        /** Whether the redraws handed back `share` of what they drew again, or more. */
        boolean holds(double share) {
            return kept >= share * again;
        }

        String counts() {
            return String.format("%,d of %,d over %d redraws", kept, again, redraws);
        }

        String quietLine() {
            return quiet + " of " + redraws + " redraws made no node; the most made in one: " + madeMost;
        }
    }

    /** How many times a difference is looked at again with the model and the clock held still before it is a kept fault (KRT1). */
    static final int HELD_STILL = 2;

    /** The differences that did not repeat held still, with their content the same: a reading, printed, not failed (KRT1). */
    static int heldReadings;

    // WHY (FS5): clipped Healthcare reports lost the leaf; observe existing pairs without another UI operation.
    private static final class HealthcareCapture {
        final String directory;
        String phase;
        int month, look;
        long population;
        boolean disabled;
        HealthcareCapture(String directory) { this.directory = directory; }
    }
    private static HealthcareCapture healthcareCapture; // FX-only scope; never holds signatures, Game or Nodes.

    private static String observedAgainstNewHeld(Game g, KeptBench bench, KeptBench.Page page, boolean pixels,
                                                HealthcareCapture capture, String phase) throws Exception {
        if (capture == null || capture.disabled) return againstNewHeld(bench, page, pixels);
        capture.phase = phase;
        capture.month = g.getMonth();
        capture.population = g.getPopulationManager().getPopulation();
        capture.look = 0;
        healthcareCapture = capture;
        try { return againstNewHeld(bench, page, pixels); }
        finally { healthcareCapture = null; }
    }

    private static Object healthcareField(Object owner, String name) throws ReflectiveOperationException {
        java.lang.reflect.Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }

    private static String healthcareDimensions(javafx.scene.Node node) {
        return node == null ? null : node.getLayoutBounds().toString();
    }

    /** After restore only: local JSON data contains strings/primitives and the two existing string lists, never Nodes. */
    private static void captureHealthcarePair(KeptBench bench, List<String> kept, List<String> fresh) {
        HealthcareCapture capture = healthcareCapture;
        if (capture == null || capture.disabled) return;
        String look = capture.look++ == 0 ? "primary" : "held" + (capture.look - 1);
        try {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("choice", "first governmentChoices(false)/71/Spending: Healthcare opened");
            data.put("phase", capture.phase);
            data.put("look", look);
            data.put("month", capture.month);
            data.put("population", capture.population);
            data.put("version", GameVersion.VERSION);
            data.put("rowIndices", "zero-based JSON array indices; embedded newlines belong to their original row");
            data.put("kept", kept);
            data.put("fresh", fresh);
            for (String key : List.of("keptcheck.capture.source", "keptcheck.capture.base", "java.version", "java.vm.name",
                    "os.name", "os.arch", "prism.order", "glass.platform", "monocle.platform", "cbs.earth", "cbs.world",
                    "keptcheck.capture.earth.sha256", "keptcheck.capture.world.sha256")) {
                data.put("configured." + key, System.getProperty(key));
            }
            for (Class<?> type : List.of(KeptCheck.class, KeptBench.class)) {
                try (var in = type.getResourceAsStream(type.getSimpleName() + ".class")) {
                    data.put(type.getSimpleName() + ".class.sha256", java.util.HexFormat.of().formatHex(
                            java.security.MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));
                }
            }
            for (String key : List.of("cbs.earth", "cbs.world")) {
                String file = System.getProperty(key);
                if (file != null) {
                    Path path = Path.of(file);
                    data.put(key + ".bytes", Files.size(path));
                    data.put(key + ".modified", Files.getLastModifiedTime(path).toString());
                }
            }
            Object glass = Class.forName("com.sun.glass.ui.Application").getMethod("GetApplication").invoke(null);
            Object pipeline = Class.forName("com.sun.prism.GraphicsPipeline").getMethod("getPipeline").invoke(null);
            data.put("actualGlass", glass.getClass().getName());
            data.put("actualPipeline", pipeline.getClass().getName());
            Object ui = healthcareField(bench, "ui"), government = healthcareField(ui, "governmentScreen");
            data.put("metadataState", "restored kept page after this pair; fresh dimensions remain in full fresh signature");
            data.put("govPage", (String) healthcareField(government, "govPage"));
            List<String> keys = new ArrayList<>();
            for (Object key : (java.util.Set<?>) healthcareField(government, "open")) keys.add((String) key);
            Collections.sort(keys);
            data.put("openKeys", keys);
            var scene = (javafx.scene.Scene) healthcareField(bench, "scene");
            data.put("sceneWidth", scene.getWidth());
            data.put("sceneHeight", scene.getHeight());
            data.put("sceneRoot", healthcareDimensions(scene.getRoot()));
            var window = scene.getWindow();
            data.put("window", window == null ? null : window.getClass().getName());
            if (window != null) {
                data.put("windowWidth", window.getWidth());
                data.put("windowHeight", window.getHeight());
                data.put("outputScaleX", window.getOutputScaleX());
                data.put("outputScaleY", window.getOutputScaleY());
            }
            var body = (javafx.scene.control.ScrollPane) healthcareField(government, "body");
            data.put("body", healthcareDimensions(body));
            data.put("content", healthcareDimensions(body.getContent()));
            data.put("viewport", body.getViewportBounds().toString());
            data.put("vbarPolicy", body.getVbarPolicy().name());
            data.put("hbarPolicy", body.getHbarPolicy().name());
            data.put("vvalue", body.getVvalue());
            data.put("hvalue", body.getHvalue());
            List<String> bars = new ArrayList<>();
            for (var node : body.lookupAll(".scroll-bar")) {
                if (node instanceof javafx.scene.control.ScrollBar bar) bars.add(bar.getOrientation() + " visible="
                        + bar.isVisible() + " managed=" + bar.isManaged() + " " + healthcareDimensions(bar)
                        + " min=" + bar.getMin() + " max=" + bar.getMax() + " value=" + bar.getValue());
            }
            Collections.sort(bars);
            data.put("scrollbars", bars);
            Path directory = Path.of(capture.directory);
            Files.createDirectories(directory);
            Path file = directory.resolve(capture.phase + "-" + look + ".json");
            try (var out = Files.newBufferedWriter(file, java.nio.charset.StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE_NEW, java.nio.file.StandardOpenOption.WRITE)) {
                new com.google.gson.GsonBuilder().serializeNulls().disableHtmlEscaping().setPrettyPrinting().create().toJson(data, out);
            }
            System.out.println("  Healthcare observer wrote " + file + " (existing pair, verdict unchanged)");
        } catch (Exception failure) {
            capture.disabled = true;
            System.out.println("  Healthcare observer disabled: " + failure + " (original comparisons continue)");
        }
    }

    /** A signature line without where layout put it: its class, words, style, values, handlers and tooltip (KRT1). */
    static List<String> unplaced(List<String> lines) {
        List<String> out = new ArrayList<>(lines.size());
        for (String l : lines) out.add(l.replaceFirst(" at -?[0-9.]+,-?[0-9.]+ -?[0-9.]+x-?[0-9.]+$", ""));
        return out;
    }

    /**
     * FS4/KRT1: compare kept and fresh signatures/pixels, retrying layout-only differences HELD_STILL times.
     * Unchanged content with a nonrepeating bounds difference is printed/counted as a reading; a repeat fails.
     * Content differences stay hard and receive diagnostic retries only. No kept redraw or month occurs.
     */
    static String againstNewHeld(KeptBench bench, KeptBench.Page page, boolean pixels) throws Exception {
        return againstNewHeld(bench, page, pixels, null);
    }

    /** Read the held page after its existing settle, before a fresh draw can affect it (KAN1). */
    static String againstNewHeld(KeptBench bench, KeptBench.Page page, boolean pixels, Runnable readHeld) throws Exception {
        bench.passes();
        bench.finishPageAnimations();
        bench.settle();
        if (readHeld != null) readHeld.run();
        List<String> kept = bench.signature();
        int[] keptPx = pixels ? bench.canvasPixels() : null;
        bench.showFresh(page);
        bench.finishPageAnimations();
        bench.settle();
        List<String> fresh = bench.signature();
        int[] freshPx = pixels ? bench.canvasPixels() : null;
        bench.restoreKeptPage();
        captureHealthcarePair(bench, kept, fresh);
        String d = firstDifference(kept, fresh);
        if (d == null && pixels && !alike(keptPx, freshPx)) d = "the pixels differ: " + pixelDifference(keptPx, freshPx);
        if (d == null) return null;
        String content = firstDifference(unplaced(kept), unplaced(fresh));
        if (content != null) {
            // FS5: trace content differences too, but keep them hard; only unchanged content may be a KRT1 reading.
            for (int i = 1; i <= HELD_STILL; i++) {
                String again = againstNew(bench, page, pixels);
                System.out.println("  " + page.name() + ": content difference held still, look " + i + ": "
                        + (again == null ? "did not repeat (the original content difference still fails)" : again));
            }
            return d;
        }
        for (int i = 1; i <= HELD_STILL; i++) {
            String again = againstNew(bench, page, pixels);
            if (again == null) {
                heldReadings++;
                System.out.println("  " + page.name() + ": held still, the difference did not repeat at look " + i + " of " + HELD_STILL
                        + " (a reading of the moment; the content is the same): " + d.replace('\n', ' '));
                return null;
            }
        }
        return d + " (repeated held still " + HELD_STILL + " times: a kept fault)";
    }

    /** The page as it stands (drawn kept, and laid out) against the same page built new: the first difference, or null. The animations a draw started are run to their ends first and the page laid out after, as the pulse does: a count-up's last word is another width. */
    static String againstNew(KeptBench bench, KeptBench.Page page) throws Exception {
        return againstNew(bench, page, false);
    }

    /**
     * ...and, for a page with pictures painted on canvases, which no signature holds (KP7, the Rankings table), the canvases' pixels too: the signature's
     * difference first, else the canvases' (no pixel more than SHADE_LEVELS apart, and at most SHADED_SHARE of them apart at all). The canvases alone
     * (KeptBench.canvasPixels()): the rest of the page is the signature's, and a snapshot of the whole page at every choice wore out the renderer's
     * texture pool on the Rankings tab's long list.
     */
    static String againstNew(KeptBench bench, KeptBench.Page page, boolean pixels) throws Exception {
        bench.passes();
        bench.finishPageAnimations();
        bench.settle();
        List<String> kept = bench.signature();
        int[] keptPx = pixels ? bench.canvasPixels() : null;
        bench.showFresh(page);
        bench.finishPageAnimations();
        bench.settle();
        List<String> fresh = bench.signature();
        int[] freshPx = pixels ? bench.canvasPixels() : null;
        bench.restoreKeptPage();
        captureHealthcarePair(bench, kept, fresh);
        String d = firstDifference(kept, fresh);
        if (d == null && pixels && !alike(keptPx, freshPx)) d = "the pixels differ: " + pixelDifference(keptPx, freshPx);
        return d;
    }

    /** The months a block a redraw made new is traced in (KBP1), at the most each section: what it made and what it dropped, in words. */
    static final int BLOCKS_TRACED = 3;

    /**
     * The redraws that made a block (more than a tenth of what they drew again), how many of them made a node again drawn unchanged, held
     * still (KBP1), and how many a choice's month made that did not: the month's content, readings out of its share. sectionBlocks is the
     * section's own count, for BLOCKS_TRACED.
     */
    static int blocks, blocksRepeated, blockReadings, sectionBlocks;

    /** The words of these nodes (a Labeled's text, a Text's), sorted, the first `most` of them: what a block a month made or dropped said (KBP1). */
    static List<String> wordsOf(java.util.Collection<javafx.scene.Node> nodes, int most) {
        List<String> out = new ArrayList<>();
        for (javafx.scene.Node node : nodes) {
            String w = node instanceof javafx.scene.control.Labeled l ? l.getText() : node instanceof javafx.scene.text.Text t ? t.getText() : null;
            if (w != null && !w.isBlank()) out.add(w.replace('\n', ' '));
        }
        java.util.Collections.sort(out);
        return out.size() > most ? out.subList(0, most) : out;
    }

    /**
     * FS5/KBP1: redraw a new block unchanged. A repeated allocation is a kept fault; otherwise content changed.
     * Print made/dropped words for BLOCKS_TRACED blocks and every repeat; return whether allocation repeated.
     */
    static boolean blockHeldStill(KeptBench bench, KeptBench.Page page, java.util.Set<javafx.scene.Node> before, int made, long drawnAgain) throws Exception {
        java.util.Set<javafx.scene.Node> after = bench.nodesOnPage();
        List<javafx.scene.Node> madeNodes = new ArrayList<>(), dropped = new ArrayList<>();
        for (javafx.scene.Node node : after) if (!before.contains(node)) madeNodes.add(node);
        for (javafx.scene.Node node : before) if (!after.contains(node)) dropped.add(node);
        bench.drawKept(page);
        bench.passes();
        int again = bench.counts(page)[0];
        blocks++;
        sectionBlocks++;
        if (again > 0) blocksRepeated++;
        if (sectionBlocks <= BLOCKS_TRACED || again > 0) {
            System.out.printf("  %s: a month's redraw made a block, %d of the %d nodes it drew again (%d new on the page, %d gone from it); drawn again held still it made %d%s%n"
                            + "    made: %s%n    dropped: %s%n", page.name(), made, drawnAgain, madeNodes.size(), dropped.size(), again,
                    again > 0 ? " (the block repeated: a kept fault)" : " (the month's content, not the pool)", wordsOf(madeNodes, 12), wordsOf(dropped, 12));
        }
        return again > 0;
    }

    /**
     * The common kept law: same top nodes, no unchanged allocation, HANDED_BACK of what each month draws again.
     * Keep every month in Redraws; trace any newly made block through blockHeldStill.
     */
    static void pageKeptCaused(Game g, KeptBench bench, KeptBench.Page page, int n) throws Exception {
        System.out.println("\n--- " + n + ": " + page.name() + " is kept at month " + g.getMonth() + " ---");
        sectionBlocks = 0;
        int[] first = fx(() -> {
            bench.home(page);
            bench.drawKept(page);
            for (int i = 0; i < 3; i++) bench.passes();
            return bench.counts(page);
        });
        System.out.printf("  the first draw made %d nodes through Kept%n", first[0]);
        int sameTop = 0, repeated = 0;
        Redraws redraws = new Redraws(first[0] + first[1]);
        for (int m = 1; m <= MONTHS; m++) {
            final long last = redraws.last;
            Object[] r = fx(() -> {
                List<javafx.scene.Node> before = bench.pageTop();
                java.util.Set<javafx.scene.Node> nodesBefore = bench.nodesOnPage();
                month(g);
                bench.drawKept(page);
                bench.passes();
                int[] c = bench.counts(page);
                long drawnAgain = Math.min(last, c[0] + (long) c[1]);
                boolean block = c[0] * 10L > drawnAgain && blockHeldStill(bench, page, nodesBefore, c[0], drawnAgain);
                java.util.Set<javafx.scene.Node> heldBefore = bench.nodesOnPage();
                DebtManager ledger = g.getDebtManager();
                RateRead rateBefore = RateRead.of(ledger);
                List<RateRead> bandsRead = new ArrayList<>();
                KeptBench.onBandsRead(() -> bandsRead.add(RateRead.of(ledger)));
                try {
                    bench.drawKept(page);
                    bench.passes();
                } finally {
                    KeptBench.onBandsRead(null);
                }
                RateRead rateAfter = RateRead.of(ledger);
                check(page.name() + ": an unchanged draw creates no node", bench.counts(page)[0] == 0);
                if (bench.counts(page)[0] > 0) System.out.print(unchangedDrawReceipt(bench, page, heldBefore, rateBefore, bandsRead, rateAfter));
                return new Object[]{before.equals(bench.pageTop()), c[0], c[1], block};
            });
            if ((boolean) r[0]) sameTop++;
            if ((boolean) r[3]) repeated++;
            redraws.add((int) r[1], (int) r[2]);
        }
        System.out.println("  " + redraws.quietLine());
        check("each month's redraw keeps the page it drew (the same top nodes, " + sameTop + " of " + MONTHS + ")", sameTop == MONTHS);
        check(page.name() + ": each month hands back nine in ten of the nodes it draws again, or more (" + redraws.counts() + ")",
                redraws.holds(HANDED_BACK));
        check(page.name() + ": no block a month made new repeats drawn again held still (KBP1: " + repeated + " did)", repeated == 0);
    }

    /** One reading of the city's rate against the top of the curve, in points (rate less ceiling), and whether the ledger calls it pinned (KBQ1). */
    record RateRead(double points, boolean pinned) {
        static RateRead of(DebtManager ledger) {
            return new RateRead((ledger.getRate() - ledger.ceilingRate()) * 100, ledger.atCeiling());
        }

        @Override public String toString() {
            return String.format(java.util.Locale.ROOT, "%.9f points, %s", points, pinned ? "pinned" : "not pinned");
        }

        /** The readings a draw's bands were read on, each, or "not read" when it read none. */
        static String all(List<RateRead> reads) {
            if (reads.isEmpty()) return "not read";
            List<String> out = new ArrayList<>();
            for (RateRead r : reads) out.add(r.toString());
            return String.join("; ", out);
        }
    }

    /** KBQ1's receipt: what a draw of an unchanged page made and dropped (the words), and the rate before it, at each reading of the bands, and after it. */
    static String unchangedDrawReceipt(KeptBench bench, KeptBench.Page page, java.util.Set<javafx.scene.Node> before, RateRead rateBefore,
                                       List<RateRead> bandsRead, RateRead rateAfter) {
        java.util.Set<javafx.scene.Node> after = bench.nodesOnPage();
        List<javafx.scene.Node> made = new ArrayList<>(), dropped = new ArrayList<>();
        for (javafx.scene.Node node : after) if (!before.contains(node)) made.add(node);
        for (javafx.scene.Node node : before) if (!after.contains(node)) dropped.add(node);
        return String.format("  %s: an unchanged draw made %d nodes through Kept (%d new on the page, %d gone from it)%n"
                        + "    made: %s%n    dropped: %s%n    rate less ceiling: before %s; bands read at %s; after %s%n",
                page.name(), bench.counts(page)[0], made.size(), dropped.size(), wordsOf(made, 12), wordsOf(dropped, 12),
                rateBefore, RateRead.all(bandsRead), rateAfter);
    }

    /** Section n: the kept page shows what the page built new shows, month after month, to the pixel at three months, and a figure made wrong is seen and set right. */
    static void pageShows(Game g, KeptBench bench, KeptBench.Page page, int n) throws Exception {
        System.out.println("\n--- " + n + ": " + page.name() + ", the kept page against a page built new, and its pixels ---");
        List<Integer> shotAt = List.of(1, MONTHS / 2, MONTHS);
        String tag = page.name().replace(' ', '-');
        int differ = 0, shotsSame = 0, shotsAlike = 0;
        String firstDiffer = null;
        for (int m = 1; m <= MONTHS; m++) {
            final int at = m;
            Object[] r = fx(() -> {
                month(g);
                bench.drawKept(page);
                bench.passes();
                bench.finishPageAnimations();
                bench.settle();
                List<String> kept = bench.signature();
                int[] keptPx = shotAt.contains(at) ? bench.pixels() : null;
                bench.showFresh(page);
                bench.finishPageAnimations();
                bench.settle();
                List<String> fresh = bench.signature();
                int[] freshPx = shotAt.contains(at) ? bench.pixels() : null;
                bench.restoreKeptPage();
                return new Object[]{firstDifference(kept, fresh), keptPx, freshPx};
            });
            if (r[0] != null) {
                differ++;
                if (firstDiffer == null) firstDiffer = "month " + g.getMonth() + ", " + r[0];
            }
            if (r[1] != null) {
                int[] a = (int[]) r[1], b = (int[]) r[2];
                if (java.util.Arrays.equals(a, b)) shotsSame++;
                if (alike(a, b)) shotsAlike++;
                if (!java.util.Arrays.equals(a, b)) {
                    System.out.println("  pixels differ at month " + g.getMonth() + ": " + pixelDifference(a, b));
                    String to = System.getProperty("keptcheck.out");
                    if (to != null) {
                        png(a, java.nio.file.Path.of(to, tag + "-kept-m" + g.getMonth() + ".png"));
                        png(b, java.nio.file.Path.of(to, tag + "-new-m" + g.getMonth() + ".png"));
                    }
                }
            }
        }
        if (firstDiffer != null) System.out.println("  first difference: " + firstDiffer);
        check("the kept page's signature equals the new page's at every month (" + differ + " differ)", differ == 0);
        System.out.printf("  %d of %d months the very same pixels%n", shotsSame, shotAt.size());
        check(page.name() + ": the kept page and the new page are the same picture at " + shotAt.size() + " months, to SHADE_LEVELS ("
                + shotsAlike + ")", shotsAlike == shotAt.size());

        // The fixture that causes a difference: one figure on the kept page made wrong by hand.
        Object[] spoilt = fx(() -> {
            bench.drawKept(page);
            bench.passes();
            String was = bench.spoilPage();
            bench.settle();
            List<String> kept = bench.signature();
            int[] keptPx = bench.pixels();
            bench.showFresh(page);
            bench.settle();
            List<String> fresh = bench.signature();
            int[] freshPx = bench.pixels();
            bench.restoreKeptPage();
            bench.drawKept(page);
            bench.settle();
            List<String> mended = bench.signature();
            return new Object[]{was, firstDifference(kept, fresh), alike(keptPx, freshPx), firstDifference(mended, fresh)};
        });
        check("one figure made wrong on the kept page (\"" + spoilt[0] + "\") parts its signature from the new page's",
                spoilt[0] != null && spoilt[1] != null);
        check("...and its picture", !(boolean) spoilt[2]);
        check("...and the next kept draw sets it right again", spoilt[3] == null);
    }

    /**
     * Each choice and its following month equal a page built new; opened folds add to it.
     * KBP1: recurring new blocks fail. Nonrepeating content blocks are printed/countable readings out of the
     * single-month share, with KP6_HANDED_BACK still hard; pageKeptCaused retains all 25 months. Every exclusion/refusal is reported.
     */
    static void pageReshapedCaused(Game g, KeptBench bench, KeptBench.Page page, int n, List<Choice> choices) throws Exception {
        pageReshapedCaused(g, bench, page, n, choices, false);
    }

    /** ...and, with `pixels`, each redraw's picture against the page built new's as well (KP7: the Rankings table is painted, and no signature holds it). */
    static void pageReshapedCaused(Game g, KeptBench bench, KeptBench.Page page, int n, List<Choice> choices, boolean pixels) throws Exception {
        pageReshapedCaused(g, bench, page, n, choices, pixels, false);
    }

    private static void pageReshapedCaused(Game g, KeptBench bench, KeptBench.Page page, int n, List<Choice> choices,
                                          boolean pixels, boolean captureHealthcare) throws Exception {
        System.out.println("\n--- " + n + ": what reshapes " + page.name() + (pixels ? ", to the pixel" : "") + " ---");
        sectionBlocks = 0;
        int size = fx(() -> {
            bench.home(page);
            bench.drawKept(page);
            bench.passes();
            bench.settle();
            return bench.signature().size();
        });
        double worst = Double.MAX_VALUE;
        double worstReading = 1;
        String worstAt = "";
        int worstMade = 0, worstKept = 0, repeated = 0, counted = 0, readings = 0, acted = 0, refused = 0;
        for (Choice c : choices) {
            boolean captureChoice = captureHealthcare && n == 71 && c.name().equals("Spending: Healthcare opened");
            if (captureChoice) captureHealthcare = false;
            String directory = captureChoice ? System.getProperty("keptcheck.capture.healthcare") : null;
            HealthcareCapture capture = directory == null || directory.isBlank() ? null : new HealthcareCapture(directory);
            final int previousSize = size;
            Object[] r = fx(() -> {
                int closedSize = previousSize;
                if (c.baseline() != null) {
                    String premise = c.baseline().on(bench);
                    if (premise != null) return new Object[]{"the choice could not be made: " + premise, 0, Double.NaN, 0, 0, false, false, closedSize};
                    bench.drawKept(page);
                    bench.passes();
                    bench.settle();
                    closedSize = bench.signature().size();
                }
                String premise = c.hand().on(bench);
                if (premise != null) return new Object[]{"the choice could not be made: " + premise, 0, Double.NaN, 0, 0, false, false, closedSize};
                bench.drawKept(page);
                int[] chosen = bench.counts(page);
                String a = observedAgainstNewHeld(g, bench, page, pixels, capture, "primaryA");
                int grown = bench.signature().size();
                java.util.Set<javafx.scene.Node> nodesBefore = bench.nodesOnPage();
                month(g);
                bench.drawKept(page);
                int[] counts = bench.counts(page);
                long drawnAgain = Math.max(1, Math.min(chosen[0] + (long) chosen[1], counts[0] + (long) counts[1]));
                double handedBack = counts[1] / (double) drawnAgain;
                boolean block = !c.acts() && handedBack < HANDED_BACK, again = block && blockHeldStill(bench, page, nodesBefore, counts[0], drawnAgain);
                String b = observedAgainstNewHeld(g, bench, page, pixels, capture, "primaryB");
                return new Object[]{a != null ? a : b, grown, handedBack, counts[0], counts[1], again, block && !again, closedSize};
            });
            String d = (String) r[0];
            if (d != null) System.out.println("  " + c.name() + ": " + d);
            check(c.name() + ": the redraw and the next equal a page built new", d == null);
            if (c.opens()) {
                check(c.name() + " adds to the page (" + r[7] + " lines, then " + r[1] + ")", (int) r[1] > (int) r[7]);
            }
            size = (int) r[1] == 0 ? size : (int) r[1];
            if ((boolean) r[5]) repeated++;
            if (Double.isNaN((double) r[2])) {
                refused++;
            } else if (c.acts()) {
                acted++;
                System.out.printf("  %s: the month after handed back %.1f%% of the page's nodes (the model acted: not counted below)%n", c.name(), (double) r[2] * 100);
            } else if ((boolean) r[6]) {
                readings++;
                blockReadings++;
                worstReading = Math.min(worstReading, (double) r[2]);
                System.out.printf("  %s: the month after handed back %.1f%% of the nodes it drew again, a block of the month's content (a reading: not counted below)%n",
                        c.name(), (double) r[2] * 100);
            } else {
                counted++;
                if ((double) r[2] < worst) {
                    worst = (double) r[2];
                    worstAt = c.name();
                    worstMade = (int) r[3];
                    worstKept = (int) r[4];
                }
            }
        }
        System.out.printf("  the share counts %d of the %d choices' months (%d a block of the month's content, a reading; %d the model acted; %d refused, no month played)%n",
                counted, choices.size(), readings, acted, refused);
        if (worst == Double.MAX_VALUE) System.out.println("  no choice's month was counted (each acted, or made a block of the month's content)");
        else System.out.printf("  the month's redraw after a choice handed back %.1f%% of the nodes it drew again at the fewest (after \"%s\": %d made, %d handed back)%n",
                worst * 100, worstAt, worstMade, worstKept);
        check("a month's redraw after each choice hands back nine in ten of the nodes it draws again, or more", worst >= HANDED_BACK);
        check("nonrepeating content blocks still hand back at least three in four of the nodes drawn again ("
                + readings + " readings, least " + String.format(java.util.Locale.ROOT, "%.1f%%", worstReading * 100) + ")", worstReading >= KP6_HANDED_BACK);
        check("...and no block a month made new after a choice repeats drawn again held still (KBP1: " + repeated + " did)", repeated == 0);
    }

    /** A choice with no side effect on the model: a hand that changes the screen's state only. */
    static Choice choice(String name, Hand hand) {
        return new Choice(name, hand);
    }

    /** Transit built from the model's own types: a Bus Network ordered if the city has none, a month played; what it found. */
    static String ensureTransit(Game g) throws Exception {
        InfrastructureManager roads = g.getInfrastructureManager();
        if (roads.getTransitCapacity() > 0) return String.format("the city has transit already (%.0f seats, %.0f riders)", roads.getTransitCapacity(), roads.getTransitRiders());
        BuildingsTemplate bus = g.getBuildingManager().getTemplateByName("Bus Network");
        quietly(() -> g.buildStack(bus, 2, true));
        month(g);
        month(g);
        return String.format("the city had no transit: two Bus Networks ordered (%.0f seats, %.0f riders after two months)", roads.getTransitCapacity(), roads.getTransitRiders());
    }

    /** Sections 21 to 24: Infrastructure kept. */
    static void infrastructure(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== Infrastructure (KP2) ===");
        System.out.println("  " + fx(() -> ensureTransit(g)));
        KeptBench.Page page = fx(bench::infrastructure);
        pageKeptCaused(g, bench, page, 21);
        pageShows(g, bench, page, 22);
        // UX21 S3: the Books page and the transit, freight and railway folds went (each mode says its own cost at its foot); the roads' fold is the one left.
        List<Choice> choices = List.of(
                new Choice("the roads' fold opened", b -> { b.infraFold("roads", true); return null; }, true),
                new Choice("the roads' fold closed", b -> { b.infraFold("roads", false); return null; }),
                choice("the Transit mode", b -> { b.infraOpen("Transit", "All"); return null; }),
                choice("the Freight mode", b -> { b.infraOpen("Freight", "All"); return null; }),
                choice("Freight asked on its Haulage division (one page, whatever is asked)", b -> { b.infraOpen("Freight", "Haulage"); return null; }),
                choice("Freight asked on its Rail division (one page, whatever is asked)", b -> { b.infraOpen("Freight", "Rail"); return null; }),
                choice("the Ports mode", b -> { b.infraOpen("Ports", "All"); return null; }),
                choice("the Roads mode again", b -> { b.infraOpen("Roads", "All"); return null; }));
        pageReshapedCaused(g, bench, page, 23, choices);
        handOn(g, UX21_INFRA_HAND_ON, "Infrastructure");
    }

    /**
     * The months UX21's pages hand the city on short of the pages they redrew: Infrastructure's four modes play 6 fewer than its five pages
     * did (the Books page's PICTURE_MONTHS), and Sectors' three pages of a business 19 fewer than its five. WHY: the sections after them are
     * tuned on the gate box to the months the city reaches there, and UX21's first box run on 0.9.279 reached the Government tab 25 months
     * early (2822 for 2847), where the bank's room stayed nothing through its preferred and its new shares and section 71's paper went red.
     * handOn() plays them at the end of each, so every later section reads the city it was tuned on. The same in the panel's Sectors
     * sections: two business pages fewer at MONTHS (25) each, and 28 fewer from the list's reshape choices, 78 in all, where the second
     * box run found section 92's paper gone at month 5466.
     */
    static final int UX21_INFRA_HAND_ON = 6, UX21_SECTORS_HAND_ON = 19, UX21_PANEL_HAND_ON = 78;

    /** The months a redrawn block hands the city on short, played (quietly, as every section plays one) so the next block starts where it was tuned. */
    static void handOn(Game g, int months, String block) throws Exception {
        int from = g.getMonth();
        for (int i = 0; i < months; i++) fx(() -> { month(g); return null; });
        System.out.println("  " + block + " hands the city on at month " + g.getMonth() + " (" + (g.getMonth() - from) + " months played to where its old pages left it)");
    }

    /**
     * The folds each page of Services has, by "system/page" (a page not named has none; the books sheets are drawn whole), as UX20 left them:
     * Health's pages each the statement and the fee fold, the schools' ladder as a table and After school's courses, Power's and Water's statements
     * and the dispatch, Safety's reasons, police and prisons on its one page. Some stand in Wide only: the panel draws the line that stands for them.
     */
    static final String[][] SERVICES_FOLDS = {
            {"Health/Overview", "health:sick"}, {"Health/General care", "health:general", "health:fee:general"},
            {"Health/Childcare", "health:CHILDCARE", "health:fee:CHILDCARE"}, {"Health/Senior care", "health:SENIOR", "health:fee:SENIOR"},
            {"Health/Death care", "health:death", "health:fee:death"},
            {"Education/Schools", "education:ladder"}, {"Education/After school", "education:courses"},
            {"Utilities/Power", "utilities:power", "utilities:dispatch"}, {"Utilities/Water", "utilities:water"},
            {"Safety/Overview", "safety:causes", "safety:police", "safety:prisons"}};

    /** Sections 25 to 28: Services kept, every system's every sub-page and every fold on it. */
    static void services(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== Services (KP2) ===");
        KeptBench.Page page = fx(bench::services);
        pageKeptCaused(g, bench, page, 25);
        pageShows(g, bench, page, 26);
        List<Choice> choices = new ArrayList<>();
        for (String[] pageOf : KeptBench.servicesPages()) {
            String area = pageOf[0], sub = pageOf[1];
            choices.add(choice(area + ", " + sub, b -> { b.servicesOpen(area, sub); return null; }));
            for (String[] row : SERVICES_FOLDS) {
                if (!row[0].equals(area + "/" + sub)) continue;
                for (int k = 1; k < row.length; k++) {
                    String key = row[k];
                    // A page with nothing built is one line since UX9, with no fold to open: the fold opens where the model has what it lays out.
                    boolean stands = fx(() -> bench.servicesFoldStands(key));
                    if (!stands) System.out.println("  " + area + ", " + sub + " has nothing built: its page is one line, with no fold " + key);
                    choices.add(new Choice(area + ", " + sub + ": the fold " + key + " opened", b -> { b.servicesFold(key, true); return null; }, stands));
                    choices.add(new Choice(area + ", " + sub + ": the fold " + key + " closed", b -> { b.servicesFold(key, false); return null; }));
                }
            }
        }
        pageReshapedCaused(g, bench, page, 27, choices);
    }

    /**
     * Sections 21, 25, 29, 33 and 82 in the panel (UX9): People, Household money, Services, Infrastructure and the land office drawn in their
     * panel form month after month, reshaped, and drawn wide and back: each redraw equal to a page built new.
     */
    static void cityInThePanel(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== People, Services, Infrastructure and the land office in the panel (UX9) ===");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            bench.narrow(true);
            return null;
        });
        try {
            KeptBench.Page people = fx(() -> bench.people("People in the panel")), money = fx(() -> bench.householdMoney("Household money in the panel"));
            KeptBench.Page infra = fx(bench::infrastructure), services = fx(bench::services), land = fx(bench::land);
            for (KeptBench.Page p : List.of(people, money, infra, services, land)) pageKeptCaused(g, bench, p, p == people || p == money ? 82 : p == infra ? 21 : p == services ? 25 : 29);

            List<Choice> who = new ArrayList<>();
            for (String fold : KeptBench.PEOPLE_FOLDS) {
                who.add(choice("People's fold " + fold + " opened", b -> { b.peopleFold(fold, true); return null; }));
                who.add(choice("...and " + fold + " closed", b -> { b.peopleFold(fold, false); return null; }));
            }
            who.add(choice("People wide", b -> { b.narrow(false); return null; }));
            who.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
            pageReshapedCaused(g, bench, people, 82, who);

            List<String> cells = fx(bench::householdCells);
            check("fixture: there are households to open the books of (" + cells.size() + ")", !cells.isEmpty());
            List<Choice> purse = new ArrayList<>();
            for (String v : KeptBench.householdViews()) purse.add(choice("the view " + v, b -> { b.householdView(v); return null; }));
            if (!cells.isEmpty()) {
                purse.add(choice("the first cell opened", b -> { b.householdCell(cells.get(0)); return null; }));
                purse.add(choice("the last cell opened", b -> { b.householdCell(cells.get(cells.size() - 1)); return null; }));
            }
            purse.add(choice("no cell open", b -> { b.householdCell(""); return null; }));
            purse.add(choice("Household money wide", b -> { b.narrow(false); return null; }));
            purse.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
            pageReshapedCaused(g, bench, money, 84, purse);

            List<Choice> ways = new ArrayList<>();
            for (String p : KeptBench.infraPages()) ways.add(choice("Infrastructure's " + p + " page", b -> { b.infraOpen(p, "All"); return null; }));
            ways.add(choice("Freight on its Haulage division", b -> { b.infraOpen("Freight", "Haulage"); return null; }));
            ways.add(choice("Freight on its Rail division", b -> { b.infraOpen("Freight", "Rail"); return null; }));
            ways.add(choice("Freight wide", b -> { b.infraOpen("Freight", "All"); b.narrow(false); return null; }));
            ways.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
            pageReshapedCaused(g, bench, infra, 23, ways);

            List<Choice> care = new ArrayList<>();
            for (String[] pageOf : KeptBench.servicesPages()) care.add(choice(pageOf[0] + ", " + pageOf[1], b -> { b.servicesOpen(pageOf[0], pageOf[1]); return null; }));
            care.add(choice("Services wide", b -> { b.narrow(false); return null; }));
            care.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
            pageReshapedCaused(g, bench, services, 27, care);

            List<Choice> office = new ArrayList<>();
            for (int side = 0; side < 4; side++) {
                final int s = side;
                office.add(choice("side " + side + " picked", b -> { b.landSide(s); return null; }));
            }
            office.add(choice("the offer at place 0 picked", b -> { b.landPlace(0); return null; }));
            office.add(choice("no offer picked", b -> { b.landPlace(-1); return null; }));
            office.add(choice("the best 1 to buy", b -> { b.landCount(1); return null; }));
            office.add(choice("the best 12 to buy", b -> { b.landCount(12); return null; }));
            office.add(new Choice("the details fold opened", b -> { b.landDetails(true); return null; }, true));
            office.add(choice("the details fold closed", b -> { b.landDetails(false); return null; }));
            office.add(choice("the office wide", b -> { b.narrow(false); return null; }));
            office.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
            pageReshapedCaused(g, bench, land, 31, office);
            List<Integer> ids = fx(bench::landFundingIds);
            if (ids != null) {
                KeptBench.Page funding = fx(() -> bench.landFunding(ids));
                pageReshapedCaused(g, bench, funding, 33, List.of(choice(funding.name() + " opened in the panel", b -> null)));
            } else System.out.println("  the city can pay for the whole shelf: there is no funding page to draw in the panel");
            KeptBench.Page fell = fx(() -> bench.landFellShort("bond", 1, 3));
            pageReshapedCaused(g, bench, fell, 33, List.of(choice(fell.name() + " opened in the panel", b -> null)));
        } finally {
            fx(() -> { bench.narrow(false); return null; });
        }
    }

    /* ============ UX20 (H-A2): People's and Household money's new pages, kept across a month ============ */

    /** Months each UX20 sequence below is held through: enough for a figure to move and for a page to be handed back more than once. */
    static final int UX20_MONTHS = 4;

    /**
     * UX20's guard (docs/queue/UX20.md, "The guard"): what the redone People and Household money pages hand back across a month, in the panel and
     * Wide, each as an object that is the same before and after (a kept node is one object): People's head card, its alarm rows and its six
     * groups; Household money's matrix cells and their figures, the Left over | Months of cover switch where it was put; and an open household's
     * or tier's books - the card, the flow's SankeyPane and its camera, the switch of the two halves, and the statement half's lines. And
     * (H-K1) Services' four systems: the tabs' worst figures, every page of Health, Education, Utilities and Safety with its folds as they were put,
     * After school's switch of the adult stage, and each system's books sheet in Wide: ux20Services, run last (ux20ServicesKept).
     */
    static void ux20Kept(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== UX20 (H-A2): People's head, alarms and groups and Household money's matrix, switches and open books, kept across a month ===");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        for (boolean panel : new boolean[]{true, false}) {
            String form = panel ? "in the panel" : "wide";
            fx(() -> {
                bench.narrow(panel);
                return null;
            });
            try {
                ux20People(g, bench, form);
                ux20Matrix(g, bench, form);
                ux20Books(g, bench, form);
            } finally {
                fx(() -> {
                    bench.narrow(false);
                    return null;
                });
            }
        }
    }

    /** UX20's guard for Services' four systems in the panel and in Wide (ux20Services), run after every other section: it plays about two hundred months. */
    static void ux20ServicesKept(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== UX20 (H-K1): Services' tabs, every page of its four systems and their books sheets, kept across a month ===");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        for (boolean panel : new boolean[]{true, false}) {
            fx(() -> {
                bench.narrow(panel);
                return null;
            });
            try {
                ux20Services(g, bench, panel ? "in the panel" : "wide", panel);
            } finally {
                fx(() -> {
                    bench.narrow(false);
                    return null;
                });
            }
        }
    }

    /**
     * UX20's guard for Government's three pages and Sectors' The economy in the panel and in Wide (ux20Government, H-K2, docs/queue/UX20.md "The guard"), run
     * beside H-K1's ux20ServicesKept and before it: each page held across months with its folds and lines shut and then open, the month's flow of the Overview as the
     * same SankeyPane at the camera it was put, and The economy's rolling year as the same chart in Wide.
     */
    static void ux20GovernmentKept(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== UX20 (H-K2): Government's three pages and Sectors' The economy, kept across a month ===");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        for (boolean panel : new boolean[]{true, false}) {
            fx(() -> {
                bench.narrow(panel);
                return null;
            });
            try {
                ux20Government(g, bench, panel ? "in the panel" : "wide", panel);
            } finally {
                fx(() -> {
                    bench.narrow(false);
                    return null;
                });
            }
        }
    }

    /** Government's three pages and Sectors' The economy in one form: each held across a month (ux20Held), the Overview's flow (ux20Flow), the rolling year (ux20Chart). */
    static void ux20Government(Game g, KeptBench bench, String form, boolean panel) throws Exception {
        System.out.println("\n--- UX20: Government and The economy " + form + ": every page, the month's flow and the rolling year across a month ---");
        int[] scrolls = {0};
        check("Government has its three pages, Overview, Revenue and Spending (" + KeptBench.governmentPages() + ")",
                KeptBench.governmentPages().equals(List.of("Overview", "Revenue", "Spending")));
        for (String p : KeptBench.governmentPages()) {
            KeptBench.Page page = fx(() -> bench.government("Government " + form + ", " + p, p));
            ux20Held(g, bench, page, "Government " + form + ", " + p, (b, open) -> {
                for (String f : KeptBench.governmentAllFolds()) b.governmentFold(f, open);
                for (String line : KeptBench.governmentLines(p)) b.governmentLine(p, line, open);
            }, scrolls, true);
            if (p.equals(KeptBench.governmentPages().get(0))) ux20Flow(g, bench, page, "Government " + form + ", " + p);
        }
        KeptBench.Page economy = fx(() -> bench.economy("Sectors' The economy " + form));
        ux20Held(g, bench, economy, "Sectors, The economy " + form, null, scrolls, false);
        ux20Chart(g, bench, economy, "Sectors, The economy " + form, panel);
        check("Government and The economy " + form + ": some page was long enough to scroll, and its scroll was held (" + scrolls[0] + " pages)", scrolls[0] > 0);
        fx(() -> {
            bench.home(economy);
            return null;
        });
    }

    /** Government's real month redraw, including keepMenu's pixel hold on this bench's scene.
     * drawKept(Page) draws only the page; native ScrollPane layout alone can move its pixels
     * when a budget row disappears (the original Revenue finding, month 7112). */
    static void ux20GovernmentDraw(KeptBench bench) throws Exception {
        realDraw(bench, bench::showGovernment);
    }

    /** The Bank's real month redraw, keepMenu's hold on this bench's scene, as ux20GovernmentDraw has Government's (GSS1): drawKept(Page)
     *  draws the page alone with no hold, so Lending at its foot measured a bare ScrollPane, a redraw the game never makes (PW8's month 7384). */
    static void bankDraw(KeptBench bench) {
        realDraw(bench, bench::showBank);
    }

    /** A tab's real show method run with the window's scene set to the bench's, so keepMenu's hold of the page's places is on this scene. */
    static void realDraw(KeptBench bench, Runnable show) {
        try {
            Object ui = healthcareField(bench, "ui");
            java.lang.reflect.Field scene = ui.getClass().getDeclaredField("scene");
            scene.setAccessible(true);
            Object was = scene.get(ui);
            scene.set(ui, bench.shownScroller().getScene());
            try {
                show.run();
            } finally {
                scene.set(ui, was);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Cause the original row/height transition, with the empty-lines sentence still wrapped.
     * 37 px of short-page travel is the original finding's measured room; adding the real
     * Business tax row gives 88 px. Nothing in the original city's sequence is changed. */
    static void governmentPlaceProof() throws Exception {
        for (var result : fx(ham.citybuildersim.ui.KeptAnchorBench::run)) check(result.label(), result.ok());
        System.out.println("\n--- Government: a disappearing Revenue row keeps top, middle and bottom through the real show path ---");
        Game g = fx(() -> LongPlaytest.probeTodayCity(GameFiles.scratch("kept-revenue-place"), null));
        for (int intent = 0; intent < 3; intent++) {
            final int at = intent;
            fx(() -> {
                NationalAccounts na = g.getEconomyManager().getNationalAccounts();
                java.lang.reflect.Field business = NationalAccounts.class.getDeclaredField("taxBusiness");
                java.lang.reflect.Field industrial = NationalAccounts.class.getDeclaredField("taxIndustrial");
                business.setAccessible(true);
                industrial.setAccessible(true);
                business.setDouble(na, 0);
                industrial.setDouble(na, 0); // Both contribute to the one Business tax row.
                KeptBench bench = new KeptBench(g);
                bench.narrow(true);
                KeptBench.Page page = bench.government("Revenue place fixture", "Revenue");
                bench.home(page);
                bench.drawKept(page);
                bench.passes();
                javafx.scene.control.ScrollPane scroll = bench.shownScroller();
                javafx.scene.Node content = scroll.getContent();
                javafx.scene.Scene old = scroll.getScene();
                javafx.scene.Parent root = old.getRoot();
                double height = old.getHeight() + content.getLayoutBounds().getHeight() - 37 - scroll.getViewportBounds().getHeight();
                old.setRoot(new javafx.scene.Group());
                javafx.scene.Scene scene = new javafx.scene.Scene(root, old.getWidth(), height);
                scene.getStylesheets().setAll(old.getStylesheets());
                for (int pass = 0; pass < 4; pass++) { root.applyCss(); root.layout(); }
                String label = "Revenue shrinking-row fixture, " + new String[]{"top", "middle", "bottom"}[at];
                check(label + ": actual page has 37 px of travel", Math.abs(farthest(scroll) - 37) < .01);
                scroll.setVvalue(new double[]{0, .5, 1}[at]);
                root.layout();
                for (boolean present : new boolean[]{true, false}) {
                    double before = offset(scroll), tall = content.getLayoutBounds().getHeight();
                    KeptScrollReading reading = KeptScrollReading.take(scroll);
                    Map<String, javafx.scene.Node> parts = bench.shownParts();
                    business.setDouble(na, present ? 1_000_000 : 0);
                    ux20GovernmentDraw(bench);
                    for (int pass = 0; pass < 4; pass++) { root.applyCss(); root.layout(); }
                    List<javafx.scene.Node> nodes = new ArrayList<>();
                    governmentPlaceNodes(content, nodes);
                    boolean row = nodes.stream().anyMatch(n -> n instanceof javafx.scene.control.Label l && l.getText().equals("Business tax"));
                    boolean wrapped = nodes.stream().anyMatch(n -> n instanceof javafx.scene.control.Label l
                            && l.getText().startsWith("nothing this month:") && l.getHeight() > l.prefHeight(Double.MAX_VALUE) + 1);
                    boolean retained = bench.shownParts().entrySet().stream().allMatch(e -> !parts.containsKey(e.getKey()) || parts.get(e.getKey()) == e.getValue());
                    double now = offset(scroll), expected = reading.expected(scroll);
                    String step = label + (present ? ", row appears" : ", row disappears");
                    check(step + ": real Business tax row and wrapped empty-lines sentence cause the height change",
                            row == present && wrapped && (present ? content.getLayoutBounds().getHeight() > tall : content.getLayoutBounds().getHeight() < tall));
                    check(step + ": scroller, content and all surviving parts are the same nodes",
                            bench.shownScroller() == scroll && scroll.getContent() == content && retained);
                    check(step + ": place holds its visible words (" + before + " -> " + now + " px; expected " + expected + ")",
                            Math.abs(now - expected) < 1.5);
                }
                return null;
            });
        }
    }

    private static void governmentPlaceNodes(javafx.scene.Node node, List<javafx.scene.Node> nodes) {
        nodes.add(node);
        if (node instanceof javafx.scene.Parent parent)
            for (javafx.scene.Node child : parent.getChildrenUnmodifiable()) governmentPlaceNodes(child, nodes);
    }

    /* ----- KAN1: GSS1's caused rows restated by the words in view, at middle and foot alike ----- */

    /** How much taller a fixture makes the head over a page's scroller, as a figure's note that wraps to another line makes it (Lending wide, 4 px at PW8's month 7384). */
    static final double GSS1_HEAD_PX = 9;

    /**
     * GSS1's caused coverage of KeptCheck's three scroll reds (Government in the panel, Spending, at months 5898 and 7117; Lending wide at
     * 7384), through the real show paths. A row above the window shifts the scroll by its height to hold the words; a changed head over
     * the scroller changes the viewport but leaves the content offset alone. Growth below the anchor leaves its words at the same pixel,
     * whether the player put the page at its foot or a prior shrink clamped it there. These are ordinary pages; a log's explicit end
     * intent is proved separately. Each case keeps KeptCheck's 1.5 px tolerance (scrollLost).
     */
    static void footPlaceProof() throws Exception {
        System.out.println("\n--- KAN1: ordinary pages hold their words at middle and foot; the top stays the top ---");
        Game g = fx(() -> LongPlaytest.probeTodayCity(GameFiles.scratch("kept-foot-place"), null));
        fx(() -> {
            NationalAccounts na = g.getEconomyManager().getNationalAccounts();
            java.lang.reflect.Field business = NationalAccounts.class.getDeclaredField("taxBusiness");
            java.lang.reflect.Field industrial = NationalAccounts.class.getDeclaredField("taxIndustrial");
            business.setAccessible(true);
            industrial.setAccessible(true);
            industrial.setDouble(na, 0); // Both feed the one Business tax row: the row is there with business tax, gone without.
            KeptBench bench = new KeptBench(g);
            bench.narrow(true);
            KeptBench.Page page = bench.government("GSS1 foot place fixture", "Revenue");
            bench.home(page);
            business.setDouble(na, 1_000_000);
            bench.drawKept(page);
            bench.passes();
            javafx.scene.control.ScrollPane scroll = bench.shownScroller();
            javafx.scene.Node content = scroll.getContent();
            double tallWith = content.getLayoutBounds().getHeight();
            javafx.scene.Node row = footRow(content);
            double rowTop = row == null ? Double.NaN : footTop(content, row);
            business.setDouble(na, 0);
            ux20GovernmentDraw(bench);
            bench.passes();
            double grow = tallWith - content.getLayoutBounds().getHeight();
            check("fixture: the Business tax row comes and goes with the business tax, " + String.format("%.0f px", grow) + " of the Revenue page in the panel, its top "
                    + String.format("%.0f px", rowTop) + " down it", row != null && footRow(content) == null && grow >= 10);
            if (row == null || grow < 10) return null;

            // 1. A row ABOVE the window shifts the scroll to hold the words (PW8's Lending row, above the place at month 630 of the probe).
            double travel = rowTop + grow + 150;
            javafx.scene.Parent root = footTravel(scroll, travel);
            boolean roomy = Math.abs(farthest(scroll) - travel) < 1 && scroll.getViewportBounds().getHeight() >= 150;
            scroll.setVvalue(1);
            footSettle(root);
            double before = offset(scroll);
            business.setDouble(na, 1_000_000);
            ux20GovernmentDraw(bench);
            footSettle(root);
            javafx.scene.Node came = footRow(content);
            double cameAt = came == null ? Double.NaN : footTop(content, came);
            check("fixture: at its foot (" + String.format("%.1f of %.1f px", before, travel) + ") the row comes " + String.format("%.0f px", cameAt)
                    + " down the page, above the window's top, and the page grows", roomy && came != null && cameAt + grow <= before && content.getLayoutBounds().getHeight() > tallWith - 1);
            check("a place at its foot holds its words when a row comes above the window (" + String.format("%.1f -> %.1f px", before, offset(scroll)) + ")",
                    bench.shownScroller() == scroll && scroll.getContent() == content && Math.abs(offset(scroll) - before - grow) < 1.5);

            // 2. At the foot, the head over the scroller a line taller: the window shrinks from its top and the pixel holds (Lending wide, month 7384).
            scroll.setVvalue(0);
            scroll.setVvalue(1);
            footSettle(root);
            before = offset(scroll);
            double window = scroll.getViewportBounds().getHeight();
            ux20GovernmentDraw(bench);
            javafx.scene.layout.Region head = footHead(scroll);
            double headWas = head == null ? 0 : head.getMinHeight();
            if (head != null) head.setMinHeight(head.getHeight() + GSS1_HEAD_PX);
            footSettle(root);
            double shrank = window - scroll.getViewportBounds().getHeight();
            check("fixture: in the panel, at its foot, the head over Revenue's scroller is " + GSS1_HEAD_PX + " px taller after the month's draw and the window "
                    + String.format("%.1f px", shrank) + " shorter", head != null && Math.abs(shrank - GSS1_HEAD_PX) < 1);
            check("a place at its foot keeps its pixel when the window shrinks from its top (" + String.format("%.1f -> %.1f px", before, offset(scroll)) + ")",
                    Math.abs(offset(scroll) - before) < 1.5);
            if (head != null) head.setMinHeight(headWas);
            footSettle(root);

            // 3. A middle place the row's going shrinks to the foot: the row comes back in view and the pixel holds (Government's Spending, months 5898 and 7117).
            root = footTravel(scroll, grow + 10);
            double middle = grow + 5;
            scroll.setVvalue(middle / farthest(scroll));
            footSettle(root);
            double put = offset(scroll);
            business.setDouble(na, 0);
            ux20GovernmentDraw(bench);
            footSettle(root);
            double clamped = offset(scroll);
            boolean foot = scroll.getVvalue() == scroll.getVmax() && Math.abs(clamped - farthest(scroll)) < 1.5 && clamped < put - 1.5;
            business.setDouble(na, 1_000_000);
            ux20GovernmentDraw(bench);
            footSettle(root);
            came = footRow(content);
            cameAt = came == null ? Double.NaN : footTop(content, came);
            check("fixture: a place put in the middle (" + String.format("%.1f px", put) + ") goes to the foot as the row goes (" + String.format("%.1f px", clamped)
                    + "), and the row comes back in view (" + String.format("%.0f px", cameAt) + " down the page)", foot && came != null && cameAt > clamped);
            check("a middle place the page shrank to its foot keeps its pixel when the page grows back in view (" + String.format("%.1f -> %.1f px", clamped, offset(scroll)) + ")",
                    Math.abs(offset(scroll) - clamped) < 1.5);

            // 4. A hand-put foot reads the same words as a middle place: growth below its anchor does not pull them away.
            business.setDouble(na, 0);
            ux20GovernmentDraw(bench);
            footSettle(root);
            scroll.setVvalue(0);
            scroll.setVvalue(1);
            footSettle(root);
            before = offset(scroll);
            KeptScrollReading footReading = KeptScrollReading.take(scroll);
            business.setDouble(na, 1_000_000);
            ux20GovernmentDraw(bench);
            footSettle(root);
            came = footRow(content);
            cameAt = came == null ? Double.NaN : footTop(content, came);
            check("fixture: a page put at its foot by hand (" + String.format("%.1f px", before) + "), the row comes in view (" + String.format("%.0f px", cameAt) + " down it)",
                    came != null && cameAt > before && farthest(scroll) > before + 5);
            check("...and the page holds its words instead of following the foot (" + String.format("%.1f of %.1f px", offset(scroll), farthest(scroll)) + ")",
                    footReading.lost(scroll, 1.5) == null);
            return null;
        });

        // 5. Lending wide at its foot, the head over its scroller a line taller: through the Bank's real show path, the pixel holds (PW8's month 7384).
        KeptBench bench = fx(() -> {
            KeptBench b = new KeptBench(g);
            b.clock(false, null);
            b.speed(0);
            return b;
        });
        KeptBench.Page lending = fx(() -> bench.bank("GSS1 Lending wide foot fixture", "pages", "Lending", false));
        arrive(bench, lending);
        fx(() -> {
            javafx.scene.control.ScrollPane scroll = bench.shownScroller();
            boolean tall = scroll != null && farthest(scroll) > 100;
            if (scroll != null) {
                scroll.setVvalue(1);
                bench.passes();
            }
            double before = offset(scroll), window = scroll == null ? 0 : scroll.getViewportBounds().getHeight();
            if (scroll != null) bankDraw(bench);
            javafx.scene.layout.Region head = scroll == null ? null : footHead(scroll);
            if (head != null) head.setMinHeight(head.getHeight() + GSS1_HEAD_PX);
            bench.passes();
            double shrank = scroll == null ? 0 : window - scroll.getViewportBounds().getHeight();
            check("fixture: Lending wide at its foot (" + String.format("%.1f px", before) + "), its head " + GSS1_HEAD_PX + " px taller after the Bank's redraw and its window "
                    + String.format("%.1f px", shrank) + " shorter", tall && head != null && shrank > GSS1_HEAD_PX - 1);
            check("Lending wide: a place at its foot keeps its pixel when the head over it grows (" + String.format("%.1f -> %.1f px", before, offset(scroll)) + ")",
                    scroll != null && bench.shownScroller() == scroll && Math.abs(offset(scroll) - before) < 1.5);
            return null;
        });
    }

    /** The Revenue page's Business tax row (its label), or null when the page has none. */
    static javafx.scene.Node footRow(javafx.scene.Node content) {
        List<javafx.scene.Node> nodes = new ArrayList<>();
        governmentPlaceNodes(content, nodes);
        return nodes.stream().filter(n -> n instanceof javafx.scene.control.Label l && l.getText().equals("Business tax") && l.isVisible()).findFirst().orElse(null);
    }

    /** A node's top in its scroller's content, in px. */
    static double footTop(javafx.scene.Node content, javafx.scene.Node n) {
        return content.sceneToLocal(n.localToScene(0, 0)).getY();
    }

    /** Native laptop pictures of the two requested pages, one scratch city and one JVM per revision. */
    static void kan1Pictures(String revision) throws Exception {
        Game g = fx(() -> LongPlaytest.probeTodayCity(GameFiles.scratch("kan1-pictures"), null));
        fx(() -> { month(g); return null; }); // Real spending accounts before choosing a reading place.
        Path directory = Path.of(System.getProperty("user.home"), "Documents", "Civic Ledger", "trailer-pictures", "KAN1", revision);
        for (boolean government : new boolean[]{true, false}) {
            for (double place : new double[]{.5, 1}) {
                fx(() -> {
                    KeptBench bench = new KeptBench(g);
                    bench.clock(false, null);
                    bench.speed(0);
                    bench.narrow(government);
                    KeptBench.Page page = government ? bench.government("KAN1 Spending", "Spending")
                            : bench.bank("KAN1 Lending", "pages", "Lending", false);
                    bench.home(page);
                    if (government) {
                        for (String fold : KeptBench.governmentAllFolds()) bench.governmentFold(fold, true);
                        for (String line : KeptBench.governmentLines("Spending")) bench.governmentLine("Spending", line, true);
                    }
                    bench.drawKept(page);
                    bench.passes();
                    var scroll = bench.shownScroller();
                    var oldScene = scroll.getScene();
                    javafx.scene.Parent root = oldScene.getRoot();
                    oldScene.setRoot(new javafx.scene.Group());
                    var scene = new javafx.scene.Scene(root, 1456, 900);
                    scene.getStylesheets().setAll(oldScene.getStylesheets());
                    footSettle(root);
                    if (farthest(scroll) <= 0) root = footTravel(scroll, 120);
                    if (farthest(scroll) <= 0) throw new IllegalStateException("KAN1 picture page must scroll");
                    scroll.setVvalue(place);
                    footSettle(root);
                    String name = (government ? "spending" : "lending") + (place == 1 ? "-foot" : "-middle");
                    int month = g.getMonth();
                    System.out.println("KAN1 picture geometry " + name + ": scene " + scroll.getScene().getWidth() + "x" + scroll.getScene().getHeight()
                            + ", content " + scroll.getContent().getLayoutBounds().getHeight() + ", viewport " + scroll.getViewportBounds().getHeight());
                    kan1Picture(scroll.getScene(), directory.resolve(name + "-1-month-" + month + ".png"));
                    KeptScrollReading reading = KeptScrollReading.take(scroll);
                    month(g);
                    if (government) ux20GovernmentDraw(bench); else bankDraw(bench);
                    footSettle(root);
                    kan1Picture(scroll.getScene(), directory.resolve(name + "-2-month-" + g.getMonth() + ".png"));
                    System.out.println("KAN1 picture " + name + " months " + month + " -> " + g.getMonth()
                            + ": " + reading.lost(scroll, 1.5));
                    return null;
                });
            }
        }
    }

    static void kan1Picture(javafx.scene.Scene scene, Path file) throws Exception {
        var image = scene.snapshot(null);
        int width = (int) image.getWidth(), height = (int) image.getHeight();
        int[] pixels = new int[2 + width * height];
        pixels[0] = width;
        pixels[1] = height;
        image.getPixelReader().getPixels(0, 0, width, height, javafx.scene.image.PixelFormat.getIntArgbInstance(), pixels, 2, width);
        png(pixels, file);
    }

    /** The node over a scroller in the box that lays the two out, a page's head: the child before the scroller's branch, or null. */
    static javafx.scene.layout.Region footHead(javafx.scene.control.ScrollPane scroll) {
        for (javafx.scene.Node at = scroll; at.getParent() != null; at = at.getParent()) {
            List<javafx.scene.Node> kids = at.getParent().getChildrenUnmodifiable();
            int i = kids.indexOf(at);
            if (i > 0 && kids.get(i - 1) instanceof javafx.scene.layout.Region r && r.isManaged() && r.isVisible() && r.getHeight() > 0) return r;
        }
        return null;
    }

    /** The page laid out as a frame's pulses would lay it out, four times over (governmentPlaceProof's). */
    static void footSettle(javafx.scene.Parent root) {
        for (int pass = 0; pass < 4; pass++) {
            root.applyCss();
            root.layout();
        }
    }

    /** The page's scene made again at the height that leaves its scroller `travel` px to scroll (governmentPlaceProof's way), and laid out. */
    static javafx.scene.Parent footTravel(javafx.scene.control.ScrollPane scroll, double travel) {
        javafx.scene.Scene old = scroll.getScene();
        javafx.scene.Parent root = old.getRoot();
        double height = old.getHeight() + scroll.getContent().getLayoutBounds().getHeight() - travel - scroll.getViewportBounds().getHeight();
        old.setRoot(new javafx.scene.Group());
        javafx.scene.Scene scene = new javafx.scene.Scene(root, old.getWidth(), height);
        scene.getStylesheets().setAll(old.getStylesheets());
        footSettle(root);
        return root;
    }

    /** KGF1's caused coverage: a wealth fold arrives and leaves in both forms, shut and open. */
    static void governmentFoldBandProof() throws Exception {
        System.out.println("\n--- KGF1. Government's folds follow its caused wealth bands ---\n");
        Game town = fx(() -> LongPlaytest.probeTodayCity(GameFiles.scratch("kept-government-bands"), null));
        check("the band fixture has actual annual revenue", GovernmentView.of(town).annualRevenue() > 0);
        if (!(GovernmentView.of(town).annualRevenue() > 0)) return;
        double sound = (GovernmentView.SOUND_MIN + GovernmentView.RICH_MIN) / 2;
        double thin = (GovernmentView.THIN_MIN + GovernmentView.SOUND_MIN) / 2;
        double broke = GovernmentView.THIN_MIN / 2;
        double[] years = {thin, broke, sound, sound};
        GovernmentView.Band[] bands = {GovernmentView.Band.THIN, GovernmentView.Band.BROKE,
                GovernmentView.Band.SOUND, GovernmentView.Band.SOUND};
        Runnable previous = afterMonth;
        try {
            for (boolean panel : new boolean[]{true, false}) {
                KeptBench bench = fx(() -> {
                    KeptBench b = new KeptBench(town);
                    b.narrow(panel);
                    return b;
                });
                String form = panel ? "in the panel" : "wide";
                KeptBench.Page page = fx(() -> bench.government("caused Government " + form, "Overview"));
                int[] next = {0};
                afterMonth = () -> {
                    int at = next[0]++;
                    governmentBand(town, years[at], bands[at], "Government " + form + ", draw " + (at + 1) + ", model month " + town.getMonth());
                };
                int changedBefore = ux20ToggleChanges;
                ux20Held(town, bench, page, "caused Government " + form + ", Overview", (b, open) -> {
                    next[0] = 0;
                    governmentBand(town, sound, GovernmentView.Band.SOUND, "Government " + form + ", start " + (open ? "open" : "shut"));
                    for (String fold : KeptBench.governmentAllFolds()) b.governmentFold(fold, open);
                }, new int[]{0}, true);
                check("Government " + form + ": the toggle set really changes on entering and leaving the low bands, shut and open ("
                        + (ux20ToggleChanges - changedBefore) + " changes)", ux20ToggleChanges - changedBefore == 4);
            }
        } finally {
            afterMonth = previous;
        }
    }

    /** Use the model's wealth/revenue reads and band constants, with its explicit fixture treasury setter. */
    static void governmentBand(Game g, double years, GovernmentView.Band expected, String label) {
        GovernmentView before = GovernmentView.of(g);
        g.setCashForTest(g.getCash() + years * before.annualRevenue() - before.netWealth());
        GovernmentView now = GovernmentView.of(g);
        System.out.printf(java.util.Locale.ROOT, "  %s: net wealth %.3f / annual revenue %.3f = %.6f years%n",
                label, now.netWealth(), now.annualRevenue(), now.netWealth() / now.annualRevenue());
        check(label + ": caused " + expected + " (" + now.band() + ")", now.band() == expected);
    }

    static int ux20ToggleChanges;

    record Ux20Toggle(javafx.scene.control.Labeled node, boolean open) { }
    record Ux20Toggles(Map<String, Ux20Toggle> byTitle, boolean unique, int count) { }

    /** foldToggles supplies only "details <arrow> <title>"; the title is independent of order, arrow and Node identity. */
    static Ux20Toggles ux20Toggles(KeptBench bench) {
        List<javafx.scene.control.Labeled> toggles = bench.foldToggles();
        Map<String, Ux20Toggle> byTitle = new LinkedHashMap<>();
        boolean unique = true;
        for (var toggle : toggles) {
            String title = toggle.getText().substring("details ".length() + 1).stripLeading();
            if (title.isBlank() || byTitle.put(title, new Ux20Toggle(toggle, KeptBench.foldOpen(toggle))) != null) unique = false;
        }
        return new Ux20Toggles(byTitle, unique, toggles.size());
    }

    /**
     * One page held across a month, as ux20ServicesPage holds a page of Services (the page read by KeptBench.shownParts() and shownScroller()): its folds and
     * lines shut and, where `folds` puts them (true for open, false for shut), open; its parts the same nodes, its scroller and place, and its fold toggles
     * present in both months the same nodes with their prior open state. Every current fold is as put, including a newly arriving fold; the page equals one built new.
     */
    static void ux20Held(Game g, KeptBench bench, KeptBench.Page page, String name, java.util.function.BiConsumer<KeptBench, Boolean> folds, int[] scrolls, boolean government) throws Exception {
        for (boolean opened : folds == null ? new boolean[]{false} : new boolean[]{false, true}) {
            String label = name + (opened ? ", every fold and line open" : "");
            boolean[] scrollable = fx(() -> {
                bench.home(page);
                if (folds != null) folds.accept(bench, opened);
                bench.drawKept(page);
                bench.passes();
                javafx.scene.control.ScrollPane sc = bench.shownScroller();
                boolean long_ = sc != null && sc.getContent() != null && sc.getContent().getBoundsInLocal().getHeight() > sc.getViewportBounds().getHeight() + 20;
                if (sc != null) {
                    sc.setVvalue(long_ ? .5 : 0);
                    bench.passes();
                }
                return new boolean[]{long_};
            });
            Map<String, javafx.scene.Node> first = fx(bench::shownParts);
            int toggles0 = fx(() -> bench.foldToggles().size());
            int had = 0, same = 0, held = 0, togglesSame = 0, toggleHad = 0, toggleKeys = 0, openKept = 0;
            List<String> remade = new ArrayList<>(), differ = new ArrayList<>(), moves = new ArrayList<>();
            for (int m = 1; m <= UX20_MONTHS; m++) {
                Object[] r = fx(() -> {
                    javafx.scene.control.ScrollPane before = bench.shownScroller();
                    javafx.scene.Node content = before == null ? null : before.getContent();
                    KeptScrollReading v = KeptScrollReading.take(before);
                    Map<String, javafx.scene.Node> was = bench.shownParts();
                    Ux20Toggles toggleWas = ux20Toggles(bench);
                    month(g);
                    if (government) ux20GovernmentDraw(bench);
                    else bench.drawKept(page);
                    bench.passes();
                    int h = 0, s = 0;
                    List<String> made = new ArrayList<>();
                    for (Map.Entry<String, javafx.scene.Node> e : bench.shownParts().entrySet()) {
                        javafx.scene.Node w = was.get(e.getKey());
                        if (w == null) continue;
                        h++;
                        if (w == e.getValue()) s++;
                        else made.add(e.getKey());
                    }
                    Ux20Toggles toggles = ux20Toggles(bench);
                    if (!toggles.byTitle().keySet().equals(toggleWas.byTitle().keySet())) ux20ToggleChanges++;
                    boolean unique = toggleWas.unique() && toggles.unique();
                    boolean same_ = unique;
                    int shared = 0;
                    for (var e : toggles.byTitle().entrySet()) {
                        Ux20Toggle previous = toggleWas.byTitle().get(e.getKey());
                        if (previous == null) continue;
                        shared++;
                        same_ &= previous.node() == e.getValue().node() && previous.open() == e.getValue().open();
                    }
                    long open = toggles.byTitle().values().stream().filter(Ux20Toggle::open).count();
                    String[] lost = {null};
                    String difference = againstNewHeld(bench, page, false,
                            () -> lost[0] = scrollLost(before, content, v, bench.shownScroller()));
                    return new Object[]{h, s, made, lost[0] == null, same_, open == (opened ? toggles.count() : 0), difference, lost[0], shared, unique};
                });
                had += (int) r[0];
                same += (int) r[1];
                @SuppressWarnings("unchecked") List<String> made = (List<String>) r[2];
                if (remade.size() < 6) remade.addAll(made);
                if ((boolean) r[3]) held++;
                else if (moves.size() < 3) moves.add("month " + g.getMonth() + ": " + r[7]);
                if ((boolean) r[4]) togglesSame++;
                toggleHad += (int) r[8];
                if ((boolean) r[9]) toggleKeys++;
                if ((boolean) r[5]) openKept++;
                if (r[6] != null) differ.add("month " + g.getMonth() + ": " + r[6]);
            }
            System.out.printf("  %s over %d months: %d of %d parts the same node, scroll held %d, toggles (%d) the same %d, folds as put %d%n",
                    label, UX20_MONTHS, same, had, held, toggles0, togglesSame, openKept);
            List<String> names = new ArrayList<>(first.keySet());
            check(label + ": the page has its parts (" + first.size() + ", the first " + names.subList(0, Math.min(5, names.size())) + ")", first.size() >= 2);
            check(label + ": ...each part on the page both months is the same node after every month (" + same + " of " + had + (remade.isEmpty() ? "" : "; made new " + remade) + ")",
                    had > 0 && same == had && had * 2 >= UX20_MONTHS * first.size());
            check(label + ": ...its scroller and content are the same and the visible words hold their place after every month (" + held + " of " + UX20_MONTHS
                    + (scrollable[0] ? ", scrolled to the middle" : ", the page fits the window") + (moves.isEmpty() ? "" : "; " + moves) + ")", held == UX20_MONTHS);
            if (scrollable[0] && held == UX20_MONTHS) scrolls[0]++;
            if (folds != null || toggles0 > 0) {
                check(label + ": ...fold titles uniquely identify the toggles in both months", toggleKeys == UX20_MONTHS);
                check(label + ": ...each fold toggle on the page both months is the same node with its prior open state (" + togglesSame + " of " + UX20_MONTHS
                        + ", " + toggleHad + " shared toggles), and all folds stay " + (opened ? "open" : "shut") + " (" + openKept + " of " + UX20_MONTHS + ")",
                        togglesSame == UX20_MONTHS && openKept == UX20_MONTHS
                                && (toggles0 == 0 || toggleHad > 0 && toggleHad * 2 >= UX20_MONTHS * toggles0));
            }
            check(label + ": ...and the page equals a page built new at each month (" + differ.size() + " differ" + (differ.isEmpty() ? "" : ": " + differ.get(0)) + ")", differ.isEmpty());
        }
    }

    /**
     * The Overview's month as a flow (GovernmentScreen.flowCard), in either form: its card and SankeyPane the same nodes after every month, the zoom and pan put by
     * hand held by a redraw and by every month, and the page equal to one built new.
     */
    static void ux20Flow(Game g, KeptBench bench, KeptBench.Page page, String name) throws Exception {
        Object[] flow = fx(() -> {
            bench.governmentFlowFit();
            bench.home(page);
            bench.drawKept(page);
            bench.passes();
            bench.settle();
            List<Pane> panes = bench.sankeyPanes();
            if (panes.isEmpty()) return new Object[]{false};
            ham.citybuildersim.ui.SankeyPane pane = (ham.citybuildersim.ui.SankeyPane) panes.get(0);
            pane.zoomAt(pane.viewWidth() * .3, pane.viewHeight() * .5, 2.5);
            pane.camera().set(pane.camera().zoom(), pane.camera().x() + 37, pane.camera().y() + 21);
            double zoomSet = pane.camera().zoom();
            bench.drawKept(page);
            bench.passes();
            // (a draw clamps the pan to the layout, so the camera is read as put after the first redraw; the zoom is held by that redraw as it is)
            boolean redrawHeld = pane.camera().zoom() == zoomSet && zoomSet > 1;
            String put = pane.camera().toString();
            int paneSame = 0, panesOne = 0, zoomStays = 0, cameraStays = 0;
            String d = null;
            for (int m = 1; m <= UX20_MONTHS; m++) {
                month(g);
                bench.drawKept(page);
                bench.passes();
                List<Pane> now = bench.sankeyPanes();
                if (now.size() == 1) panesOne++;
                if (!now.isEmpty() && now.get(0) == pane) paneSame++;
                if (pane.camera().zoom() == zoomSet) zoomStays++;
                if (pane.camera().toString().equals(put)) cameraStays++;
                String x = againstNewHeld(bench, page, false);
                if (x != null && d == null) d = "month " + g.getMonth() + ": " + x;
            }
            return new Object[]{true, redrawHeld, put, paneSame, panesOne, zoomStays, cameraStays, d, zoomSet};
        });
        fx(() -> {
            bench.governmentFlowFit();
            return null;
        });
        check(name + ": the month's flow is a SankeyPane on the page", (boolean) flow[0]);
        if (!(boolean) flow[0]) return;
        System.out.printf("  %s: camera put at %s (zoom %.2f)%n", name, flow[2], (double) flow[8]);
        check(name + ": ...the flow's SankeyPane is the same pane after every month, the only one on the page (" + flow[3] + " and " + flow[4] + " of " + UX20_MONTHS + ")",
                (int) flow[3] == UX20_MONTHS && (int) flow[4] == UX20_MONTHS);
        check(name + ": ...the zoom put by hand is held by a redraw and by every month, the camera not reset (" + flow[1] + "; zoom " + flow[5] + ", camera " + flow[6] + " of " + UX20_MONTHS + ")",
                (boolean) flow[1] && (int) flow[5] == UX20_MONTHS && (int) flow[6] == UX20_MONTHS);
        check(name + ": ...and the page with the flow zoomed equals a page built new at each month", flow[7] == null, String.valueOf(flow[7]));
    }

    /** The rolling year of The economy: wide, the one TimeChart the page holds is the same chart after every month; in the panel the page holds none (a line and a door in its place). */
    static void ux20Chart(Game g, KeptBench bench, KeptBench.Page page, String name, boolean panel) throws Exception {
        arrive(bench, page);
        List<javafx.scene.Node> first = fx(bench::shownCharts);
        if (panel) {
            check(name + ": the panel draws no chart, the rolling year is a line with its doors (" + first.size() + " charts)", first.isEmpty());
            return;
        }
        check(name + ": the page holds one chart, the rolling year (" + first.size() + ")", first.size() == 1);
        if (first.size() != 1) return;
        int same = 0, parentSame = 0, wide = 0;
        for (int m = 1; m <= UX20_MONTHS; m++) {
            boolean[] r = fx(() -> {
                javafx.scene.Parent parent = first.get(0).getParent();
                month(g);
                bench.drawKept(page);
                bench.passes();
                List<javafx.scene.Node> now = bench.shownCharts();
                return new boolean[]{now.size() == 1 && now.get(0) == first.get(0), first.get(0).getParent() == parent && parent != null,
                        first.get(0).getBoundsInLocal().getWidth() > 400};
            });
            if (r[0]) same++;
            if (r[1]) parentSame++;
            if (r[2]) wide++;
        }
        check(name + ": ...the chart is the same TimeChart after every month (" + same + " of " + UX20_MONTHS + "), in the same card (" + parentSame + "), as wide as it was drawn (" + wide + ")",
                same == UX20_MONTHS && parentSame == UX20_MONTHS && wide == UX20_MONTHS);
    }

    /**
     * UX20's guard for Services' four systems (H-K1, docs/queue/UX20.md "The guard"), in the panel and in Wide: the strip's four tabs, every page
     * of Health (five), Education (three), Utilities (three) and Safety (one) with its folds shut and then open, After school's switch of the
     * adult stage, and in Wide each system's books sheet ("The books, wide"), each held across a month: the same nodes, the figures the new month's,
     * the scroll where it was put, the folds as they were left, and the page equal to one built new.
     */
    static void ux20Services(Game g, KeptBench bench, String form, boolean panel) throws Exception {
        System.out.println("\n--- UX20: Services " + form + ": the system tabs, every page of the four systems and their books sheets across a month ---");
        KeptBench.Page services = fx(bench::services);
        try {
            ux20Tabs(g, bench, services, form);
            int[] scrolls = {0};
            List<String> areas = new ArrayList<>();
            for (String[] pageOf : KeptBench.servicesPages()) {
                ux20ServicesPage(g, bench, services, form, pageOf[0], pageOf[1], scrolls);
                if (!areas.contains(pageOf[0])) areas.add(pageOf[0]);
            }
            // A books sheet opens wide, by "The books, wide": the panel's door widens the frame, so the sheets are Wide's.
            if (!panel) for (String area : areas) ux20ServicesPage(g, bench, services, form, area, KeptBench.servicesBooks(), scrolls);
            ux20AfterSchool(g, bench, services, form);
            check("Services " + form + ": some page was long enough to scroll, and its scroll was held across the months (" + scrolls[0] + " pages)", scrolls[0] > 0);
        } finally {
            fx(() -> {
                bench.home(services);
                bench.afterSchoolStage(AdultStage.YOUNG);
                return null;
            });
        }
    }

    /** The four system tabs: each one's chip, name, worst figure and dot the same node after a month, the figure the new month's words and the dot its verdict. */
    static void ux20Tabs(Game g, KeptBench bench, KeptBench.Page services, String form) throws Exception {
        arrive(bench, services);
        List<KeptBench.Tab> first = fx(bench::servicesTabs);
        check("Services " + form + ": the tabs strip has its four systems, each with its name, its worst figure and its dot (" + first.stream().map(t -> t.area() + " \"" + t.figure().getText() + "\"").toList() + ")",
                first.size() == 4 && first.stream().allMatch(t -> !t.figure().getText().isBlank() && t.dotShowsLevel()));
        int had = 0, chips = 0, names = 0, figures = 0, dots = 0, words = 0, levels = 0, moved = 0;
        List<String> said = new ArrayList<>(), differ = new ArrayList<>();
        for (int m = 1; m <= UX20_MONTHS; m++) {
            Object[] r = fx(() -> {
                List<KeptBench.Tab> was = bench.servicesTabs();
                // A kept label is one object before and after, so what it said before the month is read now.
                Map<String, String> said_ = new java.util.HashMap<>();
                for (KeptBench.Tab t : was) said_.put(t.area(), t.figure().getText());
                month(g);
                bench.drawKept(services);
                bench.passes();
                int[] c = new int[8];
                List<String> wrong = new ArrayList<>();
                for (KeptBench.Tab t : bench.servicesTabs()) {
                    KeptBench.Tab w = was.stream().filter(x -> x.area().equals(t.area())).findFirst().orElse(null);
                    if (w == null) continue;
                    c[0]++;
                    if (w.chip() == t.chip()) c[1]++;
                    if (w.name() == t.name()) c[2]++;
                    if (w.figure() == t.figure()) c[3]++;
                    if (w.dot() == t.dot()) c[4]++;
                    if (t.figure().getText().equals(t.words())) c[5]++;
                    else wrong.add(t.area() + " \"" + t.figure().getText() + "\" for \"" + t.words() + "\"");
                    if (t.dotShowsLevel()) c[6]++;
                    if (!said_.get(t.area()).equals(t.figure().getText())) c[7]++;
                }
                return new Object[]{c, wrong, againstNewHeld(bench, services, false)};
            });
            int[] c = (int[]) r[0];
            had += c[0];
            chips += c[1];
            names += c[2];
            figures += c[3];
            dots += c[4];
            words += c[5];
            levels += c[6];
            moved += c[7];
            @SuppressWarnings("unchecked") List<String> wrong = (List<String>) r[1];
            said.addAll(wrong);
            if (r[2] != null) differ.add("month " + g.getMonth() + ": " + r[2]);
        }
        System.out.printf("  Services %s over %d months: %d of %d tab draws kept the chip, %d the name, %d the figure, %d the dot; %d figures the model's words, %d moved%n",
                form, UX20_MONTHS, chips, had, names, figures, dots, words, moved);
        check("Services " + form + ": each tab's chip, name, worst figure and dot are the same nodes after every month (chips " + chips + ", names " + names
                + ", figures " + figures + ", dots " + dots + " of " + had + ")", had == UX20_MONTHS * 4 && chips == had && names == had && figures == had && dots == had);
        check("Services " + form + ": ...each figure says the new month's worst (" + words + " of " + had + " the model's words" + (said.isEmpty() ? "" : "; " + said) + "), its dot that row's verdict ("
                + levels + " of " + had + "), and some figure moved over the months (" + moved + ")", words == had && levels == had && moved > 0);
        check("Services " + form + ": ...and the tabs' page equals a page built new at each month (" + differ.size() + " differ)", differ.isEmpty());
    }

    /**
     * One page of a system, held across a month with its folds shut and (where it has folds) open: its parts the same nodes, its scroller and place,
     * its fold toggles, and the page equal to one built new.
     */
    static void ux20ServicesPage(Game g, KeptBench bench, KeptBench.Page services, String form, String area, String page, int[] scrolls) throws Exception {
        List<String> folds = new ArrayList<>();
        for (String[] row : SERVICES_FOLDS) if (row[0].equals(area + "/" + page)) folds.addAll(List.of(row).subList(1, row.length));
        for (boolean opened : folds.isEmpty() ? new boolean[]{false} : new boolean[]{false, true}) {
            String label = "Services " + form + ", " + area + ", " + page + (opened ? ", its folds open" : "");
            boolean[] scrollable = fx(() -> {
                bench.home(services);
                bench.servicesOpen(area, page);
                for (String f : folds) bench.servicesFold(f, opened);
                bench.drawKept(services);
                bench.passes();
                javafx.scene.control.ScrollPane sc = bench.servicesScroller();
                boolean long_ = sc != null && sc.getContent() != null && sc.getContent().getBoundsInLocal().getHeight() > sc.getViewportBounds().getHeight() + 20;
                if (sc != null) {
                    sc.setVvalue(long_ ? .5 : 0);
                    bench.passes();
                }
                return new boolean[]{long_};
            });
            Map<String, javafx.scene.Node> first = fx(bench::servicesParts);
            int toggles0 = fx(() -> bench.foldToggles().size());
            int had = 0, same = 0, held = 0, togglesSame = 0, openKept = 0;
            List<String> remade = new ArrayList<>(), differ = new ArrayList<>(), moves = new ArrayList<>();
            for (int m = 1; m <= UX20_MONTHS; m++) {
                Object[] r = fx(() -> {
                    javafx.scene.control.ScrollPane before = bench.servicesScroller();
                    javafx.scene.Node content = before == null ? null : before.getContent();
                    KeptScrollReading v = KeptScrollReading.take(before);
                    Map<String, javafx.scene.Node> was = bench.servicesParts();
                    List<javafx.scene.control.Labeled> toggleWas = bench.foldToggles();
                    month(g);
                    realDraw(bench, bench::showServices);
                    bench.passes();
                    int h = 0, s = 0;
                    List<String> made = new ArrayList<>();
                    for (Map.Entry<String, javafx.scene.Node> e : bench.servicesParts().entrySet()) {
                        javafx.scene.Node w = was.get(e.getKey());
                        if (w == null) continue;
                        h++;
                        if (w == e.getValue()) s++;
                        else made.add(e.getKey());
                    }
                    List<javafx.scene.control.Labeled> toggles = bench.foldToggles();
                    boolean same_ = toggles.size() == toggleWas.size();
                    for (int i = 0; same_ && i < toggles.size(); i++) same_ = toggles.get(i) == toggleWas.get(i);
                    long open = toggles.stream().filter(KeptBench::foldOpen).count();
                    String[] lost = {null};
                    String difference = againstNewHeld(bench, services, false,
                            () -> lost[0] = scrollLost(before, content, v, bench.servicesScroller()));
                    return new Object[]{h, s, made, lost[0] == null, same_, open == (opened ? toggles.size() : 0), difference, lost[0]};
                });
                had += (int) r[0];
                same += (int) r[1];
                @SuppressWarnings("unchecked") List<String> made = (List<String>) r[2];
                if (remade.size() < 6) remade.addAll(made);
                if ((boolean) r[3]) held++;
                else if (moves.size() < 3) moves.add("month " + g.getMonth() + ": " + r[7]);
                if ((boolean) r[4]) togglesSame++;
                if ((boolean) r[5]) openKept++;
                if (r[6] != null) differ.add("month " + g.getMonth() + ": " + r[6]);
            }
            System.out.printf("  %s over %d months: %d of %d parts the same node, scroll held %d, toggles (%d) the same %d, folds as put %d%n",
                    label, UX20_MONTHS, same, had, held, toggles0, togglesSame, openKept);
            List<String> names = new ArrayList<>(first.keySet());
            check(label + ": the page has its parts (" + first.size() + ", the first " + names.subList(0, Math.min(5, names.size())) + ")", first.size() >= 2);
            check(label + ": ...each part on the page both months is the same node after every month (" + same + " of " + had + (remade.isEmpty() ? "" : "; made new " + remade) + ")",
                    had > 0 && same == had && had * 2 >= UX20_MONTHS * first.size());
            check(label + ": ...its scroller and content are the same and the visible words hold their place after every month (" + held + " of " + UX20_MONTHS
                    + (scrollable[0] ? ", scrolled to the middle" : ", the page fits the window") + (moves.isEmpty() ? "" : "; " + moves) + ")", held == UX20_MONTHS);
            if (scrollable[0] && held == UX20_MONTHS) scrolls[0]++;
            if (!folds.isEmpty() || toggles0 > 0) {
                check(label + ": ...its " + toggles0 + " fold toggles are the same nodes after every month (" + togglesSame + " of " + UX20_MONTHS + ") and stay "
                        + (opened ? "open" : "shut") + " (" + openKept + " of " + UX20_MONTHS + ")" + (folds.isEmpty() ? "" : "; Wide has them, the panel may draw a line for them"),
                        togglesSame == UX20_MONTHS && openKept == UX20_MONTHS && (folds.isEmpty() || toggles0 > 0 || form.contains("panel")));
            }
            check(label + ": ...and the page equals a page built new at each month (" + differ.size() + " differ" + (differ.isEmpty() ? "" : ": " + differ.get(0)) + ")", differ.isEmpty());
        }
    }

    /** How far a scroller is scrolled, in pixels: its place by the room it has to move in (a place kept when the page grows is the same pixels, not the same share). */
    static double offset(javafx.scene.control.ScrollPane sc) {
        return sc == null ? Double.NaN : sc.getVvalue() * farthest(sc);
    }

    /** The farthest a scroller can be scrolled, in pixels. */
    static double farthest(javafx.scene.control.ScrollPane sc) {
        return sc == null || sc.getContent() == null ? 0 : Math.max(0, sc.getContent().getBoundsInLocal().getHeight() - sc.getViewportBounds().getHeight());
    }

    /** After school's switch of the adult's working life: each stage put, lit, held across a month with its two chips the same buttons, the page equal to one built new. */
    static void ux20AfterSchool(Game g, KeptBench bench, KeptBench.Page services, String form) throws Exception {
        for (AdultStage stage : AdultStage.values()) {
            String label = "Services " + form + ", Education, After school on " + stage.getLabel();
            fx(() -> {
                bench.home(services);
                bench.servicesOpen("Education", "After school");
                bench.afterSchoolStage(stage);
                bench.drawKept(services);
                bench.passes();
                return null;
            });
            List<javafx.scene.control.Button> chips = fx(bench::afterSchoolSwitch);
            check(label + ": the switch has its two chips and lights " + stage.getLabel() + " (lit: " + KeptBench.lit(chips) + ")",
                    chips.size() == 2 && !chips.contains(null) && stage.getLabel().equals(KeptBench.lit(chips)));
            int lit = 0, buttons = 0, field = 0;
            List<String> differ = new ArrayList<>();
            for (int m = 1; m <= UX20_MONTHS; m++) {
                Object[] r = fx(() -> {
                    List<javafx.scene.control.Button> was = bench.afterSchoolSwitch();
                    month(g);
                    bench.drawKept(services);
                    bench.passes();
                    List<javafx.scene.control.Button> now = bench.afterSchoolSwitch();
                    return new Object[]{stage.getLabel().equals(KeptBench.lit(now)), was.size() == 2 && now.size() == 2 && was.get(0) == now.get(0) && was.get(1) == now.get(1),
                            bench.afterSchoolStage() == stage, againstNewHeld(bench, services, false)};
                });
                if ((boolean) r[0]) lit++;
                if ((boolean) r[1]) buttons++;
                if ((boolean) r[2]) field++;
                if (r[3] != null) differ.add("month " + g.getMonth() + ": " + r[3]);
            }
            check(label + ": ...it stays on " + stage.getLabel() + " across every month's redraw (lit " + lit + " of " + UX20_MONTHS + ", the screen's stage " + field + "), its two chips the same buttons ("
                    + buttons + " of " + UX20_MONTHS + ")", lit == UX20_MONTHS && field == UX20_MONTHS && buttons == UX20_MONTHS);
            check(label + ": ...and the page drawn on that stage equals a page built new at each month (" + differ.size() + " differ" + (differ.isEmpty() ? "" : ": " + differ.get(0)) + ")", differ.isEmpty());
        }
    }

    /** People: the head card, each alarm row and the six groups are the same nodes after a month's redraw. */
    static void ux20People(Game g, KeptBench bench, String form) throws Exception {
        System.out.println("\n--- UX20: People " + form + ": the head, the alarms and the six groups across a month ---");
        KeptBench.Page people = fx(() -> bench.people("People " + form));
        arrive(bench, people);
        Map<String, javafx.scene.Node> first = fx(bench::peopleParts);
        long groups = first.keySet().stream().filter(KeptBench.PEOPLE_GROUPS::contains).count();
        check("People " + form + ": the page has its head card, an alarm row (or the all-well line) and its six groups (" + first.keySet() + ")",
                first.containsKey("head") && first.keySet().stream().anyMatch(k -> k.startsWith("alarm:")) && groups == KeptBench.PEOPLE_GROUPS.size());
        int head = 0, groupsHad = 0, groupsSame = 0, alarmsHad = 0, alarmsSame = 0;
        for (int m = 1; m <= UX20_MONTHS; m++) {
            int[] r = fx(() -> {
                Map<String, javafx.scene.Node> before = bench.peopleParts();
                month(g);
                bench.drawKept(people);
                bench.passes();
                Map<String, javafx.scene.Node> after = bench.peopleParts();
                int[] out = new int[5];
                out[0] = before.get("head") != null && before.get("head") == after.get("head") ? 1 : 0;
                for (Map.Entry<String, javafx.scene.Node> e : after.entrySet()) {
                    javafx.scene.Node was = before.get(e.getKey());
                    if (was == null) continue;
                    boolean group = KeptBench.PEOPLE_GROUPS.contains(e.getKey());
                    if (group) out[1]++;
                    else if (e.getKey().startsWith("alarm:")) out[3]++;
                    else continue;
                    if (was == e.getValue()) {
                        if (group) out[2]++;
                        else out[4]++;
                    }
                }
                return out;
            });
            head += r[0];
            groupsHad += r[1];
            groupsSame += r[2];
            alarmsHad += r[3];
            alarmsSame += r[4];
        }
        System.out.printf("  People %s over %d months: the head %d times the same node; %d of %d group draws and %d of %d alarm-row draws the same node%n",
                form, UX20_MONTHS, head, groupsSame, groupsHad, alarmsSame, alarmsHad);
        check("People " + form + ": the head card is the same node after every month's redraw (" + head + " of " + UX20_MONTHS + ")", head == UX20_MONTHS);
        check("People " + form + ": ...each of the six groups is the same node after every month (" + groupsSame + " of " + groupsHad + ")",
                groupsHad == UX20_MONTHS * KeptBench.PEOPLE_GROUPS.size() && groupsSame == groupsHad);
        check("People " + form + ": ...each alarm row of a kind on the page both months is the same node (" + alarmsSame + " of " + alarmsHad
                + "; at least one such)", alarmsHad > 0 && alarmsSame == alarmsHad);
    }

    /** Household money's matrix: its cells the same nodes after a month with the new month's figures, and its switch where it was put. */
    static void ux20Matrix(Game g, KeptBench bench, String form) throws Exception {
        System.out.println("\n--- UX20: Household money " + form + ": the matrix and its switch across a month ---");
        KeptBench.Page money = fx(() -> bench.householdMoney("Household money " + form));
        arrive(bench, money);
        List<KeptBench.GridCell> grid = fx(bench::householdMatrix);
        long figures = grid.stream().filter(c -> c.row() > 0 && c.column() > 0 && !c.words().isEmpty()).count();
        check("Household money " + form + ": the matrix is on the page, with cells that say something (" + grid.size() + " children of its grid, "
                + figures + " figures)", grid.size() > 6 && figures > 0);
        int had = 0, same = 0, moved = 0;
        List<String> differ = new ArrayList<>(), remade = new ArrayList<>();
        for (int m = 1; m <= UX20_MONTHS; m++) {
            Object[] r = fx(() -> {
                List<String> made = new ArrayList<>();
                Map<String, KeptBench.GridCell> was = KeptBench.householdMatrixByName(bench.householdMatrix());
                month(g);
                bench.drawKept(money);
                bench.passes();
                int h = 0, s = 0, mv = 0;
                for (Map.Entry<String, KeptBench.GridCell> e : KeptBench.householdMatrixByName(bench.householdMatrix()).entrySet()) {
                    KeptBench.GridCell c = e.getValue(), w = was.get(e.getKey());
                    if (w == null) continue;
                    h++;
                    if (w.node() == c.node()) s++;
                    else if (made.size() < 6) made.add(e.getKey() + " \"" + w.words() + "\" -> \"" + c.words() + "\"");
                    if (!w.words().equals(c.words())) mv++;
                }
                return new Object[]{h, s, mv, againstNewHeld(bench, money, false), made};
            });
            had += (int) r[0];
            same += (int) r[1];
            moved += (int) r[2];
            if (r[3] != null) differ.add("month " + g.getMonth() + ": " + r[3]);
            @SuppressWarnings("unchecked") List<String> made = (List<String>) r[4];
            if (remade.size() < 6) remade.addAll(made);
        }
        System.out.printf("  Household money %s over %d months: %d of %d matrix children the same node, %d figures moved%n", form, UX20_MONTHS, same, had, moved);
        check("Household money " + form + ": every child of the matrix's grid (a row found by its name and its band, not its place) is the same node after each month (" + same + " of " + had + ")", had > 0 && same == had,
                String.join(" | ", remade));
        check("...and the figures are the new month's: some moved over the months (" + moved + "), and each month's page equals a page built new ("
                + differ.size() + " differ)", moved > 0 && differ.isEmpty(), String.join(" | ", differ));

        // The switch, put on Months of cover and put back: it stays where it was put across a month, its chips the same buttons.
        for (String view : new String[]{KeptBench.coverViewName(), KeptBench.leftViewName()}) {
            Object[] r = fx(() -> {
                bench.householdView(view);
                bench.drawKept(money);
                bench.passes();
                List<javafx.scene.control.Button> chips = bench.householdSwitch();
                boolean placed = view.equals(KeptBench.lit(chips)) && bench.householdCoverView() == view.equals(KeptBench.coverViewName());
                int stayed = 0, sameChips = 0;
                String d = null;
                for (int m = 1; m <= UX20_MONTHS; m++) {
                    month(g);
                    bench.drawKept(money);
                    bench.passes();
                    List<javafx.scene.control.Button> now = bench.householdSwitch();
                    if (view.equals(KeptBench.lit(now)) && bench.householdCoverView() == view.equals(KeptBench.coverViewName())) stayed++;
                    if (now.size() == chips.size() && now.get(0) == chips.get(0) && now.get(1) == chips.get(1)) sameChips++;
                    String x = againstNewHeld(bench, money, false);
                    if (x != null && d == null) d = "month " + g.getMonth() + ": " + x;
                }
                return new Object[]{placed, stayed, sameChips, d};
            });
            check("Household money " + form + ": the switch put on " + view + " lights it, and the screen holds it", (boolean) r[0]);
            check("...it stays on " + view + " across every month's redraw (" + r[1] + " of " + UX20_MONTHS + "), its two chips the same buttons (" + r[2] + " of "
                    + UX20_MONTHS + ")", (int) r[1] == UX20_MONTHS && (int) r[2] == UX20_MONTHS);
            check("...and the matrix drawn in that view equals a page built new at each month", r[3] == null, String.valueOf(r[3]));
        }
    }

    /** An open household's books and a tier's: the card, the flow's SankeyPane and its camera, the switch of the halves and the statement's lines, kept across a month. */
    static void ux20Books(Game g, KeptBench bench, String form) throws Exception {
        System.out.println("\n--- UX20: Household money " + form + ": an open household's books and a tier's across a month ---");
        KeptBench.Page money = fx(() -> bench.householdMoney("Household money " + form));
        arrive(bench, money);
        List<String> cells = fx(bench::householdCells);
        String cell = cells.stream().filter(c -> !c.startsWith("OUT:")).findFirst().orElse(null);
        String tier = fx(() -> bench.householdTiers().stream().filter(k -> {
            int row = Integer.parseInt(k.substring(k.indexOf(':') + 1));
            return !HouseholdFlow.ofTier(g.getHouseholds(), row).empty();
        }).findFirst().orElse(null));
        check("fixture: Household money " + form + " has a family cell and a tier with a month to open the books of (" + cell + ", " + tier + ")",
                cell != null && tier != null);
        if (cell == null || tier == null) return;
        ux20Book(g, bench, money, form, "the cell " + cell, cell);
        ux20Book(g, bench, money, form, "the tier " + tier, tier);
        fx(() -> {
            bench.home(money);
            return null;
        });
    }

    /** One open books (a cell's or a tier's, by its key) across months: its flow half, then its statement half, then back to the flow. */
    static void ux20Book(Game g, KeptBench bench, KeptBench.Page money, String form, String what, String key) throws Exception {
        String name = "Household money " + form + ", " + what + "'s books";
        // THE FLOW HALF: the card, the pane and the camera put by hand, held across months.
        Object[] flow = fx(() -> {
            bench.home(money);
            bench.householdCell(key);
            bench.drawKept(money);
            bench.passes();
            bench.settle();
            javafx.scene.layout.VBox card = bench.householdBooks();
            List<Pane> panes = bench.sankeyPanes();
            if (card == null || panes.isEmpty()) return new Object[]{card != null, !panes.isEmpty()};
            ham.citybuildersim.ui.SankeyPane pane = (ham.citybuildersim.ui.SankeyPane) panes.get(0);
            List<javafx.scene.control.Button> halves = bench.booksSwitch();
            boolean onFlow = KeptBench.flowHalf().equals(KeptBench.lit(halves)) && !bench.householdStatementHalf();
            pane.zoomAt(pane.viewWidth() * .3, pane.viewHeight() * .5, 2.5);
            pane.camera().set(pane.camera().zoom(), pane.camera().x() + 37, pane.camera().y() + 21);
            double zoomSet = pane.camera().zoom();
            bench.drawKept(money);
            bench.passes();
            // (a draw clamps the pan to the layout, so the camera is read as put after the first redraw; the zoom is held by that redraw as it is)
            boolean redrawHeld = pane.camera().zoom() == zoomSet && zoomSet > 1;
            String put = pane.camera().toString();
            int cardSame = 0, paneSame = 0, switchSame = 0, litStays = 0, cameraStays = 0;
            String d = null;
            for (int m = 1; m <= UX20_MONTHS; m++) {
                month(g);
                bench.drawKept(money);
                bench.passes();
                if (bench.householdBooks() == card) cardSame++;
                List<Pane> now = bench.sankeyPanes();
                if (!now.isEmpty() && now.get(0) == pane) paneSame++;
                List<javafx.scene.control.Button> hs = bench.booksSwitch();
                if (hs.size() == halves.size() && hs.get(0) == halves.get(0) && hs.get(1) == halves.get(1)) switchSame++;
                if (KeptBench.flowHalf().equals(KeptBench.lit(hs)) && !bench.householdStatementHalf()) litStays++;
                if (pane.camera().toString().equals(put)) cameraStays++;
                String x = againstNewHeld(bench, money, false);
                if (x != null && d == null) d = "month " + g.getMonth() + ": " + x;
            }
            return new Object[]{true, true, onFlow, put, cardSame, paneSame, switchSame, litStays, cameraStays, d, pane.camera().toString(), redrawHeld};
        });
        check(name + ": open on the flow half, the card and a SankeyPane are on the page (card " + flow[0] + ", pane " + flow[1] + ")",
                (boolean) flow[0] && (boolean) flow[1]);
        if (!(boolean) flow[0] || !(boolean) flow[1]) return;
        check(name + ": ...the switch lights The flow and the screen holds it", (boolean) flow[2]);
        System.out.printf("  %s: camera put at %s; after %d months %s%n", name, flow[3], UX20_MONTHS, flow[10]);
        check(name + ": the card is the same node after every month's redraw (" + flow[4] + " of " + UX20_MONTHS + ")", (int) flow[4] == UX20_MONTHS);
        check("...the flow's SankeyPane is the same pane (" + flow[5] + " of " + UX20_MONTHS + ")", (int) flow[5] == UX20_MONTHS);
        check("...the switch of the halves keeps its two buttons and The flow stays lit (" + flow[6] + " and " + flow[7] + " of " + UX20_MONTHS + ")",
                (int) flow[6] == UX20_MONTHS && (int) flow[7] == UX20_MONTHS);
        check("...the zoom put by hand is held by a redraw, and the camera is not reset by any month (" + flow[11] + "; " + flow[8] + " of " + UX20_MONTHS + ")",
                (boolean) flow[11] && (int) flow[8] == UX20_MONTHS);
        check("...and the page equals a page built new at each month", flow[9] == null, String.valueOf(flow[9]));

        // THE STATEMENT HALF: pressed, kept across months, the pane gone while it shows, the camera back as it was on the flow.
        Object[] statement = fx(() -> {
            bench.householdBooksHalf(KeptBench.statementHalf());
            bench.drawKept(money);
            bench.passes();
            bench.settle();
            javafx.scene.layout.VBox card = bench.householdBooks();
            boolean lit = KeptBench.statementHalf().equals(KeptBench.lit(bench.booksSwitch())) && bench.householdStatementHalf();
            boolean noFlow = bench.sankeyPanes().isEmpty();
            int lines = KeptBench.nodesUnder(card).size();
            int cardSame = 0, litStays = 0;
            long had = 0, kept = 0;
            String d = null;
            for (int m = 1; m <= UX20_MONTHS; m++) {
                java.util.Set<javafx.scene.Node> before = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                before.addAll(KeptBench.nodesUnder(card));
                month(g);
                bench.drawKept(money);
                bench.passes();
                if (bench.householdBooks() == card) cardSame++;
                if (KeptBench.statementHalf().equals(KeptBench.lit(bench.booksSwitch())) && bench.householdStatementHalf() && bench.sankeyPanes().isEmpty()) litStays++;
                for (javafx.scene.Node n : KeptBench.nodesUnder(bench.householdBooks())) if (before.contains(n)) kept++;
                had += before.size();
                String x = againstNewHeld(bench, money, false);
                if (x != null && d == null) d = "month " + g.getMonth() + ": " + x;
            }
            return new Object[]{card != null, lit, noFlow, lines, cardSame, litStays, kept, had, d};
        });
        check(name + ": pressing The statement lights it, draws the lines (" + statement[3] + " nodes) and takes the flow's pane off the page",
                (boolean) statement[0] && (boolean) statement[1] && (boolean) statement[2] && (int) statement[3] > 3);
        check("...the switch stays on The statement across every month, the card the same node (" + statement[5] + " and " + statement[4] + " of " + UX20_MONTHS + ")",
                (int) statement[5] == UX20_MONTHS && (int) statement[4] == UX20_MONTHS);
        check("...each month keeps nine in ten of the statement's nodes, or more (" + statement[6] + " of " + statement[7] + ")",
                (long) statement[6] * 10 >= (long) statement[7] * 9 && (long) statement[7] > 0);
        check("...and the statement equals a page built new at each month", statement[8] == null, String.valueOf(statement[8]));

        // BACK TO THE FLOW: the pane is drawn again, at the camera the screen held.
        Object[] back = fx(() -> {
            bench.householdBooksHalf(KeptBench.flowHalf());
            bench.drawKept(money);
            bench.passes();
            bench.settle();
            List<Pane> panes = bench.sankeyPanes();
            String at = panes.isEmpty() ? null : ((ham.citybuildersim.ui.SankeyPane) panes.get(0)).camera().toString();
            return new Object[]{KeptBench.flowHalf().equals(KeptBench.lit(bench.booksSwitch())), at};
        });
        check(name + ": back on The flow, the flow is drawn again and the camera is as it was put, not reset (" + back[1] + ")",
                (boolean) back[0] && flow[3].equals(back[1]));
    }

    /* ============ FB12: the landmass table reached and kept (KP2b-N) ============ */

    /** Labels under a node, in the order the table puts them in its cells. */
    static List<String> landmassWords(javafx.scene.Node node) {
        List<String> out = new ArrayList<>();
        if (node instanceof javafx.scene.control.Label label) out.add(label.getText());
        else if (node instanceof javafx.scene.Parent parent) for (javafx.scene.Node child : parent.getChildrenUnmodifiable()) out.addAll(landmassWords(child));
        return out;
    }

    /** Every authored node of the grid, omitting a control's toolkit-owned skin. */
    static List<javafx.scene.Node> landmassNodes(javafx.scene.Node node) {
        List<javafx.scene.Node> out = new ArrayList<>();
        if (node == null) return out;
        out.add(node);
        if (node instanceof javafx.scene.Parent parent && !(node instanceof javafx.scene.control.Control))
            for (javafx.scene.Node child : parent.getChildrenUnmodifiable()) out.addAll(landmassNodes(child));
        return out;
    }

    /**
     * The actual page's landmasses box (UX21 S7b: the table became a card a landmass, its heading over them), identified by the model's own title:
     * the column whose first node says LandmassView.TABLE_TITLE and whose next is a card, not the heading's note.
     */
    static javafx.scene.layout.VBox landmassGrid(KeptBench bench) {
        for (javafx.scene.Node node : bench.nodesOnPage()) if (node instanceof javafx.scene.layout.VBox box && box.getChildren().size() > 1
                && box.getChildren().get(1) instanceof javafx.scene.layout.VBox && landmassWords(box.getChildren().get(0)).contains(LandmassView.TABLE_TITLE)) return box;
        return null;
    }

    /** The box's actual cards against the model's rows (a card each, in the rows' order: name, "N dry", Free, Ports, Linked); an absent box cannot pass. */
    static boolean landmassCells(javafx.scene.layout.VBox box, Game game) {
        if (box == null) return false;
        List<LandmassView.Line> rows = LandmassView.rows(game.getLandManager(), id -> BuildAdvice.islandLink(game, id));
        if (box.getChildren().size() != rows.size() + 1) return false;
        for (int i = 0; i < rows.size(); i++) {
            LandmassView.Line line = rows.get(i);
            List<String> words = landmassWords(box.getChildren().get(i + 1));
            if (!words.equals(List.of(line.name(), line.dry() + " dry", "Free", line.free(), "Ports", line.ports(), "Linked", line.linked()))) return false;
        }
        return true;
    }

    /** An Earth scratch city causes the missing table: owning a second landmass, then more of that same island. */
    static void landmassTable() throws Exception {
        System.out.println("\n--- FB12: owned ground on two landmasses reaches the land office's kept table ---");
        byte[] fixture = EarthCheck.resource(EarthCheck.FIXTURE);
        check("fixture: the Earth landmass data is beside the classes", fixture != null);
        if (fixture == null) return;
        String id = EarthTerrain.use(EarthData.of(fixture));
        World.Key key = World.Key.earth(LandmassCheck.SEED, LandmassCheck.RLAT, LandmassCheck.RLON, id);
        World world = World.of(key);
        long[] tip = LandmassCheck.plotOf(world, 51.848, 3.998);
        LandmassCheck.Square square = LandmassCheck.squareWith(world, 648, tip[0], tip[1], 40, s -> s.pure() && s.onId() >= 2000 && s.shore() >= 20);
        check("fixture: a measured square owns dry plots on a second Earth landmass", square != null);
        if (square == null) return;
        LandmassCheck.City city = new LandmassCheck.City("fb12-landmass-table", key, 0);
        KeptBench bench = fx(() -> new KeptBench(city.g));
        try {
            fx(() -> {
                KeptBench.Page page = bench.land();
                bench.drawKept(page);
                bench.settle();
                check("before the island purchase the model has one row and the page has no landmasses box", city.books().single() && city.books().rows().size() == 1 && landmassGrid(bench) == null);
                city.buy(square);
                List<Landmasses.Row> rows = city.books().rows();
                check("the purchase causes two Landmasses.rows(), home first and the measured island second", !city.books().single() && rows.size() == 2 && rows.get(0).home()
                        && rows.get(1).id() == square.id() && rows.get(1).dryPlots() == square.onId() && !rows.get(1).linked());
                bench.drawKept(page);
                bench.settle();
                javafx.scene.layout.VBox table = landmassGrid(bench);
                check("the owned island causes the land office's landmasses box, a card a landmass with every word from LandmassView", landmassCells(table, city.g));
                List<javafx.scene.Node> cells = landmassNodes(table);
                bench.drawKept(page);
                bench.settle();
                check("an unchanged redraw keeps the same landmasses box and every card's nodes", table != null && landmassGrid(bench) == table && cells.equals(landmassNodes(table)));
                check("the unchanged kept box still shows all model values", landmassCells(landmassGrid(bench), city.g));
                // A second measured purchase changes this row's dry-owned figure without adding another row.
                LandmassCheck.Square more = LandmassCheck.squareWith(world, square.id(), tip[0], tip[1], 40,
                        s -> s.pure() && s.onId() >= 2000 && !city.lm.getCityLand().ownsPlot(s.x0(), s.y0()));
                check("fixture: another unowned square of the same island is available", more != null);
                List<String> oldWords = table == null ? List.of() : landmassWords(table);
                if (more != null) city.buy(more);
                month(city.g);
                bench.drawKept(page);
                bench.settle();
                javafx.scene.layout.VBox after = landmassGrid(bench);
                check("a month and more island ground keep the box and every existing card's nodes", table != null && after == table && cells.equals(landmassNodes(after)));
                check("the changed box updates its values from the model", landmassCells(after, city.g) && !oldWords.equals(after == null ? List.of() : landmassWords(after)));
                List<String> kept = after == null ? List.of() : landmassWords(after);
                bench.showFresh(page);
                check("the kept landmasses box says exactly what a freshly built one says", !kept.isEmpty() && kept.equals(landmassWords(landmassGrid(bench))));
                bench.restoreKeptPage();
                check("restoring the kept page restores that same box and its cards' nodes", table != null && landmassGrid(bench) == table && cells.equals(landmassNodes(table)));
                return null;
            });
        } finally {
            fx(() -> { bench.home(bench.land()); bench.release(); return null; });
        }
    }

    /** Sections 29 to 33: the land office kept - its sides, places, count, fold and way of paying, a plot bought, the funding page and the page for when the city fell short. */
    static void land(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== The land office (KP2) ===");
        KeptBench.Page page = fx(bench::land);
        Object[] has = fx(() -> new Object[]{bench.landListed(), bench.landLandmasses(), bench.landPaidFromVault(), bench.landWaiting()});
        System.out.printf("  %d offers listed; %d sectors waiting on ground; ground on a second landmass (the landmass table, kept since KP4 through SectorScreen.oilTable, as the oil industry's are): %s%n",
                has[0], has[3], has[1]);
        boolean vault = (boolean) has[2];
        pageKeptCaused(g, bench, page, 29);
        pageShows(g, bench, page, 30);
        List<Choice> choices = new ArrayList<>();
        for (int side = 0; side < 4; side++) {
            final int s = side;
            choices.add(choice("side " + side + " picked", b -> { b.landSide(s); return null; }));
        }
        for (int place = 0; place < 6; place++) {
            final int p = place;
            choices.add(choice("the offer at place " + place + " picked", b -> { b.landPlace(p); return null; }));
        }
        choices.add(choice("no offer picked", b -> { b.landPlace(-1); return null; }));
        choices.add(choice("the best 1 to buy", b -> { b.landCount(1); return null; }));
        choices.add(choice("the best 2 to buy", b -> { b.landCount(2); return null; }));
        choices.add(choice("the best 5 to buy", b -> { b.landCount(5); return null; }));
        choices.add(new Choice("the details fold opened", b -> { b.landDetails(true); return null; }, true));
        choices.add(new Choice("the details fold closed", b -> { b.landDetails(false); return null; }));
        choices.add(choice("paid from the vault", b -> { b.landPay(true); return null; }));
        choices.add(choice("paid by converting cash", b -> { b.landPay(false); return null; }));
        choices.add(choice("the way of paying put back", b -> { b.landPay(vault); return null; }));
        choices.add(choice("a plot bought (its receipt, the plots that came onto the shelf)", b -> buyTheBestOffer(g, b)));
        pageReshapedCaused(g, bench, page, 31, choices);

        // The two other pages of the office, each an arrival that forgets the pool: drawn, then a month later. The funding page
        // needs a city that cannot pay for the best offer: the city is brought there by buying through the model (the last
        // of these sections, since it leaves the city poorer).
        System.out.println("\n--- 33: the land office's other pages ---");
        int bought = fx(() -> quietly(() -> bench.landBuyUntilShort(80)));
        List<Integer> ids = fx(bench::landFundingIds);
        System.out.println(bought >= 0 ? "  " + bought + " offers bought through the model until the city fell short of the best one"
                : "  80 offers bought and the city still pays for the best one");
        List<KeptBench.Page> others = new ArrayList<>();
        if (ids != null) others.add(fx(() -> bench.landFunding(ids)));
        else System.out.println("  the city can pay for the whole shelf: there is no funding page to draw");
        others.add(fx(() -> bench.landFellShort("bond", 1, 3)));
        others.add(fx(() -> bench.landFellShort(null, 0, 2)));
        for (KeptBench.Page other : others) {
            // (In the game the fell-short page is never redrawn over itself: a month landing draws the office. It is drawn so here, as every page is.)
            pageReshapedCaused(g, bench, other, 33, List.of(choice(other.name() + " opened", b -> null)));
        }
    }

    /**
     * The best offer bought through the bench (KeptBench.landBuy(), a row's Buy), the city first given the least that pays for
     * it where it cannot (FC2): the played city reaches this section at month 1043 in a slump of its own since FC2
     * (LongPlaytest's m1052 checkpoint: cash $694k against main's $255.8M), so the receipt's page is caused, not found - by
     * cash, and through the cash, the vault's toggle set to converting it, where the vault is short too. Only the gap, so
     * section 33 still finds the city short of the next.
     */
    static String buyTheBestOffer(Game g, KeptBench b) throws Exception {
        List<Integer> ids = g.nextLandParcels(1);
        if (!ids.isEmpty() && g.landNeedsFunding(ids)) {
            if (g.isLandPaidFromVault()) b.landPay(false);
            double gap = g.landCashGap(ids);
            if (gap > 0) g.setCashForTest(g.getCash() + gap + Math.max(1, 1e-9 * gap));
        }
        return quietly(b::landBuy);
    }

    /** Section 34: Transit fare holds node/thumb/reading/ladder through a month, commits on release, follows external changes; History filter retains text/caret/focus. */
    static void controls(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 34: a control keeps the player's hand ---");
        KeptBench.Page page = fx(bench::infrastructure);
        Object[] fare = fx(() -> {
            bench.home(page);
            bench.infraOpen("Transit", "All");
            bench.showInfrastructure();
            bench.passes();
            javafx.scene.control.Slider bar = bench.slider();
            if (bar == null) return null;
            double step = bar.getBlockIncrement();
            double snapped = bar.getMin() + Math.round((bar.getValue() - bar.getMin()) / step) * step;
            double thumb = snapped + 2 * step <= bar.getMax() + 1e-9 ? snapped + 2 * step : snapped - 2 * step;
            String before = KeptBench.readingOf(bar).getText();
            // (a) pressed, dragged two steps, a month lands.
            KeptBench.press(bar);
            boolean heldPressed = KeptBench.held(bar);
            bar.setValueChanging(true);
            bar.setValue(thumb);
            String dragged = KeptBench.readingOf(bar).getText();
            month(g);
            bench.showInfrastructure();
            bench.passes();
            boolean sameBar = bench.slider() == bar;
            // The reading is in the month's money (the fare dial is a price at founding prices, shown at the level the
            // month expects): what a dial built at the thumb says this month is the reference, staged for the one build.
            double stagedBefore = bench.stagedFare();
            String kept = KeptBench.readingOf(bar).getText();
            double shown = KeptBench.shownBy(bar);
            boolean heldStill = KeptBench.held(bar);
            double valueNow = bar.getValue();
            bench.stageFare(thumb);
            bench.showFresh(page);
            String atThumb = KeptBench.readingOf(bench.slider()).getText();
            bench.restoreKeptPage();
            bench.unstageFare();
            Object[] a = {heldPressed, sameBar, valueNow, thumb, kept, dragged, before, shown, heldStill, stagedBefore, atThumb};
            // (b) released: the thumb is staged, the screen redrawn, the page the page built new.
            bar.setValueChanging(false);
            KeptBench.release(bar);
            bench.passes();
            String differs = againstNew(bench, page);
            Object[] b = {KeptBench.held(bar), bench.stagedFare(), bench.slider() == bar, differs};
            // (c) several kept months, then a value set outside any draw: the reading of the latest draw follows.
            for (int i = 0; i < 4; i++) {
                month(g);
                bench.showInfrastructure();
                bench.passes();
            }
            javafx.scene.control.Slider later = bench.slider();
            double other = thumb - 2 * step >= bar.getMin() - 1e-9 ? thumb - 2 * step : thumb + 2 * step;
            later.setValue(other);
            String set = KeptBench.readingOf(later).getText();
            bench.stageFare(other);
            bench.showFresh(page);
            String built = KeptBench.readingOf(bench.slider()).getText();
            bench.restoreKeptPage();
            Object[] c = {later == bar, set, built, KeptBench.readingOf(later).getText()};
            bench.unstageFare();
            bench.showInfrastructure();
            bench.passes();
            return new Object[]{a, b, c, bench.stagedFare()};
        });
        if (fare == null) {
            check("the Transit page has a fare dial (a slider) to hold", false);
        } else {
            Object[] a = (Object[]) fare[0], b = (Object[]) fare[1], c = (Object[]) fare[2];
            System.out.printf("  dragged two steps: reading \"%s\" -> \"%s\"; a month later \"%s\" (a dial built at the thumb: \"%s\"), the ladder shows %.4f for a thumb at %.4f%n",
                    a[6], a[5], a[4], a[10], (double) a[7], (double) a[3]);
            check("a slider pressed is held", (boolean) a[0]);
            check("a month landing on a held slider leaves the same slider node, still held", (boolean) a[1] && (boolean) a[8]);
            check("...its value still the thumb's (" + a[2] + ")", Math.abs((double) a[2] - (double) a[3]) < 1e-9);
            check("...the reading the thumb's words in the month's money (\"" + a[4] + "\", not the staged \"" + a[6] + "\")",
                    a[4].equals(a[10]) && !a[4].equals(a[6]));
            check("...Ladder.shown() the thumb's value, not the staged one", Math.abs((double) a[7] - (double) a[3]) < 1e-9);
            check("...and nothing is staged before the release", Double.isNaN((double) a[9]));
            check("a slider released is not held", !(boolean) b[0]);
            check("...the fare is staged at the thumb (" + b[1] + ")", Math.abs((double) b[1] - (double) a[3]) < 1e-9);
            check("...and the page is the same slider, kept, equal to a page built new", (boolean) b[2] && b[3] == null);
            if (b[3] != null) System.out.println("  " + b[3]);
            check("after several kept months the one slider node still carries the dial", (boolean) c[0]);
            check("a value set outside any draw updates the reading of the latest draw (\"" + c[1] + "\", a dial built at it says \""
                    + c[2] + "\")", c[1].equals(c[2]));
            check("...and it is the reading on the page", c[3].equals(c[1]));
            check("the fare is unstaged at the end of the section", Double.isNaN((double) fare[3]));
        }

        // The box the player types in on City History: the big chart's picker's search (UX23-C; the page's own filter box went), through the
        // real show method and the focus it takes back. The picker is opened first, as "+ a series" opens it.
        String how = fx(() -> {
            bench.historyPreset(0);
            bench.historyPicker(true, null);
            bench.showHistory();
            bench.passes();
            return bench.historyFilterFocus("rate");
        });
        System.out.println("  the picker's search took the focus by: " + how);
        check("City History's picker search takes the focus (" + how + ")", how.equals("requestFocus") || how.equals("setFocused by reflection"));
        Object[] box = fx(() -> {
            Object[] was = bench.historyFilterState();
            month(g);
            bench.showHistory();
            bench.passes();
            Object[] now = bench.historyFilterState();
            return new Object[]{was, now};
        });
        Object[] was = (Object[]) box[0], now = (Object[]) box[1];
        check("a month landing keeps the picker's search (the same node)", was != null && now != null && was[0] == now[0]);
        check("...its text (\"" + (now == null ? null : now[1]) + "\")", now != null && "rate".equals(now[1]));
        check("...its caret (" + (was == null ? null : was[2]) + " before, " + (now == null ? null : now[2]) + " after)",
                now != null && was != null && was[2].equals(now[2]));
        check("...and its focus", now != null && (boolean) now[3]);
        Object[] set = fx(() -> {
            // Kept.text on a field that has the focus leaves it alone, and sets one that has none.
            String focused = bench.historyFilterSet("zzz");
            bench.historyFilterBlur();
            String blurred = bench.historyFilterSet("zzz");
            bench.historyFilterSet("");
            bench.showHistory();
            bench.passes();
            return new Object[]{focused, blurred};
        });
        check("Kept.text leaves a field with the focus as the player typed it (\"" + set[0] + "\")", "rate".equals(set[0]));
        check("...and sets a field that has none (\"" + set[1] + "\")", "zzz".equals(set[1]));
        // Put the page back as it was: the picker closed, nothing searched.
        fx(() -> {
            bench.historyPicker(false, "");
            bench.showHistory();
            bench.passes();
            return null;
        });
    }

    /** Section 35: the hover kept. A node under a still pointer stays the same node in the look its own mouse-entered gives it, and in the rest look once the pointer is off. */
    static void hover(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 35: the hover is kept ---");
        java.util.Map<String, Boolean> found = new java.util.LinkedHashMap<>();
        // The premise caused: a decision recorded and its month played, so the hard times' right column has a row that moves the chart.
        g.getDecisions().record(DecisionLog.TAX, "Kept check: a decision in view, to put the pointer on");
        month(g);
        // City History: a row that moves the chart (the hard times open). The chart card's head went with the pin (UX23: no page draws one).
        fx(() -> {
            bench.historyPreset(0);
            bench.historyFold("hard times", true);
            bench.drawHistoryKept();
            bench.passes();
            return null;
        });
        for (String kind : List.of("rowGoes", "door")) {
            String d = fx(() -> bench.hoverKept(kind, bench::drawHistoryKept));
            hoverLine(found, "City History", kind, d);
        }
        fx(() -> {
            bench.historyFold("hard times", false);
            return null;
        });
        // UX21 S3 took Infrastructure's vitals strip and UX23 History's: the vitals cell that is a door is Policy's, on Money > The currency (the old door's page).
        KeptBench.Page currency = fx(() -> bench.policy("Policy, Money's currency page", "Money", "The currency"));
        fx(() -> {
            bench.home(currency);
            bench.drawKept(currency);
            bench.passes();
            return null;
        });
        for (String kind : List.of("limitCell")) {
            String d = fx(() -> bench.hoverKept(kind, () -> bench.drawKept(currency)));
            hoverLine(found, "Policy, Money > The currency", kind, d);
        }
        // The three pages' own.
        KeptBench.Page infra = fx(bench::infrastructure);
        fx(() -> {
            bench.home(infra);
            bench.drawKept(infra);
            bench.passes();
            return null;
        });
        for (String kind : List.of("door")) {
            String d = fx(() -> bench.hoverKept(kind, () -> bench.drawKept(infra)));
            hoverLine(found, "Infrastructure", kind, d);
        }
        KeptBench.Page services = fx(bench::services);
        String doorCard = null;
        for (String[] sub : KeptBench.servicesPages()) {
            String d = fx(() -> {
                bench.home(services);
                bench.servicesOpen(sub[0], sub[1]);
                bench.drawKept(services);
                bench.passes();
                return bench.hoverKept("doorCard", () -> bench.drawKept(services));
            });
            if (!KeptBench.ABSENT.equals(d)) {
                hoverLine(found, "Services, " + sub[0] + ", " + sub[1], "doorCard", d);
                doorCard = d == null ? "ok" : d;
                break;
            }
        }
        if (doorCard == null) hoverLine(found, "Services", "doorCard", KeptBench.ABSENT);
        KeptBench.Page land = fx(bench::land);
        fx(() -> {
            bench.home(land);
            bench.drawKept(land);
            bench.passes();
            return null;
        });
        // UX21 S7b: the Ore card is drawn where ore or oil is owned (else one line), and an offer's row is a card of its own ("landOffer"). The premise caused:
        // a city owning no ore is given iron sites for the pointer's two draws, and put back as it was.
        LandManager lm = g.getLandManager();
        int ironSites = lm.getSites(Resource.IRON);
        double ironLeft = lm.getRemaining(Resource.IRON);
        boolean noOre = fx(bench::landOreEmpty);
        if (noOre) {
            fx(() -> {
                lm.restoreIron(ironSites + 3, ironLeft + 45e6);
                bench.drawKept(land);
                bench.passes();
                return null;
            });
            System.out.println("  the city owned no ore: three iron sites given it for the land office's hover (put back after)");
        }
        for (String kind : List.of("landOffer", "oreCard")) {
            String d = fx(() -> bench.hoverKept(kind, () -> bench.drawKept(land)));
            hoverLine(found, "the land office", kind, d);
        }
        if (noOre) {
            fx(() -> {
                lm.restoreIron(ironSites, ironLeft);
                bench.drawKept(land);
                bench.passes();
                return null;
            });
            check("the iron sites the hover was given are put back (" + ironSites + " owned again)", lm.getSites(Resource.IRON) == ironSites && bench.landOreEmpty() == noOre);
        }
        for (String kind : List.of("rowGoes", "door", "limitCell", "landOffer", "oreCard", "doorCard")) {
            check("a " + kind + " was found on a page of this city, to put the pointer on", found.getOrDefault(kind, false));
        }
    }

    /** One hover result: printed, counted as found when the page had the node, and a check that it held. */
    private static void hoverLine(java.util.Map<String, Boolean> found, String where, String kind, String result) {
        if (KeptBench.ABSENT.equals(result)) {
            System.out.println("  " + where + " has no " + kind + " this month: not checked there");
            return;
        }
        found.put(kind, true);
        if (result != null) System.out.println("  " + where + ", " + kind + ": " + result);
        check(where + ": the " + kind + " under the pointer keeps its look across a kept redraw, and loses it when the pointer goes", result == null);
    }

    /* =====================================================================
       BUILD AND THE CONSTRUCTION PAGE (KP3), sections 36 to 46: each page kept, shown as a page built new shows it,
       kept right through what reshapes it (its cost KeptTimingCheck's); then the stopped pages, the controls and the hover.
       ===================================================================== */

    /** The rows the Sites tab and the timeline are kept at while Build and the construction page are watched: a site each. */
    static final int SITE_ROWS = 6;

    /** What is ordered, in turn, to put a site on: the cheap, quick works first. */
    static final String[] SITE_ORDER = {"Gravel Road", "Walk-in Clinic", "Paved Road", "Bus Network", "Elementary School",
            "Police Station", "Small Childcare Centre", "Water Treatment Plant", "General Hospital", "Crematorium"};

    private static int siteTurn;

    /** Ground bought through the model for an order that found none: the cheapest offer that covers the shortfall, the cash it lacks borrowed on Build's bond; whether it was bought. */
    static boolean buyGround(Game g, BuildingsTemplate t, int n) throws Exception {
        double lacking = Math.max(1, g.landNeededFor(t, n) - g.getLandManager().getAvailableSqFt());
        LandParcel p = g.bestOffer(Game.LandNeed.shortfall(lacking));
        if (p == null) return false;
        List<Integer> ids = List.of(p.getId());
        if (g.landNeedsFunding(ids)) {
            final double gap = g.landCashGap(ids);
            quietly(() -> g.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE));
            if (g.landNeedsFunding(ids)) return false;
        }
        return quietly(() -> g.buyLandParcels(ids)) == 1;
    }

    /** Orders through the model until the city has `rows` sites on (a row each on the Sites tab, a bar each on the timeline): what it did, in a line. */
    static String ensureSites(Game g, int rows) throws Exception {
        BuildingManager bm = g.getBuildingManager();
        StringBuilder said = new StringBuilder();
        double borrowed = 0;
        for (int tries = 0; tries < SITE_ORDER.length * 2 && bm.siteKeysOnSite().size() < rows; tries++) {
            String name = SITE_ORDER[siteTurn++ % SITE_ORDER.length];
            BuildingsTemplate t = bm.getTemplateByName(name);
            if (t == null) continue;
            for (int q = 24; q >= 1; q /= 2) {
                final int n = q;
                Game.BuildResult r = quietly(() -> g.buildStack(t, n, false));
                // Short of cash, the city borrows the gap on Build's 20-year bond, as the funding page's offer does.
                if (r == Game.BuildResult.NEEDS_FUNDING) {
                    final double gap = g.buildFundingGap(t, n);
                    quietly(() -> g.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE));
                    borrowed += gap;
                    r = quietly(() -> g.buildStack(t, n, false));
                }
                // ...and with no ground for even one, buys the cheapest parcel that covers the shortfall, as the refusal page's Buy does.
                if (r == Game.BuildResult.NO_LAND && n == 1 && buyGround(g, t, 1)) {
                    r = quietly(() -> g.buildStack(t, n, false));
                }
                if (r == Game.BuildResult.SUCCESS) {
                    said.append(said.length() > 0 ? ", " : "").append(n).append(" x ").append(name);
                    break;
                }
            }
        }
        return bm.siteKeysOnSite().size() + " sites on" + (said.length() > 0 ? " (ordered through the model: " + said + (borrowed > 0 ? "; the city borrowed " + String.format("%,.0f", borrowed) + " on Build's bond for them" : "") + ")" : "");
    }

    /** From now every month played tops the sites up to SITE_ROWS (the fixture holds while the pages are watched), until stopSites(). */
    static void keepSites(Game g) {
        afterMonth = () -> {
            try {
                ensureSites(g, SITE_ROWS);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
    }

    static void stopSites() {
        afterMonth = null;
    }

    /** A building's tile picked on a Build page and a count typed on its card, the page drawn between them as the click draws it: what went wrong, or null. */
    private static String pickAndType(KeptBench b, KeptBench.Page page, String at, int tile, String count) throws Exception {
        b.buildOpen(at);
        b.drawKept(page);
        b.passes();
        if (!b.buildPick(tile)) return "the page has no tile " + tile;
        b.drawKept(page);
        b.passes();
        return b.buildType(count) ? null : "the card at the foot has no count";
    }

    /**
     * Build's pages, in the panel they stand in (UX7) and opened wide: the Overview, a city category and a market one with two orders
     * dialled up (so that the order bar shows) and one's card at the foot, kept, as built new, reshaped and costed. Sections 36 to 39.
     */
    static void build(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== Build (KP3) ===");
        fx(() -> { bench.narrow(true); return null; });
        try {
            buildPages(g, bench);
        } finally {
            fx(() -> { bench.narrow(false); return null; });
        }
    }

    private static void buildPages(Game g, KeptBench bench) throws Exception {
        System.out.println("  " + fx(() -> ensureSites(g, SITE_ROWS)) + "; cash " + String.format("%,.0f", g.getCash()));
        int onSite = fx(bench::sitesOn);
        check("the city has " + SITE_ROWS + " sites on to draw (" + onSite + ")", onSite >= SITE_ROWS);
        keepSites(g);
        final String cat = BuildAdvice.HEALTHCARE;
        KeptBench.Page probe = fx(() -> bench.build("probe", cat, java.util.Map.of()));
        List<String> names = fx(() -> {
            bench.home(probe);
            bench.drawKept(probe);
            bench.passes();
            return bench.buildCardNames();
        });
        System.out.println("  " + cat + " lays out " + names.size() + " tiles, the first two " + names.subList(0, Math.min(2, names.size())));
        check("a city category has tiles to order from (" + names.size() + ")", names.size() >= 2);
        check("...the page's tiles are the keyboard's list, in its order", names.equals(fx(bench::buildTileNames)));
        if (names.size() < 2) return;
        final String first = names.get(0), second = names.get(1);
        KeptBench.Page overview = fx(() -> bench.build("the Build Overview", BuildAdvice.OVERVIEW, java.util.Map.of()));
        KeptBench.Page ordered = fx(() -> bench.build("Build, " + cat + ", orders dialled up, a card and its details open", cat, java.util.Map.of(first, 3L, second, 2L), java.util.Set.of(first)));
        String words = "3 × " + first + " + 2 × " + second;
        boolean bar = fx(() -> {
            bench.home(ordered);
            bench.drawKept(ordered);
            bench.passes();
            return bench.buildBarShows(words);
        });
        check("the order bar shows the order dialled up (\"" + words + "\")", bar);
        int fills = fx(() -> {
            bench.drawKept(ordered);
            int before = bench.buildBarFills();
            bench.drawKept(ordered);
            return bench.buildBarFills() - before;
        });
        check("a kept draw fills the order bar once, after the last tile (" + fills + " fills)", fills == 1);

        pageKeptCaused(g, bench, overview, 36);
        pageKeptCaused(g, bench, ordered, 36);
        pageShows(g, bench, overview, 37);
        pageShows(g, bench, ordered, 37);
        // ...and a market category in its families, two orders dialled up, the first one's card and details open.
        String market = null;
        for (String name : KeptBench.buildPages()) if (!name.equals(BuildAdvice.OVERVIEW) && !KeptBench.buildIsCity(name)) { market = name; break; }
        final String marketCat = market;
        KeptBench.Page marketProbe = fx(() -> bench.build("probe", marketCat, java.util.Map.of()));
        List<String> marketNames = fx(() -> {
            bench.home(marketProbe);
            bench.drawKept(marketProbe);
            bench.passes();
            return bench.buildCardNames();
        });
        check("a market category has tiles to order from (" + marketCat + ": " + marketNames.size() + ")", marketNames.size() >= 2);
        if (marketNames.size() >= 2) {
            KeptBench.Page marketPage = fx(() -> bench.build("Build, " + marketCat + ", orders dialled up, a card and its details open", marketCat,
                    java.util.Map.of(marketNames.get(0), 4L, marketNames.get(1), 1L), java.util.Set.of(marketNames.get(0))));
            fx(() -> {
                bench.home(marketPage);
                bench.drawKept(marketPage);
                bench.passes();
                return null;
            });
            pageShows(g, bench, marketPage, 37);
        }

        // The Build screen, wherever it is: every choice that reshapes it.
        KeptBench.Page page = fx(() -> bench.build("the Build screen", BuildAdvice.OVERVIEW, java.util.Map.of()));
        List<Choice> choices = new ArrayList<>();
        for (String name : KeptBench.buildPages()) {
            choices.add(choice("the page " + name + " opened", b -> { b.buildOpen(name); return null; }));
        }
        // ...every ring of the two city categories with the most of them.
        List<String> cities = new ArrayList<>();
        for (String name : KeptBench.buildPages()) if (KeptBench.buildIsCity(name)) cities.add(name);
        cities.sort((a, b) -> Integer.compare(KeptBench.buildRings(b).size(), KeptBench.buildRings(a).size()));
        for (String city : cities.subList(0, 2)) {
            List<String> rings = KeptBench.buildRings(city);
            for (int i = 0; i < rings.size(); i++) {
                final int ring = i;
                choices.add(choice("the ring " + rings.get(i) + " picked on " + city, b -> {
                    b.buildOpen(city);
                    b.buildRing(city, ring);
                    return null;
                }));
            }
        }
        // ...a tile picked and a count typed on its card, then another's, and both cleared, on a city category and on a market one; the
        // card's details opened and put away. The rest of the page's choices are section 107's, at the end: a choice is a month of this city.
        for (String at : market == null ? List.of(cat) : List.of(cat, market)) {
            choices.add(choice("two tiles picked and counts typed on their cards, on " + at, b -> {
                String wrong = pickAndType(b, page, at, 0, "20");
                return wrong != null ? wrong : pickAndType(b, page, at, 1, "2k");
            }));
            choices.add(choice("...a tile's count cleared on its card", b -> pickAndType(b, page, at, 0, "")));
            choices.add(choice("...and the other's", b -> pickAndType(b, page, at, 1, "")));
            choices.add(choice("the card's details opened on " + at, b -> {
                b.buildDetails(b.buildPicked(), true);
                return null;
            }));
            choices.add(choice("...and put away", b -> {
                b.buildDetails(b.buildPicked(), false);
                return null;
            }));
        }
        // ...automatic building on and off, on the Overview (its cards) and on a category (the head's chip to it).
        boolean autoWas = fx(() -> bench.buildAuto());
        choices.add(acting("automatic building turned on (the Overview)", b -> { b.buildOpen(BuildAdvice.OVERVIEW); b.buildAuto(true); return null; }));
        choices.add(choice("...and off", b -> { b.buildOpen(BuildAdvice.OVERVIEW); b.buildAuto(false); return null; }));
        choices.add(acting("automatic building turned on (" + cat + ": the head's chip)", b -> { b.buildOpen(cat); b.buildAuto(true); return null; }));
        choices.add(choice("...and off again", b -> { b.buildOpen(cat); b.buildAuto(false); return null; }));
        pageReshapedCaused(g, bench, page, 38, choices);
        fx(() -> {
            bench.buildAuto(autoWas);
            bench.home(page);
            return null;
        });

        int heldBuild = fx(bench::sitesOn);
        check("the sites were held through the months: " + heldBuild + " on at the end (SITE_ROWS " + SITE_ROWS + ")", heldBuild >= SITE_ROWS);
    }

    /** KCP1: a gauge drawn with both marks, then stalled or without foreign crews, is a fresh gauge's whole layout. */
    static void constructionGaugeProof() throws Exception {
        System.out.println("\n--- 41b. the construction gauge lays out its hidden marks afresh ---\n");
        fx(() -> {
            Pane kept = constructionGaugeNode();
            List<javafx.scene.Node> nodes = List.copyOf(kept.getChildren());
            double[][] states = {{9, 8}, {Double.NaN, 8}, {9, Double.NaN},
                    {Double.NaN, Double.NaN}, {9, 8}};
            String[] names = {"both marks shown", "the queue stalled", "no foreign crews",
                    "stalled with no foreign crews", "both marks shown again"};
            for (int i = 0; i < states.length; i++) {
                Pane fresh = constructionGaugeNode();
                setConstructionGauge(kept, states[i][0], states[i][1]);
                setConstructionGauge(fresh, states[i][0], states[i][1]);
                List<String> was = KeptBench.signatureOf(kept), now = KeptBench.signatureOf(fresh);
                check(names[i] + ": the kept gauge's whole signature is the fresh gauge's",
                        was.equals(now), firstDifference(was, now));
                check(names[i] + ": its picture is the fresh gauge's, to SHADE_LEVELS (" + SHADE_LEVELS + ")",
                        alike(constructionGaugePixels(kept), constructionGaugePixels(fresh)));
                check(names[i] + ": every part is the same node", nodes.equals(kept.getChildren()));
                for (String field : List.of("now", "nowSays", "foreign", "foreignSays")) {
                    boolean hidden = field.startsWith("now") ? Double.isNaN(states[i][0]) : Double.isNaN(states[i][1]);
                    var member = kept.getClass().getDeclaredField(field);
                    member.setAccessible(true);
                    var part = (javafx.scene.layout.Region) member.get(kept);
                    check(names[i] + ": " + field + " is " + (hidden ? "hidden at 0 x 0, at (0, 0)" : "shown and laid out"),
                            hidden ? !part.isVisible() && part.getWidth() == 0 && part.getHeight() == 0
                                    && part.getLayoutX() == 0 && part.getLayoutY() == 0
                                    : part.isVisible() && part.getWidth() > 0 && part.getHeight() > 0);
                }
            }
            return null;
        });
    }

    /** The actual private gauge, reached by reflection so this fixture adds no production test API. */
    static Pane constructionGaugeNode() throws Exception {
        var type = Class.forName("ham.citybuildersim.ui.ConstructionScreen$Gauge");
        var constructor = type.getDeclaredConstructor();
        constructor.setAccessible(true);
        Pane gauge = (Pane) constructor.newInstance();
        var root = new javafx.scene.layout.StackPane(gauge);
        new javafx.scene.Scene(root, 480, 100);
        return gauge;
    }

    /** Primitive drawer inputs deliberately cross both hidden branches; the model's calculation is not copied. */
    static void setConstructionGauge(Pane gauge, double queue, double foreign) throws Exception {
        var set = gauge.getClass().getDeclaredMethod("set", double.class, double.class, double.class, double.class,
                String.class, String.class, String.class, String.class, String.class);
        set.setAccessible(true);
        double knee = 4, end = ConstructionBench.gaugeEnd(queue, knee, foreign);
        set.invoke(gauge, queue, end, knee, foreign, ConstructionBench.toneHead(), "queue", "knee", "foreign", "end");
        gauge.getScene().getRoot().applyCss();
        gauge.getScene().getRoot().layout();
    }

    static int[] constructionGaugePixels(Pane gauge) {
        var image = gauge.snapshot(null, null);
        int width = (int) image.getWidth(), height = (int) image.getHeight();
        int[] pixels = new int[2 + width * height];
        pixels[0] = width;
        pixels[1] = height;
        image.getPixelReader().getPixels(0, 0, width, height, javafx.scene.image.PixelFormat.getIntArgbInstance(), pixels, 2, width);
        return pixels;
    }

    /** The construction page, with the city's sites on: the Sites tab kept, shown, reshaped by its tabs, a pick and the find box, and costed. Sections 40 to 43. */
    static void construction(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== The construction page (KP3) ===");
        System.out.println("  " + fx(() -> ensureSites(g, SITE_ROWS)));
        int rows = fx(bench::sitesOn);
        check("the city has " + SITE_ROWS + " sites on to draw (" + rows + ")", rows >= SITE_ROWS);
        keepSites(g);
        KeptBench.Page page = fx(bench::construction);
        pageKeptCaused(g, bench, page, 40);
        pageShows(g, bench, page, 41);
        String city = fx(() -> bench.constructionPickable(false));
        String theirs = fx(() -> bench.constructionPickable(true));
        System.out.println("  to pick on Demolish: " + city + " (the city's), " + theirs + " (a buy-out)");
        // The other two tabs as pictures too: the Timeline (its bars) and Demolish with two of a building picked (its staging card).
        KeptBench.Page timeline = fx(() -> bench.construction("Timeline"));
        fx(() -> {
            bench.home(timeline);
            bench.drawKept(timeline);
            bench.passes();
            return null;
        });
        pageShows(g, bench, timeline, 41);
        KeptBench.Page demolish = fx(() -> bench.construction("Demolish"));
        fx(() -> {
            bench.home(demolish);
            if (city != null) bench.constructionPick(city, false, 2);
            bench.drawKept(demolish);
            bench.passes();
            return null;
        });
        pageShows(g, bench, demolish, 41);
        fx(() -> {
            bench.home(page);
            return null;
        });
        List<Choice> choices = new ArrayList<>();
        choices.add(choice("the Timeline tab", b -> { b.constructionTab("Timeline"); return null; }));
        choices.add(choice("the Demolish tab", b -> { b.constructionTab("Demolish"); return null; }));
        if (city != null) {
            choices.add(choice("a building of the city's picked to demolish (" + city + ")", b -> { b.constructionPick(city, false, 1); return null; }));
            choices.add(choice("...two of it", b -> { b.constructionPick(city, false, 2); return null; }));
        }
        if (theirs != null) {
            choices.add(choice("a business's building picked to buy out (" + theirs + ")", b -> { b.constructionPick(theirs, false, 1); return null; }));
        }
        choices.add(choice("nothing picked again", b -> { b.constructionPick(null, false, 1); return null; }));
        choices.add(choice("a word typed in the find box (road)", b -> {
            b.drawKept(page);
            b.passes();
            return b.fieldState() != null ? (b.fieldType("road").equals("road") ? null : "the box did not take the word") : "the Demolish tab has no find box";
        }));
        choices.add(choice("a word that matches nothing typed (zzz)", b -> {
            b.drawKept(page);
            b.passes();
            return b.fieldState() != null ? (b.fieldType("zzz").equals("zzz") ? null : "the box did not take the word") : "the Demolish tab has no find box";
        }));
        choices.add(choice("the find box emptied", b -> {
            b.drawKept(page);
            b.passes();
            return b.fieldState() != null ? (b.fieldType("").isEmpty() ? null : "the box did not empty") : "the Demolish tab has no find box";
        }));
        choices.add(choice("the Sites tab again", b -> { b.constructionTab("Sites"); return null; }));
        pageReshapedCaused(g, bench, page, 42, choices);
        int heldRows = fx(bench::sitesOn);
        check("the sites were held through the months: " + heldRows + " on at the end (SITE_ROWS " + SITE_ROWS + ")", heldRows >= SITE_ROWS);
        stopSites();
    }

    /** How many times over the funding page's run is short of what the market lends: each offer's bids reach at most this part of the gap (KBF1). */
    static final double FUNDING_SHORT_BY = 4;

    /** Section 44: caused buildRunStop, funding and shortfall/cap states (FUNDING_SHORT_BY); arrival and next month equal fresh. Print uncauseable named pages. */
    static void stopped(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 44: the pages a build is stopped on, and the funding and fell-short pages ---");
        List<KeptBench.Page> pages = new ArrayList<>();
        StringBuilder caused = new StringBuilder(), named = new StringBuilder();
        for (String kind : KeptBench.STOPPED) {
            Object[] found = fx(() -> bench.stoppedFor(kind));
            check("a building names the no-" + kind + " page", found != null);
            if (found == null) continue;
            BuildingsTemplate t = (BuildingsTemplate) found[0];
            int q = (int) found[1];
            StringBuilder into = ((boolean) found[2]) ? caused : named;
            into.append(into.length() > 0 ? "; " : "").append(kind).append(": ").append(q).append(" x ").append(t.getName());
            pages.add(fx(() -> bench.buildStopped(kind, t, q)));
        }
        System.out.println("  caused (the model refuses the order for it): " + (caused.length() == 0 ? "none" : caused));
        System.out.println("  drawn for a building that merely names the page (the city meets no such refusal): " + (named.length() == 0 ? "none" : named));
        Object[] gapped = fx(bench::fundingRun);
        // KBF1: a run short of the cash by a little lets the market cover it one month and not the next (both offers flipped from covered
        // to short, adding the shortfall's 19 nodes): the run is made short of what the market lends, FUNDING_SHORT_BY times over at the
        // page's own cap, so the shortfall's lines and the cap's chips are drawn from the first draw and stay through the month watched.
        Object[] run = gapped == null ? null : fx(() -> bench.fundingRunShort(FUNDING_SHORT_BY));
        if (gapped == null) {
            System.out.println("  the city can pay for every order it could place: no funding page to draw");
        } else {
            check("fixture: a run of orders the market lends too little for, both offers short " + (int) FUNDING_SHORT_BY + " times over at the page's cap", run != null);
        }
        if (run != null) {
            BuildingsTemplate t = (BuildingsTemplate) run[0];
            int q = (int) run[1];
            System.out.printf("  funding page caused: %d x %s costs more than the cash (%,.0f), short by %,.0f; the market's bids reach %,.0f on the bond and %,.0f on the bill%n",
                    q, t.getName(), g.getCash(), (double) run[2], (double) run[3], (double) run[4]);
            KeptBench.Page funding = fx(() -> bench.buildFunding(t, q));
            pages.add(funding);
            List<String> shortLines = fx(() -> bench.fundingShortWords(t, q));
            boolean[] shown = fx(() -> {
                bench.home(funding);
                bench.drawKept(funding);
                bench.passes();
                boolean all = !shortLines.isEmpty();
                for (String line : shortLines) all &= pageSays(bench, line);
                return new boolean[]{all, pageSays(bench, KeptBench.FUNDING_CAP_TITLE)};
            });
            check("fixture: the funding page's first draw has the shortfall's " + shortLines.size() + " lines (\"" + (shortLines.isEmpty() ? "none" : shortLines.get(0))
                    + "\") and the cap's chips (\"" + KeptBench.FUNDING_CAP_TITLE + "\")", shown[0] && shown[1]);
            // The fell-short page is never reached by the model (the loan's invoice is the run's): drawn for these orders, as the model words them.
            BuildingsTemplate road = g.getBuildingManager().getTemplateByName("Gravel Road");
            System.out.println("  fell-short pages: drawn for the same run, which the model would not leave unbuilt (no way to cause it)");
            pages.add(fx(() -> bench.buildFellShort(road, 2, t, q, "20-year bond")));
            pages.add(fx(() -> bench.buildFellShort(null, 0, t, q, "20-year bond")));
        }
        // Finish the existing short-page comparisons before changing the covered fixture's opening cash/rate.
        for (KeptBench.Page p : pages)
            pageReshapedCaused(g, bench, p, 44, List.of(choice(p.name() + " opened", b -> null)));
        pages.clear();
        // ...and the usual funding page, an offer covering the gap (REV-FB6-1): a run the market would lend for FUNDING_SHORT_BY times
        // over at the page's cap, so that no shortfall line comes onto it in the month watched.
        // ASH4 (2026-11-28): a market that lends needs its bank, and a bank under its capital minimum bids nothing for the city's
        // paper (Game.auctionBidders(), D20: "its room is its capital"). On ASH4's seed at m1409 its equity of 45.23M carries 565.4M
        // of a 714.8M weighted book (6.33% of the 8% asked), so its room is 0, and the households' 93,224 spare for paper and the
        // firms' 114 idle are short of a raise of 915,916 (main 0.9.221 at m1409: the bank's room 2.15e9 of face). The bank is held at
        // its own target (Bank.capitalTarget()), as owners recapitalising it would, for the covered page and its month, then released.
        Bank bank = g.getBank();
        final double recapital = fx(() -> bank.equity() < bank.capitalMinimum() * bank.getWeightedBook()
                ? bank.capitalTarget() * bank.getWeightedBook() - bank.equity() : 0.0);
        if (gapped != null && recapital > 0) {
            System.out.printf(java.util.Locale.ROOT, "  the bank's equity is %.2f%% of its weighted book, under the %.0f%% minimum: %,.0f of capital holds it at its target %.2f%% for the covered page%n",
                    100 * fx(() -> bank.equity() / bank.getWeightedBook()), 100 * bank.capitalMinimum(), recapital, 100 * bank.capitalTarget());
            fx(() -> { bank.setCash(bank.getCash() + recapital); return null; });
        }
        Object[] covered = gapped == null ? null : fx(() -> bench.causeFundingRunCovered(FUNDING_SHORT_BY, g::setCashForTest));
        if (gapped != null) {
            check("fixture: a run of orders the market lends for, both offers covering " + (int) FUNDING_SHORT_BY + " times its gap at the page's cap", covered != null);
        }
        if (covered != null) {
            BuildingsTemplate t = (BuildingsTemplate) covered[0];
            int q = (int) covered[1];
            System.out.printf("  covered funding page caused: %d x %s costs more than the cash (%,.0f), short by %,.0f, which the market covers%n",
                    q, t.getName(), g.getCash(), (double) covered[2]);
            KeptBench.Page funding = fx(() -> bench.buildFunding(t, q));
            pages.add(funding);
            List<String> shortLines = fx(() -> bench.fundingShortWords(t, q));
            boolean capShown = fx(() -> {
                bench.home(funding);
                bench.drawKept(funding);
                bench.passes();
                return pageSays(bench, KeptBench.FUNDING_CAP_TITLE);
            });
            check("fixture: the covered funding page's first draw has no shortfall line and no cap chips (" + shortLines.size() + " lines)",
                    shortLines.isEmpty() && !capShown);
        }
        for (KeptBench.Page p : pages) {
            BuildingsTemplate t = (BuildingsTemplate) covered[0];
            int q = (int) covered[1];
            KeptBench.FundingCoverage before = fx(() -> bench.fundingCoverage(t, q, FUNDING_SHORT_BY));
            System.out.println("BUILD4X before watched month " + before.detail());
            check("fixture: the same covered run is positive and both actual offers cover fourfold before the month", before.okay());
            if (!before.okay()) throw new IllegalStateException("Covered funding fixture lost its opening native offers");
            KeptBench.FundingCoverage[] after = {null};
            Runnable previous = afterMonth;
            try {
                afterMonth = () -> {
                    if (previous != null) previous.run();
                    after[0] = bench.fundingCoverageAfterMonth(t, q, FUNDING_SHORT_BY);
                };
                pageReshapedCaused(g, bench, p, 44, List.of(choice(p.name() + " opened", b -> null)));
            } finally { afterMonth = previous; }
            System.out.println("BUILD4X after watched month " + (after[0] == null ? "month did not run" : after[0].detail()));
            check("fixture: after the month actual cash covers the same eligible run or both real offers cover fourfold",
                    after[0] != null && after[0].okay());
            if (after[0] == null || !after[0].okay()) throw new IllegalStateException("Covered run has neither actual cash nor full native offers after its month");
            boolean noShortfallOrCap = fx(() -> bench.fundingShortWords(t, q).isEmpty()
                    && !pageSays(bench, KeptBench.FUNDING_CAP_TITLE));
            check("fixture: the actual watched redraw still has no shortfall words or cap chips", noShortfallOrCap);
            if (!noShortfallOrCap) throw new IllegalStateException("Covered run's watched page gained a shortfall or cap");
        }
        // ...and the capital held for the covered page is released: what follows reads the city's own bank.
        if (gapped != null && recapital > 0) fx(() -> { bank.setCash(bank.getCash() - recapital); return null; });
    }

    /** A file's size as the trace prints it: its bytes, or "missing". */
    static String bytesOf(java.nio.file.Path file) {
        try {
            return java.nio.file.Files.isRegularFile(file) ? String.format("%,d bytes", java.nio.file.Files.size(file)) : "missing";
        } catch (java.io.IOException e) {
            return "unreadable (" + e.getMessage() + ")";
        }
    }

    /** The name of the Rankings tab's one thread for the saved cities (RankingsScreen's WORKER). */
    static final String RANKINGS_WORKER = "rankings-saved-cities";

    /**
     * A thread by its name, as the trace needs it: its state, its priority, the CPU it has had, the machine's CPU load, the top of its stack and
     * its first frames in the game's own code (which file it reads); or that there is none.
     */
    static String workerThread(String name) {
        java.lang.management.ThreadMXBean mx = java.lang.management.ManagementFactory.getThreadMXBean();
        double load = cpuLoad();
        for (java.util.Map.Entry<Thread, StackTraceElement[]> e : Thread.getAllStackTraces().entrySet()) {
            Thread t = e.getKey();
            if (!t.getName().equals(name)) continue;
            long cpu = mx.isThreadCpuTimeSupported() ? mx.getThreadCpuTime(t.threadId()) : -1;
            StringBuilder s = new StringBuilder(t.getState() + " at priority " + t.getPriority() + ", " + String.format("%.1f", cpu / 1e9)
                    + " s of CPU, the machine's CPU " + (load < 0 ? "unknown" : String.format("%.0f%% busy", 100 * load)));
            StackTraceElement[] stack = e.getValue();
            int ours = 0;
            for (int i = 0; i < stack.length && ours < 4; i++) {
                boolean game = stack[i].getClassName().startsWith("ham.citybuildersim");
                if (i >= 3 && !game) continue;
                if (game) ours++;
                s.append(i == 0 ? ", in " : " < ").append(stack[i]);
            }
            return s.toString();
        }
        return "is no thread (" + name + " never started)";
    }

    /** The machine's CPU load since the last call, 0 to 1, or -1 when the platform will not say (its first call answers 0: call it once to start). */
    static double cpuLoad() {
        return java.lang.management.ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean os ? os.getCpuLoad() : -1;
    }

    /** Whether a label on the page as drawn says these words (its whole text, or the start of it). */
    static boolean pageSays(KeptBench bench, String words) {
        for (javafx.scene.Node n : bench.nodesOnPage()) {
            if (n instanceof javafx.scene.control.Labeled l && l.getText() != null && l.getText().startsWith(words)) return true;
        }
        return false;
    }

    /** Section 45: auto-build slider holds/commits; cap-yield and construction-find boxes retain node/text/caret/focus; a count typed refills the order bar in place. */
    static void buildControls(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 45: a control keeps the player's hand ---");
        AutoBuilder auto = g.getAutoBuilder();
        double slack = auto.getSlack();
        Auction.Cap cap = auto.getCap();
        KeptBench.Page overview = fx(() -> bench.build("the Build Overview", BuildAdvice.OVERVIEW, java.util.Map.of()));
        Object[] dial = fx(() -> {
            bench.home(overview);
            bench.showBuild();
            bench.passes();
            javafx.scene.control.Slider bar = bench.slider();
            if (bar == null) return null;
            double step = bar.getBlockIncrement();
            double snapped = bar.getMin() + Math.round((bar.getValue() - bar.getMin()) / step) * step;
            double thumb = snapped + 2 * step <= bar.getMax() + 1e-9 ? snapped + 2 * step : snapped - 2 * step;
            String before = KeptBench.readingOf(bar).getText();
            // (a) pressed, dragged two steps, a month lands.
            KeptBench.press(bar);
            boolean heldPressed = KeptBench.held(bar);
            bar.setValueChanging(true);
            bar.setValue(thumb);
            String dragged = KeptBench.readingOf(bar).getText();
            month(g);
            bench.showBuild();
            bench.passes();
            boolean sameBar = bench.slider() == bar;
            String kept = KeptBench.readingOf(bar).getText();
            double shown = KeptBench.shownBy(bar);
            boolean heldStill = KeptBench.held(bar);
            double valueNow = bar.getValue();
            double slackMid = auto.getSlack();
            Object[] a = {heldPressed, sameBar, valueNow, thumb, kept, dragged, before, shown, heldStill, slackMid, String.format("%.0f%%", thumb)};
            // (b) released: the margin is set at the thumb, the screen drawn again, the page the page built new.
            bar.setValueChanging(false);
            KeptBench.release(bar);
            bench.passes();
            double slackSet = auto.getSlack();
            boolean heldAfter = KeptBench.held(bar);
            boolean same = bench.slider() == bar;
            String differs = againstNew(bench, overview);
            Object[] b = {heldAfter, slackSet, same, differs};
            // (c) several kept months, then a value set outside any draw: the reading of the latest draw follows.
            for (int i = 0; i < 4; i++) {
                month(g);
                bench.showBuild();
                bench.passes();
            }
            javafx.scene.control.Slider later = bench.slider();
            double other = thumb - 2 * step >= bar.getMin() - 1e-9 ? thumb - 2 * step : thumb + 2 * step;
            later.setValue(other);
            Object[] c = {later == bar, KeptBench.readingOf(later).getText(), String.format("%.0f%%", other)};
            auto.setSlack(slack, g.getDecisions());
            bench.showBuild();
            bench.passes();
            return new Object[]{a, b, c, auto.getSlack()};
        });
        if (dial == null) {
            check("the Overview has a dial (a slider) to hold", false);
        } else {
            Object[] a = (Object[]) dial[0], b = (Object[]) dial[1], c = (Object[]) dial[2];
            System.out.printf("  the margin dragged two steps: reading \"%s\" -> \"%s\"; a month later \"%s\", the ladder shows %.1f for a thumb at %.1f%n",
                    a[6], a[5], a[4], (double) a[7], (double) a[3]);
            check("a slider pressed is held", (boolean) a[0]);
            check("a month landing on a held slider leaves the same slider node, still held", (boolean) a[1] && (boolean) a[8]);
            check("...its value still the thumb's (" + a[2] + ")", Math.abs((double) a[2] - (double) a[3]) < 1e-9);
            check("...the reading the thumb's words (\"" + a[4] + "\", not the margin's \"" + a[6] + "\")", a[4].equals(a[10]) && !a[4].equals(a[6]));
            check("...Ladder.shown() the thumb's value", Math.abs((double) a[7] - (double) a[3]) < 1e-9);
            check("...and the margin is not set before the release (" + String.format("%.2f", (double) a[9]) + ")", Math.abs((double) a[9] - slack) < 1e-9);
            check("a slider released is not held", !(boolean) b[0]);
            check("...the margin is set at the thumb (" + String.format("%.2f", (double) b[1]) + ")", Math.abs((double) b[1] * 100 - (double) a[3]) < 1e-6);
            check("...and the page is the same slider, kept, equal to a page built new", (boolean) b[2] && b[3] == null);
            if (b[3] != null) System.out.println("  " + b[3]);
            check("after several kept months the one slider node still carries the dial", (boolean) c[0]);
            check("a value set outside any draw updates the reading of the latest draw (\"" + c[1] + "\", a thumb at it reads \"" + c[2] + "\")", c[1].equals(c[2]));
            check("the margin is put back at the end of the section", Math.abs((double) dial[3] - slack) < 1e-9);
        }

        // The auto cap chips' yield box, with the focus, through the real show method.
        String how = fx(() -> {
            bench.home(overview);
            bench.showBuild();
            bench.passes();
            return bench.fieldState() == null ? "the Overview has no text field" : bench.fieldFocus("4.5");
        });
        System.out.println("  the yield box took the focus by: " + how);
        check("the Overview's yield box takes the focus (" + how + ")", how.equals("requestFocus") || how.equals("setFocused by reflection"));
        Object[] box = fx(() -> {
            Object[] was = bench.fieldState();
            boolean yieldBox = was != null && ((javafx.scene.control.TextField) was[0]).getPromptText().startsWith("type a yield");
            month(g);
            bench.showBuild();
            bench.passes();
            Object[] now = bench.fieldState();
            String focused = bench.fieldSet("zzz");
            // Cleared and let go with nothing in it, so that leaving it sets no cap.
            bench.fieldType("");
            bench.fieldBlur();
            String blurred = bench.fieldSet("zzz");
            bench.fieldSet("");
            bench.showBuild();
            bench.passes();
            return new Object[]{was, now, yieldBox, focused, blurred};
        });
        Object[] was = (Object[]) box[0], now = (Object[]) box[1];
        check("the box found is the cap chips' yield box", (boolean) box[2]);
        check("a month landing keeps the yield box (the same node)", was != null && now != null && was[0] == now[0]);
        check("...its text (\"" + (now == null ? null : now[1]) + "\")", now != null && "4.5".equals(now[1]));
        check("...its caret (" + (was == null ? null : was[2]) + " before, " + (now == null ? null : now[2]) + " after)", now != null && was != null && was[2].equals(now[2]));
        check("...and its focus", now != null && (boolean) now[3]);
        check("Kept.text leaves a yield box with the focus as the player typed it (\"" + box[3] + "\")", "4.5".equals(box[3]));
        check("...and sets one that has none (\"" + box[4] + "\")", "zzz".equals(box[4]));
        check("the builder's cap is as it was (nothing typed was set)", auto.getCap().equals(cap));

        // The construction page's find box.
        KeptBench.Page sites = fx(bench::construction);
        String findHow = fx(() -> {
            bench.home(sites);
            bench.constructionTab("Demolish");
            bench.showConstruction();
            bench.passes();
            return bench.fieldState() == null ? "the Demolish tab has no text field" : bench.fieldFocus("road");
        });
        System.out.println("  the find box took the focus by: " + findHow);
        check("the construction page's find box takes the focus (" + findHow + ")", findHow.equals("requestFocus") || findHow.equals("setFocused by reflection"));
        Object[] find = fx(() -> {
            Object[] wasBox = bench.fieldState();
            boolean findBox = wasBox != null && ((javafx.scene.control.TextField) wasBox[0]).getPromptText().startsWith("Find a building");
            month(g);
            bench.showConstruction();
            bench.passes();
            Object[] nowBox = bench.fieldState();
            String focused = bench.fieldSet("zzz");
            // The screen's own filter changed under the player's hand (not typed): the draw leaves the focused box as it is typed, and sets it once the focus is gone.
            bench.constructionFilter("changed under the hand");
            bench.showConstruction();
            bench.passes();
            Object[] underHand = bench.fieldState();
            bench.fieldBlur();
            bench.showConstruction();
            bench.passes();
            Object[] letGo = bench.fieldState();
            String blurred = bench.fieldSet("zzz");
            bench.fieldSet("");
            bench.showConstruction();
            bench.passes();
            return new Object[]{wasBox, nowBox, findBox, focused, blurred, underHand, letGo};
        });
        Object[] wasF = (Object[]) find[0], nowF = (Object[]) find[1];
        check("the box found is the find box", (boolean) find[2]);
        check("a month landing keeps the find box (the same node)", wasF != null && nowF != null && wasF[0] == nowF[0]);
        check("...its text (\"" + (nowF == null ? null : nowF[1]) + "\")", nowF != null && "road".equals(nowF[1]));
        check("...its caret (" + (wasF == null ? null : wasF[2]) + " before, " + (nowF == null ? null : nowF[2]) + " after)", nowF != null && wasF != null && wasF[2].equals(nowF[2]));
        check("...and its focus", nowF != null && (boolean) nowF[3]);
        check("Kept.text leaves a find box with the focus as the player typed it (\"" + find[3] + "\")", "road".equals(find[3]));
        check("...and sets one that has none (\"" + find[4] + "\")", "zzz".equals(find[4]));
        Object[] underHand = (Object[]) find[5], letGo = (Object[]) find[6];
        check("the screen's own filter changed under the hand leaves the focused find box as typed (\"" + (underHand == null ? null : underHand[1]) + "\")",
                underHand != null && wasF != null && "road".equals(underHand[1]) && underHand[0] == wasF[0]);
        check("...and the next draw, once the focus is gone, sets the box to it (\"" + (letGo == null ? null : letGo[1]) + "\")",
                letGo != null && wasF != null && "changed under the hand".equals(letGo[1]) && letGo[0] == wasF[0]);
        fx(() -> {
            bench.home(sites);
            return null;
        });

        // A count typed between draws: the order bar refilled in place, the next kept draw a page built new; a click on a tile, and on the
        // card's (i), draws the page it was made for (UX7: the tile's card at the foot, where each building had a card and a stepper of its own).
        final String cat = BuildAdvice.HEALTHCARE;
        fx(() -> { bench.narrow(true); return null; });
        KeptBench.Page cards = fx(() -> bench.build("Build, " + cat, cat, java.util.Map.of()));
        Object[] press = fx(() -> {
            bench.home(cards);
            bench.drawKept(cards);
            bench.passes();
            List<String> names = bench.buildCardNames();
            String one = names.get(0);
            boolean none = bench.buildField() == null;
            bench.showBuild();
            boolean clicked = bench.buildClick(one);
            bench.passes();
            boolean card = one.equals(bench.buildPicked()) && bench.buildField() != null;
            javafx.scene.control.TextField field = bench.buildField();
            boolean opened = bench.buildInfo() && bench.buildPinned(one), away = bench.buildInfo() && !bench.buildPinned(one);
            boolean same = bench.buildField() == field;
            bench.drawKept(cards);
            bench.passes();
            String word = "7 × " + one;
            int fillsBefore = bench.buildBarFills();
            boolean typed = bench.buildType("7");
            int fillsByTyping = bench.buildBarFills() - fillsBefore;
            String mark = bench.buildMark(0);
            boolean barBetween = bench.buildBarShows(word);
            bench.drawKept(cards);
            bench.passes();
            boolean barAfter = bench.buildBarShows(word);
            String after = againstNew(bench, cards);
            // ...and the arrow's step, a month, and the draw.
            bench.drawKept(cards);
            boolean stepped = bench.buildArrow(true) && bench.buildOrdered(one) > 7;
            month(g);
            bench.drawKept(cards);
            String monthLater = againstNew(bench, cards);
            // ...and words that are no count, which are none, outside a draw: the bar goes and the next draw is a page built new.
            bench.drawKept(cards);
            long held = bench.buildOrdered(one);
            String beforeClear = held + " × " + one;
            check("fixture: the order is still the same building's, its count the field's (" + one + ", " + bench.buildPicked() + ", held " + held + ")",
                    one.equals(bench.buildPicked()) && held > 7 && Long.toString(held).equals(bench.buildField().getText()));
            boolean cleared = bench.buildType("") && bench.buildOrdered(one) == 0 && bench.buildMark(0) == null;
            boolean barGone = !bench.buildBarShows(word) && !bench.buildBarShows(beforeClear);
            bench.drawKept(cards);
            String afterClear = againstNew(bench, cards);
            bench.home(cards);
            return new Object[]{none, clicked && card, opened && away && same, typed, mark, barBetween, (Integer) fillsByTyping, barAfter, after, stepped, monthLater, cleared, barGone, afterClear};
        });
        check("with no tile picked the foot has no count", (boolean) press[0]);
        check("a click on a tile puts its card at the foot, a count on it", (boolean) press[1]);
        check("...a click on the card's (i) opens its details and a second puts them away, the count's field the same node", (boolean) press[2]);
        check("a count typed between draws is the tile's mark (\"" + press[4] + "\")", (boolean) press[3] && "×7".equals(press[4]));
        check("...the order bar is refilled in place at once, outside any draw, once (" + press[6] + " fill)", (boolean) press[5] && (int) press[6] == 1);
        check("...and the next kept draw keeps the bar and equals a page built new", (boolean) press[7] && press[8] == null);
        if (press[8] != null) System.out.println("  " + press[8]);
        check("the arrow's step, a month and a kept draw equal a page built new", (boolean) press[9] && press[10] == null);
        if (press[10] != null) System.out.println("  " + press[10]);
        check("the count emptied clears the order and the tile's mark, the bar goes, and the next kept draw equals a page built new", (boolean) press[11] && (boolean) press[12] && press[13] == null);
        if (press[13] != null) System.out.println("  " + press[13]);
        fx(() -> { bench.narrow(false); return null; });
    }

    /** Section 46: the hover. A building's tile and its row in the catalogue, a category's button, a family's header, the wide Overview's tiles and a door keep the look their own mouse-entered gives them. */
    static void buildHover(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 46: the hover is kept (Build) ---");
        java.util.Map<String, Boolean> found = new java.util.LinkedHashMap<>();
        KeptBench.Page overview = fx(() -> bench.build("the Build Overview, wide", BuildAdvice.OVERVIEW, java.util.Map.of()));
        fx(() -> {
            bench.home(overview);
            bench.drawKept(overview);
            bench.passes();
            return null;
        });
        for (String kind : List.of("jobTile", "marketTile")) {
            String d = fx(() -> bench.hoverKept(kind, () -> bench.drawKept(overview)));
            hoverLine(found, "the Build Overview, wide", kind, d);
        }
        for (boolean panel : new boolean[]{true, false}) {
            fx(() -> { bench.narrow(panel); return null; });
            for (String at : List.of(BuildAdvice.HEALTHCARE, BuildAdvice.INDUSTRY)) {
                String name = "Build, " + at + (panel ? "" : ", wide");
                KeptBench.Page page = fx(() -> bench.build(name, at, java.util.Map.of()));
                fx(() -> {
                    bench.home(page);
                    bench.drawKept(page);
                    bench.passes();
                    return null;
                });
                List<String> kinds = new ArrayList<>(List.of("door", "buildCategory", panel ? "buildTile" : "buildRow"));
                if (at.equals(BuildAdvice.INDUSTRY)) kinds.add("buildFamily");
                for (String kind : kinds) {
                    String d = fx(() -> bench.hoverKept(kind, () -> bench.drawKept(page)));
                    hoverLine(found, name, kind, d);
                }
            }
        }
        fx(() -> { bench.narrow(false); return null; });
        for (String kind : List.of("jobTile", "marketTile", "door", "buildTile", "buildRow", "buildCategory", "buildFamily")) {
            check("a " + kind + " was found on a Build page of this city, to put the pointer on",
                    found.getOrDefault(kind, false));
        }
    }

    /* =====================================================================
       SECTORS (KP4), sections 47 to 54: the list and a business's five pages, each page drawn kept from the screen's pool and
       built new from an empty one - kept, shown as a page built new shows it, kept right through what reshapes it - then the
       pictures on them (the refinery's, a materials industry's, a leg's bar), the count-up the clock allows, what it costs, the
       oil reserve's dials, and the hover.
       ===================================================================== */

    /** The months the pictures are watched through (section 50): each month a repaint or not, and a page built new beside it. */
    static final int PICTURE_MONTHS = 6;

    /** The businesses the Sectors sections take besides the shops, the landlords and Freight: a plain one with a plant standing, and a materials industry with works to draw. */
    record SectorKinds(String plain, String materials) { }

    /** The keys a plain business is not taken from: the shops, the kitchens, the counters, the landlords, the haulier and the fuel's two. */
    private static final java.util.Set<String> NOT_PLAIN = java.util.Set.of(Sectors.RETAIL, Sectors.RESTAURANTS, Sectors.LUXURY_RETAIL,
            Sectors.REAL_ESTATE, Sectors.FREIGHT, Sectors.OIL, Sectors.REFINING);

    /** The plain business this city has, by the model's own reading of its plants, and the materials industry its works draw: wood products, which ensureWorks() puts up a sawmill for (null when it has none standing). */
    static SectorKinds sectorKinds(Game g) {
        String plain = null;
        for (Sector s : g.getSectors().all()) {
            if (plain == null && !IndustryView.covers(s) && !NOT_PLAIN.contains(s.key())) {
                SectorFlow.Plant p = SectorFlow.plant(s);
                if (!p.none() && !Double.isFinite(p.let()) && p.rate() > 0) plain = s.key();
            }
        }
        boolean works = IndustryView.of(g, g.getSectors().byKey(Sectors.WOOD_PRODUCTS)).drawn();
        return new SectorKinds(plain, works ? Sectors.WOOD_PRODUCTS : null);
    }

    /**
     * A drawable materials month, with a sawmill supplied through BuildingManager when none stands. The works are held while
     * the month is counted, as RefineryViewCheck holds its plants. WHY (KS1): standing works alone can have no counted month,
     * and borrowing for the fixture failed on a city whose exchange rate had reached its clamp.
     */
    static String ensureWorks(Game g) throws Exception {
        Sector wood = g.getSectors().byKey(Sectors.WOOD_PRODUCTS);
        if (IndustryView.of(g, wood).drawn()) return "the city has a counted wood products month with works to draw";
        boolean held = g.getBusinessInvestment().isHeld(wood.key());
        g.getBusinessInvestment().holdSector(wood.key());
        try {
            if (IndustryView.of(g, wood).standing() == 0) {
                BuildingManager bm = g.getBuildingManager();
                bm.addStack(bm.getTemplateByName("Sawmill"), 1, true);
            }
            month(g);
            boolean drawn = IndustryView.of(g, wood).drawn();
            check("fixture: the supplied sawmill has a counted month and works to draw", drawn);
            return "a sawmill supplied and held through its counted month: drawable " + drawn;
        } finally {
            if (!held) g.getBusinessInvestment().releaseSector(wood.key());
        }
    }

    /** A page arrived at: back on its home, drawn and laid out, as the bench's other pages are before their sections. */
    static void arrive(KeptBench bench, KeptBench.Page page) throws Exception {
        fx(() -> {
            bench.home(page);
            bench.drawKept(page);
            bench.passes();
            return null;
        });
    }

    /** The hand that opens a business's page in a view. */
    static Hand on(String key, String page, boolean statement) {
        return b -> {
            b.sectorsOpen(key, page, statement);
            return null;
        };
    }

    /** What a business is called on the screen. */
    static String called(Game g, String key) {
        return g.getSectors().byKey(key).label();
    }

    /** A name's possessive as the lines say it: "Retail's", "Wood Products'". */
    static String possessive(String name) {
        return name.endsWith("s") ? name + "'" : name + "'s";
    }

    /* =====================================================================
       THE RESEARCH SCREENS ON THE SECTORS AND BUILD TABS (R5, slice B2): sections 96 and 97
       ===================================================================== */

    /** The months each of the research sections plays on its page, kept over last month's nodes against a page built new. */
    static final int R5_MONTHS = 6;

    /** How many times `part` is in `whole`. */
    static int occurrences(String whole, String part) {
        int n = 0;
        for (int at = whole.indexOf(part); at >= 0; at = whole.indexOf(part, at + part.length())) n++;
        return n;
    }

    /** Sections 96/97: Investors equipment and Build NEW in ResearchViewCheck.researchTown() (1900) and the played city without either. */
    static void researchScreens(Game g, KeptBench played) throws Exception {
        System.out.println("\n=== The research screens on Sectors and Build (R5, slice B2): a city founded the 1900 way ===");
        long t = System.nanoTime();
        int c = checks;
        researchEquipment(g, played);
        t = tookWith("the Investors page's equipment (96)", t, c);
        c = checks;
        researchBuild(g, played);
        tookWith("the build cards' NEW (97)", t, c);
    }

    /** Section 96: equipment cards match model rows/verdicts; binder stays while tractor is unknown, then found card follows search. Default cities have none. */
    static void researchEquipment(Game g, KeptBench played) throws Exception {
        System.out.println("\n--- 96: a sector's Investors page with its equipment, kept ---");
        Game town = ResearchViewCheck.researchTown();
        KeptBench bench = fx(() -> new KeptBench(town));
        ResearchView.PieceRow stack = null;
        for (ResearchView.PieceRow r : ResearchView.equipment(town, null)) {
            if (r.unfitted() > 0) { stack = r; break; }
        }
        check("the town has a stack that lacks a piece the city knows (the page's premise)", stack != null);
        if (stack == null) return;
        final ResearchView.PieceRow row = stack;
        String key = row.template().getSector();
        KeptBench.Page page = fx(() -> bench.sectors(possessive(called(town, key)) + " Investors page", key, "Investors", false));
        arrive(bench, page);
        String shown = String.join("\n", fx(bench::signature));
        check("ITS EQUIPMENT is on " + page.name() + ", once", occurrences(shown, "\"ITS EQUIPMENT\"") == 1);
        check("...with the piece's card (" + row.piece().getName() + ") and the stack's row (" + row.template().getName() + ")",
                shown.contains("\"" + row.piece().getName() + "\"") && shown.contains("\"" + row.template().getName() + "\""));
        check("...saying how many carry it, as the model counts them (" + row.fitted() + " of " + row.buildings() + " fitted)",
                shown.contains(String.format("\"%,d of %,d fitted\"", row.fitted(), row.buildings())));
        String verdict = switch (row.verdict().kind()) {
            case FITTED -> "all fitted";
            case PAYS -> "next: it pays";
            case NOT_YET -> "not worth it yet";
            default -> "not known yet";
        };
        check("...and the model's verdict on the next one (" + row.verdict().kind() + ": \"" + verdict + "\")", shown.contains("\"" + verdict + "\""));
        check("...and where it came from (known since the founding, or from abroad)",
                shown.contains("\"known since the founding\"") || shown.contains("\"from abroad, "));

        // The page drawn kept over last month's nodes is the page built new, month after month.
        // (FS5: the share against what each month draws again, Redraws, so a find that lands and adds its rows is the page's change, not a loss.)
        String first = null;
        int[] drawn = fx(() -> {
            bench.drawKept(page);
            bench.passes();
            return bench.counts(page);
        });
        Redraws redraws = new Redraws(drawn[0] + drawn[1]);
        for (int m = 0; m < R5_MONTHS; m++) {
            Object[] r = fx(() -> {
                month(town);
                bench.drawKept(page);
                int[] counts = bench.counts(page);
                return new Object[]{againstNew(bench, page), counts[0], counts[1]};
            });
            if (r[0] != null && first == null) first = "month " + town.getMonth() + ", " + r[0];
            redraws.add((int) r[1], (int) r[2]);
        }
        if (first != null) System.out.println("  first difference: " + first);
        check("the kept page's signature equals the new page's for " + R5_MONTHS + " months", first == null);
        System.out.println("  " + redraws.quietLine());
        check(page.name() + ": each month hands back nine in ten of the nodes it draws again, or more (" + redraws.counts() + ")", redraws.holds(HANDED_BACK));
        // KP2b's rule (section 92's nothingSet()) on the page with ITS EQUIPMENT, which no default city has.
        check("the page still has equipment rows to draw (the next check's premise)", !ResearchView.equipment(town, key).isEmpty());
        nothingSet(bench, page, page.name() + " in the town, ITS EQUIPMENT on it");

        // R1c ★8: the known binder stays beside the tractor; finding the tractor adds its own row.
        BuildingsTemplate farm = ResearchViewCheck.template(town, "Mixed Farm");
        String farmKey = farm.getSector();
        BuildingsTemplate grain = ResearchViewCheck.template(town, "Grain Farm");
        Equipment tractorPiece = farm.getEquipment("tractor"), binder = grain.getEquipment("binder-thresher");
        check("fixture: the farm catalogues supply the tractor and the independent 1900 binder", tractorPiece != null && binder != null);
        if (tractorPiece == null || binder == null) return;
        java.util.Map<String, Integer> without = new java.util.HashMap<>(town.getResearch().foundHere());
        without.remove("PE14");
        java.util.Map<String, Integer> with = new java.util.HashMap<>(without);
        with.put("PE14", 5);
        Hand lose = b -> {
            ResearchViewCheck.setFinds(town, without);
            return null;
        };
        Hand find = b -> {
            ResearchViewCheck.setFinds(town, with);
            return ResearchView.equipment(town, farmKey).stream().noneMatch(r -> r.template() == farm && r.piece() == tractorPiece)
                    ? "the tractor found gives the farms no tractor row" : null;
        };
        KeptBench.Page farms = fx(() -> bench.sectors(possessive(called(town, farmKey)) + " Investors page", farmKey, "Investors", false));
        fx(() -> lose.on(bench));
        List<ResearchView.PieceRow> beforeTractor = ResearchView.equipment(town, farmKey);
        check("before the tractor is found no tractor row is shown, while the catalogue's known binder stays",
                !tractorPiece.knownAt(town.getMonth(), town.getResearch()) && binder.knownAt(town.getMonth(), town.getResearch())
                && beforeTractor.stream().noneMatch(r -> r.piece().getId().equals(tractorPiece.getId()))
                && beforeTractor.stream().anyMatch(r -> r.template() == grain && r.piece() == binder));
        arrive(bench, farms);
        String beforeShown = String.join("\n", fx(bench::signature));
        check("...ITS EQUIPMENT shows the catalogue's binder and hides the unknown tractor",
                beforeShown.contains("\"ITS EQUIPMENT\"") && beforeShown.contains("\"" + binder.getName() + "\"")
                && !beforeShown.contains("\"" + tractorPiece.getName() + "\""));
        fx(() -> find.on(bench));
        arrive(bench, farms);
        String farmsShown = String.join("\n", fx(bench::signature));
        List<ResearchView.PieceRow> farmRows = ResearchView.equipment(town, farmKey);
        ResearchView.PieceRow tractor = farmRows.stream().filter(r -> r.template() == farm && r.piece() == tractorPiece).findFirst().orElse(null);
        check("the tractor found here gives the farms a row in the model", tractor != null && tractor.from() != null
                && tractor.from().source() == ResearchView.Source.HERE);
        check("finding the tractor retains the catalogue's binder beside it",
                farmRows.stream().anyMatch(r -> r.template() == grain && r.piece() == binder)
                && farmsShown.contains("\"" + binder.getName() + "\""));
        if (tractor != null && tractor.from() != null) {
            ResearchView.Discovery d = tractor.from();
            check("...ITS EQUIPMENT is on their page with the piece (" + tractor.piece().getName() + ")",
                    farmsShown.contains("\"ITS EQUIPMENT\"") && farmsShown.contains("\"" + tractor.piece().getName() + "\""));
            check("...where it came from, the month and the years ahead as the discovery says them", farmsShown.contains(String.format(java.util.Locale.ROOT,
                    "\"found here, %s · %.1f years before the world\"", CityCalendar.format(d.month()), d.yearsAhead())));
            check("...what it does, in the entry's words", d.entry().effect().isBlank() || farmsShown.contains(d.entry().effect()));
            boolean cannot = !Double.isFinite(tractor.verdict().earnsBack()) || !Double.isFinite(tractor.verdict().cost());
            check("...and, as the model prices it (" + tractor.verdict().kind() + (cannot ? ", no gain to be had" : "")
                            + "), what it earns back or that its gain cannot be had",
                    cannot ? farmsShown.contains("\"its gain cannot be had yet\"") : farmsShown.contains("earns back"));
        }
        fx(() -> lose.on(bench));
        pageReshapedCaused(town, bench, farms, 96, List.of(
                new Choice("the tractor found here (its card joins the binder)", find, true),
                choice("...and lost again (its card goes, the binder stays)", lose),
                new Choice("...and found again", find, true)));

        // A city founded the default way has none of it.
        check("a city founded the default way has no equipment rows in the model", ResearchView.equipment(g, null).isEmpty());
        KeptBench.Page shops = fx(() -> played.sectors(possessive(called(g, Sectors.RETAIL)) + " Investors page in the played city", Sectors.RETAIL,
                "Investors", false));
        arrive(played, shops);
        check("...and no ITS EQUIPMENT on an Investors page (" + shops.name() + ")", !String.join("\n", fx(played::signature)).contains("\"ITS EQUIPMENT\""));
    }

    /** Section 97: Electric Arc Furnace NEW chip/edge/origin/strip/dots follow seen-month, not model age (find restored to month9); lab purpose and played-city absence. */
    static void researchBuild(Game g, KeptBench played) throws Exception {
        System.out.println("\n--- 97: a NEW build card, kept ---");
        Game town = ResearchViewCheck.researchTown();
        java.util.Map<String, Integer> finds = new java.util.HashMap<>(town.getResearch().foundHere());
        finds.put("PE1", 9);
        ResearchViewCheck.setFinds(town, finds);
        // Beside the map, where its tiles are (UX7); the catalogue's row says NEW in its name's colour.
        KeptBench bench = fx(() -> {
            KeptBench of = new KeptBench(town);
            of.narrow(true);
            return of;
        });
        BuildingsTemplate furnace = ResearchViewCheck.template(town, "Electric Arc Furnace");
        ResearchView.Origin origin = ResearchView.origin(town, furnace);
        List<BuildingsTemplate> fresh = ResearchView.newTemplates(town);
        check("the town's furnace is NEW, found here in month 9, five months old (the page's premise)", fresh.contains(furnace) && origin != null
                && origin.source() == ResearchView.Source.HERE && origin.month() == 9 && town.getMonth() - origin.month() == 5);
        if (!fresh.contains(furnace) || origin == null) return;
        String cat = BuildAdvice.categoryOf(furnace).name();
        java.util.Set<String> holding = new java.util.HashSet<>();
        for (BuildingsTemplate t : fresh) holding.add(BuildAdvice.categoryOf(t).name());
        String other = null;
        for (BuildAdvice.Category c : BuildAdvice.categories()) {
            if (!c.cityBuilds() && !holding.contains(c.name())) { other = c.name(); break; }
        }
        final String away = other;
        check("the town has a market category with nothing new on it (" + away + "), to look at the dot from", away != null);
        if (away == null) return;
        KeptBench.Page page = fx(() -> bench.build("Build, a category of the town", away, java.util.Map.of()));
        int month = town.getMonth();

        // The month the page is first drawn, from a page with nothing new: the furnace's category carries the dot, and nobody has seen its card.
        check("no card has been drawn: the furnace shows NEW and was seen in no month", bench.buildShowsNew(furnace) && bench.buildNewSeen(furnace) == null);
        arrive(bench, page);
        check("on " + away + "'s page (nothing new on it) " + cat + "'s chip carries the dot, and no strip says what is new",
                fx(bench::buildNewDots).contains(cat) && fx(bench::buildNewStrip) == null);
        check("...and the furnace is still unseen (its card has not been drawn)", bench.buildNewSeen(furnace) == null && bench.buildShowsNew(furnace));

        // The category's page, the month the card is first drawn.
        fx(() -> {
            bench.buildOpen(cat);
            bench.drawKept(page);
            bench.passes();
            return null;
        });
        check("the card is drawn in month " + month + ": the screen notes that month for it", Integer.valueOf(month).equals(bench.buildNewSeen(furnace)));
        check("...it shows NEW: the mark in its tile's corner and the violet edge", bench.buildShowsNew(furnace) && fx(bench::buildNewChips) >= 1
                && fx(bench::buildNewEdges) >= 1);
        String strip = fx(bench::buildNewStrip);
        String place = "the " + furnace.getName() + " (" + (origin.source() == ResearchView.Source.HERE ? "found here, " : "from abroad, ")
                + CityCalendar.format(origin.month()) + ")";
        check("...the strip under the head says what is new (" + place + ")", strip != null && strip.startsWith("New: ") && strip.contains(place));
        int[] strips = fx(() -> {
            int[] n = { bench.buildNewStrips(), 0 };
            bench.narrow(false);
            bench.drawKept(page);
            n[1] = bench.buildNewStrips();
            bench.narrow(true);
            bench.drawKept(page);
            bench.passes();
            return n;
        });
        check("...ONCE, in the panel and wide (" + strips[0] + ", " + strips[1] + ")", strips[0] == 1 && strips[1] == 1);
        check("...the button of " + cat + " carries the dot", fx(bench::buildNewDots).contains(cat));
        // Its card is the foot's once its tile is picked (UX7).
        fx(() -> {
            bench.buildPick(furnace.getName());
            bench.drawKept(page);
            bench.passes();
            return null;
        });
        String shown = String.join("\n", fx(bench::signature));
        String line = String.format(java.util.Locale.ROOT, "\"Found here, %s · %s found it, %.1f years before the world\"", CityCalendar.format(origin.month()),
                origin.entry().field().school(), origin.yearsAhead());
        check("...and the card says where it came from (" + line + ")", shown.contains(line));
        String d1 = fx(() -> againstNew(bench, page));
        if (d1 != null) System.out.println("  first difference: " + d1);
        check("the kept page of " + cat + " in month " + month + " equals a page built new", d1 == null);
        // KP2b's rule (section 92's nothingSet()) is not held here: the Build tab is outside KP2b's sweep, and a second draw of this page writes 82,
        // none from R5's lines - 73 the card head's padding (a new Insets a card, BuildScreen.cardHead()), the rest the head's and the strip's
        // paddings and widths set twice a draw (R5's notes, for KP2c). The Investors page (96) and Found (95) are held to it.

        // A redraw in the same month still shows NEW: seen this month is not seen in an earlier one.
        fx(() -> {
            bench.drawKept(page);
            bench.passes();
            return null;
        });
        check("drawn again in the same month the card still shows NEW (a month's own redraws are the same month)", bench.buildShowsNew(furnace)
                && fx(bench::buildNewChips) >= 1);

        // The month after: the model alone still says NEW (a year is the bound), and the card was seen in an earlier month.
        Object[] next = fx(() -> {
            month(town);
            bench.drawKept(page);
            bench.passes();
            return new Object[]{ResearchView.isNew(town, furnace), againstNew(bench, page)};
        });
        fx(() -> {
            bench.buildPick(null);
            bench.drawKept(page);
            bench.passes();
            return null;
        });
        check("the month after, the model alone still says NEW (the premise of the seen rule)", (boolean) next[0]);
        check("...and the screen does not: the card was first drawn in month " + month + ", an earlier month", !bench.buildShowsNew(furnace));
        check("...no NEW chip, no violet edge and no strip on " + cat + "'s page", fx(bench::buildNewChips) == 0 && fx(bench::buildNewEdges) == 0
                && fx(bench::buildNewStrip) == null);
        check("...and no dot on its chip, which follows the same rule", !fx(bench::buildNewDots).contains(cat));
        if (next[1] != null) System.out.println("  first difference: " + next[1]);
        check("the kept page the month after equals a page built new", next[1] == null);
        check("...the same on the page of " + away + ", whose chip for " + cat + " has lost its dot too", fx(() -> {
            bench.buildOpen(away);
            bench.drawKept(page);
            bench.passes();
            return !bench.buildNewDots().contains(cat) && againstNew(bench, page) == null;
        }));

        // A reload is a new city: nothing is remembered, and what is within the year shows NEW again.
        check("a reload (the screen forgotten) shows NEW again on what became known within the year", fx(() -> {
            bench.home(page);
            return bench.buildShowsNew(furnace);
        }));

        // The rule on its own, with a seen map and two months.
        check("the rule alone: NEW for a card never drawn, and for one drawn this month", KeptBench.buildShowsNew(true, null, 14)
                && KeptBench.buildShowsNew(true, 14, 14));
        check("...and not for one drawn in an earlier month, nor for what the model says is not new", !KeptBench.buildShowsNew(true, 13, 14)
                && !KeptBench.buildShowsNew(false, null, 14) && !KeptBench.buildShowsNew(false, 14, 14));

        // A lab's card says what a lab is for.
        BuildingsTemplate lab = ResearchViewCheck.template(town, "Engineering Research Lab");
        String labCat = BuildAdvice.categoryOf(lab).name();
        fx(() -> {
            bench.buildOpen(labCat);
            bench.buildPick(lab.getName());
            bench.buildDetails(lab.getName(), true);
            bench.drawKept(page);
            bench.passes();
            return null;
        });
        String labs = String.join("\n", fx(bench::signature));
        String about = "A lab is the investors' building for a prize: " + Research.LAB_POSTS + " researchers of one field";
        check("a lab's card (" + labCat + ") says what a lab is for, its numbers from the model's constants (" + Research.LAB_POSTS + " posts, "
                + Research.LAB_IDLE_MONTHS + " months idle)", labs.contains(about) && labs.contains(Research.LAB_IDLE_MONTHS + " months idle."));
        check("...and in a city founded the 1900 way says no more than that", !labs.contains("founded the default way"));
        String d2 = fx(() -> againstNew(bench, page));
        if (d2 != null) System.out.println("  first difference: " + d2);
        check("the lab's page kept equals a page built new", d2 == null);

        // The played city: no NEW anywhere, and a lab there says it only idles.
        check("a city founded the default way has no NEW in the model", ResearchView.newTemplates(g).isEmpty());
        KeptBench.Page labPage = fx(() -> played.build("Build, " + labCat + " in the played city", labCat, java.util.Map.of(), java.util.Set.of(lab.getName())));
        arrive(played, labPage);
        String playedLabs = String.join("\n", fx(played::signature));
        check("...no NEW chip, edge, strip or dot on " + labCat + "'s page", fx(played::buildNewChips) == 0 && fx(played::buildNewEdges) == 0
                && fx(played::buildNewStrip) == null && fx(played::buildNewDots).isEmpty());
        check("...and a lab's card there says that nothing is ever on the chase in such a city", playedLabs.contains(about)
                && playedLabs.contains("founded the default way"));
    }

    /** Sections 47 to 54: the Sectors tab kept. */
    static void sectors(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== Sectors (KP4) ===");
        sectorOutputRows(bench);
        System.out.println("  " + fx(() -> ensureWorks(g)));
        SectorKinds kinds = fx(() -> sectorKinds(g));
        String plain = kinds.plain(), works = kinds.materials();
        System.out.println("  a plain business with a plant standing: " + plain + "; a materials industry with works to draw: " + works);
        check("the city has a plain business with a plant standing (" + plain + ")", plain != null);
        check("...and a materials industry with works standing (" + works + ")", works != null);
        if (plain == null || works == null) return;
        // KS1: node reuse measures the same plant's next month. A new industry's first works instead adds its whole picture
        // (111 new nodes for Copper Refining in the m575 probe). Hold the plants while their figures keep moving.
        List<String> heldHere = new ArrayList<>();
        for (Sector sector : g.getSectors().all()) {
            if (!g.getBusinessInvestment().isHeld(sector.key())) {
                g.getBusinessInvestment().holdSector(sector.key());
                heldHere.add(sector.key());
            }
        }
        final String plainName = called(g, plain), worksName = called(g, works), shopsName = called(g, Sectors.RETAIL);
        final String ops = KeptBench.sectorPages().get(0), books = KeptBench.sectorPages().get(1);
        // The clock paused: a month stepped by hand counts up at any speed, so the pages are drawn with their animations running
        // (and finished where the signature is read), the harder case for a page kept.
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });

        KeptBench.Page list = fx(bench::sectors);
        KeptBench.Page plainOps = fx(() -> bench.sectors(possessive(plainName) + " Operations page", plain, ops, false));
        pageKeptCaused(g, bench, list, 47);
        sectorsWeigh(g, bench, list, ops);
        pageKeptCaused(g, bench, plainOps, 47);
        // UX20 (H-K2): The economy, the tab's new first page (it was Government's Output), wide, kept as the list and a business's page are. It is not in
        // `shown`: pageShows' last fixture (one figure made wrong, and the picture must show it) leaves its pixels as they were (target/ux20/H-K2-moved.md).
        KeptBench.Page economy = fx(() -> bench.economy("Sectors' The economy page"));
        pageKeptCaused(g, bench, economy, 47);

        List<KeptBench.Page> shown = new ArrayList<>(List.of(list, plainOps));
        // UX21 S5b: the Income, Balance sheet and Cash & debt pages went into The books: its Picture, its Statement view, and the Statement view with its cash flows unfolded.
        shown.add(fx(() -> bench.sectors(possessive(plainName) + " The books page, the Picture", plain, books, false)));
        shown.add(fx(() -> bench.sectors(possessive(plainName) + " The books page, the Statement view", plain, books, true)));
        shown.add(fx(() -> bench.withHome(bench.sectors(possessive(plainName) + " The books page, the Statement view", plain, books, true),
                possessive(plainName) + " The books page, the Statement view with its cash flows unfolded", () -> bench.sectorsCashFold(plain, true))));
        for (KeptBench.Page p : shown) {
            arrive(bench, p);
            pageShows(g, bench, p, 48);
        }

        // 49: what reshapes the Sectors tab.
        KeptBench.Page tab = fx(() -> bench.sectors("the Sectors tab", plain, ops, false));
        pageReshapedCaused(g, bench, list, 49, List.of(
                choice("the list sorted by what the businesses kept (the KEPT order, the old Show more; the list no longer has a second row to open)", b -> { b.sectorsOpen(null, ops, false); b.sectorsMore(true); return null; }),
                choice("the list by family again (the old Show less)", b -> { b.sectorsMore(false); return null; })));
        List<Choice> every = new ArrayList<>();
        for (String key : Sectors.KEYS) every.add(choice(called(g, key) + " on its Operations page", on(key, ops, false)));
        pageReshapedCaused(g, bench, tab, 49, every);
        // One business of each kind on all five pages, in both views: Operations has no statement.
        List<Choice> pages = new ArrayList<>();
        for (String key : new String[]{plain, Sectors.RETAIL, Sectors.REAL_ESTATE, works, Sectors.FREIGHT}) {
            for (String page : KeptBench.sectorPages()) {
                pages.add(choice(called(g, key) + ", " + page, on(key, page, false)));
                if (!page.equals(ops)) pages.add(choice(called(g, key) + ", " + page + " as a statement", on(key, page, true)));
            }
        }
        pageReshapedCaused(g, bench, tab, 49, pages);
        // Freight's four divisions, each a page of its own.
        List<Choice> divisions = new ArrayList<>();
        for (String division : KeptBench.freightDivisions()) {
            divisions.add(choice("Freight on its " + division + " division", b -> { b.sectorsOpen(Sectors.FREIGHT, ops, false); b.sectorsDivision(division); return null; }));
        }
        divisions.add(choice("Freight on All again", b -> { b.sectorsOpen(Sectors.FREIGHT, ops, false); b.sectorsDivision("All"); return null; }));
        pageReshapedCaused(g, bench, tab, 49, divisions);
        // A fold opened has to add to the page, and closed take it away; a note, every note, the toolbar's two columns.
        // The premise first: the note chosen is one the statement opens on lines this month (on 0.9.19 the builders' revenue,
        // note 1, came down to one named part, which draws no caret, and the fold chosen by "the first note" caused nothing).
        int[] note = {0};
        List<Choice> folds = new ArrayList<>();
        folds.add(choice(possessive(plainName) + " Operations page", on(plain, ops, false)));
        folds.add(new Choice("the fold of every line opened on it", b -> { b.sectorsOpen(plain, ops, false); b.sectorsFold("every", plain, true); return null; }, true));
        folds.add(choice("...and closed", b -> { b.sectorsFold("every", plain, false); return null; }));
        folds.add(choice(possessive(shopsName) + " Operations page", on(Sectors.RETAIL, ops, false)));
        folds.add(new Choice("the foods fold opened on it (the goods one row folds)", b -> { b.sectorsOpen(Sectors.RETAIL, ops, false); b.sectorsFold("foods", Sectors.RETAIL, true); return null; }, true));
        folds.add(choice("...and closed", b -> { b.sectorsFold("foods", Sectors.RETAIL, false); return null; }));
        folds.add(choice(possessive(shopsName) + " Investors page", on(Sectors.RETAIL, "Investors", false)));
        folds.add(new Choice("the order book opened behind ITS SHARE (the Investors page: its ladder stays, the book unfolds under it)", b -> { b.sectorsOpen(Sectors.RETAIL, "Investors", false); b.sectorsShareBook(Sectors.RETAIL, true); return null; }, true));
        folds.add(choice("...and closed", b -> { b.sectorsShareBook(Sectors.RETAIL, false); return null; }));
        folds.add(choice(possessive(plainName) + " The books page as the Statement view", on(plain, books, true)));
        folds.add(new Choice("a note with lines this month opened on it", b -> {
            b.sectorsNote(plain, "income", note[0], true);
            return null;
        }, true, false, b -> {
            b.sectorsOpen(plain, books, true);
            note[0] = b.sectorsNoteOf(plain);
            System.out.println("  the income note that opens on lines now: " + note[0] + " at m" + g.getMonth());
            if (note[0] == 0) return "the income statement has no expandable note this month";
            b.sectorsNote(plain, "income", note[0], false);
            return null;
        }));
        folds.add(choice("...and closed", b -> { b.sectorsNote(plain, "income", note[0], false); return null; }));
        folds.add(new Choice("every note opened", b -> { b.sectorsOpen(plain, books, true); b.sectorsNotes(plain, true); return null; }, true));
        folds.add(choice("...and every note closed", b -> { b.sectorsNotes(plain, false); return null; }));
        folds.add(choice("the change column off", b -> { b.sectorsOpen(plain, books, true); b.sectorsColumns(false, true); return null; }));
        folds.add(choice("...the common-size column off too", b -> { b.sectorsColumns(false, false); return null; }));
        folds.add(choice("...the change column on again", b -> { b.sectorsColumns(true, false); return null; }));
        folds.add(choice("...and both on", b -> { b.sectorsColumns(true, true); return null; }));
        pageReshapedCaused(g, bench, tab, 49, folds);

        sectorsPictures(g, bench, works, worksName);
        sectorsCountUp(g, bench, plain);
        for (String key : heldHere) g.getBusinessInvestment().releaseSector(key);
        sectorsControls();
        sectorsHover(g, bench, plain);
        handOn(g, UX21_SECTORS_HAND_ON, "Sectors");
    }

    /**
     * Section 47: a draw weighs only the buildings it shows weighed (KT2): the list none, opened to its second row or not, a
     * landlord's The month each kind its picture draws (UX25: the picture says what one more would face; before it, none), and its
     * Investors page each of the landlords' buildings once. WHY: a card shows its
     * sector's word, and the one record held the word with every building weighed; since RES3 weighing a home is the housing forecast.
     * And the homes a draw weighs it weighs on one housing forecast (KT3): the Investors page, its statement's every gate, and the
     * Build tab's Homes tiles, each weighed once, one's card open at the foot or not. WHY: each weighing built up to three of its own, and a
     * card was weighed for its investors' line and again for its stat card: 42 a draw of the page and 84 of the cards.
     */
    static void sectorsWeigh(Game g, KeptBench bench, KeptBench.Page list, String ops) throws Exception {
        KeptBench.Page let = fx(() -> bench.sectors("the landlords' Operations page", Sectors.REAL_ESTATE, ops, false));
        KeptBench.Page invest = fx(() -> bench.sectors("the landlords' Investors page", Sectors.REAL_ESTATE, "Investors", false));
        KeptBench.Page gates = fx(() -> bench.sectors("the landlords' Investors page as a statement", Sectors.REAL_ESTATE, "Investors", true));
        List<String> homeCards = fx(() -> {
            List<String> named = new ArrayList<>();
            for (BuildCard.Group group : BuildCard.groups(g, BuildAdvice.HOMES, null)) {
                for (BuildCard.Figures f : group.cards()) {
                    if (f.market() && BuildCard.ownerOf(g, f.template()) == g.getSectors().realEstate()) named.add(f.template().getName());
                }
            }
            return named;
        });
        KeptBench.Page cards = fx(() -> bench.build("Build, " + BuildAdvice.HOMES, BuildAdvice.HOMES, java.util.Map.of()));
        String first = homeCards.isEmpty() ? "House" : homeCards.get(0);
        KeptBench.Page pinned = fx(() -> bench.build("Build, " + BuildAdvice.HOMES + ", an order dialled up, a card and its details open", BuildAdvice.HOMES,
                java.util.Map.of(first, 3L), java.util.Set.of(first)));
        Weighed folded = weighedBy(bench, list, null), opened = weighedBy(bench, list, b -> {
            b.sectorsMore(true);
            return null;
        });
        Weighed operations = weighedBy(bench, let, null), investors = weighedBy(bench, invest, null), everyGate = weighedBy(bench, gates, null);
        int homes = fx(() -> BuildCard.sectorBuildings(g, g.getSectors().realEstate()).size());
        check("a draw of the list weighs no building, folded (" + folded + ") or opened (" + opened + ")", folded.weighings() == 0 && opened.weighings() == 0);
        // UX25: the landlords' The month opens on their picture, and the picture says what one more of each kind it draws would face
        // (SectorView.Works.oneMore, BuildCard.investors()): it weighs each of those kinds once, on one housing forecast (KT3).
        int pictured = fx(() -> {
            int n = 0;
            for (SectorView.Works w : SectorView.of(g, g.getSectors().realEstate()).works()) if (w.template() != null) n++;
            return n;
        });
        check("...and the landlords' The month weighs each kind its picture draws once (UX25: " + operations + " of " + pictured
                + "), where their Investors page weighs each of theirs once (" + investors + " of " + homes + ")",
                pictured > 0 && operations.weighings() == pictured && homes > 0 && investors.weighings() == homes);
        check("a draw of the list builds no housing forecast, the landlords' The month one (UX25: " + operations + "), their Investors page one, and its statement's every gate one ("
                + everyGate + ")", folded.forecasts() == 0 && opened.forecasts() == 0 && operations.forecasts() == 1 && homes > 1
                && investors.forecasts() == 1 && everyGate.forecasts() == 1);
        Weighed plainCards = weighedBy(bench, cards, null), pinnedCards = weighedBy(bench, pinned, null);
        check("the Build tab's " + homeCards.size() + " homes are each weighed once a draw, on one housing forecast (" + plainCards
                + "), with an order dialled up and one's card and details open too (" + pinnedCards + ")", homeCards.size() > 1
                && plainCards.weighings() == homeCards.size() && plainCards.forecasts() == 1
                && pinnedCards.weighings() == homeCards.size() && pinnedCards.forecasts() == 1);
        fx(() -> {
            bench.home(list);
            return null;
        });
    }

    /** The buildings a draw weighs (BuildCard.weighings), and the housing forecasts it builds (HousingMarket.forecasts). */
    record Weighed(long weighings, long forecasts) {
        @Override public String toString() { return weighings + " weighed on " + forecasts; }
    }

    /** What one kept draw of a page weighs, the hand given put on it first. No month is played: the sections after it see main's. */
    static Weighed weighedBy(KeptBench bench, KeptBench.Page page, Hand hand) throws Exception {
        return fx(() -> {
            bench.home(page);
            if (hand != null) hand.on(bench);
            bench.drawKept(page);
            bench.passes();
            long before = BuildCard.weighings, forecasts = HousingMarket.forecasts;
            bench.drawKept(page);
            Weighed weighed = new Weighed(BuildCard.weighings - before, HousingMarket.forecasts - forecasts);
            bench.passes();
            return weighed;
        });
    }

    /** Section 50: IndustryPane, LegBar, HousingPane (REU1) and RefineryPicture retain identity/nine-in-ten shapes, repaint only changed views and equal fresh without same-month repaint. */
    static void sectorsPictures(Game g, KeptBench bench, String works, String worksName) throws Exception {
        System.out.println("\n--- 50: the pictures on a business's page are kept ---");
        // REV-FC2, the second review: the picture needs a counted materials month with works to draw here, not only at section
        // 47 (sectors(), ensureWorks()): on the played city at m1442 the wood products month had stopped counting three
        // sections on, and the page drew none. Caused again where it is read, as section 31 buys the plot it reads.
        System.out.println("  " + fx(() -> ensureWorks(g)));
        final String ops = KeptBench.sectorPages().get(0);
        KeptBench.Page industry = fx(() -> bench.sectors(possessive(worksName) + " Operations page", works, ops, false));
        picturesKept(g, bench, industry, "a materials industry's picture (" + worksName + ")",
                b -> b.industryPane() == null ? List.of() : List.of(b.industryPane()), true);
        KeptBench.Page legs = fx(() -> bench.sectors(possessive(called(g, Sectors.RETAIL)) + " Operations page", Sectors.RETAIL, ops, false));
        picturesKept(g, bench, legs, "the legs' bars (" + called(g, Sectors.RETAIL) + ")", KeptBench::legBars, false);
        // ...and the landlords' homes picture (REU1): one pane across the month, repainted only where the view of the homes moved.
        KeptBench.Page homes = fx(() -> bench.sectors(possessive(called(g, Sectors.REAL_ESTATE)) + " Operations page", Sectors.REAL_ESTATE, ops, false));
        picturesKept(g, bench, homes, "the homes picture (" + called(g, Sectors.REAL_ESTATE) + ")",
                b -> b.housingPane() == null ? List.of() : List.of(b.housingPane()), true);

        // The refinery: a town of its own (RefineryViewCheck's: a refinery with a campus of units, two land wells on fiat sites, played two years).
        Game town = fx(() -> RefineryViewCheck.town("keptcheck-refinery", RefineryViewCheck.WELLS, RefineryViewCheck.CAMPUS));
        fx(() -> quietly(() -> {
            town.simulateMonths(RefineryViewCheck.MONTHS);
            return null;
        }));
        KeptBench refineryBench = fx(() -> new KeptBench(town));
        boolean drawn = fx(() -> RefineryView.of(town).drawn());
        check("the refinery's town has a refinery that runs, so that its picture is drawn (" + drawn + ")", drawn);
        if (!drawn) return;
        fx(() -> {
            refineryBench.clock(false, null);
            return null;
        });
        KeptBench.Page refinery = fx(() -> refineryBench.sectors("the refinery's Operations page", Sectors.REFINING, ops, false));
        picturesKept(town, refineryBench, refinery, "the refinery's picture",
                b -> b.refineryPicture() == null ? List.of() : List.of(b.refineryPicture()), true);
    }

    /** Picture months: find may remove nodes; paints marks view-driven pictures, not retained bar parts. Pair by identity when new legs shift list positions. */
    static void picturesKept(Game g, KeptBench bench, KeptBench.Page page, String what,
                             java.util.function.Function<KeptBench, List<javafx.scene.layout.Pane>> find, boolean paints) throws Exception {
        arrive(bench, page);
        List<javafx.scene.layout.Pane> first = fx(() -> {
            bench.settle();
            return find.apply(bench);
        });
        int parts = fx(() -> {
            int n = 0;
            for (javafx.scene.layout.Pane p : find.apply(bench)) n += KeptBench.partsOf(p).size();
            return n;
        });
        System.out.println("  " + what + ": " + first.size() + " on the page, with " + parts + " parts");
        check(what + " is on the page of this city (" + first.size() + ")", !first.isEmpty());
        if (first.isEmpty()) return;
        int repainted = 0, quiet = 0, differ = 0;
        long nodesKept = 0, nodesHad = 0, kept = 0, had = 0;
        String firstDiffer = null;
        for (int m = 1; m <= PICTURE_MONTHS; m++) {
            Object[] r = fx(() -> {
                java.util.Map<javafx.scene.layout.Pane, Object[]> before = new java.util.IdentityHashMap<>();
                for (javafx.scene.layout.Pane p : find.apply(bench)) before.put(p, new Object[]{KeptBench.painted(p), KeptBench.partsOf(p)});
                month(g);
                bench.drawKept(page);
                bench.passes();
                List<javafx.scene.layout.Pane> now = find.apply(bench);
                int repaints = 0, held = 0;
                long keptShapes = 0, hadShapes = 0;
                for (javafx.scene.layout.Pane p : now) {
                    Object[] was = before.get(p);
                    if (was == null) continue;
                    held++;
                    if (paints && KeptBench.painted(p) != was[0]) repaints++;
                    @SuppressWarnings("unchecked") List<javafx.scene.Node> had2 = (List<javafx.scene.Node>) was[1];
                    java.util.Set<javafx.scene.Node> now2 = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                    now2.addAll(KeptBench.partsOf(p));
                    for (javafx.scene.Node n : had2) if (now2.contains(n)) keptShapes++;
                    hadShapes += had2.size();
                }
                // The same month drawn again: the view is the same, so nothing is painted and no part is made or lost.
                java.util.Map<javafx.scene.layout.Pane, Object[]> landed = new java.util.IdentityHashMap<>();
                for (javafx.scene.layout.Pane p : now) landed.put(p, new Object[]{KeptBench.painted(p), KeptBench.partsOf(p)});
                bench.drawKept(page);
                bench.passes();
                List<javafx.scene.layout.Pane> again = find.apply(bench);
                boolean still = again.equals(now);
                for (javafx.scene.layout.Pane p : again) {
                    Object[] was = landed.get(p);
                    still &= was != null && KeptBench.painted(p) == was[0] && KeptBench.partsOf(p).equals(was[1]);
                }
                String d = againstNewHeld(bench, page, false);
                return new Object[]{held, before.size(), repaints, keptShapes, hadShapes, still, d};
            });
            nodesKept += (int) r[0];
            nodesHad += (int) r[1];
            if ((int) r[2] > 0) repainted++;
            kept += (long) r[3];
            had += (long) r[4];
            if ((boolean) r[5]) quiet++;
            if (r[6] != null) {
                differ++;
                if (firstDiffer == null) firstDiffer = "month " + g.getMonth() + ", " + r[6];
            }
        }
        System.out.printf("  %d months: %d of %d pictures handed back, %d repainted; %d of %d shapes kept across them%n",
                PICTURE_MONTHS, nodesKept, nodesHad, repainted, kept, had);
        if (firstDiffer != null) System.out.println("  first difference: " + firstDiffer);
        check(what + ": each month's redraw hands back nine in ten of the pictures it had, or more (" + nodesKept + " of " + nodesHad + ")",
                nodesKept * 10 >= nodesHad * 9);
        if (paints) check(what + ": a month whose view moved repaints it (" + repainted + " of " + PICTURE_MONTHS + " months did)", repainted > 0);
        check(what + ": each month keeps nine in ten of the parts it had, or more (" + kept + " of " + had + ")", kept * 10 >= had * 9);
        check(what + ": a redraw in the same month paints nothing and makes no part (" + quiet + " of " + PICTURE_MONTHS + ")", quiet == PICTURE_MONTHS);
        check(what + ": the page equals a page built new at every month (" + differ + " differ)", differ == 0);
    }

    /** The page as it stands with no animation finished first, against the same page built new: the first difference, or null. */
    static String againstNewAsIs(KeptBench bench, KeptBench.Page page) throws Exception {
        bench.passes();
        bench.settle();
        List<String> kept = bench.signature();
        bench.showFresh(page);
        bench.settle();
        List<String> fresh = bench.signature();
        bench.restoreKeptPage();
        return firstDifference(kept, fresh);
    }

    /**
     * Whether the figures a Sectors page counts have moved between last month and this: on the list its KEPT and some card's, on a
     * business's page the business's KEPT, the one figure there that counts (countingFigures). FS4: a business's page waited on the
     * list's KEPT as well, which no figure on it reads, and a city whose total is printed a unit above the business's (its "$1.2T" against
     * a "$950.0M") can go a year with it still (BO1-S's moved city, section 51).
     */
    private static boolean figuresMoved(String[][] words, boolean business) {
        if (business) return !words[1][0].equals(words[1][1]);
        boolean cards = false;
        for (int i = 2; i < words.length; i++) cards |= !words[i][0].equals(words[i][1]);
        return !words[0][0].equals(words[0][1]) && cards && (!business || !words[1][0].equals(words[1][1]));
    }

    /** Why no month in twelve moved the figures, by the twelfth month's words: the KEPT watched, last month's and this, and the cards that moved (R1g). */
    private static String stood(String[][] words, boolean business) {
        int moved = 0;
        for (int i = 2; i < words.length; i++) if (!words[i][0].equals(words[i][1])) moved++;
        String[] kept = words[business ? 1 : 0];
        return "no month in twelve moved the figures (the twelfth: " + (business ? "the business's" : "the list's") + " KEPT " + kept[0] + " then "
                + kept[1] + ", " + moved + " of " + (words.length - 2) + " cards moved)";
    }

    /**
     * KS2: the plain business's month made to move while 51 is watched, and what puts it back. Section 51 reads a count-up on a business's
     * figures in a month that moved them, and a business can stand still at the page's tenth of a unit for a year (RB1's path: "no month in
     * twelve moved the figures"). Its property tax is swung every month, the way the player's zone tax row moves it, by SWING_STEPS of the
     * steps its net income is printed in (Money.tightMoney: a tenth of a billion on "$1.2B"), up where the tax allows it and down otherwise,
     * so the figure moves every month and the city's months are not upset (a swing to the far end of the tax was $41B a month on FB6's
     * Construction); the offset it had is put back after.
     */
    static Runnable businessMoving(Game g, KeptBench bench, String key) throws Exception {
        return businessMoving(g, bench, key, false);
    }

    /**
     * The swing on `key`, sized on the list's KEPT when `list` (R1g): the list's view waits on the city's total, printed a unit above any
     * one business's when the city is large, and a swing sized on the business's own steps moved it by a thousandth of its step. Sized on
     * the larger of the two steps, so the business's card moves too.
     */
    static Runnable businessMoving(Game g, KeptBench bench, String key, boolean list) throws Exception {
        Runnable before = afterMonth;
        TaxPolicy p = fx(() -> g.getEconomyManager().getTaxPolicy());
        double offset = fx(() -> p.getPropertyOffset(key)), rate = fx(() -> p.effectivePropertyRate(key));
        boolean[] high = {false};
        // FS4: the swing is sized again at each month it goes up, from the figure as printed then: sized once, a business that grew
        // past a unit ("$950.0M" to "$1.0B") was swung by a thousandth of its new step, and no month in twelve moved it (BO1-S).
        Runnable swing = () -> {
            high[0] = !high[0];
            g.setZoneTax(key, Zoning.Tax.PROPERTY, high[0] ? swungOffset(g, bench, key, offset, list) : offset);
        };
        String bills = fx(() -> {
            Sector s = g.getSectors().byKey(key);
            double was = g.getEconomyManager().getPropertyTaxFor(s);
            swing.run();
            return Money.money(was) + " and " + Money.money(g.getEconomyManager().getPropertyTaxFor(s));
        });
        System.out.printf("  %s's property tax swung every month between %.3f%% and %.3f%% a year (%d of %s printed steps, %s at the start, sized again each month): a bill of %s a month%n",
                key, rate * 100, fx(() -> p.effectivePropertyRate(key)) * 100, SWING_STEPS, list ? "the list's KEPT's or its net income's, the larger" : "its net income's",
                Money.money(fx(() -> swingStep(bench, key, list))), bills);
        afterMonth = () -> {
            if (before != null) before.run();
            swing.run();
        };
        return () -> {
            afterMonth = before;
            g.setZoneTax(key, Zoning.Tax.PROPERTY, offset);
        };
    }

    /**
     * The property offset that moves a business's net income by SWING_STEPS of the steps it is printed in this month, from the offset it
     * has (KS2): up where the tax allows it and down otherwise. The bill is the assessed value at the annual rate over the year's months
     * (TaxPolicy.effectiveMonthlyPropertyRate). Read with the business at `offset`, the swing's low month.
     */
    static double swungOffset(Game g, KeptBench bench, String key, double offset, boolean list) {
        TaxPolicy p = g.getEconomyManager().getTaxPolicy();
        double rate = p.effectivePropertyRate(key);
        double step = swingStep(bench, key, list);
        double assessed = g.getEconomyManager().getAssessedValue(g.getSectors().byKey(key));
        double points = assessed > 0 ? SWING_STEPS * step * TreasuryFund.YEAR_MONTHS / assessed : TaxPolicy.MAX_PROPERTY_TAX;
        double to = rate + points <= TaxPolicy.MAX_PROPERTY_TAX ? rate + points
                : rate - points >= 0 ? rate - points : rate < TaxPolicy.MAX_PROPERTY_TAX / 2 ? TaxPolicy.MAX_PROPERTY_TAX : 0;
        return offset + to - rate;
    }

    /** The step the swing is sized on: the business's net income's printed step, or the list's KEPT's when that is the larger and `list` (R1g). */
    static double swingStep(KeptBench bench, String key, boolean list) {
        String[][] words = bench.sectorsWords(key);
        double own = printedStep(words[1][1]);
        return list ? Math.max(own, printedStep(words[0][1])) : own;
    }

    /** The business the list's view swings (R1g): the largest by assessed value, any business, so a swing of the list's steps is the fewest points of its tax. */
    static String listMover(Game g) {
        String mover = null;
        double largest = -1;
        for (Sector s : g.getSectors().all()) {
            double assessed = g.getEconomyManager().getAssessedValue(s);
            if (assessed > largest) {
                mover = s.key();
                largest = assessed;
            }
        }
        return mover;
    }

    /** How many of its printed steps the swing moves the business's net income by each month (KS2): past a rounding with room to spare. */
    static final int SWING_STEPS = 3;

    /** The step a figure is printed in, in the model's thousands: its unit's tenth ("$1.2B" moves in tenths of a billion), a thousand on "$418k", a dollar below. */
    static double printedStep(String words) {
        // (The unit is the letter after the figure's last digit: a currency may write its sign after the number.)
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("[0-9]([QTBMk])").matcher(words);
        char unit = ' ';
        while (m.find()) unit = m.group(1).charAt(0);
        double dollars = switch (unit) {
            case 'Q' -> 1e14;
            case 'T' -> 1e11;
            case 'B' -> 1e8;
            case 'M' -> 1e5;
            case 'k' -> 1e3;
            default -> 1;
        };
        return dollars / 1_000;
    }

    /** The figures on a Sectors page that count up: the KEPT, and on the list every card's net income. */
    private static List<javafx.scene.control.Label> countingFigures(KeptBench bench, String key) {
        List<javafx.scene.control.Label> out = new ArrayList<>();
        out.add(bench.sectorsKept());
        if (key == null) out.addAll(bench.sectorsCardFigures());
        return out;
    }

    /**
     * One clock speed of section 51 on one page (`key` null for the list): the page is shown, a month lands and it is shown again; a count
     * starts on each figure that moved exactly where `expect` says, the waterfall grows and the ring sweeps then and not otherwise, and
     * every figure reads this month's words (at once where nothing counts, after the counts where they do). Null, or what was wrong.
     */
    static String countRung(Game g, KeptBench bench, String key, String page, int at, boolean paused, boolean expect) throws Exception {
        bench.clock(!paused, null);
        bench.speed(at);
        bench.sectorsOpen(key, page, false);
        bench.showSectors();
        bench.finishPageAnimations();
        bench.passes();
        List<Animation> before = new ArrayList<>();
        for (javafx.scene.control.Label l : countingFigures(bench, key)) before.add(KeptBench.countOf(l));
        Animation fallBefore = bench.fallGrowth(), sweepBefore = bench.ringSweep();
        if (!landUntil(g, () -> figuresMoved(bench.sectorsWords(key), key != null))) return stood(bench.sectorsWords(key), key != null);
        bench.showSectors();
        bench.passes();
        String[][] words = bench.sectorsWords(key);
        List<javafx.scene.control.Label> figures = countingFigures(bench, key);
        if (figures.size() != before.size() || figures.contains(null)) return "the page has no figure to count";
        StringBuilder bad = new StringBuilder();
        int cardsMoved = 0, cardsStarted = 0, cardsWrong = 0;
        for (int i = 0; i < figures.size(); i++) {
            javafx.scene.control.Label figure = figures.get(i);
            boolean started = KeptBench.countOf(figure) != before.get(i) && KeptBench.counting(figure);
            if (i == 0) {
                if (started != expect) bad.append(expect ? "KEPT did not count" : "KEPT counted").append("; ");
            } else {
                String[] w = words[1 + i];
                if (!w[0].equals(w[1])) cardsMoved++;
                if (started) {
                    cardsStarted++;
                    if (w[0].equals(w[1])) cardsWrong++;
                }
            }
            if (!expect && !figure.getText().equals(i == 0 ? words[key == null ? 0 : 1][1] : words[1 + i][1])) {
                bad.append("a figure reads \"").append(figure.getText()).append("\" at once, not this month's; ");
            }
        }
        // UX21 S4a: the list's rows hold no counting figure (its cards, with the net income they counted, are gone): the KEPT cell is the one count-up left on it,
        // so a card is asked to count only where the page has a card (countingFigures finds none on the rows).
        if (key == null && figures.size() > 1) {
            if (expect && cardsStarted == 0) bad.append("no card counted; ");
            if (!expect && cardsStarted > 0) bad.append(cardsStarted).append(" cards counted; ");
            if (cardsWrong > 0) bad.append(cardsWrong).append(" cards counted a figure that did not move; ");
        }
        if (bench.hasFall()) {
            Animation fall = bench.fallGrowth();
            boolean grows = fall != fallBefore && fall != null && fall.getStatus() != Animation.Status.STOPPED;
            if (grows != expect) bad.append(expect ? "the waterfall did not grow" : "the waterfall grew").append("; ");
        }
        if (key != null && page.equals(KeptBench.sectorPages().get(0)) && bench.hasRing()) {
            Animation sweep = bench.ringSweep();
            boolean sweeps = sweep != sweepBefore && sweep != null && sweep.getStatus() != Animation.Status.STOPPED;
            if (sweeps != expect) bad.append(expect ? "the ring did not sweep" : "the ring swept").append("; ");
        }
        if (!expect) {
            // Nothing counts, so the page is already the page a month's figures draw: equal to a page built new, with no animation finished first.
            KeptBench.Page p = bench.sectors("the page", key, page, false);
            String d = againstNewAsIs(bench, p);
            if (d != null) bad.append("not the page built new: ").append(d.replace('\n', ' ')).append("; ");
        } else {
            bench.finishPageAnimations();
            bench.passes();
            for (int i = 0; i < figures.size(); i++) {
                String reads = figures.get(i).getText(), want = i == 0 ? words[key == null ? 0 : 1][1] : words[1 + i][1];
                if (!reads.equals(want)) bad.append("a figure reads \"").append(reads).append("\" after its count, not \"").append(want).append("\"; ");
            }
        }
        return bad.length() == 0 ? null : "at " + (paused ? "a paused clock" : KeptBench.speedLadder()[at] + "x") + " on " + (key == null ? "the list" : page) + ": " + bad;
    }

    /** Section 51: Sectors counts/waterfall/ring at each clock rung and paused obey COUNT_UP_TOP, stop past it and read current words; businessMoving (KS2) causes movement. */
    static void sectorsCountUp(Game g, KeptBench bench, String plain) throws Exception {
        System.out.println("\n--- 51: the count-up only at 1x-10x (Sectors) ---");
        double[] ladder = KeptBench.speedLadder();
        double top = KeptBench.countUpTop();
        int countingRungs = 0;
        for (double speed : ladder) if (speed <= top) countingRungs++;
        System.out.printf("  the ladder has %d rungs, %d of them at or under COUNT_UP_TOP (%.0fx)%n", ladder.length, countingRungs, top);
        String[][] views = {{null, "Operations", "the list's KEPT strip and its rows'"}, {plain, KeptBench.sectorPages().get(1), "a business's KEPT and The books Picture's cash waterfall (UX21 S5b: the Income page's waterfall went into it)"},
                {plain, "Operations", "a business's KEPT and the Operations page's ring"}};
        String mover = fx(() -> listMover(g));
        for (String[] view : views) {
            Runnable back = businessMoving(g, bench, view[0] == null ? mover : plain, view[0] == null);
            StringBuilder wrong = new StringBuilder();
            fx(() -> {
                bench.forgetSectors();
                return null;
            });
            for (int rung = 0; rung <= ladder.length; rung++) {
                // The last pass is the clock stopped, at the top rung: a month stepped by hand counts at any speed.
                boolean paused = rung == ladder.length;
                int at = paused ? ladder.length - 1 : rung;
                boolean expect = paused || ladder[at] <= top;
                String result = fx(() -> countRung(g, bench, view[0], view[1], at, paused, expect));
                check(view[2] + ": count-up and waterfall at rung " + rung, result == null);
                if (result != null) wrong.append(wrong.length() == 0 ? "" : "; ").append(result);
            }
            if (wrong.length() > 0) System.out.println("  " + view[2] + ": " + wrong);

            // A count running when the clock has been sped past the top: the next month sets the figures at once and stops it.
            String stopped = fx(() -> {
                int slow = 0;
                while (ladder[slow] > top) slow++;
                bench.clock(true, null);
                bench.speed(slow);
                bench.sectorsOpen(view[0], view[1], false);
                bench.showSectors();
                bench.finishPageAnimations();
                bench.passes();
                if (!landUntil(g, () -> figuresMoved(bench.sectorsWords(view[0]), view[0] != null))) return stood(bench.sectorsWords(view[0]), view[0] != null);
                bench.showSectors();
                bench.passes();
                List<javafx.scene.control.Label> figures = countingFigures(bench, view[0]);
                if (figures.contains(null) || !KeptBench.counting(figures.get(0))) return "no count-up was running to stop";
                List<Animation> running = new ArrayList<>();
                for (javafx.scene.control.Label l : figures) running.add(KeptBench.countOf(l));
                Animation fall = bench.fallGrowth(), sweep = bench.ringSweep();
                bench.speed(ladder.length - 1);
                if (!landUntil(g, () -> figuresMoved(bench.sectorsWords(view[0]), view[0] != null))) return stood(bench.sectorsWords(view[0]), view[0] != null);
                bench.showSectors();
                bench.passes();
                String[][] words = bench.sectorsWords(view[0]);
                for (int i = 0; i < figures.size(); i++) {
                    Animation a = running.get(i);
                    if (a != null && a.getStatus() != Animation.Status.STOPPED) return "a count-up is still " + a.getStatus() + " on a figure";
                    String want = i == 0 ? words[view[0] == null ? 0 : 1][1] : words[1 + i][1];
                    if (!figures.get(i).getText().equals(want)) return "a figure reads \"" + figures.get(i).getText() + "\", not \"" + want + "\"";
                }
                if (fall != null && fall.getStatus() != Animation.Status.STOPPED) return "the waterfall's growth is " + fall.getStatus();
                if (sweep != null && sweep.getStatus() != Animation.Status.STOPPED) return "the ring's sweep is " + sweep.getStatus();
                String d = againstNewAsIs(bench, bench.sectors("the page", view[0], view[1], false));
                return d == null ? null : "the page is not the page built new: " + d.replace('\n', ' ');
            });
            if (stopped != null) System.out.println("  " + view[2] + ": " + stopped);
            check("a count running when a month lands past COUNT_UP_TOP is stopped on " + view[2] + ", and each figure is the month's", stopped == null);
            fx(() -> {
                back.run();
                return null;
            });
        }
    }

    /** The oil reserve's city: OilViewCheck's sea town (a platform with its wells, two land wells, a Strategic Reserve with FILL ordered), its fixture's report lines kept off this output. */
    static Game seaTown() throws Exception {
        PrintStream[] was = {OilViewCheck.out, WellCheck.out, WellCheck.quiet, OilCheck.out, OilCheck.quiet, MiningCheck.out};
        OilViewCheck.out = QUIET;
        WellCheck.out = QUIET;
        WellCheck.quiet = QUIET;
        OilCheck.out = QUIET;
        OilCheck.quiet = QUIET;
        MiningCheck.out = QUIET;
        try {
            return fx(OilViewCheck::seaTown);
        } finally {
            OilViewCheck.out = was[0];
            WellCheck.out = was[1];
            WellCheck.quiet = was[2];
            OilCheck.out = was[3];
            OilCheck.quiet = was[4];
            MiningCheck.out = was[5];
        }
    }

    /** Section 53: real sea-town oil FILL/RELEASE dials retain held node/thumb/reading/ladder, commit on release, follow external changes and equal fresh. */
    static void sectorsControls() throws Exception {
        System.out.println("\n--- 53: a control keeps the player's hand (the oil reserve's dials) ---");
        Game sea = seaTown();
        check("the sea town has a Strategic Reserve with oil in it, to draw its two dials (" + (sea == null ? "no town" : sea.getReserve().getTonnes() + " t") + ")",
                sea != null && sea.getReserve().getTonnes() > 0);
        if (sea == null) return;
        KeptBench seaBench = fx(() -> new KeptBench(sea));
        fx(() -> {
            seaBench.clock(false, null);
            return null;
        });
        final String ops = KeptBench.sectorPages().get(0);
        KeptBench.Page oil = fx(() -> seaBench.sectors("the oil industry's Operations page", Sectors.OIL, ops, false));
        int dials = fx(() -> {
            seaBench.home(oil);
            seaBench.showSectors();
            seaBench.passes();
            return seaBench.sliders().size();
        });
        check("the oil industry's page has the reserve's two dials to hold (" + dials + " sliders)", dials >= 2);
        if (dials < 2) return;
        dial(sea, seaBench, oil, 0, "FILL", "reserveFill", RefineryView::tonnes);
        dial(sea, seaBench, oil, 1, "RELEASE", "reserveRelease", t -> RefineryView.tonnes(t) + " a month");
    }

    /** One of the reserve's dials (the `which`th slider on the page), pressed, held across a month, released, and set outside a draw. */
    static void dial(Game sea, KeptBench bench, KeptBench.Page page, int which, String name, String key,
                     java.util.function.DoubleFunction<String> words) throws Exception {
        Object[] r = fx(() -> {
            bench.showSectors();
            bench.passes();
            javafx.scene.control.Slider bar = bench.sliders().get(which);
            double step = bar.getBlockIncrement();
            double snapped = bar.getMin() + Math.round((bar.getValue() - bar.getMin()) / step) * step;
            double thumb = snapped + 2 * step <= bar.getMax() + 1e-9 ? snapped + 2 * step : snapped - 2 * step;
            String before = KeptBench.readingOf(bar).getText();
            // (a) pressed, dragged two steps, a month lands.
            KeptBench.press(bar);
            boolean heldPressed = KeptBench.held(bar);
            bar.setValueChanging(true);
            bar.setValue(thumb);
            String dragged = KeptBench.readingOf(bar).getText();
            month(sea);
            bench.showSectors();
            bench.passes();
            boolean sameBar = bench.sliders().size() > which && bench.sliders().get(which) == bar;
            String kept = KeptBench.readingOf(bar).getText();
            double shown = KeptBench.shownBy(bar);
            boolean heldStill = KeptBench.held(bar);
            double valueNow = bar.getValue();
            double stagedMid = bench.staged(key);
            Object[] a = {heldPressed, sameBar, valueNow, thumb, kept, dragged, before, shown, heldStill, stagedMid, words.apply(thumb)};
            // (b) released: the thumb is staged, the screen redrawn, the page the page built new.
            bar.setValueChanging(false);
            KeptBench.release(bar);
            bench.passes();
            double staged = bench.staged(key);
            boolean heldAfter = KeptBench.held(bar);
            boolean same = bench.sliders().size() > which && bench.sliders().get(which) == bar;
            String differs = againstNew(bench, page);
            Object[] b = {heldAfter, staged, same, differs};
            // (c) several kept months, then a value set outside any draw: the reading of the latest draw follows.
            for (int i = 0; i < 4; i++) {
                month(sea);
                bench.showSectors();
                bench.passes();
            }
            javafx.scene.control.Slider later = bench.sliders().get(which);
            double other = thumb - 2 * step >= bar.getMin() - 1e-9 ? thumb - 2 * step : thumb + 2 * step;
            later.setValue(other);
            Object[] c = {later == bar, KeptBench.readingOf(later).getText(), words.apply(other)};
            bench.unstage(key);
            bench.showSectors();
            bench.passes();
            return new Object[]{a, b, c, bench.staged(key)};
        });
        Object[] a = (Object[]) r[0], b = (Object[]) r[1], c = (Object[]) r[2];
        System.out.printf("  %s dragged two steps: reading \"%s\" -> \"%s\"; a month later \"%s\", the ladder shows %.4f for a thumb at %.4f%n",
                name, a[6], a[5], a[4], (double) a[7], (double) a[3]);
        check(name + ": a slider pressed is held", (boolean) a[0]);
        check(name + ": a month landing on a held slider leaves the same slider node, still held", (boolean) a[1] && (boolean) a[8]);
        check(name + ": ...its value still the thumb's (" + a[2] + ")", Math.abs((double) a[2] - (double) a[3]) < 1e-9);
        check(name + ": ...the reading the thumb's words (\"" + a[4] + "\", not the staged \"" + a[6] + "\")", a[4].equals(a[10]) && !a[4].equals(a[6]));
        check(name + ": ...Ladder.shown() the thumb's value, not the staged one", Math.abs((double) a[7] - (double) a[3]) < 1e-9);
        check(name + ": ...and nothing is staged before the release", Double.isNaN((double) a[9]));
        check(name + ": a slider released is not held", !(boolean) b[0]);
        check(name + ": ...the dial is staged at the thumb (" + b[1] + ")", Math.abs((double) b[1] - (double) a[3]) < 1e-9);
        check(name + ": ...and the page is the same slider, kept, equal to a page built new", (boolean) b[2] && b[3] == null);
        if (b[3] != null) System.out.println("  " + b[3]);
        check(name + ": after several kept months the one slider node still carries the dial", (boolean) c[0]);
        check(name + ": a value set outside any draw updates the reading of the latest draw (\"" + c[1] + "\", a thumb at it reads \"" + c[2] + "\")",
                c[1].equals(c[2]));
        check(name + ": the dial is unstaged at the end of the section", Double.isNaN((double) r[3]));
    }

    /** Section 54: the hover. A list card, a door and the crumb under a still pointer keep their hover look (the crumb's tooltip) across a kept redraw, and lose it when the pointer goes. */
    static void sectorsHover(Game g, KeptBench bench, String plain) throws Exception {
        System.out.println("\n--- 54: the hover is kept (Sectors) ---");
        java.util.Map<String, Boolean> found = new java.util.LinkedHashMap<>();
        final String ops = KeptBench.sectorPages().get(0);
        KeptBench.Page list = fx(bench::sectors);
        arrive(bench, list);
        hoverLine(found, "the Sectors list", "sectorCard", fx(() -> bench.hoverKept("sectorCard", bench::showSectors)));
        KeptBench.Page business = fx(() -> bench.sectors(possessive(called(g, plain)) + " Operations page", plain, ops, false));
        arrive(bench, business);
        hoverLine(found, possessive(called(g, plain)) + " page", "crumb", fx(() -> bench.hoverCrumb(bench::showSectors)));
        // The door in the panel's form (UX10): the wide page's was the one to Investors, which its tab alone opens now.
        fx(() -> { bench.narrow(true); bench.showSectors(); return null; });
        try {
            arrive(bench, business);
            hoverLine(found, possessive(called(g, plain)) + " page in the panel", "door", fx(() -> bench.hoverKept("door", bench::showSectors)));
        } finally {
            fx(() -> { bench.narrow(false); bench.showSectors(); return null; });
        }
        for (String kind : List.of("sectorCard", "door", "crumb")) {
            check("a " + kind + " was found on a Sectors page of this city, to put the pointer on",
                    found.getOrDefault(kind, false));
        }
    }

    /* =====================================================================
       THE MONEY SCREENS (KP5), sections 55 to 68: the Bank tab, the Finances tab and the city's fund, each page drawn kept from the
       screen's pool and built new from an empty one - kept, shown as a page built new shows it, kept right through what reshapes
       it - then the pictures on them, the count-up the clock allows, the boxes a player types in, the hover, and what it costs.
       ===================================================================== */

    /** The Bank tab's pages that have two views, a Picture and a Statement: Its books (UX22; Profit and Balance sheet had a Summary and a Statement each). */
    private static boolean twoViews(String page) {
        return page.equals("Its books");
    }

    /**
     * The old pages that are parts of Its books (UX22) have their folds in its Statement view (wide): a check that opens one opens the page in
     * that view. The name is the part's, and the page is Its books whichever it is.
     */
    private static boolean onStatement(String page) {
        return page.equals("Profit") || page.equals("Balance sheet") || page.equals("Capital & owners");
    }

    /** The hand that opens a Bank page, in a view (the Overview when `page` is null). */
    static Hand bankOn(String page, boolean statement) {
        return b -> {
            b.bankOpen(page == null ? null : "pages", page, statement);
            return null;
        };
    }

    /** What the Bank's folds hold, by page: the fold's key, then the lines a player opens inside it (each a key the page's own bookLine opens by). */
    static final String[][] BANK_FOLDS = {
            {"Profit", "profit:statement", "Interest earned", "Fees", "Provisions for loans expected to go bad", "The trading desk", "Staff and branches"},
            {"Balance sheet", "sheet:statement", "sheet:BUSINESS_LOANS", "sheet:INTERIM", "Preferred shares (the city)", "Paid-in capital", "Retained earnings"},
            {"Lending", "lending:tables"}, {"Lending", "lending:bonds"}, {"Funding", "funding:lines"},
            {"Capital & owners", "capital:lines"}};

    /** Sections 55 to 57: the Bank tab kept. */
    static void bank(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== The Bank tab (KP5) ===");
        // The clock paused: a month stepped by hand counts up at any speed, so the pages are drawn with their pops and the gauge's growth running
        // (and finished where a signature is read), the harder case for a page kept.
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        // (UX22) Profit and Balance sheet are the one page Its books: its Picture, and its Statement, which holds both statements.
        final String profit = "Its books";
        KeptBench.Page overview = fx(bench::bank);
        KeptBench.Page profitSummary = fx(() -> bench.bank("the Bank's Its books page", "pages", profit, false));
        KeptBench.Page profitStatement = fx(() -> bench.bank("the Bank's Its books page as a statement", "pages", profit, true));
        pageKeptCaused(g, bench, overview, 55);
        pageKeptCaused(g, bench, profitSummary, 55);
        for (KeptBench.Page p : List.of(overview, profitSummary, profitStatement)) {
            arrive(bench, p);
            pageShows(g, bench, p, 56);
        }

        // 57: what reshapes the Bank tab.
        KeptBench.Page tab = fx(bench::bank);
        List<Choice> pages = new ArrayList<>();
        pages.add(choice("the Overview", bankOn(null, false)));
        for (String p : KeptBench.bankPages()) {
            pages.add(choice(p + (twoViews(p) ? ", the Summary view" : ""), bankOn(p, false)));
            if (twoViews(p)) pages.add(choice(p + ", the Statement view", bankOn(p, true)));
        }
        pages.add(choice("the Overview again", bankOn(null, false)));
        pageReshapedCaused(g, bench, tab, 57, pages);

        // A fold opened has to add to the page, and a line opened inside it; both closed take them away.
        List<Choice> folds = new ArrayList<>();
        for (String[] row : BANK_FOLDS) {
            String page = row[0], fold = row[1];
            folds.add(choice(page + " page", bankOn(page, onStatement(page))));
            // (The Lending page's fold of the businesses' bonds it holds is empty in a bank that holds none: it adds nothing there, and is opened all the same.)
            folds.add(new Choice(page + ": the fold " + fold + " opened", b -> { b.bankLine(fold, true); return null; }, !fold.equals("lending:bonds")));
            if (row.length > 2) {
                // A statement line's detail is built hidden and shown when the line opens: no node is added, one is shown.
                folds.add(choice(page + ": every line inside it opened (the page changes)", changing(tab, b -> {
                    for (int i = 2; i < row.length; i++) b.bankLine(row[i], true);
                    return null;
                })));
                folds.add(choice(page + ": every line closed", b -> {
                    for (int i = 2; i < row.length; i++) b.bankLine(row[i], false);
                    return null;
                }));
            }
            folds.add(choice(page + ": the fold " + fold + " closed", b -> { b.bankLine(fold, false); return null; }));
        }
        pageReshapedCaused(g, bench, tab, 57, folds);

        // The waterfall's year, on and off; the statement view's two columns, off and on.
        List<Choice> views = new ArrayList<>();
        views.add(choice("Its books page", bankOn(profit, false)));
        views.add(choice("the waterfall on the last twelve months", b -> { b.bankYear(true); return null; }));
        views.add(choice("the waterfall on this month again", b -> { b.bankYear(false); return null; }));
        views.add(choice("the Its books statement", bankOn(profit, true)));
        views.add(choice("the change column off", b -> { b.sectorsColumns(false, true); return null; }));
        views.add(choice("...the common-size column off too", b -> { b.sectorsColumns(false, false); return null; }));
        views.add(choice("...both on again", b -> { b.sectorsColumns(true, true); return null; }));
        // (The Balance sheet statement's two column toggles are the Its books statement's: the sheet is its second statement, on the same toolbar state.)
        pageReshapedCaused(g, bench, tab, 57, views);
        // Foreign money in the bank (the Funding page's alert and its part of the bar): its hot money is rebuilt each month from the capital flows
        // (Bank.setForeignDeposits), so it is put there by hand, the page drawn kept and built new, and the month after, without. Printed, not asserted: in a
        // city of two thousand months the two pages differ in one hidden, empty label of the bar (13 px against 0), which nobody sees.
        String foreignSays = fx(() -> {
            bench.home(tab);
            bench.bankOpen("pages", "Funding", false);
            bench.drawKept(tab);
            bench.passes();
            g.getBank().setForeignDeposits(Math.max(1000, g.getBank().exposure() / 10));
            bench.drawKept(tab);
            String with = againstNew(bench, tab);
            month(g);
            bench.drawKept(tab);
            String after = againstNew(bench, tab);
            return "foreign money in the bank: the page drawn kept and built new " + (with == null ? "the same" : "apart (" + with.split("\n")[0] + ")")
                    + "; a month later " + (after == null ? "the same" : "apart (" + after.split("\n")[0] + ")");
        });
        System.out.println("  " + foreignSays);
        System.out.println("  not reached by a fixture, drawn by the same code as the pages around them: the Bank's rescue and the preferred offer (its action cards: they need a failed bank), a city with no bank (no branch standing)");
        bankPicks(g, bench);
        fx(() -> {
            KeptBench.Page lending = bench.bank("Lending comparison lifetime", "pages", "Lending", false);
            bench.bankOpen("pages", "Lending", false);
            bench.bankLine("lending:tables", true);
            bench.drawKept(lending);
            return null;
        });
        comparisonsReleased(bench, true);
    }

    /**
     * A hand that has to change the page (the premise of a line opened that adds no node: a statement line's detail is built hidden and
     * shown): the page drawn before and after, and the choice refused as made if the two are the same.
     */
    static Hand changing(KeptBench.Page page, Hand hand) {
        return b -> {
            b.drawKept(page);
            b.passes();
            b.settle();
            List<String> before = b.signature();
            String refused = hand.on(b);
            if (refused != null) return refused;
            b.drawKept(page);
            b.passes();
            b.settle();
            return before.equals(b.signature()) ? "the choice changed nothing on the page" : null;
        };
    }

    /** Section 57: Bank Overview/open Profit have asserted scrolling room; picking same scope resets scroll to top, while another page/view opens its own scroller there. */
    static void bankPicks(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 57: a chip picked lands at the top of its page ---");
        KeptBench.Page overview = fx(bench::bank);
        KeptBench.Page profit = fx(() -> bench.bank("the Bank's Its books page", "pages", "Its books", false));
        for (KeptBench.Page page : List.of(overview, profit)) {
            final String chip = page == overview ? "Overview" : "Its books";
            Object[] r = fx(() -> {
                bench.home(page);
                if (page == profit) bench.bankLine("profit:statement", true);
                bench.showBank();
                bench.passes();
                bench.settle();
                javafx.scene.control.ScrollPane sp = bench.pageScroller();
                if (sp == null) return null;
                double room = sp.getContent().getLayoutBounds().getHeight() - sp.getViewportBounds().getHeight();
                sp.setVvalue(.6);
                bench.passes();
                double put = sp.getVvalue();
                // A month lands: the kept scroller stays where the player left it.
                month(g);
                bench.showBank();
                bench.passes();
                // (The scroller keeps the pixel it is at when the content grows or shrinks by a card, so its fraction moves: a reset would be 0.)
                boolean stayed = bench.pageScroller() == sp && sp.getVvalue() > 0;
                double later = bench.pageScroller() == null ? Double.NaN : bench.pageScroller().getVvalue();
                // The page's own chip, picked.
                bench.bankPick(chip);
                bench.passes();
                boolean ownSame = bench.pageScroller() == sp;
                double ownAt = sp.getVvalue();
                String ownDiffers = againstNew(bench, page);
                return new Object[]{room, put, stayed, ownSame, ownAt, ownDiffers, later};
            });
            if (r == null) {
                check("the Bank's " + page.name() + " has a scroller", false);
                continue;
            }
            System.out.printf("  %s: %.0f px to scroll; scrolled to %.6f; a month later it stayed: %s (at %.6f); its own chip: %.2f (the same scroller: %s)%n",
                    page.name(), r[0], r[1], r[2], r[6], r[4], r[3]);
            check(page.name() + " is longer than its window (" + String.format("%.0f", (double) r[0]) + " px to scroll), and its scroller took the player's value (" + r[1] + ")",
                    (double) r[0] > 0 && (double) r[1] > 0);
            check("...a month landing leaves the kept scroller where the player left it", (boolean) r[2]);
            check("...its own chip picked leaves the same scroller (the page is kept) at the top (" + r[4] + ")", (boolean) r[3] && (double) r[4] == 0);
            check("...and the page is equal to a page built new", r[5] == null);
            if (r[5] != null) System.out.println("  " + r[5]);
        }
        // The Overview's chip from a scrolled Profit page, and the switch to the other view from a scrolled page: each another scope.
        Object[] s = fx(() -> {
            bench.home(profit);
            bench.bankLine("profit:statement", true);
            bench.showBank();
            bench.passes();
            bench.pageScroller().setVvalue(.6);
            bench.bankPick("Overview");
            bench.passes();
            double overviewAt = bench.pageScroller().getVvalue();
            bench.bankPick("Its books");
            bench.passes();
            bench.pageScroller().setVvalue(.6);
            bench.bankPickView(true);
            bench.passes();
            double statementAt = bench.pageScroller().getVvalue();
            bench.pageScroller().setVvalue(.6);
            bench.bankPickView(false);
            bench.passes();
            double summaryAt = bench.pageScroller().getVvalue();
            bench.home(profit);
            return new Object[]{overviewAt, statementAt, summaryAt};
        });
        check("the Overview's chip picked from a scrolled Profit page lands at its top (" + s[0] + ")", (double) s[0] == 0);
        check("the Statement view picked from a scrolled page lands at its top (" + s[1] + ")", (double) s[1] == 0);
        check("...and the Summary view picked again, scrolled, at its top (" + s[2] + ")", (double) s[2] == 0);
    }

    /* ----- The Bank's choice and the central bank (CBK1) ----- */

/** What the harness calls one of the central bank's pages: its Overview, or "the central bank's Income statement page". */
    static String centralName(String page) {
        return page.equals(KeptBench.centralPages().get(0)) ? "the central bank's " + page : "the central bank's " + page + " page";
    }

    /** The hand that puts the Bank tab on its bond market (the switch's third place; the choice of the two banks until UX22). */
    static Hand bankBondsOn() {
        return b -> {
            b.bankBonds();
            return null;
        };
    }

    /** The hand that puts the Bank tab on one page of the central bank. */
    static Hand centralOn(String page) {
        return b -> {
            b.centralOpen(page);
            return null;
        };
    }

    /** Sections 104 to 106: the Bank tab's choice of its two banks, and the central bank's pages, kept (CBK1). */
    static void central(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== The Bank's choice and the central bank (CBK1) ===");
        // The clock paused, as the Bank's sections have it: a month stepped by hand counts up at any speed, the harder case for a page kept.
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        List<String> chips = KeptBench.centralPages();
        final String home = chips.get(0);
        KeptBench.Page choicePage = fx(() -> bench.central("the Bank's bond market", null));
        KeptBench.Page overview = fx(() -> bench.central(centralName(home), home));
        pageKeptCaused(g, bench, choicePage, 104);
        pageKeptCaused(g, bench, overview, 104);

        // 105: the choice and each of its pages, the kept page against a page built new, and its pixels.
        List<KeptBench.Page> pages = new ArrayList<>();
        pages.add(choicePage);
        for (String chip : chips) pages.add(chip.equals(home) ? overview : fx(() -> bench.central(centralName(chip), chip)));
        for (KeptBench.Page p : pages) {
            arrive(bench, p);
            pageShows(g, bench, p, 105);
        }

        // 106: what reshapes the Bank tab's two sides: the choice, each page of the central bank in turn, the commercial bank's Overview, the choice again.
        KeptBench.Page tab = fx(() -> bench.central("the Bank tab's two sides", null));
        List<Choice> sides = new ArrayList<>();
        sides.add(choice("the bond market", bankBondsOn()));
        for (String chip : chips) sides.add(choice(centralName(chip), centralOn(chip)));
        sides.add(choice("the commercial bank's Overview", bankOn(null, false)));
        sides.add(choice("the bond market again", bankBondsOn()));
        pageReshapedCaused(g, bench, tab, 106, sides);
        centralPicks(g, bench);
    }

    /**
     * Section 106: a chip of the central bank picked lands at the top of its page, as the commercial bank's does (bankPicks): the page's own chip
     * keeps its scroller and puts it at the top, a month leaves it where the player left it, and the chip of another page, the way back to a page
     * left scrolled, the choice and the way in from the choice each land at the top.
     */
    static void centralPicks(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 106: a chip of the central bank picked lands at the top of its page ---");
        bankOfferViewportProof();
        List<String> chips = KeptBench.centralPages();
        // The pages longer than the bench's window in this city, as measured (UX12: a list typed here was of the nine pages as they were laid out).
        List<String> longer = new ArrayList<>();
        for (String chip : chips) {
            KeptBench.Page page = fx(() -> bench.central(centralName(chip), chip));
            Object[] r = fx(() -> {
                bench.home(page);
                bench.showBank();
                bench.passes();
                bench.settle();
                javafx.scene.control.ScrollPane sp = bench.pageScroller();
                if (sp == null) return null;
                double room = sp.getContent().getLayoutBounds().getHeight() - sp.getViewportBounds().getHeight();
                sp.setVvalue(.6);
                bench.passes();
                double put = sp.getVvalue();
                // A month lands: the kept scroller stays where the player left it.
                month(g);
                bench.showBank();
                bench.passes();
                // (The scroller keeps the pixel it is at when the content grows or shrinks by a card, so its fraction moves: a reset would be 0.
                // ASH2: a page that fit its window has no pixel but its top, so when a card lands at its head, as the bank's call for capital
                // did on every central bank page until UX12 in the month the bank fell under its minimum, and the page grows past the window, the kept
                // pixel 0 reads as a fraction of 0. The mirror too: when the cards leave in the month the bank is back over its minimum, a
                // page that had room comes to fit, and its scroller can stand only at the top (Danzik's bank swings UNDER_MINIMUM <->
                // REBUILDING m2255-m2260, and the Income statement page goes from 1096 to 469 px; BKH1). Where the page crosses its window's
                // edge either way, the kept place is exactly what is possible, the top, on the same scroller node; a rebuilt one is red.)
                double roomAfter = sp.getContent().getLayoutBounds().getHeight() - sp.getViewportBounds().getHeight();
                boolean crossed = (room > 0) != (roomAfter > 0);   // grew past the window from a page that fit, or came to fit it
                boolean stayed = bench.pageScroller() == sp && (crossed ? sp.getVvalue() == 0 : sp.getVvalue() > 0);
                double later = bench.pageScroller() == null ? Double.NaN : bench.pageScroller().getVvalue();
                // The page's own chip, picked.
                bench.centralPick(chip);
                bench.passes();
                boolean ownSame = bench.pageScroller() == sp;
                double ownAt = sp.getVvalue();
                String ownDiffers = againstNew(bench, page);
                return new Object[]{room, put, stayed, ownSame, ownAt, ownDiffers, later, roomAfter};
            });
            if (r == null) {
                check(page.name() + " has a scroller", false);
                continue;
            }
            System.out.printf("  %s: %.0f px to scroll; scrolled to %.6f; a month later it stayed: %s (at %.6f, %.0f px to scroll); its own chip: %.2f (the same scroller: %s)%n",
                    page.name(), r[0], r[1], r[2], r[6], r[7], r[4], r[3]);
            if ((double) r[0] > 0) {
                longer.add(chip);
                check(page.name() + " is longer than its window (" + String.format("%.0f", (double) r[0]) + " px to scroll), and its scroller took the player's value (" + r[1] + ")",
                        (double) r[1] > 0);
            } else {
                // (The page fits its window: there is no pixel to scroll, but the scroller keeps the value put on it by hand, so the landing is still read on its value.)
                check(page.name() + " fits its window (" + String.format("%.0f", -(double) r[0]) + " px to spare), and its scroller took the value put on it (" + r[1] + ")", (double) r[1] > 0);
            }
            check("...a month landing leaves the kept scroller where it was put", (boolean) r[2]);
            check("...its own chip picked leaves the same scroller (the page is kept) at the top (" + r[4] + ")", (boolean) r[3] && (double) r[4] == 0);
            check("...and the page is equal to a page built new", r[5] == null);
            if (r[5] != null) System.out.println("  " + r[5]);
        }
        // Another page's chip from a scrolled page, the way back to the page left scrolled, the choice and the way in from it: each another scope,
        // on two pages that are longer than their window.
        check("106 fixture: two of the central bank's pages at least are longer than their window " + longer, longer.size() >= 2);
        if (longer.size() < 2) return;
        final String first = longer.get(0), second = longer.get(1);
        KeptBench.Page start = fx(() -> bench.central(centralName(first), first));
        Object[] s = fx(() -> {
            bench.home(start);
            bench.showBank();
            bench.passes();
            bench.settle();
            javafx.scene.control.ScrollPane sp = bench.pageScroller();
            double room = sp.getContent().getLayoutBounds().getHeight() - sp.getViewportBounds().getHeight();
            sp.setVvalue(.6);
            bench.centralPick(second);
            bench.passes();
            double otherAt = bench.pageScroller().getVvalue();
            bench.pageScroller().setVvalue(.6);
            bench.centralPick(first);
            bench.passes();
            double backAt = bench.pageScroller().getVvalue();
            bench.pageScroller().setVvalue(.6);
            bench.bankHomePick();
            bench.passes();
            double choiceAt = bench.pageScroller().getVvalue();
            bench.pageScroller().setVvalue(.6);
            bench.centralPick(first);
            bench.passes();
            double inAt = bench.pageScroller().getVvalue();
            String differs = againstNew(bench, start);
            bench.home(start);
            return new Object[]{otherAt, backAt, choiceAt, inAt, differs, room};
        });
        check(first + " is longer than its window (" + String.format("%.0f", (double) s[5]) + " px to scroll)", (double) s[5] > 0);
        check("another page's chip picked from a scrolled page lands at its top (" + s[0] + ")", (double) s[0] == 0);
        check("...the page left scrolled, picked again, at its top (" + s[1] + ")", (double) s[1] == 0);
        check("...the choice, picked from a scrolled page, at its top (" + s[2] + ")", (double) s[2] == 0);
        check("...and a page of the central bank picked from the choice, scrolled, at its top (" + s[3] + ")", (double) s[3] == 0);
        check("...and that page is equal to a page built new", s[4] == null);
        if (s[4] != null) System.out.println("  " + s[4]);
    }

    /** Section 106, BKH1: alternating native closes keep the actual offer card above a derived viewport boundary. */
    static void bankOfferViewportProof() throws Exception {
        Currency writing = Currency.writing();
        System.out.println("\n--- 106: the held capital offer keeps a bank page across alternate raw minimum crossings ---");
        int fixtureFails = BankStanceCheck.fails;
        Game waiting = fx(() -> BankStanceCheck.nativeCity("kept-offer"));
        fx(() -> { BankStanceCheck.lateUnderClose(waiting); return null; });
        fx(() -> { waiting.saveGame(SaveFileCheck.HAND_SLOT, "waiting bank offer"); return null; });
        waiting.awaitSaves();
        Game declined = new Game(GameFiles.scratch("bank-offer-declined"));
        SaveFileCheck.copyBankSave(waiting, declined);
        fx(() -> { declined.loadGameSave(SaveFileCheck.HAND_SLOT); declined.declinePreferredOffer(); return null; });
        KeptBench on = fx(() -> new KeptBench(waiting)), off = fx(() -> new KeptBench(declined));
        try {
            fx(() -> {
                for (KeptBench b : List.of(on, off)) {
                    // UX12: the page that measures the bank's capital, since the central bank's pages carry no card of the commercial bank's.
                    KeptBench.Page page = b.bank("held offer capital", "page", "Its books", false);
                    b.home(page); b.clock(false, null); b.speed(0); b.showBank(); b.settle();
                }
                return null;
            });
            double[] heights = fx(() -> new double[] {
                    on.pageScroller().getContent().getLayoutBounds().getHeight(),
                    off.pageScroller().getContent().getLayoutBounds().getHeight() });
            check("106 fixture: declining the same saved offer removes a real card and shortens the same bank page",
                    waiting.isPreferredOfferPending() && !declined.isPreferredOfferPending() && heights[0] > heights[1]);
            double boundary = (heights[0] + heights[1]) / 2;
            fx(() -> {
                for (KeptBench b : List.of(on, off)) {
                    var sp = b.pageScroller();
                    sp.prefHeightProperty().unbind();
                    double height = boundary + sp.getInsets().getTop() + sp.getInsets().getBottom();
                    sp.setMinHeight(height); sp.setPrefHeight(height); sp.setMaxHeight(height);
                    b.settle();
                }
                return null;
            });
            var scroller = fx(on::pageScroller);
            var content = fx(scroller::getContent);
            var title = fx(() -> on.nodesOnPage().stream()
                    .filter(n -> n instanceof javafx.scene.control.Label label
                            && label.getText().equals("The bank asks the city for capital"))
                    .findFirst().orElse(null));
            var card = fx(() -> title == null ? null : title.getParent().getParent());
            check("106 fixture: the waiting card makes the page overflow while its declined copy fits the derived viewport",
                    fx(() -> title != null && card != null
                            && scroller.getContent().getLayoutBounds().getHeight() > scroller.getViewportBounds().getHeight()
                            && off.pageScroller().getContent().getLayoutBounds().getHeight() <= off.pageScroller().getViewportBounds().getHeight()));
            for (int close = 1; close <= 4; close++) {
                boolean adequate = close % 2 == 1;
                fx(() -> {
                    if (adequate) BankStanceCheck.adequateNativeClose(waiting);
                    else BankStanceCheck.lateUnderClose(waiting);
                    on.showBank(); on.settle();
                    return null;
                });
                // UX22: Its books' waterfall has a step for every line of the month that is not nil, and the late desk loss of an under close is one, so
                // the page is not as long after an adequate close as after an under one, offer or no offer. The viewport that sits between the page with the
                // card and the page without it is derived from this month's page: the card's own height and the gap it leaves in the column.
                double[] derived = fx(() -> {
                    double with = content.getLayoutBounds().getHeight();
                    double gone = card.getLayoutBounds().getHeight()
                            + (card.getParent() instanceof javafx.scene.layout.VBox column ? column.getSpacing() : 0);
                    var sp = on.pageScroller();
                    double viewport = with - gone / 2 + sp.getInsets().getTop() + sp.getInsets().getBottom();
                    sp.setMinHeight(viewport); sp.setPrefHeight(viewport); sp.setMaxHeight(viewport);
                    on.settle();
                    return new double[] {with, gone, viewport};
                });
                System.out.printf("106 close %d: the page with the card %.1f px, the card and its gap %.1f px, the derived viewport %.1f px%n", close, derived[0], derived[1], derived[2]);
                Bank bank = waiting.getBank();
                check("106 fixture close " + close + ": native raw equity really crosses " + (adequate ? "above" : "under") + " minimum",
                        bank.equity() > 0 && (adequate ? bank.equity() > bank.minimumEquity() : bank.equity() < bank.minimumEquity()));
                check("106 close " + close + ": one held stance and pending offer retain the card, page and scroller above the viewport",
                        bank.payoutStance() == Bank.Payout.UNDER_MINIMUM && waiting.isPreferredOfferPending()
                                && fx(() -> on.pageScroller() == scroller && scroller.getContent() == content
                                        && on.nodesOnPage().contains(title) && on.nodesOnPage().contains(card)
                                        && title.getParent().getParent() == card
                                        && content.getLayoutBounds().getHeight() > scroller.getViewportBounds().getHeight()));
            }
            System.out.printf("106 offer viewport: waiting %.1f px, declined %.1f px, boundary %.1f px; four alternate native closes%n",
                    heights[0], heights[1], boundary);
            check("106 native fixture retained every early healthy-capital and actual-writer premise", BankStanceCheck.fails == fixtureFails);
        } finally {
            try {
                fx(() -> { on.release(); off.release(); return null; });
            } finally {
                Currency.use(writing);
            }
        }
    }

    /* ----- Finances ----- */

    /** The paper the money sections sell, one of each kind the Borrow page offers (and a callable bond too): {kind, term, "callable" or ""}. The Note first: it falls due soonest. */
    static final String[][] PAPER = {{"Note", "12", ""}, {"Float", "5", ""}, {"Serial", "10", ""}, {"Term", "10", ""}, {"Term", "20", "callable"}, {"Linked", "10", ""}};

    /**
     * The order sellPaper sells PAPER in: the 20-year bond first, the piece that falls due last, which sections 64, 66 and 67 draw for
     * dozens of months, then the rest as PAPER has them. WHY (CD9): a market with room for one sale gives it to the first; in this
     * city on CD9 merged with 0.9.54, at month 2,335, the Note took the bank's room and the other five were refused as tiny, so the
     * books held only the Note, which fell due during section 64's watch, and 64, 66 and 67 had no paper to draw.
     */
    static final int[] SELL_ORDER = {4, 0, 1, 2, 3, 5};

    /** A piece of paper in words: its kind, as the book writes it, and its maturity. */
    static String pieceWords(Debt d) {
        return d.getClass().getSimpleName() + (d instanceof LongTermBond b && b.isCallable() ? " (callable)" : "") + " due month " + d.getMaturityMonth();
    }

    /**
     * One piece of every kind PAPER names, sold through the Borrow page's model handlers and settled by a month played.
     * A refused default-cap sale is tried at Fill it; a market that still takes nothing is a hard fixture failure.
     */
    static List<Debt> sellPaper(Game g, KeptBench bench) throws Exception {
        Debt[] out = new Debt[PAPER.length];
        double ask = fx(() -> Math.max(g.minimumIssueSize() * 3, g.getCash() / 40));
        for (int i : SELL_ORDER) out[i] = sellPiece(g, bench, PAPER[i], ask);
        List<Debt> on = fx(bench::financesPieces);
        check("fixture: the books hold one piece of every kind of paper PAPER names, sold through the model (" + java.util.Arrays.stream(out).filter(on::contains).count()
                + " of " + PAPER.length + ")", java.util.Arrays.stream(out).allMatch(d -> d != null && on.contains(d)));
        fx(() -> {
            month(g);
            for (Debt d : out) if (d != null) settledPaper(d);
            return null;
        });
        return new ArrayList<>(java.util.Arrays.asList(out));
    }

    /**
     * A real sale at the default cap, then Fill it if refused. The handlers set the price, fund the treasury and register
     * the buyers' allotment; neither a refusal nor a reopening of an existing line may be mistaken for a new unfunded piece.
     */
    static Debt sellPiece(Game g, KeptBench bench, String[] paper, double face) throws Exception {
        return sellPiece(g, bench, paper, face, false);
    }

    /** A prior-paper fixture can ask the same native Fill it handler directly; the proceeds and settle laws are identical. */
    static Debt sellPiece(Game g, KeptBench bench, String[] paper, double face, boolean fillOnly) throws Exception {
        return fx(() -> {
            Map<Debt, Integer> sales = new LinkedHashMap<>();
            Map<Debt, Double> due = new LinkedHashMap<>();
            for (Debt d : bench.financesPieces()) {
                sales.put(d, d.getSales().size());
                due.put(d, d.getSettleDue());
            }
            double cash = g.getCash();
            int auctions = g.getDebtManager().auctionSales(), term = Integer.parseInt(paper[1]);
            String what = paper[0] + " " + paper[1] + (paper[2].isEmpty() ? "" : " " + paper[2]);
            String said = "";
            for (int attempt = fillOnly ? 1 : 0; attempt < 2; attempt++) {
                boolean fill = attempt > 0;
                Borrowing.Ask nativeAsk = new Borrowing.Ask(paper[0], null, term, face,
                        fill ? Auction.Cap.FILL : Auction.Cap.DEFAULT, !paper[2].isEmpty(), false);
                System.out.println("  native paper inputs at month " + g.getMonth() + ": " + nativeAsk
                        + "; cash=" + g.getCash() + "; minimum=" + g.minimumIssueSize() + "; lot=" + g.issueLot(paper[0]));
                said = quietly(() -> {
                    if (!fill) return bench.financesSell(paper[0], term, face, !paper[2].isEmpty());
                    double lot = g.issueLot(paper[0]);
                    return switch (paper[0]) {
                        case "Note" -> g.handleTBillLogic(face, term, lot, Auction.Cap.FILL);
                        case "Float" -> g.handleFloatingNoteLogic(face, term, lot, Auction.Cap.FILL);
                        case "Serial" -> g.handleMediumBondLogic(face, term, lot, Auction.Cap.FILL);
                        case "Linked" -> g.handleLinkedBondLogic(face, term, lot, Auction.Cap.FILL);
                        default -> g.handleLongBondLogic(face, term, lot, Auction.Cap.FILL, !paper[2].isEmpty());
                    };
                });
                for (Debt d : bench.financesPieces()) {
                    if (d.getSales().size() <= sales.getOrDefault(d, 0)) continue;
                    Debt.Sale sale = d.getSales().get(d.getSales().size() - 1);
                    double paid = sale.getProceeds();
                    // Subtracting a small sale from a large treasury can lose its last bits: those of the larger of the two, since a sale
                    // can carry the cash past a power of two (UX22: 6.89e9 to 2.68e10 at month 2899, one ulp 9.5e-7 before and 3.8e-6 after,
                    // and the move read 3e-6 under the proceeds).
                    double tolerance = Math.max(1e-9, Math.ulp(Math.max(Math.abs(cash), Math.abs(g.getCash()))) * 2);
                    boolean funded = Debt.AUCTION.equals(sale.getHow()) && sale.getFace() > 0 && paid > 0
                            && g.getDebtManager().auctionSales() == auctions + 1
                            && Math.abs(g.getCash() - cash - paid) <= tolerance
                            && Math.abs(d.getSettleDue() - due.getOrDefault(d, 0.0) - paid) <= tolerance
                            && d.unsettledFace() >= sale.getFace();
                    if (!funded) {
                        // UX22: which of the conditions did not hold, so a red at a month only the gate box reaches says why.
                        System.out.println("  unfunded " + what + ": how " + sale.getHow() + ", face " + sale.getFace() + ", paid " + paid
                                + ", auctions " + auctions + " to " + g.getDebtManager().auctionSales() + ", cash moved " + (g.getCash() - cash)
                                + ", settle due moved " + (d.getSettleDue() - due.getOrDefault(d, 0.0)) + ", unsettled face " + d.unsettledFace()
                                + ", a line already in the books " + due.containsKey(d));
                    }
                    check("fixture: " + what + " sold through the model, its proceeds fund the treasury and its buyers owe the settle", funded);
                    System.out.println("  sold " + what + (fill ? " at Fill it" : "") + ": " + pieceWords(d));
                    return funded ? d : null;
                }
            }
            // Only both refused attempts reach this diagnosis; successful native handler sequences stay unchanged.
            for (Auction.Cap cap : List.of(Auction.Cap.DEFAULT, Auction.Cap.FILL)) {
                Borrowing.Ask nativeAsk = new Borrowing.Ask(paper[0], null, term, face, cap, !paper[2].isEmpty(), false);
                DebtQuote nativeQuote = Borrowing.quote(g, nativeAsk);
                Auction.Result auction = nativeQuote == null ? null : nativeQuote.auction();
                Auction.Bidders bidders = auction == null ? g.auctionBidders()
                        : g.auctionBidders(auction.ask().months(), auction.ask().face());
                System.out.println("  refused native paper quote at month " + g.getMonth() + ": " + nativeAsk
                        + "; quote=" + nativeQuote + "; bidders(" + (auction == null ? "raw, no auction" : "quoted ask") + ")=" + bidders);
            }
            System.out.println("  no sale of " + what + " at the default cap or Fill it: " + said.split("\n")[0]);
            return null;
        });
    }

    /** The model's settle has paid for the paper and registered at least one actual holder. */
    static void settledPaper(Debt d) {
        double held = 0;
        for (Debt.Holder h : Debt.Holder.values()) held += d.heldBy(h);
        check("fixture: " + pieceWords(d) + " has settled into paid holdings", d.getSettleDue() == 0 && d.unsettledFace() == 0 && held > 0);
    }

    /** The hand that puts the Finances tab on an area and a page. */
    static Hand financesOn(String area, String page) {
        return b -> {
            b.financesOpen(area, page);
            return null;
        };
    }

    /** The hand that opens a piece's own page, and the piece still on the books is its premise. */
    static Hand lineOf(Debt piece) {
        return b -> {
            if (!b.financesPieces().contains(piece)) return "the piece has fallen due";
            b.financesLine(piece);
            return null;
        };
    }

    /** The hand that opens Close it now on a piece (from its line's page when that is open), the same premise. */
    static Hand closeOf(Debt piece) {
        return b -> {
            if (!b.financesPieces().contains(piece)) return "the piece has fallen due";
            b.financesClose(piece);
            return null;
        };
    }

    /**
     * A hand, then the ticket's two folds opened as a click on each would (UX22): the price path is under "its price since it was sold" and
     * the offers' ladder under "the offers, a bar a slice" in the book's ticket, closed until the player opens them, and a page the census
     * reads is the page as it stands open.
     */
    static Hand openedTicket(Hand hand) {
        return b -> {
            String why = hand.on(b);
            if (why != null) return why;
            b.financesFold("ticket:price", true);
            b.financesFold("ticket:offers", true);
            return null;
        };
    }

    /** Sections 58 to 60: the Finances tab kept. */
    static void finances(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== The Finances tab (KP5) ===");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        KeptBench.Page hub = fx(bench::finances);
        KeptBench.Page position = fx(() -> bench.finances("the position's Overview", "The position", "Overview"));
        pageKeptCaused(g, bench, hub, 58);
        pageKeptCaused(g, bench, position, 58);
        for (KeptBench.Page p : List.of(hub, position)) {
            arrive(bench, p);
            pageShows(g, bench, p, 59);
        }

        // 60: what reshapes the tab. Every area and page first (the fund's are section 63's).
        KeptBench.Page tab = fx(bench::finances);
        List<Choice> pages = new ArrayList<>();
        pages.add(choice("the hub", financesOn(null, null)));
        for (String area : KeptBench.financeAreas()) {
            if (area.equals("The city's fund")) continue;
            for (String page : KeptBench.financePages(area)) {
                pages.add(choice(area + ", " + page, financesOn(area, page)));
            }
        }
        pages.add(choice("the hub again", financesOn(null, null)));
        pageReshapedCaused(g, bench, tab, 60, pages);

        // The bond market: every bond a row of its table and a bond's levels opened (each has to add to the page), and the book of a bond, two of the largest.
        // KBM1: the market caused, not found (MED4's path had no business bonds here): native issues until two bonds outlast the sections.
        fx(() -> KeptBondMarket.cause(g, "section 60", KeptBondMarket.LASTING, false, 0));
        List<Integer> bonds = fx(bench::bondIdsLasting);
        System.out.println("  " + bonds.size() + " businesses' bonds outstanding; the book of the two that fall due last (they outlast the section), and every issue a row of the table");
        List<Choice> market = new ArrayList<>();
        market.add(choice("The bond market, every issue", bankBondsOn()));
        market.add(new Choice("every bond a row, by due date", b -> { b.financesFold("bonds:each", true); return null; }, true));
        market.add(choice("...and by business again", b -> { b.financesFold("bonds:each", false); return null; }));
        for (int i = 0; i < Math.min(2, bonds.size()); i++) {
            final int id = bonds.get(i);
            market.add(choice("bond " + id + "'s book", b -> { b.financesBondBook(id); return null; }));
            // KFS1: the book closed and measured in the month its levels open, so it adds to the page it was this month, not last month's
            // (a played month moves the book's own lines: HCT1's city had bond 3505's at 344 the month before and 317 with its levels open).
            market.add(new Choice("bond " + id + "'s book, its levels opened", b -> { b.financesFold("bond:levels", true); return null; }, true, false,
                    b -> { b.financesFold("bond:levels", false); return null; }));
            market.add(choice("...and closed", b -> { b.financesFold("bond:levels", false); return null; }));
        }
        pageReshapedCaused(g, bench, fx(() -> bench.central("the Bank's bond market", null)), 60, market);

        // Borrow: every kind of paper, its term, the ask, callable, the highest yield, what is typed; and abroad, every money.
        Game borrowing = fx(KeptCheck::borrowCity);
        KeptBench borrowingBench = fx(() -> new KeptBench(borrowing));
        int borrowingMonth = borrowing.getMonth();
        pageReshapedCaused(borrowing, borrowingBench, fx(borrowingBench::finances), 60, borrowChoices(borrowing, borrowingBench));
        // The later shared-city fixtures keep their played stretch while Borrow uses its own controlled bidders.
        fx(() -> {
            for (int m = borrowingMonth; m < borrowing.getMonth(); m++) month(g);
            return null;
        });

        // The book: the pieces of paper sold through the model (a line's page and Close it now, each from each).
        System.out.println("\n--- 60: the book, a line's page and Close it now ---");
        /*
         * ...WITH ROOM AT THE BANK WHERE THE PATH LEFT IT NONE (LE1, 2026-12-04), as section 71 gives it (roomForThePanelsPaper()'s
         * WHY). On LE1's path the gate box's city reached this sale at month 2380 with its bank under its capital minimum. It had
         * offered the city preferred and been declined, the bidders read the bank's room at face 0, the households' spare took
         * under 1% of each ask, and all six were refused as tiny: 0 of 6. Main's path left the bank room here. So the minimum is
         * eased, through the bank rules pane's setter, only where the room at the city's own minimum does not cover the six sales,
         * and it is put back after their settling month, as section 71 does.
         */
        // ...and the bank as the path brings it there, for the record (REV-LE1's P3): its capital against main's, and what BFW1's
        // spread costs it on the foreign stock it carries
        fx(() -> {
            Bank bank = g.getBank();
            double weighted = bank.getWeightedBook(), stock = bank.getForeignWholesale();
            System.out.println(String.format(java.util.Locale.ROOT, "   the bank at section 60's sale, month %d: equity %.4g over a weighted book of %.4g (%.4f; minimum %.4f,"
                    + " target %.4f), room for the city's paper %.4g; wholesale spread %.4f on a quote of %.4f, foreign stock %.4g (%.3f of deposits %.4g)"
                    + " locked at %.4f, its month's cost %.4g (%.4g at the quote alone); the window's past-due cost %.4g;"
                    + " last month's profit %.4g", g.getMonth(), bank.equity(), weighted, weighted > 0 ? bank.equity() / weighted : Double.NaN,
                    bank.capitalMinimum(), bank.capitalTarget(), g.auctionBidders().bankRoomFace(), bank.wholesaleSpread(), bank.getForeignQuote(),
                    stock, bank.getDeposits() > 0 ? stock / bank.getDeposits() : Double.NaN, bank.getDeposits(), bank.getForeignFundingRate(),
                    bank.getForeignFundingCost(), stock * bank.getForeignQuote() / 12, bank.getWindowPastDueCost(), bank.getProfitLastMonth()));
            return null;
        });
        double sixSales = fx(() -> PAPER.length * Math.max(g.minimumIssueSize() * 3, g.getCash() / 40));
        Double eased60 = fx(() -> g.auctionBidders().bankRoomFace()) < sixSales
                ? roomForThePanelsPaper(g, "before section 60's book", PAPER.length) : null;
        List<Debt> sold;
        try {
            sold = sellPaper(g, bench);
        } finally {
            if (eased60 != null) {
                double minimum = eased60;
                fx(() -> { g.getBank().rules().set(BankRules.Dial.CAPITAL_MINIMUM, minimum); return null; });
            }
        }
        if (eased60 != null) check("section 60's paper sold, the capital minimum is put back where the city had it (" + eased60 + ")",
                fx(() -> g.getBank().rules().get(BankRules.Dial.CAPITAL_MINIMUM)) == eased60.doubleValue());
        List<Choice> book = new ArrayList<>();
        book.add(choice("The book", b -> { b.financesLine(null); return null; }));
        for (int i = 0; i < PAPER.length; i++) {
            Debt piece = sold.get(i);
            if (piece == null) continue;
            String what = pieceWords(piece);
            book.add(choice("the line's page of " + what, lineOf(piece)));
            book.add(choice("Close it now on " + what + " (from its line's page)", closeOf(piece)));
            book.add(choice("...the line's page again", lineOf(piece)));
            book.add(choice("The book again", b -> { b.financesLine(null); return null; }));
            book.add(choice("Close it now on " + what + " (from the book)", closeOf(piece)));
            if (i == 3) {
                // The ticket as typed: a face, a price, words it cannot read.
                book.add(choice("...the face typed, 1,000,000", b -> { b.financesTyped(1, "1,000,000"); return null; }));
                book.add(choice("...and the most to pay, 98.5", b -> { b.financesTyped(2, "98.5"); return null; }));
                book.add(choice("...a face it cannot read", b -> { b.financesTyped(1, "bogus"); return null; }));
                book.add(choice("...a price it cannot read", b -> { b.financesTyped(2, "x"); return null; }));
                book.add(choice("...the boxes emptied", b -> { b.financesTyped(1, ""); b.financesTyped(2, ""); return null; }));
            }
        }
        pageReshapedCaused(g, bench, tab, 60, book);
    }

    /** How many of the book's kinds of line, and of the market's bonds, are opened in the panel: the ones that run longest. */
    static final int IN_THE_PANEL = 2;

    /** A page of Finances in the panel, then wide, then in the panel again. */
    static void bothForms(List<Choice> out, String name, Hand hand, boolean acts) {
        out.add(new Choice("The book, Every piece".equals(name) ? "Finances panel, " + name : name, hand, false, acts));
        out.add(new Choice(name + ", wide", b -> { b.narrow(false); return null; }, false, acts));
        out.add(new Choice("...and back in the panel", b -> { b.narrow(true); return null; }, false, acts));
    }

    /** The two native panel sales must remain those same paid lines through the actual watched stretch. */
    static void panelPaperLive(Game g, KeptBench bench, Debt term, Debt linked, String at, int months) throws Exception {
        fx(() -> {
            List<Debt> live = bench.financesPieces();
            int through = g.getMonth() + months;
            check("fixture: the panel's native Term and longest Linked remain live " + at + " through month " + through
                            + " (" + (term == null ? "no Term sale" : pieceWords(term)) + ", "
                            + (linked == null ? "no Linked sale" : pieceWords(linked)) + ")",
                    term instanceof LongTermBond bond && !bond.isCallable() && linked instanceof InflationLinkedBond
                            && live.stream().anyMatch(d -> d == term) && live.stream().anyMatch(d -> d == linked)
                            && term.getMaturityMonth() > through && linked.getMaturityMonth() > through);
            return null;
        });
    }

    /**
     * The bank's book by borrower where the panel's paper is sold (MA3, 2026-12-08, the trace REV-MA3's P1 asked for: the
     * bank entered the panel on 0.81% of its weighted book on MA3's path, 17.9% on main's): what is lent to each sector, its
     * PD and LGD (Bank.getExposure()), the largest first, read live. It asserts nothing. WHY no history: the trace's first
     * print summed the bank's lines out of HistorySave, whose money columns read 9.223e16, Long.MAX_VALUE in cents, once a
     * long city passes it (HSC1, queued), so past about month 3856 they read the cap; the trace's months came from a
     * scratch probe reading the bank after every month (docs/queue/MA3-notes.md 4, KeptCheck).
     */
    static void printBankPath(Game g, String at) {
        Bank bank = g.getBank();
        List<Map.Entry<String, Bank.Exposure>> book = new ArrayList<>();
        double lent = 0;
        for (String k : Sectors.KEYS) {
            Bank.Exposure x = bank.getExposure(k);
            if (x != null && x.amount() > 0) { book.add(Map.entry(k, x)); lent += x.amount(); }
        }
        book.sort((a, b) -> Double.compare(b.getValue().amount(), a.getValue().amount()));
        StringBuilder line = new StringBuilder("  " + at + ": the bank's book by borrower, " + lent + " lent to the sectors of a weighted book "
                + bank.getWeightedBook() + ":");
        for (int i = 0; i < Math.min(8, book.size()); i++) {
            Bank.Exposure x = book.get(i).getValue();
            line.append(String.format(java.util.Locale.ROOT, " %s %.4g (PD %.4f, LGD %.3f);", book.get(i).getKey(), x.amount(), x.pd(), x.lgd()));
        }
        System.out.println(line);
    }

    /**
     * Cause the full paper batch's room through eligible households and debt-free businesses (KPB1).
     * Native quotes must cover every ask after pending allocations. The bank's capital minimum stays as it was;
     * a bank below even its floor need not recapitalise for the other buyers to fund the panel's paper.
     *
     * @param sales the complete number of sales at sellPaper()'s ask
     * @return the unchanged capital minimum, for existing callers that restore it after their section
     */
    static double roomForThePanelsPaper(Game g, String at, int sales) throws Exception {
        return fx(() -> {
            printBankPath(g, at);
            return KeptPaperFixture.room(g, at, sales);
        });
    }

    /**
     * Section 108: Alerts is kept (UX23). The page on its Open tab and on Letters, in a window short enough that each runs past it: a month
     * played keeps every row that still stands as the same node, and the words being read (the shape of ConstructionPageCheck's
     * section 7). The city is the probe town of 14 months with alerts caused on it (AlertsCheck's), its own, so the long city's sections stay as they were.
     */
    static void alertsKept() throws Exception {
        System.out.println("\n--- 108: Alerts is kept (UX23): the Open tab and Letters, a month played keeps the rows' nodes and the scroll ---");
        GameFiles files = GameFiles.scratch("keptcheck-alerts");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        Game town = fx(() -> LongPlaytest.probeTodayCity(files, null));
        fx(() -> {
            LongPlaytest.probePlay(town, 14);
            return null;
        });
        AlertsBench a = new AlertsBench(town);
        try {
            a.size(1280, 560);
            // Enough alerts to fill the page: caused, a month to record them, and caused again, since the month puts right what it can.
            causeAlerts(a, town);
            quietly(() -> {
                a.month();
                return null;
            });
            causeAlerts(a, town);

            // The Open tab.
            a.open(AlertsBench.OPEN);
            List<Alerts.Alert> rows = town.getAlerts().view(town).row();
            check("the Open tab has alerts to show (" + rows.size() + ")", rows.size() >= 3);
            List<Object> nodes = new ArrayList<>();
            for (Alerts.Alert row : rows) nodes.add(a.nodeOf(AlertsCheck.titleOf(row)));
            check("...and every one has a box on the page", nodes.stream().noneMatch(java.util.Objects::isNull));
            double[] at = a.scroll();
            check("...and the page runs past the window it is in (" + (at == null ? "no scroller" : String.format("%.0f px of run", at[1])) + ")", at != null && at[1] > 0);
            double put = at == null ? 0 : Math.min(at[1] / 2, 400);
            a.scrollTo(put);
            double[] stood = a.scroll();
            KeptScrollReading openWords = a.frame.scrollReading();
            int[] keeps = quietly(a::monthKeeps);
            List<Alerts.Alert> then = town.getAlerts().view(town).row();
            int stayed = 0, same = 0;
            for (int i = 0; i < rows.size(); i++) {
                Alerts.Kind kind = rows.get(i).kind();
                if (then.stream().noneMatch(x -> x.kind() == kind)) continue;
                Alerts.Alert now = then.stream().filter(x -> x.kind() == kind).findFirst().orElseThrow();
                stayed++;
                if (nodes.get(i) != null && nodes.get(i) == a.nodeOf(AlertsCheck.titleOf(now))) same++;
            }
            check("a month played keeps each Open row that still stands as the same node (" + same + " of the " + stayed + " that stand; " + keeps[1] + " of "
                    + keeps[0] + " nodes of the page)", stayed > 0 && same == stayed);
            double[] after = a.scroll();
            // The month may remove the words being read or leave less travel; the independent law retains its clamped fallback.
            check("...and the Open tab holds the words left in view when the month shortens it (" + (stood == null ? "none" : String.format("%.0f", stood[0]))
                    + " px before, " + (after == null ? "none" : String.format("%.0f of %.0f", after[0], after[1])) + " after)",
                    stood != null && after != null && a.frame.holdsWords(openWords, 2));

            // Letters: more letters than the window holds, each unread, so each row's title is "[!]  " and its words.
            final int letters = 30;
            a.frame.change(() -> {
                for (int i = 0; i < letters; i++) {
                    town.getInbox().all().add(new Notice("keptcheck-108-" + i, "Kept check letter " + i, List.of("Line one of letter " + i + ".", "", "Line three."), town.getMonth()));
                }
            });
            a.open(AlertsBench.LETTERS);
            check("the Letters tab is open", AlertsBench.LETTERS.equals(a.tab()));
            List<String> keys = new ArrayList<>();
            List<Object> letterNodes = new ArrayList<>();
            for (int i = 0; i < letters; i++) {
                keys.add("[!]  Kept check letter " + i);
                letterNodes.add(a.nodeOf(keys.get(i)));
            }
            long drawn = letterNodes.stream().filter(java.util.Objects::nonNull).count();
            check("...and each letter raised is on the page (" + drawn + " of " + letters + ")", drawn == letters);
            lettersStates(a, town);
            double[] lAt = a.scroll();
            check("...and the page runs past the window (" + (lAt == null ? "no scroller" : String.format("%.0f px of run", lAt[1])) + ")", lAt != null && lAt[1] > 0);
            a.scrollTo(lAt == null ? 0 : Math.min(lAt[1] / 2, 400));
            double[] lStood = a.scroll();
            KeptScrollReading lWords = a.frame.scrollReading();
            int lettersBefore = town.getInbox().lettersNewestFirst().size();
            List<javafx.scene.Node> beforeMonth = KeptBench.lettersNodes(a);
            Notice monthLetter = new Notice("keptcheck-108-month", "Kept check month letter", List.of("Raised as the month lands."), town.getMonth() + 1);
            quietly(() -> {
                a.frame.change(() -> {
                    town.toggleNextMonth();
                    town.getInbox().all().add(monthLetter);
                });
                return null;
            });
            List<javafx.scene.Node> afterMonth = KeptBench.lettersNodes(a);
            int[] lKeeps = {afterMonth.size(), (int) afterMonth.stream().filter(beforeMonth::contains).count()};
            int lettersAfter = town.getInbox().lettersNewestFirst().size();
            int lStayed = 0, lSame = 0;
            for (int i = 0; i < letters; i++) {
                Object now = a.nodeOf(keys.get(i));
                if (now == null) continue;
                lStayed++;
                if (letterNodes.get(i) == now) lSame++;
            }
            check("a month played keeps each letter that stands as the same node (" + lSame + " of the " + lStayed + " that stand; " + lKeeps[1] + " of "
                    + lKeeps[0] + " nodes of the page)", lStayed > 0 && lSame == lStayed);
            double[] lAfter = a.scroll();
            check("the month causes Letters to grow (" + lettersBefore + " to " + lettersAfter + " letters, "
                    + (lStood == null || lAfter == null ? "no scroller" : String.format("%.0f to %.0f px of run", lStood[1], lAfter[1])) + ")",
                    lettersAfter > lettersBefore && a.has("[!]  " + monthLetter.getTitle()) && lStood != null && lAfter != null && lAfter[1] > lStood[1]);
            var lHeld = a.frame.wordsHeld(lWords, 2);
            check("...and growing Letters keeps a surviving unique word in view (" + lHeld.witness() + "; "
                    + (lStood == null ? "none" : String.format("%.0f", lStood[0])) + " px before, "
                    + (lAfter == null ? "none" : String.format("%.0f of %.0f", lAfter[0], lAfter[1])) + " after)",
                    lStood != null && lAfter != null && lStood[0] > 0 && lStood[0] < lStood[1]
                            && lHeld.witness() != null && lHeld.lost() == null);
            check("...and the page is still the Letters tab", AlertsBench.LETTERS.equals(a.tab()));
        } finally {
            a.frame.shut();
        }
    }

    /** Sections 11/12's two-notice laws moved to Letters: each insertion, reading, unfolding and removal caused on the native page. */
    static void lettersStates(AlertsBench alerts, Game town) throws Exception {
        Notice[] notices = new Notice[2];
        for (int i = 0; i < notices.length; i++) {
            String name = i == 0 ? "A" : "B";
            Notice raised = notices[i] = new Notice("keptcheck-letters-" + name, "Kept check inserted letter " + name,
                    List.of("A newly raised letter " + name + ".", "", "Its last line " + name + "."), town.getMonth());
            List<javafx.scene.Node> before = KeptBench.lettersNodes(alerts);
            boolean absent = !alerts.has("[!]  " + raised.getTitle());
            alerts.frame.change(() -> town.getInbox().all().add(raised));
            List<javafx.scene.Node> after = KeptBench.lettersNodes(alerts);
            int handed = (int) after.stream().filter(before::contains).count();
            Redraws insertion = new Redraws(before.size());
            insertion.add(after.size() - handed, handed);
            check("notice " + name + " raised: Letters gains its row and hands back nine in ten of the nodes it draws again (" + insertion.counts() + ")",
                    absent && alerts.has("[!]  " + raised.getTitle()) && after.size() > before.size() && insertion.holds(HANDED_BACK));
            lettersEqualNew(alerts, "raised " + name);
        }
        for (int i = 0; i < notices.length; i++) {
            String name = i == 0 ? "A" : "B";
            Notice read = notices[i], other = notices[1 - i];
            alerts.frame.change(() -> town.getInbox().markRead(read, town.getMonth()));
            check("Letters read " + name + ": its unread mark goes while the other notice keeps its read state and fold", read.isRead()
                    && !alerts.has("[!]  " + read.getTitle()) && alerts.has("     " + read.getTitle())
                    && other.isRead() == (i == 1) && alerts.has((i == 1 ? "     " : "[!]  ") + other.getTitle())
                    && !alerts.has(read.getBody().get(0)) && alerts.has(other.getBody().get(0)) == (i == 1));
            lettersEqualNew(alerts, "read " + name);
            check("Letters' own header unfolds " + name + " and folds the other notice without changing its read state",
                    alerts.pressBox("     " + read.getTitle()) && alerts.has(read.getBody().get(0)) && !alerts.has(other.getBody().get(0))
                            && other.isRead() == (i == 1) && alerts.has((i == 1 ? "     " : "[!]  ") + other.getTitle()));
            lettersEqualNew(alerts, "unfolded " + name);
        }
        for (int i = 0; i < notices.length; i++) {
            String name = i == 0 ? "A" : "B";
            Notice removed = notices[i], other = notices[1 - i];
            alerts.frame.change(() -> town.getInbox().all().remove(removed));
            check("Letters removed " + name + ": its title and body leave while the other unfolded notice stays until removed",
                    !town.getInbox().all().contains(removed) && !alerts.has("     " + removed.getTitle()) && !alerts.has(removed.getBody().get(0))
                            && alerts.has("     " + other.getTitle()) == (i == 0) && alerts.has(other.getBody().get(0)) == (i == 0));
            lettersEqualNew(alerts, "removed " + name);
        }
    }

    /** The kept/native and genuinely fresh/native readings use exactly the common signature and pixel tolerances. */
    static void lettersEqualNew(AlertsBench alerts, String state) throws Exception {
        KeptBench.LettersComparison compared = KeptBench.lettersAgainstNew(alerts);
        String difference = firstDifference(compared.kept(), compared.fresh());
        check("Letters " + state + ": its kept signature equals the page built new", difference == null);
        if (difference != null) System.out.println("  " + difference);
        check("Letters " + state + ": its kept pixels equal the page built new to SHADE_LEVELS ("
                + pixelDifference(compared.keptPixels(), compared.freshPixels()) + ")", alike(compared.keptPixels(), compared.freshPixels()));
    }

    /** The kinds the page is checked on, caused where they do not hold (AlertsCheck's causeMore on this city). */
    private static void causeAlerts(AlertsBench a, Game town) throws Exception {
        a.frame.change(() -> {
            for (Alerts.Kind k : List.of(Alerts.Kind.POWER, Alerts.Kind.WATER, Alerts.Kind.DEAD, Alerts.Kind.CELLS, Alerts.Kind.DOLLAR_DEBT,
                    Alerts.Kind.TREASURY, Alerts.Kind.IMPORT_COVER, Alerts.Kind.STREETS, Alerts.Kind.HOMES)) {
                if (town.getAlerts().view(town).of(k) != null) continue;
                try {
                    AlertsCheck.cause(town, k);
                } catch (RuntimeException e) {
                    // not this city's
                }
            }
        });
    }

    /**
     * Sections 58 to 63 in the panel (UX11): the hub, every area's pages, the book on a year, a line and Close it now, the issues and a bond's
     * book, and the fund's pages with a security, drawn in their panel form month after month, reshaped, and drawn wide and back: each redraw
     * equal to a page built new.
     */
    static void financesInThePanel(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== Finances in the panel (UX11) ===");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            bench.narrow(true);
            return null;
        });
        try {
            System.out.println("  panel entry: native PAPER and longest noncallable Term/Linked seeds at month " + g.getMonth());
            roomForThePanelsPaper(g, "at the panel's entry", PAPER.length + 2);
            int termYears = java.util.Arrays.stream(LongTermBond.MATURITIES).max().orElseThrow();
            int linkedYears = java.util.Arrays.stream(InflationLinkedBond.MATURITIES).max().orElseThrow();
            // The longest Term and Linked are sold at the entry, in the month its room was read for (PAPER.length + 2 sales),
            // before sellPaper()'s settle plays one. UX22's second dry run on 0.9.277 and UX20's first: a month on, the room read
            // nothing and both were refused (UX20's city at month 6062: the bank's equity 3.08e16, 7.34e17 at the entry, under
            // the floor even with its preferred bought and new shares offered).
            Debt panelTerm = sellPiece(g, bench, new String[] {"Term", Integer.toString(termYears), ""},
                    fx(() -> g.minimumIssueSize() * 3));
            Debt panelLinked = sellPiece(g, bench, new String[] {"Linked", Integer.toString(linkedYears), ""},
                    fx(() -> g.minimumIssueSize() * 3));
            check("fixture: the panel's longest native noncallable Term " + termYears + " and Linked " + linkedYears
                    + " are sold at the entry, inside the room it read for them, neither refused", panelTerm != null && panelLinked != null);
            sellPaper(g, bench);
            fx(() -> {
                month(g);
                double termHeld = panelTerm == null ? 0 : java.util.Arrays.stream(Debt.Holder.values()).mapToDouble(panelTerm::heldBy).sum();
                double linkedHeld = panelLinked == null ? 0 : java.util.Arrays.stream(Debt.Holder.values()).mapToDouble(panelLinked::heldBy).sum();
                check("fixture: the panel's longest native noncallable Term and Linked have settled into paid holdings",
                        panelTerm != null && panelTerm.getSettleDue() == 0 && panelTerm.unsettledFace() == 0 && termHeld > 0
                                && panelLinked != null && panelLinked.getSettleDue() == 0 && panelLinked.unsettledFace() == 0 && linkedHeld > 0);
                return null;
            });
            panelPaperLive(g, bench, panelTerm, panelLinked, "before the watches", MONTHS * 4);
            KeptBench.Page hub = fx(() -> bench.finances("the Finances hub in the panel", null, null));
            KeptBench.Page book = fx(() -> bench.finances("the book in the panel", "The book", null));
            for (KeptBench.Page p : List.of(hub, book)) {
                if (p == book) panelPaperLive(g, bench, panelTerm, panelLinked, "before the book watch", MONTHS * 2);
                pageKeptCaused(g, bench, p, 58);
                arrive(bench, p);
                pageShows(g, bench, p, 59);
            }

            List<Choice> pages = new ArrayList<>();
            bothForms(pages, "the hub", financesOn(null, null), false);
            for (String area : KeptBench.financeAreas()) {
                if (area.equals("The city's fund")) continue;
                for (String page : KeptBench.financePages(area)) {
                    bothForms(pages, area + ", " + page, financesOn(area, page), false);
                }
            }
            pageReshapedCaused(g, bench, hub, 60, pages);

            // The bond market: the issues by due date, words asked of them, and a bond's book with its levels and its picker's words.
            // KBM1: the market caused, not found (MED4's path had none in the panel at m5606).
            fx(() -> KeptBondMarket.cause(g, "the panel's section 60", KeptBondMarket.LASTING, false, 0));
            List<Integer> bonds = fx(bench::bondIdsLasting);
            check("fixture: there are bonds to open in the panel (" + bonds.size() + ")", !bonds.isEmpty());
            List<Choice> market = new ArrayList<>();
            market.add(choice("every issue", bankBondsOn()));
            market.add(choice("every bond a row, by due date", b -> { b.financesFold("bonds:each", true); return null; }));
            market.add(choice("...and by business again", b -> { b.financesFold("bonds:each", false); return null; }));
            if (!bonds.isEmpty()) bothForms(market, "a bond asked of the issues", b -> { b.financesBondAsked("#" + bonds.get(0)); return null; }, false);
            market.add(choice("...one no bond answers", b -> { b.financesBondAsked("zzzzqq"); return null; }));
            market.add(choice("...and nothing asked", b -> { b.financesBondAsked(""); return null; }));
            for (int i = 0; i < Math.min(IN_THE_PANEL, bonds.size()); i++) {
                final int id = bonds.get(i);
                bothForms(market, "bond " + id + "'s book", b -> { b.financesBondBook(id); return null; }, false);
                // (The levels are the wide sheet's: the panel has the depth chart.)
                bothForms(market, "...its levels opened", b -> { b.financesFold("bond:levels", true); return null; }, false);
                market.add(choice("...and closed", b -> { b.financesFold("bond:levels", false); return null; }));
                market.add(choice("...another asked of its picker", b -> { b.financesBondAsked("#" + id); return null; }));
                market.add(choice("...and nothing asked", b -> { b.financesBondAsked(""); return null; }));
            }
            pageReshapedCaused(g, bench, fx(() -> bench.central("the Bank's bond market", null)), 60, market);

            // The book: a year of the ladder with lines, one with none and all from a year on; a line's page and Close it now.
            System.out.println("  panel line setup: native PAPER seeds at month " + g.getMonth());
            roomForThePanelsPaper(g, "before the line choices", PAPER.length);
            sellPaper(g, bench);
            List<Debt> lasting = new ArrayList<>(fx(bench::financesPieces));
            lasting.sort(java.util.Comparator.comparingInt(Debt::getMaturityMonth).reversed());
            check("fixture: the city owes a line that lasts to open in the panel (" + lasting.size() + ")", !lasting.isEmpty());
            List<Choice> lines = new ArrayList<>();
            lines.add(choice("the book", b -> { b.financesLine(null); return null; }));
            if (!lasting.isEmpty()) {
                int last = CityCalendar.yearOf(lasting.get(0).getMaturityMonth());
                bothForms(lines, "the book on " + last + ", which has a line", b -> { b.financesYear(last, false); return null; }, false);
                lines.add(choice("...from " + last + " on", b -> { b.financesYear(last, true); return null; }));
                lines.add(choice("...on a year no line falls due in", b -> { b.financesYear(last + 1, false); return null; }));
                lines.add(choice("...and on the nearest again", financesOn("The book", null)));
                List<Class<?>> kinds = new ArrayList<>();
                for (Debt d : lasting) {
                    if (kinds.size() == IN_THE_PANEL || kinds.contains(d.getClass())) continue;
                    kinds.add(d.getClass());
                    bothForms(lines, "the line's page of " + pieceWords(d), lineOf(d), false);
                    bothForms(lines, "Close it now on " + pieceWords(d), closeOf(d), false);
                    lines.add(choice("...its face typed, 1,000,000", b -> { b.financesTyped(1, "1,000,000"); return null; }));
                    lines.add(choice("...a face it cannot read", b -> { b.financesTyped(1, "bogus"); return null; }));
                    lines.add(choice("...the box emptied, and the book again", b -> { b.financesTyped(1, ""); b.financesLine(null); return null; }));
                }
            }
            panelPaperLive(g, bench, panelTerm, panelLinked, "before the line choices", lines.size());
            pageReshapedCaused(g, bench, hub, 60, lines);
            panelPaperLive(g, bench, panelTerm, panelLinked, "after the line choices", 0);

            // The fund, its rule held still as 63's (fundHeld).
            check("fixture: the fund holds something to draw in the panel", !fx(bench::fundHoldings).isEmpty());
            fx(() -> { bench.fundOnShow(true); return null; });
            KeptBench.Page portfolio = fx(() -> bench.finances("the fund's Portfolio in the panel", "The city's fund", "Portfolio"));
            pageKeptCaused(g, bench, portfolio, 61);
            arrive(bench, portfolio);
            pageShows(g, bench, portfolio, 62);
            Runnable fundBack = fundHeld(g);
            try {
                fx(() -> { month(g); return null; });
                List<Choice> fund = new ArrayList<>();
                for (String page : KeptBench.financePages("The city's fund")) bothForms(fund, "the fund's " + page, fundOn(page), page.equals("Activity"));
                fund.add(choice("the fund's Portfolio again", fundOn("Portfolio")));
                fund.add(choice("every row that folds opened", b -> { b.fundUnfold(); return null; }));
                fund.add(choice("...and all of them closed", b -> { b.fundFoldsClosed(); return null; }));
                String share = lotOf(fx(bench::fundHoldings), "S:", List.of(), false), free = lastingBond(g, fx(bench::fundSecurities), List.of());
                check("fixture: a security held and a bond in reach to open in the panel (" + share + ", " + free + ")", share != null || free != null);
                for (String key : new String[] {share, free}) if (key != null) bothForms(fund, "the page of " + key, securityOf(key, "Portfolio"), true);
                pageReshapedCaused(g, bench, portfolio, 63, fund);
            } finally {
                fx(() -> { fundBack.run(); bench.fundOnShow(false); return null; });
            }
        } finally {
            fx(() -> { bench.narrow(false); return null; });
        }
    }

    /**
     * Borrow's own city, with a finite bank bid that clears the normal ask and leaves the fortyfold ask short.
     * WHY (KS1): a shared city's bidders crossed full/short between draws, adding the shortfall card's nodes to a reuse measurement.
     */
    static Game borrowCity() throws Exception {
        double cash = 1_000_000_000_000.0 * PriceLevel.FACTOR;
        Game g = new Game(GameFiles.scratch("keptcheck-borrow")) {
            @Override public Auction.Bidders auctionBidders(int months, double face) {
                return new Auction.Bidders(0, 0, 0, 0, 0, 0, 0, false, 0, cash * 2, 0);
            }
        };
        quietly(() -> { g.run(); return null; });
        g.setCashForTest(cash);
        g.getForeignAccounts().pinRate(1);
        g.getDebtManager().setAutopilot(false);
        g.getDebtManager().setPolicyRate(DebtManager.NEUTRAL_RATE);
        DebtQuote normal = g.quoteLongBond(cash / 6, 10, Game.BUILD_BOND_GRANULE);
        DebtQuote large = g.quoteLongBond(cash / 6 * 40, 10, Game.BUILD_BOND_GRANULE);
        check("fixture: Borrow's normal ask clears and its fortyfold ask is a real short sale",
                !normal.isEmpty() && !normal.auction().shortSale() && !large.isEmpty() && large.auction().shortSale());
        return g;
    }

    /** Borrow's choices on the finite-bid fixture. */
    static List<Choice> borrowChoices(Game g, KeptBench bench) throws Exception {
        List<String> moneys = KeptBench.borrowMoneys();
        double ask = fx(() -> Math.max(g.minimumIssueSize() * 4, g.getCash() / 6));
        List<Choice> out = new ArrayList<>();
        for (String kind : KeptBench.borrowKinds()) {
            List<Integer> terms = KeptBench.borrowTerms(kind);
            for (int term : kind.equals("Term") ? new int[]{terms.get(0), terms.get(terms.size() - 1)} : new int[]{terms.get(terms.size() / 2)}) {
                for (double a : kind.equals("Term") ? new double[]{0, ask, ask * 40} : new double[]{0, ask}) {
                    String tag = kind + " " + term + " asking " + (a == 0 ? "nothing" : a == ask ? "a sixth of the cash" : "forty times that");
                    out.add(choice("Borrow at home: " + tag, b -> {
                        b.financesOpen("Borrow", "At home");
                        b.financesBorrow(kind, term, moneys.get(0), a, false, false);
                        return null;
                    }));
                }
            }
        }
        out.add(choice("Borrow at home: asking for half the minimum issue (under it)", b -> {
            b.financesOpen("Borrow", "At home");
            b.financesBorrow("Term", 10, moneys.get(0), g.minimumIssueSize() / 2, false, false);
            return null;
        }));
        out.add(choice("Borrow at home: a bond asked callable", b -> {
            b.financesOpen("Borrow", "At home");
            b.financesBorrow("Term", 20, moneys.get(0), ask, true, false);
            return null;
        }));
        for (boolean fill : new boolean[]{false, true}) {
            out.add(choice("Borrow at home: the highest yield " + (fill ? "fill it" : "9%"), b -> {
                b.financesOpen("Borrow", "At home");
                b.financesBorrow("Term", 10, moneys.get(0), ask, false, false);
                b.financesCap(fill, .09);
                return null;
            }));
        }
        out.add(choice("Borrow at home: the highest yield back to fair + the tail", b -> { b.financesCapDefault(); return null; }));
        for (String typed : new String[]{"40B", "bogus", ""}) {
            out.add(choice("Borrow at home: typed \"" + typed + "\" in the ask's box", b -> {
                b.financesOpen("Borrow", "At home");
                b.financesBorrow("Term", 10, moneys.get(0), typed.equals("40B") ? ask : 0, false, false);
                b.financesAskTyped(typed.isEmpty() ? null : typed, typed.equals("bogus") ? "“bogus” is not an amount" : null);
                return null;
            }));
        }
        // Every choice above has the rarer settings open (UX15); here they are folded, and opened again.
        for (boolean open : new boolean[]{false, true}) {
            out.add(choice("Borrow at home: the rarer settings " + (open ? "opened again" : "folded"), b -> {
                b.financesOpen("Borrow", "At home");
                b.financesBorrow("Term", 10, moneys.get(0), ask, false, false);
                b.financesMore(open);
                return null;
            }));
        }
        for (String money : moneys) {
            for (boolean hold : new boolean[]{false, true}) {
                if (hold && !money.equals(moneys.get(0)) && !money.equals(moneys.get(moneys.size() - 1))) continue;
                out.add(choice("Borrow abroad: a bond in " + money + (hold ? ", the dollars held" : ""), b -> {
                    b.financesOpen("Borrow", "Abroad");
                    b.financesBorrow("Term", 10, money, ask, false, hold);
                    return null;
                }));
            }
        }
        out.add(choice("Borrow abroad: asking for a kind that is home's only falls back to a bond", b -> {
            b.financesOpen("Borrow", "Abroad");
            b.financesBorrow("Serial", 10, moneys.get(0), ask, false, false);
            return null;
        }));
        return out;
    }

    /** Sections 60's last part: the foreign default menu and the debt result menu, each an arrival and a month later. */
    static void financesMenus(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 60: the foreign default menu and the debt result menu ---");
        List<String> moneys = KeptBench.borrowMoneys();
        KeptBench.Page fd = fx(bench::foreignDefault);
        pageReshapedCaused(g, bench, fd, 60, List.of(choice("the foreign default menu with nothing owed abroad opened", b -> null)));
        double abroad = fx(() -> Math.max(g.minimumIssueSizeIn(moneys.get(0)) * 3, 1_000_000));
        String said = fx(() -> quietly(() -> bench.financesBook("Term", 10, abroad, true, moneys.get(0))));
        System.out.println("  borrowed abroad through the model: " + said.split("\n")[0]);
        pageReshapedCaused(g, bench, fd, 60, List.of(choice("the foreign default menu with debt abroad opened", b -> null)));
        KeptBench.Page dr = fx(bench::debtResult);
        pageReshapedCaused(g, bench, dr, 60, List.of(choice("the debt result menu (paper booked abroad) opened", b -> null)));
        double ask = fx(() -> Math.max(g.minimumIssueSize() * 3, g.getCash() / 40));
        for (String[] k : new String[][]{{"Note", "12"}, {"Term", "10"}, {"Linked", "10"}}) {
            String got = fx(() -> quietly(() -> bench.financesBook(k[0], Integer.parseInt(k[1]), ask, false, null)));
            System.out.println("  booked " + k[0] + " at home: " + got.split("\n")[0]);
            pageReshapedCaused(g, bench, dr, 60, List.of(choice("the debt result menu (" + k[0] + " booked at home) opened", b -> null)));
        }
        fx(() -> {
            bench.financesBookedNothing("Nothing sold: the bids do not reach it.");
            return null;
        });
        pageReshapedCaused(g, bench, dr, 60, List.of(choice("the debt result menu (nothing issued, the booking's words) opened", b -> null)));
        fx(() -> {
            bench.financesBookedNothing(null);
            return null;
        });
        pageReshapedCaused(g, bench, dr, 60, List.of(choice("the debt result menu (nothing issued, no words) opened", b -> null)));
    }

    /* ----- the city's fund ----- */

    /** The fund's pages by name (Portfolio, Search, Activity, Rules & cash). */
    static Hand fundOn(String page) {
        return b -> {
            b.fundPage(page);
            return null;
        };
    }

    /** The hand that opens a security's page by its lot key, from a page of the fund. */
    static Hand securityOf(String key, String from) {
        return b -> {
            b.fundOpen(key, from);
            return null;
        };
    }

    /** The hand that sets the ticket on the security open. */
    static Hand ticket(boolean buy, boolean byAmount, double amount, String kind, int steps, boolean review) {
        return b -> {
            b.fundTicket(buy, byAmount, amount, kind, steps, review);
            return null;
        };
    }

    /** The first lot key in `from` that starts with `prefix` and is not in `not` (and has no ":rescue" in it unless `rescue`), or null. */
    static String lotOf(List<String> from, String prefix, List<String> not, boolean rescue) {
        for (String key : from) if (key.startsWith(prefix) && !not.contains(key) && key.contains(":rescue") == rescue) return key;
        return null;
    }

    /** The months a lot the let-go month settled is watched through in 63: its page and its two reviews, a month landing after each. */
    static final int SETTLED_WATCH = 3;


    /** What 61 pays into a fund that holds nothing, in the city's smallest bond issues: a fund with something to buy whatever the treasury holds (FS5). */
    static final int FUND_PAY_IN_ISSUES = 200;

    /** How many months of the fund's transfer its cash is kept over while 63's choices are watched: the transfer is paid from cash, and nothing is sold for it (KF63). */
    static final int FUND_HELD_DUES = 3;

    /** The months, since fundHeld() began, that the fund's cash stood under FUND_HELD_DUES months' transfer after its top-up (WG1-R: none may). */
    static int fundShortMonths;

    /**
     * KF63: hold the rule over its default withdrawal and keep cash over FUND_HELD_DUES transfers.
     * It then neither buys new lots nor sells to meet the transfer; return the hand that restores it.
     */
    static Runnable fundHeld(Game g) throws Exception {
        Runnable before = afterMonth;
        int steps = fx(() -> g.getFund().getWithdrawalSteps());
        fundShortMonths = 0;
        Runnable topUp = () -> {
            TreasuryFund fund = g.getFund();
            double floor = FUND_HELD_DUES * TreasuryFund.dueAt(fund.getWithdrawalSteps(), g.fundValue(), 0);
            if (fund.getCash() < floor) {
                double pay = 2 * floor - fund.getCash();
                // WG1-R: the treasury has what it pays in (fundPayIn() pays what the treasury has). WG1-D's going-rate pin kept this city's treasury in
                // cash; on the default floor it stood at 0.0 by month 2,507, the pay-in moved nothing, the fund held 7.5e12 in cash of 1.06e16, the withdrawal
                // sold to pay (toRaise 9.4e13) and the let-go month settled no holding (0 of the 9 it settles with cash). A fund over its dues is the
                // fixture's to cause, not the path's to leave.
                if (g.getCash() < pay) g.setCashForTest(pay);
                g.fundPayIn(pay);
            }
            if (fund.getCash() < floor) fundShortMonths++;
        };
        fx(() -> {
            g.getFund().setWithdrawal((TreasuryFund.DEFAULT_WITHDRAWAL_STEPS + 1) * TreasuryFund.WITHDRAWAL_STEP);
            topUp.run();
            return null;
        });
        afterMonth = () -> {
            if (before != null) before.run();
            topUp.run();
        };
        return () -> {
            afterMonth = before;
            g.getFund().setWithdrawal(steps * TreasuryFund.WITHDRAWAL_STEP);
        };
    }

    /** Under fundHeld(), the rule let go (the default withdrawal: it buys) or held again (a step over it: it buys nothing), KF63. */
    static void fundRule(Game g, boolean letGo) {
        g.getFund().setWithdrawal((TreasuryFund.DEFAULT_WITHDRAWAL_STEPS + (letGo ? 0 : 1)) * TreasuryFund.WITHDRAWAL_STEP);
    }

    /** The bond among `from` and not in `not` that runs the longest (none of the rescue's), or null: a bond's page watched for a run of months must not be repaid in it (KF63). */
    static String lastingBond(Game g, List<String> from, List<String> not) throws Exception {
        return fx(() -> {
            String best = null;
            int most = -1;
            for (String key : from) {
                if (!key.startsWith("B:") || key.contains(":rescue") || not.contains(key)) continue;
                CorporateBond b = g.getBondMarket().bond(Integer.parseInt(key.substring(2)));
                int left = b == null ? 0 : b.remainingMonths(g.getMonth());
                if (left > most) {
                    most = left;
                    best = key;
                }
            }
            return best;
        });
    }

    /** The bond among `from` and not in `not` that runs the longest and that the world or the bank holds (none of the rescue's), or null: one a holder can sell into the fund's hand (KBM1, as KF63's). */
    static String soldBond(Game g, List<String> from, List<String> not) throws Exception {
        return fx(() -> {
            String best = null;
            int most = -1;
            for (String key : from) {
                if (!key.startsWith("B:") || key.contains(":rescue") || not.contains(key)) continue;
                CorporateBond b = g.getBondMarket().bond(Integer.parseInt(key.substring(2)));
                if (b == null || !(b.world() > FundLedger.DUST || b.bank() > FundLedger.DUST)) continue;
                if (b.remainingMonths(g.getMonth()) > most) {
                    most = b.remainingMonths(g.getMonth());
                    best = key;
                }
            }
            return best;
        });
    }

    /** How many months the bond under `key` runs from now, 0 when it is gone. */
    static int monthsLeft(Game g, String key) throws Exception {
        return fx(() -> {
            CorporateBond b = g.getBondMarket().bond(Integer.parseInt(key.substring(2)));
            return b == null ? 0 : b.remainingMonths(g.getMonth());
        });
    }

    /** Automatic bids already committed before a rule hold: the following market step must drain both books. */
    static long automaticFundBuys(Game g) {
        long bonds = g.getBondMarket().getBonds().stream().flatMap(b -> g.getBondMarket().bookOf(b).bids().stream())
                .filter(o -> BondMarket.FUND.equals(o.who())).count();
        return bonds + java.util.stream.IntStream.range(0, Equity.COMPANIES.length)
                .mapToLong(c -> g.getExchange().bookOf(c).bids().stream().filter(o -> Exchange.FUND.equals(o.who())).count()).sum();
    }

    /** Explicitly cancel the automatic strategy's outstanding commitments, leaving the hand's orders alone. */
    static int cancelAutomaticFundOrders(Game g) {
        int cancelled = 0;
        for (CorporateBond b : g.getBondMarket().getBonds()) cancelled += g.getBondMarket().bookOf(b).withdraw(BondMarket.FUND);
        for (int c = 0; c < Equity.COMPANIES.length; c++) cancelled += g.getExchange().bookOf(c).withdraw(Exchange.FUND);
        return cancelled;
    }

    /** Raw ownership, including a holding below the screen's DUST, and its share-unit denomination. */
    record FundShare(double units, double total, double split) { }

    /** A split may expose old dust; it cannot explain an increase in the fund's economic holding. */
    static boolean heldFundShare(FundShare before, double units, double total, double splitSince) {
        if (before == null || !(before.units() > 0 && before.total() > 0 && total > 0 && splitSince > 0)) return false;
        double stake = units / total, explained = before.units() * splitSince / total;
        // Only the rounding tails of the measured inputs and operations, never DUST as an ownership tolerance.
        double rounding = Math.ulp(units) / total + Math.ulp(before.units()) * splitSince / total
                + Math.ulp(stake) + Math.ulp(explained);
        return Double.isFinite(stake) && Double.isFinite(explained) && stake <= explained + rounding;
    }

    /** Section 63's held watch: physical ownership and every appended ledger row, observed before trimming can hide a buy. */
    static final class HeldFundWatch {
        final Map<String, FundShare> shares = new LinkedHashMap<>();
        final Map<String, Double> purchased = new LinkedHashMap<>();
        final List<String> buys = new ArrayList<>();
        long sequence;
        int openRows, month;
        final long openingBuys;
        boolean covered = true;

        HeldFundWatch(Game g) {
            for (int c = 0; c < Equity.COMPANIES.length; c++) {
                double total = g.getEquity().getShares(c), split = g.getExchange().getSplitFactor(c);
                shares.put(FundLedger.shareKey(Equity.COMPANIES[c]), new FundShare(g.getEquity().getCityMarketShares(c), total, split));
                shares.put(FundLedger.rescueKey(Equity.COMPANIES[c]), new FundShare(g.getEquity().getCityRescueShares(c), total, split));
            }
            FundLedger ledger = g.getFund().getLedger();
            for (FundLedger.Lot lot : ledger.getLots()) purchased.put(lot.key(), lot.bought() * g.getDenomination().getUnit());
            sequence = (long) ledger.getDropped() + ledger.getActivity().size();
            openRows = (int) ledger.getActivity().stream().filter(FundLedger.Activity::open).count();
            openingBuys = ledger.getActivity().stream().filter(a -> a.open() && a.buy()).count();
            month = g.getMonth();
        }

        void observe(Game g) {
            FundLedger ledger = g.getFund().getLedger();
            List<FundLedger.Activity> rows = ledger.getActivity();
            // Lifetime lot purchases survive activity trimming and increase even when a same-month BUY row aggregates.
            double unit = g.getDenomination().getUnit();
            for (FundLedger.Lot lot : ledger.getLots()) {
                double paid = lot.bought() * unit, before = purchased.getOrDefault(lot.key(), 0.0);
                double rounding = Math.ulp(paid) + Math.ulp(before);
                covered &= Double.isFinite(paid) && paid + rounding >= before;
                if (paid > before + rounding) buys.add(g.getMonth() + " " + lot.key() + " cumulative purchases " + before + " -> " + paid);
                purchased.put(lot.key(), paid);
            }
            long now = (long) ledger.getDropped() + rows.size(), appended = now - sequence;
            // With this much room beyond the preceding open rows, every newly appended row is retained at the tail.
            boolean complete = appended >= 0 && appended <= rows.size() && appended + openRows <= FundLedger.ACTIVITY_ROWS;
            covered &= complete && g.getMonth() >= month;
            if (complete) for (int i = rows.size() - (int) appended; i < rows.size(); i++) {
                FundLedger.Activity row = rows.get(i);
                if (FundLedger.BUY.equals(row.kind())) buys.add(row.month() + " " + row.key() + " hand=" + row.hand() + " money=" + row.money());
            }
            // Native automatic fills aggregate within one month; a later month always has its own row.
            for (FundLedger.Activity row : rows) if (row.month() > month && FundLedger.BUY.equals(row.kind())) {
                String bought = row.month() + " " + row.key() + " hand=" + row.hand() + " money=" + row.money();
                if (!buys.contains(bought)) buys.add(bought);
            }
            sequence = now;
            openRows = (int) rows.stream().filter(FundLedger.Activity::open).count();
            month = g.getMonth();
        }

        List<String> unexplained(Game g, List<String> opening, List<String> closing) {
            List<String> changed = new ArrayList<>(closing);
            changed.removeAll(opening);
            List<String> bad = new ArrayList<>();
            for (String key : changed) {
                FundShare before = shares.get(key);
                if (before == null) { bad.add(key); continue; } // Bonds, preferred and warrants keep the old membership law.
                boolean explained = false;
                for (int c = 0; c < Equity.COMPANIES.length; c++) {
                    boolean market = key.equals(FundLedger.shareKey(Equity.COMPANIES[c]));
                    if (!market && !key.equals(FundLedger.rescueKey(Equity.COMPANIES[c]))) continue;
                    double units = market ? g.getEquity().getCityMarketShares(c) : g.getEquity().getCityRescueShares(c);
                    explained = heldFundShare(before, units, g.getEquity().getShares(c), g.getExchange().getSplitFactor(c) / before.split());
                }
                if (!explained) bad.add(key);
            }
            return bad;
        }
    }

    /** Native register splits cross the UI threshold without buying; real buys and an unbooked increase remain red. */
    static void heldFundOwnershipFixture() throws Exception {
        System.out.println("\n--- 63: a split exposes old fund dust, never a new purchase ---");
        Game g = ShortSellingCheck.lineOff(new Game(GameFiles.scratch("kept-fund-ownership")));
        quietly(() -> { g.run(); return null; });
        double capital = 50_000 * PriceLevel.FACTOR;
        for (int c : new int[]{0, 1}) {
            double raised = g.getEquity().offer(c, capital, 0, g.getHouseholdBalance(), DebtManager.WORLD_BASE_RATE);
            Sector issuer = g.getSectors().byKey(Equity.COMPANIES[c]);
            issuer.addCash(raised);
            check("fixture: native offering lists " + Equity.COMPANIES[c] + " with its actual capital", raised == capital && g.getEquity().getShares(c) > 0);
        }
        g.getFund().setWithdrawal((TreasuryFund.DEFAULT_WITHDRAWAL_STEPS + 1) * TreasuryFund.WITHDRAWAL_STEP);
        g.fundPayIn(2 * TreasuryFund.OWNERSHIP_LIMIT * capital);
        quietly(() -> { g.toggleNextMonth(); return null; });
        Equity register = g.getEquity();
        Exchange exchange = g.getExchange();
        exchange.bookOf(0).withdrawAll();
        double price = exchange.fair(0), cash = g.getFund().getCash(), world = register.getForeignShares(0);
        exchange.tradeForCheck(0, Exchange.WORLD, OrderBook.Side.SELL, price, 1);
        List<OrderBook.Fill> fills = exchange.tradeForCheck(0, Exchange.FUND_HAND, OrderBook.Side.BUY, price, 1);
        double bought = fills.stream().mapToDouble(OrderBook.Fill::quantity).sum();
        check("fixture: one share is bought natively, with cash, world holding and ledger counterparts", bought == 1
                && register.getCityMarketShares(0) == 1 && g.getFund().getCash() == cash - price && register.getForeignShares(0) == world - 1
                && g.getFund().getLedger().lot(FundLedger.shareKey(Equity.COMPANIES[0])) != null);
        double stake = register.getCityMarketShares(0) / register.getShares(0), paid = g.getFund().getSharesBought();
        double down = FundLedger.DUST / (4 * register.getCityMarketShares(0));
        register.split(0, down);
        g.getFund().noteSplit(0, down, g.getMonth());
        check("native consolidation hides a still-owned share below the screen's DUST", register.getCityMarketShares(0) > 0
                && register.getCityMarketShares(0) < FundLedger.DUST && FundView.sharePosition(g, 0, false) == null);
        FundShare hidden = new FundShare(register.getCityMarketShares(0), register.getShares(0), exchange.getSplitFactor(0));
        double up = 8;
        register.split(0, up);
        g.getFund().noteSplit(0, up, g.getMonth());
        check("native split exposes the same owned share above DUST", register.getCityMarketShares(0) > FundLedger.DUST && FundView.sharePosition(g, 0, false) != null);
        check("the native splits preserve proportional ownership and record no purchase", Math.abs(register.getCityMarketShares(0) / register.getShares(0) - stake) <= Math.ulp(stake)
                && g.getFund().getSharesBought() == paid);
        double extra = register.getCityMarketShares(0);
        boolean unbooked = "unbooked".equals(System.getProperty("keptcheck.fundMutation"));
        if (unbooked) { register.moveForeign(0, -extra); register.moveCity(0, extra); }
        check("old dust exposed by a split has no unexplained normalized ownership increase", heldFundShare(hidden, register.getCityMarketShares(0), register.getShares(0), up));
        if (unbooked) { register.moveCity(0, -extra); register.moveForeign(0, extra); }

        // Fill the real ledger to its bound using real treasury transfers, so a new row keeps its length unchanged.
        double pay = g.getCash() / (4 * (FundLedger.ACTIVITY_ROWS + 2));
        quietly(() -> { for (int i = 0; i <= FundLedger.ACTIVITY_ROWS; i++) g.fundPayIn(pay); return null; });
        FundLedger ledger = g.getFund().getLedger();
        check("fixture: the native ledger has dropped rows and is at its bounded length", ledger.getDropped() > 0 && ledger.getActivity().size() == FundLedger.ACTIVITY_ROWS);
        HeldFundWatch watch = new HeldFundWatch(g);
        List<String> opening = FundView.positions(g).stream().map(FundView.Position::key).toList();
        int length = ledger.getActivity().size();
        if ("buy".equals(System.getProperty("keptcheck.fundMutation"))) {
            exchange.bookOf(1).withdrawAll();
            double at = exchange.fair(1);
            exchange.tradeForCheck(1, Exchange.WORLD, OrderBook.Side.SELL, at, 1);
            double filled = exchange.tradeForCheck(1, Exchange.FUND_HAND, OrderBook.Side.BUY, at, 1).stream().mapToDouble(OrderBook.Fill::quantity).sum();
            check("mutation fixture: a native buy fills into a previously unowned company", filled == 1 && register.getCityMarketShares(1) == 1);
        } else g.fundPayIn(pay);
        watch.observe(g);
        check("appending at the bound leaves the ledger length unchanged while its sequence advances", ledger.getActivity().size() == length && watch.covered);
        check("held watch records no new BUY activity, even when the bounded ledger drops a row", watch.buys.isEmpty());
        List<String> unexplained = watch.unexplained(g, opening, FundView.positions(g).stream().map(FundView.Position::key).toList());
        check("held watch acquires no previously unowned security", unexplained.isEmpty());

        // The automatic book can fill twice into one existing monthly BUY row: no append and no change of list length.
        exchange.bookOf(1).withdrawAll();
        double at = exchange.fair(1);
        exchange.tradeForCheck(1, Exchange.WORLD, OrderBook.Side.SELL, at, 1);
        double first = exchange.tradeForCheck(1, Exchange.FUND, OrderBook.Side.BUY, at, 1).stream().mapToDouble(OrderBook.Fill::quantity).sum();
        FundLedger.Activity automatic = ledger.getActivity().stream().filter(a -> FundLedger.BUY.equals(a.kind()) && !a.hand()
                && FundLedger.shareKey(Equity.COMPANIES[1]).equals(a.key()) && a.month() == g.getMonth()).findFirst().orElse(null);
        check("fixture: a native automatic buy creates its current-month row", first == 1 && automatic != null);
        HeldFundWatch aggregate = new HeldFundWatch(g);
        long beforeSequence = (long) ledger.getDropped() + ledger.getActivity().size();
        double rowMoney = automatic == null ? 0 : automatic.money();
        exchange.tradeForCheck(1, Exchange.WORLD, OrderBook.Side.SELL, at, 1);
        double second = exchange.tradeForCheck(1, Exchange.FUND, OrderBook.Side.BUY, at, 1).stream().mapToDouble(OrderBook.Fill::quantity).sum();
        check("a second native buy aggregates into that SAME row without appending", second == 1 && automatic != null && automatic.money() > rowMoney
                && ledger.getActivity().contains(automatic) && (long) ledger.getDropped() + ledger.getActivity().size() == beforeSequence);
        aggregate.observe(g);
        check("the cumulative purchase guard detects that native same-month fill", !aggregate.buys.isEmpty());
        HeldFundWatch finalHeld = new HeldFundWatch(g);
        if ("aggregate".equals(System.getProperty("keptcheck.fundMutation"))) {
            long prior = (long) ledger.getDropped() + ledger.getActivity().size();
            exchange.tradeForCheck(1, Exchange.WORLD, OrderBook.Side.SELL, at, 1);
            double third = exchange.tradeForCheck(1, Exchange.FUND, OrderBook.Side.BUY, at, 1).stream().mapToDouble(OrderBook.Fill::quantity).sum();
            check("mutation fixture: a THIRD native automatic buy fills the existing row without appending", third == 1
                    && (long) ledger.getDropped() + ledger.getActivity().size() == prior && ledger.getActivity().contains(automatic));
        } else g.fundPayIn(pay);
        finalHeld.observe(g);
        check("the final held watch records no BUY, including growth of an existing monthly row", finalHeld.buys.isEmpty());
    }

    /** Sections 61 to 63: the city's fund kept. */
    static void fund(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== The city's fund (KP5) ===");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        List<String> held = fx(bench::fundHoldings);
        if (held.isEmpty()) {
            // The fund has nothing: paid in, and told to buy through the model as the ticket's button does. FS5 (KP5-N): what is paid in is the
            // fixture's, not the treasury's - on OP1's city the treasury stood at nothing, half of it bought nothing and three months on the fund
            // held 0 lots - and a quarter of it stays in the fund's cash, so its transfer sells nothing it bought.
            fx(() -> quietly(() -> {
                double pay = Math.max(g.getCash() * .5, g.minimumIssueSize() * FUND_PAY_IN_ISSUES);
                if (g.getCash() < pay) g.setCashForTest(2 * pay);
                g.fundPayIn(pay);
                double each = g.fundCashFree() / 8;
                for (int c : new int[]{0, 1, 2, 3}) g.fundBuyShares(c, each, 0);
                List<CorporateBond> bonds = new ArrayList<>(g.getBondMarket().getBonds());
                for (int i = 0; i < Math.min(2, bonds.size()); i++) g.fundBuyBond(bonds.get(i).id(), each, 0);
                return null;
            }));
            fx(() -> {
                for (int i = 0; i < 3; i++) month(g);
                return null;
            });
            held = fx(bench::fundHoldings);
        }
        final List<String> holdings = held;
        List<String> securities = fx(bench::fundSecurities);
        System.out.println("  the fund holds " + holdings.size() + " lots; " + securities.size() + " securities in its reach");
        check("the fund holds something to draw (" + holdings.size() + " lots)", !holdings.isEmpty());
        // The month landing on the tab, as the real show method tells the fund (only then does the worth count on and a payment pop).
        fx(() -> {
            bench.fundOnShow(true);
            return null;
        });
        KeptBench.Page portfolio = fx(() -> bench.finances("the fund's Portfolio", "The city's fund", "Portfolio"));
        long t = System.nanoTime();
        pageKeptCaused(g, bench, portfolio, 61);
        arrive(bench, portfolio);
        pageShows(g, bench, portfolio, 62);
        t = took("Portfolio kept and shown", t);

        // 63: what reshapes the fund, with the fund's rule held still (fundHeld): only the choices reshape it.
        long beforeHold = fx(() -> automaticFundBuys(g));
        Runnable fundBack = fundHeld(g);
        check("holding the fund's rule preserves already-committed automatic bids", fx(() -> automaticFundBuys(g)) == beforeHold);
        // FS5 restart: the hold prevents new bids, but m2181's three existing bids can fill early in m2182,
        // before takeMonth withdraws old orders. Drain that real commitment before the no-new-lot watch.
        fx(() -> { month(g); return null; });
        long outstanding = fx(() -> automaticFundBuys(g));
        check("fixture: the held month drains outstanding automatic fund buys before 63's watch (" + beforeHold + " before, " + outstanding + " after)", outstanding == 0);
        List<String> lots = fx(bench::fundHoldings);
        KeptBench.Page tab = fx(() -> bench.finances("the city's fund", "The city's fund", "Portfolio"));
        List<Choice> pages = new ArrayList<>();
        // A bond the fund holds, its page from Portfolio and from Search, first: while the rule is held still the fund's bonds only fall due
        // (FB6's played city held none by the security pages below), so it is the bond held that runs longest as the hold begins, and it must
        // run past the month after its second page (KF63).
        String bond = lastingBond(g, lots, List.of());
        if (bond == null || monthsLeft(g, bond) <= 2) {
            // KBM1: where the fund holds none, a lasting bond in its reach for the buy below is the market's caused (on main's city the fund
            // holds one, and nothing here runs).
            fx(() -> KeptBondMarket.cause(g, "section 62", 1, true, 0));
            // FS5 (KP5-N): a bond held is caused, not found - on OP1's city the fund held no lot and the watch had no bond. The bond in the fund's
            // reach that runs the longest is bought through the model, as the ticket's button buys, and its month played with the rule held still.
            // KBM1: the one the world or the bank holds, bought at its model price for half of what that holder holds; when no seller came in
            // its month the holder sells into the hand's bid on the bond's own book, as KF63's does (settleFundBid), so it fills whole; the
            // next month's step withdraws the order and closes its row (TreasuryFund.closePosted), so no BUY is open for the held watch below.
            String reachBond = soldBond(g, fx(bench::fundSecurities), lots);
            if (reachBond != null) {
                fx(() -> quietly(() -> {
                    int id = Integer.parseInt(reachBond.substring(2));
                    CorporateBond cb = g.getBondMarket().bond(id);
                    double price = g.getBondMarket().modelPrice(cb, g.getMonth());
                    double holder = cb.world() > FundLedger.DUST ? cb.world() : cb.bank();
                    if (price > 0) g.fundBuyBond(id, Math.min(g.fundCashFree() / 10, holder / 2 * price), price);
                    else g.fundBuyBond(id, g.fundCashFree() / 10, 0);
                    month(g);
                    TreasuryFund.HandOrder bid = null;
                    for (TreasuryFund.HandOrder o : g.getFund().getPosted()) if (o.bond() && o.buy() && o.bondId() == id) bid = o;
                    if (bid != null && bid.filled() < bid.units()) settleFundBid(g.getBondMarket(), g.getBondMarket().bond(id), bid);
                    month(g);
                    return null;
                }));
                lots = fx(bench::fundHoldings);
                bond = lastingBond(g, lots, List.of());
            }
            System.out.println("  the fund held no bond that lasts: " + reachBond + " bought through the model, and held: " + bond);
        }
        if (bond != null) {
            pages.add(acting("the page of " + bond + " from Portfolio", securityOf(bond, "Portfolio")));
            pages.add(acting("the page of " + bond + " from Search", securityOf(bond, "Search")));
        }
        int bondLeft = bond == null ? 0 : monthsLeft(g, bond);
        check("fixture: the fund holds a bond, " + bond + ", that runs " + bondLeft + " months, past the 2 months its pages are watched", bondLeft > 2);
        HeldFundWatch heldWatch = fx(() -> new HeldFundWatch(g));
        check("fixture: no previously opened BUY can fill during the held watch", heldWatch.openingBuys == 0);
        Runnable beforeWatch = afterMonth;
        afterMonth = () -> {
            if (beforeWatch != null) beforeWatch.run();
            heldWatch.observe(g);
        };
        for (String page : KeptBench.financePages("The city's fund")) {
            // (Activity's rows are the month's events: see the Activity choices below.)
            pages.add(page.equals("Activity") ? acting("the fund's " + page, fundOn(page)) : choice("the fund's " + page, fundOn(page)));
        }
        pages.add(choice("the fund's Portfolio again", fundOn("Portfolio")));
        // The folds and the rows that open: a bond issuer's, "and N more", the closed lots, the paid-in fold, an activity line that groups.
        pages.add(new Choice("every row that folds opened on Portfolio", b -> {
            b.fundPage("Portfolio");
            return b.fundUnfold() > 0 ? null : "the Portfolio has no row that folds";
        }, true));
        pages.add(choice("...and all of them closed", b -> { b.fundFoldsClosed(); return null; }));
        pages.add(choice("the closed lots' fold opened (the page changes if the fund has closed lots)", b -> { b.fundFold("fund:closed", true); return null; }));
        pages.add(choice("...and closed", b -> { b.fundFold("fund:closed", false); return null; }));
        pages.add(choice("Rules & cash", fundOn("Rules & cash")));
        pages.add(new Choice("the paid-in fold opened", b -> { b.fundFold("fund:life", true); return null; }, true, false,
                b -> { b.fundFold("fund:life", false); return null; }));
        pages.add(choice("...and closed", b -> { b.fundFold("fund:life", false); return null; }));
        for (double ask : new double[]{1_000_000, 50_000_000_000.0, 0}) {
            pages.add(choice("PAY IN, DRAW OUT asking " + ask, b -> { b.fundAsk(ask); return null; }));
        }
        pageReshapedCaused(g, bench, tab, 63, pages);
        t = took("the fund's pages and folds", t);

        // Search: the words and the chips; Activity: the groups, the months, the lines that group.
        List<Choice> search = new ArrayList<>();
        // A bond named by its number, one row, on each chip, then the market's first page.
        String oneBond = lotOf(securities, "B:", List.of(), false);
        String word = oneBond == null ? "bond" : "#" + oneBond.substring(2);
        for (String filter : KeptBench.fundFilters()) {
            search.add(choice("Search \"" + word + "\" on the " + filter + " chip", b -> {
                b.fundPage("Search");
                b.fundSearch(word, filter);
                return null;
            }));
        }
        search.add(choice("Search \"zzzzqq\", which nothing matches", b -> { b.fundSearch("zzzzqq", "All"); return null; }));
        search.add(choice("Search put back", b -> { b.fundSearch("", "All"); return null; }));
        // Activity's rows are keyed by their words, and a line of the record names the bond it is about as the book names it now: in the month a
        // bond with a long record is repaid, every line of it reads other words and is made new (59 rows, 611 nodes of 2,700 in this city at month 615).
        // That is the page showing the month's events, not a page rebuilt, so the share of its nodes a month hands back is printed there and not asserted.
        for (String group : KeptBench.fundGroups()) {
            search.add(acting("Activity, " + group + ", the latest twelve months", b -> {
                b.fundPage("Activity");
                b.fundActivity(group, fundDial("ACTIVITY_MONTHS"));
                return null;
            }));
        }
        search.add(acting("Activity's grouped lines opened (the rule's trades of a month, when it made some)", b -> {
            b.fundPage("Activity");
            b.fundUnfold();
            return null;
        }));
        search.add(acting("...and closed", b -> { b.fundFoldsClosed(); return null; }));
        pageReshapedCaused(g, bench, tab, 63, search);
        fundLists(g, bench, tab);
        fundWarrantRow();
        fundWriteDowns();
        t = took("Search and Activity", t);

        // A security's page, from Portfolio and from Search, with the ticket's choices.
        List<String> none = List.of();
        // (The fund's lots and reach as they stand now, after 63's months; the bond held was watched first, above. The free bond is the one
        // that runs the longest: a bond repaid while its page is watched is a page the model reshaped, FB6's free bond.)
        List<String> heldNow = fx(bench::fundHoldings), reach = fx(bench::fundSecurities);
        String share = lotOf(heldNow, "S:", none, false), rescue = lotOf(heldNow, "S:", none, true);
        String freeShare = lotOf(reach, "S:", heldNow, false), freeBond = lastingBond(g, reach, heldNow);
        System.out.println("  securities drawn: a share held " + share + ", a bond held " + bond + " (on the fund's pages, above), the rescue book "
                + rescue + ", a share not held " + freeShare + ", a bond not held " + freeBond);
        List<Choice> security = new ArrayList<>();
        for (String key : new String[]{share, rescue, freeShare, freeBond}) {
            if (key == null) continue;
            // (A security's page lists its own record, a dozen lines of the month's events: the nodes a month makes there are the new lines.)
            security.add(acting("the page of " + key + " from Portfolio", securityOf(key, "Portfolio")));
            security.add(acting("the page of " + key + " from Search", securityOf(key, "Search")));
        }
        // The ticket's choices on a share held (buy and sell, by amount and by quantity, the kinds of price, the review) and, fewer, on a bond not held.
        for (String key : new String[]{share, freeBond}) {
            if (key == null) continue;
            security.add(acting("the page of " + key + " (the ticket fresh)", securityOf(key, "Portfolio")));
            for (boolean buy : new boolean[]{true, false}) {
                for (boolean byAmount : new boolean[]{true, false}) {
                    for (String kind : KeptBench.fundPriceKinds()) {
                        if (!kind.equals("fair") && !kind.equals("own") && !(kind.equals("bid") && buy && byAmount)) continue;
                        if (!byAmount && !kind.equals("fair")) continue;
                        if (key == freeBond && (!byAmount || !kind.equals("fair"))) continue;
                        for (boolean review : new boolean[]{false, true}) {
                            if (review && kind.equals("last")) continue;
                            security.add(choice(key + ": " + (buy ? "buy" : "sell") + (byAmount ? " by amount at " : " by quantity at ") + kind
                                    + (review ? ", at its review" : ""), ticket(buy, byAmount, byAmount ? 25_000 : 12, kind, kind.equals("own") ? 3 : 0, review)));
                        }
                    }
                }
            }
        }
        if (freeBond != null) {
            // (Choice i is drawn and then a month lands, its (i + 1)th: the bond is on the market through the month after its last choice.)
            int last = -1;
            for (int i = 0; i < security.size(); i++) if (security.get(i).name().contains(freeBond + " ") || security.get(i).name().contains(freeBond + ":")) last = i;
            int left = monthsLeft(g, freeBond);
            check("fixture: " + freeBond + " runs " + left + " months, past the " + (last + 1) + " months its page is watched", left > last + 1);
        }
        pageReshapedCaused(g, bench, tab, 63, security);
        List<String> lotsAfter = fx(bench::fundHoldings);
        fx(() -> { heldWatch.observe(g); return null; });
        afterMonth = beforeWatch;
        final List<String> openingLots = lots;
        List<String> bought = fx(() -> heldWatch.unexplained(g, openingLots, lotsAfter));
        check("the held watch observes every appended ledger row before it could be trimmed", heldWatch.covered);
        check("the held rule records no new BUY activity through 63's choices (" + heldWatch.buys + ")", heldWatch.buys.isEmpty());
        check("fixture: the fund's rule held still through 63's choices, no security it did not already own (" + lots.size() + " lots, then "
                + lotsAfter.size() + (bought.isEmpty() ? "" : "; new " + bought) + ")", bought.isEmpty());

        // KBM1: the bond the hand bids for below, held by the world or the bank and not the fund, is the market's caused.
        fx(() -> KeptBondMarket.cause(g, "KF63", 1, true, 0));
        // KF63 (PO1-notes: "a newly settled holding exposing book fields must receive deliberate coverage"; the 88.7% red was a lot settling
        // while its page was watched): the rule let go for one month, on Portfolio with every row that folds open, so that its buys settle
        // holdings the fund did not hold; then held again, and the months after it counted - Portfolio with the rows it settled, a settled
        // lot's page, and its ticket at its buy and sell review.
        List<String> letGoFrom = new ArrayList<>(), settled = new ArrayList<>(), handOrdered = new ArrayList<>();
        String[] watched = {null};
        int[] watchedLeft = {0};
        List<Choice> settles = new ArrayList<>();
        settles.add(acting("the rule let go a month, every row that folds opened on Portfolio: its buys settle holdings", b -> {
            letGoFrom.clear();
            letGoFrom.addAll(b.fundHoldings());
            fundRule(g, true);
            // FS5 (KFP1): the settlement caused, on the bond's own book. The hand bids for the bond in the fund's reach that it does not hold, that
            // runs the longest past the watch and that the world or the bank holds; the month's step posts the bid at the bond's value, where it
            // rests until a seller comes (BondCheck's fixture) - on this city none came in six months of a bond's and a share's bids (FS5's run 2),
            // nor to the rule's own (main's KFP1). So the holder sells into it (BondMarket.tradeForCheck, the book's own Settle: the face, the fund's
            // cash, the ledger's lot and the hand's fill all move as a trade moves them), and the fund holds a lot it did not hold.
            String free = null;
            int most = SETTLED_WATCH + 1;
            for (String key : b.fundSecurities()) {
                if (!key.startsWith("B:") || key.contains(":rescue") || letGoFrom.contains(key)) continue;
                CorporateBond cb = g.getBondMarket().bond(Integer.parseInt(key.substring(2)));
                if (cb == null || !(cb.world() > FundLedger.DUST || cb.bank() > FundLedger.DUST)) continue;
                int left = cb.remainingMonths(g.getMonth());
                if (left > most) {
                    most = left;
                    free = key;
                }
            }
            if (free == null) return "the fund's reach has no bond it does not hold that the world or the bank holds, running past the watch";
            int id = Integer.parseInt(free.substring(2));
            handOrdered.add(free);
            g.fundBuyBond(id, g.fundCashFree() / 10, 0);
            month(g);
            CorporateBond cb = g.getBondMarket().bond(id);
            TreasuryFund.HandOrder bid = null;
            for (TreasuryFund.HandOrder o : g.getFund().getPosted()) if (o.bond() && o.buy() && o.bondId() == id) bid = o;
            List<OrderBook.Fill> fills = settleFundBid(g.getBondMarket(), cb, bid);
            List<String> came = new ArrayList<>(b.fundHoldings());
            came.removeAll(letGoFrom);
            System.out.printf("  the rule let go; the hand bid for %s (%d months left; %s): %s; lots it did not hold: %s%n",
                    free, most, bid == null ? "no bid posted" : String.format("posted %.4g at %.4f", bid.units(), bid.price()), fills, came);
            if (came.isEmpty()) return "the book's seller settled no new holding for the fund";
            b.fundPage("Portfolio");
            b.fundUnfold();
            return null;
        }));
        settles.add(choice("...the rule held again, Portfolio with the holdings its month settled, every row that folds opened", b -> {
            fundRule(g, false);
            int cancelled = cancelAutomaticFundOrders(g);
            check("fixture: the held-again watch explicitly cancels automatic commitments (" + cancelled + "), leaving no automatic bid",
                    automaticFundBuys(g) == 0);
            settled.clear();
            settled.addAll(b.fundHoldings());
            settled.removeAll(letGoFrom);
            b.fundPage("Portfolio");
            b.fundUnfold();
            return settled.isEmpty() ? "the month the rule was let go settled no holding" : null;
        }));
        settles.add(choice("the page of a holding the let-go month settled, from Portfolio", b -> {
            if (settled.isEmpty()) return "the month the rule was let go settled no holding";
            // (The settled bond that runs the longest, as the free bond is: a bond repaid while its page is watched is a page the model
            // reshaped - REV-FB6-1's first run took the first settled, #3089, repaid at par a month later. A share when no bond settled.)
            String pick = null;
            int most = -1;
            for (String k : settled) {
                if (!k.startsWith("B:") || k.contains(":rescue")) continue;
                CorporateBond cb = g.getBondMarket().bond(Integer.parseInt(k.substring(2)));
                int left = cb == null ? 0 : cb.remainingMonths(g.getMonth());
                if (left > most) {
                    pick = k;
                    most = left;
                }
            }
            if (pick == null) {
                pick = settled.get(0);
                most = Integer.MAX_VALUE;
            }
            watched[0] = pick;
            watchedLeft[0] = most;
            b.fundOpen(pick, "Portfolio");
            return null;
        }));
        settles.add(choice("...its ticket, buy by amount at fair, at its review", ticket(true, true, 25_000, "fair", 0, true)));
        settles.add(choice("...its ticket, sell by amount at fair, at its review", ticket(false, true, 25_000, "fair", 0, true)));
        pageReshapedCaused(g, bench, tab, 63, settles);
        List<String> lotsLast = fx(bench::fundHoldings);
        List<String> other = new ArrayList<>(lotsLast);
        other.removeAll(lotsAfter);
        other.removeAll(settled);
        // (The hand's own orders are good for a month on the book, and may fill after the rule is held again: the rule's are what is held.)
        other.removeAll(handOrdered);
        check("fixture: the month the rule was let go settled holdings the fund did not hold, a settled lot's page and review watched after it ("
                + settled.size() + " settled)", !settled.isEmpty());
        // (Its page and its two reviews: choice i is drawn and then a month lands, so the lot is held through the month after the third.)
        check("fixture: the settled lot watched, " + watched[0] + ", runs " + (watchedLeft[0] == Integer.MAX_VALUE ? "on (a share)" : watchedLeft[0] + " months")
                + ", past the " + SETTLED_WATCH + " months its page is watched", watchedLeft[0] > SETTLED_WATCH);
        check("fixture: the rule held again after its month, no lot but the ones it settled (" + lotsAfter.size() + " lots, then " + lotsLast.size()
                + (other.isEmpty() ? "" : "; new " + other) + ")", other.isEmpty());
        check("fixture: the fund's cash stood over " + FUND_HELD_DUES + " months' transfer in every month 63 watched, so nothing was sold to pay it (" + fundShortMonths + " months under)",
                fundShortMonths == 0);
        fx(() -> {
            fundBack.run();
            return null;
        });
        took("the securities", t);
        fx(() -> {
            bench.fundOnShow(false);
            bench.fundPage("Portfolio");
            return null;
        });
    }

    /** FS5/KFP1: isolate the posted hand bid from rival bids, then cause its counterparty through the book's real settlement. */
    static List<OrderBook.Fill> settleFundBid(BondMarket market, CorporateBond bond, TreasuryFund.HandOrder bid) {
        if (bond == null || bid == null) return List.of();
        OrderBook book = market.bookOf(bond);
        for (String who : book.bids().stream().map(OrderBook.Order::who).distinct().toList())
            if (!BondMarket.FUND_HAND.equals(who)) book.withdraw(who);
        String seller = bond.world() > FundLedger.DUST ? BondMarket.WORLD : BondMarket.BANK;
        double held = BondMarket.WORLD.equals(seller) ? bond.world() : bond.bank();
        double quantity = Math.min(held, Math.max(0, bid.units() - bid.filled()));
        return quantity > FundLedger.DUST ? market.tradeForCheck(bond, seller, OrderBook.Side.SELL, bid.price(), quantity) : List.of();
    }

    /** The screen's own paging dials, also used by the bench's package-private hands. */
    static int fundDial(String name) throws Exception {
        java.lang.reflect.Field field = Class.forName("ham.citybuildersim.ui.FundScreen").getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(null);
    }

    /** Search rows in their on-screen order, leaving section heads and the paging control out. */
    static List<javafx.scene.layout.HBox> fundResultRows(KeptBench bench) {
        javafx.scene.Node first = bench.nodesOnPage().stream().filter(n -> n instanceof javafx.scene.layout.HBox box
                && box.getOnMouseClicked() != null && box.getChildren().stream().anyMatch(c -> c instanceof javafx.scene.control.Label l
                && "›".equals(l.getText()))).findFirst().orElse(null);
        if (first == null) return List.of();
        return ((javafx.scene.layout.Pane) first.getParent()).getChildren().stream()
                .filter(n -> n instanceof javafx.scene.layout.HBox && n.getOnMouseClicked() != null)
                .map(n -> (javafx.scene.layout.HBox) n).toList();
    }

    /** The names in Search have the market's original order, including a held lot repeated in its market section. */
    static void fundSearchPage(Game g, KeptBench bench, int limit) {
        List<FundView.Hit> hits = FundView.search(g, bench.fundSearchBox().getText(), "All");
        List<javafx.scene.layout.HBox> rows = fundResultRows(bench);
        List<String> names = new ArrayList<>();
        for (var row : rows) {
            var lead = (javafx.scene.layout.HBox) row.getChildren().get(0);
            var named = (javafx.scene.layout.VBox) lead.getChildren().get(1);
            names.add(((javafx.scene.control.Label) named.getChildren().get(0)).getText());
        }
        int shown = Math.min(limit, hits.size());
        check("Search shows the first " + shown + " results in their market order", names.equals(hits.subList(0, shown).stream().map(FundView.Hit::name).toList()));
        String more = bench.chipWith(s -> s.startsWith("Show more · "));
        check("Search says exactly how many results are left, and its last page has no Show more",
                shown == hits.size() ? more == null : ("Show more · " + (hits.size() - shown) + " left").equals(more));
    }

    /** FP1's real sale, income and contribution in one older year cause the summary's different money columns. */
    static void fundYearNet(Game g) throws Exception {
        TreasuryFund.State saved = g.getFund().toState();
        try {
            FundLedger ledger = g.getFund().getLedger();
            ledger.reset();
            int first = g.getMonth() - 36;
            while (CityCalendar.monthOfYear(first) != 1) first++;
            String company = Equity.COMPANIES[0];
            ledger.boughtShare(company, false, 100, 2, 2, first);
            ledger.soldShare(company, true, 25, 5, 0, 100, 0, 0, first + 1);
            ledger.soldShare(company, true, 25, 1, 0, 75, 0, 0, first + 2);
            ledger.dividend(company, 12, 0, first + 3);
            ledger.flow(FundLedger.PAY_IN, 1_000, true, first + 3);
            ledger.flow(FundLedger.DRAW_OUT, 200, true, first + 3);
            int recentMonths = fundDial("ACTIVITY_MONTHS");
            int recent = g.getMonth() - recentMonths + 1;
            ledger.flow(FundLedger.PAY_IN, 1, true, recent - 1);
            ledger.flow(FundLedger.PAY_IN, 1, true, recent);
            ledger.flow(FundLedger.PAY_IN, 1, true, g.getMonth());
            FundView.ActivityRecord record = FundView.activityRecord(g, "All", recentMonths);
            int fixtureYear = CityCalendar.yearOf(first);
            FundView.ActivityYear year = record.years().stream().filter(y -> y.year() == fixtureYear).findFirst().orElseThrow();
            List<FundLedger.Activity> rows = ledger.getActivity().stream().filter(r -> CityCalendar.yearOf(r.month()) == year.year()).toList();
            double realized = rows.stream().mapToDouble(FundLedger.Activity::realized).sum();
            double income = rows.stream().filter(r -> FundLedger.DIVIDEND.equals(r.kind())).mapToDouble(FundLedger.Activity::money).sum();
            double paidIn = rows.stream().filter(r -> FundLedger.PAY_IN.equals(r.kind())).mapToDouble(FundLedger.Activity::money).sum();
            check("the older year's fixture has profitable and loss-making sales, income and a contribution",
                    realized != 0 && income > 0 && paidIn > 0 && rows.stream().anyMatch(r -> r.realized() < 0));
            check("the year's net is its ledger's realized gains plus income, with contributions and principal excluded",
                    year.net() == realized + income && year.net() != realized + income + paidIn);
            check("the year's count is its distinct recorded months", year.months() == rows.stream().map(FundLedger.Activity::month).distinct().count());
            check("Activity's latest twelve months include the boundary month and keep the preceding one behind a year fold",
                    record.recent().stream().map(FundView.Line::month).toList().equals(List.of(g.getMonth(), recent))
                    && record.years().stream().flatMap(y -> y.lines().stream()).anyMatch(l -> l.month() == recent - 1));
            List<FundView.Line> all = new ArrayList<>(record.recent());
            for (FundView.ActivityYear older : record.years()) all.addAll(older.lines());
            check("every Activity line occurs in exactly one period, in its original order", all.equals(FundView.activity(g, "All", null)));
            FundView.ActivityRecord money = FundView.activityRecord(g, FundView.MONEY, recentMonths);
            check("the Money chip's older years have zero realized-plus-income net", money.years().stream().allMatch(y -> y.net() == 0));
        } finally {
            g.getFund().restore(saved);
        }
    }


    /**
     * FB6 (LX1's two Search lines): the fund's Search list made longer than two of its pages. The list is the market, every listed share and
     * live bond (a held lot twice), and a played city can hold fewer: LX1's 600-month city had 61 against 2 x SEARCH_ROWS, and Show more never
     * reached a third page. KBM1: the city's own bond market sells minimum-size bonds of a sector at the market's quote for it, the proceeds
     * handed to the issuer's till as a bond's are, the books closed around each, until the list is long enough (KeptBondMarket.cause; until
     * KBM1 it copied an existing bond's issuer and coupon, so on MED4's empty market it sold nothing). Returns how many it sold.
     */
    static int searchPagesLong(Game g, int rows) throws Exception {
        return fx(() -> KeptBondMarket.cause(g, "Search", 1, false, rows * 2));
    }

    /**
     * FB6 (LX1's Activity line): the fund's record given lines in two older years. The Activity page folds each line older than ACTIVITY_MONTHS
     * by its year, and a played city's record can hold one such year (FundLedger keeps its newest ACTIVITY_ROWS lines, and a rule that trades
     * every month fills them within two years: LX1's city); the fixture writes a pay-in line of a thousand in the month before the window and
     * one a year before that, as fundYearNet writes its year. Returns how many it wrote.
     */
    static int olderYears(Game g) throws Exception {
        return fx(() -> {
            int recentMonths = fundDial("ACTIVITY_MONTHS");
            if (FundView.activityRecord(g, "All", recentMonths).years().size() > 1) return 0;
            FundLedger ledger = g.getFund().getLedger();
            int older = g.getMonth() - recentMonths;
            ledger.flow(FundLedger.PAY_IN, 1, true, older - TreasuryFund.YEAR_MONTHS);
            ledger.flow(FundLedger.PAY_IN, 1, true, older);
            return 2;
        });
    }
    /** The Show more presses and then the months section 63 watches the longest issuer's expanded search over (RES3). */
    static final int SHOW_MORE_PRESSES = 2, SHOW_MORE_MONTHS = 3;

    /** A normal minimum-size issue, paid by native bidders and credited once, as Game.sectorInvestor() credits its returned proceeds (KeptBondMarket.issue, its books closed around it). */
    static CorporateBond searchIssue(Game g, String key) {
        CorporateBond bond = KeptBondMarket.issue(g, key, "Search");
        if (bond == null) throw new IllegalStateException("Search fixture's quoted minimum-size issue raised no new contract/proceeds for " + key + " at m" + g.getMonth());
        return bond;
    }

    /** This independent city's native month must not invoke the played city's afterMonth cash maintenance. */
    static void searchFixtureMonth(Game g) {
        PrintStream real = System.out;
        System.setOut(QUIET);
        try { g.toggleNextMonth(); } finally { System.setOut(real); }
    }

    /** Cause the long named query at the probe's fixed early month; funding every minimum issue remains a hard native premise. */
    static Game searchFixture(int rows) {
        Game town = LongPlaytest.probeTodayCity(GameFiles.scratch("kept-search-issue"), null);
        town.getBusinessInvestment().holdSector(Sectors.RETAIL);
        TreasuryFund fund = town.getFund();
        fund.setWithdrawal((TreasuryFund.DEFAULT_WITHDRAWAL_STEPS + 1) * TreasuryFund.WITHDRAWAL_STEP);
        double treasury = town.getCash(), cash = fund.getCash();
        double paid = town.fundPayIn(Math.min(Math.max(0, treasury), 2 * town.minimumIssueSize()));
        check("fixture: Search's fund is founded by the native treasury transfer, with both cash counterparts",
                paid > 0 && town.getCash() == treasury - paid && fund.getCash() == cash + paid);
        if (!(paid > 0)) throw new IllegalStateException("Search fixture's real treasury has no cash to found its fund");
        int opening = town.getMonth(), shown = (SHOW_MORE_PRESSES + 1) * rows;
        for (int issue = 0; issue <= shown; issue++) searchIssue(town, Sectors.RETAIL);
        check("fixture: Search's normal minimum-size long-list issues leave the probe in its fixed opening month", town.getMonth() == opening);
        System.out.println("  Search fixture: " + (shown + 1) + " native minimum-size issues at m" + opening
                + ", query Retail includes Luxury Retail, watch through m" + (opening + SHOW_MORE_MONTHS));
        return town;
    }

    /** Every query-matching live contract is followed by id, including Luxury Retail and any native shortfall issues. */
    record SearchContract(String issuer, int maturity, double face, double writtenOff) { }

    /** Inventory actual hits and matching live contracts; no maturity or lost hit may supply growth, and native face moves stay visible. */
    static void searchInventory(Game g, String named, int through, Map<Integer, SearchContract> tracked, java.util.Set<String> previousHits) {
        BondMarket market = g.getBondMarket();
        List<FundView.Hit> hits = FundView.search(g, named, "Bonds");
        java.util.Set<String> keys = new java.util.LinkedHashSet<>();
        java.util.Set<Integer> actual = new java.util.LinkedHashSet<>(), expected = new java.util.LinkedHashSet<>();
        boolean valid = true, notDue = true, survive = true;
        System.out.println("  Search inventory at m" + g.getMonth() + ", query " + named + ", " + hits.size() + " actual hits, watch through m" + through);
        for (FundView.Hit hit : hits) {
            CorporateBond bond = market.bond(hit.bondId());
            valid &= keys.add(hit.key());
            System.out.println("    " + hit.key() + " " + hit.kind() + " | " + hit.issuer() + " | due m" + hit.maturity()
                    + " | live face " + (bond == null ? 0 : bond.face()) + " | written off " + (bond == null ? 0 : bond.writtenOff()));
            if (FundView.BOND.equals(hit.kind())) {
                actual.add(hit.bondId());
                valid &= bond != null && bond.face() > 0 && !bond.isMatured(g.getMonth())
                        && bond.issuer().equals(hit.issuer()) && bond.maturityMonth() == hit.maturity();
            } else {
                FundLedger.Lot lot = g.getFund().getLedger().lot(hit.key());
                valid &= FundView.CLOSED.equals(hit.kind()) && bond == null && lot != null && lot.isClosed();
            }
        }
        // This native market inventory does not obtain its ids from the named-query getter under test.
        for (FundView.Hit hit : FundView.market(g)) {
            if (!FundView.BOND.equals(hit.kind()) || !FundView.matches(hit, named.toLowerCase(java.util.Locale.ROOT))) continue;
            CorporateBond bond = market.bond(hit.bondId());
            expected.add(bond.id());
            notDue &= bond.maturityMonth() > through;
            tracked.putIfAbsent(bond.id(), new SearchContract(bond.issuer(), bond.maturityMonth(), bond.face(), bond.writtenOff()));
        }
        for (var entry : tracked.entrySet()) {
            CorporateBond bond = market.bond(entry.getKey());
            SearchContract before = entry.getValue();
            if (bond != null && (bond.face() != before.face() || bond.writtenOff() != before.writtenOff()))
                System.out.println("    native face movement B:" + bond.id() + " at m" + g.getMonth() + ": face " + before.face() + " -> " + bond.face()
                        + ", written off " + before.writtenOff() + " -> " + bond.writtenOff());
            survive &= bond != null && bond.face() > 0
                    && bond.issuer().equals(before.issuer()) && bond.maturityMonth() == before.maturity() && !bond.isMatured(g.getMonth());
        }
        check("fixture: Search inventories every actual query hit and every matching live contract, including Luxury Retail", valid && actual.equals(expected));
        check("fixture: every query-matching live contract matures strictly after the fixed three-month watch", notDue);
        check("fixture: no watched query hit disappears and every tracked native contract keeps its issuer and future maturity",
                survive && keys.containsAll(previousHits));
        previousHits.addAll(keys);
    }

    /**
     * Section 63 (RES3): Show more on the longest issuer's search hands back every row on show and makes only the next SEARCH_ROWS,
     * and over SHOW_MORE_MONTHS months the expanded rows stay the same nodes, as many as the presses showed, while a native issue
     * lengthens its search in an independent early city. WHY: refilled outside a draw, every press made every row on show new,
     * and pressing through RES3's longest issuer ran KeptCheck out of heap (RES3-notes.md).
     */
    static void searchShowMoreBounded(Game played, int rows) throws Exception {
        System.out.println("\n--- 63: Show more keeps the rows on show and makes only its own, month after month (RES3) ---");
        fx(() -> {
            Game g = searchFixture(rows);
            KeptBench bench = new KeptBench(g);
            KeptBench.Page tab = bench.finances("Search's caused native issue", "The city's fund", "Search");
            try {
                bench.home(tab);
                bench.fundPage("Search");
                bench.fundSearch("", "Bonds");
                bench.drawKept(tab);
                // This explicit query also matches Luxury Retail; it is not an exact issuer-key lookup.
                String issuer = Sectors.RETAIL;
                int matches = FundView.search(g, issuer, "Bonds").size();
                int longest = FundView.market(g).stream().map(FundView.Hit::issuer).filter(java.util.Objects::nonNull).distinct()
                        .mapToInt(name -> FundView.search(g, name, "Bonds").size()).max().orElse(0);
                check("fixture: the deliberately lengthened Retail query is a longest issuer search", matches >= longest);
                int shown = (SHOW_MORE_PRESSES + 1) * rows;
                check("fixture: the longest issuer's search runs past " + shown + " rows, SHOW_MORE_PRESSES + 1 Search pages (" + issuer + ", " + matches + " matches)",
                        matches > shown);
                if (matches <= shown) return null;
                final String named = issuer;
                bench.fundSearch(named, "Bonds");
                bench.drawKept(tab);
                boolean same = true, next = true;
                StringBuilder said = new StringBuilder();
                for (int press = 1; press <= SHOW_MORE_PRESSES; press++) {
                    List<javafx.scene.layout.HBox> before = fundResultRows(bench);
                    String more = bench.chipWith(s -> s.startsWith("Show more · "));
                    if (more == null || !bench.pressChip(more)) {
                        same = next = false;
                        said.append("press ").append(press).append(": Show more is absent");
                        break;
                    }
                    List<javafx.scene.layout.HBox> after = fundResultRows(bench);
                    for (int i = 0; i < before.size(); i++) same &= i < after.size() && before.get(i) == after.get(i);
                    next &= before.size() == press * rows && after.size() == Math.min((press + 1) * rows, FundView.search(g, named, "Bonds").size());
                    said.append("press ").append(press).append(": ").append(before.size()).append(" rows, then ").append(after.size()).append("; ");
                }
                check("each Show more hands back every row on show, the same nodes (" + said + ")", same);
                check("...and adds only the next SEARCH_ROWS rows", next);
                List<javafx.scene.layout.HBox> expanded = fundResultRows(bench);
                boolean kept = true, bounded = true;
                StringBuilder months = new StringBuilder();
                int start = FundView.search(g, named, "Bonds").size(), grown = start;
                int through = g.getMonth() + SHOW_MORE_MONTHS;
                Map<Integer, SearchContract> tracked = new LinkedHashMap<>();
                java.util.Set<String> previousHits = new java.util.LinkedHashSet<>();
                searchInventory(g, named, through, tracked, previousHits);
                CorporateBond caused = null;
                for (int m = 0; m < SHOW_MORE_MONTHS; m++) {
                    if (m == 0) {
                        caused = searchIssue(g, Sectors.RETAIL);
                        searchInventory(g, named, through, tracked, previousHits);
                    }
                    searchFixtureMonth(g);
                    searchInventory(g, named, through, tracked, previousHits);
                    bench.drawKept(tab);
                    List<javafx.scene.layout.HBox> now = fundResultRows(bench);
                    int all = FundView.search(g, named, "Bonds").size();
                    grown = all;
                    bounded &= now.size() == Math.min(shown, all);
                    for (int i = 0; i < expanded.size(); i++) kept &= i < now.size() && expanded.get(i) == now.get(i);
                    months.append("m").append(g.getMonth()).append(" ").append(now.size()).append(" of ").append(all).append("; ");
                }
                final CorporateBond issuedInWatch = caused;
                check("fixture: the caused native issue is still a live contract and visible by its own id in the watched issuer search",
                        issuedInWatch != null && g.getBondMarket().bond(issuedInWatch.id()) == issuedInWatch
                        && issuedInWatch.face() > 0 && issuedInWatch.issueMonth() == through - SHOW_MORE_MONTHS
                        && FundView.search(g, named, "Bonds").stream().anyMatch(h -> FundView.BOND.equals(h.kind()) && h.bondId() == issuedInWatch.id()));
                check("fixture: Search lands exactly its fixed early three-month watch", g.getMonth() == through);
                // REV-RES3z: the bound below is only a bound if the list it holds back grew while it held.
                check("fixture: the issuer's search grew over the SHOW_MORE_MONTHS months (" + start + " to " + grown + ")", grown > start);
                check("a month's redraw shows the rows the presses showed, however long the issuer's search grows (" + months + ")", bounded);
                check("...the same row nodes month after month", kept);
                check("...and the expanded search equals a page built new", againstNew(bench, tab, true) == null);
                return null;
            } finally {
                g.awaitSaves();
                bench.release();
            }
        });
        // Preserve the played city's following sections at their original calendar phase.
        fx(() -> {
            for (int m = 0; m < SHOW_MORE_MONTHS; m++) month(played);
            return null;
        });
    }

    /** Section 63 opens and shuts the paging controls and each older year, kept against a page built new. */
    static void fundLists(Game g, KeptBench bench, KeptBench.Page tab) throws Exception {
        System.out.println("\n--- 63: the fund's Search pages and Activity years (FP1) ---");
        fx(() -> { fundYearNet(g); return null; });
        int rows = fundDial("SEARCH_ROWS");
        int sold = searchPagesLong(g, rows), listed = fx(() -> FundView.search(g, "", "All").size());
        check("fixture: the market lists more than two Search pages (" + listed + " securities against 2 x SEARCH_ROWS = " + rows * 2
                + (sold > 0 ? ", " + sold + " small bonds sold for it" : "") + ")", listed > rows * 2);
        List<Choice> choices = new ArrayList<>();
        choices.add(choice("Search starts with SEARCH_ROWS", b -> {
            b.fundPage("Search");
            b.fundSearch("", "All");
            b.drawKept(tab);
            check("the market still lists more than two Search pages", FundView.search(g, "", "All").size() > rows * 2);
            fundSearchPage(g, b, rows);
            return null;
        }));
        for (int page = 2; page <= 3; page++) {
            int limit = page * rows;
            choices.add(choice("Search Show more reaches page " + page, b -> {
                String more = b.chipWith(s -> s.startsWith("Show more · "));
                if (more == null || !b.pressChip(more)) return "Show more is absent";
                fundSearchPage(g, b, limit);
                return null;
            }));
        }
        choices.add(choice("typing starts Search at its first rows", b -> {
            b.drawKept(tab); // Restore the screen's field reference after the comparison's fresh draw.
            b.fundSearchBox().setText("bond");
            fundSearchPage(g, b, rows);
            return null;
        }));
        choices.add(choice("clearing the words starts Search at its first rows", b -> {
            b.drawKept(tab);
            b.fundSearchBox().clear();
            fundSearchPage(g, b, rows);
            return null;
        }));
        choices.add(choice("Search expanded before a chip is pressed", b -> {
            String more = b.chipWith(s -> s.startsWith("Show more · "));
            return more != null && b.pressChip(more) ? null : "Show more is absent";
        }));
        choices.add(choice("the Bonds chip starts at SEARCH_ROWS", b -> {
            if (!b.pressChip("Bonds")) return "the Bonds chip is absent";
            check("a chip starts Search again from its first rows", fundResultRows(b).size() == Math.min(rows, FundView.search(g, "", "Bonds").size()));
            return null;
        }));
        choices.add(choice("Search's final partial page", b -> {
            b.drawKept(tab);
            // A query naming one issuer causes several pages without drawing the entire old city's market: the issuer with the fewest
            // matches that still fill a page and leave a partial one (R1g: the first such was taken until R1g, whose today's city put an
            // issuer first with pages enough that pressing through them, a page built new beside each, took the heap past HEAP_MB).
            // HF1: or a bond number's first digits ("#1", the search's own "#id" prefix), where no issuer has more than a page of
            // bonds that are not a whole number of pages (HF1's city on both its dry runs).
            List<String> queries = new ArrayList<>(FundView.search(g, "", "Bonds").stream().map(FundView.Hit::issuer).distinct().toList());
            for (int digits = 1; digits < 100; digits++) queries.add("#" + digits);
            String issuer = queries.stream()
                    .map(name -> java.util.Map.entry(name, FundView.search(g, name, "Bonds").size()))
                    .filter(e -> e.getValue() > rows && e.getValue() % rows != 0)
                    .min(java.util.Map.Entry.comparingByValue()).map(java.util.Map.Entry::getKey).orElse(null);
            if (issuer == null) return "no issuer nor bond number causes both a full page and a final partial page";
            int matches = FundView.search(g, issuer, "Bonds").size();
            System.out.printf("  the issuer or bond number searched: %s, %d matches (%d pages of %d)%n", issuer, matches, (matches + rows - 1) / rows, rows);
            b.fundSearchBox().setText(issuer);
            String more;
            int presses = 0;
            while ((more = b.chipWith(s -> s.startsWith("Show more · "))) != null && presses++ < 100) b.pressChip(more);
            check("all of the issuer's matches can be reached and Show more goes away", b.chipWith(s -> s.startsWith("Show more · ")) == null
                    && fundResultRows(b).size() == FundView.search(g, issuer, "Bonds").size());
            return null;
        }));
        pageReshapedCaused(g, bench, tab, 63, choices);
        searchShowMoreBounded(g, rows);
        fx(() -> {
            int month = g.getMonth();
            bench.fundPage("Search");
            bench.fundSearch("", "Shares");
            bench.drawKept(tab);
            List<javafx.scene.layout.HBox> shares = fundResultRows(bench);
            List<FundView.Hit> shareHits = FundView.search(g, "", "Shares");
            check("the replacement fixture has listed shares on show", !shares.isEmpty() && !shareHits.isEmpty());
            check("the replacement fixture presses the Bonds chip", bench.pressChip("Bonds"));
            List<javafx.scene.layout.HBox> bonds = fundResultRows(bench);
            List<FundView.Hit> bondHits = FundView.search(g, "", "Bonds");
            check("the same row positions now show different securities", !shares.isEmpty() && !shareHits.isEmpty()
                    && !bonds.isEmpty() && !bondHits.isEmpty()
                    && !shareHits.get(0).key().equals(bondHits.get(0).key()));
            int commonRows = Math.min(shares.size(), bonds.size());
            boolean sameRows = commonRows > 0;
            for (int row = 0; row < commonRows; row++) {
                sameRows &= shares.get(row) == bonds.get(row);
            }
            check("replacing shares with bonds keeps every common row node", sameRows);
            check("the replaced rows' fields equal a page built new", againstNew(bench, tab, true) == null);
            if (!bonds.isEmpty() && !bondHits.isEmpty()) {
                bonds.get(0).fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                        5, 5, 5, 5, javafx.scene.input.MouseButton.PRIMARY, 1,
                        false, false, false, false, true, false, false, false, false, true, null));
                check("a reused row opens its current bond", has(bench.signature(), label(bondHits.get(0).name()))
                        && bench.nodesOnPage().stream().noneMatch(n -> n instanceof javafx.scene.control.TextField box
                        && "Search shares and bonds".equals(box.getPromptText())));
            }
            check("the replacement fixture leaves the model in the same month", g.getMonth() == month);
            return null;
        });
        int wrote = olderYears(g);
        List<FundView.ActivityYear> recorded = fx(() -> {
            bench.fundPage("Activity");
            bench.fundActivity("All", fundDial("ACTIVITY_MONTHS"));
            bench.fundFoldsClosed();
            bench.drawKept(tab);
            List<FundView.ActivityYear> record = FundView.activityRecord(g, "All", fundDial("ACTIVITY_MONTHS")).years();
            check("fixture: the record folds lines older than ACTIVITY_MONTHS into more than one year (" + record.size() + " years"
                    + (wrote > 0 ? ", " + wrote + " pay-in lines written in two of them" : "") + ")", record.size() > 1);
            return record;
        });
        // A year a call, a pulse asked for after each (HL2): the pages built new to compare against are let go at the pulse, as every
        // other section's choices are. All the years in one call held each year's two fresh pages and their canvases' pictures to the
        // end; a played city whose fund had paid in since 2034 had 42 years of record, and the harness ran out of its 2 GB at the 35th.
        for (FundView.ActivityYear year : recorded) {
            fx(() -> {
                String closed = "▸ " + year.year() + " · " + year.months() + (year.months() == 1 ? " month" : " months");
                check("year " + year.year() + " starts shut with its recorded month count", bench.chipWith(closed::equals) != null);
                check("year " + year.year() + " shows FundView's net in its fold line", has(bench.signature(), label("Net realized + income "
                        + ham.citybuildersim.ui.Pieces.pnl(g.getCurrency().symbol(), year.net(), Double.NaN).text())));
                check("year " + year.year() + " has its months hidden while shut", year.lines().stream().map(FundView.Line::month).distinct()
                        .noneMatch(m -> has(bench.signature(), label(CityCalendar.format(m)))));
                int before = bench.signature().size();
                check("year " + year.year() + " can be opened by its own fold", bench.pressChip(closed));
                check("year " + year.year() + " reveals its months", bench.signature().size() > before);
                check("year " + year.year() + " shows every recorded month when open", year.lines().stream().map(FundView.Line::month).distinct()
                        .allMatch(m -> has(bench.signature(), label(CityCalendar.format(m)))));
                check("year " + year.year() + " open equals a page built new", againstNew(bench, tab, true) == null);
                String opened = closed.replace('▸', '▾');
                check("year " + year.year() + " can be shut by its own fold", bench.pressChip(opened));
                check("year " + year.year() + " shut equals a page built new", againstNew(bench, tab, true) == null);
                Platform.requestNextPulse();
                return null;
            });
        }
        List<Choice> folds = new ArrayList<>();
        // At most the first two: a record of one older year fails the check above and still opens its one (LX1: it threw).
        for (FundView.ActivityYear year : fx(() -> {
            List<FundView.ActivityYear> years = FundView.activityRecord(g, "All", fundDial("ACTIVITY_MONTHS")).years();
            return years.subList(0, Math.min(2, years.size()));
        })) {
            folds.add(acting("Activity year " + year.year() + " open across a month", b -> { b.fundFold("fund:year:" + year.year(), true); return null; }));
        }
        folds.add(acting("Activity's years shut again", b -> { b.fundFoldsClosed(); return null; }));
        pageReshapedCaused(g, bench, tab, 63, folds);
    }

    /** The lots of the sector in default section 63 writes down in a month: more than the fund's page shows at once, as the nightly's city had (31 to 70 a month). */
    static final int DOWN_LOTS = 40;

    /**
     * Section 63 (FAR1): a month's write-downs of one sector's bonds are one line of Activity, every figure its lots' sum, that opens to its lots; the
     * record keeps its row a lot, and so does each security's own page. WHY: a default writes down every bond of its sector, so each lot the fund holds of
     * a sector in trouble has a row every month it has one; on 0.9.228's city the page drew 321 of them in its last 12 months, 3,974 nodes.
     * The rows are the ledger's own (FundLedger.writtenDown(), gone(), sharesGone()), of lots a fund was recorded buying, in a town of their own.
     */
    static void fundWriteDowns() throws Exception {
        System.out.println("\n--- 63: a month's write-downs of one sector are one line that opens to its lots (FAR1) ---");
        fx(() -> {
            Game town = new Game(GameFiles.scratch("kept-fund-write-downs"));
            town.newGame();
            for (int i = 0; i < 3; i++) month(town);
            FundLedger ledger = town.getFund().getLedger();
            String down = Sectors.RETAIL, other = Sectors.CONSTRUCTION, alone = Sectors.AUTOMOTIVE;
            int now = town.getMonth(), id = 1;
            List<CorporateBond> first = new ArrayList<>(), late = new ArrayList<>(), off = new ArrayList<>(), others = new ArrayList<>();
            for (int i = 0; i < DOWN_LOTS - 4; i++) first.add(new CorporateBond(id++, down, 1_000 + i, .05, now, CorporateBond.TERM_MONTHS));
            for (int i = 0; i < 4; i++) late.add(new CorporateBond(id++, down, 700 + i, .04, now, CorporateBond.TERM_MONTHS));
            for (int i = 0; i < 2; i++) off.add(new CorporateBond(id++, down, 300 + i, .04, now, CorporateBond.TERM_MONTHS));
            for (int i = 0; i < 3; i++) others.add(new CorporateBond(id++, other, 500 + i, .06, now, CorporateBond.TERM_MONTHS));
            CorporateBond single = new CorporateBond(id++, alone, 900, .06, now, CorporateBond.TERM_MONTHS);
            for (List<CorporateBond> some : List.of(first, late, off, others, List.of(single))) {
                for (CorporateBond b : some) ledger.boughtBond(b, true, b.face(), .9, 1, now);
            }
            String company = Equity.COMPANIES[0];
            ledger.boughtShare(company, true, 100, 2, 2, now);
            month(town);
            int in = town.getMonth();
            // The default of `down` in two runs of the record, another sector's and a company's loss between them; a bond a backstop took whole; one lot alone.
            for (CorporateBond b : first) ledger.writtenDown(b, b.face(), b.face() * .75, in);
            ledger.sharesGone(company, in);
            for (CorporateBond b : others) ledger.writtenDown(b, b.face(), b.face() * .5, in);
            for (CorporateBond b : late) ledger.writtenDown(b, b.face(), b.face() * .6, in);
            ledger.gone(off.get(0), in);
            ledger.writtenDown(single, single.face(), single.face() * .9, in);
            List<FundLedger.Activity> rows = ledger.getActivity().stream().filter(r -> r.month() == in && FundLedger.WRITTEN_DOWN.equals(r.kind())).toList();
            List<FundLedger.Activity> ofDown = rows.stream().filter(r -> r.key().startsWith("B:") && down.equals(ledger.lot(r.key()).issuer())).toList();
            check("fixture: the record has a write-down's row a lot, " + rows.size() + " of them, " + ofDown.size() + " of " + down + " in two runs with another sector's between",
                    ofDown.size() == DOWN_LOTS + 1 && rows.size() == ofDown.size() + others.size() + 2);

            String sym = town.getCurrency().symbol();
            double face = ofDown.stream().mapToDouble(FundLedger.Activity::units).sum(), realized = ofDown.stream().mapToDouble(FundLedger.Activity::realized).sum();
            String said = "Written down: " + ofDown.size() + " " + down + " bonds, " + KeptBench.fundMoney(town, face) + " of their face, 1 of them written off";
            List<KeptBench.FundLine> lines = KeptBench.fundLines(town, null).stream().filter(l -> l.month() == in && l.what().startsWith("Written ")).toList();
            for (KeptBench.FundLine l : lines) System.out.println("  " + l.what() + " | " + l.realized() + " | " + l.inside().size() + " inside");
            KeptBench.FundLine one = lines.stream().filter(l -> l.what().equals(said)).findFirst().orElse(null);
            check("the month's write-downs of " + down + " are one line, and it says how many lots, their face taken in all and the lots written off", one != null);
            if (one == null) return null;
            check("...its realized figure is its lots' sum, a loss (" + one.realized() + ")", realized < 0
                    && one.realized().equals(ham.citybuildersim.ui.Pieces.pnl(sym, realized, Double.NaN).text()));
            List<String> lots = new ArrayList<>();
            for (FundLedger.Activity r : ofDown) {
                for (KeptBench.FundLine l : KeptBench.fundLines(town, r.key())) if (l.month() == in && l.what().startsWith("Written ")) lots.add(l.what());
            }
            check("...each lot's own page keeps its own line (" + lots.size() + ")", lots.size() == ofDown.size());
            check("...and the line opens to those, each once, and to no other sector's", one.inside().stream().map(KeptBench.FundLine::what).sorted().toList().equals(lots.stream().sorted().toList())
                    && one.inside().stream().allMatch(l -> l.inside().isEmpty()));
            check("the other sector's month is a line of its own", lines.stream().filter(l -> l.what().startsWith("Written down: " + others.size() + " " + other + " bonds, ")
                    && l.inside().size() == others.size()).count() == 1);
            check("a sector's one lot and a company's shares gone stay plain lines (" + lines.size() + " lines in all)", lines.size() == 4
                    && lines.stream().filter(l -> l.inside().isEmpty()).count() == 2);
            check("the record keeps its rows, and every one of the month's is on a line or inside one", FundView.activity(town, "All", null).size() == ledger.getActivity().size()
                    && lines.stream().mapToInt(l -> Math.max(1, l.inside().size())).sum() == rows.size());

            // The page: shut as it opens, opened by a press, open and unmoved over a month.
            KeptBench bench = new KeptBench(town);
            bench.clock(false, null);
            KeptBench.Page page = bench.finances("Activity's write-downs", "The city's fund", "Activity");
            bench.home(page);
            bench.fundFoldsClosed();
            bench.drawKept(page);
            bench.settle();
            List<String> shut = bench.signature();
            check("shut, the page shows the line and none of its lots", has(shut, label("▸ " + said)) && lots.stream().noneMatch(w -> has(shut, label(w))));
            check("a press opens it to every lot", bench.pressChip("▸ " + said) && has(bench.signature(), label("▾ " + said))
                    && lots.stream().allMatch(w -> has(bench.signature(), label(w))));
            check("...and the opened page equals a page built new", againstNew(bench, page, true) == null);
            bench.drawKept(page);
            bench.passes();
            javafx.scene.control.Label line = bench.labelOf("▾ " + said), lot = bench.labelOf(lots.get(0));
            javafx.scene.control.ScrollPane scroller = bench.pageScroller();
            double room = scroller == null ? 0 : scrollRoom(scroller);
            check("fixture: the opened page is longer than its window (" + Math.round(room) + " px to scroll)", room > 0);
            if (room > 0) scroller.setVvalue(.6);
            bench.passes();
            double at = scroller == null ? 0 : scroller.getVvalue() * room;
            month(town);
            bench.drawKept(page);
            bench.settle();
            double after = scroller == null ? 0 : scroller.getVvalue() * scrollRoom(scroller);
            check("a month later it is open still, its line and its lots the same nodes", line != null && lot != null
                    && bench.labelOf("▾ " + said) == line && bench.labelOf(lots.get(0)) == lot && lots.stream().allMatch(w -> has(bench.signature(), label(w))));
            check(String.format("...the page at the pixel it was scrolled to (%.1f, then %.1f)", at, after), bench.pageScroller() == scroller && Math.abs(after - at) <= 1);
            check("...and it equals a page built new", againstNew(bench, page, true) == null);
            // A later row of the same month and sector changes the line's words, not whether it is open.
            bench.drawKept(page);
            ledger.gone(off.get(1), in);
            bench.drawKept(page);
            bench.settle();
            String more = bench.chipWith(w -> w.startsWith("▾ Written down: " + (ofDown.size() + 1) + " " + down + " bonds, ") && w.endsWith(", 2 of them written off"));
            check("a lot more written off in that month leaves the line open, with its new count", more != null);
            check("a press shuts it again", more != null && bench.pressChip(more) && lots.stream().noneMatch(w -> has(bench.signature(), label(w))));
            return null;
        });
    }

    /** How far a scroller's content can travel (px), as laid out now. */
    private static double scrollRoom(javafx.scene.control.ScrollPane scroller) {
        return scroller.getContent().getLayoutBounds().getHeight() - scroller.getViewportBounds().getHeight();
    }

    /** A loaded preferred block's warrants give a reused Search row an empty move after a wrapped value. */
    static void fundWarrantRow() throws Exception {
        fx(() -> {
            Game town = new Game(GameFiles.scratch("kept-fund-warrant-row"));
            town.newGame();
            Bank.Preferred block = new Bank.Preferred();
            block.par = 1;
            block.issued = town.getMonth();
            block.strike = 1;
            block.warrantShares = 1;
            block.warrantsExpire = town.getMonth() + Bank.WARRANT_TERM_MONTHS;
            block.warrantsOut = true;
            town.getBank().restorePreferred(List.of(block), null);
            KeptBench bench = new KeptBench(town);
            bench.clock(false, null);
            KeptBench.Page page = bench.finances("Search's empty warrant move", "The city's fund", "Search");
            bench.home(page);
            bench.fundSearch(FundView.preferredPosition(town).name(), "All");
            bench.drawKept(page);
            javafx.scene.layout.HBox before = fundResultRows(bench).get(0);
            javafx.scene.control.Label move = (javafx.scene.control.Label) before.getChildren().get(3);
            // The spoil-and-redraw proof also used by pageShows, forcing the emptied wrapped-label cache.
            String words = "1Y: its record is shorter than a year";
            move.setText(words + " " + words + " " + words);
            bench.settle();
            check("the warrant fixture gives the previous move multiple wrapped lines", move.getHeight() > move.getFont().getSize() * 2);
            bench.fundSearch(FundView.warrantsPosition(town).name(), "All");
            bench.drawKept(page);
            javafx.scene.layout.HBox after = fundResultRows(bench).get(0);
            check("the warrants replace the preferred in the same row node", before == after);
            check("the warrant's current move is empty", ((javafx.scene.control.Label) after.getChildren().get(3)).getText().isEmpty());
            check("a recycled warrant row clears its wrapped move and equals a page built new", againstNew(bench, page, true) == null);
            return null;
        });
    }

    /* ----- the pictures (64) ----- */

    /**
     * A place a picture is seen: its label, the page, the hand that sets the page for it after the page's home, and what
     * the player does on the page in each month it is watched, after the month and before the draw (null: nothing). A spot with a
     * city of its own (null: the played city) is censused and watched on that city and its bench, which its page was built on, and only
     * the kinds of picture it names (null: every kind found) are watched there.
     */
    record Spot(String label, KeptBench.Page page, Hand setup, MonthHand month, OwnCity own, java.util.Set<String> kinds) {
        Spot(String label, KeptBench.Page page, Hand setup, MonthHand month) {
            this(label, page, setup, month, null, null);
        }

        Spot(String label, KeptBench.Page page, Hand setup) {
            this(label, page, setup, null, null, null);
        }
    }

    /** A city a spot is watched on of its own (RES3, 2026-11-26): its game and bench, and whether its Borrow quote sold in each month watched. */
    record OwnCity(Game game, KeptBench bench, List<Boolean> sold) { }

    /** What the player does on a page in a month of the watch (the first month is 1). */
    interface MonthHand {
        void on(KeptBench bench, int month) throws Exception;
    }

    /** The most to pay typed on Close it now in the odd months of the watch, by turns (Spot's month hand). */
    static final String[] MOST_TO_PAY = { "98.5", "101.5" };

    /** Close it now's month hand: the most to pay typed in the odd months, left in the even (the ladder's offers can stand still for months). */
    static final MonthHand LADDER_MONTHS = (b, m) -> { if (m % 2 == 1) b.financesTyped(2, MOST_TO_PAY[m / 2 % 2]); };

    /** The piece of paper on the books that falls due last: the one a line's page and Close it now are drawn on (null when the city has none). */
    static Debt longestPiece(KeptBench bench) throws Exception {
        Debt best = null;
        for (Debt d : fx(bench::financesPieces)) if (best == null || d.getMaturityMonth() > best.getMaturityMonth()) best = d;
        return best;
    }

    /** The months a piece of paper 66's boxes and 67's book row are drawn on must still run: 66 lands a dozen months, 67 fewer. */
    static final int PAPER_LASTS = 60;

    /** The month-closes of prices a line's page needs before it draws its PathChart (FinancesScreen.linePage(): two points make a line). */
    static final int PRICED_CLOSES = 2;

    /**
     * KS2: the piece of paper sections 66 and 67 draw on, caused. The city's own longest piece when it runs PAPER_LASTS months more;
     * otherwise a long-dated bond put on the books as section 71 puts one (KS1), since what the market sold the city, and when it
     * falls due, is the city's path: on RB1's the only paper (a 20-year callable) fell due between 66's boxes, and on others there
     * was none to close and no row on the hub. The piece is checked on the books, lasting, before anything is drawn on it.
     */
    static Debt paperLasting(Game g, KeptBench bench, String what) throws Exception {
        Debt piece = longestPiece(bench);
        int month = fx(g::getMonth);
        if (piece == null || piece.getMaturityMonth() < month + PAPER_LASTS) {
            piece = fx(() -> {
                LongTermBond paper = new LongTermBond(g.minimumIssueSize() * 3, 1_200, g.getMonth(), .04);
                g.getDebtManager().getDebt().add(paper);
                return paper;
            });
            System.out.println("  the city's paper runs out within " + PAPER_LASTS + " months: a long-dated bond put on the books for " + what);
        }
        Debt held = piece;
        check("fixture: " + what + " have a piece of paper on the books that runs " + PAPER_LASTS + " months more (due month " + held.getMaturityMonth() + ")",
                fx(() -> bench.financesPieces().contains(held)) && held.getMaturityMonth() >= month + PAPER_LASTS);
        return piece;
    }

    /** The places the money screens' pictures are: one page of each tab that holds some, and the pages behind them. */
    static List<Spot> pictureSpots(Game g, KeptBench bench, Debt piece) throws Exception {
        List<String> moneys = KeptBench.borrowMoneys();
        double ask = fx(() -> Math.max(g.minimumIssueSize() * 4, g.getCash() / 6));
        List<Spot> spots = new ArrayList<>();
        spots.add(new Spot("the Bank Overview", fx(bench::bank), b -> null));
        for (String page : List.of("Its books", "Lending", "Funding", "History")) {
            spots.add(new Spot("the Bank's " + page + " page", fx(() -> bench.bank("the Bank's " + page + " page", "pages", page, false)), b -> null));
        }
        spots.add(new Spot("the Finances hub", fx(bench::finances), b -> null));
        for (String page : KeptBench.financePages("The position")) {
            spots.add(new Spot("the position's " + page + " page", fx(() -> bench.finances("the position's " + page + " page", "The position", page)), b -> null));
        }
        spots.add(new Spot("The book", fx(() -> bench.finances("The book", "The book", "Every piece")), b -> null));
        if (piece != null) {
            spots.add(new Spot("a line's page", fx(() -> bench.finances("a line's page", "The book", "Every piece")), openedTicket(lineOf(piece))));
            // The ladder's offers and fair price can stand still for months (R1c's city: six, with not a figure of them moved), so the
            // player types a most to pay in the odd months and leaves it in the even ones: months that move what it draws, and months
            // that move only what it does not (the books' carrying value of the face taken), which must draw nothing.
            spots.add(new Spot("Close it now", fx(() -> bench.finances("Close it now", "The book", "Every piece")), openedTicket(closeOf(piece)),
                    LADDER_MONTHS));
        }
        // Borrow at home's ladder is censused and watched on Borrow's own city (KS1's borrowCity), its bidders caused. WHY (RES3, dry run 2,
        // 2026-11-26): the page's second Columns is the ladder this would build, drawn only while the quote is not empty, and on the played
        // city at m2580-2628 the bank bought 26 of the 30bn at m2616, then its capital ratio fell from 0.115 to 0.010 and it bid nothing; the
        // households alone bid 2.6-10.7bn against a minimum issue of 4.6-9.1bn and issue lots of 2-5bn, so every sale was short and under the
        // minimum, a tiny sale (Game.isTinySale), and the quote was empty in 5 of 7 draws, the ladder standing in one month only (m2627, 10.8bn
        // sold) and the redraw after it dropping the Columns: six of seven pictures handed back, under nine in ten. That is the real world, a
        // bank under its capital floor stops buying and a thin household market cannot fund a ten-year issue, so the fixture causes its
        // premise: no ask could, since in three of those months the households' bids sat under one lot, and Borrow's own city bids a finite
        // bank bid of twice its cash that clears the ask. The ask is a sixth of that city's cash, or four times its minimum issue, and the
        // quote is struck in every month watched (the month hand below), asserted by moneyPictures after the watches. AU1 watches the
        // AuctionChart here too: with bidders standing still, the lot can move the Result's face in its last digits while no pixel changes.
        // The played-city watch below remains, so the chart is also watched where the market moves every month.
        Game own = fx(KeptCheck::borrowCity);
        KeptBench ownBench = fx(() -> new KeptBench(own));
        double ownAsk = fx(() -> Math.max(own.minimumIssueSize() * 4, own.getCash() / 6));
        OwnCity ownCity = new OwnCity(own, ownBench, new ArrayList<>());
        spots.add(new Spot("Borrow at home on Borrow's own city (KS1), asking for a sixth of its cash", fx(() -> ownBench.finances("Borrow at home", "Borrow", "At home")), b -> {
            b.financesBorrow("Term", 10, moneys.get(0), ownAsk, false, false);
            // The ladder this would build is drawn only while the quote is not empty, and at the tail's cap a month's bids can all
            // stand above it (FB6: seven of ten handed back, the card there in four months of six): the player takes what fills it.
            b.financesCap(true, 0);
            return null;
        }, (b, m) -> {
            // The quote the page strikes (BorrowScreen.look(), at home, a Term bond not asked callable), on the page's own cap.
            DebtQuote quote = own.quoteDebt("Term", ownAsk, 10, BondMarket.issueLot(own, "Term", null), b.borrowCap());
            ownCity.sold().add(!quote.isEmpty());
        }, ownCity, java.util.Set.of("Columns", "AuctionChart")));
        spots.add(new Spot("Borrow at home, asking for a sixth of the cash", fx(() -> bench.finances("Borrow at home", "Borrow", "At home")), b -> {
            b.financesBorrow("Term", 10, moneys.get(0), ask, false, false);
            // The ladder this would build is drawn only while the quote is not empty, and at the tail's cap a month's bids can all
            // stand above it (FB6: seven of ten handed back, the card there in four months of six): the player takes what fills it.
            b.financesCap(true, 0);
            return null;
        }));
        spots.add(new Spot("the central bank's Its books page", fx(() -> bench.central("the central bank's Its books page", "Its books")), b -> null));
        spots.add(new Spot("the bond market", fx(() -> bench.central("the Bank's bond market", null)), b -> null));
        List<Integer> bonds = fx(bench::bondIdsLasting);
        if (!bonds.isEmpty()) {
            spots.add(new Spot("a bond's book", fx(() -> bench.central("a bond's book", null)), b -> {
                b.financesBondBook(bonds.get(0));
                return null;
            }));
        }
        spots.add(new Spot("the fund's Portfolio", fx(() -> bench.finances("the fund's Portfolio", "The city's fund", "Portfolio")), b -> null));
        List<String> held = fx(bench::fundHoldings);
        String share = lotOf(held, "S:", List.of(), false);
        if (share != null) {
            spots.add(new Spot("a security's page", fx(() -> bench.finances("a security's page", "The city's fund", "Portfolio")), securityOf(share, "Portfolio")));
        }
        return spots;
    }

    /** Section 64: census money pictures on their first two pages retain nodes/nine-in-ten parts, repaint only changed figures, never repaint an unchanged draw, and equal fresh. */
    static void moneyPictures(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 64: the pictures on the money screens are kept ---");
        auctionChartMutations(bench);
        Debt piece = paperLasting(g, bench, "64's census of the pictures");
        // ASH4 (2026-11-28): a line's page draws its PathChart once the piece has PRICED_CLOSES month-closes of prices
        // (FinancesScreen.linePage(), DebtManager.recordTheBook()), and paper paperLasting() put on the books this month has none: on
        // ASH4's path section 60 sells none of PAPER's six, the city's own paper runs out within PAPER_LASTS by m2545 and the census
        // drew the line's page of a bond with an empty path (0 pages; the box's tip run the same at m2544). The census plays the
        // months that close its price, so the line it reads is priced through the model; on main the city's own paper is.
        int closes = 0;
        while (piece != null && fx(piece::getPricePath).length < PRICED_CLOSES && closes++ < PRICED_CLOSES) fx(() -> { month(g); return null; });
        if (closes > 0) System.out.println("  " + closes + " months played so the census's piece (due month " + piece.getMaturityMonth()
                + ") has " + fx(piece::getPricePath).length + " month-closes of prices");
        List<Spot> spots = pictureSpots(g, bench, piece);
        java.util.Map<String, List<Spot>> seen = new java.util.LinkedHashMap<>();
        for (Spot s : spots) {
            // A spot with a city of its own is seen on that city's bench (its page was built on it).
            KeptBench seenOn = s.own() != null ? s.own().bench() : bench;
            java.util.Map<String, Integer> found = fx(() -> {
                seenOn.home(s.page());
                s.setup().on(seenOn);
                seenOn.drawKept(s.page());
                seenOn.passes();
                seenOn.settle();
                java.util.Map<String, Integer> m = new java.util.LinkedHashMap<>();
                for (String kind : KeptBench.pictureKinds()) {
                    int c = seenOn.pictures(kind).size();
                    if (c > 0) m.put(kind, c);
                }
                return m;
            });
            System.out.println("  " + s.label() + ": " + (found.isEmpty() ? "no picture" : found.toString()));
            for (String kind : found.keySet()) if (s.kinds() == null || s.kinds().contains(kind)) seen.computeIfAbsent(kind, k -> new ArrayList<>()).add(s);
        }
        for (String kind : KeptBench.pictureKinds()) {
            List<Spot> at = seen.getOrDefault(kind, List.of());
            check("a " + kind + " is on a page of this city (" + at.size() + " pages)", !at.isEmpty());
            for (int i = 0; i < Math.min(2, at.size()); i++) {
                Spot spot = at.get(i);
                // QB1: the census's paper can fall due while other kinds are watched. Each independent
                // debt-picture watch chooses live paper of its own, lasting beyond all six months.
                if (kind.equals("PathChart") || kind.equals("BuybackLadder")) {
                    Debt live = paperLasting(g, bench, "64's " + kind + " watch");
                    check("fixture: the paper for the " + kind + " watch lasts beyond PICTURE_MONTHS",
                            live != null && live.getMaturityMonth() > g.getMonth() + PICTURE_MONTHS);
                    // UX22: the ladder's watch opens Close it now's ticket on whichever spot it is seen, so it carries Close it now's hand.
                    // WHY: a line's page opens its ticket since UX22 (openedTicket), so the census sees the ladder there too, and on the
                    // gate box's months (0.9.274 merged) its offers stood still for the six months watched while the curve moved in all six:
                    // drawn in none, as it should be, and "a month whose figures moved draws it again" read 0 of 6.
                    if (live != null) spot = new Spot(spot.label(), spot.page(),
                            openedTicket(kind.equals("PathChart") ? lineOf(live) : closeOf(live)),
                            kind.equals("BuybackLadder") ? LADDER_MONTHS : spot.month());
                }
                if (spot.own() == null) {
                    pictureKept(g, bench, spot, kind);
                } else {
                    // The watch plays months on the spot's own city, so the played city plays as many after it: the sections after this one
                    // keep the stretch they have always had (as section 60 does for Borrow's city).
                    Game city = spot.own().game();
                    int from = fx(city::getMonth);
                    pictureKept(city, spot.own().bench(), spot, kind);
                    fx(() -> {
                        for (int m = from; m < city.getMonth(); m++) month(g);
                        return null;
                    });
                }
            }
        }
        for (Spot s : spots) {
            if (s.own() == null) continue;
            // The ladder's premise, asserted: the quote Borrow's page strikes sold in every month of every watch of this spot (not an empty one).
            int months = s.own().sold().size(), sold = (int) s.own().sold().stream().filter(b -> b).count();
            check("fixture: " + s.label() + ": the quote sells in every month of the watch (" + sold + " of " + months + " months)", months > 0 && sold == months);
            fx(() -> { s.own().bench().financesCapDefault(); return null; });
        }
        fx(() -> {
            bench.financesCapDefault();
            // The two folds the ticket's pictures sit in were opened for the census (openedTicket); the sections after read the ticket closed.
            bench.financesFold("ticket:price", false);
            bench.financesFold("ticket:offers", false);
            return null;
        });
    }

    /** The kinds of picture the bond desk draws, from the curve and the book (WG1-R). */
    static final java.util.Set<String> DESK_KINDS = java.util.Set.of("CurveChart", "DeskCurve", "DeskBars", "PathChart", "BuybackLadder");

    /** What those pictures read of the model, to the bit (WG1-R): the curve at 12 and 120 months and what the book is worth today. */
    static double[] deskFigures(Game g) {
        DebtManager dm = g.getDebtManager();
        double worth = 0;
        for (Debt d : dm.getDebt()) worth += dm.marketValue(d);
        return new double[]{dm.curveRate(12), dm.curveRate(120), worth};
    }

    /** One kind of picture on one page, watched for PICTURE_MONTHS months. */
    static void pictureKept(Game g, KeptBench bench, Spot spot, String kind) throws Exception {
        final KeptBench.Page page = spot.page();
        final boolean bar = kind.equals("RankBar"), chart = kind.equals("TimeChart");
        final boolean auctionOwn = kind.equals("AuctionChart") && spot.own() != null;
        String what = "the " + kind + " on " + spot.label();
        int count = fx(() -> {
            bench.home(page);
            spot.setup().on(bench);
            bench.drawKept(page);
            bench.passes();
            bench.settle();
            // The bench counts a picture's clearings from the first time it is asked.
            for (Pane p : bench.pictures(kind)) bench.repaints(p);
            return bench.pictures(kind).size();
        });
        int repainted = 0, wasted = 0, quiet = 0, differ = 0, figuresMoved = 0;
        // UX22: what the desk's figures read each month, printed where none moved, so a still desk says which figure stood.
        StringBuilder deskSeen = new StringBuilder();
        long kept = 0, had = 0;
        String firstDiffer = null, whyLoud = null;
        for (int m = 1; m <= PICTURE_MONTHS; m++) {
            final int at = m;
            Object[] r = fx(() -> {
                double[] figuresWere = deskFigures(g);
                java.util.Map<Pane, Object[]> before = new java.util.IdentityHashMap<>();
                java.util.Map<Pane, Boolean> dirtyBefore = new java.util.IdentityHashMap<>();
                for (Pane p : bench.pictures(kind)) {
                    before.put(p, new Object[]{bench.repaints(p), bar ? KeptBench.figuresOf(p) : KeptBench.pictureSignature(p),
                            auctionOwn ? auctionChartPixels(p) : null, auctionOwn ? auctionChartSale(p).ask().face() : null});
                    dirtyBefore.put(p, KeptBench.layoutRequested(p));
                }
                month(g);
                if (spot.month() != null) spot.month().on(bench, at);
                bench.drawKept(page);
                java.util.Map<Pane, Boolean> asked = new java.util.IdentityHashMap<>();
                // (A bar asks for a layout when the draw makes it dirty: one that was dirty already - in a part of the page nobody lays out - asks nothing new.)
                for (Pane p : bench.pictures(kind)) asked.put(p, KeptBench.layoutRequested(p) && !dirtyBefore.getOrDefault(p, false));
                bench.passes();
                bench.finishPageAnimations();
                bench.settle();
                List<Pane> now = bench.pictures(kind);
                int held = 0, drew = 0, waste = 0;
                java.util.Map<Pane, Integer> landed = new java.util.IdentityHashMap<>();
                java.util.Map<Pane, String> landedFigures = new java.util.IdentityHashMap<>();
                java.util.Map<Pane, Boolean> dirtyLanded = new java.util.IdentityHashMap<>();
                for (Pane p : now) {
                    landed.put(p, bench.repaints(p));
                    landedFigures.put(p, KeptBench.figuresOf(p));
                    dirtyLanded.put(p, KeptBench.layoutRequested(p));
                    Object[] was = before.get(p);
                    if (was == null) continue;
                    held++;
                    boolean painted = bar ? asked.get(p) : bench.repaints(p) > (int) was[0];
                    if (painted) drew++;
                    boolean sameFigures = (bar ? KeptBench.figuresOf(p) : KeptBench.pictureSignature(p)).equals(was[1]);
                    boolean samePicture = sameFigures;
                    if (auctionOwn) {
                        int[] pixels = auctionChartPixels(p);
                        samePicture = java.util.Arrays.equals((int[]) was[2], pixels);
                        Auction.Result sale = auctionChartSale(p);
                        System.out.printf("  AU1 m%d face %.17g -> %.17g, fair %.17g, stop %.17g, sold %.17g; paints %d -> %d; signature same %s, pixels same %s (%dx%d)%n",
                                g.getMonth(), (double) was[3], sale.ask().face(), sale.ask().fair(), sale.stop(), sale.sold(),
                                (int) was[0], bench.repaints(p), sameFigures, samePicture, pixels[0], pixels[1]);
                    }
                    if (painted && samePicture) waste++;
                }
                // The same month drawn again: the figures are the same, so nothing is drawn.
                bench.drawKept(page);
                boolean still = true;
                String why = "";
                List<Pane> again = bench.pictures(kind);
                if (!again.equals(now)) {
                    still = false;
                    why = "the pictures on the page are other nodes (" + now.size() + " then " + again.size() + ")";
                }
                for (Pane p : again) {
                    // A chart is told its data and its size at every draw and paints a frame for each (TimeChart, since KP1); the other pictures draw nothing.
                    boolean quietOne = bar ? !KeptBench.layoutRequested(p) || dirtyLanded.getOrDefault(p, false)
                            : landed.containsKey(p) && bench.repaints(p) - landed.get(p) <= (chart ? 2 : 0);
                    if (!quietOne && still) why = bar ? "a bar asked to be laid out again (" + KeptBench.layoutReason(p) + "; the first draw told " + landedFigures.get(p) + ")" : "a picture drew again (" + landed.get(p) + " then " + bench.repaints(p) + ")";
                    still &= quietOne;
                }
                bench.passes();
                String d = auctionOwn ? auctionChartAgainstNew(g, bench, page) : againstNew(bench, page);
                return new Object[]{held, before.size(), drew, waste, still, d, why, !java.util.Arrays.equals(figuresWere, deskFigures(g))};
            });
            if ((boolean) r[7]) figuresMoved++;
            if (DESK_KINDS.contains(kind)) deskSeen.append(" m").append(fx(g::getMonth)).append(' ').append(java.util.Arrays.toString(fx(() -> deskFigures(g))));
            kept += (int) r[0];
            had += (int) r[1];
            if ((int) r[2] > 0) repainted++;
            if ((int) r[3] > 0) wasted++;
            if ((boolean) r[4]) quiet++;
            else if (whyLoud == null) whyLoud = "month " + g.getMonth() + ", " + r[6];
            if (r[5] != null) {
                differ++;
                if (firstDiffer == null) firstDiffer = "month " + g.getMonth() + ", " + r[5];
            }
        }
        System.out.printf("  %s: %d on the page; %d of %d months drew it again, %d of them with nothing changed; %d of %d pictures handed back%n",
                what, count, repainted, PICTURE_MONTHS, wasted, kept, had);
        if (firstDiffer != null) System.out.println("  first difference: " + firstDiffer);
        if (whyLoud != null) System.out.println("  a redraw in the same month was not quiet: " + whyLoud);
        check(what + ": each month's redraw hands back nine in ten of the pictures it had, or more (" + kept + " of " + had + ")", kept * 10 >= had * 9);
        if (DESK_KINDS.contains(kind)) {
            if (figuresMoved == 0) System.out.println("  the desk's figures (the curve at 12 and 120 months, the book's worth), month by month:" + deskSeen);
            // WG1-R: the figures are the model's, and the fixture causes that they move: a picture that draws nothing in a month the model's figures did not
            // move is right, and the line below it would blame the picture for a desk with nothing to do (0 of 6 months, said of the default floor at 0.9.83).
            check("fixture: the figures " + what + " draws moved in " + figuresMoved + " of the " + PICTURE_MONTHS + " months watched (the curve at 12 and 120 months, the book's worth today)",
                    figuresMoved > 0);
            check("fixture: ...and the same month read twice moves none, so a move is a month's", java.util.Arrays.equals(deskFigures(g), deskFigures(g)));
        }
        // AU1's new own-city watch has six identical pictures; the deliberate mutations below cause its positive coverage.
        if (!auctionOwn) check(what + ": a month whose figures moved draws it again (" + repainted + " of " + PICTURE_MONTHS + " months did)", repainted > 0);
        check(what + ": no month draws it again with nothing changed in it", wasted == 0);
        check(what + (chart ? ": a redraw in the same month paints no more than the two frames a chart is told (its data, its size) (" : ": a redraw in the same month draws nothing (")
                + quiet + " of " + PICTURE_MONTHS + ")", quiet == PICTURE_MONTHS);
        check(what + ": the page equals a page built new at every month (" + differ + " differ)", differ == 0);
    }

    /** AU1: the exact sale the chart was told, for the red-on-main face/paint evidence. */
    static Auction.Result auctionChartSale(Pane chart) throws ReflectiveOperationException {
        java.lang.reflect.Field field = chart.getClass().getDeclaredField("r");
        field.setAccessible(true);
        return (Auction.Result) field.get(chart);
    }

    /** AU1: a chart's actual raster, including its dimensions, rather than the signature's rounded coordinates. */
    static int[] auctionChartPixels(Pane chart) {
        javafx.scene.image.WritableImage image = chart.snapshot(null, null);
        int width = (int) image.getWidth(), height = (int) image.getHeight();
        int[] pixels = new int[2 + width * height];
        pixels[0] = width;
        pixels[1] = height;
        image.getPixelReader().getPixels(0, 0, width, height, javafx.scene.image.PixelFormat.getIntArgbInstance(), pixels, 2, width);
        return pixels;
    }

    /** AU1: retain the full-page comparison and also compare the kept/fresh chart pixels, without signature rounding. */
    static String auctionChartAgainstNew(Game g, KeptBench bench, KeptBench.Page page) throws Exception {
        bench.passes();
        bench.finishPageAnimations();
        bench.settle();
        List<String> kept = bench.signature();
        int[] keptPixels = auctionChartPixels(bench.pictures("AuctionChart").get(0));
        bench.showFresh(page);
        bench.finishPageAnimations();
        bench.settle();
        List<String> fresh = bench.signature();
        int[] freshPixels = auctionChartPixels(bench.pictures("AuctionChart").get(0));
        bench.restoreKeptPage();
        boolean same = java.util.Arrays.equals(keptPixels, freshPixels);
        System.out.println("  AU1 m" + g.getMonth() + " kept/fresh pixels same " + same + ": " + pixelDifference(keptPixels, freshPixels));
        String difference = firstDifference(kept, fresh);
        return difference != null ? difference : same ? null : "the AuctionChart pixels differ: " + pixelDifference(keptPixels, freshPixels);
    }

    /** AU1: change one record component without reproducing either the auction or the screen's comparison scheme. */
    @SuppressWarnings("unchecked")
    static <T> T auctionWith(T record, String name, Object value) throws ReflectiveOperationException {
        java.lang.reflect.RecordComponent[] fields = record.getClass().getRecordComponents();
        Class<?>[] types = new Class<?>[fields.length];
        Object[] values = new Object[fields.length];
        boolean found = false;
        for (int i = 0; i < fields.length; i++) {
            types[i] = fields[i].getType();
            values[i] = fields[i].getAccessor().invoke(record);
            if (fields[i].getName().equals(name)) { values[i] = value; found = true; }
        }
        if (!found) throw new IllegalArgumentException(name);
        return (T) record.getClass().getDeclaredConstructor(types).newInstance(values);
    }

    record AuctionTelling(Auction.Result sale, Auction.Bidders bidders, java.util.function.DoubleFunction<String> money) { }

    /** AU1's standalone chart on the same themed, fixed host and CSS/layout passes as the bench's existing controlled probes. */
    static final class AuctionProbe {
        final KeptBench bench;
        final java.lang.reflect.Constructor<?> constructor;
        final java.lang.reflect.Method set, host, passes;
        final Pane kept, root;
        double width = 720;

        AuctionProbe(KeptBench bench, AuctionTelling initial) throws Exception {
            this.bench = bench;
            Class<?> type = Class.forName("ham.citybuildersim.ui.FinancesScreen$AuctionChart");
            constructor = type.getDeclaredConstructor(); constructor.setAccessible(true);
            set = type.getDeclaredMethod("set", Auction.Result.class, Auction.Bidders.class, java.util.function.DoubleFunction.class); set.setAccessible(true);
            host = KeptBench.class.getDeclaredMethod("probeFixed", javafx.scene.layout.Region.class, double.class, double.class); host.setAccessible(true);
            passes = KeptBench.class.getDeclaredMethod("passes", javafx.scene.Scene.class, javafx.scene.Parent.class); passes.setAccessible(true);
            kept = (Pane) constructor.newInstance();
            root = host(kept);
            tell(initial);
            bench.repaints(kept);
        }

        Pane host(Pane chart) throws Exception { return (Pane) host.invoke(bench, chart, 1300.0, 320.0); }

        void layout(Pane chart, Pane parent) throws Exception {
            chart.resizeRelocate(0, 0, width, 240);
            passes.invoke(null, parent.getScene(), parent);
        }

        void tell(AuctionTelling telling) throws Exception {
            set.invoke(kept, telling.sale(), telling.bidders(), telling.money());
            layout(kept, root);
        }

        Pane fresh(AuctionTelling telling) throws Exception {
            Pane chart = (Pane) constructor.newInstance(), parent = host(chart);
            set.invoke(chart, telling.sale(), telling.bidders(), telling.money());
            layout(chart, parent);
            return chart;
        }
    }

    /** Words actually installed on nodes, for the text-only/subpixel controls and the actual SFP1 output rows. */
    static List<String> auctionWords(javafx.scene.Node node) {
        List<String> words = new ArrayList<>();
        if (node instanceof javafx.scene.control.Labeled labeled) words.add(labeled.getText());
        if (node instanceof javafx.scene.Parent parent) for (javafx.scene.Node child : parent.getChildrenUnmodifiable()) words.addAll(auctionWords(child));
        return words;
    }

    static javafx.scene.shape.Circle auctionDot(Pane chart) {
        return chart.getChildren().stream().filter(n -> n instanceof javafx.scene.shape.Circle)
                .map(n -> (javafx.scene.shape.Circle) n).findFirst().orElseThrow();
    }

    /** Each positive premise is a changed fresh raster, and each negative premise is an exactly equal fresh raster. */
    static void auctionMutation(AuctionProbe probe, AuctionTelling base, String name, AuctionTelling changed, boolean moves, boolean subpixel) throws Exception {
        probe.tell(base);
        Pane first = probe.fresh(base);
        int[] before = auctionChartPixels(first);
        check("AU1 " + name + ": baseline kept equals fresh exactly", java.util.Arrays.equals(auctionChartPixels(probe.kept), before));
        int paints = probe.bench.repaints(probe.kept);
        probe.tell(changed);
        Pane fresh = probe.fresh(changed);
        int[] expected = auctionChartPixels(fresh), actual = auctionChartPixels(probe.kept);
        boolean differs = !java.util.Arrays.equals(before, expected);
        int drew = probe.bench.repaints(probe.kept) - paints;
        System.out.println("  AU1 mutation " + name + ": paints " + drew + ", fresh difference " + pixelDifference(before, expected));
        check("AU1 " + name + (moves ? ": fixture moves fresh pixels" : ": fixture leaves every fresh pixel unchanged"), differs == moves);
        check("AU1 " + name + (moves ? ": changed drawing repaints" : ": unchanged drawing does not repaint"), moves ? drew > 0 : drew == 0);
        check("AU1 " + name + ": kept equals fresh pixels exactly", java.util.Arrays.equals(actual, expected));
        if (subpixel) {
            double dx = Math.abs(auctionDot(first).getCenterX() - auctionDot(fresh).getCenterX());
            check("AU1 subpixel fixture moves the actual dot by more than zero and less than one pixel (" + dx + ")", dx > 0 && dx < 1);
            check("AU1 subpixel fixture keeps all displayed label text identical", auctionWords(first).equals(auctionWords(fresh)));
        }
        int quiet = probe.bench.repaints(probe.kept);
        probe.tell(changed);
        check("AU1 " + name + ": repeating the same telling is quiet", probe.bench.repaints(probe.kept) == quiet
                && java.util.Arrays.equals(auctionChartPixels(probe.kept), expected));
    }

    static AuctionTelling auctionTelling(Auction.Ask ask, Auction.Bidders bidders, Auction.Cap cap,
                                         java.util.function.DoubleFunction<String> money) {
        return new AuctionTelling(Auction.run(ask, bidders, cap), bidders, money);
    }

    /** AU1 N2: one of AuctionChart's static constants (SAMPLES, PATH_GRID, FACE_AT_TOP), read off the class. */
    static double auctionChartConstant(String name) throws ReflectiveOperationException {
        java.lang.reflect.Field field = Class.forName("ham.citybuildersim.ui.FinancesScreen$AuctionChart").getDeclaredField(name);
        field.setAccessible(true);
        return ((Number) field.get(null)).doubleValue();
    }

    /** AU1 N2: every coordinate the kept chart's prepared drawing hands a shape (a Stroke's ends, a Band's and the Total's points, the stop dot's centre); the Words' layout is no shape's and is left out. */
    @SuppressWarnings("unchecked")
    static List<Double> auctionPathCoordinates(Pane chart) throws ReflectiveOperationException {
        List<Double> out = new ArrayList<>();
        for (Object ink : (List<?>) healthcareField(healthcareField(chart, "picture"), "ink")) {
            switch (ink.getClass().getSimpleName()) {
                case "Stroke" -> { for (String f : new String[] { "x1", "y1", "x2", "y2" }) out.add((Double) healthcareField(ink, f)); }
                case "Band", "Total" -> out.addAll((List<Double>) healthcareField(ink, "points"));
                case "StopDot" -> { out.add((Double) healthcareField(ink, "x")); out.add((Double) healthcareField(ink, "y")); }
                default -> { }
            }
        }
        return out;
    }

    /** AU1 N2: the y of every vertex along each band's top edge in the kept chart's prepared drawing, the foot's band first (a Band's points run its top edge, then the edge under it back). */
    @SuppressWarnings("unchecked")
    static List<List<Double>> auctionBandTops(Pane chart) throws ReflectiveOperationException {
        List<List<Double>> out = new ArrayList<>();
        for (Object ink : (List<?>) healthcareField(healthcareField(chart, "picture"), "ink")) {
            if (!ink.getClass().getSimpleName().equals("Band")) continue;
            List<Double> points = (List<Double>) healthcareField(ink, "points"), edge = new ArrayList<>();
            for (int i = 1; i < points.size() / 2; i += 2) edge.add(points.get(i));
            out.add(edge);
        }
        return out;
    }

    /** AU1 N2: one of AuctionChart's static methods (yieldRange, heightOf), called by name on these arguments. */
    static Object auctionChartCall(String name, Object... args) throws ReflectiveOperationException {
        for (java.lang.reflect.Method method : Class.forName("ham.citybuildersim.ui.FinancesScreen$AuctionChart").getDeclaredMethods()) {
            if (!method.getName().equals(name) || method.getParameterCount() != args.length) continue;
            method.setAccessible(true);
            return method.invoke(null, args);
        }
        throw new NoSuchMethodException(name);
    }

    /**
     * AU1 N2: each band's top edge at the chart's even sample yields (SAMPLES + 1 of them across the axis), before any projection
     * to a shape peer's precision: what no prepared drawing can say once it has been put on a grid. The axis (yieldRange) and the
     * heights (heightOf) are the chart's own; what is here is the even samples and the stacking of the auction's four bids, which
     * the caller holds to the prepared drawing's own vertices.
     */
    static double[][] auctionRawTops(AuctionTelling t) throws ReflectiveOperationException {
        int samples = (int) auctionChartConstant("SAMPLES");
        Auction.Ask ask = t.sale().ask();
        double[] range = (double[]) auctionChartCall("yieldRange", t.sale());
        double[][] out = new double[4][samples + 1];
        for (int i = 0; i <= samples; i++) {
            Auction.Fill bids = Auction.bidsAt(range[0] + (range[1] - range[0]) * i / samples, t.bidders(), ask);
            double[] cum = new double[4];
            cum[0] = bids.households();
            cum[1] = cum[0] + bids.firms();
            cum[2] = cum[1] + bids.world();
            cum[3] = cum[2] + bids.bank();
            for (int k = 0; k < 4; k++) out[k][i] = (double) auctionChartCall("heightOf", cum[k], ask.face());
        }
        return out;
    }

    /** AU1 N2: the kept chart's prepared drawing keeps every shape coordinate on the grid of 1/PATH_GRID pixel, each exactly the float the shape peer draws. */
    static boolean auctionOnGrid(Pane chart) throws ReflectiveOperationException {
        double grid = auctionChartConstant("PATH_GRID");
        for (double v : auctionPathCoordinates(chart)) if (v * grid != Math.rint(v * grid) || v != (double) (float) v) return false;
        return true;
    }

    /**
     * AU1 N2 (FPA1's review of SFP1/AU1): in a played city the face moved 9 in 4,313,910,641 from one month to the next with every
     * raster identical, and a band standing at mid-height moves a vertex's y by about 1e-7 pixel, which crosses a float rounding
     * boundary at some vertices: the Reading differed and the chart painted again to the same picture. The fixture causes it: a face
     * of that size, the four bidders each a fraction of it so the bands stand between the foot and the top, and that dust.
     */
    static void auctionMidHeightDust(KeptBench bench, java.util.function.DoubleFunction<String> money) throws Exception {
        double face = 4_313_910_641.0, dustFace = face * (1 + 9.0 / face);
        Auction.Ask ask = new Auction.Ask(Auction.Kind.BOND, 120, face, .04, Double.NaN, .001);
        // The households' spare 10 billion (a quarter of it in one issue), the firms' idle 20 billion, a month of output 8 billion, the bank's room 3 billion.
        Auction.Bidders bidders = new Auction.Bidders(.02, .03, .005, 1e10, 2e10, 0, 0, false, 8e9, 3e9, .003031);
        Auction.Cap cap = Auction.Cap.at(.05);
        AuctionTelling base = auctionTelling(ask, bidders, cap, money);
        AuctionTelling dust = auctionTelling(auctionWith(ask, "face", dustFace), bidders, cap, money);
        check("AU1 N2 fixture: the steady sale sells the whole face above fair, at a stop inside the yield axis", !base.sale().shortSale()
                && base.sale().sold() == face && base.sale().stop() > ask.fair() && base.sale().stop() < base.sale().ceiling());
        double ulps = (dustFace - face) / Math.ulp(face);
        check("AU1 N2 fixture: the dust moves the face by more than a million ulps of it", ulps > 1e6);
        AuctionProbe mid = new AuctionProbe(bench, base);
        mid.tell(base);
        double top = (double) auctionChartCall("heightOf", auctionChartConstant("FACE_AT_TOP") * face, face), foot = (double) auctionChartCall("heightOf", 0.0, face);
        List<List<Double>> tops = auctionBandTops(mid.kept);
        int standing = 0;
        for (List<Double> edge : tops) for (double y : edge) if (y > top + 1 && y < foot - 1) standing++;
        check("AU1 N2 fixture: a band's top edge has vertices strictly between the foot and the top, a pixel clear of both", standing > 0);
        double[][] rawBase = auctionRawTops(base), rawDust = auctionRawTops(dust);
        boolean agrees = true;
        for (int k = 0; k < 4; k++) for (double raw : rawBase[k]) {
            boolean found = false;
            for (double y : tops.get(k)) found |= Math.abs(y - raw) < .01;
            agrees &= found;
        }
        check("AU1 N2 fixture: the heights the harness reads from the bids are the prepared drawing's own vertices, to a hundredth of a pixel", agrees);
        int crossed = 0;
        String first = null;
        for (int k = 0; k < 4; k++) for (int i = 0; i < rawBase[k].length; i++) {
            double y = rawBase[k][i];
            if (y > top + 1 && y < foot - 1 && (float) y != (float) rawDust[k][i]) {
                crossed++;
                if (first == null) first = "band " + k + " sample " + i + ": y " + y + " -> " + rawDust[k][i] + ", float " + (float) y + " -> " + (float) rawDust[k][i]
                        + " (" + Math.abs((double) (float) rawDust[k][i] - (float) y) + " px)";
            }
        }
        System.out.println("  AU1 N2 fixture: face " + face + " -> " + dustFace + " (" + (dustFace - face) + ", " + ulps + " ulps); " + standing
                + " mid-height top-edge vertices; " + crossed + " cross a float vertex, the first at " + first);
        check("AU1 N2 fixture: the dust moves the float projection of a mid-height band vertex", crossed > 0);
        int positions = -1;
        String why = null;
        try { positions = Class.forName("com.sun.marlin.MarlinConst").getField("SUBPIXEL_POSITIONS_X").getInt(null); }
        catch (ReflectiveOperationException | LinkageError e) { why = e.toString(); }
        check("AU1 N2 the chart's grid is the positions across a pixel Marlin places an edge at", positions == (int) auctionChartConstant("PATH_GRID"), why);
        check("AU1 N2 the steady telling's shape coordinates stand on that grid, each exactly a float", auctionOnGrid(mid.kept));
        auctionMutation(mid, base, "N2 mid-height face dust crossing a float vertex", dust, false, false);
        check("AU1 N2 the dusted telling's shape coordinates stand on that grid, each exactly a float", auctionOnGrid(mid.kept));
        auctionMutation(mid, base, "N2 mid-height firm band", auctionTelling(ask, auctionWith(bidders, "firmsIdle", 3e10), cap, money), true, false);
        auctionMutation(mid, base, "N2 mid-height bank room", auctionTelling(ask, auctionWith(bidders, "bankRoomFace", 3.4e9), cap, money), true, false);
    }

    /** AU1: exact raster controls for drawn/unused fields, real subpixel geometry, current formatters, tooltip-only changes and resizing. */
    static void auctionChartMutations(KeptBench bench) throws Exception {
        System.out.println("\n--- AU1: AuctionChart's consumed figures, tooltip and resize ---");
        fx(() -> {
            java.util.function.DoubleFunction<String> money = Money::money;
            Auction.Ask ask = new Auction.Ask(Auction.Kind.BOND, 120, 1000, .04, Double.NaN, .001);
            Auction.Bidders bidders = new Auction.Bidders(0, 0, 0, 0, 0, 0, 0, false, 0, 1200, .003031);
            Auction.Cap cap = Auction.Cap.at(.05);
            AuctionTelling base = auctionTelling(ask, bidders, cap, money);
            check("AU1 fixture: the actual auction fully sells the positive face above fair", !base.sale().shortSale()
                    && base.sale().sold() == ask.face() && base.sale().stop() > ask.fair());
            AuctionProbe probe = new AuctionProbe(bench, base);
            auctionMutation(probe, base, "face", auctionTelling(auctionWith(ask, "face", 1400.0), bidders, cap, money), true, false);
            auctionMutation(probe, base, "fair", auctionTelling(auctionWith(ask, "fair", .042), bidders, cap, money), true, false);
            auctionMutation(probe, base, "ceiling", auctionTelling(ask, bidders, Auction.Cap.at(.047), money), true, false);
            auctionMutation(probe, base, "Fill it", auctionTelling(ask, bidders, Auction.Cap.FILL, money), true, false);
            auctionMutation(probe, base, "short sale/sold", auctionTelling(ask, auctionWith(bidders, "bankRoomFace", 350.0), cap, money), true, false);
            auctionMutation(probe, base, "bank band", auctionTelling(ask, auctionWith(bidders, "bankRoomFace", 1300.0), cap, money), true, false);
            auctionMutation(probe, base, "bank step/stop", auctionTelling(ask, auctionWith(bidders, "bankExtra", .0045), cap, money), true, false);
            auctionMutation(probe, base, "household band", auctionTelling(ask, auctionWith(bidders, "householdSpare", 2500.0), cap, money), true, false);
            auctionMutation(probe, base, "firm band", auctionTelling(ask, auctionWith(bidders, "firmsIdle", 1000.0), cap, money), true, false);
            Auction.Bidders foreign = auctionWith(bidders, "monthlyGdp", 1000.0);
            auctionMutation(probe, base, "world band", auctionTelling(ask, foreign, cap, money), true, false);
            auctionMutation(probe, base, "subpixel bank step", auctionTelling(ask, auctionWith(bidders, "bankExtra", .003033), cap, money), true, true);
            auctionMutation(probe, base, "formatter words", new AuctionTelling(base.sale(), bidders, v -> "marked " + money.apply(v)), true, false);
            auctionMutation(probe, base, "equal formatter/new function", new AuctionTelling(base.sale(), bidders, v -> Money.money(v)), false, false);
            auctionMutation(probe, base, "fee/proceeds", auctionTelling(auctionWith(ask, "fee", .002), bidders, cap, money), false, false);
            for (String field : List.of("coupon", "pricePer100", "proceeds")) {
                double old = (double) base.sale().getClass().getDeclaredMethod(field).invoke(base.sale());
                auctionMutation(probe, base, "unused Result." + field, new AuctionTelling(auctionWith(base.sale(), field, old + 1), bidders, money), false, false);
            }
            Auction.Fill fills = base.sale().fills();
            auctionMutation(probe, base, "unused allocation", new AuctionTelling(auctionWith(base.sale(), "fills",
                    new Auction.Fill(fills.households() + 1, fills.firms(), fills.world(), fills.bank() - 1)), bidders, money), false, false);
            AuctionTelling dust = auctionTelling(auctionWith(ask, "face", Math.nextUp(ask.face())), auctionWith(bidders, "bankRoomFace", Math.nextUp(bidders.bankRoomFace())), cap, money);
            auctionMutation(probe, base, "face/bidder dust", dust, false, false);
            check("AU1 latest quiet raw inputs are retained for resize", auctionChartSale(probe.kept) == dust.sale()
                    && healthcareField(probe.kept, "bidders") == dust.bidders());
            AuctionTelling cover = new AuctionTelling(auctionWith(base.sale(), "cover", base.sale().cover() + 1), bidders, money);
            probe.tell(base);
            javafx.scene.control.Tooltip tip = (javafx.scene.control.Tooltip) healthcareField(probe.kept, "stopTip");
            String oldTip = tip.getText();
            javafx.scene.shape.Circle oldDot = auctionDot(probe.kept);
            auctionMutation(probe, base, "tooltip-only cover", cover, false, false);
            Pane coverFresh = probe.fresh(cover);
            check("AU1 tooltip-only cover refreshes the same tooltip on the same dot to fresh displayed text", tip == healthcareField(probe.kept, "stopTip")
                    && oldDot == auctionDot(probe.kept) && !tip.getText().equals(oldTip)
                    && tip.getText().equals(((javafx.scene.control.Tooltip) healthcareField(coverFresh, "stopTip")).getText()));
            auctionMutation(probe, base, "subdisplay tooltip cover", new AuctionTelling(auctionWith(base.sale(), "cover", Math.nextUp(base.sale().cover())), bidders, money), false, false);
            auctionMidHeightDust(bench, money);
            probe.tell(dust);
            for (double width : new double[]{720.625, 877.3, 420, 1153.75}) {
                int paints = bench.repaints(probe.kept);
                int[] before = auctionChartPixels(probe.kept);
                probe.width = width;
                probe.layout(probe.kept, probe.root);
                int[] fresh = auctionChartPixels(probe.fresh(dust));
                check("AU1 resize to " + width + " changes fresh pixels and repaints", !java.util.Arrays.equals(before, fresh) && bench.repaints(probe.kept) > paints);
                check("AU1 resize to " + width + " uses latest quiet inputs and equals fresh exactly", java.util.Arrays.equals(auctionChartPixels(probe.kept), fresh));
                int quiet = bench.repaints(probe.kept);
                probe.tell(dust);
                check("AU1 telling after resize to " + width + " is quiet", bench.repaints(probe.kept) == quiet);
            }
            return null;
        });
    }

    /** SFP1: invoke the actual row and its caption in a Kept draw; power revenue is work with no Good to dereference. */
    static void sectorOutputRows(KeptBench bench) throws Exception {
        System.out.println("\n--- SFP1: the actual power/work output rows and captions ---");
        fx(() -> {
            Object ui = healthcareField(bench, "ui"), screen = healthcareField(ui, "sectorScreen");
            Class<?> type = screen.getClass(), poolType = Class.forName("ham.citybuildersim.ui.Kept$Pool");
            java.lang.reflect.Method row = type.getDeclaredMethod("outputRow", SectorFlow.Out.class, SectorFlow.Flow.class);
            java.lang.reflect.Method money = type.getDeclaredMethod("m", double.class);
            java.lang.reflect.Constructor<?> pool = poolType.getDeclaredConstructor();
            java.lang.reflect.Method draw = Class.forName("ham.citybuildersim.ui.Kept").getDeclaredMethod("draw", poolType, Runnable.class);
            row.setAccessible(true); money.setAccessible(true); pool.setAccessible(true); draw.setAccessible(true);
            SectorFlow.Out power = new SectorFlow.Out(null, SectorFlow.POWER_SOLD, Double.NaN, Double.NaN, 0, 0, 0, 0, 0, Double.NaN, 12345.678, 987.654, Double.NaN, Double.NaN);
            SectorFlow.Out work = new SectorFlow.Out(null, "Building work billed", Double.NaN, Double.NaN, 0, 0, 0, 0, 0, Double.NaN, 7654.321, 0, Double.NaN, Double.NaN);
            SectorFlow.Flow flow = new SectorFlow.Flow(null, List.of(), List.of(power, work), null, true, null, Double.NaN, Double.NaN);
            Pane[] rows = new Pane[flow.outputs().size()];
            draw.invoke(null, pool.newInstance(), (Runnable) () -> {
                try { for (int i = 0; i < rows.length; i++) rows[i] = (Pane) row.invoke(screen, flow.outputs().get(i), flow); }
                catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
            });
            for (int i = 0; i < rows.length; i++) {
                SectorFlow.Out output = flow.outputs().get(i);
                List<String> words = auctionWords(rows[i].getChildren().get(0));
                String caption = ((javafx.scene.control.Label) rows[i].getChildren().get(rows[i].getChildren().size() - 1)).getText();
                check("SFP1 " + output.name() + ": actual output row shows that Out's own name and money", output.good() == null && output.money() > 0
                        && words.contains(output.name()) && words.contains((String) money.invoke(null, output.money())));
                check("SFP1 " + output.name() + ": actual row keeps its caption", caption.equals(i == 0 ? SectorFlow.POWER_SOLD_WORDS : "billed: work, not a good"));
            }
            return null;
        });
    }

    /* ----- the count-up (65) ----- */

    /** The animations a draw has started since `before` that are running now: {pops, counts and growths, others}. */
    static int[] started(KeptBench bench, java.util.Set<Animation> before) {
        int pops = 0, grows = 0, other = 0;
        for (Animation a : bench.pageAnimations()) {
            if (before.contains(a) || a.getStatus() == Animation.Status.STOPPED) continue;
            if (a instanceof javafx.animation.ScaleTransition) pops++;
            else if (a instanceof javafx.animation.Timeline) grows++;
            else other++;
        }
        return new int[]{pops, grows, other};
    }

    /** The animations on the page now, as a set by identity. */
    static java.util.Set<Animation> animationsNow(KeptBench bench) {
        java.util.Set<Animation> set = Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        set.addAll(bench.pageAnimations());
        return set;
    }

    /** How many animations of a kind run on the page now. */
    static int running(KeptBench bench, Class<? extends Animation> kind) {
        int n = 0;
        for (Animation a : bench.pageAnimations()) if (kind.isInstance(a) && a.getStatus() != Animation.Status.STOPPED) n++;
        return n;
    }

    /** What is wrong with a page on which nothing may animate: a running animation, a figure not at rest. Empty when nothing is. */
    static String stillOrNot(KeptBench bench) {
        StringBuilder bad = new StringBuilder();
        if (bench.animating()) bad.append("an animation is still running; ");
        int off = bench.notAtRest();
        if (off > 0) bad.append(off).append(" figures are not at rest; ");
        return bad.toString();
    }

    /**
     * One clock speed of section 65 on the Bank tab (the Overview when `page` is null): the page is shown, a month lands (one that moved
     * the capital ratio, on the Overview) and it is shown again; the PROFIT figure pops and the capital gauge grows exactly where `expect`
     * says. Where nothing counts, nothing runs, every figure is at rest, and the page is the page built new. Null, or what was wrong.
     */
    static String bankRung(Game g, KeptBench bench, String page, int at, boolean paused, boolean expect) throws Exception {
        bench.clock(!paused, null);
        bench.speed(at);
        bench.bankOpen(page == null ? null : "pages", page, false);
        bench.showBank();
        bench.finishPageAnimations();
        bench.passes();
        java.util.Set<Animation> before = animationsNow(bench);
        // The gauge grows only while the risk-weighted ratio binds, and no bank of this harness is held by it (its book is almost all equity, so the
        // leverage ratio binds, or the risk-weighted ratio is far above the bar's scale): the fixture causes the condition through the model's own
        // setter for the book weighed for risk, large enough that the risk-weighted ratio is the tighter and under the scale, for the month that
        // moved the ratio. (Bank.setWeightedBook is Game.refreshBank()'s: the next month's pass weighs the book again from the debts.)
        Bank bank = g.getBank();
        boolean moved = false;
        String saw = "";
        for (int i = 0; i < 12 && !moved; i++) {
            month(g);
            if (page != null) {
                moved = true;
            } else {
                steerGauge(g);
                moved = bench.bankGaugeMoved();
                double[] gauge = bench.gaugeNumbers();
                saw = "leverage binds: " + bank.leverageBinds() + "; the gauge says " + gauge[0] + ", the month before " + gauge[1] + ", on a scale of " + gauge[2];
            }
        }
        if (!moved) return "no month in twelve moved the capital ratio (" + saw + ")";
        return bankRungChecks(g, bench, page, at, paused, expect, before);
    }

    /** The Bank's risk-weighted ratio made the one that binds (see bankRung()): the book weighed for risk set to twenty times what the bank holds. */
    static void steerGauge(Game g) {
        Bank bank = g.getBank();
        bank.setWeightedBook(20 * (bank.exposure() + Math.abs(bank.equity())), 0, 0);
    }

    /** ...what the month that landed started, once shown (the weighted book still steered on the Overview, so that the page built new beside it is drawn on the same bank). */
    private static String bankRungChecks(Game g, KeptBench bench, String page, int at, boolean paused, boolean expect, java.util.Set<Animation> before) throws Exception {
        bench.showBank();
        bench.passes();
        int[] s = started(bench, before);
        StringBuilder bad = new StringBuilder();
        if ((s[0] > 0) != expect) bad.append(expect ? "the PROFIT figure did not pop; " : "the PROFIT figure popped; ");
        if (page == null && (s[1] > 0) != expect) bad.append(expect ? "the capital gauge did not grow; " : "the capital gauge grew; ");
        if (!expect) {
            bad.append(stillOrNot(bench));
            KeptBench.Page p = bench.bank("the page", page == null ? null : "pages", page, false);
            String d = againstNewAsIs(bench, p);
            if (d != null) bad.append("not the page built new: ").append(d.replace('\n', ' ')).append("; ");
        }
        return bad.length() == 0 ? null : "at " + (paused ? "a paused clock" : KeptBench.speedLadder()[at] + "x") + " on " + (page == null ? "the Overview" : page) + ": " + bad;
    }

    /**
     * A holding and a payment settled into the model fields the Portfolio reads, after the real month has landed.
     * WHY (KS1): waiting for an ordinary dividend can leave all 48 months without a payment or a change in the hero's rounded words.
     */
    static void fundPaymentMonth(Game g) {
        double before = Math.abs(g.fundValue());
        month(g);
        Equity equity = g.getEquity();
        if (!(equity.getCityRescueShares(Equity.BANK) > 0)) equity.issueToCityRescue(Equity.BANK, Math.max(1, equity.getShares(Equity.BANK)));
        double worth = Math.abs(g.fundValue());
        double payment = Math.max(1_000_000 * PriceLevel.FACTOR, Math.max(worth / 10, before * 1.1 - worth));
        g.getFund().receiveDividend(payment, 1);
        g.getFund().getLedger().dividend(Equity.COMPANIES[Equity.BANK], payment, 1, g.getMonth());
    }

    /** ...and the fund's Portfolio, through the tab's real show method: the worth counts on and a payment pops. */
    static String fundRung(Game g, KeptBench bench, int at, boolean paused, boolean expect) throws Exception {
        bench.clock(!paused, null);
        bench.speed(at);
        bench.financesOpen("The city's fund", "Portfolio");
        bench.showFinances();
        bench.finishPageAnimations();
        bench.passes();
        java.util.Set<Animation> before = animationsNow(bench);
        String wasWorth = bench.fundWorth();
        fundPaymentMonth(g);
        bench.showFinances();
        bench.passes();
        int[] s = started(bench, before);
        String still = stillOrNot(bench);
        boolean paid = bench.paidLines() > 0;
        bench.finishPageAnimations();
        bench.passes();
        if (!paid || java.util.Objects.equals(wasWorth, bench.fundWorth())) return "the supplied holding's payment did not move the Portfolio's worth and payment line";
        StringBuilder bad = new StringBuilder();
        if ((s[0] > 0) != expect) bad.append(expect ? "no payment popped; " : "a payment popped; ");
        if ((s[1] > 0) != expect) bad.append(expect ? "the worth did not count on; " : "the worth counted on; ");
        if (!expect) {
            bad.append(still);
            KeptBench.Page p = bench.finances("the page", "The city's fund", "Portfolio");
            String d = againstNewAsIs(bench, p);
            if (d != null) bad.append("not the page built new: ").append(d.replace('\n', ' ')).append("; ");
        }
        return bad.length() == 0 ? null : "at " + (paused ? "a paused clock" : KeptBench.speedLadder()[at] + "x") + " on the fund: " + bad;
    }

    /** Section 65: Bank profit/capital and Fund worth/payment animations obey paused/COUNT_UP_TOP at every rung, stop above it and show current figures. */
    static void moneyCountUp(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 65: the count-up only at 1x-10x (Bank and the fund) ---");
        double[] ladder = KeptBench.speedLadder();
        double top = KeptBench.countUpTop();
        int countingRungs = 0;
        for (double speed : ladder) if (speed <= top) countingRungs++;
        System.out.printf("  the ladder has %d rungs, %d of them at or under COUNT_UP_TOP (%.0fx)%n", ladder.length, countingRungs, top);
        String[][] views = {{"bank", null, "the Bank Overview's PROFIT pop and capital gauge"}, {"bank", "Its books", "the Its books page's status strip"},
                {"fund", null, "the fund's worth and a payment"}};
        for (String[] view : views) {
            boolean bankView = view[0].equals("bank");
            StringBuilder wrong = new StringBuilder();
            fx(() -> {
                bench.forgetMoney();
                return null;
            });
            for (int rung = 0; rung <= ladder.length; rung++) {
                // The last pass is the clock stopped, at the top rung: a month stepped by hand counts at any speed.
                boolean paused = rung == ladder.length;
                int at = paused ? ladder.length - 1 : rung;
                boolean expect = paused || ladder[at] <= top;
                String result = fx(() -> bankView ? bankRung(g, bench, view[1], at, paused, expect) : fundRung(g, bench, at, paused, expect));
                if (result != null) wrong.append(wrong.length() == 0 ? "" : "; ").append(result);
            }
            if (wrong.length() > 0) System.out.println("  " + view[2] + ": " + wrong);
            check("a month landing starts " + view[2] + " exactly at the rungs countsUp() allows, and when paused (" + (ladder.length + 1) + " clocks)", wrong.length() == 0);

            // An animation running when the clock has been sped past the top: the next month sets the figures at once and stops it. On the Bank's
            // Overview the gauge's growth is among them, so the risk-weighted ratio is made the binding one as in bankRung().
            String stopped = fx(() -> {
                int slow = 0;
                while (ladder[slow] > top) slow++;
                boolean steer = bankView && view[1] == null;
                try {
                    bench.clock(true, null);
                    bench.speed(slow);
                    if (bankView) bench.bankOpen(view[1] == null ? null : "pages", view[1], false);
                    else bench.financesOpen("The city's fund", "Portfolio");
                    Runnable show = bankView ? bench::showBank : bench::showFinances;
                    show.run();
                    bench.finishPageAnimations();
                    bench.passes();
                    boolean ok = false;
                    for (int i = 0; i < 48 && !ok; i++) {
                        if (bankView) month(g);
                        else fundPaymentMonth(g);
                        if (steer) steerGauge(g);
                        show.run();
                        bench.passes();
                        boolean pops = running(bench, javafx.animation.ScaleTransition.class) > 0, counts = running(bench, javafx.animation.Timeline.class) > 0;
                        ok = pops && (steer || !bankView ? counts : true) && (bankView || bench.paidLines() > 0);
                    }
                    if (!ok) return "no animation was running to stop";
                    List<Animation> running = new ArrayList<>(bench.pageAnimations());
                    bench.speed(ladder.length - 1);
                    if (bankView) month(g);
                    else fundPaymentMonth(g);
                    show.run();
                    bench.passes();
                    // (An animation on a node the month took off the page - a payment's label for a holding that paid nothing now - runs out its 440 ms by itself.)
                    java.util.Set<Animation> onPage = animationsNow(bench);
                    for (Animation a : running) {
                        if (onPage.contains(a) && a.getStatus() != Animation.Status.STOPPED) return "an animation is still " + a.getStatus();
                    }
                    String bad = stillOrNot(bench);
                    if (!bad.isEmpty()) return bad;
                    KeptBench.Page p = bankView ? bench.bank("the page", view[1] == null ? null : "pages", view[1], false)
                            : bench.finances("the page", "The city's fund", "Portfolio");
                    String d = againstNewAsIs(bench, p);
                    return d == null ? null : "the page is not the page built new: " + d.replace('\n', ' ');
                } finally {
                    // (nothing to put back: the next month's pass weighs the book again from the debts)
                }
            });
            if (stopped != null) System.out.println("  " + view[2] + ": " + stopped);
            check("an animation running when a month lands past COUNT_UP_TOP is stopped on " + view[2] + ", and the page is the month's", stopped == null);
        }
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
    }

    /* ----- the boxes (66) ----- */

    /**
     * One box on a page, given the focus and typed into (a node's `setFocused` when this scene has no window to give the focus: the line says which): a
     * month landed through the real show method twice - the same node, its text, its caret and its focus; a chip pressed while the box has the focus - the
     * text a page built new shows in the box, the caret at its end, the focus still there; and the page then equal to one built new.
     */
    static void boxHeld(Game g, KeptBench bench, String name, KeptBench.Page page, Hand setup, Runnable show,
                        java.util.function.Supplier<javafx.scene.control.TextField> find, String typed, int caret, String chip) throws Exception {
        Object[] r = fx(() -> {
            bench.home(page);
            String refused = setup.on(bench);
            if (refused != null) return new Object[]{refused};
            show.run();
            bench.passes();
            bench.settle();
            javafx.scene.control.TextField box = find.get();
            if (box == null) return new Object[]{"the page has no such box"};
            String how = KeptBench.boxFocus(box, typed);
            box.positionCaret(caret);
            Object[] s0 = KeptBench.boxState(box);
            month(g);
            show.run();
            bench.passes();
            Object[] s1 = KeptBench.boxState(find.get());
            month(g);
            show.run();
            bench.passes();
            Object[] s2 = KeptBench.boxState(find.get());
            boolean pressed = bench.pressChip(chip);
            bench.passes();
            Object[] s3 = KeptBench.boxState(find.get());
            // What a page built new shows in the box, and whether the page is equal to it (the box let go first: a focus ring is not a page's).
            bench.showFresh(page);
            String freshText = find.get() == null ? null : find.get().getText();
            bench.restoreKeptPage();
            show.run();
            bench.passes();
            javafx.scene.control.TextField last = find.get();
            // (A box gone from the page is a failure said, not a NullPointerException on the FX thread, which kept the JVM alive: FB6.)
            if (s1 == null || s2 == null) return new Object[]{"the box is not on the page a month later"};
            if (s3 == null || last == null) return new Object[]{"the box is not on the page drawn again after the chip"};
            KeptBench.boxBlur(last);
            String d = againstNew(bench, page);
            return new Object[]{null, how, s0, s1, s2, pressed, s3, freshText, d};
        });
        if (r[0] != null) {
            System.out.println("  " + name + ": " + r[0]);
            check(name + ": the box can be reached (" + r[0] + ")", false);
            return;
        }
        String how = (String) r[1];
        Object[] s0 = (Object[]) r[2], s1 = (Object[]) r[3], s2 = (Object[]) r[4], s3 = (Object[]) r[6];
        System.out.printf("  %s took the focus by: %s; typed \"%s\" (caret %s), after a month \"%s\" (caret %s), a chip \"%s\" pressed: \"%s\" (caret %s), a page built new says \"%s\"%n",
                name, how, s0[1], s0[2], s1[1], s1[2], chip, s3[1], s3[2], r[7]);
        check(name + ": takes the focus (" + how + ")", how.equals("requestFocus") || how.equals("setFocused by reflection"));
        check(name + ": a month landing keeps the box (the same node)", s1[0] == s0[0] && s2[0] == s0[0]);
        check(name + ": ...its text (\"" + s2[1] + "\")", typed.equals(s1[1]) && typed.equals(s2[1]));
        check(name + ": ...its caret (" + s0[2] + " before, " + s1[2] + " and " + s2[2] + " after)", s0[2].equals(s1[2]) && s0[2].equals(s2[2]));
        check(name + ": ...and its focus", (boolean) s1[3] && (boolean) s2[3]);
        check(name + ": the chip \"" + chip + "\" is on the page, and pressed", (boolean) r[5]);
        check(name + ": a chip pressed while the box has the focus leaves the same node", s3[0] == s0[0]);
        check(name + ": ...sets its text to what a page built new shows (\"" + s3[1] + "\")", r[7] != null && r[7].equals(s3[1]));
        boolean moved = !s2[1].equals(s3[1]);
        check(name + (moved ? ": ...the caret at the end (" : ": ...the text unmoved by the chip, the caret where it was (") + s3[2] + ")",
                moved ? (int) s3[2] == ((String) s3[1]).length() : s3[2].equals(s2[2]));
        check(name + ": ...the focus still on it", (boolean) s3[3]);
        check(name + ": ...and the page is equal to a page built new", r[8] == null);
        if (r[8] != null) System.out.println("  " + r[8]);
    }

    /** Section 66 Enter (KP2b/KP5): focused yield "4.5" commits and redraws as "4.500" on the same node/caret/focus; putBack restores the cap around the test. */
    static void boxEnter(Game g, KeptBench bench, String name, KeptBench.Page page, Hand setup, Runnable show,
                         java.util.function.Supplier<javafx.scene.control.TextField> find, java.util.function.Supplier<Auction.Cap> capNow,
                         Runnable putBack, String typed) throws Exception {
        Object[] r = fx(() -> {
            putBack.run();
            bench.home(page);
            String refused = setup.on(bench);
            if (refused != null) return new Object[]{refused};
            show.run();
            bench.passes();
            bench.settle();
            javafx.scene.control.TextField box = find.get();
            if (box == null) return new Object[]{"the page has no such box"};
            String how = KeptBench.boxFocus(box, typed);
            Object[] s0 = KeptBench.boxState(box);
            // Enter: the box's own action, as the key fires it.
            box.fireEvent(new javafx.event.ActionEvent());
            bench.passes();
            Object[] s1 = KeptBench.boxState(find.get());
            Auction.Cap cap = capNow.get();
            // What a page built new shows in the box (the cap Enter set), and whether the page is equal to it (the box let go first).
            bench.showFresh(page);
            String freshText = find.get() == null ? null : find.get().getText();
            bench.restoreKeptPage();
            show.run();
            bench.passes();
            KeptBench.boxBlur(find.get());
            String d = againstNew(bench, page);
            putBack.run();
            return new Object[]{null, how, s0, s1, cap, freshText, d};
        });
        if (r[0] != null) {
            System.out.println("  " + name + ": " + r[0]);
            check(name + ": the box can be reached for Enter (" + r[0] + ")", false);
            return;
        }
        String how = (String) r[1];
        Object[] s0 = (Object[]) r[2], s1 = (Object[]) r[3];
        Auction.Cap cap = (Auction.Cap) r[4], named = KeptBench.yieldCapOf(typed);
        String shows = KeptBench.yieldText(cap);
        System.out.printf("  %s took the focus by: %s; typed \"%s\", Enter: \"%s\" (caret %s), the cap now %s, a page built new says \"%s\"%n",
                name, how, typed, s1[1], s1[2], shows, r[5]);
        check(name + ": takes the focus for Enter (" + how + ")", how.equals("requestFocus") || how.equals("setFocused by reflection"));
        check(name + ": Enter sets the cap to the yield typed (" + shows + ")", cap.mode() == Auction.Mode.YIELD && Math.abs(cap.value() - named.value()) < 1e-12);
        check(name + ": what was typed is not what the page shows for it (\"" + typed + "\", \"" + shows + "\"): the box has something to change", !typed.equals(shows));
        check(name + ": Enter leaves the same node", s1[0] == s0[0]);
        check(name + ": ...its text what the cap reads on a page built new (\"" + s1[1] + "\")", shows.equals(s1[1]) && shows.equals(r[5]));
        check(name + ": ...the caret at the end (" + s1[2] + ")", s1[1] != null && (int) s1[2] == ((String) s1[1]).length());
        check(name + ": ...the focus still on it", (boolean) s1[3]);
        check(name + ": ...and the page is equal to a page built new", r[6] == null);
        if (r[6] != null) System.out.println("  " + r[6]);
    }

    /** Section 66: the boxes keep the player's hand - Close it now's two, the ask's, the yield boxes of Borrow's and the rollover's chips (typed into, a chip pressed, and Enter), the fund's search box. */
    static void moneyControls(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 66: the boxes keep the player's hand ---");
        Debt piece = paperLasting(g, bench, "Close it now's boxes");
        List<String> moneys = KeptBench.borrowMoneys();
        double ask = fx(() -> Math.max(g.minimumIssueSize() * 4, g.getCash() / 6));
        Auction.Cap rollover = g.getRolloverCap();
        Hand borrow = b -> {
            b.financesBorrow("Term", 10, moneys.get(0), ask, false, false);
            return null;
        };
        if (piece == null) {
            check("the city has a piece of paper to close", false);
        } else {
            KeptBench.Page close = fx(() -> bench.finances("Close it now", "The book", "Every piece"));
            boxHeld(g, bench, "Close it now's face box", close, closeOf(piece), bench::showFinances, () -> bench.financesCloseBoxes()[0], "1,000,000", 5, "a half");
            boxHeld(g, bench, "Close it now's price box", close, closeOf(piece), bench::showFinances, () -> bench.financesCloseBoxes()[1], "98.5", 2, "no limit");
        }
        KeptBench.Page home = fx(() -> bench.finances("Borrow at home", "Borrow", "At home"));
        boxHeld(g, bench, "the ask's box", home, borrow, bench::showFinances, bench::financesAskBox, "2.5T", 2, "×10");
        boxHeld(g, bench, "Borrow's yield box", home, borrow, bench::showFinances, bench::yieldBox, "4.5", 2, "Fill it");
        KeptBench.Page hub = fx(bench::finances);
        // UX22: the rollover's yield box is on the hub's standing card, shown only while the highest yield it will take is the order open.
        Hand capOpen = b -> { b.financesRolloverCap(true); return null; };
        boxHeld(g, bench, "the rollover's yield box", hub, capOpen, bench::showFinances, bench::yieldBox, "4.5", 2, "Fill it");
        boxEnter(g, bench, "Borrow's yield box", home, borrow, bench::showFinances, bench::yieldBox, bench::borrowCap, bench::financesCapDefault, "4.5");
        boxEnter(g, bench, "the rollover's yield box", hub, capOpen, bench::showFinances, bench::yieldBox, g::getRolloverCap, () -> g.setRolloverCap(rollover), "4.5");
        KeptBench.Page search = fx(() -> bench.finances("the fund's Search", "The city's fund", "Search"));
        boxHeld(g, bench, "the fund's search box", search, fundOn("Search"), bench::showFinances, bench::fundSearchBox, "auto", 2, "Shares");
        // What the chips set on the model and the screen is put back.
        fx(() -> {
            g.setRolloverCap(rollover);
            bench.financesCapDefault();
            bench.financesRolloverCap(false);
            bench.fundSearch("", "All");
            return null;
        });
    }

    /* ----- the hover (67) and the cost (68) ----- */

    /** Section 67: the hover. A Bank door card, a rung's name on the rate ladder, a Finances area card, a row of the book and a row of a wide table (the issues, the fund's holdings) keep the look their own mouse-entered gives them across a kept draw, and the exit's once the pointer is off. */
    static void moneyHover(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 67: the hover is kept (Bank, Finances, the fund) ---");
        java.util.Map<String, Boolean> found = new java.util.LinkedHashMap<>();
        // KS2: the hub draws a row for each piece the city owes; a city that owes nothing draws none to put the pointer on.
        paperLasting(g, bench, "the hub's book rows");
        List<Spot> spots = new ArrayList<>(List.of(
                new Spot("the Bank Overview", fx(bench::bank), b -> null),
                new Spot("the Bank's Lending page", fx(() -> bench.bank("the Bank's Lending page", "pages", "Lending", false)), b -> null),
                new Spot("the Finances hub", fx(bench::finances), b -> null),
                new Spot("the bond market", fx(() -> bench.central("the Bank's bond market", null)), b -> null),
                new Spot("the fund's Portfolio", fx(() -> bench.finances("the fund's Portfolio", "The city's fund", "Portfolio")), b -> null)));
        String[][] kinds = {{"the Bank Overview", "bankCard"}, {"the Bank Overview", "rungName"}, {"the Bank's Lending page", "rungName"},
                {"the Finances hub", "financeCard"}, {"the Finances hub", "bookRow"}, {"the bond market", "sheetRow"}, {"the fund's Portfolio", "sheetRow"}};
        for (String[] k : kinds) {
            Spot spot = null;
            for (Spot s : spots) if (s.label().equals(k[0])) spot = s;
            final Spot at = spot;
            String d = fx(() -> {
                bench.home(at.page());
                at.setup().on(bench);
                bench.drawKept(at.page());
                bench.passes();
                return bench.hoverKept(k[1], () -> bench.drawKept(at.page()));
            });
            hoverLine(found, at.label(), k[1], d);
        }
        for (String kind : List.of("bankCard", "rungName", "financeCard", "bookRow", "sheetRow")) {
            check("a " + kind + " was found on a money page of this city, to put the pointer on", found.getOrDefault(kind, false));
        }
    }

    /** Sections 55 to 67, and 104 to 106 (the Bank's choice and the central bank): the money screens kept (68, their cost, is KeptTimingCheck's since FS4). */
    static void money(Game g, KeptBench bench) throws Exception {
        long t = System.nanoTime();
        bank(g, bench);
        t = took("the Bank (55 to 57)", t);
        central(g, bench);
        t = took("the Bank's choice and the central bank (104 to 106)", t);
        finances(g, bench);
        financesMenus(g, bench);
        t = took("Finances (58 to 60)", t);
        fund(g, bench);
        t = took("the fund (61 to 63)", t);
        moneyPictures(g, bench);
        t = took("the pictures (64)", t);
        moneyCountUp(g, bench);
        t = took("the count-up (65)", t);
        moneyControls(g, bench);
        moneyHover(g, bench);
        t = took("the boxes and the hover (66, 67)", t);
    }

    /** What a stretch of the money sections took, in a line; the clock's reading for the next. */
    private static long took(String what, long since) {
        long now = System.nanoTime();
        System.out.printf("  [%s took %.0f s]%n", what, (now - since) / 1e9);
        return now;
    }

    /* =====================================================================
       GOVERNMENT, TRADE & THE WORLD AND POLICY (KP6), sections 69 to 81: the three screens KP6 keeps, each page drawn kept from the
       screen's pool and built new from an empty one - kept, shown as a page built new shows it, kept right through what reshapes it -
       then the controls on Policy, the count-up the clock allows, the hover, and what it costs.
       ===================================================================== */

    /** The assertions made so far, for the count a stretch of the KP6 sections reports. */
    static int checks = 0;

    /** What a stretch of the KP6 sections took and how many assertions it made, in a line; the clock's reading for the next. */
    private static long tookWith(String what, long since, int checksSince) {
        long now = System.nanoTime();
        System.out.printf("  [%s took %.0f s, %d assertions]%n", what, (now - since) / 1e9, checks - checksSince);
        return now;
    }

    /** The folds the Trade sections open that have to add to their page in any city that trades: the month's ledger and the eight moneys over the years. */
    static final java.util.Set<String> TRADE_FOLDS_THAT_ADD = java.util.Set.of("month:ledger", "reserves:eight");

    /**
     * The taxes cut to nothing, the central bank printing for the treasury and two lines of arrears owed; what the dials were. The fuel duty, the port
     * dues and the fund's withdrawal go too: in a city as large as KeptCheck's by now the fund's transfer is most of the treasury's income, and the
     * port dues more than it spends, so cutting the four taxes alone leaves a surplus.
     */
    static double[] makeDeficit(Game g) throws Exception {
        var tax = g.getEconomyManager().getTaxPolicy();
        double[] was = {tax.getProfitTaxRate(), tax.getSalesTaxRate(), tax.getWageTaxRate(), tax.getPropertyTaxRate(), tax.getFuelDuty(), tax.getPortDues(),
                g.getFund().getWithdrawal()};
        tax.setProfitTaxRate(0);
        tax.setSalesTaxRate(0);
        tax.setWageTaxRate(0);
        tax.setPropertyTaxRate(0);
        tax.setFuelDuty(0);
        tax.setPortDues(0);
        g.getFund().setWithdrawal(0);
        g.getCentralBank().advanceToTreasury(50_000);
        java.lang.reflect.Field f = Game.class.getDeclaredField("arrears");
        f.setAccessible(true);
        @SuppressWarnings("unchecked") java.util.Map<String, Double> arrears = (java.util.Map<String, Double>) f.get(g);
        java.lang.reflect.Method key = Game.class.getDeclaredMethod("arrearsKey", TreasuryLine.class, String.class);
        key.setAccessible(true);
        arrears.put((String) key.invoke(null, TreasuryLine.INTEREST, null), 1234.0);
        arrears.put((String) key.invoke(null, TreasuryLine.STUDENT_GRANTS, null), 567.0);
        return was;
    }

    /** The dials put back where makeDeficit() found them. */
    static void endDeficit(Game g, double[] was) {
        var tax = g.getEconomyManager().getTaxPolicy();
        tax.setProfitTaxRate(was[0]);
        tax.setSalesTaxRate(was[1]);
        tax.setWageTaxRate(was[2]);
        tax.setPropertyTaxRate(was[3]);
        tax.setFuelDuty(was[4]);
        tax.setPortDues(was[5]);
        g.getFund().setWithdrawal(was[6]);
    }

    /** How many lines of the page's signature hold a marker (a card the page draws only in some states). */
    static int linesSaying(KeptBench bench, String marker) {
        int n = 0;
        for (String l : bench.signature()) if (l.contains(marker)) n++;
        return n;
    }

    /** Acting choices (Choice.acts): model ranking/budget changes may replace cards; print their share without asserting retention, but still require every redraw equal fresh. */
    static List<Choice> asActing(List<Choice> choices) {
        List<Choice> out = new ArrayList<>();
        for (Choice c : choices) out.add(new Choice(c.name(), c.hand(), c.opens(), true));
        return out;
    }

    /** The Government tab's pages, folds and lines as choices (the folds that must add to their page only where the city has what they fold). */
    static List<Choice> governmentChoices(boolean debt) {
        List<Choice> c = new ArrayList<>();
        for (String p : KeptBench.governmentPages()) {
            c.add(choice(p + " page", b -> { b.governmentOpen(p); return null; }));
            for (String f : KeptBench.governmentFolds()) {
                boolean here = (f.equals("treasury") && p.equals("Overview")) || (debt && f.equals("debt") && p.equals("Spending"));
                c.add(new Choice(p + ": fold " + f + " opened", b -> { b.governmentFold(f, true); return null; }, here));
                c.add(choice(p + ": fold " + f + " closed", b -> { b.governmentFold(f, false); return null; }));
            }
            for (String line : KeptBench.governmentLines(p)) {
                c.add(choice(p + ": " + line + " opened", b -> { b.governmentLine(p, line, true); return null; }));
                c.add(choice(p + ": " + line + " closed", b -> { b.governmentLine(p, line, false); return null; }));
            }
            // Everything at once, and then everything closed.
            c.add(choice(p + ": every fold and line open", b -> {
                for (String f : KeptBench.governmentFolds()) b.governmentFold(f, true);
                for (String line : KeptBench.governmentLines(p)) b.governmentLine(p, line, true);
                return null;
            }));
            c.add(choice(p + ": every fold and line closed", b -> {
                for (String f : KeptBench.governmentFolds()) b.governmentFold(f, false);
                for (String line : KeptBench.governmentLines(p)) b.governmentLine(p, line, false);
                return null;
            }));
        }
        return c;
    }

    /** How many of a Government page's lines add to it when opened into who pays: {added, tried}. */
    static int[] linesThatAdd(KeptBench bench, KeptBench.Page tab, String page) throws Exception {
        return fx(() -> {
            bench.home(tab);
            bench.governmentOpen(page);
            bench.drawKept(tab);
            bench.passes();
            bench.settle();
            int base = bench.signature().size(), added = 0, tried = 0;
            for (String line : KeptBench.governmentLines(page)) {
                bench.governmentLine(page, line, true);
                bench.drawKept(tab);
                bench.passes();
                bench.settle();
                tried++;
                if (bench.signature().size() > base) added++;
                bench.governmentLine(page, line, false);
            }
            bench.drawKept(tab);
            return new int[]{added, tried};
        });
    }

    /** FS5: drain callbacks from the non-FX driver, then judge the fresh graph's lifetime without another draw. */
    static void governmentComparisonsReleased(KeptBench bench) throws Exception {
        comparisonsReleased(bench, false);
    }

    private static void comparisonsReleased(KeptBench bench, boolean bank) throws Exception {
        if (Platform.isFxApplicationThread()) throw new IllegalStateException("release check needs the non-FX driver");
        String name = bank ? "Bank" : "Government";
        KeptBench.ReleasedComparison r = fx(() -> bank ? bench.retiredBankComparisons(false) : bench.retiredGovernmentComparisons(false));
        fx(() -> null); // FIFO: restoreScroll callbacks queued by the fresh draws finish before GC.
        System.gc();
        long alive = r.fresh().stream().filter(w -> w.get() != null).count();
        System.out.printf("  %s comparison release: %d distinct fresh nodes, %d alive; signature %s, counters %s, kept nodes %s, roots cleared %s, abort restored %s%n",
                name, r.fresh().size(), alive, r.signature(), r.counters(), r.nodes(), r.roots(), r.aborted());
        check("fixture: " + name + " comparisons made distinct fresh nodes and exercised an aborted draw", !r.fresh().isEmpty() && r.aborted());
        check(name + " comparison restore keeps the same nodes, signature and draw counters", r.signature() && r.counters() && r.nodes());
        check(name + " comparison captures clear on normal and exceptional restore", r.roots());
        check("restored " + name + " fresh nodes release after queued callbacks finish (" + alive + " alive)", comparisonFreshReleased(r));
        KeptBench.ReleasedComparison leaked = fx(() -> bank ? bench.retiredBankComparisons(true) : bench.retiredGovernmentComparisons(true));
        try {
            fx(() -> null);
            KeptBench.releaseIdleEffectImages();
            System.gc();
            check("the same release predicate rejects an actual fresh " + name + " page deliberately retained through the cache purge",
                    !comparisonFreshReleased(leaked));
        } finally {
            fx(() -> { bench.clearComparisonReleaseControl(); return null; });
        }
        fx(() -> null);
        System.gc();
        check("the same retired page releases when the deliberate strong root is dropped", comparisonFreshReleased(leaked));
    }

    /** The identical lifetime law for the ordinary restore and its real leaked-page negative control. */
    private static boolean comparisonFreshReleased(KeptBench.ReleasedComparison r) {
        return r.fresh().stream().noneMatch(w -> w.get() != null);
    }

    /** The native scrollbar boundary is checked before the long played-page sequence. */
    static void governmentGutterProof(Game g) throws Exception {
        System.out.println("\n--- Government: native scrollbar histories at a derived wrapping boundary ---");
        KeptBench isolated = fx(() -> new KeptBench(g));
        try {
            KeptBench.GutterProof proof = fx(isolated::governmentGutterProbe);
            System.out.println("Government native gutter proof: " + proof.detail());
            check("fixture: real AS_NEEDED skins retain opposite bar states at the same derived wrap boundary", proof.controls());
            check("Government boundary/short/tall retained and fresh graphs have exact signatures and dimensions", proof.dimensions());
            check("Government boundary/short/tall retained and fresh graphs have exact pixels", proof.pixels());
            check("Government opposite histories retain all original nodes and make none", proof.retained());
            check("Government unchanged native gutter draws keep exact signature/pixels/nodes without repair", proof.unchanged());
            if (!proof.controls() || !proof.dimensions() || !proof.pixels() || !proof.retained() || !proof.unchanged())
                throw new IllegalStateException("Native government gutter proof failed");
        } finally { fx(() -> { isolated.release(); return null; }); }
    }

    /**
     * KPZ1: the Bank's Profit waterfall (WalkRows) draws a one-pixel axis at the walk's zero line. An axis kept from a walk below zero (it
     * stands right of the bar's edge) and handed a walk that never goes below zero, or a zero range, must be the axis a page built new
     * has - the same signature, the same bits on every double, the same bounds and pixels, and nothing made by an unchanged redraw - and
     * a kept axis at another zero line must part from it, so that every comparison is shown to see an axis that is somewhere else.
     * Its checks count; none throws.
     */
    static void walkAxisProof(Game g) throws Exception {
        System.out.println("\n--- KPZ1: a waterfall's axis kept from a walk below zero, against the walk built new ---");
        KeptBench isolated = fx(() -> new KeptBench(g));
        try {
            KeptBench.WalkAxisProbe probe = fx(isolated::walkAxisProbe);
            walkAxisDetail("to a walk that never goes below zero", probe.neverBelow());
            walkAxisDetail("to a zero range", probe.zeroRange());
            walkAxisDetail("control: to a walk below zero by another low, against the walk that never goes below zero built new", probe.control());
            walkAxisDetail("control: to the walk that never goes below zero, its axis alone then moved a pixel", probe.moved());
            check("KPZ1 fixture: a walk below zero stands its axis right of the bar's edge (translateX " + probe.neverBelow().fromAxis() + ")",
                    probe.neverBelow().fromAxis() > 0 && probe.zeroRange().fromAxis() > 0 && probe.control().fromAxis() > 0);
            check("KPZ1 fixture: a walk that never goes below zero, and a zero range, built new stand the axis at the bar's edge (translateX "
                    + probe.neverBelow().freshAxis() + ", " + probe.zeroRange().freshAxis() + ")",
                    probe.neverBelow().freshAxis() == 0 && probe.zeroRange().freshAxis() == 0);
            check("KPZ1 fixture: a walk below zero by another low stands its axis at another place right of the edge (translateX "
                    + probe.control().keptAxis() + ")", probe.control().keptAxis() > 0 && probe.control().keptAxis() != probe.control().fromAxis());
            walkAxisChecks("walked to one that never is", probe.neverBelow());
            walkAxisChecks("walked to a zero range", probe.zeroRange());
            KeptBench.WalkAxisMove c = probe.control();
            String found = "kept axis " + c.keptAxis() + ", built new " + c.freshAxis();
            check("KPZ1 control: an axis kept at another zero line parts from the walk built new: its signature", c.signatureDifference() != null, found);
            check("KPZ1 control: an axis kept at another zero line parts from the walk built new: its bits", c.bitsDifference() != null, found);
            check("KPZ1 control: an axis kept at another zero line parts from the walk built new: its pixels", !c.samePixels(), found);
            KeptBench.WalkAxisMove m = probe.moved();
            String movedFound = "kept axis " + m.keptAxis() + ", built new " + m.freshAxis();
            check("KPZ1 control: the same walk kept, its axis alone moved a pixel, parts from the walk built new: its signature",
                    m.signatureDifference() != null, movedFound);
            check("KPZ1 control: the same walk kept, its axis alone moved a pixel, parts from the walk built new: its bits",
                    m.bitsDifference() != null, movedFound);
            check("KPZ1 control: the same walk kept, its axis alone moved a pixel, parts from the walk built new: its pixels",
                    !m.samePixels(), movedFound);
        } finally { fx(() -> { isolated.release(); return null; }); }
    }

    /** One move's axis and first differences, as indented detail lines. */
    private static void walkAxisDetail(String move, KeptBench.WalkAxisMove m) {
        System.out.println("  " + move + ": the axis stood at translateX " + m.fromAxis() + ", is now " + m.keptAxis() + " kept and "
                + m.freshAxis() + " built new");
        System.out.println("    first signature difference: " + m.signatureDifference());
        System.out.println("    first bit difference: " + m.bitsDifference());
        System.out.println("    first bounds difference: " + m.boundsDifference() + "; same pixels " + m.samePixels()
                + "; an unchanged redraw made " + m.madeAgain());
    }

    private static void walkAxisChecks(String move, KeptBench.WalkAxisMove m) {
        String of = "KPZ1: an axis kept from a walk below zero, " + move + ", equals the walk built new: ";
        String found = "kept axis " + m.keptAxis() + ", built new " + m.freshAxis();
        check(of + "its signature", m.signatureDifference() == null, m.signatureDifference());
        check(of + "to the bit on every double property", m.bitsDifference() == null, m.bitsDifference());
        check(of + "its bounds, to the bit", m.boundsDifference() == null, m.boundsDifference());
        check(of + "its pixels", m.samePixels(), found);
        check(of + "and an unchanged redraw of it makes no node", m.madeAgain() == 0, m.madeAgain() + " made");
    }

    /** The most months the empty-book city is played, before it prices a GDP and a tax revenue, a few. */
    static final int PIN_CITY_MONTHS = 12;

    /** The overdraft the market's pin is bisected to, in dollars: a few. */
    static final double PIN_BISECTED_TO = 4;

    /** The words of the band the ledger's pin raises (FinancesScreen.alertBands). */
    static final String PINNED_BAND = "Your rate is pinned at the top of the curve";

    /** What one kept draw of the empty book saw: the rate before it, at each reading of its bands, and after it; whether the page says the pin; the nodes it made; KBQ1's receipt of them. */
    private record BookDraw(RateRead before, List<RateRead> bandsRead, RateRead after, boolean says, int made, String receipt) {
        /** Whether the bands were read, and the last reading of them was of the pin the draw leaves. */
        boolean readWhatLeft() {
            return !bandsRead.isEmpty() && bandsRead.get(bandsRead.size() - 1).pinned() == after.pinned();
        }

        /** Where the bands' last reading stood and where the draw left the rate, as a label's words. */
        String reading() {
            return "at the bands " + (bandsRead.isEmpty() ? "not read" : bandsRead.get(bandsRead.size() - 1).pinned() ? "pinned" : "not pinned")
                    + ", after the draw " + (after.pinned() ? "pinned" : "not pinned");
        }
    }

    /** One kept draw of the empty book's page, the hook on its bands for the draw's length only. */
    private static BookDraw drawBook(KeptBench bench, KeptBench.Page page, DebtManager ledger) throws Exception {
        java.util.Set<javafx.scene.Node> heldBefore = bench.nodesOnPage();
        RateRead before = RateRead.of(ledger);
        List<RateRead> reads = new ArrayList<>();
        KeptBench.onBandsRead(() -> reads.add(RateRead.of(ledger)));
        try {
            bench.drawKept(page);
            bench.passes();
        } finally {
            KeptBench.onBandsRead(null);
        }
        RateRead after = RateRead.of(ledger);
        int made = bench.counts(page)[0];
        boolean says = wordsOf(bench.nodesOnPage(), Integer.MAX_VALUE).stream().anyMatch(w -> w.contains(PINNED_BAND));
        return new BookDraw(before, reads, after, says, made, made > 0 ? unchangedDrawReceipt(bench, page, heldBefore, before, reads, after) : "");
    }

    /** A draw's detail line: the rate less the ceiling before it, at each reading of the bands, and after it, each pinned or not, and whether the band's words are on the page. */
    private static void bookDrawDetail(String draw, BookDraw d) {
        System.out.println("  " + draw + ": rate less ceiling before " + d.before() + "; bands read at " + RateRead.all(d.bandsRead()) + "; after " + d.after()
                + "; the pinned band's words " + (d.says() ? "are" : "are not") + " on the page; " + d.made() + " nodes made");
    }

    /** The kept page against the page built new in its place, as pageShows sets them: the first difference of their signatures, and of their pictures (null for none). */
    private static String[] bookAgainstNew(KeptBench bench, KeptBench.Page page) throws Exception {
        bench.passes();
        bench.finishPageAnimations();
        bench.settle();
        List<String> kept = bench.signature();
        int[] keptPx = bench.pixels();
        bench.showFresh(page);
        bench.finishPageAnimations();
        bench.settle();
        List<String> fresh = bench.signature();
        int[] freshPx = bench.pixels();
        bench.restoreKeptPage();
        return new String[]{firstDifference(kept, fresh), alike(keptPx, freshPx) ? null : pixelDifference(keptPx, freshPx)};
    }

    /** The two checks that a redraw equals the page built new: its signature, and its pixels. */
    private static void bookEqualsNew(String of, String[] differ) {
        check(of + ": the redraw equals a page built new", differ[0] == null, differ[0]);
        check(of + ": the redraw equals a page built new: its pixels", differ[1] == null, differ[1]);
    }

    /**
     * FPA1 and KBQ1: the Finances panel asks the alert bands, then the head's figures, and the empty book's page never prices the market
     * itself, so the bands read the rate the month's last pricing left and the head then reprices it: a band one draw late. The empty book's
     * treasury overdrawn by twice what the market's own price (DebtManager.rateOwing) pins at, and put back, drawn kept in the panel, wide
     * and back, each draw's redraw against a page built new; the wide sheet, which asks the figures first, drawn into the pin as the control.
     * Its own city; its checks count and none throws.
     */
    static void emptyBookPinProof() throws Exception {
        System.out.println("\n--- FPA1 and KBQ1: the empty book's rate crosses the pin between two draws, in the panel, wide and back ---");
        Game city = fx(() -> {
            Game town = new Game(GameFiles.scratch("kept-empty-book-pin"));
            town.newGame();
            return town;
        });
        DebtManager ledger = city.getDebtManager();
        int played = 0;
        while (played < PIN_CITY_MONTHS && !(ledger.annualCapacityGdp() > 0 && ledger.annualCapacityRevenue() > 0)) {
            fx(() -> { month(city); return null; });
            played++;
        }
        check("FPA1 fixture: the ledger prices a GDP and a tax revenue after " + played + " months (a month's GDP " + ledger.annualCapacityGdp() / 12
                + ", tax revenue " + ledger.annualCapacityRevenue() / 12 + ")", ledger.annualCapacityGdp() > 0 && ledger.annualCapacityRevenue() > 0);
        if (!(ledger.annualCapacityGdp() > 0 && ledger.annualCapacityRevenue() > 0)) return;
        KeptBench bench = fx(() -> new KeptBench(city));
        try {
            KeptBench.Page page = fx(() -> {
                bench.narrow(true);
                KeptBench.Page book = bench.finances("the empty book in the panel", "The book", null);
                bench.home(book);
                bench.drawKept(book);
                bench.passes();
                bench.settle();
                return book;
            });
            // The premises: an empty book, a rate below the ceiling, a treasury in credit; the overdraft the market's own price pins at.
            double cash = city.getCash(), advances = ledger.getAdvances(), ceiling = ledger.ceilingRate();
            RateRead start = RateRead.of(ledger);
            check("FPA1 fixture: the book is empty", ledger.getDebt().isEmpty());
            check("FPA1 fixture: the rate stands below the ceiling (" + start + ")", !start.pinned());
            check("FPA1 fixture: the treasury is in credit, and the ledger's advances are the central bank's (cash " + cash + ", advances " + advances + ")",
                    cash >= 0 && advances == city.getCentralBank().getAdvancesToTreasury());
            double above = Math.max(1, ledger.annualCapacityGdp() / 12), below = 0;
            for (int i = 0; i < 80 && ledger.rateOwing(above + advances, 0) < ceiling - 1e-9; i++) {
                below = above;
                above *= 2;
            }
            while (above - below > PIN_BISECTED_TO) {
                double mid = (above + below) / 2;
                if (ledger.rateOwing(mid + advances, 0) >= ceiling - 1e-9) above = mid;
                else below = mid;
            }
            final double pin = above;
            System.out.println(String.format(java.util.Locale.ROOT, "  D$%,.2f is the least overdraft the market prices at the ceiling, to D$%.0f (cash D$%,.2f; a month's GDP D$%,.2f, tax revenue D$%,.2f; "
                    + "rate less ceiling %s; ceiling %.9f points)", pin, PIN_BISECTED_TO, cash, ledger.annualCapacityGdp() / 12, ledger.annualCapacityRevenue() / 12, start, ceiling * 100));
            check("FPA1 fixture: the market prices " + below + " of overdraft below the ceiling and " + pin + " at it",
                    ledger.rateOwing(below + advances, 0) < ceiling - 1e-9 && ledger.rateOwing(pin + advances, 0) >= ceiling - 1e-9);

            // The treasury overdrawn by twice that, and not repriced: the ledger still quotes the rate it left.
            RateRead stale = fx(() -> { city.setCashForTest(-2 * pin); return RateRead.of(ledger); });
            check("FPA1 fixture: the treasury at -2D, not repriced, leaves the rate where it was, below the ceiling, while the market prices 2D at it (" + stale + ")",
                    stale.points() == start.points() && !stale.pinned() && ledger.rateOwing(2 * pin + advances, 0) >= ceiling - 1e-9);

            // a. INTO the pin, in the panel.
            String into = "FPA1: the panel's empty book drawn into the pin";
            BookDraw drawnIn = fx(() -> drawBook(bench, page, ledger));
            bookDrawDetail("drawn into the pin, in the panel", drawnIn);
            check(into + ": the bands read the pin the draw leaves (" + drawnIn.reading() + ")", drawnIn.readWhatLeft());
            check(into + ": it says \"" + PINNED_BAND + "\"", drawnIn.says());
            bookEqualsNew(into, fx(() -> bookAgainstNew(bench, page)));
            BookDraw heldIn = fx(() -> drawBook(bench, page, ledger));
            bookDrawDetail("drawn into the pin, in the panel, again unchanged", heldIn);
            check("KBQ1: the panel's empty book drawn into the pin: an unchanged draw creates no node", heldIn.made() == 0);
            if (heldIn.made() > 0) System.out.print(heldIn.receipt());

            // b. Wide, and back in the panel, the pin held.
            fx(() -> { bench.narrow(false); return null; });
            BookDraw wide = fx(() -> drawBook(bench, page, ledger));
            bookDrawDetail("drawn wide, the pin held", wide);
            bookEqualsNew(into + ", then wide", fx(() -> bookAgainstNew(bench, page)));
            fx(() -> { bench.narrow(true); return null; });
            BookDraw back = fx(() -> drawBook(bench, page, ledger));
            bookDrawDetail("drawn back in the panel, the pin held", back);
            bookEqualsNew(into + ", then wide and back in the panel", fx(() -> bookAgainstNew(bench, page)));

            // c. OUT of the pin, in the panel: the treasury put back, not repriced.
            RateRead pinned = fx(() -> { city.setCashForTest(cash); return RateRead.of(ledger); });
            check("FPA1 fixture: the treasury put back, not repriced, leaves the rate at the pin, while the market prices no overdraft below it (" + pinned + ")",
                    pinned.pinned() && ledger.rateOwing(advances, 0) < ceiling - 1e-9);
            String out = "FPA1: the panel's empty book drawn out of the pin";
            BookDraw drawnOut = fx(() -> drawBook(bench, page, ledger));
            bookDrawDetail("drawn out of the pin, in the panel", drawnOut);
            check(out + ": the bands read the pin the draw leaves (" + drawnOut.reading() + ")", drawnOut.readWhatLeft());
            check(out + ": it no longer says \"" + PINNED_BAND + "\"", !drawnOut.says());
            bookEqualsNew(out, fx(() -> bookAgainstNew(bench, page)));
            BookDraw heldOut = fx(() -> drawBook(bench, page, ledger));
            bookDrawDetail("drawn out of the pin, in the panel, again unchanged", heldOut);
            check("KBQ1: the panel's empty book drawn out of the pin: an unchanged draw creates no node", heldOut.made() == 0);
            if (heldOut.made() > 0) System.out.print(heldOut.receipt());

            // d. The control: the wide sheet's empty book drawn into the pin, and back in the panel.
            fx(() -> { bench.narrow(false); return null; });
            RateRead stale2 = fx(() -> { city.setCashForTest(-2 * pin); return RateRead.of(ledger); });
            check("FPA1 fixture: the treasury overdrawn again by 2D, not repriced, leaves the rate below the ceiling (" + stale2 + ")", !stale2.pinned());
            String control = "FPA1 control: the wide sheet's empty book drawn into the pin";
            BookDraw wideIn = fx(() -> drawBook(bench, page, ledger));
            bookDrawDetail("the wide sheet drawn into the pin", wideIn);
            check(control + ": the bands read the pin the draw leaves (" + wideIn.reading() + ")", wideIn.readWhatLeft());
            check(control + ": it says \"" + PINNED_BAND + "\"", wideIn.says());
            bookEqualsNew(control, fx(() -> bookAgainstNew(bench, page)));
            fx(() -> { bench.narrow(true); return null; });
            BookDraw wideBack = fx(() -> drawBook(bench, page, ledger));
            bookDrawDetail("the wide sheet's pin, drawn back in the panel", wideBack);
            bookEqualsNew(control + ", and back in the panel", fx(() -> bookAgainstNew(bench, page)));
        } finally {
            KeptBench.onBandsRead(null);
            fx(() -> { bench.release(); return null; });
        }
    }

    /**
     * Sections 49 and 71 in the panel (UX10): the Sectors tab's list and businesses, and the Government tab's pages, drawn in their panel form
     * month after month, shown, reshaped, and drawn wide and back: each redraw equal to a page built new.
     */
    static void booksInThePanel(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== Sectors and Government in the panel (UX10) ===");
        System.out.println("  " + fx(() -> ensureWorks(g)));
        SectorKinds kinds = fx(() -> sectorKinds(g));
        String plain = kinds.plain(), works = kinds.materials(), ops = KeptBench.sectorPages().get(0);
        check("the city has a plain business with a plant standing (" + plain + "), and works (" + works + ")", plain != null && works != null);
        if (plain == null || works == null) return;
        List<String> heldHere = new ArrayList<>();
        for (Sector sector : g.getSectors().all()) {
            if (!g.getBusinessInvestment().isHeld(sector.key())) {
                g.getBusinessInvestment().holdSector(sector.key());
                heldHere.add(sector.key());
            }
        }
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            bench.narrow(true);
            return null;
        });
        try {
            KeptBench.Page list = fx(bench::sectors);
            List<KeptBench.Page> pages = new ArrayList<>(List.of(list));
            for (String p : KeptBench.sectorPages()) pages.add(fx(() -> bench.sectors(possessive(called(g, plain)) + " " + p + " page in the panel", plain, p, false)));
            pages.add(fx(() -> bench.sectors(possessive(called(g, plain)) + " The books page as the Statement view in the panel", plain, KeptBench.sectorPages().get(1), true)));
            pages.add(fx(() -> bench.economy("Sectors' The economy page in the panel")));
            for (String p : KeptBench.governmentPages()) pages.add(fx(() -> bench.government("the Government " + p + " page in the panel", p)));
            for (KeptBench.Page p : pages) pageKeptCaused(g, bench, p, 49);

            // The list in its three orders (UX21 S4a: the second rows and the open line for the businesses with nothing built are gone), and every business from it and back.
            List<Choice> lists = new ArrayList<>();
            lists.add(choice("the list sorted by what the businesses kept (the KEPT order, the old Show more)", b -> { b.sectorsOpen(null, ops, false); b.sectorsMore(true); return null; }));
            lists.add(choice("the list by family again (the old Show less)", b -> { b.sectorsMore(false); return null; }));
            lists.add(choice("the list sorted by what the businesses run at (the RUNS order, the old open line for the businesses with nothing built)", b -> { b.sectorsNothing(true); return null; }));
            lists.add(choice("...and by family again", b -> { b.sectorsNothing(false); return null; }));
            for (String key : new String[]{plain, Sectors.RETAIL, Sectors.REAL_ESTATE, works, Sectors.FREIGHT, Sectors.OIL, Sectors.REFINING}) {
                for (String page : KeptBench.sectorPages()) {
                    lists.add(choice(called(g, key) + ", " + page, on(key, page, false)));
                    if (!page.equals(ops)) lists.add(choice(called(g, key) + ", " + page + " as a statement", on(key, page, true)));
                }
            }
            for (String division : KeptBench.freightDivisions()) {
                lists.add(choice("Freight on its " + division + " division", b -> { b.sectorsOpen(Sectors.FREIGHT, ops, false); b.sectorsDivision(division); return null; }));
            }
            lists.add(choice("Freight on All again, wide", b -> { b.sectorsOpen(Sectors.FREIGHT, ops, false); b.sectorsDivision("All"); b.narrow(false); return null; }));
            lists.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
            lists.add(choice("the list again", b -> { b.sectorsOpen(null, ops, false); return null; }));
            pageReshapedCaused(g, bench, list, 49, lists);
            handOn(g, UX21_PANEL_HAND_ON, "Sectors in the panel");

            KeptBench.Page tab = fx(bench::government);
            List<Choice> acts = new ArrayList<>(governmentChoices(false));
            acts.add(choice("Overview wide", b -> { b.governmentOpen("Overview"); b.narrow(false); return null; }));
            acts.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
            pageReshapedCaused(g, bench, tab, 71, acts);
        } finally {
            fx(() -> { bench.narrow(false); return null; });
            for (String key : heldHere) g.getBusinessInvestment().releaseSector(key);
        }
    }

    /** Sections 69 to 71: the Government tab kept. */
    static void kp6Government(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== The Government tab (KP6) ===");
        // The clock paused: a month stepped by hand counts up at any speed (the Government tab has no animation to run, but the other two do).
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        KeptBench.Page overview = fx(bench::government);
        List<KeptBench.Page> pages = new ArrayList<>(List.of(overview));
        for (String p : KeptBench.governmentPages()) {
            if (!p.equals("Overview")) pages.add(fx(() -> bench.government("the Government " + p + " page", p)));
        }
        // (The Overview's two lists show a line in the months it took in or paid out something, so a line that comes back makes its row: in a city like
        // KeptCheck's by now it is most months, 17 nodes of 320 at the most. No month may make more than a tenth of the page; the quiet months are printed.)
        for (KeptBench.Page p : pages) pageKeptCaused(g, bench, p, 69);
        for (KeptBench.Page p : pages) {
            arrive(bench, p);
            pageShows(g, bench, p, 70);
        }

        // 71: what reshapes the tab. The pages in turn, the folds and the lines inside them, and a door's target.
        KeptBench.Page tab = fx(bench::government);
        List<Choice> pick = new ArrayList<>();
        for (String p : KeptBench.governmentPages()) pick.add(choice(p, b -> { b.governmentOpen(p); return null; }));
        pick.add(choice("the Overview again", b -> { b.governmentOpen("Overview"); return null; }));
        pageReshapedCaused(g, bench, tab, 71, pick);
        for (String page : List.of("Revenue", "Spending")) {
            int[] r = linesThatAdd(bench, tab, page);
            check(page + ": the lines that open into who pays add to the page when opened (" + r[0] + " of " + r[1] + ")", r[0] >= 1);
            if (page.equals("Spending")) governmentComparisonsReleased(bench);
        }
        pageReshapedCaused(g, bench, tab, 71, governmentChoices(false), false, true);
        List<Choice> doors = new ArrayList<>();
        doors.add(choice("shown through showGovernmentMenu()", b -> { b.governmentOpen("Overview"); b.forgetGovernment(); b.showGovernment(); return null; }));
        for (String p : KeptBench.governmentPages()) doors.add(choice("the chip " + p + " picked", b -> { b.governmentPick(p); return null; }));
        doors.add(choice("a door to the bridge", b -> { b.governmentDoor("Overview", "#bridge"); return null; }));
        doors.add(choice("a door to the balance", b -> { b.governmentDoor("Overview", "#balance"); return null; }));
        doors.add(choice("a door to Revenue's Business tax", b -> { b.governmentDoor("Revenue", "Business tax"); return null; }));
        doors.add(choice("a door to Spending's Pensions", b -> { b.governmentDoor("Spending", "Pensions"); return null; }));
        doors.add(choice("a door to Spending's interest line (the paper)", b -> { b.governmentDoor("Spending", "Interest on the city's paper"); return null; }));
        doors.add(choice("a door to the Overview", b -> { b.governmentDoor("Overview", null); return null; }));
        pageReshapedCaused(g, bench, tab, 71, doors);

        // The city owing: one piece of every kind of paper, then the months the notes fall due. The debt fold and the paper's lines have to add to the page.
        int owed = fx(() -> bench.financesPieces().size());
        if (owed < PAPER.length) {
            System.out.println("  the city owes " + owed + " pieces of paper; selling one of every kind");
            /*
             * ...WITH ROOM AT THE BANK (MED2, 2026-12-03), as the panel's sections give it (roomForThePanelsPaper()'s WHY). On MED2's
             * path the gate box's city reached this sale at month 2990 with the world panicking and the bank's room at face 0: the
             * Note and the callable Term sold, and the households' spare in one issue (2.71e9 at a quarter, 6.77e8) fell short of
             * the smallest issue (7.38e8), so the other four were refused as tiny (isTinySale()). The capital minimum is eased to its
             * floor through the bank rules pane's setter for the six sales and their settling month, and put back after: the Trade,
             * the World and Policy sections follow on this city.
             */
            double minimum = roomForThePanelsPaper(g, "before section 71's paper", PAPER.length);
            try {
                sellPaper(g, bench);
            } finally {
                fx(() -> { g.getBank().rules().set(BankRules.Dial.CAPITAL_MINIMUM, minimum); return null; });
            }
            check("section 71's paper sold, the capital minimum is put back where the city had it (" + minimum + ")",
                    fx(() -> g.getBank().rules().get(BankRules.Dial.CAPITAL_MINIMUM)) == minimum);
        }
        // KS1: the fold needs a live line throughout its choices, even when the market refused all six sales.
        fx(() -> {
            LongTermBond paper = new LongTermBond(g.minimumIssueSize() * 3, 1_200, g.getMonth(), .04);
            g.getDebtManager().getDebt().add(paper);
            check("fixture: Spending's debt fold has a long-dated line to open", bench.financesPieces().contains(paper));
            return null;
        });
        System.out.println("  the city owes " + fx(() -> bench.financesPieces().size()) + " pieces of paper");
        pageReshapedCaused(g, bench, tab, 71, governmentChoices(true));
        List<Choice> years = new ArrayList<>();
        years.add(choice("Spending, the interest line and the debt fold open", b -> {
            b.governmentOpen("Spending");
            b.governmentLine("Spending", "Interest on the city's paper", true);
            b.governmentFold("debt", true);
            return null;
        }));
        for (int i = 1; i <= 14; i++) years.add(choice("a month on (" + i + ")", b -> null));
        years.add(choice("the Overview, the bridge and the treasury open", b -> {
            b.governmentOpen("Overview");
            b.governmentFold("bridge:0", true);
            b.governmentFold("bridge:1", true);
            b.governmentFold("treasury", true);
            return null;
        }));
        for (int i = 1; i <= 3; i++) years.add(choice("a month on, the Overview (" + i + ")", b -> null));
        pageReshapedCaused(g, bench, tab, 71, years);

        // A deficit, the central bank printing for the treasury and arrears owed: the cards the Overview draws only then.
        double[] rates = fx(() -> makeDeficit(g));
        for (int m = 0; m < 3; m++) fx(() -> { month(g); return null; });
        int[] marks = fx(() -> {
            bench.home(tab);
            bench.drawKept(tab);
            bench.passes();
            // UX20 (H-K2): the redone Overview says both in one line, "Central bank · owes $X of a $Y ceiling (N months of revenue) · $Z owed and unpaid"
            // (GovernmentScreen.centralLine(), drawn where showsCentralBank()); the cards of that name are gone (target/ux20/H-K2-moved.md).
            return new int[]{linesSaying(bench, "Central bank · owes"), linesSaying(bench, "owed and unpaid"), linesSaying(bench, "DEFICIT")};
        });
        System.out.printf("  the Overview in a deficit: central bank lines %d, owed and unpaid lines %d, DEFICIT lines %d, arrears owed: %s%n",
                marks[0], marks[1], marks[2], fx(g::hasArrears));
        check("the central bank's printing and the arrears owed cause the line they are meant to (central bank lines " + marks[0] + ", owed and unpaid lines " + marks[1] + ")",
                marks[0] > 0 && marks[1] > 0);
        // (The sign of the budget turns where the treasury's income stops: in the city KeptCheck has played to by now the central bank's remittance and the
        // fund's marks leave a surplus all the same, and the DEFICIT card is not reached by this fixture there; it is, in a city of 600 months.)
        System.out.println("  the budget in this deficit: " + (marks[2] > 0 ? "a deficit (DEFICIT lines " + marks[2] + ")" : "still a surplus: the DEFICIT card is not reached by a fixture in this city"));
        // (In a deficit made by hand the budget's sign turns from month to month with a lump of land sold or of paper repaid, and the cards swap.)
        pageReshapedCaused(g, bench, tab, 71, asActing(governmentChoices(true)));
        // ...and the taxes back, a few months on: the cards go, the surplus returns.
        fx(() -> {
            endDeficit(g, rates);
            return null;
        });
        List<Choice> back = new ArrayList<>();
        for (int i = 0; i < 6; i++) back.add(acting("a month with the taxes back, the Overview " + (i + 1), b -> { b.governmentOpen("Overview"); return null; }));
        for (String p : KeptBench.governmentPages()) back.add(choice(p, b -> { b.governmentOpen(p); return null; }));
        pageReshapedCaused(g, bench, tab, 71, back);
        fx(() -> {
            bench.home(tab);
            return null;
        });
    }

    /* ----- Trade ----- */

    /** The hand that puts the Trade tab on a page. */
    static Hand tradeOn(String page) {
        return b -> {
            b.tradeOpen(page);
            return null;
        };
    }

    /** The hand that puts the Trade tab on a nation's page behind Partners (0 is the table). */
    static Hand tradeNationOn(int nation) {
        return b -> {
            b.tradeNationPick(nation);
            return null;
        };
    }

    /** A fold or a line of the Trade tab opened or closed. */
    static Hand tradeFold(String key, boolean open) {
        return b -> {
            b.tradeLine(key, open);
            return null;
        };
    }

    /** What a scenario of 74b checks of the warning's three texts (title, line, what is behind its (i)), null under the bound. */
    interface Verify {
        void on(String[] words);
    }

    /**
     * One scenario of 74b (XI2): the regime is entered (a peg struck, a band centred, at the rate of the day), the treasury has dealt the pieces
     * (shares of a year's output; the vault only, no month's cash), and the exchange asks for one more, buying or selling. The warning's texts are read
     * and checked, the page is drawn kept and equal to a page built new, and the city goes back to where it stood: ForeignAccounts is restored from
     * its save array, which holds the regime, the vault, the dealing and the held state, and no month turns, so the sections after run on the city
     * they would have run on (a first draft dealt through Game, stepped a month after each scenario and left the later sections a different city).
     */
    static void boundRun(Game g, KeptBench bench, KeptBench.Page tab, double annual, String name, ForeignAccounts.Regime regime, boolean buying,
            double askShare, double[] dealtShares, Verify verify) throws Exception {
        ForeignAccounts fx = g.getForeignAccounts();
        fx(() -> {
            double[] snapshot = fx.toSaveArray();
            fx.setRegime(regime);
            for (double s : dealtShares) fx.buyReserves(s * annual);
            bench.tradeBuying(buying);
            bench.tradeMoney(null);
            bench.tradeAsk(askShare * annual);
            verify.on(bench.tradePastBound());
            bench.drawKept(tab);
            String d = againstNew(bench, tab, false);
            check(name + ": the page drawn kept equals a page built new", d == null, d);
            fx.restore(snapshot);
            bench.tradeBuying(true);
            bench.tradeAsk(0);
            return null;
        });
    }

    /**
     * Section 74b (XI2): Trade's warning past the bound reads the month's dealing and not the deal in hand, and says what the regime does with it. Two
     * pieces of 9% each cross the bound together, a sale on top of a big purchase is still past it, a later piece's figure is its move on top of what
     * is dealt and not its move alone, and under a peg and a band the texts say what the model does (ForeignAccounts.rateAfterDeal(),
     * regimeHoldsDeal(); InterventionCheck 6 proves the model).
     */
    static void kp6TradeBound(Game g, KeptBench bench, KeptBench.Page tab, String reservesName) throws Exception {
        System.out.println("\n--- 74b: Trade's warning past the bound reads the month's dealing and the regime (XI2) ---");
        ForeignAccounts fx = g.getForeignAccounts();
        double perYear = fx.yearsOfOutput(1);
        check("fixture (74b): the city has a GDP to measure the bound against", perYear > 0);
        if (!(perYear > 0)) return;
        final double annual = 1 / perYear, each = .09;
        check("fixture (74b): each of two pieces (" + each + " of a year's output) is under the bound and both together are over it",
                each < ForeignAccounts.INTERVENTION_LINEAR && 2 * each > ForeignAccounts.INTERVENTION_LINEAR);
        final ForeignAccounts.Regime lean = ForeignAccounts.Regime.LEAN, peg = ForeignAccounts.Regime.PEG, band = ForeignAccounts.Regime.BAND;
        final ForeignAccounts.Regime was = fx.getRegime();
        final double dealtWas = fx.getDealtSinceReprice(), vaultWas = fx.getReservesUsd();
        fx(() -> {
            bench.tradeOpen(reservesName);
            bench.home(tab);
            bench.drawKept(tab);
            bench.passes();
            bench.settle();
            return null;
        });
        final double ask = each * annual;
        boundRun(g, bench, tab, annual, "Lean: a piece of 9% dealt, an ask of 9% on top", lean, true, each, new double[] {each}, w -> {
            check("...two pieces under the bound cross it together: the warning shows though the ask alone is under it", w != null);
            if (w == null) return;
            check("...its title is the month's dealing, 18% of a year", w[0].equals("This purchase takes the month's dealing to 18% of a year of the city's output"), w[0]);
            check("...and it says what is dealt already", w[2].contains("The treasury has already bought") && w[2].contains("so this piece lands on top of it"), w[2]);
            String onTop = String.format("about ×%.1f", fx.dealFactor(ask)), alone = String.format("about ×%.1f", Math.exp(fx.dealEffect(ask)));
            check("fixture: the piece on top of what is dealt and the piece alone read differently (" + onTop + ", " + alone + ")", !onTop.equals(alone));
            check("...the warning's figure is the piece on top (" + onTop + "), not the piece alone", w[2].contains(onTop) && !w[2].contains(alone), w[2]);
        });
        boundRun(g, bench, tab, annual, "Lean: nothing dealt, an ask of 11%", lean, true, .11, new double[0], w -> {
            check("...an ask past the bound alone warns", w != null);
            if (w == null) return;
            check("...its title is the ask, 11% of a year", w[0].equals("This purchase is 11% of a year of the city's output"), w[0]);
            check("...and nothing is said of what is dealt already", !w[2].contains("already"), w[2]);
            check("...its figure is the piece alone", w[2].contains(String.format("This one alone would move the rate about ×%.1f", fx.dealFactor(.11 * annual))), w[2]);
        });
        boundRun(g, bench, tab, annual, "Lean: 20% bought, a sale of 5% on top", lean, false, .05, new double[] {.20}, w -> {
            check("...a sale that leaves the month's dealing past the bound warns, the sale alone being far under it", w != null);
            if (w == null) return;
            check("...its title is the month's dealing, 15% of a year", w[0].equals("This sale takes the month's dealing to 15% of a year of the city's output"), w[0]);
            check("...and the sale's move is a dearer D$ (÷)", w[2].contains("about ÷"), w[2]);
        });
        boundRun(g, bench, tab, annual, "Peg: a piece of 9% dealt, an ask of 9% on top", peg, true, each, new double[] {each}, w -> {
            check("fixture: the regime is the peg", fx.getRegime() == peg);
            check("...the warning shows", w != null);
            if (w == null) return;
            check("...it says the rate stays at the peg and does not say the deal moves nothing", w[2].contains("Under the peg the rate stays at") && !w[2].contains("moves nothing"), w[2]);
            check("...it says the float's own rate behind the peg moves by the piece on top (" + String.format("%.1f", fx.dealFactor(ask)) + ")",
                    w[2].contains(String.format("the float's own rate behind it about ×%.1f", fx.dealFactor(ask))), w[2]);
            check("...and the model holds the deal at the peg", fx.regimeHoldsDeal(ask) && fx.rateAfterDeal(ask) == fx.getPegRate());
        });
        boundRun(g, bench, tab, annual, "Band: a piece of 9% dealt, an ask of 9% on top", band, true, each, new double[] {each}, w -> {
            check("fixture: the regime is the band", fx.getRegime() == band);
            check("...the warning shows", w != null);
            if (w == null) return;
            check("...the model carries the move past the weak edge, so the band holds it there", fx.regimeHoldsDeal(ask) && Math.abs(fx.rateAfterDeal(ask) / fx.bandWeakEdge() - 1) < 1e-9);
            check("...the warning says the rate stops at its edge and that the float's own rate would move by the piece on top",
                    w[2].contains("Under the band the rate stops at its edge") && w[2].contains(String.format("the float's own rate about ×%.1f", fx.dealFactor(ask)))
                            && !w[2].contains("would move the rate about"), w[2]);
        });
        boundRun(g, bench, tab, annual, "Band: 11% dealt, an ask of 1% on top", band, true, .01, new double[] {.11}, w -> {
            double small = .01 * annual;
            check("...the warning shows", w != null);
            if (w == null) return;
            check("...the model keeps the move inside the edges, so the band holds nothing of it", !fx.regimeHoldsDeal(small) && fx.rateAfterDeal(small) < fx.bandWeakEdge()
                    && fx.rateAfterDeal(small) > fx.bandStrongEdge());
            check("...the warning says the rate stays inside the band and moves by the piece on top",
                    w[2].contains("Under the band the rate stays inside it") && w[2].contains(String.format("about ×%.1f", fx.dealFactor(small))), w[2]);
        });
        check("the city is as it was: the regime (" + fx.getRegime() + "), the dealing and the vault as they stood",
                fx.getRegime() == was && fx.getDealtSinceReprice() == dealtWas && fx.getReservesUsd() == vaultWas);
    }

    /** Trade's pages picked in turn, and the first again. */
    static List<Choice> tradePicks(List<String> names) {
        List<Choice> pick = new ArrayList<>();
        for (String p : names) pick.add(choice(p, tradeOn(p)));
        pick.add(choice(names.get(0) + " again", tradeOn(names.get(0))));
        return pick;
    }

    /** The Trade folds the panel draws: where the wide page folds a table or a chart, the panel has the door to the wide page (UX12). */
    static final java.util.Set<String> TRADE_FOLDS_IN_PANEL = java.util.Set.of("goods:all", "band:all", "partners:all", "partners:goods");

    /** Every page's folds and lines, opened outermost first and closed innermost first; on the wide pages the ones that must add to their page say so. */
    static List<Choice> tradeFoldWalk(List<String> names, boolean panel) {
        List<Choice> folds = new ArrayList<>();
        for (String p : names) {
            // (The Partners table ranks the nations by what they traded: a month that moves one into or out of it makes its row, and with a few
            // partners left that is much of the page; its share is printed, and not asserted.)
            boolean ranked = p.equals(names.get(2));
            List<String> keys = new ArrayList<>(KeptBench.tradeFolds(p));
            if (panel) keys.retainAll(TRADE_FOLDS_IN_PANEL);
            if (panel && keys.isEmpty()) continue;
            folds.add(new Choice(p + " page", tradeOn(p), false, ranked));
            for (String key : keys) folds.add(new Choice(p + ": the fold " + key + " opened", tradeFold(key, true), !panel && TRADE_FOLDS_THAT_ADD.contains(key), ranked));
            List<String> back = new ArrayList<>(keys);
            Collections.reverse(back);
            for (String key : back) folds.add(new Choice(p + ": the fold " + key + " closed", tradeFold(key, false), false, ranked));
        }
        return folds;
    }

    /** The Month page on the river and on the steps (and its ledger, wide); What we trade by business and by good. */
    static List<Choice> tradeToggles(String monthName, String goodsName, boolean panel) {
        List<Choice> toggles = new ArrayList<>();
        toggles.add(choice(monthName + " page", tradeOn(monthName)));
        toggles.add(choice("the river", b -> { b.tradeRiver(true); return null; }));
        if (!panel) toggles.add(new Choice("the river, the ledger opened", b -> { b.tradeLine("month:ledger", true); return null; }, true));
        toggles.add(choice("the steps again", b -> { b.tradeRiver(false); return null; }));
        if (!panel) toggles.add(choice("the ledger closed", tradeFold("month:ledger", false)));
        toggles.add(choice(goodsName + " page", tradeOn(goodsName)));
        toggles.add(choice("by business", b -> { b.tradeByBusiness(true); return null; }));
        toggles.add(choice("by business, every line", tradeFold("goods:all", true)));
        toggles.add(choice("by good, every line", b -> { b.tradeByBusiness(false); return null; }));
        toggles.add(choice("by good, the first lines", tradeFold("goods:all", false)));
        return toggles;
    }

    /** Partners: the span, the goods, the nations' pages and back to the table. */
    static List<Choice> tradeTable(String partnersName, List<Integer> partners, List<Good> goods, boolean panel) {
        List<Choice> table = new ArrayList<>();
        table.add(choice(partnersName + " page", tradeOn(partnersName)));
        table.add(choice("the table of the year", b -> { b.tradeSpan(true); return null; }));
        table.add(choice("the table of the month", b -> { b.tradeSpan(false); return null; }));
        for (int i = 0; i < Math.min(4, goods.size()); i++) {
            final Good good = goods.get(i);
            table.add(choice("the board of " + good, b -> { b.tradeGood(good); return null; }));
        }
        table.add(choice("the board, every good open", tradeFold("partners:goods", true)));
        if (goods.size() > 6) {
            final Good far = goods.get(goods.size() - 1);
            table.add(choice("the board of " + far, b -> { b.tradeGood(far); return null; }));
        }
        table.add(choice("the board, every good closed", tradeFold("partners:goods", false)));
        for (int nation : partners) {
            table.add(choice("nation " + nation + "'s page", tradeNationOn(nation)));
            if (!panel) {
                table.add(choice("nation " + nation + ", the rest of its goods", tradeFold(KeptBench.tradeNationFold(nation), true)));
                table.add(choice("nation " + nation + ", that fold closed", tradeFold(KeptBench.tradeNationFold(nation), false)));
            }
            table.add(choice("back to the table", tradeNationOn(0)));
        }
        if (partners.size() >= 2) {
            table.add(choice("nation " + partners.get(0) + "'s page", tradeNationOn(partners.get(0))));
            table.add(choice("nation " + partners.get(1) + "'s page straight after", tradeNationOn(partners.get(1))));
            table.add(choice("back to the table", tradeNationOn(0)));
        }
        return table;
    }

    /** The reserves: the exchange's ask, buying and selling, the eight moneys and the mix of the vault, put back at the end. */
    static List<Choice> tradeVault(Game g, String reservesName) {
        ForeignAccounts.Mix mix = g.getForeignAccounts().getReserveMix();
        List<Choice> vault = new ArrayList<>();
        vault.add(choice(reservesName + " page", tradeOn(reservesName)));
        vault.add(choice("an ask of 1,000", b -> { b.tradeAsk(1000); return null; }));
        vault.add(choice("an ask of 100,000", b -> { b.tradeAsk(100_000); return null; }));
        vault.add(choice("selling", b -> { b.tradeBuying(false); return null; }));
        vault.add(choice("selling, an ask of 1,000", b -> { b.tradeAsk(1000); return null; }));
        vault.add(choice("buying again, nothing asked", b -> { b.tradeBuying(true); b.tradeAsk(0); return null; }));
        vault.add(choice("the chosen mix", b -> { g.getForeignAccounts().setReserveMix(ForeignAccounts.Mix.CHOSEN); return null; }));
        vault.add(choice("the trade mix", b -> { g.getForeignAccounts().setReserveMix(ForeignAccounts.Mix.MATCH_TRADE); return null; }));
        vault.add(choice("all US$", b -> { g.getForeignAccounts().setReserveMix(ForeignAccounts.Mix.ALL_USD); return null; }));
        for (String code : WorldMoneys.EIGHT) {
            vault.add(choice("buying the " + code + ", an ask of 5,000", b -> { b.tradeBuying(true); b.tradeMoney(code); b.tradeAsk(5000); return null; }));
            vault.add(choice("selling the " + code + ", an ask of 5,000", b -> { b.tradeBuying(false); b.tradeMoney(code); b.tradeAsk(5000); return null; }));
        }
        vault.add(choice("the mix put back, buying with nothing asked", b -> {
            b.tradeBuying(true);
            b.tradeMoney(null);
            b.tradeAsk(0);
            g.getForeignAccounts().setReserveMix(mix);
            return null;
        }));
        return vault;
    }

    /**
     * Sections 55, 57, 72, 74 and 104 to 106 in the panel (UX12): Trade's six pages and a nation's, the Bank and the central bank drawn in their panel
     * form month after month, reshaped, and drawn wide and back: each redraw equal to a page built new.
     */
    static void moneyInThePanel(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== Trade, the Bank and the central bank in the panel (UX12) ===");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            bench.narrow(true);
            return null;
        });
        try {
            List<String> names = KeptBench.tradePages();
            List<Integer> partners = fx(() -> bench.tradePartners(3));
            List<Good> goods = fx(bench::tradeGoods);
            check("fixture: there is a nation's page to draw in the panel (" + partners.size() + ")", !partners.isEmpty());
            List<KeptBench.Page> pages = new ArrayList<>();
            for (String p : names) pages.add(fx(() -> bench.trade("Trade's " + p + " page in the panel", p)));
            if (!partners.isEmpty()) pages.add(fx(() -> bench.tradeNation("a nation's page in the panel", partners.get(0))));
            for (KeptBench.Page p : pages) pageKeptCaused(g, bench, p, 72);

            KeptBench.Page tab = fx(bench::trade);
            List<Choice> pick = tradePicks(names);
            for (String p : names) {
                pick.add(choice(p + ", wide", b -> { b.tradeOpen(p); b.narrow(false); return null; }));
                pick.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
            }
            pageReshapedCaused(g, bench, tab, 74, pick);
            pageReshapedCaused(g, bench, tab, 74, tradeFoldWalk(names, true));
            pageReshapedCaused(g, bench, tab, 74, tradeToggles(names.get(0), names.get(1), true));
            List<Choice> table = tradeTable(names.get(2), partners, goods, true);
            if (!partners.isEmpty()) {
                table.add(choice("nation " + partners.get(0) + "'s page again", tradeNationOn(partners.get(0))));
                table.add(choice("...wide", b -> { b.narrow(false); return null; }));
                table.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
                table.add(choice("back to the table", tradeNationOn(0)));
            }
            pageReshapedCaused(g, bench, tab, 74, asActing(table));
            pageReshapedCaused(g, bench, tab, 74, tradeVault(g, names.get(3)));

            List<KeptBench.Page> bank = new ArrayList<>(List.of(fx(() -> bench.bank("the Bank's Overview in the panel", null, null, false))));
            for (String p : KeptBench.bankPages()) bank.add(fx(() -> bench.bank("the Bank's " + p + " page in the panel", "pages", p, false)));
            for (KeptBench.Page p : bank) pageKeptCaused(g, bench, p, 55);
            List<Choice> books = new ArrayList<>();
            books.add(choice("the Overview", bankOn(null, false)));
            for (String p : KeptBench.bankPages()) {
                books.add(choice(p, bankOn(p, false)));
                books.add(choice(p + ", wide", b -> { b.narrow(false); return null; }));
                books.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
            }
            books.add(choice("Its books page", bankOn("Its books", false)));
            books.add(choice("the waterfall on the last twelve months", b -> { b.bankYear(true); return null; }));
            books.add(choice("the waterfall on this month again", b -> { b.bankYear(false); return null; }));
            books.add(choice("the Overview again", bankOn(null, false)));
            pageReshapedCaused(g, bench, fx(bench::bank), 57, books);

            List<String> chips = KeptBench.centralPages();
            for (String chip : chips) pageKeptCaused(g, bench, fx(() -> bench.central(centralName(chip) + " in the panel", chip)), 104);
            List<Choice> sides = new ArrayList<>();
            sides.add(choice("the bond market", bankBondsOn()));
            for (String chip : chips) {
                sides.add(choice(centralName(chip), centralOn(chip)));
                sides.add(choice(centralName(chip) + ", wide", b -> { b.narrow(false); return null; }));
                sides.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
            }
            sides.add(choice("the bond market again", bankBondsOn()));
            pageReshapedCaused(g, bench, fx(() -> bench.central("the Bank tab's two sides in the panel", null)), 106, sides);
        } finally {
            fx(() -> { bench.narrow(false); return null; });
        }
    }

    /** Sections 72 to 74: Trade & the World kept. */
    static void kp6Trade(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== The Trade tab (KP6) ===");
        // The clock paused: a month stepped by hand counts up at any speed, so the pages are drawn with the strip's figures counting and the bars
        // growing (and finished where a signature is read), the harder case for a page kept.
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        List<String> names = KeptBench.tradePages();
        check("the tab has its four pages (UX22; six until then) (" + names.size() + ")", names.size() == 4);
        final String overviewName = names.get(0), monthName = names.get(0), goodsName = names.get(1), partnersName = names.get(2),
                currencyName = names.get(3), reservesName = names.get(3);
        List<Integer> partners = fx(() -> bench.tradePartners(3));
        List<Good> goods = fx(bench::tradeGoods);
        ForeignAccounts.Mix mix = g.getForeignAccounts().getReserveMix();
        System.out.println("  the city trades with nations " + partners + " and " + goods.size() + " goods are on the Partners board");
        check("the city trades with three nations, whose pages can be opened (" + partners.size() + ")", partners.size() >= 3);

        KeptBench.Page overview = fx(bench::trade);
        List<KeptBench.Page> pages = new ArrayList<>(List.of(overview));
        for (String p : names) if (!p.equals(overviewName)) pages.add(fx(() -> bench.trade("the Trade tab's " + p + " page", p)));
        KeptBench.Page nationPage = partners.isEmpty() ? null : fx(() -> bench.tradeNation("a nation's page behind Partners", partners.get(0)));
        if (nationPage != null) pages.add(nationPage);
        for (KeptBench.Page p : pages) pageKeptCaused(g, bench, p, 72);
        for (KeptBench.Page p : pages) {
            arrive(bench, p);
            pageShows(g, bench, p, 73);
        }

        // 74: what reshapes the tab.
        KeptBench.Page tab = fx(bench::trade);
        pageReshapedCaused(g, bench, tab, 74, tradePicks(names));
        pageReshapedCaused(g, bench, tab, 74, tradeFoldWalk(names, false));

        // The Month page on the river and on the steps; What we trade by business and by good.
        pageReshapedCaused(g, bench, tab, 74, tradeToggles(monthName, goodsName, false));

        // Partners: the span, the goods, the nations' pages and back to the table.
        // (The Partners table ranks the nations by what they traded: a month that moves one into or out of it makes its row, and with a few partners left that is much of the page.)
        pageReshapedCaused(g, bench, tab, 74, asActing(tradeTable(partnersName, partners, goods, false)));

        // The reserves: the exchange's ask, buying and selling, the eight moneys and the mix of the vault.
        List<Choice> vault = tradeVault(g, reservesName);
        vault.add(new Choice("the eight over the years opened", tradeFold("reserves:eight", true), true));
        vault.add(choice("the eight over the years closed", tradeFold("reserves:eight", false)));
        pageReshapedCaused(g, bench, tab, 74, vault);
        kp6TradeBound(g, bench, tab, reservesName);

        // The fold "the eight over the years" (VaultTable): its two charts take the card's width on a kept draw as they do on a page built new.
        Object[] charts = fx(() -> {
            bench.home(tab);
            bench.tradeOpen(reservesName);
            bench.tradeLine("reserves:eight", true);
            bench.drawKept(tab);
            bench.passes();
            bench.settle();
            List<double[]> first = bench.chartWidths();
            month(g);
            bench.drawKept(tab);
            bench.passes();
            bench.settle();
            List<double[]> later = bench.chartWidths();
            String d = againstNew(bench, tab);
            bench.home(tab);
            return new Object[]{first, later, d};
        });
        @SuppressWarnings("unchecked") List<double[]> first = (List<double[]>) charts[0], later = (List<double[]>) charts[1];
        System.out.println("  the eight over the years: " + first.size() + " charts, " + String.format("%.0f", first.isEmpty() ? 0 : first.get(0)[0]) + " px wide in a box "
                + String.format("%.0f", first.isEmpty() ? 0 : first.get(0)[1]) + " px wide");
        check("the fold of the eight over the years holds its charts (" + first.size() + ", a month later " + later.size() + ")", !first.isEmpty() && first.size() == later.size());
        boolean fits = !first.isEmpty(), moved = !first.isEmpty();
        // (A chart is drawn 16 px less than its box and takes the box's width with its padding; made before it has a box it is 794 + 16 wide.)
        for (double[] c : first) {
            fits &= Math.abs(c[0] - c[1]) < 1.5;
            moved &= Math.abs(c[1] - (794 + 16)) > 1;
        }
        for (double[] c : later) fits &= Math.abs(c[0] - c[1]) < 1.5;
        check("...each chart as wide as the card it sits in, on the kept draw and the month after", fits);
        check("...and the card is not as wide as a chart made before it has a card (794 px and its padding): the width is the card's", moved);
        check("...the page equal to a page built new", charts[2] == null);
        if (charts[2] != null) System.out.println("  " + charts[2]);

        // A door's target, through the real show method.
        List<Choice> doors = new ArrayList<>();
        doors.add(choice(currencyName + " page", tradeOn(currencyName)));
        doors.add(choice("a door to the debt card", b -> { b.tradeDoor(currencyName, "#debt"); return null; }));
        doors.add(choice("a door to the forces card", b -> { b.tradeDoor(currencyName, "#forces"); return null; }));
        doors.add(choice("a door to the leave card", b -> { b.tradeDoor(reservesName, "#leave"); return null; }));
        doors.add(choice("a door to the cover card", b -> { b.tradeDoor(reservesName, "#cover"); return null; }));
        doors.add(choice("a door to the eight", b -> { b.tradeDoor(reservesName, "#eight"); return null; }));
        doors.add(choice("a door to the exchange, selling", b -> { b.tradeBuying(false); b.tradeDoor(reservesName, "#exchange"); return null; }));
        doors.add(choice("a door to the holdings", b -> { b.tradeBuying(true); b.tradeDoor(monthName, "#holdings"); return null; }));
        doors.add(choice("shown through showForeignMenu(), forgotten, and shown", b -> { b.showTrade(); b.forgetTrade(); b.showTrade(); return null; }));
        pageReshapedCaused(g, bench, tab, 74, doors);
        fx(() -> {
            g.getForeignAccounts().setReserveMix(mix);
            bench.home(tab);
            return null;
        });
    }

    /* ----- Policy ----- */

    /** The hand that puts Policy on an area and a page (the hub when `area` is null). */
    static Hand policyOn(String area, String page) {
        return b -> {
            b.policyOpen(area, page);
            return null;
        };
    }

    /** The central bank's The dials page (UX22): where the policy rate, the target, how strictly and the currency's reform are set. */
    static final String DIALS = KeptBench.CENTRAL_DIALS;

    /** A choice that opens a page of Policy. */
    static Choice policyPage(String area, String page) {
        return choice(area + " › " + page, policyOn(area, page));
    }

    /** A choice that stages a change under a lever's key. */
    static Choice stage(String name, String key, double value) {
        return choice(name, b -> { b.policyStage(key, value); return null; });
    }

    /** A choice that drops everything staged. */
    static Choice drop(String name) {
        return choice(name, b -> { b.policyDrop(); return null; });
    }

    /** A fold or a line of Policy, opened or closed, as a choice (`opens` for a fold that has to add to its page). */
    static Choice policyFold(String name, String key, boolean open, boolean adds) {
        return new Choice(name, b -> { b.policyLine(key, open); return null; }, adds);
    }

    /** A choice that puts the Land office's Zoning tab on a page (null: the ground; a zone's, "zone:Agriculture"), as its door would (UX21 S8a). */
    static Choice landZoningPage(String name, String page) {
        return choice("the land office's Zoning, " + name, b -> { b.landZoningOpen(page); return null; });
    }

    /** A line of the Land office's Zoning tab (its sector picker) unfolded or folded, as a choice (UX21 S8a; `adds` for a line that has to add to its page). */
    static Choice landZoningFold(String name, String key, boolean open, boolean adds) {
        return new Choice("the land office's Zoning, " + name, b -> { b.landZoningLine(key, open); return null; }, adds);
    }

    /** Every fold and line of Policy closed. */
    static Choice policyAllClosed(String name) {
        return choice(name, b -> {
            for (String k : b.policyLines()) b.policyLine(k, false);
            return null;
        });
    }

    /** Sections 75 to 77: Policy and zoning kept. */
    static void kp6Policy(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== The Policy tab (KP6) ===");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        // Zones made through the model, so that the ground's page has zones to list and each zone's page is a zoned sector's (zoning is open
        // from the founding since OP1).
        boolean zoned = fx(() -> bench.policyZone(Sectors.AGRICULTURE, .05) & bench.policyZone(Sectors.RETAIL, .02));
        System.out.println("  zones made through the model: " + zoned + " (" + fx(bench::policyZoned) + ")");

        KeptBench.Page hub = fx(bench::policy);
        final String ground = "The ground";
        final String agri = KeptBench.policyZonePage(Sectors.AGRICULTURE);
        List<KeptBench.Page> pages = new ArrayList<>(List.of(hub));
        pages.add(fx(() -> bench.policy("Policy, Taxes' Profit page", "Taxes", "Profit")));
        pages.add(fx(() -> bench.policy("Policy, Money's currency page", "Money", "The currency")));
        pages.add(fx(() -> bench.policy("Policy, Promises' Schools page", "Promises", "Schools")));
        pages.add(fx(() -> bench.policy("Policy, Promises' Food page", "Promises", "Food")));
        // UX21 S7a: Zoning moved from Policy into the Land office's second tab; its pages are drawn there, on the same proposal.
        pages.add(fx(() -> bench.landZoning("the land office's Zoning, the ground", null)));
        if (zoned) pages.add(fx(() -> bench.landZoning("the land office's Zoning, a zone's page", agri)));
        for (KeptBench.Page p : pages) pageKeptCaused(g, bench, p, 75);
        for (KeptBench.Page p : pages) {
            arrive(bench, p);
            pageShows(g, bench, p, 76);
        }

        // 77: what reshapes the tab. Every fixed page of the five areas, and the hub.
        List<Choice> every = new ArrayList<>();
        every.add(choice("the hub", policyOn(null, null)));
        for (String[] p : KeptBench.policyPages()) every.add(policyPage(p[0], p[1]));
        every.add(choice("the hub again", policyOn(null, null)));
        pageReshapedCaused(g, bench, hub, 77, every);

        // A zone's page for every sector, zoned or not; the ground with zones, its picker; a zone staged and dropped; the forest law. UX21 S7a: all on the
        // Land office's Zoning tab (the forest law is on its ground page there), its sector picker the tab's own line, the proposal still Policy's.
        KeptBench.Page zoningTab = fx(bench::landZoningTab);
        List<Choice> zones = new ArrayList<>();
        for (String s : KeptBench.policySectors()) zones.add(landZoningPage("a zone's page, " + s, KeptBench.policyZonePage(s)));
        zones.add(landZoningPage("the ground", null));
        zones.add(landZoningFold("the ground, the picker open", "zoning:pick", true, false));
        zones.add(landZoningFold("the ground, the picker closed", "zoning:pick", false, false));
        if (zoned) {
            zones.add(landZoningPage("a zone's page, " + Sectors.AGRICULTURE, agri));
            zones.add(stage("a zone's size staged", "zone:" + Sectors.AGRICULTURE + ":size", .08));
            zones.add(stage("...its price staged", "zone:" + Sectors.AGRICULTURE + ":price", .5));
            zones.add(stage("...its unit in km2", "zone:" + Sectors.AGRICULTURE + ":unit", 1));
            zones.add(stage("...a profit offset staged", "profit:" + Sectors.AGRICULTURE, .01));
            zones.add(stage("...the zone taken off (staged)", "zone:" + Sectors.AGRICULTURE + ":off", 1));
            zones.add(drop("...everything dropped"));
        }
        zones.add(landZoningPage("the ground, where the forest law is", null));
        zones.add(stage("the forest law's protected share staged", "forest:protected", .2));
        zones.add(stage("...the kept share staged", "forest:kept", .4));
        zones.add(drop("...dropped"));
        pageReshapedCaused(g, bench, zoningTab, 77, zones);

        // Folds and lines: a payer's own move on Who pays, the zero payers, a course's own price, the food rows. (UX22: the rate page's history fold,
        // "the price level and the policy rate, since founding", went with the page, and The dials draw no fold: no page of Policy has it to hold on.
        // UX23: each tax's
        // table fold went with Taxes' seven pages, slice 4, and the floor's table with Wages' slice 5: Who pays has the payers' rows and the folded
        // zero payers, the floor's page no fold, so "the table fold opened adds to the page" (each tax) and "the floor's table opened/closed" have
        // no page to hold on.)
        List<Choice> folds = new ArrayList<>();
        for (String which : List.of("Profit", "Sales", "Wage", "Property")) {
            folds.add(policyPage("Taxes", which));
            String first = which.equals("Wage") ? "payer:wage:" + WageBand.values()[0].name()
                    : which.equals("Property") ? "payer:prop:" + Sectors.KEYS[0] : "payer:" + which.toLowerCase() + ":" + Sectors.KEYS[0];
            folds.add(policyFold(which + ": a payer's own move opened", first, true, false));
            // The fold that adds rows to Who pays: a tax whose sectors mostly pay nothing (the profit tax is Freight's alone here, the sales tax's five
            // of the sectors, the property tax's four) has them behind it; the wage tax's four bands may all pay, so its fold opens on none, and adds nothing.
            folds.add(policyFold(which + ": the zero payers folded open", "zero:" + which, true, !which.equals("Wage")));
            folds.add(choice(which + ": every payer's move opened", b -> {
                for (String k : Sectors.KEYS) {
                    b.policyLine("payer:profit:" + k, true);
                    b.policyLine("payer:sales:" + k, true);
                    b.policyLine("payer:prop:" + k, true);
                }
                for (WageBand band : WageBand.values()) b.policyLine("payer:wage:" + band.name(), true);
                return null;
            }));
            folds.add(policyAllClosed(which + ": all closed"));
        }
        folds.add(policyPage("Wages", "The floor"));
        folds.add(policyPage("Money", "The currency"));
        folds.add(policyPage("Promises", "Schools"));
        for (EducationType kind : EducationType.values()) {
            if (kind != EducationType.NONE) folds.add(policyFold("a course's own price opened: " + kind.name(), "course:" + kind.name(), true, false));
        }
        folds.add(policyAllClosed("every course closed"));
        folds.add(policyPage("Promises", "Food"));
        folds.add(choice("the food page's rows opened", b -> {
            for (int r = 0; r < 12; r++) b.policyLine("aid:" + r, true);
            return null;
        }));
        folds.add(policyAllClosed("...closed"));
        pageReshapedCaused(g, bench, hub, 77, folds);

        // A change staged on a page: the tray, and the dial cards drawn at the thumb.
        List<Choice> staged = new ArrayList<>();
        staged.add(policyPage("Taxes", "Everything"));
        staged.add(stage("every tax at once staged", "income", .21));
        staged.add(stage("...the property rate staged", "property", .012));
        staged.add(drop("...dropped"));
        for (String which : List.of("Profit", "Sales", "Wage", "Property")) {
            staged.add(policyPage("Taxes", which));
            String key = which.equals("Property") ? "property" : "base:" + which.toLowerCase();
            staged.add(stage(which + ": the base rate staged", key, which.equals("Property") ? .013 : .27));
            staged.add(stage(which + ": a sector's offset staged too", (which.equals("Property") ? "prop:" : which.equals("Wage") ? "wage:" : which.toLowerCase() + ":")
                    + (which.equals("Wage") ? WageBand.values()[0].name() : Sectors.KEYS[0]), .01));
            staged.add(drop(which + ": dropped"));
        }
        staged.add(policyPage("Taxes", "Fuel"));
        staged.add(stage("the fuel duty staged", "fuelDuty", .00003));
        staged.add(drop("...dropped"));
        staged.add(policyPage("Taxes", "Port dues"));
        staged.add(stage("the port dues staged", "portDues", 2.0));
        staged.add(drop("...dropped"));
        staged.add(policyPage("Wages", "The floor"));
        staged.add(stage("the floor staged", "floor", 3000));
        staged.add(drop("...dropped"));
        staged.add(policyPage("Money", "The currency"));
        staged.add(stage("the policy rate staged", "policy", .07));
        staged.add(drop("...dropped"));
        for (String[] pk : new String[][] {{"Pensions", "contrib", "pension"}, {"Out of work", "eiPremium", "eiBenefit"}, {"Food", "foodAssistance", "foodAssistance"},
                {"Health", "healthFee", "healthPremium"}}) {
            staged.add(policyPage("Promises", pk[0]));
            staged.add(stage(pk[0] + ": " + pk[1] + " staged", pk[1], pk[1].equals("healthFee") ? 2.0 : .03));
            staged.add(stage(pk[0] + ": " + pk[2] + " staged too", pk[2], pk[2].equals("pension") ? .5 : .03));
            staged.add(drop(pk[0] + ": dropped"));
        }
        staged.add(policyPage("Promises", "Schools"));
        staged.add(stage("the schools' share staged", "tuition", .6));
        staged.add(stage("...every school's price staged", "tuitionScale", 1.5));
        staged.add(choice("...a course's own price staged", b -> { b.policyLine("course:UNIVERSITY", true); b.policyStage("tuitionScale:UNIVERSITY", 2.0); return null; }));
        staged.add(stage("...the loan rate staged", "loanRate", .03));
        staged.add(choice("...the grant's basis staged", b -> { b.policyStage("grantBasis", 1); b.policyStage("grantAmount", .2); return null; }));
        staged.add(choice("...dropped", b -> { b.policyDrop(); b.policyLine("course:UNIVERSITY", false); return null; }));
        pageReshapedCaused(g, bench, hub, 77, staged);

        // The currency page, and the tray with the reform staged, under every regime the city can reach (the regime put back after). (UX22: the rate's
        // page and the reform's are The dials' now, drawn under every regime by section 104's pages and held by 78's dials; Policy's frame keeps the
        // staged reform in its tray, on the currency page.)
        ForeignAccounts.Regime regimeWas = g.getForeignAccounts().getRegime();
        for (ForeignAccounts.Regime regime : ForeignAccounts.Regime.values()) {
            fx(() -> {
                g.setCurrencyRegime(regime);
                return null;
            });
            List<Choice> money = new ArrayList<>();
            money.add(policyPage("Money", "The currency"));
            money.add(stage(regime + ": the regime staged", "xr:regime", (regime.ordinal() + 1) % ForeignAccounts.Regime.values().length));   // the next regime, Gold's note too (GD3)
            money.add(stage("...the peg staged", "xr:peg", 1.4));
            money.add(choice("...the band staged", b -> {
                b.policyStage("xr:centre", 1.4);
                b.policyStage("xr:slope", .01);
                b.policyStage("xr:width", .03);
                return null;
            }));
            money.add(choice("...the payer and the aim staged", b -> { b.policyStage("xr:payer", 1); b.policyStage("xr:aim", 1); return null; }));
            money.add(stage("...the spread staged", "xr:spread", .01));
            money.add(drop("...dropped"));
            money.add(policyPage("Money", "The currency"));
            money.add(stage("the reform's factor staged", "reform", 10));
            money.add(drop("...dropped"));
            pageReshapedCaused(g, bench, hub, 77, money);
        }
        fx(() -> {
            g.setCurrencyRegime(regimeWas);
            bench.home(hub);
            return null;
        });

        // WHO GOES WITHOUT (Pieces.whoGoesWithout) is on the Food page and on People's: with people short of food, the card, its bar and its door.
        String[] hunger = fx(bench::hunger);
        System.out.println("  WHO GOES WITHOUT: " + hunger[0] + "; the door to the shops is " + hunger[1]);
        peopleShort(g, bench, hunger);
    }

    /**
     * People's WHO GOES SHORT list and card (sections 1 to 5 draw the page): with people short of food the card says so and draws its bar, the
     * People page kept for a stretch of months equals a page built new, and Policy's Food page, which draws the same card, equals one built new.
     * Printed, and not asserted, where the city has nobody short (the fixture cannot make the model's hunger: it is the month's).
     */
    static void peopleShort(Game g, KeptBench bench, String[] hunger) throws Exception {
        boolean short_ = !hunger[0].startsWith("nobody");
        if (!short_) {
            System.out.println("  nobody goes short of food in this city at this month: People's WHO GOES SHORT list is not exercised with someone short (the fixture cannot cause hunger; it is the month's)");
            return;
        }
        int differ = 0;
        String firstDiffer = null;
        for (int m = 1; m <= 6; m++) {
            Object[] r = fx(() -> {
                month(g);
                bench.drawKept();
                bench.passes();
                bench.finishPageAnimations();
                bench.settle();
                List<String> kept = bench.signature();
                bench.showFresh();
                bench.finishPageAnimations();
                bench.settle();
                List<String> fresh = bench.signature();
                bench.restoreKept();
                return new Object[]{firstDifference(kept, fresh), bench.hunger()[0]};
            });
            if (r[0] != null) {
                differ++;
                if (firstDiffer == null) firstDiffer = "month " + g.getMonth() + ", " + r[0];
            }
        }
        if (firstDiffer != null) System.out.println("  first difference: " + firstDiffer);
        check("People's page, with people short of food (" + hunger[0] + "), equals a page built new at six months (" + differ + " differ)", differ == 0);
    }

    /* ----- the controls (78) ----- */

    /**
     * A dial that applies at once and stages nothing (the policy rate page's target and HOW STRICT): what the model reads at the dial now, and how it is put
     * back (KP2b: the held dials were all staged ones).
     */
    record AtOnce(java.util.function.Supplier<Double> now, Runnable putBack) { }

    /** The slider at a place in a page's sliders, when it has these ends - else null (the page is not the page this expects). */
    static java.util.function.Function<List<javafx.scene.control.Slider>, javafx.scene.control.Slider> sliderAt(int index, double min, double max) {
        return all -> index < all.size() && Math.abs(all.get(index).getMin() - min) < 1e-12 && Math.abs(all.get(index).getMax() - max) < 1e-12
                ? all.get(index) : null;
    }

    /** The slider at a place among a page's sliders that run under nothing (a tax offset's dial, which reaches below zero), else null. */
    static java.util.function.Function<List<javafx.scene.control.Slider>, javafx.scene.control.Slider> offsetDial(int index) {
        return all -> {
            List<javafx.scene.control.Slider> offsets = new ArrayList<>();
            for (javafx.scene.control.Slider s : all) if (s.getMin() < 0) offsets.add(s);
            return index < offsets.size() ? offsets.get(index) : null;
        };
    }

    /** The few frames of the code that made a change just heard by a listener (skipping this harness and the listener's own plumbing): who set it. */
    static String whoSet() {
        StringBuilder who = new StringBuilder();
        int taken = 0;
        for (StackTraceElement e : new Throwable().getStackTrace()) {
            String c = e.getClassName();
            if (taken < 6 && !c.startsWith("com.sun.javafx.binding") && !c.startsWith("javafx.beans") && !c.contains("KeptCheck")) {
                who.append(who.length() == 0 ? "" : " < ").append(c.substring(c.lastIndexOf('.') + 1)).append('.').append(e.getMethodName()).append(':').append(e.getLineNumber());
                taken++;
            }
        }
        return who.toString();
    }

    /**
     * The first sector whose zone page has a tax dial (the `index`th that runs under nothing) that moves what the ITS TAXES card says it would do when it
     * is dragged two steps, the dial put back after - or null. Not every sector pays every tax in the city as it has become.
     */
    static String taxDialMoving(KeptBench bench, int index) throws Exception {
        return fx(() -> {
            for (String sector : KeptBench.policySectors()) {
                // UX21: a zone's page is the Land office's Zoning tab. landZoning's home leaves the tab where it is, so the tab is put on the zone's page by hand
                // (landZoningOpen: the page the door opens, a proposal about another page dropped) and the office shown through its own show method.
                bench.home(bench.landZoning("a probe of " + sector + "'s ITS TAXES", KeptBench.policyZonePage(sector)));
                bench.landZoningOpen(KeptBench.policyZonePage(sector));
                bench.showLand();
                bench.passes();
                javafx.scene.control.Slider bar = offsetDial(index).apply(bench.policySliders());
                if (bar == null || bar.isDisabled()) continue;
                int before = bench.policyArrows();
                double was = bar.getValue(), step = bar.getBlockIncrement();
                bar.setValue(was + 2 * step <= bar.getMax() + 1e-9 ? was + 2 * step : was - 2 * step);
                boolean moves = bench.policyArrows() > before;
                bar.setValue(was);
                if (moves) return sector;
            }
            return null;
        });
    }

    /** What one held dial did, for holdDial to judge. */
    static final class Held {
        String none, reading0, dragged, kept, differs, dropped, firstHeard;
        boolean sameReading, sameBar, heldPressed, heldStill, heldAfter, same, tray, trayGone, stagedMid, saysDragged, saysHeld, saysCity;
        int heardText, heardStyle, control, arrowsBefore, arrowsDragged, arrowsMid;
        /** What the thumb's rate would take over the city's, in dollars, each month the thumb was held through (the profit tax's dial alone). */
        final List<Double> takes = new ArrayList<>();
        double shown, valueNow, thumb, cityAt, cityMid, cityAfter, cityBack, step, min;
        Double stagedAt;
    }

    /** Section 78: Policy dials write unchanged readings once, retain held identity/thumb/reading/effects through months, then stage/apply/drop and equal fresh (KP2b). */
    static void holdDial(Game g, KeptBench bench, String what, String area, String page,
                         java.util.function.Function<List<javafx.scene.control.Slider>, javafx.scene.control.Slider> pick,
                         String key, boolean trayShows, boolean cardEffects, AtOnce atOnce,
                         java.util.function.DoubleFunction<String> says) throws Exception {
        holdDial(g, bench, what, area, page, new String[0], pick, key, trayShows, cardEffects, atOnce, says);
    }

    /** ...on a page opened with the lines `open` open (Taxes' UNLINKED: a dial a tax, not the one). */
    static void holdDial(Game g, KeptBench bench, String what, String area, String page, String[] open,
                         java.util.function.Function<List<javafx.scene.control.Slider>, javafx.scene.control.Slider> pick,
                         String key, boolean trayShows, boolean cardEffects, AtOnce atOnce,
                         java.util.function.DoubleFunction<String> says) throws Exception {
        System.out.println("\n--- 78: the controls: " + what + " ---");
        KeptBench.Page p = fx(() -> bench.policy(what, area, page, open));
        holdDialOn(g, bench, what, p, bench::showPolicy, true, pick, key, trayShows, cardEffects, atOnce, says);
    }

    /**
     * Section 78's dial on The dials (UX22: the policy rate and the target's ladder moved there from Policy's Money page), held as holdDial holds
     * one: the same press, drag, month, release and drop, on the Bank tab drawn through its own show method. The Bank tab draws no Policy tray
     * (a staged rate shows on The dials' own foot), so the two checks of the tray are Policy's alone.
     */
    static void dialsDial(Game g, KeptBench bench, String what,
                          java.util.function.Function<List<javafx.scene.control.Slider>, javafx.scene.control.Slider> pick,
                          String key, boolean cardEffects, AtOnce atOnce, java.util.function.DoubleFunction<String> says) throws Exception {
        System.out.println("\n--- 78: the controls: " + what + " ---");
        KeptBench.Page p = fx(() -> bench.central(what, DIALS));
        holdDialOn(g, bench, what, p, bench::showBank, false, pick, key, false, cardEffects, atOnce, says);
    }

    /**
     * Section 78's dial on the land office's Zoning tab (UX21: a zone's page moved there from Policy), held as holdDial holds one on the office drawn through
     * its own show method (bench.showLand). The Page is landZoningHeld's, whose home puts the tab back on the zone's page, its picker folded: landZoning's
     * home forgets the office, which leaves the Zoning tab (LandScreen.forget), so holdDialOn's home then show drew Buy ground and found no dial (UX23; its
     * draw sets the page, which againstNewHeld builds the page new by). The tray is as the office really draws it: ZoningScreen.tray under the page
     * in the one proposal that is Policy's, the third top node of the wide form (LandScreen.zoningFrame hands ui.setPage the frame, the scroller and the tray;
     * the tray is absent with nothing staged), which is where holdDialOn reads it as it read Policy's. So `trayed` is true and a released dial shows it.
     */
    static void landZoningDial(Game g, KeptBench bench, String what, String page,
                               java.util.function.Function<List<javafx.scene.control.Slider>, javafx.scene.control.Slider> pick, String key) throws Exception {
        System.out.println("\n--- 78: the controls: " + what + " ---");
        KeptBench.Page p = fx(() -> bench.landZoningHeld(what, page));
        holdDialOn(g, bench, what, p, bench::showLand, true, pick, key, true, true, null, null);
    }

    /** holdDial's body on a page and the show method that draws it (`trayed`: the page is Policy's or the land office's, with the tray under the page). */
    private static void holdDialOn(Game g, KeptBench bench, String what, KeptBench.Page p, Runnable show, boolean trayed,
                                   java.util.function.Function<List<javafx.scene.control.Slider>, javafx.scene.control.Slider> pick,
                                   String key, boolean trayShows, boolean cardEffects, AtOnce atOnce,
                                   java.util.function.DoubleFunction<String> says) throws Exception {
        Held h = fx(() -> {
            Held r = new Held();
            bench.home(p);
            show.run();
            bench.passes();
            javafx.scene.control.Slider bar = pick.apply(bench.policySliders());
            if (bar == null) {
                StringBuilder ends = new StringBuilder();
                for (javafx.scene.control.Slider s : bench.policySliders()) ends.append(" [").append(s.getMin()).append(" to ").append(s.getMax()).append("]");
                r.none = ends.toString();
                return r;
            }
            r.step = bar.getBlockIncrement();
            double snapped = bar.getMin() + Math.round((bar.getValue() - bar.getMin()) / r.step) * r.step;
            r.thumb = snapped + 2 * r.step <= bar.getMax() + 1e-9 ? snapped + 2 * r.step : snapped - 2 * r.step;
            r.min = bar.getMin();
            r.cityAt = atOnce == null ? Double.NaN : atOnce.now().get();
            r.reading0 = KeptBench.readingOf(bar).getText();
            r.arrowsBefore = bench.policyArrows();
            // (0) a draw with nothing changed: the reading's text and style are heard no more (each is re-read in the listener, or only the first set is heard).
            javafx.scene.control.Label reading = KeptBench.readingOf(bar);
            int[] heard = {0, 0};
            javafx.beans.InvalidationListener hearText = o -> {
                if (heard[0]++ == 0) r.firstHeard = whoSet();
                ((javafx.beans.value.ObservableValue<?>) o).getValue();
            };
            javafx.beans.InvalidationListener hearStyle = o -> {
                if (heard[1]++ == 0 && r.firstHeard == null) r.firstHeard = whoSet();
                ((javafx.beans.value.ObservableValue<?>) o).getValue();
            };
            reading.textProperty().addListener(hearText);
            reading.styleProperty().addListener(hearStyle);
            show.run();
            bench.passes();
            r.sameReading = KeptBench.readingOf(pick.apply(bench.policySliders())) == reading;
            // The counter is not deaf: a text set by hand is heard.
            r.heardText = heard[0];
            r.heardStyle = heard[1];
            reading.setText(reading.getText() + "!");
            r.control = heard[0] - r.heardText;
            reading.textProperty().removeListener(hearText);
            reading.styleProperty().removeListener(hearStyle);
            show.run();
            bench.passes();
            // (a) pressed, dragged two steps, a month lands.
            KeptBench.press(bar);
            r.heldPressed = KeptBench.held(bar);
            bar.setValueChanging(true);
            bar.setValue(r.thumb);
            r.dragged = KeptBench.readingOf(bar).getText();
            r.arrowsDragged = bench.policyArrows();
            r.saysDragged = says == null || bench.pageSays(says.apply(r.thumb));
            // (UX12: the profit tax's card has nothing to say in a month the whole city pays cents of it ($0.19 in one month of this city: both
            // rates' takes read the same), and KeptCheck's city lands on such a month or not by how many months the sections before it played: the thumb
            // is held until a month lands in which the thumb's rate takes a dollar more or less than the city's.)
            do {
                month(g);
                show.run();
                bench.passes();
                if (!"base:profit".equals(key)) break;
                TaxPolicy live = g.getEconomyManager().getTaxPolicy(), at = live.copy();
                at.setProfitTaxRate(r.thumb);
                r.takes.add((PolicyPreview.taxTake(g, at).profitTotal() - PolicyPreview.taxTake(g, live).profitTotal()) * 1000);
            } while (Math.abs(r.takes.get(r.takes.size() - 1)) < 1 && r.takes.size() < 12);
            r.sameBar = pick.apply(bench.policySliders()) == bar;
            r.kept = KeptBench.readingOf(bar).getText();
            r.shown = KeptBench.shownBy(bar);
            r.heldStill = KeptBench.held(bar);
            r.valueNow = bar.getValue();
            r.arrowsMid = bench.policyArrows();
            r.stagedMid = key != null && bench.policyStaged().containsKey(key);
            r.cityMid = atOnce == null ? Double.NaN : atOnce.now().get();
            r.saysHeld = says == null || bench.pageSays(says.apply(r.thumb));
            r.saysCity = says != null && bench.pageSays(says.apply(snapped));
            // (b) released: the change staged at the thumb (or applied at once), the tray shows it, the page equals one built new.
            bar.setValueChanging(false);
            KeptBench.release(bar);
            bench.passes();
            r.heldAfter = KeptBench.held(bar);
            r.same = pick.apply(bench.policySliders()) == bar;
            r.stagedAt = key == null ? null : bench.policyStaged().get(key);
            r.cityAfter = atOnce == null ? Double.NaN : atOnce.now().get();
            r.tray = bench.policyTray() != null;
            r.differs = againstNewHeld(bench, p, false);
            // (c) the staged change dropped (or the model put back): the page equal again.
            if (atOnce == null) bench.policyDrop();
            else atOnce.putBack().run();
            show.run();
            bench.passes();
            r.dropped = againstNewHeld(bench, p, false);
            r.trayGone = bench.policyTray() == null;
            r.cityBack = atOnce == null ? Double.NaN : atOnce.now().get();
            return r;
        });
        if (h.none != null) {
            System.out.println("  the page's sliders:" + h.none);
            check(what + ": the page has a dial (a slider) to hold", false);
            return;
        }
        System.out.printf("  dragged two steps: reading \"%s\" -> \"%s\"; a month later \"%s\", the ladder shows %.5f for a thumb at %.5f; effects' arrows %d -> %d -> %d%n",
                h.reading0, h.dragged, h.kept, h.shown, h.thumb, h.arrowsBefore, h.arrowsDragged, h.arrowsMid);
        check("a draw with nothing changed sets the reading's text and style no more (" + h.heardText + " of the text and " + h.heardStyle + " of the style heard, the same label: " + h.sameReading + ")",
                h.heardText == 0 && h.heardStyle == 0 && h.sameReading);
        if (h.firstHeard != null && h.heardText + h.heardStyle > 0) System.out.println("  the first change heard was set by: " + h.firstHeard);
        check("...and the counter hears a text set by hand (" + h.control + ")", h.control == 1);
        check("a slider pressed is held", h.heldPressed);
        check("a month landing on a held slider leaves the same slider node, still held", h.sameBar && h.heldStill);
        check("...its value still the thumb's (" + h.valueNow + ")", Math.abs(h.valueNow - h.thumb) < 1e-9);
        check("...the reading the thumb's words (\"" + h.kept + "\", was \"" + h.dragged + "\")", h.kept.equals(h.dragged));
        check("...Ladder.shown() the thumb's value", Math.abs(h.shown - h.thumb) < 1e-9);
        if (!h.takes.isEmpty()) {
            System.out.println("  what the thumb's rate takes over the city's, in dollars, each month the thumb was held: " + h.takes);
            check("fixture: a month in which the two rates' takes are a dollar apart landed on the held thumb (" + h.takes.size() + ")", Math.abs(h.takes.get(h.takes.size() - 1)) >= 1);
        }
        if (cardEffects) check("...the card's effects drawn at the thumb (" + h.arrowsMid + " moved rows, " + h.arrowsDragged + " while dragged)", h.arrowsMid > 0);
        if (says != null) {
            check("...the line under the dial followed the thumb while it was dragged (it says the held step's words)", h.saysDragged);
            check("...and a month landing under the hand leaves the held step's words under the thumb, not the city's step's", h.saysHeld && !h.saysCity);
        }
        if (atOnce == null) {
            check("...and nothing staged before the release", !h.stagedMid);
        } else {
            check("...and nothing applied before the release (the model at " + h.cityMid + ", was " + h.cityAt + ")", Math.abs(h.cityMid - h.cityAt) < 1e-9);
        }
        check("a slider released is not held", !h.heldAfter);
        if (atOnce == null) {
            check("...the change is staged at the thumb (" + h.stagedAt + ")", h.stagedAt != null && Math.abs(h.stagedAt - h.thumb) < 1e-6);
        } else {
            check("...the change is applied at once, the model at the thumb (" + h.cityAfter + ")", Math.abs(h.cityAfter - h.thumb) < 1e-6);
        }
        if (trayed) check(trayShows ? "...the tray shows it" : "...(this dial keeps its own Apply, or applies at once: no tray)", h.tray == trayShows);
        check("...and the page is the same slider, kept, equal to a page built new", h.same && h.differs == null);
        if (h.differs != null) System.out.println("  " + h.differs);
        check(atOnce == null ? (trayed ? "the staged change dropped: the tray is gone and the page equal to a page built new" : "the staged change dropped: the page equal to a page built new")
                : "the model put back (" + h.cityBack + "): the page equal to a page built new", (!trayed || h.trayGone) && h.dropped == null
                && (atOnce == null || Math.abs(h.cityBack - h.cityAt) < 1e-9));
        if (h.dropped != null) System.out.println("  " + h.dropped);
    }

    /** Section 78's dial, held, the first slider of a page: see holdDial. */
    static void policyDial(Game g, KeptBench bench, String what, String area, String page, String key, boolean trayShows) throws Exception {
        holdDial(g, bench, what, area, page, all -> all.isEmpty() ? null : all.get(0), key, trayShows, true, null, null);
    }

    /** Section 78: setup then front inserts a keyed card before a held dial; the original node/thumb/reading/ladder stay with their payer/course, not list position. */
    static void heldWithCardInFront(Game g, KeptBench bench, String what, KeptBench.Page p, Hand setup, Hand front, int least) throws Exception {
        Object[] r = fx(() -> {
            bench.home(p);
            String refused = setup.on(bench);
            if (refused != null) return new Object[]{"the page could not be set: " + refused};
            bench.showPolicy();
            bench.passes();
            List<javafx.scene.control.Slider> before = bench.policySliders();
            if (before.size() < least) return new Object[]{"the page has " + before.size() + " dials"};
            javafx.scene.control.Slider bar = before.get(before.size() - 1);
            double step = bar.getBlockIncrement();
            double snapped = bar.getMin() + Math.round((bar.getValue() - bar.getMin()) / step) * step;
            double thumb = snapped + 2 * step <= bar.getMax() + 1e-9 ? snapped + 2 * step : snapped - 2 * step;
            String was = KeptBench.readingOf(bar).getText();
            KeptBench.press(bar);
            bar.setValueChanging(true);
            bar.setValue(thumb);
            String dragged = KeptBench.readingOf(bar).getText();
            // A card comes in front of it, and a month lands.
            refused = front.on(bench);
            if (refused != null) return new Object[]{"the card could not be put in front: " + refused};
            month(g);
            bench.showPolicy();
            bench.passes();
            List<javafx.scene.control.Slider> after = bench.policySliders();
            // (FS5: the held slider found by identity, and the card that came "in front" checked to be in front of it: a ranking that put the new
            // payer's row after the held one would be another premise, not the held dial's fault.)
            int at = after.indexOf(bar);
            boolean grew = after.size() == before.size() + 1 && at >= 0;
            for (javafx.scene.control.Slider s : after) if (!before.contains(s) && after.indexOf(s) > at) grew = false;
            boolean sameBar = at >= 0;
            boolean heldStill = KeptBench.held(bar);
            double valueNow = bar.getValue();
            String reading = KeptBench.readingOf(bar).getText();
            double shown = KeptBench.shownBy(bar);
            // The dials in front of it are theirs: none of them carries the held thumb.
            boolean othersOwn = true;
            for (javafx.scene.control.Slider other : after) {
                if (other != bar && Math.abs(other.getValue() - thumb) < 1e-12 && other.getMax() == bar.getMax() && other.getMin() == bar.getMin()) othersOwn = false;
            }
            bar.setValueChanging(false);
            KeptBench.release(bar);
            bench.passes();
            String differs = againstNewHeld(bench, p, false);
            bench.policyDrop();
            bench.home(p);
            bench.showPolicy();
            bench.passes();
            String dropped = againstNewHeld(bench, p, false);
            return new Object[]{null, grew, before.size(), after.size(), sameBar, heldStill, valueNow, thumb, reading, dragged, was, shown, differs, dropped, othersOwn};
        });
        if (r[0] != null) {
            check(what + ": " + r[0], false);
            return;
        }
        System.out.printf("  %s: the last dial dragged from %s to %s, a card put in front (%d dials, then %d), a month landed: it reads %s%n", what, r[10], r[9], r[2], r[3], r[8]);
        check(what + ": a dial card comes in front of the held dial (the page has one dial more: " + r[2] + ", then " + r[3] + ", the new one in front)", (boolean) r[1]);
        check("...the held slider is the same node, still held, at the thumb (" + r[6] + ")", (boolean) r[4] && (boolean) r[5] && Math.abs((double) r[6] - (double) r[7]) < 1e-9);
        check("...its reading the thumb's (\"" + r[8] + "\", dragged to \"" + r[9] + "\") and Ladder.shown() the thumb's value", r[8].equals(r[9]) && Math.abs((double) r[11] - (double) r[7]) < 1e-9);
        check("...and no dial in front of it carries its thumb", (boolean) r[14]);
        check("...released, the page is equal to a page built new", r[12] == null);
        if (r[12] != null) System.out.println("  " + r[12]);
        check("...the card taken away and the change dropped: the page is equal to a page built new", r[13] == null);
        if (r[13] != null) System.out.println("  " + r[13]);
    }

    /** Section 78's last part: a card in front of a held dial, on the Schools page (a course's own price in front of the loan's) and on a tax page (a payer's own move in front of another's). */
    static void policyDialsKeep(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 78: a card comes in front of a held dial ---");
        KeptBench.Page schools = fx(() -> bench.policy("Policy, Promises' Schools page", "Promises", "Schools"));
        heldWithCardInFront(g, bench, "the Schools page", schools, b -> null, b -> { b.policyLine("course:UNIVERSITY", true); return null; }, 2);
        // The first tax with two payers that show a row and a dial of their own (in a city where one sector pays the profit tax, the sales tax has more):
        // the top of its ranking put in front of its last (FS5: the first two, near in what they pay, swapped places in a month on AP1's city).
        String found = null;
        List<String> payers = List.of();
        for (String tax : List.of("Profit", "Sales", "Property", "Wage")) {
            List<String> of = fx(() -> bench.policyPayers(tax));
            System.out.println("  " + tax + "'s payers with a row and a dial of their own, top of the ranking first: " + of);
            if (found == null && of.size() >= 2) {
                found = tax;
                payers = of;
            }
        }
        check("a tax has two payers with a row and a dial of their own to open (" + found + ")", found != null);
        if (found != null) {
            final String tax = found;
            final List<String> two = payers;
            KeptBench.Page page = fx(() -> bench.policy("Policy, Taxes' " + tax + " page", "Taxes", tax));
            // (UX23: Who pays has no rate dial of its own, Taxes' page has the rates: the one dial the page has before the card is the last payer's own.)
            heldWithCardInFront(g, bench, "the " + tax + " page", page, b -> { b.policyLine("payer:" + two.get(two.size() - 1), true); return null; },
                    b -> { b.policyLine("payer:" + two.get(0), true); return null; }, 1);
        }
    }

    /**
     * Section 78's HOW STRICT (KP2b): a slider on the policy rate page until UX22, and on The dials a choice of five chips, which cannot be held. What a
     * held thumb proved of it is proved of a press now: the chip applies at once (and stages nothing), the line under the dial says what the rule would
     * set at that step, the page kept equals a page built new, and the model put back, equal again.
     */
    static void strictChips(Game g, KeptBench bench, int was) throws Exception {
        System.out.println("\n--- 78: the controls: HOW STRICT's chips, on The dials ---");
        KeptBench.Page p = fx(() -> bench.central("HOW STRICT on The dials", DIALS));
        for (DebtManager.Strictness to : DebtManager.Strictness.values()) {
            if (to.ordinal() == was) continue;
            Object[] r = fx(() -> {
                g.getDebtManager().setStrictness(DebtManager.Strictness.at((int) was));
                bench.home(p);
                bench.showBank();
                bench.passes();
                boolean pressed = bench.pressChip(to.words);
                bench.showBank();
                bench.passes();
                boolean applied = g.getDebtManager().getStrictness() == to;
                boolean staged = bench.policyStaged().containsKey("strict");
                boolean says = bench.pageSays(KeptBench.strictLine(g, to.ordinal()));
                String differs = againstNewHeld(bench, p, false);
                g.getDebtManager().setStrictness(DebtManager.Strictness.at((int) was));
                bench.showBank();
                bench.passes();
                String back = againstNewHeld(bench, p, false);
                return new Object[]{pressed, applied, staged, says, differs, back};
            });
            check("HOW STRICT: the chip \"" + to.words + "\" is on The dials to press", (boolean) r[0]);
            check("...it applies at once (" + to + ")", (boolean) r[1]);
            check("...and stages nothing", !(boolean) r[2]);
            check("...the line under the dial says what the rule would set at that step", (boolean) r[3]);
            check("...and the page is equal to a page built new", r[4] == null);
            if (r[4] != null) System.out.println("  " + r[4]);
            check("...the model put back: the page equal to a page built new", r[5] == null);
            if (r[5] != null) System.out.println("  " + r[5]);
        }
    }

    /** Section 78: the controls on Policy - a tax page's rate dial, a zone's ground dial (on the land office's Zoning since UX21), and a card coming in front of a held dial - and the central bank's dials, the policy rate's, the target's and HOW STRICT's (The dials since UX22). */
    static void kp6Controls(Game g, KeptBench bench) throws Exception {
        // UX23: a tax has no page of its own rate any more (Who pays on a tax has the payers' dials; the rates are Taxes' one page's THE RATES): the
        // three income rates as one dial, and, unlinked, a dial each (profit's is the one that waits for a month in which its rate takes a dollar more or less).
        policyDial(g, bench, "the Taxes page's together dial (the three income rates)", "Taxes", "Everything", "income", true);
        holdDial(g, bench, "the Taxes page's profit dial, the three unlinked", "Taxes", "Everything", new String[] {KeptBench.TAXES_UNLINKED},
                all -> all.isEmpty() ? null : all.get(0), "base:profit", true, true, null, null);
        // UX22: the policy rate's dial, the target's ladder and HOW STRICT are on Bank > Central bank > The dials, the policy rate's the first slider of the
        // page (staged on release, as it was on the policy rate page) and the target's the second.
        dialsDial(g, bench, "the policy rate's dial, on The dials", all -> all.isEmpty() ? null : all.get(0), "policy", true, null, null);
        // KP2b: the dial that applies at once, on The dials after the policy rate's (the target's ladder), held and released into the model, which is put
        // back after.
        double[] was = fx(() -> new double[]{g.getDebtManager().getInflationTarget(), g.getDebtManager().getStrictness().ordinal()});
        dialsDial(g, bench, "The dials' target ladder",
                sliderAt(1, DebtManager.MIN_INFLATION_TARGET, DebtManager.MAX_INFLATION_TARGET), null, false,
                new AtOnce(() -> g.getDebtManager().getInflationTarget(), () -> g.getDebtManager().setInflationTarget(was[0])), null);
        strictChips(g, bench, (int) was[1]);
        // UX21: a zone's page is the land office's Zoning tab now, its dials held there (landZoningDial).
        landZoningDial(g, bench, "a zone's ground dial, on the land office's Zoning", KeptBench.policyZonePage(Sectors.AGRICULTURE), all -> all.isEmpty() ? null : all.get(0),
                "zone:" + Sectors.AGRICULTURE + ":size");
        // KP2b: a card of several dials, a dial that is not its first - ITS TAXES, whose second dial is the sales tax's (open from the founding
        // since OP1), on the first sector whose card says something would move when it is dragged (a sector that pays no sales tax in this city
        // moves nothing, and a held dial with nothing to show proves nothing about the card).
        Zoning.Tax tax = Zoning.Tax.SALES;
        String sector = taxDialMoving(bench, tax.ordinal());
        check("a sector's ITS TAXES card has a " + tax.name().toLowerCase() + " dial that moves what it would do (" + sector + ")", sector != null);
        if (sector != null) {
            landZoningDial(g, bench, "a zone's ITS TAXES (" + sector + "), its second dial (sales), on the land office's Zoning",
                    KeptBench.policyZonePage(sector), offsetDial(tax.ordinal()), KeptBench.policyZoneTaxKey(tax, sector));
        }
        policyDialsKeep(g, bench);
    }

    /* ----- the count-up (79) ----- */

    /** Whether a counted figure's words moved between last month and this. */
    private static boolean moved(String[] words) {
        return words[0] != null && !words[0].equals(words[1]);
    }

    /** The exact prior saved-month entries used by TradeScreen.countFrom, restored before another model month. */
    record TradeCountHistory(List<List<Number>> series, int[] at, Number[] before) implements AutoCloseable {
        @Override public void close() {
            for (int i = 0; i < series.size(); i++) series.get(i).set(at[i], before[i]);
        }
    }

    /**
     * KP6-N/FS5: stagnant real trade is valid. Cause the animation's displayed prior endpoints, not a change in the economy.
     * The real month has already landed; its ForeignAccounts flows, cash and audit are untouched. Only the previous monthly
     * history points read by countFrom are held at distinct words (or the current words for the no-move control).
     * Every caller closes this frame before playing another month, restoring the exact Number objects in both series.
     */
    @SuppressWarnings("unchecked")
    static TradeCountHistory tradeCountHistory(Game g, KeptBench bench, boolean changed) {
        HistorySave history = g.getHistorySave();
        List<List<Number>> series = new ArrayList<>();
        int[] at = new int[2];
        Number[] before = new Number[2];
        String[] names = {"exportsAbroad", "importsAbroad"};
        for (int i = 0; i < names.length; i++) {
            List<Number> points = (List<Number>) (List<?>) history.seriesByName().get(names[i]);
            if (points == null || points.size() < 2 || history.months() - 2 < history.yearlyPoints())
                throw new IllegalStateException("Trade count-up fixture has no prior monthly point for " + names[i]);
            series.add(points);
            at[i] = points.size() - 2;
            before[i] = points.get(at[i]);
        }
        TradeCountHistory saved = new TradeCountHistory(series, at, before);
        try {
            ForeignAccounts accounts = g.getForeignAccounts();
            double[] current = {accounts.getExports(), accounts.tradeImports()};
            for (int i = 0; i < series.size(); i++) series.get(i).set(at[i], changed ? 0.0 : current[i]);
            String[][] words = bench.tradeWords();
            // Both 0 and 1 model units are finite; at least one is visibly different from a finite current figure.
            for (int i = 0; i < series.size(); i++) if (changed && !moved(words[i])) series.get(i).set(at[i], 1.0);
            words = bench.tradeWords();
            boolean caused = accounts.isMonthCounted() && Double.isFinite(current[0]) && Double.isFinite(current[1]);
            for (String[] pair : words) caused &= pair[0] != null && (moved(pair) == changed);
            check("fixture: both SOLD and BOUGHT prior saved-month words " + (changed ? "differ from" : "equal")
                    + " the real current month", caused);
            return saved;
        } catch (RuntimeException | Error failure) {
            saved.close();
            throw failure;
        }
    }

    /** The actual started-animation predicate, shared by positive counts and the no-move controls. */
    static boolean tradeCountMatches(javafx.scene.control.Label figure, Animation before, boolean wanted) {
        boolean started = KeptBench.countOf(figure) != before && KeptBench.counting(figure);
        return started == wanted;
    }

    /**
     * One clock speed of section 79 on a Trade page: one real month lands, with both prior saved-month words caused by tradeCountHistory.
     * Each changed strip figure starts a count, and the bars (on the pages that have them) grow, exactly
     * where `expect` says. Where nothing counts, nothing runs, each figure reads this month's words at once, and the page is the page built new.
     * Null, or what was wrong.
     */
    static String tradeRung(Game g, KeptBench bench, String page, boolean bars, int at, boolean paused, boolean expect, boolean changed) throws Exception {
        bench.clock(!paused, null);
        bench.speed(at);
        bench.tradeOpen(page);
        bench.showTrade();
        bench.finishPageAnimations();
        bench.passes();
        List<javafx.scene.control.Label> figures = bench.tradeFigures();
        if (figures.size() != 2) return "the strip has no two figures to count (" + figures.size() + ")";
        List<Animation> before = new ArrayList<>();
        for (javafx.scene.control.Label f : figures) before.add(KeptBench.countOf(f));
        List<? extends javafx.scene.Node> mirrors = bench.tradeBars();
        List<Animation> mirrorsBefore = new ArrayList<>();
        for (javafx.scene.Node m : mirrors) mirrorsBefore.add(KeptBench.countOf(m));
        month(g);
        try (TradeCountHistory saved = tradeCountHistory(g, bench, changed)) {
            bench.showTrade();
            bench.passes();
            String[][] words = bench.tradeWords();
            StringBuilder bad = new StringBuilder();
            if (!bench.tradeFigures().equals(figures)) bad.append("the strip's figures were made new; ");
            for (int i = 0; i < 2; i++) {
                javafx.scene.control.Label f = figures.get(i);
                boolean want = expect && changed;
                if (!tradeCountMatches(f, before.get(i), want)) bad.append(i == 0 ? "SOLD ABROAD " : "BOUGHT ABROAD ").append(want ? "did not count" : "counted").append("; ");
                if (!want && KeptBench.counting(f)) bad.append("an unchanged or fast figure still counts; ");
                if (!changed && KeptBench.countOf(f) != before.get(i)) bad.append("equal words created a new count; ");
                if ((!expect || !changed) && !f.getText().equals(words[i][1])) bad.append("a figure reads \"").append(f.getText()).append("\" at once, not this month's; ");
            }
            if (changed && expect && !paused && at == 0) {
                boolean rejected = true;
                for (int i = 0; i < figures.size(); i++) rejected &= !tradeCountMatches(figures.get(i), before.get(i), false);
                check("the no-count predicate rejects both actual counts started from changed saved-month words", rejected);
            }
            List<? extends javafx.scene.Node> mirrorsNow = bench.tradeBars();
            if (bars) {
                if (mirrorsNow.isEmpty()) bad.append("the page has no bars to grow; ");
                for (int i = 0; i < mirrorsNow.size(); i++) {
                    boolean grew = i < mirrors.size() && mirrorsNow.get(i) == mirrors.get(i) ? KeptBench.countOf(mirrorsNow.get(i)) != mirrorsBefore.get(i) && KeptBench.counting(mirrorsNow.get(i))
                            : KeptBench.counting(mirrorsNow.get(i));
                    if (grew != expect) bad.append(expect ? "the bars did not grow" : "the bars grew").append("; ");
                }
            }
            if (!expect || (!changed && !bars)) {
                // Nothing counts, so the page is already the page a month's figures draw: equal to a page built new, with no animation finished first.
                bad.append(stillOrNot(bench));
                KeptBench.Page p = bench.trade("the page", page);
                String d = againstNewAsIs(bench, p);
                if (d != null) bad.append("not the page built new: ").append(d.replace('\n', ' ')).append("; ");
            } else {
                bench.finishPageAnimations();
                bench.passes();
                for (int i = 0; i < 2; i++) {
                    if (!figures.get(i).getText().equals(words[i][1])) {
                        bad.append("a figure reads \"").append(figures.get(i).getText()).append("\" after its count, not \"").append(words[i][1]).append("\"; ");
                    }
                }
                if (!changed) {
                    // UX22: equal words on the Overview: only its bars grew, and once they are grown the page is the page a month's figures draw,
                    // as the Month page it replaced was at once.
                    KeptBench.Page p = bench.trade("the page", page);
                    String d = againstNewAsIs(bench, p);
                    if (d != null) bad.append("not the page built new once the bars are grown: ").append(d.replace('\n', ' ')).append("; ");
                }
            }
            return bad.length() == 0 ? null : "at " + (paused ? "a paused clock" : KeptBench.speedLadder()[at] + "x") + " on " + page + ": " + bad;
        }
    }

    /**
     * One clock speed on a page that has no animation to run (a Government or Policy page): a month lands and the page is shown through its real
     * show method; nothing starts at any rung, nothing is running or off its rest, and where the clock is too fast to count, the page is the page built new.
     */
    static String quietRung(Game g, KeptBench bench, KeptBench.Page page, Runnable open, Runnable show, int at, boolean paused, boolean expect) throws Exception {
        bench.clock(!paused, null);
        bench.speed(at);
        open.run();
        show.run();
        bench.finishPageAnimations();
        bench.passes();
        java.util.Set<Animation> before = animationsNow(bench);
        month(g);
        show.run();
        bench.passes();
        int[] s = started(bench, before);
        StringBuilder bad = new StringBuilder();
        if (s[0] + s[1] + s[2] > 0) bad.append(s[0] + s[1] + s[2]).append(" animations started; ");
        bad.append(stillOrNot(bench));
        if (!expect) {
            String d = againstNewAsIs(bench, page);
            if (d != null) bad.append("not the page built new: ").append(d.replace('\n', ' ')).append("; ");
        }
        return bad.length() == 0 ? null : "at " + (paused ? "a paused clock" : KeptBench.speedLadder()[at] + "x") + " on " + page.name() + ": " + bad;
    }

    /** Section 79: Trade SOLD/BOUGHT counts and Overview/What-we-trade bars obey paused/COUNT_UP_TOP, stop past it and show current words; Government/Policy never animate. */
    static void kp6CountUp(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 79: the count-up only at 1x-10x (Trade; Government and Policy have none) ---");
        double[] ladder = KeptBench.speedLadder();
        double top = KeptBench.countUpTop();
        int countingRungs = 0;
        for (double speed : ladder) if (speed <= top) countingRungs++;
        System.out.printf("  the ladder has %d rungs, %d of them at or under COUNT_UP_TOP (%.0fx)%n", ladder.length, countingRungs, top);
        List<String> names = KeptBench.tradePages();
        // UX22: the strip that stood over every page is the Overview's four figures, so SOLD and BOUGHT count on the Overview alone; What we trade's counts and the Month page's went with it.
        String[][] views = {{names.get(0), "bars", "the Overview's SOLD and BOUGHT counts and its bars' growth"}};
        for (String[] view : views) {
            StringBuilder wrong = new StringBuilder();
            fx(() -> {
                bench.forgetTrade();
                return null;
            });
            for (int rung = 0; rung <= ladder.length; rung++) {
                // The last pass is the clock stopped, at the top rung: a month stepped by hand counts at any speed.
                boolean paused = rung == ladder.length;
                int at = paused ? ladder.length - 1 : rung;
                boolean expect = paused || ladder[at] <= top;
                String result = fx(() -> tradeRung(g, bench, view[0], !view[1].isEmpty(), at, paused, expect, true));
                if (result != null) wrong.append(wrong.length() == 0 ? "" : "; ").append(result);
            }
            if (wrong.length() > 0) System.out.println("  " + view[2] + ": " + wrong);
            check("a month landing starts " + view[2] + " exactly at the rungs countsUp() allows, and when paused (" + (ladder.length + 1) + " clocks)", wrong.length() == 0);

            // A count running when the clock has been sped past the top: the next month sets the figures at once and stops it.
            String stopped = fx(() -> {
                int slow = 0;
                while (ladder[slow] > top) slow++;
                bench.clock(true, null);
                bench.speed(slow);
                bench.tradeOpen(view[0]);
                bench.showTrade();
                bench.finishPageAnimations();
                bench.passes();
                List<javafx.scene.control.Label> figures;
                List<Animation> running;
                List<javafx.scene.control.Label> atRest = bench.tradeFigures();
                if (atRest.size() != 2) return "the strip has no two figures before the month";
                List<Animation> before = new ArrayList<>();
                for (javafx.scene.control.Label f : atRest) before.add(KeptBench.countOf(f));
                month(g);
                try (TradeCountHistory saved = tradeCountHistory(g, bench, true)) {
                    bench.showTrade();
                    bench.passes();
                    figures = bench.tradeFigures();
                    if (figures.size() != 2) return "the strip has no two figures to count";
                    for (int i = 0; i < figures.size(); i++)
                        if (!tradeCountMatches(figures.get(i), before.get(i), true)) return "a changed figure had no actual count to stop";
                    running = new ArrayList<>(bench.pageAnimations());
                }
                // The first history override is restored before this real model transition.
                bench.speed(ladder.length - 1);
                month(g);
                try (TradeCountHistory saved = tradeCountHistory(g, bench, true)) {
                    bench.showTrade();
                    bench.passes();
                    String[][] words = bench.tradeWords();
                    java.util.Set<Animation> onPage = animationsNow(bench);
                    for (Animation a : running) {
                        if (onPage.contains(a) && a.getStatus() != Animation.Status.STOPPED) return "an animation is still " + a.getStatus();
                    }
                    String bad = stillOrNot(bench);
                    if (!bad.isEmpty()) return bad;
                    for (int i = 0; i < 2; i++) {
                        if (!figures.get(i).getText().equals(words[i][1])) return "a figure reads \"" + figures.get(i).getText() + "\", not \"" + words[i][1] + "\"";
                    }
                    String d = againstNewAsIs(bench, bench.trade("the page", view[0]));
                    return d == null ? null : "the page is not the page built new: " + d.replace('\n', ' ');
                }
            });
            if (stopped != null) System.out.println("  " + view[2] + ": " + stopped);
            check("a count running when a month lands past COUNT_UP_TOP is stopped on " + view[2] + ", and the page is the month's", stopped == null);
        }

        // Equal displayed endpoints must not start a count even at a slow or paused clock; stagnant trade is legitimate.
        // UX22: the Overview these words are read on has the goods' bars too, which grow on every month's first draw whatever the words say (the Month page this read had none), so the bars are expected to grow and the figures are not.
        int slow = 0;
        while (ladder[slow] > top) slow++;
        final int slowRung = slow;
        String unchanged = fx(() -> tradeRung(g, bench, names.get(0), true, slowRung, false, true, false));
        if (unchanged != null) System.out.println("  unchanged Month figures: " + unchanged);
        check("equal SOLD and BOUGHT saved-month words start no count at a slow clock", unchanged == null);
        unchanged = fx(() -> tradeRung(g, bench, names.get(0), true, ladder.length - 1, true, true, false));
        if (unchanged != null) System.out.println("  unchanged Month figures, paused: " + unchanged);
        check("equal SOLD and BOUGHT saved-month words start no count at a paused clock", unchanged == null);

        // Government and Policy: no month animation. Nothing starts at any rung, and past the gate the page is the month's.
        record Quiet(String name, KeptBench.Page page, Runnable open, Runnable show) { }
        List<Quiet> quiet = new ArrayList<>();
        for (String p : KeptBench.governmentPages()) {
            quiet.add(new Quiet("the Government " + p + " page", fx(() -> bench.government("the Government " + p + " page", p)),
                    () -> bench.governmentOpen(p), bench::showGovernment));
        }
        quiet.add(new Quiet("the Policy hub", fx(bench::policy), () -> bench.policyOpen(null, null), bench::showPolicy));
        for (String[] ap : new String[][] {{"Taxes", "Profit"}, {"Money", "The currency"}}) {
            quiet.add(new Quiet("the Policy " + ap[0] + " › " + ap[1] + " page", fx(() -> bench.policy("the Policy " + ap[0] + " › " + ap[1] + " page", ap[0], ap[1])),
                    () -> bench.policyOpen(ap[0], ap[1]), bench::showPolicy));
        }
        // UX21 S7a: Zoning is the Land office's second tab; its ground page as the tab draws it.
        quiet.add(new Quiet("the land office's Zoning › The ground page", fx(() -> bench.landZoning("the land office's Zoning › The ground page", null)),
                () -> bench.landZoningOpen(null), bench::showLand));
        for (Quiet q : quiet) {
            StringBuilder wrong = new StringBuilder();
            fx(() -> {
                bench.forgetGovernment();
                bench.forgetPolicy();
                return null;
            });
            for (int rung = 0; rung <= ladder.length; rung++) {
                boolean paused = rung == ladder.length;
                int at = paused ? ladder.length - 1 : rung;
                boolean expect = paused || ladder[at] <= top;
                String result = fx(() -> quietRung(g, bench, q.page(), q.open(), q.show(), at, paused, expect));
                if (result != null) wrong.append(wrong.length() == 0 ? "" : "; ").append(result);
            }
            if (wrong.length() > 0) System.out.println("  " + q.name() + ": " + wrong);
            check(q.name() + ": a month landing starts no animation at any of the " + (ladder.length + 1) + " clocks, and past COUNT_UP_TOP the page is the month's", wrong.length() == 0);
        }
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
    }

    /* ----- the hover (80) and the cost (81) ----- */

    /** The pointer put over a node of each kind on a page (its `setup` made first), hoverLine() saying what came of it; `found` notes where a node was found. */
    private static void hoverKP6(Game g, KeptBench bench, java.util.Map<String, Boolean> found, String where, KeptBench.Page page, Hand setup, String... kinds) throws Exception {
        for (String kind : kinds) {
            String d = fx(() -> {
                bench.home(page);
                String refused = setup.on(bench);
                if (refused != null) return refused;
                bench.drawKept(page);
                bench.passes();
                return bench.hoverKept(kind, () -> bench.drawKept(page));
            });
            hoverLine(found, where, kind, d);
            found.merge(where + "|" + kind, !KeptBench.ABSENT.equals(d), Boolean::logicalOr);
        }
    }

    /** Section 80: Government/Trade/Policy doors, cells and rows retain node and mouse-entered look under a still pointer; mouse-exited restores their rest look. */
    static void kp6Hover(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 80: the hover is kept (Government, Trade, Policy) ---");
        java.util.Map<String, Boolean> found = new java.util.LinkedHashMap<>();
        Hand none = b -> null;
        List<String> trade = KeptBench.tradePages();
        KeptBench.Page govOverview = fx(bench::government);
        KeptBench.Page govRevenue = fx(() -> bench.government("the Government Revenue page", "Revenue"));
        KeptBench.Page tradeOverview = fx(bench::trade);
        KeptBench.Page tradeGoods = fx(() -> bench.trade("the Trade tab's " + trade.get(1) + " page", trade.get(1)));
        KeptBench.Page hub = fx(bench::policy);
        KeptBench.Page profit = fx(() -> bench.policy("Policy, Taxes' Profit page", "Taxes", "Profit"));
        KeptBench.Page schools = fx(() -> bench.policy("Policy, Promises' Schools page", "Promises", "Schools"));
        KeptBench.Page ground = fx(() -> bench.landZoning("the land office's Zoning, the ground", null));
        // UX20 (H-K2): the two rings and their key rows (ringKeyRow) went with the flow; the bridge's rows are inside its fold now ("the bridge, line by line"), opened for this look.
        Hand bridgeOpen = b -> {
            b.governmentFold("bridge lines", true);
            return null;
        };
        hoverKP6(g, bench, found, "the Government Overview", govOverview, none, "door", "limitCell");
        hoverKP6(g, bench, found, "the Government Overview", govOverview, bridgeOpen, "bridgeRow");
        hoverKP6(g, bench, found, "the Government Revenue page", govRevenue, none, "rankRow");
        hoverKP6(g, bench, found, "the Trade Overview", tradeOverview, none, "doorCard", "mirrorGround", "limitCell");
        hoverKP6(g, bench, found, "the Trade tab's " + trade.get(1) + " page", tradeGoods, none, "mirrorGround");
        hoverKP6(g, bench, found, "the Policy hub", hub, none, "doorCard", "limitCell");
        hoverKP6(g, bench, found, "Policy's Taxes › Profit page", profit, none, "policyRow");
        hoverKP6(g, bench, found, "Policy's Promises › Schools page", schools, none, "policyRow");
        // FS5: the zone the ground's rows list, caused (made through the model, as 75 to 77 make theirs) when none stands.
        if (fx(bench::policyZoned).isEmpty()) {
            boolean made = fx(() -> bench.policyZone(Sectors.AGRICULTURE, .05));
            System.out.println("  no zone stood in this city: one made through the model for the ground's rows (" + made + ")");
        }
        check("fixture: a zone stands, for the ground's rows (" + fx(bench::policyZoned) + ")", !fx(bench::policyZoned).isEmpty());
        // UX21 S8a2: the ground's zones are chips now (a Button's look is the stylesheet's, no handler to keep), so what the page has under a pointer is the four
        // vitals, each a door (limitCell); the zone rows (policyRow) went with the page they were on.
        hoverKP6(g, bench, found, "the land office's Zoning › The ground page", ground, none, "limitCell");
        for (String where : List.of("the Government Overview|door", "the Government Overview|limitCell", "the Government Overview|bridgeRow",
                "the Government Revenue page|rankRow", "the Trade Overview|doorCard", "the Trade Overview|mirrorGround", "the Trade Overview|limitCell",
                "the Policy hub|doorCard", "Policy's Taxes › Profit page|policyRow", "Policy's Promises › Schools page|policyRow",
                "the land office's Zoning › The ground page|limitCell")) {
            check(where.replace("|", ": a ") + " was found on the page of this city, to put the pointer on", found.getOrDefault(where, false));
        }
    }

    /** Section 80: surviving nodes on all three screens (including Trade river) keep the same Tooltip across a month; Kept.tip updates its words/delay. */
    static void kp6Tips(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 80: the tooltips are kept (Government, Trade, Policy) ---");
        record Where(String screen, String name, KeptBench.Page page, Hand setup) { }
        List<Where> where = new ArrayList<>();
        for (String p : KeptBench.governmentPages()) {
            where.add(new Where("Government", "the Government " + p + " page", fx(() -> bench.government("the Government " + p + " page", p)), b -> null));
        }
        List<String> trade = KeptBench.tradePages();
        for (String p : trade) where.add(new Where("Trade", "the Trade tab's " + p + " page", fx(() -> bench.trade("the Trade tab's " + p + " page", p)), b -> null));
        where.add(new Where("Trade", "the Trade tab's " + trade.get(0) + " page as the river", fx(() -> bench.trade("the river", trade.get(0))),
                b -> { b.tradeRiver(true); return null; }));
        where.add(new Where("Trade", "the Trade tab's " + trade.get(1) + " page by business", fx(() -> bench.trade("by business", trade.get(1))),
                b -> { b.tradeByBusiness(true); return null; }));
        where.add(new Where("Trade", "the Trade tab's " + trade.get(2) + " page", fx(() -> bench.trade("the Partners table of the year", trade.get(2))),
                b -> { b.tradeSpan(true); return null; }));
        where.add(new Where("Policy", "the Policy hub", fx(bench::policy), b -> null));
        for (String[] ap : new String[][] {{"Taxes", "Profit"}, {"Money", "The currency"}, {"Promises", "Schools"}}) {
            where.add(new Where("Policy", "Policy's " + ap[0] + " › " + ap[1] + " page", fx(() -> bench.policy("Policy's " + ap[0] + " › " + ap[1] + " page", ap[0], ap[1])), b -> null));
        }
        where.add(new Where("The land office", "the land office's Zoning › The ground page", fx(() -> bench.landZoning("the land office's Zoning › The ground page", null)), b -> null));
        java.util.Map<String, int[]> perScreen = new java.util.LinkedHashMap<>();
        for (Where w : where) {
            int[] c = fx(() -> {
                bench.home(w.page());
                w.setup().on(bench);
                bench.drawKept(w.page());
                bench.passes();
                java.util.Map<javafx.scene.Node, javafx.scene.control.Tooltip> before = bench.tooltips();
                month(g);
                bench.drawKept(w.page());
                bench.passes();
                java.util.Map<javafx.scene.Node, javafx.scene.control.Tooltip> after = bench.tooltips();
                java.util.Set<javafx.scene.Node> still = bench.nodesOnPage();
                int both = 0, same = 0, lost = 0;
                for (java.util.Map.Entry<javafx.scene.Node, javafx.scene.control.Tooltip> e : before.entrySet()) {
                    javafx.scene.control.Tooltip now = after.get(e.getKey());
                    if (now == null) {
                        // (A node kept on the page that has no tooltip now lost the one it had: Kept takes the tooltip off a kept node its draw does not tip.)
                        if (still.contains(e.getKey())) lost++;
                        continue;
                    }
                    both++;
                    if (now == e.getValue()) same++;
                }
                return new int[]{before.size(), both, same, lost};
            });
            int[] sum = perScreen.computeIfAbsent(w.screen(), k -> new int[4]);
            for (int i = 0; i < 4; i++) sum[i] += c[i];
            System.out.printf("  %s: %d tooltips, %d of them on a node that has one after a month's redraw, %d the same Tooltip, %d on a node kept without one%n", w.name(), c[0], c[1], c[2], c[3]);
            check(w.name() + ": none is lost from a node the page keeps", c[3] == 0);
            check(w.name() + ": every tooltip a node had and still has is the same Tooltip after a month's kept redraw", c[1] == c[2]);
        }
        for (java.util.Map.Entry<String, int[]> e : perScreen.entrySet()) {
            check("the " + e.getKey() + " pages carry tooltips that a month leaves on their nodes, to be kept (" + e.getValue()[1] + ")", e.getValue()[1] > 0);
        }
    }

    /** Sections 69 to 80: Government, Trade & the World and Policy kept (81, their cost, is KeptTimingCheck's since FS4). */
    static void screensKP6(Game g, KeptBench bench) throws Exception {
        System.out.printf("%n=== Government, Trade & the World and Policy (KP6): a city at month %d ===%n", g.getMonth());
        long t = System.nanoTime();
        int c = checks;
        kp6Government(g, bench);
        t = tookWith("the Government tab (69 to 71)", t, c);
        c = checks;
        kp6Trade(g, bench);
        t = tookWith("the Trade tab (72 to 74)", t, c);
        c = checks;
        kp6Policy(g, bench);
        t = tookWith("the Policy tab (75 to 77)", t, c);
        c = checks;
        kp6Controls(g, bench);
        t = tookWith("the controls (78)", t, c);
        c = checks;
        kp6CountUp(g, bench);
        t = tookWith("the count-up (79)", t, c);
        c = checks;
        kp6Hover(g, bench);
        kp6Tips(g, bench);
        t = tookWith("the hover and the tooltips (80)", t, c);
        // What the sections put in the city is taken out: the zones.
        fx(() -> {
            for (String s : bench.policyZoned()) bench.policyUnzone(s);
            return null;
        });
    }

    /* =====================================================================
       POLICY > RESEARCH'S OVERVIEW AND FUNDING (R3b, slice B), sections 99 to 101: the two pages, the hub's Research card, the schools' research posts on
       Services, the research line on Government's Spending list and the wage floor's payroll, each kept over last month's nodes against a page built new
       ===================================================================== */

    /**
     * The city of sections 99 to 101: ResearchViewCheck.fundedTown() - a 1900 city with two Universities, an Institute of technology and a Medical school,
     * and grants in engineering, medicine and business that bought posts - with a prize on medicine, played two
     * months on so that the posts and the month's bill are in its books.
     */
    static Game researchFundingTown() throws Exception {
        Game town = ResearchViewCheck.fundedTown();
        town.getResearch().setPrize(ResearchCatalog.Field.MEDICINE, 200 * Research.postCost(ResearchCatalog.Field.MEDICINE, town.getPopulationManager().getWagesPerType().clone()));
        ResearchViewCheck.play(town, 2);
        return town;
    }

    /** A city founded the default way with a University and a grant in engineering that bought posts (ResearchViewCheck's section 15 city), played three months. */
    static Game researchDefaultTown() throws Exception {
        ResearchViewCheck.ensureQuiet();
        Game d = FittingCheck.village("kept-research-default", Founding.defaults(), false, false);
        ResearchViewCheck.quietly(() -> {
            d.buildStack(ResearchViewCheck.template(d, "University"), 1, true);
            MaterialsCheck.handWorkers(d);
        });
        d.getResearch().setGrant(ResearchCatalog.Field.ENGINEERING,
                8.5 * Research.postCost(ResearchCatalog.Field.ENGINEERING, d.getPopulationManager().getWagesPerType().clone()));
        ResearchViewCheck.play(d, 3);
        return d;
    }


    /** A Funding card made by hand: the read that ResearchScreen.sayWords() chooses a sentence from. */
    static ResearchView.Card syntheticCard(boolean researching, int room, int inReach, double idle, double total, boolean grantMoved, int postsAfter, boolean prizeMoved,
                                           double prize, double threshold, int labsNow, int labsAfter) {
        ResearchCatalog.Field f = ResearchCatalog.Field.LAW;
        ResearchView.FieldReach reach = new ResearchView.FieldReach(f, total, 0, idle, inReach, List.of(), 0, 0, List.of());
        ResearchView.Funding fu = new ResearchView.Funding(f, 0, 0, 0, 0, room, 1, room, 0, 0, 0, 0, labsNow, 0, threshold);
        return new ResearchView.Card(f, reach, fu, null, researching, 0, prize, grantMoved, prizeMoved, room, total, total, 0, postsAfter, 0, 0, labsNow, labsAfter, 0, 0, 0, 0,
                0.3, 0.3, 0.3, 0.3);
    }

    /**
     * The sentence under a Funding card for every case the model's reads can make, in the order the screen chooses among them: a city founded the default way;
     * no school; nothing in reach; a prize that brings labs; one under a lab's threshold; the room full; researchers with nothing to work on; a grant that
     * buys posts; and the card as it stands.
     */
    static void sayCases() throws Exception {
        String[][] cases = {
            {"a city founded the default way", KeptBench.researchSay(syntheticCard(false, 10, 2, 0, 10, false, 0, false, 0, Double.NaN, 0, 0)), "Every discovery is known from the start"},
            {"no school hosting the field", KeptBench.researchSay(syntheticCard(true, 0, 2, 0, 10, true, 5, false, 0, Double.NaN, 0, 0)), "No school here hosts law research"},
            {"nothing in reach (before a lab, before the room)", KeptBench.researchSay(syntheticCard(true, 10, 0, 0, 10, true, 10, true, 50, 9, 0, 2)), "Nothing in law is in reach"},
            {"a prize that brings labs", KeptBench.researchSay(syntheticCard(true, 10, 2, 0, 10, false, 0, true, 50, 9, 0, 2)), "labs can pay their posts on the cheapest problem they can finish before the world: 2 labs of "
                    + Research.LAB_POSTS + " posts"},
            {"a prize under a lab's threshold", KeptBench.researchSay(syntheticCard(true, 10, 2, 0, 10, false, 0, true, 5, 9, 0, 0)), "is under what a lab needs here"},
            {"a prize with no threshold to be under", KeptBench.researchSay(syntheticCard(true, 10, 2, 0, 10, false, 0, true, 5, Double.NaN, 0, 0)), "2 problems are in reach of 10 researchers"},
            {"the room full", KeptBench.researchSay(syntheticCard(true, 10, 2, 0, 10, true, 10, false, 0, 9, 0, 0)), "The room is full"},
            {"researchers with nothing to work on (before a grant's)", KeptBench.researchSay(syntheticCard(true, 10, 2, 4, 10, true, 7, false, 0, 9, 0, 0)), "4 of 10 researchers have no problem to work on"},
            {"a grant that buys posts", KeptBench.researchSay(syntheticCard(true, 10, 2, 0, 10, true, 7, false, 0, 9, 0, 0)), "7 posts give a 30% chance of a find here before the world over ten years."},
            {"one post", KeptBench.researchSay(syntheticCard(true, 10, 2, 0, 10, true, 1, false, 0, 9, 0, 0)), "1 post gives a 30% chance"},
            {"the card as it stands", KeptBench.researchSay(syntheticCard(true, 10, 1, 0, 1, false, 0, false, 0, 9, 0, 0)), "1 problem is in reach of 1 researcher: 30% chance of a find here first in ten years."},
        };
        for (String[] c : cases) {
            check("the sentence for " + c[0] + " says \"" + c[2] + "\"", c[1].contains(c[2]), c[1]);
        }
    }
    /** A field as the screens read it: "Engineering". */
    static String fieldWord(ResearchCatalog.Field f) {
        String n = f.name();
        return n.charAt(0) + n.substring(1).toLowerCase(java.util.Locale.ROOT);
    }

    /** "412 researchers", "1 researcher". */
    static String researchersWord(double n) {
        return Math.round(n) == 1 ? "1 researcher" : Money.people(n) + " researchers";
    }

    /** The page home, a hand on it, drawn and laid out: its signature. */
    static List<String> shownWith(KeptBench bench, KeptBench.Page page, Hand hand) throws Exception {
        return fx(() -> {
            bench.home(page);
            if (hand != null) hand.on(bench);
            bench.drawKept(page);
            bench.passes();
            bench.settle();
            return bench.signature();
        });
    }

    /**
     * A page, after a hand on it, kept over last month's nodes for `months` months: the signature equal to a page built new at each, and nine in ten of its
     * nodes handed back on average (the share section 96 holds a page to).
     */
    static void monthsAgainstNew(Game town, KeptBench bench, KeptBench.Page page, String what, int months, Hand hand) throws Exception {
        fx(() -> {
            bench.home(page);
            if (hand != null) hand.on(bench);
            bench.drawKept(page);
            bench.passes();
            return null;
        });
        String first = null;
        double handed = 0;
        for (int m = 0; m < months; m++) {
            Object[] r = fx(() -> {
                month(town);
                bench.drawKept(page);
                int[] counts = bench.counts(page);
                return new Object[]{againstNew(bench, page), counts[1] / (double) Math.max(1, counts[0] + counts[1])};
            });
            if (r[0] != null && first == null) first = "month " + town.getMonth() + ", " + r[0];
            handed += (double) r[1];
        }
        if (first != null) System.out.println("  first difference: " + first);
        check(what + ": the kept page's signature equals the new page's for " + months + " months", first == null);
        System.out.printf("  %d months: %.1f%% of the page's nodes handed back a month on average%n", months, handed / months * 100);
        check(what + ": each month hands back nine in ten of the nodes, or more", handed / months >= HANDED_BACK);
    }

    /** A real founding before the catalogue opens business in month 18 and medicine in month 66. */
    static void researchFundingNoReach() throws Exception {
        Currency writing = Currency.writing();
        double factor = PriceLevel.FACTOR;
        try {
            Game town = fx(() -> {
                ResearchViewCheck.ensureQuiet();
                Game early = ResearchViewCheck.foundedVillage("kept-research-no-reach");
                ResearchViewCheck.quietly(() -> {
                    early.buildStack(ResearchViewCheck.template(early, "University"), 2, true);
                    early.buildStack(ResearchViewCheck.template(early, "Institute of Technology"), 1, true);
                    early.buildStack(ResearchViewCheck.template(early, "Medical School"), 1, true);
                    MaterialsCheck.handWorkers(early);
                });
                return early;
            });
            KeptBench bench = fx(() -> new KeptBench(town));
            KeptBench.Page page = fx(() -> {
                bench.clock(false, null);
                bench.speed(0);
                return bench.policy("Policy, Research's page before the first month", "Research", "Research");
            });
            ResearchView.Overview ov = fx(() -> ResearchView.overview(town));
            ResearchPreview.Result asIs = fx(() -> ResearchView.preview(town, ResearchView.Staged.none()));
            List<String> sig = shownWith(bench, page, null);
            List<ResearchView.SchoolRow> schools = ResearchView.schoolRows(town);
            // ...and the founding faculty's own row last (EDU2; no building of theirs stands, its kind is NONE).
            boolean supported = schools.size() == 4
                    && schools.get(3).kind() == EducationType.NONE && schools.get(3).name().equals(ResearchView.FOUNDING_FACULTY)
                    && schools.get(0).kind() == EducationType.UNIVERSITY && schools.get(0).count() == 2
                    && schools.get(1).kind() == EducationType.MEDICAL && schools.get(1).count() == 1
                    && schools.get(2).kind() == EducationType.ENGINEERING && schools.get(2).count() == 1;
            check("fixture: the actual standing schools are two Universities, one Medical School and one Institute of Technology, and the founding faculty's row", supported, schools.toString());
            boolean caused = supported && town.getMonth() == 1 && town.foundedUnfitted();
            boolean reads = true;
            String facts = "month=" + town.getMonth();
            for (ResearchView.FieldReach row : ov.fields()) {
                ResearchCatalog.Field f = row.field();
                ResearchView.Card card = ResearchView.card(town, f, ResearchView.Staged.none(), row, asIs, asIs);
                List<String> open = town.getResearch().openProblems(f, town.getMonth()).stream().map(e -> e.code()).toList();
                facts += "; " + f + " researching=" + card.researching() + " room=" + card.roomPosts() + " open=" + open;
                caused &= card.researching() && card.roomPosts() > 0 && row.inReach() == open.size()
                        && (f == ResearchCatalog.Field.ENGINEERING ? !open.isEmpty() : open.isEmpty());
                // (UX23: a card a field says its problems in reach, each by name, and how many; the sentence a card ended in went with the Funding page.)
                reads &= has(sig, label(fieldWord(f))) && has(sig, label(row.inReach() > 0 ? row.inReach() + " in reach" : "none in reach"));
                for (ResearchCatalog.Entry e : town.getResearch().openProblems(f, town.getMonth())) reads &= has(sig, label(e.name()));
            }
            check("fixture: real month-one schools have room in every field, engineering open and medicine/business/law waiting (" + facts + ")", caused);
            check("the early page draws a card a field from the real model's reads: its name, how many problems are in reach and each one named", reads, facts);
            List<String> lines = fx(bench::researchLeverLines);
            check("...and the prize and grant lines of engineering alone, whose problems are in reach (medicine, business and law wait on ideas nobody has, and set no lever)",
                    lines.equals(List.of(KeptBench.researchPrizeKey(ResearchCatalog.Field.ENGINEERING), KeptBench.researchGrantKey(ResearchCatalog.Field.ENGINEERING)))
                            && ov.fields().get(0).inReach() > 0, lines.toString());
            String difference = fx(() -> againstNew(bench, page));
            check("the early page on the kept page equals a page built new", difference == null, difference);
        } finally {
            Currency.use(writing);
        }
        check("the early Funding fixture leaves the formatters' money and PriceLevel.FACTOR unchanged",
                Currency.writing() == writing && Double.doubleToLongBits(PriceLevel.FACTOR) == Double.doubleToLongBits(factor));
    }

    /** Sections 99-101 (R3b, UX23): Research's one page in default and funded 1900 cities equal fresh; model reads, staged/held/applied dials are checked. */
    static void researchFunding(Game g, KeptBench defaultBench) throws Exception {
        System.out.printf("%n=== Policy > Research's one page (R3b, UX23): the default city at month %d, and a city founded the 1900 way with schools, grants and a lab ===%n", g.getMonth());
        long t = System.nanoTime();
        int c = checks;
        researchDefaultWay(g, defaultBench);
        t = tookWith("a city founded the default way (99)", t, c);
        c = checks;
        // WHY (R3b): the shared town reaches month 130 here; its original aging windows remain below.
        researchFundingNoReach();
        Game town = fx(KeptCheck::researchFundingTown);
        KeptBench bench = fx(() -> new KeptBench(town));
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        researchOverview(town, bench);
        t = tookWith("the figures and the hub's Research card (99)", t, c);
        c = checks;
        researchFundingPage(town, bench);
        t = tookWith("the field cards' dials (100)", t, c);
        c = checks;
        researchSchoolsAndBooks(town, bench);
        tookWith("the schools' posts, the spending list and the wage floor (101)", t, c);
    }

    /** Section 99, the first part: in a city founded the default way (UX23: the Overview and Funding are the one Research page). */
    static void researchDefaultWay(Game g, KeptBench defaultBench) throws Exception {
        System.out.println("\n--- 99: in a city founded the default way the Research page is one quiet card, with no field's card and no dial, and the hub has a Research card ---");
        ResearchView.Overview ov = fx(() -> ResearchView.overview(g));
        String firstPage = null;
        for (String[] p : KeptBench.policyPages()) {
            if ("Research".equals(p[0]) && firstPage == null) firstPage = p[1];
        }
        check("the Research area's first page is its one page, where a door to the area lands (" + firstPage + ")", "Research".equals(firstPage));
        fx(() -> {
            defaultBench.policyPick("Research", null);
            return null;
        });
        check("...and a door to the area (Policy's open(area, null)) lands on it: " + fx(defaultBench::policyWhere), "Research/Research".equals(fx(defaultBench::policyWhere)));

        KeptBench.Page research = fx(() -> defaultBench.policy("Policy, Research in a default city", "Research", "Research"));
        List<String> quiet = shownWith(defaultBench, research, null);
        int dials = fx(() -> defaultBench.policySliders().size());
        check("the page is the one card that says there is nothing to research (" + ResearchView.knownAtFounding(g) + " known at the founding), without a field's card",
                has(quiet, label("NOTHING TO RESEARCH")) && has(quiet, label("Every discovery is known from the start: nothing is in reach, nothing is found here."))
                        && !has(quiet, label("WHAT COULD BE FOUND HERE")) && !has(quiet, label("WHAT THE CITY KNOWS")));
        // (UX23: a field draws its grant and its prize where a problem is in reach or a lever is set, so a default city's page has no dial and no sentence a card.)
        check("...saying a grant still buys posts with nothing for them to work on, and drawing no grant or prize dial (" + dials + " sliders) and no tray with nothing staged",
                has(quiet, label("A grant still buys posts, with nothing for them to work on.")) && dials == 0 && fx(() -> defaultBench.policyTray()) == null);

        // A city founded the default way with a University and a grant that bought posts: the page says what the posts are doing, and keeps the grant's line where it
        // can be taken back and a grant staged against.
        Game d = fx(KeptCheck::researchDefaultTown);
        KeptBench dBench = fx(() -> new KeptBench(d));
        fx(() -> {
            dBench.clock(false, null);
            dBench.speed(0);
            return null;
        });
        ResearchCatalog.Field eng = ResearchCatalog.Field.ENGINEERING;
        ResearchView.Overview dov = fx(() -> ResearchView.overview(d));
        check("fixture: founded the default way, with a University, a grant that bought posts, researchers holding them and every one of them idle (" + Money.people(dov.researchers()) + ")",
                !d.foundedUnfitted() && dov.researchers() > 0 && dov.idle() == dov.researchers() && dov.inReach() == 0 && dov.researchBill() > 0);
        KeptBench.Page dResearch = fx(() -> dBench.policy("Policy, Research in a default city with a grant", "Research", "Research"));
        List<String> posts = shownWith(dBench, dResearch, null);
        check("fixture: ...and the posts the grant bought (" + dov.posts() + ")", dov.posts() > 0);
        check("the page, with a grant set, says what its posts are doing: " + Money.people(dov.researchers()) + " researchers, " + dov.posts() + " posts, " + Money.people(dov.idle()) + " of them idle, " + Money.money(dov.researchBill()) + " a month",
                has(posts, label("NOTHING TO RESEARCH")) && has(posts, label(researchersWord(dov.researchers()) + " at work, " + Money.people(dov.idle()) + " idle · the " + dov.posts()
                        + (dov.posts() == 1 ? " post costs " : " posts cost ") + Money.money(dov.researchBill()) + " a month")));
        check("...and keeps the grant where it can be taken back: the field's card and its grant line", has(posts, label("WHAT COULD BE FOUND HERE")) && has(posts, label("Grant, a month")));
        // The played city's researchers are the founding faculty (EDU2), with no grant's post, and it says so; the city with no researcher is founded without them.
        check("...the played city's researchers are the founding faculty (" + Money.people(ov.researchers()) + "), said to be the schools' own staff at no cost, and no post a grant bought",
                ov.researchers() > 0 && ov.posts() == 0 && has(quiet, label(researchersWord(ov.researchers()) + " at work, " + Money.people(ov.idle()) + " idle · the schools' own staff, at no cost"))
                        && !has(quiet, " posts cost ") && !has(quiet, " post costs "));
        Game bare = fx(() -> {
            ResearchViewCheck.ensureQuiet();
            Game t = FittingCheck.village("kept-research-bare", Founding.defaults(), false, false);
            t.getBuildingManager().setFoundingSchools(FoundingSchools.NONE);
            ResearchViewCheck.play(t, 1);
            return t;
        });
        KeptBench bareBench = fx(() -> new KeptBench(bare));
        fx(() -> {
            bareBench.clock(false, null);
            bareBench.speed(0);
            return null;
        });
        KeptBench.Page barePage = fx(() -> bareBench.policy("Policy, Research in a city with no researcher", "Research", "Research"));
        List<String> none = shownWith(bareBench, barePage, null);
        double bareResearchers = fx(() -> ResearchView.overview(bare)).researchers();
        check("...and with no researcher (a city founded without the founding faculty, " + Money.people(bareResearchers) + ") there is no such line",
                bareResearchers == 0 && has(none, label("NOTHING TO RESEARCH")) && !has(none, " posts cost ") && !has(none, " post costs ") && !has(none, "the schools' own staff"));
        nothingSet(dBench, dResearch, "Policy, Research in a default city with a grant set");

        // A grant staged: the tray, the chip and the dial follow it, and the posts it buys are the model's.
        ResearchView.Funding dfu = fx(() -> ResearchView.funding(d, eng));
        double staged = (dfu.grantPosts() + 3) * dfu.postCost();
        Object[] r = fx(() -> {
            dBench.home(dResearch);
            dBench.policyStage(KeptBench.researchGrantKey(eng), staged);
            dBench.drawKept(dResearch);
            dBench.passes();
            dBench.settle();
            javafx.scene.control.Slider s = dBench.researchSlider(KeptBench.researchGrantKey(eng));
            Object[] out = {dBench.signature(), dBench.policyTray() != null, dBench.policyTrayWords(), dBench.policyArrows(), againstNew(dBench, dResearch),
                    s == null ? null : new double[]{s.getValue(), s.getBlockIncrement()}};
            dBench.policyDrop();
            return out;
        });
        @SuppressWarnings("unchecked") List<String> sig = (List<String>) r[0];
        @SuppressWarnings("unchecked") List<String> chips = (List<String>) r[2];
        double[] dialAt = (double[]) r[5];
        ResearchView.AtGrant at = ResearchView.atGrant(d, eng, staged);
        check("a grant staged on Engineering in a default city shows the tray with its chip (" + chips + ") and a budget that moves (" + r[3] + " arrows)", (boolean) r[1] && chips.size() == 1
                && chips.get(0).startsWith("Engineering grant ") && chips.get(0).contains(" → ") && (int) r[3] > 0);
        check("...the posts it buys, as the model counts them (" + at.grantPosts() + " of " + dfu.roomPosts() + "; " + dfu.grantPosts() + " now), the dial at the grant staged, the page equal to a page built new",
                at.grantPosts() > dfu.grantPosts() && dialAt != null && Math.abs(dialAt[0] - staged) <= dialAt[1] + 1e-9 && r[4] == null);
        if (r[4] != null) System.out.println("  " + r[4]);
        check("...and its prize line says there is nothing to find", has(sig, label("nothing to find: a prize is never paid")));
        nothingSet(dBench, dResearch, "Policy, Research in a default city with a school, a grant staged", b -> { b.policyStage(KeptBench.researchGrantKey(eng), staged); return null; });

        // R3b's gate review: the same town with its grant taken away. Its University's faculty still research, and the card must not say a grant bought posts.
        fx(() -> {
            d.getResearch().setGrant(eng, 0);
            ResearchViewCheck.play(d, 1);
            return null;
        });
        ResearchView.Overview fov = fx(() -> ResearchView.overview(d));
        check("fixture: the grant taken away, a month on: no post is held, and the faculty are still at research (" + Money.people(fov.researchers()) + ")",
                fov.posts() == 0 && fov.researchers() > 0 && d.getResearch().grant(eng) == 0);
        KeptBench.Page fResearch = fx(() -> dBench.policy("Policy, Research in a default city with no grant", "Research", "Research"));
        List<String> faculty = shownWith(dBench, fResearch, null);
        check("the page then says the researchers are the schools' own staff, and claims no post a grant bought and no cost",
                has(faculty, label(researchersWord(fov.researchers()) + " at work, " + Money.people(fov.idle()) + " idle · the schools' own staff, at no cost"))
                        && !has(faculty, " posts cost ") && !has(faculty, " post costs "));

        KeptBench.Page hub = fx(() -> defaultBench.policy("the Policy hub in a default city", null, null));
        List<String> hubSig = shownWith(defaultBench, hub, null);
        check("the hub has a Research card: its title, the researchers at work (" + researchersWord(ov.working()) + "), what was found and is in reach, and the month's bill",
                has(hubSig, label("Research")) && has(hubSig, label(Money.people(ov.working()))) && has(hubSig, label("at work"))
                        && has(hubSig, label(ov.foundHere() + " found here · " + ov.fromAbroad() + " from abroad · " + ResearchView.reachByFieldWords(ov.fields())))
                        && has(hubSig, label(ov.researchBill() > 0 ? Money.money(ov.researchBill()) + " a month" : "nothing spent")));
    }

    /** Section 99, the second part: the Research page's figures and field cards, and the hub's Research card, in the 1900 town (UX23: the Overview is the one Research page). */
    static void researchOverview(Game town, KeptBench bench) throws Exception {
        System.out.println("\n--- 99: the Research page in a city founded the 1900 way, kept: three figures and a card a field ---");
        KeptBench.Page page = fx(() -> bench.policy("Policy, Research's page", "Research", "Research"));
        pageKeptCaused(town, bench, page, 99);
        nothingSet(bench, page, "Policy, Research in the town (its figures and a card a field)");
        arrive(bench, page);
        pageShows(town, bench, page, 99);

        ResearchView.Overview ov = fx(() -> ResearchView.overview(town));
        List<String> sig = shownWith(bench, page, null);
        check("fixture: the town has researchers at work, a bill, and problems in reach in some field and none in others",
                ov.working() > 0 && ov.researchBill() > 0 && ov.inReach() > 0 && ov.fields().stream().anyMatch(f -> f.inReach() == 0),
                ov.working() + " at work, bill " + ov.researchBill() + ", " + ov.inReach() + " in reach");
        // The three figures. (UX23: the idle and the researchers to each 1,000 workers, the doors to Funding and Found and a row a kind of school went with the
        // Overview; the schools' research posts are Services > Education's, section 101.)
        check("IN REACH is the problems open (" + ov.inReach() + ")",
                has(sig, label("IN REACH")) && has(sig, label(String.valueOf(ov.inReach()))) && has(sig, label(ov.inReach() == 1 ? "problem" : "problems")));
        check("AT WORK ON THEM is the people at work on a problem (" + Money.people(ov.working()) + "), the researchers' word and the research bill (" + Money.money(ov.researchBill()) + " a month)",
                has(sig, label("AT WORK ON THEM")) && has(sig, label(Money.people(ov.working())))
                        && has(sig, label((Math.round(ov.working()) == 1 ? "researcher" : "researchers") + " · " + Money.money(ov.researchBill()) + " a month")));
        check("FOUND HERE is the finds (" + ov.foundHere() + ") with those from abroad (" + ov.fromAbroad() + ")",
                has(sig, label("FOUND HERE")) && has(sig, label(String.valueOf(ov.foundHere()))) && has(sig, label(ov.fromAbroad() + " from abroad")));

        // What reshapes the page: the hub and another area and back, and a month on either side.
        List<Choice> choices = new ArrayList<>();
        choices.add(choice("the hub", policyOn(null, null)));
        choices.add(policyPage("Research", "Research"));
        choices.add(policyPage("Taxes", "Everything"));
        choices.add(policyPage("Research", "Research"));
        pageReshapedCaused(town, bench, page, 99, choices);

        // The hub's Research card.
        KeptBench.Page hub = fx(() -> bench.policy("the Policy hub in the research town", null, null));
        List<String> hubSig = shownWith(bench, hub, null);
        ResearchView.Overview now = fx(() -> ResearchView.overview(town));
        check("the hub's Research card: its title, " + Money.people(now.working()) + " at work, what was found and is in reach, and the month's bill",
                has(hubSig, label("Research")) && has(hubSig, label(Money.people(now.working()))) && has(hubSig, label("at work"))
                        && has(hubSig, label(now.foundHere() + " found here · " + now.fromAbroad() + " from abroad · " + ResearchView.reachByFieldWords(now.fields())))
                        && has(hubSig, label(now.researchBill() > 0 ? Money.money(now.researchBill()) + " a month" : "nothing spent")));
        boolean clicked = fx(() -> bench.policyDoorClick("Research"));
        check("...a door: a press on the card opens the Research area on its one page (" + fx(bench::policyWhere) + ")", clicked && "Research/Research".equals(fx(bench::policyWhere)));
        nothingSet(bench, hub, "the Policy hub in the research town (its Research card)");
        monthsAgainstNew(town, bench, hub, "the Policy hub in the research town", R5_MONTHS, null);
    }

    /** Section 100: the field cards' grant and prize dials in the 1900 town (UX23: the Funding page is the Research page's field cards). */
    static void researchFundingPage(Game town, KeptBench bench) throws Exception {
        System.out.println("\n--- 100: the field cards' grant and prize dials, kept: a grant and a prize staged through Policy's set and tray ---");
        KeptBench.Page page = fx(() -> bench.policy("Policy, Research's field cards", "Research", "Research"));
        pageKeptCaused(town, bench, page, 100);
        nothingSet(bench, page, "Policy, Research in the town (its field cards, their dials and lines)");
        arrive(bench, page);
        pageShows(town, bench, page, 100);

        ResearchCatalog.Field eng = ResearchCatalog.Field.ENGINEERING, med = ResearchCatalog.Field.MEDICINE;
        ResearchView.Overview ov = fx(() -> ResearchView.overview(town));
        ResearchPreview.Result asIs = fx(() -> ResearchView.preview(town, ResearchView.Staged.none()));
        List<String> sig = shownWith(bench, page, null);
        // A field draws its prize and its grant (a line each, a dial each, the prize first) where a problem is in reach or one of them is set.
        List<String> wanted = new ArrayList<>();
        for (ResearchView.FieldReach row : ov.fields()) {
            if (KeptBench.researchDrawsLevers(row, ResearchView.funding(town, row.field()))) {
                wanted.add(KeptBench.researchPrizeKey(row.field()));
                wanted.add(KeptBench.researchGrantKey(row.field()));
            }
        }
        List<String> lines = fx(bench::researchLeverLines);
        int sliders = fx(() -> bench.policySliders().size());
        check("a prize and a grant line, a dial each, on each field with a problem in reach or a lever set (" + sliders + " sliders for " + wanted.size() / 2 + " fields), and no tray with nothing staged",
                !wanted.isEmpty() && lines.equals(wanted) && sliders == wanted.size() && fx(() -> bench.policyTray()) == null, lines + " against " + wanted);
        boolean cards = true;
        String off = "";
        for (ResearchView.FieldReach row : ov.fields()) {
            ResearchCatalog.Field f = row.field();
            ResearchView.Funding fu = ResearchView.funding(town, f);
            boolean ok = has(sig, label(fieldWord(f))) && has(sig, label(row.schoolsWords() + " · " + KeptBench.researchFindsWords(row)))
                    && has(sig, label(row.inReach() > 0 ? row.inReach() + " in reach" : "none in reach"));
            for (ResearchCatalog.Entry e : town.getResearch().openProblems(f, town.getMonth())) ok &= has(sig, label(e.name()));
            if (KeptBench.researchDrawsLevers(row, fu)) {
                ok &= has(sig, label("Prize, a find")) && has(sig, label("Grant, a month"))
                        && has(sig, label(fu.roomPosts() > 0 ? KeptBench.researchGrantSub(fu) : "a grant buys nothing until a school hosts the field"))
                        && (Double.isNaN(fu.labThreshold()) ? has(sig, label(KeptBench.researchPrizeSub(fu, true))) : has(sig, "labs come at " + Money.money(fu.labThreshold())));
            }
            if (!ok) off += f + "; ";
            cards &= ok;
        }
        check("each field's card shows its name, its schools and finds, how many problems are in reach and each one named, and, where it draws its levers, the room and what a post costs under the grant and where labs come under the prize - the model's reads",
                cards, off);
        ResearchView.Funding engFu = ResearchView.funding(town, eng);
        double medPrize = town.getResearch().prize(med);
        double[] medAt = fx(() -> {
            javafx.scene.control.Slider s = bench.researchSlider(KeptBench.researchPrizeKey(med));
            return s == null ? null : new double[]{s.getValue(), s.getBlockIncrement()};
        });
        check("medicine's prize in force (" + Money.money(medPrize) + ") is where its dial stands", medAt != null && Math.abs(medAt[0] - medPrize) <= medAt[1] + 1e-9);

        // The dials staged: the tray and its budget, and where the dial stands.
        double cost = engFu.postCost();
        int posts = engFu.grantPosts();
        // Three posts up is staged in the middle of the third post (RES3c, 2026-11-26): Research.posts() floors grant / cost, so a grant of
        // exactly (posts + 3) * cost sits on the floor's edge, and at RES3's wages the quotient's last bit read 13 posts for 14.
        double more = (posts + 3.5) * cost, past = engFu.grantToFillRoom() + 3 * cost, lowPrize = engFu.labThreshold() / 2;
        check("fixture: engineering has a threshold for a lab (" + engFu.labThreshold() + ") and room for more posts than it has (" + posts + " of " + engFu.roomPosts() + ")",
                engFu.labThreshold() > 0 && engFu.roomPosts() > posts + 3);
        Hand stageMore = b -> { b.policyStage(KeptBench.researchGrantKey(eng), more); return null; };
        Hand stagePast = b -> { b.policyStage(KeptBench.researchGrantKey(eng), past); return null; };
        Hand stageLow = b -> { b.policyStage(KeptBench.researchPrizeKey(eng), lowPrize); return null; };
        Hand stageBoth = b -> {
            b.policyStage(KeptBench.researchGrantKey(eng), more);
            b.policyStage(KeptBench.researchPrizeKey(med), 50 * cost * 12);
            return null;
        };
        Hand discard = b -> { b.policyDrop(); return null; };

        ResearchView.Staged s1 = ResearchView.Staged.none().withGrant(eng, more);
        ResearchView.Card c1 = ResearchView.card(town, eng, s1, ov.fields().get(0), asIs, ResearchView.preview(town, s1));
        Object[] one = fx(() -> {
            bench.home(page);
            stageMore.on(bench);
            bench.drawKept(page);
            bench.passes();
            bench.settle();
            javafx.scene.control.Slider s = bench.researchSlider(KeptBench.researchGrantKey(eng));
            return new Object[]{bench.signature(), bench.policyTray() != null, bench.policyTrayWords(), bench.policyArrows(), againstNew(bench, page),
                    s == null ? null : new double[]{s.getValue(), s.getBlockIncrement()}};
        });
        @SuppressWarnings("unchecked") List<String> sigOne = (List<String>) one[0];
        @SuppressWarnings("unchecked") List<String> chips = (List<String>) one[2];
        double[] oneAt = (double[]) one[5];
        check("a grant staged three posts up on engineering: the tray with its chip (\"" + chips + "\"), and THE BUDGET beside it", (boolean) one[1] && chips.size() == 1
                && chips.get(0).equals("Engineering grant " + Money.money(engFu.grant()) + " → " + Money.money(more)) && has(sigOne, "THE BUDGET, a month"));
        ResearchView.Budget budget = ResearchView.budget(town, s1);
        check("...THE BUDGET is the balance with the posts' bill (" + Money.signedTight(budget.before(), false) + " → " + Money.signedTight(budget.after(), false) + ")",
                has(sigOne, label(Money.signedTight(budget.before(), false))) && has(sigOne, label(Money.signedTight(budget.after(), false))) && budget.after() < budget.before());
        // (UX23: the card's rows of the posts of the room, the researchers, the bill and the preview went with the Funding page: the dial and the tray's budget move.)
        check("...the budget moves (" + one[3] + " arrows) and the dial stands at the staged grant, the model reading the posts of the room " + c1.grantPostsNow() + " → " + c1.grantPostsAfter(),
                (int) one[3] > 0 && oneAt != null && Math.abs(oneAt[0] - more) <= oneAt[1] + 1e-9 && c1.grantPostsAfter() == posts + 3);
        check("...the page equal to a page built new", one[4] == null);
        if (one[4] != null) System.out.println("  " + one[4]);

        List<String> pastSig = shownWith(bench, page, stagePast);
        ResearchView.Staged s2 = ResearchView.Staged.none().withGrant(eng, past);
        ResearchView.Card c2 = ResearchView.card(town, eng, s2, ov.fields().get(0), asIs, ResearchView.preview(town, s2));
        check("a grant past the room buys the room and no more (" + c2.grantPostsAfter() + " of " + c2.roomPosts() + "): the model reads the room full and part of the grant not spent, and the tray holds it with its budget",
                c2.roomFull() && c2.unspends() && has(pastSig, "THE BUDGET, a month"));
        List<String> lowSig = shownWith(bench, page, stageLow);
        double[] lowAt = fx(() -> {
            javafx.scene.control.Slider s = bench.researchSlider(KeptBench.researchPrizeKey(eng));
            return s == null ? null : new double[]{s.getValue(), s.getBlockIncrement()};
        });
        ResearchView.Staged s3 = ResearchView.Staged.none().withPrize(eng, lowPrize);
        ResearchView.Card c3 = ResearchView.card(town, eng, s3, ov.fields().get(0), asIs, ResearchView.preview(town, s3));
        check("a prize under what a lab needs: the model reads it moved, the dial stands at it (" + Money.money(lowPrize) + ") and the mark \"labs come at " + Money.money(engFu.labThreshold()) + "\" stays on the dial",
                c3.prizeMoved() && lowAt != null && Math.abs(lowAt[0] - lowPrize) <= lowAt[1] + 1e-9 && has(lowSig, "labs come at " + Money.money(engFu.labThreshold())));

        // What reshapes the page: each stage, the discard, two dials at once, a month after each.
        pageReshapedCaused(town, bench, page, 100, List.of(
                choice("a grant staged up on engineering", stageMore),
                choice("...and discarded", discard),
                choice("a grant past the room", stagePast),
                choice("...and a prize under a lab's threshold", stageLow),
                choice("...and discarded", discard),
                choice("a grant on engineering and a prize on medicine at once", stageBoth),
                choice("...and discarded", discard),
                policyPage("Taxes", "Everything"),
                policyPage("Research", "Research")));

        // Applied through the tray's own path: the model has the grants, the decision log the grant, and the staged set is empty.
        double was = town.getResearch().grant(eng), prizeWas = town.getResearch().prize(med);
        int logged = town.getDecisions().entries().size();
        List<String> after = fx(() -> {
            bench.home(page);
            stageBoth.on(bench);
            bench.drawKept(page);
            bench.passes();
            bench.policyApplyStaged();
            bench.drawKept(page);
            bench.passes();
            return List.of(String.valueOf(bench.policyTray() == null), String.valueOf(bench.policyStaged().isEmpty()));
        });
        check("Apply all through the tray's own path sets the engineering grant (" + town.getResearch().grant(eng) + ") and the medicine prize (" + town.getResearch().prize(med) + ") in the model, empties the set and takes the tray down",
                town.getResearch().grant(eng) == more && town.getResearch().prize(med) == 50 * cost * 12 && after.equals(List.of("true", "true")));
        List<DecisionLog.Entry> entries = town.getDecisions().entries();
        String lastTwo = entries.size() >= 2 ? entries.get(entries.size() - 2).label() + " | " + entries.get(entries.size() - 1).label() : "";
        check("...each change logged as the promises are (" + lastTwo + ")", entries.size() == logged + 2 && lastTwo.contains("Engineering research grant to") && lastTwo.contains("Medicine research prize to")
                && entries.get(entries.size() - 1).kind().equals(DecisionLog.PROMISE));
        town.getResearch().setGrant(eng, was);
        town.getResearch().setPrize(med, prizeWas);

        // The player's hand: a grant dial and a prize dial pressed, dragged two steps and a month lands (the dial of each line, found by its key: the page draws a field's prize
        // before its grant, and a field's lines only where it has a problem in reach or a lever set; no card of effects is drawn at the thumb any more).
        holdDial(town, bench, "Research's engineering grant", "Research", "Research", all -> bench.researchSlider(KeptBench.researchGrantKey(eng)),
                KeptBench.researchGrantKey(eng), true, false, null, null);
        holdDial(town, bench, "Research's medicine prize", "Research", "Research", all -> bench.researchSlider(KeptBench.researchPrizeKey(med)),
                KeptBench.researchPrizeKey(med), true, false, null, null);

        // The sentence for each case the reads choose among, on cards made by hand so that every case is caused (the town has only some of them).
        sayCases();

        // A lab standing, built last and read before another month can retire it (a lab with no prize and nothing to work on goes idle): its researchers at work.
        // (The treasury is in the red by now: the city is given the money to build it.)
        fx(() -> {
            town.setCashForTest(Math.max(0, town.getCash()) + 1e7);
            ResearchViewCheck.quietly(() -> {
                town.buildStack(ResearchViewCheck.template(town, "Engineering Research Lab"), 1, true);
                MaterialsCheck.handWorkers(town);
            });
            ResearchViewCheck.play(town, 1);
            return null;
        });
        ResearchView.Overview withLab = fx(() -> ResearchView.overview(town));
        ResearchView.Funding labFu = fx(() -> ResearchView.funding(town, eng));
        ResearchPreview.Result labAsIs = fx(() -> ResearchView.preview(town, ResearchView.Staged.none()));
        ResearchView.Card labCard = fx(() -> ResearchView.card(town, eng, ResearchView.Staged.none(), withLab.fields().get(0), labAsIs, labAsIs));
        List<String> labSig = shownWith(bench, page, null);
        check("an Engineering Research Lab standing (" + labFu.labsStanding() + ") has its researchers at work: " + Money.people(labCard.labResearchersNow()) + " in labs, 1 lab",
                labFu.labsStanding() == 1 && labCard.labsNow() == 1 && labCard.labResearchersNow() > 0);
        // (UX23: the card's "in Research Labs" row went; the lab's people are in the figure of those at work.)
        check("...and AT WORK ON THEM counts the field's and the lab's (" + Money.people(withLab.working()) + ")", has(labSig, label("AT WORK ON THEM")) && has(labSig, label(Money.people(withLab.working()))));
        nothingSet(bench, page, "Policy, Research in the town with a lab standing");
    }

    /** Section 101: the schools' research posts on Services, the research line on Government's Spending list, and the wage floor's payroll. */
    static void researchSchoolsAndBooks(Game town, KeptBench bench) throws Exception {
        System.out.println("\n--- 101: Services > Education's research posts, Government's Research line and payroll, and the wage floor: the research staff counted ---");
        // The schools.
        KeptBench.Page edu = fx(bench::services);
        Hand open = b -> { b.servicesOpen("Education", "Overview"); return null; };
        // RETIRED (UX20 H-K1): "each kind of school that hosts research has its research posts line" and "no other card has one" read Education's old
        // cards, which said "Research posts · ..." under each school; the redone Education (Overview, Schools, After school) names no research posts
        // (its posts are the ladder's and People > Work's, its schools' figure is openings for graduates). Listed in target/ux20/H-K1-moved.md.
        nothingSet(bench, edu, "Services, Education in the town (the Overview)", open);
        monthsAgainstNew(town, bench, edu, "Services, Education in the town", R5_MONTHS, open);

        // Government: the Research line.
        NationalAccounts na = town.getEconomyManager().getNationalAccounts();
        EconomyManager em = town.getEconomyManager();
        KeptBench.Page spending = fx(() -> bench.government("the Government Spending page in the town", "Spending"));
        List<String> names = KeptBench.governmentSpendingNames();
        List<Double> amounts = fx(bench::governmentSpendingAmounts);
        double sum = 0;
        for (double a : amounts) sum += a;
        check("fixture: the research bill is above nothing and is in the accounts' total expenses (" + na.getResearchSpending() + " of " + na.getTotalExpenses() + ")",
                na.getResearchSpending() > 0 && na.getResearchSpending() == em.getResearchBill());
        // HL2: "Fees nobody paid" follows it now, so the line is found by its name, not as the last.
        int researchAt = names.indexOf("Research");
        check("the Spending list has a Research line (" + (researchAt + 1) + " of " + names.size() + "), and the lines still add up to the total paid out (" + sum + " of " + na.getTotalExpenses() + ")",
                researchAt >= 0 && amounts.size() == names.size() && amounts.get(researchAt) == na.getResearchSpending()
                        && Math.abs(sum - na.getTotalExpenses()) <= 1e-6 * Math.max(1, Math.abs(sum)));
        List<String> spendSig = shownWith(bench, spending, null);
        check("...the page names it with the accounts' figure (" + Money.money(na.getResearchSpending()) + "), and its door is Policy > Research > Funding",
                has(spendSig, label("Research")) && has(spendSig, label(Money.money(na.getResearchSpending()))) && java.util.Arrays.equals(KeptBench.governmentPlace("Research"), new String[] {"Research", "Funding"}));
        // (UX23: the door keeps the name it had, Funding; Policy lands it on the area's one page.)
        String[] door = KeptBench.governmentPlace("Research");
        String[] landing = KeptBench.policyHomeOf(door[0], door[1]);
        boolean known = false;
        for (String[] p : KeptBench.policyPages()) known |= p[0].equals(landing[0]) && p[1].equals(landing[1]);
        check("...Policy lands that door on its one Research page (" + landing[0] + "/" + landing[1] + "), a page that Policy has", known);
        // ...the labs' prizes are struck in Subsidies (Game.strikeGovernmentBooks(), R4 ★5), so they are in the total and no row stands under it for them.
        check("the prizes paid to the labs are in the Subsidies line, as the books strike them (" + na.getSubsidies() + " = " + town.getTotalSubsidyPaid() + " + "
                        + town.getPrizePaid() + "), and no row under the total names them",
                Math.abs(na.getSubsidies() - (town.getTotalSubsidyPaid() + town.getPrizePaid())) <= 1e-6 * Math.max(1, Math.abs(na.getSubsidies()))
                        && !has(spendSig, label("Research prizes to the labs")));
        Hand line = b -> { b.governmentLine("Spending", "Research", true); return null; };
        List<String> openSig = shownWith(bench, spending, line);
        check("the Research line opened shows who is paid: the posts' pay (" + Money.money(em.getResearchPayroll()) + ") and the laboratories' other costs (" + Money.money(em.getResearchCosts()) + ")",
                has(openSig, label("The posts' pay")) && has(openSig, label("The laboratories' other costs")) && em.getResearchCosts() >= 0 && em.getResearchPayroll() > 0);
        nothingSet(bench, spending, "Government, Spending in the town with the Research line opened", line);
        nothingSet(bench, spending, "Government, Spending in the town");
        monthsAgainstNew(town, bench, spending, "Government, Spending with the Research line open", R5_MONTHS, line);

        // Government's payroll, and the wage floor's.
        double payroll = PolicyPreview.cityPayroll(town);
        check("the city's own payroll is the care, the schools and the research posts (" + Money.money(payroll) + ")",
                Math.abs(payroll - (town.getEducation().getPayroll() + town.getHealthcare().getPayroll() + em.getResearchPayroll())) <= 1e-9 && em.getResearchPayroll() > 0);
        KeptBench.Page overview = fx(bench::government);
        List<String> govSig = shownWith(bench, overview, null);
        check("Government's AGAINST THE ECONOMY names the research staff with the payroll (" + Money.money(payroll) + " a month)",
                has(govSig, "tip{Care, schools and research staff\n" + Money.money(payroll) + " a month") && !has(govSig, "Care and schools staff"));

        KeptBench.Page floor = fx(() -> bench.policy("Policy, Wages' floor in the town", "Wages", "The floor"));
        List<String> floorSig = shownWith(bench, floor, null);
        double old = town.getEducation().getPayroll() + town.getHealthcare().getPayroll();
        double floorNow = town.getLabourMarket().getMinimumWage();
        check("the floor in force shows no change of the city's own payroll: the payroll at the floor in force is the payroll (" + Money.money(PolicyPreview.cityPayrollAt(town, floorNow)) + "), where the care and schools alone ("
                        + Money.money(old) + ") would have shown the research posts as a change", Math.abs(PolicyPreview.cityPayrollAt(town, floorNow) - payroll) <= 1e-9 && Math.abs(old - payroll) > 1e-9);
        // (UX23: the floor's page has no card listing what the city itself pays, and the hub's Wages tile no line of the payroll: the payroll is a row of the floor
        // dial's effects, "The city's own payroll", at the payroll with the research posts in it; its (i), which names them, is a popover and in no signature.)
        check("...the floor dial's row \"The city's own payroll\" is there at the payroll with the research posts in it (" + Money.money(payroll) + ", "
                        + Money.money(em.getResearchPayroll()) + " of it the posts', not the care and schools' " + Money.money(old) + ")",
                has(floorSig, label("The city's own payroll")) && has(floorSig, Money.money(payroll)) && !Money.money(payroll).equals(Money.money(old)));
        nothingSet(bench, floor, "Policy, Wages' floor in the town (the research posts in its payroll)");
    }

    /* =====================================================================
       THE RESEARCH AREA (R5, slice B1), section 95: the Found page kept, and what City History's flags and the stacking of the timeline are made of
       ===================================================================== */

    /** Whether some line of a signature has all of these words in it. */
    static boolean has(List<String> signature, String... words) {
        for (String line : signature) {
            boolean all = true;
            for (String w : words) all &= line.contains(w);
            if (all) return true;
        }
        return false;
    }

    /** A label's line in a signature: `Label "text"`. */
    static String label(String text) {
        return "Label \"" + text + "\"";
    }

    /** Section 95 (R5): default quiet Found card versus researchTown finds/recipe/equipment/template/charts, kept and reshaped; pure timeline stacking/ticks/flags/colours/decisions. */
    static void researchFound(Game g, KeptBench defaultBench) throws Exception {
        System.out.printf("%n=== The Research area's Found page (R5): the default city at month %d and a city founded the 1900 way ===%n", g.getMonth());
        long t = System.nanoTime();
        int c = checks;

        System.out.println("\n--- 95: in a city founded the default way the page is one quiet card ---");
        boolean walked = false;
        for (String[] p : KeptBench.policyPages()) walked |= "Research".equals(p[0]) && "Research".equals(p[1]);
        check("the Research area's one page is one of the fixed pages section 77's default bench walks (KeptBench.policyPages())", walked);
        KeptBench.Page quiet = fx(() -> defaultBench.policy("Policy, Research's page in a default city", "Research", "Research"));
        List<String> quietPage = fx(() -> {
            defaultBench.home(quiet);
            defaultBench.drawKept(quiet);
            defaultBench.passes();
            defaultBench.settle();
            return defaultBench.signature();
        });
        check("the default city's page is the one card that says nothing is to be researched or found (" + ResearchView.knownAtFounding(g) + " known at the founding), with no timeline and no field's card",
                has(quietPage, label("NOTHING TO RESEARCH")) && has(quietPage, label("Every discovery is known from the start: nothing is in reach, nothing is found here."))
                        && !has(quietPage, label("WHAT THE CITY KNOWS")) && !has(quietPage, label("WHAT COULD BE FOUND HERE")));
        check("...and City History draws no discovery flag there", ResearchView.flagEntries(g).isEmpty());

        Game town = fx(ResearchViewCheck::researchTown);
        KeptBench bench = fx(() -> new KeptBench(town));
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        KeptBench.Page found = fx(() -> bench.policy("Policy, Research's page with finds", "Research", "Research"));
        pageKeptCaused(town, bench, found, 95);
        // KP2b's rule (section 92's nothingSet()) on the page with something on it, which section 92's default bench cannot show: a second kept draw
        // in the same month writes no style, text, graphic, padding or width.
        nothingSet(bench, found, "Policy, Research in the town (its timeline, its figures and what is in use)");
        arrive(bench, found);
        pageShows(town, bench, found, 95);

        System.out.println("\n--- 95: what the page shows, from the model's own reads ---");
        Object[] seen = fx(() -> {
            bench.home(found);
            bench.drawKept(found);
            bench.passes();
            bench.settle();
            return new Object[]{bench.signature(), ResearchView.timeline(town), ResearchView.recipesInUse(town), ResearchView.equipment(town, null),
                    bench.researchDots()};
        });
        @SuppressWarnings("unchecked") List<String> sig = (List<String>) seen[0];
        @SuppressWarnings("unchecked") List<ResearchView.Discovery> timeline = (List<ResearchView.Discovery>) seen[1];
        @SuppressWarnings("unchecked") List<ResearchView.RecipeUse> recipes = (List<ResearchView.RecipeUse>) seen[2];
        @SuppressWarnings("unchecked") List<ResearchView.PieceRow> pieces = (List<ResearchView.PieceRow>) seen[3];
        @SuppressWarnings("unchecked") List<double[]> dots = (List<double[]>) seen[4];
        int here = ResearchView.count(timeline, ResearchView.Source.HERE), abroad = ResearchView.count(timeline, ResearchView.Source.ABROAD);
        check("fixture: the town has a find here, discoveries from abroad, a recipe in use and a piece of equipment (" + here + " here, " + abroad
                + " abroad, " + recipes.size() + " recipes, " + pieces.size() + " pieces)", here >= 1 && abroad >= 2 && !recipes.isEmpty() && !pieces.isEmpty());
        check("FOUND HERE counts them: " + here + " found here, " + abroad + " from abroad (the figure and the words under it)",
                has(sig, label("FOUND HERE")) && has(sig, label(String.valueOf(here))) && has(sig, label(abroad + " from abroad")));

        boolean tips = true;
        for (ResearchView.Discovery d : timeline) {
            String years = String.format(java.util.Locale.ROOT, "%.1f", d.yearsAhead());
            String when = d.source() == ResearchView.Source.HERE
                    ? "found here in " + CityCalendar.format(d.month()) + ", " + years + " years before the world"
                    : "from abroad, " + CityCalendar.format(d.month());
            tips &= has(sig, "tip{" + d.entry().name() + "\n", when);
        }
        check("every discovery is a dot whose tooltip names it and says how the city came to know it, in the model's own month and years ahead", tips);

        // UX23: the page has no row a find, a recipe or a piece of equipment: a find is its dot (its name and years ahead are the tooltip checked above), and what is
        // in use is one line, how many recipes run and pieces of equipment are fitted and the first piece not all fitted with the sector's verdict.
        String inUse = "In use: " + recipes.size() + (recipes.size() == 1 ? " recipe" : " recipes") + ", " + pieces.size()
                + (pieces.size() == 1 ? " piece of equipment" : " pieces of equipment");
        for (ResearchView.PieceRow r : pieces) {
            if (r.verdict().kind() == EquipmentFit.Kind.FITTED) continue;
            inUse += " · " + r.piece().getName() + ": " + switch (r.verdict().kind()) {
                case FITTED -> "all fitted";
                case PAYS -> "the next fit pays";
                case NOT_YET -> "not worth fitting yet";
                case NOT_KNOWN -> "not known yet";
            };
            break;
        }
        check("what is in use is one line: the recipes run and the pieces fitted, the first piece not all fitted with the sector's verdict (\"" + inUse + "\")", has(sig, label(inUse)));
        // A signature line is its path (spaces, and "content: " or "graphic: " where it went through a scroller or a label) and then the node's class.
        long timelines = sig.stream().filter(l -> l.replaceFirst("^[ a-z:]*", "").startsWith("Timeline ")).count();
        check("the timeline is one pane, a row a field that has a find (" + timelines + " timeline)", timelines == 1);

        // Where layout put the dots: all inside the pane, no two on each other.
        boolean inside = !dots.isEmpty() && dots.size() == timeline.size(), apart = true;
        for (double[] d : dots) inside &= d[0] >= 0 && d[1] >= 0 && d[0] + d[2] <= d[4] + .5 && d[1] + d[3] <= d[5] + .5;
        for (int i = 0; i < dots.size(); i++) {
            for (int j = i + 1; j < dots.size(); j++) {
                double[] a = dots.get(i), b = dots.get(j);
                apart &= !(Math.abs(a[0] - b[0]) < a[2] - .5 && Math.abs(a[1] - b[1]) < a[3] - .5);
            }
        }
        check("laid out, there is a dot for each of the " + timeline.size() + " discoveries, each inside the timeline's pane (" + dots.size() + " dots)", inside);
        check("...and no two dots stand on each other", apart);

        // What reshapes the page: another page and back, and a month on either side.
        List<Choice> choices = new ArrayList<>();
        choices.add(choice("the hub", policyOn(null, null)));
        choices.add(policyPage("Research", "Research"));
        choices.add(policyPage("Taxes", "Everything"));
        choices.add(policyPage("Research", "Research"));
        pageReshapedCaused(town, bench, found, 95, choices);

        System.out.println("\n--- 95: the timeline's stacking, its year ticks and City History's flags, as pure helpers ---");
        final int first = 1, last = 1201;
        final double plot = 1200, slot = KeptBench.researchSlot();
        check("the slot is the dot's width and its gap (" + slot + " px), and a month stands where its share of the span puts it",
                slot > 0 && KeptBench.researchX(first, first, last, plot) == 0 && KeptBench.researchX(last, first, last, plot) == plot
                        && KeptBench.researchX(601, first, last, plot) == 600);
        check("two dots a pixel apart stack: the second stands one above the first",
                java.util.Arrays.equals(KeptBench.researchLevels(new int[]{100, 101}, first, last, plot), new int[]{0, 1}));
        check("two dots far apart share the floor",
                java.util.Arrays.equals(KeptBench.researchLevels(new int[]{100, 500}, first, last, plot), new int[]{0, 0}));
        int apartBy = (int) slot;
        check("exactly the slot apart they do not stack, one pixel less they do",
                java.util.Arrays.equals(KeptBench.researchLevels(new int[]{100, 100 + apartBy}, first, last, plot), new int[]{0, 0})
                        && java.util.Arrays.equals(KeptBench.researchLevels(new int[]{100, 100 + apartBy - 1}, first, last, plot), new int[]{0, 1}));
        check("a bunch of three climbs, and a dot with room again goes back to the floor",
                java.util.Arrays.equals(KeptBench.researchLevels(new int[]{100, 101, 102, 400}, first, last, plot), new int[]{0, 1, 2, 0})
                        && java.util.Arrays.equals(KeptBench.researchLevels(new int[]{100, 101, 140}, first, last, plot), new int[]{0, 1, 0}));
        check("dots of one month stack one on another, no level past the count",
                java.util.Arrays.equals(KeptBench.researchLevels(new int[]{50, 50, 50, 50}, first, last, plot), new int[]{0, 1, 2, 3}));
        check("a wider plot parts dots that a narrow one stacked, and a narrower one stacks dots that were apart",
                java.util.Arrays.equals(KeptBench.researchLevels(new int[]{100, 101}, first, last, plot * 20), new int[]{0, 0})
                        && java.util.Arrays.equals(KeptBench.researchLevels(new int[]{100, 120}, first, last, plot / 2), new int[]{0, 1}));
        check("and the same row at the same width stacks the same way twice",
                java.util.Arrays.equals(KeptBench.researchLevels(new int[]{10, 11, 12, 30, 31}, first, last, plot),
                        KeptBench.researchLevels(new int[]{10, 11, 12, 30, 31}, first, last, plot)));

        int[] ticks = KeptBench.researchTicks(first, last, plot);
        boolean januaries = ticks.length > 1, spaced = true, within = true;
        for (int i = 0; i < ticks.length; i++) {
            januaries &= CityCalendar.monthOfYear(ticks[i]) == 1;
            within &= ticks[i] >= first && ticks[i] <= last;
            if (i > 0) spaced &= KeptBench.researchX(ticks[i], first, last, plot) - KeptBench.researchX(ticks[i - 1], first, last, plot)
                    >= KeptBench.researchTickRoom() - 1e-6;
        }
        check("the year ticks are Januaries inside the axis, at least " + KeptBench.researchTickRoom() + " px apart (" + ticks.length + " over 100 years)",
                januaries && within && spaced);
        check("a narrower plot has fewer ticks, a wider one more", KeptBench.researchTicks(first, last, plot / 4).length < ticks.length
                && KeptBench.researchTicks(first, last, plot * 4).length > ticks.length);

        check("a flag's head counts its decisions and its discoveries apart, singular and plural right",
                "1 decision".equals(KeptBench.flagCounts(1, 0)) && "2 decisions".equals(KeptBench.flagCounts(2, 0))
                        && "1 discovery".equals(KeptBench.flagCounts(0, 1)) && "3 discoveries".equals(KeptBench.flagCounts(0, 3))
                        && "2 decisions · 1 discovery".equals(KeptBench.flagCounts(2, 1))
                        && "1 decision · 2 discoveries".equals(KeptBench.flagCounts(1, 2)));
        String violet = KeptBench.flagColour(ResearchView.FLAG_KIND);
        boolean own = true;
        for (String kind : new String[]{DecisionLog.TAX, DecisionLog.PROMISE, DecisionLog.CENTRAL_BANK, DecisionLog.CURRENCY, DecisionLog.BORROWING,
                DecisionLog.BANK, DecisionLog.FUND, DecisionLog.CONSTRUCTION, DecisionLog.RESERVE, DecisionLog.ZONING}) {
            own &= !violet.equals(KeptBench.flagColour(kind));
        }
        check("a discovery's flag has the research violet (" + violet + "), which no kind of decision has", own && violet.equalsIgnoreCase(ham.citybuildersim.ui.Palette.DISCOVERY));

        DecisionLog.Entry decision = new DecisionLog.Entry(5, DecisionLog.TAX, "Profit tax to 15%");
        DecisionLog.Entry later = new DecisionLog.Entry(8, DecisionLog.ZONING, "Zoned Agriculture");
        DecisionLog.Entry find = new DecisionLog.Entry(5, ResearchView.FLAG_KIND, "Found here: Test, 1.0 years before the world");
        List<ChartModel.Flag> flags = List.of(new ChartModel.Flag(5, List.of(decision, find)), new ChartModel.Flag(6, List.of(find)),
                new ChartModel.Flag(8, List.of(later)));
        List<DecisionLog.Entry> listed = KeptBench.decisionsInView(flags, 1, 10);
        check("YOUR DECISIONS lists the decisions, newest first, and leaves the discoveries out",
                listed.size() == 2 && listed.get(0) == later && listed.get(1) == decision);
        check("...and only those in the window: 6 to 7 holds a discovery and no decision", KeptBench.decisionsInView(flags, 6, 7).isEmpty()
                && KeptBench.decisionsInView(flags, 5, 5).size() == 1);
        check("a flag counts its decisions alone (a month of one decision and a find counts one; a find alone, none)",
                KeptBench.decisionsIn(flags.get(0)) == 1 && KeptBench.decisionsIn(flags.get(1)) == 0 && KeptBench.decisionsIn(flags.get(2)) == 1);
        // (The months played since the page was read have brought discoveries: the timeline is read again.)
        int now = ResearchView.timeline(town).size();
        List<ChartModel.Flag> real = ChartModel.flags(town.getDecisions(), ResearchView.flagEntries(town));
        int carried = 0;
        for (ChartModel.Flag f : real) carried += f.count() - KeptBench.decisionsIn(f);
        check("the flags City History is handed carry each of the town's " + now + " discoveries once beside its decisions (" + carried + ")",
                carried == now);
        tookWith("the Research area's Found page (95)", t, c);
    }

    /** A rail screen the clock is held to in section 88: how it is called here, the name its show method gives the window, and the call that shows it. */
    private record RailScreen(String label, String name, java.util.function.Consumer<KeptBench> show) { }

    /** The months landed, each followed by the clock's redraw, on every screen in section 88. */
    static final int CLOCK_MONTHS = 3;

    /** Section 88: prove rebuiltInPlace counts old redraws but not arrivals; all real rail screens retain tops, screen name and handed-back nodes through CLOCK_MONTHS. */
    static void kp7Clock(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 88: the clock never rebuilds a rail screen ---");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        int[] probe = fx(bench::rebuildProbe);
        check("a page drawn the old way twice under one name moves the in-place count by one (it moved " + probe[0] + ")", probe[0] == 1);
        check("...and the next real screen shown, an arrival, does not move it (it moved " + probe[1] + ")", probe[1] == 0);

        List<String> buildPages = KeptBench.buildPages();
        String cityPage = null, marketPage = null;
        for (String p : buildPages.subList(1, buildPages.size())) {
            if (KeptBench.buildIsCity(p)) {
                if (cityPage == null) cityPage = p;
            } else if (marketPage == null) marketPage = p;
        }
        final String city = cityPage, market = marketPage;
        List<RailScreen> rail = new ArrayList<>();
        rail.add(new RailScreen("Build, the Overview", "handleAllBuildingMenus", b -> {
            b.buildOpen(buildPages.get(0));
            b.showBuild();
        }));
        if (city != null) rail.add(new RailScreen("Build, " + city, "handleAllBuildingMenus", b -> {
            b.buildOpen(city);
            b.showBuild();
        }));
        if (market != null) rail.add(new RailScreen("Build, " + market, "handleAllBuildingMenus", b -> {
            b.buildOpen(market);
            b.showBuild();
        }));
        rail.add(new RailScreen("the construction page", "showConstruction", KeptBench::showConstruction));
        rail.add(new RailScreen("the land office", "showLandMenu", KeptBench::showLand));
        rail.add(new RailScreen("People", "showPopulationInfoMenu", KeptBench::showPeople));
        rail.add(new RailScreen("Household money", "showHouseholdMenu", KeptBench::showHousehold));
        rail.add(new RailScreen("Services", "showServicesStatsMenu", KeptBench::showServices));
        rail.add(new RailScreen("Infrastructure", "showInfrastructureMenu", KeptBench::showInfrastructure));
        rail.add(new RailScreen("Sectors", "showSectorMenu", KeptBench::showSectors));
        rail.add(new RailScreen("Government", "showGovernmentMenu", KeptBench::showGovernment));
        rail.add(new RailScreen("Finances", "showFinanceMenu", KeptBench::showFinances));
        rail.add(new RailScreen("Finances, the city's fund", "showFinanceMenu", b -> {
            b.financesOpen("The city's fund", "Portfolio");
            b.showFinances();
        }));
        rail.add(new RailScreen("the Bank", "showBankMenu", KeptBench::showBank));
        rail.add(new RailScreen("Trade & the World", "showForeignMenu", KeptBench::showTrade));
        rail.add(new RailScreen("Policy", "showPolicyMenu", KeptBench::showPolicy));
        rail.add(new RailScreen("City History", "showHistoryMenu", KeptBench::showHistory));
        rail.add(new RailScreen("Rankings", "showRankingsMenu", KeptBench::showRankings));

        for (RailScreen s : rail) {
            Object[] r = fx(() -> {
                s.show().accept(bench);
                List<javafx.scene.Node> top = bench.pageTop();
                String shown = bench.screenShowing();
                int before = bench.rebuiltInPlace();
                for (int m = 0; m < CLOCK_MONTHS; m++) {
                    month(g);
                    bench.clockRedraw();
                }
                List<javafx.scene.Node> after = bench.pageTop();
                boolean same = !top.isEmpty() && after.size() == top.size();
                for (int i = 0; same && i < top.size(); i++) same = after.get(i) == top.get(i);
                return new Object[]{bench.rebuiltInPlace() - before, same, top.size(), shown, bench.screenShowing(), bench.drawnOnShow()};
            });
            int moved = (int) r[0];
            int[] drawn = (int[]) r[5];
            System.out.printf("  %-28s rebuilt in place %d over %d months; %d top nodes; the last redraw made %s and handed back %s%n", s.label(), moved, CLOCK_MONTHS,
                    (int) r[2], drawn == null ? "?" : String.valueOf(drawn[0]), drawn == null ? "?" : String.valueOf(drawn[1]));
            check("the clock's redraw of " + s.label() + " rebuilt nothing in place (" + moved + " in " + CLOCK_MONTHS + " months)", moved == 0);
            check("...and left its page's top nodes the same nodes (" + r[2] + " of them)", (boolean) r[1]);
            check("...and the screen on show is still " + s.name() + " (it was " + r[3] + ", it is " + r[4] + ")", s.name().equals(r[3]) && s.name().equals(r[4]));
            check("...and the redraw ran over the screen's own nodes (" + (drawn == null ? "no pool" : drawn[1] + " handed back, " + drawn[0] + " made") + ")",
                    drawn != null && drawn[1] > 0);
        }
        // What the section opened is put back: Finances on its hub, Build on its Overview.
        fx(() -> {
            bench.financesOpen(null, null);
            bench.buildOpen(buildPages.get(0));
            return null;
        });
    }

    /* =====================================================================
       HOUSEHOLD MONEY AND THE RANKINGS TAB (KP7), sections 82 to 90: the last two screens on the rail kept - each page drawn kept from the
       screen's pool and built new from an empty one, kept, shown as a page built new shows it, kept right through what reshapes it - then the
       clock on every rail screen (88, above), the hover and the tooltips, and what the kept month costs.
       ===================================================================== */

    /** Sections 82 to 84: Household money kept, shown as a page built new shows it, and kept right through what reshapes it. */
    static void kp7Household(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== Household money (KP7) ===");
        // The clock paused: a month stepped by hand counts up at any speed.
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        KeptBench.Page page = fx(bench::householdMoney);
        pageKeptCaused(g, bench, page, 82);
        arrive(bench, page);
        pageShows(g, bench, page, 83);

        // 84: the view, every cell of the grid opened (a family cell of each shape and tier with anybody in it, and every row below the rule),
        // the statement, the books stacked under the grid, and a cell open across a month (pageReshaped lands one after every choice).
        List<String> cells = fx(bench::householdCells);
        long below = cells.stream().filter(c -> c.startsWith("OUT:")).count();
        System.out.printf("  the grid has %d cells to open (%d family cells and %d rows below the rule), all of them opened here%n", cells.size(), cells.size() - below, below);
        check("the grid has cells to open, family cells and rows below the rule (" + cells.size() + " of them, " + below + " below the rule)", below > 0 && cells.size() > below);
        String first = cells.get(0);
        List<Choice> reshape = new ArrayList<>();
        for (String v : KeptBench.householdViews()) reshape.add(choice("the view " + v, b -> { b.householdView(v); return null; }));
        reshape.add(choice("the view Left over again", b -> { b.householdView(KeptBench.leftViewName()); return null; }));
        for (String key : cells) reshape.add(choice("the cell " + key + " opened", b -> { b.householdCell(key); return null; }));
        reshape.add(choice("no cell open", b -> { b.householdCell(""); return null; }));
        reshape.add(new Choice("the city's month as a statement opened", b -> { b.householdStatement(true); return null; }, true));
        reshape.add(choice("...and closed", b -> { b.householdStatement(false); return null; }));
        reshape.add(choice("the view Months of cover with the first cell open", b -> { b.householdView(KeptBench.coverViewName()); b.householdCell(first); return null; }));
        reshape.add(choice("the books stacked under the grid (the page 1000 wide)", b -> { b.householdColumnWidth(1000); return null; }));
        reshape.add(choice("...a cell of another shape opened under it", b -> { b.householdCell(cells.get(cells.size() / 2)); return null; }));
        reshape.add(choice("...and the books beside the grid again (the page full width)", b -> { b.householdColumnWidth(0); b.householdView(KeptBench.leftViewName()); return null; }));
        reshape.add(choice("shown through showHousehold(), the cell open", b -> { b.householdCell(first); b.forgetHousehold(); b.showHousehold(); return null; }));
        reshape.add(choice("...closed again", b -> { b.householdCell(""); return null; }));
        pageReshapedCaused(g, bench, page, 84, reshape);

        // ...and the panel's rows of who goes short, which the month the kinds' shares part draws in another shape (UX9): the city here need not part them.
        List<String> shortRows = fx(bench::shortRowsReshaped);
        check("who goes short in the panel, every kind at one share and the kinds parted: each drawn over the other is the rows built new", shortRows.isEmpty(),
                String.join(" | ", shortRows));

        // The premise of the stacked choices: the books sit beside the grid at the full width and under it when the page is 1000 wide.
        Boolean[] sides = fx(() -> {
            bench.home(page);
            bench.householdCell(first);
            bench.drawKept(page);
            bench.passes();
            Boolean beside = bench.householdBeside();
            bench.householdColumnWidth(1000);
            bench.drawKept(page);
            bench.passes();
            Boolean stacked = bench.householdBeside();
            bench.householdColumnWidth(0);
            bench.home(page);
            return new Boolean[]{beside, stacked};
        });
        check("the open cell's books sit beside the grid at the full width and under it at 1000 wide (beside: " + sides[0] + ", at 1000: " + sides[1] + ")",
                Boolean.TRUE.equals(sides[0]) && Boolean.FALSE.equals(sides[1]));
        fx(() -> {
            bench.home(page);
            return null;
        });
    }

    /** Sections 85 to 87: the Rankings tab kept, shown as a page built new shows it, and kept right through what reshapes it - to the pixel, since its table is painted. */
    static void kp7Rankings(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== The Rankings tab (KP7) ===");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        KeptBench.Page page = fx(bench::rankings);
        pageKeptCaused(g, bench, page, 85);
        arrive(bench, page);
        // (The pixels at three months are part of every page's section 86; the table is painted on canvases, which no signature holds.)
        pageShows(g, bench, page, 86);

        // 87: every choice on the tab, the pictures compared to the pixel after each. The saved cities come after: a slot written, a read waited for.
        boolean nations = fx(bench::rankingsHasNations);
        List<String> measures = KeptBench.rankingsMeasures();
        java.util.Set<String> shown = new java.util.LinkedHashSet<>();
        for (int i = 0; i < measures.size(); i += 5) shown.add(measures.get(i));
        shown.add(measures.get(measures.size() - 1));
        for (String k : measures) {
            if (!KeptBench.rankingsSourced(k)) {
                shown.add(k);
                break;
            }
        }
        System.out.printf("  the file has %d measures; %d of them are shown here (every fifth, the last and the first no real place is ranked on); Your world is %s%n",
                measures.size(), shown.size(), nations ? "a board of this city's" : "not a board of this city's (it has no nations of its own)");
        List<Choice> c = new ArrayList<>();
        for (String b : KeptBench.rankingsBoards()) {
            if (b.equals("YOUR_WORLD") && !nations) continue;
            c.add(choice("the board " + b, x -> { x.rankingsBoard(b); return null; }));
        }
        c.add(choice("the board REAL_2025 again", x -> { x.rankingsBoard("REAL_2025"); return null; }));
        for (String m : KeptBench.rankingsMoneys()) c.add(choice("the money " + m, x -> { x.rankingsMoney(m); return null; }));
        for (String p : KeptBench.rankingsPrices()) c.add(choice("the prices " + p, x -> { x.rankingsPrice(p); return null; }));
        for (String v : KeptBench.rankingsConverts()) c.add(choice("the conversion " + v, x -> { x.rankingsConvert(v); return null; }));
        for (String m : shown) c.add(choice("the measure " + m, x -> { x.rankingsMeasure(m); return null; }));
        c.add(choice("the measure gdp again", x -> { x.rankingsMeasure("gdp"); return null; }));
        for (String f : KeptBench.rankingsFilters()) c.add(choice("the filter " + f, x -> { x.rankingsFilter(f); return null; }));
        c.add(choice("the filter ALL again, Around you", x -> { x.rankingsFilter("ALL"); x.rankingsAround(true); return null; }));
        c.add(choice("Around you on NATIONS", x -> { x.rankingsFilter("NATIONS"); return null; }));
        c.add(choice("the full list again", x -> { x.rankingsFilter("ALL"); x.rankingsAround(false); return null; }));
        c.add(choice("Browse all opened", x -> { x.rankingsBrowseAll(true); return null; }));
        c.add(choice("a measure pinned (" + measures.get(measures.size() - 1) + ") with every measure open", x -> { x.rankingsPin(measures.get(measures.size() - 1), true); return null; }));
        c.add(choice("...and the first unpinned (gdp)", x -> { x.rankingsPin("gdp", false); return null; }));
        c.add(choice("...Browse all folded", x -> { x.rankingsBrowseAll(false); return null; }));
        for (String d : fx(bench::rankingsDrawers)) c.add(choice("the drawer of " + d, x -> { x.rankingsDrawer(d); return null; }));
        c.add(choice("the drawer closed", x -> { x.rankingsDrawer(null); return null; }));
        pageReshapedCaused(g, bench, page, 87, c, true);

        // The saved cities: the city saved into slot 10 of the harness's own folder, a read of the folder, the answer waited for (it comes back through the FX thread).
        boolean wrote = quietly(() -> fx(bench::rankingsSaveSlot10));
        check("the city is saved into slot 10 of the harness's scratch folder (the player's own folder is refused)", wrote);
        long asked = System.nanoTime();
        cpuLoad();
        fx(() -> {
            bench.rankingsRead();
            return null;
        });
        boolean landed = rankingsReadAwaited(bench);
        double waited = (System.nanoTime() - asked) / 1e9;
        int onBoard = fx(bench::rankingsSavedOnBoard);
        // KS1-Saved: a save that landed and a board with none on it, traced - whether the worker's answer came back, what the screen's
        // snapshot left off the board and why (SavedCities.left()), the slot's two files on disk, and the folder read again here, off the screen.
        String left = fx(bench::rankingsSavedLeft);
        GameFiles files = g.getGameFiles();
        String worker = workerThread(RANKINGS_WORKER);
        long readAt = System.nanoTime();
        SavedCities again = SavedCities.read(files);
        System.out.printf("  the read %s after %.1f s; the screen's snapshot: %d on the board, left off %s; slot 10's save %s, its history %s;"
                        + " the folder read again here, in %.1f s: %d on the board, left off %s; the screen's worker %s%n",
                landed ? "landed" : "had not landed (" + fx(bench::rankingsReadState) + ")", waited, onBoard, left,
                bytesOf(files.saveFile(10)), bytesOf(files.historyFile(10)), (System.nanoTime() - readAt) / 1e9,
                again.now(SavedCities.Played.NONE).size(), again.left(), worker);
        check("the read of the saved cities landed, its worker's own answer waited on, with the saved city on the board (" + onBoard + " on it)", landed && onBoard >= 1);
        List<Choice> y = new ArrayList<>();
        y.add(choice("the filter YOUR_CITIES with the saved city on it, Now", x -> { x.rankingsFilter("YOUR_CITIES"); x.rankingsAtAge(false); return null; }));
        y.add(choice("Your age", x -> { x.rankingsAtAge(true); return null; }));
        y.add(choice("Now again", x -> { x.rankingsAtAge(false); return null; }));
        for (String p : KeptBench.rankingsPrices()) y.add(choice("the prices " + p + " on Your cities", x -> { x.rankingsPrice(p); return null; }));
        for (String m : KeptBench.rankingsMoneys()) y.add(choice("the money " + m + " on Your cities", x -> { x.rankingsMoney(m); return null; }));
        for (String d : fx(bench::rankingsDrawers)) y.add(choice("the drawer of " + d + " on Your cities", x -> { x.rankingsDrawer(d); return null; }));
        y.add(choice("Your age with a drawer open", x -> { x.rankingsAtAge(true); return null; }));
        y.add(choice("the drawer closed, Now, the filter ALL (the saved city among the rows)", x -> { x.rankingsDrawer(null); x.rankingsAtAge(false); x.rankingsFilter("ALL"); return null; }));
        y.add(choice("the filter YOUR_SIZE", x -> { x.rankingsFilter("YOUR_SIZE"); return null; }));
        pageReshapedCaused(g, bench, page, 87, y, true);
        if (!landed) {
            // KS1-Saved: whether the worker's answer came back at all, minutes later, after the Your cities run.
            boolean late = fx(bench::rankingsReadLanded);
            System.out.printf("  by the end of 87, %.0f s after the read was asked, it %s; the screen's worker %s%n", (System.nanoTime() - asked) / 1e9,
                    late ? "had landed (" + fx(bench::rankingsSavedOnBoard) + " on the board)" : "had still not landed", workerThread(RANKINGS_WORKER));
        }
        fx(() -> {
            bench.home(page);
            return null;
        });
    }

    /**
     * KHT1/FS5: hold FamilyModel and ledger cell counts across one month so grid cells stay open.
     * Return {tips before, surviving, same Tooltip, lost on kept nodes, cells closed, closures without hold}.
     * The month's monetary stocks remain; ledger counts are held only for the measurement and restored in finally.
     */
    static int[] tipsAcrossMonth(Game g, KeptBench bench, KeptBench.Page page) throws Exception {
        return fx(() -> {
            bench.drawKept(page);
            bench.passes();
            java.util.Map<javafx.scene.Node, javafx.scene.control.Tooltip> before = bench.tooltips();
            FamilyModel families = g.getFamilies();
            List<String> cells = bench.householdCells();
            double[] held = families.toSaveArray();
            double owners = families.getOwnerAdults();
            List<Household> ledgerCells = g.getHouseholdBalance().cells();
            double[] households = ledgerCells.stream().mapToDouble(Household::households).toArray();
            month(g);
            double[] landed = ledgerCells.stream().mapToDouble(Household::households).toArray();
            try {
                List<String> unheld = bench.householdCells();
                g.getFamilies().restore(PopulationCohorts.saveBands(), FamilyModel.saveShapes(), held);
                g.getFamilies().restoreOwnerAdults(owners);
                // FS5/KP7-N: below-the-rule cells are counted by the ledger, not FamilyModel; hold their counts too.
                for (int i = 0; i < households.length; i++) ledgerCells.get(i).households = households[i];
                List<String> kept = bench.householdCells();
                int emptied = 0, wouldHave = 0;
                for (String cell : cells) {
                    if (!kept.contains(cell)) emptied++;
                    if (!unheld.contains(cell)) {
                        wouldHave++;
                        System.out.println("  household grid cell " + cell + " closed in the month; after holding its counts: " + kept.contains(cell));
                    }
                }
                bench.drawKept(page);
                bench.passes();
                java.util.Map<javafx.scene.Node, javafx.scene.control.Tooltip> after = bench.tooltips();
                java.util.Set<javafx.scene.Node> still = bench.nodesOnPage();
                int both = 0, same = 0, lost = 0;
                for (java.util.Map.Entry<javafx.scene.Node, javafx.scene.control.Tooltip> e : before.entrySet()) {
                    javafx.scene.control.Tooltip now = after.get(e.getKey());
                    if (now == null) {
                        // (A node kept on the page that has no tooltip now lost the one it had: Kept takes the tooltip off a kept node its draw does not tip.)
                        if (still.contains(e.getKey())) {
                            lost++;
                            javafx.scene.Node node = e.getKey();
                            String words = node instanceof javafx.scene.control.Labeled label ? label.getText() : node.getClass().getSimpleName();
                            System.out.printf("  tooltip removed from kept %s, width %.4f, text %s, former tip %s%n",
                                    node.getClass().getSimpleName(), node.getLayoutBounds().getWidth(), words,
                                    String.valueOf(e.getValue().getText()).replace('\n', ' '));
                        }
                        continue;
                    }
                    both++;
                    if (now == e.getValue()) same++;
                }
                return new int[]{before.size(), both, same, lost, emptied, wouldHave};
            } finally {
                // REV-FS5: savings/debt are per household; the UI premise must not change the played city's money.
                for (int i = 0; i < landed.length; i++) ledgerCells.get(i).households = landed[i];
            }
        });
    }

    /** Section 89: Household doors/cells and Rankings rows retain identity/hover while still and clear on exit; surviving tooltips keep identity across open cells/drawers/measures. */
    static void kp7Hover(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 89: the hover is kept (Household money, the Rankings tab) ---");
        java.util.Map<String, Boolean> found = new java.util.LinkedHashMap<>();
        Hand none = b -> null;
        // UX20 (H-A2): Household money's head is the head card now (its companions are figures, not doors), so the page has no vitals cell that is a
        // door and no node with a hover look in its head: its limitCell and door hover lines are retired (target/ux20/H-A2-moved.md). What the page
        // draws for the pointer is a tooltip on its cells and tier heads, and those are kept by the tooltips' half of this section (kp7Tips).
        KeptBench.Page rankings = fx(bench::rankings);
        String line = fx(() -> {
            bench.home(rankings);
            bench.drawKept(rankings);
            bench.passes();
            return bench.hoverRankingsLine(() -> bench.drawKept(rankings));
        });
        hoverLine(found, "the Rankings tab", "measure line", line);
        String rows = fx(() -> {
            bench.home(rankings);
            bench.drawKept(rankings);
            bench.passes();
            return bench.hoverRankingsRows(() -> bench.drawKept(rankings));
        });
        hoverLine(found, "the Rankings tab", "table row", rows);
        check("the Rankings tab: a measure line was found on the page of this city, to put the pointer on", found.getOrDefault("measure line", false));
        check("the Rankings tab: a table row was found on the page of this city, to put the pointer on", found.getOrDefault("table row", false));
    }

    /** Section 89's last part: the tooltips are kept on Household money and the Rankings tab. */
    static void kp7Tips(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 89: the tooltips are kept (Household money, the Rankings tab) ---");
        String cell = fx(bench::householdCells).get(0);
        String city = fx(bench::rankingsDrawers).get(0);
        KeptBench.Page money = fx(bench::householdMoney);
        record Where(String screen, String name, KeptBench.Page page) { }
        List<Where> where = new ArrayList<>(List.of(
                new Where("Household money", "Household money", money),
                new Where("Household money", "Household money with the cell " + cell + " open", fx(() -> bench.withHome(money, "with a cell open", () -> bench.householdCell(cell)))),
                new Where("Household money", "Household money, months of cover", fx(() -> bench.withHome(money, "months of cover", () -> bench.householdView(KeptBench.coverViewName()))))));
        KeptBench.Page rankings = fx(bench::rankings);
        where.add(new Where("the Rankings tab", "the Rankings tab", rankings));
        where.add(new Where("the Rankings tab", "the Rankings tab with the city's drawer open", fx(() -> bench.withHome(rankings, "with a drawer open", () -> bench.rankingsDrawer(city)))));
        where.add(new Where("the Rankings tab", "the Rankings tab with every measure open", fx(() -> bench.withHome(rankings, "with every measure open", () -> bench.rankingsBrowseAll(true)))));
        java.util.Map<String, int[]> perScreen = new java.util.LinkedHashMap<>();
        for (Where w : where) {
            fx(() -> {
                bench.home(w.page());
                return null;
            });
            int[] c = tipsAcrossMonth(g, bench, w.page());
            int[] sum = perScreen.computeIfAbsent(w.screen(), k -> new int[4]);
            for (int i = 0; i < 4; i++) sum[i] += c[i];
            System.out.printf("  %s: %d tooltips, %d of them on a node that has one after a month's redraw, %d the same Tooltip, %d on a node kept without one%n", w.name(), c[0], c[1], c[2], c[3]);
            // (FS5: the grid's cells are the premise of Household money's own tooltips, not the Rankings tab's, which draws no cell: on a page
            // of the Rankings tab a cell the month closes, the families held, is printed and asks nothing of the page.)
            if (w.screen().equals("Household money")) {
                check("fixture: " + w.name() + ": every cell the household grid opens before the month it opens after, the families held (" + c[4]
                        + " closed; the month alone would have closed " + c[5] + ")", c[4] == 0);
            } else if (c[4] > 0) {
                System.out.println("  " + w.name() + ": " + c[4] + " of the household grid's cells closed in the month, the families held (not on this page)");
            }
            check(w.name() + ": none is lost from a node the page keeps", c[3] == 0);
            check(w.name() + ": every tooltip a node had and still has is the same Tooltip after a month's kept redraw",
                    c[1] == c[2]);
        }
        for (java.util.Map.Entry<String, int[]> e : perScreen.entrySet()) {
            check("the pages of " + e.getKey() + " carry tooltips that a month leaves on their nodes, to be kept (" + e.getValue()[1] + ")", e.getValue()[1] > 0);
        }
    }

    /** Sections 82 to 89: Household money and the Rankings tab kept, and the clock never rebuilding a rail screen (88); 90, their cost, is KeptTimingCheck's since FS4. */
    static void screensKP7(Game g, KeptBench bench) throws Exception {
        System.out.printf("%n=== Household money, the Rankings tab and the clock on every rail screen (KP7): a city at month %d ===%n", g.getMonth());
        long t = System.nanoTime();
        int c = checks;
        kp7Household(g, bench);
        t = tookWith("Household money (82 to 84)", t, c);
        c = checks;
        kp7Rankings(g, bench);
        t = tookWith("the Rankings tab (85 to 87)", t, c);
        c = checks;
        kp7Clock(g, bench);
        t = tookWith("the clock on every rail screen (88)", t, c);
        c = checks;
        kp7Hover(g, bench);
        kp7Tips(g, bench);
        t = tookWith("the hover and the tooltips (89)", t, c);
    }

    /* ----- a slider greyed while held (91) ----- */

    /** What one greying of a held slider did, for greyedWhileHeld to judge. */
    static final class Greyed {
        String none, differs, dropped, reading;
        boolean heldPressed, heldGreyed, changingGreyed, sameBar, heldAfter;
        double value, want, back, city;
    }

    /** Section 91 (KP2b/KP2c): disabled policy-rate dial (on The dials since UX22) releases at scene (pressed/dragged), clears held/valueChanging, follows a new staged value and returns when dropped. */
    static void greyedWhileHeld(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 91: a slider greyed while held lets go ---");
        KeptBench.Page p = fx(() -> bench.central("The dials' policy rate", DIALS));
        for (boolean dragged : new boolean[]{false, true}) {
            String how = dragged ? "pressed and dragged a step" : "pressed";
            Greyed r = fx(() -> {
                Greyed x = new Greyed();
                bench.home(p);
                bench.showBank();
                bench.passes();
                javafx.scene.control.Slider bar = bench.policySliders().isEmpty() ? null : bench.policySliders().get(0);
                if (bar == null) {
                    x.none = "the page has no slider";
                    return x;
                }
                double step = bar.getBlockIncrement();
                x.city = bar.getValue();
                double snapped = bar.getMin() + Math.round((bar.getValue() - bar.getMin()) / step) * step;
                x.want = snapped + 2 * step <= bar.getMax() + 1e-9 ? snapped + 2 * step : snapped - 2 * step;
                KeptBench.press(bar);
                x.heldPressed = KeptBench.held(bar);
                if (dragged) {
                    bar.setValueChanging(true);
                    bar.setValue(snapped + (x.want > snapped ? step : -step));
                }
                // The node cannot hear a release while greyed, but the scene can (KP2c).
                bar.setDisable(true);
                KeptBench.releaseElsewhere(bar);
                x.heldGreyed = KeptBench.held(bar);
                x.changingGreyed = bar.isValueChanging();
                bar.setDisable(false);
                // The city's value (what the page is asked to show) elsewhere: a draw puts the thumb on it.
                bench.policyStage("policy", x.want);
                bench.showBank();
                bench.passes();
                x.sameBar = bench.policySliders().get(0) == bar;
                x.value = bar.getValue();
                x.reading = KeptBench.readingOf(bar).getText();
                x.heldAfter = KeptBench.held(bar);
                x.differs = againstNew(bench, p);
                bench.policyDrop();
                bench.showBank();
                bench.passes();
                x.back = bar.getValue();
                x.dropped = againstNew(bench, p);
                return x;
            });
            if (r.none != null) {
                check("a slider " + how + " then greyed: " + r.none, false);
                continue;
            }
            check("a slider " + how + " is held", r.heldPressed);
            check("...released elsewhere while greyed it lets go (held " + r.heldGreyed + (dragged ? ", value changing " + r.changingGreyed : "") + ")", !r.heldGreyed && !r.changingGreyed);
            check("...ungreyed, a draw with another value staged puts the thumb on it (" + r.value + ", asked for " + r.want + ")",
                    r.sameBar && !r.heldAfter && Math.abs(r.value - r.want) < 1e-9);
            check("...and the page is equal to a page built new", r.differs == null);
            if (r.differs != null) System.out.println("  " + r.differs);
            check("...the staged value dropped, the thumb is back at the city's (" + r.back + ", was " + r.city + ")", Math.abs(r.back - r.city) < 1e-9 && r.dropped == null);
            if (r.dropped != null) System.out.println("  " + r.dropped);
        }
    }

    /** Section 91 (KP2b): Policy hub/tax door cards set whole hand style once per draw; unchanged redraw fires no style changes, manual mutation proves the counter. */
    static void doorsStyledOnce(Game g, KeptBench bench) throws Exception {
        for (Object[] where : new Object[][]{{"the Policy hub's area cards", null, null}, {"the Taxes page's tax cards (Everything)", "Taxes", "Everything"}}) {
            String name = (String) where[0];
            KeptBench.Page p = fx(() -> bench.policy("Policy, " + name, (String) where[1], (String) where[2]));
            String[] first = {null};
            int[] n = fx(() -> {
                bench.home(p);
                bench.showPolicy();
                bench.passes();
                List<javafx.scene.layout.VBox> doors = bench.policyDoors();
                int[] heard = {0};
                javafx.beans.InvalidationListener hear = o -> {
                    if (heard[0]++ == 0) first[0] = whoSet();
                    ((javafx.beans.value.ObservableValue<?>) o).getValue();
                };
                for (javafx.scene.layout.VBox d : doors) d.styleProperty().addListener(hear);
                bench.showPolicy();
                bench.passes();
                boolean same = bench.policyDoors().equals(doors);
                int quiet = heard[0];
                if (!doors.isEmpty()) doors.get(0).setStyle(doors.get(0).getStyle() + " ");
                int control = heard[0] - quiet;
                for (javafx.scene.layout.VBox d : doors) d.styleProperty().removeListener(hear);
                bench.showPolicy();
                bench.passes();
                return new int[]{doors.size(), quiet, control, same ? 1 : 0};
            });
            check(name + ": the page has door cards (" + n[0] + ") and a draw hands back the same ones", n[0] > 0 && n[3] == 1);
            check("...a draw with nothing changed sets no door card's style (" + n[1] + " heard)", n[1] == 0);
            if (n[1] > 0) System.out.println("  the first change heard was set by: " + first[0]);
            check("...and the counter hears a style set by hand (" + n[2] + ")", n[2] == 1);
        }
    }

    /* =====================================================================
       THE KEPT SCREENS' COST SWEEP (KP2b), section 92: a style, a text, a graphic, a padding or a width set again on a node a draw hands
       back is a change CSS and layout are asked to look at every draw, and every month, for nothing
       ===================================================================== */

    /**
     * A page home, a hand on it, drawn and laid out, drawn once more with a listener on every style, text, graphic, padding and width on
     * it (KeptBench.redrawSets), no month between: how many of them the second draw wrote, and which were the first. The conditions that
     * make it a test are the draw's own: the nodes it hands back are the first draw's, with the values the first set.
     */
    static void nothingSet(KeptBench bench, KeptBench.Page page, String name, Hand hand) throws Exception {
        KeptBench.Sets sets = fx(() -> {
            bench.home(page);
            if (hand != null) hand.on(bench);
            bench.drawKept(page);
            // ...a count-up the first draw started (a figure counted up from last month's) run to its end, as a second draw some seconds later
            // would find it; a draw in the middle of one writes its figure, and that is its work.
            bench.finishPageAnimations();
            bench.passes();
            KeptBench.Sets s = bench.redrawSets(page);
            bench.passes();
            return s;
        });
        if (sets.count() > 0) {
            System.out.println("  " + name + ": " + sets.count() + " written, from:");
            for (String mover : sets.first()) System.out.println("      " + mover);
        }
        check("a second kept draw of " + name + " in the same month sets no style, text, graphic, padding or width (" + sets.count() + ")",
                sets.count() == 0);
    }

    static void nothingSet(KeptBench bench, KeptBench.Page page, String name) throws Exception {
        nothingSet(bench, page, name, null);
    }

    /** The pieces on the books, or a real sale settled through the model; a refusal leaves the nonempty premise hard red. */
    static List<Debt> piecesOnTheBooks(Game g, KeptBench bench) throws Exception {
        List<Debt> pieces = fx(bench::financesPieces);
        double ask = fx(() -> Math.max(g.minimumIssueSize() * 3, g.getCash() / 40));
        for (String[] kind : new String[][]{{"Term", "10", ""}, {"Note", "12", ""}, {"Serial", "10", ""}}) {
            if (!pieces.isEmpty()) break;
            Debt sold = sellPiece(g, bench, kind, ask);
            if (sold != null) fx(() -> {
                month(g);
                settledPaper(sold);
                return null;
            });
            pieces = fx(bench::financesPieces);
        }
        return pieces;
    }

    /** The months section 92 waits, at most, for a market that will take a piece: a world panic's length (PANIC_MONTHS) and half a year. */
    static final int PAPER_WAIT_MONTHS = CapitalFlows.PANIC_MONTHS + 6;

    /**
     * Section 92's premise with the wait a city would make: piecesOnTheBooks, and while the books stay empty because the world is in a
     * panic, a month played and the sale asked again, at most PAPER_WAIT_MONTHS. WHY: UX21's redrawn blocks hand on a city at main's
     * months but not with main's books (their choices are not the old pages'), and at month 5543 the world was panicking: no bid from
     * abroad, the bank's room nothing, 3.4e13 bid for a 3.1e14 minimum, where main's city sold at 5546. A refusal outside a panic, or past
     * the wait, still leaves the premise hard red.
     *
     * <p>HF1: and while the market is too thin to take the least issue the city may sell, a Term 10 of minimumIssueSize() at Fill it
     * selling less than that, as a panic is waited out. HF1's city at month 5540, on both its dry runs, owed nothing and no panic was
     * on: the world already held its target stock, the bank had no room, and households and firms bid 7.7e14 for a 1.29e15 minimum;
     * 95 months on the same city sold all six of PAPER's pieces. A refusal with the market deep enough still leaves the premise red.
     */
    static List<Debt> piecesOnTheBooksAfterAPanic(Game g, KeptBench bench) throws Exception {
        int from = g.getMonth();
        List<Debt> pieces = piecesOnTheBooks(g, bench);
        for (int i = 0; i < PAPER_WAIT_MONTHS && pieces.isEmpty() && fx(() -> g.auctionBidders().worldPanicking() || tooThin(g)); i++) {
            fx(() -> { month(g); return null; });
            pieces = piecesOnTheBooks(g, bench);
        }
        if (g.getMonth() > from + 1) {
            System.out.println("  the books' piece came at month " + g.getMonth() + ", " + (g.getMonth() - from) + " months after " + from
                    + " (the world in a panic, or the market too thin for the least issue, until then)");
        }
        return pieces;
    }

    /** The market takes less than the least issue the city may sell: a Term 10 of minimumIssueSize() at Fill it sells under it (HF1). */
    static boolean tooThin(Game g) {
        double least = g.minimumIssueSize();
        DebtQuote quote = Borrowing.quote(g, new Borrowing.Ask("Term", null, 10, least, Auction.Cap.FILL, false, false));
        Auction.Result auction = quote == null ? null : quote.auction();
        boolean thin = auction != null && auction.sold() < least;
        if (thin) System.out.println("  month " + g.getMonth() + ": the market takes " + auction.sold() + " of the least issue, " + least);
        return thin;
    }

    /**
     * Section 92 lets one tab's pages go before it opens the next (KP2b): the tab forgotten, as another city opened leaves it, and the
     * pages built new released (KeptBench.release). The harness JVM's heap is nearly full by section 92 (about 1.95 GB of 2 at its start).
     */
    static void letGo(KeptBench bench, java.util.function.Consumer<KeptBench> forget) throws Exception {
        fx(() -> {
            forget.accept(bench);
            bench.release();
            return null;
        });
    }

    /** Section 92: the pages the sweep mended, each redrawn with nothing new in the city. */
    static void kp2bSets(Game g, KeptBench bench) throws Exception {
        System.out.printf("%n=== The kept screens' cost sweep (KP2b): a city at month %d ===%n", g.getMonth());
        System.out.println("\n--- 92: a redraw with nothing new sets nothing ---");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        // The premise: a node written twice is counted as often as it is written. A style made to change under the listener is counted
        // once for each change, and one set to what it is counted none.
        int[] twice = fx(() -> {
            javafx.scene.control.Label l = new javafx.scene.control.Label("x");
            l.setStyle("-fx-text-fill: red;");
            int[] n = {0};
            javafx.beans.InvalidationListener on = o -> {
                n[0]++;
                l.getStyle();
            };
            l.styleProperty().addListener(on);
            l.setStyle("-fx-text-fill: red;");
            int same = n[0];
            String before = l.getStyle();
            l.setStyle(before + " -fx-cursor: hand;");
            l.setStyle(before);
            return new int[]{same, n[0]};
        });
        check("a style set to what it is moves no listener, and set to another and back moves it twice (" + twice[0] + ", " + twice[1] + ")",
                twice[0] == 0 && twice[1] == 2);

        // The Ports page's berth row going to none: no city here has a Ports page with a kind gone to none, so the row is drawn from a berth
        // made by hand, by the page's own code, kept with berths and then with none against one built new with none.
        List<List<String>> berths = fx(bench::berthRowGoesToNone);
        String berthsDiffer = firstDifference(berths.get(0), berths.get(1));
        if (berthsDiffer != null) System.out.println("  first difference: " + berthsDiffer);
        check("a berth kind that goes to none is drawn as a row built new with none, bounds and all", berthsDiffer == null);

        fx(() -> ensureWorks(g));
        SectorKinds kinds = fx(() -> sectorKinds(g));
        String plain = kinds.plain(), works = kinds.materials();
        check("the city has a plain business and a materials industry with works to draw (" + plain + ", " + works + ")", plain != null && works != null);
        if (plain != null && works != null) {
            g.getBusinessInvestment().holdSector(works);
            String ops = KeptBench.sectorPages().get(0);
            nothingSet(bench, fx(bench::sectors), "the Sectors list");
            for (String key : new String[]{plain, Sectors.RETAIL, Sectors.REAL_ESTATE, works, Sectors.FREIGHT}) {
                for (String page : KeptBench.sectorPages()) {
                    nothingSet(bench, fx(() -> bench.sectors("the page", key, page, false)), possessive(called(g, key)) + " " + page + " page");
                }
            }
            // UX21 S5b: the three statements are one page now, The books: its Statement view, with its cash flows unfolded as well.
            final String books = KeptBench.sectorPages().get(1);
            nothingSet(bench, fx(() -> bench.sectors("the page", plain, books, true)), possessive(called(g, plain)) + " The books page as the Statement view");
            nothingSet(bench, fx(() -> bench.sectors("the page", plain, books, true)), possessive(called(g, plain)) + " The books page as the Statement view with its cash flows unfolded",
                    b -> { b.sectorsCashFold(plain, true); return null; });
            int note = fx(() -> bench.sectorsNoteOf(plain));
            check("the first note on " + possessive(called(g, plain)) + " income statement opens on lines this month (the fixture's premise)", note > 0);
            nothingSet(bench, fx(() -> bench.sectors("the page", plain, books, true)),
                    possessive(called(g, plain)) + " The books page as the Statement view with the income statement's note " + note + " open",
                    b -> { b.sectorsNote(plain, "income", note, true); return null; });
            nothingSet(bench, fx(() -> bench.sectors("the page", plain, ops, false)), possessive(called(g, plain)) + " Operations page with every line open",
                    b -> { b.sectorsFold("every", plain, true); return null; });
        }
        System.out.println("  [the Sectors tab done]");

        letGo(bench, KeptBench::forgetSectors);
        nothingSet(bench, fx(bench::bank), "the Bank Overview");
        for (String page : KeptBench.bankPages()) {
            nothingSet(bench, fx(() -> bench.bank("the page", "pages", page, false)), "the Bank's " + page + " page");
        }
        for (String page : new String[]{"Its books"}) {
            nothingSet(bench, fx(() -> bench.bank("the page", "pages", page, true)), "the Bank's " + page + " page as a statement");
        }
        letGo(bench, KeptBench::forgetBank);
        nothingSet(bench, fx(bench::finances), "the Finances hub");
        for (String area : KeptBench.financeAreas()) {
            for (String page : KeptBench.financePages(area)) {
                nothingSet(bench, fx(() -> bench.finances("the page", area, page)), "Finances, " + area + ", " + page);
            }
        }
        letGo(bench, KeptBench::forgetFinances);
        nothingSet(bench, fx(bench::trade), "the Trade Overview");
        for (String page : KeptBench.tradePages()) {
            nothingSet(bench, fx(() -> bench.trade("the page", page)), "Trade, " + page);
        }
        letGo(bench, KeptBench::forgetTrade);
        nothingSet(bench, fx(bench::policy), "the Policy hub");
        for (String[] ap : KeptBench.policyPages()) {
            nothingSet(bench, fx(() -> bench.policy("the page", ap[0], ap[1])), "Policy, " + ap[0] + ", " + ap[1]);
        }
        nothingSet(bench, fx(() -> bench.landZoning("the page", KeptBench.policyZonePage(Sectors.RETAIL))), "the land office's Zoning, the shops' zone");
        letGo(bench, KeptBench::forgetPolicy);
        fx(() -> ensureTransit(g));
        nothingSet(bench, fx(bench::infrastructure), "Infrastructure, Roads");
        for (String page : new String[]{"Transit", "Freight", "Ports"}) {
            nothingSet(bench, fx(bench::infrastructure), "Infrastructure, " + page, b -> { b.infraOpen(page, "All"); return null; });
        }
        for (String[] ap : KeptBench.servicesPages()) {
            nothingSet(bench, fx(bench::services), "Services, " + ap[0] + ", " + ap[1], b -> { b.servicesOpen(ap[0], ap[1]); return null; });
        }
        // Pages with something picked or opened: a line of paper and Close it now, a security, a nation, the land office with its details.
        List<Debt> pieces = piecesOnTheBooksAfterAPanic(g, bench);
        check("the city's books hold a piece of paper (the fixture's premise for a line's page and Close it now: " + pieces.size() + ")", !pieces.isEmpty());
        if (!pieces.isEmpty()) {
            Debt first = pieces.get(0);
            nothingSet(bench, fx(() -> bench.finances("the page", "The book", "Every piece")), "Finances, a line's page", b -> { b.financesLine(first); return null; });
            nothingSet(bench, fx(() -> bench.finances("the page", "The book", "Every piece")), "Finances, Close it now", b -> { b.financesClose(first); return null; });
        }
        List<String> securities = fx(bench::fundSecurities);
        check("the fund lists a security (the fixture's premise for a security's page: " + securities.size() + ")", !securities.isEmpty());
        if (!securities.isEmpty()) {
            nothingSet(bench, fx(() -> bench.finances("the page", "The city's fund", "Portfolio")), "the fund, a security's page",
                    b -> { b.fundOpen(securities.get(0), "Portfolio"); return null; });
        }
        List<Integer> nations = fx(() -> bench.tradePartners(1));
        check("the city trades with a nation (the fixture's premise for a nation's page: " + nations.size() + ")", !nations.isEmpty());
        if (!nations.isEmpty()) nothingSet(bench, fx(() -> bench.tradeNation("the page", nations.get(0))), "Trade, a nation's page");
        nothingSet(bench, fx(bench::land), "the land office", b -> { b.landDetails(true); return null; });
        // The window abroad shut, last: a default abroad, as the model marks it, stays on the city for what is left of the run.
        fx(() -> {
            g.getDebtManager().markForeignDefault();
            return null;
        });
        check("the window abroad is shut (the fixture's premise): " + g.getDebtManager().foreignWindowReason(), !g.getDebtManager().foreignWindowOpen());
        nothingSet(bench, fx(() -> bench.finances("the page", "Borrow", "Abroad")), "Finances, Borrow, Abroad, the window shut");
        kp2bHouseholdMoney(g, bench);
        letGo(bench, KeptBench::forgetHousehold);
        kp2bRankings(g, bench);
        System.out.println("  [all screen writes, constraint lists, disabled state and size/margin layout requests counted]");
    }

    /** Section 92 on Household money (KP7, taken into KP2b): the page as it opens, each view, every cell of the grid opened, the statement and the books stacked under the grid. */
    static void kp2bHouseholdMoney(Game g, KeptBench bench) throws Exception {
        KeptBench.Page money = fx(bench::householdMoney);
        nothingSet(bench, money, "Household money");
        for (String view : KeptBench.householdViews()) {
            nothingSet(bench, money, "Household money, the view " + view, b -> { b.householdView(view); return null; });
        }
        List<String> cells = fx(bench::householdCells);
        check("the grid has a cell to open (the fixture's premise for Household money's open cells: " + cells.size() + ")", !cells.isEmpty());
        // A cell of each kind, not all of them (section 84 opens every one and compares it to a page built new): the first, the middle and the last
        // family cell and the first and the last row below the rule. The books under every cell are one piece of code; opening all 54 cells here held
        // the kept pages of each in the JVM's 2 GB beside the rest of the suite's, and ran it out of heap.
        java.util.Set<String> opened = new java.util.LinkedHashSet<>();
        List<String> family = cells.stream().filter(c -> !c.startsWith("OUT:")).toList(), below = cells.stream().filter(c -> c.startsWith("OUT:")).toList();
        for (List<String> kind : List.of(family, below)) {
            if (kind.isEmpty()) continue;
            opened.add(kind.get(0));
            opened.add(kind.get(kind.size() / 2));
            opened.add(kind.get(kind.size() - 1));
        }
        for (String key : opened) {
            nothingSet(bench, money, "Household money, the cell " + key + " open", b -> { b.householdCell(key); return null; });
        }
        nothingSet(bench, money, "Household money, the city's month as a statement", b -> { b.householdStatement(true); return null; });
        if (!cells.isEmpty()) {
            nothingSet(bench, money, "Household money, the view Months of cover with the first cell open",
                    b -> { b.householdView(KeptBench.coverViewName()); b.householdCell(cells.get(0)); return null; });
            nothingSet(bench, money, "Household money, the books stacked under the grid (the page 1000 wide)",
                    b -> { b.householdCell(cells.get(cells.size() / 2)); b.householdColumnWidth(1000); return null; });
        }
        fx(() -> {
            bench.home(money);
            return null;
        });
    }

    /**
     * The city saved into slot 10 of the harness's own folder and read back, so that the Rankings tab has a saved city on its board: section 87 does
     * it, and does nothing here where it has run. How many saved cities the screen's snapshot puts on the board.
     */
    static int rankingsSavedCities(KeptBench bench) throws Exception {
        if (fx(bench::rankingsSavedOnBoard) < 1) {
            quietly(() -> fx(bench::rankingsSaveSlot10));
            fx(() -> {
                bench.rankingsRead();
                return null;
            });
            rankingsReadAwaited(bench);
        }
        return fx(bench::rankingsSavedOnBoard);
    }

    /**
     * How long a read of the saved cities is waited on before it is called hung (KRW1, FS5, the study's FS1-C): ten minutes, ten times the
     * minute it had to land in. WHY: the minute was a clock's verdict on a correctness line; on a loaded PC the worker's native file read
     * stalled past it (60 s and not landed, RUNNABLE in FileDispatcherImpl.read0, then 16.8 s and 8.8 s), and the read is under a second alone.
     */
    static final long RANKINGS_READ_GUARD_MS = 600_000;

    /**
     * The Rankings tab's read of the saved cities waited on to its own end: the screen's worker hands its answer to the FX thread, which
     * clears its reading flag and keeps the snapshot (rankingsReadLanded), asked between sleeps off the FX thread. No deadline but the hang
     * guard; whether it landed (KRW1, FS5).
     */
    static boolean rankingsReadAwaited(KeptBench bench) throws Exception {
        long guard = System.nanoTime() + RANKINGS_READ_GUARD_MS * 1_000_000L;
        boolean landed = fx(bench::rankingsReadLanded);
        while (!landed && System.nanoTime() < guard) {
            Thread.sleep(200);
            landed = fx(bench::rankingsReadLanded);
        }
        return landed;
    }

    /**
     * Section 93: the Rankings table's picture (KP2b), the one node on the page that paints its rows. A kept draw writes its cursor none (the hand is
     * in its style, which Kept leaves alone; set by code it is reset when the picture is handed back and set again, a change at each draw); and the
     * band that lights the row under the pointer follows a pointer that a wheel leaves still: the page scrolls, JavaFX sends no mouse-moved, and the
     * row the pointer is over is another (the band was left on the old one, and a month's draw lit the old one again).
     */
    static void kp2bRowsPicture(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 93: the Rankings table keeps its hand, and its band follows a pointer a wheel leaves still ---");
        KeptBench.Page rankings = fx(bench::rankings);
        String hand = fx(() -> {
            bench.home(rankings);
            bench.drawKept(rankings);
            bench.passes();
            return bench.rankingsRowsCursor(() -> bench.drawKept(rankings));
        });
        if (hand != null) System.out.println("  the hand: " + hand);
        check("the Rankings table's picture has the hand, and a kept draw of the page writes its cursor none", hand == null);
        String wheel = fx(() -> {
            bench.home(rankings);
            bench.drawKept(rankings);
            bench.passes();
            return bench.hoverRankingsScroll(() -> bench.drawKept(rankings));
        });
        if (wheel != null) System.out.println("  the wheel: " + wheel);
        check("the Rankings table: after a wheel scrolls the page under a still pointer, and after a month lands, the band is on the row the pointer is over now", wheel == null);
        fx(() -> {
            bench.home(rankings);
            return null;
        });
    }

    /**
     * Section 92 on the Rankings tab (KP7, taken into KP2b): the page as it opens, each board, money, prices and conversion, some measures (every
     * tenth, the last and the first no real place is ranked on), each filter, Around you, Browse all, a measure pinned, a place's drawer, and the
     * saved city's board (Your cities, Your age, its drawer).
     */
    static void kp2bRankings(Game g, KeptBench bench) throws Exception {
        int saved = rankingsSavedCities(bench);
        check("the Rankings tab has a saved city on its board (the fixture's premise for Your cities: " + saved + ")", saved >= 1);
        KeptBench.Page page = fx(bench::rankings);
        nothingSet(bench, page, "the Rankings tab");
        boolean nations = fx(bench::rankingsHasNations);
        for (String board : KeptBench.rankingsBoards()) {
            if (board.equals("YOUR_WORLD") && !nations) continue;
            nothingSet(bench, page, "the Rankings tab, the board " + board, b -> { b.rankingsBoard(board); return null; });
        }
        for (String money : KeptBench.rankingsMoneys()) {
            nothingSet(bench, page, "the Rankings tab, the money " + money, b -> { b.rankingsMoney(money); return null; });
        }
        for (String prices : KeptBench.rankingsPrices()) {
            nothingSet(bench, page, "the Rankings tab, the prices " + prices, b -> { b.rankingsPrice(prices); return null; });
        }
        for (String convert : KeptBench.rankingsConverts()) {
            nothingSet(bench, page, "the Rankings tab, the conversion " + convert, b -> { b.rankingsConvert(convert); return null; });
        }
        List<String> measures = KeptBench.rankingsMeasures();
        java.util.Set<String> shown = new java.util.LinkedHashSet<>();
        for (int i = 0; i < measures.size(); i += 10) shown.add(measures.get(i));
        shown.add(measures.get(measures.size() - 1));
        for (String k : measures) {
            if (!KeptBench.rankingsSourced(k)) {
                shown.add(k);
                break;
            }
        }
        for (String m : shown) {
            nothingSet(bench, page, "the Rankings tab, the measure " + m, b -> { b.rankingsMeasure(m); return null; });
        }
        for (String f : KeptBench.rankingsFilters()) {
            nothingSet(bench, page, "the Rankings tab, the filter " + f, b -> { b.rankingsFilter(f); return null; });
        }
        nothingSet(bench, page, "the Rankings tab, Around you", b -> { b.rankingsAround(true); return null; });
        nothingSet(bench, page, "the Rankings tab, Browse all opened", b -> { b.rankingsBrowseAll(true); return null; });
        String last = measures.get(measures.size() - 1);
        nothingSet(bench, page, "the Rankings tab, " + last + " pinned with Browse all opened", b -> { b.rankingsBrowseAll(true); b.rankingsPin(last, true); return null; });
        List<String> drawers = fx(bench::rankingsDrawers);
        for (String d : drawers) {
            nothingSet(bench, page, "the Rankings tab, the drawer of " + d, b -> { b.rankingsDrawer(d); return null; });
        }
        nothingSet(bench, page, "the Rankings tab, Your cities", b -> { b.rankingsFilter("YOUR_CITIES"); b.rankingsAtAge(false); return null; });
        nothingSet(bench, page, "the Rankings tab, Your cities at Your age", b -> { b.rankingsFilter("YOUR_CITIES"); b.rankingsAtAge(true); return null; });
        for (String d : drawers) {
            nothingSet(bench, page, "the Rankings tab, Your cities with the drawer of " + d, b -> { b.rankingsFilter("YOUR_CITIES"); b.rankingsDrawer(d); return null; });
        }
        fx(() -> {
            bench.home(page);
            return null;
        });
    }

    /* =====================================================================
       THE DRAWER'S BAR, THE CONSTRUCTION TAB AND THE SPEED'S READING (UP7): sections 94 and 98
       ===================================================================== */

    /** The sites a state puts the city in: none, one (the tab says "1 site"), three (it says "3 sites"). */
    static final int[] SITE_COUNTS = {0, 1, 3};

    /**
     * Puts the played city's building stacks in a state with this many sites on (the stacks' own setter, the one a loaded save uses):
     * the first n stacks under construction, the rest not, so the tab's count and its tooltip are the model's own answer. Returns nothing;
     * the caller kept what the stacks held (up7Frame puts it back).
     */
    static void putSitesOn(BuildingManager buildings, int n) {
        List<BuildingsStacks> stacks = buildings.getStacksView();
        for (int i = 0; i < stacks.size(); i++) stacks.get(i).setUnderConstruction(i < n ? 1 + i : 0);
    }

    /** Whether the scratch city's folder is under this JVM's TempDirs folder: then a click that saves the prefs writes nothing of the player's. */
    static boolean cityIsScratch(Game g) {
        java.nio.file.Path base = java.nio.file.Path.of(System.getProperty("java.io.tmpdir")).toAbsolutePath().normalize().resolve("citybuildersim-tmp");
        return g.getGameFiles().getDirectory().toAbsolutePath().normalize().startsWith(base);
    }

    /** Section 94 (UP7): the construction tab kept and fresh across fold/screen/site states, with spoil/redraw/hover/tooltip/clicks (the drawer's bar beside it went with the drawer, UX3). */
    static void up7Frame(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== The construction tab and the speed's reading (UP7) ===");
        System.out.println("\n--- 94: the construction tab is kept ---");
        BuildingManager buildings = g.getBuildingManager();
        List<BuildingsStacks> stacks = buildings.getStacksView();
        long[] held = new long[stacks.size()];
        for (int i = 0; i < held.length; i++) held[i] = stacks.get(i).getUnderConstruction();
        check("the city has stacks enough to put three on site (" + held.length + ")", held.length >= SITE_COUNTS[SITE_COUNTS.length - 1]);

        int[] first = fx(() -> {
            putSitesOn(buildings, SITE_COUNTS[1]);
            bench.drawFrameKept(true, false);
            bench.framePasses();
            return bench.frameCounts();
        });
        int tabMade = first[0];
        System.out.printf("  the first draw made %d nodes through Kept%n", tabMade);
        check("the first draw made the tab's nodes (" + tabMade + ") and handed none back", tabMade > 0 && first[1] == 0);

        // Every state, twice, each time in another order (7 and 5 are coprime to 12): the nodes stay, and the kept tab equals the new one.
        int states = 2 * 2 * SITE_COUNTS.length;
        int differ = 0, countWrong = 0, madeAny = 0, drawn = 0, shots = 0, shotsSame = 0, shotsAlike = 0, tabMoved = 0;
        String firstDiffer = null;
        int nextShot = 0;
        for (int k = 0; k < 2 * states; k++) {
            final int idx = k < states ? (k * 7) % states : (k * 5 + 3) % states;
            final boolean open = idx % 2 == 1, inCity = idx / 2 % 2 == 0;
            final int sites = SITE_COUNTS[idx / 4 % SITE_COUNTS.length];
            final boolean shoot = inCity && k >= nextShot && shots < 3;
            if (shoot) {
                shots++;
                nextShot = k + 7;
            }
            Object[] r = fx(() -> {
                List<javafx.scene.Node> before = bench.frameKids();
                putSitesOn(buildings, sites);
                bench.drawFrameKept(inCity, open);
                bench.framePasses();
                int[] c = bench.frameCounts();
                boolean same = before.equals(bench.frameKids());
                List<String> kept = bench.frameSignature();
                int[] keptPx = shoot ? bench.framePixels() : null;
                bench.showFreshFrame(inCity, open);
                List<String> fresh = bench.frameSignature();
                int[] freshPx = shoot ? bench.framePixels() : null;
                bench.restoreKeptFrame();
                return new Object[]{firstDifference(kept, fresh), keptPx, freshPx, c, same, bench.tabCount().getText()};
            });
            int[] c = (int[]) r[3];
            drawn++;
            if (c[0] != 0 || c[1] != tabMade) madeAny++;
            if (!(boolean) r[4]) tabMoved++;
            if (!String.valueOf(sites).equals(r[5])) countWrong++;
            if (r[0] != null) {
                differ++;
                if (firstDiffer == null) firstDiffer = "state " + idx + " (open " + open + ", in the city " + inCity + ", " + sites + " site(s)), " + r[0];
            }
            if (r[1] != null) {
                int[] kp = (int[]) r[1], fp = (int[]) r[2];
                if (java.util.Arrays.equals(kp, fp)) shotsSame++;
                if (alike(kp, fp)) shotsAlike++;
                else System.out.println("  tab pixels differ at state " + idx + ": " + pixelDifference(kp, fp));
            }
        }
        if (firstDiffer != null) System.out.println("  first difference: " + firstDiffer);
        check("after the first, each of " + drawn + " draws hands back every node (" + tabMade + ") and makes none, through every state ("
                + madeAny + " drew otherwise)", madeAny == 0);
        check("...and the nodes are the same objects in the same box (" + tabMoved + " moved)", tabMoved == 0);
        check("the tab's count is the number of sites the city has, in every state (" + countWrong + " wrong)", countWrong == 0);
        check("the kept tab's signature equals the new one's in every state (" + differ + " differ)", differ == 0);
        System.out.printf("  %d of %d pictures the very same pixels%n", shotsSame, shots);
        check("the kept tab is the same picture as the new one at three states, to SHADE_LEVELS (" + shotsAlike + " of " + shots + ")", shots == 3 && shotsAlike == shots);

        // One figure made wrong by hand: seen, and set right by the next kept draw.
        Object[] spoilt = fx(() -> {
            putSitesOn(buildings, SITE_COUNTS[2]);
            bench.drawFrameKept(true, true);
            bench.framePasses();
            String was = bench.spoilFrame();
            bench.framePasses();
            List<String> kept = bench.frameSignature();
            int[] keptPx = bench.framePixels();
            bench.showFreshFrame(true, true);
            List<String> fresh = bench.frameSignature();
            int[] freshPx = bench.framePixels();
            bench.restoreKeptFrame();
            bench.drawFrameKept(true, true);
            bench.framePasses();
            List<String> mended = bench.frameSignature();
            return new Object[]{was, firstDifference(kept, fresh), alike(keptPx, freshPx), firstDifference(mended, fresh)};
        });
        check("the tab's count made wrong by hand (\"" + spoilt[0] + "\") parts its signature from the new tab's", spoilt[0] != null && spoilt[1] != null);
        check("...and its picture", !(boolean) spoilt[2]);
        check("...and the next kept draw sets it right again", spoilt[3] == null);

        // A second draw with nothing new writes nothing; the counter sees these nodes (a panel opened or folded between the draws is written).
        int wrote = 0, seen = 0;
        String wroteFrom = null;
        for (int idx = 0; idx < states; idx++) {
            final int at = idx;
            Object[] w = fx(() -> {
                boolean inCity = at / 2 % 2 == 0, open = at % 2 == 1;
                putSitesOn(buildings, SITE_COUNTS[at / 4 % SITE_COUNTS.length]);
                bench.drawFrameKept(inCity, open);
                bench.framePasses();
                KeptBench.Sets s = bench.frameSets(inCity, open);
                bench.framePasses();
                // ...and the draw after the count of sites moved, which does write: the tab's count and its words.
                putSitesOn(buildings, SITE_COUNTS[(at / 4 + 1) % SITE_COUNTS.length]);
                KeptBench.Sets moved = bench.frameSets(inCity, open);
                return new Object[]{s, moved};
            });
            KeptBench.Sets s = (KeptBench.Sets) w[0], moved = (KeptBench.Sets) w[1];
            wrote += s.count();
            if (wroteFrom == null && s.count() > 0) wroteFrom = "state " + idx + ": " + s.first();
            seen += moved.count();
        }
        if (wroteFrom != null) System.out.println("  written: " + wroteFrom);
        check("a second kept draw of the tab in the same state sets no style, text, graphic, padding or width (" + wrote + " in " + states + " states)", wrote == 0);
        check("...and a draw after the count of sites moved does set the tab's count (" + seen + " writes in " + states + " states): the counter sees the tab", seen >= states);

        // The pointer: the tab drawn again under a pointer that has not moved keeps the look the pointer gives it, and loses it with the pointer.
        String[] looks = fx(() -> {
            putSitesOn(buildings, SITE_COUNTS[1]);
            bench.drawFrameKept(true, false);
            bench.framePasses();
            javafx.scene.Node tab = bench.tab();
            String rest = tab.getStyle();
            tab.getOnMouseEntered().handle(null);
            String hover = tab.getStyle();
            tab.getOnMouseExited().handle(null);
            KeptBench.hover(tab, true);
            bench.drawFrameKept(true, false);
            String under = tab.getStyle();
            KeptBench.hover(tab, false);
            bench.drawFrameKept(true, false);
            String away = tab.getStyle();
            // ...and with the panel open the tab is lit whether the pointer is over it or not.
            bench.drawFrameKept(true, true);
            String lit = tab.getStyle();
            return new String[]{rest, hover, under, away, lit};
        });
        check("the tab drawn again under a still pointer keeps its hover look, and loses it when the pointer goes",
                !looks[0].equals(looks[1]) && looks[2].equals(looks[1]) && looks[3].equals(looks[0]));
        check("...and drawn with the panel open it has that look with the pointer away", looks[4].equals(looks[1]));

        // The tooltip is the same object across draws, its text following the count and the panel.
        Object[] tips = fx(() -> {
            putSitesOn(buildings, SITE_COUNTS[0]);
            bench.drawFrameKept(true, false);
            Object tab0 = KeptBench.tooltipOf(bench.tab());
            String none = ((javafx.scene.control.Tooltip) tab0).getText();
            putSitesOn(buildings, SITE_COUNTS[1]);
            bench.drawFrameKept(true, false);
            String one = ((javafx.scene.control.Tooltip) KeptBench.tooltipOf(bench.tab())).getText();
            putSitesOn(buildings, SITE_COUNTS[2]);
            bench.drawFrameKept(true, true);
            javafx.scene.control.Tooltip tab3 = (javafx.scene.control.Tooltip) KeptBench.tooltipOf(bench.tab());
            return new Object[]{tab0 == tab3, none, one, tab3.getText(), tab3.getShowDelay().toMillis()};
        });
        System.out.println("  the tab says: \"" + tips[1] + "\" / \"" + tips[2] + "\" / \"" + tips[3] + "\"");
        check("the tab's tooltip is the same object across draws", (boolean) tips[0]);
        check("...the tab's words follow the count (nothing on site, 1 site, 3 sites) and the panel (open, then fold)",
                tips[1].toString().contains("nothing on site") && tips[2].toString().contains("1 site.") && tips[3].toString().contains("3 sites")
                        && tips[1].toString().contains("open the panel") && tips[3].toString().contains("fold the panel"));
        check("...and the delay is the tab's own 300 ms (" + tips[4] + ")", (double) tips[4] == 300);

        // The clicks: the handlers are set at every draw on both sides; fired, when the city's prefs file is the scratch city's.
        boolean scratch = cityIsScratch(g);
        Object[] clicks = fx(() -> {
            bench.drawFrameKept(true, false);
            boolean there = bench.tab().getOnMouseClicked() != null && bench.tab().getOnMouseEntered() != null && bench.tab().getOnMouseExited() != null;
            bench.showFreshFrame(true, false);
            boolean built = bench.tab().getOnMouseClicked() != null;
            bench.restoreKeptFrame();
            bench.drawFrameKept(true, false);
            boolean again = bench.tab().getOnMouseClicked() != null;
            if (!scratch) return new Object[]{there, built, again, null};
            // The tab's click opens the panel (the prefs flip; the frame is the window's to place, which the bench has not).
            bench.tab().getOnMouseClicked().handle(null);
            boolean opened = bench.frameOpen();
            bench.tab().getOnMouseClicked().handle(null);
            boolean folded = !bench.frameOpen();
            return new Object[]{there, built, again, opened && folded};
        });
        check("the tab has its click handler after a kept draw, after one built new and after the kept draw again",
                (boolean) clicks[0] && (boolean) clicks[1] && (boolean) clicks[2]);
        if (clicks[3] == null) System.out.println("  the city's folder is not the scratch city's: the clicks are not fired");
        else check("...fired, the tab opens and folds the panel (prefs saved in the scratch city)", (boolean) clicks[3]);

        // Put back what the section moved.
        fx(() -> {
            for (int i = 0; i < held.length; i++) stacks.get(i).setUnderConstruction(held[i]);
            return null;
        });
    }

    /** A pace on a clock moved by hand, run past a full window: at pace, or short of the rung (a rung of 50 by months of 120 ms as ClockCheck's falls, the rest by a city that runs at two fifths of it). */
    static ClockPace paceFor(double rung, boolean short_) {
        ClockCheck.Sim s = new ClockCheck.Sim();
        if (short_) {
            if (rung == 50) {
                s.speed = rung;
                s.monthMs = m -> 120;
            } else {
                s.spm = .5;
                s.speed = rung * .4;
            }
        } else {
            s.speed = rung;
            s.monthMs = m -> 5;
        }
        while (s.elapsed < ClockPace.SHORT_WINDOW + .5) s.step();
        return s.pace;
    }

    /** The header drawn kept and laid out, as the clock's redraw leaves it. */
    static void drawHeader(KeptBench bench) throws Exception {
        bench.drawChromeKept();
        bench.chromePasses();
    }

    /** Section 98 (UP7): real header pace at/short of every rung uses speed-only amber or rung colour, fixed unclipped width, stationary neighbours and one changed write. */
    static void up7Speed(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 98: the speed's reading is the speed reached, alone and in amber, in one width ---");
        double[] rungs = KeptBench.speedRungs();
        String pace = "-fx-font-family: " + Palette.mono() + "; -fx-font-size: 11px; -fx-text-fill: " + Palette.TEXT_HEAD + ";";
        String amber = "-fx-font-family: " + Palette.mono() + "; -fx-font-size: 11px; -fx-text-fill: " + Palette.WARN + ";";

        // What the window measured: the widest rung's words and the widest reached text, in the label's own font.
        double widestWords = 0, widestReached = 0;
        String wordsOf = "", reachedOf = "";
        for (int i = 0; i < rungs.length; i++) {
            double w = KeptBench.speedTextWidth(KeptBench.speedWords(i));
            if (w > widestWords) {
                widestWords = w;
                wordsOf = KeptBench.speedWords(i);
            }
        }
        for (String text : ClockPace.reachedTexts(rungs[rungs.length - 1])) {
            double w = KeptBench.speedTextWidth(text);
            if (w > widestReached) {
                widestReached = w;
                reachedOf = text;
            }
        }
        double fixed = fx(() -> {
            bench.clock(true, null);
            bench.screen(CHROME_SCREENS[0]);
            bench.speed(0);
            bench.pace(paceFor(rungs[0], false));
            drawHeader(bench);
            return bench.speedWidth();
        });
        System.out.printf("  measured in the label's own font: the widest rung words %s %.2f px, the widest reached text %s %.2f px; the window holds %.1f px%n",
                wordsOf, widestWords, reachedOf, widestReached, fixed);
        check("the reading's one width is the widest text it can show, and never under 34 (" + fixed + ")",
                fixed >= Math.max(34, Math.max(widestWords, widestReached)) && fixed < Math.max(34, Math.ceil(Math.max(widestWords, widestReached))) + 1);

        // At pace, every rung: the label as it was before - min width 34, the old style, the same words - at the one width, never clipped.
        StringBuilder atPace = new StringBuilder();
        int[] widthWrong = {0}, clipped = {0}, notOld = {0}, styleWrong = {0}, wordsWrong = {0}, reachedWrong = {0};
        double[] xs = new double[rungs.length * 3];
        double[] clockWidth = new double[rungs.length];
        for (int i = 0; i < rungs.length; i++) {
            final int rung = i;
            Object[] r = fx(() -> {
                bench.clock(true, null);
                bench.speed(rung);
                ClockPace p = paceFor(rungs[rung], false);
                bench.pace(p);
                drawHeader(bench);
                String words = KeptBench.speedWords(rung);
                javafx.scene.control.Label label = bench.speedLabel();
                double[] old = bench.speedOldWay(words);
                double[] x = {bench.headerChildX(1), bench.headerChildX(2), bench.headerChildX(3)};
                return new Object[]{label.getText(), label.getStyle(), label.getWidth(), bench.speedClipped(), old, bench.speedHeight(),
                        p.reached(words, rungs[rung]), x, bench.headerChild(0).getBoundsInParent().getWidth()};
            });
            String words = KeptBench.speedWords(rung);
            double[] old = (double[]) r[4];
            if (!words.equals(r[0])) wordsWrong[0]++;
            if (!pace.equals(r[1])) styleWrong[0]++;
            if ((double) r[2] != fixed) widthWrong[0]++;
            if ((boolean) r[3]) clipped[0]++;
            if (old[0] != (double) r[2] || old[1] != (double) r[5]) notOld[0]++;
            if (r[6] != null) reachedWrong[0]++;
            System.arraycopy((double[]) r[7], 0, xs, rung * 3, 3);
            clockWidth[rung] = (double) r[8];
            atPace.append(String.format(java.util.Locale.ROOT, " %s %.1f/%.1f", words, r[2], old[0]));
        }
        System.out.println("  at pace, the label's width / a label made the old way:" + atPace);
        check("at pace, at every rung, the reading is the rung's words in the header's colour (" + wordsWrong[0] + " words and " + styleWrong[0] + " styles wrong)",
                wordsWrong[0] == 0 && styleWrong[0] == 0 && reachedWrong[0] == 0);
        check("...laid out at the one width (" + widthWrong[0] + " rungs not)", widthWrong[0] == 0);
        check("...and exactly as a label made the old way is (min width 34, the old style, the same words): the same width and height (" + notOld[0] + " rungs not)",
                notOld[0] == 0);
        check("...and no reading's words are clipped (" + clipped[0] + " rungs)", clipped[0] == 0);

        // Short of the rung, every rung: the speed reached alone, in amber, at the one width, and the tiles where they were.
        StringBuilder shortWords = new StringBuilder();
        int shortWordsWrong = 0, shortStyleWrong = 0, shortWidthWrong = 0, shortClipped = 0, tilesMoved = 0, withRung = 0;
        for (int i = 0; i < rungs.length; i++) {
            final int rung = i;
            Object[] r = fx(() -> {
                bench.clock(true, null);
                bench.speed(rung);
                ClockPace p = paceFor(rungs[rung], true);
                bench.pace(p);
                drawHeader(bench);
                String words = KeptBench.speedWords(rung);
                javafx.scene.control.Label label = bench.speedLabel();
                double[] x = {bench.headerChildX(1), bench.headerChildX(2), bench.headerChildX(3)};
                return new Object[]{label.getText(), label.getStyle(), label.getWidth(), bench.speedClipped(), p.reached(words, rungs[rung]), x,
                        bench.headerChild(0).getBoundsInParent().getWidth()};
            });
            String words = KeptBench.speedWords(rung);
            if (r[4] == null || !r[4].equals(r[0])) shortWordsWrong++;
            if (!amber.equals(r[1])) shortStyleWrong++;
            if ((double) r[2] != fixed) shortWidthWrong++;
            if ((boolean) r[3]) shortClipped++;
            if (String.valueOf(r[0]).contains(words) || String.valueOf(r[0]).contains("·")) withRung++;
            double[] x = (double[]) r[5];
            for (int k = 0; k < 3; k++) if (x[k] != xs[rung * 3 + k]) tilesMoved++;
            if ((double) r[6] != clockWidth[rung]) tilesMoved++;
            shortWords.append(' ').append(words).append("->").append(r[0]);
        }
        System.out.println("  short of the rung, what the label reads:" + shortWords);
        check("short of the rung, at every rung, the reading is pace.reached() alone, with no rung beside it (" + shortWordsWrong + " wrong, " + withRung + " with the rung)",
                shortWordsWrong == 0 && withRung == 0);
        check("...in amber (WARN) and nothing else changed in its style (" + shortStyleWrong + " wrong)", shortStyleWrong == 0);
        check("...at the one width (" + shortWidthWrong + " rungs not), never clipped (" + shortClipped + ")", shortWidthWrong == 0 && shortClipped == 0);
        check("...and the clock block's width and the money block's, the tiles' and the rating's x are the same as at pace (" + tilesMoved + " moved)", tilesMoved == 0);

        // Stopped: the rung, whatever the pace says.
        Object[] stopped = fx(() -> {
            bench.clock(false, null);
            bench.speed(rungs.length - 1);
            bench.pace(paceFor(rungs[rungs.length - 1], true));
            drawHeader(bench);
            return new Object[]{bench.speedLabel().getText(), bench.speedLabel().getStyle()};
        });
        check("with the clock stopped the reading is the rung in the header's colour, though the pace was short", KeptBench.speedWords(rungs.length - 1).equals(stopped[0]) && pace.equals(stopped[1]));

        // The kept header against a header built new, at pace and short, at every rung.
        int signDiffer = 0;
        String firstDiffer = null;
        for (int i = 0; i < rungs.length; i++) {
            for (boolean short_ : new boolean[]{false, true}) {
                final int rung = i;
                final boolean isShort = short_;
                String d = fx(() -> {
                    bench.clock(true, null);
                    bench.speed(rung);
                    bench.pace(paceFor(rungs[rung], isShort));
                    drawHeader(bench);
                    List<String> kept = bench.chromeSignature();
                    bench.showFreshChrome();
                    List<String> fresh = bench.chromeSignature();
                    bench.restoreKeptChrome();
                    return firstDifference(kept, fresh);
                });
                if (d != null) {
                    signDiffer++;
                    if (firstDiffer == null) firstDiffer = "rung " + KeptBench.speedWords(rung) + (isShort ? " short" : " at pace") + ", " + d;
                }
            }
        }
        if (firstDiffer != null) System.out.println("  first difference: " + firstDiffer);
        check("the kept header's signature equals a header built new, at pace and short, at every rung (" + signDiffer + " differ)", signDiffer == 0);

        // A header drawn again writes nothing on the reading; so does paintSpeed() with it unchanged; a flip writes its words and its colour once each.
        int top = rungs.length - 1;
        KeptBench.Sets[] sets = fx(() -> {
            bench.clock(true, null);
            bench.speed(top);
            bench.pace(paceFor(rungs[top], false));
            drawHeader(bench);
            KeptBench.Sets again = bench.speedSets(() -> bench.drawChromeKept());
            bench.chromePasses();
            KeptBench.Sets repaint = bench.speedSets(bench::paintSpeed);
            bench.pace(paceFor(rungs[top], true));
            KeptBench.Sets toShort = bench.speedSets(bench::paintSpeed);
            KeptBench.Sets repaintShort = bench.speedSets(bench::paintSpeed);
            bench.pace(paceFor(rungs[top], false));
            KeptBench.Sets toPace = bench.speedSets(bench::paintSpeed);
            bench.pace(paceFor(rungs[top], true));
            KeptBench.Sets drawnShort = bench.speedSets(() -> bench.drawChromeKept());
            KeptBench.Sets drawnShortAgain = bench.speedSets(() -> bench.drawChromeKept());
            return new KeptBench.Sets[]{again, repaint, toShort, repaintShort, toPace, drawnShort, drawnShortAgain};
        });
        check("a second header draw at pace writes nothing on the reading (" + sets[0].count() + ")", sets[0].count() == 0);
        check("paintSpeed() with the reading unchanged writes nothing, at pace and short (" + sets[1].count() + ", " + sets[3].count() + ")",
                sets[1].count() == 0 && sets[3].count() == 0);
        check("a flip from pace to short sets the words once and the style once (" + sets[2].count() + ")", onceEach(sets[2]));
        check("...and back sets them once each (" + sets[4].count() + ")", onceEach(sets[4]));
        check("...and a header draw that finds the pace short sets them once each, the next draw nothing (" + sets[5].count() + ", " + sets[6].count() + ")",
                onceEach(sets[5]) && sets[6].count() == 0);

        fx(() -> {
            bench.pace(new ClockPace());
            bench.clock(true, null);
            bench.speed(3);
            return null;
        });
    }

    /** Whether a draw wrote the reading's words once and its style once, and nothing else. */
    static boolean onceEach(KeptBench.Sets s) {
        boolean words = false, style = false;
        for (String line : s.first()) {
            if (line.startsWith("x1 ") && line.contains(" text: ")) words = true;
            if (line.startsWith("x1 ") && line.contains(" style: ")) style = true;
        }
        if (s.count() != 2 || !words || !style) System.out.println("      " + s.count() + " written: " + s.first());
        return s.count() == 2 && words && style;
    }

    /** Section 103 (FB2): cause KL1 quote, KS1-UI header/bar, BF1-K Partners/Search and KS1-Gov recurring-line regressions independently of the played city path. */
    static void fb2Repairs(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 103: the geometry and retention repairs of FB2, each caused on its own ---");

        for (KeptBench.BlankLabels labels : fx(bench::blankLabelsProbe)) {
            String name = labels.name();
            check("fixture: " + name + " first rendered real words through its native skin", labels.rendered());
            check(name + " retains every node through blank, repeated blank, raw text return and redraw (" + labels.made() + " made)",
                    labels.identities() && labels.made() == 0);
            String[] phases = {"made blank", "drawn blank again", "given words by raw setText", "drawn with words again"};
            for (int i = 0; i < phases.length; i++) {
                String difference = firstDifference(labels.signatures().get(i * 2), labels.signatures().get(i * 2 + 1));
                check(name + ", " + phases[i] + ", has a page built new's exact native signature", difference == null, difference);
            }
            check(name + " has a page built new's exact pixels in all four states", labels.pixels());
            check(name + " leaves its real Text graphic visible", labels.graphic());
        }

        // KL1: the buyback ladder is the same picture while what moved is under the picture's resolution.
        int[] ladder = fx(bench::ladderProbe);
        String[] cities = {"nothing taken", "part of it taken"};
        for (int k = 0; k < 2; k++) {
            String city = "the buyback ladder with " + cities[k];
            check(city + ", told a quote whose faces moved by 1.4e-8 of themselves, stays the nodes it was", ladder[k * 4] == 1);
            check(city + ", told that quote, shows what a ladder built new and told it shows", ladder[k * 4 + 2] == 1);
            check(city + ", told a quote whose faces moved by a hundredth, draws again", ladder[k * 4 + 1] == 1);
            check(city + ", told that quote, shows what a ladder built new and told it shows", ladder[k * 4 + 3] == 1);
        }

        // ...and a bar that moves by less than the picture's quantum is the bar it was, and by more is drawn again (one holder's face, written to a tenth of a trillion).
        KeptBench.LadderQuantum quantum = fx(bench::ladderQuantumProbe);
        check("fixture: one holder's face moves its bar by " + quantum.tinyPx() + " pixel in one telling and " + quantum.bigPx() + " in the other, either side of the quantum ("
                + quantum.quantum() + ")", quantum.tinyPx() < quantum.quantum() && quantum.quantum() < quantum.bigPx());
        check("the buyback ladder whose one bar moved by a hundredth of a pixel stays the nodes it was, and shows what a ladder built new and told it shows",
                quantum.tinyKept() && quantum.tinyEqualsNew());
        check("...and when that bar moved by half a pixel it is drawn again, and shows what a ladder built new and told it shows", quantum.bigRedrawn() && quantum.bigEqualsNew());

        // KS1-UI: a header tile's hidden wordings and sparkline stand where a tile built new leaves them.
        List<List<String>> tile = fx(bench::headerTileProbe);
        int shown = 0, hiddenAfter = 0;
        for (int i = 0; i < tile.size(); i += 2) {
            boolean longestOn = tile.get(i).stream().anyMatch(l -> l.contains("Label \"D$1,000,000,000.00 per US$ and a good") && !l.contains(" hidden"));
            if (longestOn) shown++;
            else hiddenAfter++;
        }
        check("fixture: the header tile shows its longest wording at some widths and hides it at others (" + shown + " and " + hiddenAfter + " of "
                + tile.size() / 2 + ")", shown > 0 && hiddenAfter > 0);
        int tileDiffer = 0;
        String tileFirst = null;
        for (int i = 0; i + 1 < tile.size(); i += 2) {
            String d = firstDifference(tile.get(i), tile.get(i + 1));
            if (d != null) {
                tileDiffer++;
                if (tileFirst == null) tileFirst = "width " + i / 2 + ", " + d;
            }
        }
        check("the header tile told the same words at each width equals a tile built new at that width (" + tileDiffer + " of " + tile.size() / 2 + " differ)",
                tileDiffer == 0, tileFirst);

        // KS1-UI (HW1's Your rate): a SegmentBar's tick whose name comes and goes.
        List<List<String>> bar = fx(bench::segmentBarProbe);
        int named = 0, unnamed = 0;
        for (int i = 0; i < bar.size(); i += 2) {
            if (bar.get(i).stream().anyMatch(l -> l.contains("Label \"the dial 3.00%\""))) named++;
            else unnamed++;
        }
        check("fixture: the bar's dial tick is named in some states and not in others (" + named + " and " + unnamed + " of " + bar.size() / 2 + ")",
                named > 0 && unnamed > 0);
        int barDiffer = 0;
        String barFirst = null;
        for (int i = 0; i + 1 < bar.size(); i += 2) {
            String d = firstDifference(bar.get(i), bar.get(i + 1));
            if (d != null) {
                barDiffer++;
                if (barFirst == null) barFirst = "state " + i / 2 + ", " + d;
            }
        }
        check("the bar whose dial tick comes and goes equals a bar built new in each state (" + barDiffer + " of " + bar.size() / 2 + " differ)",
                barDiffer == 0, barFirst);

        // BF1-K: Partners' chart's buyer-entry triangles, moved a fraction of a pixel from one telling to the next.
        int[][] triangles = fx(() -> bench.partnersChartProbe(SHADE_LEVELS));
        StringBuilder moved = new StringBuilder();
        int triangleDiffer = 0, notDrawn = 0;
        for (int[] t : triangles) {
            if (t[0] < 0) notDrawn++;
            else if (t[0] > 0) triangleDiffer++;
            moved.append(' ').append(t[0]);
        }
        check("fixture: Partners' chart is drawn at the one size in every telling (" + notDrawn + " not)", notDrawn == 0);
        check("Partners' chart told other places for the buyers to join is the same picture as one built new, to the pixel (pixels that differ:" + moved + ")",
                triangleDiffer == 0 && notDrawn == 0);

        // BF1-K: Search's rows whose price, move and held words come and go (the empty ones have their own nodes).
        List<List<String>> rows = fx(bench::fundRowsProbe);
        check("fixture: Search's rows are told words that come and go (the kept page reads differently in the second state than the first)",
                !rows.get(0).equals(rows.get(2)));
        int rowDiffer = 0;
        String rowFirst = null;
        for (int i = 0; i + 1 < rows.size(); i += 2) {
            String d = firstDifference(rows.get(i), rows.get(i + 1));
            if (d != null) {
                rowDiffer++;
                if (rowFirst == null) rowFirst = "state " + i / 2 + ", " + d;
            }
        }
        check("Search's rows whose price, move and held words come and go equal rows built new in each state (" + rowDiffer + " of " + rows.size() / 2
                + " differ)", rowDiffer == 0, rowFirst);

        // KS1-Gov: the lines of the Government Overview that leave and come back are kept while they are away.
        KeptBench.RowsProbe gov = fx(bench::governmentRowsProbe);
        String madeEach = java.util.Arrays.toString(gov.made());
        check("fixture: the lines made their nodes when they first came, and the lines never seen before made theirs (made, a state each: " + madeEach + ")",
                gov.made()[1] > 0 && gov.made()[5] > 0);
        check("the lines that came back made no node, the ring's slices, the key's rows, the bridge's steps and the statement's rows among them (" + madeEach + ")",
                gov.made()[3] == 0 && gov.made()[4] == 0);
        check("...and the lines away made none either (" + madeEach + "), nor did a redraw of an unchanged state (" + java.util.Arrays.toString(gov.madeAgain()) + ")",
                gov.made()[2] == 0 && java.util.Arrays.stream(gov.madeAgain()).sum() == 0);
        // ...and a scope that parks more rows than it can lets go the ones asked for longest ago, not an arbitrary few (REV-FB2-1): a step named with
        // its figure ("Bought land with D$12.4M of reserves") is asked once and parks a row under a key never asked again.
        int[] cull = fx(bench::parkedCullProbe);
        check("fixture: more one-off lines are parked than a scope can hold (" + cull[1] + " against " + cull[2] + ")", cull[1] > cull[2]);
        check("the recurring lines asked again after the one-offs filled the scope were kept, not let go with them (" + cull[0] + " made anew)", cull[0] == 0);
        int govDiffer = 0;
        String govFirst = null;
        for (int i = 0; i + 1 < gov.signatures().size(); i += 2) {
            String d = firstDifference(gov.signatures().get(i), gov.signatures().get(i + 1));
            if (d != null) {
                govDiffer++;
                if (govFirst == null) govFirst = "state " + i / 2 + ", " + d;
            }
        }
        check("the page of lines that come and go equals a page built new in each state (" + govDiffer + " of " + gov.signatures().size() / 2 + " differ)",
                govDiffer == 0, govFirst);
    }

    /**
     * A full KeptCheck's objects leave at least a quarter of its suite heap for the next pages (KP2c): the live heap after release, less the
     * render targets the software renderer keeps on it (FS5, GB5's star 5: the box's Monocle draws in software, where a canvas's pixels are
     * int[] on the heap, 1,554-1,719 MiB live there against the PC's 1,379 with the same objects; Direct3D keeps them in video memory).
     */
    static final double KEPT_HEAP_SHARE = .75;

    /** Return this diagnostic frame before the final GC, so its roots cannot inflate the heap reading. */
    private static void rendererCacheControls(KeptBench bench) throws Exception {
        var retiredFixture = fx(KeptBench::retiredRendererFixture);
        check("fixture: the actual rail attaches with every button and no timer of its own (UX2: the minimap and its pump went)",
                retiredFixture.started() && retiredFixture.stopped());
        fx(() -> null);
        System.gc();
        System.gc();
        check("a held fixture UI releases its completed bench", retiredFixture.bench().get() == null && retiredFixture.ui().get() != null);
        retiredFixture.drop();
        fx(() -> null);
        System.gc();
        System.gc();
        check("nothing in the rail retains a dropped fixture UI", retiredFixture.ui().get() == null);
        boolean refusedFx = fx(() -> {
            try { KeptBench.releaseIdleEffectImages(); return false; }
            catch (IllegalStateException expected) { return true; }
        });
        check("the cache release refuses the FX thread", refusedFx);
        KeptBench.BitmapPicture picture = fx(bench::bitmapCachePicture);
        int[] original = fx(picture::pixels);
        var viewport = fx(picture::viewport);
        check("fixture: the real ScrollPane skin caches its viewport", fx(viewport::isCache));
        var fixtureCaches = fx(picture::caches);
        var mainPicture = fx(bench::pixels);
        var signature = fx(bench::signature);
        var nodes = fx(bench::nodesOnPage);
        var flags = fx(() -> nodes.stream().map(n -> n.isCache() + "/" + n.getCacheHint()).toList());
        var targetsBefore = fx(bench::canvasTargetIdentities);
        KeptBench.Page policy = fx(bench::policy);
        int[] counters = fx(() -> bench.counts(policy));
        int[] invalid = KeptBench.invalidateBitmapImages(fixtureCaches);
        check("the real viewport owns a bitmap, and invalidate releases that bitmap", invalid[6] > 0 && invalid[7] == 0);
        int[] idle = KeptBench.releaseIdleEffectImages();
        System.out.printf("  effect image pools: %d; idle %d -> %d; locked %d -> %d%n",
                idle[0], idle[1], idle[2], idle[3], idle[4]);
        check("fixture: invalidating the real viewport returned an image to the idle pool", idle[0] > 0 && idle[1] > 0);
        check("idle effect images release without changing the locked-image count", idle[2] == 0 && idle[3] == idle[4]);
        var caches = fx(bench::bitmapCaches);
        int[] released = KeptBench.releaseRendererImages(caches);
        System.out.printf("  retained node bitmap caches: %d; images %d -> %d; idle %d -> %d; locked %d -> %d%n",
                released[5], released[6], released[7], released[1], released[2], released[3], released[4]);
        check("the retained node graph has reconstructible bitmaps, and invalidation clears them", released[6] > 0 && released[7] == 0);
        check("a renderer-cache purge preserves the kept page's signature and every node identity",
                signature.equals(fx(bench::signature)) && nodes.equals(fx(bench::nodesOnPage)));
        check("bitmap invalidation changes no retained node's cached flag or hint",
                flags.equals(fx(() -> nodes.stream().map(n -> n.isCache() + "/" + n.getCacheHint()).toList())));
        check("a renderer-cache purge preserves the exact Canvas render targets", !targetsBefore.isEmpty() && targetsBefore.equals(fx(bench::canvasTargetIdentities)));
        check("a renderer-cache purge changes no Policy draw counter", java.util.Arrays.equals(counters, fx(() -> bench.counts(policy))));
        check("the kept page's exact picture survives bitmap invalidation", java.util.Arrays.equals(mainPicture, fx(bench::pixels)));
        check("the real viewport and its Canvas picture survive invalidation", java.util.Arrays.equals(original, fx(picture::pixels))
                && fx(() -> picture.viewport() == viewport && viewport.isCache()));
        fx(() -> { picture.state("state B, deliberately changed"); return null; });
        check("the viewport fixture really changes its picture", !java.util.Arrays.equals(original, fx(picture::pixels)));
        fx(() -> { picture.state("state A"); return null; });
        check("the viewport's original state redraws the exact original pixels", java.util.Arrays.equals(original, fx(picture::pixels)));
        int[] recreated = KeptBench.releaseRendererImages(fixtureCaches);
        check("normal rendering recreates the viewport bitmap, which releases again", recreated[6] > 0 && recreated[7] == 0 && recreated[2] == 0);
        int[] finalRelease = KeptBench.releaseRendererImages(caches);
        check("the final heap sample starts with reconstructible bitmap and idle caches empty", finalRelease[7] == 0 && finalRelease[2] == 0);
    }

    /**
     * Section 107: what UX7 added to Build's pages, last of the pages so that no section above is at another month for it: the pages opened
     * wide (the Overview's columns, the catalogue's one table), the card put away, every filter, the city's own, every sort, the families
     * folded and unfolded, and the page wide and back.
     */
    static void buildOpened(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 107: Build's pages wide, and every filter, sort and fold (UX7) ---");
        final String cat = BuildAdvice.HEALTHCARE;
        try {
            List<String> names = fx(() -> {
                KeptBench.Page probe = bench.build("probe", cat, java.util.Map.of());
                bench.home(probe);
                bench.drawKept(probe);
                bench.passes();
                return bench.buildCardNames();
            });
            check("a city category, wide, has tiles to order from (" + names.size() + ")", names.size() >= 2);
            if (names.size() < 2) return;
            KeptBench.Page wideOverview = fx(() -> bench.build("the Build Overview, wide", BuildAdvice.OVERVIEW, java.util.Map.of()));
            KeptBench.Page wideCity = fx(() -> bench.build("Build, " + cat + ", wide, orders dialled up, a card and its details open", cat,
                    java.util.Map.of(names.get(0), 3L, names.get(1), 2L), java.util.Set.of(names.get(0))));
            KeptBench.Page wideIndustry = fx(() -> bench.build("Build, " + BuildAdvice.INDUSTRY + ", wide", BuildAdvice.INDUSTRY, java.util.Map.of()));
            for (KeptBench.Page p : List.of(wideOverview, wideCity, wideIndustry)) {
                fx(() -> {
                    bench.home(p);
                    bench.drawKept(p);
                    bench.passes();
                    return null;
                });
                pageShows(g, bench, p, 107);
            }
            fx(() -> { bench.narrow(true); return null; });
            KeptBench.Page page = fx(() -> bench.build("the Build screen", BuildAdvice.OVERVIEW, java.util.Map.of()));
            List<Choice> choices = new ArrayList<>();
            choices.add(choice("a tile picked on " + cat, b -> pickAndType(b, page, cat, 0, "")));
            choices.add(choice("...and the card put away", b -> b.buildPick(null) ? null : "no card"));
            choices.add(choice("the page " + BuildAdvice.INDUSTRY + " opened", b -> { b.buildOpen(BuildAdvice.INDUSTRY); return null; }));
            for (String f : KeptBench.buildFilters()) choices.add(choice("the filter " + f, b -> { b.buildShow(f, false); return null; }));
            choices.add(choice("the city's own alone", b -> { b.buildShow(KeptBench.buildFilters().get(0), true); return null; }));
            choices.add(choice("everything again", b -> { b.buildShow("ALL", false); return null; }));
            for (String by : KeptBench.buildSorts()) choices.add(choice("sorted " + by, b -> { b.buildSort(by); return null; }));
            choices.add(choice("the families folded", b -> { b.buildSort("ORDER"); b.buildFold(true); return null; }));
            choices.add(choice("...and the page wide", b -> { b.narrow(false); return null; }));
            choices.add(choice("...the families unfolded there", b -> { b.buildFold(false); return null; }));
            choices.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
            pageReshapedCaused(g, bench, page, 107, choices);
        } finally {
            fx(() -> { bench.narrow(false); return null; });
        }
    }

    /** Section 102: the kept sweep's remaining draw, drag and retention conditions, each caused here. */
    static void kp2cMends(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 102: unchanged state stays put, a press survives greying, retired pages are released ---");
        fx(() -> {
            KeptBench.Page page = bench.infrastructure();
            bench.home(page);
            bench.drawKept(page);
            bench.passes();
            bench.showFresh(page);
            bench.restoreKeptPage();
            return null;
        });
        int roots = fx(bench::comparisonRoots);
        check("restored comparisons keep no saved page, boxes or pools (" + roots + ")", roots == 0);
        boolean[] state = fx(bench::drawEndState);
        check("an unchanged greyed button and grid change no property or constraint identity", state[0]);
        check("the draw that omits optional state and constraints resets all of them", state[1]);
        check("the following draw resets nothing again", state[2]);
        check("a kept vitals cell from another maker receives the last cell's look on every draw", fx(bench::foreignVitalsCell));
        boolean[] interactions = fx(bench::keptPageInteractions);
        check("the Rankings page starts with its four row handlers and hand cursor", interactions[0]);
        check("...two kept redraws preserve all four handlers and the same row picture's hand", interactions[1]);
        check("History starts with its action button's hand cursor", interactions[2]);
        check("...two kept redraws preserve that same action button's hand", interactions[3]);
        // UX2: the strip's figures are a label, a figure and a short line - their sparklines (0.7.23 to UX2) went with the 84 px header.
        check("the strip starts with no sparkline in its figures (UX2)", interactions[4]);
        check("...and two kept redraws make none", interactions[5]);
        check("Pieces.sparkline starts mouse-transparent when pooled directly", interactions[6]);
        check("...two kept redraws preserve that same directly pooled sparkline's transparency", interactions[7]);
        int[] layouts = fx(bench::sizeAndMarginSets);
        check("an unchanged icon and HBox margin request no layout (" + layouts[0] + ")", layouts[0] == 0);
        check("the sweep counts an equal raw Region.setPrefSize (" + layouts[1] + ")", layouts[1] > 0);
        check("the sweep counts an equal raw HBox.setMargin (" + layouts[2] + ")", layouts[2] > 0);
        boolean[] drag = fx(() -> {
            KeptBench.Page p = bench.central("the policy rate", DIALS);
            bench.home(p);
            // Nothing staged, as Policy's page opened (KeptBench.policyOpen drops the staged set): The dials share Policy's, and keep what was staged.
            bench.policyDrop();
            // A release on the dial redraws the screen registered last (UserInterface.redraw()), which for a player is the Bank tab the dial is on: the Bank tab is shown through its
            // real show, as section 91 does (UX23, slice 19: left to the section before, Build, the release drew Build, the next kept draw met another screen and forgot the pool, and the
            // thumb read was the retired node's).
            bench.showBank();
            bench.drawKept(p);
            bench.passes();
            javafx.scene.control.Slider bar = bench.policySliders().get(0);
            double step = bar.getBlockIncrement(), city = bar.getValue();
            double hand = city + (city + 2 * step <= bar.getMax() ? step : -step);
            double next = city + 2 * (hand - city);
            KeptBench.press(bar);
            bar.setValueChanging(true);
            bar.setValue(hand);
            double held = bar.getValue();
            double heldShown = bar.getMin() + Math.round((held - bar.getMin()) / step) * step;
            bar.getScene().getRoot().setDisable(true);
            bench.policyStage("policy", next);
            bench.drawKept(p);
            boolean grey = bar.isDisabled() && KeptBench.held(bar) && bar.getValue() == held;
            bar.getScene().getRoot().setDisable(false);
            bench.drawKept(p);
            boolean active = bench.policySliders().get(0) == bar && KeptBench.held(bar) && bar.getValue() == held;
            KeptBench.release(bar);
            Double staged = bench.policyStaged().get("policy");
            boolean released = !KeptBench.held(bar) && staged != null && Math.abs(staged - heldShown) < 1e-9;
            bench.policyDrop();
            bench.drawKept(p);
            return new boolean[]{grey, active, released, bar.getValue() == city};
        });
        check("a real policy thumb holds through a greyed draw during its drag", drag[0]);
        check("...and through un-greying and a further draw in the same drag", drag[1]);
        check("...release commits the held value and ends the hold", drag[2]);
        check("...dropping the staged choice follows the city again", drag[3]);
        java.lang.ref.WeakReference<javafx.scene.layout.Pane> retired = fx(bench::retiredPicture);
        java.lang.ref.WeakReference<javafx.scene.Node> chrome = fx(bench::retiredChrome);
        fx(() -> { bench.release(); return null; });
        fx(() -> null); // FS5: complete queued restoreScroll work before measuring live ownership.
        var vm = java.lang.management.ManagementFactory.getPlatformMXBean(com.sun.management.HotSpotDiagnosticMXBean.class);
        check("fixture: soft-only renderer images have zero GC retention age", "0".equals(vm.getVMOption("SoftRefLRUPolicyMSPerMB").getValue()));
        // Soft references have one collection's grace; the second collection removes soft-only orphan pool images.
        System.gc();
        System.gc();
        long warm = java.lang.management.ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
        rendererCacheControls(bench);
        fx(() -> null);
        System.gc();
        System.gc();
        check("the repaint counter does not keep a retired picture alive", retired.get() == null);
        check("a no-stage chrome scene releases the fresh header after restore", chrome.get() == null);
        long used = java.lang.management.ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
        System.out.printf("  live heap with reconstructible renderer caches warm: %.1f MiB; normalized: %.1f MiB%n", warm / 1048576.0, used / 1048576.0);
        // FS5 (GB5's star 5): what the kept pages hold, on either renderer - the live heap less the canvases' render targets where the renderer
        // keeps them on it (software: the box), weighed on the canvases the kept screens hold (KeptBench.canvasTargets()).
        long[] targets = fx(bench::canvasTargets);
        String renderer = fx(KeptBench::renderer);
        long onHeap = Math.max(0, targets[3]);
        System.out.printf("  KeptCheck live heap after release: %.1f MiB of %d MiB; the renderer %s; %d canvases held, %d with a render target, %d of them on the heap, %.1f MiB;"
                + " the objects %.1f MiB%n", used / 1048576.0, AllChecks.HEAP_MB, renderer, targets[0], targets[1], targets[2], onHeap / 1048576.0, (used - onHeap) / 1048576.0);
        check("fixture: the canvases the kept screens hold are found and their render targets read (" + targets[0] + " found, " + targets[1] + " with a target)",
                targets[1] > 0);
        check("the full kept check's objects leave a quarter of AllChecks.HEAP_MB free (the live heap, less the render targets a software renderer keeps on it)",
                used - onHeap < AllChecks.HEAP_MB * 1048576L * KEPT_HEAP_SHARE);
    }

    public static void main(String[] args) throws Exception {
        if (Boolean.getBoolean("keptcheck.fundOnly")) {
            heldFundOwnershipFixture();
            System.out.println(fails == 0 ? "KeptCheck: fund ownership fixture ALL OK" : "KeptCheck: " + fails + " FAILED");
            System.exit(fails);
        }
        System.out.println("=== KeptCheck: the People page, the chrome, City History, Infrastructure, Services, the land office, Build, the construction page, the Sectors tab, the Bank, Finances, the city's fund, Government, Trade & the World, Policy, the construction tab kept between redraws, the speed's reading, the clock never rebuilding a rail screen, and the research screens (study UP4, UP2, KP1, KP2, KP3, KP4, KP5, KP6, KP7, UP7, R5) ===");
        String down = startJavaFx();
        if (down != null) {
            System.out.println("skipped: the JavaFX toolkit cannot start here (" + down + "); the page needs it to be laid out");
            System.exit(0);
        }
        if (System.getProperty("keptcheck.kan1Pictures") != null) {
            try {
                kan1Pictures(System.getProperty("keptcheck.kan1Pictures"));
            } catch (Throwable failure) {
                failure.printStackTrace();
                fails++;
            } finally {
                Platform.exit();
            }
            System.exit(fails);
        }
        if (Boolean.getBoolean("keptcheck.gss1Only")) {
            // GSS1's caused place fixtures alone, beside MA2's (whose bottom intent the foot rule keeps).
            try {
                governmentPlaceProof();
                footPlaceProof();
            } catch (Throwable failure) {
                failure.printStackTrace();
                fails = Math.max(1, fails);
            }
            System.out.println(fails == 0 ? "KeptCheck: caused GSS1 fixtures ALL OK" : "KeptCheck: " + fails + " FAILED");
            Platform.exit();
            System.exit(fails);
        }
        boolean paperOnly = Boolean.getBoolean("keptcheck.paperOnly");
        try {
            if (!paperOnly) {
                constructionGaugeProof();
                governmentFoldBandProof();
            }
            KeptPaperFixture.proof();
        } catch (Throwable failure) {
            failure.printStackTrace();
            Platform.exit();
            System.exit(Math.max(1, fails));
            return;
        }
        if (paperOnly || Boolean.getBoolean("keptcheck.kcp1Only")) {
            System.out.println(fails == 0 ? "KeptCheck: caused KCP1 fixtures ALL OK" : "KeptCheck: " + fails + " FAILED");
            Platform.exit();
            System.exit(fails);
        }
        governmentPlaceProof();
        footPlaceProof();
        Game g = playedCity(GameFiles.scratch("keptcheck"));
        KeptBench bench = fx(() -> new KeptBench(g));
        try {
            governmentGutterProof(g);
            walkAxisProof(g);
            emptyBookPinProof();
            System.out.printf("a city played to month %d: %,d people%n", g.getMonth(), g.getPopulationManager().getPopulation());
            mainSections(g, bench);
        } catch (Throwable failure) {
            failure.printStackTrace();
            Platform.exit();
            System.exit(Math.max(1, fails));
        }
    }

    /**
     * KeptCheck's city, Danzik: LongPlaytest's probe city, today's (probeTodayCity(); R1g: the playtest founds the 1900 city since, and
     * this one's sections assert what a city founded the default way has, every discovery known and its equipment fitted), its minimum
     * wage pinned at the going rate, played CITY_MONTHS by the advisor.
     * KeptTimingCheck costs its pages on the same city. WHY the pin (WG1-D, 2026-11-10; FS5): it was put there for two lines that read what
     * this city's path gave (section 68's Government Overview, now KeptTimingCheck's, and a Trade pixel line, now BF1-K's caused probe), and
     * since FS4 and FS5 no section's premise is the city's; it stays for the city's size. On its own floor the city reached month 605 with
     * 7,066 people (FS5, on main 4f1056f11), against 2,075 pinned, and KeptTimingCheck's budgets are set on the pinned city's pages.
     */
    static Game playedCity(GameFiles files) throws Exception {
        Game g = fx(() -> LongPlaytest.probeTodayCity(files, null));
        fx(() -> {
            g.getLabourMarket().setMinimumWage(g.getLabourMarket().getGoingRate());
            return null;
        });
        fx(() -> {
            LongPlaytest.probePlay(g, CITY_MONTHS);
            return null;
        });
        return g;
    }

    /* =====================================================================
       Section 115 (HO5): the households' homes, kept - THEIR HOMES on Household money (its four figures, its stage rows and its two sentences)
       and the families' two books on Lending (THE FAMILIES' CARDS and THE FAMILIES' MORTGAGES), wide and in the panel, each held across a month
       ===================================================================== */

    /** Lending's two cards of the families, by their titles (BankScreen.cardBookCard(), mortgageBookCard()). */
    static final String FAMILIES_CARDS = "THE FAMILIES' CARDS", FAMILIES_MORTGAGES = "THE FAMILIES' MORTGAGES";

    /** Whether a page says a figure as the screen words it (PeopleScreen.homeFigures): its label, and close after the label its value and its note. */
    static boolean saysFigure(List<String> words, String[] figure) {
        int at = words.indexOf(figure[0]);
        if (at < 0) return false;
        List<String> near = words.subList(at, Math.min(words.size(), at + 6));
        return near.contains(figure[1]) && near.contains(figure[2]);
    }

    /** What a month did to the words in view: same scroller and content, with the surviving anchor held (KAN1). */
    static String scrollLost(javafx.scene.control.ScrollPane before, javafx.scene.Node content, KeptScrollReading reading, javafx.scene.control.ScrollPane now) {
        return reading.lost(now, 1.5);
    }

    /**
     * A page held across UX20_MONTHS months, scrolled to its foot first (where the homes stand): after each month's redraw `fault` finds the page's words
     * not what the view of that month gives (null when they are), the nodes that say `kept` are the nodes they were, the scroll is where it was put, and the
     * page equals one built new. `view` reads the model's figures the page is of, to say whether it moved.
     */
    static void homesMonths(Game g, KeptBench bench, KeptBench.Page page, java.util.function.Supplier<javafx.scene.control.ScrollPane> scroller, String what, List<String> kept,
                            java.util.function.Supplier<String> view,
                            java.util.function.Function<List<String>, String> fault, int[] scrolls) throws Exception {
        homesMonths(g, bench, page, scroller, what, kept, view, fault, scrolls, () -> bench.drawKept(page));
    }

    /** ...each month's redraw made by `redraw`: the Bank's through its real show path (bankDraw, GSS1), the hold on the place a month's redraw has in the game. */
    static void homesMonths(Game g, KeptBench bench, KeptBench.Page page, java.util.function.Supplier<javafx.scene.control.ScrollPane> scroller, String what, List<String> kept,
                            java.util.function.Supplier<String> view,
                            java.util.function.Function<List<String>, String> fault, int[] scrolls, Runnable redraw) throws Exception {
        arrive(bench, page);
        String first = fx(() -> againstNewHeld(bench, page, false));
        check(what + ": the page as first drawn equals a page built new", first == null, String.valueOf(first));
        boolean tall = fx(() -> {
            javafx.scene.control.ScrollPane sc = scroller.get();
            boolean t = sc != null && sc.getContent() != null && sc.getContent().getBoundsInLocal().getHeight() > sc.getViewportBounds().getHeight() + 20;
            if (sc != null) {
                sc.setVvalue(t ? 1 : 0);
                bench.passes();
            }
            return t;
        });
        boolean none = fx(() -> scroller.get() == null || scroller.get().getContent() == null);
        int said = 0, moved = 0, same = 0, held = 0;
        List<String> wrong = new ArrayList<>(), differ = new ArrayList<>(), lost = new ArrayList<>(), remade = new ArrayList<>();
        for (int m = 1; m <= UX20_MONTHS; m++) {
            Object[] r = fx(() -> {
                javafx.scene.control.ScrollPane before = scroller.get();
                javafx.scene.Node content = before == null ? null : before.getContent();
                KeptScrollReading v = KeptScrollReading.take(before);
                List<javafx.scene.Node> nodes = new ArrayList<>();
                for (String k : kept) nodes.add(bench.shownNode(k));
                String viewWas = view.get();
                month(g);
                redraw.run();
                bench.passes();
                String viewNow = view.get();
                List<String> shown = bench.shownWords();
                List<String> made = new ArrayList<>();
                for (int i = 0; i < kept.size(); i++) if (nodes.get(i) == null || nodes.get(i) != bench.shownNode(kept.get(i))) made.add(kept.get(i));
                String faultNow = fault.apply(shown);
                String[] scrollLoss = {null};
                String difference = againstNewHeld(bench, page, false,
                        () -> scrollLoss[0] = none ? null : scrollLost(before, content, v, scroller.get()));
                return new Object[]{faultNow, !viewWas.equals(viewNow), made, scrollLoss[0], difference};
            });
            if (r[0] == null) said++;
            else if (wrong.size() < 3) wrong.add("month " + g.getMonth() + ": " + r[0]);
            if ((boolean) r[1]) moved++;
            @SuppressWarnings("unchecked") List<String> made = (List<String>) r[2];
            if (made.isEmpty()) same++;
            else if (remade.size() < 3) remade.add("month " + g.getMonth() + ": " + made);
            if (r[3] == null) held++;
            else if (lost.size() < 3) lost.add("month " + g.getMonth() + ": " + r[3]);
            if (r[4] != null) differ.add("month " + g.getMonth() + ": " + r[4]);
        }
        System.out.printf("  %s over %d months: the view moved in %d, the page said the view's words in %d, the nodes %s the same in %d, the scroll held in %d%s%n",
                what, UX20_MONTHS, moved, said, kept, same, held, none ? " (the bench lays this page out with no scroller)" : tall ? " (scrolled to the foot)" : " (the page fits the window)");
        check(what + ": after each month's redraw the page says the view's words (" + said + " of " + UX20_MONTHS + "; the view " + (moved > 0 ? "moved in " + moved + " of them, and the page moved with it"
                : "did not move in any of them, so the words stayed") + ")", said == UX20_MONTHS, String.join(" | ", wrong));
        check(what + ": ...the nodes that say " + kept + " are the same nodes after every month (" + same + " of " + UX20_MONTHS + ")", same == UX20_MONTHS, String.join(" | ", remade));
        if (!none) check(what + ": ...the visible words hold their place after every month (" + held + " of " + UX20_MONTHS + (tall ? ", at the foot" : ", the page fits the window") + ")", held == UX20_MONTHS, String.join(" | ", lost));
        if (tall && held == UX20_MONTHS) scrolls[0]++;
        check(what + ": ...and the redraw and the next equal a page built new at each month (" + differ.size() + " differ" + (differ.isEmpty() ? "" : ": " + differ.get(0)) + ")", differ.isEmpty());
    }

    /** THEIR HOMES on Household money in one form: what the page carries of the view, then held across a month. */
    static void homesOnMoney(Game g, KeptBench bench, String form, boolean panel, int[] scrolls) throws Exception {
        System.out.println("\n--- 115: THEIR HOMES on Household money " + form + " ---");
        KeptBench.Page money = fx(() -> bench.householdMoney("Household money, THEIR HOMES " + form));
        arrive(bench, money);
        List<String> words = fx(bench::shownWords);
        List<String[]> figures = fx(bench::homeFigures), stages = fx(bench::homeStageWords);
        List<String> sentences = fx(bench::homeSentences);
        System.out.println("  " + figures.stream().map(f -> f[0] + " " + f[1] + " (" + f[2] + ")").toList() + " " + stages.stream().map(s -> s[0] + " " + s[1]).toList());
        check("Household money " + form + ": the page carries THEIR HOMES and its four figures' labels (" + figures.stream().map(f -> f[0]).toList() + ")",
                words.contains("THEIR HOMES") && figures.size() == 4 && figures.stream().allMatch(f -> words.contains(f[0])));
        List<String> unsaid = figures.stream().filter(f -> !saysFigure(words, f)).map(f -> String.join(" | ", f)).toList();
        check("Household money " + form + ": ...each said with the value and the note PeopleScreen.homeFigures gives the view now", unsaid.isEmpty(), unsaid.toString());
        check("Household money " + form + ": ...its three stage rows say who owns by stage as stageWords has it (" + stages.stream().map(s -> s[1]).toList() + ")",
                stages.size() == 3 && stages.stream().allMatch(s -> words.contains(s[0]) && words.contains(s[1])));
        check("Household money " + form + ": ...and its two sentences are the owners' book and the month's movers as the screen words them",
                sentences.size() == 2 && sentences.stream().allMatch(words::contains), sentences.stream().filter(s -> !words.contains(s)).toList().toString());
        homesMonths(g, bench, money, bench::shownScroller, "Household money " + form + ", THEIR HOMES",
                figures.stream().map(f -> f[0]).collect(java.util.stream.Collectors.toCollection(() -> new ArrayList<>(List.of("THEIR HOMES")))),
                () -> bench.homeFigures().stream().map(java.util.Arrays::toString).collect(java.util.stream.Collectors.joining(" ")) + bench.homeStageWords().stream()
                        .map(java.util.Arrays::toString).collect(java.util.stream.Collectors.joining(" ")) + bench.homeSentences(),
                shown -> {
                    List<String> missing = new ArrayList<>();
                    if (!shown.contains("THEIR HOMES")) missing.add("THEIR HOMES");
                    for (String[] f : bench.homeFigures()) if (!saysFigure(shown, f)) missing.add(String.join(" | ", f));
                    for (String[] s : bench.homeStageWords()) if (!shown.contains(s[0]) || !shown.contains(s[1])) missing.add(String.join(" | ", s));
                    for (String s : bench.homeSentences()) if (!shown.contains(s)) missing.add(s);
                    return missing.isEmpty() ? null : "the page lacks " + missing;
                }, scrolls);
    }

    /** The families' two books on Lending in one form: the two titles and their figures, then held across a month. */
    static void homesOnLending(Game g, KeptBench bench, String form, int[] scrolls) throws Exception {
        System.out.println("\n--- 115: the families' two books on Lending " + form + " ---");
        KeptBench.Page lending = fx(() -> bench.bank("the Bank's Lending page, the families' books " + form, "pages", "Lending", false));
        arrive(bench, lending);
        List<String> words = fx(bench::shownWords);
        check("Lending " + form + ": the page carries both of the families' cards, the cards' before the mortgages'", words.contains(FAMILIES_CARDS) && words.contains(FAMILIES_MORTGAGES)
                && words.indexOf(FAMILIES_CARDS) < words.indexOf(FAMILIES_MORTGAGES), words.contains(FAMILIES_CARDS) + " " + words.contains(FAMILIES_MORTGAGES));
        java.util.function.Function<List<String>, String> says = shown -> {
            HousingView.Homes h = HousingView.homes(g);
            HousingView.Credit k = h.credit();
            List<String> want = List.of(FAMILIES_CARDS, FAMILIES_MORTGAGES, Money.money(k.cardBook()), Money.money(k.mortgageBook()),
                    Money.ratePerYear(k.cardRate()) + " · the cap " + Money.ratePct(k.cardCap()), Money.ratePerYear(h.owning().bookRate()));
            List<String> missing = want.stream().filter(w -> !shown.contains(w)).toList();
            return missing.isEmpty() && shown.indexOf(FAMILIES_CARDS) < shown.indexOf(FAMILIES_MORTGAGES) ? null : "the page lacks " + missing;
        };
        check("Lending " + form + ": ...the books' big figures and rates are the view's now (the card book, the mortgage book, the card's rate under its cap, the book's rate)",
                says.apply(words) == null, String.valueOf(says.apply(words)));
        homesMonths(g, bench, lending, bench::shownScroller, "Lending " + form + ", the families' two books",
                List.of(FAMILIES_CARDS, FAMILIES_MORTGAGES, "owed on the families' cards", "owed on the families' homes", "Its rate today"), () -> HousingView.credit(g) + " " + HousingView.owning(g).bookRate(),
                says, scrolls, () -> bankDraw(bench));
    }

    /**
     * Section 115 (HO5): the households' homes are kept. On the city KeptCheck plays, with owners who owe on their homes and a card book and a mortgage book
     * (asserted first; with none the section says so and stops), THEIR HOMES on Household money - its four figures with the value and the note
     * PeopleScreen.homeFigures gives the view, its stage rows, its two sentences - and Lending's THE FAMILIES' CARDS and THE FAMILIES' MORTGAGES, in the panel and
     * wide: a month played and the page redrawn says the new month's figures, its nodes are the nodes they were, the scroll is where it was put and the page equals
     * a page built new (KeptBench's own comparison, againstNewHeld). Wide, the bench lays Household money's page out with no scroller, so there is no scroll to hold there (printed, not asserted).
     */
    static void homesKept(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 115: the households' homes are kept (HO5): THEIR HOMES on Household money and the families' two books on Lending, wide and in the panel, across a month ---");
        HousingView.Homes city = fx(() -> HousingView.homes(g));
        HousingView.Owning o = city.owning();
        HousingView.Credit k = city.credit();
        System.out.printf("  the city at month %d: %,.0f owners of %,.0f households, who owe %s on their homes; the mortgage book %s, the card book %s; %,.1f homes sold this month, %,.1f listed%n",
                g.getMonth(), o.owners(), o.households(), Money.money(o.owed()), Money.money(k.mortgageBook()), Money.money(k.cardBook()), city.market().soldHomes(), city.market().listed());
        check("fixture: the city has owners who owe on their homes", o.owners() > 0 && o.owed() > 0, o.owners() + " owners owe " + o.owed());
        check("fixture: ...and a mortgage book and a card book at the bank", k.mortgageBook() > 0 && k.cardBook() > 0, k.mortgageBook() + " and " + k.cardBook());
        if (!(o.owners() > 0 && o.owed() > 0 && k.mortgageBook() > 0 && k.cardBook() > 0)) {
            System.out.println("  section 115 stops here: this city has no owners or no book to keep");
            return;
        }
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        int[] scrolls = {0};
        for (boolean panel : new boolean[]{true, false}) {
            String form = panel ? "in the panel" : "wide";
            fx(() -> {
                bench.narrow(panel);
                return null;
            });
            try {
                homesOnMoney(g, bench, form, panel, scrolls);
                homesOnLending(g, bench, form, scrolls);
            } finally {
                fx(() -> {
                    bench.narrow(false);
                    return null;
                });
            }
        }
        System.out.println("  the pages long enough to scroll whose scroll was held: " + scrolls[0]);
    }

    /* =====================================================================
       UX21 S8a, sections 108 to 112: the pages the batch redrew, kept - Sectors' three tabs, a sector's The month and Investors (wide and in the
       panel), Infrastructure's four modes and the land office's two tabs - each drawn month after month against a page built new, then reshaped
       ===================================================================== */

    /** The sectors' plants held (BusinessInvestment.holdSector) so that no industry arrives mid-section; the keys held, to release. */
    static List<String> holdPlants(Game g) {
        List<String> held = new ArrayList<>();
        for (Sector sector : g.getSectors().all()) {
            if (!g.getBusinessInvestment().isHeld(sector.key())) {
                g.getBusinessInvestment().holdSector(sector.key());
                held.add(sector.key());
            }
        }
        return held;
    }

    /** A scroll put to a pixel. */
    interface Put { void to(double px) throws Exception; }

    /**
     * Section 114 (UX23, slice 18): the pages docked beside the panel, each drawn in the panel (a window short enough that its cards are taller than the room beside the
     * panel, so the dock scrolls), a month played and drawn again: every node of the dock is one it had (none new), and the dock's scroll is at its pixel. Who pays and a
     * promise's page (Policy's), Pull down's picker with a word typed in its find box (kept as the same box with the same word) and its staging card (Construction's).
     */
    static void dockedKept() throws Exception {
        System.out.println("\n--- 114: the docked pages (UX23, slice 18): Who pays, a promise's page, Pull down's picker and its staging card each kept across a month, the dock's scroll at its pixel ---");
        GameFiles files = GameFiles.scratch("keptcheck-docks");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        Game town = fx(() -> LongPlaytest.probeTodayCity(files, null));
        fx(() -> {
            LongPlaytest.probePlay(town, 14);
            return null;
        });
        PolicyBench p = new PolicyBench(town);
        try {
            p.frame.size(1280, 560);
            p.open("Taxes", "Sales");
            dockHeld("Who pays", PolicyBench.WHO_DOCK, p::docked, p::dockScroll, p::dockScrollTo, p::monthKeeps);
            for (String page : List.of("Schools", "Pensions")) {
                p.open("Promises", page);
                dockHeld("Promises > " + page, PolicyBench.PROMISE_DOCK + page, p::docked, p::dockScroll, p::dockScrollTo, p::monthKeeps);
            }
        } finally {
            p.frame.shut();
        }
        ConstructionBench c = new ConstructionBench(town);
        try {
            c.size(1280, 560);
            String own = fx(() -> {
                // The young town has no building of the city's own to pull down, and stands builders' yards and no other depot, so the last is kept (PT1-M4): as ConstructionPageCheck's
                // section 6 does, its depots are scrapped (BuildingsStacks.removeQuantity()) and yards stood to ConstructionPageCheck.YARDS. A yard is the Construction sector's, so Pull down
                // lists it for a buy-out, and a pick of it stages as any kind does.
                BuildingManager bm = town.getBuildingManager();
                BuildingsTemplate yard = bm.getTemplateByName("Builders' Yard"), depot = bm.getTemplateByName("Construction Depot");
                bm.getStack(depot).removeQuantity(bm.getQuantity(depot.getId()));
                if (town.standingToDemolish(yard) < ConstructionPageCheck.YARDS) bm.addStack(yard, ConstructionPageCheck.YARDS - town.standingToDemolish(yard), true);
                return town.demolishable(yard) > 0 && (town.isCitysToDemolish(yard) || town.isBuyOutable(yard)) ? yard.getName() : null;
            });
            check("fixture: the city has a kind to pull down, its builders' yards for a buy-out (" + own + ")", own != null);
            c.fresh();
            c.size(1280, 560);
            c.open();
            c.openTab("Pull down");
            String word = own == null ? "road" : own.substring(0, Math.min(3, own.length())).toLowerCase();
            c.type(word);
            javafx.scene.control.TextField box = c.find();
            dockHeld("Pull down's picker", ConstructionBench.PULL_DOCK, c::docked, c::dockScroll, c::dockScrollTo, c::monthKeeps, c::newInDock);
            check("...and the find box is the same box with what was typed in it (" + word + ")", box != null && box == c.find() && word.equals(c.found()), String.valueOf(c.found()));
            if (own != null) {
                c.type("");
                c.pick(own, false, 1);
                dockHeld("Pull down's staging card (" + own + ")", ConstructionBench.STAGED_DOCK, c::docked, c::dockScroll, c::dockScrollTo, c::monthKeeps, c::newInDock);
                check("...and the staging card's pick stands through the month", own.equals(c.picked()) && ConstructionBench.STAGED_DOCK.equals(c.docked()), String.valueOf(c.picked()));
            }
        } finally {
            c.frame.shut();
        }
    }

    /** One docked page: docked under its key, kept across a month as the same nodes, its scroll (where it has a run) at its pixel. */
    static void dockHeld(String what, String key, Callable<String> docked, Callable<double[]> scroll, Put put, Callable<int[]> keeps) throws Exception {
        dockHeld(what, key, docked, scroll, put, keeps, null);
    }

    /** The same, with a failed count printing the dock's nodes that were new after the month (the page's own reader of them: class, words, style classes). */
    static void dockHeld(String what, String key, Callable<String> docked, Callable<double[]> scroll, Put put, Callable<int[]> keeps, Callable<java.util.List<String>> made) throws Exception {
        String at = docked.call();
        check(what + " docks beside the panel under its own key (" + key + ")", key.equals(at), String.valueOf(at));
        double[] run = scroll.call();
        if (run != null && run[1] > 0) put.to(Math.min(run[1] / 2, 300));
        double[] stood = scroll.call();
        int[] kept = quietly(keeps);
        check("...a month played keeps every node of the dock as the one it had (" + kept[3] + " of " + kept[2] + "; the page under it " + kept[1] + " of " + kept[0] + ")",
                kept[2] > 0 && kept[3] == kept[2], kept[3] + " of " + kept[2] + (made == null || kept[3] == kept[2] ? "" : "; new: " + made.call()));
        double[] after = scroll.call();
        if (run != null && run[1] > 0) {
            check("...and the dock's scroll is at its pixel (" + String.format("%.0f", stood[0]) + " before, " + (after == null ? "none" : String.format("%.0f of a run of %.0f", after[0], after[1])) + " after)",
                    stood != null && after != null && Math.abs(after[0] - Math.max(0, Math.min(stood[0], after[1]))) <= 2, stood == null || after == null ? "none" : stood[0] + " then " + after[0]);
        } else {
            System.out.println("  " + what + ": the cards fit the room beside the panel at this window, so the dock has no scroll to hold");
        }
        check("...and it is still docked under its key", key.equals(docked.call()), String.valueOf(docked.call()));
    }

    /** Sections 108 to 112 (UX21 S8a) and 113 (S8b). */
    static void ux21Pages(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== The pages UX21 redrew: Sectors' tabs, a sector's pages, Infrastructure's modes, the land office's tabs, a sector's The books (108 to 113) ===");
        fx(() -> {
            bench.clock(false, null);
            bench.speed(0);
            bench.narrow(false);
            return null;
        });
        List<String> held = holdPlants(g);
        try {
            sectorTabs(g, bench);
            sectorPagesOfOne(g, bench);
            sectorBooksKept(g, bench);
            infrastructureModes(g, bench);
            landTabs(g, bench);
        } finally {
            for (String key : held) g.getBusinessInvestment().releaseSector(key);
            fx(() -> {
                bench.narrow(false);
                return null;
            });
        }
    }

    /** Section 108: Sectors' three tabs - The economy (a door), The list in each of its three orders, The chain on By stage - kept, and what moves between them. */
    static void sectorTabs(Game g, KeptBench bench) throws Exception {
        List<String> tops = KeptBench.sectorsTops(), orders = KeptBench.sectorsOrders(), views = KeptBench.sectorsChainViews();
        check("fixture: Sectors has three tabs, the list three orders and the chain a view (" + tops + ", " + orders + ", " + views + ")",
                tops.size() == 3 && orders.size() == 3 && !views.isEmpty());
        KeptBench.Page base = fx(bench::sectors);
        List<KeptBench.Page> pages = new ArrayList<>();
        pages.add(fx(() -> bench.withHome(base, "Sectors, " + tops.get(0), () -> bench.sectorsTop(tops.get(0)))));
        for (String order : orders) {
            pages.add(fx(() -> bench.withHome(base, "Sectors, " + tops.get(1) + ", " + order.toLowerCase(java.util.Locale.ROOT), () -> {
                bench.sectorsTop(tops.get(1));
                bench.sectorsOrder(order);
            })));
        }
        pages.add(fx(() -> bench.withHome(base, "Sectors, " + tops.get(2) + ", " + views.get(0).toLowerCase(java.util.Locale.ROOT), () -> {
            bench.sectorsTop(tops.get(2));
            bench.sectorsChainView(views.get(0));
        })));
        for (KeptBench.Page p : pages) pageKeptCaused(g, bench, p, 108);
        for (KeptBench.Page p : List.of(pages.get(0), pages.get(2), pages.get(4))) {
            arrive(bench, p);
            pageShows(g, bench, p, 108);
        }
        SectorKinds kinds = fx(() -> sectorKinds(g));
        List<Choice> moves = new ArrayList<>();
        for (String top : tops) moves.add(choice("the tab " + top, b -> { b.sectorsTop(top); return null; }));
        moves.add(choice("the tab " + tops.get(1) + " again", b -> { b.sectorsTop(tops.get(1)); return null; }));
        for (String order : orders) moves.add(choice("the list " + order.toLowerCase(java.util.Locale.ROOT), b -> { b.sectorsTop(tops.get(1)); b.sectorsOrder(order); return null; }));
        for (String view : views) moves.add(choice("the chain " + view.toLowerCase(java.util.Locale.ROOT), b -> { b.sectorsTop(tops.get(2)); b.sectorsChainView(view); return null; }));
        if (kinds.plain() != null) {
            moves.add(choice("a business opened from the list (" + called(g, kinds.plain()) + ", The month)", on(kinds.plain(), KeptBench.sectorPages().get(0), false)));
            moves.add(choice("...and the list again", b -> { b.sectorsTop(tops.get(1)); return null; }));
        }
        for (boolean panel : new boolean[]{false, true}) {
            fx(() -> {
                bench.narrow(panel);
                return null;
            });
            List<Choice> form = new ArrayList<>(moves);
            form.add(0, choice(panel ? "Sectors in the panel" : "Sectors wide", b -> null));
            pageReshapedCaused(g, bench, base, 108, form);
        }
        fx(() -> {
            bench.narrow(false);
            return null;
        });
    }

    /** Section 109: one business's The month and Investors, wide and in the panel - the share's ladder and its Order book fold kept across a month - and the three pages between each other. */
    static void sectorPagesOfOne(Game g, KeptBench bench) throws Exception {
        final String key = Sectors.RETAIL, name = possessive(called(g, key));
        for (boolean panel : new boolean[]{false, true}) {
            final String form = panel ? " in the panel" : ", wide";
            fx(() -> {
                bench.narrow(panel);
                return null;
            });
            KeptBench.Page month = fx(() -> bench.sectors(name + " The month page" + form, key, KeptBench.sectorPages().get(0), false));
            KeptBench.Page investors = fx(() -> bench.sectors(name + " Investors page" + form, key, "Investors", false));
            pageKeptCaused(g, bench, month, 109);
            pageKeptCaused(g, bench, investors, 109);
            if (!panel) {
                for (KeptBench.Page p : List.of(month, investors)) {
                    arrive(bench, p);
                    pageShows(g, bench, p, 109);
                }
            }
            String shown = String.join("\n", fx(() -> {
                bench.home(investors);
                bench.drawKept(investors);
                bench.passes();
                return bench.signature();
            }));
            check("ITS SHARE is on " + investors.name() + ", once, with its Order book fold shut (the book's rows are not on the page)",
                    occurrences(shown, "\"ITS SHARE\"") == 1 && occurrences(shown, "Order book") >= 1);
            List<Choice> hands = new ArrayList<>();
            hands.add(choice(name + " The month page", on(key, KeptBench.sectorPages().get(0), false)));
            hands.add(choice(name + " The books page", on(key, "The books", false)));
            hands.add(choice(name + " Investors page", on(key, "Investors", false)));
            hands.add(new Choice("the Order book unfolded behind ITS SHARE (the ladder stays above it)", b -> { b.sectorsOpen(key, "Investors", false); b.sectorsShareBook(key, true); return null; }, true));
            hands.add(choice("...and folded again", b -> { b.sectorsShareBook(key, false); return null; }));
            hands.add(choice(name + " Investors page as the statement of its owners", on(key, "Investors", true)));
            hands.add(choice(name + " The month page again", on(key, KeptBench.sectorPages().get(0), false)));
            pageReshapedCaused(g, bench, investors, 109, hands);
            // The fold kept across a month: opened, then the month, and the page is the one built new with the book on it.
            Object[] kept = fx(() -> {
                bench.home(investors);
                bench.sectorsShareBook(key, true);
                bench.drawKept(investors);
                bench.passes();
                java.util.Set<javafx.scene.Node> before = bench.nodesOnPage();
                month(g);
                bench.drawKept(investors);
                bench.passes();
                java.util.Set<javafx.scene.Node> after = bench.nodesOnPage();
                int stay = 0;
                for (javafx.scene.Node n : before) if (after.contains(n)) stay++;
                String d = againstNew(bench, investors);
                bench.sectorsShareBook(key, false);
                return new Object[]{d, stay, before.size()};
            });
            check(name + " Investors page" + form + " with its Order book unfolded keeps its page across a month (" + kept[1] + " of " + kept[2] + " nodes stay) and equals a page built new",
                    kept[0] == null && (int) kept[1] * 10 >= (int) kept[2] * 9);
        }
        fx(() -> {
            bench.narrow(false);
            return null;
        });
    }

    /** The months section 113 steps a page that has to stay the same node through: three, the brief's least. */
    static final int BOOKS_MONTHS = 3;

    /** The Sankey SectorStatements draws for a business's month: what the Picture's pane has to be set to. */
    static Sankey booksSankey(Game g, String key) {
        Sector sector = g.getSectors().byKey(key);
        SectorBooks books = g.getSectorBooks();
        return SectorStatements.sankey(sector.statementFormat(), books.get(sector), books.previous(sector), books.debt(key), SectorFlow.of(g, sector));
    }

    /**
     * Section 113 (UX21 S8b): a business's The books, its Picture and its Statement view, wide and in the panel. Each page is kept across the
     * months and equals a page built new (wide, to the pixel as well); the Picture's Sankey is the same pane set to each month's Sankey; the
     * Statement view with its cash flows unfolded stays unfolded on the same cards at the month's figures; the switch's pick, an open statement
     * and an open note are kept; and a door by an old name ("Cash & debt") lands on its statement, the scroll the player moved on to held.
     */
    static void sectorBooksKept(Game g, KeptBench bench) throws Exception {
        System.out.println("\n=== 113: a sector's The books: the Picture and the Statement view each kept across a month, the switch's pick and an open statement kept (UX21 S8b) ===");
        final String key = fx(() -> sectorKinds(g)).plain();
        check("fixture: the city has a plain business with a plant standing (" + key + ")", key != null);
        if (key == null) return;
        final String name = possessive(called(g, key)), books = KeptBench.sectorPages().get(1);
        try {
            for (boolean panel : new boolean[]{false, true}) {
                final String form = panel ? " in the panel" : ", wide";
                fx(() -> {
                    bench.narrow(panel);
                    return null;
                });
                KeptBench.Page picture = fx(() -> bench.sectors(name + " The books, the Picture" + form, key, books, false));
                KeptBench.Page folded = fx(() -> bench.sectors(name + " The books, the Statement view" + form, key, books, true));
                KeptBench.Page unfolded = fx(() -> bench.withHome(folded, name + " The books, the Statement view with its cash flows unfolded" + form,
                        () -> bench.sectorsCashFold(key, true)));
                for (KeptBench.Page p : List.of(picture, folded, unfolded)) pageKeptCaused(g, bench, p, 113);
                if (!panel) {
                    for (KeptBench.Page p : List.of(picture, unfolded)) {
                        arrive(bench, p);
                        pageShows(g, bench, p, 113);
                    }
                }
                booksPicture(g, bench, key, picture);
                booksStatement(g, bench, key, unfolded);
                booksScrollHeld(g, bench, picture);
                booksScrollHeld(g, bench, unfolded);
                booksDoors(g, bench, key, name + " The month page" + form);
                booksPicks(g, bench, key, name, form, panel);
            }
        } finally {
            fx(() -> {
                bench.narrow(false);
                return null;
            });
        }
    }

    /** Section 113, the Picture: its Sankey is one pane through the months, set to each month's Sankey and painted again where that moved. */
    static void booksPicture(Game g, KeptBench bench, String key, KeptBench.Page picture) throws Exception {
        Object[] r = fx(() -> {
            bench.home(picture);
            bench.drawKept(picture);
            bench.passes();
            List<Pane> first = bench.sankeyPanes();
            if (first.size() != 1 || !(first.get(0) instanceof ham.citybuildersim.ui.SankeyPane pane)) return new Object[]{first.size(), 0, 0, 0, 0};
            Sankey seen = booksSankey(g, key);
            Object painted = KeptBench.painted(pane);
            int same = 0, set = 0, moved = 0, repainted = 0;
            for (int m = 1; m <= BOOKS_MONTHS; m++) {
                month(g);
                bench.drawKept(picture);
                bench.passes();
                List<Pane> now = bench.sankeyPanes();
                if (now.size() == 1 && now.get(0) == pane) same++;
                Sankey model = booksSankey(g, key);
                if (pane.sankey().nodes().equals(model.nodes()) && pane.sankey().links().equals(model.links())) set++;
                Object paintedNow = KeptBench.painted(pane);
                if (!model.nodes().equals(seen.nodes()) || !model.links().equals(seen.links())) {
                    moved++;
                    if (paintedNow != painted) repainted++;
                }
                seen = model;
                painted = paintedNow;
            }
            return new Object[]{first.size(), same, set, moved, repainted};
        });
        System.out.println("  " + picture.name() + ": " + r[0] + " Sankey pane; over " + BOOKS_MONTHS + " months the same node " + r[1] + ", set to the month's " + r[2]
                + ", the Sankey moved " + r[3] + ", painted again " + r[4]);
        check(picture.name() + ": the Picture has one Sankey pane to keep (" + r[0] + ")", (int) r[0] == 1);
        check("...it is the same node at each of " + BOOKS_MONTHS + " months (" + r[1] + ")", (int) r[1] == BOOKS_MONTHS);
        check("...its Sankey is the month's, nodes and links, at each of them (" + r[2] + ")", (int) r[2] == BOOKS_MONTHS);
        check("fixture: the money's Sankey moved in the months watched (" + r[3] + "), so a pane left as it was would be seen", (int) r[3] > 0);
        check("...and the pane was painted again at each month it moved (" + r[4] + " of " + r[3] + ")", r[4].equals(r[3]));
    }

    /**
     * Section 113, the Statement view with its cash flows unfolded: through the months the cards are the same nodes, the cash flows still unfold
     * to every line of the model's statement, and each line's figure is the month's.
     */
    static void booksStatement(Game g, KeptBench bench, String key, KeptBench.Page unfolded) throws Exception {
        final String[] ids = {"sector.books.profit", "sector.books.position", "sector.books.cashflows"};
        Object[] r = fx(() -> {
            bench.home(unfolded);
            bench.drawKept(unfolded);
            bench.passes();
            javafx.scene.Node[] cards = new javafx.scene.Node[ids.length];
            for (int i = 0; i < ids.length; i++) cards[i] = bench.sectorsBooksNode(ids[i]);
            int same = 0, unfoldedLines = 0, figuresRight = 0, lines = 0, differ = 0;
            String missing = null;
            for (int m = 1; m <= BOOKS_MONTHS; m++) {
                month(g);
                bench.drawKept(unfolded);
                bench.passes();
                boolean all = true;
                for (int i = 0; i < ids.length; i++) all &= cards[i] != null && bench.sectorsBooksNode(ids[i]) == cards[i];
                if (all) same++;
                SectorBooks books = g.getSectorBooks();
                SectorStatements.Table full = SectorStatements.cashFlow(books.get(key), books.previous(key));
                ham.citybuildersim.Formats.Unit unit = SectorStatements.unit(full);
                List<String> words = cards[2] == null ? List.of() : KeptBench.wordsUnder(bench.sectorsBooksNode(ids[2]));
                boolean everyLine = true, everyFigure = true;
                for (SectorStatements.Row row : full.rows()) {
                    if (row.kind() != SectorStatements.Kind.LINE || !row.shown() || ham.citybuildersim.ui.BooksBench.leftOff(row, full)) continue;
                    lines++;
                    boolean line = words.stream().anyMatch(w -> w.contains(row.label()));
                    boolean figure = words.contains(ham.citybuildersim.ui.BooksBench.figureOf(row.now(), unit));
                    everyLine &= line;
                    everyFigure &= figure;
                    if ((!line || !figure) && missing == null) missing = "month " + g.getMonth() + ", \"" + row.label() + "\" " + (line ? "" : "line missing ")
                            + (figure ? "" : "figure \"" + ham.citybuildersim.ui.BooksBench.figureOf(row.now(), unit) + "\" missing");
                }
                if (everyLine) unfoldedLines++;
                if (everyFigure) figuresRight++;
                if (againstNew(bench, unfolded) != null) differ++;
            }
            return new Object[]{same, unfoldedLines, figuresRight, lines, differ, missing};
        });
        System.out.println("  " + unfolded.name() + ": over " + BOOKS_MONTHS + " months the same cards " + r[0] + ", unfolded " + r[1] + ", the month's figures " + r[2]
                + " (" + r[3] + " lines read), against a page built new differing " + r[4] + (r[5] == null ? "" : "; first missing: " + r[5]));
        check(unfolded.name() + ": the profit, position and cash flows cards are the same nodes at each of " + BOOKS_MONTHS + " months (" + r[0] + ")", (int) r[0] == BOOKS_MONTHS);
        check("fixture: the unfolded cash flows have lines of their own to read (" + r[3] + ")", (int) r[3] > 0);
        check("...every line of the model's cash flows is on the card at each month, so it is still unfolded (" + r[1] + ")", (int) r[1] == BOOKS_MONTHS);
        check("...each line's figure is the month's, as the statement prints it (" + r[2] + ")", (int) r[2] == BOOKS_MONTHS);
        check("...and each month's page equals a page built new (" + r[4] + " differ)", (int) r[4] == 0);
    }

    /** Section 113: a page shown through the real show method with the player scrolled down it keeps the scroller, and the scroll, when a month lands. */
    static void booksScrollHeld(Game g, KeptBench bench, KeptBench.Page page) throws Exception {
        Object[] r = fx(() -> {
            bench.home(page);
            bench.showSectors();
            bench.passes();
            bench.settle();
            javafx.scene.control.ScrollPane sp = bench.sectorsScroller();
            if (sp == null || sp.getContent() == null) return null;
            double room = sp.getContent().getLayoutBounds().getHeight() - sp.getViewportBounds().getHeight();
            sp.setVvalue(.6);
            bench.passes();
            double put = sp.getVvalue();
            month(g);
            bench.showSectors();
            bench.passes();
            return new Object[]{room, put, bench.sectorsScroller() == sp, sp.getVvalue()};
        });
        if (r == null) {
            check(page.name() + " has a scroller", false);
            return;
        }
        System.out.printf("  %s: %.0f px to scroll; scrolled to %.4f; a month later the same scroller %s, at %.4f%n", page.name(), r[0], r[1], r[2], r[3]);
        check(page.name() + " is longer than its window (" + String.format(java.util.Locale.ROOT, "%.0f", (double) r[0]) + " px to scroll) and took the player's scroll", (double) r[0] > 0 && (double) r[1] > 0);
        check("...a month landing leaves the kept scroller where the player left it (the same scroller, not at the top)", (boolean) r[2] && (double) r[3] > 0);
    }

    /**
     * Section 113, the doors by an old name ("Income", "Balance sheet", "Cash & debt"): each lands The books at its statement in the Statement view, its
     * scroll goes there, and the player scrolled away from it stays away across the next month (the month's redraw does not land again).
     */
    static void booksDoors(Game g, KeptBench bench, String key, String from) throws Exception {
        final String ops = KeptBench.sectorPages().get(0), books = KeptBench.sectorPages().get(1);
        List<String> doors = ham.citybuildersim.ui.BooksBench.sectorStatements();
        check("fixture: the old names are three doors (" + doors + ")", doors.size() == 3);
        for (String door : doors) {
            KeptBench.Page start = fx(() -> bench.sectors(from, key, ops, true));
            fx(() -> {
                bench.home(start);
                bench.showSectors();
                bench.passes();
                bench.sectorsDoor(key, door);
                bench.passes();
                bench.settle();
                return null;
            });
            // The landing's scroll is posted to the toolkit and runs after the call that asked.
            Object[] r = fx(() -> {
                bench.passes();
                bench.settle();
                javafx.scene.control.ScrollPane sp = bench.sectorsScroller();
                if (sp == null || sp.getContent() == null) return null;
                double room = sp.getContent().getLayoutBounds().getHeight() - sp.getViewportBounds().getHeight();
                boolean onIt = bench.sectorsBooksAt() != null && bench.sectorsBooksAt().equals(door) && door.equals(bench.sectorsBooksLanded());
                double landed = sp.getVvalue();
                // The player scrolls on, to a place well away from where the door landed.
                sp.setVvalue(landed < .5 ? .9 : .1);
                bench.passes();
                double put = sp.getVvalue();
                month(g);
                bench.showSectors();
                bench.passes();
                bench.settle();
                double later = sp.getVvalue();
                boolean statement = bench.sectorsBooksNode("sector.books.cashflows") != null;
                return new Object[]{room, onIt, landed, put, bench.sectorsScroller() == sp, later, statement};
            });
            if (r == null) {
                check("the door \"" + door + "\" lands on a page with a scroller", false);
                continue;
            }
            System.out.printf("  the door \"%s\" from %s: landed at %.4f of %.0f px, the player moved on to %.4f, a month later %.4f (same scroller %s)%n",
                    door, from, r[2], r[0], r[3], r[5], r[4]);
            check("the door \"" + door + "\" lands The books in its Statement view at that statement (" + books + ", booksAt and the landing say " + door + ")",
                    (boolean) r[1] && (boolean) r[6]);
            if (door.equals(doors.get(2))) {
                check("fixture: the page is longer than its window (" + String.format(java.util.Locale.ROOT, "%.0f", (double) r[0]) + " px) and the cash flows are down it, "
                        + "so the landing moved the scroll (" + r[2] + ")", (double) r[0] > 0 && (double) r[2] > 0);
            }
            check("...and the next month's redraw leaves the scroller where the player put it, not landing again (put " + r[3] + ", then " + r[5] + ")",
                    (boolean) r[4] && Math.abs((double) r[5] - (double) r[3]) < Math.abs((double) r[5] - (double) r[2]));
        }
    }

    /**
     * Section 113, the switch's pick and what stays open behind it: the Picture and the Statement view picked in turn, the cash flows unfolded and
     * folded, a note and every note opened and closed, an open statement carried through the switch and back, and, in the panel, the wide page and back.
     */
    static void booksPicks(Game g, KeptBench bench, String key, String name, String form, boolean panel) throws Exception {
        final String books = KeptBench.sectorPages().get(1), ops = KeptBench.sectorPages().get(0);
        KeptBench.Page tab = fx(() -> bench.sectors(name + " Sectors tab, a business" + form, key, ops, false));
        int[] note = {0};
        List<Choice> picks = new ArrayList<>();
        picks.add(choice(name + " The books, the Picture", on(key, books, false)));
        picks.add(choice("...the switch picked: the Statement view", on(key, books, true)));
        picks.add(new Choice("the cash flows unfolded", b -> { b.sectorsOpen(key, books, true); b.sectorsCashFold(key, true); return null; }, true));
        picks.add(choice("...and folded to their bottom lines", b -> { b.sectorsCashFold(key, false); return null; }));
        picks.add(new Choice("a note with lines this month opened on the income statement", b -> {
            b.sectorsNote(key, "income", note[0], true);
            return null;
        }, true, false, b -> {
            b.sectorsOpen(key, books, true);
            note[0] = b.sectorsNoteOf(key);
            if (note[0] == 0) return "the income statement has no expandable note this month";
            b.sectorsNote(key, "income", note[0], false);
            return null;
        }));
        picks.add(choice("...the switch picked back to the Picture, the note still open behind it", on(key, books, false)));
        picks.add(choice("...and the Statement view again, the note kept open", on(key, books, true)));
        picks.add(choice("...and the note closed", b -> { b.sectorsNote(key, "income", note[0], false); return null; }));
        picks.add(new Choice("every note opened", b -> { b.sectorsOpen(key, books, true); b.sectorsNotes(key, true); return null; }, true));
        picks.add(choice("...and every note closed", b -> { b.sectorsNotes(key, false); return null; }));
        picks.add(choice("the Picture with the cash flows unfolded behind it", b -> { b.sectorsCashFold(key, true); b.sectorsOpen(key, books, false); return null; }));
        picks.add(choice("...the Statement view again, its cash flows still unfolded", on(key, books, true)));
        picks.add(choice("...and folded again", b -> { b.sectorsCashFold(key, false); return null; }));
        if (panel) {
            picks.add(choice("the Statement view wide", b -> { b.narrow(false); return null; }));
            picks.add(choice("...and back in the panel", b -> { b.narrow(true); return null; }));
        }
        pageReshapedCaused(g, bench, tab, 113, picks);
    }

    /** Section 110: Infrastructure's four modes (Roads, Transit, Freight, Ports), each kept and as the page built new, wide and in the panel, and the strip between them. */
    static void infrastructureModes(Game g, KeptBench bench) throws Exception {
        List<String> modes = KeptBench.infraPages();
        check("fixture: Infrastructure has four modes and no Books (" + modes + ")", modes.size() == 4 && !modes.contains("Books"));
        fx(() -> ensureTransit(g));
        List<KeptBench.Page> pages = new ArrayList<>();
        for (String mode : modes) pages.add(fx(() -> bench.infrastructureAt(mode)));
        for (boolean panel : new boolean[]{false, true}) {
            fx(() -> {
                bench.narrow(panel);
                return null;
            });
            for (KeptBench.Page p : pages) pageKeptCaused(g, bench, p, 110);
            if (!panel) {
                for (KeptBench.Page p : pages) {
                    arrive(bench, p);
                    pageShows(g, bench, p, 110);
                }
            }
            List<Choice> strip = new ArrayList<>();
            for (String mode : modes) strip.add(choice("the " + mode + " mode" + (panel ? ", in the panel" : ", wide"), b -> { b.infraOpen(mode, "All"); return null; }));
            for (String mode : modes) strip.add(choice("...and the " + mode + " mode again", b -> { b.infraOpen(mode, "All"); return null; }));
            pageReshapedCaused(g, bench, pages.get(0), 110, strip);
        }
        fx(() -> {
            bench.narrow(false);
            return null;
        });
    }

    /** Sections 111 and 112: the land office's two tabs - Buy ground with a row's funding unfolded, and Zoning's ground with its picker open - kept, wide and in the panel. */
    static void landTabs(Game g, KeptBench bench) throws Exception {
        // 111: Buy ground with the best plot's funding unfolded in its row (the city short of it, as section 33 leaves it).
        int bought = fx(() -> quietly(() -> bench.landBuyUntilShort(80)));
        List<Integer> ids = fx(bench::landFundingIds);
        System.out.println("  " + (bought >= 0 ? bought + " offers bought through the model until the city fell short of the best one" : "the city was short of the best one already"));
        check("fixture: the city cannot pay for the best plot, so its funding unfolds in its row (" + (ids == null ? "none" : ids.size() + " plot") + ")", ids != null && ids.size() == 1);
        KeptBench.Page buy = fx(bench::land);
        for (boolean panel : new boolean[]{false, true}) {
            final String form = panel ? " in the panel" : ", wide";
            fx(() -> {
                bench.narrow(panel);
                return null;
            });
            pageKeptCaused(g, bench, buy, 111);
            if (ids == null || ids.size() != 1) continue;
            KeptBench.Page funding = fx(() -> bench.withHome(bench.landFunding(ids), "Buy ground with a row's funding unfolded" + form, () -> { }));
            pageKeptCaused(g, bench, funding, 111);
            if (!panel) {
                arrive(bench, funding);
                pageShows(g, bench, funding, 111);
            }
            List<Choice> terms = new ArrayList<>();
            terms.add(choice("the row's funding as stated" + form, b -> null));
            terms.add(choice("its bond's term chooser opened", b -> { b.landTermOpen("bond"); return null; }));
            terms.add(choice("its note's term chooser opened", b -> { b.landTermOpen("bill"); return null; }));
            terms.add(choice("...and the term chooser shut", b -> { b.landTermOpen(null); return null; }));
            pageReshapedCaused(g, bench, funding, 111, terms);
        }
        // 112: the Zoning tab, on the ground with its sector picker open, a zone's page and back - and between the tabs.
        boolean zoned = fx(() -> bench.policyZone(Sectors.AGRICULTURE, .05) & bench.policyZone(Sectors.RETAIL, .02));
        check("fixture: zones stand, so the ground's page has zones to list (" + zoned + ")", zoned);
        KeptBench.Page tab = fx(bench::landZoningTab);
        KeptBench.Page picker = fx(() -> bench.withHome(tab, "the land office's Zoning ground with its picker open", () -> bench.landZoningLine("zoning:pick", true)));
        final String agri = KeptBench.policyZonePage(Sectors.AGRICULTURE);
        for (boolean panel : new boolean[]{false, true}) {
            final String form = panel ? " in the panel" : ", wide";
            fx(() -> {
                bench.narrow(panel);
                return null;
            });
            pageKeptCaused(g, bench, picker, 112);
            pageKeptCaused(g, bench, tab, 112);
            if (!panel) {
                arrive(bench, picker);
                pageShows(g, bench, picker, 112);
            }
            List<Choice> ways = new ArrayList<>();
            ways.add(choice("the Zoning tab's ground" + form, b -> { b.landZoningOpen(null); return null; }));
            ways.add(landZoningFold("the picker opened" + form, "zoning:pick", true, true));
            ways.add(landZoningPage("a zone's page, " + Sectors.AGRICULTURE, agri));
            ways.add(landZoningFold("...the picker shut", "zoning:pick", false, false));
            ways.add(stage("a zone's size staged", "zone:" + Sectors.AGRICULTURE + ":size", .08));
            ways.add(drop("...dropped"));
            ways.add(landZoningPage("the ground again", null));
            ways.add(choice("the Buy ground tab", b -> { b.landBuyTab(); return null; }));
            ways.add(choice("the Zoning tab again", b -> { b.landZoningOpen(null); return null; }));
            pageReshapedCaused(g, bench, tab, 112, ways);
        }
        fx(() -> {
            bench.narrow(false);
            bench.home(bench.land());
            return null;
        });
    }

    /** Every section, in order, on the played city. */
    static void mainSections(Game g, KeptBench bench) throws Exception {
        System.out.println("\n--- 1 and 2: the kept page, month after month, against a page built new ---");
        // The first draw makes the page; it is laid out before the months start.
        int firstMade = fx(() -> {
            bench.drawKept();
            bench.passes();
            return bench.lastMade();
        });
        System.out.printf("  the first draw made %d nodes through Kept%n", firstMade);
        int sameTop = 0, quiet = 0, differ = 0, madeMost = 0;
        Redraws people = new Redraws(firstMade);
        long handedBack = 0;
        String firstDiffer = null;
        List<Integer> shotAt = List.of(1, MONTHS / 2, MONTHS);
        int shotsSame = 0, shotsAlike = 0;
        for (int m = 1; m <= MONTHS; m++) {
            final int at = m;
            Object[] r = fx(() -> {
                Object topBefore = bench.top();
                month(g);
                bench.drawKept();
                bench.passes();
                boolean same = bench.top() == topBefore;
                int made = bench.lastMade(), back = bench.lastKept();
                bench.drawKept();
                bench.passes();
                check("an unchanged People draw creates no node", bench.lastMade() == 0);
                List<String> kept = bench.signature();
                int[] keptPx = shotAt.contains(at) ? bench.pixels() : null;
                bench.showFresh();
                List<String> fresh = bench.signature();
                int[] freshPx = shotAt.contains(at) ? bench.pixels() : null;
                bench.restoreKept();
                return new Object[]{same, made, back, firstDifference(kept, fresh), keptPx, freshPx};
            });
            if ((boolean) r[0]) sameTop++;
            int made = (int) r[1];
            if (made == 0) quiet++;
            madeMost = Math.max(madeMost, made);
            handedBack += (int) r[2];
            people.add(made, (int) r[2]);
            if (r[3] != null) {
                differ++;
                if (firstDiffer == null) firstDiffer = "month " + g.getMonth() + ", " + r[3];
            }
            if (r[4] != null) {
                int[] a = (int[]) r[4], b = (int[]) r[5];
                if (java.util.Arrays.equals(a, b)) shotsSame++;
                if (alike(a, b)) shotsAlike++;
                if (!java.util.Arrays.equals(a, b)) {
                    System.out.println("  pixels differ at month " + g.getMonth() + ": " + pixelDifference(a, b));
                    String to = System.getProperty("keptcheck.out");
                    if (to != null) {
                        png(a, java.nio.file.Path.of(to, "kept-m" + g.getMonth() + ".png"));
                        png(b, java.nio.file.Path.of(to, "new-m" + g.getMonth() + ".png"));
                    }
                }
            }
        }
        System.out.printf("  %d months: %d nodes handed back a month on average; months that made no node: %d; the most made in one: %d%n",
                MONTHS, handedBack / MONTHS, quiet, madeMost);
        check("each month's redraw keeps the page it drew (the same top node, " + sameTop + " of " + MONTHS + ")", sameTop == MONTHS);
        System.out.println("  " + people.quietLine());
        check("each month hands back nine in ten of the nodes it draws again, or more (" + people.counts() + ")", people.holds(HANDED_BACK));
        // ...and the rule catches a page thrown away: People drawn after its pool is let go, as another city opened leaves it.
        int[] thrown = fx(() -> {
            int before = bench.lastMade() + bench.lastKept();
            bench.forgetPeople();
            bench.drawKept();
            bench.passes();
            return new int[]{before, bench.lastMade(), bench.lastKept()};
        });
        Redraws away = new Redraws(thrown[0]);
        away.add(thrown[1], thrown[2]);
        check("the rule fails on People drawn from a pool let go (forgetPeople), a page thrown away (" + away.counts() + ")",
                thrown[0] > 0 && !away.holds(HANDED_BACK));
        if (firstDiffer != null) System.out.println("  first difference: " + firstDiffer);
        check("the kept page's signature equals the new page's at every month (" + differ + " differ)", differ == 0);

        System.out.println("\n--- 3: and its pixels ---");
        System.out.printf("  %d of %d months the very same pixels%n", shotsSame, shotAt.size());
        check("the kept page and the new page are the same picture at " + shotAt.size() + " months, to SHADE_LEVELS ("
                + shotsAlike + ")", shotsAlike == shotAt.size());

        // The fixture that causes a difference: one figure on the kept page made wrong by hand.
        Object[] spoilt = fx(() -> {
            bench.drawKept();
            bench.passes();
            String was = bench.spoil();
            bench.passes();
            List<String> kept = bench.signature();
            int[] keptPx = bench.pixels();
            bench.showFresh();
            List<String> fresh = bench.signature();
            int[] freshPx = bench.pixels();
            bench.restoreKept();
            bench.drawKept();
            bench.passes();
            List<String> mended = bench.signature();
            return new Object[]{was, firstDifference(kept, fresh), alike(keptPx, freshPx), firstDifference(mended, fresh)};
        });
        check("one figure made wrong on the kept page (\"" + spoilt[0] + "\") parts its signature from the new page's",
                spoilt[0] != null && spoilt[1] != null);
        check("...and its picture", !(boolean) spoilt[2]);
        check("...and the next kept draw sets it right again", spoilt[3] == null);

        System.out.println("\n--- 4: what reshapes the page ---");
        String[][] changes = {
                {"the homes fold (every shape by pay tier, where the households' matrix was) opened", "today-homes", "open"},
                {"the work fold (the skill ladder's table, the professions and the posts) opened", "today-work", "open"},
                {"the month card's year view on", "year", "on"},
                {"the homes fold closed", "today-homes", "close"},
                {"the work fold closed", "today-work", "close"},
                {"the month card's year view off", "year", "off"},
        };
        for (String[] c : changes) {
            String d = fx(() -> {
                if (c[1].equals("year")) bench.yearView(c[2].equals("on"));
                else bench.details(c[1], c[2].equals("open"));
                month(g);
                bench.drawKept();
                bench.passes();
                List<String> kept = bench.signature();
                bench.showFresh();
                List<String> fresh = bench.signature();
                bench.restoreKept();
                // ...and a month later, the page drawn over the reshaped one.
                month(g);
                bench.drawKept();
                bench.passes();
                List<String> kept2 = bench.signature();
                bench.showFresh();
                List<String> fresh2 = bench.signature();
                bench.restoreKept();
                String a = firstDifference(kept, fresh), b = firstDifference(kept2, fresh2);
                return a != null ? a : b;
            });
            if (d != null) System.out.println("  " + c[0] + ": " + d);
            check(c[0] + ": the redraw and the next equal a page built new", d == null);
        }

        chrome(g, bench);
        panels(g, bench);
        history(g, bench);
        infrastructure(g, bench);
        services(g, bench);
        land(g, bench);
        landmassTable();
        controls(g, bench);
        hover(g, bench);
        build(g, bench);
        construction(g, bench);
        stopped(g, bench);
        buildControls(g, bench);
        buildHover(g, bench);
        sectors(g, bench);
        researchScreens(g, bench);
        money(g, bench);
        screensKP6(g, bench);
        booksInThePanel(g, bench);
        cityInThePanel(g, bench);
        ux20Kept(g, bench);
        moneyInThePanel(g, bench);
        screensKP7(g, bench);
        researchFound(g, bench);
        researchFunding(g, bench);
        greyedWhileHeld(g, bench);
        doorsStyledOnce(g, bench);
        kp2bSets(g, bench);
        kp2bRowsPicture(g, bench);
        up7Frame(g, bench);
        up7Speed(g, bench);
        buildOpened(g, bench);
        kp2cMends(g, bench);
        fb2Repairs(g, bench);
        financesInThePanel(g, bench);
        alertsKept();
        ux21Pages(g, bench);
        dockedKept();
        ux20GovernmentKept(g, bench);
        // It plays the most months of any section here; only HO5's 115, which reads nothing of the path, comes after it.
        ux20ServicesKept(g, bench);
        // HO5, after it: Services wide wants some tab's figure to move over its months, which the city's month decides, so it meets main's city;
        // 115 needs only owners and the two books, and plays its months last.
        homesKept(g, bench);
        heldFundOwnershipFixture();

        System.out.println("\nKRT1, held still: " + heldReadings + " differences only of place or size did not repeat with the model and the clock held still (each printed above, none failed)");
        System.out.println("KBP1, held still: " + blocks + " month's redraws made a block; " + blocksRepeated + " repeated drawn again with the clock held (each failed above), "
                + blockReadings + " after a choice did not and were the month's content (readings, out of the share)");
        System.out.println("\n" + (fails == 0 ? "ALL OK" : fails + " FAILED"));
        Platform.exit();
        System.exit(fails);
    }
}
