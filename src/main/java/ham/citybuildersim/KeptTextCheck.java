package ham.citybuildersim;

import java.io.PrintStream;

import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.KeptTextBench;

/**
 * A kept label emptied after it had words, and a kept Text laid out after a label of its words, are what a node built new is (KLB1): the
 * two states of JavaFX 21's own that no draw of the game sets, and that the kept pages' nodes carried from the draws before.
 *
 * WHY (KLB1, 2026-12-07). KeptCheck 31, on RES5's path: a hidden segment label of a SegmentBar, emptied after it had words, was 0 x 15
 * kept against 0 x 0 built new, because the label's skin keeps the wrap size of its last words and so leaves its empty text line unclipped.
 * SectorPictureCheck 8, on RES5's path: Manufacturing's "132k t" was 36 x 15 kept against 36 x 13 built new, because PrismTextLayout's
 * one JVM-wide cache of laid-out strings (keyed by the words and the font, written by centred layouts only, a label's) hands its centred
 * line metrics to a plain Text of the same words and font that finds an entry; which Text finds one depends on which labels were laid out
 * before it, and no state of the node carries it. ui.Kept now makes a label that can be emptied with newLabel() (its skin text shown
 * only while it has words) and a picture's run with text() (a centred line's bounds, one height always). These pages go through
 * Pieces.segmentBar() and SectorScreen.text(), the code that makes the nodes, so a build without those two factories fails them
 * (ui.KeptTextBench).
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. A LABEL EMPTIED: a kept SegmentBar drawn with a segment labelled "12 ha", shown, then redrawn with that label gone (the fixture
 *      asserts that the bar and the label are the same nodes handed back, that the label had words and is empty and hidden now) equals a
 *      bar built new; so do the label told "" and not null, the segment drawn 0 wide, and a label that was hidden in the first draw
 *      (its segment too narrow for its words). The stock JavaFX state it rests on is there: a plain Label told words, laid out and emptied
 *      has another box than one never told any.
 *   2. A TEXT AFTER A LABEL: the cache causes the height (a plain Text of "132k t" in Plex Mono 10 after a Label of those words is taller
 *      than after the cache was emptied), and Manufacturing's words drawn through SectorScreen.text() kept equal the words built new in both
 *      orders (a Label laid out before the kept redraw and the cache emptied before the new page; the cache emptied before the kept redraw
 *      and the Label laid out before the new page), and with a halo on. Nothing drawn moves: the words as SectorScreen.text() draws them and
 *      a plain Text of the same words, font, fill, x and y are the same pixels.
 *
 * It needs the JavaFX toolkit but no window; where the toolkit cannot start it says so in one line and exits 0.
 */
public final class KeptTextCheck {
    private KeptTextCheck() { }

    static final PrintStream out = System.out;
    static int fails;

    static void check(String label, boolean ok, Object found) {
        if (!ok) fails++;
        out.printf("%-110s %s%n", label, ok ? "OK" : "FAIL");
        if (!ok && found != null) out.println("    found: " + found);
    }

    public static void main(String[] args) throws Exception {
        String cannot = FollowBench.startJavaFx();
        if (cannot != null) {
            out.println("KeptTextCheck: skipped, " + cannot);
            System.exit(0);
        }
        try {
            labelEmptied();
            textAfterLabel();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "KeptTextCheck: all OK" : "KeptTextCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ----- 1. a label emptied ----- */

    /** One variant: the bar drawn with `first` at `firstAmount`, then with `now` at `nowAmount`; its premise lines, then the law. */
    static void variant(String what, String first, double firstAmount, boolean hiddenFirst, String now, double nowAmount) throws Exception {
        KeptTextBench.Emptied e = KeptTextBench.emptied(first, firstAmount, now, nowAmount);
        check("fixture (" + what + "): the second draw hands the bar and its segment label back, the label had words and is empty and hidden now",
                e.sameBar() && e.sameLabel() && e.first().equals(first) && e.shownFirst() == !hiddenFirst && e.emptiedAndHidden(), e);
        check("...the kept bar equals a bar built new (" + what + ")", e.difference() == null, e.difference());
    }

    static void labelEmptied() throws Exception {
        out.println("--- 1. a segment label emptied after it had words: the kept bar equals a bar built new ---");
        KeptTextBench.Boxes b = KeptTextBench.boxes();
        check("fixture: a plain Label told words, laid out and emptied has a taller box in its parent (" + b.emptied() + " px) than one never told any ("
                + b.never() + " px)", b.emptied() > b.never(), b);
        KeptTextBench.Emptied e = KeptTextBench.emptied(KeptTextBench.SAID, KeptTextBench.WIDE, null, KeptTextBench.WIDE);
        check("fixture: a bar drawn with a segment labelled \"" + KeptTextBench.SAID + "\", then with that label null, hands back the bar and the label",
                e.sameBar() && e.sameLabel(), e);
        check("...the label had words in the first draw, and was shown", e.first().equals(KeptTextBench.SAID) && e.shownFirst(), e);
        check("...it is empty and hidden now", e.now().isEmpty() && !e.shownNow(), e);
        check("...the kept bar equals a bar built new", e.difference() == null, e.difference());
        variant("the label \"\" and not null", KeptTextBench.SAID, KeptTextBench.WIDE, false, "", KeptTextBench.WIDE);
        variant("the segment 0 wide in the second draw", KeptTextBench.SAID, KeptTextBench.WIDE, false, null, 0);
        variant("the label hidden in the first draw, its segment too narrow for its words", KeptTextBench.SAID, KeptTextBench.NARROW, true, null,
                KeptTextBench.NARROW);
        KeptTextBench.Emptied never = KeptTextBench.emptied(null, KeptTextBench.WIDE, null, KeptTextBench.WIDE);
        check("control: a label never told words, the bar drawn twice, hands back the label and equals a bar built new",
                never.sameBar() && never.sameLabel() && never.first().isEmpty() && never.difference() == null, never);
    }

    /* ----- 2. a text after a label ----- */

    static void textAfterLabel() throws Exception {
        out.println("--- 2. a picture's words laid out after a label of them: the kept words equal the words built new ---");
        KeptTextBench.Cache c = KeptTextBench.cache();
        out.println("    a plain Text of \"" + KeptTextBench.STOCK + "\" is " + c.afterLabel() + " px high laid out right after a Label of those words, "
                + c.afterEmptied() + " px high after the cache was emptied (" + c.laid() + " characters laid out, the cache's limit " + c.limit() + ")");
        check("fixture: a plain Text of the stock words in Plex Mono 10 laid out after a Label of them is taller than after the cache was emptied",
                c.afterLabel() > c.afterEmptied() && c.laid() > c.limit(), c);
        order("a Label laid out before the kept redraw, the cache emptied before the page built new", false, false);
        order("the cache emptied before the kept redraw, a Label laid out before the page built new", true, false);
        order("with a halo, a Label laid out before the kept redraw, the cache emptied before the page built new", false, true);
        order("with a halo, the cache emptied before the kept redraw, a Label laid out before the page built new", true, true);
        pixels(KeptTextBench.STOCK, RefineryView.Face.MONO, KeptTextBench.STOCK_SIZE);
        pixels(KeptTextBench.BEFORE, RefineryView.Face.SANS_STRONG, 12);
    }

    static void order(String what, boolean emptiedFirst, boolean halo) throws Exception {
        KeptTextBench.Redrawn r = KeptTextBench.redrawn(emptiedFirst, halo);
        check("fixture (" + what + "): the redraw hands back the Text the first draw made", r.sameText(), r);
        check("...the kept words equal the words built new (" + what + "): " + r.keptHeight() + " px high kept, " + r.freshHeight() + " new",
                r.difference() == null, r.difference());
    }

    static void pixels(String words, RefineryView.Face face, double size) throws Exception {
        KeptTextBench.Pixels p = KeptTextBench.pixels(words, face, size);
        check("fixture: \"" + words + "\" drawn by SectorScreen.text() and by a plain Text are two plates of one size with the words inked on them",
                p.width() > 0 && p.height() > 0 && p.differing() >= 0 && p.inked() > 0, p);
        check("nothing drawn moves: \"" + words + "\" as SectorScreen.text() draws it and as a plain Text of its font, fill, x and y draws it are the same pixels",
                p.differing() == 0, p);
    }
}
