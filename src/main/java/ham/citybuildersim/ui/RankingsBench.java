package ham.citybuildersim.ui;

import ham.citybuildersim.Game;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Labeled;
import javafx.scene.layout.VBox;

/**
 * The Rankings tab in the game's own window, for RankingsCheck's panel section: the tab opened by the screen's own door, the card and the
 * tiles as the screen's pure methods say them, a tile, a chip or a line pressed as a player's hand presses it, and what does not fit on the
 * page in the width it has.
 *
 * <p>WHY. A card that says the wrong place, or a tile that does not pick its measure, throws nothing and fits as well as the right one, and
 * KeptBench, which compares a page with itself, sees neither. The measure of a page is MoneyBench's (its faults(), which this bench holds
 * and does not change) and the window is its FrameBench's, as PolicyBench's are; what is the model's is left to the check, which calls
 * the model itself.
 */
public final class RankingsBench {

    /** What the card says, as RankingsScreen.CardSays has it, copied out of the package: rank 0 where the board holds no place for the city. */
    public record CardView(String key, String name, int rank, int of, String figure, String aboveId, String aboveName, String belowId, String belowName,
                           double gap, String gapWords, String why) { }

    /** What a pinned measure's tile says: its place of the count, 0 and the reason in `why` where the board holds none. */
    public record TileView(String key, String name, int rank, int of, String why) { }

    /** The Bank's bench, held for its measure of a page (faults(), words()): its window is this bench's. */
    public final MoneyBench money;
    public final FrameBench frame;

    public RankingsBench(Game g) throws Exception {
        money = new MoneyBench(g);
        frame = money.frame;
    }

    /* ----- where the window stands ----- */

    /** Whether the Rankings tab is the page on show. */
    public boolean shown() throws Exception {
        return FollowBench.fx(() -> "showRankingsMenu".equals(frame.ui.currentScreen));
    }

    /** How the sheet is laid now: "panel", "wide", "ground" or "menu". */
    public String mode() throws Exception { return frame.mode(); }

    /** The measure on the card, by its key. */
    public String measure() throws Exception { return FollowBench.fx(() -> frame.ui.rankingsScreen.measure); }

    /** The board the city is ranked on, by its name (Rankings.Board). */
    public String board() throws Exception { return FollowBench.fx(() -> frame.ui.rankingsScreen.settings.board().name()); }

    /** Whether the settings are open under the line on top. */
    public boolean settingsOpen() throws Exception { return FollowBench.fx(() -> frame.ui.rankingsScreen.settingsOpen); }

    /** Whether Browse has the rest of the measures open. */
    public boolean browsing() throws Exception { return FollowBench.fx(() -> frame.ui.rankingsScreen.browseAll); }

    /** A measure's name as a tile writes it. */
    public static String nameOf(String name) { return RankingsScreen.nameOf(name); }

    /** The measures the tab opens with pinned, in order. */
    public static List<String> pinnedAtFirst() { return RankingsScreen.PINNED_AT_FIRST; }

    /* ----- doors ----- */

    /** The tab opened by the screen's own hand, as its rail button does (a press on the rail while it is open would close it). */
    public void open() throws Exception {
        frame.change(() -> {
            frame.ui.frame.file();
            frame.ui.rankingsScreen.showRankingsMenu();
        });
    }

    /** The tab as a new city opens it: every choice back at the opening's. */
    public void fresh() throws Exception {
        frame.change(() -> {
            RankingsScreen s = frame.ui.rankingsScreen;
            s.forget();
            s.settings = ham.citybuildersim.Rankings.Settings.OPENING;
            s.measure = RankingsScreen.OPENS_ON;
            s.pinned.clear();
            s.pinned.addAll(RankingsScreen.PINNED_AT_FIRST);
            s.drawer = null;
            s.browseAll = false;
            s.settingsOpen = false;
        });
    }

    /** The nation's card on the map as the door in: the tab on that place's drawer. */
    public void openOn(String placeId) throws Exception {
        frame.change(() -> {
            frame.ui.frame.file();
            frame.ui.rankingsScreen.openOn(placeId);
        });
    }

    /** Compare on the main menu as the screen's own hand takes it: the saved cities' list, on the Your cities filter. */
    public void compare() throws Exception {
        frame.change(() -> {
            frame.ui.frame.file();
            frame.ui.rankingsScreen.openSaved();
        });
    }

    /** The filter the wide list is on, by its name (RankingsScreen.Filter). */
    public String filter() throws Exception { return FollowBench.fx(() -> frame.ui.rankingsScreen.filter.name()); }

    /** A gap as the screen writes it for a measure: money as money, a percent in points, any other figure with its unit. */
    public String gapIn(String key, double gap) throws Exception {
        return FollowBench.fx(() -> frame.ui.rankingsScreen.gapText(ham.citybuildersim.WorldMeasures.load().measure(key), gap));
    }

    /** The place whose drawer is open, or null. */
    public String drawer() throws Exception { return FollowBench.fx(() -> frame.ui.rankingsScreen.drawer); }

    /* ----- what the screen says ----- */

    /** The card for the measure shown, as the screen's pure method has it. */
    public CardView card() throws Exception {
        return FollowBench.fx(() -> {
            RankingsScreen.CardSays s = frame.ui.rankingsScreen.card();
            return new CardView(s.key(), s.name(), s.rank(), s.of(), s.figure(), s.above() == null ? null : s.above().id(), s.above() == null ? null : s.above().name(),
                    s.below() == null ? null : s.below().id(), s.below() == null ? null : s.below().name(), s.gap(), s.gapWords(), s.why());
        });
    }

    /** The tiles of the pinned measures, in the order they are pinned, as the screen's pure method has them. */
    public List<TileView> tiles() throws Exception {
        return FollowBench.fx(() -> {
            List<TileView> out = new ArrayList<>();
            for (RankingsScreen.TileSays t : frame.ui.rankingsScreen.tiles()) out.add(new TileView(t.key(), t.name(), t.rank(), t.of(), t.why()));
            return out;
        });
    }

    /** Every word on the page, in order. */
    public List<String> words() throws Exception { return money.words(); }

    /** What is wrong with the page in the width it has: what stands past its side, words cut short, words over words (MoneyBench's own measure). */
    public List<String> faults() throws Exception { return money.faults(); }

    /** ...the same with the page's first long words held to a letter's width: what the fault finder must see. */
    public List<String> faultsNarrowed() throws Exception { return money.faultsNarrowed(); }

    /** The tiles on the page, by the measure each is for: the tile's own node, to see it kept. */
    public Object tileNode(String name) throws Exception { return FollowBench.fx(() -> tileAt(name)); }

    /** The tile's look is the one a pressed tile wears: its edge in the accent. */
    public boolean tileLit(String name) throws Exception {
        return FollowBench.fx(() -> {
            Node tile = tileAt(name);
            return tile != null && tile.getStyle() != null && tile.getStyle().contains("-fx-border-color: " + Palette.ACCENT);
        });
    }

    /* ----- hands ----- */

    /** A tile pressed: the whole tile is the door, so the press goes to the clickable box that holds the measure's name. False with no such tile. */
    public boolean pressTile(String name) throws Exception {
        boolean[] done = {false};
        frame.act(() -> {
            Node tile = tileAt(name);
            if (tile == null) return;
            FrameBench.click(tile);
            done[0] = true;
        });
        return done[0];
    }

    private Node tileAt(String name) {
        String says = nameOf(name);
        Node[] at = {null};
        FrameBench.walk(frame.ui.frame.sheet, n -> {
            if (at[0] == null && n instanceof VBox v && v.getOnMouseClicked() != null && PagePictures.shown(v) && labelsOf(v).contains(says)) at[0] = v;
        });
        return at[0];
    }

    /** A chip pressed as its button is, by its words (the switch's two boards); false with none. */
    public boolean pressChip(String words) throws Exception {
        boolean[] done = {false};
        frame.act(() -> FrameBench.walk(frame.ui.frame.sheet, n -> {
            if (!done[0] && n instanceof Button k && PagePictures.shown(k) && words.equals(k.getText())) {
                done[0] = true;
                k.fire();
            }
        }));
        return done[0];
    }

    /** The chips on show, by their words. */
    public List<String> chips() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (n instanceof Button k && PagePictures.shown(k) && k.getText() != null) out.add(k.getText());
            });
            return out;
        });
    }

    /** The nearest clickable node at or above the words, pressed: Change, Browse, See the whole list. False with none. */
    public boolean press(String starts) throws Exception { return money.press(starts); }

    /** A line of the page that is a door, by the first words of its label, found on the page: whether one is there. */
    public boolean has(String starts) throws Exception {
        return FollowBench.fx(() -> {
            boolean[] found = {false};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (n instanceof Labeled l && PagePictures.shown(n) && l.getText() != null && l.getText().startsWith(starts)) found[0] = true;
            });
            return found[0];
        });
    }

    /** A month played and the page drawn again, as the clock does. */
    public void month() throws Exception { frame.month(); }

    /** The window made this size. */
    public void size(double width, double height) throws Exception { frame.size(width, height); }

    /** Whether the game has nations of its own world, for the switch's second board. */
    public boolean hasNations() throws Exception { return FollowBench.fx(() -> frame.ui.game.getNations() != null); }

    /** Esc: the wide sheet folds to the panel. */
    public void fold() throws Exception { money.panel(); }

    private static List<String> labelsOf(Node under) {
        List<String> out = new ArrayList<>();
        FrameBench.walk(under, n -> {
            if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank() && PagePictures.shown(n)) out.add(l.getText());
        });
        return out;
    }

}
