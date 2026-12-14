# TXS1-B - a plain way to each tax (TXS1, parts 2 and 3)

The second of TXS1's two ships (docs/queue/TXS1.md). TXS1-T (the tray) went
first, alone. Built on scratch/TXS1-B while REV-TXS1-T ran; moved to a fresh
batch/TXS1-B cut from main once TXS1-T shipped (0.9.333).

Jerus, 12-13: "notice how hard and unintuitive it is to manage a specific tax",
"the side one screen is perfect, but getting to the side screen is purely by
accident basically". His picture:
`C:\Users\Jerus\cbs\studies\2026-12-13\taxes-mockup.png`; his rule for it:
"Basically let the batch builder go off of yours but obviously do whats
correct".

## What changed

Policy > Taxes, top to bottom: the head's figures, the refund's alarm, the
"nothing to tax" line, YOUR TAXES, the farmland card where there is farmland,
OTHER DUTIES. YOUR TAXES replaces THE TAKE, LAST MONTH (its bar) and THE RATES
(the together dial, Unlink and Link, the four base cards).

- YOUR TAXES (`PolicyScreen.yourTaxes`): the take's (i) (TAKE_INFO) and "press a
  tax to see who pays and set it". A row each for Profit, Sales, Wage and
  Property (`taxRow`): the tax's icon in its old bar colour (TAX_RAMP), "Profit
  tax", under it what it took last month and its share of the take (the bar's
  legend figures, `taxesBooked()`; Sales "net", Property "rate is a year"), a
  stepper "- 15.00% +" that stages the tax's own rate a step (STEP_INCOME,
  STEP_PROPERTY; the staged value in the accent), and "By sector ›" ("By pay
  band ›" on Wage). The button or the row opens Who pays on that tax; while Who
  pays is docked on a tax, its row is marked open (the Promises list's way).
- The last row, "Profit, sales and wage together" (`togetherRow`), "moves all
  three to one rate", stages the together key ("income"). Pressed, it opens the
  together card under it - its chips, dial, effects, (i)s and "Property is not
  on this dial", every figure the card had.
- Staging stays consistent (`stage`, `unstage`): the together key unstages the
  three base keys; a base key staged while the together key stands parts it
  first into the three, as Unlink did.
- Who pays: the switch, then the tax's own city rate (`baseCard`, the card that
  stood on Taxes), titled "THE CITY'S PROFIT RATE"; then the books, the payers
  and the refunds as before.
- A sector's (a band's) own dial still stores its move off the city's rate,
  with its limits (TaxPolicy.MAX_OFFSET, MAX_PROPERTY_TAX). Its reading is the
  rate the move gives, read through the model's effective rate on the staged
  policy (`offsetReads`, `offsetRate`): the ladder, its ends and "it is" say
  "0.00% to 45.00%", "14.50%"; the row's chip "15.00% → 14.50%"; the tray's chip
  "Construction's profit tax 15.00% → 14.50%".
- The opened row's card (`offsetCard`): "CONSTRUCTION'S OWN RATE"; the line
  under it "0.50 points under the city's 15.00%" or "At the city's 15.00%."
  (`againstCity`), in place of "Taxed at 15.00% now." (the ladder and the chip
  say the rate); "Back to the city's rate" at its foot while the move after
  staging is not nought. The row's own line says "on $8,980 · 13.50 points
  under" in place of "−13.50 pts".
- OFFSET_INFO says the dial reads the rate and keeps the move; Who pays' foot
  says a sector set apart "keeps its distance from the city's rate when that
  moves" (it said "keeps it", which an offset does not).
- `ui/PolicyBench`: TaxRowView, yourTaxes(), pressTaxStep, openTaxRow,
  pressBySector, TOGETHER, STEP_INCOME; unlinked() reads incomeRatesSplit.
- `ui/PagePictures`: `policy-taxes-own-rate`, Who pays on Profit with the top
  payer's own rate open and two steps down staged (its wide twin by the panel
  pages' loop).

## REV-TXS1-B on 7dcffef63: FIX, 5 P1 and 3 P2, and the mends

1. P1, Apply skipped a staged move whose dial was not drawn (Together + on
   Taxes, Construction − twice on Who pays docked, then Wide: the chip promised
   14.75%, Construction got 14.50%; the switch to another tax hid moves too).
   The tray and Apply read every staged key through `leverOf`: the dial drawn
   this pass, else a tax's own rate or the three together built afresh, else
   the lever it was staged by (`stagedLevers`, kept while staged).
2. P1, "By sector ›" cleared a staged rate its row still showed. `open` keeps
   the proposal between Taxes and Who pays (`onTheRates`): a row's door, the
   dock's ×, a tab. Any other page drops it, as before.
3. P1, the together row read the live 15.00% under three staged 15.50%s, and
   its + cut them to 15.25%. It reads `togetherAt`: the together key, else the
   three's staged rates while they are one ("three rates" while they part),
   and steps from there; its card's chips read the staged three; the together
   key put back puts the three back.
4. P1, a − past 0.00% read "0.00% → 0.00%" and saved −15.25 points. A
   sector's (a band's) dial ends where its rate reaches 0% and the cap at the
   staged city rate, inside ±MAX_OFFSET, on the limits' grid, never inside a
   move already kept (`ownLever`, `ownEnds`); a move held at an end by a lower
   city rate staged after it adds its points to the tray chip (`heldMove`).
5. P1, the screen summed Profit again and counted a net refund on Sales as
   nothing in the shares. `taxesBooked` reads `BudgetLines.revenueAmounts`;
   each share is of THE TAKE above it (`taxRaised`), Sales' under nought.
6. P2: the together card says "a sector set apart keeps its distance" (it said
   "a sector's own rate stays", which an offset does not); the own card's
   points line follows a drag (`Levers.DialCard.statusAt`, a status that
   follows the thumb; every other card's stands as drawn).
7. P2: section 10 fits the tray at 1280 x 720, the 560 panel and the wide
   sheet. Red there: with the fold open in the panel, and stacked laid wide,
   Apply and Discard stood ~30 px under the window, the page held at 220 px.
   The page's least height over the tray is `PolicyScreen.PAGE_LEAST`, 100 px.
8. P2: the departures are listed in the ship file, with the three the review
   named (the dock's head, no "press a rate" cue, the open row's button not
   filled).

## REV-TXS1-B delta 2 on af1ec9408: FIX, and the mends

1. P1, Taxes visited, then the Land office's Zoning with the forest law
   staged, then its farmland line's door to Taxes › Property: Policy still
   remembered Taxes, so the law's move went into the tax tray and Apply set
   the law. `open` keeps a proposal only from a tax's page on show
   (`PolicyScreen.SCREEN`, the window's current screen).
2. P1, together up twice, then Sales up alone: the together row stepped from
   the live Profit, so its + put all three at 15.25% under 15.50% staged. The
   row, its card and Who pays' city rate read the staged policy's income rate
   and whether the three have parted (`TaxPolicy.getIncomeTaxRate`, the
   staged Profit once they part, and `incomeRatesSplit`); `togetherAt` and its
   own tolerance are gone.
3. P1, a sector staged at 0% from 15%, then the city staged at 14.50%: the
   dial's ends at the lower rate clamped the thumb and its line to 14.50
   points under while the chip and Apply kept 15.00. An own dial's ends now
   take in the move staged as well as the one kept (`ownEnds`), so the thumb,
   its line ("15.00 points under the city's 14.50%, held at 0.00%"), the chip
   and Apply read the one staged move.
4. The shares: `CityNeeds.taxShares(Game)`, each tax's revenue line over
   `taxRaised`, NaN while the take is nought or under; the rows only format
   it. The together reading is the model's (2).
5. Kept, as the review says: the 100 px floor.

## REV-TXS1-B-c on 3721d9cac: SHIP, three P2s

1. The together card, opened while the three have parted (applied or
   staged), read Profit's rate on its dial: it says "three rates" until moved
   (`ladder.idle`, as the schools' card does). PolicyPagesCheck 4 asserts it.
2. The departures it named are in the ship file (the farmland card, the grey
   "By sector ›", the together row's coin). NET says "a month", no longer
   "a month at 15.00%" under the city's 15.00%.
3. Left: a row's door opens Who pays at its top (KP6's page scope); the ship
   file says so.

## Checks

- PolicyPagesCheck 4, `stagedAcross` (the young town, the review's five as a
  player meets them, 14 assertions): red on 7dcffef63, its PolicyScreen and
  Levers compiled apart and first on the classpath (12 reds: 1 the tray laid
  wide, with Who pays on Sales, Apply wide, and the ends; 2 the door and the
  ×; 3 the three's reading and the +; 4 the − off and nothing staged, and the
  held chip; 5 Profit's share 42% for 47%); green on the mends. The drag's
  line (6) is in it too. `ownRate`'s ends restated: where the rate is 0% and
  the cap, within ±30 points.
- PolicyPagesCheck 10: the tray at 1280 x 720 for Research, Promises, Zoning
  and the pile, Taxes at 1536 x 864 and 1280 x 720, in the panel and wide
  (51 assertions, was 42); red before PAGE_LEAST, green after.
- PolicyPagesCheck 3 and 4: all OK (366 assertions). Restated for YOUR TAXES:
  section 3's three decisions stage through each row's +; section 4's take by
  tax reads each row's words, icon and rate; the together dial is the card its
  row opens; Unlink and Link become each row's own base Lever, Sales' + staging
  its rate alone, the together move parted by one row, and "three rates" once
  parted; the fit sweeps the together card open in place of the three dials.
- PolicyPagesCheck 4, `ownRate` (the young town): a row and "By pay band ›"
  open Who pays and mark their row; the city's rate on top, and with the three
  together staged its thumb and reading stand at the together rate, as the
  row's do (`baseAt`; red before, the thumb at the live rate); a sector's dial
  reads the rate now and at its ends; its card's name and "At the city's";
  two steps down staged, the tray's chip and the row's say the rate, the card
  says the points and offers the way back; the way back unstages; applied,
  the policy keeps the move (-0.005), not the rate, and the row's line says it.
- KeptCheck 78: the together dial held with its row's card open; the city's
  profit rate held on top of Who pays on Profit (it was the unlinked profit
  dial on Taxes).
- `--pick` on the box (854 s): suite OK, 34 harnesses - the pick's 31
  (BankCheck BooksPanelCheck BorrowScreenCheck ChartFitCheck CurrencyCheck
  FinancesPanelCheck FormatsCheck FrameCheck HistoryCheck HomeRowsCheck
  HousingChoiceCheck KeptCheck KeptSizesCheck KeptTextCheck KeptTimingCheck
  LongPlaytest MapCheck MoneyPagesCheck MoneyWordsCheck NewUnitCheck
  PolicyPagesCheck ResearchViewCheck SankeyCheck SaveFileCheck
  SectorPictureCheck SectorsViewCheck ShortSellingCheck StepsCheck TimingCheck
  ToastCheck UiSteadyCheck) and the three their names pull (CentralBankCheck,
  YoungBankCheck, BridgeMapCheck); one timing assertion soft there, MapCheck's.
- The mends: PolicyPagesCheck whole on the laptop, all OK (1353 assertions,
  347 s); `--fast` green; `--pick` on the box (1472 s, the box at full CPU):
  suite OK, 41 harnesses - the pick's 38 (the 31 above and BondPremiumCheck
  GatewayCheck HouseholdFlowCheck HungerCheck IslandNetCheck IslandRailCheck
  PanelPagesCheck) and the three their names pull; 7 timing assertions soft
  there, all MapCheck's. Twelve of the pick's display harnesses ran on the
  laptop too while the box was busy, all OK.
- Delta 2's mends: PolicyPagesCheck 4 gained three (the Land office's door,
  the together row from a parted staged Profit, the held move's thumb, line
  and Apply), all three red on af1ec9408's PolicyScreen first on the
  classpath (the law's move in the tray, `{forest:protected=0.01}`; Together +
  from the live Profit; the thumb at -0.145), green on the mends. `--fast`
  green; `--pick` on the box (1503 s): 59 harnesses (CityNeeds' readers join
  the 38), PolicyPagesCheck all OK (1356 assertions), known red only:
  RoadCheck's two, main's by docs/notes/gate.txt.
- REV-TXS1-B-c's P2s: `--fast` green; `--pick` on the box (1457 s): the same
  59, PolicyPagesCheck all OK (1358 assertions), known red only (RoadCheck's
  two, main's).
- The pick's scope: leaves the simulation alone (display and its checks), so
  the pick at the gate; no dry run owed past it. Review line: the tool says not
  needed (no money, saves or threading); the brief asks a stranger's review,
  UI-wide.

## Suite seconds

The mends: sections 4 and 10 timed together on the laptop at the same hour,
7dcffef63's harness and screen first on the classpath, then the mends: 70 s
and 80 s. Section 4 grew by 14 assertions (stagedAcross), section 10 by 9 (the
1280 x 720 window: Taxes at both windows, the other pages and the pile moved
from 1536 x 864 to it, a stricter window for both forms). Nothing replaced:
each is a fault a player met.

Before the review:
No new section. Sections 3 and 4 grew by 16 assertions (351 to 367: the rows,
the together card, `ownRate`) and lost the three dials and Unlink and Link they
swept. Timed alone (`-Dpolicy.only=3,4`, the young town built for each, wall
time) on main 48d39877b and on this branch at the same hour, one after the
other, twice: main 115 s and 133 s, the branch 98 s and 85 s. The laptop was
loaded (other lanes' checks), so the figures are noisy, but the branch is no
slower: the together card in place of three dials is less to draw. KeptCheck 78
is restated, not grown.

## Pictures

Before and after on the same main (48d39877b, 0.9.333): the before from main
as it stands, the after this branch, the same playtest city at month 183,
1920 x 1080, `PagePictures playtest 180 0 DIR policy-taxes`, in
`C:\Users\Jerus\cbs\studies\2026-12-13\txs1\` as `B-before-*` and `B-after-*`
(never committed):

- `*-089-policy-taxes-taxes.png`: Taxes. Before: THE TAKE, LAST MONTH's bar,
  then THE RATES: "Income taxes, together" with "Unlink, set each ›", and THE
  PROPERTY RATE. After: YOUR TAXES, a row for each tax with its take, rate,
  step down and up and "By sector ›" ("By pay band ›" on Wage), and "Profit,
  sales and wage together" last.
- `*-090-policy-taxes-who-pays.png` and its wide twin: Who pays, now headed by
  the tax's city rate.
- `B-after-109-policy-taxes-own-rate.png` and `-192-...-wide`: new, Who pays on
  Profit with Construction's own rate open, two steps down staged: "0.50 points
  under the city's 15.00%", the dial at 14.50%, the row's chip and the tray's
  "Construction's profit tax 15.00% → 14.50%", the Profit row marked open.
- `*-107` and `*-108-policy-taxes-staged`: the tray, as TXS1-T left it.
- `B-after-720-*`: the same pages at 1280 x 720 (`-Dpictures.width=1280
  -Dpictures.height=720`), after the mends.

## For the manual

Policy > Taxes: YOUR TAXES has a row for each tax - Profit, Sales, Wage and
Property - with what it took last month, its rate with a step down and up, and
"By sector ›" ("By pay band ›" for Wage), which opens Who pays on that tax (so
does the row); the row stays marked while Who pays is open. The last row,
"Profit, sales and wage together", moves all three to one rate; pressed, it
opens that dial. Who pays starts with the tax's city rate. A sector's (or a pay
band's) own rate opens under its row and reads as the rate it pays -
"15.00% → 14.50%", "0.50 points under the city's 15.00%" - with "Back to the
city's rate"; what it keeps is its distance from the city's rate, so it moves
when the city's rate does. Its dial stops where the rate it gives reaches 0%. What
is staged on Taxes stays staged on Who pays and back.
