# HO4 - the credit levers on Policy (2026-12-03)

Brief: `QUEUE.md`'s HO4 row and `docs/studies/spec-credit-housing.md` section 7
(HO4), with 2.2 (cards, HC1), 2.3 (owning a home, HO1) and 5 (the calls); R6-G-P's
L9 (the mortgage stress test) enters `research.json` here. Branch `batch/HO4`, cut
from main at 0.9.259 (MSB1), main merged again at 0.9.260 (UX14).

## What was built

- **`CreditRules` (new, saved).** The city's rules for lending to households, BankRules'
  shape (CBK3): an enum `Dial` appended only, a `double[]` saved by ordinal, every dial
  starting at the constant its mechanic was built on, so a city that never moves one
  plays to the bit as before. Seven dials: the card's rate cap (`Bank.CARD_RATE_CAP`) and
  minimum (`Bank.CARD_MINIMUM`); the stress test's add-on (`HomeLoan.STRESS_ADD`); GDS and
  TDS (`HomeLoan.GDS`, `HomeLoan.TDS`); the minimum down payment (`HomeLoan.MIN_DOWN`);
  the amortization (`HomeLoan.AMORTIZATION_MONTHS`). A move is logged to the decision
  log's Bank line ("Card rate cap to 30.0%").
- **The bank owns them** (`Bank.credit()`, reset with the bank), as it owns BankRules.
  `Bank.cardRate(policy, rules)` and `Bank.minimumShare(rate, minimum)` are the card's
  two readings under any rules; `cardRate(policy)` is the bank's own.
- **The card reads them per month.** `HouseholdBalance` stamps the cap and the minimum on
  each cell before it settles (as it stamps the student loan's rate), before a restrike
  and before the housing quote's card service; `Household`'s rate, minimum, minimum at a
  funding rate, settle's minimum due and the arrears line read the stamped two.
- **The home loan reads them per month.** `HomeLoan.Terms`, `tier()`, `tiers()`,
  `reachable()` and `regions()` take the rules: the stress payment at the contract rate
  plus the add-on, GDS and TDS from the rules, a step under the minimum down payment
  bought as the first allowed step (`CreditRules.firstTier()`), the amortization the
  rules'. `HomeMarket.MonthContext` copies the bank's rules once a month, so a month's
  closings, contracts, premiums and loan sums read one set. A loan already made keeps
  the amortization it was made over (`HomeContracts`). The old signatures read the
  defaults.
- **Saved:** `DataSave.creditRules`, out and in; the load restores into the bank's own
  object, which the households read. No format bump: Gson leaves a missing key null and
  `restore(null)` reads the defaults; a save one dial short reads that dial's default.
- **Policy.** `ui/CreditRulesPane` (new) under the holdings' rules on the Bank rules page,
  "LENDING TO HOUSEHOLDS · set at once", one Ladder card per dial in BankRulesPane's
  style, and two lines of what the rules make today: the card's rate and its minimum
  share, after the card's two; a first home's least down, insurance, cash at closing,
  posted and tested rate, the largest loan the tests pass in years of gross income and
  the room other debts have, after the loan's five. Every figure is
  `PolicyPreview.creditAt(game, rules)` (new, section "THE LENDING RULES (HO4)"). One line
  in `PolicyScreen` adds the pane; nothing else is redrawn (UX23 owns Policy's redraw).
- **L9 in `research.json`:** "The mortgage stress test", LAW, a Policy lever, October 2016,
  sources G-B24 to G-B26; it opens nothing (OP1: every lever is open from the founding),
  its effect text the 2016 rule (insured loans at the posted five-year rate) and the 2018
  one (uninsured at the greater of that and contract + 2), and the city's call C2 (two
  points over the contract, no floor).

## The checks

- **The month at the defaults is byte-identical.** `LongPlaytest` (2,405 months) with
  `-Dplaytest.trace` on main (621594042) and on the branch's model (8c3803f4a), on the
  laptop, one after the other: all eight trace CSVs (month, borrow, house, pop, bank,
  bonds, build, labour) the same byte for byte (`cmp`; bank's md5 97118f4c...), the
  reports the same but for the clock. L9's row moved nothing. So no ensemble (the trace
  did not move); the pick is the check.
- **`CardCheck`**, new section "HO4: the city's cap and minimum (CreditRules) set the
  card's rate, its minimum and who falls behind" (39 assertions): the cap, both branches
  of the minimum (caused: the percentage branch with the cap raised, since at the
  dial's floor only the interest branch is reachable), arrears rising with the minimum,
  and a played city whose bank's rules reach every housed cell, logged, its audits clean.
- **`HomeMarketCheck` 44** (131 assertions): (a) the defaults to the bit (`regions()`,
  `tiers()`, `Terms`); (b) the stress test; (c) GDS and TDS, each binding in its own
  fixture, the reach line found where it flips; (d) the minimum down payment; (e) the
  amortization (the contract is the annuity over the rules' months, the premium's
  surcharge past 300); (g) each rule moves its own terms and no other's; (f) a played
  market (section 26's live city) under every rule moved: the households and the pools
  conserve money every month (residuals under 1e-9), the bills billed are paid, every
  contract struck over the moved amortization; and the minimum down payment caused by
  households with nothing saved, against a control without the minimum.
- **`PolicyPreviewCheck` 11** (26 assertions): the preview's card and first home are the
  model's (`Bank.cardRate`, `HomeLoan.tier`) and each rule moves them by its step.
- **`SaveFileCheck`**: the lending rules cross the real writer and loader on a scratch
  folder, every dial moved, the file on the current format; the loaded city's households
  read the restored rules; each of these loaded into, or founded over, a city
  whose rules are moved: one dial short reads that dial's default, no key reads all the
  defaults, a new city starts at them (three labels of their own since the review).
- **Shown red by mutation** (each restored and recompiled, `git status` clean after):
  M1 the cap back to the constant in `Household` (CardCheck, 8 FAILs); M2 the minimum
  back to the constant (10); M3 `stampCredit` emptied (3); M4 the stress add-on (44, 7);
  M5 GDS (9); M6 TDS (9); M7 the first tier ignored (10); M8 the amortization in `Terms`
  and `tier()` (12); M9 `HomeMarket`'s contracts and loan sums at the default
  amortization (1, "every home loan contract ... was struck over their amortization");
  M10 the load not restoring (SaveFileCheck 1); M11 the save not writing (SaveFileCheck:
  first an NPE in the check's own fixture, mended so it FAILs cleanly, then red);
  M12 the households not wired to the bank's rules (CardCheck 3, SaveFileCheck 1);
  M13 the preview's card at the bank's own rules (PolicyPreviewCheck 1); M14 the
  preview's down at step 0 (2); M15 the preview's stress and TDS room at the constants (5).
  No FAIL fell outside an HO4 section.
- **`./batch-check.sh --fast`**: compile OK, maps regenerated, Stale 0 firm, tree 0.
  `CLAUDE.md` counts the interface's new file (102 since UX14's merge).
- **The pick:** ALL, 293 harnesses (`Bank.java`, 58 readers); review needed - money:
  Bank.java; saves: DataSave.java. The dry run runs the whole suite.
- **The named harnesses on the gate box** (commit 0b1519721): CardCheck, PolicyPreviewCheck,
  SaveFileCheck, HomeMarketCheck, PolicyOpenCheck, DiscoveryCheck, ModernRowsCheck,
  BankRulesCheck, ReadPathCheck, HouseholdCheck, CarCheck (and BuildCardCheck) green;
  ResearchCheck red on its pinned counts (102 entries, LAW 18, L 6, 36 months known, the
  study tail's order). Check reality: the file has a 103rd row by design, so the spec is
  restated, not hidden: L9 beside L8 in the tail (the order the trace was proven on), 103
  entries, LAW 19, L 7, 37 months known, L9 in the post-1995 rows, its October 2016 date and
  its work (6,044) typed. Rerun here (the box went to UX24's dry run): green.

## The calls (★, each with its recommendation taken)

1. **Who owns the rules: the bank**, saved beside BankRules. Recommended: the levers are
   the bank's lending rules, read by the households' month and the home market.
2. **Set at once, no staging**, on Policy's Bank rules page in today's style: they move
   new lending only, as BankRules' do.
3. **The ranges:** the cap 6-60% (Canada's criminal rate was 60% to 2024, 35% since
   January 2025); the minimum 1-5% (Quebec's 5%); the stress add-on 0-5 points; GDS
   25-50%; TDS 30-60%; the minimum down 5-20% in the tiers' 5-point steps (insured under
   20%); the amortization 15-40 years (Canada allowed 40 from 2006 to 2008).
4. **A loan already made keeps its amortization**; a renewal keeps its months left.
5. **The rules are copied once a month** for the home market (`HomeMarket.month()` strikes
   one copy at its start; its intake, its MonthContext, every closing, contract and short
   sale read it), so a month reads one set whatever the player moves mid-month.
6. **L9 opens nothing, its default two points from the founding** (C2), so the month at
   the defaults stays byte-identical. A city before 2016 with no stress test would be an
   L8-style market rule and would move the trace: not this batch's, and not queued.

## LP1's retention lever - LP1's, not this batch's

The study's HO4 row lists "the retention rule (LP1's)" (C6: the player sets it on
Policy, 0 to 100%, 5% by default). There is no loan sale to retain against until LP1
builds its packages, so the lever is LP1's: a `CreditRules` dial appended after
AMORTIZATION (the saved order allows it with no format bump) and its card on this pane.
It is the ship file's queued row LP1-R, a line LP1 adds.

## For the manual (not this batch's to publish)

Policy, Bank rules page, "Lending to households". The city sets the rules its bank lends
to households by, each at once, each for new lending only:
- **Card rate cap** - the most a card may charge a year, however deep its holder's debt
  (35% by default, Canada's criminal rate since January 2025).
- **Card minimum payment** - the least a holder pays a month as a share of the balance,
  or the month's interest and 1% if that is more (3% by default). A higher minimum
  clears debt faster and puts more holders behind.
- **Mortgage stress test** - the points over the contract rate at which a buyer must
  still pass GDS and TDS (2 by default).
- **GDS and TDS** - the most of gross income the stressed payment and the home's tax,
  heat and half a condominium fee may take (39%), and with other debts added (44%).
- **Minimum down payment** - the least a buyer puts down (5%); under 20% the city
  insures the loan and adds the premium to it.
- **Amortization** - the years a new loan is repaid over (30 by default); loans already made keep
  theirs.
Under the card's two and the loan's five, a line says what they make today: the card's
rate and its minimum, and a first home's least down, cash at closing, tested rate and
the largest loan the tests pass in years of income. Research: L9, the mortgage stress
test (2016), a Policy lever open from the founding.

## The slices and what the review changed

- CardCheck, PolicyPreviewCheck and SaveFileCheck sections by a slice; HomeMarketCheck 44
  by a slice. My review kept every assertion and changed fixtures only where the
  condition was not caused: the card's poor fixture had nothing spare, so a minimum
  could not put it behind (a new fixture with spare income); the percentage branch is
  unreachable at the minimum's floor (caused with the cap raised instead); SaveFileCheck
  moves a dial whose 40% point is its default to its 60% point; 44f needed cities with
  thin savings, with a no-minimum control, for the minimum down payment to bind.
- The mutation runs (a slice) found M11 crashing the check rather than failing it: the
  round trip now returns false when the file lacks the rules. I added the assertion that
  a loaded city's households read the restored rules (M12 is red on it).

## The stranger's review (REV-HO4) and its mends

SHIP on e651e35d1, no P1. It confirmed byte-identity at the defaults (every dial starts at
its constant, in the old order of operations), each cell stamped right before it is read
with interest and the minimum struck once, nobody closing under the minimum down payment,
no dial range giving a zero divisor or a NaN, `restore()` writing into the bank's own final
object the households hold (no bump), ResearchCheck restated and not widened, and the pane
reading `PolicyPreview` through `Kept`. Its three mends, none moving the month at the
defaults:

1. **The stress test's line on Policy** (`CreditRules.Dial.STRESS_ADD`) said "2 points,
   insured loans from October 2016". Now it says what L9 says: insured buyers tested at
   the posted five-year rate from October 2016, uninsured ones at the greater of it and the
   contract rate plus 2 points from January 2018 (a 5.25% floor since June 2021); the
   city's test is the contract rate plus the add-on, with no floor.
2. **The short sale read the live rules** (`HomeMarket.soldShort`, the amortization of what
   a spare home's sale leaves owed). `HomeMarket.month()` now strikes one copy of the
   rules at its start (`monthRules`), its MonthContext takes that copy, and `settle`,
   `sellLot` and `soldShort` carry the rules they are given: a MonthContext's where one
   is, the month's copy at the intake and at a destruction (the bank's own before the
   first month; `restore()` clears it). Call 5 holds by the copy now, not by the
   threads' timing.
3. **SaveFileCheck's no-key and new-city labels were not caused**: both ran on a city
   whose rules were the defaults already. Now the one-short, no-key and new-city cases
   each start from the round trip's city with every rule moved again (`movedTo`, its
   precondition asserted), each under a label of its own, households included. The
   defaults are guarded twice: a new city and a load start from a fresh bank
   (`Game.forgetTheCity()` copies a blank Game's), whose rules `Bank.reset()` resets
   again, and `restore()` resets what it does not read. So the first mutations (skip
   `Bank.reset()`'s rules; skip `restore()` on no key; `restore()` without its reset)
   left all three green. Shown red with the rules shared across cities (`Bank.credit`
   made static) as well: plus `Bank.reset()` skipping them, the new city FAILs; plus a
   load skipping `restore()` on no key, the no-key case FAILs too; plus `restore()`
   keeping what it does not read, the one-short case FAILs too. Restored and recompiled,
   `git status` clean of them after.

**Queued at its word, UC1: a binding card cap rations credit** (brief `docs/queue/UC1.md`).
With the cap under the bank's own price for a borrower (the dial goes to 6%),
`Bank.cardAccess` and `Household.cardAccess` still lend to everyone. Real lenders stop
lending to the riskier borrowers they cannot price: Rigbi (2013, *REStat*), Benmelech and
Moskowitz (2010, *Journal of Finance*), Cuesta and Sepulveda (Chile's 2013 cap).


## The dry run

`sh tools/gate.sh HO4 --dry-run` on the gate box at 47c97dcfd (main 0.9.261 merged), from
05:00 to 09:47: the suite finished in 2,814 s with exit 3, known reds only
(DenominationCheck, GroundSkipCheck, HoldersCheck, HousingDoorCheck, KeptCheck,
LongPlaytest, MonetaryCheck, OrderDoorCheck: main's, by the record); gate exit 0. The
run is `/home/jerus/cbs/runs/cbs-gate-HO4-d8U9hvwS`, on the ship file's first line.

## Left for Jerus

Nothing blocks. The ranges in call 3 are his to widen or narrow.
