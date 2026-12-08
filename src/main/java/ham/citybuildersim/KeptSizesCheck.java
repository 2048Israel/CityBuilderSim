package ham.citybuildersim;

import java.io.PrintStream;

import javafx.scene.layout.Region;

import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.KeptSizesBench;

/**
 * A kept node's sizes are its draw's (KMW1): a node a kept draw hands to other code than set its min, preferred or max size, wide or
 * high, comes out of the draw as a node built new would, and what the code sets again, what the node was born with and what a listener
 * gave it stay.
 *
 * WHY (KMW1, 2026-12-07). KeptCheck 33, on MED3's path: the land office with a short buy said drew 316 nodes where main's drew 300, and its
 * kept "THE LAND IS NOT BOUGHT" heading came back with -fx-min-width USE_PREF_SIZE, which a page built new lacks (MED3-notes 5a). ui.Kept
 * hands a scope's nodes back by class and by order, so where a row before a node comes or goes, the node is another call's, with what that
 * call set on it; the rule that a value set under a condition is set on both sides of it holds one call to itself, and no call can set
 * what every other call of its scope ever set. Kept now owns a node's sizes by its draw (Kept.loosen()): what its last draw's code set and
 * this draw's did not goes back to a new node's. Main's played city no longer reaches the case, so these pages cause it (ui.KeptSizesBench).
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. HANDED ON: the land office's shape, a short buy's line with one of the six sizes set on it drawn one month and not the next, so its
 *      label is the heading's next month (the fixture asserts both: the heading is that node, and it had the size). The kept page equals
 *      the page built new, for each size.
 *   2. KEPT WHERE IT IS SET: the same page redrawn unchanged keeps the line's size on the same node, owned by its draw, and changes no size
 *      of the page (the hot path: a size reset and set back would be two changes and a layout); the line said again after a month without
 *      it equals a page built new; and a size set through Pieces.prefSize(), which skips an unchanged setPrefSize, stays, and asks no
 *      layout unchanged of a game region or of a child Kept never hands out, with no size property made before (REV-KMW1).
 *   3. THE NODE'S OWN: a size a node of the game's own was born with, and one it set itself when its picture changed (HousingPane's
 *      height, KeptCheck 50 red on KMW1's first build), stay; so do a size a listener gave a stock region after the draw, a bound one and
 *      one an inline style sets, through a draw that sets none of them; and one a stock region's first draw set under a condition the
 *      second does not meet goes (Kept's rule on both sides of a condition, now kept by Kept).
 *
 * It needs the JavaFX toolkit but no window; where the toolkit cannot start it says so in one line and exits 0.
 */
public final class KeptSizesCheck {
    private KeptSizesCheck() { }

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
            out.println("KeptSizesCheck: skipped, " + cannot);
            System.exit(0);
        }
        try {
            handedOn();
            keptWhereSet();
            theNodesOwn();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "KeptSizesCheck: all OK" : "KeptSizesCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    static String value(double v) {
        return v == Region.USE_PREF_SIZE ? "USE_PREF_SIZE" : v == Region.USE_COMPUTED_SIZE ? "USE_COMPUTED_SIZE" : String.valueOf(v);
    }

    /* ----- 1. handed on ----- */

    static void handedOn() throws Exception {
        out.println("--- 1. a label handed on to other code than set its size: the land office without its short buy equals a page built new ---");
        for (int i = 0; i < KeptSizesBench.SIZE_NAMES.length; i++) {
            String name = KeptSizesBench.SIZE_NAMES[i];
            KeptSizesBench.Moved m = KeptSizesBench.moved(i);
            check("fixture: the month without the short buy hands its line's label, " + name + " " + value(KeptSizesBench.SET[i]) + ", to the heading",
                    m.handedOn() && m.carried(), "handed on " + m.handedOn() + ", carried " + m.carried());
            check("...the heading drawn kept equals the heading built new: no " + name + " its call did not set", m.difference() == null, m.difference());
        }
    }

    /* ----- 2. kept where it is set ----- */

    static void keptWhereSet() throws Exception {
        out.println("--- 2. what the draw sets again stays, the same node, and an unchanged redraw changes no size ---");
        for (int i = 0; i < KeptSizesBench.SIZE_NAMES.length; i++) {
            String name = KeptSizesBench.SIZE_NAMES[i];
            KeptSizesBench.Unchanged u = KeptSizesBench.unchanged(i);
            check("the land office redrawn unchanged: the short buy's line is the same node with its " + name + " " + value(KeptSizesBench.SET[i]),
                    u.same() && u.value() == KeptSizesBench.SET[i], u);
            check("...no size on the page changed in the redraw (none reset and set back)", u.changes() == 0, u.changes() + " changes");
            check("...and it equals a page built new", u.difference() == null, u.difference());
            String back = KeptSizesBench.months(i, true, false, true);
            check("the short buy said, not said, said again (" + name + "): the kept page equals a page built new", back == null, back);
        }
        KeptSizesBench.PrefSize p = KeptSizesBench.prefSizeUnchanged();
        check("a region sized through Pieces.prefSize() at 60 x 20 both draws keeps 60 x 20, its size changed by neither", p.width() == 60 && p.height() == 20
                && p.changes() == 0, p);
        KeptSizesBench.Unasked a = KeptSizesBench.unaskedLayouts();
        check("an unchanged redraw asks no layout of a game region sized the same through Pieces.prefSize(), nor of its own child sized so (REV-KMW1)",
                a.holder() == 0 && a.gauge() == 0, a);
    }

    /* ----- 3. the node's own ----- */

    static void theNodesOwn() throws Exception {
        out.println("--- 3. what a node owns itself stays through a draw that sets none of it; what its last draw set under a condition goes ---");
        KeptSizesBench.Owns o = KeptSizesBench.owns();
        check("a node of the game's own keeps the preferred width it was born with (" + KeptSizesBench.BORN_WIDTH + ")", o.born() == KeptSizesBench.BORN_WIDTH, o);
        check("...and the max height it set itself when its picture changed, the picture the same at the redraw (" + KeptSizesBench.PICTURE_HEIGHT
                + ", HousingPane's rule)", o.picture() == KeptSizesBench.PICTURE_HEIGHT, o);
        check("a stock region keeps the preferred height a listener gave it after its draw (" + KeptSizesBench.LISTENED_HEIGHT + ")",
                o.listened() == KeptSizesBench.LISTENED_HEIGHT, o);
        check("a bound max width stays bound, at its binding's value", o.bound(), o);
        check("a min width an inline style sets stays the style's (50)", o.styled() == 50, o);
        check("a min height a stock region's first draw set under a condition the second does not meet goes: USE_COMPUTED_SIZE, as a new node's",
                o.drawn() == Region.USE_COMPUTED_SIZE, o);
    }
}
