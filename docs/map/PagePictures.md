# PagePictures.java - 701 lines · 31 methods · 8 constants · interface

`ham/citybuildersim/ui/PagePictures.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The picture tool (UX1): a copied city's every rail page and sub-page as the real window draws it at
> 1920x1080, one PNG each, for the interface rework's study and every UI batch's before-and-after.
> 
> <p>WHY. Until UX1 a picture of a page meant a player at the screen, or a scratch driver written for one
> screen (the desk chat's CbShot, the central bank's places) and thrown away. The rework changes every page,
> so each batch of it needs the same pages of the same cities drawn before and after, by one walk of the
> rail that a harness can share: {@link #pages} is that walk, and UiSteadyCheck redraws the same list.
> 
> <p>USAGE (Git Bash, from the repository root, after a compile):
> <pre>
>   java -Dprism.order=sw -cp "target/classes;$(cat target/classpath.txt)" \
>        -Dcbs.earth=C:/.../data/earth-2.bin -Dcbs.world=C:/.../data/world-1.bin \
>        ham.citybuildersim.ui.PagePictures FOLDER SLOT MONTHS OUT [PREFIX...]
> </pre>
> FOLDER "playtest" grows the playtest's city to month SLOT instead (openPlaytest), then plays MONTHS more;
> "founding" (FO2) founds a city through the window and leaves its opening policies up (with SLOT and MONTHS 0).
> Otherwise FOLDER holds a copy of slot-NN.json, slot-NN-history.json and slot-NN-map.bin (copied there by hand, never
> the saves folder itself); the tool copies them again into a {@link GameFiles#scratch} folder and loads that,
> so neither the player's slots nor FOLDER is written. It plays MONTHS months (0 for the city as saved),
> then writes OUT/NN-page.png for every page of {@link #pages}, and OUT/NN-page-whole.png beside it where the
> page's own scroller holds more than the window shows. PREFIX limits the walk to pages whose names start with
> one of them ("bank", "finances-"). -Dpictures.river=true draws Trade's month as the river (UX24).
> -Dpictures.sector=SimpleName picks the sector whose books are drawn
> (else the one with the most workers). -Dpictures.cell=KEY opens that cell of Household money ("common": the most common
> household; none by default, HHS1). Needs a display, or the gate box's Monocle (FollowBench.startJavaFx).

**Uses:** [PolicyScreen](PolicyScreen.md) (24), [UserInterface](UserInterface.md) (15), [GamePrefs](GamePrefs.md) (10), [Game](Game.md) (9), [GapFunding](GapFunding.md) (8), [BuildScreen](BuildScreen.md) (8), [GameFiles](GameFiles.md) (7), [MapBench](MapBench.md) (5), [KeptBench](KeptBench.md) (4), [BuildAdvice](BuildAdvice.md) (4), [SectorScreen](SectorScreen.md) (4), [Sector](Sector.md) (4), [ConstructionScreen](ConstructionScreen.md) (3), [FinancesScreen](FinancesScreen.md) (3), [FundScreen](FundScreen.md) (3), [OpeningPolicies](OpeningPolicies.md) (3), [BottomConsole](BottomConsole.md) (3), [Debt](Debt.md) (3), [MiniMapFrame](MiniMapFrame.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [ZoningScreen](ZoningScreen.md) (2), [CorporateBond](CorporateBond.md) (2), [Founding](Founding.md) (2), [Borrowing](Borrowing.md) (2), [FollowBench](FollowBench.md) (2), [LongPlaytest](LongPlaytest.md) (2), [MapView](MapView.md) (2), [AlertsScreen](AlertsScreen.md) (1), [InfrastructureScreen](InfrastructureScreen.md) (1), [GovernmentScreen](GovernmentScreen.md) (1)... and 6 more

**Used by (22):** [AlertsBench](AlertsBench.md), [BooksBench](BooksBench.md), [BorrowBench](BorrowBench.md), [ConsoleBench](ConsoleBench.md), [ConstructionBench](ConstructionBench.md), [EdgeBench](EdgeBench.md), [FinancesBench](FinancesBench.md), [FirstHourBench](FirstHourBench.md), [FrameBench](FrameBench.md), [FundingBench](FundingBench.md), [LaunchNoteBench](LaunchNoteBench.md), [MapBench](MapBench.md), [MapWaitBench](MapWaitBench.md), [MoneyBench](MoneyBench.md), [OpeningBench](OpeningBench.md), [PanelBench](PanelBench.md), [PolicyBench](PolicyBench.md), [RankingsBench](RankingsBench.md), [SingleEdgesBench](SingleEdgesBench.md), [SoundBench](SoundBench.md), [SteadyBench](SteadyBench.md), [UiSteadyCheck](UiSteadyCheck.md)

## Sections

| line | section |
|---:|---|
| 471 | · the run |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 66 | `PagePictures.WIDTH` | `Integer.getInteger("pictures.width", 1920), HEIGHT = Integer.getInteger("pict...` | The window's size every picture is drawn at: the full-HD screen most players have (UX1's brief), or the laptop's by -Dpictures.width and -Dpictures.height (UX3). |
| 69 | `PagePictures.SETTLE_MS` | `400` | How long a page is left after it opens before it is drawn: the layout's pulses, and any fade (ms). |
| 72 | `PagePictures.MAP_SETTLE_MS` | `4000` | ...and a page with the map on it - the city's since UX2, its map the ground - : MapView paints its tiles a few a frame, from the middle out (ms). |
| 79 | `PagePictures.MAP_WAIT_MS` | `180_000` | ...and then, at most, until the map's work is done (ms): its one worker idle and no frame drawn, MAP_STILL_POLLS looks running. |
| 82 | `PagePictures.MAP_POLL_MS` | `250` | How often the map's work is looked at while a picture waits for it (ms). |
| 85 | `PagePictures.MAP_STILL_POLLS` | `4` | The looks in a row that find the map's worker idle and its frames unmoved before its picture is drawn. |
| 318 | `PagePictures.OPENING_SEED` | `Founding.DEFAULT_WORLD_SEED` | The seed of the generated world the opening pages draw step 2 on: fixed, so the two pictures are the same on every run and on every machine, with or without the Earth's data. |
| 349 | `PagePictures.PANEL_PAGES` | `List.of("people", "services", "infrastructure", "land", "sectors", "governmen...` | The walk's tabs whose pages have a narrow form for the panel (Frame.NARROW's screens), by the names' first words. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 473 | `static Game g` |  |
| 474 | `static UserInterface ui` |  |
| 475 | `static Stage stage` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 61 | 641 | **type** `public final class PagePictures` | The picture tool (UX1): a copied city's every rail page and sub-page as the real window draws it at 1920x1080, one PNG each, for the interface rework's study and every UI batch's before-and-after. |
| 63 | 1 | `private PagePictures()` |  |
| 88 | 1 | **type** `public record Page(String name, Runnable open)` | One page of the walk: its file name and the hand that opens it, run on the FX thread. |
| 96 | 220 | `public static List<Page> pages(UserInterface ui, Game g)` | Every rail page and its sub-pages, in rail order: the city as it lands - its map, the ground, since UX2 - the land office's map with its head (over the window until UX2), then each rail tab's home and the sub-pages it... |
| 321 | 4 | `private static void opening(UserInterface ui, OpeningPolicies.Choice answer, boolean fine)` | The founding page's step 2, every question answered so, Fine-tune open or shut, over the window as the walk has it: no Earth looked for, nothing founded. |
| 327 | 5 | `private static void leaveFounding(UserInterface ui)` | The page before this one was the founding page: let go, its answers forgotten, and the ground shown, so the walk's city is the next page's as it found it. |
| 334 | 1 | `private static void console(UserInterface ui, String card)` | The ground with the bottom console unfolded and, unless null, one of its cards open (UX27): as the player's clicks leave it. |
| 337 | 10 | `private static void console(UserInterface ui, String card, GamePrefs.ConsoleWing left, GamePrefs.ConsoleWing right)` | ...with these wings, set in the run's scratch preferences (a page after it finds the first two again). |
| 352 | 5 | `private static ham.citybuildersim.Debt longest(Game g)` | The line of the city's paper with the longest to run: the one a page of its own says most of. |
| 364 | 11 | `private static void landFunding(UserInterface ui, Game g, int billMonths, int bondYears, GapFunding.Way open)` | The land office's funding page for the best plots the city's cash does not cover (UX16), quoted at the terms asked and with the dropdown of `open` unfolded (null for none). |
| 382 | 26 | `private static void buildFunding(UserInterface ui, Game g, int billMonths, int bondYears, GapFunding.Way open)` | Build's funding page for a run of homes the city's cash does not cover (UX16), quoted at the terms asked and with the dropdown of `open` unfolded (null for none). |
| 410 | 4 | `private static void borrowNothing(FinancesScreen fin)` | The borrow screen at its opening choices, nothing asked and More folded. |
| 416 | 9 | `private static void borrowAsked(UserInterface ui, boolean more)` | The borrow screen at its opening choices but for a month's spending asked, More open or folded. |
| 427 | 13 | `static String[] policyPages(String area)` | A Policy area's pages, in its chip strip's order. |
| 442 | 12 | `static Sector booksSector(Game g)` | The sector whose books are drawn: -Dpictures.sector's, else the one with the most workers. |
| 459 | 6 | `static void openCell(UserInterface ui, Game g)` | Household money's open cell for the picture (HHS1): -Dpictures.cell's key, "common" for the most common household, none by default; a key with no households in it opens nothing (the page's own closeGone()). |
| 467 | 3 | `static String slug(String s)` | A page's words as a file name: "Home & abroad" is "home-abroad". |

### the run (lines 471-701)

| line | len | member | says |
|---:|---:|---|---|
| 477 | 3 | `static<T> T fx(Callable<T> c) throws Exception` |  |
| 482 | 5 | `static void call(UserInterface on, String name) throws Exception` | A private method of the window run, as UiProbe runs anotherCity and openCity. |
| 488 | 5 | `static Scene scene(UserInterface on) throws Exception` |  |
| 498 | 16 | `static void openCopy(Path folder, int slot) throws Exception` | A copy of a slot loaded from a scratch folder and shown in the real window, at 1920x1080, not full-screen: the city and the window every picture and UiSteadyCheck's walk are drawn on. |
| 520 | 14 | `static void openPlaytest(int toMonth) throws Exception` | ...or, with FOLDER "playtest", the playtest's city (LongPlaytest.probeCity, the city UiProbe and the nightly grow) played to a month: a mid or a big city when no slot of today's format holds one (UX1: his slots 2 and ... |
| 536 | 7 | `static void openFounding() throws Exception` | ...or, with FOLDER "founding" (FO2), no city: the window founds one on the defaults, as Found does, and its opening policies come up. |
| 545 | 6 | `private static void prefsFor(GameFiles files)` | The window reads its preferences from the city's folder: not full-screen. |
| 553 | 3 | `private static void openWindow() throws Exception` | The game's own window on the city {@link #g}, at 1920x1080. |
| 558 | 17 | `private static void openWindow(boolean city) throws Exception` | ...or at its main menu, with no city open. |
| 578 | 11 | `private static void settleMap() throws Exception` | Waits, up to MAP_WAIT_MS, for the map's work to be done: MapView.WORKER with nothing queued or running, and the map's frame count unmoved (a plan or a node come back is drawn the frame after), MAP_STILL_POLLS looks in... |
| 591 | 25 | `static void shoot(String name, File dir) throws Exception` | The window as it shows now, as a PNG; and, where the page's own scroller holds more, its whole content. |
| 618 | 12 | `static ScrollPane pageScroller(Node root)` | The largest scroller on show: the page's own. |
| 632 | 4 | `static boolean shown(Node n)` | Whether a node and every node above it are visible: what the window draws. |
| 637 | 4 | `static void collect(Node n, List<ScrollPane> out)` |  |
| 642 | 7 | `static void png(WritableImage img, File file) throws Exception` |  |
| 650 | 51 | `public static void main(String[] args) throws Exception` |  |

