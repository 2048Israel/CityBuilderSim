# LandScreen.java - 3,346 lines · 163 methods · 32 constants · interface

`ham/citybuildersim/ui/LandScreen.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> The land office: whether the city has room to grow, and which ground to
> buy - since 0.7.61 round the city's map (batch J4; the project's
> spec-land.md 2.8): a head with how the city pays; the HERO ROW, the map
> (MapView, 600 x 400: the city's land and its offers hatched and numbered
> over the world, Expand to lay it over the whole window) and beside it THE
> CITY - its size in km2, its share of the world's iron, the four sides as
> chips (a side listing fewer than six with its count) and the chosen side's
> six places as rows, each its place (#), its size (its blocks on hover),
> its ground and water as a bar, its deposits, its price, its price a dry
> km2 and Buy - or, waiting for room, one muted line (0.7.69);
> then THE GROUND - the ground free now and the best N as one bar, "Buy the
> best N" over it; what the ground is worth to the city in four cards - the
> margin, the ground on top of the build, the ore and oil, who is waiting;
> the price of ground over the city's life behind "details"; and, when the
> city is short, the funding page in the same frame. (Until 0.7.60 the best
> nine of the forty offers stood as a three-by-three of cards.)
> 
> BEST VALUE is the office's best: the cheapest dry ground a square foot
> with any ore and water in it paid for inside its price (Game.landShelf()'s
> order) - Jerus's "the best one is always at the top left", the shelf's
> first card until 0.7.60; since 0.7.61 the tag on its row and on its side's
> chip, and "Buy the best N" buys the shelf's first N. It is not
> LandMarket.bestValue(), the most dry ground a dollar among the offers not
> mostly sea, which Build's shortcut buys for room (Game.bestOffer()). MOST
> ORE is LandMarket.richest() in iron.
> 
> In US dollars since 0.7.6: every offer shows its dollar price and what
> that costs in local money at today's rate, and a chip pair at the top
> chooses whether the treasury converts cash for it (the default) or pays
> out of the vault. Since 0.7.13 an offer's price is in the money the toggle
> pays in, its button stays live and, short, opens the funding page sized to
> the gap (showLandFunding()), and a control buys the best N at once
> (nextPlots()); since 0.7.61 its size is in square kilometres, and since
> 0.7.64 the ground free and the bar's figures too - under a hundredth of a
> square kilometre in square metres since 0.7.68, ground prices a square
> metre (LandManager.areaWords(), perM2()).
> 
> WHY THE REDRAW (0.7.26). Jerus, on the screens not yet redone: "the others
> are still full of text and the design could be more intuitive and fun". The
> office was a ledger round its cards - a paragraph pinned over them, a
> hand-built position bar, four statements under them - and two of its
> verdicts were wrong: a red "USED" at 90% of the ground built on, where a
> city sits for centuries with nothing waiting (it takes NEEDS YOU's GROUND
> row now, CityNeeds.ground()), and "Who is waiting", which matched a word and
> missed a sector refused at the last moment (it reads
> Game.getLandBlockedSectors() now). Nothing it said is gone: what is not on a
> card is behind an (i). The design study is the project's
> spec-land-0726.md.
> 
> What it says is worked out in methods that make no node (strip(),
> groundFigures(), cityLine(), sideChips(), sideRows(), margin(), and the
> rest), so a probe without the toolkit can read every word on a played
> city; the drawing methods lay those out. Since 0.7.137 (batch M6) it also
> words and draws the expanded map's card for buying from the map (THE CARD
> ON THE MAP: mapCard(), mapCardNode()), its rows' words and figures the
> card's. Split out of UserInterface on 2026-09-18; the rail calls
> showLandMenu(), as do Build's LAND FREE and its no-land and no-deposit
> pages, NEEDS YOU's GROUND row, HOW THE CITY IS's GROUND USED and the
> inbox's landlock notice.

**Uses:** [Palette](Palette.md) (423), [Kept](Kept.md) (348), [LandParcel](LandParcel.md) (59), [Pieces](Pieces.md) (49), [PanelPieces](PanelPieces.md) (46), [LandManager](LandManager.md) (37), [LandmassView](LandmassView.md) (31), [Game](Game.md) (25), [CityLand](CityLand.md) (23), [Resource](Resource.md) (18), [LandMap](LandMap.md) (18), [Icons](Icons.md) (17), [MapView](MapView.md) (16), [LandMarket](LandMarket.md) (16), [SectorScreen](SectorScreen.md) (14), [Money](Money.md) (12), [HistoryScreen](HistoryScreen.md) (11), [World](World.md) (7), [OreView](OreView.md) (7), [UserInterface](UserInterface.md) (6), [CityNeeds](CityNeeds.md) (6), [TileRaster](TileRaster.md) (6), [Sector](Sector.md) (5), [OilView](OilView.md) (5), [DebtQuote](DebtQuote.md) (5), [SummaryScreen](SummaryScreen.md) (4), [ForeignAccounts](ForeignAccounts.md) (3), [BuildAdvice](BuildAdvice.md) (3), [ServicesScreen](ServicesScreen.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (2)... and 14 more

**Used by (6):** [KeptBench](KeptBench.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [PanelBench](PanelBench.md), [PeopleScreen](PeopleScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 88 | THE LAND OFFICE (0.7.26) |
| 132 | · what the page remembers between draws (0.7.26) |
| 285 | THE WORDS. Everything the office says, worked out without a node - |
| 322 | · the head |
| 361 | · the ground |
| 517 | · buy the best N |
| 589 | · THE CITY AND ITS SIDES (0.7.61) |
| 893 | · what the ground is worth |
| 1060 | · details |
| 1075 | THE DRAWING |
| 1164 | · THE GROUND |
| 1295 | · THE LANDMASSES (ET5, 2026-10-25) |
| 1360 | · BUY THE BEST N (0.7.13; "the next N" until 0.7.61) |
| 1433 | · THE OFFICE IN THE PANEL (UX9, D1, 2026-12-01) |
| 1736 | · THE OFFICE IN THE PANEL, UNDER THE OFFERS (UX9, D2, 2026-12-01) |
| 1990 | · THE HERO ROW (0.7.61) |
| 2321 | · WHAT THE GROUND IS WORTH |
| 2543 | · details |
| 2574 | WHEN THE CITY IS SHORT (0.7.13), the land office's own page since 0.7.26 |
| 2973 | THE CARD ON THE MAP (0.7.137, batch M6; docs/studies/spec-earth.md 3) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 325 | `LandScreen.WHO_PAYS` | `"Investors build only on ground the city owns, and pay the city for each " + ...` | The page's (i): who pays for the ground, and who does not. |
| 334 | `LandScreen.PAY_TIPS` | `{ "Pay by converting cash", "Pay from the vault" }` | The toggle's tooltips: its 0.7.6 names, which the chips shortened. |
| 558 | `LandScreen.BEST_HEAD` | `"THE BEST OFFERS · cheapest dry ground first, from every side"` | The section's head over THE GROUND: the best N, from every side. |
| 649 | `LandScreen.NO_DRY` | `"no dry ground"` | What a row says for the price a dry km² of an offer with no dry ground in it (UX9: in words, never a dash). |
| 732 | `LandScreen.MOSTLY_SEA` | `"MOSTLY SEA"` | The tag of an offer that is mostly sea and has nothing better to be tagged for: the panel's one line for them (UX9). |
| 735 | `LandScreen.EMPTY_PLACE` | `"no room on this edge yet: it lists when the city grows here"` | A place waiting for room, as its row says it (spec-grid 2.5): one muted line where its offer would stand. |
| 738 | `LandScreen.ROW_DEPOSITS` | `2` | Deposits a row shows by name before "+N": 2... |
| 741 | `LandScreen.ROW_DEPOSIT_CHARS` | `17` | ...while their words run to no more than this many characters together, else one: 17 - "8 · 136 Mt" and "1 · 179 kt" and "+1" measured 152.8 px in the column's 158 at 9 px Plex Mono with 20, and the row's type is 10 p... |
| 879 | `LandScreen.FUND_IT` | `"Fund it ›"` | The row's action when the money is short: the Buy pill outlined, the funding page behind it (UX9: one pill form for both). |
| 888 | `LandScreen.WHOLE_FIELDS` | `" in the ground: every field of it centred in this offer, whole, paid for in ...` | What a row's tooltip says after each resource's sites and tonnes (0.7.64, batch L): an offer holds every field centred on its ground whole, all its sites and tonnes, wherever its sites lie (CityLand) - Jerus: "whole i... |
| 991 | `LandScreen.ON_TOP_INFO` | `"The ground is charged on top of the build, so a cheap building on" + " expen...` | The second card's (i), the 0.7.6 note word for word, and what the bars are. |
| 1037 | `LandScreen.ORE_INFO` | `"A mine stands on one deposit, a large one on twenty of one field, and each d...` | The Ore card's (i). |
| 1057 | `LandScreen.WAITING_INFO` | `"As of last month — the sectors decide once a month, so ground bought" + " no...` | The Waiting card's (i), the 0.7.6 note word for word. |
| 1070 | `LandScreen.DETAILS_INFO` | `"What the world asks for a square metre of ground, as each month recorded" + ...` | The chart's (i). |
| 1446 | `LandScreen.PANEL_BAR` | `96` | The width of a panel row's ground bar, px. |
| 1734 | `LandScreen.PICK_ON_MAP` | `"Pick on the map"` | The map door's words. |
| 1744 | `LandScreen.STEP_BIG` | `10` | The best N's step beyond one, as MagnitudeSteps gives a count of ten or more: its leading unit. |
| 1747 | `LandScreen.STEP_SIDE` | `28` | A stepper button's side, px: the least a hand can hit (a stepper of both forms). |
| 1750 | `LandScreen.NUMBER_FITS` | `22` | The width a best-offer segment of the ground bar needs to carry its number, px: two digits at label size and the 4 px the bar keeps either side. |
| 1753 | `LandScreen.WIDE_BAR` | `PAGE_WIDE - 100` | The width the wide page's ground bar is drawn at, about: the page's less its room and the panel's padding, for deciding whether the numbers fit. |
| 1810 | `LandScreen.NONE_LISTED` | `"No ground is listed today"` | What the best offers say with none listed on any side. |
| 2008 | `LandScreen.MAP_W` | `MapView.SMALL_W, HERO_H = MapView.SMALL_H` | The map's width and the hero row's height (spec-land 2.8). |
| 2011 | `LandScreen.HERO_GAP` | `16` | The gap between the map and THE CITY... |
| 2014 | `LandScreen.CITY_PANEL` | `657` | ...and THE CITY's width: what the content area's 1,273 px leave at 1,389 x 868 (spec-land 2.8's 657). |
| 2017 | `LandScreen.ROW_H` | `32` | A row's height: 32 px (28 in spec-land 2.8 until a short row had a second line under its price, UX9), six of them, their heads and THE CITY's inside HERO_H. |
| 2024 | `LandScreen.ROW_COLUMNS` | `{ 24, 74, 56, 158, 90, 80, 76, 58 }` | The rows' columns, in pixels: the place (#), size, ground and water, deposits, price, a dry km2, tag, button - with the gaps, CITY_PANEL. |
| 2027 | `LandScreen.ROW_GAP` | `4` | The gap between a row's columns. |
| 2030 | `LandScreen.ROW_HEADS` | `{ "#", "size", "ground", "deposits", "price", "a dry km²", "", "" }` | The rows' column names. |
| 2362 | `LandScreen.WORTH_CARD` | `"-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";" + "...` | A worth card's style, its edge's colour last. |
| 2628 | `LandScreen.ABROAD_INFO` | `"Issued abroad; the dollars are in reserve, and the " + "vault pays for the l...` | The dollar offers' (i), the 0.7.13 note word for word. |
| 2993 | `LandScreen.MAP_CARD_W` | `320` | The map's card, its width: 320 px, the pay toggle's wrap (payToggle()), so the toggle lies on one line in it. |
| 2996 | `LandScreen.MAP_CARD_PAD` | `12` | The map's card's padding, a side: the hover card's 9 px, and 3 more for the buttons' edges. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 84 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 127 | `int nextCount` | How many offers the best-N control buys; kept across redraws, held inside 1..listed. |
| 130 | `boolean detailsOpen` | Whether "details" is open; kept while the game runs, as the page's place is. |
| 144 | `private double freeBeforeBuying` | The ground free just before the purchase being drawn, or NaN: the solid segment grows from it. |
| 147 | `private int depositsBeforeBuying` | The deposits owned just before it, or -1: the Ore card pops the difference. |
| 150 | `private java.util.Set<Integer> lastShelf` | The plot ids on the shelf at the last draw, or null before the first. |
| 153 | `private int newAbove` | An offer whose id is above this is NEW (ids only grow: LandMarket's next id)... |
| 156 | `private int newMonth` | ...in this month only. |
| 159 | `private int shownMonth` | The month, the rate and the world's dollar price at the last draw: what the month's pop compares. |
| 160 | `private double shownRate` |  |
| 163 | `private Region waitingCard` | The waiting card as last drawn, for the strip's click to scroll to. |
| 166 | `private MapView map` | The map, the small view's and Expand's (MapView); made the first time the office is drawn, as the toolkit is up by then. |
| 169 | `int side` | The side whose six places the rows show (0 north, 1 east, 2 south, 3 west), -1 until the office's best decides it; and the offer picked on it, its place (0 to 5), or -1. |
| 176 | `final Kept.Pool pool` | The land office's kept nodes (Kept; study UP4, KP2): the office, the funding page and the page for when the city fell short are one screen's three pages, so one pool serves them, and going from one to another is an ar... |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 81 | 3266 | **type** `final class LandScreen` | The land office: whether the city has room to grow, and which ground to buy - since 0.7.61 round the city's map (batch J4; the project's spec-land.md 2.8): a head with how the city pays; the HERO ROW, the map (MapView... |
| 86 | 1 | `LandScreen(UserInterface ui)` |  |

### THE LAND OFFICE (0.7.26) (lines 88-131)

### what the page remembers between draws (0.7.26) (lines 132-284)

| line | len | member | says |
|---:|---:|---|---|
| 179 | 14 | `void forget()` | A new city or a load: nothing on its shelf is new to the player, nothing has just been bought, and nothing of the last city's page is kept. |
| 195 | 3 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): the best-N control's count is an order's. |
| 199 | 21 | `void showLandMenu()` |  |
| 229 | 8 | `void drawOffice(Next next)` | The office itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |
| 239 | 20 | `private void drawWideOffice(Next next)` | The wide office: the head, the hero row with the map in it, the best N, the ground, what it is worth and the details. |
| 266 | 13 | `void noteShelf()` | NEW, worked out: when the shelf's ids differ from the last draw's, the plots above the last draw's highest id arrived since - the refill after a purchase (LandManager.buyParcel() refills the window at once). |
| 281 | 3 | `boolean isNew(LandParcel p)` | Whether this plot came onto the shelf since the player last saw it, this month. |

### THE WORDS. Everything the office says, worked out without a node - (lines 285-321)

| line | len | member | says |
|---:|---:|---|---|
| 292 | 1 | `String here()` | The city's sign. |
| 295 | 1 | `String local(double thousandsPerSqFt)` | A ground price, kept a square foot, a square metre in the city's money: "$501" (a square foot's $46.52; since 0.7.68, Money.groundPrice()). |
| 298 | 1 | `static String dollars(double thousandsPerSqFt)` | ...in the world's: "US$264.15". |
| 301 | 3 | `String signedLocal(double thousandsPerSqFt)` | A ground price a square metre with its direction: "+$314", "−$33.37". |
| 306 | 4 | `double houseSqFt()` | The House's plot, in square feet: what "room for N houses" divides by; 0 if the catalogue has none. |
| 312 | 6 | `String room(double sqFt)` | "room for 1,209 houses", or "" when there is no House to count in. |
| 320 | 1 | `static String plots(int n)` | Some plots, as the office's notes say them: "The plot", "5 plots". |

### the head (lines 322-360)

| line | len | member | says |
|---:|---:|---|---|
| 329 | 3 | `String[] payNames()` | The pay toggle's two chips: "Convert D$" and "From the vault". |
| 342 | 18 | `String[] payCaption()` | The line under the toggle, and the whole sentence behind its (i) - the "how" sentence (0.7.6; its vault half 0.7.13's), word for word: converting, "D$0.7072 per US$ · vault US$6.8M untouched"; from the vault, "vault h... |

### the ground (lines 361-516)

| line | len | member | says |
|---:|---:|---|---|
| 364 | 1 | **type** `record Cell(String label, String value, String note, String tone)` | One cell of THE GROUND's strip: its label, its figure, its line, and the figure's colour. |
| 373 | 23 | `Cell[] strip()` | The four cells. |
| 398 | 9 | `List<LandParcel> nextShelf(Next next)` | The offers "the best N" buys, in the shelf's order. |
| 416 | 11 | `String[] groundFigures(Next next)` | The big figures beside the strip: the ground free and what it holds, then what the best N would leave free - "0.0301 km² free", "room for 40 houses", "→ 3.49 km² free after the best 5", "room for 4,704 houses" (square... |
| 433 | 13 | `List<String> reliefLines()` | What the city's relief asks of its ground (ET2), one line for each kind it owns, empty for a city whose ground is all flat: the steep ground only a works may stand on and how much of it works stand on, then the foothi... |
| 452 | 3 | `List<String> officeLines()` | What the office charges for each class of ground (ET3, spec-earth2-terrain 5.3), one line for each class the city owns or the shelf offers, empty while neither has any foothill or steep ground: LandClassView's words, ... |
| 457 | 8 | `double groundScale(Next next)` | The bar's scale: the ground free and the best N together. |
| 472 | 3 | `List<Segment> groundSegments(Next next, java.util.function.IntFunction<Runnable> go)` | The bar's segments: the ground free, solid pink; then the best N, each a ghost in the light pink, numbered in the shelf's order, with a sand stripe where it holds ore, its side and place, size and price on hover, and ... |
| 477 | 23 | `List<Segment> groundSegments(Next next, java.util.function.IntFunction<Runnable> go, boolean numbered)` | ...numbered only when `numbered`: a bar whose best-offer segments are too narrow for their numbers (bestNumbered()) carries none. |
| 502 | 5 | `List<Tick> groundTicks()` | The bar's one tick: NEEDS YOU's line, the free ground under which the GROUND row is listed. |
| 509 | 1 | `private static String usdPaid(double thousands, int n)` | What this many plots are asked for in US$ (Money.paid()): one's is a price, several's a total. |
| 512 | 4 | `String priceInToggle(LandParcel p)` | A plot's price in the money the toggle pays in: "D$149.7M" converting, "US$211.7M" from the vault. |

### buy the best N (lines 517-588)

| line | len | member | says |
|---:|---:|---|---|
| 528 | 2 | **type** `record Next(int n, int listed, List<Integer> ids, String total, String totalTone, String other, Pieces.Pres...` | What "Buy the best N" buys and says: how many, out of how many listed, their ids, the total in the toggle's money (neutral, red only when no way pays without debt - canAffordLandParcels()), the other money small, the ... |
| 531 | 25 | `Next next()` |  |
| 566 | 15 | `String offerInfo()` | The section's (i): the twenty-four offers, six a side, place by place; how the office ranks them (BEST VALUE, the best N); and the blocks every offer is made of, as LandMarket lists them (0.7.67: whole blocks of the c... |
| 583 | 5 | `static String blockSide(int level)` | A block's side in words (0.7.69): metres under a kilometre - "120 m", "960 m" - and kilometres from it - "1.92 km", "245.76 km" - exact, as a block is 2^level plots of World.PLOT_M. |

### THE CITY AND ITS SIDES (0.7.61) (lines 589-892)

| line | len | member | says |
|---:|---:|---|---|
| 602 | 5 | `static String km2Figure(double km2)` | A size in km2 as THE CITY writes it: a decimal from 1 km2 up, grouped - "107.8", "1,760,034.2" - three figures under it, "0.312". |
| 609 | 3 | `String cityLine()` | THE CITY's size, the land's five areas but forest: "107.8 km² · 89.6 dry · 0 fresh · 18.2 sea" (spec-land 2.8) - and since 0.7.109 (Z2), with a zone standing, the zones' sizes: "· 3.2 zoned" (ZoningView's ZONED). |
| 614 | 3 | `String cityKm2()` | The city's size as the panel's first figure writes it: "107.8 km²". |
| 619 | 7 | `String cityParts()` | ...and the rest of cityLine(), what the size is made of, the note under that figure: "89.6 dry · 0 fresh · 18.2 sea", and "· 3.2 zoned" with a zone standing. |
| 628 | 8 | `String worldLine()` | The world's line: "of the world's 1.12 Pt of iron, the city owns 0.0000452%" - its share of the world's tonnes, to three figures. |
| 638 | 1 | `String inToggle(double usdThousands)` | Thousands of US dollars in the money the toggle pays in: as listed from the vault, at today's rate converting. |
| 641 | 1 | `String priceInToggle(double usdThousands)` | ...a price of one: of a plot, of a km². |
| 643 | 4 | `private String inToggle(double usdThousands, java.util.function.DoubleFunction<String> abroad, java.util.function.DoubleFunctio...` |  |
| 652 | 3 | `String perDryKm2(LandParcel p)` | An offer's price a dry km2, in the toggle's money: "D$5.6M"; NO_DRY with no dry ground. |
| 657 | 7 | `static LandParcel cheapestDry(List<LandParcel> offers)` | The cheapest dry ground of these offers, by the price of a dry km², or null when none has any dry ground. |
| 666 | 6 | `LandParcel cheapestDry()` | The cheapest dry ground on the market, every side, or null when none has any. |
| 674 | 4 | `LandParcel officeBest()` | The office's best offer, the shelf's first (BEST VALUE), or null with nothing listed. |
| 680 | 6 | `void chooseSide()` | The side shown before the player picks one: the office's best's, or the north. |
| 693 | 1 | **type** `record SideChip(int side, String name, String label, int listed, String best, boolean bestValue, String tip)` | One side's chip: the side, its name and the chip's words - the name, and since 0.7.69 " · N" when it lists fewer than six (spec-grid 2.5, "North · 4") - how many it lists, its cheapest dry ground a km2 in the toggle's... |
| 695 | 18 | `List<SideChip> sideChips()` |  |
| 715 | 1 | **type** `record DepositWords(String colour, String words, String tip)` | A deposit on a row: its resource's colour, its sites and amount - "3 · 38.4 Mt" - and the tooltip's line. |
| 727 | 3 | **type** `record Row(LandParcel parcel, String place, String km2, String sizeTip, double dry, double fresh, double se...` | One place as its row: its offer, its number (LandParcel.number(): 1 to 24 across the city, LM1), its size in km2 and the size's tooltip - its blocks and its ground (0.7.69, spec-grid 2.5) - its dry, fresh and sea shar... |
| 744 | 10 | `List<Row> sideRows(int side)` | A side's six places, 1 to 6: its offers, and a place waiting for room as its one muted line. |
| 756 | 6 | `Row emptyRow(int side, int at)` | A place waiting for room: its number, EMPTY_PLACE, and a tooltip naming it. |
| 769 | 10 | `static String sizeWords(LandParcel p)` | An offer's size, its blocks and its ground (0.7.69, spec-grid 2.5): "1 × 2 blocks of 120 m · 0.0288 km² · 0.0273 dry, 0.0015 fresh" - its blocks across and out, each part in its whole's unit (LandManager.partFigure())... |
| 781 | 3 | `static List<DepositWords> depositWords(java.util.function.ToIntFunction<Resource> sites, java.util.function.ToDoubleFunction<Re...` | Each resource in fields that ground holds - its colour, its sites and amount, the tooltip's line - in Resource's order: a row's (one offer's), and since 0.7.137 the map's card's (several summed, LandMap.card()). |
| 792 | 13 | `static List<DepositWords> depositWords(java.util.function.ToIntFunction<Resource> sites, java.util.function.ToDoubleFunction<Re...` | ...with a typed resource's sites by type on its tooltip's line (0.7.142, batch I13; spec-materials 5's I13 row, "the land office's hover - field types"): "Iron ore: 3 sites, 38.4 Mt - 2 hematite, 1 magnetite", off Cit... |
| 807 | 8 | `static String typeWords(Resource r, long[] byType)` | A typed resource's sites by type, each with any: "2 hematite, 1 magnetite", "4 limestone"; "" with none. |
| 817 | 8 | `static long[] typesOn(CityLand land, List<LandParcel> parcels, Resource r)` | The sites of each type of a resource several offers hold together (0.7.142): CityLand.sitesOnByType() summed. |
| 826 | 3 | `Row row(LandParcel p, LandParcel office, LandParcel richest)` |  |
| 831 | 46 | `private Row row(LandParcel p, LandParcel office, LandParcel richest, java.util.Map<Resource, long[]> fieldTypes)` | The map's one-offer row uses its complete worker answer, as its aggregate deposit line does (MWT2). |
| 891 | 1 | **type** `record TagWords(String text, String colour)` | A tag's words and colour. |

### what the ground is worth (lines 893-1059)

| line | len | member | says |
|---:|---:|---|---|
| 896 | 1 | **type** `record BarWords(String name, String figure, String colour, double share)` | One of a card's bars: its name, its figure, its colour and its share of the card's scale. |
| 906 | 2 | **type** `record Margin(BarWords world, BarWords investors, String chip, String chipTone, String lastMonth, String in...` | The Margin card: the world's price today and what investors pay, on one scale; the margin; what investors paid for ground last month (NationalAccounts.getLandSales() - LandManager's own month's flow is cleared at the ... |
| 918 | 7 | `String partsWords()` | THE WORLD'S PRICE, IN ITS PARTS (0.7.55): the founding's dollars, what US prices have done since, and the premium for the city's crowding - "US$7.53 × 1.14 US prices × 104 crowding: 5,684 people a km² of the city's la... |
| 927 | 3 | `static String times(double multiple)` | A multiple as the land office writes it: "×1.65", "×36.0", "×104", "×30.7k". |
| 931 | 32 | `Margin margin()` |  |
| 965 | 1 | **type** `record OnTop(String name, double ground, double build, String words, String share)` | One stacked bar on the second card: the building, its ground and its build, and the ground's share. |
| 972 | 17 | `List<OnTop> onTop()` | On top of the build: a House's plot and a food plant's (the Bakery's) at what investors pay today, each against the building's own cash cost - "House: ground D$372k · build D$266k · 58%". |
| 997 | 1 | **type** `record Ore(String deposits, String tonnes, String mines, boolean undug, String popped, String oil)` | The Ore card: iron's deposits, tonnes, those under mines (since 0.7.124 the sites the mines take, a large mine's twenty: Game.minesCommitted()), whether ore lies undug, and the oil (0.7.61); the other ores are otherOr... |
| 999 | 14 | `Ore ore()` |  |
| 1019 | 1 | **type** `record OreLine(String name, String deposits, String tonnes, String mines, boolean undug, String undugWords,...` | One of the Ore card's other ores (I13-L): coal, stone, copper or uranium, where the city owns a site of it - its name, its deposits and tonnes, the sites its mines take, whether it lies undug and the words for that, a... |
| 1022 | 13 | `List<OreLine> otherOres()` | The other ores the city's ground holds, each as the card words it; none while the city owns only iron (OreView.ores() past its first row). |
| 1047 | 8 | `List<String> waitingNames()` | The sectors waiting on ground, by name: Game.getLandBlockedSectors(), as the sector pages and the inbox read it. |

### details (lines 1060-1074)

| line | len | member | says |
|---:|---:|---|---|
| 1063 | 5 | `String spentLine()` | The line under the chart: what the city has paid the world for ground, and how much of it the vault paid. |

### THE DRAWING (lines 1075-1163)

| line | len | member | says |
|---:|---:|---|---|
| 1083 | 14 | `private Label doorTitle(String text)` | UserInterface.pageTitle()'s title - the building area's swatch before it (the land office is on the building tab), strong, padded - with the hand a way back has, written once. |
| 1105 | 29 | `HBox head(String sub)` | The head: "Land office" with the building area's swatch and the page's (i), and at the right the pay toggle with its line, and "‹ Build". |
| 1136 | 14 | `javafx.scene.layout.FlowPane payChips()` | The pay toggle's two chips, applied at once and saved with the city: the wide head's and the panel's. |
| 1152 | 11 | `VBox payToggle()` | The pay toggle, applied at once and saved with the city, and the line under it with its (i). |

### THE GROUND (lines 1164-1294)

| line | len | member | says |
|---:|---:|---|---|
| 1171 | 103 | `VBox groundPanel(Next next)` | THE GROUND: the strip and the big figures, then the bar and its scale - one panel, the shape of Construction's builders' gauge. |
| 1276 | 3 | `static HBox ghostSwatch(String colour, String name)` | A key's swatch for a ghost: tinted and outlined as the ghost is drawn. |
| 1281 | 13 | `static HBox ghostSwatch(String colour, String name, int size)` | ...with its words in a size of the caller's. |

### THE LANDMASSES (ET5, 2026-10-25) (lines 1295-1359)

| line | len | member | says |
|---:|---:|---|---|
| 1298 | 8 | `static String toneColour(LandmassView.Tone tone)` | A table cell's tone as a colour. |
| 1313 | 15 | `VBox landmassesTable()` | The city's ground by landmass, a row each in SectorScreen.oilTable()'s shape: its dry ground, its free ground (the linked landmasses share one figure, an island no port links says its own and "only a port"), the termi... |
| 1330 | 17 | `private void landmassRow(javafx.scene.layout.GridPane t, LandmassView.Line l, int row)` | One landmass's two grid rows, a rule and its cells, from grid row `row` of the table. |
| 1349 | 10 | `private void scrollTo(javafx.scene.Node target)` | The page brought to a card: the menu's scroller set so it sits near the top. |

### BUY THE BEST N (0.7.13; "the next N" until 0.7.61) (lines 1360-1432)

| line | len | member | says |
|---:|---:|---|---|
| 1372 | 22 | `HBox nextPlots(Next next)` |  |
| 1396 | 12 | `HBox receiptLine(String receipt)` | This month's receipt, under ON OFFER: a pink tick and the receipt, wrapped rather than cut. |
| 1417 | 9 | `void buyOrFund(List<Integer> ids)` | Buys these plots the way the toggle pays, or - the city short - opens the funding page for them. |
| 1428 | 4 | `void rememberBeforeBuying()` | What a purchase is measured against when the page is drawn after it. |

### THE OFFICE IN THE PANEL (UX9, D1, 2026-12-01) (lines 1433-1735)

| line | len | member | says |
|---:|---:|---|---|
| 1449 | 26 | `private void drawPanelOffice(Next next)` | The panel form: PanelPieces' head (the figures, the alarm) over a body that scrolls. |
| 1477 | 4 | `boolean pricesTurned()` | The month moved the rate: a row's price in local money pops, as a card's did (0.7.26). |
| 1487 | 17 | `List<PanelPieces.Figure> panelFigures()` | The panel's figures, each the page's own today: the city's size and what it is made of (cityLine(); the world's iron share on hover, worldLine()), the ground free with its verdict (strip()), the offers on the market w... |
| 1506 | 3 | `private String waitingTone()` | What waiting on ground is coloured (UX17): the ground's own verdict, amber at least - the Land alert's, which says who waits, and the sidebar's circle's. |
| 1511 | 6 | `String alarmWords()` | The alarm, one sentence, or null: who waits for room (waitingNames()), or that no ground is free (CityNeeds.ground()'s verdict); the panel's first row after the figures. |
| 1519 | 6 | `private VBox panelPay()` | The pay toggle as chips, and its line - what it costs and what is held - on a row of its own under them. |
| 1527 | 9 | `private javafx.scene.layout.GridPane panelSides()` | The four sides as tabs: its name and, when it lists fewer than six, its count; under it its cheapest dry ground a km², or in words that it has none. |
| 1537 | 25 | `private VBox sideTab(SideChip c)` |  |
| 1567 | 20 | `VBox panelOffers(List<Row> rows, boolean turned)` | The chosen side's offers: a row each, but those that are mostly sea (nothing else to say of them, and not the one picked) come together as one muted line with the cheapest of them - their figures on its tooltip - and ... |
| 1589 | 13 | `static String shareWords(Row r)` | An offer's ground in words, its parts that it has, adding to 100%: "88% dry · 12% sea". |
| 1604 | 21 | `static int[] wholePercents(double...shares)` | Whole percents of these shares that add to 100 (the largest remainder takes what rounding leaves); all 0 when the shares are. |
| 1627 | 65 | `HBox panelRow(Row r, boolean turned)` | One offer as a row of the panel: hover lights it on the map, a click picks it; its price and its one pill at the right. |
| 1694 | 15 | `HBox seaLine(List<Row> sea)` | The offers that are mostly sea, together: how many and the cheapest's price, each one's figures on the tooltip. |
| 1711 | 16 | `HBox waitingLine(List<Row> waiting)` | The places waiting for room, together, in one muted line. |
| 1729 | 3 | `HBox mapDoor()` | The door to the map's buying tools - what Expand opens: the picks, the card, Buy beside the ground. |

### THE OFFICE IN THE PANEL, UNDER THE OFFERS (UX9, D2, 2026-12-01) (lines 1736-1989)

| line | len | member | says |
|---:|---:|---|---|
| 1756 | 23 | `private Button stepButton(String words, boolean on, String tip, int to)` | One button of the best-N stepper: bordered, STEP_SIDE high, its words in the head's colour while it may be pressed; a press sets the count to `to` and draws again. |
| 1784 | 15 | `HBox bestStepper(Next next)` | The best-N stepper of both forms: "−" and "+" as bordered buttons, the count between them in the figure font, and from ten on a step of ten each side (a count's leading unit, MagnitudeSteps). |
| 1801 | 7 | `private Pieces.ActionButton bestBuy(Next next)` | "Buy the best N" (or "... |
| 1813 | 29 | `VBox panelBest(Next next)` | THE BEST OFFERS in the panel: its heading, the stepper beside the total in the toggle's money and the other money, the gap in words when short, and the button across the width. |
| 1847 | 5 | `boolean bestNumbered(Next next, double scale, double width)` | Whether every one of the best N's segments is wide enough for its number on a bar `width` px across: all are numbered or none is, and the key says "the best N" either way, so a bar is never half numbered and a number ... |
| 1854 | 5 | `private Label groundLine(String words, String tone)` | One of the ground card's muted lines (the relief, the office's classes, an island's warning), a gap above it. |
| 1865 | 54 | `VBox panelGround(Next next)` | THE GROUND in the panel, one card: the ground free and what it holds, what the best N would leave, the relief's lines and the islands' warnings, then the bar at the card's width - the free ground solid, the best N as ... |
| 1921 | 3 | `String bestKey(Next next)` | The ground bar's key for the best N: the offer, or "the best 5, cheapest dry ground first" (both forms'). |
| 1926 | 6 | `List<PanelPieces.Figure> panelStrip()` | The strip's figures the figures row does not hold - who waits for ground, what the world asks, what investors pay - each with its note. |
| 1934 | 4 | `boolean oreEmpty()` | Whether the city owns no ore and no oil: its card would say only "none". |
| 1943 | 10 | `VBox panelWorth()` | WHAT THE GROUND IS WORTH in the panel: the Margin and On-top cards as the wide page's, one under the other, and the Ore and Waiting cards as well - or, with no ore or oil owned and no sector waiting, one line each in ... |
| 1955 | 16 | `VBox panelLandmasses()` | The city's ground by landmass in the panel: a card each - its name and dry ground, then its free ground, its ports and whether it is linked - or null for a city on one. |
| 1973 | 16 | `VBox panelDetails()` | The details' fold in the panel: "details ▸", and open the world's price of ground over the city's life as a chart at the card's width, with what the city has paid. |

### THE HERO ROW (0.7.61) (lines 1990-2320)

| line | len | member | says |
|---:|---:|---|---|
| 2032 | 13 | `HBox hero()` |  |
| 2051 | 3 | `void ensureMap()` | The map, made the first time it is asked for. |
| 2056 | 4 | `MapView mapView()` | The map, made if it is not yet: the frame's ground (UX2; Frame) and the office's hero are the one MapView. |
| 2062 | 3 | `void officeLeft()` | The office is off the screen (UserInterface.clearMenu()): no offer stays lit for a row the pointer was on as its page was torn down, whose exit nobody hears. |
| 2067 | 3 | `void expandMapOn(MiniMapFrame.Box box)` | The map over the window on a box of plots (0.7.134: the minimap's click, UserInterface.openMapOn()), once the office is drawn. |
| 2072 | 3 | `void replayMapChanged()` | A replay's quick step swapped the city's map (TR1, ReplayMode): the office's map, small or over the window, draws it. |
| 2077 | 5 | `void picked(int side, int place)` | The map picked a side, and an offer's place on it (-1 for none): its rows, the offer's lit. |
| 2084 | 17 | `VBox cityPanel()` | THE CITY, its sides, and the chosen side's offers. |
| 2103 | 37 | `javafx.scene.layout.FlowPane sideChipsNode()` | The four sides as Pieces' chips, each its cheapest dry ground a km2 after its name - and its count when it lists fewer than six - and BEST VALUE on the best's side. |
| 2142 | 17 | `VBox rowsNode(List<Row> rows, boolean turned)` | The rows: the column names, then the side's six places, 1 to 6; `turned`, their local prices pop. |
| 2161 | 6 | `private static Region column(Region cell, int c)` | A cell held to its column's width. |
| 2169 | 59 | `HBox rowNode(Row r, boolean turned)` | One offer's row: hover lights it on the map, a click picks it, its button buys it or opens the funding page; a place waiting for room, its muted line. |
| 2230 | 20 | `HBox groundBar(Row r, double width)` | An offer's ground as a bar of its dry, fresh and sea shares at their colours, `width` px across (a row's, in either form). |
| 2252 | 23 | `HBox depositsNode(Row r)` | A row's deposits: each its colour's dot and its sites and tonnes at 10 px, and "+N" for the rest. |
| 2277 | 7 | `static Label tag10(String text, String colour)` | A tag at 10 px: Pieces.tag() is 9.5 (UX9: no type under 10 on the office's pages). |
| 2290 | 16 | `Button buyPill(Row r, boolean roomy)` | The row's one action, a pill in the building pink (UX9): "Buy" filled; where the money is short the same pill outlined, "Fund it ›", its reason - "short D$5.2M" - on the row; its press buys the offer or opens the fund... |
| 2308 | 12 | `HBox emptyRowNode(Row r)` | A place waiting for room (spec-grid 2.5): its number, then EMPTY_PLACE across the rest of the row, muted. |

### WHAT THE GROUND IS WORTH (lines 2321-2542)

| line | len | member | says |
|---:|---:|---|---|
| 2324 | 11 | `javafx.scene.layout.GridPane worthCards()` | The four cards, a quarter of the page each. |
| 2337 | 3 | `VBox worthCard(String svg, String colour, String name, String info, javafx.scene.Node...body)` | A worth card's frame: its icon square, its name and its (i), then what it says. |
| 2342 | 18 | `VBox worthCardIn(java.util.function.Function<VBox, String> style, String svg, String colour, String name, String info, javafx.s...` | ...in the style `style` gives once the card is made (KP2b: the ore card's, a door's look, chosen from its hover): written once, not written plain and then again. |
| 2366 | 14 | `VBox namedBar(BarWords w)` | One labelled bar on a worth card: its name and figure on a line, the bar under them. |
| 2381 | 22 | `VBox marginCard()` |  |
| 2404 | 27 | `VBox onTopCard()` |  |
| 2432 | 44 | `VBox oreCard()` |  |
| 2478 | 26 | `VBox oreBlock(OreLine l)` | One of the other ores on the Ore card (I13-L): its figures in two lines, a warning where nothing is digging it, and a click to the industry that digs it. |
| 2505 | 37 | `VBox waitingCard()` |  |

### details (lines 2543-2573)

| line | len | member | says |
|---:|---:|---|---|
| 2546 | 6 | `private Label detailsToggle()` | The fold's words, "details ▸" or "details ▾": a click opens and closes what is under it, in either form. |
| 2554 | 19 | `VBox details()` | "details ▸": the world's price of ground over the city's life, and what the city has paid for it. |

### WHEN THE CITY IS SHORT (0.7.13), the land office's own page since 0.7.26 (lines 2574-2972)

| line | len | member | says |
|---:|---:|---|---|
| 2603 | 1 | **type** `record Funding(String priceLine, String heldWords, String gapMoney, double held, double gap)` | What the funding page's card says: the price, what is held, the gap in money, and the bar's two parts. |
| 2605 | 21 | `Funding funding(List<Integer> ids)` |  |
| 2633 | 2 | **type** `record Offer(String name, String info, DebtQuote quote, String rate, String tone, String ending, Pieces.Pre...` | One loan on the funding page, worded - what Pieces.offerCard() draws: its name, its (i), its quote, the rate's words and colour, its ending, its button (a Pieces.Press since 0.7.34: the purchase, and the paper under i... |
| 2637 | 5 | `String buyWords(List<Integer> ids)` | What the funding page's buttons buy (0.7.34): "Buy · D$1.0B" for a plot, "Buy 5 plots · D$9.8B" for several, in the money the toggle pays in. |
| 2653 | 61 | `List<Offer> offers(List<Integer> ids)` | The loans the funding page offers for these plots, in the build page's order - the bond, then the note: converting, in local money for the cash gap; from the vault, in dollars on the world's curve for the vault's gap,... |
| 2715 | 9 | `void showLandFunding(List<Integer> ids)` |  |
| 2730 | 7 | `void drawFunding(List<Integer> ids)` | The funding page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |
| 2742 | 24 | `private void drawPanelFunding(List<Integer> ids)` | The funding page in the panel (UX9, D2): no title head - the path line has its crumbs and Back - the summary at the panel's width, the ways to pay stacked as cards (a loan's card as the wide page's, every line of it) ... |
| 2768 | 4 | `private VBox loanCard(Offer o)` | One loan of the funding page as its card: the offer's words and figures, its button, and the red line where the auction sold too little. |
| 2774 | 7 | `private VBox shutCard()` | The red card for a vault paying while nobody abroad will lend the dollars: why, and that only what the city holds can pay. |
| 2783 | 10 | `private VBox notEvenCashCard()` | The card that says the cash does not cover the rest either, where the vault is short and no window abroad is open. |
| 2795 | 43 | `private void drawWideFunding(List<Integer> ids)` | The funding page wide: the head, the summary, the loans side by side and Cancel. |
| 2840 | 25 | `VBox fundingSummary(Funding f)` | The funding page's summary: what the plots cost, what the city holds and by how much it falls short, the held and the gap as one bar across the width. |
| 2870 | 23 | `VBox topUpCard(List<Integer> ids)` | The third way, from the vault: what the vault holds, the rest converted from cash - no debt. |
| 2895 | 3 | `Pieces.Press topUpPress(List<Integer> ids)` | The third way's button (0.7.34): the purchase, and what it takes - the 0.7.13 button's words, under it. |
| 2907 | 14 | `private void buyOnTheLoan(List<Integer> ids, String paper)` | The money is in: the plots are bought, each as its own button would buy it, and whatever the purchase answers is shown - the build screen's rule that a refusal nobody reads is a silent one (BuildScreen.goAhead()). |
| 2923 | 3 | `void showFellShort(String paper, int bought, int asked)` | The page for when the city fell short, kept as the funding page is: what buyOnTheLoan() opens, and the walk's pictures and checks. |
| 2932 | 7 | `void drawFellShort(String paper, int bought, int asked)` | The page for when the city fell short, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs kept and built new. |
| 2941 | 10 | `private void drawWideFellShort(String paper, int bought, int asked)` | The fell-short page wide: the head, the red card and the way back. |
| 2953 | 9 | `private void drawPanelFellShort(String paper, int bought, int asked)` | The fell-short page in the panel: no title head (the path line has the crumbs and Back), the card and the way back. |
| 2964 | 8 | `private VBox fellShortCard(String paper, int bought, int asked)` | What the city fell short with, as the red card says it: the paper issued, how many plots were bought of those asked, and that nothing more was spent. |

### THE CARD ON THE MAP (0.7.137, batch M6; docs/studies/spec-earth.md 3) (lines 2973-3346)

| line | len | member | says |
|---:|---:|---|---|
| 3015 | 4 | **type** `record MapCard(List<Integer> ids, LandParcel first, String title, TagWords tag, List<LandParcel> chips, Str...` | What the map's card says for some picks, worked out without a node: the picks still listed and the first of them, the title (the place, or "3 offers") and one offer's tag, the chips of several, the size, the ground's ... |
| 3021 | 3 | `MapCard mapCard(List<Integer> picks)` | The card for these picks, or null with none of them listed. |
| 3026 | 59 | `MapCard mapCard(List<Integer> picks, java.util.Map<Resource, long[]> fieldTypes)` | A map card with the worker's complete field-type counts; the rest reads the current city's records (MWT2). |
| 3087 | 7 | `static String sizeWords(LandMap.Card c)` | Several offers' size as one: "0.0864 km² · 0.0819 dry, 0.0045 fresh" - sizeWords()' ground, its parts in the whole's unit. |
| 3096 | 5 | `void mapCardPress(MapCard m, MapView map)` | What the card's main button - and Enter - does: buy them, or short issue the bond and buy them, or with no loan on offer open the funding page. |
| 3103 | 141 | `VBox mapCardNode(MapCard m, MapView map)` | The card as a node, its buttons the map's (MapView): the drawing of mapCard(). |
| 3246 | 32 | `VBox mapReceiptNode(String title, List<int[]> places, MapView map)` | A purchase made from the map, its receipt by the ground (spec-earth 3.1, board 6): what was bought - its title and its places, side and place - drawn as the office's receipt, the city's size now and each place listing... |
| 3280 | 7 | `VBox mapPricingNode(String title, MapView map)` | The picked-ground card while a worker measures it: the ordinary frame and close button, no purchase yet (WN5c). |
| 3289 | 4 | `VBox mapReadingNode(MapView map)` | The offer's card while its fields are being read; no offer figures or action are shown half-read (MWT2). |
| 3295 | 21 | `private VBox mapCardFrame(String title, MapView map)` | The card's frame: its width and padding, a title line with a close at its right. |
| 3318 | 5 | `String mapHeadMoney()` | The money the map's head shows, as the pane covers the window's header (spec-earth 6.1): the cash, and paying from the vault its dollars first. |
| 3325 | 21 | `javafx.scene.layout.FlowPane mapPayChips(MapView map)` | The pay toggle on the map, its head's and its card's: the office's chips, applied at once - the office drawn again under the map, which stays - and the map told; the caller sets where they wrap. |

