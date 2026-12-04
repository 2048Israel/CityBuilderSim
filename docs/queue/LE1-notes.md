# LE1 notes: the commercial bank's three (LE1 with BFW1 and BWP1)

Built 2026-12-02 by LE1 (Claude, Opus), branch `batch/LE1` cut from main at fda9674de (0.9.257).
Three rows, in order, each caused on main first:

- **LE1**: the bank's borrowers and connected groups are named before a large-exposure limit is held
  against Tier 1 (`LargeExposures`, `BankRules.Dial.LARGE_EXPOSURE`, off by default).
- **BFW1**: foreign lenders price the bank's own credit (`Bank.wholesaleSpread()`), the term money
  is a twelve-month ladder with a locked rate, and the market closes to an insolvent bank or one in
  resolution.
- **BWP1**: window principal past its due tranche bears OC10 4.2's 500bp increment, once
  (`Bank.getWindowPastDueCost()`).

Design calls are marked ★.

**Where it stood (2026-12-04 03:2x, before the laptop's 05:00 restart; the 80 has since passed, below):** the build, REV-LE1's six and
its P3 are done, and REV-LE1 gave SHIP. The branch is current with main 0.9.273 at `6143ca380`, pushed.
Next is the 80, on the orchestrator's go, after MED2 and EDU3 ship (merge origin/main first). After it
come the dry run, the gate-run line, known-reds and the figures below, then the marker drop, ready
and the bus state.

## LE1: borrowers before the limit

### Cause on main

Main has no limit and no borrowers. Its books name an industry (`BusinessDebt.sector`), so neither a
firm nor a group can be held to anything. Measured with the new ledger reading main's behaviour (the
dial off, `LargeExposureCheck`):

- **Repeated tickets:** 17 tickets of 50,000 to Automotive took its largest firm to 250,000 and its
  book to 849,080, and nothing refused them (section 3's bare ledger, Tier 1 1,000,000).
- **A linked pair:** with the dial off, Freeport-McMoRan's mine and refinery owed past 25% of Tier 1
  together, while each was under it (section 4).
- **A played city:** in a city played 120 months with the dial off, the largest borrower reached
  0.0302 of Tier 1 (Luxury Retail's #1, month 115), against Basel's 0.25. The default city never comes
  near the limit, so the dial being off by default loses no realism in an ordinary game.

### The law (LEX)

- **The limit:** 25% of Tier 1 (LEX20.1).
- **A large exposure:** 10% of Tier 1 or more (LEX10.8); the ledger's `largest(n)` reads it for a
  later screen.
- **A connected group is one counterparty:** by control, more than 50% of voting rights (LEX10.9,
  LEX10.12), or by economic interdependence (LEX10.16, LEX10.18).
- **Sovereigns are exempt** (LEX30.31). An insured mortgage is substituted to its guarantor, the
  sovereign, by credit risk mitigation (LEX30.14).
- **Off-balance-sheet items** take credit conversion factors (LEX30.6). The model has no undrawn
  commitments, so the rule has nothing to read.

### Design

- ★ **The premise:** each industry's debt is owed by its firms in proportion to their sizes, from the
  Census 2017 concentration tables (EC1700SIZECONCEN, CR4 by NAICS). The four largest firms take the
  CR4 split as Zipf's law sizes them (Axtell 2001, Science 293: 12/25, 6/25, 4/25 and 3/25 of the
  CR4). The rest of the industry is one borrower, its largest no bigger than a fifth of the fourth.
  - Agriculture has CR4 0 (USDA counts 1.9 million farms).
  - Forestry is set so its largest owner is 2% of the industry.
  - The table is `LargeExposures.INDUSTRIES`, with the source on each row.
- ★ **Identity through renewal, refinancing and partial default:** each industry keeps every firm's
  held fraction of its debt. The fractions drift only when the gate refuses one firm its part: a
  booking is split by water-filling (Σ min(d_i·T, h_i)) and booked before the instrument enters the
  book. A renewal or refinancing re-lends the same industry and keeps the fractions. A partial
  default writes the industry down pro rata. No ticket or building count makes a new borrower.
- ★ **Groups by control,** from 10-K evidence, `LargeExposures.LINKS`:
  - Cleveland-Cliffs: Mining #1 and Heavy Industry #2 (#1 until REV-LE1; see below).
  - Freeport-McMoRan: Copper Mining #1 and Copper Refining #1.
  - Weyerhaeuser: Forestry #1 and Wood Products #1.
  - ExxonMobil: Oil #1 and Refining #3.
  - Food manufacturing #1 to #4: Industry #k and Food Processing #k (REV-LE1). Both read NAICS 311's
    CR4, so their four largest are the same four firms.

  Two firms nothing links are not added.
- ★ **Every instrument is one exposure:** the uninsured business principal plus the bank's corporate
  bonds at cost (`Game.bankExposureOf`). The city's paper and insured mortgages are exempt.
- ★ **Off by default** (`LARGE_EXPOSURE_DEFAULT = 0`, reads "Off"), as Bank's "NO LARGE-EXPOSURE
  LIMIT, AND THAT IS DECIDED" records. The dial is appended to BankRules' saved order and appears on
  the shared pane (BankRulesPane and CentralDials list every dial); no screen was redrawn.
- ★ **The gate before every door,** so nobody spends what the limit refuses:
  - The shortfall loan is resized, with the reason kept (`ShortReason.LARGE_EXPOSURE`).
  - The project door refuses a project past the industry's room (`canFundProject`). Since REV-LE1
    the room is what its firms with a part can take together (`LargeExposures.room()`), and the
    builder's `consider()` halving finds a size that fits. Before REV-LE1 it did not halve.
    `projectRefusal()` fell through to the default point's word, and the held order was filed as a
    land shortage (`blockOnLand`, "Could not build ... needs").
  - An interim loan past the industry's room is refused (`INTERIM_LARGE_EXPOSURE`) and goes to the
    backstop.
  - The bond desk's take is cut to the room: at issue, at a secondary bid (one issuer's bonds
    together, REV-LE1), and again at the fill.
  - The part a shortfall desk refuses may go to bonds, whose bank take is gated too.
  - A bank with no branches lends nothing, and the limit does not apply to it (REV-LE1).
- **The dial off keeps the trace exact:** the BondMarket gates check `applies()`, and `book()`
  returns early with no held entry.

### The check

`LargeExposureCheck`: 102 assertions, green (78 before REV-LE1). Sections:

1. The premise, with no firm in two groups, and two industries that read one Census table linked
   rank by rank.
2. Off by default, and a bank with no branches outside the limit.
3. Repeated tickets.
4. Linked firms.
5. Every instrument; the sovereign exempt.
6. Every door's gate. The dial is set just under Freight's largest firm, at 0.000005 of a Tier 1 of
   1,147.07.
7. The save, including a save without the key, which reads the size shares.
8. Audited months with the limit binding: it refused something in 4 of 12 months, 18.10 in all, with
   money exact (`BankRulesCheck.moneyExact`).
9. The bond desk (REV-LE1): one issuer's two bonds bid together, and a resting bid filled after other
   lending took the room. Until REV-LE1 the secondary bid was not asserted, because the played
   city's bond book was too thin to reach it; a bare market of its own reaches it now.

## BFW1: the bank's own wholesale credit

### Cause on main

`target/probe/ham/citybuildersim/BfwProbe.java` ran on main's classes (312fe09f8, which equals main for
funding).

- **No spread:** a bare bank's foreign rate was the 7.00% quote at capital ratios of 0.1211, 0.0234 and
  0.0039, against a target of 0.1050.
- **New money to a failed bank:** a bank in resolution, 126 short, asked for 50 more. The stock went
  from 1,100 to 1,150, all of it new money.
- **Default cities:** 24 Random cities (button unpressed, 120 months each) had no resolution month
  and no month under target. The foreign stock is rare; seeds 0 and 22 carry one. So in a default
  game, what moves the trace is the ladder, not the spread or the closure.

### The law

- **Capital and funding cost:**
  - Schmitz, Sigmund and Valderrama (IMF WP/17/116): about 105bp less funding cost per point of
    regulatory capital ratio, stronger at low capital.
  - Gambacorta and Shin: about 4bp on the average cost of all debt per point of equity to assets.
- **Resolution:** FSB Key Attributes 4.3, the stay on early termination. SVB and Credit Suisse lost
  market funding as their capital came into doubt.
- **Term:** the Bank of England puts the average maturity of wholesale funding at 3-5 years.

### Design

- ★ **The spread:** `WHOLESALE_CAPITAL_SPREAD` (1.05) × min(target, max(0, capitalTarget −
  capitalRatio)).
  - There is none at or over target. The sovereign's local quote already carries the city's spread,
    and a healthy bank's trace does not move.
  - At no capital it is the whole target's worth: about 11 points at a 10.5% target, the region of
    Credit Suisse's CDS in March 2023.
  - It is measured on the risk-weighted ratio, the measure the IMF study uses, not the leverage
    ratio.
- ★ **Term, not monthly repricing.** A twelve-month ladder, the term the NSFR reading already assumes:
  - A twelfth falls due each month, set at `startMonth`, and is rolled at the month's offer at the
    first settle.
  - New money is struck at the offer.
  - A repayment takes the falling tranche first, then the rest pro rata, and leaves the locked
    average where it was.
  - The statements name it "Term wholesale borrowing abroad".
- ★ **Closed while insolvent or in resolution** (`isInsolvent()`):
  - The stock never rises, and the refused rise is `getWholesaleRefused()`.
  - The stock may fall as the bank repays. The stay forbids new money, not repayment.
  - The falling tranche is held over at its own rate.
  - Interest is still charged. Nothing owed is erased.
- ★ **The window takes what the market refuses,** against its collateral and no further. When closed,
  `windowFunding()` asks for need − max(securities, the stock held). The collateral ceiling is the
  existing one, so this is no unlimited replacement. Central banks do lend to a bank in resolution
  against collateral: the Bank of England's resolution liquidity, and the Fed's lending to the 2023
  bridge banks.
  - Past the collateral the bank has no lender. That part stays in its net position (the sheet's
    "Net funding outside settled wholesale" line) until the resolution's capital or the book's
    run-off repays it.
  - Money conserves to the cent, as the audit's bank pool carries it.
  - In automatic resolution this lasts one settle, because the second settle, after
    `resolveIfAutomatic`, finds a recapitalised bank.
- ★ **The bank's own spending when the market will not supply the gap:**
  - A closed bank already lends nothing: `capacity()`, `homeRoom()` and the doors read
    `inResolution` or `isInsolvent()`.
  - Its equity desk is held by capital (`deskCapitalCanCarry` needs spare capital).
  - The desk's purchases of the city's paper continue: the bank is the city's dealer, and the paper
    is window collateral at a 5% haircut, so the purchase carries its own funding.
- ★ **The transfer price reads the marginal offer** (`wholesaleOffer()`), not the locked average,
  because a dollar lent today costs what new term money costs today.
- **Saved:** `bankFunding[7]` is the quote and `[8]` the month's refused figure. An older save's
  saved rate was both the stock's and the quote, so it reads both (the old-saves rule; no format
  bump).

### The check

`WholesaleFundingCheck`: 107 assertions, green. Sections:

1. The spread.
2. The ladder.
3. Closure, insolvent and in resolution.
4. Conservation for opening, refinancing, repayment and closure.
5. BWP1.
6. The save.
7. 120 audited months of seed 22.

Seed 22 carries a foreign stock in 14 of its 120 months, 194.59 at most. Its locked rate sat at most
0.0041 from the quote, and nothing was refused. So the closure is proved on the bare banks.

## BWP1: overdue window principal at the past-due rate

### Cause on main

`BankRulesCheck.deferredWindow(false)`, with need at half the holding: 80 held, 80 deferred, 40
active, 40 owed past. The bill was 0.350000, exactly the base 80 × rate / 12. The increment was 0,
where 500bp would be 0.166667.

### The law

OC10 4.2 charges 500bp over the applicable rate on any unpaid Advance Repayment Amount, and OC10 2.1
defines that amount to include principal.

### Design

- ★ The increment is `owedPast × WINDOW_ARREARS_PENALTY / 12`, added once to `windowFundingCost`.
  `held × rate / 12` already bears each principal dollar's base rate.
- `getWindowOwedCost()` keeps its meaning, the base part on the overdue principal.
- The central bank invoices the same figure through `chargeWindow`, so expense equals receivable.
- Collection stays actual cash out of reserves (`repayFromBank`'s reserve cap is unchanged), and the
  debt stays owed.
- Only the opening deferral is priced: `fundToCover` runs before the month's settle, so no fee falls
  on the month's new deferral.
- Resolution charges none (the standstill).
- Saved as the month lines' last element; an older vector reads 0.

## The city book's weight across a save (the orchestrator's, from LQ2's ReloadCheck, 2026-12-03)

Taken into LE1 at the orchestrator's word, as commits after the reviewed `ee33cafdf`.

**The fix reached main through LQ2:** it shipped with LQ2 at 0.9.266, as `6d9d873c2`, cherry-picked
from LE1's `9ac10823f`. LE1's merge of 0.9.266 brings the same lines in. `Bank.java` merged without a
conflict, and `SaveFileCheck` keeps one `cityWeightCrossesASave()`, called once. What LE1 ships here
is this record and the section's harness, both already on main.

### Cause on main

- **The fixture:** SaveFileCheck's LE1 section, `cityWeightCrossesASave()`.
  - Seed 22 on the Random path. Three 400 Term bonds: 30 years at month 12, 10 at 20, 5 at 28.
  - The city plays until the desk buys paper onto the bank's book in the month it is saved: month
    49. The book holds pieces at 39, 91 and 323 months left, and the desk bought 6.59 from the
    households and 0.01 from the firms.
- **On main 56ac9503d (0.9.260),** the same section compiled against main's classes:
  - Running city: the city book weighs 214.247130, the weighted book 658.972556, capital ratio
    1.21834227.
  - Loaded: 214.109945, 658.835371, 1.21859596. The loaded figure is the paper-by-paper weight.
  - Red: "the loaded bank's city book weighs what the running city's does, to the bit".
- **The mechanism:**
  - The desk's trades after the month's last `refreshBank()` (Game 15069) reweigh the book in
    proportion: `Bank.addToCityBook()`, and `sellPaperBack()`. A book that was empty takes a flat
    `RISK_CITY`.
  - The load's final refresh (Game 24187) re-derives the book paper by paper at each piece's months
    left. `HeldBooks` carried `cityBook` but no weight.
  - The month's top step reads the weighted book before its first refresh (Game 14968):
    `startOfMonthUpdate()` at 14895 strikes the capital rule (`lendingGrowthLimit`,
    `lendsOnlyToKeepBorrowersGoing`, `leverageBinds`, the project budget, `prime`).
- **A month on, the bank lines do not differ, on main or here.** The fixture's bank stands at 122%
  against a 10.5% target, so the rule is free on either weight. The month's first refresh then
  strikes the same book.
- **A city under its target carries the divergence into the bank's lines.** Its capital rule binds,
  so the two weights give it different limits in its first month after a load. LQ2's city does
  this: its ReloadCheck diverged. The mend covers both cases, because it restores the weight the
  rule reads, not only the lines it produces.
  - Two probes on main saved and loaded: 72 months sampled every 3 from month 14, and 150 months
    every 4 from month 31. The city row differed in 21 samples, three of them only in the last digits,
    by up to 0.1279 (month 50). The next month's 70 bank lines were compared at four of them, and
    were equal each time.
  - The orchestrator's brief asked for the next month's lines to differ. A fixture under target was
    not built: no hand-made path pushes a 122% bank under its target without the fixture becoming its
    own cause.

### The bond book: no divergence, not mended

- **Same probe, 150 months on main:** the bank held up to 34 corporate bonds, a book of up to 258.
  `getBondWeighted()` was the same in the running and the loaded city at each of the 24 samples
  where it held any.
- **Why:** `strikeBankBonds()` re-derives the bond book right after the market's step (Game 15211),
  the last thing in the month to move it, and again at the month's top (15751). `sellBond`'s
  proportional reweight never outlives the month.
- **The other rows:** sector, families and mortgages were equal at every sample. They are set only by
  the refresh.

### Design

- `Bank.HeldBooks` gains a last component, `Double cityWeighted`, boxed so that an older record reads
  null. An eleven-argument constructor keeps the old shape, and the HO1 one delegates to it.
- `heldBooksForSave()` writes it. `restoreHeldBooks()` puts it back over the load's final refresh
  when present and finite.
- **★ Only the city weight is carried.** The bond weight and the other rows are the refresh's own
  figure at month end, shown above.

### Old saves (format 68): the re-derived weight, no bump

- A save without the key loads exactly as every load did before LE1: the book weighed paper by paper
  at each piece's months left. That is the bank's own weighing, the figure `refreshBank()` strikes
  in every month. It is a correct reading of the book the save holds, struck one refresh early.
- The proportional figure is an approximation that the month's first refresh replaces. A save that
  never recorded it cannot reproduce it, and nothing the old save holds reads wrongly.
- The section shows it: the old save's weight is the re-derivation to the bit, and its month on is the
  running city's, with the premise (the bank over its target) asserted beside it.

### The check

- **SaveFileCheck, "LE1: the city book's weight crosses a save..."**, five assertions:
  - The fixture.
  - The save.
  - The loaded city book, weighted book, capital ratio and growth limit, each the running city's to
    the bit.
  - The old save reads the re-derived weight and its held books as saved.
  - A month on, the reload's and the old save's bank lines, funding and weighted book are the
    running city's.
- **Red on main:** the round trip and the old-save line. The latter only because main's save has no
  key to remove.
- **Red by mutation:** with `restoreHeldBooks`'s line off, the round trip fails (loaded 214.109961
  against 214.247146) and the rest pass.

## REV-LE1's six (the stranger's review of ee33cafdf, SHIP with no P1, mended 2026-12-03)

A player can turn `LARGE_EXPOSURE` on, so all six are mended here. Each fixture is in
`LargeExposureCheck` and is shown red by mutation: the mended line put back as it was, in a scratch
copy compiled ahead of the tree's classes. Mutant A held M1, M3, M5 and M6 and gave exactly their
six reds. Mutant B held M2 and M4 and gave seven reds:
- three are M4's, in section 6;
- two are section 9's bid lines, because M4 moves the room they are measured against;
- two are M2's, at the fill. M2 alone (mutant C) gives exactly those two.

1. **P2, the bond desk bid each bond alone** (`BondMarket.postBank`). `book()` runs only at the fill,
   so two bonds of one issuer were each bid the whole grant, and a resting bid could fill after other
   lending had used the room (LEX20.1: at all times).
   - ★ The month's bids keep a running total per issuer, and each bond is bid
     `grant(issuer, before + ask) - before`. The fill asks again: the bank's capacity at the fill
     (`Settle.capacity`) is the smaller of its claim room and the issuer's `room()` then.
   - Section 9, a bare market: Automotive's room under a 0.002 dial is 21,042.01, and each bond is
     1,000,000 face. The first bond is bid 21,042.01 and the second nothing. Other lending then takes
     75% of the room, and the world sells into the resting bid: the bank buys the 5,260.50 left.
   - M1 (the bid alone, as before): 21,042.01 for each bond, 42,084.01 together against the room.
     Red: "its bids for one issuer's two bonds together are no more than the industry's room" and
     the line after it.
   - M2 (no room at the fill): the fill buys the whole resting bid, 21,042.01 against the 5,260.50
     left, and a firm of the industry passes the limit. Red: the fill's line and "no firm of the
     issuer's industry past the limit" (mutant C).
2. **P2, the limit ignored the branches** (`LargeExposures.applies`). ★ The ledger takes a third
   supplier, whether the bank lends (`Bank`: `this.branches > 0`), and `applies()` is false without
   it, as the capital rule is. The two-supplier constructor (bare ledgers) lends always.
   - Section 2: a lent-out bank with one branch, wired, dial at 25%, cuts a large ticket. Its
     branches gone (`refresh(0, ...)`), the limit does not apply, grants what is asked, and its room
     is infinite.
   - M3 (`applies()` without the branches): the last two lines red.
3. **P2, one firm's limit was the industry's cap** (`canFundProject`, `interimRefusal`). The project
   door asked `wholeRoom` = the least headroom over demand, which is 0 once any one firm is at its
   limit. The interim lender asked for the whole loan granted by demand share, which is the same test.
   - ★ Both ask `LargeExposures.room()`: what the industry's firms with a part can take together,
     each up to its headroom, as `book()`'s water-filling splits a loan. One firm at its limit leaves
     the others theirs. The shortfall desk keeps `grant()`: it resizes, it does not refuse.
   - ★ Past the room, the interim lender still refuses and the backstop has the sector, as before.
     Within it, the whole loan is lent.
   - ★ The project door's no is now its own word, `MORTGAGE_LARGE_EXPOSURE` ("the bank's large-exposure
     limit"). `Game.halfMayPass()` lets the order be halved under it, as under a ban or the capital
     rule, because a smaller loan the firms have room for passes. The trimmed order says "the bank
     is at its large-exposure limit for more" (or "for a loan", bought outright). A held order says
     "Holding: the bank is at its large-exposure limit for the industry's largest firms ...". Before,
     it was filed as a land shortage (above). A trimmed build takes back the limit's mark, as it
     takes back the capital's (`takeBackLimitRefusal`).
   - Section 6, Freight with its largest firm over the limit: the industry's room is 0.57, all of it
     its other firms', where the old test gave 0. A project of 0.28 within it is funded, and an
     interim loan of that size is not refused. A loan of it, written, books nothing to the firm at
     its limit and leaves the other three under. The 286.77 project past the room is refused for the
     limit, and the interim lender refuses it.
   - M4 (`room()` as the old least headroom over demand): the room reads 0.00 where the others have
     0.57. Red: "one firm over the limit leaves the industry its other firms' room", "a project the
     other firms have room for is funded", and the written loan's fixture.
4. **P3, the citations.**
   - Industry and Food Processing both read NAICS 311's CR4: eight counterparties for four
     companies. ★ Linked #k to #k ("Food manufacturing #k"): both sectors are halves of one Census
     industry, so its four largest are one firm's mills and plants. Citing sub-industries instead
     does not fit: each sector makes goods of several of 311's groups. The mills make what the
     shops sell as food, a textile mill's among it; the plants make meat, snacks, drinks and fats.
   - In 331110 by 2024 sales, Nucor is first ($30.73B) and Cleveland-Cliffs second ($19.2B,
     steelmaking $18.5B), by both firms' full-year 2024 results. The 2017 CR4 predates Cliffs making
     steel: it bought AK Steel and ArcelorMittal USA in 2020. ★ The link is now Mining #1 and Heavy
     Industry #2, with that source.
   - Section 1: no firm is in two groups, and two industries that read one Census table have their
     four largest linked rank by rank (one pair). M6 (no food links): red.
5. **P3, a refused project was counted at every ask.** `canFundProject` is asked again by the
   order's halves, by `canBorrow()` and by the plan, and each added to `largeRefused`.
   - ★ The project door's refusals are kept apart (`largestProjectExcess`). For each industry and
     month the figure is the largest excess over the room of its refused orders (`Math::max`), not
     one figure per order. An order asked again counts once. Two refused orders of one industry in a
     month count as the larger, an undercount the shortfall desk's own sum does not share.
     `getLargeExposureRefused()` is the desk's sum plus the door's largest. Only LargeExposureCheck
     reads it, and it moves no trace. (REV-LE1's second look, P3: the name and the words now say
     what it counts.)
   - Section 6: refused for the limit, the 286.77 project counts its excess over the room, 286.20.
     Asked three times more, it still counts 286.20. M5 (summed, as before): red.
   - Section 8's 18.10 is the same under M5 and here. All of that town's refusals were at the
     shortfall desk, so the figure the reviewer cited held no double count. Section 6 shows it.
6. **P3, the screen** (`ui/BankScreen`). "What a loan's money costs it" printed
   `getForeignFundingRate()`, the stock's locked rate, as the price of foreign term funding. It now
   prints `wholesaleOffer()`, the rate `fundsTransferPrice()` prices at. The two balance-sheet rows
   read "Term wholesale borrowing abroad". This is label text and a getter; no screen was redrawn.

## REV-LE1's second look (SHIP at 9c5107ca0, 2026-12-04)

- **(a) The bank at section 60's sale, LE1's against main's (P3).** Section 60 now prints the bank
  as the path brings it there, before anything is eased. On the box:
  - **Main** (fe96429e9 with that print alone, the control): month 2383.
    - Equity 5.15e9 over a weighted book of 3.48e10: 14.8%, against a minimum of 8% and a target
      of 16.5%.
    - Room for the city's paper 1.5e11; deposits 3.97e10; a foreign stock of nothing (0.011).
    - Last month's profit −1.9e8.
  - **LE1** (9c5107ca0 with the print): month 2380.
    - Equity 9.44e8 over 3.73e10: 2.5%. Room 0.
    - Deposits 1.73e9, and a foreign stock of 4.07e10, 23 times the deposits.
    - The stock is locked at 12.2%. The quote is 4.8% and the spread 14.7 points, so the offer
      on the twelfth rolled each month is 19.5%.
    - The month's foreign cost is 3.85e8, against 1.63e8 at the quote alone. The window's
      past-due cost is 0.
    - Last month's profit −1.6e8.
  - The helper's line a moment later reads the weighted book at 4.44e10. That is main's Pillar 2
    add-on: `getConcentrationWeighted()` is the add-on over the minimum, so easing 8% to 4% doubles
    it (5.6e8 of add-on, 7.05e9 more weight). It isn't LE1's.
- ★ **The spread bites on a material stock: a solvency-funding loop, queued as BSF1.**
  - The stock's cost above the quote, about 2.2e8 a month, is more than the bank's whole monthly
    loss (1.6e8), on 9.4e8 of equity. The loss lowers the ratio, which raises the spread, and the
    ladder carries it into the stock a twelfth a month.
  - BFW1's 1.05 points a point (IMF WP/17/116) is a marginal estimate around ordinary capital
    ratios. Here it is read 14 points under target. A real bank there is out of the market, or
    under the supervisor's prompt corrective action. Under FDICIA (12 U.S.C. 1831o), 2% tangible
    equity is critically undercapitalised, with receivership within 90 days.
  - The deposits moved too: main's bank holds 3.97e10 at that point and LE1's 1.73e9, the rest
    replaced from abroad. Tracing why is BSF1's as well.
  - Not mended here. No check is red on it, and the 80 is level. The law that ends the loop is a
    design call: growth limits under the minimum, resolution at a floor, or a market that closes
    below a ratio.
- **(b) PLT1:** main (fe96429e9) has no PLT1 rows in `docs/notes/known-reds.txt` or
  `docs/notes/gate.txt`. The rows are MA2's, not shipped, and MA2 lands after LE1 and drops its own.
  LE1's restated onset (`parting()` by `theTwin()`'s measure) is PLT1's mend at its source. MA2's
  row names the town's twins failing "every real series equal" at month 54 (meat's exports,
  8.2e-9), inside the onset's 1e-9 of their peak: the same two measures.
- **(c) Dropped** by the orchestrator's change of order (15:54). LE1 goes first, and UX22, landing
  second, moves section 60 and section 71's shared helper to its `capitaliseBank` route when it
  merges LE1. Section 60 calls the shared `roomForThePanelsPaper()`, so the move is in one place.

## Checks restated to the new law

- **`BankRulesCheck`:**
  - The desk's section starts insolvent; it is now solvent (cash −1,700), because an insolvent
    bank's desk is refused abroad.
  - The refinance fixture's 80 is past due, so its bill carries the increment; it gets 2 of spare
    collateral instead of 1.
  - The save fixture's bank is now solvent (book 40), so it has the foreign tranche to carry.
  - The dial list gains `LARGE_EXPOSURE`, off.
- **`CentralBankCheck.resolutionWindowLaw`:** the bank borrows abroad while sound, then fails. The
  market holds that stock, and the bill is charged at the stock's locked rate.
- **`CentralBankCheck`, three more fixtures:**
  - The month-after bill on an 80 all owed past its tranche, and the bill on the 80 held past a grown
    tranche, now each add the increment on their overdue part. `getWindowOwedCost()` plus
    `getWindowPastDueCost()` is the whole bill.
  - The carried foreign principal is billed at the rate it was locked at, read as the month opens.
- **`BankCheck`:** the transfer price reads `wholesaleOffer()`.
- **`GoldStandardCheck`:**
  - The played foreign bill is checked at the opening locked rate.
  - The pure-window bill adds the increment on the 50 past due.
- **`HomeMarketCheck`:** HO1's four month lines now sit before BWP1's past-due increment, which the
  append-only vector puts last, so an HO1-era vector is the lines without those five. Found by
  running it on the save delta (not in the earlier named run).

- **`KeptCheck` section 60 (the dry run's first NEW red, 2026-12-04):**
  - On LE1's path the box's city reaches the section's sale at month 2380 with its bank under even
    the eased floor: equity 9.44e8 on a weighted book of 4.44e10. It had offered the city preferred
    and been declined. The bidders read the bank's room at face 0 (D20: a bank under its minimum
    bids nothing), the households' spare took under 1% of each ask, and all six sales were refused
    as tiny: 0 of 6. On main's path the bank still had room at that point, and main's gates read
    6 of 6.
  - The mend matches section 71's (`roomForThePanelsPaper()`). Only where the room at the city's own
    minimum doesn't cover the six sales, the minimum is eased through the bank rules pane's setter,
    and pending preferred is bought if that's still short. The minimum is put back after the sales'
    settling month, and an assertion checks it is back. On the box that city sold 6 of 6, with
    1.33e9 of preferred bought and the minimum put back at 0.08.
  - Section 84 (one page's churn, 70.6%) was a household's month of content on the path section
    60's failure left: 223 of 759 nodes, money labels in the trillions that changed. Held still,
    the page made 0 new nodes. On the mended path it makes none (86 of 86 choices, 0 readings).
- **`PriceLevelCheck` section 9, the twin town (the dry run's second NEW red):** ★
  - Rounding, not LE1's arithmetic. The town matches main's to 1e-15 through month 71. From month
    72, BFW1's locked rate makes it another city, with its own rounding path:
    - Retail's small cash balance drifts from month 53.
    - The purchase budget binds from 66 and stops binding at 96, which jumps the gap about 80 times.
    - `mkt.MEAT.imported`, which is demand less what the city made, amplifies it 12.8 times, to
      1.68e-9 of the month's value.
  - Nudged cities of one level parted by 1.10e-9 in that same month: FS2's own proof that it is
    rounding.
  - The cause is the check's two measures:
    - `onset()` (`parting()`) read a real series against its running size, the
      dial's old sentence: "as stableMonths reads it". `stableMonths` is gone.
    - `theTwin()` reads it against the month's two values (`gap()`). So the window ran
      through 96, a month the comparison then failed on rounding alone.
  - Restated: `parting()` judges each series by `theTwin()`'s own measure. That moves the window,
    never the 1e-9. The window can only end sooner, and only where same-level cities part. A
    parting with none still fails as the factor's.
  - The town's reload had the same flaw on one point. Its money was judged against its one month
    alone: Retail's cash, spent down to 17.6, was 8.2e-9 of that apart. It is now judged against
    the live series' running size, as the live month is, and a new assertion holds the loaded town
    to the town that ran there, every live figure to the bit, at both levels. That is stronger than
    the reload's old comparison. Main's reload passed only because Retail's cash was exactly 0 at
    its compared month (102).
  - On the box (234 s, all passed):
    - The windows read 60 of 60, 42, 45 and 60 of 60, as before; the built and played windows are
      the dry run's own.
    - The town's window ends at 95, the month before six same-level pairs and nine across part.
    - The loaded town at 95 equals the town that ran there in all 1,222 figures, at both levels.
    - Main's town under the restated measure parts first at 103, as before (the helper's control),
      so main's window is unchanged.

## Left for the orchestrator

- **Two queue rows:** `ship.sh` deletes only LE1's row from QUEUE.md, and a batch branch leaves that
  file alone. BFW1's and BWP1's rows, built here, need the orchestrator's queue commit.
- **Queued, BRF1:** a bank frozen in resolution whose need passes the window's collateral has no lender
  for the rest. It decides whether the city, as resolution authority, lends that part against the
  estate, or the deposits are stayed. Neither was measured on a default city: in 24 Random cities
  over 120 months no bank was in resolution.
- **Queued, BSF1:** the solvency-funding loop of a bank far under its minimum, funded abroad at
  BFW1's spread (REV-LE1's second look, above).
- **Main's known red seen on the way:** MonetaryCheck's "that higher-rate supply shortage raises the
  same class's actual paid rent per door later" (RTS1, `docs/notes/known-reds.txt`).

## For the manual

- **The Bank's rules gain a large-exposure limit,** off by default. Set, it is the most one firm, or
  the firms one company controls, may owe the bank, as a share of its capital (Basel's 25%).
  - The bank reads each industry's debt as owed by its firms by their sizes in the Census.
  - The city's own paper and insured mortgages never count.
  - A loan or bond past the limit is cut, or refused if it cannot be cut.
  - One firm at its limit leaves the rest of its industry their room. An order of buildings the
    limit refuses is halved until what it borrows fits, and the advisor names the limit.
  - A bank with no branches lends nothing, so the limit does not apply to it.
- **Foreign wholesale money is lent for a year,** a twelfth repriced each month, at the sovereign's
  quote plus the bank's own spread. The spread is none while its capital is at its target and
  widens as capital thins. A failed bank borrows nothing new abroad; what it owes stays owed.
- **Window money not repaid when due** pays five points more until it is repaid.

## Figures for the record

- **The 80 (2026-12-04, on the box, label LE1, 38b76d0e6 on main 0.9.275, 80 of 80 runs): PASS, hard
  10/10.** M1 and F1 pass in all five policies: no month the money audit failed, and no LongPlaytest
  finding. It is committed as `docs/ensemble/LE1.md`.
  - **Scored against `docs/ensemble/0.9.275.md`,** EDU3's 80, which is the newest baseline and is on
    the main LE1 ships onto. The go named 0.9.274.md, the newest when it was written. Criteria passed:
    21/25.
  - **The people are level with the base:**

    | policy | LE1's final population | base's | ratio |
    |---|---|---|---|
    | AUTO2 | 5,207,562 | 5,524,618 | 0.94 |
    | ZERO_SLACK | 3,506,902 | 3,823,542 | 0.92 |
    | ZERO_HOT | 5,840 | 5,722 | 1.02 |
    | SHOCK | 78,424 | 68,704 | 1.14 |
    | HIGH | 29,562 | 28,693 | 1.03 |

    T1 is 16/16 at m758 against m747. Every ratio is within 1.5x, so by "Reading a lag" there is no lag
    to read and none was hunted.
  - **Four info verdicts changed:**
    - AUTO2 A3 went PASS -> FAIL. One seed's deflation spell from m240 ran 19 months against the
      criterion's < 12; the median is 1 [0 to 19], against the base's 0 [0 to 9].
    - SHOCK K2 went PASS -> FAIL. Inflation over m720-840 was 3.05% against the 3.00% line; the base
      had 2.80%, and the gap to the twin is 0.23% against 0.26%.
    - A1 and three T2s went FAIL -> PASS.
  - **For the record, rescored against `0.9.274.md` (MED2's):** still PASS, hard 10/10, 19/25 passed.
    - ZERO_HOT's and HIGH's T2 fail there: 5,840 against 12,286, and 29,562 against 42,230.
    - Those two steps are EDU3's, not LE1's. EDU3's own 0.9.275.md has 5,722 and 28,693 on the same
      tree LE1 ships onto, and LE1 is level with them (above).
    - The mains' history of ZERO_HOT people: 10,547, 12,122, 10,480, 9,728 and 12,286, from 0.9.266 to
      0.9.274.
- The dry run: the first, cbs-gate-LE1-D4iIcRl0, had two NEW reds, KeptCheck 60 and PriceLevelCheck 9, caused and
  restated (Checks restated, above). The second, cbs-gate-LE1-4JT5tXDh on the box, tools at abf1ed68b on main fe96429e9,
  exit 0: the suite in 2,845 s, known red only (AutoBuildCheck, GroundSkipCheck, HousingDoorCheck, MonetaryCheck,
  OilCheck, OrderDoorCheck, PlanCheck, PowerPlanCheck, RailDrawCheck, RoadCheck, ScaleCheck), no unnamed line; it would
  tag 0.9.276 with two Queued rows added (BRF1, BSF1).
