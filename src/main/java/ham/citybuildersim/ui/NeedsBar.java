package ham.citybuildersim.ui;

import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.CityNeeds;
import ham.citybuildersim.CityNeeds.Circle;
import ham.citybuildersim.ui.Palette.Fonts;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The needs sidebar (UX4, 2026-11-30): the city's eleven needs as small circles and words at the window's right edge,
 * {@link #WIDTH} px wide over the map - People, Services and the ground, each need a ring that is how far it is met, its
 * mark inside, its word and a short figure beside it. A circle's hover is its figure and its line, its click opens its
 * page, and the one whose page is open is lit. Under the wide sheet only the circles stand, in the map's gutter.
 *
 * <p>WHY. UX1's brief: "the needs as a sidebar of small circles and words (housing, streets and the like)". What was: the
 * header's chip with a count, and a drawer to open; and the same need read three ways that disagreed (the drawer, Build's
 * rings, the Services rings). Nothing is worked out here: the circles are CityNeeds.rings(), the verdict every other ring
 * reads, and this draws them.
 *
 * @author Jerus
 */
final class NeedsBar {

    /** The bar's width over the map. */
    static final double WIDTH = 112;

    /** How far the bar stands off the stage's edges. */
    static final double OFF = 10;

    /** A row's height: a circle, and its word over its figure. */
    static final double ROW = 31;

    /** A circle's side. */
    static final double RING = 24;

    /** A circle's ring, its stroke. */
    static final double STROKE = 3;

    /** A figure's size: CityNeeds.FIGURE of Plex Mono's characters are 68 px, what a row leaves beside its circle. */
    static final double FIGURE = 9.5;

    /** The mark inside a circle, its side. */
    static final double MARK = 11;

    private final UserInterface ui;

    /** The bar: a title and the rows, at the stage's top right. */
    final VBox box = new VBox();

    private final Kept.Pool pool = new Kept.Pool();

    /** Each circle's row as it is drawn now, for the checks. */
    final Map<Circle, Region> rows = new EnumMap<>(Circle.class);

    /** The circles as they were last read. */
    private List<CityNeeds.Ring> rings = List.of();

    /** The circle lit: the one whose page is open; null with none. */
    private Circle lit;

    NeedsBar(UserInterface ui) {
        this.ui = ui;
        box.setMinSize(0, 0);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        box.setPickOnBounds(false);
        StackPane.setAlignment(box, Pos.TOP_RIGHT);
        box.setVisible(false);
    }

    /**
     * The bar for the frame as it is laid now, with every redraw: read and drawn while it is shown, and set where it stands.
     *
     * @param map    the map the frame laid, or null: the land office's head over it, and its cards, which stand clear of the bar
     * @param shown  whether there is a city in sight to read (no menu page, not cinematic)
     * @param folded under the wide sheet: the circles alone, in the map's gutter
     */
    void place(MapView map, boolean shown, boolean folded) {
        Pieces.showIf(box, shown);
        if (map != null && (!shown || folded)) map.besideRight(0);
        if (!shown) return;
        List<CityNeeds.Need> all = CityNeeds.measure(ui.game, SummaryScreen.WORDS);
        rings = CityNeeds.rings(ui.game, all, SummaryScreen.WORDS);
        lit = litNow(all);
        // The construction panel takes the stage's right edge: on the ground the bar stands beside it; under the sheet it is covered, as the zoom is.
        double beside = !folded && ui.constructionPanel != null && ui.constructionPanel.isVisible()
                ? ui.constructionPanel.getPrefWidth() : 0;
        // With the land office's tools out it stands under their head, on their pane.
        Insets margin = folded ? new Insets(OFF, 0, 0, 0) : new Insets(map.headRoom() + OFF, beside + map.sideRoom() + OFF, 0, 0);
        if (!margin.equals(StackPane.getMargin(box))) StackPane.setMargin(box, margin);
        if (!folded) map.besideRight(beside + OFF + WIDTH);
        double width = folded ? Frame.GUTTER : WIDTH;
        if (box.getPrefWidth() != width) box.setPrefWidth(width);
        Kept.draw(pool, () -> draw(folded));
    }

    private void draw(boolean folded) {
        box.setStyle(folded ? "-fx-padding: 9 0 9 0;"
                : "-fx-padding: 8 0 8 0; -fx-background-color: rgba(16,25,36,0.93); -fx-background-radius: 10;"
                        + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 10;");
        List<Node> into = new ArrayList<>();
        // The title's place is kept in the gutter, so a circle is at the same height whichever way the bar stands.
        Label title = Kept.label("NEEDS");
        title.setStyle(Fonts.sansSemiBold() + " -fx-font-size: 9.5px; -fx-text-fill: " + Palette.TEXT_MUTED
                + "; -fx-padding: 0 0 0 12;");
        title.setMinHeight(16);
        title.setMaxHeight(16);
        Kept.give(title.visibleProperty(), !folded);
        into.add(title);
        rows.clear();
        CityNeeds.Area last = null;
        for (CityNeeds.Ring r : rings) {
            Circle c = r.circle();
            if (last != null && c.area() != last) into.add(line(folded));
            last = c.area();
            Region row = Kept.scope(c, () -> row(r, folded));
            rows.put(c, row);
            into.add(row);
        }
        Kept.set(box.getChildren(), into);
    }

    /** The hairline between two areas. */
    private static Region line(boolean folded) {
        Region rule = Kept.region();
        rule.setMinHeight(1);
        rule.setPrefHeight(1);
        rule.setMaxHeight(1);
        rule.setStyle("-fx-background-color: " + Palette.HAIRLINE + ";");
        Kept.give(rule.visibleProperty(), !folded);
        Insets margin = new Insets(4, 10, 4, 10);
        if (!margin.equals(VBox.getMargin(rule))) VBox.setMargin(rule, margin);
        return rule;
    }

    /** One need: its circle and, with the bar whole, its word over its figure. */
    private HBox row(CityNeeds.Ring r, boolean folded) {
        Circle c = r.circle();
        String tone = tone(r);
        StackPane circle = Kept.stack(Pieces.ring(r.met().arc(), tone, RING, STROKE, "", 1),
                Pieces.icon(mark(c), Palette.TEXT_HEAD, MARK));
        circle.setMinSize(RING, RING);
        circle.setMaxSize(RING, RING);
        // On the map the circle carries its own ground; on the bar it lies on the bar's.
        circle.setStyle(folded ? "-fx-background-color: rgba(16,25,36,0.93); -fx-background-radius: 12;" : "");
        HBox row = Kept.row(5, circle);
        row.setAlignment(folded ? Pos.CENTER : Pos.CENTER_LEFT);
        row.setMinHeight(ROW);
        row.setPrefHeight(ROW);
        row.setMaxHeight(ROW);
        row.setPickOnBounds(!folded || c == lit);
        // Lit as the rail lights its own: the row's ground, and a bar at its edge - at the map's side in the gutter.
        row.setStyle("-fx-cursor: hand; -fx-border-width: 0 0 0 2;" + (folded ? " -fx-padding: 0 2 0 0;" : " -fx-padding: 0 1 0 7;")
                + (c == lit ? " -fx-background-color: " + Palette.CONTROL + "; -fx-border-color: " + Palette.ACCENT + ";"
                        : " -fx-border-color: transparent;"));
        if (!folded) {
            VBox said = Kept.scope("words", () -> {
                Label word = Kept.label(c.word());
                word.setStyle(Palette.words(11, c == lit ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
                word.setMinWidth(0);
                Label figure = Kept.label(r.figure());
                figure.setStyle("-fx-font-family: " + Fonts.mono() + "; -fx-font-size: " + FIGURE + "px; -fx-text-fill: " + tone + ";");
                figure.setMinWidth(0);
                VBox v = Kept.column(0, word, figure);
                v.setAlignment(Pos.CENTER_LEFT);
                v.setMinWidth(0);
                return v;
            });
            HBox.setHgrow(said, Priority.ALWAYS);
            row.getChildren().add(said);
        }
        Kept.tip(row, r.line() + "\nClick: " + pageWords(r), 300);
        Kept.give(row.onMouseClickedProperty(), e -> open(c));
        return row;
    }

    /** A circle's colour: its verdict's, as every ring of it. */
    static String tone(CityNeeds.Ring r) { return BuildScreen.servedTone(r.met()); }

    /** A circle's mark: UX6's icons. */
    static String mark(Circle c) {
        return switch (c) {
            case HOMES -> Icons.HOMES;
            case JOBS -> Icons.STAFF;
            case FOOD -> Icons.FOOD;
            case POWER -> Icons.UTILITIES;
            case WATER -> Icons.DROP;
            case HEALTH -> Icons.HEALTH;
            case SCHOOLS -> Icons.EDUCATION;
            case SAFETY -> Icons.SAFETY;
            case STREETS -> Icons.ROADS;
            case FREIGHT -> Icons.LORRY;
            case LAND -> Icons.LAND;
        };
    }

    /* ----- the pages ----- */

    /** Where a circle goes: its need's own door (CityNeeds' Go), or with nothing asked of it yet the first of its kind's. */
    static CityNeeds.Go door(CityNeeds.Ring r) {
        if (r.need() != null) return r.need().go();
        return switch (r.circle()) {
            case HOMES -> CityNeeds.Go.HOMES;
            case JOBS -> CityNeeds.Go.JOBS;
            case FOOD -> CityNeeds.Go.SHOPS;
            case POWER, WATER -> CityNeeds.Go.UTILITIES;
            case HEALTH -> CityNeeds.Go.HEALTHCARE;
            case SCHOOLS -> CityNeeds.Go.EDUCATION;
            case SAFETY -> CityNeeds.Go.SAFETY;
            case STREETS -> CityNeeds.Go.ROADS;
            case FREIGHT -> CityNeeds.Go.FREIGHT;
            case LAND -> CityNeeds.Go.LAND;
        };
    }

    /** ...and the page's name, for the hover. */
    static String pageWords(CityNeeds.Ring r) {
        return switch (door(r)) {
            case UTILITIES -> "Build › " + BuildAdvice.UTILITIES;
            case ROADS -> "Build › " + BuildAdvice.ROADS;
            case HEALTHCARE -> "Build › " + BuildAdvice.HEALTHCARE;
            case EDUCATION -> "Build › " + BuildAdvice.EDUCATION;
            case SAFETY -> "Build › " + BuildAdvice.SAFETY;
            case HOMES -> "Build › " + BuildAdvice.HOMES;
            case SHOPS -> "Build › " + BuildAdvice.SHOPS;
            case FOOD_PROMISE -> "Policy › " + PolicyScreen.PROMISES + " › Food";
            case JOBS -> "People";
            case FREIGHT -> "Infrastructure › Freight";
            case LAND -> "Land office";
            default -> "its page";
        };
    }

    /** A circle's page opened: Build's on the ring its need is, else its door's as NEEDS YOU opens it. */
    void open(Circle c) {
        for (CityNeeds.Ring r : rings) {
            if (r.circle() != c) continue;
            ui.frame.leaveMapTools();
            BuildAdvice.Measure m = r.need() == null ? null : BuildAdvice.measureOf(r.need());
            if (m != null) ui.buildScreen.openOn(m);
            else ui.summaryScreen.goTo(door(r)).run();
            return;
        }
    }

    /** The circles as they were last read, for the checks. */
    List<CityNeeds.Ring> rings() { return rings; }

    /** The circle lit, or null, for the checks. */
    Circle lit() { return lit; }

    /** The circle whose page is open: the page its click opens, or the Services pages of its system. */
    private Circle litNow(List<CityNeeds.Need> all) {
        List<Frame.Crumb> path = ui.frame.path();
        String key = path.isEmpty() ? "" : path.get(path.size() - 1).key();
        String[] at = key.split("\\|");
        String page = at.length > 1 ? at[1] : "", under = at.length > 2 ? at[2] : "";
        switch (at[0]) {
            case "build":
                if (page.equals(BuildAdvice.UTILITIES)) {
                    BuildAdvice.Measure on = ui.buildScreen.measureOn(BuildAdvice.category(page), BuildAdvice.measuresOf(page), all);
                    return on.kind() == BuildAdvice.Kind.WATER ? Circle.WATER : Circle.POWER;
                }
                for (CityNeeds.Ring r : rings) {
                    if (r.circle() != Circle.JOBS && r.circle() != Circle.FREIGHT && page.equals(category(door(r)))) return r.circle();
                }
                return null;
            case "services":
                return page.equals("Health") ? Circle.HEALTH : page.equals("Education") ? Circle.SCHOOLS
                        : page.equals("Safety") ? Circle.SAFETY : null;
            case "infrastructure":
                return page.equals("Roads") ? Circle.STREETS : page.equals("Freight") ? Circle.FREIGHT : null;
            case "people":
                return page.isEmpty() ? Circle.JOBS : null;
            case "land":
                return Circle.LAND;
            case "policy":
                return under.equals("Food") ? Circle.FOOD : null;
            default:
                return null;
        }
    }

    /** The Build category a door opens, or null. */
    private static String category(CityNeeds.Go go) {
        return switch (go) {
            case ROADS -> BuildAdvice.ROADS;
            case HEALTHCARE -> BuildAdvice.HEALTHCARE;
            case EDUCATION -> BuildAdvice.EDUCATION;
            case SAFETY -> BuildAdvice.SAFETY;
            case HOMES -> BuildAdvice.HOMES;
            case SHOPS -> BuildAdvice.SHOPS;
            default -> null;
        };
    }
}
