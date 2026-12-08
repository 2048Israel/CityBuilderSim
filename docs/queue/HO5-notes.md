# HO5 - the home market and the household's books on the screens (notes)

The row (QUEUE.md): HO3, the screens, split from HO2: the Household money page's tenure and home market (price, price
over income, sales, months for sale, the stage traders) and the Bank tab's card and mortgage books, through Kept, on
REU1's HousingView extended where a figure is missing (the study's HomeMarketView is that view). Designed in
`docs/studies/spec-credit-housing.md` §2.4 and §7 (the HO3 row) and `docs/queue/HO2-notes.md` §5. Cut from main
df3cb0b41 (HO2, 0.9.300). UI only: no model figure moves, the playtest's trace is main's.

## 0. Where it stands (04:40, before the laptop's 05:00 restart)

The code is final at a6144eb4a (view, HousingViewCheck, screens, KeptCheck 115, MoneyPagesCheck 17, and the two mends
below); notes, ship file (provisional), tree and maps are committed and pushed. The box's hard timing is green (section 5).
The pick's laptop half was green: AlertsCheck BankCheck BorrowScreenCheck CentralBankCheck CurrencyCheck
FinancesPanelCheck FormatsCheck HistoryCheck MapCheck RankingsCheck SaveFileCheck ShortSellingCheck StepsCheck. The other
26 ran on the box at 93b977ce5: all green except three reds, now settled. Logs are in `target/ho5-box-*/`, and on the box
in `~/cbs/scratch/HO5-*-out/`.

- **PanelPagesCheck, a city of millions, people-household:** "10 px paragraph of 4 lines: 2,124 of 1,225,259
  households · 1,223,135 rent". This was HO5's own: the OWN THEIR HOME note wrapped in the panel. It is mended at
  d03eed1a9: `PeopleScreen.noteCount` prints the note's counts from 100,000 short ("2,124 of 1.2M households · 1.2M
  rent"). PanelPagesCheck and MoneyPagesCheck are green there on the box (825 s, 467 s).
- **KeptCheck, Services wide:** "some figure moved over the months (0)". This was HO5's: section 115 played its months
  just before ux20ServicesKept, whose fixture wants a tab's figure to move at the city's month. Mended at 835a64424:
  115 runs after Services. On the box main has 4 and 1 moved, 835a64424 has 4 and 1, and 93b977ce5 had 1 and 0.
- **KeptCheck, Government in the panel, Overview:** "its 2 fold toggles are the same nodes after every month (3 of 4)".
  This is main's: main df3cb0b41's KeptCheck on the box (the control) has it word for word, with the same tally
  ("toggles (2) the same 3, folds as put 4"). It passes by name: a known-reds row and KGF1 queued, both KLB1's since the merge at 06:50.

KeptCheck at 835a64424 on the box: 1 FAILED, main's red alone. `--fast` is green at 04:40 (compile OK, stale 0 firm, maps
regenerated and committed). MoneyWordsCheck, KeptSizesCheck and HousingViewCheck are green on the laptop at 04:41.
"HO5 mends at" was mailed at 04:42. The orchestrator, 04:42: REV-HO5, a stranger's review, starts on 5128653f6 once
the laptop is back, and its verdict comes through the orchestrator. After it, an ALL dry run on the orchestrator's go,
once KLB1's dry run and gate are done. Then the marker and "ready". Main is still df3cb0b41 at 05:07; merge origin/main
when KLB1 or MA3 ships.

REV-HO5 (05:21): SHIP, four P3s, taken on the orchestrator's call while KLB1 holds the box: P3-1, "In arrears" counts
the lost homes' arrears too (as "Owed by the owners" counts their balance); P3-3, the two books show on the families'
card's condition, plus chargedOff, writtenOff and claimed, plus homes owned; P3-4, MoneyPagesCheck pins the books' other
words, and HousingViewCheck sums the arrears itself and asserts the slivers and a default sale; P3-2, the three figures
shown twice stay (HO1's split, which MoneyPagesCheck asserts), and ★6 is restated. Then `--fast`, the named checks, and
"mends at"; the ALL dry run follows KLB1's gate, on the orchestrator's go.
The orchestrator, 06:24: KLB1 ships first and carries KGF1 and the Government folds' known-reds row; when KLB1 is on main,
merge it and drop HO5's duplicate KGF1 row (ship file) and known-reds row, keeping KLB1's.
Done at 06:50: origin/main 71ac6f5a5 (KLB1, 0.9.301) merged, KLB1's known-reds row and QUEUE row kept, HO5's KGF1 row
dropped from the ship file.
REV-HO5 delta 1 taken at 10cd26e1b; its checks and KeptCheck on the box at the merged tree are green but KGF1 (section 5).
The review's last look said SHIP; its three P3s are HO7. The ALL dry run at 264af01d7 (run
cbs-gate-HO5-uboZVNdA, 07:06-08:10) is green: the suite known red only (12 harnesses, all main's), unnamed empty.
The P3s are taken at a988693a5 and their checks are green on the laptop (section 5); KeptCheck on the box at the tree
merged with KLB1 before ready, as the ALL dry run does not run the nightly set.

## 1. What changed

- **`HousingView.homes(game)`** (the study's HomeMarketView, a new banner section at the foot of REU1's view): one
  record, `Homes(view, owning, market, credit)`, every figure a sum of public getters.
  - `Owning`: households and owners in all and by stage (young, established, retired, others), the mortgages owed
    (insured, not insured, on homes lost and for sale), the book's weighted rate and payment, the homes owned and
    behind, the arrears (loan, fee, tax and cost owed), the homes' value at the month's quotes, and from those the
    share who own, the loan to value and the share behind. Read from `HouseholdBalance.cells()`,
    `Household.homePositions()` and `HomeMarket.quote`.
  - `Market`: the price (the homes-weighted mean quote over REU1's classes), the month's sales (homes, value, the
    price they sold at), the homes listed, the households' gross income a year, the stage traders (STAGE_HOMES,
    seeking, bought, kept, traded up and down, the net), and today's new-loan rates, insured and not. From these,
    price over income and months for sale (listed over sold, infinite when none sold).
  - `Credit`: the card book, its rate and cap, the late and the allowance set aside, the month's drawn, repaid and
    charged off, the bank's stage; the mortgage book, insured part, the cohorts' loans, the month's lent, repaid,
    interest and written off, the city insurance's claims and the homes sold in default.
- **Household money (`ui/PeopleScreen`), THEIR HOMES** after HOUSEHOLD DEBT, wide and in the panel: four figures
  (OWN THEIR HOME, A HOME COSTS, PRICE OVER PAY, HOMES SOLD with the months' supply), WHO OWNS, BY STAGE (a bar a
  stage with a tick at the share who would own, `HomeMarket.WANT_*`), the owners' book in a sentence (what they owe, at
  what rate, the loan to value, who is behind) and the stage traders in a sentence (who moved on, traded up or down).
  Pure builders (`homeFigures`, `homeStages`, `ownersBook`, `movingOn`) feed both the page and the harnesses.
- **The Bank's Lending (`ui/BankScreen`)**, under the borrowers: THE FAMILIES' CARDS (the book, its rate under its
  cap, late, set aside, drawn, repaid, discharged in bankruptcy) and THE FAMILIES' MORTGAGES (insured and not, owed by
  owners and on homes for sale, its rate and today's new loan, loan to value, homes behind, arrears, the month's
  lent, repaid and interest, homes sold in default, lost, claimed from the city's insurance), side by side wide, a
  column in the panel. The families' card keeps its big figure and the split (credit lines, homes, insured); its
  month lines moved to the two books' cards. A scroll target `#householdBooks`.
- **Harnesses**: HousingViewCheck 11-13 (new), MoneyPagesCheck 17 (new), KeptCheck 115 (new); KeptBench gains the
  hands section 115 reads (`homeFigures`, `homeStageWords`, `homeSentences`, `shownWords`, `shownNode`).

- **REV-HO5's P3s, taken (05:30)**: the owners' arrears count what is owed on homes lost to a disaster, which HomeMarket
  carries to the lost key and the balance bills (P3-1; "In arrears" now sums what "Owed by the owners" sums the balance
  of, and the owners' sentence on Household money says "and the owners owe $A in arrears"). Lending's two books show
  on the families' card's condition, while owners own homes, and in a month that discharged, wrote off or claimed (P3-3).
  MoneyPagesCheck 17 pins the books' other words (discharged, loan to value and the worth under it, homes behind, in
  arrears, the new loan's two rates, homes sold in default, lost, claimed) and causes a write-off; HousingViewCheck sums
  the arrears by `HomePosition.owed()` less the balance, causes a lost home's arrears, asserts the trading city's month
  causes every flow of the books above nothing, and asserts that a defaulted home sells (P3-4). P3-2 stays: ★6.

- **REV-HO5 delta 1, taken (06:45)**: the owners' sentence says the arrears whenever there are any (a lost home's
  too, "no home owned is behind, and the owners owe $A in arrears"), and its loan to value names what it divides,
  "worth $V against $S owed on them" (the debt on the homes standing); the mortgage card's line under Loan to value
  says the same ("$S owed on homes worth $V"). Each book's card has its own condition, the month's flows in it
  (`BankScreen.cardBookShows`, `mortgageBookShows`): a card book cleared to 0 that drew or repaid, or a default sale
  with the loan covered, draws its card, and a card of nothing draws none (owners who owe nothing on their homes draw
  no mortgage card). "Homes sold in default this month" is shown on a count's threshold, `SOME_HOMES` (a twentieth
  of a home, under which `homeCount` prints 0.0), not `deskLine`'s half dollar. MoneyPagesCheck 17's month of lending
  raises HomeMarket's month flows by `HOMES_DEFAULTED` homes sold in default and `HOME_CLAIMED` claimed, as
  `HOME_LOST` raises the loss, and pins the line on its count rule.
- **Delta 1's point 3, noted, nothing changed**: HousingViewCheck asserts the trading city's seven flows above
  nothing, and two are path-thin (written off 3.97e-07, defaulted homes sold 1.33e-06): a later model batch that moves
  the trading city's month can red them as a fixture, not as a fault of the view. The label names which flow.

## 2. The calls (★, each with its recommendation taken)

- ★1 **HousingView extended, no second view.** The brief's rule: REU1's view already holds the classes, the listings
  and the sales by seller; `homes()` reads `of(game)` for those and adds the owners, the market and the books.
- ★2 **A home's price is the homes-weighted mean of the classes' quotes**, what the city's homes cost at the month's
  price; the month's sale price is thin and absent in a month with no sale, so it stands beside as "sold at".
- ★3 **Price over income divides by the city's gross pay a household**: (wages + pensions) × 12 over the households,
  `HouseholdAccounts.getWages()` and `getPensions()`, rather than HomeMarket's private shopping gross (a new model
  getter in a UI batch). It is a mean, where the real measure's is a median (§4).
- ★4 **Months for sale is the months' supply**, the realtors' measure: the homes listed over the homes sold this month,
  "no sale this month" when none sold.
- ★5 **Stages are `DebtStatistics.stage`'s**, senior and elder folded into Retired, as the debt survey above them
  reads; each bar's tick is the share that would own (`HomeMarket.WANT_*`).
- ★6 **The month's lines said once on Lending**: the families' card keeps the total and HO1's split (on credit lines,
  on homes, insured), and the month's lines moved to the two books' cards, which say each once. Three figures stand
  twice on the page (REV-HO5 P3-2): the card book and the mortgage book, in the families' split and as the books'
  big figures, and the insured part, in both. Kept: the split is HO1's, MoneyPagesCheck's section on it asserts it, and
  the families' card stays a whole answer to "what do the families owe" beside the books' detail. The two cards are
  drawn while the families' card is (a household book, or something set aside), while the owners own homes, and in a
  month that discharged, wrote off or claimed what was left of a book (REV-HO5 P3-3).
- ★7 **`HousingView.homes()` read once a draw** on each page: sums over the cells and their positions.
- ★8 **HousingViewCheck 13 reports the month's natural defaults sold, and `defaultSold()` causes one**: the trading
  city's 1.3e-6 of a home in default is the model's chance, and another batch's move could make it zero.
- ★9 **KeptCheck 115 runs after `ux20GovernmentKept`**: it plays four months, so only `ux20ServicesKept`, which plays
  the most and reads nothing of the path, comes after it; every earlier section's city is main's.

## 3. Found in passing

- **The debt survey has no mortgages** (queued as HO6 in the ship file): `DebtStatistics.amount` and `holding` return
  0 for `Kind.MORTGAGE` ("owner mortgages arrive with HO1, so those books are zero"), and DebtStatisticsCheck asserts
  "owner mortgages await HO1". HO1 shipped, so Household money's debt survey says no family owes on a home while THEIR
  HOMES, just below, says they do. Not HO5's: the survey is a model statistic with its own harness and the history's
  series, and the fix reads `Household.homePositions()` into it.
- **Lending's place moved 2 px at month 634** at a mid-page scroll in KeptCheck's bench, from the borrowers' rows (WHO
  OWES IT, main's) above the new cards, not from them. Section 115 asserts the scroll at the foot, where it holds.
- **Few own on the played cities**: 15% of KeptCheck's city at month 605 (431 of 2,860 households), the model's state
  (HO1, HO2: the young want 36%, the established 68%, the retired 80%). HO5 shows it; the stage bars set the share
  beside the wanted share, so the gap reads on the page.
- **PagePictures misses what lies below the fold on the Bank page and on the panel's pages**: `pageScroller` takes the
  largest scroller on show, there an outer one whose content fits its window (984 px), so no `-whole` is written, or a
  clipped white one (Lending wide's before, 1790 x 1057). The scroller that moves the page is nested inside it.
  Recommended: take the scroller with the most room (content over viewport), as this batch's driver did; not queued
  (tooling, the orchestrator's call).

## 4. Reality: price over income and months for sale

The city (KeptCheck's played city, section 115's two passes): **price over pay 5.9 and 5.6 years** ($97.2k and $90.7k a
home against $16.5k and $16.0k a household a year); **months' supply 1.6 and 1.3** (5.0 listed against 3.2 sold; 3.9
against 3.0). The fixtures: the trading village 10.4 years and 2.9 months; HousingViewCheck's small played city 11.4
years and 27.3 months (2.4 owners, 9.1 listed, 0.33 sold).

- **Price over income.** Demographia's median multiple (median house price over median gross household income),
  2025 edition (third quarter of 2024; Chapman University): affordable 3.0 and under, moderately unaffordable to 4.0,
  seriously to 5.0, severely to 8.9, impossibly 9.0 and over. Pittsburgh, the most affordable major US market, 3.2;
  San Francisco 9.4 in the 2026 edition. The city's 5.6-5.9 sits at the low end of "severely unaffordable", about a
  large North American market's level: inside the real range. The city's divisor is a mean (★3), above the median, so
  on a median the city would read somewhat dearer still. The villages' 10-11 are fixtures of a few homes.
- **Months' supply.** NAHB, on NAR's figures, calls 4.5 to 6 months balanced; NAR's 2026 readings ran 4.5 to 5.1, its
  2019 one 4.0, and its series' low (from memory, not a source here) was about 1.6 in early 2022. The city's 1.3-1.6
  is a tight seller's market, at the edge of the real range; the hamlet's 27 months is the far side, a few homes with
  rare buyers, which small real markets also show.
- **The 1900 city is outside both ranges.** PagePictures' playtest city (LongPlaytest's 1900 town) at month 1202,
  February 2000, as THEIR HOMES draws it: 18% own (564 of 3,212 households); a home costs $11.6k at the quotes and sold
  at $6,117 this month, against $41.4k of gross pay a household a year (the city's month: wages $11.1M over 3,212
  households, so the divisor is right), **price over pay 0.3 years**; **1,225 homes listed against 3.2 sold, 380
  months' supply**. A home sells for under two years of a single adult's rent ($301 a month). No real market prices a
  home at a third of a year's pay (Demographia's most affordable major market is 3.2), and no national months' supply
  reaches a year. The cause is queued: **VB1** (R1g-H) found the 1900 town's homes cost their owners 1.05-3.0 times
  their rent to keep, "so no home can be bought at any price"; a home worth less to hold than its rent sells for
  little and waits. The view reads the model's figures (HousingViewCheck 7 reconciles the listings to the inventory);
  the page shows the market as it is.
- **Verdict:** the today-founded city reads inside the real ranges, at their tight edge. The 1900 city reads far
  outside them, which is VB1's (queued, unbuilt). Nothing is HO5's to change. For VB1: THEIR HOMES now shows price over
  pay and months' supply, and a probe reads them from `HousingView.homes(g).market()` (`priceOverIncome()`,
  `monthsForSale()`), so VB1 can be measured against Demographia's 3-5 and NAHB's 4.5-6.

Sources: [Demographia International Housing Affordability 2025](https://blogs.chapman.edu/wp-content/uploads/sites/56/2025/06/Demographic-International-Housing-Affordability-2025.pdf),
[2026 edition](https://blogs.chapman.edu/wp-content/uploads/sites/56/2026/05/Demographia-International-Housing-Affordability-2026-Edition-1.pdf),
[NAHB on NAR's September 2026 sales](https://eyeonhousing.org/2026/10/existing-home-sales-increased-in-september/),
[NAR existing-home sales](https://www.nar.realtor/newsroom/existing-home-sales-increased-1-5-in-september-according-to-nar-report).

## 5. Checks

- **HousingViewCheck** (alone): 551 checks, 0 failed, 16 s. Sections 11-13 pin each figure of `homes()` to its getter
  on the played city, the trading city (a stage trade made in the month) and the empty city, and on the city reloaded
  (only the month's charged-off card differs: `lastWrittenOff` is not saved, a live figure). The played city's book is
  off by its cohorts' loans before `AshbourneMendsCheck.refreshBank` strikes it (the fixture takes the cohorts in after
  its month) and exact after.
- **MoneyPagesCheck 17** (the books' words are the view's, both forms, three states): alone 172 OK; the whole
  harness 1,949 OK.
- **KeptCheck 115** (alone, through a scratch driver on KeptCheck's own played city, month 605: 431 owners of 2,860
  households, owing $24.6M; the card book $32.3k): 34 OK. THEIR HOMES and the families' two books keep their nodes and
  say the view's words across four months, wide and in the panel, the scroll held at the foot.
- **Timing, the laptop's A/B** (`KeptTimingCheck.pageCost` through a scratch driver, `target/ho5-ab/`, not in the
  repository, on KeptCheck's played city at month 605; main df3cb0b41 from a spare worktree and HO5 alternating, the
  pick's harnesses running one at a time beside them). The kept month, median of 9, ms:

  | page | main | HO5 | main | HO5 | budget (on the box) |
  |---|---|---|---|---|---|
  | Household money, wide | 28.9 | 28.5 | 28.7 | 33.2 | KEPT_HOUSEHOLD_MS 8 |
  | Lending, wide | 13.2 | 19.3 | 17.3 | 20.0 | KEPT_BANK_MS 12 |
  | Household money, panel | 21.5 | 20.9 | 25.5 | 28.5 | KEPT_HOUSEHOLD_MS 8 |
  | Lending, panel | 14.5 | 14.9 | 13.2 | 16.1 | KEPT_BANK_MS 12 |

  Household money is within main's spread; Lending costs 2-5 ms more wide and up to 3 in the panel on the laptop, the
  two cards' own text, CSS and layout: `HousingView.homes()` itself costs 0.26-0.31 ms a call warm (`of` 0.08-0.10,
  `owning` 0.13, `credit` 0.005). The laptop runs 3-4 times the box's milliseconds; the box's hard run below is the
  verdict. No bound was loosened.
- **Timing, the box's hard verdict** (2026-12-08 03:23-03:31, the box quiet and held for it by the orchestrator):
  `./batch-check.sh --timing KeptTimingCheck` in scratch clones, B A B, HO5 at ec7cc41c8 and main df3cb0b41, under
  Monocle ("1 display harness started, none can skip here"), the clones removed after. **All three green, ALL OK, exit
  0.** The logs are on the box in `~/cbs/scratch/HO5-timing-out/`. The pages HO5 changed, kept month, median of 9, ms:

  | page (section) | HO5 | main | HO5 | budget |
  |---|---|---|---|---|
  | Household money (90) | 4.8 | 4.2 | 4.5 | KEPT_HOUSEHOLD_MS 8 |
  | Household money, a cell open (90) | 4.7 | 4.1 | 4.9 | KEPT_HOUSEHOLD_MS 8 |
  | the Bank in the panel, heaviest: Lending (68) | 3.4 | 2.4 | 3.4 | KEPT_BANK_MS 12 |
  | the Bank wide, heaviest: Its books as a statement (68) | 1.6 | 2.2 | 1.8 | KEPT_BANK_MS 12 |

  Household money costs 0.3-0.8 ms more and Lending in the panel 1.0 ms more, each well inside its budget. Lending
  wide (641 nodes, main's 581) is not section 68's heaviest wide page, so the box did not time it; at the panel's
  laptop-to-box ratio (about 4.5) its laptop 19-20 ms is about 4.5 ms here, inside KEPT_BANK_MS.

- **REV-HO5's P3s, on the laptop (05:28-06:35, at a988693a5)**: HousingViewCheck 559 checks, 0 failed (the lost home's
  arrears add 25.418 to the digit; the trading city's month: drawn 0.0174, repaid 0.129, discharged 0.000172, written
  off 3.97e-07, claimed 5.56e-05, defaulted homes sold 1.33e-06, arrears 3.74e-06; the played city sells 0.62 of a
  defaulted home). MoneyPagesCheck all OK (section 17 237 OK, every new pin drawn or left out as its rule says).
  PanelPagesCheck all OK. KeptCheck 5 red, none HO5's: section 115 and after 48 OK, Services wide "1 moved"; the
  Construction Operations signature (month 1521, 276.4 against 277.2 px) and Household money's picture (section 83,
  362 and 460 px) are main df3cb0b41's on this laptop to the digit (MA3's control run beside it), the chain picture
  (108) and the two Government folds as at 93b977ce5, before any P3 change; the folds are main's on the box too.

- **REV-HO5 delta 1 and KLB1's main, on the box (06:48-07:02, e0c070cd5, main 71ac6f5a5 merged)**: exit 3, the only
  red KLB1's KGF1 row (Government in the panel, Overview's fold toggles). HousingViewCheck 559 checks, 0 failed (5 s);
  MoneyPagesCheck all OK (section 17 251 OK; "Homes sold in default this month" left out as the city stands, said once
  with `HOMES_DEFAULTED`, "Claimed" said with `HOME_CLAIMED`); PanelPagesCheck all OK (813 s); KeptCheck 1 FAILED,
  KGF1's line alone, section 115 and after 48 OK, Services wide 1 moved (738 s). `--fast` green on the laptop.

## 6. Pictures

`Documents\Civic Ledger\trailer-pictures\HO5`: before (main df3cb0b41, a spare worktree) and after (HO5), the same
city, PagePictures' playtest city at month 1202, 1920x1080 native: `household-money` (in the panel), `-wide` and
`-wide-whole`, `lending` (in the panel) and `-wide`. Each is scrolled to the same anchor on both trees, HOUSEHOLD DEBT
and THE FAMILIES, so the after shows THEIR HOMES and the families' two books where the before shows what followed. A
scratch driver on PagePictures' own methods (`openPlaytest`, `pages`, `shoot`) did the scroll
(`target/ho5-pics/src`, not in the repository). On the page: card $1.15M + mortgages $6.79M = the families' $7.94M;
owners $6.07M + homes for sale $723k = $6.79M; insured $1.95M + not $4.84M = $6.79M.
The after set was retaken at 07:17 on the final tree (e0c070cd5's code, unchanged since), after the review's mends
changed the owners' sentence and the books' card lines; the before set is kept.

## For the manual

- **Household money, THEIR HOMES.** Under the families' debt: how many own their home and how many rent; what a home
  costs at this month's price, and what the month's sales went for; how many years of a household's gross pay a home
  costs; how many homes sold this month, how many are for sale, and how many months those would take to sell at this
  month's pace. Then who owns by stage of life (young, established, retired), each bar against the share who would
  like to own; what the owners owe on their homes, at what rate, against what the homes are worth, and how many are
  behind; and which owners moved on this month, trading up or down a door as their family changed.
- **The Bank, Lending: the families' two books.** Under the borrowers: THE FAMILIES' CARDS, what families owe on
  their credit lines, its rate today under the city's cap, how much is late, what the bank has set aside against it,
  and the month's drawing, repaying and bankruptcies; and THE FAMILIES' MORTGAGES, what owners owe on their homes,
  the part the city insures, the book's rate and a new loan's, the loan to value, the homes behind and the arrears,
  the month's lending, repayment and interest, the homes sold in default, and what was lost or claimed from the
  city's insurance.
