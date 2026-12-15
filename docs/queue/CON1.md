# CON1 - the construction page: one bar a site, the side panel gone, the abroad offer's months

Jerus's own row, small, before the launch, no place taken (desk-chat's mail
20261214-185012-822). Shown the mock-up and asked whether to remove the side
panel completely or keep it and only make Esc close it, he answered: "Yes,
remove it" (2026-12-14, desk chat). He asked for no change to the mock-up, and
was told what goes with the panel (the sites beside another open page).

## His words (2026-12-14, desk chat, with two screenshots)

"off isnt it, should just be a toggle to switch from timeline to the
completion thing, also that old construction screen is wierd and outdated,
and is pink even the correct colour here? also that sidebar for construction
is wierd cause esc wont close it, and its wierd idk"

Files: `C:\Users\Jerus\Documents\Civic Ledger\construction-page-2026-12-14`
(today-page.png, today-side-panel.png, mockup.png, mockup.html).

## 1. One bar a site, and a switch (his)

Build > Construction, SITES: today each row has a completion bar and a
timeline bar side by side. A switch at the head of the card, Progress |
Timeline, and each row has one full-width bar. The figure at the row's right
follows it: 26% or ~18 mo. desk-chat's: Progress first, and the choice
remembered.

## 2. The side panel goes (desk-chat's answer to "weird and outdated"; he is told)

The top bar's Building button opens Build > Construction, the same panel as
every other page, so Esc, the back arrow and x work as everywhere, and a
second press closes it. "Recently built" moves to that page's foot, the only
thing the side panel has that the page has not.

Esc today: the window's filter asks frame.escape(), which does not know the
panel (constructionPanel, prefs.isConstructionOpen()), and then opens the main
menu. If he keeps the panel, Esc must fold it first. What goes with the panel:
seeing the sites beside another open page. The saved preference has no reader
left.

## 3. The colour

Pink is right by the palette (Palette.BUILDING, the Build area's), but on this
page the same site is pink in one bar and blue or violet in the other, and
pink says nothing a player needs. The one bar takes the payer's colour in both
views, as the timeline does today: blue the city's, violet investors' and
landlords'. Pink stays on the Build icon and the Building button.

## 4. A wrong figure (fix whatever he says on the rest)

The Bakery reads "~18 mo" and, under it, "abroad: +$44.1k, 34 months sooner";
the childcare centre "~14 mo" and "27 months sooner". Nothing can be 34 months
sooner than 18.

desk-chat's reading, not run: the row reads Game.sitePaceMonths() (ASH1
finding 8, the month's real pace), and the abroad offer reads
BuildingManager.siteMonths(), the old rule's wait (abroadTermsOf(),
monthsHome). sitePaceMonths()'s own comment says the rule read 28 where the
truth was 17 to 18, and that the abroad terms keep it. So "months sooner" and
"interest saved" are too high.

It is not only words: Game's payers' test reads the same terms (about line
9439), so businesses and landlords may be handing work abroad on savings that
are not there.

- **CON1-A**, the screen: 1 to 3, and the offer's months and interest from
  the real pace. In the mock-up the button carries the price ("Foreign crews
  +$44.1k"), with the months and interest in its hover.
- **CON1-B**, the payers' test on the real pace: it moves cities, so its own
  check (a payer's choice against the true months saved), the whole suite and
  an 80. It may go in the same branch as a second part with its own ship
  file, or alone after A. The builder says which, in the ship file.

## The batch

Claude builds. A is display only (a Claude reviewer). B changes the month's
decisions (an 80 beside main; a review for money). Build's list and card are
also WRD1-A's: whichever of the two starts second merges the other first.
Pictures of the page before and after to desk-chat.
