# TXS1 - a plain way to each tax (parts 2 and 3)

The second of TXS1's two ships (docs/queue/TXS1.md). TXS1-T (the tray) went
first, alone. Built on scratch/TXS1-B while REV-TXS1-T ran; moved to a fresh
batch/TXS1 cut from main once TXS1-T shipped.

## The design (★ calls; the picture is the start, the game decides)

Policy > Taxes, top to bottom: the head's figures, the refund's alarm, the
"nothing to tax" line, YOUR TAXES, the farmland card where there is farmland,
OTHER DUTIES. YOUR TAXES replaces THE TAKE, LAST MONTH (its bar) and THE RATES
(the together dial, Unlink and Link, the four base cards).

- YOUR TAXES: head with the take's (i) (TAKE_INFO) and "press a tax to see who
  pays and set it". A row each for Profit, Sales, Wage and Property, in
  TAX_NAMES order: the tax's icon in its old bar colour (TAX_RAMP), "Profit
  tax", under it what it took last month and its share of the take (the bar's
  legend figures, `taxesBooked()`; Sales "net", Property "rate is a year"), a
  stepper "- 15.00% +" that stages the tax's base key by one step (STEP_INCOME,
  STEP_PROPERTY; the staged value in the accent's tone), and "By sector >"
  ("By pay band >" on Wage). The button or the row opens Who pays on that tax;
  while Who pays is docked on a tax, that tax's row is marked open (the
  Promises list's way, a scope of its own).
- ★ The last row, "Profit, sales and wage together" ("moves all three to one
  rate"), stages the together key ("income"). While the three have parted it
  reads "three rates" (EVERY_TAX_INFO already says so). Pressed, it opens the
  together card in place under it, with its chips, dial, what it would do, its
  (i)s and "Property is not on this dial": every figure the card had stays.
  Unlink and Link go: each tax has its own row and its own rate.
- ★ Staging is kept consistent in `stage()`: the together key unstages the
  three base keys; a base key staged while the together key is converts it
  first, as Unlink did (each of the three it moves staged on its own).
- ★ The refund's alarm stays above the taxes (an alarm stands at the top of
  every page), not under them as in the picture.
- Who pays (docked in the panel, a page wide): the switch, then ★ the tax's own
  city rate, the base card that stood on Taxes, retitled "THE CITY'S <TAX>
  RATE" so the rows below can speak of "the city's 15.00%"; then the books, the
  payers, the refunds, as now.
- ★ A sector's (a band's) dial still stores the offset, with its limits
  (TaxPolicy.MAX_OFFSET); its reading is the rate it gives, read through the
  staged policy with the offset at that value (`stagedPolicyWith(key, v)` and
  the effective-rate getter), so the ladder, its ends and the tray's chip say
  "15.00% -> 1.50%". Where the clamp holds (the city's rate under the offset)
  the reading stays at 0.00%: the stored offset is what it was.
- The opened row's card: "CONSTRUCTION'S OWN RATE", the line under the dial
  "13.50 points under the city's 15.00%" (or "over", or "At the city's
  15.00%."), replacing "Taxed at 1.50% now." (the ladder and the row's chip say
  the rate); "Back to the city's rate" under it while the offset in force after
  staging is not nought. The row's own line says "on $8,980 . 13.50 points
  under" in place of "-13.50 pts".

## For the manual

(filled at the end)
