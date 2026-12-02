# UX19C - Finances, the Bank, the central bank and Trade, redone: the mockups

Study UX19, set C, 2026-12-02 (Jerus, 08:50 through the desk chat: "yes mockup first ... the ui can start implementing").
One of four sets (UX19A to UX19D) drawn on one frame. The implementation brief is `docs/queue/UX22.md`, written to
the picks.

Every screen here is redesigned the way UX7 redid Build and UX15 redid Borrow: groups, an icon per thing, cards, the
few figures that matter on top, the alarms where the eye goes, and new choices where they earn a place. It starts
from UX11's and UX12's panel forms (0.9.249 and 0.9.252), not from today's page narrowed, and it keeps UX12's danger
colours at the model's own lines (`ui/Danger`, `docs/queue/UX12-notes.md` 4). Borrow is UX15's and is drawn only
as its doors stand; nothing here places a building on the map (UX18).

The mockups are drawn in the game's own look over UX1's map grounds at 1920x1080. The white labels are the
mockup's, not the interface; the yellow one says which mockup it is and where its figures come from.

## The picks

Jerus saw mockups 1 to 11 at 09:4x on 2 December and approved every starred one: "ok this is good, yes do the
recommended". At 10:2x every pick was made ("And yes rec"): the starred mockups are built everywhere, and both
model changes (the fund's What it earns, the floor under the vault) are built. The redrawn Finances hub (9 and 10)
is the hub; today's tidied (1 and 2) will not be built. The brief, `docs/queue/UX22.md`, writes each screen as
decided.

What moves between tabs is `moves.md`, one row a thing: where it was, where it goes, why, and the mockup that
draws it. Each mockup that moves something says so in its white label.

He added (the same message): sectors and banks keep a Statement view, an accounting statement one click from the
picture. Here that is the commercial bank's books (mockup 16) and the central bank's (mockup 17).

And at 10:2x: "By pictograms you know i mean diagrams like sankeydiagrams or similar right?" Mockups 18 and 19 are
Sankeys, drawn by the kit's `sankey()` (`lib/set.js`), which is UX24's drawer in the mockups' terms:
`docs/queue/UX24.md` is one Sankey drawer for every flow, ahead of UX22. Every band is a figure a public getter
gives; where the model does not keep a flow, the mockup says so and the brief names the read-only getter.

## The screens

Each: today's pages in `pictures/`, the mockups, what changed in one line, the pick, and which city and why.

### Finances' hub

- Today: `061-finances--young.png`, `061-finances--big.png`, `171-finances-wide--young.png`.
- `mock-09-finances-hub-redrawn` (young town, ★, Jerus's pick) and `mock-10-finances-hub-redrawn-city` (big city,
  ★, the same design): the city's balance sheet as one picture, what it owns against what it owes, by line or
  by holder; the debt service on its 12% and 25% lines; four action doors; what falls due, with the standing
  orders as chips. Money and the bond market move out (`moves.md`). The one new figure is "Owns", the
  treasury plus the fund's worth.
- `mock-01-finances-hub` (young) and `mock-02-finances-hub-city` (big): today's hub tidied, not taken.
- Both cities: the hub is where the eye lands. The town owes 152% of GDP with $435k in hand; the city owns $6.04T
  against $60.3B owed.

### Finances › The position

- Today: 172 to 175 (`--young`), 175 (`--big`).
- `mock-03-finances-position` (young, ★): four tabs become one page of cards with jump chips: the debt
  against GDP, the service on its lines, home and abroad, your rate. The market's path moves to the dials
  (mockup 13).
- The town: its debt is 152% of GDP and its service is constrained; the city owes 5%.

### Finances › The book

- Today: 176, 206, 207 (`--young`).
- `mock-04-finances-book` (young, ★): each line a card with its life bar and what closing it at fair would
  cost; a line's page and its close ticket become one docked ticket, fair against the holders' asks, with a new
  chip, what the cash pays.
- The town: four lines, and the cash short of any buyback; the big city has one dollar bond.

### Finances › The city's fund

- Today: 180 to 183 (`--big`).
- `mock-06-finances-fund` (big, ★): four tabs become one page: a neutral verdict ("it pays the treasury twice
  what it earns"; the fund has no danger line), ten years with the rescue flagged, the holdings as a treemap
  with Search as its box, the month as a waterfall; its rules docked. New: a withdrawal rule, What it earns
  (a model change).
- The city: the young town's fund is empty.

### Bank › The bond market (moved from Finances)

- Today: 178, 179 (`--big`).
- `mock-05-bank-bond-market` (big, ★): every business's bonds become a third place on the Bank's switch,
  beside the loans of mockup 8; a bond's book is docked.
- The city: 47 bonds of 4 businesses; the young town has 4 bonds of 3.

### Bank › The commercial bank

- Today: 184 to 190 (`--young`).
- `mock-07-bank` (young, ★): the Bank's choice page becomes a switch (the commercial bank, the central bank,
  the bond market). The verdict sits on its capital gauge, with four figures and what to watch (the desk's book
  past its cap), six doors and the ladder of rates as bars; the trading desk is docked.
- The town: its bank lives on its desk; the big city's bank is mockups 8 and 11.

### Bank › The commercial bank › Lending

- Today: 188 (`--big`, `--young`).
- `mock-08-bank-lending` (big, ★): borrowers worst first, each with a leverage bar on the model's 0.90x and
  1.50x lines, and the worst docked (Freight, stage 2). New: the map tinted by credit stage.
- The city: its Freight is in stage 2; every young borrower is in stage 1.

### Bank › The commercial bank › Its books

- Today: 186, 187, 190 (`--big`, `--young`), 191 (`--big`).
- `mock-11-bank-books` (big, ★), the picture view: Profit, Balance sheet and Capital & owners become one
  page with jump chips: the waterfall read down, the sheet (as two bars here, as a Sankey in mockup 18), both
  capital ratios on the model's lines, its owners and its record docked.
- `mock-18-bank-sankey` (big, ★), the sheet as a Sankey, in the two bars' place. What it shows: where the
  commercial bank's money comes from and where it is. Every band is a line of `bankSheet`; the bank stands at
  its TOTAL ASSETS, the loans at their gross; the allowance is a closing band; a year ago is docked.
- `mock-16-bank-statement` (big, ★), the Statement view behind the same page's switch: the statement of profit
  or loss and the statement of financial position side by side, every line of today's
  (`SectorStatements.bankIncome`, `bankSheet`), with subtotals, totals and this month against the last and a year
  ago.
- The city: its bank was rescued and binds on leverage; the young town's binds on its risk-weighted ratio.

### Bank › The central bank

- Today: 192 to 194, 197 (`--young`), 177 (`--young`, Finances' Money).
- `mock-12-central-bank` (young, ★): inflation against the target is the verdict, drawn on one scale with
  the rate. The Inflation & trust tab becomes that card. Its sheet is three lines; six cells say what it sets,
  among them what it lends the city against its ceiling (UX19A's move). Money is docked, moved in from
  Finances.
- The town: 9.79% is the alarm; the big city's is deflation.

### Bank › The central bank › The dials

- Today: 193 (`--big`, `--young`), 175 (`--big`); Policy 113 to 115 are UX19D's pictures.
- `mock-13-central-bank-dials` (big, ★): one home for the dial, its rule, the currency's five ways and
  reform (moved from Policy, UX19D) and the market's path (moved from Finances), on one rate line.
- The city: its dial is held by hand, 1.11 points over its rule.

### Bank › The central bank › Its books

- Today: 195, 196, 197 (`--young`), already statements.
- `mock-17-central-bank-statement` (young, ★), the Statement view: its statement of profit or loss, its
  statement of financial position and its money, in mockup 16's form (`CentralBankStatements.income`, `sheet`,
  `money`).
- The town: its window earns and its sheet has lines on both sides; the big city's earns nothing this month.

### Trade

- Today: 200 (`--young`, `--big`), 201 to 203 (`--young`).
- `mock-14-trade` (young, ★): the three gauges a shock is judged on become the verdict. The month across the
  edge, as steps, and what we trade, as bars, come onto the overview. Four doors replace six tabs, and the
  partners are docked.
- `mock-19-trade-sankey` (big, ★, Wide), What we trade as Sankeys. What it shows: what the city sold and bought
  abroad this year, good by good, and to and from whom, every ribbon a cell of `PartnerTrade`'s year; the month's
  river beside it, on the same drawer. The model does not keep the month's goods by nation (the brief names
  `PartnerTrade.monthCells()`), and the partners' month does not foot to the balance of payments ($106.8B sold
  by nation against $103.6B of exports), so the two are drawn apart.
- The town: its vault is empty and two of the three gauges are red; the city trades with five nations.

### Trade › The vault and the $

- Today: 204, 205 (`--big`).
- `mock-15-trade-vault` (big, ★): the currency and the reserves become one page under the same gauges. The
  cover has the exchange's steps to 3 and 6 months, and the rate sits against parity and the fair level on the
  model's 25% and 50% lines. How the rate is set moves to the dials. New: a floor under the vault, a standing
  order (a model change).
- The city: its vault holds something; the town's holds nothing.

## Where the figures come from

Two cities, both drawn by `ui.PagePictures` on 0.9.253 (1ab71eed3) on 2026-12-02, Finances, Bank and Trade:

| city | how | month | people |
|---|---|---|---|
| the young town | a copy of slot 1 (Rotterdam) on scratch, `PagePictures <copy> 1 1 OUT finances bank trade` | 115, 1 July 1909 | 1,888 |
| the big city | the playtest's own city, `PagePictures playtest 2400 1 OUT finances bank trade` | 2,406, 1 June 2100 | 48,409 |

The playtest's city at month 2,406 is not UX1's (174,226 people) or UX15's (276,853): the batches since have moved
its path. Every figure in a mockup is one printed on today's page of the same city, unless its line says it is new;
the pictures used are in `pictures/`, named `NNN-page--young.png` or `--big.png`.

Mockup 16's lines are not on a picture: today's page draws the bank's sheet as a summary and its statements
one toggle away. They were read on scratch by a small driver, not in the tree. It plays the playtest's city to
the same month, with the same earth and world files, and prints `SectorStatements.bankIncome` and `bankSheet`
row by row. Its totals are 186's and 187's: interest $680M, profit $408M, kept $220M, $157.4B a side. It
corrected one transcribed figure: deposits from abroad a year ago were $74.2B. Mockup 18 draws the same sheet.
Mockup 19's figures come from the same driver on the same month, printing `ForeignAccounts`' month,
`Sectors.TradeByGood` and `PartnerTrade`'s snapshot: its 28 year cells are `mock-19-data.js`.

The map grounds are UX1's (`docs/studies/ux1/mockups/lib/ground-town.png`, `ground-city.png`), the town and a big
city of an earlier main: they are the ground only, and no figure is read off them.

## What is here

- `mock-NN-<screen>.html` and `.png`: the mockups.
- `lib/`: UX1's kit as UX15 copied it (`frame.css`, `frame.js`, the strip as UX2 builds it, with today's figures);
  `icons.js` read again from `ui/Icons.java` by UX1's `icons2js.py` (207 icons on 0.9.253); `set.css` and
  `set.js`, this set's pieces (the verdict, the head, the doors, the ladder, the standing orders, the docked card,
  the gauge, the list row, the statement, the Sankey).
- `pictures/`: today's pages used, from `ui.PagePictures`.
- To render one: Edge headless from PowerShell, `--headless=new --disable-gpu --hide-scrollbars
  --user-data-dir=<a scratch folder> --window-size=1920,1080 --screenshot=<png> file:///<html>`. Without its own
  profile Edge writes nothing; if a page has a script error Edge writes a blank page and does not exit (end it by
  its process id).

## The new icons

The game has none for these yet. They are drawn in `ui/Icons.java`'s outline style (Lucide, ISC: 24x24, a 2px
stroke) and sit in `lib/set.js`; the brief adds the ones the picks use to `Icons`.

| icon | what it marks | where |
|---|---|---|
| `RIGHT`, `BACKC` | a row's chevron, the panel's back | every mockup (the kit) |
| `CALENDAR` | a date: what falls due, History's door, a year ago | 1, 2, 3, 4, 5, 7, 12, 13, 18 |
| `ROLL` | the rollover | 1, 2, 9, 10 |
| `LIFEBUOY` | a rescue: the bank's, the fund's, when the bank fails | 1, 2, 6, 9, 10, 11 |
| `CEILING` | a ceiling or a cap | 1, 2, 9, 10, 13 |
| `GLOBE` | the currency, the world | 1, 2, 3, 4, 9, 10, 14, 15, 18 |
| `CANDLES` | the bond market | 1, 2, 4, 5, 7, 9, 10 |
| `PIE` | owners, shares of a whole, the Picture view | 3, 5, 7, 11, 16, 17, 18 |
| `SEARCH` | the holdings' search box | 5, 6 |
| `ARROW_IN`, `ARROW_OUT` | money in and money out of the city | 6, 11, 14, 15 |
| `THERMO` | inflation | 12 |
| `HANDSHAKE` | trust | 12 |
| `VAULT` | the vault of reserves | 3, 12, 13, 14, 15 |
| `PERCENT` | the policy rate's dial | 1, 2, 3, 5, 12, 13 |
| `LAYERS` | a stack or a floor: lines on lines, the vault's floor, off the sheet | 3, 15, 18 |
| `MAPTINT` | a map tint | 8 |

A good's icon is its own where the set has one, as mockups 14 and 19 draw them (`BRICKS`, `CROISSANT`,
`TRACTOR`, `BOTTLE`, `INGOT`, `GIRDER`, `GEAR`, `VAN`, `HAM`, `APPLE`, `LEAF`, `COW`, `FUEL_PUMP`, `OIL_CAN`,
`HEAP`, `LOGS`, `WOOD_PELLETS`, `PAPER`, all in `Icons` today). `Icons.ofGood` learns them; today it draws `FOOD`
for every good it does not name.

## Its rows in the queue

    | UX24 | Ahead of UX22: one Sankey drawer for every flow (UX19C, Jerus 12-02 10:2x, "diagrams like sankeydiagrams"): Sankey (pure) and ui/SankeyPane through Kept, SankeyCheck (every width sums to the figures it splits, within a cent or a unit), Trade's river and the Operations card moved onto it | [UX24](docs/queue/UX24.md) |
    | UX22 | After UX24, UX14 and UX18: Finances, the Bank, the central bank and Trade redrawn to UX19C's picks (Jerus, 12-02): the hub as the city's balance sheet, one page each for the position, the book, the fund, the bank's books and the vault and the $, the Bank's switch (the commercial bank, the central bank, the bond market moved from Finances), the dials as one home for the rate and the currency, the Statement view kept, the bank's sheet and Trade's goods by partner as Sankeys; two model changes (the fund's What it earns, the floor under the vault) | [UX22](docs/queue/UX22.md) |
