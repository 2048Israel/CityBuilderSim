package ham.citybuildersim.ui;

import ham.citybuildersim.ChainView;
import ham.citybuildersim.Sankey;
import ham.citybuildersim.SectorView;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Every sector on the one picture (UX26), on SankeyPane's drawer and camera.
 * WHY. The stage list could name a business's purchases but could show neither its works nor a good's whole path.
 * The chain model owns every figure; this pane only paints it. Camera and abroad state belong to the open view.
 */
public final class ChainPane extends VBox {
    public static final String AFTER_LOAD = "Who sold to whom is drawn once a month has run.";

    /** Session state, never saved and never reset by a redraw. */
    public static final class State {
        public final SankeyPane.Camera camera = new SankeyPane.Camera();
        public boolean onlyAbroad;
        private SankeyPane clickDrawer;
        public void reset() {
            if (clickDrawer != null) clickDrawer.cancelNodeOpen();
            clickDrawer = null;
            camera.fit(); onlyAbroad = false;
        }
    }

    private final Kept.Pool pool = new Kept.Pool();
    private ChainView.Chain chain;
    private State state;
    private SankeyPane drawer;
    private Label foot;

    private ChainPane() { setSpacing(8); }

    @Override protected double computeMinWidth(double height) { return 0; }

    @Override protected void layoutChildren() {
        if (drawer != null && getWidth() > 0 && drawer.viewWidth() != getWidth()) {
            drawer.set(drawer.sankey(), getWidth());
            foot.setMaxWidth(getWidth());
        }
        super.layoutChildren();
    }

    public static ChainPane of(ChainView.Chain chain, double width, double height, State state, Consumer<String> open) {
        return of(chain, width, height, state, open, key -> Icons.SECTOR);
    }

    public static ChainPane of(ChainView.Chain chain, double width, double height, State state, Consumer<String> open,
                               java.util.function.Function<String, String> icons) {
        ChainPane pane = Kept.of(ChainPane.class, ChainPane::new);
        pane.chain = chain;
        pane.state = state;
        double actualWidth = pane.getWidth() > 0 ? pane.getWidth() : width;
        Kept.draw(pane.pool, () -> {
            CheckBox abroad = Kept.of(CheckBox.class, CheckBox::new);
            abroad.setText("Only abroad");
            abroad.setSelected(state.onlyAbroad);
            abroad.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            Kept.give(abroad.onActionProperty(), e -> { state.onlyAbroad = abroad.isSelected(); pane.light(null); });
            Label notice = Kept.label(chain.recorded() ? "" : AFTER_LOAD);
            notice.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            Sankey sankey = ChainView.sankey(chain).withStyle(Sankey.Style.WIDE.withHeads(List.of(
                    "Abroad, as bought", "The ground", "The works", "The makers", "Shops and services", "The final buyers")));
            pane.drawer = Kept.scope("drawer", () -> SankeyPane.of(sankey, actualWidth, height, open, state.camera,
                    n -> n.icon() == Sankey.Icon.SECTOR ? icons.apply(n.door()) : n.icon() == Sankey.Icon.GLOBE ? Icons.GLOBE : null,
                    new Paint(chain.nodes().stream().collect(Collectors.toMap(ChainView.Node::key, n -> n))), true, true));
            pane.foot = Kept.label("");
            pane.foot.setWrapText(true);
            pane.foot.setMaxWidth(actualWidth);
            pane.foot.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
            pane.drawer.onLink(pane::light);
            pane.drawer.linkTip(pane::tip);
            pane.drawer.onLayout(layout -> pane.foot.setText(ChainView.foot(layout, pane.chain)));
            pane.foot.setText(ChainView.foot(pane.drawer.laidOut(), chain));
            pane.light(null);
            List<Node> children = new ArrayList<>(List.of(abroad));
            if (!chain.recorded()) children.add(notice);
            children.add(pane.drawer);
            if (chain.recorded()) children.add(pane.foot);
            Kept.set(pane.getChildren(), children);
        });
        return pane;
    }

    /** This live page's navigation context; test-only panes need not opt in. */
    public void navigationContext(Object context, java.util.function.BooleanSupplier active) {
        if (state.clickDrawer != drawer) {
            if (state.clickDrawer != null) state.clickDrawer.cancelNodeOpen();
            state.clickDrawer = drawer;
        }
        drawer.deferNodeOpen(context, active);
    }

    private List<ChainView.Edge> edges(Sankey.Link link) {
        if (state.onlyAbroad) return ChainView.abroad(chain);
        if (link == null) return null;
        for (ChainView.Edge edge : chain.edges()) if (ChainView.link(edge).equals(link))
            return edge.good() == null ? List.of(edge) : ChainView.path(chain, edge.good());
        return List.of();
    }

    private void light(Sankey.Link link) {
        List<ChainView.Edge> edges = edges(link);
        drawer.lit(edges == null ? null : edges.stream().map(ChainView::link).toList());
    }

    private String tip(Sankey.Link link) {
        List<ChainView.Edge> edges = edges(link);
        return edges == null ? link.note() : edges.stream().map(e -> label(e.from()) + " → " + label(e.to()) + " · " + e.words())
                .collect(Collectors.joining("\n"));
    }

    private String label(String key) {
        return chain.nodes().stream().filter(n -> n.key().equals(key)).map(ChainView.Node::label).findFirst().orElse(key);
    }

    public SankeyPane drawer() { return drawer; }
    public String foot() { return foot.getText(); }
    public boolean onlyAbroad() { return state.onlyAbroad; }

    /** The paint stamp is the nodes' data, so a new equal snapshot paints nothing. */
    private record Paint(Map<String, ChainView.Node> nodes) implements SankeyPane.NodePainter {
        @Override public List<Node> paint(Sankey.Node node, Sankey.Box box) {
            ChainView.Node sector = nodes.get(node.key());
            if (node.key().equals(ChainView.SOLD) && box.h() >= 80 && node.note() != null) {
                Label goods = Kept.label(node.note());
                goods.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
                goods.setLayoutX(box.right() + 6); goods.setLayoutY(box.middle() + 16);
                goods.setMaxWidth(140); goods.setWrapText(true); goods.setMouseTransparent(true);
                return List.of(goods);
            }
            if (sector == null) return List.of();
            List<Node> marks = new ArrayList<>();
            double step = Math.min(14, Math.max(2, box.h() / (sector.works().size() + 1)));
            double y = box.y();
            for (ChainView.Block block : sector.works()) {
                final double at = y;
                marks.addAll(Kept.scope(block.building(), () -> {
                    Rectangle outline = Kept.of(Rectangle.class, Rectangle::new);
                    outline.setX(box.right() + 4); outline.setY(at); outline.setWidth(46); outline.setHeight(Math.max(1, step - 2));
                    outline.setFill(Color.web(Palette.RAISED));
                    outline.setStroke(Color.web(block.binds() ? Palette.WARN : Palette.TEXT_SPENT));
                    Rectangle fill = Kept.of(Rectangle.class, Rectangle::new);
                    fill.setX(box.right() + 4); fill.setY(at); fill.setWidth(46 * (Double.isFinite(block.run()) ? Math.max(0, Math.min(1, block.run())) : 0));
                    fill.setHeight(Math.max(1, step - 2));
                    fill.setFill(Color.web(block.binds() ? Palette.WARN : Palette.BUSINESS));
                    fill.setMouseTransparent(true);
                    Kept.tip(outline, block.building() + " · " + block.standing() + " standing · "
                            + (Double.isFinite(block.run()) ? ham.citybuildersim.Formats.INSTANCE.pct(block.run()) : "run not recorded")
                            + (block.binds() ? " · its gate binds" : ""), SankeyPane.TIP_MILLIS);
                    return List.<Node>of(outline, fill);
                }));
                y += step;
            }
            if (!sector.tank().held().isEmpty()) {
                double x = box.right() + 4;
                for (SectorView.Held held : sector.tank().held()) {
                    Rectangle tank = Kept.of(Rectangle.class, Rectangle::new);
                    tank.setUserData(held);
                    double share = sector.tank().money() > 0 ? held.money() / sector.tank().money() : 1.0 / sector.tank().held().size();
                    tank.setX(x); tank.setY(y + 2); tank.setWidth(46 * share); tank.setHeight(5);
                    tank.setFill(Color.web(ham.citybuildersim.IndustryView.colour(held.good()), .6));
                    tank.setStroke(Color.web(Palette.TEXT_LABEL));
                    Kept.tip(tank, held.good().label() + " · " + SectorView.unitsWords(held.good(), held.units()), SankeyPane.TIP_MILLIS);
                    marks.add(tank);
                    x += 46 * share;
                }
            }
            return marks;
        }
    }
}
