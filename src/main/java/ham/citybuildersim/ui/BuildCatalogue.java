package ham.citybuildersim.ui;

import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.BuildCard;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.CityNeeds;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

import static ham.citybuildersim.ui.Money.money;
import static ham.citybuildersim.ui.Money.unitPrice;

/**
 * What Wide opens on a Build category: every kind at once in a table, by family and group, in the same columns, and sorted by any of them
 * (UX7; UX1's mockup 10).
 *
 * WHY THIS EXISTS
 *
 * The panel's tiles say what a building is and whose; to set sixty of them side by side - what each makes, its price, its price in months
 * of what it adds, what its owner would make on it - is a table's work, and the sheet has the width for two of them abreast. A row is
 * picked as a tile is, and the one card at the foot is the panel's (BuildScreen.chosen()).
 *
 * The figures are BuildTiles', the panel's own: nothing is figured here.
 */
final class BuildCatalogue {

    /** The columns' widths, in order: the group, the building, the city's, the market's, what it makes, all in, its price, its owner's month, its posts. */
    static final double GROUP = 108, NAME = 196, COUNT = 60, MAKES = 146, COST = 66, PRICE = 92, OWNER = 84, POSTS = 46;

    /** A table's width, and the room between two. */
    static final double WIDE = GROUP + NAME + 2 * COUNT + MAKES + COST + PRICE + OWNER + POSTS, APART = 18;

    /** A row's height. */
    static final double ROW = 20;

    private final UserInterface ui;
    private final BuildScreen build;

    BuildCatalogue(UserInterface ui, BuildScreen build) {
        this.ui = ui;
        this.build = build;
    }

    /** The table: one column of groups, or two abreast where the sheet has the room, split where their rows are even. */
    Region sheet(BuildAdvice.Category c, BuildTiles.Page whole, BuildTiles.Page shown, List<CityNeeds.Need> needs) {
        FlowPane flow = Kept.flow(APART, 14);
        flow.setAlignment(Pos.TOP_LEFT);
        flow.setRowValignment(VPos.TOP);
        build.wrapToScroller(flow);
        if (shown.folds().isEmpty()) {
            flow.getChildren().add(Kept.scope("empty", () -> build.panel.noneShown(c, false)));
            return flow;
        }
        List<Part> parts = new ArrayList<>();
        for (BuildTiles.Fold f : shown.folds()) {
            boolean open = !whole.inFolds() || !build.panel.folded.contains(f.family());
            if (whole.inFolds()) parts.add(new Part(f, null, open));
            if (open) for (BuildTiles.Cluster k : f.clusters()) parts.add(new Part(f, k, true));
        }
        int rows = 0, half = 0, cut = parts.size();
        for (Part p : parts) rows += p.rows();
        // Where the halves are even: at a family's header where there are families, else at a group.
        double least = rows;
        for (int i = 1; i < parts.size(); i++) {
            half += parts.get(i - 1).rows();
            if (whole.inFolds() && parts.get(i).cluster() != null) continue;
            if (Math.abs(rows - 2.0 * half) < least) {
                least = Math.abs(rows - 2.0 * half);
                cut = i;
            }
        }
        // A short page is one table: two of a few rows each would only be read twice.
        if (rows <= 16) cut = parts.size();
        List<Part> first = parts.subList(0, cut), second = parts.subList(cut, parts.size());
        flow.getChildren().add(Kept.scope("first", () -> table(c, first, needs)));
        if (!second.isEmpty()) flow.getChildren().add(Kept.scope("second", () -> table(c, second, needs)));
        return flow;
    }

    /** A family's header, or a group of it. */
    private record Part(BuildTiles.Fold fold, BuildTiles.Cluster cluster, boolean open) {
        int rows() { return cluster == null ? 2 : Math.max(3, cluster.tiles().size()); }
    }

    private VBox table(BuildAdvice.Category c, List<Part> parts, List<CityNeeds.Need> needs) {
        VBox box = Kept.column(0, Kept.scope("columns", () -> columns(c)));
        for (Part p : parts) {
            box.getChildren().add(p.cluster() == null ? Kept.scope("family:" + p.fold().family(), () -> build.panel.family(p.fold(), p.open()))
                    : Kept.scope("group:" + p.cluster().title(), () -> group(c, p.cluster(), needs)));
        }
        box.setMinWidth(WIDE);
        box.setPrefWidth(WIDE);
        box.setMaxWidth(WIDE);
        return box;
    }

    /** The columns' names: a click sorts by one, a second puts the game's order back. */
    private HBox columns(BuildAdvice.Category c) {
        boolean market = !c.cityBuilds();
        HBox row = Kept.row(0,
                column("GROUP", GROUP, Pos.CENTER_LEFT, BuildTiles.Sort.SHORTFALL, "Show the groups with the largest shortfalls first."),
                column("BUILDING", NAME, Pos.CENTER_LEFT, BuildTiles.Sort.NAME, "Sort by building name."),
                column("PUBLIC", COUNT, Pos.CENTER_RIGHT, market ? null : BuildTiles.Sort.STANDING, "Show the most common completed buildings first."),
                column(market ? "PRIVATE" : "", COUNT, Pos.CENTER_RIGHT, market ? BuildTiles.Sort.STANDING : null, "Show the most common completed buildings first."),
                column("CAPACITY", MAKES, Pos.CENTER_RIGHT, null, null),
                column("TOTAL", COST, Pos.CENTER_RIGHT, BuildTiles.Sort.COST, "Show the highest total price first."),
                column(market ? "PRICE" : "UNIT COST", PRICE, Pos.CENTER_RIGHT, BuildTiles.Sort.PRICE, market ? "Sort by unit cost or months of value added, lowest first." : "Show the lowest cost per unit first."),
                column(market ? "PROFIT" : " ", OWNER, Pos.CENTER_RIGHT, market ? BuildTiles.Sort.OWNER : null, "Show the highest estimated monthly profit per building first."),
                column("STAFF", POSTS, Pos.CENTER_RIGHT, BuildTiles.Sort.POSTS, "Show the largest staffing requirement first."));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinHeight(ROW + 2);
        return row;
    }

    private Label column(String words, double wide, Pos at, BuildTiles.Sort by, String tip) {
        return Kept.scope("column:" + words, () -> {
            boolean on = by != null && build.panel.sort == by;
            Label l = cell(words + (on ? " ▾" : ""), wide, at);
            l.setStyle(Palette.strong(Palette.SIZE_CAPTION, on ? Palette.TEXT_HEAD : Palette.TEXT_MUTED) + PADDED + (by == null ? "" : " -fx-cursor: hand;"));
            if (by != null) {
                Kept.tip(l, tip, 400);
                Kept.give(l.onMouseClickedProperty(), e -> {
                    build.panel.sort = on ? BuildTiles.Sort.ORDER : by;
                    build.again();
                });
            }
            return l;
        });
    }

    private static final String PADDED = " -fx-padding: 0 5 0 5;";

    private static Label cell(String words, double wide, Pos at) {
        Label l = Kept.label(words);
        l.setMinWidth(wide);
        l.setPrefWidth(wide);
        l.setMaxWidth(wide);
        l.setAlignment(at);
        return l;
    }

    /** A group: its name and its supply - a ring's reading, on the city's - down the side of its rows. */
    private HBox group(BuildAdvice.Category c, BuildTiles.Cluster k, List<CityNeeds.Need> needs) {
        Label name = Kept.label(k.title());
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_HEAD));
        name.setMinHeight(Region.USE_PREF_SIZE);
        Label of = Kept.label(k.measure() == null ? build.panel.supplyWords(k) : measureWords(k, needs));
        of.setWrapText(true);
        of.setMinWidth(0);
        of.setMinHeight(Region.USE_PREF_SIZE);
        of.setStyle(BuildScreen.wordsAt(8.5, k.supply() != null && k.supply().isShort() ? BuildPanel.supplyTone(k.supply()) : Palette.TEXT_MUTED));
        VBox side = Kept.column(0, name, of);
        if (k.measure() != null) {
            side.getChildren().add(Kept.scope("why", () -> {
                HBox row = Kept.row(0, build.panel.whyDoor(k.measure()));
                row.setMinHeight(Region.USE_PREF_SIZE);
                return row;
            }));
        }
        side.setMinWidth(GROUP);
        side.setPrefWidth(GROUP);
        side.setMaxWidth(GROUP);
        side.setStyle("-fx-padding: 3 6 3 4;");
        double most = 0;
        for (BuildTiles.Tile t : k.tiles()) if (Double.isFinite(t.figures().bar1())) most = Math.max(most, t.figures().bar1());
        final double scale = most;
        VBox rows = Kept.column(0);
        for (BuildTiles.Tile t : k.tiles()) rows.getChildren().add(Kept.scope("tile:" + t.name(), () -> row(c, k, t, scale)));
        HBox.setHgrow(rows, Priority.ALWAYS);
        HBox group = Kept.row(0, side, rows);
        group.setStyle("-fx-border-color: transparent transparent " + Palette.EDGE + " transparent;");
        build.landed(k.measure(), group);
        return group;
    }

    /** A ring's reading, for the side of its rows. */
    private String measureWords(BuildTiles.Cluster k, List<CityNeeds.Need> needs) {
        BuildScreen.RingWords w = build.ringWords(k.measure(), needs);
        return w.figure() + " · " + w.shortLine();
    }

    /** A building's row. */
    private HBox row(BuildAdvice.Category c, BuildTiles.Cluster k, BuildTiles.Tile t, double scale) {
        BuildCard.Figures f = t.figures();
        BuildingsTemplate template = t.template();
        boolean on = t.name().equals(build.panel.picked);
        boolean fresh = build.seeNew(template);
        BuildingLook.Look look = BuildingLook.of(template);
        String tone = t.none() ? Palette.TEXT_LABEL : Palette.TEXT_HEAD;

        Label name = cell(t.name(), NAME, Pos.CENTER_LEFT);
        name.setGraphic(Pieces.icon(look.icon(), look.colour(), 13));
        name.setGraphicTextGap(6);
        name.setStyle(Palette.words(Palette.SIZE_LABEL, fresh ? Palette.DISCOVERY : tone) + PADDED);

        HBox ours = Kept.scope("ours", () -> counted(t.onSite().citys(), t.citysStanding(), Palette.BUILDING));
        HBox theirs = Kept.scope("theirs", () -> counted(t.onSite().markets(), t.marketsStanding(), Palette.BUSINESS));

        boolean kw = BuildCard.KILOWATTS.equals(f.words());
        Label gives = cell(kw ? Money.power(f.figure()) : (BuildScreen.shortOrWhole(f.figure()) + " " + f.words().trim()).trim().replace(" a month", "/mo"), MAKES, Pos.CENTER_RIGHT);
        gives.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL) + PADDED);
        Label cost = cell(unitPrice(f.price()), COST, Pos.CENTER_RIGHT);
        cost.setStyle(Palette.figure(Palette.SIZE_LABEL, f.price() <= ui.game.getCash() ? Palette.TEXT_BODY : Palette.BAD) + PADDED);

        String[] bars = BuildScreen.barWords(f, k.measure());
        Label price = Kept.label(bars[1]);
        price.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_BODY));
        price.setMinWidth(Region.USE_PREF_SIZE);
        HBox priced = Kept.row(4);
        if (t.best()) priced.getChildren().add(Kept.scope("best", () -> BuildPanel.mark(BuildPanel.STAR, Palette.GOOD, 11, 11)));
        if (scale > 0 && Double.isFinite(f.bar1()) && k.tiles().size() > 1) priced.getChildren().add(Kept.scope("bar", () -> Pieces.bar(f.bar1() / scale, Palette.ACCENT, 22, 4)));
        priced.getChildren().add(price);
        fixed(priced, PRICE);
        Kept.tip(priced, bars[0], 400);

        HBox owner = Kept.row(4);
        if (t.buysByEstimate()) {
            double makes = t.investors().estimate();
            if (t.loses()) owner.getChildren().add(Kept.scope("loses", () -> BuildPanel.mark(BuildPanel.TRIANGLE, Palette.WARN, 10, 9)));
            owner.getChildren().add(Kept.scope("makes", () -> {
                Label l = Kept.label((makes > 0 ? "+" : "") + money(makes));
                l.setStyle(Palette.figure(Palette.SIZE_LABEL, t.loses() ? Palette.WARN : Palette.GOOD));
                l.setMinWidth(Region.USE_PREF_SIZE);
                return l;
            }));
        }
        fixed(owner, OWNER);
        Label posts = cell(t.posts() == 0 ? "–" : Money.formatter.format(t.posts()), POSTS, Pos.CENTER_RIGHT);
        posts.setStyle(Palette.figure(Palette.SIZE_LABEL, t.staffed() ? Palette.TEXT_LABEL : Palette.WARN) + PADDED);

        HBox row = Kept.row(0, name, ours, theirs, gives, cost, priced, owner, posts);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinHeight(ROW);
        row.setMaxHeight(ROW);
        String rest = "-fx-cursor: hand; " + (on ? "-fx-border-color: transparent transparent transparent " + Palette.TEXT_HEAD + "; -fx-border-width: 0 0 0 2; " : "")
                + "-fx-background-color: ";
        String back = on ? Palette.HOVER : "transparent";
        row.setStyle(rest + (row.isHover() ? Palette.HOVER : back) + ";");
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(rest + Palette.HOVER + ";"));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest + back + ";"));
        Kept.tip(row, build.panel.tipWords(t), 500);
        Kept.give(row.onMouseClickedProperty(), e -> build.panel.pick(c, k, t));
        row.getProperties().put(BuildPanel.TILE, t.name());
        build.file(template, () -> {
            long n = build.orderQty.getOrDefault(t.name(), 0L);
            name.setText(n > 0 ? t.name() + "  ×" + BuildPanel.shortCount(n) : t.name());
        });
        build.landed(t.name(), row);
        return row;
    }

    /** A count's cell: what is on site of it, and what stands. */
    private static HBox counted(long coming, long standing, String colour) {
        HBox box = Kept.row(3);
        if (coming > 0) box.getChildren().add(Kept.scope("site", () -> BuildPanel.coming(coming, colour)));
        if (standing > 0) box.getChildren().add(Kept.scope("standing", () -> BuildPanel.count(standing, colour)));
        fixed(box, COUNT);
        return box;
    }

    private static void fixed(HBox box, double wide) {
        box.setAlignment(Pos.CENTER_RIGHT);
        box.setMinWidth(wide);
        box.setPrefWidth(wide);
        box.setMaxWidth(wide);
        box.setStyle(PADDED);
    }
}
