# UX14 - the bottom console: the mockups

Batch UX14, 2026-11-29: the first step of its order of work (`docs/queue/UX14.md`, "The mockup first"). The
build waits for UX2, UX5 and UX7 and goes to ★ unless Jerus picks B or C before it.

The mockups are drawn in the game's own look over a real picture of the map at 1920x1080, inside UX1's frame
(the strip, the rail, the alert row, the needs: UX1's picks, which UX2 is building). The white labels belong to
the mockup, not the interface. Every figure is the playtest city's at month 2,406; the last section says where
each one comes from.

## Jerus's pick (2026-11-29, desk chat about 18:45)

"First image i like it, except cash is just treasury and is already n the top no? And debt id rather know debt to
gdp ratio, image two utterely loving it, lenses loving it".

- **★ A is the build, the default** (mock-01 and mock-02, the lenses' list above the zoom). B and C come back as choices (below).
- **Two changes to the right wing:**
  - **No Cash:** it repeats the strip's Treasury figure (D$187.9T in both places on mock-01). Whatever fills the
    freed space must not repeat the strip either, UX14's call.
  - **Debt to GDP is the debt's headline,** in place of "0.08 years of revenue". What is owed may stay as its small
    line. It comes from a new getter for the city's ratio, through `NationalAccounts.getDebtToGdp`, and agrees with
    the strip's GDP.
- The brief, `docs/queue/UX14.md` "Jerus's pick", has it in full. It overrides the right wing's figures below.

### More picks (2026-11-29, desk chat about 19:00)

"Yes be able to switch the stuff on the console" and "Image 3 had the best console shape and i love ticket.png image
for its wuick borrow".
- **A switchable console:**
  - each wing's figures are picked from a list, and a wing can be swapped whole;
  - C's gauges, quick build, money and debt, and maybe the lenses are the choices, so B and C come back as choices;
  - A with the changes above is the default;
  - the choice is kept in `GamePrefs`, never in a save.
- **The shape stays this study's crowned shell** (mock-01 and mock-03, `console.css` `.shell`): about 82 px at its
  ends rising to 110 px at its crown, the round knob sticking up at the centre. Jerus confirmed it on
  mock-03-debt-card.png (desk chat about 19:05): "Just to confirm, this console shape is what i want". The ticket's
  even band with its pill handle is not the shape.
- **Borrow on the console opens UX15's ticket.** The ticket's whole-page link opens UX15's A.
- The brief, `docs/queue/UX14.md`, has it in full.

## ★ The recommendation: quick build left, money and debt right, the lenses by the zoom

| ★ the console, unfolded | ★ folded, the lenses open | ★ the debt card |
|---|---|---|
| ![](mockups/mock-01-console.png) | ![](mockups/mock-02-folded.png) | ![](mockups/mock-03-debt-card.png) |

| ★ with a page open |
|---|
| ![](mockups/mock-04-with-panel.png) |

**1, the console.** A low semi-round band at the bottom centre, 1,152 px (60% of the window), about 82 px tall
at its ends and 110 at its crown, centred in the map's free width. Its two wings meet at a round knob; there is
no clock (it stays in the strip). The left wing is quick build: the advice's three picks with their counts, the
city's own last orders still on site, and *More ›*; the cursor shows a pick's line and price. The right wing is
Finances' own figures (the cash, what is owed and its years of revenue, the rating, the next maturity, the rate
the city borrows at) and three ways in: *Borrow*, *Buy back*, and the next maturity's rollover choice.

**2, folded.** A click on the knob folds the band down to a 168 px half-disc: the knob and the two wings'
icons. The map keeps its place and zoom. The lens button sits in the zoom column, above +, and opens a short
list: none, power and wires, water, each need's coverage (a chip per need), land and zoning, freight, the
districts. They tint the map by UX5's hooks.

**3, the debt card.** A click on the right wing opens it above the wing: Finances' WHEN IT FALLS DUE in small,
each piece of the city's paper (its rate, what is left, when it is due, its coupon, what closing it now would
book), the three rollover choices, *Buy back* on the piece and *Borrow*. Each opens over the map and closes back
to it; *Open in Finances › The book* is the one door into the hub.

**4, with a page open.** *More ›* opened Build's Overview in the 560 px panel. The console centres in the map
beside it (636 to 1,874 px) and keeps 43 px from the panel's edge and from the zoom column, so the panel's foot
(*Build all three*) and the zoom buttons are never under it. On a narrower map each wing sheds its last tiles and
figures first.

## The alternatives

| B: the lenses in the left wing, quick build by the zoom | C: four gauges in the right wing |
|---|---|
| ![](mockups/mock-05-b-lenses-left.png) | ![](mockups/mock-06-c-gauges.png) |

**B.** The six lenses take the left wing, one click each and always in view; quick build moves to a button in
the zoom column whose pop-up holds the same tiles. The trade: the lenses become one click, building (what a
player does most) two, and the pop-up covers the map's corner while open.

**C.** Four semicircle gauges replace money and debt: inflation against its 2% target, out of work, the budget's
balance, the policy rate. Three of the four are already in the strip, and the debt, *Borrow*, *Buy back* and the
rollover go back behind Finances' hub, the trip Jerus's lines asked to skip ("quick access to borrow screen not
finance", "quick access to debt").

**Why ★.** It is what his two lines asked for: build for quick access, and the borrow screen and the debt
without the hub. The lenses belong to the map, so they sit by its zoom; the console repeats only the strip's cash and
rating, which the debt needs beside it.

## Where every figure comes from

The playtest's city at month 2,406 (1 June 2100, 174,226 people), drawn by UX1 with `ui.PagePictures playtest
2400 1`: the same run whose map is `mockups/lib/ground-city.png`. Its 122 pictures are on the PC's scratch,
`%TEMP%\cbs-UX1-scratch\pics\playtest2400\`; those UX1 kept are in `docs/studies/ux1/pictures/`. No new run was
made.

| figures | where |
|---|---|
| cash D$187.9T, banked +D$788.3B; owed D$990.3B; rated AAA, the rate 2.37%, floor 2.36%; next due D$990.3B, Dec 2106, in 6y 6m; 0.25% abroad; rolls as the same structure, the highest yield fair + 1 pt; next month nothing falls due; the chart's D$41.5B (2100, Jul-Dec), D$1.1T (2106), everything still to pay D$1.5T | `057-finances` (the hub's figures, WHEN IT FALLS DUE, ROLLING WHAT FALLS DUE, the Borrow tile) |
| the piece: 8⅜% Dec 2106, 20-year, sold Dec 2086, 78 months left, issued at 8.40%, yields 0.90%, carried D$988.9B, coupon D$6.9B a month, if closed now −D$469.0B, −47.4% | `062-finances-the-book-every-piece` |
| 0.08 years of revenue: the one figure worked out, owed D$990.3B over twelve months of the take, D$1.0T a month (`059-finances-the-position-debt-service`); `058-finances-the-position-overview` gives the same ratio, owed 2.1% of GDP against a year of revenue at 26.5%. Finances has no getter for it yet: the build adds one or shows the hub's "2% of annual GDP" | `059`, `058` |
| the advice: 2 × Police Station $347.4B, 21 × Elementary School $2.4T, 3 × Community College $635.3B, all three ≈ $3.4T of $187.9T, each one's line, opening, land; THE CITY'S JOB and AUTOMATIC BUILDING in mockup 4's panel | `004-build-overview` |
| your last: General Cargo Terminal 30% (0 of 1 built, ~10 mo) and Elevated Highway 53% (5 of 11, ~6 mo), the city's own two sites; the Diner and Fabrication Works on site are the market's. The game keeps no list of the kinds a player last placed: the build adds one, and until a player has placed anything the wing shows its own orders on site, as here | `019-construction-sites` |
| C: inflation −3.0%, expect −1.0%, out of work 12.0% "high" (the strip); the target 2%, the policy rate 2.36%, on target it sets 3.00% | the strip, `088-bank-central-policy` |
| C: the surplus +$788.3B, 76% of what it took in | `053-government-overview` |
| the strip, the needs and the alert row | UX1's `frame.js` (`CITY`, `NEEDS_CITY`) and its mockup 9's marks, from the same run |

The scales of C's gauges are the mockup's, not figures: inflation its target ± 10 points, out of work 0-30%, the
budget's balance −100% to +100% of what it took in, the policy rate 0-15%. The lens button's icon is Lucide's
"layers", which `ui/Icons.java` does not have yet.

## Later, from the players

Not queued (Jerus, 2026-12-19, "Ya"). The player remullian's second itch.io comment asks for **map highlights by building type**: a key beside the map where clicking a type lights or unlights its buildings, with several types lit at once. It would sit with the lenses by the zoom. Still open: whether it is a new lens or a filter on every lens.

## What is here

- `mockups/`: the six mockups, each PNG beside its HTML. `lib/` holds UX1's `frame.css`, `frame.js`,
  `icons.js` and `ground-city.png`, copied unchanged, and the console's own `console.css` and `console.js`.
- To render one: Edge headless, `--headless=new --disable-gpu --user-data-dir=<a new empty folder>
  --window-size=1920,1080 --screenshot=<png> file:///<html>` (without its own profile Edge writes nothing, and
  it writes the PNG a moment after it returns).
