# SW6 — parallel works and the inherited remaining-site cap

REV-SW3 finding 7, left explicitly by SW3 with SW4. PW2 strikes the site's
monthly cap on the points of the units still on site. Opening a unit cuts
that cap, so a batch tends to M times the harmonic sum of its unit count.
With ample crews two Wind Farms take 53 months and five take 81, although
the individual build-time lead is 36 months. That extra delay is an
artefact of this advance, not a real construction lead-time law. SW3 makes
its quotes describe that advance; it does not repair the advance itself.

Choose and implement a parallel-works cap consistent with PW2's advertised
individual lead. Measure first and final openings for all build-time kinds
and multi-unit fitouts, including shells and foreign crews. Inspect the
power planner's use of a whole order's date versus its first opening:
five Wind Farms at +81 miss the pending coal window, causing the fallback
spread candidate. spread() hardcodes closes=true; physical native shortage
with the chosen works must be zero, independently of that flag. Keep that
physical assertion, the separate viable-wind assertion, and all positive
used/avoided-value, conservation and save laws. Preserve the player's
order and both owners' queues. No new saved state without an explicit
old-save account. Retained observations are in docs/queue/SW3-notes.md.

REV-SW3-2 also assigns the retained whole-order delivery failure here:
PowerPlanCheck section 9's six Diesel units open at 5/11/19/29/43/73,
missing the prior mill quote 40 as a complete order. Four of those six
serve its seasonal load from month 29; the placed mill opens at 42.
Adequacy of that prefix does not discharge the whole-order commitment.
Its original `firstLead < firstM + 1` assertion stays red under SW6 in
docs/notes/known-reds.txt. The sixth unit has an independent regression
ceiling of 73 months, so a worse advance is a NEW red, not covered by
that deadline row. Fix the advance and corresponding quotes, preserve
the prefix/ready-unit laws, let earlier completion pass, and remove
the deadline row when the full-order obligation is met. A late tail,
the four-unit control's deficit, and shared-pool delay are observations,
never conditions that an improved advance must preserve.
The `required() < first.count()` premise also decides whether the
smaller-batch control runs; if SW6 resizes the order to four, SW6 must
restate both that assertion and the control gate.
