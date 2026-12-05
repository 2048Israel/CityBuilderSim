# DK1 - the share desk's room when its book is full

The row (QUEUE.md, from HN1's dry run, `docs/queue/HN1-notes.md` 5a): a full
desk's room, BOOK_LIMIT times equity less the book at fair, is a difference of
two equal money sums; under the arithmetic's resolution of those sums it should
read as none, so that a full desk takes no dust lot whose fill sets a book's last
price. The measure: DenominationCheck's decade, held to 1e-9, on HN1's path and
on main's.

## 1. What was found

**The row's own mend was already on main.** RS1 (0.9.2xx, 2026-11-22) built
`Exchange.resolvedRoom()` - the position and book rooms resolved in money at
`MoneyAudit.tolerance(0, larger sum)` - and its fixture, ExchangeCheck
"RS1-3. a full desk cannot print a dust price (DK1's class)". It left the row
on the queue. So the brief's account could not be caused on main as written;
DK1 was built to what main still did, and to what HN1's path showed RS1's
resolution does not do.

**On main (0.9.257), the class through the capital carry.** A probe (an
instrumented copy of `Exchange` first on the classpath; the tree untouched)
logged every desk fill in DenominationCheck and in the default LongPlaytest:
- DenominationCheck: 22,209 desk buys, 2 bound by a desk limit (position, not
  dust). The twins' desk fills agree in all 319 month-company-side groups.
- LongPlaytest: 38,840 desk buys, 110 bound by a desk limit (book 105, carry 3,
  position 2). **One dust lot sized by the desk's own limit: m1912, Real
  Estate, 4.7209653710886910e-8 shares at 0.6377, $3.01e-8** (the tolerance at
  the bank's equity, 14,903,090.87, is 1.19e-7). It was bound by the capital
  carry: `spareOnLeverage` was 1.8626e-9, one step of a double
  (equity 14903090.866875680 against the leverage target's 14903090.866875678).
  It moved Real Estate's last price from 0.58332 to 0.63765, the month's close.
  The same month's Retail lot was the same residue, $1.81e-7: the carry divides
  the spare by a per-share charge, at a bid on the mark only the leverage
  target's part of the price, about sixteen times, so the lot's money passed the
  tolerance although the spare did not.
- The excess over the caps (`deskExcess`): no residue in either run.
- The other dust lots of both runs were counterparties' crumbs (households and
  tax emigrants selling holdings of 1.2e-9 to 3e-9 shares whole), not the desk's
  room: section 6.

**On HN1's path (HN1's merge, f17ff2141), RS1's resolution does not hold the
twins.** A scratch worktree there, DenominationCheck with the probe:
- Unpatched: the 8 "a decade on" lines red, 3.53e-8 to 1.28e-6 apart, as HN1
  found. The twins first take different dust lots at **m176**, not m179: both
  desks buy Real Estate, the plain 1.521e-9 shares for $7.2e-12 (the book's
  cap 1438.76653697018 less the book at fair: 7.28e-12, 32 steps of the cap),
  the reformed 1.189e-9 for $5.6e-14 (also 32 steps). m179 is where they buy
  different companies: the plain desk 1.05934e-9 shares of Retail for
  $4.23e-11 (room 4.27e-11 at a cap of 1580.36), the reformed 6.318e-9 of Real
  Estate.
- With RS1's resolution ported: still 8 red, and further apart, 5.76e-7 to
  1.55e-4. The reformed twin's room at m178 was 2.29e-13, 129 steps of the cap,
  against a resolution of 1.14e-13 (64 steps); the leftovers ran to 126-158
  steps of the cap. RS1's own run of this check was green on 11-22's path, where
  the desk was not full at the dust.

**The cause.** `MoneyAudit.tolerance(0, x)` is, under its cent (2.6e-4, so for
sums under 2.6e8), 64 steps of a double at `x` (`ULP_STEPS`, measured as "the
most an identity ... missed by, in steps of the figures it is made of"). RS1
took `x` as the cap. But the cap is BOOK_LIMIT times the bank's equity, and
`Bank.equity()` is `totalAssets() - totalLiabilities()`: it carries their
rounding, at their size - on HN1's path a balance sheet 25 times the equity
(m186: 74,973 against about 2,950). So the room's resolution is at the size of
the balance sheet the cap is made of.

## 2. What changed and why

All in `Exchange` (Bank, LE1's lane, untouched; its public `spareCapital()`
and `totalAssets()` are read):
- `resolvedRoom(cap, held, madeOf)`: the room resolved at the tolerance at the
  largest of the cap, the holding and `madeOf`, the size of what the cap is made
  of. `deskLimits()` passes POSITION_LIMIT and BOOK_LIMIT times `bankMadeOf()`.
- `bankMadeOf()`: the larger of the bank's total assets and its equity.
- `resolvedSpare(inventory)`: `Bank.spareCapital()` (the lesser of the spare
  on the weighted book and on the leverage target), none when it is a residue
  under the tolerance at the larger of `bankMadeOf()` and `targetEquity()`.
  The capital carry in `deskLimits()` is none when the resolved spare is, and
  RS1's own-share buyback reads the same helper (it read the same spare).
- `deskExcess()`: the book and the position over their caps through
  `resolvedRoom()` read the other way (holding less cap), so a book at its caps
  to the last digit has no excess to offer.

No saved field, no format bump (nothing an old save carries reads differently).
Money and shares move only by fills, and the mend only declines fills of a
residue, so every conservation law holds as it did.

## 3. The checks

ExchangeCheck, three new sections, each at two money scales, each with a
positive control that a real room still trades at the seller's price:
- **DK1-1** a bank whose spare capital is a residue (its capital rule alone
  would carry 0.33 shares; stable cash, the float and both caps more): the desk
  takes nothing at a dust price, holds none, and `deskCanBuy` reads none.
- **DK1-2** a book over both its caps by a residue (pro rata 4.6e-4 shares): no
  excess in either company; a real holding over the caps is excess.
- **DK1-3** a leveraged bank (lent five times its capital, a balance sheet ten
  times the cap), equity 1e6 and 1e8 (under and over the tolerance's cent), the
  book's room 150 steps of the cap: past RS1's resolution at the cap, inside
  the balance sheet's; stable cash and capital asserted to carry more, so the
  book's cap binds.

With main's `Exchange` first on the classpath: 12 FAIL, every one a DK1 line,
every premise and control green. On the branch: all green (`target/dk1/
exch-main2.txt`, `exch-branch4.txt`).

**DenominationCheck's decade on HN1's path** with DK1's resolution ported
(exact: the old Bank has `totalAssets()`): **0 FAIL against 8**; the decade's
nine lines 0 to 1e-13 apart (the shops' till 1e-13, the rest 1e-15 to 3e-15).
The m176-180 fills are gone in both twins (at m186 the resolution 4.66e-10
against leftovers of 2.9e-11). No fill in m120-217 has money under the
tolerance; paired one to one, the twins' desk fills agree in month, company and
quantity to seven figures, the reformed money exactly 1/100 of the plain's.
The 38 fills under 1e-7 shares there are households' small sales of Freight
with the desk's room at $532 and $738: real room, untouched.
Kept in `C:/Users/Jerus/AppData/Local/Temp/dk1-hn1-probe/` (run-probe,
run-patch, run-patch2, run-patch2probe; p2-pairs.txt).

**The default trace moves, from m1912.** The default LongPlaytest run twice
with `-Dplaytest.trace`, the same classes but `Exchange` (main's first on the
classpath against the branch's), each stopped by its own PID once its city
ended: all eight CSVs agree to the digit through m1911 and part at m1912 (the
bank's stance and savings, the bonds' faces, the month's cash and rate), the
month of the carry's one-step lot; build, house, labour and population from
m1913-1914. So the wider resolution moved nothing before the one residue the
probe found, and an 80 is owed on the final model. Both cities' audits held
every month (0 FAIL), and each has LongPlaytest's one finding, CL7's industry
distance at m2400 (48.36 km against 43.36 on main, 45.83 against 42.10 here).
Kept in `target/dk1/trace-main/`, `trace-branch/`; `target/dk1/tracecmp.py`.

**The 80: PASS** (12-05, on the orchestrator's go, after HF1 yielded the box).
`tools/ensemble/ensemble.sh DK1` on the gate box, commit f9dc3060b (DK1 on
58fc408b7, 0.9.280 with GCL1), 8 at once, 80 of 80 runs in 28.3 min, scored
here against `docs/ensemble/0.9.276.md` (the newest; every merge since
0.9.276 has a byte-identical trace). Hard criteria 10/10: M1 0 months and F1
0/16 in all five policies. 22/25 criteria (one VACUOUS, ZERO_HOT H2; one
RETIRED, ZERO_HOT H1). The three information FAILs, AUTO2 A2 (18 months against the
baseline's 19) and A3 (deflation spell 0 against 1) and SHOCK K2 (3.08%
against 3.05%), fail in the baseline alike; the one changed verdict is HIGH R2,
FAIL to PASS (unemployment over the twin .62 points against .40). The people
are level, nothing to read as a lag: AUTO2's final population median 5,244,328
against 5,207,562 (1.007x), T1 16/16 at m758 as the baseline, ZERO_SLACK
1.04x, SHOCK .99x, ZERO_HOT and HIGH equal. Its `baseline.md` is
`docs/ensemble/DK1.md`, the version as `0.9.282`.

**The pick and DenominationCheck, on the laptop** (the box was gating MSB1,
LQ2 and UX14; `./batch-check.sh --pick DenominationCheck` on the final model,
before the merges of MSB1 and UX14, neither of which touches the model):
31 harnesses, 28 passed, **known red only**: DenominationCheck (HCT1's housing
clearing), KeptCheck (the six native-paper lines, HT1-H2's) and LongPlaytest
(CL7's industry distance at m2400). No NEW line. CentralBankCheck, the bank's
checks (BankCheck, BankRulesCheck, BankFailureCheck, YoungBankCheck,
CreditCrunchCheck, MortgageCheck), the market's (ExchangeCheck, MarketCheck,
OrderBookCheck, ShortSellingCheck, EquityCheck, FundCheck, FundLedgerCheck,
CapitalGainsCheck, DebtExchangeCheck, WorldMarketCheck) and the saves'
(SaveFileCheck, SaveSlotCheck, ReadPathCheck) green.

**DenominationCheck's decade on main's path**: the branch's 19 red lines are
byte-identical to 0.9.257's main (the probe's own run, the same model but for
DK1): no desk-limit dust lot in that fixture, so DK1 moves nothing there. Its
reds part in HCT1's housing clearing (known-reds.txt's HCT1 rows); the decade
is now 1.4e-9 to 9.7e-9 apart on today's path, `gate.txt`'s 1.4e-7 to 9.5e-6
being an older main's.
Again on 0.9.270 (HCT1's served order merged, 12-03, on the laptop): DK1's
tree is red on HCT2's eight decade lines only (output .0488 apart, the price
level .0129, the bank .00731), and the same run with main's `Exchange`
compiled first on the classpath prints byte for byte the same log. So DK1
moves nothing in that fixture, and HCT2's residual is not the desk's dust:
the class DK1 resolves closed HN1's path, not main's (logs
`target/dk1/denom-270.txt`, `denom-270-main.txt`).

`./batch-check.sh --fast` on the merged tree (MSB1, UX14): green; the maps
regenerated for Exchange, ExchangeCheck and their uses.
`sh tools/pick.sh origin/main HEAD`: 23 harnesses, not ALL; review "not
needed" by its floor, the orchestrator accepting no review (12-03). Since
0.9.280 (UX21's panels) it is 24: BooksPanelCheck reads `Exchange` now, and
it is green on the merged tree (the laptop, 12-05). With the 80's baseline
committed it is 25: EnsembleCheck reads `docs/ensemble/`, green.

**The dry run** (12-05, on the orchestrator's go, the pick not ALL):
`sh tools/gate.sh DK1 --dry-run` on 5677affbf (main e379d7ed8, 0.9.281,
merged) on the gate box, run `/home/jerus/cbs/runs/cbs-gate-DK1-4tS5GpNd`:
**exit 0**, the whole suite in 3,042 s, **known red only**, 11 harnesses
(AutoBuildCheck, GroundSkipCheck, HousingDoorCheck, MonetaryCheck, OilCheck,
OrderDoorCheck, PlanCheck, PowerPlanCheck, RailDrawCheck, RoadCheck,
ScaleCheck), `unnamed.txt` empty, Stale 0 firm, three timing lines soft
(SaveSlotCheck 1, MapCheck 2), the tree as it was.

## 4. The calls

- ★ **Resolved at the balance sheet's size, not the cap's.** Not a widening
  past the arithmetic's own resolution: it is that resolution, ULP_STEPS read
  as its own javadoc reads it, at the size of the figures the sums are made of.
  Real rooms are far past it: 64 steps is a part in 7e13 of the balance
  sheet (4.66e-10 on HN1's path at a balance sheet of 74,973), and the
  HN1 path's real rooms were $532 and $738. Checked against reality: a dealer's limit is in whole cents
  and whole shares; a room of a part in 1e13 of its book is no room.
- ★ **In Exchange, not Bank.** Bank is LE1's lane; `spareCapital()` and
  `totalAssets()` are public and only read. `Bank.deskCanCarry()` (its own
  screens' and checks' figure) is not resolved; the desk's bids go only
  through `Exchange.deskLimits()`, and `Exchange.deskCanBuy()` (the screens')
  goes through it.
- ★ **The excess over the caps mended too**, though neither run showed one:
  it is the same two sums read the other way, and DK1-2 causes it.
- ★ **The stable cash room left** (`Bank.stableDeskRoom()`: cash and local
  deposits less reserves and hot money). It never bound a desk fill in either
  run (0 of LongPlaytest's 110 desk-limit buys), it is Bank's, and its sums are
  deposit figures Exchange would have to rebuild. Pending DK1-A.
- ★ **The tolerance's cent is not reform-neutral.** Over its cent
  (sums above 2.6e8) `MoneyAudit.tolerance` is 1e-12 of the size, under it 64
  steps, so a reform that moves a city across it resolves a room between the two
  in one twin and not the other. The leftovers measured are some sixteen times
  under 64 steps of the balance sheet, so none was seen; noted, not mended
  (MoneyAudit is every check's).
- RS1's own-share buyback now reads `resolvedSpare()`: the same spare, now at
  the balance sheet's size.

## 5. For the manual

Not this batch's. If the Bank or Exchange page says how the desk sizes a bid:
the desk takes no lot from a limit's leftover that is only rounding - the room
under its caps, its capital to spare and its excess over the caps are each read
to the resolution of the bank's balance sheet.

## 6. Seen in passing, not queued

The counterparties' crumbs: households and tax emigrants sell holdings of 1.2e-9
to 3e-9 shares (just over `OrderBook.DUST`) whole. In LongPlaytest 10 such
lots set a last price (2 first trades at m5, 7 of the bank's own shares from
emigrants at m1381-1393, a household's sale at m1896), each at a real resting
order's price; both twins of DenominationCheck have the same ones (shares do not
rescale). Real holdings sold at real quotes, not an arithmetic residue: not
DK1's, and not a defect without a minimum lot, which is a design question.

## 7. Process

- The probe on main, the HN1-path measure and its re-measure were helpers
  (foreground), each reporting in 15 lines; their logs above.
- A first `--pick` run on the laptop was stopped by its own PIDs when the HN1
  path showed the first resolution short; the checks above are of the final
  model.
- Where DK1 stood at the laptop's restart (12-04 05:00): built, checked and
  pushed; merged up to 0.9.273 (KFS1), ExchangeCheck green on 0.9.272 and the
  fast check on 0.9.273. Waiting for "DK1 80 go" (fifth in the 80s' order); on
  it, merge origin/main, then the 80 against the newest baseline on the box.
  Then, on the go, the marker dropped and "DK1 ready" (no dry run planned:
  the pick was not ALL).
- After it: the 80 PASS on the box (12-05), merged up to 0.9.281 (NRD1),
  and the dry run on the orchestrator's go, green (section 3); then the
  marker dropped and "DK1 ready".
