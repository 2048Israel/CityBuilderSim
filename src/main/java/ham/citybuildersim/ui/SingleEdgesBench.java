package ham.citybuildersim.ui;

import ham.citybuildersim.CityCalendar;
import ham.citybuildersim.Rankings;
import ham.citybuildersim.ResearchCatalog;
import ham.citybuildersim.ResearchView;
import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.Game;
import ham.citybuildersim.LandMap;
import ham.citybuildersim.Landmasses;
import ham.citybuildersim.LandmassView;
import ham.citybuildersim.MapFrame;
import ham.citybuildersim.Debt;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.text.Text;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

/**
 * The single-screen edge words as their actual painters drew them (UXE2).
 * WHY. A canvas can clip words without producing an ellipsis or a node outside its parent;
 * the endpoint fixtures read the painters' draw commands, and the date ticks' actual skin text.
 */
public final class SingleEdgesBench {
    private SingleEdgesBench() { }

    /** One whole word and its edge: the plot for Research and dates, the canvas for ranks. */
    public record Word(String what, String text, double dot, double x, double y, double width, double height,
                       double left, double right, double floor) { }

    /** A real catalogue discovery found eighteen months early, at both ends of the timeline. */
    public static List<Word> research(double width) throws Exception {
        return FollowBench.fx(() -> {
            ResearchCatalog.Entry e = ResearchCatalog.get().entries().stream()
                    .filter(a -> a.worldMonth() > ResearchView.FIRST_MONTH + 36).findFirst().orElseThrow();
            int last = e.worldMonth() - 18;
            ResearchScreen screen = new ResearchScreen(null, null);
            ResearchScreen.Timeline line = new ResearchScreen.Timeline();
            line.set(ResearchView.FIRST_MONTH, last, 2);
            line.getChildren().add(screen.dot(new ResearchView.Discovery(e, last, ResearchView.Source.HERE), 0, last));
            line.getChildren().add(screen.dot(new ResearchView.Discovery(e, ResearchView.FIRST_MONTH, ResearchView.Source.HERE), 1, last));
            line.resize(900, line.prefHeight(900));
            line.layout();
            line.resize(width, line.prefHeight(width));
            line.layout();
            List<Word> out = new ArrayList<>();
            for (ResearchScreen.Timeline.Word w : line.drawnWords) out.add(new Word("Research", w.text(), w.dot(), w.x(), w.y(), w.width(), w.height(),
                    ResearchScreen.LABEL_W, width - ResearchScreen.PAD_R, line.getHeight()));
            return out;
        });
    }

    /** Both ranks at the real board's largest possible end, including every saved city. */
    public static List<Word> ranks(double width, int rank) throws Exception {
        return FollowBench.fx(() -> {
            RankingsScreen.RankLine line = new RankingsScreen.RankLine();
            line.resize(900, RankingsScreen.RankLine.H);
            int january = (2000 - CityCalendar.EPOCH_YEAR) * 12 + 1;
            line.set(List.of(new Rankings.RankPoint(january + 11, rank, rank + 1),
                    new Rankings.RankPoint(january + 23, rank + 1, rank + 1)));
            line.resize(width, RankingsScreen.RankLine.H);
            List<Word> out = new ArrayList<>();
            for (RankingsScreen.RankLine.Word w : line.drawnWords) out.add(new Word("Rankings", w.text(), w.dot(), w.x(), 0, w.width(), 0, 0, width, RankingsScreen.RankLine.H));
            return out;
        });
    }

    /** January at the first and last price-path tick, at monthly and yearly scales. */
    public static List<Word> dates(double width, int months) throws Exception {
        return FollowBench.fx(() -> {
            FinancesScreen.PathChart chart = new FinancesScreen.PathChart();
            double[] prices = new double[months];
            java.util.Arrays.fill(prices, 100);
            chart.set(prices, prices, (2000 - CityCalendar.EPOCH_YEAR) * 12 + 1);
            new Scene(new Group(chart));
            chart.resize(width, FinancesScreen.PathChart.H);
            chart.applyCss();
            chart.layout();
            return dateWords(chart);
        });
    }

    private static List<Word> dateWords(FinancesScreen.PathChart chart) {
        double left = FinancesScreen.PathChart.LEFT, right = chart.getWidth() - FinancesScreen.PathChart.RIGHT;
        List<Word> out = new ArrayList<>();
        for (javafx.scene.Node n : chart.getChildren()) {
            if (!(n instanceof Label l) || l.getLayoutY() < FinancesScreen.PathChart.H - FinancesScreen.PathChart.FOOT + 5) continue;
            for (javafx.scene.Node k : l.getChildrenUnmodifiable()) if (k instanceof Text t) {
                javafx.geometry.Bounds b = chart.sceneToLocal(t.localToScene(t.getLayoutBounds()));
                out.add(new Word("Finances", t.getText(), Double.NaN, b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight(), left, right, chart.getHeight()));
            }
        }
        return out;
    }

    /** The caused line's price path, opened and scrolled into view in the real ticket at this window size. */
    public static void openPricePath(FrameBench frame, Debt line) throws Exception {
        frame.act(() -> {
            frame.ui.frame.showGround();
            frame.ui.financesScreen.open.add("ticket:price");
            frame.ui.financesScreen.openLine(line);
        });
        frame.act(() -> {
            FinancesScreen.PathChart[] found = {null};
            FrameBench.walk(frame.ui.frame.sheet.getScene().getRoot(), n -> {
                if (n instanceof FinancesScreen.PathChart chart && PagePictures.shown(chart)) found[0] = chart;
            });
            if (found[0] == null) throw new IllegalStateException("fixture: no shown price path in the scene or dock");
            ScrollPane scroll = null;
            for (javafx.scene.Node n = found[0]; n != null && scroll == null; n = n.getParent())
                if (n instanceof ScrollPane s) scroll = s;
            if (scroll == null || scroll.getContent() == null) throw new IllegalStateException("fixture: price path has no page scroller");
            var content = scroll.getContent();
            double top = content.sceneToLocal(found[0].localToScene(found[0].getBoundsInLocal())).getMinY();
            double run = content.getLayoutBounds().getHeight() - scroll.getViewportBounds().getHeight();
            if (run > 0) scroll.setVvalue(Math.max(0, Math.min(1, (top - 24) / run)));
        });
    }

    /** Retire only the test-owned line after all its reads, before another fixture advances a month. */
    public static void closePricePath(FrameBench frame, Debt line) throws Exception {
        frame.act(() -> {
            frame.ui.financesScreen.closeTicket();
            if (!frame.ui.game.getDebtManager().retire(line)) throw new IllegalStateException("fixture: test-owned price line was not on the books");
        });
    }

    /** The same words on actual pages and docked tickets, after the real window has resized. */
    public static List<Word> onPage(FrameBench frame) throws Exception {
        return frame.read(() -> {
            List<Word> out = new ArrayList<>();
            FrameBench.walk(frame.ui.frame.sheet.getScene().getRoot(), n -> {
                if (!PagePictures.shown(n)) return;
                if (n instanceof ResearchScreen.Timeline line) {
                    for (ResearchScreen.Timeline.Word w : line.drawnWords) out.add(new Word("Research", w.text(), w.dot(), w.x(), w.y(), w.width(), w.height(),
                            ResearchScreen.LABEL_W, line.getWidth() - ResearchScreen.PAD_R, line.getHeight()));
                } else if (n instanceof RankingsScreen.RankLine line) {
                    for (RankingsScreen.RankLine.Word w : line.drawnWords) out.add(new Word("Rankings", w.text(), w.dot(), w.x(), 0, w.width(), 0, 0, line.getWidth(), RankingsScreen.RankLine.H));
                } else if (n instanceof FinancesScreen.PathChart chart) out.addAll(dateWords(chart));
            });
            return out;
        });
    }

    /** Each rule on caused JavaFX skins: its default ellipsis, a single glyph, and no room for even that. */
    public static List<String> cuts() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            int seen = 0, empty = 0, shortened = 0, whole = 0;
            for (String ellipsis : List.of("...", "…")) for (double width : new double[] {1, 40, 400}) {
                Label l = new Label("A long edge word");
                l.setEllipsisString(ellipsis);
                l.setMinWidth(0);
                l.setMaxWidth(width);
                new Scene(new Group(l));
                l.resize(width, 30);
                l.applyCss();
                l.layout();
                for (javafx.scene.Node k : l.getChildrenUnmodifiable()) if (k instanceof Text t) {
                    seen++;
                    if (t.getText().isEmpty()) empty++;
                    else if (t.getText().equals(l.getText())) whole++;
                    else shortened++;
                    boolean expected = width < 400;
                    out.add("fixture " + ellipsis + " at " + width + ": drawn '" + t.getText() + "' expected-cut=" + expected);
                    if (expected == t.getText().equals(l.getText())) out.add("FAIL fixture did not cause the cut/full word");
                    if (FinancesBench.cut(l, t) != expected) out.add("FAIL Finances " + ellipsis + " at " + width);
                    if (BorrowBench.cut(l, t) != expected) out.add("FAIL Borrow " + ellipsis + " at " + width);
                }
            }
            out.add("skins read=" + seen + ", empty=" + empty + ", ellipses=" + shortened + ", whole=" + whole);
            if (seen != 6 || empty != 2 || shortened != 2 || whole != 2) out.add("FAIL fixture did not cause all six skin states");
            return out;
        });
    }

    /** The island's actual glyph ink, against a fully visible control at the same pixel phase. */
    public record ChipRead(String[] words, double anchorY, double canvasHeight, int completeInk, int visibleInk) {
        public boolean whole() { return visibleInk == completeInk; }
    }

    /** A caused unlinked island panned to the centre and each vertical edge; the painter supplies all pixels. */
    public static List<ChipRead> islandInk(Game game, double width, double height) throws Exception {
        return FollowBench.fx(() -> {
            Landmasses masses = game.getLandManager().getLandmasses();
            LandMap.Chip chip = LandMap.unlinkedChips(masses, game.getWorld(), game.getLandManager().getCityLand())
                    .stream().findFirst().orElseThrow(() -> new IllegalStateException("fixture: no owned unlinked island"));
            String[] words = LandmassView.chipLines(masses, chip, BuildAdvice.islandLink(game, chip.id()));
            Font font = Palette.Fonts.monoFont(Palette.SIZE_CAPTION);
            List<ChipRead> out = new ArrayList<>();
            int complete = -1;
            for (double requestedY : new double[] {height / 2, 2, height - 2}) {
                MapFrame frame = new MapFrame(width, height);
                frame.set(chip.x(), chip.y() + (height / 2 - requestedY) / 8, 8);
                Canvas canvas = new Canvas(width, height);
                var gc = canvas.getGraphicsContext2D();
                gc.setFont(font);
                gc.setTextAlign(TextAlignment.CENTER);
                gc.setTextBaseline(VPos.CENTER);
                IslandChip.draw(gc, font, words, frame.screenX(chip.x()), frame.screenY(chip.y()), width, word -> {
                    Text measured = new Text(word);
                    measured.setFont(font);
                    return measured.getLayoutBounds().getWidth();
                });
                SnapshotParameters snapshot = new SnapshotParameters();
                snapshot.setFill(Color.TRANSPARENT);
                var pixels = canvas.snapshot(snapshot, null).getPixelReader();
                Color amber = Color.web(Palette.WARN), plate = Color.web(Palette.STAGE);
                // Above the halfway colour excludes the plate's 45% amber hairline and counts glyph ink.
                double red = (amber.getRed() + plate.getRed()) / 2, green = (amber.getGreen() + plate.getGreen()) / 2;
                int ink = 0;
                for (int y = 0; y < (int) height; y++) for (int x = 0; x < (int) width; x++) {
                    Color pixel = pixels.getColor(x, y);
                    if (pixel.getRed() > red && pixel.getGreen() > green && pixel.getBlue() < amber.getBlue() + .01) ink++;
                }
                if (complete < 0) complete = ink;
                out.add(new ChipRead(words, frame.screenY(chip.y()), height, complete, ink));
            }
            return out;
        });
    }
}
