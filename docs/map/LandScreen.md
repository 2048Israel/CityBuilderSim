# LandScreen.java - 3,592 lines · 188 methods · 34 constants · interface

`ham/citybuildersim/ui/LandScreen.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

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
> (next(), on the best buy's card since UX21); since 0.7.61 its size is in square kilometres, and since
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
> groundFigures(), cityLine(), sideChips(), onShow(), margin(), and the
> rest), so a probe without the toolkit can read every word on a played
> city; the drawing methods lay those out. Since 0.7.137 (batch M6) it also
> words and draws the expanded map's card for buying from the map (THE CARD
> ON THE MAP: mapCard(), mapCardNode()), its rows' words and figures the
> card's. Split out of UserInterface on 2026-09-18; the rail calls
> showLandMenu(), as do Build's LAND FREE and its no-land and no-deposit
> pages, NEEDS YOU's GROUND row, HOW THE CITY IS's GROUND USED and the
> inbox's landlock notice.

**Uses:** [Palette](Palette.md) (384), [Kept](Kept.md) (324), [Pieces](Pieces.md) (65), [LandParcel](LandParcel.md) (61), [PanelPieces](PanelPieces.md) (52), [GapFunding](GapFunding.md) (45), [LandManager](LandManager.md) (36), [LandmassView](LandmassView.md) (28), [CityLand](CityLand.md) (23), [Game](Game.md) (19), [MapView](MapView.md) (18), [Icons](Icons.md) (18), [Resource](Resource.md) (18), [LandMap](LandMap.md) (18), [LandMarket](LandMarket.md) (17), [SectorScreen](SectorScreen.md) (14), [ZoningScreen](ZoningScreen.md) (13), [HistoryScreen](HistoryScreen.md) (10), [Money](Money.md) (9), [World](World.md) (7), [OreView](OreView.md) (7), [CityNeeds](CityNeeds.md) (6), [TileRaster](TileRaster.md) (6), [UserInterface](UserInterface.md) (5), [Sector](Sector.md) (5), [OilView](OilView.md) (5), [DebtQuote](DebtQuote.md) (5), [PolicyScreen](PolicyScreen.md) (4), [SummaryScreen](SummaryScreen.md) (4), [ForeignAccounts](ForeignAccounts.md) (3)... and 21 more

**Used by (9):** [FundingBench](FundingBench.md), [KeptBench](KeptBench.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MoneyBench](MoneyBench.md), [PanelBench](PanelBench.md), [PeopleScreen](PeopleScreen.md), [PolicyBench](PolicyBench.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 88 | THE LAND OFFICE (0.7.26) |
| 136 | · what the page remembers between draws (0.7.26) |
| 239 | · THE OFFICE'S TWO TABS (UX21 S7a) |
| 580 | THE WORDS. Everything the office says, worked out without a node - |
| 641 | · the head |
| 680 | · the ground |
| 836 | · buy the best N |
| 910 | · THE CITY AND ITS SIDES (0.7.61) |
| 1240 | · what the ground is worth |
| 1411 | · details |
| 1426 | THE DRAWING |
| 1515 | · THE GROUND |
| 1537 | · THE LANDMASSES (ET5, 2026-10-25) |
| 1632 | · THE OFFICE IN THE PANEL (UX9, D1, 2026-12-01) |
| 2065 | · THE OFFICE IN THE PANEL, UNDER THE OFFERS (UX9, D2, 2026-12-01) |
| 2353 | · THE WIDE FORM'S MAP (0.7.61; UX21 S7b) |
| 2488 | · WHAT THE GROUND IS WORTH |
| 2697 | · details |
| 2707 | WHEN THE CITY IS SHORT (0.7.13), the land office's own page since 0.7.26 |
| 3220 | THE CARD ON THE MAP (0.7.137, batch M6; docs/studies/spec-earth.md 3) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 248 | `LandScreen.TABS` | `{ "Buy ground", "Zoning" }` | The office's two tabs: the ground to buy, and Zoning. |
| 251 | `LandScreen.TAB_ICONS` | `{ Icons.LAND, Icons.ZONING }` | ...and their icons: the land, the plot. |
| 477 | `LandScreen.BOUND_TO_FRAME` | `"land.frame", BOUND_TO_SCROLLER = "land.scroller", TRAY_NODE = "land.tray", T...` | The keys in a kept scroller's properties for the frame its height is bound to, the tray on show and its height, and in a kept page's for the scroller its width is bound to (zoningFrame()). |
| 481 | `LandScreen.NO_TRAY` | `new Object()` | Stands in the scroller's properties for "no tray" (a properties map takes no null). |
| 644 | `LandScreen.WHO_PAYS` | `"Investors build only on ground the city owns, and pay the city for each " + ...` | The page's (i): who pays for the ground, and who does not. |
| 653 | `LandScreen.PAY_TIPS` | `{ "Pay by converting cash", "Pay from the vault" }` | The toggle's tooltips: its 0.7.6 names, which the chips shortened. |
| 970 | `LandScreen.NO_DRY` | `"no dry ground"` | What a row says for the price a dry km² of an offer with no dry ground in it (UX9: in words, never a dash). |
| 1053 | `LandScreen.BEST_VALUE` | `"BEST VALUE"` | The tag of the office's best offer. |
| 1056 | `LandScreen.MOSTLY_SEA` | `"MOSTLY SEA"` | The tag of an offer that is mostly sea and has nothing better to be tagged for: the panel's one line for them (UX9). |
| 1059 | `LandScreen.EMPTY_PLACE` | `"no room on this edge yet: it lists when the city grows here"` | A place waiting for room, as its row says it (spec-grid 2.5): one muted line where its offer would stand. |
| 1062 | `LandScreen.ROW_DEPOSITS` | `2` | Deposits a row shows by name before "+N": 2... |
| 1065 | `LandScreen.ROW_DEPOSIT_CHARS` | `17` | ...while their words run to no more than this many characters together, else one: 17 - "8 · 136 Mt" and "1 · 179 kt" and "+1" measured 152.8 px in the column's 158 at 9 px Plex Mono with 20, and the row's type is 10 p... |
| 1158 | `LandScreen.READING` | `new long [ 0 ]` | A row's sites by type while the map's worker reads them (MWT2): the one array typeWords() answers READING_TYPES for. |
| 1161 | `LandScreen.READING_TYPES` | `"types: reading the ground…"` | What a typed deposit's tooltip says in place of its types until they are read: no count it has not read. |
| 1226 | `LandScreen.FUND_IT` | `"Fund it ›"` | The row's action when the money is short: the Buy pill outlined, the funding page behind it (UX9: one pill form for both). |
| 1235 | `LandScreen.WHOLE_FIELDS` | `" in the ground: every field of it centred in this offer, whole, paid for in ...` | What a row's tooltip says after each resource's sites and tonnes (0.7.64, batch L): an offer holds every field centred on its ground whole, all its sites and tonnes, wherever its sites lie (CityLand) - Jerus: "whole i... |
| 1342 | `LandScreen.ON_TOP_INFO` | `"The ground is charged on top of the build, so a cheap building on" + " expen...` | The second card's (i), the 0.7.6 note word for word, and what the bars are. |
| 1388 | `LandScreen.ORE_INFO` | `"A mine stands on one deposit, a large one on twenty of one field, and each d...` | The Ore card's (i). |
| 1408 | `LandScreen.WAITING_INFO` | `"As of last month — the sectors decide once a month, so ground bought" + " no...` | The Waiting card's (i), the 0.7.6 note word for word. |
| 1421 | `LandScreen.DETAILS_INFO` | `"What the world asks for a square metre of ground, as each month recorded" + ...` | The chart's (i). |
| 1645 | `LandScreen.PANEL_BAR` | `96` | The width of a panel row's ground bar, px. |
| 1660 | `LandScreen.BY_SIDE_HINT` | `"each side's cheapest dry km² · a plot short of the treasury funds it"` | The words over the sides' chips: the cheapest dry ground a km² on each, and what a plot short of the treasury does. |
| 2063 | `LandScreen.PICK_ON_MAP` | `"Pick on the map"` | The map door's words. |
| 2073 | `LandScreen.STEP_BIG` | `10` | The best N's step beyond one, as MagnitudeSteps gives a count of ten or more: its leading unit. |
| 2076 | `LandScreen.STEP_SIDE` | `28` | A stepper button's side, px: the least a hand can hit (a stepper of both forms). |
| 2079 | `LandScreen.NUMBER_FITS` | `22` | The width a best-offer segment of the ground bar needs to carry its number, px: two digits at label size and the 4 px the bar keeps either side. |
| 2151 | `LandScreen.NONE_LISTED` | `"No ground is listed today"` | What the best offers say with none listed on any side. |
| 2154 | `LandScreen.NONE_DRY` | `"No offer has dry ground today.Pick a water plot from a side or on the map."` | What the best offers say when every offer listed has no dry ground (LND1-A). |
| 2361 | `LandScreen.HERO_H` | `MapView.SMALL_H` | The hero row's height: the map's (spec-land 2.8). |
| 2364 | `LandScreen.HERO_GAP` | `16` | The gap between the map and the page. |
| 2516 | `LandScreen.WORTH_CARD` | `"-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";" + "...` | A worth card's style, its edge's colour last. |
| 2761 | `LandScreen.ABROAD_INFO` | `"Issued abroad; the dollars are in reserve, and the " + "vault pays for the l...` | The dollar offers' (i), the 0.7.13 note word for word. |
| 3240 | `LandScreen.MAP_CARD_W` | `320` | The map's card, its width: 320 px, the pay toggle's wrap (payToggle()), so the toggle lies on one line in it. |
| 3243 | `LandScreen.MAP_CARD_PAD` | `12` | The map's card's padding, a side: the hover card's 9 px, and 3 more for the buttons' edges. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 84 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 131 | `int nextCount` | How many offers the best-N control buys; kept across redraws, held inside 1..listed (offers with dry ground). |
| 134 | `boolean detailsOpen` | Whether "details" is open; kept while the game runs, as the page's place is. |
| 148 | `private double freeBeforeBuying` | The ground free just before the purchase being drawn, or NaN: the solid segment grows from it. |
| 151 | `private int depositsBeforeBuying` | The deposits owned just before it, or -1: the Ore card pops the difference. |
| 154 | `private java.util.Set<Integer> lastShelf` | The plot ids on the shelf at the last draw, or null before the first. |
| 157 | `private int newAbove` | An offer whose id is above this is NEW (ids only grow: LandMarket's next id)... |
| 160 | `private int newMonth` | ...in this month only. |
| 163 | `private int shownMonth` | The month, the rate and the world's dollar price at the last draw: what the month's pop compares. |
| 164 | `private double shownRate` |  |
| 167 | `private MapView map` | The map, the small view's and Expand's (MapView); made the first time the office is drawn, as the toolkit is up by then. |
| 170 | `int side` | The side whose six places the rows show (0 north, 1 east, 2 south, 3 west), -1 until the office's best decides it; and the offer picked on it, its place (0 to 5), or -1. |
| 177 | `final Kept.Pool pool` | The land office's kept nodes (Kept; study UP4, KP2): the office, the funding page and the page for when the city fell short are one screen's three pages, so one pool serves them, and going from one to another is an ar... |
| 200 | `int landBillMonths` | The term the funding page's bill card is quoted at, in months (UX16): the card's dropdown moves it; today's BUILD_NOTE_MONTHS until it does. |
| 203 | `int landBondYears` | The term the funding page's bond card is quoted at, in years (UX16): the card's dropdown moves it; today's BUILD_BOND_YEARS until it does. |
| 206 | `GapFunding.Way landTermOpen` | Which paper card's term dropdown is unfolded on the funding page (UX16): the bill's or the bond's, null for neither. |
| 212 | `List<Integer> fundingIds` | The plots whose funding is unfolded on the page (UX21 S7b: the funding was a page of its own), or null for none: one plot's under its row, several (the best N, the map's picks) under THE BEST OFFERS. |
| 218 | `FellShort fellShort` | The short buy the page still says - on that plot's row, or under THE BEST OFFERS - until the next buy or the month turns, or null. |
| 221 | `private boolean fundingShown` | Whether the last draw had a funding unfolded or a short buy said: what the map comes back from (MapView.back(), which the funding page told so). |
| 254 | `boolean zoningTab` | Whether the Zoning tab is the one open. |
| 257 | `String zoningPage` | The page open on the Zoning tab: a zone's ("zone:Agriculture"), or null for the ground (the forest law is on it here). |
| 260 | `final java.util.Set<String> zoningLines` | The lines unfolded on the Zoning tab: its sector picker. |
| 263 | `private ZoningScreen zoningScreen` | Policy's Zoning pages, made for this screen the first time they are drawn. |
| 266 | `private final ZoningScreen.Host zoningHost` | What Zoning's pages ask of the screen they are drawn on: the page open, a door, a redraw, the unfolded lines. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 81 | 3512 | **type** `final class LandScreen` | The land office: whether the city has room to grow, and which ground to buy - since 0.7.61 round the city's map (batch J4; the project's spec-land.md 2.8): a head with how the city pays; the HERO ROW, the map (MapView... |
| 86 | 1 | `LandScreen(UserInterface ui)` |  |

### THE LAND OFFICE (0.7.26) (lines 88-135)

### what the page remembers between draws (0.7.26) (lines 136-238)

| line | len | member | says |
|---:|---:|---|---|
| 180 | 18 | `void forget()` | A new city or a load: nothing on its shelf is new to the player, nothing has just been bought, and nothing of the last city's page is kept. |
| 215 | 1 | **type** `record FellShort(String paper, int bought, int asked, List<Integer> ids, int month)` | What a funded buy that came back short said (UX21 S7b: the Not bought page): the paper, how many of how many, the plots asked (none from a door that was given none) and the month it was said in. |
| 224 | 5 | `void startFunding()` | A funding page started afresh (UX16): today's two terms and no dropdown unfolded - what a new press opens it at, and a new city. |
| 231 | 7 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): the best-N control's count is an order's, and the funding page starts afresh. |

### THE OFFICE'S TWO TABS (UX21 S7a) (lines 239-579)

| line | len | member | says |
|---:|---:|---|---|
| 274 | 4 | `ZoningScreen zoning()` | Zoning's pages as this tab draws them. |
| 280 | 5 | `private void leaveZoning()` | A new city or a load: the office opens on the ground to buy, Zoning's pages at its ground with nothing unfolded. |
| 287 | 5 | `void zoningAt(String page)` | The Zoning tab put on a page, nothing drawn: a zone's, or null for the ground (the forest law's page too, which is on it here). |
| 294 | 6 | `void openZoning(String page)` | Zoning's page `page` (null: the ground) at its top; a proposal is about the page it was made on, so it goes. |
| 302 | 6 | `void openBuyGround()` | The ground to buy, at its top. |
| 310 | 6 | `List<String> zoningPath()` | The Zoning tab's head in words: "Land office", "Zoning" and, on a zone's page, the zone's name. |
| 318 | 6 | `private javafx.scene.layout.FlowPane officeTabs()` | The strip of the office's two tabs, the open one lit: at the head of both tabs, in both forms. |
| 325 | 23 | `void showLandMenu()` |  |
| 350 | 4 | `private void settleFunding()` | What has been settled since the last draw goes: a funding the cash or the vault has caught up with, a short buy said in a month that has turned. |
| 363 | 12 | `void drawOffice(Next next)` | The office itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |
| 377 | 1 | `private String zoningKey()` | The scope of the Zoning tab's page: a page of its own, so another opens at its top with a scroller of its own. |
| 380 | 18 | `private void drawWideZoning()` | The Zoning tab, wide: Zoning's page in the frame Policy's has - the head, the two tabs and the four figures fixed over a scroller, the tray under it. |
| 400 | 16 | `private void drawPanelZoning()` | The Zoning tab in the panel: the two tabs, the four figures and, on a zone's page, the way back over a body that scrolls; the tray under it. |
| 418 | 47 | `private HBox zoningHead()` | "Land office › Zoning" (and "› Agriculture" on a zone's page) with the title a way back to the ground to buy, and "‹ Land office" at the right. |
| 467 | 8 | `private HBox zoningCrumb()` | The panel's way back on a zone's page: "‹ Zoning" and the zone's name (the frame's own crumb says "Land office"). |
| 488 | 42 | `private void zoningFrame(VBox frame, VBox page, Region tray)` | The fixed frame over a scrolling page and, when one is given, the tray under it: PolicyScreen.frameOver()'s, the page as tall as what is left between them. |
| 535 | 19 | `private void drawWideOffice(Next next)` | The wide office (UX21 S7b): the head with the pay toggle, the two tabs, and the one page of Buy ground - the panel's, at its own width (PanelPieces.column()) - with the office's small map at its left, as the hero had it. |
| 561 | 13 | `void noteShelf()` | NEW, worked out: when the shelf's ids differ from the last draw's, the plots above the last draw's highest id arrived since - the refill after a purchase (LandManager.buyParcel() refills the window at once). |
| 576 | 3 | `boolean isNew(LandParcel p)` | Whether this plot came onto the shelf since the player last saw it, this month. |

### THE WORDS. Everything the office says, worked out without a node - (lines 580-640)

| line | len | member | says |
|---:|---:|---|---|
| 587 | 1 | `String here()` | The city's sign. |
| 590 | 1 | `private MoneyReform mr()` | The moneys' units (CUR1): the model keeps every foreign figure in its money's founding unit and a screen shows and reads them through this. |
| 593 | 7 | `private double[] shownUsdSeries(double[] series)` | A history series of founding US dollars, in today's: every point over the dollar's unit (the series itself is kept as it was; NaN stays NaN). |
| 602 | 1 | `String local(double thousandsPerSqFt)` | A ground price, kept a square foot, a square metre in the city's money: "$501" (a square foot's $46.52; since 0.7.68, Money.groundPrice()). |
| 605 | 1 | `static String dollars(double thousandsPerSqFt)` | ...in the world's: "US$264.15". |
| 608 | 3 | `String signedLocal(double thousandsPerSqFt)` | A ground price a square metre with its direction: "+$314", "−$33.37". |
| 613 | 4 | `double houseSqFt()` | The House's plot, in square feet: what "room for N houses" divides by; 0 if the catalogue has none. |
| 619 | 4 | `String room(double sqFt)` | "room for 1,209 houses", or "" when there is no House to count in. |
| 625 | 4 | `String houseCount(double sqFt)` | The houses the ground has room for, a number: "1,209", or "" when there is no House to count in. |
| 631 | 6 | `String houses(double sqFt)` | The houses the ground has room for in words: "1,209 houses", or "" when there is no House to count in. |
| 639 | 1 | `static String plots(int n)` | Some plots, as the office's notes say them: "The plot", "5 plots". |

### the head (lines 641-679)

| line | len | member | says |
|---:|---:|---|---|
| 648 | 3 | `String[] payNames()` | The pay toggle's two chips: "Convert D$" and "From the vault". |
| 661 | 18 | `String[] payCaption()` | The line under the toggle, and the whole sentence behind its (i) - the "how" sentence (0.7.6; its vault half 0.7.13's), word for word: converting, "D$0.7072 per US$ · vault US$6.8M untouched"; from the vault, "vault h... |

### the ground (lines 680-835)

| line | len | member | says |
|---:|---:|---|---|
| 683 | 1 | **type** `record Cell(String label, String value, String note, String tone)` | One cell of THE GROUND's strip: its label, its figure, its line, and the figure's colour. |
| 692 | 23 | `Cell[] strip()` | The four cells. |
| 717 | 9 | `List<LandParcel> nextShelf(Next next)` | The offers "the best N" buys, in the shelf's order. |
| 735 | 11 | `String[] groundFigures(Next next)` | The big figures beside the strip: the ground free and what it holds, then what the best N would leave free - "0.0301 km² free", "room for 40 houses", "→ 3.49 km² free after the best 5", "room for 4,704 houses" (square... |
| 752 | 13 | `List<String> reliefLines()` | What the city's relief asks of its ground (ET2), one line for each kind it owns, empty for a city whose ground is all flat: the steep ground only a works may stand on and how much of it works stand on, then the foothi... |
| 771 | 3 | `List<String> officeLines()` | What the office charges for each class of ground (ET3, spec-earth2-terrain 5.3), one line for each class the city owns or the shelf offers, empty while neither has any foothill or steep ground: LandClassView's words, ... |
| 776 | 8 | `double groundScale(Next next)` | The bar's scale: the ground free and the best N together. |
| 791 | 3 | `List<Segment> groundSegments(Next next, java.util.function.IntFunction<Runnable> go)` | The bar's segments: the ground free, solid pink; then the best N, each a ghost in the light pink, numbered in the shelf's order, with a sand stripe where it holds ore, its side and place, size and price on hover, and ... |
| 796 | 23 | `List<Segment> groundSegments(Next next, java.util.function.IntFunction<Runnable> go, boolean numbered)` | ...numbered only when `numbered`: a bar whose best-offer segments are too narrow for their numbers (bestNumbered()) carries none. |
| 821 | 5 | `List<Tick> groundTicks()` | The bar's one tick: NEEDS YOU's line, the free ground under which the GROUND row is listed. |
| 828 | 1 | `private static String usdPaid(double thousands, int n)` | What this many plots are asked for in US$ (Money.paid()): one's is a price, several's a total. |
| 831 | 4 | `String priceInToggle(LandParcel p)` | A plot's price in the money the toggle pays in: "D$149.7M" converting, "US$211.7M" from the vault. |

### buy the best N (lines 836-909)

| line | len | member | says |
|---:|---:|---|---|
| 849 | 2 | **type** `record Next(int n, int listed, List<Integer> ids, String total, String totalTone, String other, Pieces.Pres...` | What "Buy the best N" buys and says: how many, out of how many offers with dry ground are listed, their ids, the total in the toggle's money (neutral, red only when no way pays without debt - canAffordLandParcels()), ... |
| 852 | 27 | `Next next()` |  |
| 886 | 16 | `String offerInfo()` | The section's (i): the twenty-four offers, six a side, place by place; how the office ranks them (BEST VALUE, the best N); and the blocks every offer is made of, as LandMarket lists them (0.7.67: whole blocks of the c... |
| 904 | 5 | `static String blockSide(int level)` | A block's side in words (0.7.69): metres under a kilometre - "120 m", "960 m" - and kilometres from it - "1.92 km", "245.76 km" - exact, as a block is 2^level plots of World.PLOT_M. |

### THE CITY AND ITS SIDES (0.7.61) (lines 910-1239)

| line | len | member | says |
|---:|---:|---|---|
| 923 | 5 | `static String km2Figure(double km2)` | A size in km2 as THE CITY writes it: a decimal from 1 km2 up, grouped - "107.8", "1,760,034.2" - three figures under it, "0.312". |
| 930 | 3 | `String cityLine()` | THE CITY's size, the land's five areas but forest: "107.8 km² · 89.6 dry · 0 fresh · 18.2 sea" (spec-land 2.8) - and since 0.7.109 (Z2), with a zone standing, the zones' sizes: "· 3.2 zoned" (ZoningView's ZONED). |
| 935 | 3 | `String cityKm2()` | The city's size as the panel's first figure writes it: "107.8 km²". |
| 940 | 7 | `String cityParts()` | ...and the rest of cityLine(), what the size is made of, the note under that figure: "89.6 dry · 0 fresh · 18.2 sea", and "· 3.2 zoned" with a zone standing. |
| 949 | 8 | `String worldLine()` | The world's line: "of the world's 1.12 Pt of iron, the city owns 0.0000452%" - its share of the world's tonnes, to three figures. |
| 959 | 1 | `String inToggle(double usdThousands)` | Thousands of US dollars in the money the toggle pays in: as listed from the vault, at today's rate converting. |
| 962 | 1 | `String priceInToggle(double usdThousands)` | ...a price of one: of a plot, of a km². |
| 964 | 4 | `private String inToggle(double usdThousands, java.util.function.DoubleFunction<String> abroad, java.util.function.DoubleFunctio...` |  |
| 973 | 3 | `String perDryKm2(LandParcel p)` | An offer's price a dry km2, in the toggle's money: "D$5.6M"; NO_DRY with no dry ground. |
| 978 | 7 | `static LandParcel cheapestDry(List<LandParcel> offers)` | The cheapest dry ground of these offers, by the price of a dry km², or null when none has any dry ground. |
| 987 | 6 | `LandParcel cheapestDry()` | The cheapest dry ground on the market, every side, or null when none has any. |
| 995 | 4 | `LandParcel officeBest()` | The office's best offer, the shelf's first (BEST VALUE), or null with nothing listed. |
| 1001 | 6 | `void chooseSide()` | The side shown before the player picks one: the office's best's, or the north. |
| 1014 | 1 | **type** `record SideChip(int side, String name, String label, int listed, String best, boolean bestValue, String tip)` | One side's chip: the side, its name and the chip's words - the name, and since 0.7.69 " · N" when it lists fewer than six (spec-grid 2.5, "North · 4") - how many it lists, its cheapest dry ground a km2 in the toggle's... |
| 1016 | 18 | `List<SideChip> sideChips()` |  |
| 1036 | 1 | **type** `record DepositWords(String colour, String words, String tip)` | A deposit on a row: its resource's colour, its sites and amount - "3 · 38.4 Mt" - and the tooltip's line. |
| 1048 | 3 | **type** `record Row(LandParcel parcel, String place, String km2, String sizeTip, double dry, double fresh, double se...` | One place as its row: its offer, its number (LandParcel.number(): 1 to 24 across the city, LM1), its size in km2 and the size's tooltip - its blocks and its ground (0.7.69, spec-grid 2.5) - its dry, fresh and sea shar... |
| 1073 | 1 | **type** `private record OnShow(List<Row> side, Row best)` | The rows a draw of the office puts on show: a side's six places, 1 to 6 - its offers, and a place waiting for room as its one muted line - and the best offer's row (null with none). |
| 1080 | 25 | `private OnShow onShow(int side, LandParcel best)` | The rows on show, their sites by type asked of the map's worker as ONE read (MWT2): MapView.rowTypes() keeps one answer, keyed by the offers asked, so two reads in one draw - the shown side's and the best offer's side... |
| 1107 | 6 | `Row emptyRow(int side, int at)` | A place waiting for room: its number, EMPTY_PLACE, and a tooltip naming it. |
| 1120 | 10 | `static String sizeWords(LandParcel p)` | An offer's size, its blocks and its ground (0.7.69, spec-grid 2.5): "1 × 2 blocks of 120 m · 0.0288 km² · 0.0273 dry, 0.0015 fresh" - its blocks across and out, each part in its whole's unit (LandManager.partFigure())... |
| 1132 | 3 | `static List<DepositWords> depositWords(java.util.function.ToIntFunction<Resource> sites, java.util.function.ToDoubleFunction<Re...` | Each resource in fields that ground holds - its colour, its sites and amount, the tooltip's line - in Resource's order: a row's (one offer's), and since 0.7.137 the map's card's (several summed, LandMap.card()). |
| 1143 | 13 | `static List<DepositWords> depositWords(java.util.function.ToIntFunction<Resource> sites, java.util.function.ToDoubleFunction<Re...` | ...with a typed resource's sites by type on its tooltip's line (0.7.142, batch I13; spec-materials 5's I13 row, "the land office's hover - field types"): "Iron ore: 3 sites, 38.4 Mt - 2 hematite, 1 magnetite", off Cit... |
| 1164 | 9 | `static String typeWords(Resource r, long[] byType)` | A typed resource's sites by type, each with any: "2 hematite, 1 magnetite", "4 limestone"; "" with none. |
| 1179 | 45 | `private Row row(LandParcel p, LandParcel office, LandParcel richest, java.util.Map<Resource, long[]> fieldTypes)` | One offer's row. |
| 1238 | 1 | **type** `record TagWords(String text, String colour)` | A tag's words and colour. |

### what the ground is worth (lines 1240-1410)

| line | len | member | says |
|---:|---:|---|---|
| 1243 | 1 | **type** `record BarWords(String name, String figure, String colour, double share)` | One of a card's bars: its name, its figure, its colour and its share of the card's scale. |
| 1253 | 2 | **type** `record Margin(BarWords world, BarWords investors, String chip, String chipTone, String lastMonth, String in...` | The Margin card: the world's price today and what investors pay, on one scale; the margin; what investors paid for ground last month (NationalAccounts.getLandSales() - LandManager's own month's flow is cleared at the ... |
| 1265 | 4 | `String partsWords()` | THE WORLD'S PRICE, IN ITS PARTS (0.7.55): the founding's dollars, what US prices have done since, and the premium for the city's crowding - "US$7.53 × 1.14 US prices × 104 crowding: 5,684 people a km² of the city's la... |
| 1271 | 5 | `static String partsWords(MoneyReform mr, double openingUsd, double usLevel, double premium, double crowding)` | ...from its parts: the founding's dollars in today's US$, the index a ratio no reform moves (REV-CUR1 delta 2, 6). |
| 1278 | 3 | `static String times(double multiple)` | A multiple as the land office writes it: "×1.65", "×36.0", "×104", "×30.7k". |
| 1282 | 32 | `Margin margin()` |  |
| 1316 | 1 | **type** `record OnTop(String name, double ground, double build, String words, String share)` | One stacked bar on the second card: the building, its ground and its build, and the ground's share. |
| 1323 | 17 | `List<OnTop> onTop()` | On top of the build: a House's plot and a food plant's (the Bakery's) at what investors pay today, each against the building's own cash cost - "House: ground D$372k · build D$266k · 58%". |
| 1348 | 1 | **type** `record Ore(String deposits, String tonnes, String mines, boolean undug, String popped, String oil)` | The Ore card: iron's deposits, tonnes, those under mines (since 0.7.124 the sites the mines take, a large mine's twenty: Game.minesCommitted()), whether ore lies undug, and the oil (0.7.61); the other ores are otherOr... |
| 1350 | 14 | `Ore ore()` |  |
| 1370 | 1 | **type** `record OreLine(String name, String deposits, String tonnes, String mines, boolean undug, String undugWords,...` | One of the Ore card's other ores (I13-L): coal, stone, copper or uranium, where the city owns a site of it - its name, its deposits and tonnes, the sites its mines take, whether it lies undug and the words for that, a... |
| 1373 | 13 | `List<OreLine> otherOres()` | The other ores the city's ground holds, each as the card words it; none while the city owns only iron (OreView.ores() past its first row). |
| 1398 | 8 | `List<String> waitingNames()` | The sectors waiting on ground, by name: Game.getLandBlockedSectors(), as the sector pages and the inbox read it. |

### details (lines 1411-1425)

| line | len | member | says |
|---:|---:|---|---|
| 1414 | 5 | `String spentLine()` | The line under the chart: what the city has paid the world for ground, and how much of it the vault paid. |

### THE DRAWING (lines 1426-1514)

| line | len | member | says |
|---:|---:|---|---|
| 1434 | 14 | `private Label doorTitle(String text)` | UserInterface.pageTitle()'s title - the building area's swatch before it (the land office is on the building tab), strong, padded - with the hand a way back has, written once. |
| 1456 | 29 | `HBox head(String sub)` | The head: "Land office" with the building area's swatch and the page's (i), and at the right the pay toggle with its line, and "‹ Build". |
| 1487 | 14 | `javafx.scene.layout.FlowPane payChips()` | The pay toggle's two chips, applied at once and saved with the city: the wide head's and the panel's. |
| 1503 | 11 | `VBox payToggle()` | The pay toggle, applied at once and saved with the city, and the line under it with its (i). |

### THE GROUND (lines 1515-1536)

| line | len | member | says |
|---:|---:|---|---|
| 1518 | 3 | `static HBox ghostSwatch(String colour, String name)` | A key's swatch for a ghost: tinted and outlined as the ghost is drawn. |
| 1523 | 13 | `static HBox ghostSwatch(String colour, String name, int size)` | ...with its words in a size of the caller's. |

### THE LANDMASSES (ET5, 2026-10-25) (lines 1537-1631)

| line | len | member | says |
|---:|---:|---|---|
| 1540 | 8 | `static String toneColour(LandmassView.Tone tone)` | A table cell's tone as a colour. |
| 1555 | 15 | `VBox landmassesTable()` | The city's ground by landmass, a row each in SectorScreen.oilTable()'s shape: its dry ground, its free ground (the linked landmasses share one figure, an island no port links says its own and "only a port"), the termi... |
| 1572 | 17 | `private void landmassRow(javafx.scene.layout.GridPane t, LandmassView.Line l, int row)` | One landmass's two grid rows, a rule and its cells, from grid row `row` of the table. |
| 1591 | 12 | `HBox receiptLine(String receipt)` | This month's receipt, under ON OFFER: a pink tick and the receipt, wrapped rather than cut. |
| 1612 | 11 | `void buyOrFund(List<Integer> ids)` | Buys these plots the way the toggle pays, or - the city short - opens the funding page for them. |
| 1625 | 6 | `void rememberBeforeBuying()` | What a purchase is measured against when the page is drawn after it. |

### THE OFFICE IN THE PANEL (UX9, D1, 2026-12-01) (lines 1632-2064)

| line | len | member | says |
|---:|---:|---|---|
| 1648 | 10 | `private void drawPanelOffice(Next next)` | The panel form: PanelPieces' head (the tabs, the four figures, the waiting line) over a body that scrolls. |
| 1669 | 23 | `private void buyBody(VBox column, Next next)` | THE PAGE of Buy ground, both forms' (UX21 S7b, mockup 13): in the column of the panel, which the wide form draws at its own width beside the map. |
| 1697 | 48 | `private HBox bestCard(Row r, boolean turned)` | The best buy first (UX21 S7b): the office's BEST VALUE plot as a card of its own - its place and side, its size, its ground's shares and its price a dry km² - with its price and its one pill, Buy (Fund it › where the ... |
| 1750 | 8 | `VBox bestOffers(Next next)` | THE BEST OFFERS as one card (UX21 S7b): the stepper and its button, the ground they add as a bar - the free ground solid, the best N as ghosts, what is free now and what is after them over it - and, when it is the bes... |
| 1760 | 5 | `private boolean underBest(List<Integer> ids)` | Whether these plots' funding (or short buy) is said under THE BEST OFFERS: not one plot whose row is on the page - several, none, or a plot on the side not shown. |
| 1770 | 13 | `private javafx.scene.Node waitsLine()` | The line on top of the page: who waits for room (alarmWords()) in the ground's own tone and, when no sector waits, one line of good news with what the best offers would do for the room - "No sector waits on ground. |
| 1785 | 4 | `boolean pricesTurned()` | The month moved the rate: a row's price in local money pops, as a card's did (0.7.26). |
| 1795 | 23 | `List<PanelPieces.Figure> panelFigures()` | The panel's figures, each the page's own today: the city's size and what it is made of (cityLine(); the world's iron share on hover, worldLine()), the ground free with its verdict (strip()), the offers on the market w... |
| 1820 | 3 | `private String waitingTone()` | What waiting on ground is coloured (UX17): the ground's own verdict, amber at least - the Land alert's, which says who waits, and the sidebar's circle's. |
| 1825 | 6 | `String alarmWords()` | The alarm, one sentence, or null: who waits for room (waitingNames()), or that no ground is free (CityNeeds.ground()'s verdict); the panel's first row after the figures. |
| 1833 | 6 | `private VBox panelPay()` | The pay toggle as chips, and its line - what it costs and what is held - on a row of its own under them. |
| 1841 | 9 | `private javafx.scene.layout.GridPane panelSides()` | The four sides as tabs: its name and, when it lists fewer than six, its count; under it its cheapest dry ground a km², or in words that it has none. |
| 1851 | 25 | `private VBox sideTab(SideChip c)` |  |
| 1881 | 28 | `VBox panelOffers(List<Row> rows, boolean turned)` | The chosen side's offers: a row each, but those that are mostly sea (nothing else to say of them, and not the one picked) come together as one muted line with the cheapest of them - their figures on its tooltip - and ... |
| 1911 | 13 | `static String shareWords(Row r)` | An offer's ground in words, its parts that it has, adding to 100%: "88% dry · 12% sea". |
| 1926 | 21 | `static int[] wholePercents(double...shares)` | Whole percents of these shares that add to 100 (the largest remainder takes what rounding leaves); all 0 when the shares are. |
| 1949 | 67 | `HBox panelRow(Row r, boolean turned)` | One offer as a row of the panel: hover lights it on the map, a click picks it; its price and its one pill at the right. |
| 2018 | 3 | `private static boolean isOnly(List<Integer> ids, int id)` | Whether these plots are this one alone. |
| 2023 | 15 | `HBox seaLine(List<Row> sea)` | The offers that are mostly sea, together: how many and the cheapest's price, each one's figures on the tooltip. |
| 2040 | 16 | `HBox waitingLine(List<Row> waiting)` | The places waiting for room, together, in one muted line. |
| 2058 | 3 | `HBox mapDoor()` | The door to the map's buying tools - what Expand opens: the picks, the card, Buy beside the ground. |

### THE OFFICE IN THE PANEL, UNDER THE OFFERS (UX9, D2, 2026-12-01) (lines 2065-2352)

| line | len | member | says |
|---:|---:|---|---|
| 2082 | 23 | `private Button stepButton(String words, boolean on, String tip, int to)` | One button of the best-N stepper: bordered, STEP_SIDE high, its words in the head's colour while it may be pressed; a press sets the count to `to` and draws again. |
| 2110 | 15 | `HBox bestStepper(Next next)` | The best-N stepper of both forms: "−" and "+" as bordered buttons, the count between them in the figure font, and from ten on a step of ten each side (a count's leading unit, MagnitudeSteps). |
| 2127 | 7 | `private Pieces.ActionButton bestBuy(Next next)` | "Buy the best N" (or "... |
| 2136 | 8 | `private Pieces.ActionButton officeBuyAction(double tall, Pieces.Press press, Runnable go, List<Integer> fundingDoor)` | A funding door can open while the worker prepares the ground for a purchase. |
| 2145 | 4 | `private void pressOfficeBuy(Runnable go, List<Integer> fundingDoor)` |  |
| 2157 | 3 | `String bestEmptyLine()` | The empty-state line of THE BEST OFFERS when no dry-ground offer is standing. |
| 2162 | 29 | `VBox panelBest(Next next)` | THE BEST OFFERS in the panel: its heading, the stepper beside the total in the toggle's money and the other money, the gap in words when short, and the button across the width. |
| 2196 | 5 | `boolean bestNumbered(Next next, double scale, double width)` | Whether every one of the best N's segments is wide enough for its number on a bar `width` px across: all are numbered or none is, and the key says "the best N" either way, so a bar is never half numbered and a number ... |
| 2203 | 5 | `private Label groundLine(String words, String tone)` | One of the ground card's muted lines (the relief, the office's classes, an island's warning), a gap above it. |
| 2214 | 68 | `VBox groundAdded(Next next)` | THE GROUND in the panel, one card: the ground free and what it holds, what the best N would leave, the relief's lines and the islands' warnings, then the bar at the card's width - the free ground solid, the best N as ... |
| 2284 | 3 | `String bestKey(Next next)` | The ground bar's key for the best N: the offer, or "the best 5, cheapest dry ground first" (both forms'). |
| 2289 | 6 | `List<PanelPieces.Figure> panelStrip()` | The strip's figures the figures row does not hold - who waits for ground, what the world asks, what investors pay - each with its note. |
| 2297 | 4 | `boolean oreEmpty()` | Whether the city owns no ore and no oil: its card would say only "none". |
| 2306 | 10 | `VBox panelWorth()` | WHAT THE GROUND IS WORTH in the panel: the Margin and On-top cards as the wide page's, one under the other, and the Ore and Waiting cards as well - or, with no ore or oil owned and no sector waiting, one line each in ... |
| 2318 | 16 | `VBox panelLandmasses()` | The city's ground by landmass in the panel: a card each - its name and dry ground, then its free ground, its ports and whether it is linked - or null for a city on one. |
| 2336 | 16 | `VBox panelDetails()` | The details' fold in the panel: "details ▸", and open the world's price of ground over the city's life as a chart at the card's width, with what the city has paid. |

### THE WIDE FORM'S MAP (0.7.61; UX21 S7b) (lines 2353-2487)

| line | len | member | says |
|---:|---:|---|---|
| 2371 | 3 | `void ensureMap()` | The map, made the first time it is asked for. |
| 2376 | 4 | `MapView mapView()` | The map, made if it is not yet: the frame's ground (UX2; Frame) and the office's hero are the one MapView. |
| 2382 | 3 | `MapView madeMap()` | The map if it has been made, else null (Arrival: a bench's wait makes none). |
| 2387 | 3 | `void officeLeft()` | The office is off the screen (UserInterface.clearMenu()): no offer stays lit for a row the pointer was on as its page was torn down, whose exit nobody hears. |
| 2392 | 3 | `void expandMapOn(MiniMapFrame.Box box)` | The map over the window on a box of plots (0.7.134: the minimap's click, UserInterface.openMapOn()), once the office is drawn. |
| 2397 | 3 | `void replayMapChanged()` | A replay's quick step swapped the city's map (TR1, ReplayMode): the office's map, small or over the window, draws it. |
| 2402 | 5 | `void picked(int side, int place)` | The map picked a side, and an offer's place on it (-1 for none): its rows, the offer's lit. |
| 2409 | 20 | `HBox groundBar(Row r, double width)` | An offer's ground as a bar of its dry, fresh and sea shares at their colours, `width` px across (a row's, in either form). |
| 2431 | 23 | `HBox depositsNode(Row r)` | A row's deposits: each its colour's dot and its sites and tonnes at 10 px, and "+N" for the rest. |
| 2456 | 7 | `static Label tag10(String text, String colour)` | A tag at 10 px: Pieces.tag() is 9.5 (UX9: no type under 10 on the office's pages). |
| 2469 | 18 | `Button buyPill(Row r, boolean roomy)` | The row's one action, a pill in the building pink (UX9): "Buy" filled; where the money is short the same pill outlined, "Fund it ›", its reason - "short D$5.2M" - on the row; its press buys the offer or opens the fund... |

### WHAT THE GROUND IS WORTH (lines 2488-2696)

| line | len | member | says |
|---:|---:|---|---|
| 2491 | 3 | `VBox worthCard(String svg, String colour, String name, String info, javafx.scene.Node...body)` | A worth card's frame: its icon square, its name and its (i), then what it says. |
| 2496 | 18 | `VBox worthCardIn(java.util.function.Function<VBox, String> style, String svg, String colour, String name, String info, javafx.s...` | ...in the style `style` gives once the card is made (KP2b: the ore card's, a door's look, chosen from its hover): written once, not written plain and then again. |
| 2520 | 14 | `VBox namedBar(BarWords w)` | One labelled bar on a worth card: its name and figure on a line, the bar under them. |
| 2535 | 22 | `VBox marginCard()` |  |
| 2558 | 27 | `VBox onTopCard()` |  |
| 2586 | 44 | `VBox oreCard()` |  |
| 2632 | 26 | `VBox oreBlock(OreLine l)` | One of the other ores on the Ore card (I13-L): its figures in two lines, a warning where nothing is digging it, and a click to the industry that digs it. |
| 2659 | 37 | `VBox waitingCard()` |  |

### details (lines 2697-2706)

| line | len | member | says |
|---:|---:|---|---|
| 2700 | 6 | `private Label detailsToggle()` | The fold's words, "details ▸" or "details ▾": a click opens and closes what is under it, in either form. |

### WHEN THE CITY IS SHORT (0.7.13), the land office's own page since 0.7.26 (lines 2707-3219)

| line | len | member | says |
|---:|---:|---|---|
| 2736 | 1 | **type** `record Funding(String priceLine, String heldWords, String gapMoney, double held, double gap)` | What the funding page's card says: the price, what is held, the gap in money, and the bar's two parts. |
| 2738 | 21 | `Funding funding(List<Integer> ids)` |  |
| 2769 | 2 | **type** `record Offer(String name, String info, DebtQuote quote, String rate, String tone, String ending, Pieces.Pre...` | One loan on the funding page, worded - what Pieces.offerCard() draws: its name, its (i), its quote, the rate's words and colour, its ending, its button (a Pieces.Press since 0.7.34: the purchase, and the paper under i... |
| 2773 | 5 | `String buyWords(List<Integer> ids)` | What the funding page's buttons buy (0.7.34): "Buy · D$1.0B" for a plot, "Buy 5 plots · D$9.8B" for several, in the money the toggle pays in. |
| 2793 | 3 | `List<Offer> offers(List<Integer> ids)` | The loans the funding page offers for these plots, in the build page's order - the bond, then the bill (the cash path's note, UX16): converting, in local money for the cash gap, each at the term its card's dropdown na... |
| 2798 | 3 | `List<Offer> cardOffers(List<Integer> ids)` | The loans the map's card offers (UX16): the same two at today's terms, whatever the funding page's dropdowns were last set to, and without the month's cost, which the card says in its own line. |
| 2803 | 65 | `private List<Offer> offers(List<Integer> ids, int billMonths, int bondYears, boolean monthly)` | The loans for these plots at a bill of `billMonths` and a bond of `bondYears` (the cash path; the dollar loans have one term each), with the month's cost on each rate line when `monthly`. |
| 2875 | 14 | `void showLandFunding(List<Integer> ids)` | The door to a funding (UX21 S7b: it was a page of its own, "Land office › Funding"): the office with the funding of these plots unfolded - in the row of the plot, or under THE BEST OFFERS for several - and the map's t... |
| 2891 | 7 | `void stageFunding(List<Integer> ids)` | What showLandFunding() states before the office is drawn: these plots' funding unfolded, in their row for one plot (KeptBench draws the office from the same state). |
| 2904 | 34 | `private VBox fundingBlock(List<Integer> ids)` | The funding of these plots as it unfolds on the page (UX21 S7b; the funding page's parts, moved in with the model's calls as they were): what they cost against what the city holds as one bar, the ways to pay as cards ... |
| 2940 | 5 | `private VBox loanCard(Offer o, List<Integer> ids)` | One loan of the funding page as its card: the offer's words and figures, its button, and the red line where the auction sold too little; a cash paper's card carries its term's dropdown under its name (UX16). |
| 2947 | 3 | `private static Object cardKey(Offer o)` | What a card is kept by (UX16): a cash paper by its way, so a term picked keeps the card's nodes; a dollar loan by its name, as it was. |
| 2957 | 20 | `private javafx.scene.Node termPicker(Offer o, List<Integer> ids)` | The term dropdown on a cash paper's card (UX16; Build's termPicker() on the land office's page): the card's terms (GapFunding.terms()) in the bill's months or the bond's years, the one quoted lit. |
| 2979 | 3 | `GapFunding.Quote overdraft(List<Integer> ids)` | The overdraft the funding page offers as a card of its own (UX16): what these plots add to it past the cash, the room left under the central bank's ceiling, its rate and a month's cost, from the model. |
| 2984 | 14 | `private VBox overdraftCard(List<Integer> ids, GapFunding.Quote q)` | The funding page's overdraft card (UX16), as Build's: the figures of the quote, and its button - the plots bought on the overdraft, or why they cannot be. |
| 3005 | 23 | `private javafx.scene.Node fundingMore(List<Integer> ids, boolean narrow)` | Under the funding page's cards, what is not paper (UX16): "Only what the cash covers", the first plots in turn the cash pays for with nothing borrowed (Game.landCovered(), bought as the office's own Buy buys them), he... |
| 3030 | 7 | `private VBox shutCard()` | The red card for a vault paying while nobody abroad will lend the dollars: why, and that only what the city holds can pay. |
| 3039 | 10 | `private VBox notEvenCashCard()` | The card that says the cash does not cover the rest either, where the vault is short and no window abroad is open. |
| 3051 | 25 | `VBox fundingSummary(Funding f)` | The funding page's summary: what the plots cost, what the city holds and by how much it falls short, the held and the gap as one bar across the width. |
| 3081 | 22 | `VBox topUpCard(List<Integer> ids)` | The third way, from the vault: what the vault holds, the rest converted from cash - no debt. |
| 3105 | 3 | `Pieces.Press topUpPress(List<Integer> ids)` | The third way's button (0.7.34): the purchase, and what it takes - the 0.7.13 button's words, under it. |
| 3117 | 4 | `private void buyOnTheLoan(List<Integer> ids, String paper)` | The money is in: the plots are bought, each as its own button would buy it, and whatever the purchase answers is shown - the build screen's rule that a refusal nobody reads is a silent one (BuildScreen.goAhead()). |
| 3123 | 5 | `private int buyTheLand(List<Integer> ids)` | The buying of buyOnTheLoan(), with nothing drawn (UX16): what the purchase is measured against is remembered, the plots are bought as each button buys them, and how many were bought is returned. |
| 3130 | 12 | `private void drawAfterBuying(List<Integer> ids, String paper, int bought)` | The drawing of buyOnTheLoan() (UX16): the office when every plot was bought, the red card for what was not. |
| 3148 | 9 | `private void buyOnTheOverdraft(List<Integer> ids, int epoch)` | The plots bought on the overdraft (UX16): only the buying goes inside the allowance (Game.onTheOverdraft(), the cash let under by what the card says these plots add, within the central bank's room, for them alone), an... |
| 3163 | 3 | `void showFellShort(String paper, int bought, int asked)` | The door for a buy that fell short (UX21 S7b: it was the "Not bought" page; the walk's pictures and checks still open it): it sets what the office says - `bought` of `asked` plots, `paper` taken, nothing more spent - ... |
| 3168 | 4 | `private void fellShortOn(List<Integer> ids, String paper, int bought, int asked)` | A buy of these plots fell short: said as the red line of the plot's own row when it is one, else under THE BEST OFFERS. |
| 3174 | 6 | `void stageFellShort(List<Integer> ids, String paper, int bought, int asked)` | What the door for a short buy states before the office is drawn: the red line said, on the plot's row for one plot (KeptBench draws the office from the same state). |
| 3182 | 7 | `private void pointAt(List<Integer> ids)` | One plot's side and place picked, so that its row is on the page: its funding and what it fell short with are said there. |
| 3191 | 3 | `private VBox fellShortCard(FellShort f)` | What the city fell short with, as the red card says it (fellShortCard(paper, bought, asked)): the line a plot's row, or THE BEST OFFERS, says. |
| 3196 | 23 | `private VBox fellShortCard(String paper, int bought, int asked)` | What the city fell short with, as the red card says it: the paper issued, how many plots were bought of those asked, and that nothing more was spent. |

### THE CARD ON THE MAP (0.7.137, batch M6; docs/studies/spec-earth.md 3) (lines 3220-3592)

| line | len | member | says |
|---:|---:|---|---|
| 3262 | 4 | **type** `record MapCard(List<Integer> ids, LandParcel first, String title, TagWords tag, List<LandParcel> chips, Str...` | What the map's card says for some picks, worked out without a node: the picks still listed and the first of them, the title (the place, or "3 offers") and one offer's tag, the chips of several, the size, the ground's ... |
| 3271 | 60 | `MapCard mapCard(List<Integer> picks, java.util.Map<Resource, long[]> fieldTypes)` | The card for these picks, or null with none of them listed: with the worker's complete field-type counts, which it must have (MWT2: MapView shows mapReadingNode() until they come); the rest reads the current city's re... |
| 3333 | 7 | `static String sizeWords(LandMap.Card c)` | Several offers' size as one: "0.0864 km² · 0.0819 dry, 0.0045 fresh" - sizeWords()' ground, its parts in the whole's unit. |
| 3342 | 5 | `void mapCardPress(MapCard m, MapView map)` | What the card's main button - and Enter - does: buy them, or short issue the bond and buy them, or with no loan on offer open the funding page. |
| 3349 | 141 | `VBox mapCardNode(MapCard m, MapView map)` | The card as a node, its buttons the map's (MapView): the drawing of mapCard(). |
| 3492 | 32 | `VBox mapReceiptNode(String title, List<int[]> places, MapView map)` | A purchase made from the map, its receipt by the ground (spec-earth 3.1, board 6): what was bought - its title and its places, side and place - drawn as the office's receipt, the city's size now and each place listing... |
| 3526 | 7 | `VBox mapPricingNode(String title, MapView map)` | The picked-ground card while a worker measures it: the ordinary frame and close button, no purchase yet (WN5c). |
| 3535 | 4 | `VBox mapReadingNode(MapView map)` | The offer's card while its fields are being read; no offer figures or action are shown half-read (MWT2). |
| 3541 | 21 | `private VBox mapCardFrame(String title, MapView map)` | The card's frame: its width and padding, a title line with a close at its right. |
| 3564 | 5 | `String mapHeadMoney()` | The money the map's head shows, as the pane covers the window's header (spec-earth 6.1): the cash, and paying from the vault its dollars first. |
| 3571 | 21 | `javafx.scene.layout.FlowPane mapPayChips(MapView map)` | The pay toggle on the map, its head's and its card's: the office's chips, applied at once - the office drawn again under the map, which stays - and the map told; the caller sets where they wrap. |

