# UX3 - the alert row: the notes

Brief: `docs/queue/UX3.md` (UX1's P2; mockup 7). Built on ca3527fc8 (0.9.229).

## 1. What was built

- **`Alerts`** (root, no toolkit): every open condition the game warns of, one entry per kind, 38 kinds
  (`Alerts.Kind`), each measured through the getters today's warnings read (`CityNeeds`, `Bank`,
  `ForeignAccounts`, `CapitalFlows`, the inbox's conditions, the strip's figures). A kind has its figure,
  the steps it worsens by, its title and line, how many it stands for, and the pages that mend it
  (`Alerts.Page`). `Alerts.Standing` is what is kept: opened, shown, cleared, its step, dismissed when and
  at which step, and the figure's last 24 months. `takeMonth()` (end of the month) moves the standings and
  writes the stories; `view()` is what is drawn: the row, bad first, newest first in each, and the dismissed.
- **The return rule**: a dismissed alert is back when it crosses a step past the one it was put away at, when a
  warning turns bad, or after 12 months (`RETURN_MONTHS`) if it still holds; it leaves by itself when it clears.
  The panel, the list of the dismissed and the toast all say it in those words, from what it was put away at.
- **`Inbox`**: the stories ("opened", "dismissed", "back, worse a step", "settled"), kept beside the
  notices; `lettersNewestFirst()`, `unreadLetters()`, `urgentLetter()`; an alert's notice is marked read
  when its alert is opened or dismissed.
- **Saved**: `DataSave` has the standings and the stories; no format bump (an old save loads with none and
  the first month opens what holds). `SaveSlotCheck`'s field list names them.
- **`ui/AlertRow`**: the marks, 38 px, under the strip; the card under the pointer; left click opens, right
  click dismisses; eight, then "+N". **`ui/AlertsScreen`**: one alert (four tiles, what is happening, the
  last two years against its steps, what to do, "Dismiss until it worsens", its history), and the lists of
  the open, the dismissed and the history. It is the first page that opens in UX2's 560 px panel
  (`Frame.NARROW`).
- **Gone**: the "Needs you" chip, the drawer, its bar and its pin (`GamePrefs.drawerPinned` with them); the
  toasts' [!] cards (a toast is a new letter's title, plain, or "Dismissed · title", when it is back, Undo);
  the bank's "under the minimum" card on its 16 pages (the gauge stays); Trade's four cards at the top of
  its pages (the gauges stay).

## 2. Calls

Each ★ is a design choice of mine, the brief silent on it.

- ★ **A kind is what one page mends.** The dead and the burial plots are two marks, the bank and the bank's
  minimum two, deflation and trust in the central bank two; "money leaving" and "hot money" one (the
  brief's), counted 2 when both hold. "The city is not looking after its people" is its parts' marks.
- ★ **The row is measured at each draw, the standings move once a month** (`takeMonth`), so a mark follows a
  road built inside the month and its story does not flicker.
- ★ **A condition that comes back within 3 months of clearing is the same alert** (its age kept); "newest
  first" reads `shown`, when it last came onto the row.
- ★ **Where the row stands**: on the map 12 px from the rail, 10 px under the strip (under the land office's
  map head when that is out); beside the panel when one is open; in a wide page's path line, at its right,
  28 px marks (mockup 3 draws none there, but the guard wants the row on every page). None on the game
  menus or in cinematic mode.
- ★ **"Worsens a step" is a step of its figure or a warning turning bad**: what it was put away as (the step, and
  whether it was red) is kept, so one that eases and comes back to where it was stays away.
- ★ **What a dismissed alert's Undo undoes**: the dismissal, as if it had not been (no story line stays).
- ★ **The inbox's notices of conditions are untouched** (they still stop the clock when urgent); the list
  shows letters, then ALERTS, the stories. The envelope counts unread letters and is red on an urgent one.
- ★ **A new urgent letter still toasts**, plain, its title alone, opening the inbox at it; a condition's
  notice toasts no more.
- ★ **The trend** is the game's own `TimeChart`, small, the crossed step and the next one dashed.
- ★ **What to do** has Build's own first suggestion for the need (`BuildAdvice.suggest`) as the green
  button where there is one, then each page that mends it.
- ★ **The exchange card's two warnings stay** (Trade > The currency: "this would take the city under 3
  months of cover", "past the bound"): they are about the order being typed, not a condition of the city,
  and no mark can say them. `actionCard()` stays for them.
- ★ **`SummaryScreen`'s panel** is drawn by no window now; KeptCheck's sections on it stay on their bench,
  since UX4 takes its rows. UX4's brief says so, and lists the pages that still name the list "NEEDS YOU".
- ★ **KeptCheck 94 and ReplayCheck 11** lost their drawer halves with the drawer (the bar, the pin) and keep
  every assertion on the construction tab; 94's "the counter sees it" is now a count of sites moved between
  the draws, which the pin flip was.
- ★ **Money in a line** is `Formats.amount`, as the drawer's rows wrote it ("$", where Trade writes "R$"):
  UX8 is mending the money's one way of writing.
- `PagePictures` walks `city-alert` and `city-alerts` in place of `city-drawer` (UiSteadyCheck walks them
  too), and takes `-Dpictures.width/.height`.

## 3. The checks

Named harnesses, one at a time on the PC. KeptCheck and the pictures ran before the return rule's last line ("a warning
that turns bad", and what it was put away at), which touches no drawing but one sentence; the rest on the final code.

- **AlertsCheck** (new): all OK. Nine sections: one mark a kind, opened once; bad first, the newest first; eight and
  "+N"; a dismissed one out while its figure holds; back a step worse, or turned bad; back at twelve months; gone when it
  clears; the dismissed set saved and loaded; every one of today's warnings, caused in a city, opens its kind, and
  each clears. Eight mutations of the return rule, each red: worse by two steps (3 FAIL), worse at the same step
  (16), a month past the year (3), turning bad not counted (1), a bad one that stays bad counted (3), the month
  it cleared lost (3), an old dismissal kept by the next alert (1), what it was put away as not saved (1).
- **FrameCheck** (14 new, the row in the real window): all OK. The marks, the tip, the left click, the right click, the
  toast's Undo, the panel's Back and Esc, and a month that changes no alert making no node and moving no scroll.
- **UiSteadyCheck** (124 pages, the row on every one): pages that move 0, rebuild 1, grow 0, lose their place 0. The one
  is main's known red, Government > Revenue's debug label (`-government-revenue`, UX10), as page 055 for main's 054: `city-drawer`
  became `city-alert` and `city-alerts`.
- **InboxCheck, ToastCheck, SaveFileCheck**: all OK.
- **SaveSlotCheck**: one FAIL, the clock alone (the median due month 220.1 ms against CLOCK_MS 25 with the PC full of
  other sessions' JVMs; main's classes read 231.2 the next minute); every field is in its list.
- **KeptCheck** (run by itself): 2 FAIL, neither mine: "Profit page: a policyRow was found" is main's (known-reds, HT1-H), and
  "soft-only renderer images have zero GC retention age" wants the JVM flag `AllChecks` gives it and I did not.
- **ReplayCheck** (11 changed): 0 failures.
- **`./batch-check.sh --fast`**: compile OK, 0 firm findings, exit 0.
- **What a draw pays**: `Alerts.measure` 0.64 ms on a small town, of which `CityNeeds.measure` 0.22; the view 0.95 ms
  (measured under load), once a draw; the rest of the row is Kept's.
- **pick.sh**: ALL (AllChecks.java changed), 275 harnesses; review owed (money: BankScreen; saves: DataSave;
  threading: UserInterface).

## 4. The model is untouched

The default `LongPlaytest` with `-Dplaytest.trace`, both data files named, one JVM each (2026-11-30, 1 a path): main's
classes (ca3527fc8) and the branch's (the final source, with the dismissed state). Both end "All checks passed." The eight md5s are equal:

| file | md5 |
|---|---|
| t-bank | b17dc762fee390f0a29891d7594ebb5d |
| t-bonds | e7d8202f1966da022dc94abd5466c7fd |
| t-borrow | 85e65a1f353fea983a8471301c1d2bbe |
| t-build | 6f749e8b13e286303b690bdde7cdd00a |
| t-house | 666ae162b6ecb1cbfb5b7eecca2b903e |
| t-labour | c9d7ad5b039023e74215c6aca4edbd3f |
| t-month | e599abf6dfdaba032904fb9a5f5aa453 |
| t-pop | 8b933a09640ba7e95ac99d85e5028ebf |

## 5. The pictures

`ui.PagePictures`, main's classes (ca3527fc8) against the branch's, 1,920 x 1,080, software drawing: a copy of slot 1
(month 115), the default playtest's young town (month 36) and its big city (month 2,406). On the PC's scratch:
`%TEMP%\cbs-UX3-scratch\pics\` (`main-slot`, `branch-slot`, `main-young`, `branch-young`, `main-big`, `branch-big`);
the pairs below are in `docs/studies/ux3/`.

**What moves on every page**: the strip (the "Needs you" chip is gone, the row is beside the panel, or in the path line
of a wide page). So no page's whole md5 equals main's; under the strip and the path line (the top 92 px), the pages compare
pixel for pixel:

| city | pages | the same below the strip | moved |
|---|---|---|---|
| slot 1, month 115 | 123 / 124 | 118 (10 the same whole) | city, map (the row); city-inbox (the drawer's bar gone, letters, then alerts); the six Trade pages (the cards gone); four Sectors pages, see below |
| young town, month 36 | 132 / 135 | 114 (10 whole) | city, map, city-inbox; four Sectors pages, see below |
| big city, month 2,406 | 134 / 136 | 90 (11 whole) | city (the row; main's two [!] toasts are gone from its corner, the same toasts as a sliver of the gutter on Build's overview), map, city-inbox; the bank's 17 pages and Trade's six (the cards gone, the page moved up: `bank` looked at); four Sectors pages, see below |

Branch only: `city-alert`, `city-alerts` (and the young town's `city-inbox-whole`, its list now longer than the window);
main only: `city-drawer`.

**Sectors and Sectors > Construction's pages** are the figures' count-up (a figure runs to its value for a fraction
of a second, so a picture 400 ms after the page opens is mid-count): main drawn twice moves the same pages by the same
boxes (Construction's Income 15,340 px in 294,377 - 1656,464 main against main; 15,283 px in the same box main against
branch). Nothing of them is this batch's.

**Looked at**, 1,920 and 1,536: the city with its row (12 px from the rail, 10 px under the strip, the marks on one line,
the panel's marks beside the panel when one is out); one alert (four tiles, what is happening, the last two years against
the steps, what to do, dismiss, its history); the open list, the dismissed list, the history; the wide page with the row at 28 px in its
path line (it fits beside "Back to the panel"); the toast with Undo; the inbox, letters then alerts; the land office's map (the
row clear of its pane); Trade's overview and reserves, with no card and the gauges whole. At 1,536 the row, the path line and
the strip fit; nothing overlaps.

## 6. For the manual

Not this batch's to edit. What a manual edition would say:
- Every warning is a mark under the top strip: red for bad, amber for a warning, the newest first in each;
  a number on a mark is how many it stands for, "+N" the rest.
- Point at a mark for what it is; left click opens it beside the map with its figure, its last two years and
  what to do; right click puts it away until it worsens a step or a year has passed.
- A mark leaves by itself when its condition clears. The inbox keeps letters and every alert's history.
- "Needs you" and its drawer are gone; a page's gauge still shows its own state.

## 7. Left for later

- **UX4**: the needs sidebar, and the words "NEEDS YOU" on the pages (its brief has the list).
- **UX8**: "$" and "R$" in the alerts' lines.
- **The keyboard**: the row and the Alerts page take the mouse alone (REV-UX3's fourth, the orchestrator's call: Jerus's words are the
  mouse's - "left click", "right click"). No mark can be reached by Tab, opened by Enter or put away by a key.

## 8. The review's mends (REV-UX3 on 1886009d5)

1. **What to do is the alert's own need's.** The page took the first suggestion of the same need kind, and GENERAL, CHILDCARE
   and SENIOR are one kind, as the schools are, the plants and the wires, the burials and the plots: a Childcare alert could
   say "Build a clinic". `Alerts.Reading.answeredBy()` matches the whole `BuildAdvice.Measure` (its `measureOf(need)`); a POWER
   row the wires bind takes the grid's. AlertsCheck 12 runs each measure that shares a kind: answered by its own past every
   other of its kind, and by none where only the others are there. ★ None is right where Build's three have no card for the need.
2. **A currency reform divides what the alerts hold in money.** One kind's figure is money, the treasury's: `Alerts.redenominate()`
   (called in `Game.reformCurrency()` beside `historySave`'s) divides its kept months. A step and what it was dismissed at count
   thresholds, so they do not move; the thresholds are measured from a month's tax, which the reform divides, and the dollar under a
   city with no tax (`Math.max(1, ...)`) was the founding dollar of the new money: it is `Denomination.money(1)` now, or a reform of a
   small city moved its step from 4 to 2. AlertsCheck 10 (a dismissed, overdrawn treasury reformed 100 to 1: its months a hundredth, its last
   month the reading's, the same step, no return and no story line, and the kinds divided the ones read in money) and SaveFileCheck (the same
   through a save) are red without the call.
3. **A month with no figure is a gap.** A kind that has months keeps one for every month since: a null where the city has no such figure or it
   cannot be read, and one for each month it was not told of; the chart breaks its line there, and the rest stay under their own months. AlertsCheck 11.
4. **The keyboard** is left, above.

Mutations, each red in AlertsCheck: the reform's call gone (3 FAIL, and SaveFileCheck 1), no kind in money (4), the floor of a dollar (3), no gap
without a figure (5), no gap for a month not told (2), a suggestion by kind alone (4).

On the mends: AlertsCheck, FrameCheck, ToastCheck, InboxCheck, SaveFileCheck all OK; DenominationCheck's 16 reds are main's, line for line
(ca3527fc8's classes, the same minute). The trace was taken before them and nothing in it reads `Alerts`: the mends touch no figure the model keeps but
the alerts' own months and the dollar floor of the treasury's alert.

## 9. REV-UX3's SHIP and the dry run (2026-11-30)

REV-UX3 said SHIP on cfbc442c7. After that, only main was merged in (12c7adc09: KT2 0.9.231, HBS1 0.9.232); the conflicts were the
generated docs, regenerated, and `Game` and `SaveFileCheck` took both sides.

The dry run, pick ALL (275 harnesses): run `/home/jerus/cbs/runs/cbs-gate-UX3-NHwirbAE` on the gate box, copied to
`%TEMP%/cbs-gate-UX3-NHwirbAE`; branch commit 12c7adc09 against main 29afb5583. `gate exit 0`, `unnamed.txt` empty, suite 1,725 s: the 17 red
harnesses are main's known reds, none of this batch's. After it, only these notes and the ship file change.
