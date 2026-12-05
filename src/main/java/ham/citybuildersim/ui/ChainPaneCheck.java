package ham.citybuildersim.ui;

import ham.citybuildersim.ChainPictureCheck;
import ham.citybuildersim.ChainView;
import ham.citybuildersim.Game;
import ham.citybuildersim.Sankey;
import javafx.scene.Scene;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import java.util.Arrays;

/** The combined picture on the real drawer, kept and built new at the same camera (UX26). */
public final class ChainPaneCheck {
    private ChainPaneCheck() { }

    private static ChainPane draw(Kept.Pool pool, ChainView.Chain c, ChainPane.State state) {
        ChainPane[] pane = new ChainPane[1];
        Kept.draw(pool, () -> pane[0] = ChainPane.of(c, 1300, 650, state, key -> { }));
        return pane[0];
    }

    private static int[] pixels(ChainPane pane) {
        StackPane root = new StackPane(pane);
        new Scene(root, 1350, 950);
        root.applyCss(); root.layout();
        WritableImage image = root.snapshot(null, null);
        int[] pixels = new int[(int) image.getWidth() * (int) image.getHeight()];
        image.getPixelReader().getPixels(0, 0, (int) image.getWidth(), (int) image.getHeight(), javafx.scene.image.PixelFormat.getIntArgbInstance(), pixels, 0, (int) image.getWidth());
        root.getChildren().clear();
        return pixels;
    }

    public static void run(Game game) throws Exception {
        ChainView.Chain chain = ChainView.picture(game);
        FollowBench.fx(() -> {
            Kept.Pool pool = new Kept.Pool();
            ChainPane.State state = new ChainPane.State();
            ChainPane pane = draw(pool, chain, state);
            ChainPictureCheck.check("6. picture opens at fit", state.camera.zoom() == 1 && state.camera.x() == 0 && state.camera.y() == 0, null);
            boolean fits = true;
            for (Sankey.Box box : pane.drawer().laidOut().boxes()) fits &= box.x() >= 0 && box.y() >= 0
                    && box.right() <= pane.drawer().viewWidth() + .5 && box.y() + box.h() <= pane.drawer().viewHeight() + .5;
            ChainPictureCheck.check("6. every box is inside the picture's fit viewport", fits, null);
            state.camera.set(4, 120, 180); state.onlyAbroad = true;
            pane = draw(pool, chain, state);
            int[] before = pixels(pane);
            Sankey.Layout painted = pane.drawer().laidOut();
            double x = state.camera.x(), y = state.camera.y();
            ChainPane kept = draw(pool, ChainView.picture(game), state);
            ChainPictureCheck.check("7. an equal month's chain reuses its pane and painted layout", kept == pane && kept.drawer().laidOut() == painted, null);
            ChainPictureCheck.check("7. redraw keeps zoom, pan and Only abroad", state.camera.zoom() == 4 && state.camera.x() == x && state.camera.y() == y && kept.onlyAbroad(), state.camera);
            java.util.Set<Sankey.Link> lit = java.util.Set.copyOf(ChainView.abroad(chain).stream().map(ChainView::link).toList());
            boolean light = true; int paths = 0;
            for (javafx.scene.Node node : kept.drawer().parts()) if (node.getUserData() instanceof Sankey.Link link) {
                paths++; light &= node.getOpacity() == (lit.contains(link) ? SankeyPane.LIT : SankeyPane.DIM);
            }
            ChainPictureCheck.check("7. Only abroad actually dims every other painted ribbon", light && paths == kept.drawer().sankey().links().size(), paths);
            ChainView.Chain next = new ChainView.Chain(chain.month() + 1, chain.nodes(), chain.edges(), chain.figures(), chain.recorded(), chain.recipes());
            ChainPane nextMonth = draw(pool, next, state);
            ChainPictureCheck.check("7. a new month with an equal chain repaints nothing", nextMonth.drawer().laidOut() == painted && state.onlyAbroad, null);
            int[] after = pixels(kept);
            ChainPane.State freshState = new ChainPane.State();
            freshState.camera.set(4, x, y); freshState.onlyAbroad = true;
            ChainPane fresh = draw(new Kept.Pool(), chain, freshState);
            ChainPictureCheck.check("7. kept redraw equals a page built new at the same camera and switch", Arrays.equals(before, after) && Arrays.equals(after, pixels(fresh)), null);
            ChainPictureCheck.check("6. the pane's foot is its camera's layout", kept.foot().equals(ChainView.foot(kept.drawer().laidOut(), chain)), kept.foot());
            return null;
        });
    }

    public static void afterLoad(ChainView.Chain empty) throws Exception {
        FollowBench.fx(() -> {
            ChainPane pane = draw(new Kept.Pool(), empty, new ChainPane.State());
            boolean notice = pane.getChildren().stream().anyMatch(n -> n instanceof javafx.scene.control.Label label && ChainPane.AFTER_LOAD.equals(label.getText()));
            ChainPictureCheck.check("8. the loaded pane shows its structures and the one line, with no ribbon", notice && pane.drawer().laidOut().ribbons().isEmpty()
                    && pane.drawer().laidOut().boxes().size() == empty.nodes().size(), null);
            return null;
        });
    }
}
