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
- **★** marks the pick, Jerus's default. **B** is the alternative, drawn
  only where the choice is real.
- **Decided:** the Sectors list is A (mockups 1 and 2), approved. The
  treemap (mockup 3) will not be built.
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

Zoning's figures are UX19D's, from its
`docs/studies/ux19/d/figures-young-policy.md`.

The big city's chain is not drawn. A run of its fixture from this worktree
reached a different June 2100 from the pictures' run, and a chain whose
figures disagree with every other big-city page would mislead.

## Sectors

| # | file | screen | city | mark |
|---|---|---|---|---|
| 1 | `mock-01-sectors-list.png` | the list | young town | A ★, approved |
| 2 | `mock-02-sectors-list-city.png` | the list | big city | A ★, approved |
| 3 | `mock-03-sectors-treemap.png` | the list as a treemap | big city | B, not to be built |
| 6 | `mock-06-sectors-chain.png` | The chain, a new tab | young town | ★ (the alternative: leave it out) |
| 4 | `mock-04-sector-month.png` | a sector, The month | young town (Industry) | ★ |
| 7 | `mock-07-sector-statement.png` | a sector, The books: Statement | young town (Industry, July against June) | ★ (kept, Jerus's rule) |
| 8 | `mock-08-sector-books.png` | a sector, The books: Picture | young town (Industry) | ★ |
| 9 | `mock-09-sector-investors.png` | a sector, Investors | big city (Manufacturing) | ★ |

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
  Output; UX19A drew it), The list, and The chain (new).
- **The chain:**
  - Two new figures: what the businesses buy abroad (81% of $98.4k) and
    what they sell there (21% of $331k).
  - Every sector in its stage of the chain, with what it bought on the left
    and what it sold on the right, each split between the city and abroad.
  - "Where the chain breaks": each good bought abroad that a sector here
    would make, and what stops that sector.
- **A sector's page:** five tabs become three.
  - **The month:** one flow from what came in to what it kept, the six
    gates as tiles with the binding one lit, and its buildings on the map.
  - **The books:** a Picture and a Statement, one click apart.
    - The Statement stays an accounting statement: the profit or loss, the
      financial position, cash flows, and changes in equity. It shows every
      row `SectorStatements` keeps, this month against the last, with costs
      in brackets, rules over the subtotals and double rules under the
      totals, the balance ticked, and the notes.
    - The Picture draws the same rows: profit as a waterfall, the sheet as
      two bars with what borrowing would cost, and cash as a bridge.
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
| 13 | `mock-13-land-office.png` | Buy ground | young town | A ★ |
| 15 | `mock-15-land-office-map.png` | Buy ground, the offers on the map | young town | B |
| 14 | `mock-14-land-zoning.png` | Zoning, moved in from Policy | young town | ★ |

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
- **B, the offers on the map:** the plots leave the panel and each wears
  its price and its button where it lies.
  - For it: where a plot lies is half its worth.
  - Against it: the tags hide the town, and a long side crowds the map.
- **Zoning,** from Policy (UX19D's call, agreed by mail):
  - The ground as one bar, with a lane for what is held.
  - Zone ground for an industry, as a choice.
  - The forest law's two dials and what they would do, on one card.
  - The crew rule, in a line.
  - Farmland's tax relief stays with Policy's taxes, as a link.

## The time charts

The charts on these screens (Roads' "Over the years", a sector's history,
the share's history from Investors) take UX23's chart: an exact window, any
number of lines, and nothing flattened. They are drawn as today. UX21 may come
before UX23's chart part, keeping them as they are, or after it.

## The new icons

The mockups draw no new icon: every one is in `ui.Icons` today. What is
new is where they are used.

- **`Icons.ofSector`:** gains the eight sectors that fall to `SECTOR`
  today. Coal Mining `MINE_CART`, Quarrying `STONE`, Cement & Concrete
  `ROTARY_KILN`, Copper Mining `HEADFRAME`, Copper Refining `CABLE`,
  Forestry `AXE`, Wood Products `SAW_BLADE`, Gold Mining `GOLD_BARS`.
  Freight becomes `LORRY`, the mode's icon, while the city's freight goes by
  lorry; today it is `RAIL`.
- **Infrastructure's mode chips:** Ports becomes `ANCHOR`; today it is
  `TANKER`, which is now one of the four berth kinds. Transit keeps today's
  `BUS`; the mockups' `TRAM` is not a pick.
- **Ports' berth kinds:** general cargo `VESSEL`, bulk `SHIPLOADER`,
  container `CONTAINER`, tanker `TANKER`.
- **The Land office:** its tabs `LAND` and `ZONING`. Zoning uses the forest
  `TREES`, the crew rule `AXE` and the ore `ORE`.

## The queue row

UX21 · set B's screens rebuilt: Sectors (the list, The chain, a sector's
three pages with the books' Picture and Statement), Infrastructure's four
modes with the carrier moved in, and the Land office with Zoning moved in;
after UX14, UX18 and UX23's chart · `docs/queue/UX21.md`
