# BPM1 notes: the bank's purchased bond premiums carried

Builder: Claude (Opus), headless, batch/BPM1 cut from origin/main 2bff65900 (0.9.224). Brief: `docs/queue/BPM1.md`.

## 1. The holders, as main has them (mapped before any code)

Each holder's own discount on a line lives on `Debt` (`bankDiscount`, `householdDiscount`, `centralBankDiscount`,
`firmDiscount`, `worldDiscount`), saved with the piece through Gson (`DataSave` key `debts`).

| holder | carried at | a purchase at a premium (price over face) | a discount | at maturity / sale / buyback |
|---|---|---|---|---|
| the commercial bank | face (`cityBook`) less its unearned discount (`unearnedDiscount`, a liability, re-derived at every refresh from `DebtManager.bankUnearnedDiscount()`, the sum of each line's `bankDiscount`) | **lost to equity the month it buys**: the auction's settle floors `bankDiscount` at nothing (`Debt.settled()`), so `Game.restrikeBankDiscount()` books the premium past its own discount to `discountRestruck`; the desk (`Bank.takePaperOntoTheBook()`) floors the unearned it takes at nothing and books `face - seller's discount - price` to `paperGains`, so it also books a *gain* when it buys below the seller's carried figure; buying back from the central bank the same (`buyPaperFromCentralBank()`) | carried, accreted **straight-line** (`Debt.accretionOf()`: own / remaining months), into interest income (`Bank.takeDiscount()`: `interestEarned`, `discountAccreted`) | the remainder accretes in the last month; a sale or buyback books price less (face less the slice's discount) to `paperGains` / `buybackGains`; ten floors at nothing in `Bank` and five in `Debt` keep the discount from going under |
| the central bank | face (`paperHeld`) | its month's loss, `paperGains += face - price` (`CentralBank.buyPaper()`), into `monthProfit()` (the remittance, or `lossCarried`) | its month's gain, the same line | QT sale: `price - face`; principal and buyback at face. Its `centralBankDiscount` on the line accretes but is booked nowhere |
| households | face (`HouseholdBalance`: paper at face, its market value face x `paperRatio`) | the price paid: their own discount takes `max(0, own + face - cash)` (`Debt.takeAtSettle()`), booked nowhere | the same field, accreted, booked nowhere (read by the estate custody, HT1) | coupons are investment income, principal at face, a desk sale at face x ratio |
| firms | face (`OutwardInvestment.paper` by sector) | as the households' (`Game.firmsTakeTheirShare()`) | booked nowhere | sold at face x ratio |
| the world | face (`CapitalFlows.paper`) | as the households' (`Game.worldTakesItsShare()`) | booked nowhere (`MoneyAudit`: "inside the principal, a simplification") | the desk buys it at each line's market value |
| the treasury (the issuer) | its liability at carrying value (`Debt.carryingValue`), the **effective-interest method** (`Debt.amortise()`, `effectiveRateOf()` by bisection on the schedule owed) | the proceeds, premium included, re-solving one blended rate at a reopening (`Debt.reopen()`) | the same | carrying closes to nothing in the last month; a buyback scales it |

So the defect is the bank's alone among the holders that keep a capital: its discount is carried and earned over the life,
its premium is lost the day it buys. The central bank marks both ways at purchase (symmetric, no floor); the households, firms
and world carry at face and keep no equity bridge; the treasury's book already uses the interest method.

## 2. The real law (checked; cited)

- **A premium or discount is a yield adjustment over the life, by the interest method.** The OCC's *Bank Accounting Advisory
  Series* (August 2026), topic 1A, question 16: "Premiums and discounts generally should be accounted for as adjustments to
  the yield of the security. ASC 310-20-35-18 generally requires institutions to follow the interest method when amortizing a
  premium or accreting a discount on a security. A premium must be amortized, and a discount must be accreted, from the date
  of purchase to the maturity date, not an earlier call date, unless the security meets one of the exceptions described in
  question 17." (p. 8; read from the PDF itself, `target/occ/baas.txt` on the build machine.)
- **The exceptions, question 17:** prepayments (ASC 310-20-35-26, for MBS-like pools: the city's lines do not prepay, so it
  does not arise), and calls (ASC 310-20-35-33): a premium on a security "callable at fixed prices and on preset dates" is
  amortized "to the next call date", the amount "by which the amortized cost exceeds the amount repayable at the next call
  date". The OCC's example: bought at 110, callable at 107, the 3 to the call date and the remaining 7 over the rest of the
  life if it is not called. The city's callable lines are callable whole at 100 from their first call month (`LongTermBond`,
  CD4), so the whole premium goes to the first call month, and at once on paper already callable. A discount accretes to
  maturity either way.
- **Straight-line against the interest method.** The interest method (a level yield on the carrying amount) is the rule;
  another method is allowed only where "the results obtained are not materially different" (ASC 835-30-35-4). At the
  premiums the played city reaches (1.8 to 2.5 times face on reopenings of lines first sold at the peak, ASH2's replays),
  straight-line is materially different: on a twenty-year line at a 27% coupon bought at a 9% yield (about 2.6 times face),
  straight-line books about 7% on the carrying amount in the first year and about 17% in the last; the interest method books
  9% every month. The same holds for main's discounts (a 5% line bought at a 10% yield: straight-line 12.4% in its first year).
- **Held to maturity against available for sale.** At amortized cost (HTM) a market move lands nowhere, neither in earnings
  nor in capital, until the security is sold; available for sale is carried at fair value with the unrealized gain or loss in
  other comprehensive income, outside earnings until sold (the OCC series, 1A question 1: AFS "recorded at fair value. Any
  change in fair value ... is recorded as an unrealized holding gain or loss in other comprehensive income ... excluded from
  earnings until the security is sold"). The bank's book of city paper is held to maturity as ever (`Bank.paperSaleGain()`:
  "nothing here marks the rest of the book to the market"); the window prices its collateral at market apart
  (`Bank.setGovernmentCollateral`). Neither treatment books a loss on the day a bond is bought at its market price.

## 3. What changed (commit 52fc93609; the checks after it)

- **`Debt`.** The bank's own discount on a line is signed: the settle (`settled()`), `setDiscount(BANK)`, `retirePart()` and the
  accretion keep a premium as a negative own discount, carried and amortised, where main floored it at nothing. `bankStep()` is the
  month by the interest method: the yield that prices the bank's slice of `scheduleOwed()` at what it carries it at (face less its
  own discount), times that, less the slice's coupon; to the first call month for a premium on a callable line, the whole of it
  when the line may already be called; the remainder whole in the last month. `holderYield()` is the treasury's bisection on its
  own bounds, stopped once the bracket is one double. `sell(from, to, face, cost)` moves face to a buyer at its cost: the seller's
  own discount leaves with the face, the buyer's takes face less cost.
- **`Bank`.** `takePaperOntoTheBook()` takes the unearned it is handed, signed, so a purchase at the price books nothing past the
  rounding of the lines' sum. `unearnedLeaving()`: a sale or a buyback lets a premium leave whole (main floored what left at nothing
  and at what the bank carried). `takeDiscount()` and `setUnearnedDiscount()` signed. The window's fallback collateral stays the
  book at face at most (`cityBook - max(0, unearnedDiscount)`), ★5.
- **`Game`.** The desks buy at cost through `Debt.sell()`: the households' and the businesses' at their one price a face (cash over
  the face taken, every line alike: `desksBuysHouseholdPaper()` and the businesses' twin), the world's at each line's market value
  (`worldPaperLeavesWithTheMoney()`); the central bank's sale back to the bank at each piece's market value
  (`openMarketOperation()`, `HoldingsPlan.priceOf`). `restrikeBankDiscount()` (BK1) and `restrikeBankDiscountCarried()` (BD1) stay,
  as the guards that name a mismatch; neither books a premium now.

### The calls

- ★1 **The interest method from the line's state, for discounts too.** `bankStep()` re-solves the bank's yield on each line every
  month from its state, so nothing new is saved: paper held unchanged keeps the yield it was bought at (section 3 below proves it to
  the solver's last bit), and a later lot re-blends the pool, as the treasury's own book does at a reopening (`Debt.reopen()`). The
  bank's **discounts** move from straight-line to the interest method with it: the real rule is one (ASC 310-20-35-18), and
  straight-line is materially different at the played prices (section 2). This moves every bank's discount income, not only a
  premium's: the default trace moves, and the ensemble is owed. Recommendation: keep; the lot-by-lot alternative (a yield saved per
  purchase) is a saved field per lot for a difference of the second order.
- ★2 **The call exception.** A premium on a callable line is amortised to its first call month and whole once callable (ASC
  310-20-35-33; the city calls a whole line at 100, so the OCC's 110-callable-at-107 example has no part left past the call). A
  discount on a callable line still accretes to maturity. Section 5 found that a callable never reopens over its face here (a
  ten-year at 97.8 after a four-point fall, a twenty-year at 94.0): the city's call is worth more as rates fall, and the price is
  held near the call's, which is a callable's real price compression. The bank comes to carry a premium on one through the desk's
  one ratio, and the section causes it so.
- ★3 **The desk's one price a face.** The households' and businesses' paper is one book at one ratio (`paperRatio`, the businesses'
  `setPaperBook`), so the desk pays that per face on every line it takes, a callable's among them. The cost per line is that ratio;
  carrying each line at its own market value instead would make the desk book a gain or loss the day it buys (the price paid less
  the lines' values), which is what BPM1 removes. Recommendation: keep; a per-line household book is its own design.
- ★4 **The central bank unchanged, and queued.** It marks a purchase both ways at once (`CentralBank.buyPaper()`: face less price
  into the month's profit, its remittance or `lossCarried`). That is symmetric and floors nothing, so it books no one-sided loss as
  the bank's did, but a real central bank carries its bonds at amortised cost (the Federal Reserve's "unamortized premiums on
  securities held outright"). It moves the remittance, not the bank, so it is queued (CBAC1) rather than taken here.
- ★5 **The window unchanged.** Its fallback reads the book at face at most, as main's did: a premium the bank carries adds nothing
  to its collateral, and a premium on one line offsets discounts on others only up to the face (the brief authorizes no change to
  the window's collateral or desk rules; the market-priced collateral, `setGovernmentCollateral()`, is untouched).
- ★6 **The stable-funding requirement on carrying.** `GOVERNMENT_STABLE_SHARE` weighs the book at what the bank carries it at,
  premium included (`max(0, cityBook - unearnedDiscount)`), as it weighed it less its discount before.
- ★7 **Saves.** No new saved field and no DataSave key (RES4's are its own): the signed figure rides in `Debt`'s `bankDiscount`
  through Gson, and the bank's unearned discount is re-derived from it at the load's refresh (`Game` L5299). An old save's bank
  discounts are all at or over nothing and load as they were, the losses main booked staying booked: the old-saves rule, no
  conversion. SaveFileCheck is unchanged; BondPremiumCheck section 9 carries a negative own discount through a save to the bit and
  plays the reloaded month as the live one.
- ★8 **The re-strike's rounding.** The auction's guard (BK1) is relative to the sale's move, and the book is a sum over every
  piece, so a big book leaves its last bits in a few months (section 11: seven months of 200, the largest 1.6e-12). It is not
  tightened here (main's code; tightening moves those months' figures at the last bit); BondPremiumCheck counts a re-strike past
  1e-9 of the bank's book of the city's paper.
- ★9 **The brief's "ZERO_HOT seed 4's -80.6M"** is AUTO2 seed 4 under ASH2's smoothed rule (`ASH2-notes.md`, "The channel":
  "Over seed 4's failure windows: paper -80.6M"). The ZERO_HOT seed 4 finding is CBK3's (m176's re-strike of -1,730.02,
  `CBK3-notes.md`), which section 11 replays.

## 4. The checks

All on the laptop, one JVM at a time, from `target/classes` with the harnesses compiled beside them.

- **BondPremiumCheck** (new, in `AllChecks` after HoldersCheck): twelve sections since REV-BPM1's mends (section 9 below),
  188 assertions, green in about a minute and a half on the laptop.
  1. The auction: a twenty-year line reopened at 3.80% on its 3.875% coupon, $170.83k of face for $172.37k. The bank held $0.648k
     of face with $0.0836k of its own discount, and took $42.70k for $43.08k: a premium of $0.385k, $0.302k past its own discount.
     After the settle it carries $43.646k on $43.344k of face, its own discount -$0.302k, at a yield of 3.825%, under the coupon.
  2. No capital loss: nothing re-struck, and the month is the re-strike-off twin's, its retained earnings equal.
  3. The yield, lot by lot: in a living town the leavers sell the desk a lot of the line every month at that month's ratio, so no
     month leaves the bank's face still. Over twelve months, what the bank held a month before re-solves to last month's yield
     exactly (the most it strayed: 0), the whole carries that plus each lot at its cost (to 7e-15), the yield moves only toward the
     lot's, and it stays under the coupon (3.825033% to 3.824847%). The first step, -$0.000847k, is not straight-line's -$0.001332k.
  4. Maturity: a two-year line wears its premium off by each month's step; the last step takes all that is left, and the month it
     is paid books nothing on paper and re-strikes nothing.
  5. The call: a callable ten-year sold mostly to the households, a tenth of their book sold the desk at 107 a hundred. 58 months to
     its first call, the bank's yield to the call is 3.708% against 4.178% to maturity, its step -$0.00788k against -$0.00343k. The
     call moved six months ahead and played to: nothing left on the line, called at 100 with no loss. Callable now: the step takes
     the whole $0.499k premium in the month, through income, nothing re-struck.
  6. Disposal: a buyback books the price less what the bank carried, the premium in it, on the buyback's line
     (`getBuybackGains()`); a sale to the central bank on the gains on paper. The desks' lots in the same window are taken out at
     their cost (their tally is what they paid: section 6 and 7d's first run missed by exactly it).
  7. The desks: the households, the businesses (two loose pieces at 107), the world (a departure; the hand-set stock booked on the
     bank's side too, as CallCheck books its own), and the central bank's sale back: each at its cost, nothing booked the day it
     buys, nothing re-struck, the carried figure the book's.
  8. The bridge and the audit to the cent over the settle and the month after, and over every month the harness plays: 271 months,
     none broke the audit or the bridge, none re-struck past the book's rounding.
  9. Through a save: the signed discount crosses to the bit; the reloaded month is the live one's.
  10. The held pair after each writer (below).
  11. The played finding: ZERO_HOT seed 4 on the ensemble's founding and policy, played to m200: 199 months held, 138 of them with
      a premium carried on a line (at most $921.5k), no re-strike past rounding. Its m176 and m200 in the ensemble's columns (pop,
      fx, m2, bank capital ratio, bank failures) equal the runner's own `ZERO_HOT-4.csv` on these classes, to the CSV's nine
      digits: the replay is the ensemble's city. The runner's bank fails once, at m196, with no premium loss in it (gains on paper
      nothing, nothing re-struck); the ensemble names it against the baseline's.
- **Restated to the real law** (each keeps its conservation lines):
  - BankCheck: the settle month's interest is one month of the bank's share of the discount by the interest method, each piece's
    own (`interestMonthEnded()`), where it was the straight-line slice. Green.
  - HoldersCheck: section 4's premium settle carries the premium (the twin books no re-strike either, the bridge closes with no
    loss in it); the businesses' desk books nothing the day it buys; 13a's extra (the settle takes the bank's own below nothing by
    the premium past it); 13b (the book rises by the face the desk bought less what it paid, to the face's rounding: a relative
    reading cannot pass two roundings at a ratio of one); the accretion section (the bank's own falls by the interest method's
    step). Its only reds are main's four in section 9, the lines `docs/notes/gate.txt` and `known-reds.txt` name (HT1-H, 11-22).
  - CentralBankCheck section 22: the roll's line discount moves by the face the households' desk sold the bank less what it paid
    for it (its cost), where it was the households' own discount. Run whole on the laptop: all checks passed, both of
    section 22's fixtures (par alone, add-on) with the restated lines OK, and main's two HT1-H fixture lines (`known-reds.txt`) passed
    too.
- **The held figures (AP5-AP8).** None of the held caches (BuildingManager, PopulationManager, WorksValue, BuildAdvice) reads the
  bank's discounts. BPM1's held figure is the bank's carried unearned discount against the book's sum of its own on every line,
  re-derived at each month's refresh and moved in the month by each writer: section 10 reads the pair after the settle, an
  accretion, the households' desk and the central bank's buy and sale. Red by mutation, each reverted:
  - A: the book keeps half the bank's accretion step (`Debt.accrete()`): section 8 red, five lines, the bridge unexplained by
    $0.0004k a month in all six months.
  - B: the desk leaves the bank's carried figure where it was (`Bank.takePaperOntoTheBook()`): section 10 red, five lines, every
    writer's pair met only by a re-strike.

## 5. For the manual

The bank's book of the city's paper is held at amortised cost. When the bank pays more than face for a bond (at an auction, or
buying it from households, businesses, the world or the central bank), it carries the premium and earns it off over the bond's
life, so its interest on the bond is the market's yield when it bought, not the coupon; on a callable bond, the premium is earned
off by the first call date. A discount is earned the same way. A gain or loss is booked only when the bank sells the paper to the
central bank or the city buys it back. (Not this batch's to publish: the manual changes at a milestone or on Jerus's word.)

## 6. Left for Jerus

Nothing: no question was his.

## 7. Queued

- CBAC1: the central bank's paper at amortised cost, its purchase premiums and discounts amortised into its profit by the interest
  method instead of marked at purchase (★4).

## 8. The ensemble

**The head that is to ship, 7a2453013 (BPM1 on 0.9.226 alone), 80 of 80 on the gate box against `docs/ensemble/0.9.226.md`: FAIL on
F1, hard 5/10, 19 of 26 criteria; M1 passes in every policy. It passes by name (the orchestrator, 2026-11-29; the ruling below)**.
Its baseline is `docs/ensemble/BPM1.md`. On this head `--fast` is green with no tree change, BondPremiumCheck 188 OK, BankCheck 637 OK,
HoldersCheck main's four known reds only.

| bank failures, cumulative at the recorded end | AUTO2 | ZERO_SLACK | ZERO_HOT | SHOCK | HIGH | all |
|---|---|---|---|---|---|---|
| 7a2453013 (BPM1, ASH2) | 47 | 26 | 23 | 25 | 25 | 146 |
| 0.9.226 (ASH2) | 102 | 71 | 24 | 64 | 57 | 318 |
| 0.9.225 (RES4) | 84 | 60 | 22 | 54 | 53 | 273 |

Info verdicts: AUTO2 A3, SHOCK T2 and HIGH T2 went FAIL to PASS, and no info row went to FAIL (SHOCK K2 passes, 2.92%).

**F1's finding, "the window lent beyond eligible collateral after haircuts"** (WM1's line; a foreground helper traced it, and the diff's
reach, the replays and the forced counts were checked again here):

- Seed 4 at m286 (AUTO2, ZERO_SLACK, SHOCK and HIGH: one path before they diverge) and ZERO_HOT seed 3 at m213 are new. ZERO_HOT seed
  15 at m82 is the baseline's own, WM1's peg break. The pair's head 2b4b65fa6 has none, not even seed 15's. The new two are **not peg
  breaks**: both cities have floated for years.
- **The statement** is `debtManager.revalueForeign(foreign.getRate())` in `Game.nextMonth` (Game.java:15301), after the last settle
  (15176) and the audit's strike (15179). The bank asked for more than the cap, so 15176 left the window exactly at it. The new rate
  made the city's dollar debt dearer, so `getPricedDebt`, the spread and the curve rose and `bankCollateralValue` fell. Over by
  0.003753 (m286) and 0.136235 (m213) in raw units, against the cent's 0.000259. Nothing was lent past the cap when it was struck. The
  next settle lent 695.33 under the new cap (m287) and called 253.55 (m214), deferred 0. They are WM1's gap without a break.
- The CSV's column names a run's first month only: AUTO2 seed 4 is over at m286-290, ZERO_HOT seed 3 at m213, 214 and 218-221.
- **The diff**: DebtManager, CentralBank, ForeignAccounts and LongPlaytest are untouched, and Game's first hunk is at line 19627. It
  does touch `Bank.windowCollateral`, in the fallback read only when no market is wired (Game.java:576 always wires one).
- **Main does it when it owes dollars.** On main's classes ZERO_HOT seed 3 stands at the cap m200-219 and owes none; its m134 bond sold
  at home (abroad over home 0.890, 0.751 here, the player's limit 0.8). With that one bond sold abroad it raises the finding from
  m205, 8 months, by up to 0.735; with US$100 of dollar debt put in at m198, from m200, 9 months, by up to 0.061. On this head with
  `-Dplaytest.borrowAtHome=true` neither city is ever over. Main's AUTO2 seed 4 never reaches its cap in 600 months.
- **The replays**: AUTO2 seed 4, ZERO_HOT seed 3 and ZERO_HOT seed 15 equal the box's CSVs in all 81 columns, months past the event.
- **Not established**: whether BPM1 makes a window at its cap, or borrowing abroad, commoner over all seeds (two seeds were traced);
  why this head's bond quotes part from main's at m125 and m134 (the paths part at m63 and m72); whether other main seeds come close.
  So this is main's mechanism, but BPM1 is what takes these two cities to it.

**The ruling: F1 by name, as WM1 widened** (the orchestrator's, 2026-11-29). The score itself is FAIL, and nothing here makes it a PASS.

- **Its grounds.** The class is main's: Game.java:15301 revalues the foreign debt after the last settle, under a window left at its
  cap. Main's code raises it when forced (ZERO_HOT seed 3, 8 and 9 months). The diff touches neither DebtManager, CentralBank,
  LongPlaytest nor the window's live path. Nothing was lent past the cap when it was struck, the excess is 0.0038 and 0.136 in raw
  units, and the next settle fits it. M1 passes, and bank failures are 146 for 318.
- **What it does not show.** Whether BPM1 makes capped windows or dollar borrowing commoner over all seeds: two cities were traced,
  and the 80 runs were not counted (the orchestrator's call). It is not known that it does not.
- **Its name.** Not known-reds' WM1 line, which describes a peg break, and ASH2's pass by name is no ground for it. The orchestrator
  widens WM1 to every reprice after the month's last settle (a peg break, the foreign debt's revaluation, a fast rise) and builds it
  next, an audit-only batch. BPM1 does not touch known-reds.

**The order (the orchestrator, 2026-11-29).** RES4 shipped as 0.9.225 (merged at e31aa13c7: only the generated docs conflicted;
BondPremiumCheck, SaveFileCheck and BankCheck green, HoldersCheck with main's known reds, section 11's m176 and m200 unchanged), and
ASH2 as 0.9.226 (its final model merged at c152b68d6, main at 70dbea479). ASH4-A was to ship next, so its model (be31e44cb) was merged
at 2b4b65fa6 and the ensemble run there. Its dry run then showed its business-bond half slowing small young towns, the half was ruled
out, and BPM1 ships first. ASH4-A was taken out by history, not by a revert: batch/BPM1 was reset to 70dbea479, and the old head is
origin's keep/BPM1-c933f83d7. No ASH4-A commit is an ancestor, and `git diff d25256ea6 -- src` is BPM1's nine files.

**The pair's earlier reading, 2b4b65fa6 (BPM1, 0.9.226 and ASH4-A with the half since ruled out). It stands for no head that ships.**
Against 0.9.226's: PASS, hard 10/10, 23 of 26 criteria; its baseline is on keep/BPM1-c933f83d7 only.

| bank failures, cumulative at the recorded end | AUTO2 | ZERO_SLACK | ZERO_HOT | SHOCK | HIGH | all |
|---|---|---|---|---|---|---|
| 2b4b65fa6 (BPM1, ASH2, ASH4-A) | 34 | 32 | 15 | 30 | 30 | 141 |
| ASH4-A-2 (ASH2, ASH4-A; its own score) | 74 | 57 | 18 | 52 | 49 | 250 |
| 0.9.226 (ASH2) | 102 | 71 | 24 | 64 | 57 | 318 |
| 0.9.225 (RES4) | 84 | 60 | 22 | 54 | 53 | 273 |

Its changed verdicts were all info: SHOCK K2 PASS to FAIL (m720-840 inflation 3.26% [-1.19% to 6.85%] for <= 3.00%; 2.84% on 0.9.226,
2.89% on ASH4-A-2; less its twin's, -0.11% for <= 1.00%), and HIGH R2, SHOCK T2 and HIGH T2 FAIL to PASS. A1 was 2.79% (12 of 16 in
band; 2.76% on 0.9.226).

**Two starts that were not runs.** The first, on c152b68d6, was launched without looking at the box again first: two ensembles were
there, so the runner fell back to the laptop and started five runs there, which the brief forbids. They ran 64 s (15:22:21 to 15:23:25) and were stopped
with `ensemble.sh --stop BPM1`, which finds a run's processes by the run's folder and label in their command lines (24, all this
run's, nothing left) and not by captured process ids, as the brief asks. Its partial runs were never scored. The second, queued on
the box on c152b68d6, was ended by its own caller's three process ids when ASH4-A was to be merged first (8 partial runs).

**The dry run** (the orchestrator's go, 2026-11-29; cbs-gate-BPM1-ROFVrqxv on the gate box, aa472a7f1 on main ede9a6184): gate exit 0.
The pick is ALL, 272 harnesses, in 1526 s; `unnamed.txt` is empty and every red is main's known one (CarCheck, DeathRecordCheck,
DenominationCheck, FundCheck, GroundSkipCheck, HoldersCheck, HousingDoorCheck, InvestCheck, OrderDoorCheck, PlanCheck,
PriceLevelCheck, RailDrawCheck, RoadCheck, SectorFlowCheck, UiSteadyCheck). CentralBankCheck, not run on this head before, 482 OK;
BondPremiumCheck 188, BankCheck 637, LongPlaytest 79, BankRulesCheck 187. Three timing assertions were soft and six path ones observed,
as the gate counts them. After it only this file and the ship file change.

## 9. REV-BPM1 (Codex, on ce3e5a208): three findings, all mended

1. **P1, a disposal capped at the book's net** (`Bank.unearnedLeaving()`, was `Bank.java:2993`). With a premium on one line and a
   discount on another the bank's figure is their net, and a sale or buyback of the discount line took off no more than that net:
   the gain short by the difference, which the next refresh's re-derivation then added to equity unexplained. Main's cap was at the
   book's own; BPM1 kept it for a book over nothing. Removed: the slice's own leaves whole, signed (the carried figure is the lines'
   sum at every writer, section 10). Caused in BondPremiumCheck section 6, "a buyback with both signs on the book": the twenty-year
   settled at a premium (-$0.299k), a ten-year sold with the rates four points up and the bank holding it at a discount of $0.791k,
   the book's net $0.492k, the ten-year bought back. The buyback's gain, its card's preview (`Game.bankBuybackGain()`), the equity
   and the unearned discount move by the ten-year's own whole; the held pair agrees after it and a month on.
2. **P1, the yield solver's bounds** (`Debt.holderYield()`, was `Debt.java:678`). The bank's yield was bisected on the treasury's
   [-50%, 500%] a year, and a premium near its first call can need less: the review's 100 of face at 4% carried at 107 and called
   next month needs -74.766%, and the floor's step left 2.2083 of premium at the call, to be lost there. The real rule carries the
   premium down to the call price by the call date (OCC BAAS 1A Q17-18; ASC 310-20-35-33). Mended both ways the review offered: the
   solver widens its bounds until they hold the root (the present value falls with the yield from no bound at the monthly pole,
   y = -12, to nothing; inside the treasury's bounds nothing widens and the bisection is the one it was, to the bit), and the month
   before the first call takes the remainder whole, as the last month to maturity does (`bankStep()`; the interest method to a call
   next month is exactly that). Caused in section 5, "near the call": the review's own case through the solver (-74.766%, the step
   -7.000), a deep discount over the ceiling, and a callable ten-year the desk bought at 125 a hundred, the first call two months
   out: that accretion's yield -85.854%, under the floor, prices the slice to the call at what the bank carries; the next takes the
   remainder whole; the call opens with no premium left, and the call at 100 books no loss.
3. **P2, the Bank tab's balance sheet** (`ui/BankScreen.sheetSegments()`, was `ui/BankScreen.java:2416`; this one ui/ file the
   orchestrator gave BPM1 for the mend). The discount line is signed, and the owes bar drew only what is over nothing, so with a net
   premium the owes bar (liabilities and equity) was the premium longer than the owns bar. The first mend drew the premium on the
   owns bar, and the second look (on e0efdc70b, `ui/BankScreen.java:2402`) found it on the segments alone: with assets 100 and a
   premium of 7 both bars ended at 107 while "Owns", the key's and the statement's Total assets and the allowance and year-ago ticks
   said 100. ★10 **One classification, the sheet's**: the premium stays where `Bank.sheet()` has it, the discount line below
   nothing, netted from what the bank owes, so every total, word, ratio and the formal statement (`SectorStatements.bankSheet()`)
   already agree; the owes bar is drawn whole and the premium is the tick at its net total, "less its premium", as the owns bar
   draws its allowance. Both bars' net ticks then meet at the sheet's assets, which is its liabilities and equity. The (i) and the
   discount line's sentence say so. Moving the premium to the owns side instead would have had to move the model's totals, the
   ratios and the formal statement with it, or leave them saying otherwise. BondPremiumCheck section 12 reads the tab's own
   `sheetSegments()` (a `UserInterface(Game)` never shown, as BuildMenuCheck binds one; the screen's members by reflection) on a
   city carrying a net premium now ($0.292k) and a year ago ($0.300k). The owns bar less what is set aside ends at the sheet's
   assets, as does its net tick. The owes bar less the premium ends at the sheet's liabilities and equity. The premium's tick sits
   there and is named with it. The words say the sheet's assets and liabilities, and a year ago's two ticks are the sheet's then
   and meet. On e0efdc70b's BankScreen it fails two lines (the owns bar $939.599k for $939.307k; no net tick).

Shown red: sections 5 and 6 on ce3e5a208's `Bank` and `Debt` fail eleven lines (the solver at -50.0%, the step -4.79 for -7.00,
the remainder -0.548 for -1.262 a month from the call, the premium left when the call opens, the buyback's gain, preview and equity
$0.571k for $0.871k, the unearned $0.492k for $0.791k). The whole harness on the mends: 170 OK, and section 11's m176 and m200 the
same to the CSV's nine digits (the played city meets none of the three cases). Green after them on the laptop: HoldersCheck (main's
known reds only), BuybackCheck, CallCheck, DeskCheck, AshbourneMendsCheck, BankCheck (below).
