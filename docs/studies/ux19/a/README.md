# UX19A - People, Services and Government redone: the mockups

Study UX19, set A, 2026-12-02: "every panelled screen redone, mocked up for Jerus's picks". Set A is People and
Household money, Services' four systems with every sub-page, and Government's four pages. Sets B to D draw the
other screens in the same frame. The build is `docs/queue/UX20.md`, written to the recommendations (★); each
pick has a letter, so his other choice swaps in by it.

The redesign follows UX7 (Build) and UX15 (Borrow): groups, an icon per thing, cards, the few figures that
matter on top, the alarms where the eye goes, and new choices where they earn a place. It is not today's page
narrowed into the panel (UX9 to UX12 did that and kept every figure). The frame is UX1's ★ with the strip as
UX2 builds it (`lib/`, copied from `docs/studies/ux15/lib`). The white labels belong to the mockup, not the
interface; a yellow **NEW** tag marks a choice the game does not offer today.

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
part at once).

## People

Today: `pictures/026-people--town.png`, the whole page `136-people-wide-whole--town.png`, and the big city's
`026-people--city.png`, `136-people-wide-whole--city.png`.

**P1, People's shape.** ★ A: one page of groups, the alarms first. B, alternative: a board of cards.

| A ★ one page of groups (the young town) | B, alternative: a board of cards (the big city) |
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

| ★ the big city |
|---|
| ![](mock-03-household.png) |

- **Mockup 3, ★.** What changed: the head is the hunger and its reason. 59.1% ate less than a basket, and a full
  basket costs $1.53M against the commonest take-home of $528k. One bar says why they go short (can't afford
  it, the shelves ran short, or fed), with the two ways at it. The tiers carry the money and the food on one row,
  so the page no longer says "all cover their month" above food that says otherwise. The retired's $0 pension
  is an alarm, not 25 red rows. A household's books open beside the page. The big city, because the young town
  has nobody short: its page draws "Nobody goes short" in one line. One drawing; no alternative earns a place.

## Services

(Drawn next: mockups 4 to 8.)

## Government

Today, the young town: `pictures/057-government-overview--town.png`, opened wide `167-government-overview-wide--town.png`,
`168-government-revenue-wide--town.png`, `169-government-spending-wide--town.png`; the tax rates from
`104-policy-taxes-everything--town.png`.

| ★ the overview | ★ Revenue and Spending |
|---|---|
| ![](mock-09-government.png) | ![](mock-10-government-budget.png) |

- **Mockup 9, ★.** What changed: Government is a panel page; today it opens wide over the map. One result
  leads, the budget's surplus, with the year's deficit beside it. "Broke" is an alarm, drawn on one scale from
  broke to hoarding. "One month, three counts" puts earned, surplus and banked in a line, left to right, with
  the steps between. Money in is blue and money out amber, so no colour means two things. The young town,
  because there the three counts disagree most and the town is broke while in surplus.
- **Mockup 10, ★.** What changed: each tax has its own dial in its row. A step there shows what it would do
  before it is kept; this is new (today the row says "set it ›" and leaves the page). What is not a tax stands
  apart. Nothing-this-month is folded. Spending carries its own alarm (pensions wholly from revenue), and every
  line has its way to change it.
