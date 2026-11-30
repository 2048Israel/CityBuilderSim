package ham.citybuildersim.ui;

import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.BuildCard;
import ham.citybuildersim.BuildingsTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a building looks like wherever it is named: its icon and its colour, asked in one place.
 *
 * WHY THIS EXISTS
 *
 * Every kind on Build was the same tall card of words: 174 of them told apart by their names alone, an icon only for the
 * fourteen categories and the sixteen goods, and one colour for the lot. Jerus's UX1 asked for "an icon and colour per
 * building". Build (UX7), the map's card (UX5) and Construction each need the same answer, so it is here and not in any of
 * them: ask of(building), and draw its icon with Pieces.icon in its colour.
 *
 * THE ICON
 *
 * An object per kind: the thing the building works with or looks like, on Icons' grid. A kind that is another at a different
 * size wears the other's outline over a bar, a short one under the smaller and a long one under the larger, so two sizes of
 * a vessel read as one thing in two sizes and not as two things. A group has a base glyph besides, its best known member's.
 *
 * THE COLOUR
 *
 * A hue per family and a shade per kind. The families are UX1's five of Industry's groups, the city's own five categories
 * (the people area's teal, as their screens) and the market's other eight (the business area's violet); a kind takes one of
 * its family's five steps by its place in its group, darkest first, and a kind alone in its group the middle one, which is
 * the family's own colour. Palette holds the steps and what they promise. Two groups of one family share steps, and two
 * kinds of a long group one step; the icon is what tells them apart then, and no two kinds share an icon.
 *
 * A BUILDING ADDED LATER, with no line in the table, gets its group's base glyph and its family's colour: it draws, and looks
 * like its group. BuildingDataCheck reds once two kinds of a group share both, which is when the line is owed. The table is by
 * id, which is permanent; the groups are by the heading BuildCard compares a building under.
 */
public final class BuildingLook {

    private BuildingLook() { }

    /* =====================================================================
       THE FAMILIES
       ===================================================================== */

    /** A family of groups and the five steps of its hue: UX1's five of Industry's (which UX7 folds by), the city's own, and the market's other eight. */
    public enum Family {
        FOOD("Food", Palette.FOOD_STEPS, "Food mills", "Food processing"),
        METALS("Metals", Palette.METAL_STEPS, "Iron Mining", "Iron & Steel", "Copper", "Gold Mining"),
        MAKING("Making", Palette.MAKING_STEPS, "Fabrication & machinery"),
        MATERIALS("Materials", Palette.MATERIAL_STEPS, "Stone", "Cement", "Wood", "Building materials", "Builders"),
        ENERGY("Energy", Palette.ENERGY_STEPS, "Coal", "Oil", "Oil platforms", "Oil pipelines", "Refining", "Oil storage"),
        CITY("The city's job", Palette.PEOPLE_STEPS),
        MARKET("The market's", Palette.BUSINESS_STEPS);

        private final String label;
        private final String[] steps;
        private final List<String> groups;

        Family(String label, String[] steps, String... groups) {
            this.label = label;
            this.steps = steps;
            this.groups = List.of(groups);
        }

        /** The family's name, as a heading would say it. */
        public String label() { return label; }

        /** The family's own colour: its middle step. */
        public String colour() { return steps[steps.length / 2]; }

        /** The family's five steps, darkest first. */
        public List<String> steps() { return List.of(steps); }

        /** The groups of an Industry family, by BuildCard's headings; none for CITY and MARKET, which the category tells. */
        public List<String> groups() { return groups; }

        /** The shade of a group's kind, by its place among its `of` kinds: the steps shared out over them, darkest first, and the family's own for one alone. */
        String shade(int place, int of) {
            return of <= 1 ? colour() : steps[(int) Math.round((double) place * (steps.length - 1) / (of - 1))];
        }
    }

    /** The family of a building: its group's among Industry's five, else whether its category is one the city builds. */
    public static Family family(BuildingsTemplate t) {
        Family named = family(BuildCard.group(t));
        if (named != null) return named;
        BuildAdvice.Category c = BuildAdvice.categoryOf(t);
        return c != null && c.cityBuilds() ? Family.CITY : Family.MARKET;
    }

    /** The Industry family a group is in, by BuildCard's heading; null for a group that is none of theirs. */
    public static Family family(String group) {
        for (Family f : Family.values()) if (f.groups.contains(group)) return f;
        return null;
    }

    /* =====================================================================
       THE LOOK
       ===================================================================== */

    /** A building's icon (path data for Pieces.icon) and its colour. */
    public record Look(String icon, String colour) { }

    /** What a building looks like; its group's base glyph in its family's colour when the table has no line for it. */
    public static Look of(BuildingsTemplate t) {
        Family family = family(t);
        Kind k = KINDS.get(t.getId());
        return k == null ? new Look(groupIcon(t), family.colour()) : new Look(k.icon, family.shade(k.place, k.of));
    }

    /** A building's icon. */
    public static String icon(BuildingsTemplate t) { return of(t).icon(); }

    /** A building's colour. */
    public static String colour(BuildingsTemplate t) { return of(t).colour(); }

    /** The base glyph of a building's group; its category's icon for a group the table has no line for (a new school's, whose level is its group). */
    public static String groupIcon(BuildingsTemplate t) {
        Line line = LINES.get(BuildCard.group(t));
        if (line != null) return line.base;
        BuildAdvice.Category c = BuildAdvice.categoryOf(t);
        return c == null ? Icons.OVERVIEW : Icons.ofCategory(c.name());
    }

    /** Every id the table has an icon for, and the heading of its line, in the table's order. */
    public static Map<Integer, String> listed() {
        Map<Integer, String> out = new LinkedHashMap<>();
        for (Line line : TABLE) for (Kind k : line.kinds) out.put(k.id, line.group);
        return out;
    }

    /** Every group the table has a base glyph for, and the glyph, in its order. */
    public static Map<String, String> bases() {
        Map<String, String> out = new LinkedHashMap<>();
        for (Line line : TABLE) out.put(line.group, line.base);
        return out;
    }

    /* =====================================================================
       THE TABLE

       A line per group: its heading, its base glyph, then its kinds from the
       smallest or the earliest to the largest or the latest, which is the
       order their shades run in. A new building is one more entry: its id and
       an outline no other kind wears, or another kind's at a size. The nine
       schools are one line, each its own group to BuildCard, so that their
       shades climb with the schooling.
       ===================================================================== */

    /** The bar under a kind that is the smaller of its sizes, on the grid's last line. */
    private static final String SHORT_BAR = " M10 22h4";

    /** The bar under a kind that is the larger. */
    private static final String LONG_BAR = " M3 22h18";

    /** What an outline over a size's bar is drawn at, of the grid. */
    private static final double SIZED = .8;

    /** How far right such an outline stands, so it is centred over the bar. */
    private static final double SIZED_RIGHT = 2.4;

    /** How far down it stands: a little up, so it clears the bar. */
    private static final double SIZED_DOWN = -.4;

    /** A kind in the table: its id, its icon, and its place among its line's. */
    private static final class Kind {
        final int id;
        final String icon;
        int place, of;

        Kind(int id, String icon) {
            this.id = id;
            this.icon = icon;
        }
    }

    /** A line of the table: a group, its base glyph and its kinds. */
    private static final class Line {
        final String group, base;
        final Kind[] kinds;

        Line(String group, String base, Kind[] kinds) {
            this.group = group;
            this.base = base;
            this.kinds = kinds;
        }
    }

    private static Line group(String heading, String base, Kind... kinds) { return new Line(heading, base, kinds); }

    private static Kind plain(int id, String outline) { return new Kind(id, outline); }

    private static Kind small(int id, String outline) { return new Kind(id, sized(outline, SHORT_BAR)); }

    private static Kind large(int id, String outline) { return new Kind(id, sized(outline, LONG_BAR)); }

    private static String sized(String outline, String bar) {
        return Icons.placed(outline, SIZED, SIZED_RIGHT, SIZED_DOWN) + bar;
    }

    /** The table. */
    private static final Line[] TABLE = {

        /* ----- the city's own ----- */

        group("Power", Icons.UTILITIES, plain(172, Icons.BOILER_HOUSE), plain(9, Icons.COOLING_TOWER), plain(167, Icons.OIL_STATION),
                plain(168, Icons.GENERATOR), plain(169, Icons.TURBINE), plain(170, Icons.LEAF), plain(144, Icons.DAM), plain(41, Icons.WIND_TURBINE),
                plain(171, Icons.SOLAR_PANEL)),
        group("Power grid", Icons.PYLON, plain(173, Icons.POWER_POLE), plain(155, Icons.PYLON)),
        group("Water", Icons.DROP, plain(10, Icons.DROP), plain(73, Icons.SEA_WATER)),
        group("Streets", Icons.ROADS, plain(29, Icons.GRAVEL), plain(13, Icons.ROADS)),
        group("Through traffic", Icons.FLYOVER, plain(30, Icons.FLYOVER)),
        group("Transit", Icons.BUS, plain(59, Icons.BUS), plain(60, Icons.TRAM), plain(61, Icons.METRO)),
        group("Bridges", Icons.BRIDGE, plain(147, Icons.ARCH_BRIDGE), plain(146, Icons.TRUSS_BRIDGE), plain(145, Icons.BRIDGE)),
        group("Ports", Icons.ANCHOR, plain(97, Icons.ANCHOR), plain(142, Icons.HEAP), plain(95, Icons.SHIPLOADER), plain(96, Icons.CONTAINER),
                plain(94, Icons.TANKER)),
        group("Reserve", Icons.BARREL, plain(93, Icons.BARREL)),
        group("General care", Icons.HEALTH, plain(18, Icons.STETHOSCOPE), plain(19, Icons.HEART_PULSE), plain(20, Icons.HOSPITAL),
                large(21, Icons.HOSPITAL)),
        group("Childcare", Icons.CHILD, small(15, Icons.CHILD), plain(16, Icons.CHILD), large(17, Icons.CHILD)),
        group("Senior care", Icons.CANE, plain(22, Icons.HOUSE_HEART), plain(23, Icons.ARMCHAIR), plain(24, Icons.BED), plain(25, Icons.WHEELCHAIR)),
        group("Death care", Icons.DEATH, plain(26, Icons.URN), plain(27, Icons.DEATH), large(28, Icons.DEATH)),
        group("Schools", Icons.EDUCATION, plain(31, Icons.APPLE), plain(32, Icons.BACKPACK), plain(33, Icons.SCHOOLHOUSE), plain(34, Icons.BOOKS),
                plain(35, Icons.EDUCATION), plain(36, Icons.CAP_CROSS), plain(37, Icons.GAVEL), plain(38, Icons.BRIEFCASE), plain(39, Icons.ATOM)),
        group("Police", Icons.SAFETY, plain(42, Icons.SAFETY), large(43, Icons.SAFETY)),
        group("Cells", Icons.CELL, plain(44, Icons.CELL), large(45, Icons.CELL)),

        /* ----- the market's other eight ----- */

        group("Homes", Icons.HOMES, small(156, Icons.HOMES), plain(0, Icons.HOMES), plain(157, Icons.HOUSE_WING), plain(158, Icons.HOUSE_TWO),
                plain(159, Icons.TERRACE), plain(160, Icons.WALK_UP), plain(6, Icons.LOW_RISE), plain(1, Icons.STUDIOS), plain(161, Icons.MID_RISE),
                plain(163, Icons.TWO_WINGS), plain(162, Icons.TOWER_PODIUM), plain(164, Icons.HIGH_RISE), plain(166, Icons.GEM_TOWER),
                plain(165, Icons.SPIRE)),
        group("Groceries", Icons.SHOPS, plain(2, Icons.SHOPS), plain(5, Icons.BASKET)),
        group("Filling stations", Icons.FUEL_PUMP, plain(91, Icons.FUEL_PUMP)),
        group("The bank's branches", Icons.BANK, plain(40, Icons.BANK)),
        group("Offices", Icons.OFFICES, plain(46, Icons.HEADSET), plain(47, Icons.FILES), plain(48, Icons.COMPASS), plain(148, Icons.FLASK),
                plain(149, Icons.MICROSCOPE), plain(150, Icons.COLUMNS), plain(151, Icons.SCALES)),
        group("Farms", Icons.FARMS, plain(52, Icons.TRACTOR), plain(53, Icons.FARMS), plain(54, Icons.GREENHOUSE), plain(55, Icons.COW)),
        group("Rail", Icons.RAIL, plain(62, Icons.SIDING), plain(141, Icons.WAREHOUSE), plain(63, Icons.TRACK), plain(64, Icons.RAIL)),
        group("Haulage", Icons.LORRY, plain(139, Icons.LORRY)),
        group("Vehicles", Icons.VEHICLES, plain(65, Icons.VEHICLES), plain(66, Icons.ROBOT_ARM), plain(67, Icons.VAN), large(140, Icons.LORRY),
                plain(68, Icons.LOCOMOTIVE)),
        group("Luxury shops", Icons.LUXURY, plain(69, Icons.SHIRT), plain(70, Icons.BAG)),
        group("Restaurants", Icons.FOOD, plain(71, Icons.CUP), plain(72, Icons.FOOD)),

        /* ----- industry: food ----- */

        group("Food mills", Icons.MILL, plain(7, Icons.CROISSANT), plain(3, Icons.MILL)),
        group("Food processing", Icons.CAN, plain(56, Icons.HAM), plain(57, Icons.CAN), plain(58, Icons.BOTTLE)),

        /* ----- industry: metals ----- */

        group("Iron Mining", Icons.ORE, plain(14, Icons.ORE), plain(108, Icons.PIT), plain(109, Icons.MAGNET), large(110, Icons.MAGNET)),
        group("Gold Mining", Icons.GOLD_BARS, plain(152, Icons.GOLD_BARS)),
        group("Iron & Steel", Icons.INGOT, plain(101, Icons.RECYCLE), plain(103, Icons.COKE_OVENS), plain(102, Icons.PELLETS),
                small(104, Icons.BLAST_FURNACE), plain(105, Icons.BLAST_FURNACE), plain(106, Icons.CONVERTER), plain(11, Icons.ARC_FURNACE),
                plain(12, Icons.INGOT), large(107, Icons.INGOT), plain(154, Icons.HYDROGEN)),
        group("Copper", Icons.PICKAXE, plain(121, Icons.PICKAXE), large(122, Icons.PICKAXE), plain(123, Icons.FLASK_ROUND),
                plain(153, Icons.TEST_TUBES), plain(124, Icons.LADLE), plain(125, Icons.PLATING_BATH), plain(126, Icons.REMELT),
                plain(127, Icons.ROLLS)),

        /* ----- industry: making ----- */

        group("Fabrication & machinery", Icons.GEAR, plain(49, Icons.WRENCH), plain(51, Icons.GIRDER), plain(50, Icons.GEAR), plain(128, Icons.CABLE)),

        /* ----- industry: materials ----- */

        group("Stone", Icons.STONE, plain(115, Icons.STONE), large(116, Icons.STONE), plain(117, Icons.CUBE)),
        group("Cement", Icons.ROTARY_KILN, plain(120, Icons.SHAFT_KILN), plain(118, Icons.ROTARY_KILN), large(119, Icons.ROTARY_KILN)),
        group("Wood", Icons.TREES, plain(129, Icons.AXE), plain(130, Icons.LOGS), plain(132, Icons.TREE), plain(131, Icons.TREES),
                plain(133, Icons.SAW_BLADE), large(134, Icons.SAW_BLADE), plain(135, Icons.SHEETS), plain(136, Icons.VAT), plain(137, Icons.SCROLL),
                plain(138, Icons.WOOD_PELLETS)),
        group("Building materials", Icons.BRICKS, plain(8, Icons.BRICKS)),
        group("Builders", Icons.CRANE, plain(143, Icons.HAMMER), plain(4, Icons.CRANE)),

        /* ----- industry: energy ----- */

        group("Coal", Icons.MINE_CART, plain(111, Icons.MINE_CART), large(112, Icons.MINE_CART), plain(113, Icons.HEADFRAME), plain(114, Icons.HOPPER)),
        group("Oil", Icons.WELL, plain(74, Icons.WELL), plain(99, Icons.DERRICK)),
        group("Oil platforms", Icons.PLATFORM, plain(98, Icons.PLATFORM)),
        group("Oil pipelines", Icons.PIPELINE, plain(100, Icons.PIPELINE)),
        group("Refining", Icons.VESSEL, plain(75, Icons.REFINERY), plain(76, Icons.VESSEL), small(77, Icons.FIRED_HEATER),
                plain(78, Icons.FIRED_HEATER), small(79, Icons.TWIN_VESSELS), plain(80, Icons.TWIN_VESSELS), small(81, Icons.H_VESSEL),
                plain(82, Icons.H_VESSEL), small(83, Icons.DRUM), plain(84, Icons.DRUM), small(85, Icons.COKE_DRUMS), plain(86, Icons.COKE_DRUMS),
                small(87, Icons.OIL_CAN), plain(88, Icons.OIL_CAN), small(89, Icons.ROLLER), plain(90, Icons.ROLLER)),
        group("Oil storage", Icons.TANK, plain(92, Icons.TANK))
    };

    /** The table's lines by group. */
    private static final Map<String, Line> LINES = new LinkedHashMap<>();

    /** The table's kinds by id. */
    private static final Map<Integer, Kind> KINDS = new LinkedHashMap<>();

    static {
        for (Line line : TABLE) {
            if (LINES.put(line.group, line) != null) throw new IllegalStateException("the group " + line.group + " is in the table twice");
            for (int i = 0; i < line.kinds.length; i++) {
                Kind k = line.kinds[i];
                k.place = i;
                k.of = line.kinds.length;
                if (KINDS.put(k.id, k) != null) throw new IllegalStateException("building " + k.id + " is in the table twice");
            }
        }
    }
}
