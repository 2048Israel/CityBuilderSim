# UX19B: Sectors, Infrastructure and the Land office, redone

Set B of UX19 ("every panelled screen redone, mocked up for Jerus's
picks"): the Sectors tab (the list, and a sector's page with its books),
Infrastructure's four modes, and the Land office. Each screen is redone as
UX7 redid Build and UX15 redid Borrow: grouped, an icon for each thing,
cards, the few figures that matter on top, the alarm where the eye goes
first, and new choices where they earn a place. Some things move across
tabs; `moves.md` lists each one, from where to where and why. The brief to
build it is `docs/queue/UX21.md`.

- **The mockups:** `mock-NN-<screen>.png`, 1920x1080, each drawn from
  the `.html` beside it (with `lib/`). Each mockup's yellow caption says
  which city and month it shows, and its numbered notes say what changed.
- **Decided, every pick** (Jerus, 12-02 10:24: "And yes rec"):
  - The Sectors list is mockups 1 and 2; the treemap (mockup 3) is not
    built.
  - Sectors gains The chain (mockups 18 and 6).
  - The Land office lists its plots (mockup 13), and buying from the map
    stays as it is; the plots' tags on the map (mockup 15) are not built.
  - Output moves into Sectors › The economy (UX20 draws it).
  - The flows are Sankeys (mockups 16 to 18), on UX19C's one drawer, UX24.
  - No two sectors share a look-alike icon (mockup 19).
- **Today's pictures:** in `pictures/`, PagePictures' PNGs named
  `NNN-<page>--town.png` or `--city.png`, kept only where a mockup redoes
  that page. UX19D's 123 and 124 (Policy › Zoning) are in its own set.
- **Left out:** Build, Borrow and UX14's console. There is no ghost and no
  "Place on the map".

## Where the figures come from

Every figure is the game's own, from main at 1ab71eed3 (0.9.253), on two
cities:

- **The young town:** a copy of slot 1, kept on scratch, at month 115 (1
  July 1909).
- **The big city:** LongPlaytest's fixture at month 2,406 (1 June 2100).

Most figures are read off today's pictures of those two cities. Two pages
needed figures that no page shows, so a scratch driver (not committed)
loaded the young town and printed them:

- **The chain (mockup 6):** `SectorFlow`'s `In` and `Out` rows for every
  sector.
- **The Statement (mockup 7):** every row of
  `SectorStatements.income/sheet/cashFlow/equity` for Industry.
- **The Sankeys (mockups 16 to 18):** the same two printouts. Where the
  model keeps no figure for a flow, the Sankey draws a node that says so
  (dashed), and `docs/queue/UX21.md` names the getter it needs.
- **The icons (mockup 19):** the paths of `ui/Icons.java` at main.

Zoning's figures are UX19D's, from its
`docs/studies/ux19/d/figures-young-policy.md`.

The big city's chain is not drawn. A run of its fixture from this worktree
reached a different June 2100 from the pictures' run, and a chain whose
figures disagree with every other big-city page would mislead.
UX19E's run does agree with them, and draws it (mockups 20 and 21, below).

## Sectors

| # | file | screen | city | mark |
|---|---|---|---|---|
| 1 | `mock-01-sectors-list.png` | the list | young town | built |
| 2 | `mock-02-sectors-list-city.png` | the list | big city | built |
| 3 | `mock-03-sectors-treemap.png` | the list as a treemap | big city | not built |
| 18 | `mock-18-sectors-chain-sankey.png` | The chain, a new tab: the Picture, who sells to whom | young town | its Picture is 20's (UX26) |
| 6 | `mock-06-sectors-chain.png` | The chain: By stage | young town | built |
| 17 | `mock-17-sector-goods-sankey.png` | a sector, The month, its goods as a Sankey | young town (Industry) | its own picture instead, 22 and 23 (UX25) |
| 4 | `mock-04-sector-month.png` | a sector, The month, before the Sankey | young town (Industry) | its flow card is 17's |
| 7 | `mock-07-sector-statement.png` | a sector, The books: Statement | young town (Industry, July against June) | built (kept, Jerus's rule) |
| 16 | `mock-16-sector-money-sankey.png` | a sector, The books: Picture, its money as a Sankey | young town (Industry) | built |
| 8 | `mock-08-sector-books.png` | a sector, The books: Picture, before the Sankey | young town (Industry) | its waterfall is 16's |
| 9 | `mock-09-sector-investors.png` | a sector, Investors | big city (Manufacturing) | built |
| 19 | `mock-19-sector-icons.png` | every sector's icon at 14 px, today and as UX21 gives them | not a screen | the check |

Today's pictures:

- **The list:** `051-sectors--town`, `051-sectors--city`.
- **The young town's food mills (Industry):** `052` to `055`.
- **The big city's Manufacturing:** `056` and `166` (Investors, narrow and
  wide).

What changes:

- **The list:** a row for each sector under Build's families, sorted three
  ways.
  - The one gate that holds most plants is said once, on top (the young
    town: roads 43%, under 7 sectors). Below it comes a second alarm when
    one cause holds several sectors (the big city: the bank short of
    capital, 4 sectors).
  - The sectors with nothing standing are folded to their reasons.
  - The row under the pointer lights its plants on the map.
- **Sectors' tabs:** three. The economy (moved in from Government ›
  Output; UX20 draws it), The list, and The chain (new).
- **The chain:**
  - Two new figures: what the businesses buy abroad (81% of $98.4k) and
    what they sell there (21% of $331k).
  - **The Picture** (mockup 18): who sells to whom, a Sankey from seller
    to buyer, imports in at the left edge and exports out at the right,
    the households the final buyer. The town's industries sell each other
    $4.2k of the $98.4k they buy. Building work, repairs and Business
    Services' work have no buyer in the model ($209k): one node says so.
  - **By stage** (mockup 6): every sector in its stage of the chain, with
    what it bought on the left and what it sold on the right, each split
    between the city and abroad.
  - "Where the chain breaks": each good bought abroad that a sector here
    would make, and what stops that sector.
- **A sector's page:** five tabs become three.
  - **The month** (mockup 17): its goods as a Sankey in place of today's
    Operations drawing: who sold it each input, the plant, what it made,
    who bought it, by value with the units on the labels, and what the
    plant added as a closing band. Then the six gates as tiles with the
    binding one lit, and its buildings on the map.
  - **The books:** a Picture and a Statement, one click apart.
    - The Statement stays an accounting statement: the profit or loss, the
      financial position, cash flows, and changes in equity. It shows every
      row `SectorStatements` keeps, this month against the last, with costs
      in brackets, rules over the subtotals and double rules under the
      totals, the balance ticked, and the notes.
    - The Picture (mockup 16) draws the same rows: the month's money as a
      Sankey, from what it sold through its costs to who got each dollar
      (abroad, the town's firms, its workers, the city, its owners, what it
      kept); then the sheet as two bars with what borrowing would cost, and
      cash as a bridge (mockup 8). Mockup 8's waterfall is not built.
  - **Investors:** what its investors are doing is the page's head. Under
    it come its buildings by the first gate each meets, a fit as a button,
    four figures for its shareholders, and the share as a ladder (bid, ask,
    quote, last, fair value).
- **A check-reality line for the queue:** on the young town, Materials'
  investors count 12 units a month of building materials.
  Construction imports 57.

## Infrastructure

| # | file | screen | city | mark |
|---|---|---|---|---|
| 5 | `mock-05-infra-roads.png` | Roads | young town | ★ |
| 10 | `mock-10-infra-transit.png` | Transit | big city | ★ |
| 11 | `mock-11-infra-freight.png` | Freight, with the city's carrier | big city | ★ |
| 12 | `mock-12-infra-ports.png` | Ports | big city | ★ |

Today's pictures:

- **Roads:** `046` and `156`, on the young town.
- **Transit:** `047` and `157`, on the big city.
- **Freight:** `048` and `158`, on the big city.
- **Ports:** `049`, on the big city.
- **Books:** `050`, on both cities.

Roads is drawn on the young town, where the roads hold every business at
43%. The other three are drawn on the big city, because the young town has
no transit, no sea terminal and 2,917 t of freight.

What changes:

- **The tabs:**
  - **The four modes:** each mode's tab carries its own figure. The five
    tiles that every tab repeated go.
  - **Books:** the tab is dissolved. Each mode says its own cost in a line,
    and Government › Spending has the four together (UX19A).
- **Roads:**
  - "Every shop, plant and site works at 43%" is the page's alarm.
  - The road is one curve, on the model's own line, with the month on it as
    a dot.
  - The trips on it are one bar.
  - Three ways to lift the 43%, as choices: more road, a tram line, and a
    railway (not yet, with why).
  - The traffic lens on the map.
- **Transit:**
  - The ceiling that binds is on top: the vehicles, at 27,500 riders.
  - The commute is one bar: ride, bus with a car, walk, drive.
  - The three ceilings, the binding one lit.
  - The fare is the page's one dial, with what it would do.
- **Freight:**
  - The alarm: moving goods adds up to 65% to a good's price, all by lorry.
  - The bill is one bar: $8.96B paid abroad, $13.7B kept.
  - The dearest goods to move, bulk and goods.
  - **Moved in:** the Freight sector, as the city's carrier, a card with
    three ways into its page. Sectors' Freight row opens this page.
  - The All, Haulage and Rail divisions are one page: Haulage is the
    lorries line, and Rail the railway card (3,002 t short of a first
    depot).
- **Ports:**
  - The berth as a ring: 75%, 22 calls of 5,500 t.
  - The money as it flows: the shippers pay Freight $480M, Freight pays the
    city $445M in dues, and after $110M of upkeep the city keeps +$335M.
  - The game's four berth kinds, the city's one lit.
  - Room for more, as choices: a second general cargo berth, and a bulk
    berth.

## The Land office

| # | file | screen | city | mark |
|---|---|---|---|---|
| 13 | `mock-13-land-office.png` | Buy ground | young town | built |
| 15 | `mock-15-land-office-map.png` | Buy ground, the plots' tags on the map | young town | not built |
| 14 | `mock-14-land-zoning.png` | Zoning, moved in from Policy | young town | built |

Today's pictures are `023`, `025` and `133`, on the young town. `024`, the
funding page, pictures the same as `023`, so it is not kept.

Both pages are drawn on the young town, where ground runs short (85.1%
built on). The big city has 1.4 km² free, nothing waits on ground, and its
page has the same shape.

The map in 13, 14 and 15 is today's picture, enlarged, so the plots lie
where the game draws them.

What changes:

- **The tabs:** two, Buy ground and Zoning.
- **Buy ground:**
  - What waits on ground is said on top, in one line.
  - The best buy, plot 22, is the first card. Today it is the fourth row of
    the West tab.
  - The best offers keep their stepper and button, and gain the bar of the
    ground they add (151 houses to 344).
  - The sides are four chips and the plots are rows. Fund it stays on each
    row. The Not bought page becomes that row's own line.
  - What the ground is worth, and the ore, come onto the narrow page from
    the wide one.
- **Buying from the map stays**, as today (MapView's BUYING FROM THE MAP,
  M6, and BL1's exact ground; MapCards' offers card; the hint):
  - A click on an offer opens its card with its Buy.
  - A click on a free block along the city's edge picks that ground, and a
    drag along the edge picks the exact ground.
  - The list and the map share the picks; MapCheck's sections 14 and 14b
    still pass. UX18 removes placing buildings from the map, not buying.
  - Mockup 15's tags on every plot are not built: they hid the town.
- **Zoning,** from Policy (UX19D's call, agreed by mail):
  - The ground as one bar, with a lane for what is held.
  - Zone ground for an industry, as a choice.
  - The forest law's two dials and what they would do, on one card.
  - The crew rule, in a line.
  - Farmland's tax relief stays with Policy's taxes, as a link.

## UX19E: every sector's picture, and the whole economy's

Jerus, 12-02, on Iron & Steel's Operations ("THE STEELWORKS THIS MONTH"):
"You know i also meant this right?", then "And perhaps in just the sector
tab if you click goods or something an enormous one of everything if you get
what i mean", then "Yes full every sector and a total as well aka all
combined in an enormous diagram, same lecel of detail." Two things follow
from that, and both are decided:

- **Every sector gets its own picture, as full as the steelworks'.** That
  is `docs/queue/UX25.md`, and it replaces mockup 17's goods Sankey.
- **The total is The chain's Picture, one tap away on the Sectors tab.**
  That is `docs/queue/UX26.md`, and it replaces mockup 18's two columns.
  By stage (mockup 6) and "Where the chain breaks" stay as they are.

| # | file | screen | city | mark |
|---|---|---|---|---|
| 20 | `mock-20-chain-total-fit.png` | The chain's Picture, in Wide, at fit on open | big city, month 2,406 | built (UX26) |
| 21 | `mock-21-chain-total-steel-lit.png` | the same, with the pointer on steel | big city, month 2,406 | built (UX26) |
| 22 | `mock-22-sector-foodprocessing-picture.png` | a goods maker's own picture, in tonnes: Food Processing, The month | big city, month 2,406 | built (UX25) |
| 23 | `mock-23-sector-restaurants-picture.png` | a service's own picture, by money: Restaurants, The month | young town, month 115 | built (UX25) |
| 24 | `mock-24-chain-total-town.png` | The chain's Picture on the young town | young town, month 115 | built (UX26) |
| 25 | `mock-25-chain-total-abroad.png` | The chain's Picture, abroad a node at both edges, three figures on top | big city, month 2,406 | built (UX26): the picture as it opens |
| 26 | `mock-26-chain-total-only-abroad.png` | the same with Only abroad on | big city, month 2,406 | built (UX26) |

- **20:** the whole economy in five stages:
  - each sector shows its works, filled to its run and amber where a gate
    binds, and its tank by good;
  - every good is a ribbon in its own colour, all on one dollar scale;
  - abroad lands hatched at a sector's left and ships hatched at its right;
  - what a sector added is drawn as an outlined block, so its ins and outs
    foot;
  - Freight's haulage runs back along a lane at the foot.
- **21:** the pointer on steel lights its path:
  - the steel landed at Manufacturing;
  - the fabricated steel it became, shipped abroad or sold to Automotive;
  - the cars that steel became.

  The rest dims, and the tooltip gives each edge in tonnes, then in cars.
- **22:** a goods maker in its own unit:
  - its feeds by seller;
  - its three kinds of plant, with their runs and the gate one more plant
    would face;
  - its tank, and who took what it made.

  The recipes' water and the pressed-out crops are outlined, so the plant
  foots. A sale out of last month's store is a band of its own.
- **23:** the money form. The ribbons are dollars, because a meal and a
  kilo of fish share no unit. The kitchens' added value is outlined, and
  its cell splits it into the books' rows.
- **24:** what the big city hides: a works stage that trades. Cement &
  Concrete ships $34.3k of lime while its statement books no revenue (see
  the third finding below).
- **25:** Jerus, 13:4x, of 20: "clear how much import and export?" Abroad
  becomes a node at both edges, on the one scale:
  - "Bought abroad", $54.5B, is a column before the ground, and every
    import leaves it;
  - "Sold abroad", $106.8B, is a final buyer, and every export ends in it.

  Three tiles go on top: imported, at 83% of all the businesses bought;
  exported; and the balance, +$52.3B. The tooltip on a tile names its
  measure. These figures are the trade record's, not the balance of
  payments: `ForeignAccounts` has $103.6B and $58.1B, and the gap between
  the two is TPF1's. Mockup 20 stays as the first look.
- **26:** with Only abroad on, every home ribbon dims, as a good is lit
  on 21, and so do the sectors with no trade abroad.
- **The camera, for all of 20 to 26.** Jerus, 13:4x, on 24 to 26: "Yes and you
  can navigate right aka zoom in and out and pan?" Each picture pans and
  zooms with UX24's camera, which is the drawer's, so the Bank's sheet and
  Trade move the same way:
  - it fits on open;
  - it has − and + with the zoom as a percentage, the wheel at the pointer,
    a drag to pan, and Fit;
  - a double-click on a sector zooms to it;
  - a small overview in a corner shows where the view is.

  Text stays its size: the picture is laid out again at the zoom, so
  hairlines open into ribbons, and the foot's count is the count at that
  zoom. The month's redraw never moves the camera, and it is not saved.
  UX25 and UX26 write none of their own (`docs/queue/UX24.md`, "The
  camera").

### Where these figures come from

The source is main at 77376cddf. A scratch driver, UX19E's and not
committed, printed the following for every sector:

- `SectorFlow`'s `In` and `Out` rows;
- its buildings, with `BuildCard.investors`' gate, estimate and word;
- the rows of its income statement;
- the month's trades, from `GoodsMarket.getTrades()`, grouped by seller,
  buyer and good.

The two cities:

- **The big city:** `LongPlaytest.probeCity` with `probePlay(2400)`, and
  one month more, which reaches month 2,406. Its treasury, $4.28T, is the
  strip's, and Manufacturing's 6 + 49 works are mockup 9's. This run
  matches the pictures' run, so the big city's chain is now drawn.
- **The young town:** a copy of slot 1, on scratch, at month 115.

Mockups 20, 21 and 24 are static SVG. UX19E's scratch generator wrote them
from that print, and they are not tuned by hand. Each ribbon is one of two
things:

- **A trade:** one edge of the trade record (seller, buyer and good), its
  width the units times the price.
- **A named row with no good:** Construction's building work and repairs,
  the upkeep work, the household emergency services, Wood Products' power
  to the grid, and Freight's haulage and port handling. Where the books
  name no counterpart, the picture says so: "no seller recorded" (dashed)
  or "Buyer not recorded".

In mockups 22 and 23, each kind of works takes its recipe at the run. In
Food Processing that is 55.15% of all 14 plants, and the goods they made
give exactly that figure.

### What is hairline

| mockup | scale | under the floor, drawn at the floor |
|---|---|---|
| 20, 21 | 10 px = $1.8B | 83 of the 118 ribbons are under 1 px: $2.4B, 1.0% of the $233B |
| 25, 26 | 10 px = $3.2B | 84 of the 118: $2.6B, 1.1% (abroad, the biggest buyer, sets the scale) |
| 24 | 10 px = $4.2k | 35 of the 62 ribbons: $4.5k, 1.1% of the $423k |
| 22 | 10 px = 15.3 t | Agriculture's meat (0.12 t) and what went into the store (0.84 t), at 1.5 px |
| 23 | 10 px = $303 | the vans and the diesel ($5, $1), at 1.5 px |

On the big city at fit, the ground stage (Agriculture, $56M) and the works
stage (Wood Products, $862M) are thin blocks among hairlines. The city is
Manufacturing's: it landed $27.9B of steel and shipped $103B of fabricated
steel.

### Found while drawing

1. **The record of who sold to whom already exists.** It is
   `GoodsMarket.getTrades()`: `Trade(good, seller, buyer, units, price)`,
   with the seller and buyer each a sector key, `world`, `households` or
   `city`. UX21 section 7 says "a purchase at home books no seller", and
   for goods that is not so. Some rows with no good do name no
   counterpart:
   - Construction's foreign crews;
   - Business Services' upkeep supplies and its household emergency
     services;
   - the upkeep work sold, the repairs billed and the parking let.

   Haulage and port handling pair up by name: the buyer's `In` row and
   Freight's billed row.
2. **The trade record and the books disagree, edge by edge.** On the young
   town, abroad → Construction is $39.6k in the trade record and $50.9k in
   `SectorFlow`'s `moneyAbroad`: the freight in, the duty. Food
   Processing's sales are $477.0M in the trade record, against revenue of
   $438.8M. UX26 therefore foots to the trade record and UX25 to the
   books, and each names the difference.
3. **Cement & Concrete on the young town.** The trade record has 6,741 t of
   lime shipped for $34.3k, and 12,134 t of limestone and 2,022 t of coal
   landed for $21.0k. Its statement's revenue and cost of sales are 0, and
   so is `SectorFlow`'s money. Its loss, −$12.17k, is interest alone. This
   goes to the orchestrator in the done mail; fixing it is not this study's work.
4. **Food Processing's recipes do not balance in tonnes.**
   - A Bottling Plant makes 60 t of drinks from 8 t of crops; the
     difference is water.
   - A Snack & Oils Plant makes 18 t from 54 t.

   UX25 names both as closing bands.

The helpers are `lib/picture.js`, `lib/picture.css` and `lib/widepage.js`:

- `works(o)` draws a sector's picture: feeds, works, tank and takers, on
  one scale, with closing and hatched bands and the tank's roof.
  `works.k` is its scale.
- `cells()` draws the strip of cells beneath it.
- `widePage()`, `sectorHead()` and `gateTiles()` draw the Wide page, the
  sector's head and the gate tiles.

## The time charts

The charts on these screens (Roads' "Over the years", a sector's history,
the share's history from Investors) take UX23's chart: an exact window, any
number of lines, and nothing flattened. They are drawn as today. UX21 may come
before UX23's chart part, keeping them as they are, or after it.

## The icons

The rule (Jerus, 12-02): wherever a sector, building, good, service,
household shape, tax or page is named, its icon goes with it. The mockups
draw one new icon, `GOLD_PAN`; every other one is in `ui.Icons` today.

- **No two sectors read alike** (mockup 19, `Icons.ofSector` over
  `Sectors.KEYS` at 14 px). Today eight sectors fall to the same `SECTOR`
  square, Oil wears water's `DROP`, and Materials wears the Build tab's
  `BUILD`. Their own buildings' icons would make these pairs:
  - Gold Mining's `GOLD_BARS` and Iron & Steel's `INGOT`: Gold Mining takes
    `GOLD_PAN`, new.
  - Copper Mining's `PICKAXE` and Mining's pick (`ORE`): Copper Mining takes
    `HEADFRAME`.
  - Forestry's `AXE` and the same pick: Forestry takes `TREES`.
  - Wood Products' `SAW_BLADE` and Manufacturing's `GEAR`: Wood Products
    takes `LOGS`.
  - Materials' `BUILD` and Business Services' `OFFICES`: Materials takes
    `BRICKS`.
  - Oil's `DROP` and the water gate's: Oil takes `WELL` (not `DERRICK`, an
    A-frame like the headframe).
- **The rest:** Coal Mining `MINE_CART`, Quarrying `STONE`, Cement &
  Concrete `ROTARY_KILN`, Copper Refining `LADLE` (its smelter's; `CABLE`
  is Manufacturing's rod and cable works). Freight becomes `LORRY`, its
  mode; today it is `RAIL`. Refining keeps `INDUSTRY`.
- **`GOLD_PAN`:** `M2 12h20 M4 12a8 6 0 0 0 16 0 M8 12l1.5-3h3l1 3
  M13.5 12l1-2h2l1 2`, a pan with two nuggets, on Lucide's 24 grid.
- **The guard:** BuildingDataCheck asserts that every key of `Sectors.KEYS`
  gets a path no other key has, none of them `SECTOR`.
- **Infrastructure's mode chips:** Ports becomes `ANCHOR`; today it is
  `TANKER`, which is now one of the four berth kinds. Transit keeps today's
  `BUS`; the mockups' `TRAM` is not a pick.
- **Ports' berth kinds:** general cargo `VESSEL`, bulk `SHIPLOADER`,
  container `CONTAINER`, tanker `TANKER`.
- **The Land office:** its tabs `LAND` and `ZONING`. Zoning uses the forest
  `TREES`, the crew rule `AXE` and the ore `ORE`.

## The queue row

UX21 · set B's screens rebuilt: Sectors (The economy moved in, the list,
The chain with its Sankey, a sector's three pages with its goods and money
Sankeys and the books' Statement), Infrastructure's four modes with the
carrier moved in, the Land office with Zoning moved in and buying from the
map kept, every sector its own icon; after UX24, UX14 and UX18 ·
`docs/queue/UX21.md`
