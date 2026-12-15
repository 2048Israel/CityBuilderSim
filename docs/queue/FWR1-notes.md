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
