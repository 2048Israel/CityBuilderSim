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
- **`HomeMarket`**: a fifth seller kind, `Kind.TRADE` (seller 5, "trade"), sold as a spare home is: listed at the class's
  quote that month, closed when a buyer funds it, the claims in priority, the net (`NET_TRADE`) to the selling cell's
  savings, and a shortfall from its savings as a spare home's (`soldShort`, `SPARE_FROM_SAVINGS`). `trades(m)`, after the
  month's context is struck and before the listings: for each cell that buys, the door its stage would choose
  (`chosen()`, the best `HousingChoice.score` of the priced classes that suit its demand row: the renters' and the buyers'
  own choice), and for each class its movers brought, whether it is that door; if not, the share of them that can buy the
  chosen door at its quote with the home's equity put down beside their savings (`HomeLoan.regions`, the city's own
  rules and rate, the cell's credit shut-out) put their homes up and seek in a search of their own, bounded to more
  bedrooms (up) or fewer (down) than they sold. The cell's own search does not seek again what its traders put up
  (`trading`). Flows: STAGE_HOMES, TRADED_UP, TRADED_DOWN, TRADERS_SEEKING, NET_TRADE.
- **`MoneyAudit`**: HomeSaleProceeds adds NET_TRADE; HomeSoldShort's line names a traded home.
- **`HomeMarketCheck`**: section 29 puts up a row of every kind in two classes of three vacant titles; TRADE's three rows
  took it past them ("Transfer exceeds source holding", a crash, not a red), so each row is now a share of the three
  (.25 a row while they fit, 2.9 over the rows past that: .207 with HO2's 14), the premise unchanged (28 cohorts in 2
  classes, lots aggregate = one by one, 40 checks green); section 45, owners through life (below).
- **REU1's view, at the merge** (0.9.296): `HousingView.sellerOf` switches over `HomeMarket.Kind`, and the view, its
  picture and its check counted five sellers by hand. `HousingView.SELLERS` is now `1 + HomeMarket.Kind.values().length`;
  the words for the sixth are "an owner moving" (the view's listings, `HousingViewCheck.sellerWords`) and "from owners
  moving" (`HousingPicture.SELLER_WORDS`, a row only when a trader's home closed that month). No shared method changed.
- **The probe** (`docs/studies/r1g-h/R1gHProbe.java`) counts the sixth seller and the stage trades (five new columns).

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
   can buy the chosen door, times one less the cell's credit shut-out; the rest keep their homes (the traders' share
   leaves the cell's position, the rest stays averaged in it). No new dial.
6. ★ **The traders seek this month only.** A trader whose search finds no door this month rents, as a seller who must;
   next month it is one of its cell's renters, which seeks with its cell's wanted share (BUY_PACE). No "between homes"
   state: the study's "sells and rents if not" at the end of the month.
7. ★ **HO3 is its own row, HO5** (below, section 5).
8. ★ **Section 45 watches the model through two private lists, set by reflection** (`stageMoved`, `traderSearches`,
   replaced by lists that log on clear()). The model's code runs untouched; a rename breaks the section loudly. Precedent:
   section 34's `captureSpareHomes` by reflection.

## 4. HomeMarketCheck section 45, owners through life

A live village (`ownerVillage` with its vacant blocks), buying on, the pension paid (the founding opens it at zero, OP1,
so the retired would have no take-home and neither buy nor trade), its working cells given cash to buy what is vacant and
four months played. Every month played is audited (the pools and the households conserve money). Then, each from a
reload: the established retire (half of them, `setFlows`), the young move up (half), the young move up to doors lifted
1,000 times past anyone's reach, and both with every class under water. It proves: the homes each cell brought are the
ones the market weighed; traded up and down are the traders sought, no more than the movers brought, no more down than
the homes of more bedrooms than the door; no cell puts up the class its stage would choose; every home put up is closed or
still listed; the net comes back to the cells, the loans first; each trader search asks only doors inside its bounds
(36 down and 24 up asks retiring, 160 and 348 moving up); a lifted door: none traded (5.3e-78 against 0.03018 unlifted);
under water: none traded; and each case saves and loads at its month. 84 checks.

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
  (.612 at m1200 against main's .154). Not traced: the ensemble decides whether it is a mechanism.

**Settled:** the row's "trades on equity" is HO2's and built; the owner share is held by the first buyer's tests, which
HO2 does not touch; "pays one off" goes to Jerus as HO2-A. The row closes with HO2.

## 7. Money and saves

- Every home a trader sells goes through the same intake, listing and funded close as an estate's: the claims in
  priority, then NET_TRADE to the cell's savings, both in MoneyAudit (HomeSaleProceeds; a shortfall from savings is
  HomeSoldShort). Section 45 audits every month it plays.
- No saved field. `Kind.TRADE` is a new value of the cohorts' saved kind (Gson, by name: an old save has none); the
  stage moves and the trader searches are taken the month they are made. No format bump (the old-saves rule). Section
  45 saves and loads each case at its month, a trade's cohort for sale among them.

## 8. Checks

- **Section 45 red without the trades** (section 1): 13 of 84 with `trades(m)` out, 84 of 84 with it.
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
- **The ensemble (80) and the dry run**: to come.

## For the manual

When a household moves into a new stage of life (the young turning 35, a couple retiring), an owner whose home no longer
fits trades: the young sell their flat for a bigger home, retirees sell the family house for a smaller one. They sell at
the month's price, pay off the mortgage first, and put the equity down on the next home, under the same lending rules as
any buyer. An owner who cannot buy the home it wants, or whose home is worth less than it owes, stays. A household's home
is sold when it dies (the mortgage first, the rest to the heirs) or leaves the city (the rest goes with it), as before.
