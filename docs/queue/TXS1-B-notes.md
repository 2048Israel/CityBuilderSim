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

## Departures from the picture (Jerus: the picture is the start, not law)

- ★ The refund's alarm stays above the taxes, where an alarm stands on every
  page, not under them.
- ★ Who pays keeps PAID, REFUNDED and NET, and the city's rate card keeps what
  it would do (the tax, the bank, THE BUDGET) and its (i)s: every figure that
  stands stays. Its title names the tax, "THE CITY'S PROFIT RATE", so the rows
  below can say "the city's 15.00%".
- ★ "13.50 points under the city's 15.00%" stands over the ladder, the dial
  card's place for a status line on every page, not under it.
- ★ Where the model holds a rate at an end of its range (a move under the city's
  rate past nought) the line says "held at 0.00%": the move is kept, and the
  rate says where it stops.
- ★ The tray's caption stays STAGED (TXS1-T), not "1 CHANGE WAITING".
- ★ Laid wide, the rows' steppers stand at the right of the sheet, as OTHER
  DUTIES' figures do on the same page.
- A band's own rate is "College wage tax" in the tray (a band has no
  possessive that reads), a sector's "Construction's sales tax" as drawn.

## Checks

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
- The pick's scope: leaves the simulation alone (display and its checks), so
  the pick at the gate; no dry run owed past it. Review line: the tool says not
  needed (no money, saves or threading); the brief asks a stranger's review,
  UI-wide.

## Suite seconds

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
when the city's rate does.
