# PW8 - the homes pay for their power (2026-12-08)

The brief is PW8's row in `QUEUE.md` and `docs/studies/spec-electricity.md` (Q4, Jerus: "yes, its own batch";
the batches' table, "Who pays", "The homes are drawn light", the history table), with PW1's notes 0-1 and HL1's.
A model batch on money: Opus, Sonnet slices for the code. It moves the playtest from month 1.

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

(filled as built)

## 3. Measured

## 4. The checks

## 5. For the manual

## 6. Left
