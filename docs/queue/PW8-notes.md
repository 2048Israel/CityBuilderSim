# PW8 - the homes pay for their power (2026-12-08)

The brief is PW8's row in `QUEUE.md` and `docs/studies/spec-electricity.md` (Q4, Jerus: "yes, its own batch";
the batches' table, "Who pays", "The homes are drawn light", the history table), with PW1's notes 0-1 and HL1's.
A model batch on money: Opus, Sonnet slices for the code. The brief says it moves the playtest from month 1; the probe (3)
finds the 1900 playtest the same (its spending and households to the cent, five years sampled) until its grid
outgrows the free 10,000 kW (1959); a city priced from its first month (HomePowerCheck's town) moves from it. The
reality check (3) found the bill ten times a real household's share at the struck price main already strikes (PWP1); the
mends (7) bill a residential tariff instead, the orchestrator's call (C), and fix REV-PW8's three P1s.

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
  lit share (never under 0): the vacant doors, the estates' and the leavers' homes, its other buildings and (since
  P1-1, 7) the lamp-lit homes.
- **Struck beside the statements** (the month's end, after `finalEconUpdate`, when the kW and the struck book are the
  ones the next statements strike at): each cell's bill = its kW x the electrified share (1 - lampShare) x ratio x season x the month's
  hours x the residential tariff (`RateCase`, 7; until the mends `Sector.lowVoltageBill(kw)`, the struck commerce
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

- **The price a kWh is the orchestrator's call (C)**, not a ★ of this batch's: the residential tariff, heard once a year on
  the test year at the offer of the dearest plant that ran and the wires (Boiteux, EDF's Tarif Vert of 1956), never VOLL
  (13:56: the plant that ran, not the dearest standing); 7.
- ★ **Which wires a home pays: the commerce class, energy plus both wires.** A home is on the distribution grid, so it
  pays what commerce pays for the wires: transmission (1.885¢) and distribution (4.053¢), AEO2026 table 8, a kWh on top
  of the energy in the tariff's rule (7; until the mends, the energy too was commerce's, the struck price). The real residential figure is higher: 17.30¢
  a kWh in 2025 against 13.63¢ for all classes (the study's history table, EIA), about 27% over, most of it the
  distribution grid's cost per meter on a home's smaller draw; table 8 does not split the residential class's own
  wires. No third class: the game's home pays the commercial price, about a fifth under the real residential one.
- ★ **Electrification over time: the game has the share, so a home on the lamp pays nothing.** `HomeFuel`'s lampShare
  (consumption.json's lamp row: the urban homes lit by kerosene, 0.96 in 1900 falling to 0 by 1961, in a city founded
  the 1900 way; 0 in a default-founded city) is the homes not on the grid. The bill is struck on the electrified share,
  `1 - lampShare`, so a home buys either lamp oil (HomeFuel) or power, never both. The draw is not touched: a lamp-lit
  home's draw is still served (the merit order) and billed to Real Estate as on main (REV-PW8 P1-1, 7); whether it
  should draw at all is the queued HDY1's. The game's shares against the history table: 0.948 lamp-lit in 1900 (month 12 of the default
  playtest), 0.825 in 1909, 0.436 in 1919, 0.049 in 1939 (urban homes, the table's 8% in 1907 and 68% in 1930 being
  all US homes, farms with them).
- ★ **The homes' draw is billed as it is, and queued (HDY1).** It is unreal both ways. Today it is light per flat: a
  House draws 720 kWh a month (US mean about 860, EIA), a studio 72 and a low-rise flat 286 a dwelling (US apartments
  about 500-600). Before 1950 it is far too heavy: the default playtest's homes draw 360-520 kWh a household a month
  from 1900 to 1939 (the probe below), where a US residential customer used about 22 kWh a month in 1912 and 46 in
  1930 (264 and 547 kWh a year, Historical Statistics of the US, the residential customers' use). The draw moves the
  merit order, so it is not changed here: HDY1, the homes' draw by the year and the electrified share.
- ★ **The vacant doors stay the landlord's.** Real Estate is billed its homes' draw less the households' lit share
  (floored at 0): the vacant doors, the estates' and leavers' homes, its other buildings and, since P1-1, the lamp-lit
  homes' draw, as a landlord pays a vacant unit's power.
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
- ★ **The money's path is the households' other bills'.** Struck at the month's end on the draw at the tariff (7), the ratio and season of the
  struck book the next statements strike at, paid at the next settlement as a fixed bill beside the parking, booked by the utility in
  full that same month (`setBilledRevenue`, the treasury's servicesNet, one audit window), `MoneyAudit` `+ utilities
  HomePower`; what a household cannot fund is its Unfunded line, as every bill a seller books in full (HL1, mended by
  HL2). A cell struck a bill and emptied before the settlement is billed nothing and booked nothing.
- ★ **consumption.json carries no power line**, so the bill replaces nothing: its only home rows are lampShare and
  coalShare, HomeFuel's lamp oil and coal, and the lamp share is the bill's complement.
- ★ **No format bump.** A save from before has no bills: the first month after its load bills the homes nothing, and
  Real Estate is not billed for them either. Incomplete, not wrong. Since the mends it has no rate case either (an interim
  test year begins at the load) and no power in its month's C (read as none, as it had none).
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
1. the bill is the homes' electrified draw at the rate case's tariff (7), on the cheap month and the dear one, the
   tariff's rule the coal plant's offer and the wires, the dear town's its offer and not the short half-block's VOLL;
2. the measure is the homes the households live in (the leases, a "#sharing" one its base cell's, and the homes held), and a
   cell that moves from a House to a flat is measured and billed at the flat's draw;
3. Real Estate pays the rest (the vacant doors and the lamp-lit homes), and the utility's income rises by exactly the
   homes' bills;
4. a home on the lamp pays nothing, and the served draw is the billed draw to the unit (REV-PW8 P1-1);
5. the households pay it from their balance, `MoneyAudit` closes to the cent and HL1's identity holds;
6. the carry and the owners' costs carry no power (the lender's carry reads the draw at the tariff);
7. the rate case (a case alone; the live towns' cases and rule, every month, against the dispatch the book struck; the
   fallback on a founded city; only the wind, a plant past VOLL, a plant starting and stopping, on bare handlers, 8);
8. the saving takes the month's own bill (REV-PW8 P1-2);
9. the national accounts' C carries the bill, and GDP with it (REV-PW8 P1-3).
`SaveFileCheck`'s `homePowerCrossesASave()`: the struck and settled bills and the households' billed power cross a save,
and since the mends the rate case, C's power and the running saving (7).

**Restated, line by line, each where reality restates it (the household pays its own home's power):**
- `HouseholdCheck` "the row's left over is its saving less those five: the fuel, fares, home fuel, bays and power":
  `getRowLeftOver()` takes the power, a charge on the row's statement as the bays are.
- `SankeyCheck`, three sums, and `PanelPagesCheck`'s fee lines: the power is the eighth fee part ("Power for the home").
- `PowerDrawCheck` 8 "every sector's draw is its buildings'...", "...the draw a unit is costed at is the planned run's":
  Real Estate's is its buildings' less the homes' electrified kW (since P1-1), floored at none; "the draw the utility invoices is the
  sectors' draws and the households' homes' (PW8)". The loaded save's nameplates likewise, to the bit, with a fixture
  line (the homes draw) and "...which is the sectors' draws and the households' homes'".
- `PowerPriceCheck` 5 "the revenue is what the sectors' statements charged for electricity and the households' bills
  for their homes'", to 1e-12 as before, with its fixture line; 8 "the utility's revenue is every billed class's kWh
  served at its price": the homes are a class, their lit share at the tariff their bill was struck at (7), and "the households' homes drew
  power and were billed what was struck".
- `HomeMarketCheck`: `housingCarry()`'s old expression and its parts (408-409), the fees and owner costs (484), the
  parking's budget (721-736), the facility's carry (1328-1341) and the bills it pays back (1378) without the power;
  "every home's heat is its power, a house's and an apartment's" (was "an apartment's is nothing (it is inside its
  fee)"); 593's fixture, its spare cash left at 5.76e-7 by the smaller carry, trimmed to none (the line unchanged).
- `HousingMarketCheck`'s section on a tariff that parts the gross and net winners: the power no longer reaches a
  landlord's carry, so it is the water tariff now, the landlord's own; the House and the compact swap roles (the House
  uses more water a project dollar); a new line, "a power tariff moves neither form's landlord carry".
- `PlantFreightCheck` 6 "...every other sector keeps a literal 1, and the mine... takes the whole shortfall" (since the
  mends): "...every other sector that stood keeps a literal 1, one asking for the first time is dealt the newest share
  (FR8: the room the standing leave)". On PW8's path a restaurant opens and asks for the first time at the cut haul,
  and `Haulage.deal()` deals a newcomer the room the standing demands leave, none there; the mine is dealt the room the
  others leave to the digit, as before. `PLANTS_LARGEST_ASK` is main's 0.5 again: the 0.45 PW8 first set (at 0.5 the
  struck price's short months priced the households out of care, the sick crews made the coal dear and the mine had no
  legs) has no cause at the tariff. Main's own PlantFreightCheck is green at 0.5 on the laptop, the control; the
  branch's too, restated. No tolerance changed.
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
- `CausesOfDeathCheck` "1981: seniors die within 50% of the life table's 52.83 per 1,000 (+51.9%)": PW8's bill at
  main's struck price, at 89999fec8. A probe on both trees (the harness's city, matched to its row): the homes' bill a
  household was $494 (22.8% of its spending) in 1965, $528 (31.9%) in 1975 and $425 of $1,305 (32.6%) in 1981; general
  care, whose beds never bind, paid by .637 of the households against main's .837; the seniors' illness deaths 10.84 a
  1,000 against 4.18. **Green at the tariff** (call (C), rule 4), no known-reds row: +33.9% at the dearest standing
  offer (the box and the laptop), +29.1% at (a) (the laptop).
- `CausesOfDeathCheck` "1951: elders die within 25% under and 40% over of the life table's 222.81 per 1,000 (-25.5%)"
  (new at the tariff): **the default city's path, its senior care**, a known-reds row naming LTC1. Both trees on the
  laptop (main at 1d854c312 the control): PW8's city covers 54% of its seniors with senior care in 1951 against main's
  12%, so its elders die at the half-served base, 137.69 a 1,000 against 234.51 (165.99 in all against 287.96, +29.2%
  on main): the cause HF1's note on `ELDERS_1951_ABOVE` names. The same path turns main's three 1951 young-band reds
  green (babies +26.6% against +201.2%; their illness 5.889 a 1,000 against 16.446). 1921 and 1951 are the same to
  the digit at (a) as at the dearest standing offer: the two rules price alike to 1951. 1981's babies, main's known red
  (LTC1's row), are +780.2% at (a), inside their 800% (+856.0% at the standing offer; main +699.8% on the laptop).
  (Since the merge with 0.9.304 the elders are green, +36.1%, the row dropped, and the reds are main's known: 8.)
- `KeptCheck` "Government in the panel, Spending, every fold and line open: ...the scroll is where it was put after
  every month (3 of 4, scrolled to the middle; month 7117: 42.0 to 93.0 px)": GSS1's class (the Spending page,
  scrolled to the middle, moves when a month turns; main's row is the same page without every fold open), on PW8's
  today city; PW8 draws nothing on that page (its one screen edit is `PeopleScreen`'s). A known-reds row naming GSS1.

## 5. For the manual

Not this batch's (the edition is a milestone's). For the page when it comes: the households pay their homes'
electricity to the utility at the residential tariff, set once a year on the past year's kWh at the dearest working
plant's offer and the wires (never a short month's scarcity price), on the share of the homes the grid lights (a
lamp-lit home pays none); it is "Power for the home" on a household's statement and "Power for the
homes" on a tier's, the eighth part of the household money's flow. The rent and a condo's fee no longer carry it; a
lender counts it as the heat in GDS, a house's and an apartment's. Real Estate pays the vacant and the lamp-lit homes'
power.

## 6. Left

- **HDY1, the homes' draw by the year and the electrified share** (queued): 7 to 16 times a real home's before the war,
  a fifth of today's. (Its clause on the lamp-lit draw billed to nobody is struck: P1-1 bills it to Real Estate, 7.)
- **PWP1, the short grid in a played city** (queued): main's own city strikes about 100 times a home's real price from
  1969 (3): its wires carry the founding 10 MW against an 11.4-11.8 MW draw and its Diesel Station never runs. Whether a
  home's tariff should pass a short month's price is answered (call (C), 7): it never does.
- The housing choice does not see a class's power bill: a household compares rents, which no longer carry the power,
  so a House's dearer power does not weigh against it. Not queued: HDY1 first, as the draw is the figure.
- Not PW8's: `SankeyCheck` "kept and fresh pixels are identical after each transition" is red on the laptop on main
  too (a scratch build of 1d854c312, the same line) and green on the box (the pick).
- Not PW8's, seen on its way: a plan whose lead runs past the advice's life is valued at its capital alone
  (`WorksValue.java:258`, `operatingMonths = max(0, horizon - lead)`), so a unit quoted just inside the life loses to a
  100 MW Substation quoted past it (TownGridCheck, 4). Not queued: Jerus's or the orchestrator's to weigh.

## 7. The mends after the orchestrator's calls of 12:27, 12:37, 12:50 and 13:56 (REV-PW8 at 92a4d09a7)

- **The tariff, call (C)** (12:50; 12:27: "PW8's own error"): a home pays a regulated residential tariff, never the
  struck price. The rule, `UtilitiesHandler.getTariffPricePerKwh()`: the energy at the offer of the dearest plant that
  ran in the month (kWh made), past the founding grid and the works (under VOLL then; since 8, any offer of a plant that ran), over
  the lines' losses, plus the long and the street wires a kWh as commerce pays them; never a short half-block's VOLL. A
  marginal-cost tariff: Boiteux's, on which EDF set its Tarif Vert from 1956, the cost of the marginal plant and not the
  accounts (cited above the getter and in `RateCase`'s WHY). With no such offer, the cost of service as kept, the power
  bought of the works left out (`getCostOfServiceBeforeScarcity()`: the payroll, the plants' fuel and its freight, the
  wires' capital and repairs), over the kWh delivered; `isTariffAtOffer()` and the getter's javadoc say which applies.
  `RateCase` (held by `HomePower`, saved in its State) records each month's kWh delivered at the rule into a twelve-month
  test year and hears the case at the twelfth (Rhode Island PUC rules 810-RICR-00-00-5, the historical test year): the
  tariff is the year's kWh-weighted price, held to the next case; before the first, an interim rate on the months kept.
  The utility's income still rises by exactly the homes' bills (HomePowerCheck 3); the gap to the kept cost is its
  surplus, and MoneyAudit closes every month of every fixture (5). The lender's carry reads the draw at the tariff (6).
  - Why not the cost of service as first planned (the 12:27 plan): measured on the branch it was 7-12% of spending in
    the modern years, the power bought of the works at the clearing price, VOLL's blocks with it (PWP1's short grid);
    and the plants and the founding grid carry no capital, so 75% of the playtest's kWh were priced at nothing.
  - Two edges the harness found. The dear town's month 3 has a delivered rule of 9.43e-5 a kWh, against VOLL's
    energy-only 7.77e-5, and it is the wires: the coal plant's offer is 7.18e-7, 7.56e-7 over the losses, and the
    wires' carry over that founding month's few kWh is 9.35e-5. VOLL is an energy price, so 7(i) asserts the offer
    under VOLL every month and prints the delivered rule against it, 1 month of 74. (Then: an offer at VOLL or above
    was no offer and the month fell back. Wrong, REV-PW8's delta, P1-2: the merit order runs such a plant, and since 8
    it counts at its own offer.) A city on its founding grid alone, no Substation and no plant, keeps no cost, so its
    tariff is nothing until wires or a plant stand; its interim year averages those months in (HomePowerCheck 7(k)
    founds a city with a Substation: the wires' annuity is its tariff).
- **P1-1, the lamp-lit share**: the smallest mend taken. The lamp-lit share stays billed to Real Estate as on main
  (`EconomyManager.setElectricityConsumption()` takes only `HomePower.electrifiedKw()` off Real Estate's draw). The
  alternative, lamp-lit homes drawing no grid power, belongs with HDY1's draw by the year. Every kW served has a payer
  and the invoiced draw is true: HomePowerCheck 4, "the served draw equals the billed draw to the unit, on a town with
  lamp-lit homes", at lamp shares 0, .5 and 1, and the lamp twin's Real Estate pays the lamp-lit kW at its rate (3);
  PowerDrawCheck reads the electrified kW.
- **P1-2, the saving one bill behind**: `HouseholdAccounts.update()` accrues the month without the power, and
  `accruePower()` takes the bill right after the settlement replaces it (`Game`, after `advanceMonth`). HomePowerCheck 8:
  the first billed month's saving, and every month of every fixture, moves by the disposable income and the food
  assistance less the spending, that month's bill in it. SaveFileCheck: the reloaded city's running saving is the live
  one's, at the load and a month on.
- **P1-3, GDP**: the settled bill is booked into the same month's C (`NationalAccounts.bookHomesPower()`, BEA NIPA table
  2.4.5 "Electricity") after the settlement, and GDP and its history's last month are struck again. Saved in the
  accounts' array, one slot past the valuables (no format bump: an older save reads none). HomePowerCheck 9: every month
  C's power is the month's bill and GDP carries it. SaveFileCheck: it crosses the save.
- **Restated on the way**: PowerPriceCheck 7 prices the homes at the tariff their bill was struck at; its shock line
  reads the shocked city's upkeep at its own exchange rate (the two cities' rates part by 2.6e-6 since the mends, and
  the row is struck at its own city's). `Sector.lowVoltageBill()` removed: nothing bills at the struck price now.
- **Measured at the dearest standing offer** (LongPlaytest on the box, its make-up line): 3.15-7.38% of the households' spending
  in 1999-2024. 16 of the 26 years are over the 4% ceiling (2001-2004, and every year from 2013) and none is under 2%,
  so the band is red, and the orchestrator was mailed before any restating (rule 3; 13:55). Why: every kWh is priced
  at the dearest standing plant, an idle reserve (a Diesel Station in 1999-2010, the 1900 Small Steam Station in
  2011-2024), 1.9-6.0 times the kept cost a kWh. Against income the tariff is 4 to 10 times a real home's: a home's
  spending buys 4,055-9,480 kWh at it, a US household's $6,440 a month 40,250 at 16 cents. The draw holds the share
  down: 277-312 kWh a home a month, a third of a US home's 899 (EIA, 2022; HDY1's). The rule's alternatives, measured
  on the same run with each share scaled by the rule: at the dearest plant that ran, 1.37-3.25%, 11 years under 2%;
  at the kWh-weighted offer of the plants that ran, 0.97-2.22%; at the kept cost, 0.91-1.90%. The wires are 14-35%
  of the rule.
- **The call of 13:56** on that measurement: the rule is (a), the dearest plant that ran ("an idle reserve's offer
  never clears. My 'standing' was wrong"). The band until HDY1 lands, the orchestrator's call: at most 4% of the
  households' spending in a modern year (the real ceiling, the side that prices people out of care), at least 1%, not
  2% (the floor lowered for the draw alone, the sentence above `HOMES_POWER_SHARE_LOW`); the share a real home's draw
  would pay at the tariff printed beside each year (`REAL_HOME_KWH_MONTH`, 899), asserted nowhere. HDY1's row gains the
  floor's return to 2% and the price level against income; PWP1's the alternatives' figures.
- **Measured at (a)** (LongPlaytest on the box, exit 0; before the merge with 0.9.304 and 8's mends, which 8 measures
  again): 1.81-2.70% of the households' spending in 1999-2024, all 26
  years inside 1-4% and 15 at 2% or over. Every month is at an offer; the plant most often priced at is a Coal Power
  Plant, 4 to 12 months of each year. The tariff is 1.07-2.06 times the kept cost a kWh, and a home's spending buys
  9,755-15,684 kWh at it. The
  homes draw 257-284 kWh a month (the path moved from the first form's 277-312), and a real home's 899 would pay
  5.73-9.22% at the tariff (printed, asserted nowhere; HDY1's row). HomePowerCheck green: 7(i) 69 months at the coal
  plant's offer, 5 not (in none of them did it stand idle), and the dear town's month 3 is still the one delivered
  rule past VOLL's energy-only figure (the wires).
- **The ship file**: the CausesOfDeathCheck 1981 seniors row dropped, and its 1951 elders row added under LTC1 (4); PWP1's tariff clause struck and its figures added;
  HDY1's clause "the lamp-lit homes' draw is served and billed to nobody" struck, P1-1 having mended it (the rest of the
  row as it was).

## 8. The mends after REV-PW8's delta at 0faaf340f (the orchestrator's calls of 16:02)

- **P1-1, one dispatch.** The tariff read `latestRows`, the month's redispatch (`updateServices` runs after
  `strikePower()`), against the struck book's kWh and wires, so a month whose redispatch started or stopped a plant
  priced one dispatch's volume at another's offer. `strikePower()` now strikes the dearest plant that ran into the book
  from the rows it strikes the kWh and the wires from (`Book.dearestRan`, `dearestOffer`, `dearestPlant`: public for
  the save, copied, redenominated), and the getters read the book. A save from before PW8 reads none until the next
  strike. HomePowerCheck 7(i) reads the struck dispatch's record every month: 5 of the 74 are months whose redispatch
  starts the coal plant (the founding months; the first, the plain town's month 3, 1.1618e-5 a kWh at the struck
  dispatch's fallback against 1.1144e-5 at the redispatch's offer), each priced apart, each at the struck dispatch now;
  64 months are at the coal plant's offer and 10 fall back (69 and 5 before: the 5 moved). 7(n), on a bare handler, a
  plant starts and then stops between the strike and the redispatch, the kWh delivered 6.84e6 against 1.08e8 each way
  round: the rule, the kWh and the wires are the struck dispatch's both times.
- **P1-2, a plant that ran counts at its offer.** The `marginal > 0` and `< voll` filters are gone: the wind's zero is
  a marginal price (the home pays the wires), a plant the merit order runs past VOLL is priced at its own offer
  (`PowerDispatch.dispatch()` runs the fuelled rows whatever VOLL), and "never a VOLL block" is the short half-blocks'
  price alone. The cost of service only when no plant past the founding grid ran; the works and the founding grid stay
  out, as before (the power bought, call (C)). HomePowerCheck 7: (k) none ran (the founded city, as before); (l) only a
  Wind Farm ran, offer 0, and the rule is the wires, 1.537e-6 a kWh; (m) a Coal Power Plant at 1.555e-4 against
  VOLL's 7.765e-5 ran, a served half-block clearing at it, and the rule is its offer over the losses and the wires,
  1.653e-4; the live towns' 13 short months are each at a plant's own offer (8 of them under VOLL), never the
  half-block's VOLL; the dear town's strike month in 1 is its coal plant's offer, under VOLL there, so under its
  struck price a kWh.
- **P1-3, the lender's power.** HomeMarketCheck 14 expects the carry's power at the homes' tariff
  (`EconomyManager.housingCarryParts()`: draw x tariff x the month's hours), and its newly founded town records a
  month into the rate case (a watt's .02 over the month's hours a kWh) so the tariff is above nothing; its assertions
  kept, power on all 14 templates.
- **The merge with main (0.9.304, LQ3; MA3 among it), 2840be5a4.** `PlantFreightCheck` was red on the merge in two
  fixtures that no longer caused their conditions, neither a PW8 figure: 3b's store did not open in its month (on
  the merged path a Construction Depot ordered in month 10 took all its 400 points first, the builders' own depots
  first, and the store opened the month after: `OPENING_MONTHS` 3 waits for it, opened in 2); 6 cut the fleet on the
  last haul's standing burn, which fell 43,388 t to 40,530 t, more than half the mine's, so the deal was not short (it
  now cuts on the coming haul's plants, the struck book's fuel at the leg a received tonne weighs). Main at d36f035c6
  green with the restated harness (66 checks) and with its own (the control); PW8 green (67). No tolerance changed.
- **CausesOfDeathCheck at the mends** (the laptop): the 1951 elders are green, +36.1% (the merged path), so their
  known-reds row is dropped; the five reds are main's known rows (1921 children +54.4% and adults +69.8%; 1951
  babies +191.9%, children +226.1%, teens +205.3%, `docs/notes/known-reds.txt`). 1981's seniors +28.8%, babies
  +430.4%.
- **LongPlaytest at the mends** (the laptop, 2,400 months, every month's audit passed, exit 0): 1.83-3.73% of the
  households' spending in 1999-2024, all 26 years inside 1-4%, 2002 the dearest. Every month is at an offer, the
  Diesel Station's in all 12 months of every year; the tariff is 1.18-2.81 times the kept cost a kWh, and a home's
  spending buys 6,291-12,175 kWh at it. The homes draw 212-273 kWh a month; a real home's 899 would pay 7.38-14.29%
  (printed, asserted nowhere; HDY1's row). **The control, the merge before these mends (2840be5a4, the laptop): red,
  9 of the 26 years past 4%** (3.19-5.47%), priced at the Diesel Station too (Coal in 2024, 10 months): the Diesel is
  the merged path's (0.9.304), not P1-2's, its offer under VOLL there as well. The two cities part from the founding
  months (the struck dispatch's fallback moves the first tariffs, 7(i)): their first coal plant m1430 against m1454,
  a later one ordered at $4.72B against $602M. The tariff over the kept cost (1.29-2.53) and the kWh a home's spending
  buys (6,391-11,064) are close; the homes' draw is not, 321-365 kWh a month against 212-273: the share's level is the
  draw the path builds, HDY1's subject, and the band's 4% lies inside the path's spread.
- **Runs at the mends** (the laptop; the box held by UXE2): `--fast` and by name `HomePowerCheck`, `PlantFreightCheck`
  (exit 0), `HomeMarketCheck` (exit 0); before them the named set (`PowerDispatchCheck`, `PowerPriceCheck`,
  `PowerDrawCheck`, `SaveFileCheck`, `CausesOfDeathCheck`, `LongPlaytest`, `HomePowerCheck`, `PlantFreightCheck`),
  new-red only in `PlantFreightCheck` (above), `CausesOfDeathCheck`'s reds main's known. No ALL pick (the
  orchestrator's 15:56).
- **The band restated (the orchestrator's call of 17:30; test-only).** A ceiling inside the path's own spread is no check:
  the control's and the mends' years part by the homes' draw, HDY1's, not by the tariff. `LongPlaytest` now asserts
  (a) the MEDIAN whole modern year (1999-2024) at 1-4% of the households' spending (`HOMES_POWER_SHARE_LOW`,
  `HOMES_POWER_SHARE_HIGH`), the typical home, and (b) no single modern year past `HOMES_POWER_SHARE_CEILING`, 8.714%:
  the highest national average Eurostat records, Bulgaria's 87.14 per mille in 2004 (HICP item weights, `prc_hicp_inw`,
  CP0451 electricity, 37 countries and 7 EU, euro area and EEA aggregates, 1996-2025, read 2026-12-08; the price crisis's highest Sweden's 70.50 in 2023,
  Norway's 58.25 in 2022, the euro area's 31.36 in 2023). Every year's share is printed as before, the median and the
  count over the ceiling on its line. `HomePowerCheck` 10 judges by the playtest's own `homesPowerFindings()`: the
  control's 26 years (9 past 4%) pass, median 3.735%, the dearest 5.47% against 8.714%; the mends' pass, median 2.57%;
  and a bare handler with every half-block short (the coal plant at the world's fuel, the draw twice what the grid
  serves) strikes a commerce price 33.0 times its tariff a kWh (8.33e-5 against 2.52e-6), at which the control's
  years would be red on both: the median 123%, all 26 past the ceiling. The 25-33% the first form measured in the
  played city was a milder shortage, red on both as well. HDY1's row: the band returns to every year at 2-4% when
  the draw is real.
  `LongPlaytest` at the band (701801621, the laptop, exit 0): the median 2.57%, none of the 26 years over 8.71%, the
  same city as the mends' (the model unchanged). REV-PW8 on the band: no P1; its P2, the source's count, mended
  (37 countries and 7 aggregates, 31d868b7f).

## 9. The 80 (the orchestrator's go of 17:30)

**The run.** Label PW8, ca296006e (the model since; the band and the wording after it are test and comment only), on
the gate box (Java 21.0.13), 80 of 80 runs, yielding to UXE2's gate halfway; scored against `docs/ensemble/0.9.303.md`
(MA3f, e84b510d5), the newest on main. The record is `docs/ensemble/PW8.md`.
**Verdict: PASS, hard criteria 10 of 10** (M1 and F1 in every policy: no month's money audit failed, no run with a
LongPlaytest finding); 21 of 25 criteria (1 vacuous, 1 retired, not counted).

| policy | criterion | PW8 | 0.9.303 |
|---|---|---|---|
| AUTO2 | A1 inflation m240-end | 2.68% [2.18-3.24], 15/16 in band, PASS | 2.54%, PASS |
| AUTO2 | A2 longest spell of yoy > 10% | 18 [12-31], FAIL | 23 [13-39], FAIL |
| AUTO2 | A3 deflation spell; final/peak | 0 [0-10]; 100% [87.66-100], PASS | 0 [0-16], FAIL |
| ZERO_SLACK | S1 | 2.90% [1.52-5.55], 16/16 within, PASS | 2.71%, PASS |
| SHOCK | K1; K2 | 20.49%; 1.62% and 0.04%, PASS | 20.89%; 1.51% and -0.21%, PASS |
| HIGH | R1; R2; R3 | -3.59%; +0.58 pt; -3.24%, 0 above +1, PASS | -3.33%; +0.56; -3.80%, PASS |
| ALL | T1 AUTO2 seeds to 40,000 | 16/16 at m977 [656-2,163], PASS | 15/16 at m734 [684-1,145] |
| AUTO2 | T2 final people | 4,137,795 (0.80), PASS | 5,140,877 |
| ZERO_SLACK | T2 | 2,207,606 (0.72), FAIL | 3,085,387 |
| ZERO_HOT | T2 | 5,399 (1.35), PASS | 4,002, FAIL |
| SHOCK | T2 (at m840) | 26,336 (0.39), FAIL | 68,319 |
| HIGH | T2 (at m720) | 18,910 (0.71), FAIL | 26,790 |
| ALL | pairing before the switch | 64/64 | 64/64 |

AUTO2's bank failures 44 against 96 (16/16 runs each). SHOCK's people over their AUTO2 twins' at the same month are
111% [55-167%], HIGH's 94%: their T2s are the shared AUTO2 path's at m840 and m720, not the policies'.

**The lag, by the README** ("Reading a lag"). The history first: SHOCK's 26,336 is under every main's median since
0.9.267 (41,585 to 108,063), AUTO2's m2400 under 0.9.300's 4,522,988, the lowest. AUTO2's medians against the
baseline, seeds 0-15: m480 1.12, m600 0.78, m720 0.56, m840 0.47, m960 0.51, m1200 0.52, m1800 0.63, m2400 0.80
(Welch t on the logs -1.2 to -1.7). Past 2x at m840, so **the control, the same seed block both trees, 32 seeds**:
AUTO2 seeds 16-31 to m1200 on PW8 (ca296006e, label PW8c) and main (d36f035c6, PW8m), the box; main's seed 0 rerun
with them is MA3f's to the person through m1200, so 0.9.303's seeds 0-15 are main's today.

| AUTO2 people | m120 | m240 | m480 | m600 | m720 | m840 | m960 | m1200 |
|---|---|---|---|---|---|---|---|---|
| seeds 0-15, PW8 / main | 1.16 | 1.06 | 1.12 | 0.78 | 0.56 | 0.47 | 0.51 | 0.52 |
| seeds 16-31 | 1.03 | 1.03 | 0.97 | 0.77 | 0.72 | 0.67 | 0.51 | 0.59 |
| all 32 | 1.09 | 1.03 | 1.01 | 0.71 | 0.67 | 0.54 | 0.53 | 0.58 |
| t (logs), all 32 | +1.48 | +0.98 | +0.39 | -0.57 | -1.39 | -1.97 | -2.11 | -1.71 |

The founding is level (m240 1.03, block 0-15's m120 1.16 the one founding gap, PW8 ahead); both blocks fall behind
from m600 and sit near half at m960 (0.51 each); log sd .83-.98, so thirty-two against thirty-two sees about 1.4 and
this is 1.9 (t -2.1 at m960). **A real lag of the young city, m600-m1200 (1950-2000), closing to 0.80 by m2400.**
Not hunted (the README: the control first; the call is the orchestrator's). What the trace already shows beside it:
LongPlaytest's homes pay 7.32% of the households' spending in 1920, 8.01% in 1930, 10.31% in 1940, 8.28% in 1950,
11.75% in 1960 and 7.04% in 1970, against 2.07-3.73% in 1999-2024: HDY1's draw, a modern home's kW from the
founding (311-373 kWh a household a month before 1950, 7 to 16 times a US home's), billed at the tariff in the very
decades the young city grows. **The homes' power share across the 80's cities**: the CSVs do not carry it (no
column; `-Densemble.extra` would add one on a run, and none was started for it).

## 10. The lag's mechanism, and the tenant's whole cost (the orchestrator's calls of 19:32 and 20:44)

**The trace.** Box traces on both trees: PW8 d07ebadae (ca296006e's model) and main 5cd5e72ee. AUTO2 seeds 2 and 13 ran
first, then 8 seeds (0 2 3 6 7 11 13 14), all to m1200, with 30 extra columns (`-Densemble.extra`). Two counterfactuals
ran on the laptop, 16 seeds each. The laptop matches the box to the digit: seed 0, flags off, people identical through
m1199. Below, P/M is PW8 against main, as medians over the 8 seeds; the scratch patches are not committed.

- **The bill does not act through migration:** the affordability pull is 1.000 in every year on both trees. It acts
  through spending: 1.5% of the homes' spending at m120, 4.3-7.2% at m240-m600 and 5.6-6.2% at m720-m840.
  The bill held at 2% before 1970 (16 seeds) is 0.86, 0.76, 0.75, 0.72 and 0.75 of main at m720-m1199 (geometric
  means; PW8 0.70, 0.61, 0.58, 0.59, 0.59). That is half the log gap, t +0.5 to +0.8 against PW8.
- **The rent fell by the landlord's power.** A household-year's rent and bill on PW8 against its rent on main: 161/156
  at m120 and 423/431 at m600; Real Estate's operating income is level. The carry that lost the power was also the build
  hurdle and the unbuilt quote, so Real Estate overbuilt the young city:
  - home capacity 5,526/3,861 at m180 and 5,687/4,064 at m360;
  - vacancy 29.1/17.7% at m240 and 33.8/16.5% at m360.

  The power back in the carry at main's price, the households still billed (16 seeds), ends the overbuild, and the
  founding returns to main's (0.98 at m360). It is 0.70, 0.66, 0.73, 0.77 and 0.82 of main at m720-m1199.
- **Elsewhere nothing leaks:**
  - the utility's net goes to the treasury, as main's landlord's payment did;
  - homes per job are level from m420;
  - real wages are level or higher;
  - power, police and senior care are served whole;
  - jobs are what lag (13,419/37,162 at m840).

**The mend (b), PW8's own.** A new home must clear the tenant's whole cost of the home:
- the hurdle is (the carry + its power at the tariff on the rated draw) x (1 + BUILD_MARGIN);
- it is cleared by the rent plus the tenants' bill, the doors let at their draw at the tariff on the electrified share
  (`EconomyManager.housingBuildHurdle`, `housingTenantsBill`, `homesBillPerKw`; `HousingMarket.Forecast.take`, the rent
  and the bill off one match);
- the unbuilt quote is max(the gross yield, (the carry + the power) x 1.33 - the bill), so the tenant pays the
  hurdle, rent and bill, and not twice;
- the rent floor, the lender's NOI and `estimatedMonthlyProfit` keep the rent alone.

Developers underwrite on gross rent, what a tenant can pay for occupancy including utilities. HUD's Fair Market Rents
are "shelter rent plus the cost of all tenant-paid utilities" (huduser.gov, the FMR overview). The LIHTC rent cap
counts the utility allowance in the gross rent: 26 U.S.C. 42(g)(2)(B)(ii) and 26 CFR 1.42-10(a). `setTenantsWholeCost(false)`
is the check's and the probe's switch back to the old hurdle; it is not saved.

**The check: `HousingCheck` 8.** It causes HD1's young city: two years, a coal plant's tariff struck, two blocks unbuilt.
- (a) The hurdle, the bill and the price a kW, to 1e-9.
- (b) At the old hurdle's rent (the power-free carry x 1.33) the landlords refuse ("rent does not cover a new
  Low-Rise Apartments"), as main's hurdle did, and with the old hurdle switched back the same city orders 2 Studios.
- (c) At the hurdle less the bill they build.
- (d) The market's own unbuilt quote follows the formula door by door, and a block let in full at it makes the hurdle.

With the old hurdle as the default, 8 lines are red, the refusal among them. `HousingMarketCheck`'s unbuilt quotes
and `InvestCheck`'s quantity test now read the bill.

**The trace's 5 seeds on the mend** (0 2 3 6 7, the laptop, label PW8b5), medians, mend/PW8/main:

| | m240 | m300 | m360 |
|---|---|---|---|
| vacancy % | 18.1/31.6/17.2 | 22.4/36.9/20.3 | 19.9/36.6/15.8 |
| home capacity | 5,518/6,056/3,908 | 5,518/6,056/3,926 | 5,518/6,056/4,202 |
| people against main (geometric) | 1.18/1.16 | 1.16/1.17 | 1.15/1.16 |

By seed:
- Seeds 0 and 2: the overbuild is gone (18-21% empty against PW8's 32-38%; 1.20-1.25 homes a head, main's 1.08-1.24).
- Seed 3: the same on every tree.
- Seed 7: PW8's own path, 6,027 people at m240 against main's 3,066, and 11.5% empty.
- Seed 6: main's capacity (5,518 against 5,480), but its people leave (2,678 at m360 against 3,830), and it is 49.5% empty.

The vacancy is back to main's on 4 of 5 seeds; home capacity a head is 1.32 at m360 against PW8's 1.38 and main's 1.23,
so not all the way back. Later on these seeds the mend is 0.97, 1.00, 1.04, 1.06 and 1.18 of main at m720-m1199
(PW8 0.56, 0.45, 0.40, 0.37, 0.42). That is five seeds, which do not pair.

**The combined counterfactual** (the cap and the carry, 16 seeds), geometric means against main (MA3f's seeds 0-15):

| m480 | m600 | m720 | m840 | m960 | m1080 | m1199 |
|---|---|---|---|---|---|---|
| 1.00 | 0.91 | 0.69 | 0.73 | 0.73 | 0.76 | 0.79 |

Every month is inside the README's 1.5x; against PW8 it is t +0.6 to +0.7 from m840.

**The mend on 16 seeds** (the laptop, MA3f's seeds 0-15 as main), geometric means against main, Welch's t on the logs:

| | m480 | m600 | m720 | m840 | m960 | m1080 | m1199 |
|---|---|---|---|---|---|---|---|
| (b) alone (PW8b5) | 1.07 | 0.93 | 0.81 | 0.71 | 0.69 | 0.69 | 0.70 |
| t | +0.69 | -0.42 | -0.89 | -1.11 | -1.00 | -0.90 | -0.80 |
| (b) and the cap (PW8bc, scratch) | 1.13 | 1.07 | 0.85 | 0.82 | 0.84 | 0.81 | 0.78 |

- (b) alone, read every month (`rule.py`, the orchestrator's rule of 21:24): the lowest is 0.665 at m1124, and 30
  months, m1108-m1137, are under 0.67. On that rule it fails; the rule's FAIL branch is the fold below. Against PW8
  itself (b) is 1.15-1.20 from m720.
- (b) and the cap, every month: the lowest is 0.785 at m1199 and the lowest t -0.69; against (b) alone 1.05-1.20. The cap
  is not built: it was the counterfactual of §10, and the orchestrator's call was the fold.

**REV-PW8's P1 (mail a13a), at cb34e02df.** A currency reform left a class's `power` and `bill` in the old money, so a
reformed city's unbuilt quote was `(carry + power) x 1.33 - bill` in two currencies. `HousingMarket.redenominate()`
now scales them with the carry, and `validate()` holds them nonnegative. `HousingMarketCheck.powerThroughAReform()` causes a
modern town (a coal plant built and run 3 months, 32 unbuilt classes with power and a bill), reforms it 1000:1, and
reads power, bill and carry at 1/1000, the repriced quotes at 1/1000, and a save's twin equal; red before the mend.

## 11. The fold: a home draws the year's power (the orchestrator's calls of 21:24 and 21:48)

**The rule.** A city founded the 1900 way caps a home at the year's residential customer:
- a building's draw is scaled by min(1, the year's kWh a month / the building's kWh a door a month at full);
- the building's figure is its kW x 720 hours / its doors;
- from 1980's January, and in every city founded the default way, the scale is 1, to the bit.

A building under the year's figure draws its own: the Studio (72 kWh a door) from about 1938, the Low-Rise (286) from about
1958, the House (720) from about 1978. Two buildings are still over the series' 752 at its end and step at 1980's January:
the Large house (2,160 a door, since 1900) from a scale of 0.35, and the Large-home luxury tower (1,578, since 1931) from
0.48. The orchestrator's "after about 1980, nothing moves" keeps them there; a knot past 1980 would move modern cities.

**The series** (`consumption.json`'s `homeDraw`, kWh a residential customer a year; each knot January of its year,
linear between, the first knot's figure before it, no cap from the last knot's January):

| | 1912 | 1917 | 1920 | 1925 | 1930 | 1935 | 1940 | 1945 | 1950 | 1955 | 1960 | 1965 | 1970 | 1975 | 1980 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| kWh a year | 264 | 268 | 339 | 394 | 547 | 677 | 952 | 1,229 | 1,830 | 2,751 | 3,854 | 4,933 | 7,066 | 8,176 | 9,025 |
| a month | 22 | 22 | 28 | 33 | 46 | 56 | 79 | 102 | 153 | 229 | 321 | 411 | 589 | 681 | 752 |

- **1912-1955 [S18]:** Historical Statistics of the United States, Colonial Times to 1957 (Census, 1960), chapter S,
  series S 70, "Annual use of electric energy per residential customer". It is read off the PDF's text layer
  (census.gov, hist_stats_colonial-1957-chS.pdf, the table page's OCR, its digits checked against the column's order).
  Its sources are the 1912 Census of Electrical Industries, NELA and EEI. Its 1950 is 1,830; the brief's 154 a month is
  EEI's later 1,845.
- **1900-1911:** 1912's 264, carried back flat; 1917's 268 says the use barely moved. The Census of 1912 is the first count.
- **1960-1980 [S19]:** the brief's EEI figures. The Statistical Abstract of the United States 1982-83, no. 998, prints the
  same series, residential average kWh used per customer, from EEI's Statistical Year Book, in thousands: 3.9, 4.9,
  7.1, 8.2 and 9.0. Each knot rounds to its figure. It was read from the Internet Archive's OCR of the 1982-83 Abstract;
  census.gov's own scan has no text layer.

**The seam.** `RealEstate.drawScale(t)`, overriding `Sector.drawScale(t)` (1), is the only scale. `Sector.powerBought()`
and `plannedPowerBought()` multiply by it, so everything reading through them moves alike:
- the grid's load and billed draw (`ServicesManager` 77, 83);
- Real Estate's utility bill (`EconomyManager` 288, 304);
- the homes' bill (`Game.measureHomePower`, `HomePower`).

The raw readers multiply by it by hand:
- the carry's power, and so the hurdle and the bill a new home's tenant pays (`EconomyManager.housingCarryParts`);
- the market's bill (`HousingMarket.Forecast.take`);
- the unbilled homes' load (`ServicesManager`, through the registry's Real Estate).

Game hands Real Estate the year live: `homeKwhAt(month)` when `foundedUnfitted()`, infinity otherwise. Nothing is saved,
so a load reads its own month and founding.

Left at the building's figure:
- the build card's "Electricity" line, which is the building's nameplate kW;
- `NewUnit.powerBought()`, which only the power a building makes reads, and no home makes any;
- the planners' pending loads (`BuildAdvice` 813 and 866, `AdviceValueOracle`, `WorksValue`), which add the nameplate of
  what is about to be built when they size a plant. A home about to be built before 1980 counts there at its full draw.

**The check: `HomePowerCheck` 11.** A village founded the 1900 way is played to January 1930: 360 months, 59 s on the laptop.
- (a) The year Real Estate hears is the 1930 knot over 12.
- (b) Every home building is over 1930's 45.6 kWh, all 14 of them. Each draws the series a door at full, and Real Estate's
  draw of each is the building's scaled alike.
- (c) Each cell is measured at the year's draw, the scale worked in the check from the series and the building:
  45.6 kWh a home a month at full.
- (d) A House's carry counts the year's kWh at the tariff.
- (e) At 1960's series the Studio and the Low-Rise draw their own, to the bit, and the House the series.
- (f) The series' ends: 22 kWh in January 1900, 750.9 in December 1979, none from 1980.
- (g) The default town draws every building's own, settled and planned, to the bit.

With the seam off (`drawScale` returning 1), 5 lines are red: (b) twice, (c), (d) and (e). There a 1930 home drew
500.9 kWh a month at full against the series' 45.6.
- The homes' power was 0.59% of the households' spending in that month with the seam off, and 0.094% with it on.
- The two villages are not one path: 1,083 homes with the seam off, 1,663 with it on.

### The pick at 39d649b7c, and its reds

The pick is ALL, 317 harnesses on the box: exit 4, three harnesses NEW red. The rest of the reds are main's, by
`docs/notes/gate.txt` and `docs/notes/known-reds.txt`.

- **SectorPictureCheck 3, the big city:** "the store-gap fixture has a drawn goods feed with named home sellers", none.
  The fold moves the big city's path, and it passes at cb34e02df, before the fold. The fixture is restated across the
  cities: each city runs it where it has such a feed and notes where it has none, and one line asserts that a city had
  one. On the laptop the young town caused it (Automotive, Fabricated steel) and the big city had none.
- **Forms1900Check 14, three lines:** the expenses, the saving and the cells' fixed bills, −1.16 against the home fuel's
  0.58. The twin, its lamp share 0, is on the grid, and since PW8 its households pay the homes' power; the lamp-lit
  town pays none. Restated:
  - the expenses and the saving rise by the bill, less the power the lamp-lit homes do not pay;
  - the fixed bills rise by the bill the settled cells were handed, less the difference in the cells' settled power
    bills, to a part in a thousand. The settlement shares a cell's bill over the families' count
    (`Game.housingCellCount`), which is not the cell's households to the bit: the gap was 9e-5 of the figure;
  - a fixture line: the twin pays the homes' power and the lamp-lit town none.
- **AuctionCheck 7, two lines, main's:** "...so a two-year sale opens a NEW line" and "...a piece more, the old line not
  touched, and the new one is the benchmark now". Main 5cd5e72ee (0.9.305) fails them word for word on the laptop.
  AuctionCheck is nightly, so no pick had run it. A probe on main, the lineup city and section 7 alone:
  - at m61 the bank has room for 22,255 of the city's paper, so HF1's `handRoom` hands nothing;
  - by m63 its equity has fallen from 934.8 to 492.9 and its room to 0;
  - the two-year sale past the edge, at m64, opens a new line but draws 84.1 of the 253.6 asked at a stop of 4.35%,
    and the short quote books nothing (its face 0).
  Queued as AUL1, the two lines in the ship file's known reds.

**The playtest with the fold, on the box.** LongPlaytest passes:
- the median modern year is 2.79%, in the 1-4% band;
- 1910 is 0.38%, 1920 0.73% and 1930 0.57%; the box's 18:18 run, before (b) and the fold, had 8.01% in 1930 and a
  median of 2.57%;
- the final population is 1,666,437, and its findings are "Nothing".

A laptop run of the fold is void: its classes were copied from a `target/classes` the mutation run had left with
`drawScale` returning 1, and it matched the control's 6.18% median to the digit. A batch-check that mutates leaves the
classes mutated until the next compile.

## 12. The mends after REV-PW8's delta at 30e2a6531 (the orchestrator's calls of 02:11)

REV-PW8 found three P1s. Its reform P1 was mended, and SectorPictureCheck 3 still causes its condition.

**1. Forms1900Check 14's fixed bills, back at 1e-6.** The count was not the cause. Billed over the cells' own
households in place of the families' count (`Game.housingCellCount`), the figures were the same to the digit: at the
settlement the two counts are one. A scratch probe replayed the section cell by cell, (the fixed bills' rise) less (the
bill handed less the power), and the whole residual, 9.98478e-05, was in one cell, ELDER_ALONE:UNSKILLED, short of cash
in both towns (unfunded 0.0049 and 0.0061 a household). Its cash went to the twin's power first, and it paid that much
less of its card's minimum (`Household.settle()`: the minimum is paid out of what the fixed bills leave), which the fixed
bills hold. The identity takes the card's minimum the twin's short cells paid less (`Forms1900Check.cardMinimum()`):
9.98478e-05, the residual to the digit. Without it the line is red at 1e-6 (REV-PW8's run on 30e2a6531); with it, green
on the laptop, Forms1900Check whole, no FAIL. The bound is 1e-6.

**3. The law restated: one ratio for every home** (`RealEstate.drawScaleAt`). The fold capped each building at the
average customer, min(1, series / the building's own kWh a door), so a building over the average met its own draw only
when the cap ended at 1980: the Large house stepped from 751 kWh a door a month to 2,160, the tower's average from 751
to 1,578. Now the series is the average customer, and the year scales every home by the same ratio:

    scale(month) = min(1, series(month) / REF),   REF = 10,791 kWh a year (RealEstate.HOME_DRAW_REFERENCE_KWH_YEAR)

REF is EIA's average residential customer in 2022 ("How much electricity does an American home use?", 899 kWh a
month), HDY1's reference. The series runs on past 1980 on EEI's series as the Statistical Abstracts print it, until it
reaches REF:

| | 1980 | 1985 | 1990 | 1995 | 2000 | 2002 |
|---|---|---|---|---|---|---|
| kWh a year | 9,025 | 8,900 | 9,500 | 10,000 | 10,700 | 10,900 |
| source | S19 | S20 | S21 | S21 | S21 | S21 |

- [S20] Statistical Abstract 2000, no. 969 (EEI): residential average kWh per customer, thousands, 9.0 in 1980, 8.9 in 1985.
- [S21] Statistical Abstract 2008, no. 916 (EEI): 9.5, 10.0, 10.7, 10.5 and 10.9 in 1990, 1995, 2000, 2001 and 2002.
  2002 is the first year at or over REF; 2001's dip lies between the knots.

Linear by month between knots, the ratio reaches 1 in December 2000 (month 1212) and stays 1; from 2002's January the series is
infinity and the ratio 1, so nothing moves at the last knot. A Large house draws three Houses' power in 1930 as today.

**2. Homes not yet standing enter the forecasts at the draw they will be billed.** `NewUnit.drawIn(game, months)` is
the unit's draw times `RealEstate.drawScaleAt(t, the month it stands)` (`NewUnit.standsIn`: now plus the months, rounded
up). It is taken by:
- the grid's forecast, the proposed units (`BuildAdvice.powerSupplyDemand`, 813);
- the wires' (`BuildAdvice.gridSupplyDemand`, 866);
- the works' pending loads (`WorksValue.pendingPowerLoad`, the held draws scaled at the forecast's month);
- `AdviceValueOracle`'s three mirrors (the pending loads by date, the pending at `at`, the stock's new units);
- the build card: `BuildCard.Figures.drawWhenOpen()`, the draw at the month the quote opens it (a standing card's now),
  and the screen's Electricity line shows it with the nameplate beside it, "24 W, of its 1.0 kW" on a House in 1900
  (`BuildScreen.electricityWords`).

Left as they were:
- the running cost of a unit (`BuildAdvice.runningNow`, `BusinessInvestment` 1804, `AdviceValueOracle.gross`), the power
  price times the building's kW: a cost, not a load;
- the standing homes in a dated forecast: this month's draw (`plannedPowerBought`) times the forecast's trend
  (`Ahead.scale()`), as every standing load. The trend is read from the city's own demand, which carries the series'
  rise.

**The check: `HomePowerCheck` 11, restated.**
The village founded the 1900 way, played to January 1930 (361 months, 61 s on the laptop):
- (a) the year Real Estate hears is 1930's knot over 12, 45.58 kWh a month;
- (b) all 14 home buildings draw their own kWh a door times one ratio, 0.0507 (45.58 of 899.25), to 2e-16, and Real
  Estate's draw of each is its building's scaled by it; a Large house's door draws 109.5 kWh a month against a House's 36.5;
- (c) each cell is measured at the year's draw, 23.97 kWh a home a month at full;
- (d) a House's carry counts its power at the year's draw at the homes' tariff;
- (e) at 1960's series the Studio, the Low-Rise and the House draw one share, 0.3571;
- (f) the first knot carried back flat; the last knot, 2002's 10,900, is at or over REF and every knot before it under;
  907.6 kWh a month in December 2001, then none;
- (g) the default town draws every building's own, to the bit;
- (h) **new, nothing steps:** the House, the Large house and the tower, month by month from January 1900 to 2003,
  across 1980, the crossing and the last knot: a door's change is within its building's draw times the series' own step
  over REF (to 4e-13, rounding). The largest months: the House 2.37 kWh a door, the Large house 7.12, the tower 5.20.
  1980: the House 601.2 then 602.2, the Large house 1,803.7 then 1,806.5, the tower 1,317.7 then 1,319.8; 2002: 720,
  2,160 and 1,578 on both sides. The fold's (f) line, which asserted only that the series ended at 1980, is restated
  to this;
- (i) **new, forecast and billed:** a House ordered in the 1930 village opens in a month. Before it opens, its draw
  pending in the works' forecast, proposed in the grid's, on its card and as a new unit is 0.050891 kW each; played
  to the month it opens, its tenants are billed 0.050891 kW, of its 1 kW nameplate.

Red before: with the fold's per-door cap back in `drawScaleAt` and the forecasts at the nameplate (`drawScaleIn`
returning 1), 13 of 153 lines are red on the laptop: (b) three times, (c), (d), (e), (h) five times and (i) twice. (h):
the Large house 907.6 then 2,160 kWh a door at the last knot's January, the tower 907.6 then 1,578, and the House
0.59 kWh past the step where it met its own draw. (i): pending, proposed, card and unit 1.000 kW against 0.0636 billed.

`HomePowerCheck` all ok, 153 checks, on the laptop.

**The runs at ec7653441** (the mends' model; main's 0.9.306, UXE3, merged after at bba440626, is interface only).

*LongPlaytest, on the laptop (the box held by UXE3's gate and the night run): red, one line.* "the median modern
year's homes' power is outside its band": the median of 1999-2024 is **4.27%** (the band 1-4%), none over 8.71%. By
year: 1910 0.22%, 1920 0.39%, **1930 0.30%**, 1940 0.43%, 1950 0.75%, 1960 1.50%, 1970 2.47%, 1980 2.87%, 1990 3.00%;
1999-2012 3.56-4.39%, 2013-2016 5.41-7.42%, 2017-2024 4.62-5.90%. The fold's box run had 2.79%, and 1930 0.57%.
- The draw is not what moved it: from December 2000 every home draws its building's own under both laws, and the
  modern homes draw 323-356 kWh a month here against 212-365 on this batch's earlier paths.
- The price is: in 1999-2003 the tariff is 1.06-1.13x the kept cost, and the share is already 3.6-3.8%. From 2005
  the dearest plant that ran is a Small Steam Station, 7 to 12 months a year, and the tariff is 1.66-1.82x the kept
  cost. 2013-2016 are the years past 5%. This is PWP1's grid and HDY1's price level, on another path.

*The 16 seeds* (the laptop, AUTO2 seeds 0-15 to m1200, label PW8m, 23.9 min), geometric means against main
(MA3f's seeds 0-15), Welch's t on the logs, beside the last two readings:

| | m480 | m600 | m720 | m840 | m960 | m1080 | m1199 |
|---|---|---|---|---|---|---|---|
| (b) alone (PW8b5) | 1.07 | 0.93 | 0.81 | 0.71 | 0.69 | 0.69 | 0.70 |
| (b) and the bill held at 2% before 1970 (PW8bc, scratch) | 1.13 | 1.07 | 0.85 | 0.82 | 0.84 | 0.81 | 0.78 |
| **the mends, one ratio (PW8m)** | 1.32 | 1.03 | 0.71 | 0.61 | 0.60 | 0.57 | 0.54 |
| t | +2.69 | +0.16 | -1.38 | -1.56 | -1.32 | -1.29 | -1.28 |

- Read every month (`rule.py`, the orchestrator's rule of 21:24), m480-m1199: the lowest ratio is 0.540 at m1199 and
  the lowest t -1.63 at m806; 442 of 720 months are under 0.67, from m758. **On that rule it fails.**
- Against (b) alone the mends are 1.23 at m480 (t +1.82), 1.11 at m600, then 0.88, 0.86, 0.86, 0.82 and 0.78 (t
  -0.37 to -0.49): no lag closed by the year's draw past m600.
- What the seeds pay (medians, the homes' power over the households' spending): the mends 0.24% at m360 (1930), 0.41%
  (1940), 0.98% (1950), 2.17% (1960), 3.62% (1970), 3.59% (1980), 4.10% (1990), 3.85% (1999). PW8bc held 1.99% to
  1970, then 3.44-3.94%; (b) alone 5.5-6.4% to 1970, then 3.5-4.1%. The young city's lag opens in 1950-1960 (main
  grows 3.3 times, PW8bc 2.4, the mends 1.8), when the series climbs from 0.17 to 0.36 of today's customer and the
  share from 1% to 2.2%; by 1970 it is 3.6%, the modern share.
- The fold itself (min(1, series / the building's own)), read on the 16 seeds at 30e2a6531 for the record only (the
  orchestrator's call of 03:23: the one-ratio law stands, on continuity): 1.19, 1.21, 0.91, 0.76, 0.76, 0.71, 0.69 (t +1.85
  to -0.83). By `rule.py` the lowest is 0.683 at m1117 and the lowest t -0.95, with no month failing. Its homes' power is 0.41%
  of spending in 1930, 0.66%, 1.49%, **2.88% in 1960**, **3.61% in 1970**, then 2.67-3.78%: the same modern share in 1970.

## 13. The tariff at the cost of service (the orchestrator's calls of 03:23 and 03:29)

**The call.** RateCase's tariff sits at the cost of service, a revenue requirement over the kWh sold, instead of (C)'s
offer of the dearest plant that ran. It keeps (C)'s "never a short block's VOLL" and its yearly setting. The size was
mailed first (about 200 lines). The go of 03:29 chose the planner's rate and life, and added the used-and-useful half.

**What "kept cost" held** (`getCostOfServiceBeforeScarcity()`): the payroll, the fuel and variable upkeep as paid, the
fuel's freight, and the wires' capital and repairs. It had no plant's capital. The game keeps no book and no age for a
plant: `BalanceSheet` and `BuildingManager.getBookValueByCategory()` hold a gross book with no depreciation.

**The rule** (`UtilitiesHandler.getTariffPricePerKwh()`): the plants' month (`getPlantsCostOfService()`) over the kWh
delivered (served less the losses, so over the lines' losses), plus the long and the street wires a kWh as before. The
plants' month is the sum of three things:
- The plants' payroll: the electricity payroll less the grid units' posts, which the wires carry.
- What the plants that ran spent on the kWh they made in the struck dispatch (`Book.plantsRunning`): each fuelled row's
  kWh at its offer, which is its fuel, the fuel's freight and its variable upkeep (`marginalOf()`), and a hydro
  station's kWh at its upkeep. It is struck from the dispatch's own rows, not the fuel bill as paid: the bill is paid at
  the top of the next month, a month behind, and the rule stays all of one dispatch (REV-PW8's P1-1).
- The standing plants' capital and repairs (`UtilitiesHandler.plantCosts()`, struck with the book), at the used and
  useful share (`getUsefulShare()`).

The capital and repairs:
- **The book.** With no book or ages kept, each plant past the substations stands at its replacement cost: its structure
  with the builders' tax, the measure `Substations.costs()` already values the wires at.
- **The annuity.** That value over `BuildAdvice.lifeFactorAsPriced()` months is a level annuity: the depreciation and a
  return on the declining book, averaged over the life. This is the planner's own factor, the city's 20-year debt-market
  rate less expected inflation over `LIFE_MONTHS` (240), so the tariff recovers the capital the planner weighed. It is
  read at the market as last priced: pricing it at the strike would move the month's later reads. A real rate goes with
  a book at today's prices; a nominal one would count the inflation twice.
- **The repairs**: `repairsPerYear()`, a month of it, as for the wires.

**Used and useful.** The plants' capital and repairs count up to the year's peak hour of the struck draw (`PLAN_PEAK_HOUR`)
with `USEFUL_RESERVE` over it. That dial is `PowerDispatch.RESERVE`, NERC's 15% reference margin, with Bonbright on the
used-and-useful test above it. The need is taken over the firm kW the city stands: the founding grid, the works, and each
plant at its credit at the city's variable share (the planner's firm supply, before the posts' fill). The share is
pro rata when the city stands more, and all of it when it stands less.

**What stays the same:**
- The founding grid makes its kWh at nothing.
- The works' purchased power stays out of the cost (it is bought at the clearing price, VOLL's blocks with it), and in
  the kWh.
- The dearest offer stays in the book as an observation, and LongPlaytest names the plant.
- No save format change: two book fields, and an older save reads none until its next strike.

The planner's reads are unchanged. The utility's income still takes exactly what the homes are billed.

**The check.** `HomePowerCheck` is all ok, 157 checks. Section 1's rule line, 7(i) and 7(k)-(n) are restated:
- (k) has no plant, and the cost of service as kept.
- (l) builds one Small Steam Station in the bare city. Its capital is 0.599 a month on a book of 99.67, against
  depreciation of 0.415 and a month's return of 0.324, a real rate of about 3.9%.
- (m) overbuilds the bare city with 21 stations (25,393 firm kW against a need of 145). 99.4% of their capital and
  repairs is disallowed, and a handler standing under its need lets all of it in.
- (n) keeps the struck dispatch's running and capital across a redispatch and a Gson save.

Red before: with the useful share held at 1, 7 of 157 are red, among them (m)'s two lines, (l)'s rule and 7(i). In the
live towns the 325 MW coal plant is let in at 0.139 of its capital in the plain town, and at all of it in the dear one
(65 of 74 months let in at part).

**The three readings, beside the old ones** (code at 8556e4927).

*LongPlaytest, on the box: green.* The old tariff's run on the box, at d5099d4be, reads to the digit what the laptop's did.

| | median 1999-2024 | 1930 | 1940 | 1950 | 1960 | 1970 | 1980 | 1990 | 1999-2024 |
|---|---|---|---|---|---|---|---|---|---|
| the dearest offer (d5099d4be) | **4.27%** (red) | 0.30% | 0.43% | 0.75% | 1.50% | 2.47% | 2.87% | 3.00% | 3.56-7.42% |
| the cost of service (8556e4927) | **2.13%** | 0.37% | 0.69% | 1.06% | 2.04% | 3.47% | 3.79% | 2.67% | 1.98-2.36% |

- The modern tariff is 1.58-1.79x the kept cost a kWh.
- The plants' capital is 64-69% of their cost of service, and 57-59% of it is let in.
- A plant ran every month; the dearest was a Diesel Station or a Small Steam Station.
- No year is past 8.71%.
- The playtest's 1960-1980 shares rise against the old tariff's.

*The bill in the 16 seeds* (medians, the homes' power over the households' spending), against the real ~2%:

| | 1930 | 1940 | 1950 | 1960 | 1970 | 1980 | 1990 | 1999 |
|---|---|---|---|---|---|---|---|---|
| the dearest offer (PW8m) | 0.24% | 0.41% | 0.98% | 2.17% | 3.62% | 3.59% | 4.10% | 3.85% |
| the cost of service (PW8c) | 0.23% | 0.37% | 0.74% | **1.42%** | **2.70%** | 3.18% | 2.93% | 3.00% |

*The 16 seeds against main* (the laptop, AUTO2 seeds 0-15 to m1200, label PW8c), geometric means against MA3f's seeds 0-15:

| | m480 | m600 | m720 | m840 | m960 | m1080 | m1199 |
|---|---|---|---|---|---|---|---|
| the dearest offer (PW8m) | 1.32 | 1.03 | 0.71 | 0.61 | 0.60 | 0.57 | 0.54 |
| **the cost of service (PW8c)** | 1.27 | 1.04 | 0.73 | 0.57 | 0.54 | 0.50 | 0.46 |
| t | +2.70 | +0.20 | -1.26 | -1.77 | -1.60 | -1.57 | -1.57 |

- By `rule.py` the lowest ratio is 0.457 at m1199 and the lowest t -1.80 at m851. 444 of 720 months are under 0.67, from
  m756. **It fails.**
- The median city is ahead of the dearest offer's from m720: 25,149 people against 19,384, 34,880 against 33,354, and
  51,703 against 47,320 at m960 (main 37,862, 60,528 and 76,738).
- The geometric mean is set by the seeds that stall. At m1199, the seeds under 30,000 people:
  - main 1 (seed 1);
  - the dearest offer 4 (1, 10, 13, 15);
  - the cost of service 5 (0, 1, 10, 13, 15);
  - the fold 2 (1, 13).
  Seeds 10 and 15 hold at 5,000-7,000 people from m600, while main's grow on. The bill's level alone does not account
  for it: the cost of service's bill is under PW8bc's held 2% through 1960, and its mean is lower (0.46 against 0.78).

## 14. The firm kW at the posts' fill, and the stall's trace (the orchestrator's calls of 04:37 and 04:45)

**The mend (REV-PW8's delta at b71efc337, P1).** The useful share's firm kW was the plants' whole output at their
credit, while the dispatch counts each plant at `BuildAdvice.firmFill(staffing)`. The share's firm kW is now the struck
dispatch's own (`UtilitiesHandler.getStruckFirmKw()`, the `DispatchRecord`'s `firmKw()`). That is the build advice's firm
supply as the dispatch read it, and the Services screen's "Firm capacity": the founding grid, the works, and each plant
at its credit and its posts' fill. It is read, not recomputed, and it is saved with the dispatch. `plantCosts()` now
keeps only the capital and the repairs.

**The check.** `HomePowerCheck` is all ok, 159 checks. Section 7(m) is a caused partial staffing: the bare city stands 21
Small Steam Stations, and its people fill 0.096 of their posts (exact half staff is out of reach in the bare city: 2
stations are 0.381 staffed, 4 are 0.292). The struck firm kW is 11,481, the planner's to the digit, against 25,393 at
full staff. 98.4% of the plants' 14.51 a month is disallowed, against 99.3% at full staff. 7(l)'s handler under its
need and 7(n)'s save read the firm kW from the dispatch. Red before: with each plant counted at full staff in the
dispatch's firm supply, 4 of 159 are red.

**The trace (the go of 04:37): seeds 10 and 15, both trees, m480-m600.** It is a scratch probe on `Ensemble.main` with
`LongPlaytest.passiveObserver`, matched to the digit first: main's seeds 10 and 15 read MA3f's CSVs to the digit, and
PW8's seed 10 reads PW8c's to m644 (the mend parts seed 15 at m74, by 1e-9).

The mechanism is one chain, and it is the same in both stalled seeds:
1. The treasury runs broke: about 0 from m415 in seed 10, and below 0 from m400 in seed 15.
2. The test player buys ground from cash, or with a bond it can service (`LongPlaytest.fundGround`'s `canService`: a
   year of debt service within a quarter of the tax income). Every ground bond it asks is refused, on main's path too.
3. The free land runs out: seed 10 has 2.7M sq ft at m410 and 2,090 at m520; seed 15 has 2.2M and then 4,367.
4. Real Estate and Agriculture decide "no land", the jobs stay flat, the homes empty, and the city holds at
   5,000-7,000 people.

Main's seed 10 refills its cash (1,218 at m430, 2,250 at m440), buys room, and keeps 0.5-4.9M sq ft free.

The four channels named in the go, at seed 10's juncture (m425-m480):
- The homes' bill is about 0.5 a month and Real Estate's power about 0.03, against a budget gap in the tens.
- Hurdle (b) is not the refusal: Real Estate's reason is "no land".
- The plants' build did not drain it: m409-m418's spend was the works' schools, on both trees.

The gap is broad, means a month over m425-m480, PW8 against main:

| business profit tax | capital gains | fund transfer | land sales | sales tax | industrial tax | utility income |
|---|---|---|---|---|---|---|
| 7.6 / 45.6 | 14 / 32 | 10 / 27 | 0.4 / 16 | 1.4 / 10.8 | 2.3 / 11.3 | 18 / 23.5 |

The trap is main's: the test player's ground rule with a broke treasury, which main's seed 1 meets too. PW8 puts more
seeds into it. In the 16 seeds, the share of months broke (cash under 100) over m400-m840 is:

| | the seeds that stall | the rest | all | seeds past 0.4 |
|---|---|---|---|---|
| main (MA3f) | 0.72 (seed 1; seed 15 is 0.52) | 0.08 | 0.12 | 2 |
| the cost of service (PW8c) | 0.92 | 0.12 | 0.32 | 6 |
| the dearest offer (PW8m) | 0.94 | 0.12 | 0.27 | 5 |

That is suggestive and not significant (Fisher p about 0.2 on the seeds past 0.4). The budget's revenue a head is lower
before the stall, but not significantly: medians 38.4 against 44.7 (x1000) over m120-m300 (Mann-Whitney p 0.14), equal
over m300-m420 (p 0.91), and 57.2 against 60.4 over m420-m600 (p 0.21). No single PW8 channel is shown large enough to
own the broke treasury. The stall is not mended: the orchestrator calls it.

**The call (05:40).** The trap is main's, queued as YTR1. PW8 is not held for it: the 21:24 rule's geometric mean is
read through the trap, and a PW8 change that does not move a non-stalled seed's path off main's is not a lag.

*The seeds that never stall* are the 11 that no run leaves under 30,000 people at m1199 (2-9, 11, 12, 14; out are main's
1 and PW8c's 0, 1, 10, 13, 15). Their median people, PW8 against main:

| | m480 | m600 | m720 | m840 | m960 | m1080 | m1199 |
|---|---|---|---|---|---|---|---|
| main (MA3f) | 6,656 | 10,265 | 38,609 | 60,936 | 78,304 | 124,250 | 198,453 |
| the cost of service (PW8c) | 7,985 | 13,689 | 26,767 | 46,129 | 71,291 | 110,436 | 172,978 |
| the dearest offer (PW8m) | 7,493 | 13,211 | 30,436 | 49,913 | 85,799 | 138,816 | 218,041 |
| PW8c's geometric mean against main | 1.31 | 1.24 | 0.94 | 0.80 | 0.81 | 0.81 | 0.83 |
| its t | +2.66 | +1.83 | -0.57 | -1.41 | -1.16 | -1.24 | -1.00 |
| its seeds ahead of main (of 11) | 9 | 7 | 6 | 4 | 4 | 4 | 5 |

- The median city is ahead of main's to m600, and behind it from m720, by 13-31%.
- The geometric mean is 0.80-0.83 from m840: above the rule's 0.67, and t is no lower than -1.41.
- (13's "the median city is ahead" is against the dearest offer's, not main's.)
- The orchestrator's reading (05:43): the 17-20% trail is inside the ensemble README's 1.5x, so it is not a finding. A
  real bill of 2-3% of spending is a real drag on a young city. It does not hold the 80.

## 15. LongPlaytest red at 4.59%, and the young city's trace (the orchestrator's calls of 05:47 and 05:50)

**The red.** LongPlaytest on the box at a6f5e37fa (the mend, with main merged) is red, and new. The median modern year
is 4.59%, outside its band of 1-4%. The years 1930-1980 read as at 8556e4927, and 1999-2024 is 4.3-5.2% against about
2%. The tariff is not the cause: it is 1.27-1.36x the kept cost a kWh. The city is: it holds at 7,000-8,000 people
from m601 to m1603 with the treasury at or under 0, and ends at 33,507 with -51.7M. d5099d4be's city sat in the same
place from m598 to m1034 and ended at 335,179. Main's own playtest city never goes there (UXE2-audit: m590 2,592,
+161k), and ends at 1,386,345. No 80 plays a tree whose hard check is red.

**The trace, m1-m600, both trees** (scratch probes on `LongPlaytest.main` with `-Dplaytest.months`, and on
`Ensemble`'s AUTO2 seed 10). Each was matched to the digit first: the playtest's checkpoints to the box's, and seed 10's
CSV to PW8c's and MA3f's.

1. *Main's rent carries the power.* In main's playtest city, Real Estate's power a door is 1.5-3.4x its rent a door
   through m600, and its operating income is negative (-0.85 at m400). It builds no home: 917 doors from m120 to m600,
   47-77% let. PW8's power is 0.1-13% of the rent; its homes go from 716 to 2,006, 86-97% let, and it has 2.8x the people
   at m600. In seed 10, main's ratio is 2.8-4.2 to m240, and its homes hold at 769 from m180 to m360, against PW8's
   1,161.
2. *Main's treasury takes a margin through the utility.* The utility's income a head (x1000) is 4.0-6.5 against PW8's
   0.6-2.1 (seed 10: 4.9-10.4 against 3.6-7.3), in budgets of 35-80 a head.
3. *The switch is the test player's.* `GovernmentPlayer`, unchanged by PW8, reads wealth in years each January:
   (treasury + fund + the fund's holdings at market + the vault, the foreign reserves, less debt) over revenue. Past
   `RICH_MIN` (2) it cuts the profit tax 5 points and the sales tax 2, and raises pensions and EI 5.
   - The playtest city on PW8's tree fills its vault from m326 (207, then 18,199, then 33,478), at 9.8-22 years. By
     m398-m410 the profit and sales taxes are 0, pensions 0.65-1.00 and EI 0.80-1.00, and the treasury's cash is -17 to
     -145 from m409. Main's playtest city has no vault and negative wealth, and holds at 30% and 15%.
   - In seed 10, both trees cut to 0 by m350. PW8's vault (8-16k against 4-10k), and its fund holdings' quotes past 10x
     (3.8e11 at m350), keep it rich longer: main raises its taxes at m422, PW8 only at m446.
   - With those taxes at 0, `canService`'s quarter of the tax income refuses every ground bond. Then the land runs out
     (section 14).

The reading mailed (06:12): the rent hypothesis holds, and PW8's faster growth is the real law. The utility's margin
is real but small. The broke treasury is the test player's wealth rule, which counts the reserves and the fund at
market and gives the taxes away while the treasury's own cash is nil. Why PW8's vault fills is not traced.

## 16. YTR1 folded in (the orchestrator's call of 06:13), and the readings

**The fold.** Only the playtest uses `GovernmentPlayer`: LongPlaytest's run loop, `runPlayer`, and the ensemble through
it. Game never calls it, and no player can switch it on. The fix reads the treasury's own position, `positionYears()`:
- the treasury's cash, plus the fund's cash and its holdings at book (`fundHoldingsAtBook()`), less the debt
  GovernmentView counts, over the year's revenue;
- the vault's foreign reserves left out, since they are the reserves, not money the treasury can spend;
- and nothing given back while the cash is under `CASH_MONTHS` (1) of `Game.monthOfSpending()`, the month of net cash
  flows Canada's Department of Finance holds.

The fund at book:
- each company's shares at the lower of the register's fair value (`Exchange.fair()`) and the fund's mark;
- the bonds as held and the preferred at par;
- the warrants at nothing.

The fund keeps no cost for its shares. The register's fair value is the nearest it has to a book, and the lower of book
and market is the prudent count. The warrants came free with the preferred, and it is their mark that spiked.

`GovernmentPlayerCheck`'s new section causes the three readings that misled the old rule:
- a full vault with no cash cuts no tax;
- the fund's cash alone gives nothing back until the treasury holds its month;
- a rescue struck at 1e-12 puts 3.88e12 of warrants on the premise, and the position counts none of them.

With the old rule put back the check is red on 13 lines.

**WRT1, sized.** The quote is `Game.fundWarrantsValue()`, `bank.warrantValue()` at the bank's mark. `Bank.issuePreferred()`
gives the fund WARRANT_SHARE x par / last month's price shares, valued undiluted. So a rescue bought near the bank's floor
price (4.69e-11 at m390 in seed 10) gives a count out of all proportion to the bank's 3.2e6 shares. Queued in the ship file.

**(a) LongPlaytest, the folded tree.** It passes on the box and on the laptop, its findings "Nothing":
- the median modern year 1.65% (laptop 1.66%), 1999-2024 at 1.31-2.29%, none past 8.71%;
- 1910 0.23%, 1920 0.46%, 1930 0.37%.

The city escapes the trap:
- 4,338 people at m263, then 9,797 at m604 with $24.9M in the treasury;
- 22,549 at m754, 45,877 at m1060, 132,354 at m1307 (the two machines alike to here);
- 3,782,229 at the end on the box, and 3,125,631 on the laptop.

The red run held at 7,000-8,000 people from m601 to m1603 and ended at 33,507. Main's ended at 1,386,345.

**(b) PW8 with the fold against main with the fold alone**: 16 AUTO2 seeds to m1200, both on the laptop. The
control is main 5cd5e72ee with the same `GovernmentPlayer` copied in. The 21:24 rule fails no month in m480-m1199. The
lowest ratio is 1.027 at m972, and the lowest t +0.08.

| | m480 | m600 | m720 | m840 | m960 | m1080 | m1199 |
|---|---|---|---|---|---|---|---|
| ratio | 1.28 | 1.12 | 1.28 | 1.17 | 1.03 | 1.08 | 1.12 |
| t | +2.19 | +0.63 | +1.04 | +0.58 | +0.10 | +0.22 | +0.32 |

**(c) Main with the fold against main**: the control is MA3f, main's 80's seeds 0-15, run on the box. The rule fails
no month. The lowest ratio is 0.860 at m819, and the lowest t -0.52.

| | m480 | m600 | m720 | m840 | m960 | m1080 | m1199 |
|---|---|---|---|---|---|---|---|
| ratio | 0.99 | 0.98 | 0.90 | 0.87 | 0.97 | 0.97 | 0.96 |

**The broke share**, the months m400-m840 with the treasury's cash under 100, over the 16 seeds:
- main 0.12, with seed 1 at 0.72 and seed 15 at 0.52;
- main with the fold 0.01;
- PW8 with the fold 0.02, its highest seed 10's 0.15.

**The harnesses that play the player.** BondPremiumCheck, GroundSkipCheck, HousingDoorCheck, OrderDoorCheck and
Village1900Check pass on the laptop. CreditCrunchCheck's section 4 is red on one fixture line, "the hand order has actual
replacement demand from removed homes", alike on the box and the laptop:
- the seed-13 town ends the crunch short of homes (m270: 595 households, 444 homes, 161 doubled up);
- the doors the fixture retires fall short of the order's 378 (6 Low-Rise Apartments of 63);
- the lender passes 4 of the 6 on the twin, so main's two CCF1 lines pass.

Main with the fold alone ends at 625, 463 and 212 and passes whole. This is CCF1's case: section 4 hangs on the town's
homes balance. Filed under CCF1 in the ship file, as MA3's two lines were.

## 17. The FRESH 80 (the orchestrator's go of 07:54), REV-PW8 SHIP on delta-8

**The run.** Label PW8f at 3f3df21ba, on the gate box (Java 21.0.13), 80 of 80 runs in 31.2 min. It is scored against
`docs/ensemble/0.9.303.md` (MA3f), and the record is `docs/ensemble/PW8.md`, which replaces section 9's.
**Verdict: PASS, hard criteria 10 of 10** (M1 and F1 in every policy); 23 of 26 criteria (1 retired, not counted).

| policy | criterion | PW8f (fresh) | PW8 (section 9) | 0.9.303 |
|---|---|---|---|---|
| AUTO2 | A1 inflation m240-end | 2.68%, 13/16 in band, PASS | 2.68%, 15/16, PASS | 2.54%, PASS |
| AUTO2 | A2 longest spell of yoy > 10% | 22 [12-34], FAIL | 18, FAIL | 23, FAIL |
| AUTO2 | A3 deflation spell | 0 [0-6], PASS | 0 [0-10], PASS | 0 [0-16], FAIL |
| ZERO_HOT | H2 | -1.19%, 14/16 below, PASS | - | -1.14%, VACUOUS |
| SHOCK | K1; K2 | 20.40%; 1.59% and -0.27%, PASS | 20.49%; PASS | 20.89%; PASS |
| HIGH | R1; R2; R3 | -3.87%; +0.16 pt, FAIL; -3.55%, PASS | -3.59%; +0.58, PASS; -3.24% | -3.33%; +0.56; -3.80% |
| ALL | T1 AUTO2 seeds to 40,000 | 16/16 at m808 [629-1,182], PASS | 16/16 at m977 | 15/16 at m734 |
| AUTO2 | T2 final people | 4,401,560 (0.86), PASS | 4,137,795 (0.80) | 5,140,877 |
| ZERO_SLACK | T2 | 2,692,049 (0.87), PASS | 2,207,606 (0.72), FAIL | 3,085,387 |
| ZERO_HOT | T2 | 6,036 (1.51), PASS | 5,399 (1.35) | 4,002 |
| SHOCK | T2 (at m840) | 41,408 (0.61), FAIL | 26,336 (0.39), FAIL | 68,319 |
| HIGH | T2 (at m720) | 21,759 (0.81), PASS | 18,910 (0.71), FAIL | 26,790 |

AUTO2's bank failures are 47, against section 9's 44 and the baseline's 96.

**The lag, by the README.**

*The history first:*
- SHOCK's 41,408 is 0.9.300's 41,585 to 0.4%, the lowest of main's since 0.9.267.
- HIGH's R2 at +0.16 pt sits beside 0.9.275's +0.19. Six of main's last fourteen read under the +0.50 its info line
  asks.
- T1 at m808 is 14 months past main's latest, 0.9.284's m794, and every seed gets there (main's last two: 15/16).

*AUTO2's medians against the baseline, seeds 0-15:*

| month | m480 | m600 | m720 | m840 | m960 | m1200 | m1800 | m2399 |
|---|---|---|---|---|---|---|---|---|
| fresh | 1.10 | 1.08 | 0.80 | 0.75 | 0.74 | 0.97 | 0.88 | 0.86 |
| section 9 | 1.12 | 0.78 | 0.56 | 0.47 | 0.51 | 0.52 | 0.63 | 0.81 |

All of m480-m1200 is within 1.5x, which says nothing. The geometric means are 1.27, 1.10, 1.14, 1.02, 1.00, 1.05 and
1.08 at m480-m1199, and the 21:24 rule fails no month (lowest 0.965 at m908, t -0.13). Section 9's lag past 2x at m840
is gone, so no control is run.

**What the fold alone moves** (16 (c), main with the fold against main's 80): the geometric means 0.87-0.99, no
failing month. The broke share in m400-m840 falls from 0.12 to 0.01. So YTR1 moves main's ensemble inside its draw,
and lifts PW8's AUTO2 from section 9's 0.47 (the median at m840) to 0.75. Section 9's lag was PW8's young cities caught
in the test player's trap, which the fold closes.

## 18. The ALL dry run at c604fc4ec, and its three reds

**The run.** `sh tools/gate.sh PW8 --dry-run` at c604fc4ec, main 7de59e26d in it, on the box:
`/home/jerus/cbs/runs/cbs-gate-PW8-e2V4r60I`. The suite ran 4,176 s, gate exit 1, with 19 unnamed lines in three
harnesses. All three passed PW8's ALL pick at 39d649b7c, though KeptCheck is nightly and the pick does not run it.

**PlantFreightCheck 6, five lines, PW8's own: mended.** Section 6's short town had no mine legs at the last haul (the
plants 43,344 t, the mine 0 t).
- Bisected on the laptop: it passes at d5099d4be, before the tariff at the cost of service (8556e4927), and fails at
  the head the same way as on the box.
- The coal burned is the same to 0.1% month by month. The town's power is about a fifth dearer at m7-m8 (6.2e-7 a kWh
  against 5.2e-7), and the coal held by m8 is 12,600 t less, so the mine has nothing left to export.
- `PLANTS_LARGEST_ASK` goes back to 0.45, PW8's value before the rate case for the same reason (7c26c195f set main's 0.5
  again). There the plants stand at 38,828 t and the mine at 9,315 t, and all 66 checks pass on the laptop.

**DenominationCheck, seven lines, main's latent fault: named under HCT2.** "The desk's room in <company> is shares, so
it is untouched": the plain city has 0 shares of room and the reformed one 0.9 to 100,246. A scratch probe replayed the
fixture's twins at m121 on both trees on the laptop.
- On PW8's tree, the seven companies are exactly at the floor in the plain city: fair = `valuationFloor()` = 3.327e-11,
  since `Exchange` clamps fair to it. So `atFloor()` gives the desk no room.
- The reform multiplies `fair[]` by the scale, but recomputes the floor from the register's scaled founding price
  (`Equity.noValue()`). On the laptop the two products land on the same bits (0 ulps apart), the room stays 0 and the
  lines pass, with main's seven HCT2 decade lines red as on main. On the box the city's last bits differ (Math
  intrinsics), the reformed fair rounds above the floor, and the desk has room.
- Main's own fixture city has six companies on the same edge (Retail, Real Estate, Industry, Luxury Retail,
  Restaurants, the bank), and its bits happen to land equal.

The fault is the floor's knife edge under a reform, in HCT2's family (reform neutrality, residual cause unlocated).
A mend would re-clamp a floored fair to the recomputed floor after the reform, or give `atFloor()` a relative
tolerance. That is shared trading code, HCT2's to take.

**KeptCheck, one line, GSS1's class: named.** "Lending wide, the families' two books: ...the scroll is where it was
put after every month (3 of 4, at the foot)": at month 7384 of the box's city the place moved from 1542.0 to 1553.0 px.
PW8 changes nothing `BankScreen` draws: its screen edits are BuildScreen's Electricity words and PeopleScreen. GSS1's
row is the same rule on the Spending page ("find what above the place grows and hold the scroll").

The mend changes a .java file, so the kept run is refused and the next dry run replays the whole suite.

## 19. The ALL dry run at df29ef80e: green

`sh tools/gate.sh PW8 --dry-run` at df29ef80e, main 7de59e26d in it, on the box:
`/home/jerus/cbs/runs/cbs-gate-PW8-zEOYQ1ro`.
- The suite ran 4,186 s (exit 3, known red only), and the gate exits 0.
- Every red harness is named, by main's `gate.txt` and `known-reds.txt` or by this ship file: AuctionCheck,
  AutoBuildCheck, ChainPictureCheck, CopperRefiningCheck, CreditCrunchCheck, DenominationCheck, GroundSkipCheck,
  HealthCheck, HousingDoorCheck, HousingViewCheck, KeptCheck, MonetaryCheck, OilCheck, OrderDoorCheck, PlanCheck,
  PowerPlanCheck, RailDrawCheck, RoadCheck and Village1900Check.
- PlantFreightCheck passes on the box.

REV-PW8 says SHIP on delta 9. The run's directory is the gate-run line on the ship file's first line.
