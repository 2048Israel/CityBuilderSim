package ham.citybuildersim;

import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.SteadyBench;
import ham.citybuildersim.ui.ConsoleBench;
import ham.citybuildersim.ui.PagePictures;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

/**
 * The window holds still: a redraw with nothing changed changes nothing on screen, and a month keeps the player's place.
 *
 * WHY (UX1, 2026-11-27). Jerus, on the interface rework: "the ui work watches out for scrolling issues, and issues
 * were the screen flickers or expands without stopping". KeptCheck holds each kept page against the same page built
 * new; this holds the whole window - the header, the rail, the page and its panels, as the player has them - on every
 * page and sub-page the picture tool walks (ui.PagePictures), and it is the guard of every UI batch after UX1. Its
 * reds on the pages as UX1 found them are the audit's stability faults, each a known red owned by the UX row that
 * mends that page (docs/queue/UX1-notes.md).
 *
 * WHAT THIS HAS TO PROVE, on the playtest's young town in the real window at 1920x1080:
 *
 *   0. THE MEASURE SEES A FAULT. On a scene of its own, a still redraw shows nothing, and each fault caused once - a
 *      node put in another's place, a box made taller, the scroller moved - is seen. Without this a green below
 *      could be a measure that sees nothing.
 *
 *   1. AN UNCHANGED REDRAW MOVES NOTHING. Every page drawn again with no month between keeps every node where it
 *      was, to half a pixel, and every scroller where it stood. A node that moves when nothing changed is the
 *      flicker the player sees.
 *
 *   2. AN UNCHANGED REDRAW MAKES NOTHING NEW. The same node objects are on the scene after as before: none made,
 *      none let go. A node rebuilt is a node styled and painted from nothing, which is a flicker even where it
 *      lands in the same place (Kept's rules).
 *
 *   3. NOTHING GROWS. Three unchanged redraws in a row leave the page's own content the same size, and the
 *      window's root is never wider or taller than the window: "expands without stopping".
 *
 *   4. A MONTH KEEPS THE PLACE. The page's scroller set a third of the way down, a month played and the page
 *      redrawn as the clock does, the first surviving unique word stays at its pixel. With no such word the old
 *      offset must hold, clamped to the new scroll range (KAN1).
 *
 *   5. WHAT STANDS OVER THE MAP STAYS (UX5). With a building's card open, and with a set of buildings lit, on the ground
 *      and beside a page in the panel, an unchanged redraw moves neither the card, the lit legend nor the map; a month
 *      keeps the map's place and zoom, the card on its building and the legend where it was.
 *
 *   6. THE OPENING PAGES (REV-GLB1-B round 1, 13) draw the founding page's step 2 - all None, then Lean on all three with Fine-tune open - on a fixed generated
 *      world (PagePictures.OPENING_SEED), found nothing, and leave the walk's city to the next page as the page before found it.
 *
 * Every page is named on its line, so a red is one page's and a known red is scoped to it.
 */
public class UiSteadyCheck {

    static int fails = 0;
    static PrintStream out = System.out;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-96s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-96s %s%s%n", label, ok ? "OK" : "FAIL", detail.isEmpty() ? "" : "  " + detail);
    }

    /** The fraction of its run a page's scroller is set to before the month (section 4). */
    static final double PLACE = 1.0 / 3;

    /** Unchanged redraws in a row for section 3. */
    static final int REDRAWS = 3;

    public static void main(String[] args) throws Exception {
        String cannot = SteadyBench.startJavaFx();
        if (cannot != null) {
            out.println("UiSteadyCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        ham.citybuildersim.ui.RendererBench renderer = ham.citybuildersim.ui.RendererBench.watch();
        try {
            run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        } finally {
            renderer.close();
        }
        renderer.report(out);
        check("Prism reports no renderer faults", renderer.faults() == 0);
        out.println(fails == 0 ? "UiSteadyCheck: all OK" : "UiSteadyCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    static void run() throws Exception {
        out.println("--- 0. the measure sees a fault: a still redraw shows nothing, each fault caused is seen ---");
        int[][] f = SteadyBench.fixtures();
        check("a still redraw: no node made, lost or moved, no scroller moved, nothing grew", f[0][0] + f[0][1] + f[0][2] + f[0][3] + f[0][4] == 0);
        check("a label put in another's place: as many nodes made as lost, and some", f[1][0] > 0 && f[1][0] == f[1][1]);
        check("a box made taller moves the nodes under it", f[1][2] > 0);
        check("the scroller moved is seen", f[1][3] == 1);
        check("the page grew is seen", f[1][4] == 1);

        GameFiles files = GameFiles.scratch("uisteady");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.save(files);
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        Game g;
        SteadyBench bench;
        try {
            g = FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            bench = new SteadyBench(g);
        } finally {
            System.setOut(real);
        }
        List<String> pages = bench.pages();
        out.println("the window at " + bench.size() + ", the playtest's young town at month " + g.getMonth() + ", " + pages.size() + " pages");

        int walkMonth = g.getMonth();
        double walkCash = g.getCash(), walkDebt = g.getCityDebt();
        try {
            fails += ConsoleBench.run(g, out);
        } finally {
            check("the console leaves the page walk at its original month (" + walkMonth + ")", g.getMonth() == walkMonth);
            check("the console leaves the page walk's cash unchanged", Double.compare(g.getCash(), walkCash) == 0);
            check("the console leaves the page walk's debt unchanged", Double.compare(g.getCityDebt(), walkDebt) == 0);
        }
        check("closed console fixture windows release after their callers return",
                ham.citybuildersim.ui.RendererBench.closedFixtures(out));
        if (Boolean.getBoolean("cbs.consoleOnly")) {
            bench.close();
            return;
        }

        int[] movedPages = {0}, madePages = {0}, grewPages = {0}, placePages = {0};
        StringBuilder s1 = new StringBuilder(), s2 = new StringBuilder(), s3 = new StringBuilder(), s4 = new StringBuilder(), s5 = new StringBuilder();
        PrintStream keep = out;
        for (String page : pages) {
            System.setOut(new PrintStream(OutputStream.nullOutputStream()));
            try {
                bench.open(page);
                SteadyBench.Shape a = bench.shape();
                String bare = page.substring(page.indexOf('-') + 1);
                boolean hooks = SteadyBench.HOOKS.contains(bare);
                double[] up = hooks ? bench.hooks() : null;
                bench.redraw();
                SteadyBench.Shape b = bench.shape();
                if (hooks) s5.append(hooks(bare, up, bench.hooks()));
                SteadyBench.Diff d = SteadyBench.compare(a, b);
                s1.append(line("1. " + page + ": an unchanged redraw moves no node and no scroller",
                        d.moved.isEmpty() && d.scrolled.isEmpty(),
                        d.moved.size() + " moved, " + d.scrolled.size() + " scrollers: " + SteadyBench.Diff.few(d.moved.isEmpty() ? d.scrolled : d.moved)));
                s2.append(line("2. " + page + ": an unchanged redraw makes no node new and lets none go (" + a.count() + " nodes)",
                        d.made.isEmpty() && d.lost.isEmpty(),
                        d.made.size() + " made, " + d.lost.size() + " lost: " + SteadyBench.Diff.few(d.made.isEmpty() ? d.lost : d.made)));

                SteadyBench.Shape last = b;
                double tallest = b.pageHeight, widest = b.pageWidth;
                boolean grew = false, overflow = b.rootWidth > b.windowWidth + SteadyBench.STILL || b.rootHeight > b.windowHeight + SteadyBench.STILL;
                for (int i = 0; i < REDRAWS; i++) {
                    bench.redraw();
                    SteadyBench.Shape c = bench.shape();
                    if (c.pageHeight > last.pageHeight + SteadyBench.STILL || c.pageWidth > last.pageWidth + SteadyBench.STILL) grew = true;
                    overflow |= c.rootWidth > c.windowWidth + SteadyBench.STILL || c.rootHeight > c.windowHeight + SteadyBench.STILL;
                    tallest = Math.max(tallest, c.pageHeight);
                    widest = Math.max(widest, c.pageWidth);
                    last = c;
                }
                s3.append(line("3. " + page + ": " + REDRAWS + " unchanged redraws grow nothing, the root within the window",
                        !grew && !overflow,
                        String.format("page %.1fx%.1f then up to %.1fx%.1f, root %.1fx%.1f in %.1fx%.1f",
                                b.pageWidth, b.pageHeight, widest, tallest, last.rootWidth, last.rootHeight, last.windowWidth, last.windowHeight)));

                double before = bench.placePage(PLACE);
                if (before >= 0) {
                    // KAN1 (0.9.329): a kept page holds the words in view (CSS scroll anchoring) rather than a fixed pixel offset when content grows/shrinks above the viewport.
                    KeptScrollReading reading = bench.takePageReading();
                    bench.month();
                    String lost = bench.pageReadingLost(reading, SteadyBench.STILL);
                    String witness = bench.pageReadingWitness(reading);
                    double[] after = bench.pageHold();
                    boolean ok = after[0] >= 0 && lost == null;
                    s4.append(line("4. " + page + ": a month keeps the words in view on the page's scroller", ok,
                            after[0] < 0 ? String.format("%.1f px before, no page scroller after", before)
                                    : (lost != null ? lost : String.format("%.1f px before, %.1f after, of %.1f", before, after[0], after[1]))
                                            + (witness != null ? " (" + witness + ")" : "")));
                    if (!ok) placePages[0]++;
                }
                if (hooks) {
                    double[] before5 = bench.hooks();
                    bench.month();
                    double[] after5 = bench.hooks();
                    s5.append(line("5. " + bare + ": a month keeps the map's place and zoom, and it where it was", still(before5, after5),
                            Arrays.toString(before5) + " then " + Arrays.toString(after5)));
                }
                if (!d.moved.isEmpty() || !d.scrolled.isEmpty()) movedPages[0]++;
                if (!d.made.isEmpty() || !d.lost.isEmpty()) madePages[0]++;
                if (grew || overflow) grewPages[0]++;
            } catch (Exception e) {
                Throwable t = e.getCause() == null ? e : e.getCause();
                s1.append(line("1. " + page + ": the page opens and redraws", false, t.toString()));
            } finally {
                System.setOut(keep);
            }
        }
        out.println("--- 1. an unchanged redraw moves nothing: every node to half a pixel, every scroller ---");
        out.print(s1);
        out.println("--- 2. an unchanged redraw makes nothing new: the same nodes on the scene after as before ---");
        out.print(s2);
        out.println("--- 3. nothing grows: " + REDRAWS + " unchanged redraws, the page's content and the window's root ---");
        out.print(s3);
        out.println("--- 4. a month keeps the place: the page's scroller a third down, a month played and redrawn ---");
        out.print(s4);
        out.println("--- 5. what stands over the map stays: a card open and a set lit, over a redraw and over a month ---");
        out.print(s5);
        // 6. The opening pages: the founding page's step 2, drawn over the walk's city, which no founding touches (REV-GLB1-B round 1, 13).
        out.println("--- 6. the opening pages draw the founding page's step 2, found nothing, and give the walk's city back to the next page ---");
        for (int i = 0; i < pages.size(); i++) {
            String page = pages.get(i);
            boolean none = page.endsWith("-opening-the-page"), lean = page.endsWith("-opening-staged");
            if (!none && !lean) continue;
            String answer = none ? "None" : "Lean";
            // The city as it stands as the page opens (the walk's own months have moved it since the walk began): the page founds nothing and changes nothing of it.
            int monthThen = g.getMonth();
            double cashThen = g.getCash(), debtThen = g.getCityDebt();
            String foundingThen = foundedAs(g);   // a signature: Game.getFounding() makes a new record on every call
            System.setOut(new PrintStream(OutputStream.nullOutputStream()));
            String screen, earth, seed;
            List<String> words, lit;
            try {
                bench.open(page);
                screen = bench.screen();
                words = bench.words();
                lit = bench.answers();
                earth = bench.founding("earth");
                seed = bench.founding("worldSeed");
            } finally {
                System.setOut(keep);
            }
            report(page + ": it is the founding page's step 2, \"Starting policies\", \"2 of 2\"", screen.equals(SteadyBench.foundingScreen()) && words.contains("Starting policies") && words.contains("2 of 2"),
                    screen + " " + words);
            report(page + ": " + answer + " is lit on all three questions", lit.equals(List.of(answer, answer, answer)), lit.toString());
            boolean open = words.contains("Hide the dials");
            report(page + ": Fine-tune is " + (lean ? "open, with its five dials" : "shut, its link on show"),
                    lean ? open && words.containsAll(SteadyBench.dialNames()) : !open && words.contains("Fine-tune") && !words.contains(SteadyBench.dialNames().get(0)), words.toString());
            report(page + ": it stands on the generated world of seed " + PagePictures.OPENING_SEED + ", no Earth looked for, the same every run", earth.equals("false") && seed.equals(String.valueOf(PagePictures.OPENING_SEED)),
                    "earth " + earth + " seed " + seed);
            report(page + ": it founded nothing: the walk's city is at month " + monthThen + " with its cash, debt and founding",
                    g.getMonth() == monthThen && Double.compare(g.getCash(), cashThen) == 0 && Double.compare(g.getCityDebt(), debtThen) == 0 && foundedAs(g).equals(foundingThen),
                    g.getMonth() + " " + g.getCash());
            if (i + 1 < pages.size() && !pages.get(i + 1).contains("-opening-")) {   // the page after the first is the second, itself a founding page
                String next = pages.get(i + 1);
                String then;
                System.setOut(new PrintStream(OutputStream.nullOutputStream()));
                try {
                    bench.open(next);
                    then = bench.screen();
                } finally {
                    System.setOut(keep);
                }
                report(page + ": the next page, " + next + ", finds the walk's city: the founding page is let go", !then.equals(SteadyBench.foundingScreen())
                        && g.getMonth() == monthThen && foundedAs(g).equals(foundingThen), then);
            }
        }
        out.printf("pages that move %d, rebuild %d, grow %d, lose their place %d, of %d%n",
                movedPages[0], madePages[0], grewPages[0], placePages[0], pages.size());
        bench.close();
    }

    /** How the city was founded, as words: its name, its worlds' seeds, its equipment and its money (Game.getFounding() is a new record each time). */
    static String foundedAs(Game g) {
        Founding f = g.getFounding();
        return f.getCityName() + " " + f.getWorldSeed() + " " + f.getPathSeed() + " " + f.isUnfitted() + " " + f.getCash();
    }

    /** Section 5's lines for a page's redraw: what stood over the map before it, and after. */
    static String hooks(String page, double[] up, double[] redrawn) {
        boolean card = "map-card".equals(page);
        String at = Arrays.toString(up);
        return line("5. " + page + ": " + (card ? "its card is open beside its building" : "its set is lit, its legend up"),
                        card ? up[8] > 0 && up[9] > 0 : up[12] > 0 && up[13] > 0, at)
                + line("5. " + page + ": an unchanged redraw moves neither it nor the map", still(up, redrawn), at + " then " + Arrays.toString(redrawn));
    }

    /** Whether two readings of hooks() are the same to a layout's rounding. */
    static boolean still(double[] a, double[] b) {
        for (int i = 0; i < a.length; i++) if (Math.abs(a[i] - b[i]) > SteadyBench.STILL) return false;
        return true;
    }

    /** One assertion's line, counted, for a section printed after the walk. */
    static String line(String label, boolean ok, String detail) {
        if (!ok) fails++;
        return String.format("%-96s %s%s%n", label, ok ? "OK" : "FAIL", ok && !label.startsWith("4. ") ? "" : "  " + detail);
    }
}
