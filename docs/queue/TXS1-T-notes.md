# TXS1-T - the staged tray stacked in the panel

The first of TXS1's two ships (docs/queue/TXS1.md, part 1), alone because it is
a bug a player hits: Jerus's shot of 2026-12-13
(`C:\Users\Jerus\cbs\studies\2026-12-13\taxes-broken-tray.png`), Policy > Taxes
in the panel with one sector's rate waiting.

## What was found

The brief's account holds, to the pixel. `Pieces.stagedTray` laid the tray in
one row: the changes (min 0), THE BUDGET (min 300), the buttons (220), two 18
gaps and 36 of padding, so 592 px at the least, and the panel is
`Frame.PANEL_WIDTH` 560. One staged change made the page column 594 px: the
column and the scroller stood 34 px past the panel's side, the tabs' flow 16 px,
STAGED was cut to "...", and THE BUDGET's words (wrapping in what was left) lay
over the chip. The same tray on Promises > Schools, Research and a zone's page
of the Land office's Zoning broke the same way. Wide it fits.

Red on main, before the mend (PolicyPagesCheck -Dpolicy.only=10 with main's
Pieces, PolicyScreen and ZoningScreen; the young town at month 47, 1,175
people, window 1536 x 864): 6 FAILED of 21. Taxes, Schools and Zoning in the
panel: "past the side by 34: VBox/Column", "past the side by 16: Row/Flow
(the tabs)", 12 to 14 faults each, and none stacked; wide, all three clean.

## What changed

- `ui/Pieces.stagedTray(chips, budget, apply, discard, info, stacked)`, beside
  the old five-argument form (which still gives the row): stacked, the caption
  and the changes wrap in one flow, THE BUDGET runs across the panel's width
  (`beforeAfter` at no fixed width), and Apply and Discard sit side by side,
  each half (`TRAY_STACK_GAP` 10 between them and between the layers). The row
  is the wide sheet's, unchanged but for two things it shares with the stacked
  form: the caption (STAGED, never shrunk) and the ground. Each form is a Kept
  scope of its own ("stacked", "row"), so a page laid wide and back keeps each
  form's nodes; the buttons' preferred and largest widths are set in both forms
  (Kept's rule, a value set under a condition is set on both sides).
- `ui/PolicyScreen.tray()` and `ui/ZoningScreen.tray()` pass `ui.narrowNow()`:
  the four pages' one switch, the same the dial cards use.
- `ui/PolicyBench.trayFaults()`, `trayStacked()`, `zonePage()`: the tray found
  by its caption, the highest box above it with no scroller beside it; what of
  it or of its page column (the head's tabs, the page's scroller) reaches past
  the sheet's side (`Frame.PANEL_WIDTH` in the panel), which of its words are cut
  short, which of its parts (words, chips, buttons) lie over another.
- `PolicyPagesCheck` 10, "the staged tray in the panel": one change staged on
  Taxes, Promises > Schools and a zone's page (a 2% Retail zone made where the
  town has none), in the panel at the laptop's window, and Taxes laid wide; and
  on Research at section 8's end, where the 1900 town has a grant open (the young
  town's Research has no dial to stage). Each: the tray lists the change, it is
  stacked in the panel and its row wide, and trayFaults is empty.
- `PolicyPagesCheck` 7 sweeps Promises' list page and its flow, no longer the
  six sub-pages: section 9 sweeps those, docked, at the same windows in the same
  towns (the suite's seconds, below).
- `ui/PagePictures`: two pages, `policy-taxes-staged` and `-staged-wide`, Taxes
  with its first dial a step up, never applied (the before and after below).

## Calls

- ★ Stacked by the page's form (`ui.narrowNow()`), not by a width read in
  layout: the panel is one fixed width, the callers already know which form
  they draw, and a tray that changed form inside a layout pass would change its
  own height while the scroller's height is bound to it.
- ★ The caption stays STAGED, not the mockup's "1 CHANGE WAITING": the brief
  asks for the layout, and every word that stands stays unless a row replaces it.
- The caption and the changes share one flow, as in the mockup, so the tray is
  one line shorter in the panel, where height is short.
- The page's own measure (MoneyBench.faults) is not asserted with a tray up: it
  sweeps the window's scroller, which holds the tray, and takes page words that
  the page's scroller clips under the tray for words over words (seen on main's
  wide page, where nothing is wrong). The tray's own measure stops at the page's
  scroller; the page's fit is section 2's and 4's, unchanged.

## Checks

- PolicyPagesCheck 10 alone, the mend: all OK (21 assertions, before the
  trim to one wide pass).
- `--pick` (11 harnesses: BondPremiumCheck GatewayCheck HouseholdFlowCheck
  HungerCheck IslandNetCheck IslandRailCheck KeptCheck PanelPagesCheck
  PolicyPagesCheck ResearchViewCheck TimingCheck), on the laptop: exit 3, known
  reds only. Ten green; KeptCheck's four reds are known-reds rows 96-99, main's
  (UIW1's Sankey picture on Sectors' chain and Household money, KAN1's Lending
  scroll twice). Then the two trims below, each run again alone:
  PolicyPagesCheck sections 7, 8 and 10 all OK (183 and 278 assertions).
- After the trims, `./batch-check.sh --fast`: compile OK, maps, Stale 0 firm.
- The pick's scope: leaves the simulation alone, so the pick at the gate; no
  dry run owed. Review line: not needed (no money, saves or threading); the
  brief asks a stranger's review (UI-wide).

## Suite seconds

Added: section 10, 2.6 s on the laptop (13 assertions: Taxes in the panel and
laid wide, Promises > Schools, a zone's page with the zone it makes), and
Research's case at section 8's end on the town that section already grew (one
page, one change: about one sweep, 1 s). The first form laid every page wide as
well; the wide pass is now Taxes' alone, since the row is the wide sheet's one
form and unchanged.

Replaced: section 7 swept Promises' six sub-pages in the panel at both windows
in both towns, and section 9 sweeps the same six, docked in the panel, at both
windows in both towns with the dock's key asserted too (`promiseDocked`). The
first sweep went: 24 assertions, 12.6 s on the laptop (6.5 s the young town,
6.1 s the city of millions, timed in place). Section 7 still sweeps the list's
own page and the flow. Net about 9 s less.

## Pictures

Before and after on the same main (06b7a4ac1; the before from main's
Pieces, PolicyScreen and ZoningScreen compiled over this branch's classes, the
same PagePictures), the playtest city at month 183 (1 March 1915), 1920 x 1080,
in `C:\Users\Jerus\cbs\studies\2026-12-13\txs1\` (never committed):
`T-before-107-policy-taxes-staged.png` (Jerus's fault, reproduced: STAGED as
"...", THE BUDGET over the chip, the tabs cut at Promises) and
`T-after-107-policy-taxes-staged.png` (stacked, inside the panel); the wide
pair `*-108-policy-taxes-staged-wide.png` (the same row); the Taxes page with
nothing staged, `*-089-policy-taxes-taxes.png` and `*-171-...-wide.png`, the
same before and after.

## For the manual

Policy > Taxes, Promises > Schools, Research and Zoning: in the narrow panel the
tray of changes waiting stacks - the changes, then the budget before and
after, then Apply and Discard side by side. The wide sheet keeps it in one row.
