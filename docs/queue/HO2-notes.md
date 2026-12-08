# HO2 - owners through life (notes)

The row (QUEUE.md, HO3 folded in at the triage): an owner moving stage trades up or down a door at the month's price; an
estate sells the home, the mortgage first, the cash to the heirs; leavers sell and take the net; HO3, the card and the home
on the screens. Designed in `docs/studies/spec-credit-housing.md` §2.4 and §7. Cut from main 84bfdac62 (0.9.295).

## 1. The brief's account against the source

- **Estates and leavers were already HO1's**, through the listings and funded closes: a death (DYING_ALONE) carries the
  cell's homes to `HouseholdBalance.captureEstateHomes`, an ESTATE cohort; a departure (LEAVING) to
  `captureOutboundHomes`, an OUTBOUND cohort; `HomeMarket.intakeFlows` takes both the same month, lists them at the
  class's quote, and a close pays tax, interest, principal, fees and costs in that order before the net goes to the heirs
  (`receiveEstateCash`) or out of the city (`NET_OUTBOUND`, MoneyAudit's HomeProceedsLeft). HomeMarketCheck proves it on
  main: the intake (its "an estate's, an outbound's and a default's homes leave the households' titles" block), the
  claims in priority with the net to the heirs, `leaving()`, and the cohorts sold in lots in section 29. Nothing of the
  row's second and third rules was missing, so HO2 builds none of it again.
- **The stage trade was the gap.** On main `moveHomes` carries a mover's home into the cell it moves to as it was: the
  established couple's family house into retirement, the young couple's studio to 35. No owner ever sold to move, and no
  buyer brought equity (R1g-H-O: "every buyer is a first buyer").
- **Red on main.** HomeMarketCheck section 45 (new) with `trades(m)` taken out of `HomeMarket.month` (main's market, the
  same fixture): 13 of its 84 checks red, among them "homes were put up to trade down (0.00000)" for the month the
  established retire, and "...to trade up (0.00000)" for the month the young move up. With it: 84 green, 0.02363 homes
  traded down and 0.01207 up of the 1.88090 the retirees brought (SINGLE_ADULT:SKILLED owns two-bedroom homes; its retired
  cells choose one bedroom), and 0.03018 up of the 0.46937 the young brought (SINGLE_ADULT:SKILLED:YOUNG owns studios; its
  established cell chooses one bedroom). The other red lines without the trades are the section's observer seeing no take
  (`takeStageMoves()` is the market's to call).

## 2. What changed

- **`HouseholdBalance`**: `moveHomes` records, for the three stage moves (RETIRING, AGEING_ON, MOVING_UP), the homes each
  carried into its new cell by class (`stageMoved`, transient, cleared at the next month's moves); `takeStageMoves()`
  hands them to the market; `tradeHomes(cell, key, homes)` takes that many homes of a class out of a cell's position,
  as a `HomeFlow` (the position's sums, its loans with it), the same shape as the estates' and leavers' captures.
  `addHomes(cell, key, total, cash, leaving)` (REV-HO2's delta, call 11), beside the four-argument one, which calls it
  with 0: `leaving` of the cell's homes, its traders' old ones that the market sells once the purchase is booked, count
  as gone from the room its households have to own homes. A piece another batch's swaps could use; no other caller.
- **`HomeMarket`**: a fifth seller kind, `Kind.TRADE` (seller 5, "trade"), sold as a spare home is: listed at its ask,
  closed when a buyer funds it, the claims in priority, the net (`NET_TRADE`) to the selling cell's savings, and a
  shortfall from its savings as a spare home's (`soldShort`, `SPARE_FROM_SAVINGS`). `trades(m)`, after the month's context
  is struck and before the listings: for each cell that buys, the door its stage would choose (`chosen()`, the best
  `HousingChoice.score` of the priced classes that suit its demand row: the renters' and the buyers' own choice), and for
  each class its movers brought, whether it is that door; if not, the share of them that can buy the chosen door at its
  quote with the home's equity put down beside their savings (`HomeLoan.regions`, the city's own rules and rate, the
  cell's credit shut-out) seek a door in a search of their own, bounded to more bedrooms (up) or fewer (down) than they
  have. The search carries the share that passed (`Search.pass`) and the trade it is (`Search.trade`, its place in the
  month's `pending` trades). **They buy before they sell** (REV-HO2 2, call 6): as the closings run (`closeBatch`), each
  group of new doors is booked with its traders' old homes counted as leaving (`tradersLeaving`), and those homes leave
  their cells' positions (`tradersSell`) only once the books took the group, a group the books refuse selling nothing
  (call 11); they go up as a TRADE cohort listed from the next month, and a trader that finds no door keeps its home. A search's traders are
  spread over the doors they can afford up to the share that passed, the rest finding none (REV-HO2 1, call 9).
  `Purchase` carries its trade (-1 a cell's own ask), so what each trade bought is told apart; a trader's ask is not held
  to the cell's owners cap, as it swaps a home for a home. A trade whose asks come to less than `TRADE_LEAST` (a
  millionth of a home, the page's own `HousingView.DUST`) closes none of them (call 10). Flows: STAGE_HOMES, TRADERS_SEEKING, TRADERS_BOUGHT,
  TRADERS_KEPT (the two together the traders sought), TRADED_UP and TRADED_DOWN (the homes put up, as their traders
  bought), NET_TRADE.
- **`MoneyAudit`**: HomeSaleProceeds adds NET_TRADE; HomeSoldShort's line names a traded home.
- **`HomeMarketCheck`**: section 29 puts up a row of every kind in two classes of three vacant titles; TRADE's three rows
  took it past them ("Transfer exceeds source holding", a crash, not a red), so each row is now a share of the three
  (.25 a row while they fit, 2.9 over the rows past that: .207 with HO2's 14), the premise unchanged (28 cohorts in 2
  classes, lots aggregate = one by one, 40 checks green); section 45, owners through life (below).
- **REU1's view, at the merge** (0.9.296): `HousingView.sellerOf` switches over `HomeMarket.Kind`, and the view, its
  picture and its check counted five sellers by hand. `HousingView.SELLERS` is now `1 + HomeMarket.Kind.values().length`;
  the words for the sixth are "an owner moving" (the view's listings, `HousingViewCheck.sellerWords`) and "from owners
  moving" (`HousingPicture.SELLER_WORDS`, a row only when a trader's home closed that month). No shared method changed.
  `HousingViewCheck.listingRows` builds its model rows under the page's dust rule (call 10).
- **The probe** (`docs/studies/r1g-h/R1gHProbe.java`) counts the sixth seller and the stage trades (eight new columns:
  the stage homes, traded up and down, the traders' homes sold, the net, and the traders sought, bought and kept).

## 3. The calls (★, each with its recommendation taken)

1. ★ **An owner who cannot buy the door it wants keeps its home.** The study's rule (§2.4) sells and rents. Check
   reality: a family that outgrows its home and cannot qualify for the next one stays, crowded; a retiree who cannot buy
   a smaller home keeps the house. Selling to rent at a stage change is rare, and the model would have turned every
   shut-out mover into a forced seller.
2. ★ **Under water, no trade.** An owner whose home's quote is not over what is owed on it does not sell to move: negative
   equity locks owners in (the Fed's lock-in finding, the study's [S25], is the rate's gap; the equity gap is the plainer
   case). Section 45 proves it with every class's quote under what is owed (2.35027 homes brought, all kept).
3. ★ **A door is a bedroom.** The stage's door and the home's are compared by bedrooms (`HousingChoice`'s own measure of
   capacity); the same count is no trade, whatever else differs (area, quality, form). A home that does not suit the new
   stage at all (the retired's step-free access) is an "up" trade bounded only below.
4. ★ **The trader's test is the first buyer's test**, with the home's equity at its own class's quote added to the
   savings mean: the down payment, GDS, TDS, the cash test and the stress rate as HO4's rules set them. The study's
   "borrows the difference if it passes" is this test.
5. ★ **Who trades is a share, not a cell**: the traders are the movers' homes times the share of the region masses that
   can buy the chosen door, times one less the cell's credit shut-out; the rest keep their homes (the homes of the traders
   who buy leave the cell's position, the rest stay averaged in it). No new dial.
6. ★ **A trader buys before it sells, and one that finds no door keeps its home** (REV-HO2 2, restated). Built first as
   the study has it ("sells and rents if not"): the trader's home left its position and was listed as the month began, and
   a trader whose search found no door rented. Check reality: an owner moving lists once it has its next door, or sells on
   a bridge loan or a sale condition, and lives in the home until closing; one that finds nothing stays. The model's way
   made them renters while their homes stood empty, and Real Estate lets only its own titles (`HousingMarket`), so those
   homes stood unlettable too. Measured on seed 0's 1900 city: 4.5% of the traders rented over m601-1300 as first built;
   with call 9 in, 27.68 of 152.40 to m2400 (18.2%), material. Of the reviewer's two ways (an occupied listing, or the
   listing lapsing) this is the second at its root: nothing is listed until it has bought, so nothing lapses. The
   traders' search runs with the month's (`traderSearches`); as the closings run, the homes of those who bought leave
   their positions (`tradersSell`, before the books take the new doors, so no household ever owns two) and go up as a
   TRADE cohort, listed from the next month. TRADERS_BOUGHT and TRADERS_KEPT split TRADERS_SEEKING.
7. ★ **HO3 is its own row, HO5** (below, section 5).
8. ★ **Section 45 watches the model through two private lists, set by reflection** (`stageMoved`, `traderSearches`,
   replaced by lists that log on clear()). The model's code runs untouched; a rename breaks the section loudly. Precedent:
   section 34's `captureSpareHomes` by reflection.
9. ★ **Traders buy no more than passed the tests** (REV-HO2 1, P1). A trader search spreads its traders over the doors
   they can afford; it divided by the share that could afford what was listed, so where the chosen class was unlisted
   (Real Estate lists a class only while its quote clears the reserve) and only dearer doors fit the bedrooms, every trader
   was pushed into the few rich buyers' sets at their down tiers, and the close checks only pooled cash and the bank's
   room. The search now carries the share that passed at the chosen door (`Search.pass`) and divides by the larger of
   that and what can afford the listings (`all / max(able, pass)`); the rest find no door and keep their homes.
10. ★ **A sliver of a trade does not close** (`TRADE_LEAST`, 1e-6 homes). Buying first, a trade puts up what it bought,
   and on a small city those are slivers: the section-29 village held 113 TRADE cohorts of 1e-9 to 1e-6 homes. They split
   section 29's two closings by title rows of 1e-21 homes (a class's slivers sold out, one way leaving a rounding and the
   other none) and HousingViewCheck's listings from its model rows (the page shows no cohort under `HousingView.DUST`, 46
   rows against 40). No owner moves for a millionth of a home: a trade asking less closes nothing and its traders keep
   their homes. Section 29 is unchanged and green. HousingViewCheck was left one line red, its model rows 53 against
   41 listings: with the village's movers keeping their homes, the smallest cells' estates, leavers and defaults (HO1's
   kinds) are cohorts of 1e-9 to 7e-9 homes, under the page's DUST. The page drops each such cohort before it sums its
   rows (`HousingView.listings`), and the check summed every cohort into its model rows. ★ Its model rows now take the
   page's own rule (an exit or cohort over `HousingView.DUST`), as the homes' total beside it already did (closed to
   DUST). It is a view check, REU1's, beside what is there; green after.
11. ★ **A group the books refuse sells nothing** (REV-HO2's delta). The traders' old homes left their cells just before
   each group's booking, and the households' books may still refuse a group (it then closes nothing, `done` 0): its
   traders would have sold their homes and bought nothing, the sell-and-rent call 6 removed, counted in both TRADED_UP or
   DOWN and TRADERS_KEPT. Today only a rounding could cause it. Putting the homes back through `addHomes` cannot work (its
   contracts check is for a new purchase, and the flow carries no lent contracts), so the order turned: the group is
   booked with its traders' homes counted as leaving (the overload in section 2, so the cell's owners cap sees the swap),
   and the sale follows only a booking that held. Money balances on every path.
   **What the order moves** (found on the fresh 80's seed 0, traced on the 1900 city). A trade's own group never books into
   the class it leaves, but the cell's own first buyers may buy that class in the same closing, and their group is often
   booked before the traders' sale: the homes then leave at the cell's average after those fresh homes, where 4ecd3c157,
   selling before every booking, sold them at the average before. The same homes leave and the city's money is right
   either way (the position is the cell's); their sums differ: at m26 the first trade's basis and loans a home 1.2e-4
   over 4ecd3c157's. Instrumented to m132, neither order refused a group and no trader bought the class it leaves; the
   sale run once after every booking (4ecd3c157's own `tradersSell`, deferred) parts the same way, so it is the booking
   before the sale, not the sale split by group. ★ Taken as it is: a capture is at the cell's average (`tradeHomes()`,
   as every capture is), and the average after the closing's bookings is the cell's as much as the one before. Selling
   first and putting a refused group's homes back exactly needs the loans' contracts kept beside the flow (a
   `HouseholdBalance` method to give them back), more than the few lines the delta allowed: a follow-up if wanted.

## 4. HomeMarketCheck section 45, owners through life

A live village (`ownerVillage` with its vacant blocks), buying on, the pension paid (the founding opens it at zero, OP1,
so the retired would have no take-home and neither buy nor trade), its working cells given cash to buy what is vacant and
four months played; the village's own trades are then sold to a rich cell, so each case starts with none for sale.
Every month played is audited (the pools and the households conserve money). Then, each from a reload: the established
retire (half of them, `setFlows`), the young move up (half), the young move up to doors lifted 1,000 times past anyone's
reach, both with every class under water, a home just under water (.99 of the least owed: the shortfall a sliver of the
savings, so the buyer's test alone would pass and the equity guard alone keeps them), the traders' door listed alone
and dear, and a month of slivers. It proves: the homes each cell brought are the ones the market weighed; the traders
sought no more than the movers brought, bought plus kept is sought, and the homes put up are what they bought (up plus
down); no more down than the homes of more bedrooms than the door; no cell puts up the class its stage would choose;
every home put up is closed or still listed; the cells' own searches seek the same first homes as the trades begin and
as the last trader search is put up (the traders own their homes until they buy); the net comes back to the cells, the
loans first; each trader search asks only doors inside its bounds; a lifted door: none traded; under water, and just
under: none traded; the door listed dear: no more buy it than passed and can pay it; a month of slivers: none closes; the books refusing the first traders' group (a filler position of no money
takes its cell past one home a household): its traders keep their homes, none of theirs is put up, and the homes put up
are the doors bought; and each case saves and loads at its month. 112 checks, 0 failed.

**Each guard red by its own mutation** (REV-HO2 3; HomeMarket.java copied, one line changed, section 45 run on it):

| guard | mutation | red |
|---|---|---:|
| the equity guard (`trades()`, a home under water does not trade) | the test removed | 3 |
| the bedroom bound (`Shopper`, a trader's doors more or fewer bedrooms than its own) | the bound removed | 4 |
| the scale (call 9) | back to `all / able` | 1 |
| buying first (call 6) | every trader's home put up as the trades begin | 2 |
| the floor (call 10) | the floor removed | 1 |
| the order (call 11) | the sale before the books, the leaving homes not counted (the order before) | 1 |

The `trading` gap the reviewer named (`searches()`: the cell's own search did not seek again the homes its traders put
up) is gone with buying first: no home leaves a cell before its trader has bought, so there is no gap to keep its search
from filling, and main's line is back. On the design before buying first its mutation was red 2.

## 5. HO3, the screens: queued as HO5

The screens need a pure view of the home market (the study's `HomeMarketView` and `HomeMarketViewCheck`). REU1's
`HousingView` (at its dry run while HO2 was built, on main since 0.9.296) already holds the tenure, the listings, the
sales by seller and the owners' bills. Built here, HO3 would have written a second view of the same getters while REU1
was still landing, and added sections to two screens of over 6,000 lines each (`PeopleScreen`, `BankScreen`) to a batch
that already moves the playtest. ★ HO5, queued in the ship file, builds the Household money page's tenure and market
(price, price over income, sales, months for sale, the stage traders) and the Bank tab's card and mortgage books on
HousingView, extending it where a figure is missing.

## 6. R1g-H-O, settled

The row: today's city owns .01-.06 of its homes for its first century and .20-.23 after, against Canada's 66-69%. GDS
and the down payment bind every first buyer, and no owner trades on equity or pays a loan off before an estate sells the
home. The probe (`docs/studies/r1g-h/R1gHProbe.java`, R1g-H's, with the trade columns added) was rerun on HO2, both cities,
2,400 months each, the playtest's own audit green in all of them; the same windows as R1g-H §2.

**Today's city** (`-Dplaytest.founded=today`)

| window | households (end) | owners (young / est. / retired) | main's owners (R1g-H §2) | stage homes/yr | traded up / down /yr | traders' homes sold/yr | all homes sold/yr |
|---|---:|---|---:|---:|---:|---:|---:|
| m373-600 | 78,787 | .018 (.014 / .031 / .011) | .011 | 20 | 0.5 / 0.0 | 0.5 | 47 |
| m601-1200 | 673,245 | .041 (.031 / .072 / .025) | .061 | 594 | 19 / 6 | 24 | 2,010 |
| m1201-1800 | 2,542,001 | .185 (.117 / .327 / .168) | .202 | 11,292 | 533 / 563 | 1,096 | 21,030 |
| m1801-2400 | 3,499,582 | .250 (.162 / .411 / .270) | .231 | 26,330 | 1,171 / 1,601 | 2,772 | 43,103 |

- **Owners trade on equity now:** about a tenth of the homes the stage movers bring trade (9.7% in m1201-1800, 10.5%
  after), and traders' homes are 5-6% of all homes sold. Most movers' homes already suit their new stage or their owners
  cannot buy the next door; those keep their homes (calls 1 and 2).
- **The owner share does not move, by design:** a trade sells one home and buys one. It ends at .250 against main's .231
  (3.50 million households against 3.65 million), inside the path's own noise.
- **What binds first buyers is unchanged** (`-Dr1gh.tests`, the cheapest class): early it is the savings (.16-.20 of the
  seekers pass at m120-m600, GDS .18-.24); from m1800 it is GDS (.006 and .037 pass at m1800 and m2400) while the savings
  pass .60-.98. HO2 adds no first buyer.
- **Paying off is not built**, and it is not in HO2's design (§2.4 has the trades, the estate's sale and the leaver's).
  An owner pays its loan down month by month, but a cell's position is the average of its owners, so a new buyer's loan
  blends in and no position is ever clear (the probe's "mortgaged 1.00" is a ceiling, R1g-H §7). R1g-H's record has 31%
  (1941, non-farm) to 46% (cities over 30,000) of owners mortgaged. ★ Owning outright needs (a) positions by vintage or (b) a
  prepayment rule, either a change to HO1's books that moves the playtest. Left to Jerus as pending row HO2-A, with the
  recommendation (b): prepaying from savings above a buffer, a few per cent of the balance a year, as Canadian
  mortgages allow.

**The 1900 city** (the playtest's own, seed 0, and seed 1 beside it)

| | m601-1200 households / owners | m1201-1800 | m1801-2400 |
|---|---|---|---|
| main, seed 0 (R1g-H §2, rerun here to the digit) | 5,096 / .131 | 32,781 / .054 | 217,186 / .028 |
| HO2, seed 0 | 1,556 / .237 | 1,764 / .324 | 8,315 / .206 |
| HO2 mended (calls 6 and 9), seed 0 | 4,832 / .091 | 18,271 / .050 | 87,042 / .015 |
| HO2 mended (calls 6, 9 and 10, 4ecd3c157), seed 0 | 17,927 / .015 | 130,632 / .012 | 852,327 / .006 |
| main, seed 1 | 6,353 / .139 | 22,643 / .074 | 183,102 / .017 |
| HO2, seed 1 | 4,897 / .125 | 23,332 / .087 | 257,004 / .017 |

- **Seed 0's path parts from main's at the first trade**: m60, a hundredth of a home a year traded up. The
  two runs are a few households apart at m180 and m600 (967 against 969; 1,481 against 1,508). At m800-840
  main's town takes in a wave of newcomers (1,438 to 2,403 households); HO2's does not, and its town stays near 1,500
  households to m1300. **With `trades(m)` taken out, HO2's run is main's to the digit** (all 41 of main's columns, every
  year to m2400, `target/ho2off-r1gh-1900.csv`), so the rest of the change is neutral.
- **Seed 1 goes the other way**: HO2's town ends larger than main's (257,004 households against 183,102). The stall is
  one path's draw, not a mechanism, as far as two seeds show; the 80-run ensemble is the verdict (section 8).
- The 1900 town's owner share rises where its path stalls (.324 over m1201-1800 on seed 0), most in its retired cells
  (.612 at m1200 against main's .154): the same owners over fewer households.
- **Seed 0 traced (REV-HO2 4, on 24272b317)**, from m60 where it parts, the trades by window: traders sought .10 / .02
  / .20 doors at m61-200 / m201-400 / m401-600, 11.98 at m601-800, 25.95 at m801-1000, 41.02 at m1001-1300, of
  which .04 / .02 / .20 / 11.12 / 24.49 / 39.75 found one; those who found none and rented, 4.5% over m601-1300; homes
  sold short from savings $3, $6 and $65 a window; savings a household rose from 11 to 95. The towns are equal at m720
  (1,456 households against 1,457); main's wave comes at m800-1036 and HO2's town's jobs stay near 2,400. Its owners at
  m1200 are main's (517 against 494): the share is the denominator. No forced seller (calls 1 and 2 keep the shut-out and
  the under water), no savings drained, no supply pulled: the trades before the parting total .3 of a household.
- **The control: main with a dollar moved at m60** (one cell's savings, nothing else): 2,123 households at m840
  against main's 2,403, 8,743 at m1080 against 4,328, 9,418 at m1200 against 5,096. A dollar at m60 parts the path as
  far as HO2's trades do: **chaos on one path, not a mechanism.** The 80 agrees (section 8).
- **Mended, seed 0 to m2400**, the playtest's audit green in both runs:
  - calls 6 and 9: 87,042 households at m2400 (main 217,186; HO2 as first built 8,315). Retired owners .189 at m1200
    (main .154, first built .612) and .006 at m2400 (main .011); all owners .092 and .013. Of 107.03 doors the traders
    sought, 58.92 bought and 48.11 kept their homes; none rented.
  - with call 10 too (4ecd3c157, the code as it ships): 17,927 households at m1200 and 852,327 at m2400. Retired owners
    .014 at m1200 and .004 at m2400; all owners .014 and .009 (7,397 owners against main's 8,764). Of 39.75 doors sought,
    9.62 bought and 30.13 kept.
  Three builds of HO2 put seed 0's 1900 city at 8,315, 87,042 and 852,327 households at m2400, on both sides of main's
  217,186, and its share of owners with them (the last run's 7,397 owners near main's 8,764 in four times the
  households). That is one path's draw, as the dollar's control showed; the 80 on the mended commit is the verdict.

**Settled:** the row's "trades on equity" is HO2's and built; the owner share is held by the first buyer's tests, which
HO2 does not touch; "pays one off" goes to Jerus as HO2-A. The row closes with HO2.

## 7. Money and saves

- Every home a trader sells goes through the same intake, listing and funded close as an estate's: the claims in
  priority, then NET_TRADE to the cell's savings, both in MoneyAudit (HomeSaleProceeds; a shortfall from savings is
  HomeSoldShort). Section 45 audits every month it plays.
- A trader's purchase and its sale are one closing's: the new home is booked with the old one counted as leaving, and the
  old home leaves the cell's position (its loans with it) straight after, in the same `closeBatch`, so no household owns
  two homes and none is between them at a month's end; a booking the books refuse sells nothing (call 11).
- No saved field. `Kind.TRADE` is a new value of the cohorts' saved kind (Gson, by name: an old save has none); the
  stage moves, the pending trades and the trader searches are struck and cleared within the month. No format bump (the old-saves rule). Section
  45 saves and loads each case at its month, a trade's cohort for sale among them.

## 8. Checks

- **Section 45 red without the trades** (section 1, as first built): 13 of 84 with `trades(m)` out, 84 of 84 with it.
- **Before the merge, on the laptop** (the box was dry-running REU1), `./batch-check.sh` named: HouseholdFlowCheck,
  HouseholdStageCheck, MortgageCheck, OwnerCheck, SaveFileCheck, HousingMarketCheck and LongPlaytest green. HomeMarketCheck
  was red in section 29 (6 lines, its fixture short of the class it asked for, section 2), mended in d7a70c175; the
  section alone then gave 40 checks, 0 failed.
- **After merging main 0.9.296 (REU1), on the gate box**: compile OK, maps regenerated, Stale 0 firm findings, the tree
  only the generated docs and the notes. HomeMarketCheck 1,687 checks, 0 failed; HousingViewCheck 314, 0 failed;
  SectorPictureCheck all passed. KeptCheck: the known KLB1 line (section 31) and two NEW lines, both in section 41:
  "the kept page's signature equals the new page's at every month (25 differ)" and "...and the next kept draw sets it
  right again". The first difference is at month 1316: the construction page keeps a hidden Region (#e6edf3) at 3 x 20,
  (1141, 13), and the hidden empty Plex Mono label after it, where a fresh page lays them out at 0 x 0. The picture is
  the same at 3 of 3 months. It is KLB1's class (a kept node keeps the layout of its last use) on another page.
  KeptCheck's city is today's founding played on (`LongPlaytest.probeTodayCity`), and HO2's trades move it; HO2 touches no
  construction-page file. Passed by name in the ship file's `## known-reds` and queued as KCP1 (fold it into KLB1 if that
  builds the general fix).
- **The probe's runs** (section 6): seven 2,400-month playtests (HO2 1900 seeds 0 and 1, HO2 today, HO2 1900 without
  trades, main 1900 seeds 0 and 1), each "All checks passed".
- **The pick**: ALL, 313 harnesses (`HouseholdBalance.java`, 62 readers). Its review line says "not needed - no money,
  saves or threading in the diff", but HO2 moves money (the traders' sales, NET_TRADE in MoneyAudit), so a review is
  worth having all the same.
- **The 80 on 24272b317** (the gate box, against MED4's 80 on 0.9.292, `docs/ensemble/0.9.293.md`, the newest on main):
  PASS, the hard criteria 10 of 10, 24 of 25 criteria (A2 fails, as in the baseline), M1 and F1 none in any policy.

  | AUTO2 median people | m480 | m720 | m960 | m1200 | m1800 | m2400 |
  |---|---:|---:|---:|---:|---:|---:|
  | HO2 | 6,600 | 34,393 | 77,314 | 189,401 | 1,406,877 | 4,622,127 |
  | MED4 (baseline) | 6,628 | 35,302 | 92,803 | 202,166 | 1,663,342 | 5,023,574 |
  | ratio | 1.00 | .97 | .83 | .94 | .85 | .92 |

  Every ratio inside 1.5x: no lag by "Reading a lag" (`tools/ensemble/README.md`), no control needed. T1 at m763 against
  m746. T2: ZERO_SLACK 2.55 million against 2.94, ZERO_HOT 6,387 against 5,932, SHOCK 51,911 against 56,954, HIGH 25,729
  against 26,980. The ensemble records people, not households or the owner share; AUTO2's people by seed (HO2 / MED4):

  | seed | m720 | m1200 | m2400 | ratio m2400 |
  |---:|---:|---:|---:|---:|
  | 0 | 5,641 / 5,470 | 34,703 / 21,906 | 1,088,360 / 857,404 | 1.27 |
  | 1 | 6,113 / 5,873 | 11,259 / 8,358 | 64,482 / 284,761 | .23 |
  | 2 | 38,373 / 43,406 | 296,377 / 278,897 | 4,444,267 / 3,317,403 | 1.34 |
  | 3 | 36,826 / 72,328 | 111,210 / 598,331 | 4,431,738 / 5,861,090 | .76 |
  | 4 | 14,813 / 11,916 | 87,510 / 89,535 | 2,598,152 / 2,585,907 | 1.00 |
  | 5 | 34,196 / 35,455 | 253,765 / 205,909 | 5,075,656 / 3,699,771 | 1.37 |
  | 6 | 52,558 / 16,715 | 342,733 / 96,114 | 4,992,905 / 3,832,209 | 1.30 |
  | 7 | 59,899 / 59,442 | 414,167 / 306,197 | 5,746,304 / 5,549,235 | 1.04 |
  | 8 | 23,591 / 35,150 | 156,657 / 152,138 | 4,799,987 / 4,693,295 | 1.02 |
  | 9 | 34,179 / 68,224 | 292,073 / 569,916 | 4,935,447 / 5,353,854 | .92 |
  | 10 | 34,590 / 34,196 | 121,926 / 154,573 | 4,301,423 / 6,607,063 | .65 |
  | 11 | 28,760 / 27,509 | 184,896 / 142,568 | 4,133,432 / 4,269,148 | .97 |
  | 12 | 23,203 / 22,819 | 193,906 / 198,423 | 5,208,095 / 5,787,027 | .90 |
  | 13 | 40,800 / 49,277 | 169,190 / 715,190 | 3,949,541 / 6,617,971 | .60 |
  | 14 | 94,388 / 54,865 | 708,552 / 463,668 | 7,108,227 / 8,225,705 | .86 |
  | 15 | 60,466 / 80,339 | 315,712 / 408,716 | 5,256,143 / 5,489,608 | .96 |

  Nine seeds above MED4 at m1200, seven below; seed 1 alone is far under at m2400, seed 0 above. The ensemble's seed 0 is
  not the playtest's 1900 city. The mends change behaviour, so a fresh 80 on the mended commit follows it.
- **The fresh 80 on fcebd225b** (label HO2b, the gate box: the mends, REV-HO2's delta and main 0.9.297; against MED4's
  80, `docs/ensemble/0.9.293.md`, still the newest on main; its baseline `docs/ensemble/HO2.md`): PASS, the hard criteria
  10 of 10, 23 of 25 criteria (A2 fails, as in the baseline; SHOCK's T2, info, changed from PASS to FAIL), M1 and F1 none
  in any policy.

  | AUTO2 median people | m480 | m720 | m960 | m1200 | m1800 | m2400 |
  |---|---:|---:|---:|---:|---:|---:|
  | HO2b (fcebd225b) | 7,184 | 28,353 | 64,571 | 156,230 | 1,212,277 | 4,522,988 |
  | HO2 (24272b317) | 6,600 | 34,393 | 77,314 | 189,401 | 1,406,877 | 4,622,127 |
  | MED4 (baseline) | 6,628 | 35,302 | 92,803 | 202,166 | 1,663,342 | 5,023,574 |
  | HO2b over MED4 | 1.08 | .80 | .70 | .77 | .73 | .90 |

  Every ratio inside 1.5x (the least, .70 at m960, is 1.43x): no lag by "Reading a lag", so no control is needed.
  T1: 15 of 16 seeds reach 40,000 people (14 needed), at m773 against m746; seed 1 stays a town, 30,891 people at m2400.
  T2: ZERO_SLACK 2.24 million against 2.94, ZERO_HOT 6,310 against 5,932, HIGH 22,032 against 26,980, and SHOCK 41,585
  against 56,954 (.73, under T2's 75%: info). SHOCK's median on main's last sixteen baselines runs from 51,169 (0.9.284)
  to 140,152 (0.9.266), and two mains in a row moved it by .66 (0.9.282's 77,594 to 0.9.284's 51,169); 1.37x is inside
  the 1.5x that says nothing, and HO2's first 80 read 51,911.

  **Households and the owner share**, AUTO2 by seed: this 80 ran with
  `-Densemble.extra=households=getFamilies.totalHouseholds;owners=getHouseholdBalance.ownerHouseholds` (the owner share is
  owners over households). MED4's 80 recorded neither, and main is never rerun, so these stand alone; the comparison with
  main by households is the 1900 city's (section 6). People (HO2b) beside HO2's first 80 and MED4's at m2400:

  | seed | people m720 / m1200 / m2400 | m2400 HO2 / MED4 | over MED4 | households m720 / m1200 / m2400 | owner share m720 / m1200 / m2400 |
  |---:|---|---|---:|---|---|
  | 0 | 6,069 / 28,977 / 662,768 | 1,088,360 / 857,404 | .77 | 2,314 / 10,954 / 238,860 | .033 / .016 / .006 |
  | 1 | 6,508 / 11,120 / 30,891 | 64,482 / 284,761 | .11 | 2,377 / 3,889 / 9,841 | .078 / .137 / .079 |
  | 2 | 42,883 / 251,581 / 4,603,944 | 4,444,267 / 3,317,403 | 1.39 | 14,199 / 86,108 / 1,479,916 | .046 / .009 / .052 |
  | 3 | 57,997 / 364,157 / 5,794,602 | 4,431,738 / 5,861,090 | .99 | 19,495 / 120,186 / 1,878,073 | .039 / .013 / .055 |
  | 4 | 19,516 / 117,201 / 3,400,740 | 2,598,152 / 2,585,907 | 1.32 | 6,817 / 44,744 / 1,368,200 | .066 / .016 / .009 |
  | 5 | 30,734 / 186,490 / 5,213,660 | 5,075,656 / 3,699,771 | 1.41 | 10,452 / 63,001 / 1,706,680 | .051 / .013 / .078 |
  | 6 | 19,203 / 107,700 / 4,677,658 | 4,992,905 / 3,832,209 | 1.22 | 6,597 / 39,562 / 1,533,702 | .056 / .015 / .033 |
  | 7 | 53,830 / 455,441 / 5,269,179 | 5,746,304 / 5,549,235 | .95 | 18,005 / 156,226 / 1,822,958 | .025 / .006 / .038 |
  | 8 | 15,073 / 37,415 / 1,732,047 | 4,799,987 / 4,693,295 | .37 | 5,350 / 13,576 / 586,520 | .027 / .016 / .029 |
  | 9 | 42,727 / 331,953 / 5,004,074 | 4,935,447 / 5,353,854 | .93 | 14,588 / 109,359 / 1,673,947 | .036 / .015 / .082 |
  | 10 | 25,693 / 103,927 / 4,247,713 | 4,301,423 / 6,607,063 | .64 | 8,859 / 33,652 / 1,388,609 | .031 / .013 / .052 |
  | 11 | 25,972 / 106,510 / 3,383,562 | 4,133,432 / 4,269,148 | .79 | 9,060 / 38,468 / 1,152,592 | .040 / .012 / .027 |
  | 12 | 9,931 / 125,970 / 4,442,032 | 5,208,095 / 5,787,027 | .77 | 3,444 / 43,619 / 1,441,703 | .120 / .019 / .074 |
  | 13 | 56,982 / 659,858 / 5,724,387 | 3,949,541 / 6,617,971 | .86 | 18,755 / 223,202 / 1,918,145 | .023 / .007 / .023 |
  | 14 | 40,706 / 208,931 / 4,034,834 | 7,108,227 / 8,225,705 | .49 | 13,469 / 75,894 / 1,296,862 | .047 / .014 / .064 |
  | 15 | 61,507 / 404,412 / 5,002,919 | 5,256,143 / 5,489,608 | .91 | 21,438 / 141,058 / 1,834,249 | .034 / .010 / .060 |

  Medians: households 9,756 / 53,873 / 1,460,809; the owner share .039 / .014 / .052. Seven seeds over MED4 at m2400
  in HO2's first 80, four in this one (2, 4, 5 and 6); seeds 1, 8 and 14 the furthest under (.11, .37, .49).
  **Seed 0** parts from main the way the dollar's control showed (chaos): 662,768 people at m2400, .77 of MED4's
  857,404, where HO2's first 80 (before the mends) had it at 1.27, the same seed on both sides of main. The new order
  (call 11) moves it only as a nudge does: on a booking the books take, the two orders sell the same homes and
  give the same figures but in what the traders' homes carry: the closing's own first buyers of the class a trade leaves
  are booked before its sale, so the homes leave at the cell's average after them (call 11). Traced on the 1900 city
  (seed 0, R1gHProbe, fcebd225b beside 4ecd3c157): every column agrees to m120 but the traders' sums (from m26) and
  netTrade (from m36, in its 4th digit), then the mortgage balance in its 6th digit; 3,108 households at m720 against
  3,319, 14,408 at m1200 against 17,927, 725,486 at m2400 against 852,327 (main 217,186). The order is a nudge of
  the kind section 6's dollar at m60 was (9,418 households at m1200 against 5,096), and the city parts from it no further than from the dollar.
- **The mends** (REV-HO2 1-3 and call 10), on the laptop: section 45 107 checks, 0 failed, each guard red by its own
  mutation (section 4). `./batch-check.sh --here` named: HomeMarketCheck 1,710 checks, 0 failed; HousingViewCheck 314,
  0 failed (after call 10's restatement); RES5Check 140, 0 failed; MortgageCheck, SaveFileCheck, HouseholdStageCheck and
  OwnerCheck green. Before the floor, buying first left section 29 red in 3 lines and HousingViewCheck in 4 (call 10).
- **The dry run** (ALL, the gate box, `cbs-gate-HO2-r1BFX3FC` on 4b4150721 with main d9e891dbe 0.9.297): red in four
  harnesses, none recorded, beside ChainPictureCheck 5 (known, CPR1). The same four on main d9e891dbe, on the box from a
  scratch worktree, are green but that line. Each is a played city HO2 moves (moves_playtest=yes), traced below on the
  laptop with probes of the harness's own fixture on both trees (scratch, never committed; each gives its harness's
  figures to the digit: 1951's illness 16.494 and 10.021 a 1,000 babies, 2,851 and 3,156 people at month 360, main's 98
  pump months). They pass by rule 3 under the orchestrator's three conditions (2026-12-07), in the ship file's
  known-reds, the branch reusing the run:
  1. **CausesOfDeathCheck, 1951** (babies +167.2%, children +234.3%, teens +214.9%, past 150%; adults +40.1%, past 40%).
     The rise is illness (`Sickness`, from Health's sick rate): babies 16.494 a 1,000 against main's 10.021, children and
     teens 2.348 against 1.498, adults 4.679 against 2.982; the babies' base too, 4.482 against 2.753, their childcare
     thinner (.224 of them covered against .302). The cause is the unburied dead. HO2's default city is the larger from
     its first decade (2,908 people in 1940 against 1,808; 3,088 in 1951 against 1,850), and in 1950 its cemetery
     and crematorium run out of room: the dead `Healthcare.settleDeaths()` cannot place put Health's unburied rate at .108
     in 1950 and at its cap, `MAX_UNBURIED_SICKNESS` .15, through 1951, where main's is 0. That is the whole step: the
     sick rate .244 against .126, and every other part of it lower on HO2's path (general care .80 of the city against
     .68, hunger .033 against .041, the unhoused share .009 against .032, crowded households 364 of 1,319 against 261 of
     751, no outbreak in 1951 on either). Not housing HO2 makes, and not money: `settleDeaths()` weighs plots and ovens
     only. The 80 does not record deaths; it records death care served, and that says the same: served short (under
     .999) in 1940-1980 in fewer seed-months on HO2b than on MED4's 0.9.293 (AUTO2 20 of 7,696 against 34, SHOCK 15 of
     5,776 against 19, HIGH 13 of 3,856 against 13). This city's path (chaos), so under LTC1, the life tables' batch.
  2. **PromisesFlowCheck**, "with every premium at 0.5%, premiums -> outOfWork (the EI premium) was drawn (0 of 6
     months)". There are wage earners in every one of the six months: 3,192 to 4,493 posts filled and paid, the pension
     and health premiums drawn 6 of 6, so the EI premium is raised; nobody claims it. The fixture's layoff
     (`promisesOn()`'s `layOff()`) left 393 on EI on HO2's path (month 139) and 658 on main's (month 151); the
     playtest's advisor built the jobs back and both were at work before the premium months began (HO2's by month 148,
     main's by 163). Main's premium months drew EI from its own town's closures (179 on EI at month 195 after 15 posts
     lost, 25 at 183, 52 at 206); HO2's town then is growing (5,821 to 8,057 people, 465 to 876 posts open every month)
     and loses no post. Not HO2's money: a trade left no town without wages. The draw rested on the played town's
     closures, not on the fixture; CFX1 (queued) lays off in the premium twin itself.
  3. **SectorStatementCheck**, "Retail's resale to the households, booked with no fill in the record, was counted off
     the market in 0 sector-months" (main 98). The resale off the market is Retail's pump, its queue and the homes' fuel
     (`SalesFoot`); the test player's city has no home fuel, so it is the pump, and the pump sells to drivers, who are
     households with cars. Main's city buys its first car at month 263 and sells at the pump in every month from there
     to 360 (the 98); HO2's never buys one. Money does not stop it: from month 230 every working household on main's path
     has a car's deposit over its cushion, on HO2's 81% to 95% of them, and none is going short on either. What stops
     it is the whole car: a cell wants
     `floor(ceiling x households x CAR_ADOPTION)` cars (`HouseholdBalance.wantOf()`, 0.02 a month of the room), so the
     first car is bought when one working cell holds about 76 households at a ceiling near .66. Main's largest reaches
     80 at month 263 (its want 1.06); HO2's city is the smaller (2,851 people at month 360 against 3,156, 890 working
     households against 1,018) and its largest cell peaks at 71 (.94, month 270). Its savings run lower in those years
     (3.6 to 4.6 a working household against main's 8.6 to 17.4, months 230 to 263) and do not bind. The premise rested
     on a played city's first car; CFX1 (queued) sells at the pump or the homes' fuel in its own fixture.
  4. **ChainPictureCheck 7**, "kept redraw equals a page built new at the same camera and switch", on the big city's
     picture only (the played m2406 city, 122 ribbons; the young town's 69 and the steel town's 90 are exact). UI code
     HO2 does not touch; HO2's path only draws another chain. The line asks two equalities at once. With them printed
     (a scratch copy of `ChainPaneCheck`, HO2's tree, the laptop): the kept redraw equals a page built new to the pixel,
     and the one that fails is the reused pane's first draw at the camera (400% at (120, 180), Only abroad, after its
     fit draw) against its own next draw: 691 of 1,282,500 pixels a level or two apart, along one ribbon's edge near the
     right border, (1333-1344, 558-561). Something the fit draw leaves in the pane (a path's sub-pixel geometry or a
     clip) reaches the camera's first frame and not the next. KMW1's Kept change (dd47ad2bc, a reused node's sizes its
     draw did not set; its five ui files applied to HO2's tree, never committed) leaves 7 red on the laptop, as plain
     HO2 does there, 5 known in both. Queued as CPK1; not CPR1, which causes 5's retirement.
- **On main 0.9.298** (MED5, merged as 1569271e4; r1BFX3FC not reused, the orchestrator 2026-12-07): the four by name,
  `./batch-check.sh --here`, exit 3, known red only by the ship file's rows as restated here.
  1. CausesOfDeathCheck: babies +201.2%, children +230.4%, teens +206.0%; adults now within 40% (+36.2%), their row
     dropped. The same unburied dead, the probe rerun on the merge and on a scratch worktree of main c47c92740: HO2's city
     4,233 people in 1940 against main's 2,359, 5,088 in 1951 against 2,993; its cemetery and crematorium run out of
     room in 1947 (unburied rate .119), at the cap (.15) from 1948 through 1951, main's 0 throughout; the sick rate .240
     against .105; illness 16.446 a 1,000 babies against 7.629, children and teens 2.258 against 1.079; general care
     .811 against .769, hunger .032 against .036, the unhoused share .002 against .018 (childcare thinner, .159 of
     babies against .211). Under LTC1 as before.
  2. PromisesFlowCheck: green, the EI premium drawn in 2 of 6 months; its row dropped. CFX1 stands: the draw still rests
     on the played town's path.
  3. SectorStatementCheck: still 0 sector-months; its row stands.
  4. ChainPictureCheck: 7 red, 5 known; its row stands.
- **The ALL dry run on 0.9.299** (the gate box, `cbs-gate-HO2-Sc6yAIsy` on 74f6286a5, main ac7a8b415, KMW1 merged): exit
  0, the suite 3,335 s, known red only. Under the ship file's rows: CausesOfDeathCheck's babies, children and teens
  (+201.2%, +230.4%, +206.0%, the laptop's figures to the digit) and SectorStatementCheck (0 sector-months); the rest main's
  (`docs/notes/gate.txt`, ChainPictureCheck 5 among them). PromisesFlowCheck green. ChainPictureCheck 7 green on the box
  with KMW1 merged, so its known-reds row is dropped (a row is one red); on the laptop, KMW1's files left it red (item 4
  above), so CPK1 stays queued as a laptop red for the orchestrator to keep or drop.
- **REV-HO2's delta** (call 11, on 2b04ed4d4 merged with main 0.9.297), on the laptop: section 45 112 checks, 0 failed
  (the refused group's case its five), red 1 under the order before (section 4). Named, `./batch-check.sh --here`: HomeMarketCheck
  1,715 checks, 0 failed; HousingViewCheck 314, 0 failed; RES5Check 140, 0 failed; MortgageCheck, SaveFileCheck,
  HouseholdStageCheck, OwnerCheck and HouseholdFlowCheck green (SaveFileCheck after a full compile: a partial one had left
  the version before the merge inlined in `Game`).

## For the manual

When a household moves into a new stage of life (the young turning 35, a couple retiring), an owner whose home no longer
fits trades: the young trade their flat for a bigger home, retirees the family house for a smaller one. They buy the next
home first, putting the old one's equity down under the same lending rules as any buyer, then sell the old one at the
market's price, the mortgage paid off first. An owner who cannot buy the home it wants, or whose home is worth less than
it owes, stays. A household's home
is sold when it dies (the mortgage first, the rest to the heirs) or leaves the city (the rest goes with it), as before.
