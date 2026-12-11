# LP4 - The player's hand on loan packages: notes

The requirement: LP4's row in QUEUE.md, REV-LP1's P2-9 (docs/queue/LP1-notes.md, "The review's mends") and
spec-credit-housing section 2.8. LP1 (0.9.309) built the bank's sale of its new loans and one order of any kind
for the fund, placed only by harnesses (Game.fundBuyPackages(double)). LP4 gives the player the order, by kind,
on the fund's page.

## On main before the batch: the order of any kind buys insured first
Main's only order is of any kind, and the month's sale takes it kind by kind in the order it sells: insured
mortgages first, then uninsured, then cards. An order meant for cards is spent on insured mortgages that the
fund's rule would have bought anyway. PackageCheck 9 shows it on the same twin city at month 30: an any-kind
order of what the card balances cost (0.0025) bought no card balance (0.0), and the rule bought that much less
of the insured mortgages (0.28002 in all, as with no order). The by-kind order is the mend.

## The design (★ marks a call of mine)
- ★ **An order lasts one month and names a kind**, as LP1's any-kind order does: it joins next month's sale of
  that kind, and what the sale does not take is dropped (`TreasuryFund.dropPackageOrder`, at the end of the sale)
  and its cash is the rule's again. A standing order was the other choice; one month matches a real purchase
  programme's operations (below) and LP1's order, and needs no expiry rule.
- ★ **The kind's own order first, then the any-kind order** (`TreasuryFund.takePackageOrder(kind, money)`). With
  no order by kind the arithmetic is LP1's to the bit, so an older save's any-kind order and the harnesses that
  place one buy exactly what they bought.
- **The hand before the rule, the rule before abroad**, as LP1 has it, and only where the bank sells at all to the
  fund: the fund's own price (the loans at the city's rates) at par or better, or under par when the capital rule
  binds. The bank sells as much either way: abroad takes the rest at its price (the world's rates).
- ★ **One room for hand and rule; the hand is held to the cash, not to the room.** `LoanPackage.Book.fundRoom(fundValue)`
  is FUND_SHARE (10%) of the fund's worth less everything it holds, by any buyer path. The hand's insured purchase
  is placed before the room is read, so an insured order within the room changes what the fund holds in total by
  nothing: the rule buys that much less (PackageCheck 10 plays it). The hand itself is capped by the fund's cash,
  not by the room, as LP1's was (main's LoanPackage:728-730 and :769-771, through five review rounds), so an order
  can take the fund past its share, across kinds, and the rule then buys none until the worth grows into the
  holdings. REV-LP4 asked for the room to cap the hand; the orchestrator's call, kept: the rule is the managers'
  mandate, the order is the owner's direction (Reality). The ticket says so (`loansPastTheRule`), and its (i).
- **The cash is held from the moment the order is placed**: `TreasuryFund.handReserve()` adds the orders by kind
  to the any-kind order, so `Game.fundCashFree()` falls by each, and `Game.fundBuyPackages(kind, money)` caps a
  new order at the free cash (nothing with none). `Game.fundCancelPackages(kind)` withdraws one. Both write the
  fund's decision log.
- **Saved beside the one order**: TreasuryFund.State's life array, slots 28-30 after LP1's 27. The State is
  carried whole by DataSave, so DataSave is unchanged; an LP1 save (28 slots) reads no order by kind. No format
  bump: an old save reads exactly what it held (SaveFileCheck).
- ★ **The card is always drawn**, the bank selling or not: the room and the ticket are what a player plans with
  before the first sale. A kind the bank sold none of says "The bank offered none this month".
- ★ **Where it stands**: the fund's page in the panel after its month's card; wide after WHAT IT HOLDS; and on
  the packages' own security page (FundLedger.PACKAGES_KEY), in the right column where the other securities have
  their ticket.
- ★ **No text field**: the amount is chosen by the order ticket's step chips (MagnitudeSteps), "all its free
  cash" and "clear", because the benches take the page's first TextField (FinancesBench, KeptBench.filter).
- ★ **The check reads the card's words through reflection** (`FinancesPanelCheck.wordOf`): the word methods are
  FundScreen's package-private statics, as the page's WORDS section's are, and the check lives in the model's
  package. A rename fails loudly (no such method). Making them public for one check was the other choice.
- Nothing new in ui/Pieces or ui/Frame: the card uses FundScreen's own helpers (card, caption, line, door,
  stepChip, actionButton) and Settings.cells.

## Reality
A real public fund's mandate sets its limits by asset class, not one cap over everything: the fund here may hold
insured mortgages up to its rule's share, and its manager (the player) may buy other classes by an explicit
decision. Canada's Insured Mortgage Purchase Program (CMHC, 2008-10, and again in 2020) bought pools of insured
mortgages only, through operations announced one at a time, each sized and priced at its own auction. The banks' sales went on whether the program bought or not: what it did not take went to private
investors. So: one order per sale, by kind; the room by class; and abroad taking the rest.
A mandate binds the managers' own buying, and the owner writes it and can change it: Norway's Ministry of Finance
writes the management mandate of Norges Bank Investment Management, its limits by asset class included. The
player's order is the owner's direction and the rule the managers', so the order is held to the fund's cash and
not to the rule's room (REV-LP4's first P1, not mended by the orchestrator's call).

## What was built
- `TreasuryFund`: the orders by kind (`orderPackages`, `cancelPackageOrder`, `takePackageOrder(kind, money)`,
  `getPackageOrder(kind)`), held from the free cash, dropped after the sale, saved, reset and redenominated.
- `LoanPackage`: the sale takes the kind's order (`sell`, `sellCards`); `Book.heldBy(buyer, kind)`;
  `Book.fundRoom(fundValue)`, the rule's room, read by the sale and the page alike.
- `Game.fundBuyPackages(kind, money)`, `Game.fundCancelPackages(kind)`; `fundBuyPackages(double)` stays.
- `FundView.packageDesk(g)`: the month's sale by kind (offered, the fund's and abroad's, the fund's price), what
  the fund holds of each, each order, the room, the rule's share, the worth, the any-kind order and the free cash.
- `ui/FundScreen`: THE BANK'S LOANS (banner "THE BANK'S LOANS (LP4)"), drawn through Kept, every figure from the
  desk: the room (or no room), a row a kind (held; offered, the fund's at its price per 100, abroad's; the order
  with its Cancel), the any-kind order's line, and the ticket by kind.
- Checks: PackageCheck 9 (the hand by kind), SaveFileCheck's LP4 lines, FinancesPanelCheck 17 (the card).

## The slice and its review
The card and FinancesPanelCheck 17 were a Sonnet slice (brief kept at target/slice-screen.md during the batch).
Its diff was reviewed as a stranger's; one change: the sale's price is printed by the page's own
`price(g, true, p)` ("102.32 per 100", as a bond's), which takes the price as a fraction of par, so the card passes
`fundPrice() / 100`; the slice had its own format. My first mend passed the figure per 100 and printed
"10232.00 per 100": FinancesPanelCheck 17 went red on 11 lines (target/fpc2.txt) and the mend is e6f846cbe. The
check formats the expected price as `per100` does, in the default locale, so a comma locale reads alike on both.

## The stranger's review: REV-LP4 (Codex, on 15c16b924), NOT SHIP, 2 P1 and 1 P2
- **P1, the orders by kind buy with no room and can take the fund past FUND_SHARE** (LoanPackage:744 and :785).
  Not mended, by the orchestrator's call: the ★ on the room above, and Reality. Added: the ticket's line
  (`FundScreen.loansPastTheRule`: "Your order is held to the fund's free cash, not to the rule's room: it can take
  the fund past 10% of its worth in loans, and the rule buys none while it is past") and the same in the (i);
  FinancesPanelCheck 17 asserts the line on show in both forms. The room was on the card already
  (`FundView.PackageDesk.room()`).
- **P1, the room only by invented values; the cancel followed by new orders; no insured order by kind played**
  (PackageCheck:2199, :2154, :2160). Mended: PackageCheck **section 10**, each condition caused by a month that
  plays (selling twins as section 9's, the bank short of capital; `-Dpackage.only=10` runs it alone):
  - (a) **one room.** Two twins drawn down alike (`roomOf`, the cash to the treasury) to a rule's room of half the
    month's insured offer, each holding back the same money until the sale, of cards in one and of insured in the
    other, so the month runs alike up to it. The room binds: with no insured order the rule buys 0.148004 of the
    0.280020 offered and abroad the rest. The hand's 0.035002 cuts the rule's piece to 0.112921, that much less,
    and by FUND_SHARE of what its buy over par took off the worth (8.120e-05, at 102.32), to 1e-12 of the offer.
    **Red by mutation** (the room read before the hand's place): the rule took its whole 0.148004 after the hand,
    and (c) went red with it (the rule bought on top of the order, 0.280020 in all): 2 failures.
  - (b) **a cancel, nothing after it.** An order of each kind placed and withdrawn: the month that plays holds
    nothing back, the uninsured mortgages and the cards go abroad whole, and the month is the month with no order
    to the bit (the rule's insured, the fund's spend, its cash after, abroad's). **Red by mutation**
    (`cancelPackageOrder` not zeroing): 3 failures (0.859549 still held; the fund bought 0.287202 uninsured and the
    whole card offer).
  - (c) **an insured order by kind.** An order for three quarters of the insured offer, past the room the rule
    filled with none: it buys 0.210015, its spend 0.214887 to the cent, the rule none on top, and the fund ends
    past its share (4.640 in loans of 46.04), the desk's room none. **Red by mutation** (`takePackageOrder`
    ignoring the order of the kind, `own = 0`): 3 failures ((a) as well; the fund bought 0.148004, the rule's room,
    and its room after was 0.025686).
  Each mutation ran section 10 alone, was put back with `git checkout --`, and the classes were recompiled after.
- **P2, an order under par is dropped and the card can only say "the fund bought none"** (FundScreen:3250). Not
  mended here: LP5, queued in the ship file (a player sees an unfilled order, so it passes the filter).

## The checks
All on the laptop through `./batch-check.sh --here` (the box was KBM1's, then GSS1's), under 60% committed.
- **The default trace** (below): LongPlaytest on both trees, exit 0, all eight CSVs identical.
- **At d86ea55ea** (before KBM1's merge; only the (i)'s words in FundScreen changed after): FundCheck,
  FundLedgerCheck and SaveFileCheck passed all checks. PackageCheck had 0 failures (section 9: 33 OK).
  FinancesPanelCheck was all OK, section 17 and section 5's empty-fund line included. In KeptCheck, the fund's
  sections 61-63 were green, the kept Portfolio against a new one 3 of 3 months the same pixels. Three KeptCheck
  lines were red, all pixels on pages LP4 does not touch, drawn by the laptop's renderer, each with its signature
  equal:
  - 83, Household money: 197 and 358 px in the flow's pictograms, UX20's laptop line.
  - 108, Sectors' chain picture: PX2 found 83, 108 and 109 green on the box and red on the laptop.
  - 70, the Government Overview: 8 px in a 4x2 patch at month 2712.
  MoneyPagesCheck had one red, "Prism reports no renderer faults". From its section 8 (the bank's pages opened
  wide) there were 41 `D3DTexture` NullPointerExceptions on the render thread, none with a frame of the game's.
  KeptCheck and two picture JVMs were sharing the GPU then: the texture pool gave out, as in KCP1's 219.
- **At 9b138a3f1** (KBM1 merged, its KeptCheck fixtures; LP4's code unchanged by it; the maps regenerated):
  `--fast` was green. MoneyPagesCheck run alone was all OK, with no renderer fault: its red was the shared GPU.
  FinancesPanelCheck was all OK again. KeptCheck timed out at AllChecks' 7,200 s at section 59, after 294
  sections and before the fund's 60-63. Other sessions' LongPlaytest, KAN1's pick and SSP1's checks shared the
  laptop from 01:18. Its one red was section 70 again, the same 8 pixels at month 2712.
  ★ The three pixel lines are UX20's laptop class ("Prism keeps a small stroked shape's mask from where it was
  first drawn", UX20-notes "Checks"; 70 and 83 red on the laptop and green on the box in three box runs; UX23 the
  same). 108 is PX2's laptop line. LP4 changes neither the Government Overview, Household money, Sectors nor
  the model's path (the trace). KeptCheck is AllChecks.NIGHTLY, so the ALL pick does not run it. Its fund sections
  on the merged tree are asked of the box with the dry run.
- **At 0f7b8a6a3** (GSS1 merged, 0.9.310: Kept's scroll and FrameCheck; LP4's code unchanged by it): `--fast`
  was green, and FinancesPanelCheck and MoneyPagesCheck together were all OK.
- **The review's mends** (PackageCheck 10, the ticket's line; on 15c16b924): `./batch-check.sh --here PackageCheck
  FinancesPanelCheck` was green, its stale 0 firm: PackageCheck 0 failures (372 OK, section 10's 11 among them),
  FinancesPanelCheck all OK, the new line on show 12 times (both forms, each state of the card). KeptCheck was not
  run on the laptop again (the orchestrator, 12-10: it hit 7,200 s under the load); the ticket gains one muted
  scope, `past`, and the fund's sections 60-63 on the merged tree go to the box with the dry run.
- **The dry run, 12-10** (`/home/jerus/cbs/runs/cbs-gate-LP4-QA292Z4F`, on fa1c76bca; the suite 4,145 s):
  one new red, LP4's own, StepsCheck: "the actual fund has exactly two positive magnitude steps" and "the fund
  press moves a leading unit or its tenth". `KeptBench.fundStepLabels()` took every "+" chip on the fund page;
  THE BANK'S LOANS' ticket steps an amount of its own there, so the bench found four and the ticket's presses
  moved the loans' amount, not PAY IN, DRAW OUT's. I had not run StepsCheck. Mended in the bench (20f0f0837): the
  card known by its caption, `FundScreen.LOANS_TITLE`, its chips left out. The page is right as it is: two
  tickets, each stepping its own amount.
- **On the box after the mend** (`./batch-check.sh StepsCheck KeptCheck`, 1,241 s): both all OK. StepsCheck's
  fund steps are the two of PAY IN, DRAW OUT ($1.0T, $100B). KeptCheck, on the merged tree: 371 sections, ALL OK,
  the fund's 61-63 wide and in the panel among them, and the laptop's pixel lines (70, 83, 108) green there, as
  UX20 and PX2 found. `--fast` after was green (its Stale had found the title's javadoc set above the (i)'s).
- **Not run here:** KeptTimingCheck. The fund page's budget is judged hard only on the box (`--timing`), and laptop
  timing is load noise. The card adds one Kept card (four scopes and a ticket) to the page.

## The trace: the default order buys what 0.9.309 buys (no 80 owed)
LongPlaytest, 2,400 months with `-Dplaytest.trace`, through `./batch-check.sh --here LongPlaytest` on the laptop,
both trees side by side: main at 062b5566c (a spare worktree) and the branch at 100d7225d (main merged; the
screen's price mend uncommitted then, UI only). Both exit 0. **All eight CSVs are byte-identical** (bank, bonds,
borrow, build, house, labour, month, pop; 2,405 lines each but borrow's 28), SHA-256 in
target/checks/LP4-trace/sha256.txt. Nothing in the default play places a package order (only PackageCheck and
SaveFileCheck call `fundBuyPackages`), and with no order by kind `takePackageOrder` is LP1's arithmetic,
`handReserve` adds 0.0 and `fundRoom` is LP1's expression moved into a method. The trace is unchanged, so no 80 is
owed (docs/contract.md 4, "an unchanged trace is said in the notes").
The SHA-256 prefixes, the same on both trees: bank ba62d2c81332, bonds efc168c9fd8b, borrow cc81341983e0, build b25ed3639037,
house de5021b854ef, labour a5a9928849c5, month f5fe1a7f6bdc, pop 45611704218a.
The commits after the traced one change no model or playtest code: FundScreen's words and title (e6f846cbe,
d86ea55ea, the (i), 93fb93f05, 20f0f0837), FinancesPanelCheck, PackageCheck 10, KeptBench's fund steps, the maps,
and main's KBM1 (KeptCheck's own fixtures) and GSS1 (Kept's scroll, FrameCheck).

## Pictures (`Documents/Civic Ledger/trailer-pictures/LP4`)
Drawn on the laptop at 1920x1080 (PagePictures' own pipeline), one JVM a tree, under 55% committed, on the same
main: main at 062b5566c from a spare worktree, and the branch at d86ea55ea (main merged). The city is the
playtest's at month 360, PagePictures' `playtest 360 0`.
- `before/`, `after/`: PagePictures' own walk of the fund's page (prefix `finances-the-city-s-fund`), in the panel
  and wide. The playtest never pays into the fund, so the fund is empty on both trees. The after's panel shows the
  card's empty state: no room because the fund is worth nothing yet (the words d86ea55ea mended; below), each kind's
  sale, and the ticket. Wide, the card stands below the window.
- `before-paid/`, `after-paid/`: a scratch driver over PagePictures' package-private walk (target/lp4pics, not
  committed). The same city has half its treasury paid in at month 362 and two months played. On the branch it also
  has an order of cards (2% of its free cash). Each form is shot as it opens, and again (`-scrolled`) at the card
  above the loans' (in the panel ITS CASH LAST MONTH, wide the second WHAT IT HOLDS). The after shows a room of
  $17.9k (10% of $179k), each kind's sale and the cards order of $2,864 with its Cancel. The strip says "$2,864
  held for your orders" (LP1's line).

**What the pictures found** (both mended or queued here):
- **An empty fund was told it held its share.** With no worth the room is 0, and the card said "it holds 10% of
  its worth or more in loans". d86ea55ea gives an empty fund its own words, and FinancesPanelCheck 5 asserts them on
  its never-paid town, in both forms.
- **The fund's price is under par in a high-rate city, so no order fills.** At month 364 the policy rate is 21%.
  The fund prices the loans at the city's curve, under par, and abroad prices them at the world's curve, at par or
  over. So abroad took the insured and uninsured mortgages and the fund bought none, although its rule had $17.9k
  of room. The cards' price is under par on both sides and the bank was not short of capital, so nobody bought
  them. That is LP1's pricing, right as a model: a fund valuing at its own rates pays no more than they say. But an
  order placed there is dropped unfilled, and the card cannot say at what price, because the book keeps a price
  only for a sale (`Book.monthPrice`). The (i) now says it: the fund's price is what the loans are worth at the
  city's own rates, and where those stand above the world's, abroad may take loans the fund will not. ★ The fund's
  bid on each row is queued as **LP5**. It is a new month figure in the book (saved or not is LP5's call), and the
  model is not this UI batch's to change.

## What is left for Jerus
Nothing of his to decide. LP5 is queued in the ship file (the fund's bid on each row, so an order left unfilled
says why).

## For the manual
(Not this batch's; for the next edition.) The fund's page has a card for the bank's loans. It shows what the bank
sold this month of each kind (insured mortgages, uninsured mortgages, card balances), what the fund bought and at
what price per 100, and what went abroad. It shows what the fund holds of each, and how much room its rule has
left for insured mortgages (10% of its worth, less the loans it holds). The player can order a kind for next
month's sale. The order buys ahead of the rule, at the fund's price (what the loans are worth at the city's own
rates), and only where that price is at par or better, or under par when the bank is short of capital. Where the
city's rates stand above the world's, investors abroad may take loans the fund will not. The order's cash is held
until the sale; what the sale does not take is dropped. Insured mortgages bought by order count against the
rule's room. An order is held to the fund's free cash, not to the rule's room: it can take the fund past 10% of its
worth in loans, and the rule then buys none. An order can be cancelled before the month is played.
