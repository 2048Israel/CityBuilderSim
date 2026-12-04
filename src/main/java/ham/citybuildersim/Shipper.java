package ham.citybuildersim;

/**
 * A party whose month of trade the freight bills: a sector, or the power plants' fuel (PFR1).
 *
 * WHY. The utility's coal and oil were drawn from the market with no buyer's row (Game.buyPowerFuel(): Markets.draw(fuel, null,
 * Trade.CITY, ...)), and the freight bills a month's cargo from the buyers' rows alone, so no haul was paid, carried or counted in the
 * fleet's need for them: the plants' coal from the city's own mine moved free, and the planner priced it at the mine (REV-PW1's low, left
 * by PW1-R). The haul reads this much of a party and no more, so the plants' fuel row (UtilitiesHandler.FuelRow) is billed in the same
 * haul, at the same shares, as a sector's cargo; a sector's figures are to the bit what they were.
 */
public interface Shipper {

    /** The key its figures and its fleet share are held under: a sector's key, or Trade.CITY for the plants' fuel. */
    String key();

    /** The units of a good it bought at home in the month, from a seller in the city. */
    double unitsBoughtLocal(Good g);

    /** The units of a good it landed from abroad in the month. */
    double unitsImported(Good g);

    /** The units of a good it shipped abroad in the month. */
    double unitsExported(Good g);

    /** Books a bill for a service a supplier did it, in the month's cost: what the freight charges the party. */
    void billForService(String supplier, String what, double amount);
}
