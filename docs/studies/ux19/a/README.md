# UX19A - People, Services and Government redone: the mockups

Study UX19, set A, 2026-12-02: "every panelled screen redone, mocked up for Jerus's picks". Set A is People and
Household money, Services' four systems with every sub-page, and Government's four pages. Sets B to D draw the
other screens in the same frame. The build is `docs/queue/UX20.md`. Every pick is made: Jerus took the
recommendations at 09:4x ("yes do the recommended") and the rest at 10:2x ("And yes rec"), so every starred
mockup is built, Output moves to Sectors, and the two alternatives (mockups 2 and 3) are not built.

At 10:3x he asked for diagrams, "like sankey diagrams", wherever things flow: mockups 13 and 14 draw Household
money's and Government's month as Sankeys, on the set's own drawer (`lib/a.js`, `sankey()`); the game's is
UX24's one Sankey drawer (set C).

Since Jerus's word at 09:28 the set is a redesign and a tidy-up both, and things move between tabs where they
belong: `moves.md` is the table of every move (thing, old tab and page, new tab and page, why).

The redesign follows UX7 (Build) and UX15 (Borrow): groups, an icon per thing, cards, the few figures that
matter on top, the alarms where the eye goes, and new choices where they earn a place. It is not today's page
narrowed into the panel (UX9 to UX12 did that and kept every figure). The frame is UX1's ★ with the strip as
UX2 builds it (`lib/`, copied from `docs/studies/ux15/lib`). The white labels belong to the mockup, not the
interface; a yellow **NEW** tag marks a choice the game does not offer today.

| mockup | screen | city | what it changes | pick |
|---|---|---|---|---|
| `mock-01-people` | People | young town | one head, the alarms, six groups; Health's care cards become one line | ★ built |
| `mock-02-people-board` | People as a board | big city | six cards, each opening its page | not built |
| `mock-03-household` | Household money by the tiers | big city | the hunger and its reason on top; money and food on one row a tier | not built |
| `mock-04-health` | Services › Health | big city | the four systems as tabs with their worst figure; the sick rate and its drivers; care as cards; Books goes | ★ built |
| `mock-05-health-pages` | Health › General, Senior and Death care | big city | each care's page: what it buys from nobody served to everybody, who it reaches, its Build | ★ built |
| `mock-06-education` | Services › Education, and After school | big city | the ladder as steps; After school is Policy's ladder of qualifications with the colleges on one page | ★ built |
| `mock-07-utilities` | Services › Utilities, and Power | big city | the head says the wires, not the plants; Overview, Power, Water; the money nets the city paying itself | ★ built |
| `mock-08-safety` | Services › Safety | big city | one page for four tabs; crime and what makes it; a station's forecast on its Build | ★ built |
| `mock-09-government` | Government | young town | a panel page; the surplus leads, "broke" an alarm, three counts in a line | ★ built |
| `mock-10-government-budget` | Government › Revenue and Spending | young town | each tax's rate in its row; what is not a tax apart; Infrastructure's cost a Spending line | ★ built |
| `mock-11-household-matrix` | Household money as everyone's month | big city | the matrix: every shape by tier, the retired, those outside the families; a cell opens its books | ★ built |
| `mock-12-output` | Sectors › The economy (today Government › Output) | young town | what the city makes and who buys it, moved to Sectors | ★ built |
| `mock-13-household-flow` | Household money, a household's month as a flow | big city | the clicked cell's wage to tax, rent, the shops, fuel, fares and fees and left over, a Sankey, its statement a click away; the matrix's pictograms | ★ built |
| `mock-14-government-flow` | Government, the month as a flow | young town | each tax and income into what was taken in, out to each line of spending and the result, a Sankey | ★ built |

## The figures: two cities, today's pages

Every figure is read from today's pages, drawn by `ui.PagePictures` on main at 1ab71eed3 (0.9.253), 1920x1080:

| city | month | people | how |
|---|---|---|---|
| the young town (slot 1, Rotterdam, a copy on scratch) | 115, 1 July 1909 | 1,888 | `PagePictures <scratch slots> 1 1 OUT people services government` (and `policy`, for the tax rates) |
| the big city (the playtest's own) | 2,406, 1 June 2100 | 48,409 | `PagePictures playtest 2400 1 OUT people services government` |

The big city's map was bare in these pictures (its worker had not painted the tiles), so its mockups stand on
UX1's ground of the same playtest at 0.9.224 (`docs/studies/ux1/mockups/lib/ground-city.png`); the young town's on
UX1's ground of slot 1. The map is the ground only; no figure is read from it. `pictures/` holds the pictures of
today that were used, `NNN-page--town.png` and `NNN-page--city.png` (`-wide-whole` is the page opened wide, every
part at once). The qualification ladder's figures (mockup 6's After school) are UX19D's, read from the same big
city (`docs/studies/ux19/d/figures-big-policy.md` on study/UX19D).

## People

Today: `pictures/026-people--town.png`, the whole page `136-people-wide-whole--town.png`, and the big city's
`026-people--city.png`, `136-people-wide-whole--city.png`.

People's shape: ★ one page of groups, the alarms first, built. Not built: a board of cards.

| ★ one page of groups (the young town) | not built: a board of cards (the big city) |
|---|---|
| ![](mock-01-people.png) | ![](mock-02-people-board.png) |

- **Mockup 1, ★.** What changed: the seven tiles become one head and the town's alarms, each with the way to
  mend it; then six groups, every one with an icon. The care cards that repeat Health become one line. The
  young town, because every group has figures there (the idle, the doubled-up homes, the orphans, a ladder whose
  posts want diplomas). New: "light the homes on the map", and a link from the EI line to the EI dial.
- **Mockup 2, not built.** What changed: the same head and alarms, then six cards, one per group. Each card has its
  figure, its line and a small drawing, and opens its own page (drawn: People › Work). The big city, where the
  board's colours matter: Homes and Work amber, Household money red.
- Why the page: People is read top to bottom. It shows all of it in two screens, every figure in view; the board
  costs a click per group and six pages to keep.

## Household money

Today: `pictures/027-people-household--city.png`, the whole page `137-people-household-wide-whole--city.png`.

Household money's shape: ★ everyone's month as a matrix, built, with a household's month as a flow. Not built:
the tiers.

| ★ everyone's month (the big city) | ★ a household's month as a flow (the big city) |
|---|---|
| ![](mock-11-household-matrix.png) | ![](mock-13-household-flow.png) |
| **not built: the tiers** | |
| ![](mock-03-household.png) | |

- **Mockup 11, ★.** What changed: Jerus's matrix, "how everyone is doing cashflow wise in one glance, ...
  while being able to click". Every family shape down the side in two bands (young adults, established), the
  six pay tiers across, each cell the month's money left over, coloured from deep red to green, a cell with no
  such household blank. Under them the retired by their former tier, and those outside the families: out of
  work on EI, EI run out, the owners, the orphans, the students, the prisoners. A cell opens that household's
  books beside the page (single adult, unskilled, established: $139k left over, every line of
  `HouseholdAccounts.statementFor`). The orphans' month is the model's but not on today's page, so its cell is
  hatched with "?": never an invented figure. New: a "months of cover" view of the same cells. Today's grid is
  wide-only; the 20 retired list rows and the "3 of 82 kinds" chips become the bands.
- **Mockup 13, ★.** What changed: the clicked cell's books open as a flow, a Sankey on one scale. One wage, $621k,
  splits into the wage tax and the take-home; the take-home into rent, the shopping basket, the fuel, fares and
  fees, and the $139k left over; the fees into their six lines. "The statement", today's every line, is one click
  away. A click on a tier's head opens the tier's flow from the accounts' rows. The matrix's shapes and tiers
  carry their pictograms. The flow found a gap: today's printed lines leave $142.4k and the page prints $139k,
  because `statementFor` charges the homes' fuel (R0c) and the parking bays (RES4) in its fees and the page
  prints neither; the band is drawn hatched with no figure, and UX20 gives the statement its fee parts.
- **Mockup 3, not built.** What changed: the head is the hunger and its reason. 59.1% ate less than a basket, and a full
  basket costs $1.53M against the commonest take-home of $528k. One bar says why they go short (can't afford
  it, the shelves ran short, or fed), with the two ways at it. The tiers carry the money and the food on one row,
  so the page no longer says "all cover their month" above food that says otherwise. The retired's $0 pension
  is an alarm, not 25 red rows. A household's books open beside the page. The big city, because the young town
  has nobody short: its page draws "Nobody goes short" in one line.

## Services

All four on the big city (the playtest at month 2,406), because there every system is short and the page has
something to say: the young town's care, schools, power and police are all served (it makes 448% of its power
and 8 times its water), and its pages would read "enough" four times. Every service page gives up its Books
tab: the bill is the overview's last line, saying where the money goes, and the sheet opens wide as today's
Books reads.

Today, the big city (`pictures/NNN-services-...--city.png`): Health `028` overview, `138` wide, `139` general
care, `140` childcare, `141` senior care, `142` death care, `143` books; Education `144` overview, `145` basic
ladder, `146` college, `147` university, `148` professions, `149` books; Utilities `040` overview, `150` wide,
`151` books; Safety `152` overview, `153` police, `154` prisons.

| ★ Health | ★ Health's pages |
|---|---|
| ![](mock-04-health.png) | ![](mock-05-health-pages.png) |
| **★ Education** | **★ Utilities** |
| ![](mock-06-education.png) | ![](mock-07-utilities.png) |
| **★ Safety** | |
| ![](mock-08-safety.png) | |

- **Mockup 4, Health ★.** What changed: the four systems become tabs that carry their worst figure (Health
  "2% · least", Education "none", Utilities "power 13%", Safety "2 unheld"). The head is the sick rate, 11.0%,
  and one bar says what drives it: hunger is 8.0 of its points, and its link goes to Household money, not to
  more doctors. Childcare at 2% and senior care at 4% are alarms with what they cost in deaths (infants die 33.6
  times as often) and the Build. The four cares are cards; Childcare's page opens beside it, each thing it
  buys drawn from nobody served to everybody with today's dot.
- **Mockup 5, Health's pages ★.** What changed: General care leads with what it buys (362% served, 90% of the
  sick better), and its alarms are the staff and the money: 16,006 places empty for want of doctors, mended by a
  medical school, and $2.4B a month on care built 3.6 times over. Senior care has Childcare's shape; Death care
  says the ground is full and nobody lies unburied.
- **Mockup 6, Education ★.** What changed: the basic ladder as steps, a ring each, the narrowest red (high school
  has no seats for its 3,230). After school is Policy › Wages' ladder of qualifications, moved here (UX19D),
  with College, University and the professions on one page: what each step pays after the course's cost, its
  posts and holders, and for what is not built who would come and its Build. The money says it is tuition in,
  not a bill. The seat share, 60%, shows with a link to Policy › Promises, its one home.
- **Mockup 7, Utilities ★.** What changed: the head says what is wrong in one figure, 15% of the load delivered
  while the plants could make more than the city asks: the wires, with the Build that mends them. The month's
  power is one bar (delivered, lost, unserved). Overview and Books become Overview, Power and Water. The money
  says power's $7.56B is mostly its sale to the city's own water works.
- **Mockup 8, Safety ★.** What changed: four tabs (Overview, Police, Prisons, Books) become one page. The head is
  the crime, 22 a month, a tenth of Canada's, and what makes it: crowding is 15.6 of it, so the alarm's mend is
  homes, not police. New: a station's forecast on its Build ("21.7 → 21.7": one more takes nothing off), which
  today's Police tab works out in the screen; it moves to the model.

## Government

Today, the young town: `pictures/057-government-overview--town.png`, opened wide `167-government-overview-wide--town.png`,
`168-government-revenue-wide--town.png`, `169-government-spending-wide--town.png`; the tax rates from
`104-policy-taxes-everything--town.png`.

| ★ the overview | ★ Revenue and Spending |
|---|---|
| ![](mock-09-government.png) | ![](mock-10-government-budget.png) |
| **★ the month as a flow, on the overview** | |
| ![](mock-14-government-flow.png) | |

- **Mockup 9, ★.** What changed: Government is a panel page; today it opens wide over the map. One result
  leads, the budget's surplus, with the year's deficit beside it. "Broke" is an alarm, drawn on one scale from
  broke to hoarding. "One month, three counts" puts earned, surplus and banked in a line, left to right, with
  the steps between. Money in is blue and money out amber, so no colour means two things. The central bank box
  goes to Bank (UX19C took it), one line left here. The young town, because there the three counts disagree
  most and the town is broke while in surplus.
- **Mockup 10, ★.** What changed: each tax shows its rate in its row, beside what it brings in, and the rate
  opens Policy › Taxes, its one home (UX19D: one dial, one home; the first drawing had a dial in the row). What
  is not a tax stands apart. Nothing-this-month is folded. Spending carries its own alarm (pensions wholly from
  revenue), Infrastructure's all-together cost, −$24.0k a month, as a line (its Books tab goes, UX19B), and
  every line has its way to change it.
- **Mockup 14, ★.** What changed: the overview's two bars, where it comes from and where it goes, become one flow,
  a Sankey: the nine lines taken in ($95.4k) into "Taken in", out to the seven lines of spending ($77.7k) and the
  $34.2k surplus, which the $16.6k exchange gain, no cash, joins alone. Every line has its icon; Revenue and
  Spending keep the rows.

**Where Output lives:** Sectors' first tab, "The economy", built (Jerus, 10:2x). Government's tabs are Overview,
Revenue and Spending (mockups 9, 10 and 14 still draw the Output tab where it is today). Today:
`pictures/170-government-output-wide--town.png`.

| ★ Sectors › The economy (the young town) |
|---|
| ![](mock-12-output.png) |

- **Mockup 12, ★.** What changed: GDP by spending is what the city makes and who buys it, beside Sectors'
  who makes it; only the government's $30.4k of it is the government's. One figure on top, the year's $4.32M;
  the alarms say construction is $179k of the month's $237k and the builders' materials make the trade
  deficit. The month is one bar with GDP as a tick, four tiles under it, and the imports by who buys them. The
  chart goes wide and to History. The young town, because it is growing and buying abroad; the big city's
  page has the same shape. UX21 (set B) puts the tab on Sectors' row.

## Statements

Jerus at 09:4x: sectors and banks keep an accounting-statement view, one click from the picture. No screen of
set A shows a sector's or a bank's books: the central bank line on Government opens Bank (UX19C's Statement
view), and a household's books (mockup 11) are `HouseholdAccounts.statementFor`'s every line, as today's.

## Flows (Sankeys)

Drawn: Household money's (mockup 13, required) and Government's (mockup 14). Not drawn: Utilities' power made to
who uses it, because the model splits what is asked by user (business 21.5 MW, the city's own 35.5 MW, at the
peak) and not the power delivered; a Sankey there needs a read-only getter, the month's delivered MWh by user,
named in UX20 for later and not built by it. Every width is a figure the page prints; where the model charges a
flow the page does not print (the household's home fuel and parking), the band is hatched and has no figure.

## What the figures showed (CHECK)

Found while reading today's pages; each is for UX20's builder to settle, not a figure changed here.

- Education's seat price reads $21,070 a month on the basic ladder and $11,705 in its Books.
- Education's "posts for them" (University 60, College 401, Medical 36) disagree with the ladder's posts (164,
  1,656, 128), and People › Work's University count (274) is a third.
- Education's tile "The bill $360k/mo" and its Books' "Net cost to the city $360k" are tuition coming in.
- Power's $6.96B sale to the city's own water works stands in both books, so each looks larger than it is.
- The police forecast ("one more station takes off ...") is worked out in `ServicesScreen.forecastWords`, from
  `Crime.coverageOf` and `crimesAt`: it wants a model getter that the screen reads.
- Government's "−$8k without the non-tax lines" has no getter of its own on `GovernmentView`.
- Infrastructure's −$24.0k all-together cost is not one of Spending's lines today: a getter settles it.
- A household's opened statement does not foot: its lines leave $142.4k, it prints $139k left over; the fees
  `statementFor` charges carry the homes' fuel and the parking bays, which the page never prints.
- The matrix's cell counts (`Household.households`) and the orphans' month are the model's but not on today's
  page; the months-of-cover view needs a getter.

## Pictograms and new icons

The rule (Jerus, 12-02): wherever the redesign names a sector, a building, a good, a service, a household shape, a
tax or a page, its icon goes with it, in the rows, the chips, the doors, the Sankeys' labels and the matrix's rows
and columns. Three are new, each an SVG path for `ui/Icons` in the frame's style:

- **RIGHT**, a chevron to the right (Lucide "chevron-right"), the arrow between the education ladder's steps;
  `ui/Icons` has its left twin, the path line's Back.
- **PERSON**, one person (Lucide "user"), the single adult's row.
- **COUPLE**, two people (Lucide "users"), the couple's row.

Every other icon is today's: the shapes CHILD, BIRTH, BACKPACK, POPULATION, HOUSE_TWO, CANE, WHEELCHAIR, COIN,
ALERT, OFFICES, HOUSE_HEART, BOOKS, CELL; the tiers WRENCH, GEAR, BOOKS, BRIEFCASE, FILES, GEM_TOWER.

## The queue line

    UX20  People, Household money, Services and Government redone to UX19A's picks (docs/queue/UX20.md): after UX14 and UX18
