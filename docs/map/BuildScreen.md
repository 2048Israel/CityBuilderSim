# BuildScreen.java - 6,864 lines · 297 methods · 25 constants · interface

`ham/citybuildersim/ui/BuildScreen.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The build tab: the Overview it opens on and the fourteen categories' pages
> (A CATEGORY'S PAGE, UX7: a tile a building, BuildPanel's, and the card of
> the one picked at the foot - its figures, how it is ordered and what its (i)
> opens), with the card's own vocabulary for what a building does and what
> care it gives.
> 
> Split out of UserInterface on 2026-09-18, the shell's members reached
> through ui: BUILD: THE CATEGORY SCREEN IS GONE TOO, THE HALF OF THE
> CATALOGUE THAT BUILDS ITSELF, THE BUILD MENU, ONE BUILDING, AS A CARD and
> THE STAT CARD came over then; THE OVERVIEW and A CITY CATEGORY, OPENED ON
> ITS NEEDS joined them in 0.7.24, and since UX7 (2026-12-01) every category
> is the one page, with one card. The shell still reads
> which category is open (buildCategory) for the rail and the scroll memory,
> and the inbox and the panels send the player into a category through
> openCategory(), which lands in handleAllBuildingMenus(). BuildMenuCheck
> reads whatItDoes() and its kin, and since 0.7.24 the pages through the
> window's buildPages() and buildOpensOn().
> Since 0.7.5 the shell's key filter also calls buildPending() and
> clearPending(): Enter, and Backspace or Delete, on the page showing.

**Uses:** [Kept](Kept.md) (481), [Palette](Palette.md) (480), [BuildAdvice](BuildAdvice.md) (200), [BuildingsTemplate](BuildingsTemplate.md) (118), [Pieces](Pieces.md) (107), [BuildCard](BuildCard.md) (104), [CityNeeds](CityNeeds.md) (79), [Game](Game.md) (62), [BuildingType](BuildingType.md) (54), [GapFunding](GapFunding.md) (43), [Icons](Icons.md) (35), [LandManager](LandManager.md) (29), [Good](Good.md) (28), [LandmassView](LandmassView.md) (25), [ResearchView](ResearchView.md) (23), [AutoBuilder](AutoBuilder.md) (23), [BuildTiles](BuildTiles.md) (22), [JobType](JobType.md) (16), [Oil](Oil.md) (15), [Resource](Resource.md) (15), [LandParcel](LandParcel.md) (12), [BuildPanel](BuildPanel.md) (11), [Auction](Auction.md) (11), [Refining](Refining.md) (11), [Landmasses](Landmasses.md) (9), [BuildingLook](BuildingLook.md) (9), [BuildersShort](BuildersShort.md) (8), [BridgeView](BridgeView.md) (8), [CareType](CareType.md) (8), [Money](Money.md) (7)... and 56 more

**Used by (34):** [BankScreen](BankScreen.md), [BorrowScreen](BorrowScreen.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [BuildCatalogue](BuildCatalogue.md), [BuildPanel](BuildPanel.md), [ConsoleBench](ConsoleBench.md), [ConstructionScreen](ConstructionScreen.md), [FinanceFigures](FinanceFigures.md), [FinancesScreen](FinancesScreen.md), [FirstHourBench](FirstHourBench.md), [Frame](Frame.md), [FundScreen](FundScreen.md), [FundingBench](FundingBench.md), [GovernmentScreen](GovernmentScreen.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [LandScreen](LandScreen.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapLenses](MapLenses.md), [MoneyWordsCheck](MoneyWordsCheck.md), [NeedsBar](NeedsBar.md), [NeedsBench](NeedsBench.md), [PagePictures](PagePictures.md), [PanelBench](PanelBench.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyScreen](PolicyScreen.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [SummaryScreen](SummaryScreen.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 175 | BUILD: THE CATEGORY SCREEN IS GONE TOO. |
| 198 | THE HALF OF THE CATALOGUE THAT BUILDS ITSELF. |
| 532 | THE BUILD MENU |
| 557 | · THE BUILD SHORTCUT (0.7.61, spec-land star 14) |
| 631 | WHAT IS ON THE CARD, AND WHAT IS ORDERED. |
| 651 | · NEW, WHERE IT CAME FROM, AND WHAT A LAB IS FOR (R5, slice B2; research-design 5.5, mockup 5) |
| 798 | · PAVING, ON THE GRAVEL ROAD'S CARD (0.7.70) |
| 1584 | THE MATERIALS' LINES (0.7.142, batch I13; docs/studies/spec-materials.md |
| 1954 | · the keyboard |
| 2050 | THE OVERVIEW (0.7.24) |
| 2302 | · the city's job |
| 2529 | · what would help most |
| 2857 | · AUTOMATIC BUILDING (0.7.73) |
| 3171 | · AN ISLAND TO LINK (FB13, AL1-W) |
| 3298 | · the market builds these |
| 3343 | A CITY CATEGORY, OPENED ON ITS NEEDS (0.7.24) |
| 3874 | A CATEGORY'S PAGE (UX7, 2026-12-01; UX1's P4 A, its mockups 9 and 10) |
| 4100 | · THE CARD AT THE FOOT (UX7) |
| 4490 | · HOW IT IS ORDERED (UX7) |
| 4707 | THE STAT CARD |
| 5406 | · the last purchases (0.7.20) |
| 6127 | ONE FUNDING PAGE FOR THE RUN (0.7.40) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 47 | `BuildScreen.SCREEN` | `"handleAllBuildingMenus"` | The screen's name, the Overview's and every category's. |
| 308 | `BuildScreen.BUILD_HOME` | `BuildAdvice.OVERVIEW` | Where Build opens (BUILD_HOME), and which category the player was last looking at (buildCategory). |
| 385 | `BuildScreen.LAND_ABOVE` | `56` | Pixels of the page kept over the tile or the group it lands on: the group's name and its supply line. |
| 439 | `BuildScreen.WRAPPED_TO_SCROLLER` | `"build.scroller"` | The key in a kept flow's properties for the scroller its wrap length is bound to (wrapToScroller()). |
| 455 | `BuildScreen.CITY_DOT` | `Palette.BUILDING` | The colour of "only the city builds these": the building pink, as a tile's count of the city's own (UX7; the money blue until then). |
| 458 | `BuildScreen.INVESTOR_DOT` | `Palette.BUSINESS` | The colour of "investors build these too": the business violet. |
| 871 | `BuildScreen.PAVE_HEAD` | `"PAVE TO A PAVED ROAD"` | The paving's heading on the Gravel Road card. |
| 874 | `BuildScreen.PAVE_TAG` | `"paving beats a new Paved Road"` | ...its tag, when paving beats a new Paved Road over its life a trip. |
| 877 | `BuildScreen.PAVE_INFO` | `"Paving lays a Paved Road on a gravel road's ground: a Paved Road's price, le...` | ...and the (i) on its two figures: what it costs and why it may win. |
| 945 | `BuildScreen.ROAD_OFF` | `"trip off the road"` | ...and what its land bar is per: a trip it takes off the road (BuildAdvice.unit()). |
| 2083 | `BuildScreen.JOB_RING` | `58` | A ring's size on the Overview's tiles (its stroke is 6 px). |
| 2886 | `BuildScreen.AUTO_CHIP` | `"Automatic building on ›"` | Build's heading chip on every page but the Overview while it is on: the way back to its cards. |
| 2889 | `BuildScreen.AUTO_INFO` | `"Turned on, it orders every month what this page advises for the city's works...` | The section's (i). |
| 2924 | `BuildScreen.AUTO_DIAL` | `(1389 - Palette.RAIL - 36 - 20) / 3.0 - 24` | A dial's width in its card at the 1,389 window: a third of the page less the card's padding. |
| 3070 | `BuildScreen.AUTO_CAP_TITLE` | `"THE HIGHEST YIELD ITS BOND WILL TAKE"` | The cap block's caption and (i) on automatic building's debt card (CD2, D28 and D30). |
| 3071 | `BuildScreen.AUTO_CAP_INFO` | `"The most automatic building will pay to sell the " + Game.BUILD_BOND_YEARS +...` |  |
| 3081 | `BuildScreen.AUTO_CAP_LINE` | `"A sale that falls short at the cap keeps its ask open, offered again every m...` | The line under the chips: what a short sale does here (D30). |
| 3085 | `BuildScreen.ASKS_INFO` | `"An order whose bond sold short at the cap waits here for its money, and the ...` | THE OPEN ASKS' heading (i). |
| 3365 | `BuildScreen.NEED_CARD` | `300` | A card's width: its bars' in the card's details, and the stopped pages' blocks. |
| 4103 | `BuildScreen.MORE_MOST` | `190` | What the foot's card says between its figures and its buttons before it scrolls. |
| 4604 | `BuildScreen.COUNT_MOST` | `1_000_000_000L` | The most a count may be: a billion of a kind, past anything a city has ground for, so a page's counts add up. |
| 5415 | `BuildScreen.RECEIPTS` | `5` | How many purchases the receipt keeps. |
| 5729 | `BuildScreen.PAYBACK_LINE` | `2 * NEED_CARD` | The pay-back line's width on the no-deposit page (0.7.101): two of Build's need cards, about as wide as the WHY section's hand-wrapped lines above it. |
| 6519 | `BuildScreen.OVERDRAFT_INFO` | `"The central bank's advance: the order is paid past the cash, and the treasur...` | The overdraft card's (i) on the funding page (UX16). |
| 6523 | `BuildScreen.FUND_CAP_INFO` | `"The previews above are the auction for the cash this run is short of, at the...` | The cap block's (i) on the funding page (CD2, D30). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 50 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 63 | `private final CapChips autoChips` | Automatic building's cap chips (CD2, D28): its own cap, AutoBuilder.getCap(). |
| 66 | `final CapChips fundChips` | The funding page's cap chips (CD2, D30): the cap its previews are quoted at, which starts as the builder's. |
| 69 | `Auction.Cap fundCap` | The cap the funding page's previews were last set to by its chips; null until the player moves them, and then the builder's cap is the one used. |
| 72 | `int fundBillMonths` | The term the funding page's bill card is quoted at, in months: the card's dropdown moves it (UX16); today's BUILD_NOTE_MONTHS until it does. |
| 75 | `int fundBondYears` | The term the funding page's bond card is quoted at, in years: the card's dropdown moves it (UX16); today's BUILD_BOND_YEARS until it does. |
| 78 | `GapFunding.Way fundTermOpen` | Which paper card's term dropdown is unfolded on the funding page (UX16): the bill's or the bond's, null for neither. |
| 81 | `private Runnable fundingAgain` | Draws the funding page again as it stands, for its chips; set as the page is drawn. |
| 97 | `final Kept.Pool pool` | The Build tab's kept nodes (Kept; study UP4, KP3): the Overview, the category pages and the stopped and funding pages are one screen's pages, so one pool serves them. |
| 100 | `private String drawnPage` | The page the pool last drew under "handleAllBuildingMenus" (the Overview, or a category's name): a different page is an arrival, the same one a kept redraw. |
| 108 | `final java.util.Map<Integer, Integer> newSeen` | The month each NEW building's card was first drawn in, by template id (R5): a card shows NEW while the model says the building is new (ResearchView.isNew()) and it has not been drawn in an EARLIER month - drawn this m... |
| 309 | `String buildCategory` |  |
| 380 | `private String landOn` | The building openOnBuilding() is landing on, or the ring openOn() is, while the page is drawn; and its node once the page has made it (landed()). |
| 381 | `private BuildAdvice.Measure landRing` |  |
| 382 | `private Region landCard` |  |
| 646 | `final java.util.Set<String> pinnedStats` | Which buildings' cards show what their (i) opens, by name. |
| 649 | `final java.util.Map<String, Long> orderQty` | How many of each the player has typed, by building name; nothing typed has no entry. |
| 801 | `long paveQty` | How many gravel roads the card's paving is set to: apart from orderQty, so Enter and the order bar never place it. |
| 1978 | `final List<PageCard> pageCards` | The kinds of the category page showing now, in its whole order (filed()); each draw starts it again. |
| 1981 | `private String pageTitle` | Which page those are on, so an order placed from the keyboard comes back to it. |
| 1982 | `private EnumSet<BuildingType> pageCategories` |  |
| 1985 | `private Label pendingHint` | The caption under the grid that says the two keys; shown only while something on the page is pending. |
| 2000 | `private Game.BuildRun pendingOffer` | Every pending order on the page, placed as its own Build button would place it, in the page's order. |
| 3362 | `final java.util.Map<String, BuildAdvice.Measure> measurePicked` | Which ring each city category has picked, by name; none picks its worst. |
| 3368 | `private VBox orderBar` | The order bar, refilled in place as what is typed changes. |
| 3371 | `private BuildAdvice.Measure orderMeasure` | The measure the order bar reads, the picked one; null on a market page (orderMarket). |
| 3690 | `int barFills` | How many times the order bar has been filled (KeptCheck 36 and 45 count them: a kept draw fills it once, after the last card; a stepper's press, between draws, once). |
| 3896 | `final BuildPanel panel` | The page's head, its tiles and its foot's box; the catalogue Wide opens. |
| 3897 | `final BuildCatalogue catalogue` |  |
| 3900 | `private Runnable chosenReprice, chosenCount` | How the foot's card reprices in place, and whose it is; null with no card. |
| 3901 | `private String chosenName` |  |
| 4107 | `private double most` |  |
| 4615 | `private boolean orderMarket` | Whether the order bar is a market page's, which has no measure to draw. |
| 5425 | `final java.util.ArrayDeque<Receipt> receipts` | The last RECEIPTS purchases, newest first. |
| 5428 | `private javafx.stage.Popup receiptPopup` | The receipt's popover while it is open, or null. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 44 | 6821 | **type** `public final class BuildScreen` | The build tab: the Overview it opens on and the fourteen categories' pages (A CATEGORY'S PAGE, UX7: a tile a building, BuildPanel's, and the card of the one picked at the foot - its figures, how it is ordered and what... |
| 52 | 9 | `BuildScreen(UserInterface ui)` |  |
| 84 | 6 | `void startFunding()` | A funding page started afresh (UX16): the builder's cap, today's two terms and no dropdown unfolded - what a new press opens it at, and a new city. |
| 111 | 5 | `void forget()` | A new city or a load: nothing of the last city's page is kept. |
| 118 | 11 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): nothing typed, picked, filtered or being placed, and the funding page's cap the new city's builder's. |
| 136 | 4 | `private void keepBuild(String page, Runnable again, Runnable draw)` | A Build page of the shared screen name drawn through the window's keepMenu(): the page the pool last drew redrawn (a month landing, a stepper, a click on the same page) is kept over its nodes; another page (the Overvi... |
| 142 | 4 | `void arrival(String page)` | Another page than the one the pool last drew forgets the pool (the arrival keepBuild() makes of it), and the page is noted as the one drawn. |
| 152 | 10 | `Runnable drawOf(String name)` | The page the Build tab shows for a name - the Overview, or a category (a name that is none is the Overview) - set up as its show method sets it up before its draw, and the draw: the seam KeptBench draws the screen kep... |
| 164 | 5 | `private void onPage(String name, EnumSet<BuildingType> types)` | Which page the Build tab is on, for the rail and the keyboard: what every show method sets first. |
| 171 | 3 | `Auction.Cap fundingCap()` | The cap the funding page quotes at: the player's if they moved the chips on this page, otherwise automatic building's. |

### BUILD: THE CATEGORY SCREEN IS GONE TOO. (lines 175-197)

| line | len | member | says |
|---:|---:|---|---|
| 196 | 1 | **type** `record BuildCategory(String name, EnumSet<BuildingType> types)` | One tab on the build strip: what it is called and what it contains. |

### THE HALF OF THE CATALOGUE THAT BUILDS ITSELF. (lines 198-531)

| line | len | member | says |
|---:|---:|---|---|
| 221 | 8 | `static EnumSet<BuildingType> investorTypes()` |  |
| 231 | 3 | `static boolean investorBuilt(EnumSet<BuildingType> types)` | True when everything in this category is something investors put up. |
| 242 | 4 | `static EnumSet<BuildingType> industrialTypes()` | What a private business builds to sell something. |
| 258 | 3 | `static EnumSet<BuildingType> utilityTypes()` | ...and what the city runs because everything else needs it. |
| 286 | 6 | `static BuildCategory[] buildCategories()` | The strip, since 0.7.24 in BuildAdvice's order: the five only the city builds - Utilities, Infrastructure (its roads and transit, its ports and its Strategic Reserve since FR4), Healthcare, Education, Safety - then th... |
| 312 | 3 | `void showBuildMenu()` | The Build tab: the Overview, or whichever category you were last in. |
| 323 | 10 | `void openCategory(String name)` | A category, by its name - or by its label before 0.7.24, which lands in the same place - or the Overview. |
| 335 | 4 | `private void leaves(BuildAdvice.Category next)` | Another category than the one on show: the tile picked on that one is put away. |
| 348 | 16 | `void openOnBuilding(String category, String buildingName)` | A category opened on one building (PT1): the Bank page's "Build a Commercial Bank" landed at the top of Shops while the bank's card was the last on the page, two scrolls down. |
| 366 | 12 | `private void land(Runnable draw)` | A page opened on a tile or on a ring's group (landOn, landRing): drawn, then its scroller brought to it, once it has been laid out. |
| 388 | 12 | `private void bringToTop(Region target)` | A node brought to the top of the scroller it is in: the page's tiles', or the menu's (LandScreen's way). |
| 407 | 13 | `void openOn(BuildAdvice.Measure m)` | A city category opened on one ring (0.7.28): the Services screen's "Build for it ›" doors - opened as openCategory() opens it, with this measure picked rather than its worst. |
| 427 | 10 | `void why(BuildAdvice.Measure m)` | ...and the way back to the why (0.7.28): the "why ›" at a ring's heading opens the Services page that explains it - the road and transit rings, Infrastructure's, behind "what is on the road" and "who rides" since 0.7.29. |
| 446 | 7 | `void wrapToScroller(javafx.scene.layout.FlowPane flow)` | A flow's wrap length bound to the menu scroller's width less the page's margins: the strip's, and a category page's rows of cards. |
| 461 | 9 | `static Region whoDot(boolean investors)` | A tab's dot: who builds what is behind it (0.7.21). |
| 472 | 12 | `HBox keyLine()` | The key to the dots, at the right of the page's title: "● only the city builds  ● investors build too". |
| 494 | 36 | `HBox buildHead(String menuTitle, EnumSet<BuildingType> categories)` | The page's head (0.7.21): its title with the building area's swatch, the key to the tabs' dots at the right, the way to the construction page (0.7.22), and the receipt's dot beyond it. |

### THE BUILD MENU (lines 532-556)

| line | len | member | says |
|---:|---:|---|---|
| 551 | 5 | `void handleAllBuildingMenus(String asked, EnumSet<BuildingType> categories)` | A Build page by its name: the Overview, or a category's (showCategory()). |

### THE BUILD SHORTCUT (0.7.61, spec-land star 14) (lines 557-630)

| line | len | member | says |
|---:|---:|---|---|
| 579 | 6 | `String zonedWords()` | The ground free's zoned line (0.7.109): "zoned for Iron Mining 1.6 km² ›" for one zone, "zoned for 3 industries 4.0 km² ›" for more - what they hold, free for them alone; null with no zone. |
| 587 | 4 | `String zonedAt()` | Where the zoned line's door opens the Land office's Zoning (UX21 S7a): the zone's own page for one zone, the ground for more. |
| 593 | 3 | `static String bestLandWords(LandParcel p)` | The shortcut's words: "Buy the best: North 3 · 0.0288 km² · US$12.1M ›" - the offer's place (0.7.69, spec-grid 2.5), its size and its listed price. |
| 598 | 6 | `static String bestLandTip(LandParcel p, boolean funding)` | ...and its tooltip: which offer, why it is the best, and what a short city's click opens. |
| 606 | 9 | `void buyBestLand(LandParcel p, Runnable after)` | Buys an offer as the land office's Buy would, then `after`; short, the land office's funding page for it. |
| 617 | 8 | `Pieces.ActionButton bestLandButton(LandParcel p, String words, String sub, Runnable after)` | A refusal page's Buy: Pieces' action button, outlined and "on credit" when the city is short. |
| 627 | 3 | `static String groundTone(int level)` | The ground free's colour: the GROUND row's verdict, amber or red, and a plain figure while it is fine. |

### WHAT IS ON THE CARD, AND WHAT IS ORDERED. (lines 631-650)

### NEW, WHERE IT CAME FROM, AND WHAT A LAB IS FOR (R5, slice B2; research-design 5.5, mockup 5) (lines 651-797)

| line | len | member | says |
|---:|---:|---|---|
| 664 | 3 | `boolean showsNew(BuildingsTemplate t)` | Whether a building shows NEW now: the model says it is new, and its card was not first drawn in an earlier month than this one (newSeen). |
| 669 | 3 | `static boolean showsNew(boolean modelNew, Integer firstDrawn, int month)` | The rule on its own: NEW while the model says so and the card was not first drawn in an earlier month (never drawn, or drawn this month, still shows it). |
| 674 | 4 | `boolean seeNew(BuildingsTemplate t)` | The card's: notes the month a NEW building's card is first drawn in (a card drawn again in that month still shows NEW), then asks showsNew(). |
| 680 | 5 | `List<BuildingsTemplate> shownNew()` | The templates that show NEW now, in the templates' order: ResearchView.newTemplates(), less those the player has seen in an earlier month. |
| 687 | 8 | `static List<BuildingsTemplate> newOnPage(List<BuildingsTemplate> shown, String category)` | The ones of a list that are on a category's page. |
| 697 | 3 | `static String originPlace(ResearchView.Origin o)` | Where a building came from, in the strip's words: "found here, June 1979" or "from abroad, June 1955", with the mark after it where its discovery is projected ("from abroad, June 2028 (projected, 2027-2030)"). |
| 706 | 8 | `static String originWords(ResearchView.Origin o)` | The card's line on where the building came from: "Found here, June 1979 · the Institute of technology found it, 1.5 years before the world" (the school the way the inbox says it, Inbox.takeResearch(); the years the wa... |
| 716 | 7 | `private Label originLine(ResearchView.Origin o)` | A card's line on where the building came from, in the discovery's violet for one the city found and muted for one the world had. |
| 725 | 8 | `private Label licenceLine(ResearchView.Licence l)` | A card's line on its licence (ResearchView.licenceWords()): in amber while a patent is being paid, in the discovery's violet for what the city found first, muted for the rest. |
| 739 | 6 | `static String labWords(boolean defaultCity)` | What a Research Lab is for (R4's star 10), one line from the model's constants: the investors' building for a prize, put up when a field's prize pays for an open problem a team could finish before the world (Policy > ... |
| 747 | 7 | `private Label labLine()` | A Research Lab's card's line on what a lab is for. |
| 759 | 20 | `HBox newStrip(BuildAdvice.Category c)` | A category page's strip on what is new in it (mockup 5): "New: the Pelletising Plant (from abroad, June 1955) · the Wind Farm (found here, June 1979)", for the buildings of the page that show NEW; null when none does,... |
| 781 | 5 | `static String newWords(List<BuildingsTemplate> fresh)` | The chip's tooltip after its own words, for a category with something new on it: a line "New here: the Wind Farm, the Electric Arc Furnace". |
| 788 | 9 | `static Region newDot()` | A category chip's mark of something new in it: a violet dot a little larger than the who-builds dot, ringed so the two are told apart. |

### PAVING, ON THE GRAVEL ROAD'S CARD (0.7.70) (lines 798-1583)

| line | len | member | says |
|---:|---:|---|---|
| 815 | 54 | `VBox pavingBlock(BuildingsTemplate gravel, String page, EnumSet<BuildingType> types)` | PAVE THEM (0.7.70; ConstructionControl, F). |
| 888 | 16 | `String[] pavingWords(BuildCard.Paving p, long n)` | The paving's words (0.7.70), worked out without drawing them (a probe reads them): {what one does and costs, its figure over its life against a new Paved Road's, the quote's line for n, "of N to pave"}. |
| 911 | 10 | `Pieces.Press pavePress(BuildCard.Paving p, long n)` | The paving's button (0.7.70): "Pave" and "choose how many" with none chosen; "Pave 3 · $85.1k" ready; held with nothing to pave, or short of the cash - paving is paid out of the treasury (Game.paveRoads()). |
| 923 | 9 | `static javafx.scene.text.Text textRun(String s, String font, double size, String colour)` | A run of words in a TextFlow, at a size and in a colour - so a line wraps where it must and never ends in "...". |
| 934 | 9 | `static javafx.scene.text.TextFlow flow(javafx.scene.Node...runs)` | ...and a TextFlow of them, as wide as a card's face. |
| 954 | 83 | `String heroDetail(BuildCard.Figures f)` | The hero's smaller line, by kind: a home's doors and who may live behind them; the branch's capital; the builders' output; an office's exports at the price of a seat; a maker's other goods, what it uses and what it ad... |
| 1044 | 14 | `static String crudeUnitWords(java.util.Map<Good, Double> made)` | What a crude unit's crude becomes, for its card's line (0.7.76): the petrol and diesel the city burns, and the rest it ships, in litres - "into 580,170 L of petrol and 1,402,078 L of diesel, and 7.7M L of four product... |
| 1065 | 33 | `static List<String> conversionUnitLines(BuildingsTemplate t)` | What a refinery's conversion unit is, in sentences, before its products (0.7.80, batch O4): its size and its feed, where the feed comes from, what its kind needs or does that the others do not, and when it runs - off ... |
| 1100 | 8 | `static String goodsList(java.util.Map<Good, Double> goods)` | Goods and their counts: "1,320 t of iron ore", "5,000 kg of dairy and eggs and 1,400 kg of meat". |
| 1118 | 20 | `Label shortLine(BuildingsTemplate template)` | The builders' two offers (FC1; FC2), a small line under the price row: the city's builders' premium on the work and the months queued at home, and the foreign crews' excess and the months past which the queue is their... |
| 1145 | 12 | `public static String buildersShortInfo(Currency money)` | What the builders' premium and the foreign contractor are, in two sentences, from the model's own constants (BuildersShort): the build card's line says it in its tooltip, the Construction page's gauge in its (i). |
| 1168 | 24 | `List<javafx.scene.Node> cardBars(BuildCard.Figures f, BuildCard.Group group, BuildAdvice.Measure m)` | The two bars. |
| 1194 | 25 | `static String[] barWords(BuildCard.Figures f, BuildAdvice.Measure m)` | The bars' labels and figures: {label 1, figure 1, label 2, figure 2}, label 2 null for no second bar. |
| 1221 | 4 | `static String landWords(double sqFt)` | The land a bar reads, kept in square feet, as every area reads since 0.7.68 (LandManager.areaWords(): "23.2 m²", "0.0743 km²"); a dash for none. |
| 1237 | 22 | `HBox investorsLine(BuildingsTemplate t, BuildCard.Investors inv)` | THE INVESTORS' LINE, on a market card: if investors have an order on its site, that, with the count and the wait; otherwise the sector's own word for the month (Game.getLastInvestment(), filed per sector, so it can na... |
| 1261 | 7 | `private static void investorsTip(javafx.scene.Node over, BuildCard.Investors inv)` | The investors' whole word for the month and their estimate of one, over a line about them. |
| 1274 | 11 | `String depotWords(BuildCard.Depot d, BuildCard.Investors inv)` | The Truck Depot's line after "Freight" (FR4, the study's board 4): while a depot of it is on site for investors it is building (investorsWords()' own count and wait); else whether Freight would build one now - the tru... |
| 1287 | 6 | `static String tonnesAYear(double tonnes)` | Tonnes a year as the berth cards say them: "2.4 Mt a year", "310 kt a year", "850 t a year". |
| 1305 | 52 | `HBox paybackLine(BuildAdvice.BerthPayback p)` | A SEA TERMINAL'S PAYBACK LINE (FR4; the study's board 4: "a line ports never had"). |
| 1367 | 35 | `VBox portChooser(BuildingsTemplate template, Runnable after)` | WHERE A SEA TERMINAL STANDS, once the city owns shore on more than one landmass (ET5, 2026-10-25): a chip for each landmass with shore (Game.portLandmassChoices(), home first; an island no port links says so), the one... |
| 1410 | 39 | `VBox bridgeBlock(BuildingsTemplate template, Runnable after)` | WHERE A LONG BRIDGE GOES (ET6, 2026-10-26): a chip for each landmass the city owns but home (Game.bridgeChoices(); home alone where it owns no other, and then no chips), the one the order is for lit (Game.bridgeLandma... |
| 1451 | 4 | `String noBridgeWhy(BuildingsTemplate t, String old)` | NO_BRIDGE's reason for an order, in the survey's words (BridgeView.refusal()); `old` where the survey says none. |
| 1461 | 9 | `void openPortCardFor(int landmass)` | "Build a port there" (ET5): the sea terminal's card on the Infrastructure page, with the landmass chosen for its next order (Game.choosePortLandmass(): one order's), so that a notice's button and the no-land page's do... |
| 1472 | 5 | `String noCoastWhy(BuildingsTemplate t, String old)` | NO_COAST's reason for an order in the words of the old refusal (`old`), or - once the city owns ground on more than one landmass - on the landmass the card picked (LandmassView.noShoreQuote()). |
| 1479 | 7 | `static String yearsWords(double years)` | Years as a payback says them: "11 years", "1.5 years", "over 100 years". |
| 1491 | 19 | `String[] investorsWords(BuildCard.Investors inv)` | The line's words after "Investors": {what they are doing or last said, " · this one: " and the gate - or null}. |
| 1512 | 29 | `String gateWords(BuildCard.Gate gate)` | A gate, in the words its own refusal uses: the deposit, the licence, the staffing test's why, landReason()'s land, the estimate's loss, consider()'s interest on its whole cost (0.7.122), and a landlord's home's mortga... |
| 1550 | 8 | `static String interestWords(BuildCard.Gate gate)` | An INTEREST gate in words (0.7.122, batch C1): what one would earn a month against PROFIT_OVER_INTEREST times its interest on its whole cost - a month's interest and the rate it is struck at, the real one the test rea... |
| 1566 | 17 | `static String lenderWords(BuildCard.Gate gate)` | A LENDER gate in words (I13-L): the mortgage lender's test of a landlord's home, in the lender's words and the figures of Game.lenderTest() - the call the landlords' order makes (Mortgage.Decision.refusal()'s sentence... |

### THE MATERIALS' LINES (0.7.142, batch I13; docs/studies/spec-materials.md (lines 1584-1953)

| line | len | member | says |
|---:|---:|---|---|
| 1602 | 14 | `VBox materialsBlock(BuildingsTemplate t)` | The block: one label a line, each {words, colour} of materialsWords(). |
| 1618 | 19 | `List<String[]> materialsWords(BuildingsTemplate t)` | A materials building's lines, worked out without drawing them (a probe reads them): each {words, colour, key}, in the block's order; the key says which line it is, for the scope that draws it. |
| 1645 | 24 | `static String[] standsWords(BuildCard.Stands at)` | Where it stands: "stands on 20 sites of one hematite field · the city's: 4 hematite, 23 magnetite, 3 of its kind spoken for · 161.7M t of hematite ore left · fits" - "does not fit" in red, the field it lacks being the... |
| 1675 | 8 | `String[] bridgeWords(BuildCard.Bridge b)` | A long bridge's crossing as its card says it (ET6; BuildCard.bridge(), BridgeView): with a crossing found, "To Island 2: 12.4 km over water up to 24 m deep (mean 11 m); the span $1.92B and 1.4M points, the landings $3... |
| 1685 | 5 | `static String pointsWords(double points)` | A count of construction points as a card says it: "3,899", "1.4M" from a million. |
| 1692 | 4 | `static String bridgeSpanWords(Game.BuildQuote q)` | The quote's line for a long bridge's span (ET6; Game.BuildQuote's bridgeLengthM, bridgePoints and bridgeCost): "Span of 12.4 km: 1.4M points of builders' work, $1.92B". |
| 1698 | 4 | `static String deepWaterWords(Game.BuildQuote q)` | The quote's line for a floating platform's or its well's deep-water works (DW1; Game.BuildQuote's deepWaterDepthM, deepWaterPoints and deepWaterCost): "Deep water, 656 m down: 40K points of builders' work, $199M" (a p... |
| 1704 | 14 | `static String[] hydroWords(BuildCard.Hydro h)` | A hydro station's river (HY1): "stands on a river with a drop: 2 of 3 free · the best site 60 m wide, 30 m of head", red when there is none. |
| 1720 | 14 | `static String weighedWords(BuildCard.Weighed w)` | How its sector weighs one: "its whole cost $268.6M, its ground and 2,538 lorries ($173.0M) with it · it would earn $1.2M a month on it, 0.45% a month · the money gate asks $1.5M". |
| 1736 | 9 | `static String powerWords(BuildCard.Power p)` | Its own power: "makes 60,000 kW of its own power: its 51,400 kW draw, and 8,600 kW sold to the grid, $X a month at the works' price". |
| 1747 | 7 | `static String oldMetalWords(BuildCard.OldMetalBought o)` | The old metal it buys: "buys the city's old steel first: 10,500 t a month at $X a tonne · 12,300 t arose last month, 10,500 t of it the yards standing take". |
| 1756 | 15 | `static String outletWords(List<BuildCard.Outlet> outlets)` | Where what it makes goes: "acid to Copper Mining, 3,500 t a month at nameplate · anode to its own works first" - or "nobody here buys lumber: it ships". |
| 1773 | 6 | `static String crewWords(BuildCard.CrewRule rule, BuildingsTemplate t)` | A crew's E: "E: the forest it may cut, 3.5M m³, would last 150 months of the crews' cut with one more; it asks 120 · room for 3 more, 7 in all". |
| 1788 | 6 | `Label needsLine(BuildCard.Figures f)` | What it needs: its posts by job - or "needs no staff" - then, on a market card, the share of them the owner's staffing test says the city could fill, below 99.5%; then its land, red with " - more than is free" when it... |
| 1800 | 7 | `static String electricityWords(BuildCard.Figures f)` | PW8: the card's Electricity words: the draw the building will be billed when it opens (BuildCard.Figures.drawWhenOpen()), and its building's nameplate beside it where the year draws less, "26 W, of its 1.0 kW" on a 19... |
| 1809 | 34 | `String needsWords(BuildCard.Figures f)` | ...its words. |
| 1850 | 5 | `static String prepWords(Game.BuildQuote q)` | The quote's line for a foothill site (ET2; Game.BuildQuote's prepSqFt, prepPoints, prepCost): "Preparing 743 m² of foothill: 3.1 points of builders' work, $82.4k" - the ground the order has to cut pads in before its f... |
| 1864 | 13 | `static String worksWords(Game.BuildQuote q)` | The quote's line for a highway or a railway over the city's slopes (ET4; Game.BuildQuote's worksSqFt, worksPoints, worksCost and worksMix): "Cuts, viaducts and tunnels for its 5,853 m² over the city's ground (foothill... |
| 1889 | 3 | `Pieces.Press orderPress(BuildCard.Verdict v, long n)` | What a Build button says for n of a building (0.7.34), off the verdict the quote line reads (BuildCard.verdict(), Game.quoteBuild()): with none chosen, "Build" and "choose how many"; ready, "Build 3 · $37.5M", the cou... |
| 1894 | 30 | `Pieces.Press orderPress(BuildCard.Verdict v, long n, BuildingsTemplate t)` | ...for the building ordered (ET5): once the city owns ground on more than one landmass a sea terminal's NO_COAST names the landmass it was asked for ("No shore on Island 2"), a plant's the linked ground; `t` null, or ... |
| 1933 | 3 | `String[] quoteVerdict(BuildCard.Verdict v)` | The quote's verdict and its colour, in buildStack()'s order: no deposit, no coast (0.7.59) and nobody licensed in red - warned here since 0.7.25, where they were found only after the click - then short of land in red,... |
| 1938 | 13 | `String[] quoteVerdict(BuildCard.Verdict v, BuildingsTemplate t)` | ...for the building ordered (ET5): NO_COAST on a city that owns ground on more than one landmass says which ("no shore on Island 2"); `t` null, or a city on one landmass, is the old words. |

### the keyboard (lines 1954-2049)

| line | len | member | says |
|---:|---:|---|---|
| 1975 | 1 | **type** `record PageCard(BuildingsTemplate template, Runnable reprice)` | One card on the page showing now: what it builds, and how it reprices itself in place. |
| 2002 | 12 | `boolean buildPending()` |  |
| 2020 | 12 | `boolean clearPending()` | Every quantity on the page back to none, each repriced in place rather than the page redrawn (see REPRICED IN PLACE, in orderControls()). |
| 2038 | 10 | `void showPendingHint()` | The keys' caption, shown at the foot while anything on the page is typed: the foot grows into the tiles' scroller, so the tiles over it keep their place and it takes no line while there is nothing to say (it kept one ... |

### THE OVERVIEW (0.7.24) (lines 2050-2301)

| line | len | member | says |
|---:|---:|---|---|
| 2086 | 10 | `void showOverview()` | The Build tab's front page. |
| 2103 | 42 | `void drawOverview()` | The Overview itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |
| 2150 | 27 | `private VBox overviewPanel(List<CityNeeds.Need> all, List<BuildAdvice.Suggestion> advice)` | The Overview in the panel (UX7): the city's job a line each, what would help most a line each with its Build, the island to link, and automatic building; whose the rest is the head's two sets say. |
| 2179 | 28 | `private HBox jobLine(BuildAdvice.Category c, List<CityNeeds.Need> all)` | One of the city's five as a line (the panel's Overview): its worst need as a small ring, its caption, and what is on site. |
| 2209 | 47 | `private HBox suggestionLine(BuildAdvice.Suggestion s)` | One suggested order as a line (the panel's Overview): the building's icon, how many, what it moves and by how much, its price and its Build; the rest of its card's words are its tooltip, and a click shows it on its page. |
| 2258 | 9 | `private void showSuggestion(BuildAdvice.Suggestion s)` | A suggestion's Show: its category, on the ring it serves, its building picked and its count typed. |
| 2268 | 3 | `private Game.BuildRun quoteSuggestion(BuildAdvice.Suggestion s)` |  |
| 2273 | 4 | `private void placeSuggestion(BuildAdvice.Suggestion s, Game.BuildRun offer)` | An opening takes the offer shown on its advice; resurfacing uses the Gravel Road card's command. |
| 2279 | 16 | `HBox overviewLead()` | The one line: whose job the city's works are. |

### the city's job (lines 2302-2528)

| line | len | member | says |
|---:|---:|---|---|
| 2305 | 12 | `javafx.scene.layout.GridPane cityJob(List<CityNeeds.Need> all)` | The five, a tile each. |
| 2319 | 11 | `static CityNeeds.Go goOf(String category)` | Which of NEEDS YOU's doors a city category is. |
| 2332 | 3 | `static String verdict(int level)` | A verdict's colour: green, amber or red, as NEEDS YOU colours its rows; -1, no verdict, is the city's blue. |
| 2340 | 1 | **type** `record Shown(String figure, double arc, String caption, String detail)` | What a ring says: its figure, how much of it is drawn, a caption of a few words and a smaller line. |
| 2348 | 60 | `Shown shown(CityNeeds.Need n)` | A need, as a ring shows it: the figure NEEDS YOU judged, worded for the ring. |
| 2410 | 1 | `static String pct(double share)` | A share as a whole per cent; a dash for one that is not a number (a network with nothing supplying it). |
| 2413 | 1 | `static String servedWords(CityNeeds.Served s)` | A served gauge's words after its figure (0.7.41), the same on every screen: the verdict's own since UX4 (CityNeeds' Served.words()) - "short", "served, tight", "served, enough", never "served" under a short ring. |
| 2416 | 3 | `static String servedTone(CityNeeds.Served s)` | ...its colour: the one verdict's, or the city's blue where no line judges it. |
| 2421 | 1 | `static double arc(CityNeeds.Served s)` | ...and its ring's arc, the verdict's own (Served.arc()): a ring is full when the need is met, and a short one shows its gap (0.7.41: a load's ring was full when it was over). |
| 2424 | 17 | `Shown fine(String category, List<CityNeeds.Need> all)` | A category with nothing near its line: a few words, and the figure nearest one. |
| 2443 | 7 | `long onSiteIn(BuildAdvice.Category c)` | Buildings on site in a category, for anybody's order (the Strategic Reserve in Infrastructure's, not Industry's: Category.holds()). |
| 2452 | 6 | `long standingIn(BuildAdvice.Category c)` | ...and standing. |
| 2460 | 10 | `HBox onSiteLine(long n, String none)` | A crane and "N on site", in the building colour, or a quiet word when there is nothing. |
| 2481 | 47 | `VBox jobTile(BuildAdvice.Category c, List<CityNeeds.Need> all)` | One of the city's five: its worst need as a ring, a caption, a line, and what is on site. |

### what would help most (lines 2529-2856)

| line | len | member | says |
|---:|---:|---|---|
| 2539 | 31 | `javafx.scene.Node adviceTotal(List<BuildAdvice.Suggestion> cards)` | "all three ≈ $X of your $Y", and the button that orders them ("Build all three", 0.7.34; a step chip, "Order all three", before). |
| 2578 | 3 | `Pieces.Press allPress(List<BuildAdvice.Suggestion> cards)` | "Build all three" or "Build both" (0.7.34), read off the run the model will place (0.7.51; each card's own look, until then, said GO for runs the model stopped): held when Game.buildRunAhead() stops it short, with the... |
| 2582 | 31 | `private Pieces.Press allPress(List<BuildAdvice.Suggestion> cards, Game.BuildRun offer)` |  |
| 2615 | 3 | `void orderAll(List<BuildAdvice.Suggestion> advice)` | The suggestions as one run (0.7.40, placeRun(); BuildAdvice.run() since 0.7.51): funded whole when it is more than the cash, each placed in turn by its own button's path; the first refusal stops the run, as Enter's does. |
| 2620 | 16 | `javafx.scene.Node adviceRow(List<BuildAdvice.Suggestion> advice)` | Up to three cards, or a line saying there is nothing to suggest. |
| 2638 | 4 | `String gaugeText(BuildAdvice.Measure m, java.util.Map<BuildingsTemplate, Long> added)` | A measure's gauge with these buildings standing as well, as its ring writes it (0.7.41): what a served measure serves, else figureText() of its figure. |
| 2644 | 15 | `String figureText(BuildAdvice.Measure m, double f)` | A measure's figure, worded as its ring words it: a share, a load, months, people, or a multiple of Canada's crime - for a served measure (0.7.41) gaugeText() reads what it serves instead. |
| 2666 | 24 | `String doesWhat(BuildAdvice.Suggestion s)` | What a suggested order does, in a line. |
| 2692 | 6 | `static BuildAdvice.Measure showOn(BuildAdvice.Suggestion s)` | The measure Show opens a category on, for a suggestion: transit's ring for a line, death care's for the plots. |
| 2700 | 93 | `VBox suggestionCard(BuildAdvice.Suggestion s)` | One suggested order: the need, before and after, the count and the building, its three lines (cardWords(), 0.7.51), its price, Show, and its Build button. |
| 2805 | 1 | **type** `record CardWords(String does, String sized, String land, String landTip, String heldBack)` | A suggestion card's three lines (0.7.51), worked out without drawing them (a probe reads them): what the order does - and, on credit, by how much the cash the cards before leave falls short; when it opens and what it ... |
| 2807 | 27 | `CardWords cardWords(BuildAdvice.Suggestion s)` |  |
| 2836 | 3 | `static String suggestionName(BuildAdvice.Suggestion s)` | A suggestion's building as its card names it (0.7.70): its own name, or the gravel roads a paving paves. |
| 2841 | 1 | `static String pct1(double share)` | A share as a percentage to one place: .0135 reads "1.4%" (the card's growth line puts its own "+"). |
| 2850 | 6 | `private Pieces.Press suggestionPress(BuildAdvice.Suggestion s, Game.BuildRun offer)` | A suggestion's button (0.7.34): a card's words for its count, off the same verdict (orderPress()) - on credit as well when its quote is more than the cash the suggestions before it leave (Suggestion.needsCredit(), the... |

### AUTOMATIC BUILDING (0.7.73) (lines 2857-3170)

| line | len | member | says |
|---:|---:|---|---|
| 2900 | 3 | `static String autoHint(AutoBuilder ab)` | The heading's quiet words: on or off. |
| 2905 | 17 | `javafx.scene.layout.Pane autoRow(boolean narrow)` | The two dials and what it has done, a card each: abreast, or in the panel one over another, what it has done first. |
| 2927 | 5 | `static String[] autoMarginWords(double slack)` | The spare margin's card's two lines: its title and what it means. |
| 2934 | 13 | `static String[] autoLimitWords(AutoBuilder ab, Game g)` | The debt limit's card's two lines, and the mark under its slider: where the city stands now (0.7.81: its debt over a year of GDP; since 0.7.101 all it owes over the output of its last twelve months). |
| 2949 | 5 | `static String[] autoCashWords()` | "Build from cash anyway" (0.7.81): the lead, the two chips, and each chip's tooltip. |
| 2960 | 31 | `static List<String> autoStatusWords(AutoBuilder ab, int month)` | The third card's words: on or off, what it has done all told, its latest orders (each with why, for its tooltip), and what holds it back - {state, line, totals, held, held tooltip, then order and why in pairs}. |
| 2993 | 4 | `static Pieces.Press autoPress(boolean on)` | The switch, as its button says it. |
| 2999 | 12 | `VBox autoCard(String title, javafx.scene.Node dial, String words)` | A card in the row: its title, a dial and its words. |
| 3014 | 8 | `VBox autoMarginCard(AutoBuilder ab)` | Kept (KP3): the two dials are Ladders (kept-safe since KP2): their callbacks read the automatic builder of the game as it stands when they fire, never the one the draw held, and a redraw does not set a slider the play... |
| 3023 | 40 | `VBox autoLimitCard(AutoBuilder ab)` |  |
| 3065 | 3 | `double autoFair()` | What the builder's "at …" chip starts from: the fair yield today of the bond it sells. |
| 3098 | 10 | `static String[] askWords(AutoBuilder.OpenAsk a, int now)` | One open ask in words, apart from the nodes (a probe reads them): {the order, the measure it keeps ahead, what the order costs, raised so far, still to raise, the months open}. |
| 3115 | 55 | `List<javafx.scene.Node> autoAsks(boolean narrow)` | THE OPEN ASKS (CD2, D30): a row for each order automatic building is waiting on - the order and what it keeps ahead, what it costs, what is raised so far, what is still to raise, the months open - with Withdraw. |

### AN ISLAND TO LINK (FB13, AL1-W) (lines 3171-3297)

| line | len | member | says |
|---:|---:|---|---|
| 3181 | 9 | `List<javafx.scene.Node> linkSection()` | The section: its head and its card, or nothing while the rule has no island to link. |
| 3192 | 23 | `HBox linkCard(LandmassView.Card card)` | The card itself, in the open ask's shape: the island and what links it at the left, the price and the wait, and the door to the building's card. |
| 3217 | 8 | `void openLinkDoor(LandmassView.Card card)` | The card's door: the card of the building the link orders, with the landmass its next order is for chosen (a bridge's far landmass, or a terminal's island; the rule's, home, needs none). |
| 3231 | 10 | `void openBridgeCardFor(int landmass, BuildAdvice.Link link)` | "Build a bridge there" (FB13): the bridge's card, with the island chosen for its next order (Game.chooseBridgeLandmass()), as a notice's button lands on it - the one the rule would order where `link` names it, else th... |
| 3243 | 9 | `private VBox askFigure(String label, String value, String tone)` | One figure of an open ask's row: its small label over its value. |
| 3253 | 44 | `VBox autoStatusCard(AutoBuilder ab)` |  |

### the market builds these (lines 3298-3342)

| line | len | member | says |
|---:|---:|---|---|
| 3301 | 11 | `javafx.scene.layout.GridPane marketRow()` | The nine, quieter. |
| 3314 | 28 | `HBox marketTile(BuildAdvice.Category c)` | One of the market's: its icon, its name, what stands and what is on site. |

### A CITY CATEGORY, OPENED ON ITS NEEDS (0.7.24) (lines 3343-3873)

| line | len | member | says |
|---:|---:|---|---|
| 3374 | 4 | `BuildAdvice.Measure measureOn(BuildAdvice.Category c, List<BuildAdvice.Measure> measures, List<CityNeeds.Need> all)` | The ring a city category's page is on: the one picked (measurePicked), else its worst - read by the page as it is drawn and, for the sidebar's lit circle on Utilities, as the frame is (UX4). |
| 3380 | 5 | `static CityNeeds.Need tileNeed(String category, List<CityNeeds.Need> all)` | The need a category's tile shows, which its page opens on (UX4): CityNeeds.least() of the rows its door answers, the sidebar circle's and the Services dot's; null while every one is enough. |
| 3387 | 6 | `BuildAdvice.Measure worstMeasure(BuildAdvice.Category c, List<BuildAdvice.Measure> measures, List<CityNeeds.Need> all)` | The worst of a category's measures: its tile's need (tileNeed(); its first NEEDS YOU row until UX4), else the first ring. |
| 3403 | 4 | `int levelOf(BuildAdvice.Measure m, List<CityNeeds.Need> all)` | A measure's verdict. |
| 3409 | 20 | `String measureSubtitle(BuildAdvice.Measure m)` | A few words on what a measure is for, beside its heading. |
| 3431 | 5 | `String scarceOf(BuildTiles.Cluster k)` | What its kinds' posts are short of, for a ring's group. |
| 3438 | 13 | `String scarceWords(List<BuildingsTemplate> shown, double[] fill)` | The scarcest post of some kinds, in words (0.7.28: the Services care heading says them too). |
| 3453 | 16 | `String jobPlural(JobType job)` | A job type in plain words, plural: "doctors", "nurses", "unskilled workers". |
| 3471 | 1 | `private static String shortBy(String amount)` | A gap in a ring's line: the verdict's word and how much, once (UX4). |
| 3474 | 14 | `static String unitWords(BuildAdvice.Measure m)` | What a measure is counted in, for a ring's "short by N ..." - only care reaches it since 0.7.25, when the cards' "serves N ..." moved to BuildCard.doesWords(). |
| 3490 | 3 | `static String perTenThousand(double staff)` | The staff bar's figure: a tenth below a hundred, whole and grouped above. |
| 3500 | 2 | **type** `record RingWords(String figure, double arc, String tone, String shortLine, String onSite, long units, CityN...` | What a ring says, worked out without drawing it: its figure, how much of it is drawn, its verdict's colour, how far short in people or places, and what is on site with its wait. |
| 3503 | 126 | `RingWords ringWords(BuildAdvice.Measure m, List<CityNeeds.Need> all)` |  |
| 3631 | 3 | `static String wordsAt(double size, String colour)` | Words at a size between Palette's steps (0.7.24's cards and rings), in a colour. |
| 3636 | 3 | `static String figureAt(double size, String colour)` | A figure at a size between Palette's steps: Palette.figure()'s face. |
| 3641 | 3 | `static String shortOrWhole(double v)` | A figure that may be large: "2,500", "120k", "1.2M". |
| 3648 | 5 | `String moneyBarInfo()` | The money bar's (i) (0.7.45): what a build's money is struck at this month. |
| 3655 | 7 | `String roadBarInfo()` | A road card's money bar's (i) (0.7.70): what its cost over its life is made of - BuildAdvice.lifetime(), the advice's own figure. |
| 3669 | 19 | `VBox barRow(String label, String value, double share, String colour, double wide, String svg, boolean track)` | One of the card's two bars: what it measures, its figure, and the bar scaled across its group - with no track when `track` is false (0.7.25): a group of one, where a full bar compares nothing, or a card with nothing t... |
| 3700 | 112 | `void refreshOrderBar()` | The order bar: what the page's steppers add up to, its price against the cash, the picked measure now, when what is on site opens and with the order - as a stacked bar and in figures - what the order needs, and one Bu... |
| 3814 | 5 | `private static<R extends Region> R orderBox(R bar, String padding)` | The order bar's box. |
| 3821 | 40 | `private VBox orderMeasured(BuildAdvice.Measure ring, java.util.Map<BuildingsTemplate, Long> order, long ordered, boolean narrow)` | The order bar's middle: the measure now, when what is on site opens and with the order, in figures and as a stacked bar. |
| 3863 | 4 | `private double served01(BuildAdvice.Measure m, java.util.Map<BuildingsTemplate, Long> added)` | The order bar's share of a measure, 0 to 1: what it serves, or its cover where it is not served. |
| 3869 | 4 | `Pieces.Press orderBarPress(long units, double total, double cash)` | The order bar's Build (0.7.34): "Build 5 · $X" with the order's total, or "Build 5 on credit · $X" past the cash. |

### A CATEGORY'S PAGE (UX7, 2026-12-01; UX1's P4 A, its mockups 9 and 10) (lines 3874-4099)

| line | len | member | says |
|---:|---:|---|---|
| 3904 | 4 | `private void showCategory(BuildAdvice.Category c)` | A category's page, drawn over its last draw's nodes (KP3); another page is an arrival (keepBuild()). |
| 3910 | 1 | `void showCityCategory(BuildAdvice.Category c)` | A city category's page. |
| 3913 | 6 | `String pickedOnPage()` | The kind picked on the category on show, or null: none, one of another's, or the Overview. |
| 3921 | 1 | `void again()` | The page on show drawn again: a filter, a tile or a family pressed. |
| 3929 | 32 | `void drawCategory(BuildAdvice.Category c)` | A category's page itself, put in the window through BuildPanel.lay(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |
| 3963 | 5 | `private VBox foot(BuildAdvice.Category c, BuildTiles.Page page, BuildTiles.Tile tile, boolean narrow)` | The foot: the card of the tile picked, else what a tile is for and what limits a build; under it the order bar while anything on the page is ordered. |
| 3970 | 9 | `void file(BuildingsTemplate t, Runnable own)` | A tile or a row drawn, filed for the keyboard and the order bar: its own reprice, then the foot's card's while it is its, then the bar. |
| 3981 | 10 | `private void filed(BuildTiles.Page whole)` | Every kind of the page filed in its whole order, whatever is drawn: one no tile is drawn of says its count in its folded family's header, if that is where it is. |
| 3993 | 4 | `private void ordered()` | What is ordered changed: the keys' caption and the order bar said again. |
| 3999 | 9 | `private void count(String name, long n)` | The count of a kind set by the foot's field: its tile's corner, its card, the bar. |
| 4010 | 3 | `void landed(Object key, Region node)` | A building or a ring the page was opened on (openOnBuilding(), openOn()) is brought to the top once it is laid. |
| 4015 | 21 | `HBox ways(String current)` | At the head's right: automatic building while it is on, what is on site (the way to the construction page: Sites, Timeline, Demolish), the receipts. |
| 4038 | 45 | `private VBox idle(boolean narrow)` | With no tile picked: what a click does, and the four limits every order meets - the ground, the yard, the import price, the builders. |
| 4085 | 4 | `private String limitsWords()` | The yard, the import price and the builders in words: the idle foot's limits, for the card's price. |
| 4090 | 9 | `private static HBox limit(String what, String figure, String tone)` |  |

### THE CARD AT THE FOOT (UX7) (lines 4100-4489)

| line | len | member | says |
|---:|---:|---|---|
| 4106 | 8 | **type** `private static final class Fitted extends javafx.scene.control.ScrollPane` | A scroller as tall as what it holds, to a most. |
| 4108 | 1 | `public javafx.geometry.Orientation getContentBias()` _(in BuildScreen.Fitted)_ |  |
| 4109 | 4 | `protected double computePrefHeight(double width)` _(in BuildScreen.Fitted)_ |  |
| 4120 | 106 | `private VBox chosen(BuildAdvice.Category c, BuildTiles.Cluster k, BuildTiles.Tile tile, boolean narrow)` | The card of the tile picked: its head, its four figures, what the city used of what it makes, the warning where its owner would lose, what comes with it - where it came from, where a port or a bridge stands, a gravel ... |
| 4228 | 4 | `private boolean dearBuilders(BuildingsTemplate t)` | Whether an order placed now pays more for the builders' work, or sends some of it abroad: what the builders' line is on the card for, rather than behind its (i). |
| 4234 | 60 | `private HBox chosenHead(BuildAdvice.Category c, BuildTiles.Cluster k, BuildTiles.Tile tile)` | The card's head: the building's own icon and colour, its name, whose it is and what is on site of it, the way to its page, the (i) and the ×. |
| 4296 | 17 | `Label infoDot(String key)` | The (i): a click opens what the card leaves out (details()), a second puts it away. |
| 4315 | 40 | `private javafx.scene.layout.GridPane chosenFigures(BuildTiles.Cluster k, BuildTiles.Tile tile, boolean narrow)` | The card's four figures: what it gives, its price all in, its price in months of what it adds (or per unit of what it gives), its staff. |
| 4357 | 19 | `private static VBox figure(String caption, String value, String tone, String of, String ofTone, String star)` | One of the card's figures: its caption, the figure, and what it is of. |
| 4378 | 12 | `private String staffWords(BuildCard.Figures f, int most)` | The changes by kind, releases first, with the remaining kinds counted. |
| 4391 | 6 | `String jobChangeWords(JobType job, long posts)` |  |
| 4398 | 3 | `private static String monthlyCostWords(double amount)` |  |
| 4403 | 6 | `private HBox chosenUsed(BuildTiles.Cluster k, BuildTiles.Tile tile)` | What the city used of what it makes, against what is made here: a maker's own good, else its group's pair; null where there is none (a city building's is its ring's, over its tiles). |
| 4411 | 14 | `private HBox losesLine(BuildTiles.Tile tile)` | The warning: what its owner would lose on one a month, by the investors' own estimate - and that what the city builds of a market kind is its owner's, loss and all. |
| 4427 | 46 | `private List<javafx.scene.Node> details(BuildTiles.Cluster k, BuildTiles.Tile tile)` | What the (i) opens: the rest of what it gives, its two bars, what it needs, the investors' line, the materials' lines, what it does in sentences, and the figures a card leaves out. |
| 4475 | 14 | `HBox statPair(String label, String value)` | A label and a figure, on one line. |

### HOW IT IS ORDERED (UX7) (lines 4490-4706)

| line | len | member | says |
|---:|---:|---|---|
| 4493 | 1 | **type** `record Order(HBox row, Pieces.ActionButton build, javafx.scene.control.TextField count, Label quoted, Runna...` | The card's order line: how many, Build (or why not, and what would mend it), the quote under it, and how they reprice in place. |
| 4516 | 44 | `Order orderControls(BuildingsTemplate template, String key, String page, EnumSet<BuildingType> types)` | How the card's building is ordered: at once, where the map itself puts it (UX5's packing, when it opens), one, or as many as are typed beside it. |
| 4562 | 40 | `private javafx.scene.control.TextField countField(String key)` | How many: empty is one. |
| 4607 | 6 | `static long countTyped(String typed)` | What is typed in the count: a whole number, with a thousand's comma or "k" and "m" for thousands and millions, COUNT_MOST at most; 0 for nothing and for anything else. |
| 4618 | 5 | `private Label pendingHintLabel()` | The caption under the grid that says the two keys, made for the page's scope. |
| 4629 | 32 | `String groupSubtitle(BuildCard.Group group)` | What a market group is for, beside its name: the goods a maker group makes and what from, off the templates' own goods; a few words for the rest. |
| 4663 | 4 | `static String andList(List<String> words)` | "a, b and c". |
| 4669 | 30 | `String groupNote(BuildCard.Note n)` | A group's note, in words (BuildCard.NoteKind). |
| 4701 | 5 | `static String doors(double shortfall)` | Households of a segment without a door, or the doors to spare (RealEstate.doorShortfall(), negative when there are). |

### THE STAT CARD (lines 4707-5405)

| line | len | member | says |
|---:|---:|---|---|
| 4722 | 5 | `Region cardGap()` | A hairline of space, used where a blank line would be too much. |
| 4729 | 8 | `static String cargoWords(ham.citybuildersim.Ports.Cargo k)` | Some of a kind of cargo's goods, in words (0.7.86; Good.cargo()): four or fewer, never the whole list. |
| 4756 | 3 | `public List<String> whatItDoes(BuildingsTemplate t)` | Package-private, not private, so BuildMenuCheck can read the sentences back. |
| 4761 | 386 | `List<String> whatItDoes(BuildingsTemplate t, ham.citybuildersim.NewUnit u)` | ...for one new building already resolved (QN1): its output, draw and inputs are the unit's (a card's, BuildCard.Figures.newUnit()); its kind and words the template's. |
| 5149 | 3 | `static String unitsOf(Good g)` | A good after its count, as a card's hero writes it (BuildCard.goodWords()), with the tonne in full: " tonnes of steel", " cars". |
| 5158 | 21 | `List<String> labLines(BuildingsTemplate t)` | What a Research Lab does (BMD1), off the model: the problems its researchers take (Research.month()), how a find's prize is split (Research.Purse; Game.payPrizes()), and the field's prize now. |
| 5186 | 29 | `List<String> whatSafetyItGives(BuildingsTemplate t)` | The police and the prisons (2026-09-11). |
| 5224 | 78 | `public List<String> whatCareItGives(BuildingsTemplate t)` | The healthcare version, which needs the care type and not the category. |
| 5304 | 16 | `public String jobLabel(JobType job)` | JobType, in words a player reads rather than the enum constant. |
| 5331 | 74 | `HBox receiptCorner(String menuTitle, EnumSet<BuildingType> categories)` | The receipt dot, top-right of the menu, and the popover it opens with the last purchases (0.7.20; the card was in the page and showed one). |

### the last purchases (0.7.20) (lines 5406-6126)

| line | len | member | says |
|---:|---:|---|---|
| 5412 | 1 | **type** `record Receipt(int serial, String name, long quantity, double total, double salesTax, int month)` | One purchase, as the receipt shows it: what and how many, what it cost all in, the sales tax in that, and when. |
| 5436 | 3 | `void noteReceipt(Game.BuildQuote quote)` | After an order went through: the receipt the model wrote for it, with the sales tax off the quote it was charged on - quoted just before the order, against the city the order was then placed in, as Game.processBuildOr... |
| 5440 | 5 | `private void noteReceipt(int serial, String name, long count, double paid, Game.BuildQuote quote)` |  |
| 5447 | 4 | `void forgetReceipts()` | Another city, founded or loaded (UserInterface.anotherCity()): its purchases are not this one's. |
| 5452 | 18 | `private void openReceipt(Button dot)` |  |
| 5472 | 6 | `void closeReceipt()` | Close the receipt, if it is open. |
| 5480 | 23 | `private VBox receiptCard()` | The card in the popover: the last purchases, newest first, each with its total and the tax in it. |
| 5504 | 6 | `Label receiptLine(String label, String value)` |  |
| 5519 | 12 | `String schoolHeading(EducationType type)` | A school's heading, and what it is actually for. |
| 5540 | 19 | `String schoolSubtitle(EducationType type)` | One line, like the care subtitles beside it. |
| 5561 | 10 | `String careHeading(CareType care)` | The group's name, in the player's words rather than the enum's. |
| 5579 | 22 | `String careSubtitle(CareType care)` | What building one of these actually gets you. |
| 5631 | 5 | `void showNoDepositMenu(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories)` | The city has the money, the land, and nothing to dig. |
| 5638 | 45 | `void drawNoDeposit(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories)` | The no-deposit page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. |
| 5689 | 14 | `static String[] noDepositPage(Resource site, String building, long quantity, long owned, long committed, double left)` | The no-deposit page's words, for iron or oil (0.7.62; pure, so a probe measures them): the title, the WHY section's five lines, the reserve line and the Buy's sub-line. |
| 5711 | 16 | `static String[] noDepositAtSea(boolean platform, String building, long quantity, long owned, long committed, double left)` | ...and for the oil at sea (0.7.91; pure, as above): an Offshore Platform with no sea field to take it (Oil.FLOATING_MAX_DEPTH_M deep at most, DW1), or a Platform Well with no free slot - `owned` is Game.sitesFor()'s, ... |
| 5740 | 9 | `static String ironPaybackWords(BuildAdvice.Payback p)` | Whether the cheapest iron field pays back here, as the no-deposit page says it under its Buy (0.7.101, Jerus's decision B: "the build advice says when an iron field won't pay back for a small town"): the test player's... |
| 5751 | 7 | `static String noDepositWords(LandParcel p, Resource site)` | The no-deposit page's Buy: "Buy the cheapest: East 7 · 1 iron site, 12.8 Mt for US$6.16M" (or oil sites, 0.7.62) - its sites and, since 0.7.64, its tonnes: the whole of every field centred in it; "the cheapest" since ... |
| 5769 | 5 | `void showNoCoastMenu(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories)` | The city has the money and the land, and no sea to draw (0.7.59). |
| 5776 | 54 | `void drawNoCoast(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories)` | The no-coast page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. |
| 5838 | 5 | `void showNoRiverMenu(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories)` | The city has the money and the land, and no river with a drop to dam (HY1). |
| 5845 | 24 | `void drawNoRiver(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories)` | The no-river page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. |
| 5877 | 5 | `void showNoWaterMenu(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories)` | The city has the money and the land, and no water to cool a steam plant (PW2). |
| 5884 | 21 | `void drawNoWater(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories)` | The no-water page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. |
| 5914 | 5 | `void showNoBridgeMenu(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories)` | The city has the money and the land, and the model finds no way across the water (ET6). |
| 5921 | 21 | `void drawNoBridge(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories)` | The no-way-across page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. |
| 5950 | 5 | `void showNoLicenceMenu(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories)` | Nobody licensed to practise in it. |
| 5957 | 37 | `void drawNoLicence(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories)` | The no-licence page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. |
| 5996 | 5 | `private Label refusalTitle(String text)` | A refusal page's title, kept. |
| 6013 | 6 | `void showNoLandMenu(BuildingsTemplate selected, long quantity, String prevTitle, EnumSet<BuildingType> prevCats)` | The city has the money and nowhere to put the building. |
| 6021 | 83 | `void drawNoLand(BuildingsTemplate selected, long quantity, String prevTitle, EnumSet<BuildingType> prevCats)` | The no-land page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. |
| 6106 | 6 | `private Button pageButton(String text, Runnable go)` | A button on a refusal page, kept: the one the last draw made, its words set and its action set at every draw. |
| 6114 | 3 | `static String noLandWords(LandParcel p)` | The no-land page's Buy: "Buy the best: 3.4 km² for US$12.1M" (spec-land 2.8). |
| 6119 | 7 | `static String noLandSub(LandParcel p, double shortSqFt)` | ...and what it is: bare ground that covers the shortfall, the ore left to the deposit's own page (batch J1c) - or, with no bare offer big enough, the best value, and buy again. |

### ONE FUNDING PAGE FOR THE RUN (0.7.40) (lines 6127-6864)

| line | len | member | says |
|---:|---:|---|---|
| 6179 | 1 | **type** `record RunFrom(String title, EnumSet<BuildingType> categories, boolean cards)` | Where a run came from: the page to come back to, and whether its orders are that page's cards - each taken off its card once placed, the rest left on theirs. |
| 6182 | 5 | `static java.util.LinkedHashMap<BuildingsTemplate, Long> runOf(BuildingsTemplate t, long n)` | One order as a run of one. |
| 6189 | 8 | `static java.util.LinkedHashMap<BuildingsTemplate, Long> firstOf(java.util.Map<BuildingsTemplate, Long> run, int n)` | The first `n` orders of a run. |
| 6199 | 8 | `static String runNames(java.util.Map<BuildingsTemplate, Long> run)` | A run's orders in words, the order bar's way: "5 × Walk-in Clinic + 3 × Paved Road". |
| 6214 | 3 | `boolean placeRun(java.util.Map<BuildingsTemplate, Long> run, RunFrom from)` | A run placed (0.7.40): funded first when the orders that can go ahead cost more than the cash (showBuildFunding()), otherwise placed in turn as they always were. |
| 6219 | 3 | `boolean placeRun(java.util.Map<BuildingsTemplate, Long> run, RunFrom from, Runnable then)` | ...drawing what is given once it is placed, in the place of the page it was ordered from (the console's quick-build tiles' order from the bare ground, UX14): a refusal and a gap in the money have their own pages eithe... |
| 6223 | 3 | `private boolean placeRun(Game.BuildRun offer, RunFrom from)` |  |
| 6227 | 5 | `boolean placeRun(Game.BuildRun offer, RunFrom from, Runnable then)` |  |
| 6255 | 29 | `private boolean goAhead(RunFrom from, String paper, Runnable then, java.util.function.Supplier<Placed> placing)` | ...with the placing a parameter (UX16): the run's orders are placed by `placing` and nothing else of goAhead() is inside it, so a way to pay that lets the cash go under for the placing alone (the overdraft, Game.onThe... |
| 6286 | 3 | **type** `record Placed(java.util.LinkedHashMap<BuildingsTemplate, Long> built, java.util.LinkedHashMap<BuildingsTemp...` | What placing a run in turn did: the orders placed, the orders left - the one that stopped it first - and buildStack()'s answer there, SUCCESS when nothing stopped it. |
| 6291 | 3 | `Placed placeInTurn(java.util.Map<BuildingsTemplate, Long> run, RunFrom from)` | goAhead()'s placing, without the page it then draws (a probe runs it): each order through buildStack() until one is not placed, each placed one's receipt noted and, from the cards, its card emptied. |
| 6295 | 13 | `private Placed placeInTurn(Game.BuildRun offer, RunFrom from, GapFunding.Quote funding, Auction.Cap cap)` |  |
| 6316 | 2 | **type** `record RunWords(java.util.LinkedHashMap<BuildingsTemplate, Long> funded, double invoice, double gap, String...` | What the funding page says about a run, worked out without drawing it (a probe reads it): the orders that can go ahead, their invoice and the gap, the summary's line, what the treasury holds and the bar's part for it,... |
| 6319 | 3 | `RunWords runWords(java.util.Map<BuildingsTemplate, Long> run)` |  |
| 6323 | 35 | `private RunWords runWords(Game.BuildRun offer)` |  |
| 6360 | 2 | **type** `record RunOffer(String name, DebtQuote quote, String rate, String tone, String ending, Pieces.Press action,...` | One loan the funding page offers, worded - what Pieces.offerCard() draws, as the land office's Offer is: its name, quote, rate's words and colour, ending, button; what booking it does to the model (a probe runs it); a... |
| 6375 | 3 | `List<RunOffer> runOffers(java.util.Map<BuildingsTemplate, Long> run, RunFrom from)` | The two offers, the old page's on the run's gap: the bond first - what the page recommends, since a building outlives either loan and the matching principle pays for a long-lived asset with long-lived debt - then the ... |
| 6379 | 29 | `private List<RunOffer> runOffers(Game.BuildRun offer, RunFrom from)` |  |
| 6409 | 6 | `private void fundRun(Game.BuildRun offer, RunFrom from, GapFunding.Quote quoted, Auction.Cap cap)` |  |
| 6417 | 3 | `GapFunding.Quote runOverdraft(java.util.Map<BuildingsTemplate, Long> run)` | The overdraft the funding page offers as its third card (UX16): what the run adds to it, the room left under the central bank's ceiling, its rate and a month's cost, from the model. |
| 6427 | 4 | `boolean placeOnOverdraft(java.util.Map<BuildingsTemplate, Long> run, RunFrom from)` | The run placed on the overdraft (UX16): only the placing goes inside the allowance (Game.onTheOverdraft(), as far under as the card's invoice takes the cash and no further), and the page it then draws - the run's page... |
| 6432 | 4 | `private boolean placeOnOverdraft(Game.BuildRun offer, RunFrom from, GapFunding.Quote quoted)` |  |
| 6438 | 12 | `String coveredWords(java.util.Map<BuildingsTemplate, Long> run, java.util.Map<BuildingsTemplate, Long> covered)` | What "Only what the cash covers" says (UX16): "Build 3 of 5 · $X, nothing borrowed" for one order, "Build 2 orders · $X, nothing borrowed" for several; null when the cash covers none of the run. |
| 6455 | 3 | `boolean placeCovered(java.util.Map<BuildingsTemplate, Long> run, java.util.Map<BuildingsTemplate, Long> covered, RunFrom from)` | The run cut to what the cash covers, placed with nothing borrowed (UX16): what the cash does not cover stays where it was ordered from - the other orders on their cards, and what is left of a cut order put back on its... |
| 6459 | 11 | `private boolean placeCovered(java.util.Map<BuildingsTemplate, Long> run, Game.BuildRun covered, RunFrom from)` |  |
| 6472 | 3 | `private void fundAgain()` | The funding page drawn again as it stands, for the term dropdowns as for the cap chips (nothing while no page has been drawn). |
| 6481 | 20 | `private javafx.scene.Node termPicker(RunOffer o)` | The term dropdown on a paper card (UX16): the card's terms (GapFunding.terms()) in the bill's months or the bond's years, the one quoted lit. |
| 6503 | 14 | `private VBox overdraftCard(Game.BuildRun offer, RunFrom from, RunWords w, GapFunding.Quote q)` | The funding page's overdraft card (UX16): what the run adds to it, the room left under the central bank's ceiling, its rate and a month's cost, and its button - the run on the overdraft, or why it cannot go. |
| 6539 | 26 | `static List<String> shortWords(List<RunOffer> loans)` | What the funding page says under a preview that does not cover, apart from the nodes (a probe reads it): {the heading, one sentence for each offer that is short, then what can be done}. |
| 6575 | 43 | `javafx.scene.Node shortAnswers(List<RunOffer> loans)` | The funding card's answers to a short preview (CD2, D30, §4.5): the red words (shortWords()) and the cap chips, which quote both offers again at the cap they name. |
| 6620 | 20 | `HBox runHead(String sub, RunFrom from)` | The run's pages' head: "Build › Funding", the title a way back to the page the run came from, and "‹ <that page>" at the right - the land office's head() on Build. |
| 6641 | 4 | `static String purchaseWords(Good good, Markets.Draw draw)` |  |
| 6646 | 41 | `private void showChangedRun(Game.BuildRun replacement, RunFrom from, Runnable then)` |  |
| 6694 | 11 | `void showBuildFunding(java.util.Map<BuildingsTemplate, Long> run, RunFrom from)` | The funding page for a run. |
| 6712 | 93 | `void drawFunding(java.util.Map<BuildingsTemplate, Long> run, RunFrom from)` | The funding page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |
| 6811 | 19 | `String[] fellShortWords(java.util.Map<BuildingsTemplate, Long> built, java.util.Map<BuildingsTemplate, Long> left, RunFrom from...` | What the fell-short card says, worked out without drawing it: its heading, then what was built, what was not and what it is still short of - the model's gap for the orders left, as it stands now. |
| 6840 | 6 | `void showBuildFellShort(java.util.Map<BuildingsTemplate, Long> built, java.util.Map<BuildingsTemplate, Long> left, RunFrom from...` | The loan went through and an order still did not: one red card in Build's frame, as the land office's "Not bought" (0.7.40; it was THE MONEY IS IN, THE BUILDING IS NOT, a page of its own). |
| 6851 | 13 | `void drawFellShort(java.util.Map<BuildingsTemplate, Long> built, java.util.Map<BuildingsTemplate, Long> left, RunFrom from, Str...` | The fell-short card itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |

