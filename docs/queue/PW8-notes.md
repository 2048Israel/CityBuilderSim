# PW8 - the homes pay for their power (2026-12-08)

The brief is PW8's row in `QUEUE.md` and `docs/studies/spec-electricity.md` (Q4, Jerus: "yes, its own batch";
the batches' table, "Who pays", "The homes are drawn light", the history table), with PW1's notes 0-1 and HL1's.
A model batch on money: Opus, Sonnet slices for the code. The brief says it moves the playtest from month 1; the probe (3)
finds the 1900 playtest the same (its spending and households to the cent, five years sampled) until its grid outgrows the free 10,000 kW (1959); a city priced from its
first month (HomePowerCheck's town) moves from it.

## 0. The brief's account against the source

The brief (spec 1.3 and 2.7, written 2026-11-02) says the homes are not charged. That was true then; it is not on
main (71ac6f5a5, 0.9.301). Since RES3 every RESIDENTIAL template belongs to Real Estate (all 14 in
`buildings.json`), so `BuildingsTemplate.isBilledForUtilities()` is true for every home and
`EconomyManager.setElectricityConsumption()` puts every home's draw, let, vacant or owner-held, on Real Estate's
statement at the commerce price (`Sector.electricityCostOf`). Real Estate gets it back two ways:
- tenants, through the rent's carry (`EconomyManager.housingCarryParts`, `power = t.getElectricityConsumption() *
  getPowerPriceFor(t)`), which `HousingMarket` uses as the floor of a full class's target and of an unbuilt class's
  quote (a standing class's ask is the yield on its capital, so most of it the landlord simply bears);
- HO1 owners, at cost, through `HomeMarket.unitCharges` (`ownerCost` and a common home's `baseFee` carry
  `p.power()`), paid in `HouseholdBalance.payOwnerBills` to `RealEstate.homeCostsRecovered`.
`ServicesManager.setHomesDraw` (the unbilled homes) is 0 in every city, and `HomeFuel`'s header ("WHY NO POWER
BILL") and the template's javadoc ("Tenants pay no separate household utility invoice") say the rest.

So what is missing is not the money but the bill: the households have no power line, the landlord pays the
tenants' power out of a gross yield struck utilities-excluded, owners pay it to Real Estate rather than the utility,
and a home lit by lamp oil (HomeFuel's lampShare, 0.96 of the homes in a 1900 city) pays for the grid through its
rent beside its lamp oil. **Built to that cause** (below), not to "homes are not charged".

## 1. The design

- **One measure** (`HomePower`, new): the kW the households' homes draw, cell by cell: each lease
  (`HousingMarket.leases()`, its cell up to the `#`) at its count, each home a household holds and lives in
  (`Household.homes`, not a lost one) at its number, times the home's draw: its building's draw as Real Estate's
  books have it (`Sector.powerBought(t)`, the settled activity) times the dwelling's share of the building
  (`costWeight / recipe.costWeight()`, as `HomeMarket` splits a building). Pure: the month's end and a load measure
  the same.
- **Real Estate pays the rest** (`EconomyManager.setElectricityConsumption`): its kW less the households' homes'
  (never under 0): the vacant doors, the estates' and the leavers' homes, and its other buildings.
- **Struck beside the statements** (the month's end, after `finalEconUpdate`, when the kW and the struck book are the
  ones the next statements strike at): each cell's bill = its kW x the electrified share (1 - lampShare) through
  `Sector.lowVoltageBill(kw)`, the one formula `getElectricityCost()` uses (kW x ratio x season x the commerce
  price), held to the next settlement and saved.
- **Paid at the settlement**, a fixed bill beside the parking (`HouseholdBalance`: per household the cell's bill over
  its count, in its fees; `getLastPowerBilled()`), its own line in the rows (`HouseholdAccounts.getRowPower`,
  `FeeParts.power`, `HouseholdFlow`).
- **The utility's income**: `setBilledRevenue(sector charges + households' power billed)`, so the utility's books and
  the treasury take it at the month's end, inside the same audit window; `MoneyAudit` `+ utilities HomePower`
  (DOMESTIC, from the households); what a household cannot fund is its Unfunded line, as every bill a seller books
  in full (HL1).
- **The landlord's and the owner's carry drop the power**: `CarryParts.total()` leaves `power` out (the rent's floor,
  the build hurdle, the lender's operating income); `ownerCost` and `baseFee` drop it; the GDS test's `heat` keeps it
  (a lender counts the heating).
- **Water stays Real Estate's**, as the city's and the bank's buildings stay as they are.

## 2. The calls (★), each taken as recommended

- ★ **Which wires a home pays: the commerce class, energy plus both wires.** A home is on the distribution grid, so it
  pays what commerce pays: the energy, transmission (1.885¢) and distribution (4.053¢), AEO2026 table 8, through
  `Sector.lowVoltageBill()`, the one formula `getElectricityCost()` uses. The real residential figure is higher: 17.30¢
  a kWh in 2025 against 13.63¢ for all classes (the study's history table, EIA), about 27% over, most of it the
  distribution grid's cost per meter on a home's smaller draw; table 8 does not split the residential class's own
  wires. No third class: the game's home pays the commercial price, about a fifth under the real residential one.
- ★ **Electrification over time: the game has the share, so a home on the lamp pays nothing.** `HomeFuel`'s lampShare
  (consumption.json's lamp row: the urban homes lit by kerosene, 0.96 in 1900 falling to 0 by 1961, in a city founded
  the 1900 way; 0 in a default-founded city) is the homes not on the grid. The bill is struck on the electrified share,
  `1 - lampShare`, so a home buys either lamp oil (HomeFuel) or power, never both. The draw is not touched: a lamp-lit
  home's draw is still served (the merit order) and, Real Estate no longer paying it, billed to nobody, which the
  queued HDY1 ends. The game's shares against the history table: 0.948 lamp-lit in 1900 (month 12 of the default
  playtest), 0.825 in 1909, 0.436 in 1919, 0.049 in 1939 (urban homes, the table's 8% in 1907 and 68% in 1930 being
  all US homes, farms with them).
- ★ **The homes' draw is billed as it is, and queued (HDY1).** It is unreal both ways. Today it is light per flat: a
  House draws 720 kWh a month (US mean about 860, EIA), a studio 72 and a low-rise flat 286 a dwelling (US apartments
  about 500-600). Before 1950 it is far too heavy: the default playtest's homes draw 360-520 kWh a household a month
  from 1900 to 1939 (the probe below), where a US residential customer used about 22 kWh a month in 1912 and 46 in
  1930 (264 and 547 kWh a year, Historical Statistics of the US, the residential customers' use). The draw moves the
  merit order, so it is not changed here: HDY1, the homes' draw by the year and the electrified share.
- ★ **The vacant doors stay the landlord's.** Real Estate is billed its homes' draw less the households' (floored at
  0): the vacant doors, the estates' and leavers' homes, and its other buildings, as a landlord pays a vacant unit's
  power.
- ★ **The rent's carry, the owner's costs and the parking's common cost drop the power; the lender's heat keeps it.**
  The tenant pays its own power now, so it is no part of what a home costs its landlord to hold (`CarryParts.total()`:
  the rent's floor, the build hurdle, the lender's operating income), nor of an owner's cost or a common home's fee
  paid to Real Estate, nor of the parking pool's share of the building (the households pay the building's whole draw
  by the dwellings' cost weights, the garage's with it). The landlord's yield, .058, is a market gross yield (Global
  Property Guide, Canada), struck on rents that mostly leave the tenant its own power: about three quarters of US
  renters pay some or all of their utilities themselves (Harvard JCHS on the 2011 AHS). The lender's GDS keeps the
  heat (`HomeMarket`'s `heat`): a lender counts the heating cost whoever is billed it, and since the fee no longer holds the
  power a common home's heat is its power as a house's is (it was 0, "inside its fee"; CMHC's GDS counts heating beside half
  the condo fee, `HomeLoan.FEE_IN_GDS`). The cash test adds nothing: a buyer's own power bill is in its fixed bills already
  (`afterFixed`, the essentials), the present home's standing for the next, as HomeMarketCheck has said of the heat.
- ★ **The money's path is the households' other bills'.** Struck at the month's end on the draw and the struck book the
  next statements strike at, paid at the next settlement as a fixed bill beside the parking, booked by the utility in
  full that same month (`setBilledRevenue`, the treasury's servicesNet, one audit window), `MoneyAudit` `+ utilities
  HomePower`; what a household cannot fund is its Unfunded line, as every bill a seller books in full (HL1, mended by
  HL2). A cell struck a bill and emptied before the settlement is billed nothing and booked nothing.
- ★ **consumption.json carries no power line**, so the bill replaces nothing: its only home rows are lampShare and
  coalShare, HomeFuel's lamp oil and coal, and the lamp share is the bill's complement.
- ★ **No format bump.** A save from before has no bills: the first month after its load bills the homes nothing, and
  Real Estate is not billed for them either. Incomplete, not wrong.
- ★ **The screen line** (HO5 shipped first, 0.9.302, merged): "Power for the home" on a household's statement and
  "Power for the homes" on a tier's, after the parking, through `HouseholdAccounts.feePartsFor().power()` and
  `getRowPower()`; the eighth fee part of the household flow (`HouseholdFlow.POWER`, the power-pole icon).

## 3. Measured

## 4. The checks

## 5. For the manual

## 6. Left
