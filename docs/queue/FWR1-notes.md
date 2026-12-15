# FWR1 - the fund's warrants on the bank: notes

Brief: `docs/queue/FWR1.md` (Jerus's city, 0.9.337, month 145: "The government
holds 194329910.9 years of its revenue · idle cash"), and his test by mail
(2026-12-14): everything the fund holds in the bank, rescue shares, preferred
and warrants together, is never worth more than the bank, at any price,
through any split, and after a recovery from the floor.

## What was found (reproduced on main first)

FundCheck section 4b, written before the mend and run on main's code on the
gate box: 8 red. The fixture is his city's shape: the city holds a quarter of
the bank, the quote at the valuation floor, five purchases of the preferred,
two splits of ten, then a recovery.

- Five blocks of about $97k at a quote of 2.82e-11 wrote warrants on
  519,272,876,535 shares; the bank had 42,667 in issue. WARRANT_SHARE x par /
  price has no bound when the price is the floor's.
- Two splits of ten took the bank to 4,266,667 shares and the warrants with
  them (count x 100, strike / 100), so the count stayed 120,000 times the bank.
- At 8.631e-05 a share the city held $4,481,827,605k in a bank worth $466k,
  and the fund's transfer came due at $11,204,569k a month. At 0.0008631:
  $44,818,275,269k against $3,780k. At 0.08631: $4,481,827,518,351k against
  $368,352k. The value was undiluted Black-Scholes on every warrant share.
- A save carrying those blocks loaded them unchanged.
- At expiry the exercise issued 51,927,287,636,556 new shares into a bank of
  4,266,667: the city took nearly the whole bank for nothing.
- The buyback, once the preferred was gone, paid the mark: $448,182,731k, from
  the bank's spare capital and then from new shares sold (the bank's equity
  identity held; the money was real).

All three paths that move money read the false figure: the buyback (pays it),
the transfer (struck on fundValue()), the exercise (issues the shares). His
log (read only) shows the same: five purchases 19:18 to 19:19 of $89k to $95k,
warrants on 388 to 435 billion shares each at $0.000k, then the 10:1 splits.

## What changed

1. **A cap on the count** (`Bank.WARRANT_MAX_SHARE` = .20): every block
   together on no more than a fifth of the shares in issue at the purchase
   (`Bank.warrantRoom()`, read by `issuePreferred()` and the offer's figure,
   `Game.preferredOfferWarrantValue()`). Splits scale count and shares alike,
   so the cap holds through them; an offering only lowers the share.
2. **Diluted value** (`Bank.warrantValue(price, sigma, r, shares, held)`):
   each warrant is worth (n - h) / (n + M) of a call, n the shares in issue,
   h the city's own, M the warrant shares out (Hull, *Options, Futures and
   Other Derivatives*, "Warrants, employee stock options, and convertibles";
   Galai and Schneller, J. Finance 1978), each call no more than the share.
   With M <= .2n the warrants are worth at most (n - h) x S / 6, so the city's
   shares, preferred and warrants together never pass the bank's worth: his
   test, proved for every price, and asserted at three.
3. **Every path reads it**: `Game.fundWarrantsValue()` (fundValue, the fund
   page, the finance sheets, the city balance, the history series from now,
   the loan package's room), the buyback (`Bank.repurchaseWarrants()`, which
   pays exactly it), the transfer (struck on fundValue()). The exercise was
   already bounded once the count is: it issues no more than M.
4. **A partial buyback** cuts every block alike by keep = R n / (V n + M pay),
   R = V - pay, so what is left out is worth exactly what was not paid (the
   cut lowers M, which raises the remaining warrants' dilution factor; cutting
   by (V - pay) / V would leave them worth more than R).
5. **Load repair** (`Bank.repairWarrants()` in the load path): only a save
   whose warrants reach past every share in issue (which the new rule never
   writes) has them cut to the fifth, oldest block first, and a log line says
   so. A city written by the rule loads unchanged, so reload equals live. No
   format bump, no save hunk: SAVE1's files untouched.
6. **GovernmentPlayer.fundHoldingsAtBook() is gone**: it read the warrants at
   nothing to step round the spike. It now reads the fund as Government >
   Overview does (`GovernmentView.fundHoldings()`). This moves the default
   trace (LongPlaytest's player, the ensemble), so the ensemble is owed.
7. **The words**: `GovernmentView.yearsWords()`: "owes 12.6 years of its
   revenue" when in debt, never "holds -12.6"; the Overview line and both
   inbox letters read it.

## Calls (each with its reason)

- ★ The cap is 20%, the exchanges' line (NYSE Listed Company Manual
  312.03(c), Nasdaq Rule 5635(d)) past which an issue below market needs the
  shareholders' vote; TARP's term sheet asked a bank past it to call that
  meeting, and this city's bank has none. A smaller cap would hide the
  rescue's upside; none is no rule.
- ★ The dilution counts only the shares the city does not hold: its own
  shares gain what the exercise takes from the others, so counting them would
  value the city's claim on itself.
- ★ The strike stays the purchase's quote (the term sheet's): the cap bounds
  the count, and the value is bounded by the share, so a floor strike no
  longer makes trillions.
- ★ The settlement values the warrants on the register as it found them,
  before its own offerings in the same month (the fund's mark that month).
- ★ The repair cuts only past every share in issue: the brief asked for his
  city repaired with the least change, and a rule-written city must reload as
  it was.
- ★ fundHoldingsAtBook() goes whole, as the brief asks ("the test player's
  way round can read the same figure as the screens"): with it goes its
  reading of the fund's shares at the lower of the register's fair value and
  the mark; the player now reads them at the mark, as the Overview does. A
  player that read the city poorer than its screens could not be judged by
  them, and the warrants were the spike that reading was there for.
- ★ The history series' past points are not rewritten: they record what the
  game showed; from the load on, they read the mended figure.
- Restated harnesses (the law, not the number): FundCheck's half buyback now
  asserts the remaining warrants are worth exactly the half not paid (was
  "half of every block's warrant shares", true only without dilution; its
  bare bank now has 600 shares, so the dilution is real and the fixture says
  so). GovernmentPlayerCheck (c) now buys at the floor and asserts the
  position grows by the preferred's par plus the capped warrants (was: the
  warrants at nothing).
- BankStanceCheck's bare banks take 1,000,000 shares (`SHARES`), where the
  room never binds, so their figures stand.

## His city, on the mended tree

A copy of his slot 2 (19:34, month 153), loaded on scratch (APPDATA and
user.home on scratch; his saves folder only read): the load cancelled
204,126,939,199,834 warrant shares and logged it, leaving 723,821, a fifth of
the bank's 3,619,107. They are worth $895k against a bank worth $5,369k, the
fund $1,167k; the Overview reads "The government owes 7.6 years of its
revenue · broke" (treasury $134k, debt $16,768k).

## Checks

- FundCheck 4b on main's code (gate box): 8 red, the figures above. On the
  mended tree: green, with the same fixture: warrants on 8,533 shares of
  42,667 (the first block takes the fifth; the four after it get none, and
  the log, the offer's card and its letter say so); at 8.631e-05 the city
  holds $236k of a bank worth $466k, transfer $1k; at 0.08631 $138,193k of
  $368,352k; the old save loads on 853,333 of 4,266,667, as the rule writes;
  expiry issues 853,333; the buyback pays $460k, the mark.
- FundCheck, GovernmentPlayerCheck, GovernmentViewCheck, BankStanceCheck,
  ReadPathCheck, SaveFileCheck, InboxCheck, PolicyPreviewCheck,
  BankRulesCheck: green on the laptop.
- GovernmentPlayerCheck (c) was red at first on its fixture, not the rule: a
  month-old city's bank has no book and no shares, so the rule rightly
  writes no warrants; the fixture now lists the bank on a stated book.
- The pick is ALL (Bank.java, 64 readers): the whole suite on the gate box,
  324 harnesses, exit 3: 12 red, every line main's recorded known reds
  (PowerPlan, HousingDoor, CreditCrunch, OrderDoor, Road, Denomination,
  Kept, SectorStatement, Oil, Village1900, GroundSkip, HomePower), none
  new; LongPlaytest green. Twice displaced first (TOUR2's dry run, then its
  gate), so the run waited for a free window.
- Suite budget: 4b costs 2.9 s of FundCheck's 100 s on the laptop, timed
  alone (about a second on the box). Nothing replaced: the one long part
  near it, 9e's 240 months, holds RB1's fixed point and is not this
  batch's to shorten.

## What is left for Jerus

Nothing to decide. His city: the load cuts its warrants to a fifth of the
bank's shares and the Overview then says what the debt says.

## For the manual

- The city's warrants on the bank reach at most a fifth of its shares (the
  exchanges' line for an issue below market); they are valued diluted, so
  everything the city holds in its bank is worth no more than the bank.
- The Overview says "owes N years of its revenue" when the government is in
  debt.

## REV-FWR1 on b0ea0b9b4: FIX (2026-12-14 23:32), the work for delta 2

The class: more than one figure for a warrant, and the cap checked at issue,
not kept. Wanted: ONE diluted mark from the register as it stands (after
every offering, retirement, split, exercise) read by every path; a buyback
pays at most it, never a stale raw quote; an exercise moves the register so
the mark is true after it; the cap an invariant on every share-count event,
retirement included; the load repair the same rule for every legacy count
(50 on 100 too), recomputing toRaise (keeping real arrears), the idle-cash
letter and band; an inbox letter for a cancellation; Alerts say "owes";
zero value said truly; his test after EVERY event (forward and reverse
splits, intermediate prices, recoveries), the transfer against an
independent figure, the repaired city re-saved and reloaded to the same
next month to the cent; the notes say why a fifth and not TARP's 15%.

1. P1 buyback at the raw quote (Game 6115, 6159; Exchange 643-647): after 12 months the fund marks at fair value; a stale high trade drains capital. FundCheck 580 forces both prices equal.
2. P1 TreasuryFund 1353, 685-693, Game 23895: a pre-fix withdrawal carries the inflated mark into saved toRaise; repair must recompute it, keeping arrears (SaveFileCheck 156-171).
3. P1 exercise (Bank 2919, Game 6127-6131): 100 shares, 25 city's, 20 warrants, price 2, strike 1: mark 12.50, exercise credits 10 shares worth 20 at the unchanged mark. FundCheck 706-710 checks quantity only.
4. partial buyback values on the count before both offerings (Game 6110-6116, Bank 2884); FundCheck 902-908 injects cash without issuing shares.
5. P1 retirement (Exchange 2316, Bank 2616, 2967): once consent lapses the desk retires common; 0.5 of 100 retired takes 20 warrants past 20%.
6. P1 load repair (Bank 2985): 50 on 100 survives; any count past 100 cut regardless; Game 23896 reports only in the log.
7. a fifth is a game choice: TARP used 15% of the preferred's value; Nasdaq 5635(d) includes exactly 20%.
8. P1 FundCheck 636-661, 688-699: only three recovery prices after two forward splits; transfer compared with its own preview; repaired city never re-saved.
9. Game 23997, Alerts 743-754: load restores the old idle-cash letter and band beside corrected wealth; Alerts render negative years.
10. Inbox 960-962, BankScreen 5982-5985, Game 6081: zero value said as "already reach 20%" even for an unlisted bank with no warrants.

## Delta 2: what changed for REV-FWR1

The class mended at its root: one diluted mark, `Game.fundWarrantsValue()`,
Bank.warrantValue() at `Exchange.cityMark(BANK)` on the register as it stands,
and the cap a kept invariant, not a check at the issue.

1. **The buyback** (finding 1, 4): `settleThePreferred()` reads the city's mark
   (fair value once the last trade is a year old), never the raw quote, and
   `Bank.repurchaseWarrants()` reads the register live (DoubleSupplier): the
   value after the redemption's offering, and a short buyback's cut struck on
   the register after its own: k = R N / ((N - H) C - R M), C the undiluted
   calls, R what is left unpaid. It pays at most the mark it found.
2. **The exercise** (finding 3): `Bank.exerciseExpiredWarrants(price, sigma, r,
   shares, held)` issues q = W N / (S (N - H) - W), W the expiring blocks'
   part of the mark; `Exchange.diluteFor()` moves the book's prices, the last
   trade, fair value and the register's last price by N / (N + q). The bank is
   worth what it was across the new shares, and the city's holding after is
   worth what its shares and those warrants were before: the review's bank
   (100 shares, 25 the city's, 20 warrants, strike 1, price 2) now nets 9.09
   shares and a share falls to 1.83, 62.50 before and after. It is the same
   q as a cash exercise at the strike with the bank buying back at the price
   after what it was paid, M (1 - K (N + M) / (N S + K M)), which FundCheck
   uses as the independent figure. Strike and count of a new block also read
   the city's mark (`preferredOfferStrike()`).
3. **Retirement** (finding 5): `Bank.retireRoom(shares)` = shares - M / a fifth;
   `Exchange.deskCapacity()` holds the desk's own-share bid to it, read at
   every fill, so a resting bid cannot pass it either. No other path lowers
   the bank's count (company buybacks skip the bank; a bail-in keeps the
   count; splits move count and warrants alike).
4. **The repair** (finding 6): every count past a fifth of the shares (1e-9
   over is float), 50 on 100 included, cut oldest block first. Then, last in
   the load (`Game.afterWarrantsCut()`), only when something was cut:
   `TreasuryFund.restrikeTransfer()` strikes the month's due again on the
   mended fund value plus what the month paid (the value the month's top
   read, as near as a load can know it), never under what was paid; the
   excess comes off the shorts, and toRaise keeps only what is still owed of
   the new due (real arrears stay); `Inbox.warrantsCancelled()` writes the
   letter "Warrants on the bank cancelled" in plain words (it stands its
   month, then settles); `Inbox.rebandWealth()` strikes the wealth letter
   again from the mended wealth, not held from the old band; and
   `Alerts.retake()` re-reads the WEALTH card's month.
5. **The words** (finding 9, 10): the WEALTH card's line is "Owes 7.6 years of
   its revenue" (`GovernmentView.yearsWords()`, capitalised); an offer with no
   warrants says why, by cause (`Game.preferredOfferNoWarrants()`): the bank
   has no shares in issue, its shares have no price, or the city's already
   reach 20% - one rule for the inbox, the Bank tab and the log.

## Delta 2 calls

- ★ Why a fifth and not TARP's 15% of the preferred's value (finding 7):
  TARP's 15% is kept, as the count's first term (WARRANT_SHARE x par at the
  strike); it bounds the warrants in money at the strike and says nothing of
  the share of the bank they take once the price recovers, which is what ran
  to trillions. Reality: TARP's CPP term sheet for public banks wrote
  warrants for 15% of the preferred at the 20-day average price, and where
  that needed a shareholder vote under the exchanges' 20% rule (NYSE 312.03(c),
  Nasdaq 5635(d): issues below market of 20% or more), the bank had to call
  the meeting; real CPP warrants were small (Citigroup's, for $25 billion of
  preferred, 210 million shares at $17.85 of about 5.5 billion, under 4%). A cap on the share of the bank is
  the only bound that holds at any price, and the exchanges' line is the one
  real rules draw. The rules ask the vote at 20% or more, so the most without
  one is just under a fifth; the game allows the fifth itself, a game choice
  no figure the player sees can tell apart.
- ★ The exercise moves the exchange's price, not only the register: with the
  price unmoved the bank's worth rose by the new shares for nothing in, the
  false-figure class again. The next step strikes fair value on the new count
  anyway; this makes the mark true the month it happens.
- ★ The restrike runs only when the load cut something: a city saved under
  the rule loads exactly as it was saved (SaveFileCheck's round trip). It
  never raises a due, and money that moved stays moved.
- ★ The re-banded wealth letter is marked read; the cancellation letter is
  the news, so the player gets one unread letter, not two.
- ★ The alert's past months (its trend line) keep what the game showed; only
  the load's month is re-read, as the history series keep their past points.

## Delta 2: his city again

The same copy of his slot 2, loaded on scratch on the delta-2 tree: the load
cut 204,126,939,199,834 warrant shares, leaving 723,821 of 3,619,107 (a
fifth), worth $895k; and now, after it, the inbox's unread letter "Warrants
on the bank cancelled" in plain words (the count, the rule, what is left and
its worth); the month's transfer struck again on the mended fund (due and
paid $93.9k, nothing left to raise); the standing wealth letter "The
government owes 7.6 years of its revenue. Its wealth band is broke." (read,
the old idle-cash letter settled); the WEALTH card "Owes 7.6 years of its
revenue". Two old letters his game wrote before stay in the inbox, settled:
"holds -6.5 years" and "holds 162173264.5 years". They are the record of
what the game said, as a history series keeps its past points.

## Delta 2 checks

- FundCheck 4b, his test after EVERY event, each a line "his test, <event>":
  what the fund holds in the bank no more than the bank, the warrants no
  more than a fifth and no more than the part of the bank they claim, and
  the mark equal to a figure worked in the harness from the register
  (warrantsByHand()). Events: five purchases at the floor (the first takes
  the fifth, the four after get none, and the offer says why in words); two
  ten-for-one splits; recovery from 2.8e-11 to 0.028 by tens, then his
  city's 8.6e-05, 0.00086 and 0.086; a one-for-100 consolidation and four
  prices after it; three loads (an old save, the rule's, his month as main
  wrote it); the exercise at expiry; an offering and the desk's retirement;
  the buyback. At every price the transfer's preview equals dueByHand(),
  the dials worked in the harness on fundByHand(); a real payTransfer pays
  that figure.
- His month as main wrote it (an old count on 50 times the fifth, main's
  undiluted transfer and toRaise, an idle-cash letter, a debt): loaded, the
  letter stands unread, transferDue and toRaise are the dials' on the mended
  value plus what was paid, toRaise falls to under a thousandth, the band's
  letter is the mended band's and says "owes", the card says "Owes". Saved
  again and loaded: nothing cut, the same toRaise, and all four cities
  played a month land on each other to the cent.
- The exercise against an independent figure, the cash exercise
  M (1 - K (N + M) / (N S + K M)); the price after it S N / (N + q); the
  city's holding as much after as before. The review's bank (100 shares,
  25 the city's, 20 warrants, strike 1, price 2): 9.09 shares, 1.83 a share,
  62.50 before and after.
- Retirement: the desk's bid for its own shares is nil at the fifth and
  open with the warrants off; retired, the count stays above M / a fifth.
- A stale quote of 0.8631 a year and a half old, fair value 0.08631: the
  buyback pays $460k, the hand figure at the mark, not ten times it.
- Section 5 (b) and (b2): the buyback's figure on the register the par's
  offering left, read from a twin city that offers the par alone and worked
  by hand on its count (the offering prices on book, not the exchange's
  quote, so the count cannot be had from the quote); (d) the short
  buyback's register grows by each offering's shares.
- GovernmentPlayerCheck (c): "no shares in issue" on a bank with none, and
  "already reach 20%" once a block holds the fifth. GovernmentViewCheck 2:
  a government in debt reads "Owes ... years of its revenue" on the card.
- The pick is ALL: the whole suite on the gate box on the delta-2 tree,
  exit 3: 13 red, every one main's recorded known reds (PowerPlan,
  HousingDoor, CreditCrunch, OrderDoor, Road, Denomination, Kept,
  SectorStatement, Oil, Village1900, GroundSkip, HomePower, CopperRefining),
  none new.
- Suite budget: 4b 3.2 s of FundCheck's 58 s on the laptop, timed alone
  (2.9 s at delta 1); section 5's twins about half a second.

## REV-FWR1 delta 2 on bd8b9daad: FIX (2026-12-15 02:23), the work for delta 3

Six findings, all mended. (1, 2) The load's restrike keyed on a cut: a city
that struck the inflated transfer, then bought the warrants back or turned
the dial to What it earns before saving, loaded and paid it; and the dial
at nothing erased real arrears. Rule: any pending demand is capped at what
the fund could owe at the corrected mark, whatever the count and the dial.
(3) The exercise solved the due block alone against a register that
counted the survivors: 100/23 shares where cash exercise gives 100/21.
(4) The exercise repriced resting limits, the player's too. (5) The
offering that funds a buyback sold at a stale trade. (6) The load's letter
said the payment was corrected; a pending preferred letter could still
promise warrants with no room left; "20%" was named when the offer was
simply nil.

## Delta 3: what changed

1. **What the fund could owe, at a load** (findings 1, 2):
   `TreasuryFund.capPendingTransfer()` runs at every load, last, whatever
   was cut. The month's due and its toRaise are held to dueAt() at
   MAX_WITHDRAWAL_STEPS with all of it idle (the most any setting of the
   dial strikes, 10% a month), on the fund at the corrected mark plus what
   the month paid, never under what was paid. What comes off the due
   comes off the shorts. The value the due was struck on is now saved
   (`transferBase`, the fund's month slot 15, written only when finite);
   a save that records it was struck on the one diluted mark and stands.
2. **The exercise** (finding 3): `Bank.exerciseExpiredWarrants(price,
   shares)` solves every block due together, in the money at the price
   after it: S' = (N S + sum m K) / (N + sum m), q = sum m - sum m K / S',
   the shares a cash exercise at the strike nets. The survivors take no
   part. One block alone is delta 2's q, the review's bank 9.09 shares.
3. **Resting orders stay** (finding 4): `OrderBook.diluteLast()` moves the
   last trade only; fair value and the register move with it
   (`Exchange.diluteFor()`), never a resting order.
4. **The buyback's offering at the mark** (finding 5):
   `settleThePreferred()` offers through `capitaliseBankAt(wanted, mark)`,
   the city's mark that prices the buyback, not the last trade.
5. **The letters** (finding 6): one letter, "repaired-at-load", says only
   what the load did: warrants cancelled (and the 20% rule, as the reason),
   the transfer held to what the fund could owe (its figures before and
   after, and what was still to be raised), and "What the fund already
   paid this month stands". A load that cut warrants restates the pending
   preferred letter on the room left. An offer with no warrants names the
   20% only when the room is nil (`Bank.warrantRoom()` counts room under
   1e-9 of the line as none); otherwise it says it asks for nothing.

## Delta 3 calls

- ★ Why the cap is the honest line, and arrears under it stay: toRaise is
  one month's unpaid due, struck by the dial; no setting strikes more than
  max(10%, 1/24) of what the fund holds. Under that line a false demand
  and real arrears look the same in an old save, and the money is the
  fund's to the treasury, owed in either case by the rules the player set:
  capping lower would erase what the fund owes the treasury on no
  evidence. Over it a demand may still have been real (delta 4: FundCheck's
  rule city owes 345.5 on a fund the fixture's quotes left at 234.8, struck
  before they moved), but an older save cannot tell it from main's inflated
  one, and the costs are not alike: a real demand cut leaves the money in
  the city's own fund; an inflated one paid sells its holdings for a figure
  that never existed.
- ★ A save from this version is not capped: its base is saved, so the
  flow is read as it happened, not rebuilt from the state the month ended
  in. SaveFileCheck's RB2 city shows why it must be: its earnings fell
  after the strike, and its real carried withdrawal is past the whole of
  what the fund then holds, so a cap on the load's value would cut a
  demand the rules made. The fund can never be asked for more than its
  holdings were worth when the demand was struck, and a sale raises only
  what it sells for: the rest is short, as it always was.
- ★ The exercise's survivors: with two blocks and one due, the city's
  holding at the review's bank moves 62.50 to 62.76. That is the
  survivor's diluted mark on more shares at a lower price, the same as a
  cash exercise followed by the bank's buyback at the price after; no
  money moves, and his test holds after it.
- ★ FINRA 5330 adjusts open orders only on an ex-date, for a dividend, a
  split or a distribution, and leaves open sell limits alone for a cash
  dividend; an exercise is none of those, so every resting order stays as
  placed. The quote follows the last trade; an ask above it bounds nothing.

## Delta 3: his city again

The same scratch copy of his slot 2 on the delta-3 tree: the same cut
(723,821 warrant shares left, a fifth, worth $895k), and one letter,
"Warrants on the bank cancelled", that says what the load did: the count,
the 20% rule as its reason, what is left; then that the save does not say
what the month's transfer was struck on, so the load holds it to the most
the fund could owe: "The transfer had been $862B; it is now $126k: 10% of
what the fund holds, the withdrawal dial at its highest. What the fund
already paid this month stands." He had paid $93.9k and owed nothing more
to raise, so no money moves; the $32k between is counted short this year,
as a demand under the line is kept. No preferred offer was pending. The
wealth letter and the card read "Owes 7.6 years of its revenue", as at
delta 2.

## Delta 3 checks

- FundCheck, the old saves: main's month saved three ways, each with no
  base: as it was (his city), with the warrants bought back before the
  save (the load has nothing to cancel), and with the dial turned to What
  it earns. Each load holds the due and toRaise to the line worked in the
  harness (mostOwed(), the dials apart), its letter says "most the fund
  could owe", the 20% only where warrants were cut; the next month, the
  fund given the cash, it pays that line late and not the old demand, its
  audit closed. Saved again, the repaired city loads with nothing cut.
- The same save carries main's preferred letter promising warrants, the
  bank asking: the load restates it, "no warrants: the city's already
  reach 20% of its shares". A bank over its target, the room all there,
  says it asks for nothing, no 20%.
- The exercise, section 4: two blocks of 10 at strike 1 on the review's
  bank, one due: 100/21 shares, the cash exercise of that block worked in
  steps, the survivor out as it was; both due together: the cash exercise
  of both, 100/11. One block: 9.09, as at delta 2.
- 4b: the player's sell resting on the book at twice the price stays as
  placed through the exercise.
- Item 5: a buyback at its third anniversary on a stale last trade, fair
  value a tenth of it: the offering that funds it sells at the city's mark,
  raised over shares sold equal to the mark to 1e-9, his test after it.
- SaveFileCheck RB2: the carried withdrawal is past the load's line, and
  its base crosses the save, so nothing is cut.
- FundCheck, SaveFileCheck, GovernmentPlayerCheck, GovernmentViewCheck,
  BankStanceCheck, InboxCheck, AlertsCheck, ExchangeCheck, ReadPathCheck,
  BankRulesCheck, PolicyPreviewCheck, CreditCrunchCheck: exit 3, the one red
  CreditCrunchCheck's recorded known red. The whole suite is the dry run's.

## REV-FWR1 delta 3 on 82d938b63: FIX (2026-12-15 03:56), the work for delta 4

Four findings, all mended; the review confirmed the first legacy load, the
joint exercise, resting limits and the buyback at the mark.

1. **The repair is made once.** `TreasuryFund.capPendingTransfer()` records
   the base it assessed an older save on (transferBase = the fund at the
   corrected mark plus what the month paid), cut or not, so the city is a
   recorded one from then on: a draw and a save before the next month never
   cut it again, and the month pays late the line the first load left.
2. **Every letter on the mark, at every older save's load.**
   `Game.afterTheRepair()` runs at the load of any save with no base, cut or
   not: the bank's preferred letter restated on the room left (below the
   cap too: main's letter promised WARRANT_SHARE of the offer where the
   room reaches less), the wealth letter and the WEALTH alert's month struck
   on the mended wealth. The letter of a repair is written only when
   something was cut. `Inbox.rebandWealth()` with no standing letter does
   nothing, as its javadoc said (the code took a baseline the first month
   takes anyway).
3. **The letter says the basis the line is worked on**: "it is now $126k:
   10% of $1.26M, what the fund held when the transfer was struck: the
   $1.17M it holds now and the $93.9k it paid this month. 10% a month is
   the most any setting of the withdrawal dial takes." The cap keeps the
   paid month in its base: at the month's top the fund held what it paid
   since, so the base the due was struck on is nearer that sum than what
   is left. Without a payment it says "of $X, what the fund holds".
4. **ReadPathCheck** fingerprints `fund.transferBase` and reads
   `getTransferBase()` in its sweep.

## Delta 4 checks

- FundCheck, his month as main wrote it: the fund's cash a hundredth of
  its worth, which the month pays, and its worth again in cash after the
  transfer. His letter says "10% of" the base the cut took, that base the
  fund worked by hand plus what was paid, the holdings and the payment
  named; the due is that share of it. His fund's cash drawn before the
  re-save: the reload cuts nothing, its toRaise and base as they were.
- Bought back, and the dial turned: each drawn after the load, saved and
  loaded again (the draw would put the line under what it owes): nothing
  cut, toRaise and base as they were; the reloaded city pays that line
  late the next month, its audit closed.
- An older save under the cap (the rule's city, warrants at 95% of the
  fifth, the transfer under the line, no base) with main's letters: the
  bank asking, its letter promising main's WARRANT_SHARE of the offer; the
  wealth letter and the alert's month at 194,329,910.9 years. Loaded:
  nothing cut, no repair letter; the preferred letter restated on the room
  left; the wealth letter on the mended wealth; the alert's month the
  measured figure; the base recorded.
- FundCheck, SaveFileCheck, ReadPathCheck, InboxCheck, AlertsCheck,
  GovernmentPlayerCheck, GovernmentViewCheck, ReloadCheck, SaveSlotCheck,
  NewGameCheck on the box: green. FundCheck 24 s there (19 s at delta 3).
- His slot 2 on scratch again: the same cut and the letter above, its base
  recorded ($1.26M), so a save and load after it cut nothing more.

## REV-FWR1 delta 4 on 026c5be7f: FIX (2026-12-15 04:49), delta 5

Three findings, mended; the review confirmed the repeated cut fixed, the
below-cap offer and WEALTH refresh, and ReadPathCheck.

1. **The letter says only what happened** (P1): it had admitted the value
   was unknown, then called the estimate what the fund held when the
   transfer was struck and the most it could owe; a fall in price can leave
   real arrears over the line. Now, in the reviewer's words: "The old save
   did not record the fund's value when the transfer was calculated. We
   reduced the amount due from $862B to $126k, 10% of $1.26M, the
   withdrawal dial's highest setting. We used the $1.17M held at load plus
   the $93.9k already paid. What the fund already paid this month stands."
   The title without warrants: "The fund's transfer reduced". Code comments
   and FundCheck's labels no longer call the line the most it could owe.
2. **A held wealth band is kept** (`Inbox.rebandWealth()`): the standing
   letter is taken again as a month takes it, through
   GovernmentView.bandFrom() with the band it holds, so a SOUND letter at
   0.475 years stays SOUND, refreshed; main's idle cash on a government in
   debt is far from its bound and gives way, as before. A new band's letter
   is marked read.
3. **Fractional counts** (`Inbox.shareCount()`): whole from a thousand up
   or when whole, two decimals under it, two significant figures under a
   hundredth; the load's log line too. 20.25 warrant shares on 100: "So
   0.25 warrant shares were cancelled. The city keeps warrants on 20
   shares".

## Delta 5 checks

- FundCheck: his letter, bought back and turned carry "did not record the
  fund's value when the transfer was calculated" and "We reduced the amount
  due from", and his "We used the $X held at load plus the $Y already
  paid", the figures the cut took.
- An older save with nothing to cut (the rule's city, its transfer struck
  again, in debt to 0.4750 years, thin by the bands) and a standing sound
  letter: loaded, nothing cut, the letter stays sound, refreshed ("The
  government holds 0.5 years of its revenue, running low by the bands. Its
  notice stays at sound until..."), no thin letter raised.
- The reviewer's bank, warrants on 20.25 of 100 shares: repairWarrants()
  cuts 0.25, and the letter says 0.25 and 20.
- FundCheck, SaveFileCheck, InboxCheck, AlertsCheck, GovernmentPlayerCheck,
  GovernmentViewCheck, ReloadCheck on the box: green. His slot 2 on scratch:
  the letter above, the wealth letter and card "Owes 7.6 years".

## REV-FWR1 delta 5 on dd58a6b01: FIX (2026-12-15 05:24), delta 6

The three of delta 4 confirmed fixed. One sentence was wrong about when
the money moves, and only it changes:

- **The carry, as the next month treats it** (P1, `Inbox.repairedAtLoad()`):
  the letter said the unpaid part would be raised next month by selling the
  fund's shares and bonds. The month saved has already offered them
  (Game's fund orders on the exchange and the bond market), and the
  proceeds are in cash before the save; the next month's
  `TreasuryFund.payTransfer()` pays min(toRaise, cash) and clears the carry
  before it trades. Read against that order, the reviewer's words stand
  as given: "We reduced the unpaid amount carried into next month from $X
  to $Y. The fund will pay as much of that amount as its available cash
  allows." Cut to nothing: "No unpaid amount carries over."
- Nothing else moves: no payment, no save format, no other line.

## Delta 6 checks

- FundCheck pins the sentence: his letter carries it exactly, with the
  figures the cut took (from hisCut[2] to hisCut[3], both above zero in his
  city), and nothing of "next month by selling"; bought back and turned
  carry both its sentences; a direct letter with the carry cut to nothing
  (due $500k to $40k, what was paid) says "No unpaid amount carries over."
  and nothing of a payment to come.
- FundCheck, AlertsCheck, InboxCheck, SaveFileCheck and the rest of the pick (19 harnesses) on the box: green.

## REV-FWR1 delta 6 on 0ff2ec466: SHIP (2026-12-15 06:16); the trace and the 80

- **Main**: 5e9310975 (TOUR2 0.9.338 plus records) was already merged at
  02260afd2; nothing new to merge.
- **The trace moves.** The default playtest ran traced (`-Dplaytest.trace`,
  main checkout's earth-2 and world-1, soft timing) on 0ff2ec466 and on main
  5e9310975 (built apart from `git archive`), side by side on the laptop.
  All eight files are byte-identical up to month 882. At month 883 the
  `fundValue` column parts: 67,711.838 here and 67,787.138 on main, with
  every other column of that line the same. This is the warrants valued
  diluted at the city's mark rather than at the floor quote. From there
  house, pop, bank, bonds, build and labour part too (lines 919 to 946).
  Both runs were ended there by their own ids, as the question was settled.
  So the 80 is owed (EN1).
- **The 80** (`tools/ensemble/ensemble.sh FWR1`, on the gate box, 26.8 min):
  classes of 0ff2ec466, scored against `docs/ensemble/0.9.325.md` and
  committed as `docs/ensemble/FWR1.md`.
  - Verdict: PASS. Hard criteria 10 of 10, all criteria 23 of 25, no
    verdict changed.
  - M1 (the money audit): 0 failed months under all five policies.
  - F1 (findings): 0 of 16 runs under each policy.
  - The two misses are AUTO2's A2 (longest spell of inflation over 10%,
    22 months [13 to 46]) and A3. Both are info and both fail in the
    baseline too.
  - AUTO2 reaches 40,000 people in 16 of 16 seeds, at m738 against m758.
    Its final population is 6,278,913 against 6,397,245, within 1.5x, so
    it says nothing ("Reading a lag").
