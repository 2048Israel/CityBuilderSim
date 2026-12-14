# GM1 - gold's money: M0 never under zero, and the mint in the equity identity (2026-12-13)

The brief: QUEUE.md's GM1 row, the first two findings of `docs/queue/FB14-notes.md`
section 5 (section 8 says how REV-FB14 found them). The third (a vault's dollars
backing the gold) and the fourth (Finances' "spent defending the currency") are not
this batch's and are untouched.

## 0. In short

- **The brief's red city is gone on main.** The three presets founded with the box
  never take M0 under nothing in 480 months now (section 1). The cause the brief
  named is still there, so a city of its own was found that reaches it.
- **The cause.** A treasury payment to the central bank (its overdraft repaid, the
  overdraft's interest, a coupon or principal on paper it holds, a buyback) retired
  in full even when the gold's sales had already taken home most of what the bank
  made. So M0 went under nothing.
- **The mend.** The bank takes back no more than it made (section 2).
  - The overdraft's repayment stops at the reserves; the rest stays owed.
  - Any other payment past the reserves is lent back on the overdraft (printed),
    on a journal line of its own.
  - An open-market sale fetches no more than the reserves it is paid in.
  - Every dollar sits on a line: the audit is unbroken and the bank keeps nothing.
- **The mint** is a term of `vaultInNewMoney()`. GoldMiningCheck plays a month
  under Gold with a mine, red without the term (section 3).
- **The trace** off the box, the 1900 way and today's city, is byte-identical to
  main's, so no ensemble (section 5).
- **Five ★ calls** (section 6). No saved field, no Bank.java edit, no format bump.

## 1. Checking reality first: the brief's red is gone, its cause is not

The brief's fixtures were the three presets founded with the box, red on main at
months 161 and 163 (FB14 notes, section 5). A scratch probe replayed them on main
(2fa38540e, 0.9.327) for 480 months:

| founding, box on | lowest M0 | month |
|---|---|---|
| Lean | D$0.00 | 110 |
| Standard | D$0.00 | 109 |
| Wealthy | D$0.00 | 109 |

None goes under nothing. They also stay at or above it with RES3's and CBK3's caps
reverted. The cities have changed since 0.9.163, and the gold's sales now take them
to exactly 0 at months 109-112. The cover reads Infinity there, which is honest:
nothing is owed in local money.

The cause REV-FB14 named was still in the code. `takeCoupon`, `takePrincipal`,
`chargeAdvances`, `settleRedemptions`, `repayFromTreasury` and `sellPaper` retired
uncapped (`chargeWindow` was capped by CBK3 meanwhile). So I looked for a city
that reaches it:

- **The probe's city:** a custom founding of D$156k on the box (vault D$63k), with
  no taxes for its first 60 months (the probe's dial).
- **On main**, M0 first goes under nothing in month 134 (D$-19.90k), lowest
  D$-56.59k in month 135. By then the gold's sales had drained M0 to D$0.32k
  and the city had left Gold for the float.
- **The mechanism:** the treasury repaid D$20.57k of an overdraft (D$36.73k left
  owed) whose money the gold's sales had already retired, and paid its interest
  besides.
- **The cover read Infinity** at that M0 of D$-19.90k: the dishonest cover the
  brief names. With M0 at nothing or above, Infinity means only that nothing is
  owed in local money.
- **A 240-month holiday** gives month 156, lowest D$-59.82k.
- **Off the box**, the presets never reach it (FB14 measured their lowest at
  D$2.07k in 240 months).

**Off the box, in the suite.** CentralBankCheck 6 reaches the same fault with its
set cash:

- the city owes D$49,088k, and the bank has made D$48,901k (M0);
- the month's interest retires D$123k more, remitted only at the month's close;
- the repayment took M0 to D$-65.16k on main.

## 2. The mend (CentralBank.java, Game.java)

**The law.** CentralBank's sub-banner `NO MORE THAN IT MADE (GM1)` under
`THE TREASURY`: a central bank takes back only its own money.

- `takable(x)` is the part of a payment the reserves can pay.
- `takeFromTreasury(x)` takes that part in money. It lends the rest back on the
  treasury's overdraft (`advancesToTreasury`, `advancedToTreasury`,
  `printedLifetime`, issued) and retires the whole payment. The bank is paid in
  full, and M0 moves by exactly the money made less the money retired.
  - `chargeAdvances`, `takeCoupon`, `takePrincipal` and `settleRedemptions` all go
    through it, and return what the bank took in money.
- `repayFromTreasury` pays no more than the reserves; the rest stays owed (RES3's
  rule for the bank's own window).
- `saleRoom()` is the reserves. Once `Game.holdingsPlan()` has priced a sale's
  pieces, it checks their summed price against the reserves. If the price passes
  them, it cuts every piece's face and price by the same share, a billionth
  under (a piece's price is its face's share of its market value). A sale within
  the reserves is main's to the bit, with no second pricing pass.
  `sellPaper`'s only caller is the month's plan (Game.java, the holdings step).
  - A first version priced the pieces again before the plan did, a second
    pricing pass in every sale month. The cap now reads the plan's own prices.

**Game.java's side.**

- The four callers hand back the part the bank lent: `centralBankLentBack(x)` puts
  it in the treasury's cash on the journal line "Advanced by the central bank to
  pay it (printed)".
  - the redemptions at the top of the month;
  - `payDomesticCoupon`, `payDomesticPrincipal` and `settleTreasury`'s interest.
- The treasury pays the whole payment on its own line, so its cash moves by
  exactly the bank's lines to it (GoldStandardCheck 16 asserts it).

**Every other `retire(`** in CentralBank was already bounded:

- `repayFromBank` by RES3;
- `chargeWindow` by CBK3 (the refinanced part is issued first);
- `settleGoldRedeemed` by FB14.

**The red city after the mend** (the same probe):

- lowest M0 is D$0.00;
- no month breaks the audit, the bank keeps nothing, and M0's move is the money
  made less retired every month;
- the overdraft carries what the bank could not take (the run's largest overdraft
  is D$605k on both trees), and the run ends on the float on both.
- The months in which a payment asked more than the reserves: 24 on main, 89
  mended. The runs part at the first of them.

## 3. The mint (CentralBank.vaultInNewMoney)

`vaultInNewMoney()` is now `dollarsBoughtLifetime + goldMintedLifetime -
goldRedeemedLifetime`. `goldMintedLifetime` was already saved, reset and
redenominated, so it needs no saved field.

GoldMiningCheck 5 now asserts that the bank keeps nothing after the mint paid
(`CurrencyRegimeCheck.kept`), and that the term is the mint's lifetime payments.
Section 7 counts the months that keep nothing: all 24.

## 4. Checks

- **GoldStandardCheck 16 (new, unit, no city).** A bank that made D$100k for the
  overdraft and D$100k for paper, with the gold's sales having retired nine tenths.
  - It runs five payments: the repayment, the interest, a coupon, the principal,
    and a buyback settled at the top.
  - For each, on that bank and on a deep one, it asserts:
    - M0 is not under nothing;
    - the bank took back the reserves, and no more;
    - the rest is lent back, or still owed;
    - M0 moved by issued less retired;
    - the treasury's cash moved by the bank's lines;
    - the bank kept nothing after the close.
  - `saleRoom()` is the reserves, and nothing once they are gone.
- **CentralBankCheck 15b (new, no month played).** It plans a sale with the dial
  at 0 and takes the reserves to a fifth of its price. It asserts the cut sale's
  price is within `saleRoom()` and its face below what the dial asked.
- **CentralBankCheck 6, restated** (check reality, section 1): "repaid in full, or
  to the last of the money it made, the rest still owed", and "...M0 is not under
  nothing".
- **GoldMiningCheck 5 and 7**, section 3.
- **Red before, by mutation, on the box.** The new methods do not compile on main,
  so red-before is shown by mutation:
  - **A:** `takable` uncapped and the plan's first cap off. GoldStandardCheck 16
    is red on 20 lines (M0 D$-80k, D$-10k). CentralBankCheck is red on 4:
    section 6's M0 line, and 15b's three (a sale of 0.007091 against a room of
    0.001418, M0 -0.005840 in its month, which 15b then played).
  - **B:** the mint's term dropped. GoldMiningCheck 5 is red (kept D$-24.21k
    after the mint's month), and 7 too (0 of 24). CurrencyRegimeCheck stays green
    under it: the gap the brief named.
  - **C:** the cap as it ships (after the plan's pricing) off. CentralBankCheck
    15b's two lines are red (0.007091 of 0.001418).
- **Green on the box, on the merge with main 0.9.328 (df5f1e0da):**
  GoldStandardCheck, GoldMiningCheck, CentralBankCheck, AshbourneMendsCheck,
  AutoBuildCheck, BankRulesCheck, CentralBankCostCheck, CurrencyCheck,
  CurrencyRegimeCheck, GovernmentViewCheck, HoldersCheck, SaveFileCheck and
  TreasuryCheck: the harnesses that call a changed method. `--fast` is green.
- **The pick is ALL** (Game.java), so the gate runs the whole suite.

## 5. The trace

The default playtest ran traced (`-Dplaytest.trace`, the Earth and world files
named), off the box, both ways: the 1900 way (the default) and today's city
(`-Dplaytest.founded=today`).

- **The two trees:** main's classes (06b7a4ac1, 0.9.328) against this branch on
  its merge with that main (df5f1e0da, the cap as it ships).
- **The eight trace files are byte-identical**, both ways (`t-month.csv` md5
  4b535880... the 1900 way, ce4e5854... today's).
- **The reports** differ in run-time lines and in one residual in the press
  audit:
  - the run's seconds, the clock stamps, the layout window's seconds, and the
    month's cost;
  - the press audit's households' residual, 1.236e-12 on main and 4.988e-12
    here (both OK). That audit plays a city of its own, not the traced one: a
    founding city on set cash (`MoneyFixtures.causedMonths`). At its third press
    ("the dial put back") the bank sells paper priced D$839.82k on reserves of
    D$804.25k: it bought the paper for D$801.72k, and the paper rose while held.
    On main that sale took M0 to D$-35.56k. Here it stops at the reserves, and
    the next coupon (D$0.41k) is lent back. An instrumented scratch run showed
    exactly those two caps binding there and no other; the fixture's 64 lines
    are OK, and neither report has a FAIL.
- **The month's cost on the laptop** (16.69 against 17.53 yardsticks the 1900
  way, 14.65 against 15.01 today's) is the laptop's load: four playtests and
  other batches ran at once, and the traced city's month runs main's arithmetic
  to the bit. The gate measures it on the box.

**No ensemble** (contract, section 4): the trace has not moved beyond runtime.

## 6. Calls taken

- **★1 A payment past the reserves is lent back on the treasury's overdraft**
  (Recommended, taken).
  - Reality: a treasury short of its central bank's money carries the rest on its
    overdraft, as the Bank of England's Ways and Means advances do. Maturing
    holdings roll, as the Fed's add-ons at auction do.
  - The bank is paid in full, the debt is visible as advances, and the treasury's
    cash moves on a line.
  - The alternatives:
    - book it as the bank's equity spent, as FB14's `dollarsSold` does. That
      forgives the treasury a debt;
    - leave it in arrears, which would put a central bank's claim among the
      builders' and the shops'.
- **★2 The overdraft's repayment stops at the reserves**, the rest still owed
  (Recommended, taken). This is RES3's rule for the bank's window, and the
  repayment's natural cap: a treasury cannot pay back money that no longer exists.
  Lending it back to repay itself would be a no-op on the overdraft.
- **★3 The sale's cap lives in `Game.holdingsPlan()`, beyond the brief's file
  list** (Recommended, taken).
  - The plan sizes the face before the paper's ledger and the bank are moved.
  - A cap inside `CentralBank.sellPaper` would leave the ledger selling the plan's
    face for less money.
  - Reality: an open-market sale is paid in reserves, so it drains no more than
    exist.
  - Game.java's other edits are the four callers' lend-back.
- **★4 The played red city stays out of the suite** (Recommended, taken).
  - It costs about 30 s of a 480-month city against the suite's 60-minute budget.
  - The unit fixtures above and section 6's set cash stand in, red by mutation.
  - The probe's run is recorded here (section 1).
- **★5 CentralBankCheck 15b plays no month** (Recommended, taken). This keeps the
  suite's seconds where they were (the budget, 2026-12-11). Its month was red under
  mutation A too, but the plan's two lines already are.
- **No saved field.** Every figure the mend moves (advances, printed, the mint's
  lifetime) was already saved. `SAVE_FORMAT` stands.
- **Bank.java untouched** (SCH1, BNK1).

## 7. REV-GM1 and the mends (on aa38ee35f, 2026-12-13)

The review (gpt-6.3-astra, money) asked for five mends and one note. Each mend is
red before by mutation.

1. **P1: M0 could still go under nothing by rounding.** With 0.09 of reserves
   under a payment of 0.45, issuing the lent 0.36 and retiring the 0.45 left
   (0.09 + 0.36) - 0.45 = -2^-54, which the cover reads as covered.
   - `takeFromTreasury` now debits the reserves by exactly what was paid. The
     month's and the lifetime's issue and retirement still count gross.
   - Where the reserves cover the payment, this is `retire(x)` to the bit.
   - GoldStandardCheck 16 runs the four payments of 0.45 on reserves of 0.09:
     M0 is 0 to the bit. Mutated back to issue-then-retire, all four are red at
     -5.551e-17.
2. **P1: CentralBankCheck 6 accepted any debt once M0 closed at nothing**, a
   forgiven balance included, and later window flows move M0 too.
   - `CentralBank.getRepaymentMet()` is a new month figure: the reserves the
     month's repayment met. It is reset with the month's flows, rescaled at a
     reform, and not saved (only the month that makes it reads it).
   - The fixture now asserts that the repayment took exactly those reserves, and
     that the remainder is, to the cent, what was owed and advanced less the
     repayment, more than a cent.
   - Mutated to forgive the balance (the money taken still capped), it is red:
     the remainder 0.000000 against 65.159548, and "a debt, not a balance
     forgiven". So are the audit's lines in the played sections. The old
     assertion stayed green under this mutation.
3. **P2: GoldStandardCheck 16 computed the treasury's cash from the bank's return
   value.** That line now says what it checks (the bank's word against its own
   lines).
   - CentralBankCheck 15b drives a coupon of three times the reserves through
     `Game.payDomesticCoupon`. It checks the treasury's own cash (the coupon less
     what the bank lent back) and the journal's line,
     `Game.CENTRAL_BANK_LENT_BACK`.
   - With `centralBankLentBack` emptied, it is red: the cash moved -0.002127
     against -0.000709, and the journal holds no advance.
4. **P2: the cut sale's face was scaled apart from its pieces.**
   `Game.cutSaleToRoom()` cuts the pieces and sums face, price, unearned discount
   and weight from them in one pass.
   - GoldStandardCheck 16 runs the review's case (par 0.75 and 1.25 to a room of
     1). Mutated to scale the total, it is red: 0.999999999 against the pieces'
     0.9999999990000001.
   - CentralBankCheck 15b asserts that the booked face is its pieces' own.
5. **P2: the next press was quoted on today's reserves.** A pending gold
   retirement could leave none by the sale, so the Policy screen promised the
   commercial bank paper that was never sold.
   - `saleRoom()` is now the reserves less what the top of the next month takes
     back before the holdings step: the gold the mint paid out
     (`settleGoldRedeemed`, L15254) and a buyback of the paper the bank holds
     (`settleRedemptions`, L15247).
   - In the month both are settled by the sale, so the month's sale is unchanged.
     Between months the quote is what will be sold. No screen change.
   - CentralBankCheck 15b: a pending retirement of half the reserves cuts the
     quote to the other half, and the plan once it is retired is that quote.
   - Mutated to quote on the reserves alone, it is red: 0.001418 against
     0.000709.
   - ★ The pending buyback is included beyond the review's gold: it is retired at
     the same top, before the same sale.
6. **Note: a save keeps its M0 as saved.** `CentralBank.restore()` keeps a save's
   reserves and overdraft as they are, an M0 already under nothing included (a
   city saved before GM1 that went under).
   - No format change is needed. From the load on, `takable()` takes nothing from
     a negative M0 and lends every payment back, and `saleRoom()` is 0. So M0
     goes no further under, and climbs back as the bank makes money.
   - Until the launch, saves need no guard anyway.

The trace after the mends (bc7b3be99, the 1900 way, against main
06b7a4ac1): all eight CSVs byte-identical. The report matches delta 1's line
for line. Its one moved figure is the third press's residual in the press
probe, 4.988e-12 against main's 1.236e-12, which section 5 explains (the
cap binding in the probe's city). Still no ensemble.

## 8. REV-GM1 delta 2: the quote's room, mended again (on 8a7779f87)

The review confirmed mends 1-4 and asked again on 5. Two cases broke it:

- **The order.** `saleRoom()` took the gold off before the buyback, while the
  month settles the buyback first (L15247, then L15254). With reserves of 1,
  0.7 of gold and 0.3 of buyback due, the quote left 2^-54, and the
  settlement leaves exactly nothing.
- **The flows in between.** `settleTreasury()` charges the advances' interest
  and takes the treasury's repayment out of the reserves before the holdings
  step. With 10 in reserves, 10 owed and 10 in cash, the quote promised a sale
  and nothing sold.

The mend is one source:

- **`CentralBank.saleRoom()`** is the bank's part, in the month's order and
  arithmetic: the buyback first, then the gold, each the settlement's own
  `r - min(due, r)`.
- **`Game.pressRoom()`** is the one figure the quote and the sale both read
  (`holdingsPlan()`).
  - Until `settleTreasury()` has run (the new month phase `treasuryAhead`,
    not saved, since a save is between months), it also takes off the
    advances' interest at the dial's ceiling (`DebtManager.MAX_POLICY_RATE`)
    and everything the treasury owes.
  - The ceiling is used because the month sets its rate after the screen reads
    it: the autopilot, the regimes, the dial followed.
  - What the month adds before the press is left out: the remittance, the
    vault's dollars at the edge or the floor, an advance, the purchases at
    issue. Their size is the month's to find, and leaving them out keeps the
    quote a floor.
  - At the press the treasury is settled, and it is the reserves, as before.
    The month's sale is unchanged, to the bit.
- ★ **The quote is a floor, and the screen says so** (replaced in delta 3,
  section 9: the room is a floor, the face it buys is not). When the room cuts the
  next press's sale, the Policy screen's holdings line (and the dials' card,
  which shares it) adds `PolicyScreen.ROOM_CUT_WORDS`: "(at least that: the
  month's repayments to the central bank come first, and it sells the reserves
  they leave)". An exact figure would mean running the month (the
  auto-builder, the fund's transfer, the rate the month sets, the purchases at
  issue). `HoldingsPlan.roomCut()` says when the room cut it.

The checks, comparing the quote with the booked sale:

- GoldStandardCheck 16 (`theRoomInTheMonthsOrder`): the first case, on a bare
  bank. The room quoted is the reserves the settlement leaves, to the bit, and
  nothing. Mutated back to the gold first, both lines are red at 5.551e-17
  against 0.
- CentralBankCheck 15b plays the second case, its one played month: the
  treasury owes all the reserves and more and holds the cash. The quote is no
  sale, and the month books no less. It is played before the coupon fixture,
  which books the bank's income outside a month, where no month's profit sees
  it (played after it, the month's "keeps nothing" broke at 0.0021). With the
  quote blind to the treasury's part, both lines are red: the quote 0.001418
  against 0, and the month booked 0.
- Every month CentralBankCheck plays (`play()`, all its sections) holds the
  quote taken between months against the month (`pressAudit()`). The room the
  quote read is no more than the press met (`Game.getPressRoomMet()`, a
  check's figure, not saved), and a quoted sale is no more than the month
  booked. 120 months: 112 with room quoted, 10 quoting a sale, none over.
  With the treasury's part mutated away, both are red: section 6's overdraft
  city quoted a room of 48,900.72 at m82 where the press met 0, and a quoted
  sale passed the booked one. The extra per-month quote leaves every other
  figure in the log unchanged.
- Green on the box: GoldStandardCheck and CentralBankCheck after the
  reorder. The first run on this mend was also green for GoldMiningCheck,
  AshbourneMendsCheck, AutoBuildCheck, BankRulesCheck, CentralBankCostCheck,
  CurrencyCheck, CurrencyRegimeCheck, GovernmentViewCheck, HoldersCheck,
  SaveFileCheck, TreasuryCheck, CentralBankPaceCheck and PolicyCheck.

The trace after this mend (the 1900 way, against main 06b7a4ac1): all eight
CSVs byte-identical, and the report is delta 2's line for line. At the press
the room is the reserves, as before. Still no ensemble.

## 9. REV-GM1 delta 3: an estimate, not a promise (on 9f720e2b8)

The review asked for one P1 and two more:

1. **P1: "at least that" was a promise the press breaks.** The month restrikes
   the curve (L15308) before the press prices the paper. With a room of 10 and
   11 of face offered at par, the quote is about 10 of face. At 1.10 a unit
   the same room buys 9.09, and at 0.90 the whole sale fetches 9.90.
   - The orchestrator's call: the simple way, an estimate with no "at least".
   - ★ The words moved into the model so a check can read the screen's own
     line: `HoldingsPlan.saleWords(face)`. Where the room cuts the sale it
     reads "about $X of paper from it at today's prices (the month's
     repayments to the central bank come first, and the price is set at the
     press)". Otherwise it is "$X of paper from it at the market", as before.
     `PolicyScreen.holdingsBankWords()` (and the dials' card through it) uses
     it, and `ROOM_CUT_WORDS` is gone.
   - The room itself is still a floor in money (`pressRoom()`, delta 2), and
     every played month still holds it to the press.
2. **The audit compared the proceeds alone, and allowed no capped quote.**
   - `pressAudit()` now holds the screen's words for every sale the room cut:
     no bound (`BOUND_WORDS`: at least, at most, no more than, up to, ...) and
     the estimate's "about". It counts the months whose booked face moved off
     the quote. The proceeds comparison is gone: a rate rise lowers them under
     any quote, so they are no promise either.
   - The summary now requires a capped quote among the played months.
   - 15b plays a capped sale across a rate cut (the dial to
     `MIN_POLICY_RATE`, the autopilot off) before the reviewer's second case.
     It asserts that the press priced the paper anew, a unit of face booked
     against quoted, and that the words claim no bound and give the estimate.
     15b's city now plays two months.
   - Green: the capped month is the reviewer's case. It quoted 0.000647 of
     face for 0.000709, and the press, its rate cut, booked 0.000633 of face
     for the same 0.000709 (1.095866 a unit of face quoted, 1.121071 booked).
     So delta 3's "at least" broke by 0.000014 of face. Over the played months:
     121 played, 113 with room quoted, 11 quoting a sale, 1 cut to the room,
     and the face booked moved off the quote in 1.
   - Red before, delta 3's words put back (mutation A): the fixture's two
     word lines, the audit at m73 ("F of paper from it at the market (at
     least that: ...)", F = 0.000641; the press booked 0.000633 for
     0.000709), and the summary.
   - Red before, the plan never saying the room cut it (mutation B): "the
     sale is cut", the capped fixture, the estimate's line, and the summary
     (0 cut to the room).
3. **`treasuryAhead` was the instance's,** so a press interrupted between the
   treasury's settlement and the sale left it false on a reused Game.
   - `Game.startBetweenMonths()` puts the phase back (and the check's figures
     with it) in `buildWorld()` and `readTheSave()`.
   - ★ `buildWorld()` already reset it: its `forgetTheCity()` puts every field
     of the city's back to its initialiser (`THE_CITYS`, all but the
     `@OutlivesTheCity` ones), `treasuryAhead = true` with them. A probe on
     the classes with the reset taken out of `startBetweenMonths()` read
     false after the interruption and true after `newGame()`. So the call
     there only states the order. The gap was the load: `loadGame(slot)` on a
     Game already playing goes through `readTheSave()` alone, and there the
     call is the reset.
   - CentralBankCheck, at its new game after a load: a press interrupted
     (`interruptPressForTest()`), then a new game, then interrupted again and
     a load on the same Game (`loadGame(7)`). Both begin with the treasury's
     settlement ahead.
   - Red before, the reset taken out of `startBetweenMonths()` (mutation A):
     the load's line alone. The new game's stays green through
     `forgetTheCity()`. With the field also tagged `@OutlivesTheCity`, out of
     that reach (mutation C), both are red.

- Green on the box (delta 4): GoldStandardCheck, CentralBankCheck,
  PolicyCheck, AshbourneMendsCheck and SaveFileCheck. Since then only
  `startBetweenMonths()`'s javadoc has changed.
- The trace after these mends (the 1900 way, against main 06b7a4ac1): all
  eight CSVs byte-identical, and the report is delta 3's in all but its
  timings. The words and the phase move no figure. Still no ensemble.

## 10. REV-GM1 delta 4: every move an estimate (on e62860a6b)

The review confirmed item 3: `treasuryAhead` resets on a founding, a load, a
quick start and a replay. It asked for two mends:

1. **The exact face of a sale that fits today broke too.** The month reprices the
   paper before the press meets the room. 9,000 of face that cost 9,863 today
   cost 10,090 at the press, and only about 8,920 sold.
   - ★ One wording for every move. `saleWords()` always reads "about $X of
     paper from it at today's prices (the month's repayments to the central
     bank come first, and the price is set at the press)".
   - ★ The purchase too, since the orchestrator asked for no exact face anywhere.
     `buyWords()` reads "gives up about $X of its paper to it at today's prices
     (the price is set at the press)" (`PRICE_WORDS`). Its face is the dial's
     step, not the room's, but the press books it on the month's curve.
   - `holdingsBankWords()` is the one line on Policy, and on the dials' card,
     that prints the plan's face, and both its branches now go through the
     record.
2. **The audit held only the capped sales' words.**
   - `pressAudit()` now holds every quoted move's words, sales and purchases,
     to no bound and to "about". It counts the sales cut today, the sales
     within the room, those of them the press cut, and the purchases.
   - The summary requires both kinds of sale among the played months.
   - 15b plays a third month. The dial's cut is taken in two halves: 3% to
     1.5% for the capped sale, then to 0 for the new month. Before the second
     month, the mint's payment (`mintGold()`) leaves room for the whole sale,
     and the gold paid out takes the room down to 0.2% over it. The quote fits
     (0.007259 of a 0.007274 room). The press met a room of 0.007282 and
     booked 0.006347 of face, against 0.006471 quoted (`cutSaleToRoom()` at
     the press).
   - Green: 122 months played, 114 with room quoted. 12 quoted a sale: 1 cut
     to the room, 11 within it, and 1 of those cut at the press. 22 quoted a
     purchase. The face booked moved off the quote in 2. The capped month,
     with half the cut: 0.000647 of face quoted and 0.000634 booked (1.095866
     a unit quoted, 1.118700 booked).
   - Red before, delta 4's words put back (mutation D: an exact face where the
     sale fits, and on a purchase). The new month's estimate line is red ("F
     of paper from it at the market" names no bound, but gives no "about"), and
     so is the summary. The audit printed 33 months: the 22 purchases ("F of
     its paper to it") and the 11 sales within the room. Delta 4's summary was
     green on these words.
   - Red before, every sale marked cut to the room (mutation E, the record's
     `roomCut` true on any sale): the summary (12 cut, 0 within it) and the new
     month's two fixtures. Delta 4's mutation B (never cut) reds the other kind.

- Green on the box (delta 5): CentralBankCheck, PolicyCheck,
  AshbourneMendsCheck and GoldStandardCheck. CentralBankCheck took 59 s with
  three of its starts held for load (44 s alone at delta 4); the new month is
  one more on 15b's small city.
- The trace after these mends (the 1900 way, against main 06b7a4ac1): all
  eight CSVs byte-identical, and the report is delta 4's once its timings and
  clock stamps are stripped. The model's month calls neither method. Still no
  ensemble.

## 11. The gate's AuctionCheck red (cbs-gate-GM1-XddK6pdO, 2026-12-13)

The whole-suite gate stopped on one new line, AuctionCheck section 9: "...from
the cash: the treasury is not overdrawn, and the central bank advanced nothing"
(`getAdvancesToTreasury() == 0`). AuctionCheck is in `AllChecks.NIGHTLY`, so an
ALL pick skips it and none of the named runs had it.

- The cause, from a probe of section 9's short sale on both trees (laptop,
  main 657ebdf45 and the branch, the probe in `target/probe/auc`):
  - Main: the town's reserves are -5.8e-13 before the month and after it, with
    no advance.
  - The branch: reserves 0, and advances of 2.57e-10 before the month and
    1.2e-12 after it (2.57e-10 repaid, 6.4e-13 lent back in the month).
  - The treasury's cash is 25,480.172903382805 on both, to the last digit. The
    central bank's share of the maturity is nothing.
  - This town's central bank holds no reserves, so its M0 is nothing. The
    rounding the months' payments to it leave is an M0 under nothing on main.
    GM1 lends it back on the overdraft, as it does every payment past the
    reserves.
- ★ **Restated, not mended** (the check-reality rule). The lend-back is GM1's
  rule. Taking the dust from the reserves instead would bring back the M0 under
  nothing REV-GM1 found (-2^-54, which the cover reads as covered). The line now
  reads "...and the central bank advanced nothing worth a cent"
  (`< MoneyAudit.CENT`). A maturity paid by an advance would be hundreds: 543.55
  fell due.
- The two other exact-zero reads of the advances, CentralBankCheck 1519 and
  GovernmentViewCheck 151, were green in the gate, and stand.
- Runs: every harness that reads the treasury's cash, the central bank's
  advances or the rollover (a grep of `getAdvancesToTreasury` and the rollover).
  - On the box, after the merge of main 0.9.333 (3f16bb933), all green, suite OK
    (9 harnesses, 681 s): AuctionCheck (367 assertions, the restated line OK),
    KeptCheck, AshbourneMendsCheck, CentralBankPaceCheck,
    CentralBankStatementCheck, ChartCheck, GovernmentViewCheck,
    MoneyPagesCheck, TreasuryCheck.
  - On the laptop, before the merge (it brought MSC1's saves and TXS1-T's tray,
    no money code), all green: NewGameCheck, GoldStandardCheck, AutoBuildCheck,
    BorrowCheck, GapFundingCheck, FundingPageCheck, BuybackCheck,
    FloatLinkCheck, DeskCheck, ForeignDebtCheck, DebtExchangeCheck,
    DebtMoneysCheck, CentralBankCheck, FundCheck, StepsCheck, ReadPathCheck,
    SaveFileCheck, SkipReportCheck, FinancesPanelCheck.

## For the manual

Not this batch's edition. For the next one:

- *The central bank and the treasury, on Gold:* when the gold's sales have taken
  most of the city's money home, the central bank cannot take back more money than
  it has made.
  - A payment the treasury owes it past that (a coupon, interest, paper falling
    due) is lent back on the treasury's overdraft, and shows there.
  - The overdraft's repayment stops where the money runs out, and the rest stays
    owed.
  - An open-market sale fetches no more than the money there is to pay for it.
  - The Policy screen's holdings line quotes the next press's sale from the money
    the month will leave the central bank, and gives the paper as "about" so much
    at today's prices: the month's repayments to the central bank come first, and
    the price is set at the press. A purchase reads the same way.
- *The mint:* a city's gold mine selling to the central bank under Gold is paid in
  new money. The bank's books carry it as part of what its vault was bought with,
  so its equity still squares.
