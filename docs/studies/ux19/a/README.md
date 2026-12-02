# UX19A - People, Services and Government redone: the mockups

Study UX19, set A, 2026-12-02: "every panelled screen redone, mocked up for Jerus's picks". Set A is People and
Household money, Services' four systems with every sub-page, and Government's four pages. Sets B to D draw the
other screens in the same frame. The build is `docs/queue/UX20.md`, written to the recommendations (★); each
pick has a letter, so his other choice swaps in by it. Jerus saw mockups 1 to 7 and 9 to 11 at 09:4x and
took the recommendations ("yes do the recommended"): People A and Household money A are decided, and their
alternatives will not be built. G4, where Output lives, is the one choice still open.

Since Jerus's word at 09:28 the set is a redesign and a tidy-up both, and things move between tabs where they
belong: `moves.md` is the table of every move (thing, old tab and page, new tab and page, why).

The redesign follows UX7 (Build) and UX15 (Borrow): groups, an icon per thing, cards, the few figures that
matter on top, the alarms where the eye goes, and new choices where they earn a place. It is not today's page
narrowed into the panel (UX9 to UX12 did that and kept every figure). The frame is UX1's ★ with the strip as
UX2 builds it (`lib/`, copied from `docs/studies/ux15/lib`). The white labels belong to the mockup, not the
interface; a yellow **NEW** tag marks a choice the game does not offer today.

| mockup | screen | city | what it changes | pick |
|---|---|---|---|---|
| `mock-01-people` | People | young town | one head, the alarms, six groups; Health's care cards become one line | P1 A ★, decided |
| `mock-02-people-board` | People as a board | big city | six cards, each opening its page | P1 B, not built |
| `mock-03-household` | Household money by the tiers | big city | the hunger and its reason on top; money and food on one row a tier | H1 B, not built |
| `mock-04-health` | Services › Health | big city | the four systems as tabs with their worst figure; the sick rate and its drivers; care as cards; Books goes | HE1 ★ |
| `mock-05-health-pages` | Health › General, Senior and Death care | big city | each care's page: what it buys from nobody served to everybody, who it reaches, its Build | HE1 ★ |
| `mock-06-education` | Services › Education, and After school | big city | the ladder as steps; After school is Policy's ladder of qualifications with the colleges on one page | E1 ★ |
| `mock-07-utilities` | Services › Utilities, and Power | big city | the head says the wires, not the plants; Overview, Power, Water; the money nets the city paying itself | U1 ★ |
| `mock-08-safety` | Services › Safety | big city | one page for four tabs; crime and what makes it; a station's forecast on its Build | S1 ★ |
| `mock-09-government` | Government | young town | a panel page; the surplus leads, "broke" an alarm, three counts in a line | G1 ★ |
| `mock-10-government-budget` | Government › Revenue and Spending | young town | each tax's rate in its row; what is not a tax apart; Infrastructure's cost a Spending line | G2, G3 ★ |
| `mock-11-household-matrix` | Household money as everyone's month | big city | the matrix: every shape by tier, the retired, those outside the families; a cell opens its books | H1 A ★, decided |
| `mock-12-output` | Sectors › The economy (today Government › Output) | young town | what the city makes and who buys it, moved to Sectors | G4 A ★ (B: stays in Government) |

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

**P1, People's shape.** ★ A, decided: one page of groups, the alarms first. B, not built: a board of cards.

| A ★ one page of groups (the young town) | B: a board of cards (the big city) |
|---|---|
| ![](mock-01-people.png) | ![](mock-02-people-board.png) |

- **Mockup 1, A ★.** What changed: the seven tiles become one head and the town's alarms, each with the way to
  mend it; then six groups, every one with an icon. The care cards that repeat Health become one line. The
  young town, because every group has figures there (the idle, the doubled-up homes, the orphans, a ladder whose
  posts want diplomas). New: "light the homes on the map", and a link from the EI line to the EI dial.
- **Mockup 2, B.** What changed: the same head and alarms, then six cards, one per group. Each card has its
  figure, its line and a small drawing, and opens its own page (drawn: People › Work). The big city, where the
  board's colours matter: Homes and Work amber, Household money red.
- Why A: People is read top to bottom. A shows all of it in two screens, every figure in view; B costs a click
  per group and six pages to keep.

## Household money

Today: `pictures/027-people-household--city.png`, the whole page `137-people-household-wide-whole--city.png`.

**H1, Household money's shape.** ★ A, decided: everyone's month as a matrix. B, not built: the tiers.

| A ★ everyone's month (the big city) | B: the tiers (the big city) |
|---|---|
| ![](mock-11-household-matrix.png) | ![](mock-03-household.png) |

- **Mockup 11, A ★.** What changed: Jerus's matrix, "how everyone is doing cashflow wise in one glance, ...
  while being able to click". Every family shape down the side in two bands (young adults, established), the
  six pay tiers across, each cell the month's money left over, coloured from deep red to green, a cell with no
  such household blank. Under them the retired by their former tier, and those outside the families: out of
  work on EI, EI run out, the owners, the orphans, the students, the prisoners. A cell opens that household's
  books beside the page (single adult, unskilled, established: $139k left over, every line of
  `HouseholdAccounts.statementFor`). The orphans' month is the model's but not on today's page, so its cell is
  hatched with "?": never an invented figure. New: a "months of cover" view of the same cells. Today's grid is
  wide-only; the 20 retired list rows and the "3 of 82 kinds" chips become the bands.
- **Mockup 3, B.** What changed: the head is the hunger and its reason. 59.1% ate less than a basket, and a full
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

| ★ Health (HE1) | ★ Health's pages (HE1) |
|---|---|
| ![](mock-04-health.png) | ![](mock-05-health-pages.png) |
| **★ Education (E1)** | **★ Utilities (U1)** |
| ![](mock-06-education.png) | ![](mock-07-utilities.png) |
| **★ Safety (S1)** | |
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

| ★ the overview (G1) | ★ Revenue and Spending (G2, G3) |
|---|---|
| ![](mock-09-government.png) | ![](mock-10-government-budget.png) |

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

**G4, where Output lives.** ★ A: Sectors' first tab, "The economy". B, the alternative: Government's fourth tab,
drawn the same (mockups 9 and 10 show the tab where it is today). Today: `pictures/170-government-output-wide--town.png`.

| ★ A, Sectors › The economy (the young town) |
|---|
| ![](mock-12-output.png) |

- **Mockup 12, G4 A ★.** What changed: GDP by spending is what the city makes and who buys it, beside Sectors'
  who makes it; only the government's $30.4k of it is the government's. One figure on top, the year's $4.32M;
  the alarms say construction is $179k of the month's $237k and the builders' materials make the trade
  deficit. The month is one bar with GDP as a tick, four tiles under it, and the imports by who buys them. The
  chart goes wide and to History. The young town, because it is growing and buying abroad; the big city's
  page has the same shape. UX19B was mailed for the tab on its Sectors row (09:38).

## Statements

Jerus at 09:4x: sectors and banks keep an accounting-statement view, one click from the picture. No screen of
set A shows a sector's or a bank's books: the central bank line on Government opens Bank (UX19C's Statement
view), and a household's books (mockup 11) are `HouseholdAccounts.statementFor`'s every line, as today's.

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
- The matrix's cell counts (`Household.households`) and the orphans' month are the model's but not on today's
  page; the months-of-cover view needs a getter.

## New icons

One: RIGHT, a chevron to the right (Lucide "chevron-right"), the arrow between the education ladder's steps;
`ui/Icons.java` has its left twin, the path line's Back. Every other icon is today's.

## The queue line

    UX20  People, Household money, Services and Government redone to UX19A's picks (docs/queue/UX20.md): after UX14 and UX18
