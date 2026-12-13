package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.scene.text.Text;

/** The words a player was reading, measured independently of Kept's scroll hold (KAN1).
 * WHY: a pixel-only oracle blesses rows sliding when content above the window changes. */
public final class KeptScrollReading {
    private record Word(String text, double y, javafx.geometry.Bounds area) { }
    private record Anchor(Word before, Word after) { }
    private final ScrollPane pane;
    private final Node content;
    private final double px, height, window;
    private final List<Word> marks;
    private final List<Word> beforeWords;

    private KeptScrollReading(ScrollPane pane) {
        this.pane = pane;
        content = pane == null ? null : pane.getContent();
        px = offset(pane);
        height = content == null ? 0 : content.getLayoutBounds().getHeight();
        window = pane == null ? 0 : pane.getViewportBounds().getHeight();
        List<Word> all = words(content);
        beforeWords = all;
        // Uniqueness depends on the final viewport's band, which is not known yet.
        javafx.geometry.Bounds view = readingWindow(pane, content);
        marks = all.stream().filter(w -> view != null
                        && Math.min(w.area.getMaxX(), view.getMaxX()) > Math.max(w.area.getMinX(), view.getMinX())
                        && Math.min(w.area.getMaxY(), view.getMaxY()) > Math.max(w.area.getMinY(), view.getMinY()))
                .sorted(Comparator.comparingDouble(Word::y)).toList();
    }

    public static KeptScrollReading take(ScrollPane pane) { return new KeptScrollReading(pane); }

    private static javafx.geometry.Bounds readingWindow(ScrollPane pane, Node content) {
        if (pane == null || content == null) return null;
        Node viewport = pane.lookup(".viewport");
        if (viewport == null) return null;
        var bounds = viewport.localToScene(viewport.getLayoutBounds());
        double left = bounds.getMinX(), right = bounds.getMaxX(), top = bounds.getMinY(), bottom = bounds.getMaxY();
        for (Node parent = content.getParent(); parent != null; parent = parent.getParent()) {
            if (!parent.isVisible()) return null;
            if (parent.getClip() != null) {
                var clip = parent.localToScene(parent.getClip().getBoundsInParent());
                left = Math.max(left, clip.getMinX()); right = Math.min(right, clip.getMaxX());
                top = Math.max(top, clip.getMinY()); bottom = Math.min(bottom, clip.getMaxY());
            }
        }
        return right > left && bottom > top ? new javafx.geometry.BoundingBox(left, top, right - left, bottom - top) : null;
    }

    /** Expected scroll from an independently measured surviving word, clamped to available travel. */
    public double expected(ScrollPane now) {
        double want = px;
        if (px == 0) return 0;
        Anchor anchor = anchor(now);
        if (anchor != null) want += anchor.after.y - anchor.before.y;
        return Math.max(0, Math.min(want, travel(now)));
    }

    /** A surviving unique word and its measured screen coordinates; null when the pixel fallback is all we have. */
    public String witness(ScrollPane now) {
        Anchor anchor = anchor(now);
        return anchor == null ? null : String.format("'%s': screen %.1f -> %.1f px, content %.1f -> %.1f px",
                anchor.before.text.replace('\n', ' '), anchor.before.y - px, anchor.after.y - offset(now),
                anchor.before.y, anchor.after.y);
    }

    private Anchor anchor(ScrollPane now) {
        List<Word> all = words(now == null ? null : now.getContent());
        double reach = Math.abs((now == null || now.getContent() == null ? 0
                : now.getContent().getLayoutBounds().getHeight()) - height) + window
                + (now == null ? 0 : now.getViewportBounds().getHeight());
        var candidates = marks.stream().collect(java.util.stream.Collectors.groupingBy(Word::text, java.util.stream.Collectors.counting()));
        var oldByText = beforeWords.stream().collect(java.util.stream.Collectors.groupingBy(Word::text));
        var newByText = all.stream().collect(java.util.stream.Collectors.groupingBy(Word::text));
        for (Word mark : marks) {
            if (candidates.get(mark.text) != 1) continue;
            double low = Math.min(px - reach, mark.y - reach), high = Math.max(px + window + reach, mark.y + reach);
            if (oldByText.get(mark.text).stream().filter(w -> w.y >= low && w.y <= high).count() != 1) continue;
            List<Word> matches = newByText.getOrDefault(mark.text, List.of()).stream()
                    .filter(w -> w.y >= low && w.y <= high).toList();
            if (matches.size() != 1) continue;
            return new Anchor(mark, matches.get(0));
        }
        return null;
    }

    public String lost(ScrollPane now, double tolerance) {
        if (pane == null || now == null) return "no scroller";
        if (now != pane) return "the scroller was replaced";
        if (now.getContent() != content) return "its content was replaced";
        double expected = expected(now), actual = offset(now);
        return Math.abs(actual - expected) < tolerance ? null
                : String.format("words moved: scroll %.1f -> %.1f px, anchor requires %.1f", px, actual, expected);
    }

    public static double offset(ScrollPane pane) {
        if (pane == null || pane.getVmax() <= pane.getVmin()) return 0;
        return (pane.getVvalue() - pane.getVmin()) / (pane.getVmax() - pane.getVmin()) * travel(pane);
    }

    private static double travel(ScrollPane pane) {
        return pane == null || pane.getContent() == null ? 0
                : Math.max(0, pane.getContent().getLayoutBounds().getHeight() - pane.getViewportBounds().getHeight());
    }

    private static List<Word> words(Node content) {
        List<Word> result = new ArrayList<>();
        if (content != null) collect(content, content, result);
        return result;
    }

    private static void collect(Node content, Node node, List<Word> result) {
        if (!node.isVisible() || node instanceof ScrollPane && node != content) return;
        String text = node instanceof Labeled l ? l.getText()
                : node instanceof Text t && independentText(t) ? t.getText() : null;
        if (text != null && !text.isBlank()) {
            // A parent's own bounds do not clip children overflowing back into an ancestor's clip.
            javafx.geometry.Bounds bounds = node.localToScene(node.getLayoutBounds());
            double left = bounds.getMinX(), right = bounds.getMaxX(), top = bounds.getMinY(), bottom = bounds.getMaxY();
            boolean visible = right > left && bottom > top;
            for (Node ancestor = node; ancestor != null; ancestor = ancestor.getParent()) {
                if (ancestor.getClip() != null) {
                    // Each ancestor clips the area left by the previous one.
                    var clip = ancestor.localToScene(ancestor.getClip().getBoundsInParent());
                    left = Math.max(left, clip.getMinX()); right = Math.min(right, clip.getMaxX());
                    top = Math.max(top, clip.getMinY()); bottom = Math.min(bottom, clip.getMaxY());
                    if (right <= left || bottom <= top) {
                        visible = false;
                        break;
                    }
                }
                if (ancestor == content) break;
            }
            if (visible) {
                double y = content.sceneToLocal(bounds).getMinY() - content.getLayoutBounds().getMinY();
                result.add(new Word(text, y, new javafx.geometry.BoundingBox(left, top, right - left, bottom - top)));
            }
        }
        if (node instanceof Parent parent)
            for (Node child : parent.getChildrenUnmodifiable()) collect(content, child, result);
    }

    private static boolean independentText(Text text) {
        Node branch = text;
        for (Node parent = text.getParent(); parent != null; branch = parent, parent = parent.getParent()) {
            if (parent instanceof Labeled label) return label.getGraphic() == branch;
        }
        return true;
    }
}
