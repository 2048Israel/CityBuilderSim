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
 * THE STANDING SHARES are each read off a survey of what electricity is used
 * for, and none is guessed:
 *
 *   - A FACTORY's is MECS's (EIA, Manufacturing Energy Consumption Survey
 *     2022, Table 5.4, released August 2025): the electricity of "direct
 *     uses, total nonprocess" less onsite transportation - the facility's
 *     HVAC, lighting and other support - over the electricity whose use the
 *     survey names (boilers, process and nonprocess). The process uses -
 *     heat, refrigeration, machine drive, electrochemistry - follow the line.
 *   - A SHOP's, a kitchen's, an office's or a yard's is CBECS's (EIA,
 *     Commercial Buildings Energy Consumption Survey 2018, Table E5): heating,
 *     cooling, ventilation, lighting and refrigeration, which the building
 *     runs, over all but "other"; the water heating, the cooking, the office
 *     machines and the computers follow the people at work.
 *   - A MINE's is the DOE's (Mining Industry Energy Bandwidth Study, June
 *     2007, Exhibit 26): ventilation and dewatering, which a mine needs
 *     whether it digs or not, over the operations that run on electricity
 *     (those two, electric haulage, crushing, grinding and separations).
 *   - A FARM's is ACEEE's (On-Farm Energy Use Characterizations, IE052,
 *     March 2005, Table A-1): lighting over the lighting and motors it names.
 *
 * WHAT KEEPS ITS WHOLE DRAW (★): homes, and everything the city itself owns -
 * schools, clinics, stations, waterworks, ports, its power plants - as the
 * brief has it, with the Commercial Bank beside them; and the railway, the oil
 * wells and the forest crews, which no survey here splits. Their share is 1.
 */
public final class PowerDraw {

    private PowerDraw() { }

    /** The standing share of a food plant's electricity: MECS 2022 Table 5.4, NAICS 311, 49 of the 291 TBtu whose use is named (.168). */
    public static final double FOOD = 49.0 / 291;

    /** The standing share of a sawmill's, a panel, pulp, paper or pellet mill's: MECS 2022 Table 5.4, NAICS 321 and 322, 55 of 404 TBtu (.136). */
    public static final double WOOD_AND_PAPER = 55.0 / 404;

    /** The standing share of a refinery's: MECS 2022 Table 5.4, NAICS 324110, petroleum refineries (.054). */
    public static final double REFINERY = .054;

    /** The standing share of a cement plant's or a lime kiln's: MECS 2022 Table 5.4, NAICS 327310, 2 of 44 TBtu (.045). */
    public static final double CEMENT = 2.0 / 44;

    /** The standing share of a building materials plant's: MECS 2022 Table 5.4, NAICS 327, nonmetallic minerals, 34 of 211 TBtu (.161). */
    public static final double BUILDING_MATERIALS = 34.0 / 211;

    /** The standing share of an iron or steel works': MECS 2022 Table 5.4, NAICS 331110, 22 of 200 TBtu (.110). */
    public static final double IRON_AND_STEEL = 22.0 / 200;

    /** The standing share of a copper works': MECS 2022 Table 5.4, NAICS 3314, nonferrous metals but aluminium, 4 of 34 TBtu (.118). */
    public static final double COPPER_WORKS = 4.0 / 34;

    /** The standing share of a fabricator's or a machine works': MECS 2022 Table 5.4, NAICS 332 and 333, 67 of 211 TBtu (.318). */
    public static final double METAL_GOODS = 67.0 / 211;

    /** The standing share of a vehicle works': MECS 2022 Table 5.4, NAICS 336, transport equipment, 58 of 157 TBtu (.369). */
    public static final double VEHICLES = 58.0 / 157;

    /** The standing share of an office's: CBECS 2018 Table E5, office buildings, 143 of the 175 TBtu whose use is named (.817). */
    public static final double OFFICE = 143.0 / 175;

    /** The standing share of a shop's: CBECS 2018 Table E5, mercantile buildings, 129 of 146 TBtu (.884). */
    public static final double SHOP = 129.0 / 146;

    /** The standing share of a restaurant's: CBECS 2018 Table E5, food service buildings, 38 of 51 TBtu (.745). */
    public static final double KITCHEN = 38.0 / 51;

    /** The standing share of a builders' yard's or a truck depot's: CBECS 2018 Table E5, service buildings (the vehicle garages' class), 30 of 32 TBtu (.938). */
    public static final double YARD = 30.0 / 32;

    /** The standing share of a coal mine's: the DOE's mining study (2007) Exhibit 26, ventilation 97.3 of the 360.8 TBtu of coal mining's electric operations (.270). */
    public static final double COAL_MINE = 97.3 / 360.8;

    /** The standing share of a metal mine's and its mill's: the DOE's mining study (2007) Exhibit 26, ventilation 24.3 and dewatering 3.1 of the 355.5 TBtu of metal mining's electric operations (.077). */
    public static final double METAL_MINE = 27.4 / 355.5;

    /** The standing share of a quarry's: the DOE's mining study (2007) Exhibit 26, dewatering 24.6 of the 73.5 TBtu of mineral mining's electric operations (.335). */
    public static final double QUARRY = 24.6 / 73.5;

    /** The standing share of a farm's: ACEEE IE052 (2005) Table A-1, lighting 3 of the 12 TBtu of farm electricity whose use is named (.25; its Florida and Wisconsin tables, A-3 and A-7, read .251 and .264). */
    public static final double FARM = 3.0 / 12;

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

    /** The share of its whole draw a building draws at an activity: the standing share and the rest in proportion; exactly 1 at full, and at any activity for a building that keeps its whole draw. */
    public static double factor(BuildingsTemplate t, double activity) {
        double a = activity(activity);
        if (a >= 1) return 1;
        double standing = standing(t);
        return standing >= 1 ? 1 : standing + (1 - standing) * a;
    }
}
