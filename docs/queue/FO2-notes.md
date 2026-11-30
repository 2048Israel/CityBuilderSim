# FO2 - the opening policies: a popup at founding: notes

Batch FO2, built by a headless Opus session from `docs/queue/FO2.md`, on `batch/FO2`. Every call this batch took
without Jerus is marked ★. No model class is touched; no figure can move, no ensemble.

## 1. What was found

**The brief's account holds on main** (4a915970b), but for one line: there is no "Found with defaults" any more.
0.7.21 folded it into New city's one screen, so the founding has one way in, "Found the city" (its button and Enter).
Both come to the popup.

Reproduced on main by a driver that opens the real window and presses Found: the screen after it is `showGround`, the
open map, at month 1, with contribution 0.0, pension 0.0, EI 0/0, food assistance 0 and no sector protected, and
nothing stands between it and the clock. Months 2 to 4: 15 people, no pension paid and no contribution collected. On
the branch the screen after Found is `showOpeningPolicies`, at month 1, the same city.

With the promises at the model's own figures (contribution 5.95%, pension 45%, EI 1.63% and 55%, food 50%) set before
the first press, the first month (month 2, 12 people) pays its 2 seniors $80 ($40.30 each) and the second collects $68
of contributions; without, all are 0. The first month collects nothing because no payroll has run when it is struck,
so the check reads pensions in month one and contributions and EI's premium in the second.

## 2. What was built

- **`ui/OpeningPolicies` (new, 305 lines).** "Found the city" founds the city as before and shows this in place of the
  map: a panel over the founding screen's dimmed backdrop with the four pages Jerus named, by the PROMISES tabs' own
  names and in their order (Pensions, Out of work, Food, Subsidies), what is staged as chips with an × each, "Skip"
  and "Start the city", "Enter starts · Esc skips". Drawn through `Kept` (`keepMenu`, a pool of its own).
- **The controls are the policy screen's** (`PolicyScreen.contributionCard()`, `pensionCard()`, `eiPremiumCard()`,
  `eiBenefitCard()`, `foodAssistanceCard()` and the subsidies' sector cards): the same methods, staged into the policy
  screen's own set and read through the same previews. No figure is the popup's. `PolicyScreen.subsidyPage()` was cut
  into `sectorGrid()` and `subsidyCard()` so both pages draw one card; `applyFoot()` gives no card its own Apply while
  the popup is up; `applyOpening()` puts the staged set on the city through the setters the cards' own Apply calls.
- **`UserInterface`**: `foundCity()` ends with the popup where it opened the map, and the popup's Start or Skip opens
  it (`openCity()`); the key filter asks the popup before the window's own keys; `showTitleLayer()` leaves the layer's
  nodes alone on a kept redraw; the popup is one of `GAME_MENUS`, so the clock holds, the rail is away, and a replay's
  Follow drops a click on it as it does on the founding screen.
- **`OpeningPoliciesCheck` (new, 458 lines, registered, about 150 s)** and its bench `ui/OpeningBench`; four cases in
  `SaveFileCheck`; the popup's five pictures at the end of `ui/PagePictures` ("founding" draws them alone).

Saved: nothing new. `SAVE_FORMAT` is not bumped. The test players are untouched (they never open a window).

## 3. Calls taken

- ★ **A screen of its own among the game menus, not a dialog.** The clock, the rail, the keys and a replay's Follow
  already know what a game menu is; a dialog over the map would have needed all four told, and would have drawn the
  new city's map behind a city not yet begun.
- ★ **Everything is staged until Start.** A card has no Apply there and a sector's "Protect it" is staged like a dial
  (its tab applies it at once): Skip is then a founding nobody touched, with no line in the decision log. Start puts
  each on by its own setter, and the log reads as if the player had set them on the tab.
- ★ **Health and Schools stay on the tab.** Jerus named four, and the popup offers those four.
- ★ **A held Enter starts nothing.** The Enter that founds the city repeats into the popup it opened; it counts again
  once let go. P (the menu) is swallowed on the popup.
- ★ **Quitting on the popup keeps the city as founded.** A staged value was never set, so it is not saved; opened
  again the city is on its map, where the same dials are on Policy.
- ★ **The last city's staged values are dropped by the popup's `show()`**, not by `anotherCity()`: a replay's loads run
  `anotherCity()` and must keep half-made staged state (ReplayCheck). NGR1 covers the loads and the fields it names;
  the two meet at `foundCity()`'s last lines.
- ★ **`householdBalance.foodAssistance` is named in `SaveFileCheck`'s WholeState** with its reason: it is the dial as
  the households were last told it, which a load tells them as it strikes the month again. The first test of a
  promise saved before the first press found it, and it moves no figure: the next month is told before they plan.

## 4. The checks

Counts are the branch's on main 2006d58fe (GB7, 0.9.235), in one call of `./batch-check.sh` on the laptop (7 passed, 2 failed, "known red only"), unless it says otherwise.

| harness | result |
|---|---|
| OpeningPoliciesCheck | exit 0, 212 OK |
| SaveFileCheck (the four promise cases added) | exit 0, 1,714 OK |
| UiSteadyCheck | exit 1, main's one red (055-government-revenue, UX10, gate.txt): every opening-* page OK, 402 OK |
| FrameCheck | exit 0, 144 OK |
| NewGameCheck | exit 0, 199 OK |
| ReplayCheck | exit 0, 267 OK |
| KeptCheck | exit 1, main's one red (the Profit page's policyRow fixture, HT1-H, gate.txt lines 76 to 78), 4,504 OK |
| StepsCheck, TimingCheck, ToastCheck, StaleCheck | exit 0 each (157, 0 red, 0 red, 29 OK), on 4a915970b |

Saved before the first press: `SaveFileCheck` plays the live city and the loaded one side by side (HBS1), two months,
to the bit, for promises set through the Policy tab (`promises`), on the 1900 gold founding, with a house placed, and in
a used game; `OpeningPoliciesCheck` section 6 does it with a city started from the popup. Both compare the saves'
every series and, for a windowless city, the model's whole state.

**Mutations.** Nine mutants, each compiled over the branch's classes and run through `OpeningPoliciesCheck`, every one
red. The popup not kept after a redraw (`titleContent` always emptied) *survived the check's first form*, which
compared the nodes and found them the same; section 7 now counts the layer's children changed and reads 2 changes
where it must read 0. "No Apply on the popup" was first asked on Subsidies alone and let a card with one pass; it is
asked on each dial's page now (5 red). The rest: the held Enter (red on the Enter that founds), Start dropping the subsidies, `show()` keeping the last
city's staged values (2), Skip applying them (12), P opening the menu (1), the popup out of `GAME_MENUS` (2), the
body at 300 instead of 370 (12 dials scroll). `leave()`'s `pool.forget()` was tried too and is in no assertion: it frees
the popup's nodes once the city is open and changes nothing drawn.

**The trace.** The branch's `LongPlaytest -Dplaytest.trace`, both data files named (1825c23c9: main caf594524, 0.9.235,
merged; the model's classes are main's), ends "All checks passed.", 4,284 s. Its eight md5s are the eight UX3 recorded for
main at ca3527fc8 (`UX3-notes.md`, section 4), and the batches between (UX3's merge to 0.9.235) are in the branch too, so they are main's:

| file | md5, branch and main |
|---|---|
| t-bank | b17dc762fee390f0a29891d7594ebb5d |
| t-bonds | e7d8202f1966da022dc94abd5466c7fd |
| t-borrow | 85e65a1f353fea983a8471301c1d2bbe |
| t-build | 6f749e8b13e286303b690bdde7cdd00a |
| t-house | 666ae162b6ecb1cbfb5b7eecca2b903e |
| t-labour | c9d7ad5b039023e74215c6aca4edbd3f |
| t-month | e599abf6dfdaba032904fb9a5f5aa453 |
| t-pop | 8b933a09640ba7e95ac99d85e5028ebf |

Main's own run at caf594524 was started and stopped at month 76 once the branch's were in: the branch holds that main's
model classes, which FO2 does not touch, and its eight files equal the older table's, so main's are those. ASH4-A (0.9.236)
is merged since; FO2 changes no model class, so what it moves is ASH4-A's own.

**The slip.** One `batch-check.sh --fast` was started at 86.4% committed, above the 85% line, in the same command that
read it. The guard (`target/fo2-mem.sh` and the runner's own) has stood before every JVM since.

## 5. The pictures

`ui.PagePictures`, software drawing, 1,920 x 1,080: the default playtest at month 240 with both sides' classes. 128 of
the 136 pages main draws are the same bytes; the branch adds five, all the popup's. The other eight
(001 and 002, city alerts; 048 to 053, the sectors' construction pages) were caught in transition on a loaded PC:
the map's tiles half painted, a counter or the income chart still rolling, on main's as on the branch's, and main's
second run of them differs from its first. Drawn again by both sides with the pictures' settle raised from 0.4 s to 4 s
(the tool's constant, in a scratch copy), all eight are the same bytes: every page main draws is unmoved.

The popup, drawn by "founding" and opened by eye at both sizes:

- **1,536 x 864**: the panel (980 wide) stands in the middle of the dimmed founding backdrop, inside the window; the
  four pages read whole, with two cards side by side; the Pensions page with all six staged shows its chips in two rows
  above Skip and Start; nothing stands over anything else. Subsidies scrolls in its place, three rows of cards showing.
- **1,920 x 1,080**: the same panel, no wider. The Out of work page's right card heads two lines ("0% of the wage they
  lost, for twelve months"), and the panel does not move. The card's sliders, steps and "what it would do" figures are
  the tab's own.

A card is at most 380 wide inside its 445 column, as on the tab, so each leaves a margin on its right.

**The screen-check session's eye check is owed**: open a new city in the built game and look at the popup over the
backdrop, its four pages, a chip taken out by its ×, Enter and Esc.

## 6. For the manual

Not this batch's edition. The manual's founding page would add: after "Found the city" the game offers the opening
policies (pensions, EI, food assistance, subsidies) with the Policy tab's dials; any can be set, "Start the city" or
Enter puts them on, "Skip" or Esc founds the city as before; all of them stay on Policy, under Promises. It should drop
"Found with defaults" wherever it still says it (gone since 0.7.21).

## 7. Queued, not built

- **EIF1** (P3): before a city's first month the EI card reads "up to the insured maximum of $0 a month"
  (`PolicyScreen.eiBenefitCard`, `Unemployment.getInsuredCap()`, 0 until a payroll has run), and the pension card's
  figures stand "against last month's payroll" of $0. Both read so on the Policy tab of a founded city since OP1; the
  popup is now the first thing a player sees them on.
