// mockup 19's figures: the playtest's city at month 2,406 on 0.9.253, read on scratch by UX19C's driver, in $ billions.
// CELLS: PartnerTrade.Snapshot.yearCells(), [good, nation, sold there, bought there], the year so far.
const CELLS = [
  ['CROPS', 'Canada', 0, 3.26664],
  ['GRAINS', 'Bahamas', 0, 0.0142604],
  ['BREAD', 'United States', 4.32939, 0],
  ['DAIRY_EGGS', 'Canada', 0, 1.20189],
  ['VEGETABLES', 'Canada', 0, 1.11849],
  ['FRUIT', 'Honduras', 0, 4.87152],
  ['MEAT', 'Canada', 0, 3.91896],
  ['FISH', 'Honduras', 0, 3.72685],
  ['FATS', 'Canada', 0.129322, 0],
  ['PROCESSED_MEAT', 'United States', 0.0447604, 0],
  ['READY_MEALS', 'Canada', 0, 0.405466],
  ['BAKERY', 'United States', 3.6998, 0],
  ['SNACKS', 'Canada', 0, 0.644828],
  ['DRINKS', 'Canada', 0, 0.182172],
  ['STEEL', 'Canada', 0, 167.997],
  ['MATERIALS', 'Canada', 0.236127, 82.8987],
  ['FABRICATED_STEEL', 'Canada', 618.079, 0],
  ['MACHINERY', 'Canada', 0, 4.84334],
  ['CARS', 'Canada', 18.6115, 0],
  ['VANS', 'Canada', 0, 0.606518],
  ['LUXURIES', 'Mozambique', 0, 4.02441],
  ['PETROL', 'Canada', 0, 2.55209],
  ['DIESEL', 'Canada', 0, 0.0777946],
  ['LUBRICANTS', 'Canada', 0, 0.486652],
  ['THERMAL_COAL', 'Mozambique', 0, 8.18969],
  ['PULPWOOD', 'Canada', 0, 0.941998],
  ['RESIDUES', 'Canada', 0, 0.415473],
  ['PULP', 'Canada', 3.07439, 0],
];
// FX: ForeignAccounts, the month: getExports(), tradeImports(), getForeignInterest() (paid when positive), getFinancialIn(), getFinancialOut(), balance().
const FX = { exports: 103.641, imports: 58.0684, interest: 0.423881, finIn: 28.6028, finOut: 7.2049, balance: 66.5471 };
// the goods' own names (Good's first argument)
const NAME = {'CROPS': 'Crops', 'GRAINS': 'Grains', 'BREAD': 'Bread', 'DAIRY_EGGS': 'Dairy and eggs', 'VEGETABLES': 'Vegetables', 'FRUIT': 'Fruit', 'MEAT': 'Meat', 'FISH': 'Fish', 'FATS': 'Cooking fats', 'PROCESSED_MEAT': 'Processed meats', 'READY_MEALS': 'Ready meals', 'BAKERY': 'Bakery goods', 'SNACKS': 'Snacks', 'DRINKS': 'Drinks', 'STEEL': 'Steel', 'MATERIALS': 'Building materials', 'FABRICATED_STEEL': 'Fabricated steel', 'MACHINERY': 'Machinery', 'CARS': 'Cars', 'VANS': 'Vans and trucks', 'LUXURIES': 'Luxury goods', 'PETROL': 'Petrol', 'DIESEL': 'Diesel', 'LUBRICANTS': 'Lubricants', 'THERMAL_COAL': 'Thermal coal', 'PULPWOOD': 'Pulpwood', 'RESIDUES': 'Residues', 'PULP': 'Pulp'};
const YEAR_SPAN = '2100 so far';
const YEAR_NOTE = 'Services bought have no good, so no partner, and are not in the cells.';
const MONTH_FOOT = 'ForeignAccounts, the river’s own figures: sold <b>$103.6B</b>, bought <b>$58.1B</b>, the month <b>+$66.5B</b>. By partner the month comes to <b>$106.8B</b> sold and <b>$54.5B</b> bought (PartnerTrade, at the price each trade was struck at; the $4.0B of services bought have no partner). The two do not foot, so the drawer draws them apart.';
