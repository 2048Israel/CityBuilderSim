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
