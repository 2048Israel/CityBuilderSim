# UX25 - every sector's own picture: the notes

Builder: Claude (Opus), headless, branch `batch/UX25` cut from main at e6b876934 (0.9.280).
Brief: `docs/queue/UX25.md`. Interface only: no model change, no save change.

## What the source showed first (a probe on main, not committed)

A scratch probe (`target/probe-src/.../UX25Probe.java`) read every sector the brief names on ChainViewCheck's two
cities (the young town, `probeTodayCity` + 3 months; the city of millions, every stack x10000 + 1 month):

- **No buildings standing** on either city: Manufacturing, Automotive, Food Processing, Materials, Oil, Luxury
  Retail, Gold Mining, Business Services (no templates). So the check's towns must be given them by fiat.
- **The city of millions runs every sector at about 1e-6** (its power ratio 0.0035, water 0.0064): every band
  would be a hairline. It is no picture's big city.
- **Recipe at the run against the books:** Industry and Agriculture make exactly the recipe at the run
  (difference 0.0 on both cities). The recipe's uses at today's rate differ from `Input.needed` by 0.14-0.33%
  (the rate moves after the month is struck). The shops' and kitchens' purchases are pantry top-ups, not the recipe:
  Retail bought 359 of grains against a recipe of 1,186 with 660 on hand. So the money sectors are drawn by money.
- **The trade record against the rows:** buyer and seller sums agree with `fromCity`, `imported`, `soldHome`
  and `exported` on every traded row, except the money-only rows: Freight's diesel (0 units in the row, 197.6
  imported in the record) and Construction's materials in the city of millions (2,124 against 55.3M).
  Retail's, Restaurants' and Real Estate's products have no market, so no record.
- **The income identity** holds on all 30 sector-cities to a ten-thousandth of a cent:
  `revenueMoney - inputsMoney = PROFIT - (the LINE rows between INPUTS and PROFIT, signed) - SALES_TAX`. The
  sales-tax row stands above the inputs line, so the brief's "rows below inputs" would miss it by exactly that row.

## The design (decided before the slices)

Calls marked ★ are the builder's, taken where the brief left it open or where the source said otherwise.

### SectorView (model package, pure, read-only)

- `covers(s)`: not `Refining`, not `IndustryView.covers`. `formOf(s)`: GOODS for `GOODS_MAKERS` (Industry,
  Materials, Manufacturing, Agriculture, Food Processing, Automotive, Oil, in `Sectors.KEYS`' order), MONEY for the
  rest, so a sector added later is drawn by money until named. `UNIT = 1` (units), `CENT = 1e-5` (thousands).
- `View(sector, form, unit, counted, rate, standing, onSite, feeds, works, products, closing, power, tank,
  added, recordSales)`: the brief's thirteen and two more ★: `added`, the ADDED band's split into the income
  rows, and `recordSales`, the trade record's sales by good, which `booksGap()` reads.
- **Feed** `(good, name, needed, parts, money, moneyAbroad)` ★ `moneyAbroad` added so a part's money is the
  books' and not a price times units. Parts, counted: CAPTIVE (`Output.captive` of a good it makes and uses),
  HOME by seller off the trade record (`IndustryView.parties`), a HOME part with a null party for what the
  books bought at home past the record ("no seller recorded"), WORLD (`In.imported`), and in the goods form a
  STORE draw. A row with no good has one part whose units are its money: party `Sectors.FREIGHT` for the
  rows Freight bills (`Haulage.BILLED_AS`, `FreightView.RAIL_BILLED_AS`, `PortDivision.BILLED_AS`), null
  otherwise. `moneyOf(part)`: HOME parts share `money - moneyAbroad` by units, WORLD takes `moneyAbroad`,
  CAPTIVE and STORE none.
- **Works** `(template, standing, onSite, run, uses, makes, oneMore, binds)` ★ `binds`, the throttle's name
  (`SectorFlow.THROTTLES`) where the least ratio is under 1, else null: every kind runs at the sector's rate,
  so the binding gate is the sector's and is named on each works. `run` = the product of `Plant.ratios()`;
  `uses`/`makes` = standing x the template's per-unit recipe x run. A money sector with flows and no
  template (Business Services) draws one block with a null template ★.
- **Product** `(good, name, made, fromStore, intoStore, takers, money, moneyAbroad)`. Takers, counted: HOME by
  buyer off the record, a null-party HOME part for what the books sold at home past the record, WORLD
  (`Out.exported`). A good with no market sold at home goes to the households where the model's household
  basket buys it ★ (mockup 23's meals). Rows with no good: `HOUSEHOLD_SERVICES` the households,
  `POWER_SOLD` the city (the grid), the work sold abroad the world, Freight's billed rows each buyer whose
  `otherInputParts()` holds the paired name (the rest null), every other row null ("Buyer not recorded").
- **Band** `(label, amount, kind, in, good, works)` ★ `in`, `good` and `works` added so the check can foot
  each works and each good; `amount >= 0`, `in` says the side. Kinds: RECIPE (a works' tonnes out less in;
  gain in, loss out), STORE (a product's "From the store" in and "Into the store" out; a feed bought past
  the recipe "Into the store"), ADDED (money form: revenue less inputs, in when positive), and two more ★
  the source made necessary: FLEET (the vans, trucks and the lorries' diesel a goods maker bought for its
  fleet, which no recipe uses) and IDLE (the recipe at the run past what the books made; 0 on every city
  probed, kept so a gap shows rather than hides).
- The goods form closes each feed good with its store: a draw (STORE part) where the recipe at the run and
  the fleet took more than the month bought, "Into the store" where less ★ (the rate moves 0.1-0.3% after the
  month is struck, so the recipe at today's run is not quite `Input.needed`).
- **Money per works** ★: in the money form each kind carries the sector's money in proportion to its
  products' value at the run (its `makes` at the month's money a unit), by standing where nothing is made;
  `share(w)` sums to 1, so each works foots by construction and the check holds the sector's sums.
- **Tank** `(held)`: `Held(good, units, money)` for each good with `Out.stock > 0`, its money at `Out.price`.
- **After a load** ★: the goods form draws nothing and says a month must run (the units are not saved:
  IndustryViewCheck 10's rule); the money form draws the books' money, saved, with one null HOME part and
  the WORLD part, and says in one line that who sold and who bought shows once a month has run.
- `foot()` and `booksGap()` as the brief has them; the gap is money, the books' sales less the record's.
