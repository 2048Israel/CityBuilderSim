package ham.citybuildersim.ui;

/**
 * The rail's icons, as vector outlines - and since 0.7.24 the Build tab's, one
 * per category, the few the frame draws (the money block, the "Needs you"
 * chip, the construction tab), and since UX6 the buildings' (BuildingLook says
 * whose is whose).
 *
 * WHY PATHS AND NOT PICTURES
 *
 * There is still no image file anywhere in this project, and these did not add
 * one. A PNG would have to be packaged into the jar, found at runtime, shipped
 * at two or three sizes for different screens, and re-exported in a second
 * colour for the active tab. An SVG path is a string: it draws crisp at any
 * size, it takes its colour from whoever draws it, and it cannot fail to load.
 *
 * WHAT REPLACED WHAT
 *
 * The rail used geometric glyphs from the Unicode block - and the trouble with
 * picking eleven marks out of one block is that they all look alike. Three of
 * them were diamonds and four were filled squares, so the rail was learned by
 * POSITION rather than read, which is fine for the person who built the game
 * and useless for anybody in their first ten minutes of it.
 *
 * These are eleven different objects: a building, a plot of land, a group of
 * people, a heartbeat, a factory, a parliament, a coin, a globe, a set of
 * scales, a graph, a gear. Nobody has to learn them - and since 0.7.21 each
 * has its name under it on the rail, the gear is three lines (Menu), and the
 * header's envelope and the (i) beside a short line are drawn the same way.
 *
 * SOURCE AND LICENCE
 *
 * Lucide (lucide.dev), the ISC licence, and for the outlines Lucide has from
 * Feather the MIT licence: free to use in a game that is sold, and each asks
 * that its copyright line and notice be in every copy, so the game shows both
 * in full on its Credits page and ships them beside the exe (Credits.LUCIDE,
 * CRL1; until then this said no attribution was needed). The outlines are
 * those of Lucide 1.84.0, but for INFRASTRUCTURE's and TROPHY's, earlier
 * drawings of Lucide's "route" and "trophy", and BANK, its "landmark" changed;
 * the rest are drawn here (docs/queue/CRL1-notes.md, section 1, has the list).
 *
 * Each icon is drawn on a 24x24 grid with
 * a 2px stroke, round caps and round joins, and is STROKED rather than filled:
 * see UserInterface.railButton(), which sets fill to null.
 *
 * MULTI-PART ICONS ARE ONE STRING. Lucide draws several of these with a mix of
 * <path>, <circle> and <rect> elements. JavaFX SVGPath takes a single path, so
 * the parts are concatenated - every "M" starts a fresh subpath and all of them
 * get stroked - and the circles and rectangles are written out as arcs, because
 * SVGPath has no notion of either.
 *
 * @author Jerus
 */
public final class Icons {

    private Icons() { }

    /** A building. The rect is written as arcs; the dots are its windows. */
    public static final String BUILD =
            "M12 10h.01 M12 14h.01 M12 6h.01 M16 10h.01 M16 14h.01 M16 6h.01"
          + "M8 10h.01 M8 14h.01 M8 6h.01"
          + "M9 22v-3a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v3"
          + "M6 2 H18 A2 2 0 0 1 20 4 V20 A2 2 0 0 1 18 22 H6 A2 2 0 0 1 4 20 V4 A2 2 0 0 1 6 2 Z";

    /**
     * A tent and trees - ground, rather than a map of it.
     *
     * NOTE THE ABSOLUTE MOVES. Lucide writes each of these subpaths as its own
     * &lt;path&gt; element starting with a relative "m", which is relative to the
     * origin when the element stands alone - and relative to wherever the LAST
     * subpath ended once they are concatenated into one string. Left as written,
     * the two trees and the guy rope were drawn tens of units off the grid,
     * which stretched the icon's bounds and shoved the whole rail out of
     * alignment. Every subpath here starts with an absolute M.
     */
    public static final String LAND =
            "M2 4 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0"
          + "M14 5 l3-3 3 3 M14 10 l3-3 3 3 M17 14V2 M17 14H7l-5 8h20Z M8 14v8 M9 14 l5 8";

    /** Three people, one in front. */
    public static final String POPULATION =
            "M17 21a5 5 0 0 0-10 0"
          + "M22 10.5a3.5 3.5 0 0 0-5.507-2.868"
          + "M7.507 7.632A3.5 3.5 0 0 0 2 10.5"
          + "M9 13 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0"
          + "M16 4.5 a2.5 2.5 0 1 0 5 0 a2.5 2.5 0 1 0 -5 0"
          + "M3 4.5 a2.5 2.5 0 1 0 5 0 a2.5 2.5 0 1 0 -5 0";

    /** A heart with a pulse through it. */
    public static final String SERVICES =
            "M2 9.5a5.5 5.5 0 0 1 9.591-3.676.56.56 0 0 0 .818 0A5.49 5.49 0 0 1 22 9.5"
          + "c0 2.29-1.5 4-3 5.5l-5.492 5.313a2 2 0 0 1-3 .019L5 15c-1.5-1.5-3-3.2-3-5.5"
          + "M3.22 13H9.5l.5-1 2 4.5 2-7 1.5 3.5h5.27";

    /** A factory. */
    public static final String SECTOR =
            "M12 16h.01 M16 16h.01 M8 16h.01"
          + "M3 19a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V8.5a.5.5 0 0 0-.769-.422"
          + "l-4.462 2.844A.5.5 0 0 1 15 10.5v-2a.5.5 0 0 0-.769-.422"
          + "L9.77 10.922A.5.5 0 0 1 9 10.5V5a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2z";

    /** A parliament, columns and all. */
    public static final String GOVERNMENT =
            "M10 18v-7 M14 18v-7 M18 18v-7 M6 18v-7 M3 22h18"
          + "M11.119 2.205a2 2 0 0 1 1.762 0l7.84 3.846A.5.5 0 0 1 20.5 7h-17a.5.5 0 0 1-.22-.949z";

    /** A coin with a dollar in it. */
    public static final String FINANCES =
            "M2 12 a10 10 0 1 0 20 0 a10 10 0 1 0 -20 0"
          + "M16 8h-6a2 2 0 1 0 0 4h4a2 2 0 1 1 0 4H8"
          + "M12 18V6";

    /**
     * A bank: a pediment on columns, with a doorway.
     *
     * Deliberately not the parliament above it - both are classical buildings
     * and the rail already learned that lesson once. The government's is a wide
     * roof over four even columns; this one is narrower, has a stepped base and
     * a door, and carries the landmark shape a player associates with a bank
     * rather than a legislature.
     *
     * Lucide "landmark" with the base drawn as a plinth.
     */
    public static final String BANK =
            "M3 22h18 M4 18v-7 M9 18v-7 M15 18v-7 M20 18v-7"
          + "M2 18h20"
          + "M11.5 2.4a1 1 0 0 1 1 0l8 4.6A.5.5 0 0 1 20.3 8H3.7a.5.5 0 0 1-.2-1z";

    /**
     * A route: two waypoints and the road that winds between them.
     *
     * Lucide's `route`. Picked over a bus, a lorry or a train because the tab
     * is not any one of those - it is the roads, the trams, the railway and
     * the freight on all three, and a picture of a bus would have promised a
     * screen about buses. The circles are written as arcs; see the note above.
     */
    public static final String INFRASTRUCTURE =
            "M3 19 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0"
          + "M15 5 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0"
          + "M9 19h8.5a3.5 3.5 0 0 0 0-7h-11a3.5 3.5 0 0 1 0-7H15";

    /** A globe. */
    public static final String TRADE =
            "M2 12 a10 10 0 1 0 20 0 a10 10 0 1 0 -20 0"
          + "M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20"
          + "M2 12h20";

    /** A flag on a pole (Lucide "flag"): Trade's Partners page, the nations the city trades with (WN6). */
    public static final String FLAG = "M4 15s1-1 4-1 5 2 8 2 4-1 4-1V3s-1 1-4 1-5-2-8-2-4 1-4 1z M4 22v-7";

    /** Scales. The two pans are absolute moves; see LAND. */
    public static final String POLICY =
            "M12 3v18 M7 21h10"
          + "M3 7h1a17 17 0 0 0 8-2 17 17 0 0 0 8 2h1"
          + "M19 8 l3 8 a5 5 0 0 1-6 0z"
          + "M5 8 l3 8 a5 5 0 0 1-6 0z";

    /** A line on axes. The line is an absolute move; see LAND. */
    public static final String REPORTS =
            "M3 3v16a2 2 0 0 0 2 2h16"
          + "M19 9 l-5 5 -4-4 -3 3";

    /** A trophy with its two handles and its stem: the Rankings tab (LB2), Lucide's, every subpath an absolute move. */
    public static final String TROPHY =
            "M6 9H4.5a2.5 2.5 0 0 1 0-5H6 M18 9h1.5a2.5 2.5 0 0 0 0-5H18 M4 22h16"
          + "M10 14.66V17c0 .55-.47.98-.97 1.21C7.85 18.75 7 20.24 7 22"
          + "M14 14.66V17c0 .55.47.98.97 1.21C16.15 18.75 17 20.24 17 22"
          + "M18 2H6v7a6 6 0 0 0 12 0V2Z";

    /** A floppy disk: a saved city's row on the Rankings board (LB3), Lucide's save (ISC), every subpath an absolute move. */
    public static final String SAVE =
            "M15.2 3a2 2 0 0 1 1.4.6l3.8 3.8a2 2 0 0 1 .6 1.4V19a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z"
          + "M17 21v-7a1 1 0 0 0-1-1H8a1 1 0 0 0-1 1v7"
          + "M7 3v4a1 1 0 0 0 1 1h7";

    /** Three lines: the game menu, at the foot of the rail since 0.7.21 (it was the gear). */
    public static final String MENU = "M4 7h16 M4 12h16 M4 17h16";

    /** An envelope: the inbox, in the header since 0.7.21. The mockups' outline. */
    public static final String MAIL = "M4 6h16v12H4z M4 7l8 6 8-6";

    /** A circled i: the (i) that opens a line's full text (0.7.21; Pieces.infoButton()). */
    public static final String INFO =
            "M3 12 a9 9 0 1 0 18 0 a9 9 0 1 0 -18 0"
          + "M12 11v5 M12 8h.01";

    /* =====================================================================
       THE BUILD TAB'S AND THE FRAME'S (0.7.24)

       One per Build category and the few the overview, the header's money
       block, the "Needs you" chip and the construction tab draw: the round-2
       mockups' paths (gen_build2.py's I table, on Lucide's 24-unit grid and
       its 2px round stroke), the circles written as arcs.
       ===================================================================== */

    /** Four squares: the Build overview. */
    public static final String OVERVIEW = "M4 4h7v7H4z M13 4h7v7h-7z M4 13h7v7H4z M13 13h7v7h-7z";

    /** A bolt: Utilities. */
    public static final String UTILITIES = "M13 3L5 13h6l-1 8 8-10h-6l1-8z";

    /** Two kerbs and a dashed line: Roads & transit. */
    public static final String ROADS = "M8 3L5 21 M16 3l3 18 M12 4v3 M12 10.5v3 M12 17v3";

    /** A cross: Healthcare. */
    public static final String HEALTH = "M9 3h6v6h6v6h-6v6H9v-6H3V9h6z";

    /** A mortarboard: Education. */
    public static final String EDUCATION = "M2 9l10-5 10 5-10 5z M6 11v5c0 1.5 2.7 3 6 3s6-1.5 6-3v-5 M22 9v6";

    /** A flask: Research, Policy's sixth area (R5; research-design's mockup 3 draws it). */
    public static final String FLASK = "M9 3h6 M10 3v6L4.5 18.5A1.6 1.6 0 0 0 6 21h12a1.6 1.6 0 0 0 1.5-2.5L14 9V3 M7.5 15h9";

    /** A shield with a tick: Safety. */
    public static final String SAFETY = "M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6z M9 12l2 2 4-4";

    /** A house: Homes. */
    public static final String HOMES = "M4 20V10l8-6 8 6v10z M10 20v-5h4v5";

    /** An awning over a shopfront: Shops. */
    public static final String SHOPS = "M4 9l1.5-5h13L20 9"
          + "M4 9h16v1.5a2.7 2.7 0 0 1-5.3 0 2.7 2.7 0 0 1-5.4 0A2.7 2.7 0 0 1 4 10.5z"
          + "M5 13v7h14v-7 M10 20v-4h4v4";

    /** Saw-tooth roofs and a chimney: Industry. */
    public static final String INDUSTRY = "M3 20h18 M4 20V10l5 3V10l5 3V7h3l.6-3h1.2l.6 3v13";

    /** An office block: Offices. */
    public static final String OFFICES = "M5 20V4h10v16 M15 9h4v11 M3 20h18"
          + "M8 7h1 M11 7h1 M8 10h1 M11 10h1 M8 13h1 M11 13h1 M8 16h1 M11 16h1";

    /** An ear of wheat: Farms. */
    public static final String FARMS = "M12 21V9"
          + "M12 9c-2.4-.8-3.6-2.8-3.6-5.4 2.4.3 3.6 2.4 3.6 5.4z"
          + "M12 9c2.4-.8 3.6-2.8 3.6-5.4-2.4.3-3.6 2.4-3.6 5.4z"
          + "M12 14c-2.4-.6-4-2.2-4.5-4.4 2.3.1 4 1.8 4.5 4.4z"
          + "M12 14c2.4-.6 4-2.2 4.5-4.4-2.3.1-4 1.8-4.5 4.4z"
          + "M12 19c-2.4-.6-4-2.2-4.5-4.4 2.3.1 4 1.8 4.5 4.4z"
          + "M12 19c2.4-.6 4-2.2 4.5-4.4-2.3.1-4 1.8-4.5 4.4z";

    /** A train's face: Rail, and the Freight sector whose railway it is. */
    public static final String RAIL = "M7 3h10a2 2 0 0 1 2 2v9a3 3 0 0 1-3 3H8a3 3 0 0 1-3-3V5a2 2 0 0 1 2-2z"
          + "M5 10h14 M9 21l1.5-4 M15 21l-1.5-4 M8.5 13.5h.01 M15.5 13.5h.01";

    /** A car: Vehicles. The wheels are arcs; see LAND. */
    public static final String VEHICLES = "M5 16v-4l2-5h10l2 5v4z M3 12h18"
          + "M6 17 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0"
          + "M14 17 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0";

    /** A cut stone: Luxury shops. */
    public static final String LUXURY = "M6 4h12l3 5-9 11L3 9z M3 9h18 M9 4l3 16 3-16";

    /** A fork and a knife: Restaurants. */
    public static final String FOOD = "M7 3v7a2 2 0 0 0 2 2v9 M5 3v5 M9 3v5 M17 21V3c-2 1-3.2 4-3.2 8H17";

    /** A tower crane: what is on site - the overview's tiles and the construction tab. */
    public static final String CRANE = "M6 21V5 M3 5h17 M6 5l4-3 M18 5v5 M17 10h2v2h-2z M3 21h7";

    /** A coin: the header's money block. The circle is arcs; see LAND. */
    public static final String COIN = "M4 12 a8 8 0 1 0 16 0 a8 8 0 1 0 -16 0"
          + "M14.5 9.2c-.6-.8-1.5-1.2-2.5-1.2-1.4 0-2.5.8-2.5 2s1.1 1.6 2.5 2 2.5.9 2.5 2-1.1 2-2.5 2"
          + "c-1.1 0-2.1-.5-2.6-1.3 M12 6.5v11";

    /** A warning triangle: the header's "Needs you" chip. */
    public static final String ALERT = "M12 4l9 16H3z M12 10v4 M12 17h.01";

    /** A person: a Build card's staff bar, the posts the city can't fill. The head is arcs; see LAND. */
    public static final String STAFF = "M8.5 7 a3.5 3.5 0 1 0 7 0 a3.5 3.5 0 1 0 -7 0"
          + "M5 21c0-4 3-6.5 7-6.5s7 2.5 7 6.5 M12 15v3 M10.5 16.5h3";

    /** A pin: the drawer that stays open (Lucide's pin). */
    public static final String PIN = "M12 17v5"
          + "M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76"
          + "a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4"
          + "a1 1 0 0 1 1 1z";

    /** A cross: close. */
    public static final String CLOSE = "M6 6l12 12 M18 6L6 18";

    /** A chevron to the left: the path line's Back, a level up (UX2, Frame). */
    public static final String BACK = "M15 18l-6-6 6-6";

    /** A plus: the map's zoom in, in its gutter (UX2, Frame). */
    public static final String PLUS = "M12 5v14 M5 12h14";

    /** A minus: the map's zoom out (UX2, Frame). */
    public static final String MINUS = "M5 12h14";

    /**
     * A pick: ore - the land office's Ore card (0.7.26). Drawn here on the
     * same grid rather than taken from Lucide: a handle, and the head as a
     * thin lens bowed away from it, its two points towards the handle.
     */
    public static final String ORE = "M4 20L16 8 M9.5 4.5Q19.5 4.5 19.5 14.5Q17 7 9.5 4.5z";

    /*
     * THE PEOPLE PAGE'S FIVE (0.7.27), on the same grid and stroke, drawn by
     * hand for the redrawn People page: a birth, a death, somebody arriving
     * and somebody leaving (the month's waterfall), and a child (the
     * orphans' tile).
     */

    /** A head and shoulders with a plus: born. */
    public static final String BIRTH = "M9 7a3 3 0 1 0 6 0a3 3 0 1 0-6 0 M6 20c0-4 3-6 6-6s6 2 6 6 M19 3v4 M17 5h4";

    /** A headstone on the ground: died. */
    public static final String DEATH = "M7 21V9a5 5 0 0 1 10 0v12 M4 21h16 M12 10v5 M10 12h4";

    /** An arrow into a door: moved in. */
    public static final String ARRIVE = "M3 12h11 M10 8l4 4-4 4 M15 4h5v16h-5";

    /** An arrow out of a door: moved out. */
    public static final String LEAVE = "M21 12H10 M17 8l4 4-4 4 M9 4H4v16h5";

    /** A small figure: a child, the orphans' tile. */
    public static final String CHILD = "M10 6a2 2 0 1 0 4 0a2 2 0 1 0-4 0 M8 20v-6l4-3 4 3v6";

    /** A tick: nothing needed (the "Needs you" chip, a ring's middle). */
    public static final String TICK = "M5 12.5l4.5 4.5L19 7.5";

    /*
     * THE SERVICES SCREEN'S THREE (0.7.28), on the same grid and stroke,
     * drawn by hand: water, senior care and the prisons. Childcare takes
     * CHILD and death care DEATH, the People page's.
     */

    /** A drop: water. */
    public static final String DROP = "M12 3c-3.5 5-6 8-6 11a6 6 0 0 0 12 0c0-3-2.5-6-6-11z";

    /** A walking cane, its crook at the top: senior care. */
    public static final String CANE = "M9 8a3 3 0 0 1 6 0v13";

    /** A door of bars: the prisons. */
    public static final String CELL = "M5 4h14v16H5z M9 4v16 M12 4v16 M15 4v16";

    /** A bus, from the side (0.7.29, Lucide's bus): the Infrastructure tab's Transit page. */
    public static final String BUS = "M8 6v6 M15 6v6 M2 12h19.6"
            + " M18 18h3s0.5 -1.7 0.8 -2.8c0.1 -0.4 0.2 -0.8 0.2 -1.2 0 -0.4 -0.1 -0.8 -0.2 -1.2"
            + "l-1.4 -5C20.1 6.8 19.1 6 18 6H4a2 2 0 0 0 -2 2v10h3"
            + " M5 18 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 M9 18h5 M14 18 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0";

    /** A lorry (0.7.29, Lucide's truck): the Infrastructure tab's Freight page, and the fleets on it. */
    public static final String LORRY = "M14 18V6a2 2 0 0 0 -2 -2H4a2 2 0 0 0 -2 2v11a1 1 0 0 0 1 1h2 M15 18H9"
            + " M19 18h2a1 1 0 0 0 1 -1v-3.65a1 1 0 0 0 -0.22 -0.624l-3.48 -4.35A1 1 0 0 0 17.52 8H14"
            + " M15 18 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 M5 18 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0";

    /*
     * THE SECTORS SCREEN'S FIVE (0.7.30), on the same grid and stroke, drawn
     * by hand: a sector each where the Build categories have none of their
     * own - the bakeries' windmill, the food plants' tin, the mills' ingot,
     * the fabricators' gear (the old settings gear, drawn again) and the
     * mine's pick (the land office's ore).
     */

    /** A windmill, its sails crossed over the tower: Industry, the food mills. */
    public static final String MILL = "M9.5 21l1-8h3l1 8z M11 21v-2.5h2V21"
            + " M12 10L6.5 4.5 M12 10l5.5-5.5 M12 10l-4.5 4.5 M12 10l4.5 4.5";

    /** A tin, its lid an ellipse: Food Processing. The ellipses are arcs; see LAND. */
    public static final String CAN = "M6 6.5 a6 2.5 0 1 0 12 0 a6 2.5 0 1 0 -12 0"
            + " M6 6.5v11 a6 2.5 0 0 0 12 0v-11 M6 12 a6 2.5 0 0 0 12 0";

    /** An ingot, its top face over its side: Heavy Industry, the steel. */
    public static final String INGOT = "M2 18h20l-3-6H5z M5 12l2.5-4h9l2.5 4";

    /** A gear: Manufacturing (the settings gear's outline, drawn since 0.7.30). */
    public static final String GEAR =
            "M9.671 4.136a2.34 2.34 0 0 1 4.659 0 2.34 2.34 0 0 0 3.319 1.915"
          + "a2.34 2.34 0 0 1 2.33 4.033 2.34 2.34 0 0 0 0 3.831"
          + "a2.34 2.34 0 0 1-2.33 4.033 2.34 2.34 0 0 0-3.319 1.915"
          + "a2.34 2.34 0 0 1-4.659 0 2.34 2.34 0 0 0-3.32-1.915"
          + "a2.34 2.34 0 0 1-2.33-4.033 2.34 2.34 0 0 0 0-3.831"
          + "A2.34 2.34 0 0 1 6.35 6.051a2.34 2.34 0 0 0 3.319-1.915"
          + "M9 12 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0";

    /** A pick: Mining, and an investors' word about ore (the land office's ORE). */
    public static final String PICK = ORE;

    /*
     * THE FINANCES SCREEN'S THREE (0.7.32), on the same grid and stroke: the
     * city's paper (Lucide's file-text), its money (Lucide's banknote, the
     * rectangle and the circle written as arcs - see LAND) and its fund (a
     * safe, drawn by hand: a rounded box, a dial, a handle and two feet).
     * Jerus checks them by eye, as he did ORE.
     */

    /** A sheet of paper with its lines: the city's paper, The book. */
    public static final String PAPER = "M15 2H6a2 2 0 0 0 -2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2 -2V7z"
            + " M14 2v4a2 2 0 0 0 2 2h4 M10 9H8 M16 13H8 M16 17H8";

    /** A banknote: the money itself, M0 and M2. */
    public static final String BANKNOTE = "M4 6h16a2 2 0 0 1 2 2v8a2 2 0 0 1 -2 2H4a2 2 0 0 1 -2 -2V8a2 2 0 0 1 2 -2z"
            + " M10 12a2 2 0 1 0 4 0a2 2 0 1 0 -4 0 M6 12h.01 M18 12h.01";

    /** A safe on two feet, its dial and its handle: the city's fund. */
    public static final String SAFE = "M5 3h14a2 2 0 0 1 2 2v12a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2 -2V5a2 2 0 0 1 2 -2z"
            + " M7.5 11a3 3 0 1 0 6 0a3 3 0 1 0 -6 0 M10.5 11h.01 M17 9v4 M6 19v2 M18 19v2";

    /*
     * THE REFINERY'S PICTOGRAM'S SIX (0.7.95, batch O11), on the same grid and
     * stroke: the research's mockup 1 drew the first four (claude/oil-and-
     * ports-research.md 6) - a nodding-donkey well, a platform on the waves, a
     * tanker, a unit's vessel - and the tank and the flame are drawn for it.
     */

    /** A land well, its beam nodding over the pad: the pictogram's land wells. */
    public static final String WELL = "M3 21h18 M8 21l3-9 3 9 M2 9l14-4 3 3-14 4z M16 5v3 M5 12v4";

    /** A platform on its legs over the waves: the pictogram's platform wells. */
    public static final String PLATFORM = "M2 20c2 0 2-1.5 4-1.5S8 20 10 20s2-1.5 4-1.5 2 1.5 4 1.5 2-1.5 4-1.5"
            + " M6 18V10h12v8 M5 10h14 M8 10V6h5v4 M15 10V3";

    /** A tanker, low in the water: imported crude. */
    public static final String TANKER = "M2 15l2 4h16l2-4z M5 15v-3h9v3 M16 15V8h3v7";

    /** A process vessel, a column with its trays: a conversion unit's box. */
    public static final String VESSEL = "M8 7a4 4 0 0 1 8 0v10a4 4 0 0 1 -8 0z M8 9h8 M8 15h8";

    /** A storage tank, its roof a shallow cone: what goes into the refiners' tanks, and a Tank Farm's crude. */
    public static final String TANK = "M4 9l8-4 8 4 M4 9v11h16V9 M4 14h16";

    /** A flame: the furnaces, where residue no diesel can cut is burned. */
    public static final String FLAME = "M12 3c3 4 5 6.5 5 10a5 5 0 0 1 -10 0c0-2 1-3.5 2.5-5 .5 2 1.5 3 2.5 3 -1-3 -.5-5.5 0-8z";

    /** Two arrows passing, one each way (Lucide's arrow-left-right): money changed from one currency to the other - the Trade tab's exchange (0.7.35). */
    public static final String EXCHANGE = "M8 3L4 7l4 4 M4 7h16 M16 21l4-4-4-4 M20 17H4";

    /**
     * The icon of a good (0.7.35, the Trade tab's rows): its own where the set
     * has one, and its family's otherwise.
     *
     * UX22 (docs/queue/UX22.md, "Icons"; mockups 14 and 19): it drew FOOD for
     * every good it did not name, thermal coal and pulpwood among them. Now
     * each good takes the set's icon of its kind - BRICKS for building
     * materials, CROISSANT for bread and bakery goods, TRACTOR for crops and
     * grains, BOTTLE for drinks, INGOT for steel, GIRDER for fabricated steel,
     * GEAR for machinery, VAN for vans and trucks, HAM for meat, APPLE for
     * fruit, LEAF for vegetables, COW for dairy and eggs, FUEL_PUMP for petrol
     * and diesel, OIL_CAN for lubricants, HEAP for coal, LOGS for pulpwood,
     * WOOD_PELLETS for the mills' residues and pellets, PAPER for pulp and
     * paper - and the rest their chain's: ORE for what is dug, STONE for the
     * quarries', INGOT for the metals, LOGS for the wood, DROP for the oils,
     * FOOD for the other foods and meals, OFFICES for the three kinds of
     * office work, HOMES for housing and SHOPS for what the shops sell on.
     */
    public static String ofGood(ham.citybuildersim.Good good) {
        if (good == null) return TRADE;
        switch (good) {
            case CROPS: case GRAINS:          return TRACTOR;
            case BREAD: case BAKERY:          return CROISSANT;
            case DAIRY_EGGS:                  return COW;
            case VEGETABLES:                  return LEAF;
            case FRUIT:                       return APPLE;
            case MEAT: case PROCESSED_MEAT:   return HAM;
            case DRINKS:                      return BOTTLE;
            case IRON: case PELLETS: case COPPER_CONC: return ORE;
            // ...the oil and what it is refined into (0.7.62), a drop of each -
            // the liquids since 0.7.76; bitumen is the road it binds and coke a lump;
            // petrol and diesel the pump's, lubricants the can's (UX22).
            case PETROL: case DIESEL:         return FUEL_PUMP;
            case LUBRICANTS:                  return OIL_CAN;
            case CRUDE: case LPG: case NAPHTHA: case JET:
            case FUEL_OIL:                    return DROP;
            case BITUMEN:                     return ROADS;
            case COKE:                        return ORE;
            case THERMAL_COAL: case COKING_COAL: case MET_COKE: return HEAP;
            case STEEL: case PIG_IRON: case SCRAP:
            case ANODE: case COPPER: case COPPER_SCRAP: case COPPER_ROD: return INGOT;
            case FABRICATED_STEEL:            return GIRDER;
            case MACHINERY:                   return GEAR;
            case WIRE_CABLE:                  return CABLE;
            case ACID:                        return FLASK;
            case LIMESTONE: case LIME: case AGGREGATE: case DIMENSION_STONE: return STONE;
            case CEMENT: case MATERIALS:      return BRICKS;
            case SAWLOGS: case PULPWOOD: case LUMBER: case PANELS: return LOGS;
            case RESIDUES: case WOOD_PELLETS: return WOOD_PELLETS;
            case PULP: case PAPER:            return PAPER;
            case GOLD:                        return GOLD_BARS;
            case CARS:                        return VEHICLES;
            case VANS: case TRUCKS:           return VAN;
            case ROLLING_STOCK:               return RAIL;
            case BUILDING_WORK:               return CRANE;
            case LUXURIES:                    return LUXURY;
            case LUXURY_TRADE: case GROCERIES: return SHOPS;
            case HOUSING:                     return HOMES;
            case SUPPORT_WORK: case BACK_OFFICE_WORK: case ENGINEERING_WORK: return OFFICES;
            default:                          return FOOD;
        }
    }

    /** The icon of a sector (0.7.30): its Build category's, or one of the five above where the category is shared. */
    public static String ofSector(ham.citybuildersim.Sector sector) {
        if (sector == null) return SECTOR;
        switch (sector.key()) {
            case ham.citybuildersim.Sectors.RETAIL:            return SHOPS;
            case ham.citybuildersim.Sectors.REAL_ESTATE:       return HOMES;
            case ham.citybuildersim.Sectors.INDUSTRY:          return MILL;
            case ham.citybuildersim.Sectors.CONSTRUCTION:      return CRANE;
            case ham.citybuildersim.Sectors.HEAVY_INDUSTRY:    return INGOT;
            case ham.citybuildersim.Sectors.MINING:            return PICK;
            case ham.citybuildersim.Sectors.MATERIALS:         return BRICKS;
            case ham.citybuildersim.Sectors.BUSINESS_SERVICES: return OFFICES;
            case ham.citybuildersim.Sectors.MANUFACTURING:     return GEAR;
            case ham.citybuildersim.Sectors.AGRICULTURE:       return FARMS;
            case ham.citybuildersim.Sectors.FOOD_PROCESSING:   return CAN;
            case ham.citybuildersim.Sectors.FREIGHT:           return LORRY;
            case ham.citybuildersim.Sectors.AUTOMOTIVE:        return VEHICLES;
            case ham.citybuildersim.Sectors.LUXURY_RETAIL:     return LUXURY;
            case ham.citybuildersim.Sectors.RESTAURANTS:       return FOOD;
            // ...the wells, a derrick (a drop of oil before UX21), and the refinery, a plant (0.7.62).
            case ham.citybuildersim.Sectors.OIL:               return WELL;
            case ham.citybuildersim.Sectors.REFINING:          return INDUSTRY;
            // UX21: each its own buildings' icon on Build (BuildingLook), so no two sectors read alike at 14 px
            case ham.citybuildersim.Sectors.COAL_MINING:       return MINE_CART;
            case ham.citybuildersim.Sectors.QUARRYING:         return STONE;
            case ham.citybuildersim.Sectors.CEMENT_CONCRETE:   return ROTARY_KILN;
            case ham.citybuildersim.Sectors.COPPER_MINING:     return HEADFRAME;
            case ham.citybuildersim.Sectors.COPPER_REFINING:   return LADLE;
            case ham.citybuildersim.Sectors.FORESTRY:          return TREES;
            case ham.citybuildersim.Sectors.WOOD_PRODUCTS:     return LOGS;
            case ham.citybuildersim.Sectors.GOLD_MINING:       return GOLD_PAN;
            default:                                           return SECTOR;
        }
    }

    /**
     * The icon of a household's shape (UX20, Jerus 12-02: a shape carries its pictogram): the single adult one person, a couple two,
     * the families with children the child, the baby, the teen's backpack or the crowd, the flatshare two houses, the seniors their cane
     * and the elders their chair. A switch with no default: a shape added to FamilyStructure fails to compile here until it has its own.
     */
    public static String ofShape(ham.citybuildersim.FamilyStructure shape) {
        return switch (shape) {
            case SINGLE_ADULT -> PERSON;
            case COUPLE -> Icons.COUPLE;
            case SINGLE_PARENT, COUPLE_CHILD, COUPLE_TWO_CHILDREN -> CHILD;
            case COUPLE_BABY, COUPLE_BABY_CHILD -> BIRTH;
            case COUPLE_TEEN, COUPLE_CHILD_TEEN -> BACKPACK;
            case LARGE_FAMILY -> POPULATION;
            case SHARED_ADULTS -> HOUSE_TWO;
            case SENIOR_ALONE, SENIOR_COUPLE -> CANE;
            case ELDER_ALONE, ELDER_COUPLE -> WHEELCHAIR;
        };
    }

    /**
     * The icon of a pay tier (UX20): the spanner for the unskilled, the gear for the skilled, the books for the college's, the briefcase
     * for the professional, the files for the senior professional, the tower for the elite. A switch with no default, as ofShape()'s.
     */
    public static String ofTier(ham.citybuildersim.PayTier tier) {
        return switch (tier) {
            case UNSKILLED -> WRENCH;
            case SKILLED -> GEAR;
            case COLLEGE -> BOOKS;
            case PROFESSIONAL -> BRIEFCASE;
            case SENIOR_PROFESSIONAL -> FILES;
            case ELITE -> GEM_TOWER;
        };
    }

    /**
     * The icon of a school or a qualification (UX20, mockup 6): the apple for the elementary, the backpack for the middle school,
     * the schoolhouse for the high school's diploma, the spanner for no diploma (the unskilled tier's), the books for the college and
     * the university, the stethoscope for medicine, the scales for law, the briefcase for business and the atom for the institute of
     * technology. A switch with no default: a kind added to EducationType fails to compile here until it has its own.
     */
    public static String ofSchool(ham.citybuildersim.EducationType type) {
        return switch (type) {
            case NONE -> WRENCH;
            case ELEMENTARY -> APPLE;
            case MIDDLE -> BACKPACK;
            case HIGH -> SCHOOLHOUSE;
            case COLLEGE, UNIVERSITY -> BOOKS;
            case MEDICAL -> STETHOSCOPE;
            case LAW -> SCALES;
            case BUSINESS -> BRIEFCASE;
            case ENGINEERING -> ATOM;
        };
    }

    /** The icon of a Build category, by its name (BuildAdvice's). */
    public static String ofCategory(String name) {
        switch (name) {
            case "Utilities":       return UTILITIES;
            case "Infrastructure":  return ROADS;     // ..."Roads & transit" until FR4
            case "Roads & transit": return ROADS;
            case "Healthcare":      return HEALTH;
            case "Education":       return EDUCATION;
            case "Safety":          return SAFETY;
            case "Homes":           return HOMES;
            case "Shops":           return SHOPS;
            case "Industry":        return INDUSTRY;
            case "Offices":         return OFFICES;
            case "Farms":           return FARMS;
            case "Rail":            return RAIL;
            case "Freight":         return RAIL;
            case "Vehicles":        return VEHICLES;
            case "Luxury shops":    return LUXURY;
            case "Restaurants":     return FOOD;
            default:                return OVERVIEW;
        }
    }

    /**
     * The icon of a tax, by the name the Policy screen or TaxPolicy gives it (UX23: every row that names a tax carries it): profit
     * the sector, sales the shops, wage the bill, property the homes, fuel duty the pump, port dues the anchor and capital gains
     * the arrow up. The key is read without case, spaces or punctuation ("Port dues", "portDues", "port"); one that is none of
     * them, or null, is OVERVIEW's path, as ofCategory's is.
     */
    public static String ofTax(String tax) {
        String k = tax == null ? "" : tax.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]", "");
        switch (k) {
            case "profit":                                          return SECTOR;
            case "sales":                                           return SHOPS;
            case "wage":                                            return BILL;
            case "property":                                        return HOMES;
            case "fuel": case "fuelduty":                           return FUEL_PUMP;
            case "port": case "portdues":                           return ANCHOR;
            case "gains": case "capitalgains": case "gainsinclusion": return UP;
            default:                                                return OVERVIEW;
        }
    }

    /**
     * The icon of a named episode's kind (0.7.37, City History's hard
     * times): a recession or a depression the History chart's own line,
     * a slump the out of work, an epidemic the cross, a financial crisis the
     * bank, the money's crises - the currency, inflation, deflation - the
     * coin, a treasury crisis the treasury's.
     */
    public static String ofEpisode(String kind) {
        switch (kind == null ? "" : kind) {
            case "recession": case "depression":              return REPORTS;
            case "slump":                                     return STAFF;
            case "epidemic":                                  return HEALTH;
            case "financial":                                 return BANK;
            case "currency": case "inflation": case "deflation": return COIN;
            case "treasury":                                  return FINANCES;
            default:                                          return ALERT;
        }
    }

    /**
     * The icon of a decision's kind (0.7.37, City History's decisions), as
     * its flag is coloured by the area it is about: a tax the government's,
     * a promise the policy scales, the central bank and the bank the bank's,
     * the money the coin, the paper and the fund the treasury's, the queue
     * the crane - and since 0.7.109 zoning its flag on a plot.
     */
    public static String ofDecision(String kind) {
        switch (kind == null ? "" : kind) {
            case ham.citybuildersim.DecisionLog.TAX:          return GOVERNMENT;
            case ham.citybuildersim.DecisionLog.PROMISE:      return POLICY;
            case ham.citybuildersim.DecisionLog.CENTRAL_BANK:
            case ham.citybuildersim.DecisionLog.BANK:         return BANK;
            case ham.citybuildersim.DecisionLog.CURRENCY:     return COIN;
            case ham.citybuildersim.DecisionLog.BORROWING:
            case ham.citybuildersim.DecisionLog.FUND:         return FINANCES;
            case ham.citybuildersim.DecisionLog.CONSTRUCTION: return CRANE;
            case ham.citybuildersim.DecisionLog.RESERVE:      return DROP;
            case ham.citybuildersim.DecisionLog.ZONING:       return ZONING;
            default:                                          return PIN;
        }
    }

    /** A die showing five (Lucide "dice-5"): the founding screen's roll of a new world (0.7.56). The square is written as arcs; the pips are dots. */
    public static final String DICE = "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2 -2V5a2 2 0 0 1 2 -2z"
            + " M8 8h.01 M16 8h.01 M12 12h.01 M8 16h.01 M16 16h.01";

    /** A folded map (Lucide "map", its earlier three-panel form): the land office's map, expanded over the window, and Build's shortcut, "Buy the best: North 3 · ..." (0.7.61; "Buy the best land" until 0.7.69). */
    public static final String MAP = "M3 6l6-3 6 3 6-3v15l-6 3-6-3-6 3z M9 3v15 M15 6v15";

    /** Three stacked planes: the map's lenses (UX14), drawn on this same 24 px grid. */
    public static final String LAYERS = "M12 2 L22 8 L12 14 L2 8 Z M2 12 L12 18 L22 12 M2 16 L12 22 L22 16";

    /** A flag on a plot (Lucide "land-plot", its relative moves written absolute): Policy's Zoning area, its chip, its card and a zoning decision's flag (0.7.109, batch Z2). */
    public static final String ZONING = "M12 8l6-3-6-3v10"
            + " M8 11.99l-5.5 3.14a1 1 0 0 0 0 1.74l8.5 4.86a2 2 0 0 0 2 0l8.5-4.86a1 1 0 0 0 0-1.74L16 12"
            + " M6.49 12.85l11.02 6.3 M17.51 12.85L6.5 19.15";

    /** Two trees (Lucide "trees"): the forest law - its tab, its card and its page (0.7.109, batch Z2). */
    public static final String TREES = "M10 10v.2A3 3 0 0 1 8.9 16H5a3 3 0 0 1-1-5.8V10a3 3 0 0 1 6 0Z M7 16v6 M13 19v3"
            + " M12 19h8.3a1 1 0 0 0 .7-1.7L18 14h.3a1 1 0 0 0 .7-1.7L16 9h.2a1 1 0 0 0 .8-1.7L13 3l-1.4 1.5";

    /** Two arrows out to the corners (Lucide "maximize-2"): the land office's Expand (0.7.61). */
    public static final String EXPAND = "M15 3h6v6 M9 21H3v-6 M21 3l-7 7 M3 21l7-7";

    /** A gear. Nothing draws it since 0.7.21: the rail's foot is Menu. */
    public static final String SETTINGS =
            "M9.671 4.136a2.34 2.34 0 0 1 4.659 0 2.34 2.34 0 0 0 3.319 1.915"
          + "a2.34 2.34 0 0 1 2.33 4.033 2.34 2.34 0 0 0 0 3.831"
          + "a2.34 2.34 0 0 1-2.33 4.033 2.34 2.34 0 0 0-3.319 1.915"
          + "a2.34 2.34 0 0 1-4.659 0 2.34 2.34 0 0 0-3.32-1.915"
          + "a2.34 2.34 0 0 1-2.33-4.033 2.34 2.34 0 0 0 0-3.831"
          + "A2.34 2.34 0 0 1 6.35 6.051a2.34 2.34 0 0 0 3.319-1.915"
          + "M9 12 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0";

    /* =====================================================================
       THE BUILDINGS' (UX6, 2026-11-30)

       The outlines the buildings' look is made of (BuildingLook, whose table
       says which building wears which): an object per kind where the ones
       above had none of its own, on the same grid and stroke. The ones named
       (Lucide "x") are Lucide's (ISC, the file's licence), their circles and
       rectangles written as arcs and every subpath an absolute move (LAND);
       the rest are drawn here. None is another game's.
       ===================================================================== */

    /* ----- power, the grid and water ----- */

    /** A cooling tower, its steam over it. */
    public static final String COOLING_TOWER = "M7 8c1 4 1 8-2 13h14c-3-5-3-9-2-13z M8 4c1.3-1.5 2.7-1.5 4 0s2.7 1.5 4 0";

    /** A boiler house beside its stack. */
    public static final String BOILER_HOUSE = "M2 21h20 M4 21v-9l5-3 5 3v9 M9 21v-4 M17 21V6h3v15 M18.5 2.5h.01";

    /** A wind turbine, three blades on its tower. */
    public static final String WIND_TURBINE = "M12 9C10.8 7.5 10.6 4.5 12 1.6 13.4 4.5 13.2 7.5 12 9z M12 9C13.9 8.71 16.6 10.04 18.41 12.7 15.2 12.46 12.7 10.79 12"
            + " 9z M12 9C11.3 10.79 8.8 12.46 5.59 12.7 7.4 10.04 10.1 8.71 12 9z M12 12.5v8.5 M9 21h6";

    /** A dam, the water held behind it (Lucide "dam"). */
    public static final String DAM = "M11 11.31c1.17.56 1.54 1.69 3.5 1.69 2.5 0 2.5-2 5-2 1.3 0 1.9.5 2.5 1 M11.75 18c.35.5 1.45 1 2.75 1 2.5 0 2.5-2 5-2"
            + " 1.3 0 1.9.5 2.5 1 M2 10h4 M2 14h4 M2 18h4 M2 6h4 M7 3a1 1 0 0 0 -1 1v16a1 1 0 0 0 1 1h4a1 1 0 0 0 1-1L10 4a1 1 0 0 0"
            + " -1-1z";

    /** A saw-toothed works and a drop of oil. */
    public static final String OIL_STATION = "M2 21h20 M4 21V8l4 3V8l4 3v10 M18 8c-1.8 2.4-3 4-3 5.6a3 3 0 0 0 6 0c0-1.6-1.2-3.2-3-5.6z";

    /** An engine on its feet, a bolt on its side. */
    public static final String GENERATOR = "M3 9h13v9H3z M16 12h4v3h-4 M6 9V5h4 M5 21v-3 M14 21v-3 M10 11l-2 3h3l-2 3";

    /** A turbine's blades (Lucide "fan"). */
    public static final String TURBINE = "M10.827 16.379a6.082 6.082 0 0 1 -8.618-7.002l5.412 1.45a6.082 6.082 0 0 1 7.002-8.618l-1.45 5.412a6.082 6.082 0 0 1"
            + " 8.618 7.002l-5.412-1.45a6.082 6.082 0 0 1 -7.002 8.618l1.45-5.412Z M12 12v.01";

    /** A leaf (Lucide "leaf"). */
    public static final String LEAF = "M11 20a10 10 0 0 0 10-10 25.9 25.9 0 0 0 -1.04-7.281 1 1 0 0 0 -1.755-.325C15.833 5.5 13 5.5 9.8 6.1A7 7 0 0 0 11 20"
            + " M2 21a5 5 0 0 1 2.911-4.544C7.613 15.212 8.351 15.24 11 13";

    /** A solar panel under the sun (Lucide "solar-panel"). */
    public static final String SOLAR_PANEL = "M11 2h2 M14.28 14l-4.56 8 M21 22l-1.558-4H4.558 M3 10v2 M6.245 15.04A2 2 0 0 1 8 14h12a1 1 0 0 1 .864 1.505l-3.11"
            + " 5.457A2 2 0 0 1 16 22H4a1 1 0 0 1 -.863-1.506z M7 2a4 4 0 0 1 -4 4 M8.66 7.66l1.41 1.41";

    /** A pylon, its arms and their insulators. */
    public static final String PYLON = "M12 2L7 22 M12 2l5 20 M5 7h14 M4 12h16 M5 7v2 M19 7v2 M4 12v2 M20 12v2 M8.3 17h7.4";

    /** A pole and its wires (Lucide "utility-pole"). */
    public static final String POWER_POLE = "M12 2v20 M2 5h20 M3 3v2 M7 3v2 M17 3v2 M21 3v2 M19 5l-7 7-7-7";

    /** A drop over the sea. */
    public static final String SEA_WATER = "M12 2c-2.4 3-4 5-4 7a4 4 0 0 0 8 0c0-2-1.6-4-4-7z M2 18c2 0 2-1.5 4-1.5s2 1.5 4 1.5 2-1.5 4-1.5 2 1.5 4 1.5 2-1.5"
            + " 4-1.5 M2 22c2 0 2-1.5 4-1.5s2 1.5 4 1.5 2-1.5 4-1.5 2 1.5 4 1.5 2-1.5 4-1.5";

    /* ----- roads, transit, bridges and ports ----- */

    /** Two kerbs and the gravel between them. */
    public static final String GRAVEL = "M8 3L5 21 M16 3l3 18 M12 5h.01 M10.5 9.5h.01 M13.5 12.5h.01 M10 16h.01 M14 19.5h.01";

    /** A deck on its piers. */
    public static final String FLYOVER = "M2 7h20 M2 11h20 M7 11v10 M17 11v10 M4 21h6 M14 21h6";

    /** A tram's face (Lucide "tram-front"). */
    public static final String TRAM = "M6 3h12a2 2 0 0 1 2 2v12a2 2 0 0 1 -2 2h-12a2 2 0 0 1 -2-2v-12a2 2 0 0 1 2-2z M4 11h16 M12 3v8 M8 19l-2 3 M18 22l-2-3"
            + " M8 15h.01 M16 15h.01";

    /** A train in its tunnel (Lucide "train-front-tunnel"). */
    public static final String METRO = "M2 22V12a10 10 0 1 1 20 0v10 M15 6.8v1.4a3 2.8 0 1 1 -6 0V6.8 M10 15h.01 M14 15h.01 M10 19a4 4 0 0 1 -4-4v-3a6 6 0 1 1"
            + " 12 0v3a4 4 0 0 1 -4 4Z M9 19l-2 3 M15 19l2 3";

    /** A suspension bridge (Lucide "bridge"). */
    public static final String BRIDGE = "M10 9.728V16 M14 9.728V16 M18 20V4 M22 11l-4-4A7.5 7.5 0 0 1 6 7l-4 4 M22 16H2 M6 20V4";

    /** A truss bridge. */
    public static final String TRUSS_BRIDGE = "M2 17h20 M5 17l3-9h8l3 9 M8 8l4 9 4-9 M4 17v4 M20 17v4";

    /** A deck on an arch. */
    public static final String ARCH_BRIDGE = "M2 8h20 M3 20c0-5 4-8 9-8s9 3 9 8 M6.5 8v5.5 M12 8v4 M17.5 8v5.5";

    /** An anchor (Lucide "anchor"). */
    public static final String ANCHOR = "M12 6v16 M19 13l2-1a9 9 0 0 1 -18 0l2 1 M9 11h6 M10 4 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0";

    /** A shipping container (Lucide "container"). */
    public static final String CONTAINER = "M22 7.7c0-.6-.4-1.2-.8-1.5l-6.3-3.9a1.72 1.72 0 0 0 -1.7 0l-10.3 6c-.5.2-.9.8-.9 1.4v6.6c0 .5.4 1.2.8 1.5l6.3 3.9a1.72"
            + " 1.72 0 0 0 1.7 0l10.3-6c.5-.3.9-1 .9-1.5Z M10 21.9V14L2.1 9.1 M10 14l11.9-6.9 M14 19.8v-8.1 M18 17.5V9.4";

    /** A loading boom over its heap. */
    public static final String SHIPLOADER = "M2 21h20 M4 21l7-7 7 7 M7.5 8.5l12-5 1.2 2.8-12 5z";

    /** A heap on the quay. */
    public static final String HEAP = "M2 17h20 M6 17l6-9 6 9 M2 22c2 0 2-1.5 4-1.5s2 1.5 4 1.5 2-1.5 4-1.5 2 1.5 4 1.5 2-1.5 4-1.5";

    /** A barrel (Lucide "barrel"). */
    public static final String BARREL = "M10.5 2a34.5 34.5 0 0 0 0 20 M13.5 2a34.5 34.5 0 0 1 0 20 M4.67 17h14.67 M4.67 7h14.67 M6.23 3.06a19 19 0 0 0 0"
            + " 17.88A2 2 0 0 0 8 22h8a2 2 0 0 0 1.77-1.06 19 19 0 0 0 0-17.88A2 2 0 0 0 16 2H8a2 2 0 0 0 -1.77 1.06";

    /* ----- care and schools ----- */

    /** A stethoscope (Lucide "stethoscope"). */
    public static final String STETHOSCOPE = "M11 2v2 M5 2v2 M5 3H4a2 2 0 0 0 -2 2v4a6 6 0 0 0 12 0V5a2 2 0 0 0 -2-2h-1 M8 15a6 6 0 0 0 12 0v-3 M18 10 a2 2 0 1 0 4"
            + " 0 a2 2 0 1 0 -4 0";

    /** A heart and its pulse (Lucide "heart-pulse"). */
    public static final String HEART_PULSE = "M2 9.5a5.5 5.5 0 0 1 9.591-3.676 .56 .56 0 0 0 .818 0A5.49 5.49 0 0 1 22 9.5c0 2.29-1.5 4-3 5.5l-5.492 5.313a2 2 0 0 1"
            + " -3 .019L5 15c-1.5-1.5-3-3.2-3-5.5 M3.22 13H9.5l.5-1 2 4.5 2-7 1.5 3.5h5.27";

    /** A hospital (Lucide "hospital"). */
    public static final String HOSPITAL = "M12 7v4 M14 21v-3a2 2 0 0 0 -4 0v3 M14 9h-4 M18 11h2a2 2 0 0 1 2 2v6a2 2 0 0 1 -2 2H4a2 2 0 0 1 -2-2v-9a2 2 0 0 1"
            + " 2-2h2 M18 21V5a2 2 0 0 0 -2-2H8a2 2 0 0 0 -2 2v16";

    /** A heart in a house (Lucide "house-heart"). */
    public static final String HOUSE_HEART = "M8.62 13.8A2.25 2.25 0 1 1 12 10.836a2.25 2.25 0 1 1 3.38 2.966l-2.626 2.856a.998 .998 0 0 1 -1.507 0z M3 10a2 2 0 0 1"
            + " .709-1.528l7-6a2 2 0 0 1 2.582 0l7 6A2 2 0 0 1 21 10v9a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2-2z";

    /** An armchair (Lucide "armchair"). */
    public static final String ARMCHAIR = "M19 9V6a2 2 0 0 0 -2-2H7a2 2 0 0 0 -2 2v3 M3 16a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-5a2 2 0 0 0 -4 0v1.5a.5 .5 0 0 1 -.5"
            + " .5h-9a.5 .5 0 0 1 -.5-.5V11a2 2 0 0 0 -4 0z M5 18v2 M19 18v2";

    /** A bed (Lucide "bed-single"). */
    public static final String BED = "M3 20v-8a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v8 M5 10V6a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v4 M3 18h18";

    /** A person in a wheelchair (Lucide "accessibility"). */
    public static final String WHEELCHAIR = "M15 4 a1 1 0 1 0 2 0 a1 1 0 1 0 -2 0 M18 19l1-7-6 1 M5 8l3-3 5.5 3-2.36 3.5 M4.24 14.5a5 5 0 0 0 6.88 6 M13.76 17.5a5"
            + " 5 0 0 0 -6.88-6";

    /** An urn. */
    public static final String URN = "M12 2v3 M8 5h8v3H8z M8 8c-3.5 4-1.5 8.5 1.5 10h5c3-1.5 5-6 1.5-10 M9.5 18v3 M14.5 18v3 M7 22h10";

    /** An apple (Lucide "apple"). */
    public static final String APPLE = "M12 6.528V3a1 1 0 0 1 1-1h0 M18.237 21A15 15 0 0 0 22 11a6 6 0 0 0 -10-4.472A6 6 0 0 0 2 11a15.1 15.1 0 0 0 3.763 10 3"
            + " 3 0 0 0 3.648 .648 5.5 5.5 0 0 1 5.178 0A3 3 0 0 0 18.237 21";

    /** A backpack (Lucide "backpack"). */
    public static final String BACKPACK = "M4 10a4 4 0 0 1 4-4h8a4 4 0 0 1 4 4v10a2 2 0 0 1 -2 2H6a2 2 0 0 1 -2-2z M8 10h8 M8 18h8 M8 22v-6a2 2 0 0 1 2-2h4a2 2 0"
            + " 0 1 2 2v6 M9 6V4a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2v2";

    /** A school, its clock over the door (Lucide "school"). */
    public static final String SCHOOLHOUSE = "M14 21v-3a2 2 0 0 0 -4 0v3 M18 4.933V21 M4 6l7.106-3.79a2 2 0 0 1 1.788 0L20 6 M6 11l-3.52 2.147a1 1 0 0 0 -.48"
            + " .854V19a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-5a1 1 0 0 0 -.48-.853L18 11 M6 4.933V21 M10 9 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0";

    /** Books on a shelf (Lucide "library"). */
    public static final String BOOKS = "M16 6l4 14 M12 6v14 M8 8v12 M4 4v16";

    /** A mortarboard over a cross. */
    public static final String CAP_CROSS = "M2 7l10-4 10 4-10 4z M22 7v5 M12 14v8 M8 18h8";

    /** A gavel (Lucide "gavel"). */
    public static final String GAVEL = "M14 13l-8.381 8.38a1 1 0 0 1 -3.001-3l8.384-8.381 M16 16l6-6 M21.5 10.5l-8-8 M8 8l6-6 M8.5 7.5l8 8";

    /** A briefcase (Lucide "briefcase-business"). */
    public static final String BRIEFCASE = "M12 12h.01 M16 6V4a2 2 0 0 0 -2-2h-4a2 2 0 0 0 -2 2v2 M22 13a18.15 18.15 0 0 1 -20 0 M4 6h16a2 2 0 0 1 2 2v10a2 2 0 0"
            + " 1 -2 2h-16a2 2 0 0 1 -2-2v-10a2 2 0 0 1 2-2z";

    /** An atom (Lucide "atom"). */
    public static final String ATOM = "M11 12 a1 1 0 1 0 2 0 a1 1 0 1 0 -2 0 M20.2 20.2c2.04-2.03.02-7.36-4.5-11.9-4.54-4.52-9.87-6.54-11.9-4.5-2.04 2.03-.02"
            + " 7.36 4.5 11.9 4.54 4.52 9.87 6.54 11.9 4.5Z M15.7 15.7c4.52-4.54 6.54-9.87 4.5-11.9-2.03-2.04-7.36-.02-11.9 4.5-4.52"
            + " 4.54-6.54 9.87-4.5 11.9 2.03 2.04 7.36.02 11.9-4.5Z";

    /* ----- homes ----- */

    /** A house with a wing. */
    public static final String HOUSE_WING = "M2 20h20 M3.5 20V10.5L9 5l5.5 5.5V20 M14.5 12h4l2 2.5V20 M7 20v-5h4v5";

    /** Two houses under one wall. */
    public static final String HOUSE_TWO = "M2 20V11l5-5 5 5 5-5 5 5v9z M12 11v9 M7 20v-4 M17 20v-4";

    /** A row of three. */
    public static final String TERRACE = "M2 20v-8l3.3-4 3.4 4 3.3-4 3.3 4 3.4-4 3.3 4v8z M8.7 12v8 M15.3 12v8";

    /** A gabled walk-up of three floors. */
    public static final String WALK_UP = "M3 21h18 M7 21V7l5-4 5 4v14 M10.5 9.5h3 M10.5 13.5h3 M12 21v-3.5";

    /** A block of small windows. */
    public static final String STUDIOS = "M3 21h18 M5 21V4h14v17 M8.5 8h.01 M12 8h.01 M15.5 8h.01 M8.5 12h.01 M12 12h.01 M15.5 12h.01 M8.5 16h.01 M12 16h.01"
            + " M15.5 16h.01";

    /** A wide low block. */
    public static final String LOW_RISE = "M2 20h20 M3 20V8h18v12 M7 12h2 M11 12h2 M15 12h2 M7 16h2 M15 16h2 M12 20v-3.5";

    /** A block of five floors. */
    public static final String MID_RISE = "M3 21h18 M7 21V3h10v18 M10.5 7h3 M10.5 11h3 M10.5 15h3";

    /** A tower on its podium. */
    public static final String TOWER_PODIUM = "M2 21h20 M8 14V2h8v12 M4 21v-7h16v7 M12 6h.01 M12 10h.01 M8 17.5h8";

    /** A block of two wings. */
    public static final String TWO_WINGS = "M2 21h20 M3 21V6h6v15 M15 21V6h6v15 M9 11h6 M6 10h.01 M6 14h.01 M18 10h.01 M18 14h.01 M12 21v-5";

    /** A high-rise and a lower one. */
    public static final String HIGH_RISE = "M2 21h20 M4 21V3h8v18 M12 9h8v12 M8 7h.01 M8 11h.01 M8 15h.01 M16 13h.01 M16 17h.01";

    /** A very tall tower under its spire. */
    public static final String SPIRE = "M3 21h18 M12 2v3 M9 21V8l3-3 3 3v13 M6 21v-9h3 M18 21v-9h-3 M12 11.5h.01 M12 15.5h.01";

    /** A tower of balconies under a cut stone. */
    public static final String GEM_TOWER = "M3 21h18 M8 21V10h8v11 M4.5 13H8 M4.5 17H8 M16 13h3.5 M16 17h3.5 M10 2h4l1.5 2L12 7 8.5 4z";

    /* ----- shops ----- */

    /** A shopping basket (Lucide "shopping-basket"). */
    public static final String BASKET = "M15 11l-1 9 M19 11l-4-7 M2 11h20 M3.5 11l1.6 7.4a2 2 0 0 0 2 1.6h9.8a2 2 0 0 0 2-1.6l1.7-7.4 M4.5 15.5h15 M5 11l4-7 M9"
            + " 11l1 9";

    /** A fuel pump (Lucide "fuel"). */
    public static final String FUEL_PUMP = "M14 13h2a2 2 0 0 1 2 2v2a2 2 0 0 0 4 0v-6.998a2 2 0 0 0 -.59-1.42L18 5 M14 21V5a2 2 0 0 0 -2-2H5a2 2 0 0 0 -2 2v16 M2"
            + " 21h13 M3 9h11";

    /* ----- food ----- */

    /** A croissant (Lucide "croissant"). */
    public static final String CROISSANT = "M10.2 18H4.774a1.5 1.5 0 0 1 -1.352-.97 11 11 0 0 1 .132-6.487 M18 10.2V4.774a1.5 1.5 0 0 0 -.97-1.352 11 11 0 0 0"
            + " -6.486 .132 M18 5a4 3 0 0 1 4 3 2 2 0 0 1 -2 2 10 10 0 0 0 -5.139 1.42 M5 18a3 4 0 0 0 3 4 2 2 0 0 0 2-2 10 10 0 0 1"
            + " 1.42-5.14 M8.709 2.554a10 10 0 0 0 -6.155 6.155 1.5 1.5 0 0 0 .676 1.626l9.807 5.42a2 2 0 0 0"
            + " 2.718-2.718l-5.42-9.807a1.5 1.5 0 0 0 -1.626-.676";

    /** A ham (Lucide "ham"). */
    public static final String HAM = "M13.144 21.144A7.274 10.445 45 1 0 2.856 10.856 M13.144 21.144A7.274 4.365 45 0 0 2.856 10.856a7.274 4.365 45 0 0"
            + " 10.288 10.288 M16.565 10.435 18.6 8.4a2.501 2.501 0 1 0 1.65-4.65 2.5 2.5 0 1 0 -4.66 1.66l-2.024 2.025 M8.5"
            + " 16.5l-1-1";

    /** A bottle (Lucide "milk"). */
    public static final String BOTTLE = "M8 2h8 M9 2v2.789a4 4 0 0 1 -.672 2.219l-.656.984A4 4 0 0 0 7 10.212V20a2 2 0 0 0 2 2h6a2 2 0 0 0 2-2v-9.789a4 4 0 0 0"
            + " -.672-2.219l-.656-.984A4 4 0 0 1 15 4.788V2 M7 15a6.472 6.472 0 0 1 5 0 6.47 6.47 0 0 0 5 0";

    /* ----- metals ----- */

    /** A pit in benches. */
    public static final String PIT = "M2 5h4v5h4v6h4v-6h4V5h4";

    /** A horseshoe magnet over ore. */
    public static final String MAGNET = "M6 3v8a6 6 0 0 0 12 0V3h-4v8a2 2 0 0 1 -4 0V3z M6 7h4 M14 7h4 M7 21h.01 M12 21h.01 M17 21h.01";

    /** Three bars. */
    public static final String GOLD_BARS = "M2 20l2-6h5l2 6z M13 20l2-6h5l2 6z M7.5 10l2-6h5l2 6z";

    /** A prospector's pan with two nuggets (UX21): Gold Mining's own, apart from Iron & Steel's ingot. */
    public static final String GOLD_PAN = "M2 12h20 M4 12a8 6 0 0 0 16 0 M8 12l1.5-3h3l1 3 M13.5 12l1-2h2l1 2";

    /** A furnace under its three electrodes, the melt in it. */
    public static final String ARC_FURNACE = "M3 10h18v5a6 6 0 0 1 -6 6H9a6 6 0 0 1 -6-6z M8 10V3 M12 10V3 M16 10V3 M7.5 15c1.5-1.2 3-1.2 4.5 0s3 1.2 4.5 0";

    /** Three arrows round (Lucide "recycle"). */
    public static final String RECYCLE = "M7 19H4.815a1.83 1.83 0 0 1 -1.57-.881 1.785 1.785 0 0 1 -.004-1.784L7.196 9.5 M11 19h8.203a1.83 1.83 0 0 0 1.556-.89"
            + " 1.784 1.784 0 0 0 0-1.775l-1.226-2.12 M14 16l-3 3 3 3 M8.293 13.596 7.196 9.5 3.1 10.598 M9.344"
            + " 5.811l1.093-1.892A1.83 1.83 0 0 1 11.985 3a1.784 1.784 0 0 1 1.546 .888l3.943 6.843 M13.378 9.633l4.096 1.098"
            + " 1.097-4.096";

    /** A heap of pellets. */
    public static final String PELLETS = "M3.2 18.5 a2.3 2.3 0 1 0 4.6 0 a2.3 2.3 0 1 0 -4.6 0 M9.7 18.5 a2.3 2.3 0 1 0 4.6 0 a2.3 2.3 0 1 0 -4.6 0 M16.2 18.5"
            + " a2.3 2.3 0 1 0 4.6 0 a2.3 2.3 0 1 0 -4.6 0 M6.45 12.2 a2.3 2.3 0 1 0 4.6 0 a2.3 2.3 0 1 0 -4.6 0 M12.95 12.2 a2.3 2.3"
            + " 0 1 0 4.6 0 a2.3 2.3 0 1 0 -4.6 0 M9.7 5.9 a2.3 2.3 0 1 0 4.6 0 a2.3 2.3 0 1 0 -4.6 0";

    /** A battery of ovens, a flame over it. */
    public static final String COKE_OVENS = "M2 21h20 M3 21V12h18v9 M9 12v9 M15 12v9 M12 2c2 2.2 2.8 3.4 2.8 4.6a2.8 2.8 0 0 1 -5.6 0C9.2 5.4 10 4.2 12 2z";

    /** A blast furnace and its downcomer. */
    public static final String BLAST_FURNACE = "M3 21h18 M11 2v3 M8 5h6 M8 5L6 13l2 4v4 M14 5l2 8-2 4v4 M14 7h5v14";

    /** A converter on its trunnions, the lance in it. */
    public static final String CONVERTER = "M12 2v9 M9 6l-4 6v3a6 6 0 0 0 6 6h2a6 6 0 0 0 6-6v-3l-4-6 M2 14h3 M19 14h3 M8.5 15.5h7";

    /** A pair of atoms over an ingot. */
    public static final String HYDROGEN = "M5 6 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 M13 6 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 M11 6h2 M2 21h20l-3-7H5z";

    /** A pickaxe (Lucide "pickaxe"). */
    public static final String PICKAXE = "M14 13l-8.381 8.38a1 1 0 0 1 -3.001-3L11 9.999 M15.973 4.027A13 13 0 0 0 5.902 2.373c-1.398.342-1.092 2.158.277"
            + " 2.601a19.9 19.9 0 0 1 5.822 3.024 M16.001 11.999a19.9 19.9 0 0 1 3.024 5.824c.444 1.369 2.26 1.676 2.603.278A13 13 0"
            + " 0 0 20 8.069 M18.352 3.352a1.205 1.205 0 0 0 -1.704 0l-5.296 5.296a1.205 1.205 0 0 0 0 1.704l2.296 2.296a1.205 1.205"
            + " 0 0 0 1.704 0l5.296-5.296a1.205 1.205 0 0 0 0-1.704z";

    /** A round flask (Lucide "flask-round"). */
    public static final String FLASK_ROUND = "M10 2v6.292a7 7 0 1 0 4 0V2 M5 15h14 M8.5 2h7";

    /** Two test tubes (Lucide "test-tubes"). */
    public static final String TEST_TUBES = "M9 2v17.5A2.5 2.5 0 0 1 6.5 22A2.5 2.5 0 0 1 4 19.5V2 M20 2v17.5a2.5 2.5 0 0 1 -2.5 2.5a2.5 2.5 0 0 1 -2.5-2.5V2 M3"
            + " 2h7 M14 2h7 M9 16H4 M20 16h-5";

    /** A ladle over its mould. */
    public static final String LADLE = "M4 4h16 M6 4l1.2 7.3a2 2 0 0 0 2 1.7h5.6a2 2 0 0 0 2-1.7L18 4 M12 13v4 M5.5 21l1.5-4h10l1.5 4z";

    /** Two plates in a bath. */
    public static final String PLATING_BATH = "M3 9v10a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V9 M7 4h3v12H7z M14 4h3v12h-3z";

    /** Old metal into an ingot. */
    public static final String REMELT = "M12 2v8 M8.5 7l3.5 3.5L15.5 7 M2 21h20l-3-7H5z";

    /** A bar between two rolls. */
    public static final String ROLLS = "M8.5 5.5 a3.5 3.5 0 1 0 7 0 a3.5 3.5 0 1 0 -7 0 M8.5 18.5 a3.5 3.5 0 1 0 7 0 a3.5 3.5 0 1 0 -7 0 M2 12h20";

    /* ----- fabrication ----- */

    /** A wrench (Lucide "wrench"). */
    public static final String WRENCH = "M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.106-3.105c.32-.322.863-.22.983.218a6 6 0 0 1 -8.259 7.057l-7.91"
            + " 7.91a1 1 0 0 1 -2.999-3l7.91-7.91a6 6 0 0 1 7.057-8.259c.438.12.54.662.219.984z";

    /** A girder's section. */
    public static final String GIRDER = "M5 4h14v4h-5v8h5v4H5v-4h5V8H5z";

    /** A cable, a plug at each end (Lucide "cable"). */
    public static final String CABLE = "M17 19a1 1 0 0 1 -1-1v-2a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2v2a1 1 0 0 1 -1 1z M17 21v-2 M19 14V6.5a1 1 0 0 0 -7 0v11a1 1 0"
            + " 0 1 -7 0V10 M21 21v-2 M3 5V3 M4 10a2 2 0 0 1 -2-2V6a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2a2 2 0 0 1 -2 2z M7 5V3";

    /* ----- stone, cement, wood and building ----- */

    /** A cut block (Lucide "stone"). */
    public static final String STONE = "M11.264 2.205A4 4 0 0 0 6.42 4.211l-4 8a4 4 0 0 0 1.359 5.117l6 4a4 4 0 0 0 4.438 0l6-4a4 4 0 0 0 1.576-4.592l-2-6a4 4"
            + " 0 0 0 -2.53-2.53z M11.99 22 14 12l7.822 3.184 M14 12 8.47 2.302";

    /** A cube (Lucide "box"). */
    public static final String CUBE = "M21 8a2 2 0 0 0 -1-1.73l-7-4a2 2 0 0 0 -2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21"
            + " 16Z M3.3 7l8.7 5 8.7-5 M12 22V12";

    /** A rotary kiln on its piers. */
    public static final String ROTARY_KILN = "M3 5l18 4.5v6L3 11z M8 6.3v6 M15 8v6.2 M6 12v9 M17 14.7V21 M3 21h18";

    /** A shaft kiln. */
    public static final String SHAFT_KILN = "M8 3h8 M9 3c0 5-4 7-4 12v6h14v-6c0-5-4-7-4-12 M10 21v-4a2 2 0 0 1 4 0v4";

    /** An axe (Lucide "axe"). */
    public static final String AXE = "M14 12l-8.381 8.38a1 1 0 0 1 -3.001-3L11 9 M15 15.5a.5 .5 0 0 0 .5 .5A6.5 6.5 0 0 0 22 9.5a.5 .5 0 0 0 -.5-.5h-1.672a2"
            + " 2 0 0 1 -1.414-.586l-5.062-5.062a1.205 1.205 0 0 0 -1.704 0L9.352 5.648a1.205 1.205 0 0 0 0 1.704l5.062 5.062A2 2 0 0"
            + " 1 15 13.828z";

    /** Three logs, end on. */
    public static final String LOGS = "M3 17 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 M13 17 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 M8 8 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 M7"
            + " 17h.01 M17 17h.01 M12 8h.01";

    /** A tree (Lucide "tree-deciduous"). */
    public static final String TREE = "M8 19a4 4 0 0 1 -2.24-7.32A3.5 3.5 0 0 1 9 6.03V6a3 3 0 1 1 6 0v.04a3.5 3.5 0 0 1 3.24 5.65A4 4 0 0 1 16 19Z M12 19v3";

    /** A saw's blade. */
    public static final String SAW_BLADE = "M12 2.2L13.6 5L18.9 5.1L18.1 8.1L21.8 12L19 13.6L18.9 18.9L15.9 18.1L12 21.8L10.4 19L5.1 18.9L5.9 15.9L2.2 12L5"
            + " 10.4L5.1 5.1L8.1 5.9z M10.2 12 a1.8 1.8 0 1 0 3.6 0 a1.8 1.8 0 1 0 -3.6 0";

    /** Sheets in a stack (Lucide "layers"). */
    public static final String SHEETS = "M12.83 2.18a2 2 0 0 0 -1.66 0L2.6 6.08a1 1 0 0 0 0 1.83l8.58 3.91a2 2 0 0 0 1.66 0l8.58-3.9a1 1 0 0 0 0-1.83z M2 12a1"
            + " 1 0 0 0 .58 .91l8.6 3.91a2 2 0 0 0 1.65 0l8.58-3.9A1 1 0 0 0 22 12 M2 17a1 1 0 0 0 .58 .91l8.6 3.91a2 2 0 0 0 1.65"
            + " 0l8.58-3.9A1 1 0 0 0 22 17";

    /** A vat and its stirrer. */
    public static final String VAT = "M3 7h18 M5 7v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7 M12 2v13 M9 15h6";

    /** A roll of paper (Lucide "scroll"). */
    public static final String SCROLL = "M19 17V5a2 2 0 0 0 -2-2H4 M8 21h12a2 2 0 0 0 2-2v-1a1 1 0 0 0 -1-1H11a1 1 0 0 0 -1 1v1a2 2 0 1 1 -4 0V5a2 2 0 1 0 -4"
            + " 0v2a1 1 0 0 0 1 1h3";

    /** Three pellets of pressed wood. */
    public static final String WOOD_PELLETS = "M4.5 15h5a2.5 2.5 0 0 1 0 5h-5a2.5 2.5 0 0 1 0-5z M14.5 15h5a2.5 2.5 0 0 1 0 5h-5a2.5 2.5 0 0 1 0-5z M9.5 5h5a2.5 2.5"
            + " 0 0 1 0 5h-5a2.5 2.5 0 0 1 0-5z";

    /** A brick wall (Lucide "brick-wall"). */
    public static final String BRICKS = "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2-2v-14a2 2 0 0 1 2-2z M12 9v6 M16 15v6 M16 3v6 M3 15h18 M3"
            + " 9h18 M8 15v6 M8 3v6";

    /** A hammer (Lucide "hammer"). */
    public static final String HAMMER = "M15 12l-9.373 9.373a1 1 0 0 1 -3.001-3L12 9 M18 15l4-4 M21.5 11.5l-1.914-1.914A2 2 0 0 1 19 8.172v-.344a2 2 0 0 0"
            + " -.586-1.414l-1.657-1.657A6 6 0 0 0 12.516 3H9l1.243 1.243A6 6 0 0 1 12 8.485V10l2 2h1.172a2 2 0 0 1 1.414 .586L18.5"
            + " 14.5";

    /* ----- coal, oil and refining ----- */

    /** A mine cart, heaped. */
    public static final String MINE_CART = "M3 10h18l-2.5 7h-13z M6 10l2.5-4 3 2L15 4l3 6 M6.8 20.3 a1.2 1.2 0 1 0 2.4 0 a1.2 1.2 0 1 0 -2.4 0 M14.8 20.3 a1.2 1.2"
            + " 0 1 0 2.4 0 a1.2 1.2 0 1 0 -2.4 0";

    /** A headframe and its wheel. */
    public static final String HEADFRAME = "M7 5.5 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 M8.5 8.2L6 21 M11.5 8.2L14 21 M13 6l8 15 M7.5 15h5.3 M3 21h18";

    /** A hopper, its lumps under it. */
    public static final String HOPPER = "M3 3h18l-7 8v5h-4v-5z M7 21h.01 M12 21h.01 M17 21h.01";

    /** A derrick over the waves. */
    public static final String DERRICK = "M12 2L8 15 M12 2l4 13 M10.5 7h3 M9.3 11h5.4 M5 15h14 M2 21c2 0 2-1.5 4-1.5s2 1.5 4 1.5 2-1.5 4-1.5 2 1.5 4 1.5 2-1.5"
            + " 4-1.5";

    /** A pipe and its flanges. */
    public static final String PIPELINE = "M2 7h11a5 5 0 0 1 5 5v8 M2 13h8a2 2 0 0 1 2 2v5 M10 20h10 M6 5v10";

    /** Two columns and a flare. */
    public static final String REFINERY = "M2 21h20 M4 21V9h4v12 M11 21V5a2 2 0 0 1 4 0v16 M8 14h3 M15 12h4 M19 21V10 M19 2.5c1.5 1.7 2 2.6 2 3.4a2 2 0 0 1 -4"
            + " 0c0-.8.5-1.7 2-3.4z";

    /** A fired heater under its stack. */
    public static final String FIRED_HEATER = "M5 21V10l4-3h6l4 3v11z M12 7V2 M12 11.5c1.9 2 2.6 3.1 2.6 4.1a2.6 2.6 0 0 1 -5.2 0c0-1 .7-2.1 2.6-4.1z";

    /** Two vessels, a line each way. */
    public static final String TWIN_VESSELS = "M3 9a3 3 0 0 1 6 0v8a3 3 0 0 1 -6 0z M15 6a3 3 0 0 1 6 0v11a3 3 0 0 1 -6 0z M9 9h6 M9 16h6";

    /** A thick vessel of hydrogen. */
    public static final String H_VESSEL = "M5 7a7 5 0 0 1 14 0v10a7 5 0 0 1 -14 0z M10 8.5v7 M14 8.5v7 M10 12h4";

    /** A drum on its saddles. */
    public static final String DRUM = "M6 8h12a4 4 0 0 1 0 8H6a4 4 0 0 1 0-8z M7 16v5 M17 16v5 M9 8V4 M15 8V4";

    /** Two coke drums under their frame. */
    public static final String COKE_DRUMS = "M4 10h5v7l-2.5 4L4 17z M15 10h5v7l-2.5 4-2.5-4z M6.5 10V5L12 2l5.5 3v5";

    /** An oil can. */
    public static final String OIL_CAN = "M3 11h11v9H3z M14 15l6-7h2 M6 11V7h5v4 M21 13h.01";

    /** A road roller. */
    public static final String ROLLER = "M2.5 17 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 M15 18 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 M6.5 13V9H12 M10.5 17H15 M12 15V4h8v11"
            + " M10.5 4h11";

    /* ----- offices, farms, freight, vehicles, luxury and meals ----- */

    /** A headset (Lucide "headset"). */
    public static final String HEADSET = "M3 11h3a2 2 0 0 1 2 2v3a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2-2v-5Zm0 0a9 9 0 1 1 18 0m0 0v5a2 2 0 0 1 -2 2h-1a2 2 0 0 1"
            + " -2-2v-3a2 2 0 0 1 2-2h3Z M21 16v2a4 4 0 0 1 -4 4h-5";

    /** Files (Lucide "files"). */
    public static final String FILES = "M15 2h-4a2 2 0 0 0 -2 2v11a2 2 0 0 0 2 2h8a2 2 0 0 0 2-2V8 M16.706 2.706A2.4 2.4 0 0 0 15 2v5a1 1 0 0 0 1 1h5a2.4 2.4"
            + " 0 0 0 -.706-1.706z M5 7a2 2 0 0 0 -2 2v11a2 2 0 0 0 2 2h8a2 2 0 0 0 1.732-1";

    /** A drafting compass (Lucide "drafting-compass"). */
    public static final String COMPASS = "M12.99 6.74l1.93 3.44 M19.136 12a10 10 0 0 1 -14.271 0 M21 21l-2.16-3.84 M3 21l8.02-14.26 M10 5 a2 2 0 1 0 4 0 a2 2 0"
            + " 1 0 -4 0";

    /** A microscope (Lucide "microscope"). */
    public static final String MICROSCOPE = "M6 18h8 M3 22h18 M14 22a7 7 0 1 0 0-14h-1 M9 14h2 M9 12a2 2 0 0 1 -2-2V6h6v4a2 2 0 0 1 -2 2Z M12 6V3a1 1 0 0 0"
            + " -1-1H9a1 1 0 0 0 -1 1v3";

    /** Rising columns (Lucide "chart-column-increasing"). */
    public static final String COLUMNS = "M13 17V9 M18 17V5 M3 3v16a2 2 0 0 0 2 2h16 M8 17v-3";

    /** Scales (Lucide "scale"). */
    public static final String SCALES = "M12 3v18 M19 8l3 8a5 5 0 0 1 -6 0zV7 M3 7h1a17 17 0 0 0 8-2 17 17 0 0 0 8 2h1 M5 8l3 8a5 5 0 0 1 -6 0zV7 M7 21h10";

    /** A tractor (Lucide "tractor"). */
    public static final String TRACTOR = "M10 11l11 .9a1 1 0 0 1 .8 1.1l-.665 4.158a1 1 0 0 1 -.988 .842H20 M16 18h-5 M18 5a1 1 0 0 0 -1 1v5.573 M3 4h8.129a1 1"
            + " 0 0 1 .99 .863L13 11.246 M4 11V4 M7 15h.01 M8 10.1V4 M16 18 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 M2 15 a5 5 0 1 0 10 0 a5 5"
            + " 0 1 0 -10 0";

    /** A greenhouse. */
    public static final String GREENHOUSE = "M3 21V12a9 9 0 0 1 18 0v9z M12 3v18 M3 14h18";

    /** A cow's head. */
    public static final String COW = "M7 9C4.5 9 3 7.5 2.5 5 M17 9c2.5 0 4-1.5 4.5-4 M7 14V9c0-2.5 2-4 5-4s5 1.5 5 4v5 M6 17.5a6 4 0 1 0 12 0 a6 4 0 1 0 -12"
            + " 0 M10 17.5h.01 M14 17.5h.01 M10.2 10h.01 M13.8 10h.01";

    /** A track and its siding. */
    public static final String SIDING = "M6 22V2 M12 22V2 M3 6h12 M3 12h12 M3 18h12 M12 19c5 0 8-3.5 8-9V2";

    /** A railway track (Lucide "train-track"). */
    public static final String TRACK = "M2 17 17 2 M2 14l8 8 M5 11l8 8 M8 8l8 8 M11 5l8 8 M14 2l8 8 M7 22 22 7";

    /** A shed (Lucide "warehouse"). */
    public static final String WAREHOUSE = "M18 21V10a1 1 0 0 0 -1-1H7a1 1 0 0 0 -1 1v11 M22 19a2 2 0 0 1 -2 2H4a2 2 0 0 1 -2-2V8a2 2 0 0 1"
            + " 1.132-1.803l7.95-3.974a2 2 0 0 1 1.837 0l7.948 3.974A2 2 0 0 1 22 8z M6 13h12 M6 17h12";

    /** A robot's arm. */
    public static final String ROBOT_ARM = "M4 21h9 M8.5 21v-5 M6.5 14 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 M9.6 12.3l3-4.7 M11.6 6 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 M15.5"
            + " 6.8l3.5 1.7 M19 8.5l-1.5 4 M19 8.5l3 3";

    /** A van (Lucide "van"). */
    public static final String VAN = "M13 6v5a1 1 0 0 0 1 1h6.102a1 1 0 0 1 .712 .298l.898.91a1 1 0 0 1 .288 .702V17a1 1 0 0 1 -1 1h-3 M5 18H3a1 1 0 0 1"
            + " -1-1V8a2 2 0 0 1 2-2h12c1.1 0 2.1.8 2.4 1.8l1.176 4.2 M9 18h5 M14 18 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 M5 18 a2 2 0 1 0"
            + " 4 0 a2 2 0 1 0 -4 0";

    /** A locomotive's face (Lucide "train-front"). */
    public static final String LOCOMOTIVE = "M8 3.1V7a4 4 0 0 0 8 0V3.1 M9 15l-1-1 M15 15l1-1 M9 19c-2.8 0-5-2.2-5-5v-4a8 8 0 0 1 16 0v4c0 2.8-2.2 5-5 5Z M8 19l-2"
            + " 3 M16 19l2 3";

    /** A shirt (Lucide "shirt"). */
    public static final String SHIRT = "M20.38 3.46 16 2a4 4 0 0 1 -8 0L3.62 3.46a2 2 0 0 0 -1.34 2.23l.58 3.47a1 1 0 0 0 .99 .84H6v10c0 1.1.9 2 2 2h8a2 2 0 0"
            + " 0 2-2V10h2.15a1 1 0 0 0 .99-.84l.58-3.47a2 2 0 0 0 -1.34-2.23z";

    /** A shopping bag (Lucide "shopping-bag"). */
    public static final String BAG = "M16 10a4 4 0 0 1 -8 0 M3.103 6.034h17.794 M3.4 5.467a2 2 0 0 0 -.4 1.2V20a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6.667a2 2 0 0"
            + " 0 -.4-1.2l-2-2.667A2 2 0 0 0 17 2H7a2 2 0 0 0 -1.6 .8z";

    /** A cup of coffee (Lucide "coffee"). */
    public static final String CUP = "M10 2v2 M14 2v2 M16 8a1 1 0 0 1 1 1v8a4 4 0 0 1 -4 4H7a4 4 0 0 1 -4-4V9a1 1 0 0 1 1-1h14a4 4 0 1 1 0 8h-1 M6 2v2";

    /* ----- the paper the city sells, and the borrow screen's own (UX15): Lucide's (ISC), each one path ----- */

    /** A bill: a note of money (Lucide "receipt"). */
    public static final String BILL = "M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1Z M16 8h-6a2 2 0 1 0 0 4h4a2 2 0 1 1 0 4H8 M12 17.5v-11";

    /** A bond: a certificate, rolled at its foot (Lucide "scroll-text"). */
    public static final String BOND = "M15 12h-5 M15 8h-5 M19 17V5a2 2 0 0 0-2-2H4 M8 21h12a2 2 0 0 0 2-2v-1a1 1 0 0 0-1-1H11a1 1 0 0 0-1 1v1a2 2 0 1 1-4 0V5a2 2 0 1 0-4 0v2a1 1 0 0 0 1 1h3";

    /** An amortizing bond: what is owed, falling away (Lucide "chart-column-decreasing"). */
    public static final String AMORTIZING = "M3 3v16a2 2 0 0 0 2 2h16 M8 17V5 M13 17V9 M18 17v-3";

    /** A floating-rate note: the waves the dial makes (Lucide "waves"). */
    public static final String FLOATING = "M2 6c.6.5 1.2 1 2.5 1C7 7 7 5 9.5 5c2.6 0 2.4 2 5 2 2.5 0 2.5-2 5-2 1.3 0 1.9.5 2.5 1 M2 12c.6.5 1.2 1 2.5 1 2.5 0 2.5-2 5-2 2.6 0 2.4 2 5 2 2.5 0 2.5-2 5-2 1.3 0 1.9.5 2.5 1 M2 18c.6.5 1.2 1 2.5 1 2.5 0 2.5-2 5-2 2.6 0 2.4 2 5 2 2.5 0 2.5-2 5-2 1.3 0 1.9.5 2.5 1";

    /** An inflation-linked bond: two links (Lucide "link"). */
    public static final String LINKED = "M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71 M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71";

    /** Callable: an arrow turning back (Lucide "undo-2"). */
    public static final String CALLABLE = "M9 14 4 9l5-5 M4 9h10.5a5.5 5.5 0 0 1 5.5 5.5a5.5 5.5 0 0 1-5.5 5.5H11";

    /** An amount one press sets (Lucide "zap"). */
    public static final String QUICK = "M4 14a1 1 0 0 1-.78-1.63l9.9-10.2a.5.5 0 0 1 .86.46l-1.92 6.02A1 1 0 0 0 13 10h7a1 1 0 0 1 .78 1.63l-9.9 10.2a.5.5 0 0 1-.86-.46l1.92-6.02A1 1 0 0 0 11 14z";

    /** The rarer settings (Lucide "sliders-horizontal"). */
    public static final String SLIDERS = "M21 4h-7 M10 4H3 M21 12h-9 M8 12H3 M21 20h-5 M12 20H3 M14 2v4 M8 10v4 M16 18v4";

    /** A fold shut (Lucide "chevron-down"). */
    public static final String DOWN = "m6 9 6 6 6-6";

    /** A fold open (Lucide "chevron-up"). */
    public static final String UP = "m18 15-6-6-6 6";

    /* ----- UX22's icons (docs/studies/ux19/c/README.md, "The new icons"): Lucide's outlines, 1.84.0, but CEILING,
       ARROW_IN and ARROW_OUT, drawn here; each marks one thing on Finances, the Bank, the central bank and Trade ----- */

    /** A row's chevron, pointing on (Lucide "chevron-right"); the education ladder's steps (UX20). */
    public static final String RIGHT = "m9 18 6-6-6-6";

    /** The panel's back (Lucide "chevron-left"). */
    public static final String BACKC = "m15 18-6-6 6-6";

    /** A date: what falls due, a year ago (Lucide "calendar"). */
    public static final String CALENDAR = "M8 2v4 M16 2v4 M3 10h18 M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z";

    /** The rollover (Lucide "refresh-cw"). */
    public static final String ROLL = "M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8 M21 3v5h-5 M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16 M8 16H3v5";

    /** A rescue: the bank's, the fund's (Lucide "life-buoy"). */
    public static final String LIFEBUOY = "M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0 M8 12a4 4 0 1 0 8 0a4 4 0 1 0-8 0 M4.93 4.93l4.24 4.24 M14.83 14.83l4.24 4.24 M14.83 9.17l4.24-4.24 M4.93 19.07l4.24-4.24";

    /** A ceiling or a cap: an arrow up to a line (drawn here). */
    public static final String CEILING = "M3 4h18 M12 20V9 M8 13l4-4 4 4";

    /** The currency, the world (Lucide "globe"). */
    public static final String GLOBE = "M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0 M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20 M2 12h20";

    /** The bond market (Lucide "candlestick-chart"). */
    public static final String CANDLES = "M9 5v4 M9 15v4 M7 9h4v6H7z M17 3v3 M17 12v6 M15 6h4v6h-4z";

    /** Owners, shares of a whole, the Picture view (Lucide "pie-chart"). */
    public static final String PIE = "M21 12A9 9 0 1 1 12 3v9z M15 2.5A9 9 0 0 1 21.5 9H15z";

    /** A search box (Lucide "search"). */
    public static final String SEARCH = "M3 11a8 8 0 1 0 16 0a8 8 0 1 0-16 0 M21 21l-4.3-4.3";

    /** Money into the city: an arrow down onto a line (drawn here). */
    public static final String ARROW_IN = "M12 3v12 M7 10l5 5 5-5 M5 21h14";

    /** ...and out of it: an arrow up off a line (drawn here). */
    public static final String ARROW_OUT = "M12 21V9 M7 14l5-5 5 5 M5 3h14";

    /** Inflation (Lucide "thermometer"). */
    public static final String THERMO = "M14 4v10.54a4 4 0 1 1-4 0V4a2 2 0 0 1 4 0z";

    /** Trust (Lucide "handshake"). */
    public static final String HANDSHAKE = "M11 17l2 2a1 1 0 1 0 3-3 M14 14l2.5 2.5a1 1 0 1 0 3-3l-3.88-3.88a3 3 0 0 0-4.24 0l-.88.88a1 1 0 1 1-3-3l2.81-2.81a5.79 5.79 0 0 1 7.06-.87l.47.28a2 2 0 0 0 1.42.25L21 4 M21 3l1 11h-2 M3 3 2 14l6.5 6.5a1 1 0 1 0 3-3 M3 4h8";

    /** The vault of reserves (Lucide "vault"). */
    public static final String VAULT = "M3 3h18v18H3z M12 8a4 4 0 1 0 0 8a4 4 0 1 0 0-8 M12 12h.01 M7 21v1 M17 21v1";

    /** The policy rate's dial (Lucide "percent"). */
    public static final String PERCENT = "M19 5 5 19 M6.5 4a2.5 2.5 0 1 0 0 5a2.5 2.5 0 1 0 0-5 M17.5 15a2.5 2.5 0 1 0 0 5a2.5 2.5 0 1 0 0-5";

    /** A map tint (Lucide "map"). */
    public static final String MAPTINT = "M14.1 6.3 9.9 4.2a2 2 0 0 0-1.8 0L3.6 6.4A1 1 0 0 0 3 7.3v12.1a1 1 0 0 0 1.4.9l3.7-1.9a2 2 0 0 1 1.8 0l4.2 2.1a2 2 0 0 0 1.8 0l4.5-2.2a1 1 0 0 0 .6-.9V5.3a1 1 0 0 0-1.4-.9l-3.7 1.9a2 2 0 0 1-1.8 0z M9 4v15 M15 6v15";

    /** One person (Lucide "user"): the single adult (UX20; Icons.ofShape). */
    public static final String PERSON = "M19 21v-2a4 4 0 0 0 -4-4H9a4 4 0 0 0 -4 4v2 M12 3 a4 4 0 1 0 0 8 a4 4 0 1 0 0-8";

    /** Two people (Lucide "users"): the couple (UX20; Icons.ofShape). */
    public static final String COUPLE = "M16 21v-2a4 4 0 0 0 -4-4H6a4 4 0 0 0 -4 4v2 M9 3 a4 4 0 1 0 0 8 a4 4 0 1 0 0-8"
            + " M22 21v-2a4 4 0 0 0 -3-3.87 M16 3.13a4 4 0 0 1 0 7.75";

    /**
     * An outline made smaller and moved on its grid, as path data: every coordinate times `scale`, then moved by (dx, dy) - the
     * stroke, which the drawing sets and not the path, stays the grid's two units. What BuildingLook stands a size's bar under.
     * It reads what SVGPath reads: the absolute commands and the relative ones, an arc's two flags, numbers run together.
     */
    public static String placed(String path, double scale, double dx, double dy) {
        StringBuilder out = new StringBuilder();
        char command = 0;
        int at = 0, argument = 0;
        while (at < path.length()) {
            char c = path.charAt(at);
            if (c == ',' || Character.isWhitespace(c)) { at++; continue; }
            if (Character.isLetter(c)) { command = c; argument = 0; out.append(c); at++; continue; }
            boolean arc = command == 'a' || command == 'A';
            int of = arc ? argument % 7 : argument % 2;
            argument++;
            if (arc && (of == 3 || of == 4)) { out.append(' ').append(c); at++; continue; }        // a flag: one digit, whatever follows it
            int end = at + 1;
            boolean point = c == '.';
            while (end < path.length() && (Character.isDigit(path.charAt(end)) || path.charAt(end) == '.' && !point)) {
                if (path.charAt(end) == '.') point = true;
                end++;
            }
            double value = Double.parseDouble(path.substring(at, end));
            at = end;
            if (!arc || of != 2) value *= scale;                                                   // ...the arc's tilt is an angle
            if (Character.isUpperCase(command) && (!arc || of >= 5)) {                             // ...and a radius is a length, moved nowhere
                boolean down = command == 'V' || command != 'H' && (arc ? of == 6 : of == 1);
                value += down ? dy : dx;
            }
            out.append(' ').append(Math.round(value * 1000) / 1000.0);
        }
        return out.toString();
    }
}
