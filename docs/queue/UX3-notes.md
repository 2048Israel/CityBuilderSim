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
- **The return rule**: a dismissed alert is back when it crosses a step it had not, or turns from a warning
  to bad, or after 12 months (`RETURN_MONTHS`) if it still holds; it leaves by itself when it clears.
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

(filled below as they end)

## 4. The model is untouched

## 5. The pictures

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
