package ham.citybuildersim;

import java.util.Map;

/**
 * The power a building draws when it runs short of full (PL1, 2026-11-30): a
 * standing share of its draw that is there whatever it makes, and the rest in
 * proportion to its activity.
 *
 * WHY: every building drew its whole nameplate every month. A works with no
 * hands, or with no inputs ordered, asked the grid for what it draws flat
 * out, was billed for it, and the city built plants to serve it. A real
 * plant's motors, furnaces and cells stop with its line, and its heating,
 * cooling, ventilation and lighting do not.
 *
 * THE STANDING SHARES are each a share of ELECTRICITY, read off a survey of
 * what it is used for, over the part of it the survey put to a use:
 *
 *   - A FACTORY's is MECS's (EIA, Manufacturing Energy Consumption Survey
 *     2022, Table 5.4, released August 2025), its net demand for electricity:
 *     "direct uses, total nonprocess" less onsite transportation - the
 *     facility's HVAC, lighting and other support - over all whose end use
 *     was reported (boilers, process and nonprocess: 93 % or more of each
 *     industry's). The process uses - heat, refrigeration, machine drive,
 *     electrochemistry - follow the line.
 *   - A SHOP's, a kitchen's, an office's or a yard's is CBECS's (EIA,
 *     Commercial Buildings Energy Consumption Survey 2018, Table E5,
 *     electricity): heating, cooling, ventilation, lighting and
 *     refrigeration, which the building runs, over the uses the survey names;
 *     its "other" - a class of no one use, 13 to 29 % of each - is in
 *     neither. The water heating, the cooking, the office machines and the
 *     computers follow the people at work.
 *   - A MINE's is the DOE's (Mining Industry Energy Bandwidth Study, June
 *     2007, Exhibit 26): ventilation and dewatering, which a mine needs
 *     whether it digs or not, over the lines the study runs on electricity
 *     alone (those two, electric haulage, crushing, grinding and separations;
 *     its generation losses are in every one alike). Drilling, blasting and
 *     digging, part on diesel, and the ancillary operations, whose fuel it
 *     does not say, are in neither.
 *   - A FARM's is an ESTIMATE: no survey found puts a nation's farm
 *     electricity to its uses (ACEEE's IE052, 2005, Table A-1, leaves 136 of
 *     its 153 TBtu in no class). It is the dairy farms' of NYSERDA's Dairy
 *     Farm Energy Audit Summary (DLtech, July 2003, Table 2: 32 farms, every
 *     kWh put to a use), their lighting and ventilation, stood for the rest:
 *     a livestock barn's is its like, a greenhouse's climate is more, a grain
 *     farm's drying and handling less.
 *
 * WHAT KEEPS ITS WHOLE DRAW (★): homes, and everything the city itself owns -
 * schools, clinics, stations, waterworks, ports, its power plants - as the
 * brief has it, with the Commercial Bank beside them; and the railway, the oil
 * wells and the forest crews, which no survey here splits. Their share is 1.
 */
public final class PowerDraw {

    private PowerDraw() { }

    /** The standing share of a food plant's electricity: MECS 2022 Table 5.4, NAICS 311, 49 of the 291 TBtu of electricity put to a use, of 296 (.168). */
    public static final double FOOD = 49.0 / 291;

    /** The standing share of a sawmill's, a panel, pulp, paper or pellet mill's: MECS 2022 Table 5.4, NAICS 321 and 322, 55 of the 404 TBtu of electricity put to a use, of 406 (.136). */
    public static final double WOOD_AND_PAPER = 55.0 / 404;

    /** The standing share of a refinery's: MECS 2022 Table 5.4, NAICS 324110, petroleum refineries, 12 of 224 TBtu of electricity, all of it put to a use (.054). */
    public static final double REFINERY = 12.0 / 224;

    /** The standing share of a cement plant's or a lime kiln's: MECS 2022 Table 5.4, NAICS 327310, 2 of 44 TBtu of electricity, all of it put to a use (.045). */
    public static final double CEMENT = 2.0 / 44;

    /** The standing share of a building materials plant's: MECS 2022 Table 5.4, NAICS 327, nonmetallic minerals, 34 of the 211 TBtu of electricity put to a use, of 213 (.161). */
    public static final double BUILDING_MATERIALS = 34.0 / 211;

    /** The standing share of an iron or steel works': MECS 2022 Table 5.4, NAICS 331110, 22 of 200 TBtu of electricity, all of it put to a use (.110). */
    public static final double IRON_AND_STEEL = 22.0 / 200;

    /** The standing share of a copper works': MECS 2022 Table 5.4, NAICS 3314, nonferrous metals but aluminium, 4 of the 34 TBtu of electricity put to a use (.118). */
    public static final double COPPER_WORKS = 4.0 / 34;

    /** The standing share of a fabricator's or a machine works': MECS 2022 Table 5.4, NAICS 332 and 333, 67 of the 211 TBtu of electricity put to a use, of 221 (.318). */
    public static final double METAL_GOODS = 67.0 / 211;

    /** The standing share of a vehicle works': MECS 2022 Table 5.4, NAICS 336, transport equipment, 58 of the 157 TBtu of electricity put to a use, of 162 (.369). */
    public static final double VEHICLES = 58.0 / 157;

    /** The standing share of an office's: CBECS 2018 Table E5, office buildings, 143 of the 175 billion kWh put to a named use, of 227 (.817). */
    public static final double OFFICE = 143.0 / 175;

    /** The standing share of a shop's: CBECS 2018 Table E5, mercantile buildings, 129 of the 146 billion kWh put to a named use, of 180 (.884). */
    public static final double SHOP = 129.0 / 146;

    /** The standing share of a restaurant's: CBECS 2018 Table E5, food service buildings, 38 of the 51 billion kWh put to a named use, of 61 (.745). */
    public static final double KITCHEN = 38.0 / 51;

    /** The standing share of a builders' yard's or a truck depot's: CBECS 2018 Table E5, service buildings (the vehicle garages' class), 30 of the 32 billion kWh put to a named use, of 45 (.938). */
    public static final double YARD = 30.0 / 32;

    /** The standing share of a coal mine's: the DOE's mining study (2007) Exhibit 26, ventilation 97.3 of the 360.8 TBtu of the lines coal mining runs on electricity alone (.270). */
    public static final double COAL_MINE = 97.3 / 360.8;

    /** The standing share of a metal mine's and its mill's: the DOE's mining study (2007) Exhibit 26, ventilation 24.3 and dewatering 3.1 of the 355.5 TBtu of the lines metal mining runs on electricity alone (.077). */
    public static final double METAL_MINE = 27.4 / 355.5;

    /** The standing share of a quarry's: the DOE's mining study (2007) Exhibit 26, dewatering 24.6 of the 73.5 TBtu of the lines mineral mining runs on electricity alone (.335). */
    public static final double QUARRY = 24.6 / 73.5;

    /** The standing share of a farm's, an estimate (above): NYSERDA's Dairy Farm Energy Audit Summary (2003) Table 2, 32 New York dairy farms, lighting 794,607 and ventilation 729,011 of their 3,361,255 kWh, all of it put to a use (.453), stood for every farm. */
    public static final double FARM = 1_523_618.0 / 3_361_255;

    /** The share of a draw no survey here splits - a home, a city building, the railway, a well - which is there whatever it does: all of it. */
    public static final double WHOLE = 1;

    /** The standing share by the owning sector's key; a sector that is not here keeps its whole draw. */
    private static final Map<String, Double> BY_SECTOR = Map.ofEntries(
            Map.entry(Sectors.INDUSTRY, FOOD), Map.entry(Sectors.FOOD_PROCESSING, FOOD),
            Map.entry(Sectors.WOOD_PRODUCTS, WOOD_AND_PAPER), Map.entry(Sectors.REFINING, REFINERY),
            Map.entry(Sectors.CEMENT_CONCRETE, CEMENT), Map.entry(Sectors.MATERIALS, BUILDING_MATERIALS),
            Map.entry(Sectors.HEAVY_INDUSTRY, IRON_AND_STEEL), Map.entry(Sectors.COPPER_REFINING, COPPER_WORKS),
            Map.entry(Sectors.MANUFACTURING, METAL_GOODS), Map.entry(Sectors.AUTOMOTIVE, VEHICLES),
            Map.entry(Sectors.BUSINESS_SERVICES, OFFICE), Map.entry(Sectors.RETAIL, SHOP),
            Map.entry(Sectors.LUXURY_RETAIL, SHOP), Map.entry(Sectors.RESTAURANTS, KITCHEN),
            Map.entry(Sectors.CONSTRUCTION, YARD), Map.entry(Sectors.COAL_MINING, COAL_MINE),
            Map.entry(Sectors.MINING, METAL_MINE), Map.entry(Sectors.COPPER_MINING, METAL_MINE),
            Map.entry(Sectors.GOLD_MINING, METAL_MINE), Map.entry(Sectors.QUARRYING, QUARRY),
            Map.entry(Sectors.AGRICULTURE, FARM));

    /** The share of a building's draw that does not follow what it does: its owner's industry's (above), a truck depot's the yard's, and WHOLE for a home, a city building, the bank and the railway. */
    public static double standing(BuildingsTemplate t) {
        if (t == null || !t.isOwnedBySector()) return WHOLE;
        if (t.getCategory() == BuildingType.HAULAGE) return YARD;
        return BY_SECTOR.getOrDefault(t.getSector(), WHOLE);
    }

    /** An activity as the draw reads it: 0 to 1, and one that is not a number the whole of it. */
    public static double activity(double a) {
        return Double.isNaN(a) ? 1 : Math.max(0, Math.min(1, a));
    }

    /** Every building's draw whole whatever its activity, for a harness whose law is not the draw's (PowerWiresCheck 2); false in every game. */
    static boolean wholeForTest;

    /** The share of its whole draw a building draws at an activity: the standing share and the rest in proportion; exactly 1 at full, and at any activity for a building that keeps its whole draw. */
    public static double factor(BuildingsTemplate t, double activity) {
        double a = activity(activity);
        if (a >= 1 || wholeForTest) return 1;
        double standing = standing(t);
        return standing >= 1 ? 1 : standing + (1 - standing) * a;
    }
}
