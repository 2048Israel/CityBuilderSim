# Shipper.java - 28 lines · 5 methods · 0 constants · model

`ham/citybuildersim/Shipper.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> A party whose month of trade the freight bills: a sector, or the power plants' fuel (PFR1).
> 
> WHY. The utility's coal and oil were drawn from the market with no buyer's row (Game.buyPowerFuel(): Markets.draw(fuel, null,
> Trade.CITY, ...)), and the freight bills a month's cargo from the buyers' rows alone, so no haul was paid, carried or counted in the
> fleet's need for them: the plants' coal from the city's own mine moved free, and the planner priced it at the mine (REV-PW1's low, left
> by PW1-R). The haul reads this much of a party and no more, so the plants' fuel row (UtilitiesHandler.FuelRow) is billed in the same
> haul, at the same shares, as a sector's cargo; a sector's figures are to the bit what they were.

**Uses:** [Good](Good.md) (3)

**Used by (10):** [Freight](Freight.md), [FreightView](FreightView.md), [FreightViewCheck](FreightViewCheck.md), [Haulage](Haulage.md), [HomeRailCheck](HomeRailCheck.md), [PlantFreightCheck](PlantFreightCheck.md), [PortDivision](PortDivision.md), [Sector](Sector.md), [SectorScreen](SectorScreen.md), [UtilitiesHandler](UtilitiesHandler.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 12 | 17 | **type** `public interface Shipper` | A party whose month of trade the freight bills: a sector, or the power plants' fuel (PFR1). |
| 15 | 1 | `String key()` | The key its figures and its fleet share are held under: a sector's key, or Trade.CITY for the plants' fuel. |
| 18 | 1 | `double unitsBoughtLocal(Good g)` | The units of a good it bought at home in the month, from a seller in the city. |
| 21 | 1 | `double unitsImported(Good g)` | The units of a good it landed from abroad in the month. |
| 24 | 1 | `double unitsExported(Good g)` | The units of a good it shipped abroad in the month. |
| 27 | 1 | `void billForService(String supplier, String what, double amount)` | Books a bill for a service a supplier did it, in the month's cost: what the freight charges the party. |

