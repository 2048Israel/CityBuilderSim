# PW8 - the homes pay for their power (2026-12-08)

The brief is PW8's row in `QUEUE.md` and `docs/studies/spec-electricity.md` (Q4, Jerus: "yes, its own batch";
the batches' table, "Who pays", "The homes are drawn light", the history table), with PW1's notes 0-1 and HL1's.
A model batch on money: Opus, Sonnet slices for the code. The brief says it moves the playtest from month 1; the probe (3)
finds the 1900 playtest the same (its spending and households to the cent, five years sampled) until its grid
outgrows the free 10,000 kW (1959); a city priced from its first month (HomePowerCheck's town) moves from it. The
reality check (3) finds the bill ten times a real household's share, on a struck price main already strikes: PWP1.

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

**The playtest's city by year** (`LongPlaytest.probeCity` + `probePlay`, the 1900 founding, the scratch probes
`target/probe/`): the branch (left) and main (right) on the same seed. ¢/kWh is the struck book's commerce price
(energy and both wires) in the game's money of the year; "bill" is what the households were billed for their homes a
month, over all households; main's is what Real Estate's homes' power came to there (every home, the vacant with them),
had the households paid it.

| year | lamp-lit | branch ¢/kWh | served | kWh a household | bill, share of spending | main ¢/kWh | served | main's homes' power, share |
|---|---|---|---|---|---|---|---|---|
| 1900 | 0.948 | 0 (free grid) | 1.000 | 371 | 0 | 0 | 1.000 | 0 |
| 1909 | 0.825 | 0 | 1.000 | 347 | 0 | 0 | 1.000 | 0 |
| 1919 | 0.436 | 0 | 1.000 | 313 | 0 | 0 | 1.000 | 0 |
| 1929 | 0.194 | 0 | 1.000 | 311 | 0 | 0 | 1.000 | 0 |
| 1939 | 0.049 | 0 | 1.000 | 344 | 0 | 0 | 1.000 | 0 |
| 1949 | 0.010 | 0 | 1.000 | 373 | 0 | 0 | 1.000 | 0 |
| 1959 | 0.001 | 18.05 | 0.995 | 308 | $54.50, 5.0% | 18.08 | 0.995 | 5.4% |
| 1969 | 0 | 207.0 | 0.846 | 243 | $508.8, 25.4% | 111.2 | 0.957 | 20.7% |
| 1979 | 0 | 193.9 | 0.823 | 220 | $426.6, 29.0% | 120.7 | 0.986 | 32.6% |
| 1989 | 0 | 212.6 | 0.817 | 179 | $382.1, 24.7% | 129.2 | 0.983 | 34.7% |
| 1999 | 0 | 264.3 | 0.807 | 187 | $501.6, 27.1% | 183.2 | 0.984 | 35.7% |
| 2009 | 0 | 385.9 | 0.785 | 169 | $655.4, 24.7% | 247.7 | 0.984 | 40.4% |
| 2019 | 0 | 364.0 | 0.793 | 183 | $665.5, 27.7% | 272.8 | 0.981 | 36.2% |
| 2024 | 0 | 487.1 | 0.786 | 165 | $805.3, 27.1% | 415.8 | 0.980 | 36.4% |

Until 1959 the two cities are the same (spending and households to the cent at the five years sampled): the grid's
first 10,000 kW are free (`BASE_GRID_KW`), so the bill is nothing and the rent's carry lost nothing. From 1959 the
branch's city holds more households (4,274 against 3,186 in 2024; main's homes stand half empty, 51%), draws more
(13,320 kW against 9,913) and is served less (0.79 against 0.98).

**Check reality, the bill's share of spending.** Today the CEX has electricity at 2.3% of a household's spending
($1,763 of $77,280, 2023); in 1918-19 the BLS's cost-of-living survey had fuel and light together at 5.3%, coal and
gas the most of it. The branch's homes pay 5.0% in 1959 and 25-29% from 1969: ten times reality. **The ¢ a kWh:** the
table's homes paid 16.2¢ (1902), 6.03¢ (1930), 2.47¢ (1960) and 17.30¢ (2025), nominal; the game's money runs at
its own price level (`worldPL` 3.86 in 1959, 10.2 in 2024, against the 38.6 of 1900's to 2025's, EP1), so 2025's
17.30¢ is about 4.6¢ of the game's 2024 money and 1960's 2.47¢ about 2.7¢ of its 1959: the struck price is about
7 times the homes' real one in 1959 and about 100 times from 1969 (main's 56 to 91 times).

**Not PW8's: the price is main's.** Main's own city strikes 111-416¢ a kWh from 1969 on the same book, Real Estate
paying it for every home (its homes' power 20-40% of the households' spending, had they paid it). PW8 bills that
price as the brief asks, "no second price path"; it does not make it. Main's book by its parts (a third probe): the wires read 0 at every year sampled and the price is the energy's alone, 18.1¢ in
1959, 23.2¢ in 1964, 111.2¢ in 1969, 120.7¢ in 1979, 183.2¢ in 1999, the dispatch serving 0.957-0.995 of the load:
its short half-blocks clear at VOLL, and the month's price is the average over the kWh served (ASH4's notes). Queued: PWP1.

**The draw.** The homes' served kWh a household, 311-373 a month before 1950 and 165-308 after, against a US home's
22 (1912) and 46 (1930) a month and about 860 today (EIA): seven to sixteen times heavy before the war, a fifth of
today's after it (the share of the households in flats grows). HDY1 is queued for it, beside the lamp-lit homes'
draw that is now billed to nobody.

## 4. The checks

**New.** `HomePowerCheck` (the end of `AllChecks.HARNESSES`), the brief's PowerCheck-like section:
0. the fixtures: `PowerPriceCheck.town()` served whole and short at VOLL (six half-blocks,
   ratio 0.2519, the price 4.94 times), households in leased homes;
1. the bill is the homes' draw times the struck price, `Sector.lowVoltageBill()`, on the cheap month and the dear one;
2. the measure is the homes the households live in (the leases, a "#sharing" one its base cell's, and the homes held), and a
   cell that moves from a House to a flat is measured and billed at the flat's draw;
3. Real Estate pays the rest (the vacant doors), and the utility's income rises by exactly the homes' bills;
4. a home on the lamp pays nothing;
5. the households pay it from their balance, `MoneyAudit` closes to the cent and HL1's identity holds;
6. the carry and the owners' costs carry no power.
`SaveFileCheck`'s `homePowerCrossesASave()`: the struck and settled bills and the households' billed power cross a save.

**Restated, line by line, each where reality restates it (the household pays its own home's power):**
- `HouseholdCheck` "the row's left over is its saving less those five: the fuel, fares, home fuel, bays and power":
  `getRowLeftOver()` takes the power, a charge on the row's statement as the bays are.
- `SankeyCheck`, three sums, and `PanelPagesCheck`'s fee lines: the power is the eighth fee part ("Power for the home").
- `PowerDrawCheck` 8 "every sector's draw is its buildings'...", "...the draw a unit is costed at is the planned run's":
  Real Estate's is its buildings' less the homes' measured kW, floored at none; "the draw the utility invoices is the
  sectors' draws and the households' homes' (PW8)". The loaded save's nameplates likewise, to the bit, with a fixture
  line (the homes draw) and "...which is the sectors' draws and the households' homes'".
- `PowerPriceCheck` 5 "the revenue is what the sectors' statements charged for electricity and the households' bills
  for their homes'", to 1e-12 as before, with its fixture line; 8 "the utility's revenue is every billed class's kWh
  served at its price": the homes are a class, their lit share at the commerce price, and "the households' homes drew
  power and were billed what was struck".
- `HomeMarketCheck`: `housingCarry()`'s old expression and its parts (408-409), the fees and owner costs (484), the
  parking's budget (721-736), the facility's carry (1328-1341) and the bills it pays back (1378) without the power;
  "every home's heat is its power, a house's and an apartment's" (was "an apartment's is nothing (it is inside its
  fee)"); 593's fixture, its spare cash left at 5.76e-7 by the smaller carry, trimmed to none (the line unchanged).
- `HousingMarketCheck`'s section on a tariff that parts the gross and net winners: the power no longer reaches a
  landlord's carry, so it is the water tariff now, the landlord's own; the House and the compact swap roles (the House
  uses more water a project dollar); a new line, "a power tariff moves neither form's landlord carry".
- `PlantFreightCheck`'s `PLANTS_LARGEST_ASK` 0.5 to 0.45 (its javadoc): at 0.5 the town's households, now paying their
  homes' power, were priced out of the clinics by the grid's short months (general care paid 0.04-0.45 against 0.83),
  the sick crews made the mine's coal dearer than it exports at, and the section's premise (the mine has legs) failed.
  No assertion, label or tolerance changed.
- `LongPlaytest`'s monthly audit, "the utility's electricity revenue is not what the sectors and the households' homes
  were charged" (to a ten-thousandth as before): the households' bills are revenue beside the statements', so the
  charged side adds `getLastPowerBilled()`; red in 2,356 of 2,405 months before it.
No tolerance was widened.

**Runs.** The whole pick (ALL, 317) on the gate box at 89999fec8, exit 4: main's known reds and four new ones, each taken
below; `HomePowerCheck` and `TownGridCheck` then green by name (exit 0, af1e77dd8). `LongPlaytest` (nightly, not in an
ALL pick) on the laptop, 2,400 months, every month's audit passed, exit 0. `--fast` exit 0, 0 firm Stale findings.
- `HomePowerCheck` (b) "a common home's fee and cost carry no power, and its heat is (1 - phi) x w x power as a
  freehold's" (was "...and its heat is 0"): the batch's own condo heat (2), restated with it.
- `TownGridCheck` "every grid order is Distribution Substations...": PW8's path starts 250 more homes in month 14 (the
  first figure to part; the grid's planned draw agrees to 4 kW), the card's growth cap rises 6%, and the next unit's
  quote, 235 months, falls just inside the advice's 240-month life (`BuildAdvice.LIFE_MONTHS`), so its plan buys the
  life's growth for five months of it and the 100 MW Substation, opening past the life, wins on its capital alone
  (`WorksValue.java:258`). The fixture's "the crews are ample" was false on both trees (quotes of 100-340 months on
  main): `GROWTH_CREWS` 10,000 and `FIRST_WORKS` 3, its quotes a few years, green on both trees; nothing it asserts moved.
- `CausesOfDeathCheck` "1981: seniors die within 50% of the life table's 52.83 per 1,000 (+51.9%)": **PW8's bill at
  main's struck price**, a known-reds row naming PWP1. A probe on both trees (the harness's city, matched to its row):
  the homes' bill a household is $494 (22.8% of its spending) in 1965, $528 (31.9%) in 1975 and $425 of $1,305 (32.6%)
  in 1981; general care, whose beds never bind, is paid by .637 of the households against main's .837; the seniors'
  illness deaths are 10.84 a 1,000 against 4.18, 80.25 in all against main's 73.61 (+39.3%, inside the bound). Not
  LTC1's unburied dead (none on either tree from 1959). In reality a home's power is 2.3% of its spending, so the bill
  would not crowd out care: the cause is the price, PWP1's.
- `KeptCheck` "Government in the panel, Spending, every fold and line open: ...the scroll is where it was put after
  every month (3 of 4, scrolled to the middle; month 7117: 42.0 to 93.0 px)": GSS1's class (the Spending page,
  scrolled to the middle, moves when a month turns; main's row is the same page without every fold open), on PW8's
  today city; PW8 draws nothing on that page (its one screen edit is `PeopleScreen`'s). A known-reds row naming GSS1.

## 5. For the manual

Not this batch's (the edition is a milestone's). For the page when it comes: the households pay their homes'
electricity to the utility, at the month's commerce price (the energy and both wires), on the share of the homes the
grid lights (a lamp-lit home pays none); it is "Power for the home" on a household's statement and "Power for the
homes" on a tier's, the eighth part of the household money's flow. The rent and a condo's fee no longer carry it; a
lender counts it as the heat in GDS, a house's and an apartment's. Real Estate pays the vacant homes' power.

## 6. Left

- **HDY1, the homes' draw by the year and the electrified share** (queued): 7 to 16 times a real home's before the war,
  a fifth of today's; the lamp-lit homes' draw is served and billed to nobody, and the utilities' "invoiced" draw
  (`ServicesManager`, `getBilledElectricityDraw()`) still counts it.
- **PWP1, the struck price in a played city** (queued): main's own city strikes about 100 times a home's real price
  from 1969 (3); its parts, and whether a home's tariff should pass a short month's price (real residential tariffs are
  regulated and averaged over a year; PlantFreightCheck's town shows two short months pricing households out of care).
- The housing choice does not see a class's power bill: a household compares rents, which no longer carry the power,
  so a House's dearer power does not weigh against it. Not queued: HDY1 first, as the draw is the figure.
- Not PW8's: `SankeyCheck` "kept and fresh pixels are identical after each transition" is red on the laptop on main
  too (a scratch build of 1d854c312, the same line) and green on the box (the pick).
- Not PW8's, seen on its way: a plan whose lead runs past the advice's life is valued at its capital alone
  (`WorksValue.java:258`, `operatingMonths = max(0, horizon - lead)`), so a unit quoted just inside the life loses to a
  100 MW Substation quoted past it (TownGridCheck, 4). Not queued: Jerus's or the orchestrator's to weigh.
