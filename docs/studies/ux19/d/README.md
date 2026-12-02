# UX19D - Policy, History, Rankings, the city, Alerts, Construction, the map and the opening, redone: the mockups

Study UX19, set D, 2026-12-02: "every panelled screen redone, mocked up for Jerus's picks". Set D is Policy (the
hub and its areas), History and Rankings, the city's landing page, the drawer (now Alerts), the inbox,
Construction's three tabs, the map card, lit and panel, and the opening policies. Sets A to C draw the other
screens in the same frame; Build, Borrow and UX14's console are left out, and nothing here places on the map
(UX18's). The build is `docs/queue/UX23.md`, written to the recommendations (★).

Every pick is made. Jerus took Policy's hub A at 09:42 (mockup 1) and every recommendation at 10:2x ("And yes
rec"), so the city's landing page is A (mockup 11); mockups 2 and 12 are not built. Every other screen had no
second drawing worth his time.

Since his word at 09:28 the set is a redesign and a tidy-up both: `moves.md` is every move out of or into set
D's tabs, and `../tabs-map.md` gathers the four sets' moves with every tab's pages after them (mockup 18), a
study picture for Jerus and the builders that no brief builds as a screen.
Since 09:54 every time chart takes UX23's chart work (mockup 8): an exact window, any lines, nothing
flattened, and a picker over every series. Since 10:3x ("diagrams like sankeydiagrams"), a page that splits a
sum draws it as a flow: here Promises' money (mockup 19), by UX24's one Sankey drawer.

The redesign follows UX7 (Build) and UX15 (Borrow): groups, an icon per thing, cards, the few figures that
matter on top, the alarms where the eye goes, and new choices where they earn a place. The frame is UX1's ★
(`lib/`); the white labels belong to the mockup, the yellow box is its one line. Every mockup is 1920x1080:
`render.ps1 <names>` draws the PNGs with Edge headless.

## The mockups

| mockup | screen | city | what it changes | pick |
|---|---|---|---|---|
| `mock-01-policy-hub` | Policy, the hub | big city | a panel that opens on what needs a decision, then five area tiles; Credit new, Money and Zoning moved out | A, taken 09:42 |
| `mock-02-policy-hub-desk` | Policy, the hub as a desk | young town | every headline law one row to set in place, changes staged and applied together | B, not built |
| `mock-03-policy-taxes` | Policy › Taxes | big city | seven tabs become one page: the take, one linked dial for the three income rates, property apart, three duties as rows, who pays docked beside | ★ |
| `mock-04-policy-wages` | Policy › Wages | big city | the floor a knob on a line of every wage that judges it, under who it reaches; the ladder to Education | ★ |
| `mock-05-policy-credit` | Policy › Credit (new) | big city | Money's bank rules an area of their own, each on a track showing where the bank stands, HO4's and LP1's borrowers' rules in place | ★ |
| `mock-06-policy-promises` | Policy › Promises | big city | six instrument tabs become one list by whom, worst first; a row docks its page | ★ |
| `mock-07-policy-research` | Policy › Research | young town | three tabs become one page on what could be found and the lever that reaches it; a prize offered beside a school | ★ |
| `mock-08-history` | History, redrawn | big city | an exact window, lines from any topic, a line that would be flattened in its own pane, topics as presets, the picker open with its search | ★ |
| `mock-09-rankings` | Rankings | big city | three columns become a panel: the rank card and the places either side, the pinned measures as rank tiles | ★ |
| `mock-10-construction` | Construction | big city | Sites and Timeline one list on one time line; the queue its own gauge; Demolish becomes Pull down | ★ |
| `mock-11-city` | the city's landing page | big city | each alert mark with its figure, the reds in the needs' order, the ambers one chip; a mark opens its card | A, taken 10:2x |
| `mock-12-city-column` | the city, the alerts in the needs | young town | the alert row goes; the needs column becomes the city's state, every alert lighting its row, a Money group | B, not built |
| `mock-13-alerts` | Alerts (today's drawer) | big city | rows grouped by the page that answers them, each with its figure, year and link; the inbox becomes its tabs | ★ |
| `mock-14-alerts-history` | Alerts › History (today's inbox) | big city | the alerts' record a time line from 1900; Letters a tab beside | ★ |
| `mock-15-map-card` | the map card | young town | what the building does, its staff and cost against the need, its ways on: its page, light it, Pull down | ★ |
| `mock-16-map-lit` | the map lit | big city | the rest of the map dims; each kind with its count and share; the sites still building their own row | ★ |
| `mock-17-opening` | the opening policies | young town | four tabs become one page by whom, under what the city starts paying; Skip becomes Start as it stands | ★ |
| `mock-18-tabs-map` | the rail and every tab's pages | big city | no tab added or removed: the four sets' 70 moves land inside today's thirteen | a study picture |
| `mock-19-promises-flow` | Policy › Promises, The money | young town | the promises' money as a flow: the treasury, fees, tuition and premiums to the six promises and whom each reaches, the zeros named under it | ★ |

## The figures: two cities, today's pages

Every figure is one the game prints today: `ui.PagePictures` on main at 1ab71eed3 (0.9.253), drawn on scratch
from a copy of slot 1 (**the young town**, July 1909, month 115) and from the playtest's fixture at month 2,406
(**the big city**, June 2100). Both because each shows what the other cannot: the young town has the alarms of a
start (42.2% idle, no money raised for any promise, research in reach, nothing on site), the big city the weight
of two centuries (a bank big enough for a rule to bind, seventeen alerts since 1900, eight sites, $952M refunded).
Each mockup's one line says which it uses and why. The transcriptions are `figures-big-policy.md`,
`figures-young-policy.md` and `figures-other.md`; `pictures/` holds only the pages the mockups were drawn from:

| screen | today's pictures |
|---|---|
| Policy's hub | `103-policy--big`, `--young` |
| Taxes | `104` to `110`, big |
| Wages | `111` big (`112`, the ladder, is set A's) |
| Credit | `116` big, and `087` big for the bank's capital the rules bind on |
| Promises | `117` to `122`, big |
| Research | `125` to `127`, young |
| History, Rankings | `128`, `129`, big |
| Construction | `020` to `022`, big |
| The city, the drawer, the inbox | `000`, `002`, `003`, big and young |
| The map card, lit, panel | `210` to `212`, big and young |
| The opening | `213` to `217`, young |

## The time charts (Jerus, 09:54 and 09:56)

History is drawn with the chart every screen gets, built once in `ChartModel` and `ui.TimeChart` (UX23 owns it;
sets A to C's charts take it after):

- **An exact window**, from and to, to the month, typed or dragged on the overview strip; the range buttons, pan,
  zoom and the double-click reset stay.
- **Any lines.** "+ a series" opens the picker over every series `HistorySave` keeps, in today's groups, with a
  search over all; a line from any group goes on any chart. A topic is a preset that fills the picker, not the
  only choice. Each line has its own colour and is removed from its chip; hiding from the legend, the log scale and
  full screen stay.
- **Nothing flattened. The rule:** lines of one unit share an axis unless one moves under a third as far as the
  other in the window; a line that does not share gets its own pane on the same time axis (the borrowing rate
  under inflation in mockup 8). The player moves any line, from its chip, to the left axis, the right or its own
  pane. An "index" switch rebases every line to 100 at the window's start. The cursor reads every line in its own
  unit. The third is one dial in `ChartModel`; `ChartCheck` asserts it.
- **Kept for the session**, per chart: a chart reopens as it was left until the game closes, and nothing is
  written to the save.

## What the figures showed (CHECK)

Read off today's pages while drawing; each is the brief's to settle, none is drawn over:

1. **The opening counts each dial alone.** With both pension dials moved, Pensions says the treasury pays $4,229 on
   one card and $2,568 on the other; together it is $1,091, and the contributions cover 58% of the pension, not
   26%. The card's headline keeps 0.00% and 100% while the dials read 5.95% and 45%, and the contribution's step
   prints 0.28% against a 0.25% step (mockup 17).
2. **Construction's Sites tags the Construction Materials Plant "City"** while it carries "their order" and no
   order arrows, and the Timeline draws it purple (mockup 10): the model's to say which.
3. **The young town counts 18 builders' yards on the lit card and 17 on Demolish** (mockup 15).
4. **The young town's "The money is leaving" and "The city owes the world" headline 0%**, beside a 29% fall and
   $129k owed (mockup 13): the figure that heads a row should be the one its sentence is about.
5. **The young town's mail badge reads 2 for two settled letters** (`figures-other.md`): the chip should count
   the letters not yet read (mockup 11).
6. **"Q11" leaks into Research's text** on the fertiliser works (mockup 7).
7. **A place label on the map sits under the alert marks** (`000`, big city).
8. **The strip's trust is 29% where the alert says 30%**: one figure printed two ways (mockup 11 prints it once).
9. **EI's cover card says $3,887 paid while its dial says $7,221 a month** (mockup 19): last month's books against
   today's 332 claimants at $22; the flow draws the books, and the dial should say which it is.

## New icons

None. Every icon is one `ui/Icons.java` draws today. Jerus's rule (10:2x) puts an icon beside every sector,
building, good, service, household shape, tax and page a page names; taxes have none today, so the brief adds
`Icons.ofTax` over existing paths: profit `SECTOR`, sales `SHOPS`, wage `BILL`, property `HOMES`, fuel duty
`FUEL_PUMP`, port dues `ANCHOR`, capital gains `UP`.

## The queue line

    UX23  Policy, History, Rankings, the city, Alerts, Construction, the map card and the opening redone to UX19D's picks, and the time chart once for every chart (docs/queue/UX23.md; replaces UX13): after UX14, UX18 and HO4
