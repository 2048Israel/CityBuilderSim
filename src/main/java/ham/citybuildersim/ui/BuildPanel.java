package ham.citybuildersim.ui;

import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.BuildCard;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.CityNeeds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.TextAlignment;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static ham.citybuildersim.ui.Money.formatter;
import static ham.citybuildersim.ui.Pieces.icon;
import static ham.citybuildersim.ui.Pieces.tint;

/**
 * A Build category's page: its head - the fourteen categories as icons in two labelled sets, the filters and the sort - its
 * tiles, a building each, under their groups and families, and the box of the one card at its foot (UX7; UX1's P4 A, mockup 9).
 *
 * WHY THIS EXISTS
 *
 * A category was a page of cards, 300 px each with every figure on its face: 63 of them on Industry in a city fifty years old,
 * fourteen screens of them, one icon for them all, and "you have N" counting the city's and the market's as one. Here a building is a
 * tile with its own icon and colour (BuildingLook), its count in its owner's colour, and what matters of it said by two marks: ▲ its
 * owner would lose on it, ★ the most per dollar of those that pay. What its card said is on the one card at the page's foot
 * (BuildScreen.chosen()) for the tile picked.
 *
 * WHAT IS WHOSE
 *
 * Pink, the building colour, is the city's and violet, the business colour, the market's: on the sets, the tiles' counts, a
 * family's and the card's. What stands is its kind's owner's (MapBuildings.ownerOf()); what is on site is told by who pays.
 *
 * Laid out as a head that stays, the tiles in a scroller of their own, and the foot under it: in the panel, and the same over
 * the map with the catalogue (BuildCatalogue) in the tiles' place. Drawn kept (Kept), every tile a scope keyed by its building.
 */
final class BuildPanel {

    /** What the panel's page is wide inside its margins: 560 less them and the scroller's bar. */
    static final double INNER = 516;

    /** A tile's column: its square, and its name wrapped under it. */
    static final double CELL = 62;

    /** A tile's square. */
    static final double SQUARE = 52;

    /** A group of four or fewer is half the page wide, so two stand side by side; a larger one is the whole of it. */
    static final double HALF = 252;

    /** Between two groups side by side. */
    private static final double BETWEEN = INNER - 2 * HALF;

    /** A category's button. */
    private static final double BUTTON = 32;

    /** The height the tiles ask for before they grow into what the head and the foot leave. */
    private static final double BODY_LEAST = 120;

    /** The page's margin: the window's own padding under every page, taken back. */
    private static final Insets FLUSH = new Insets(0, 0, -14, 0);

    private static final Insets HEAD = new Insets(6, 16, 8, 16), BODY = new Insets(8, 12, 14, 16), FOOT = new Insets(9, 16, 10, 16);

    private final UserInterface ui;
    private final BuildScreen build;

    BuildPanel(UserInterface ui, BuildScreen build) {
        this.ui = ui;
        this.build = build;
    }

    /* =====================================================================
       WHAT THE PLAYER CHOSE, for as long as the city is open
       ===================================================================== */

    /** The building picked, by name: the foot's card. Null for none; a name that is not on the page on show picks nothing there. */
    String picked;

    /** Which tiles are shown, and whether the city's own alone. */
    BuildTiles.Show show = BuildTiles.Show.ALL;
    boolean mine;

    /** Their order. */
    BuildTiles.Sort sort = BuildTiles.Sort.ORDER;

    /** What the catalogue's box looks for in their names. */
    String find = "";

    /** The families folded. */
    final Set<BuildingLook.Family> folded = EnumSet.noneOf(BuildingLook.Family.class);

    /** A building picked that must be on show: its family unfolded, and the filters put away. */
    void reveal(BuildingsTemplate t) {
        picked = t.getName();
        unfilter();
        folded.remove(BuildingLook.family(t));
    }

    /** The filters put away, for what another screen's door opens the page on. */
    void unfilter() {
        show = BuildTiles.Show.ALL;
        mine = false;
        find = "";
    }

    /** Another city: nothing picked, nothing folded or filtered, the game's order. */
    void leaveCity() {
        picked = null;
        unfilter();
        sort = BuildTiles.Sort.ORDER;
        folded.clear();
        forgetHeads();
    }

    /** The filters, in the order they stand in. */
    private static final List<BuildTiles.Show> SHOWS = List.of(BuildTiles.Show.NEEDED, BuildTiles.Show.STAFF, BuildTiles.Show.ALL);

    /* =====================================================================
       THE PAGE: a head that stays, the tiles in their scroller, the foot
       ===================================================================== */

    /** The page put in the window: what stays at its top, what scrolls, with what is new on it over that (null for none), and the foot (null for none). */
    void lay(VBox head, Region fresh, Region body, VBox foot) {
        VBox page = Kept.scope("page", () -> {
            VBox content = fresh == null ? Kept.column(0, body) : Kept.column(8, fresh, body);
            content.setAlignment(Pos.TOP_LEFT);
            content.setPadding(BODY);
            ScrollPane scroll = Kept.of(ScrollPane.class, ScrollPane::new);
            if (scroll.getContent() != content) scroll.setContent(content);
            scroll.setFitToWidth(true);
            scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scroll.setMinHeight(0);
            // In the window the page is as tall as the panel, and the scroller takes what the head and the foot leave; a bench, with no
            // window to fill, has it at its least.
            scroll.setPrefHeight(BODY_LEAST);
            scroll.setMaxHeight(Double.MAX_VALUE);
            scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
            scroll.getStyleClass().setAll("scroll-pane", "build-tiles");
            VBox.setVgrow(scroll, Priority.ALWAYS);
            VBox p = Kept.column(0, head, scroll);
            if (foot != null) p.getChildren().add(foot);
            p.setFillWidth(true);
            p.setMaxWidth(Double.MAX_VALUE);
            VBox.setVgrow(p, Priority.ALWAYS);
            // The foot is the panel's own: the window's padding under a page is under its scroller's words, and nothing scrolls out here.
            VBox.setMargin(p, FLUSH);
            return p;
        });
        ui.setPage(page);
    }

    /** The head: the categories, and on a category's page what it may be narrowed by. */
    VBox head(String current, BuildAdvice.Category c, BuildTiles.Page whole, List<CityNeeds.Need> needs, boolean narrow) {
        VBox head = Kept.column(7, Kept.scope("categories", () -> categories(current, needs, narrow)));
        if (c != null) {
            head.getChildren().add(Kept.scope("filters", () -> filters(c, whole, narrow)));
            if (narrow) head.getChildren().add(Kept.scope("legend", () -> legend(c)));
        }
        head.setFillWidth(true);
        head.setPadding(HEAD);
        head.setMinHeight(Region.USE_PREF_SIZE);
        head.setStyle("-fx-border-color: transparent transparent " + Palette.EDGE + " transparent;");
        return head;
    }

    /** The foot's box, for what stands in it. */
    VBox foot(Node... kids) {
        VBox foot = Kept.column(7, kids);
        foot.setFillWidth(true);
        foot.setPadding(FOOT);
        foot.setMinHeight(Region.USE_PREF_SIZE);
        foot.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-border-color: " + Palette.EDGE + " transparent transparent transparent;");
        return foot;
    }

    /* =====================================================================
       THE CATEGORIES: fourteen icons, in two labelled sets
       ===================================================================== */

    /** The keys a category's button, a tile, a city group's head and a family's header carry their own under, for the checks. */
    static final String CATEGORY = "build.category", TILE = "build.tile", MEASURE = "build.measure", FAMILY = "build.family";

    /** The two sets' labels. */
    static final String CITYS_JOB = "THE CITY'S JOB", MARKETS = "THE MARKET'S";

    private Region categories(String current, List<CityNeeds.Need> needs, boolean narrow) {
        // R5: the buildings that show NEW, once for the sets (none in a city founded the default way): a category holding one carries a dot.
        List<BuildingsTemplate> fresh = build.shownNew();
        HBox ours = Kept.row(4), theirs = Kept.row(4);
        for (BuildScreen.BuildCategory cat : BuildScreen.buildCategories()) {
            boolean market = BuildScreen.investorBuilt(cat.types());
            (market ? theirs : ours).getChildren().add(Kept.scope(cat.name(), () -> category(cat.name(), market, cat.name().equals(current), needs,
                    BuildScreen.newOnPage(fresh, cat.name()))));
        }
        Label job = Kept.label(CITYS_JOB);
        job.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.BUILDING));
        job.setMinWidth(Region.USE_PREF_SIZE);
        Label market = Kept.label(MARKETS);
        market.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.BUSINESS));
        market.setMinWidth(Region.USE_PREF_SIZE);
        Label may = Kept.label("· you may add");
        may.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        may.setMinWidth(Region.USE_PREF_SIZE);
        whose(job, "Nobody builds these but the city.");
        whose(market, INVESTORS_BUILD);
        whose(may, INVESTORS_BUILD);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox ways = Kept.scope("ways", () -> build.ways(current));
        ours.setAlignment(Pos.CENTER_LEFT);
        theirs.setAlignment(Pos.CENTER_LEFT);
        if (!narrow) {
            return Kept.scope("wide", () -> {
                HBox row = Kept.row(10, job, ours, market, may, theirs, gap, ways);
                row.setAlignment(Pos.CENTER_LEFT);
                return row;
            });
        }
        return Kept.scope("panel", () -> {
            job.setPrefWidth(5 * BUTTON + 4 * 4 + 12);
            HBox words = Kept.row(4, job, market, may, gap, ways);
            words.setAlignment(Pos.CENTER_LEFT);
            return Kept.column(4, words, Kept.row(16, ours, theirs));
        });
    }

    /** What building one of a market's kinds is, for the city: under its set's label. */
    static final String INVESTORS_BUILD = "Investors put these up whenever they pay. Building one yourself spends the city's cash and land"
            + " on a business someone else runs and keeps the earnings from. Worth it when investors are too broke, too cautious or short of land.";

    private static void whose(Label set, String words) {
        javafx.scene.control.Tooltip tip = Kept.tip(set, words, 300);
        tip.setWrapText(true);
        tip.setMaxWidth(360);
    }

    /** A category's button: its icon, edged in its set's colour; on the city's, its need's state as a dot (UX4's reading, the Overview tile's). */
    private StackPane category(String name, boolean market, boolean on, List<CityNeeds.Need> needs, List<BuildingsTemplate> fresh) {
        String colour = market ? Palette.BUSINESS : Palette.BUILDING;
        CityNeeds.Need worst = market ? null : BuildScreen.tileNeed(name, needs);
        StackPane b = Kept.stack(icon(Icons.ofCategory(name), on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL, 16));
        if (!market) {
            b.getChildren().add(Kept.scope("need", () -> {
                Region dot = dot(BuildScreen.verdict(worst == null ? 0 : worst.verdictLevel()), 8);
                StackPane.setAlignment(dot, Pos.TOP_RIGHT);
                StackPane.setMargin(dot, DOT);
                return dot;
            }));
        }
        if (!fresh.isEmpty()) {
            b.getChildren().add(Kept.scope("new", () -> {
                Region dot = BuildScreen.newDot();
                StackPane.setAlignment(dot, Pos.BOTTOM_RIGHT);
                StackPane.setMargin(dot, DOT);
                return dot;
            }));
        }
        b.setMinSize(BUTTON, BUTTON);
        Pieces.prefSize(b, BUTTON, BUTTON);
        b.setMaxSize(BUTTON, BUTTON);
        String rest = "-fx-background-radius: 7; -fx-border-radius: 7; -fx-cursor: hand; -fx-background-color: "
                + (on ? tint(colour, .28) : Palette.CONTROL) + "; -fx-border-color: ";
        String edge = on ? colour : tint(colour, .45);
        b.setStyle(rest + (b.isHover() ? colour : edge) + ";");
        Kept.give(b.onMouseEnteredProperty(), e -> b.setStyle(rest + colour + ";"));
        Kept.give(b.onMouseExitedProperty(), e -> b.setStyle(rest + edge + ";"));
        b.getProperties().put(CATEGORY, name);
        b.setAccessibleText(name);
        Kept.tip(b, name + (market ? "\nInvestors build these themselves; you may add to them."
                : worst == null ? "\nNobody builds these but the city. Nothing near its line."
                : "\nNobody builds these but the city. " + worst.label() + ": " + worst.reading())
                + (fresh.isEmpty() ? "" : BuildScreen.newWords(fresh)), 250);
        Kept.give(b.onMouseClickedProperty(), e -> build.openCategory(name));
        return b;
    }

    private static final Insets DOT = new Insets(2);

    private static Region dot(String colour, double size) {
        Region dot = Kept.region();
        dot.setMinSize(size, size);
        Pieces.prefSize(dot, size, size);
        dot.setMaxSize(size, size);
        dot.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: " + size / 2 + ";");
        return dot;
    }

    /* =====================================================================
       THE FILTERS, THE SORT AND THE KEY
       ===================================================================== */

    private Region filters(BuildAdvice.Category c, BuildTiles.Page whole, boolean narrow) {
        boolean own = mine && !c.cityBuilds();
        HBox seg = Kept.row(0);
        seg.setAlignment(Pos.CENTER_LEFT);
        seg.setStyle("-fx-background-color: " + Palette.PINNED + "; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: " + Palette.EDGE + ";");
        for (BuildTiles.Show s : SHOWS) {
            seg.getChildren().add(Kept.scope(s, () -> segment(s.label(), whole.count(s, own), s == show, () -> {
                show = s;
                build.again();
            })));
        }
        HBox row = Kept.row(6, seg);
        row.setAlignment(Pos.CENTER_LEFT);
        if (!c.cityBuilds()) {
            row.getChildren().add(Kept.scope("mine", () -> {
                Label l = segment(BuildTiles.OWN, whole.count(show, true), mine, () -> {
                    mine = !mine;
                    build.again();
                });
                Kept.tip(l, "Only the kinds the city has ordered some of", 300);
                return l;
            }));
        }
        if (!narrow) {
            Region box = Kept.scope("find", () -> Pieces.searchBox(find, "Find a building", 210, words -> {
                find = words;
                build.again();
            }, () -> { if (ui.rootMenu != null) ui.rootMenu.requestFocus(); }));
            row.getChildren().addAll(box, Kept.scope("key", () -> legend(c)));
            return row;
        }
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        BuildTiles.Sort by = sort.on(true, !c.cityBuilds());
        row.getChildren().addAll(gap, Kept.scope("sort", () -> {
            Label l = Kept.label((by == BuildTiles.Sort.ORDER ? "Sort" : "By " + by.label()) + " ▾");
            l.setMinWidth(Region.USE_PREF_SIZE);
            l.setStyle(Palette.words(Palette.SIZE_LABEL, by == BuildTiles.Sort.ORDER ? Palette.TEXT_LABEL : Palette.TEXT_HEAD)
                    + " -fx-padding: 4 8 4 8; -fx-cursor: hand; -fx-background-radius: 5; -fx-background-color: " + Palette.CONTROL + ";");
            Kept.tip(l, "Order the tiles by the game's order, their price in months of what they add, what the city is shortest of, or how many stand", 400);
            Kept.give(l.onMouseClickedProperty(), e -> Pieces.openPopover(l, sorts(by)));
            return l;
        }));
        return row;
    }

    private Label segment(String words, long n, boolean on, Runnable go) {
        Label l = Kept.label(words + " " + formatter.format(n));
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle(Palette.words(Palette.SIZE_LABEL, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL) + " -fx-padding: 4 8 4 8; -fx-cursor: hand;"
                + " -fx-background-radius: 5; -fx-background-color: " + (on ? Palette.HOVER : "transparent") + ";");
        Kept.give(l.onMouseClickedProperty(), e -> go.run());
        return l;
    }

    /** The sorts, for the popover under the chip. */
    private VBox sorts(BuildTiles.Sort now) {
        VBox menu = new VBox(2);
        for (BuildTiles.Sort s : BuildTiles.Sort.PANEL) {
            Label l = new Label("By " + s.label());
            l.setMinWidth(170);
            l.setStyle(Palette.words(Palette.SIZE_BODY, s == now ? Palette.TEXT_HEAD : Palette.TEXT_LABEL) + " -fx-padding: 5 10 5 10; -fx-cursor: hand;"
                    + " -fx-background-radius: 5; -fx-background-color: " + (s == now ? Palette.HOVER : "transparent") + ";");
            l.setOnMouseClicked(e -> {
                Pieces.closePopover();
                sort = s;
                build.again();
            });
            menu.getChildren().add(l);
        }
        return menu;
    }

    /** What the counts' colours, the marks and the dashed edge mean: each in the look a tile has it in. */
    private FlowPane legend(BuildAdvice.Category c) {
        FlowPane key = Kept.flow(10, 3);
        key.setAlignment(Pos.CENTER_LEFT);
        key.setPrefWrapLength(INNER);
        boolean market = !c.cityBuilds();
        key.getChildren().add(Kept.scope("ours", () -> market ? keyed(plus("n", Palette.BUILDING), "ordered by the city") : keyed(pill("n", Palette.BUILDING, true), "the city's")));
        if (market) {
            key.getChildren().addAll(Kept.scope("theirs", () -> keyed(pill("n", Palette.BUSINESS, true), "the market's")),
                    Kept.scope("loses", () -> keyed(mark(TRIANGLE, Palette.WARN, 10, 9), "its owner would lose")));
        }
        key.getChildren().addAll(Kept.scope("best", () -> keyed(mark(STAR, Palette.GOOD, 11, 11), "most per " + Money.sign() + (market ? " of those that pay" : ""))),
                Kept.scope("none", () -> {
                    Label l = Kept.label("dashed: none");
                    l.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                    return l;
                }));
        return key;
    }

    private static HBox keyed(Node sign, String words) {
        Label l = Kept.label(words);
        l.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        HBox row = Kept.row(4, sign, l);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /* =====================================================================
       THE TILES
       ===================================================================== */

    /** The page's tiles: its families where it has more than one, each under its header, else its groups. */
    VBox tiles(BuildAdvice.Category c, BuildTiles.Page whole, BuildTiles.Page shown, List<CityNeeds.Need> needs, BuildAdvice.Measure on) {
        VBox column = Kept.column(8);
        column.setFillWidth(true);
        column.setMinWidth(INNER);
        column.setMaxWidth(INNER);
        HBox fresh = Kept.scope("new strip", () -> build.newStrip(c));
        if (fresh != null) column.getChildren().add(fresh);
        if (shown.folds().isEmpty()) column.getChildren().add(Kept.scope("empty", () -> noneShown(c, true)));
        for (BuildTiles.Fold f : shown.folds()) {
            if (!whole.inFolds()) {
                column.getChildren().add(Kept.scope("groups", () -> groups(c, f, needs, on)));
                continue;
            }
            boolean open = !folded.contains(f.family());
            column.getChildren().add(Kept.scope("family:" + f.family(), () -> family(f, open)));
            if (open) column.getChildren().add(Kept.scope("groups:" + f.family(), () -> groups(c, f, needs, on)));
        }
        return column;
    }

    /** What a page says with every tile filtered out (BuildTiles.noneShown()): the city's own is a market page's filter, the search the catalogue's. */
    Label noneShown(BuildAdvice.Category c, boolean narrow) {
        Label none = Kept.label(BuildTiles.noneShown(show, mine && !c.cityBuilds(), narrow ? "" : find));
        none.setWrapText(true);
        none.setMinHeight(Region.USE_PREF_SIZE);
        none.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED) + " -fx-padding: 20 0 20 0;");
        return none;
    }

    /**
     * A family's header: its colour, its name, how many groups and kinds, and at its right its counts; folded, the group it is shortest
     * of and how many are dialled of it too. A click folds and unfolds it.
     */
    HBox family(BuildTiles.Fold fold, boolean open) {
        BuildingLook.Family f = fold.family();
        HBox counts = Kept.scope("counts", () -> counts(fold.citys(), fold.markets(), fold.onSite()));
        Region swatch = Kept.region();
        swatch.setMinSize(10, 10);
        Pieces.prefSize(swatch, 10, 10);
        swatch.setMaxSize(10, 10);
        swatch.setStyle("-fx-background-color: " + f.colour() + "; -fx-background-radius: 2;");
        Label name = Kept.label(f.label());
        name.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        name.setMinWidth(Region.USE_PREF_SIZE);
        Label of = Kept.label(counted(fold.clusters().size(), "group") + " · " + counted(fold.kinds(), "kind"));
        of.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        of.setMinWidth(Region.USE_PREF_SIZE);
        Label caret = Kept.label(open ? "▾" : "▸");
        caret.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));
        caret.setMinWidth(12);
        HBox row = Kept.row(8, caret, swatch, name, of);
        BuildTiles.Cluster least = open ? null : fold.shortest();
        if (least != null) {
            row.getChildren().add(Kept.scope("shortest", () -> {
                HBox line = supplyLine(least, least.title().toLowerCase() + ": ", false);
                HBox.setHgrow(line, Priority.SOMETIMES);
                return line;
            }));
        }
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        row.getChildren().addAll(gap, counts);
        // ...and, folded, how many are dialled of its kinds, which have no tile to say it on: there while any are, as on a tile.
        Label dialled = open ? null : Kept.scope("dialled", BuildPanel::dialled);
        typed.put(f, () -> {
            if (dialled == null) return;
            long n = 0;
            for (BuildScreen.PageCard card : build.pageCards) if (BuildingLook.family(card.template()) == f) n += build.orderQty.getOrDefault(card.template().getName(), 0L);
            dialled.setText("×" + shortCount(n));
            if (n <= 0) counts.getChildren().remove(dialled);
            else if (!counts.getChildren().contains(dialled)) counts.getChildren().add(0, dialled);
        });
        row.setAlignment(Pos.CENTER_LEFT);
        String rest = "-fx-padding: 5 8 5 8; -fx-background-radius: 6; -fx-border-radius: 6; -fx-cursor: hand; -fx-border-color: "
                + Palette.EDGE + "; -fx-background-color: ";
        row.setStyle(rest + (row.isHover() ? Palette.HOVER : Palette.RAISED) + ";");
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(rest + Palette.HOVER + ";"));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest + Palette.RAISED + ";"));
        Kept.give(row.onMouseClickedProperty(), e -> {
            if (!folded.remove(f)) folded.add(f);
            build.again();
        });
        row.getProperties().put(FAMILY, f);
        return row;
    }

    static String counted(long n, String what) { return formatter.format(n) + " " + what + (n == 1 ? "" : "s"); }

    /** A family's counts: what stands of the city's and of the market's, and what is on site of either. */
    static HBox counts(long citys, long markets, BuildCard.OnSite site) {
        HBox row = Kept.row(5);
        row.setAlignment(Pos.CENTER_RIGHT);
        row.setMinWidth(Region.USE_PREF_SIZE);
        if (site.citys() > 0) row.getChildren().add(Kept.scope("our site", () -> coming(site.citys(), Palette.BUILDING)));
        if (site.markets() > 0) row.getChildren().add(Kept.scope("their site", () -> coming(site.markets(), Palette.BUSINESS)));
        if (citys > 0) row.getChildren().add(Kept.scope("ours", () -> count(citys, Palette.BUILDING)));
        if (markets > 0 || citys == 0) row.getChildren().add(Kept.scope("theirs", () -> count(markets, Palette.BUSINESS)));
        return row;
    }

    /** A count in its owner's colour. */
    static Label count(long n, String colour) { return pill(shortCount(n), colour, n > 0); }

    private static Label pill(String words, String colour, boolean any) {
        Label l = Kept.label(words);
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle(Palette.Fonts.monoSemiBold() + " -fx-font-size: 10px; -fx-text-fill: " + (any ? Palette.TEXT_HEAD : Palette.TEXT_MUTED)
                + "; -fx-padding: 0 4 0 4; -fx-background-radius: 4; -fx-background-color: " + tint(colour, any ? .45 : .16) + ";");
        return l;
    }

    /** What is on site of it, in the colour of whoever ordered it: "+2". */
    static Label coming(long n, String colour) { return plus(shortCount(n), colour); }

    private static Label plus(String words, String colour) {
        Label l = Kept.label("+" + words);
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle(Palette.Fonts.monoSemiBold() + " -fx-font-size: 9.5px; -fx-text-fill: " + colour + ";");
        return l;
    }

    static String shortCount(long n) { return BuildScreen.shortOrWhole(n); }

    /** A family's groups, two abreast where they are small. */
    private FlowPane groups(BuildAdvice.Category c, BuildTiles.Fold f, List<CityNeeds.Need> needs, BuildAdvice.Measure on) {
        FlowPane flow = Kept.flow(BETWEEN, 12);
        flow.setAlignment(Pos.TOP_LEFT);
        flow.setRowValignment(VPos.TOP);
        flow.setPrefWrapLength(INNER);
        for (BuildTiles.Cluster k : f.clusters()) flow.getChildren().add(Kept.scope("group:" + k.title(), () -> group(c, k, needs, on)));
        return flow;
    }

    private VBox group(BuildAdvice.Category c, BuildTiles.Cluster k, List<CityNeeds.Need> needs, BuildAdvice.Measure on) {
        double wide = k.tiles().size() <= 4 ? HALF : INNER;
        FlowPane row = Kept.flow(1, 6);
        row.setAlignment(Pos.TOP_LEFT);
        row.setRowValignment(VPos.TOP);
        row.setPrefWrapLength(wide);
        for (BuildTiles.Tile t : k.tiles()) row.getChildren().add(Kept.scope("tile:" + t.name(), () -> tile(c, k, t)));
        VBox box = Kept.column(5, Kept.scope("head", () -> k.measure() != null ? ringHead(c, k, needs, k.measure().equals(on)) : groupHead(k)), row);
        box.setMinWidth(wide);
        box.setPrefWidth(wide);
        box.setMaxWidth(wide);
        build.landed(k.measure(), box);
        return box;
    }

    /** A market group's head: its name, and what the city used of what it makes against what is made here. */
    private VBox groupHead(BuildTiles.Cluster k) {
        VBox head = Kept.column(2, title(k.title(), Palette.TEXT_LABEL));
        head.getChildren().add(Kept.scope("supply", () -> supplyLine(k, "", true)));
        String note = build.groupNote(k.group().note()), about = build.groupSubtitle(k.group());
        Kept.tip(head, k.title() + (about.isEmpty() ? "" : ": " + about) + (note.isEmpty() ? "" : "\n" + note), 400);
        return head;
    }

    static Label title(String words, String colour) {
        Label l = Kept.label(words.toUpperCase());
        l.setStyle(Palette.strong(Palette.SIZE_CAPTION, colour));
        l.setWrapText(true);
        l.setMinWidth(0);
        return l;
    }

    /** The supply line: a small bar of what is made here of what the city used, and the two figures; a group with no such pair, its note alone. */
    HBox supplyLine(BuildTiles.Cluster k, String before, boolean wrap) {
        Label words = Kept.label(before + supplyWords(k));
        words.setWrapText(wrap);
        words.setMinWidth(0);
        BuildCard.Supply s = k.supply();
        words.setStyle(BuildScreen.wordsAt(9.5, Palette.TEXT_MUTED));
        HBox row = Kept.row(6);
        row.setAlignment(Pos.CENTER_LEFT);
        if (s != null) row.getChildren().add(Kept.scope("bar", () -> Pieces.bar(s.used() < .5 ? 0 : s.share(), supplyTone(s), 36, 4)));
        row.getChildren().add(words);
        row.setMinWidth(0);
        return row;
    }

    /** Green when what is made here is what the city used, amber from half of it, red under. */
    static String supplyTone(BuildCard.Supply s) {
        return !s.isShort() ? Palette.GOOD : s.share() >= .5 ? Palette.WARN : Palette.BAD;
    }

    /** "22,800 made of 61,400 t of steel used"; a group with no such pair says its note, or what it is for. */
    String supplyWords(BuildTiles.Cluster k) {
        BuildCard.Supply s = k.supply();
        BuildCard.Note n = k.group().note();
        if (s == null) {
            String note = build.groupNote(n);
            return note.isEmpty() ? build.groupSubtitle(k.group()) : note;
        }
        String made = BuildScreen.shortOrWhole(s.made()), used = BuildScreen.shortOrWhole(s.used());
        if (s.good() != null) {
            String what = BuildCard.goodWords(s.good());
            if (s.used() < .5) return s.made() < .5 ? "none made, none used" : made + what + " made, none used";
            return s.isShort() ? made + " made of " + used + what + " used" : made + " made, " + used + what + " used";
        }
        switch (n.kind()) {
            case RAIL:   return "carries " + made + " of " + used + " t traded";
            case SHOPS:  return "serve " + made + " of " + used + " people";
            case LUXURY: return "serve " + made + " of " + used + " customers";
            case MEALS:  return "cook " + made + " of " + used + " meals wanted";
            case PUMP:   return "sell " + made + " of " + used + " L bought";
            default:     return "room for " + made + " of " + used + " trucks";
        }
    }

    /** A city group's head: its measure, what it serves in the verdict's colour, how far short, what is on site, and the way to the why. A click makes it the order bar's. */
    private VBox ringHead(BuildAdvice.Category c, BuildTiles.Cluster k, List<CityNeeds.Need> needs, boolean on) {
        BuildAdvice.Measure m = k.measure();
        BuildScreen.RingWords w = build.ringWords(m, needs);
        Label figure = Kept.label(w.figure());
        figure.setStyle(BuildScreen.figureAt(11, w.tone()));
        figure.setMinWidth(Region.USE_PREF_SIZE);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label why = whyDoor(m);
        HBox top = Kept.row(6, title(m.label(), on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL), figure, gap, why);
        top.setAlignment(Pos.CENTER_LEFT);
        Label said = Kept.label(w.shortLine() + (w.units() > 0 ? " · " + w.onSite() : ""));
        said.setWrapText(true);
        said.setMinWidth(0);
        said.setStyle(BuildScreen.wordsAt(9.5, Palette.TEXT_MUTED));
        HBox line = Kept.row(6, Pieces.bar(w.arc(), w.tone(), 36, 4), said);
        line.setAlignment(Pos.CENTER_LEFT);
        VBox head = Kept.column(2, top, line);
        head.setStyle("-fx-cursor: hand;");
        Kept.tip(head, m.label() + ": " + build.measureSubtitle(m) + (w.need() != null ? "\nNEEDS YOU: " + w.need().label().toLowerCase() + " · " + w.need().reading() : "")
                + "\n" + build.scarceOf(k), 400);
        Kept.give(head.onMouseClickedProperty(), e -> {
            build.measurePicked.put(c.name(), m);
            build.again();
        });
        head.getProperties().put(MEASURE, m);
        return head;
    }

    /** The way to the why of a ring's reading. */
    Label whyDoor(BuildAdvice.Measure m) {
        Label why = Pieces.door("why", Palette.PEOPLE, () -> build.why(m));
        Kept.tip(why, BuildAdvice.roadKind(m) ? "What is on the road: Infrastructure" : m.kind() == BuildAdvice.Kind.TRANSIT ? "Who rides: Infrastructure"
                : "The Services page behind this reading", 300);
        return why;
    }

    /** The mark for a kind its owner would lose on, and for the most per dollar of those that pay. */
    static final String TRIANGLE = "M5 0L10 9H0Z", STAR = "M5.5 0L7.1 3.7L11 4.1L8.1 6.8L8.9 10.6L5.5 8.6L2.1 10.6L2.9 6.8L0 4.1L3.9 3.7Z";

    /** A building's tile: its square with its icon, its counts and its marks, and its name under it. */
    VBox tile(BuildAdvice.Category c, BuildTiles.Cluster k, BuildTiles.Tile t) {
        boolean on = t.name().equals(picked);
        boolean fresh = build.seeNew(t.template());
        BuildingLook.Look look = BuildingLook.of(t.template());
        StackPane square = Kept.stack(icon(look.icon(), t.none() ? tint(look.colour(), .65) : look.colour(), 22));
        square.setMinSize(SQUARE, SQUARE);
        Pieces.prefSize(square, SQUARE, SQUARE);
        square.setMaxSize(SQUARE, SQUARE);
        if (t.loses() || t.best()) {
            square.getChildren().add(Kept.scope("mark", () -> {
                Region m = t.loses() ? mark(TRIANGLE, Palette.WARN, 10, 9) : mark(STAR, Palette.GOOD, 11, 11);
                StackPane.setAlignment(m, Pos.TOP_RIGHT);
                StackPane.setMargin(m, MARK);
                return m;
            }));
        }
        if (fresh) {
            square.getChildren().add(Kept.scope("new", () -> {
                Label l = Kept.label("NEW");
                l.setStyle("-fx-font-size: 7.5px; -fx-font-weight: bold; -fx-text-fill: " + Palette.DISCOVERY + ";");
                StackPane.setAlignment(l, Pos.TOP_LEFT);
                StackPane.setMargin(l, MARK);
                return l;
            }));
        }
        square.getChildren().add(Kept.scope("counts", () -> {
            HBox row = Kept.row(3);
            row.setAlignment(Pos.BOTTOM_LEFT);
            row.setMaxHeight(Region.USE_PREF_SIZE);
            long ours = t.onSite().citys(), theirs = t.onSite().markets();
            if (ours > 0) row.getChildren().add(Kept.scope("our site", () -> coming(ours, Palette.BUILDING)));
            if (theirs > 0) row.getChildren().add(Kept.scope("their site", () -> coming(theirs, Palette.BUSINESS)));
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            row.getChildren().add(gap);
            if (!t.none()) row.getChildren().add(Kept.scope("standing", () -> count(t.figures().owned(), t.citys() ? Palette.BUILDING : Palette.BUSINESS)));
            StackPane.setAlignment(row, Pos.BOTTOM_LEFT);
            StackPane.setMargin(row, COUNTS);
            return row;
        }));
        String rest = "-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-width: 1.5; -fx-background-color: "
                + tint(look.colour(), t.none() ? .05 : .16) + "; -fx-border-style: " + (t.none() && !on ? "segments(4, 3)" : "solid") + "; -fx-border-color: ";
        String edge = on ? Palette.TEXT_HEAD : fresh ? Palette.DISCOVERY : tint(look.colour(), t.none() ? .55 : .7);
        String over = on ? Palette.TEXT_HEAD : look.colour();

        Label name = Kept.label(t.name());
        name.setWrapText(true);
        name.setTextAlignment(TextAlignment.CENTER);
        name.setAlignment(Pos.TOP_CENTER);
        name.setMinWidth(CELL);
        name.setMaxWidth(CELL);
        name.setMinHeight(Region.USE_PREF_SIZE);
        name.setStyle((on ? Palette.strong(9, Palette.TEXT_HEAD) : Palette.words(9, t.none() ? Palette.TEXT_MUTED : Palette.TEXT_LABEL)) + " -fx-line-spacing: -1;");

        VBox tile = Kept.column(3, square, name);
        tile.setAlignment(Pos.TOP_CENTER);
        tile.setMinWidth(CELL);
        tile.setPrefWidth(CELL);
        tile.setMaxWidth(CELL);
        square.setStyle(rest + (tile.isHover() ? over : edge) + ";");
        tile.setStyle("-fx-cursor: hand;");
        Kept.give(tile.onMouseEnteredProperty(), e -> square.setStyle(rest + over + ";"));
        Kept.give(tile.onMouseExitedProperty(), e -> square.setStyle(rest + edge + ";"));
        Kept.tip(tile, tipWords(t), 350);
        Kept.give(tile.onMouseClickedProperty(), e -> pick(c, k, t));
        tile.getProperties().put(TILE, t.name());
        tile.setAccessibleText(t.name());

        // How many are dialled, in the square's corner while any are: the tile's own reprice, which the foot's card reprices with.
        Label dialled = Kept.scope("dialled", () -> {
            Label l = dialled();
            StackPane.setAlignment(l, Pos.TOP_LEFT);
            StackPane.setMargin(l, MARK);
            return l;
        });
        build.file(t.template(), () -> {
            long n = build.orderQty.getOrDefault(t.name(), 0L);
            dialled.setText("×" + shortCount(n));
            // In the square only while there is an order (a hidden label keeps the place it last stood, which one never shown has not).
            if (n <= 0) square.getChildren().remove(dialled);
            else if (!square.getChildren().contains(dialled)) square.getChildren().add(dialled);
        });
        build.landed(t.name(), tile);
        return tile;
    }

    /** The same tile's compact second door in the console (UX14), without the page's selection/scroll registrations. */
    VBox consoleTile(BuildTiles.Tile t, String why, Runnable place) {
        BuildingLook.Look look = BuildingLook.of(t.template());
        StackPane square = Kept.stack(icon(look.icon(), look.colour(), 22));
        square.setMinSize(38, 38);
        Pieces.prefSize(square, 38, 38);
        square.setMaxSize(38, 38);
        square.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-width: 1.5; -fx-background-color: "
                + tint(look.colour(), t.none() ? .05 : .16) + "; -fx-border-style: " + (t.none() ? "segments(4, 3)" : "solid")
                + "; -fx-border-color: " + tint(look.colour(), .7) + ";");
        if (t.loses() || t.best()) square.getChildren().add(Kept.scope("mark", () -> {
            Region m = t.loses() ? mark(TRIANGLE, Palette.WARN, 8, 7) : mark(STAR, Palette.GOOD, 9, 9);
            StackPane.setAlignment(m, Pos.TOP_RIGHT);
            return m;
        }));
        HBox counts = Kept.scope("counts", () -> {
            HBox row = Kept.row(3);
            row.setAlignment(Pos.BOTTOM_LEFT);
            if (t.onSite().citys() > 0) row.getChildren().add(coming(t.onSite().citys(), Palette.BUILDING));
            if (t.onSite().markets() > 0) row.getChildren().add(coming(t.onSite().markets(), Palette.BUSINESS));
            if (!t.none()) row.getChildren().add(count(t.figures().owned(), t.citys() ? Palette.BUILDING : Palette.BUSINESS));
            return row;
        });
        square.getChildren().add(counts);
        Label name = Kept.label(t.name());
        name.setWrapText(true);
        name.setTextAlignment(TextAlignment.CENTER);
        name.setAlignment(Pos.TOP_CENTER);
        name.setMaxWidth(CELL);
        name.setStyle(Palette.words(8, Palette.TEXT_LABEL));
        VBox tile = Kept.column(2, square, name);
        tile.setAlignment(Pos.TOP_CENTER);
        tile.setMinWidth(CELL); tile.setPrefWidth(CELL); tile.setMaxWidth(CELL);
        tile.setStyle("-fx-cursor: hand;");
        tile.setAccessibleText(t.name());
        Kept.tip(tile, why + " · " + tipWords(t) + " · click to place one on the map", 300);
        Kept.give(tile.onMouseClickedProperty(), e -> { place.run(); e.consume(); });
        return tile;
    }

    /** How many are dialled, as a tile's corner and a folded family's header say it. */
    private static Label dialled() {
        Label l = Kept.label("");
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle(Palette.Fonts.monoSemiBold() + " -fx-font-size: 9.5px; -fx-text-fill: " + Palette.ON_FILL
                + "; -fx-padding: 0 4 0 4; -fx-background-radius: 4; -fx-background-color: " + Palette.BUILDING + ";");
        return l;
    }

    /** What each family's header on show says its count with; each draw of a category starts it again (forgetHeads()). */
    private final java.util.Map<BuildingLook.Family, Runnable> typed = new java.util.HashMap<>();

    void forgetHeads() { typed.clear(); }

    /** A count typed of a kind with no tile drawn: its family's header says it, if it is folded. */
    void typedIn(BuildingLook.Family f) {
        Runnable head = typed.get(f);
        if (head != null) head.run();
    }

    private static final Insets MARK = new Insets(3), COUNTS = new Insets(0, 3, 3, 4);

    /** A filled mark in a box of its own size. */
    static Region mark(String svg, String colour, double wide, double tall) {
        return Kept.scope("shape", () -> {
            SVGPath m = Kept.of(SVGPath.class, SVGPath::new);
            m.setContent(svg);
            m.setFill(Color.web(colour));
            Pane box = Kept.plain(m);
            Pieces.prefSize(box, wide, tall);
            box.setMinSize(wide, tall);
            box.setMaxSize(wide, tall);
            return box;
        });
    }

    /** What a tile says to the pointer: its name, what stands and is on site, and its marks in words. */
    String tipWords(BuildTiles.Tile t) {
        StringBuilder s = new StringBuilder(t.name());
        s.append('\n').append(countWords(t));
        if (t.loses()) s.append("\n▲ Its owner would lose on it.");
        if (t.best()) s.append("\n★ The most per ").append(Money.sign()).append(" of its group").append(t.citys() ? "." : ", of those that pay.");
        if (t.needed()) s.append("\nThe city is short of what it makes.");
        if (!t.staffed()) s.append("\nThe city cannot staff one now.");
        return s.toString();
    }

    /** "9 standing, the market's · 2 on site, 1 yours". */
    static String countWords(BuildTiles.Tile t) {
        String s = t.none() ? "None standing" : formatter.format(t.figures().owned()) + " standing, " + (t.citys() ? "the city's" : "the market's");
        return t.onSite().all() > 0 ? s + " · " + siteWords(t) : s;
    }

    /** "2 on site", and whose where it is not the kind's owner's alone: "2 on site, 1 yours". */
    static String siteWords(BuildTiles.Tile t) {
        BuildCard.OnSite site = t.onSite();
        String n = formatter.format(site.all()) + " on site";
        return t.citys() || site.citys() == 0 ? n : site.markets() == 0 ? n + ", yours" : n + ", " + formatter.format(site.citys()) + " yours";
    }

    /** A tile clicked: its building's card at the foot, its group's measure the order bar's, and - while one is being placed - the ghost its. */
    void pick(BuildAdvice.Category c, BuildTiles.Cluster k, BuildTiles.Tile t) {
        picked = t.name();
        if (k.measure() != null) build.measurePicked.put(c.name(), k.measure());
        build.repick(t.template());
        build.again();
    }
}
