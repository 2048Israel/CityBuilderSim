# Frame.java - 737 lines · 35 methods · 7 constants · interface

`ham/citybuildersim/ui/Frame.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The window's frame (UX2): the city's map as the ground of every screen, and the page laid over it - in the panel,
> {@link #PANEL_WIDTH} px beside the rail, or in the wide sheet from the rail to the map's gutter - with the path line
> across the page's top.
> 
> <p>WHY. Until UX2 the window's middle was the page and nothing else; the map was a page of its own, the land office's,
> laid over the whole window and gone again the moment another page came. Jerus, 2026-11-27: "having the map as the main
> focus and then just clicking stuff to go deeper while the map still visible in the background ... its a different ui
> that takes into account the map is still on the screen". UX1's study drew it (docs/queue/UX1-notes.md, mockups 1 to 3)
> and he took its pick P1 A: one panel beside the rail, a path line with Back, and Wide for a page over the dimmed map.
> Every page here first opens WIDE and unchanged - today's page node in the sheet at today's width, since the sheet ends
> at the {@link #GUTTER} the construction tab took - so no figure or control is lost or moved; the page rows (UX9 to
> UX13) give each page its narrow form for the panel and add its screen to {@link #NARROW}.
> 
> <p>HOW. UserInterface keeps the stage and the page's scroller; this class lays them: {@link #ground} at the bottom of
> the stage holds the land office's MapView (its canvas moves into the office's hero while the office's page is on show
> and back after, its place and zoom kept), {@link #sheet} over it holds the path line and the page's scroller, and
> {@link #zoom} stands in the gutter at the bottom right, where UX14's console can sit beside it. {@link #place()} runs
> with the rest of the frame at every draw (UserInterface.placeFrame()). The screen with no page is {@link #GROUND}: the
> city opens on it, Esc and the close button go to it, and a rail button pressed again while its page is open closes
> onto it. The path line is read from the screens' own fields - the ones UserInterface.resetSection() forgets - and a
> crumb lands on its level through the screens' own open methods, so no page changed; the page under a crumb keeps its
> scroll when you come back to it.

**Uses:** [Palette](Palette.md) (29), [Kept](Kept.md) (29), [MapView](MapView.md) (8), [Pieces](Pieces.md) (7), [Icons](Icons.md) (7), [AlertRow](AlertRow.md) (6), [BankScreen](BankScreen.md) (5), [AlertsScreen](AlertsScreen.md) (4), [UserInterface](UserInterface.md) (4), [SectorScreen](SectorScreen.md) (4), [BuildScreen](BuildScreen.md) (3), [ServicesScreen](ServicesScreen.md) (3), [TradeScreen](TradeScreen.md) (3), [NeedsBar](NeedsBar.md) (2), [BorrowTicket](BorrowTicket.md) (2), [BorrowScreen](BorrowScreen.md) (2), [ConstructionScreen](ConstructionScreen.md) (2), [InfrastructureScreen](InfrastructureScreen.md) (2), [GovernmentScreen](GovernmentScreen.md) (2), [FinancesScreen](FinancesScreen.md) (2), [PolicyScreen](PolicyScreen.md) (2), [Sector](Sector.md) (1), [CentralBankScreen](CentralBankScreen.md) (1), [Alerts](Alerts.md) (1)

**Used by (12):** [AlertRow](AlertRow.md), [AlertsScreen](AlertsScreen.md), [BorrowTicket](BorrowTicket.md), [FollowBench](FollowBench.md), [FrameBench](FrameBench.md), [HarbourRenders](HarbourRenders.md), [JavaScan](JavaScan.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [NeedsBar](NeedsBar.md), [NeedsBench](NeedsBench.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 201 | · the layers |
| 318 | · going places |
| 482 | · the path |
| 634 | · the path line, drawn kept |
| 711 | · the zoom, made once |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 53 | `Frame.GROUND` | `"showGround"` | The screen with no page on show: the map alone, under the strip and beside the rail. |
| 56 | `Frame.PANEL_WIDTH` | `560` | The panel's width (UX1's P1 A): a 560 px column beside the rail, two thirds of a full-HD window left to the map. |
| 59 | `Frame.GUTTER` | `44` | The map's own strip at the wide sheet's right, where the zoom stands: the construction tab's 44 px until UX2, so the sheet is today's page width. |
| 62 | `Frame.PATH_HEIGHT` | `40` | The path line's height: the back arrow, the crumbs, Wide and close in one row. |
| 65 | `Frame.ZOOM_BUTTON` | `32` | A zoom button's side: the gutter less 6 px either side. |
| 68 | `Frame.NARROW` | `Set.of(AlertsScreen.SCREEN)` | The screens whose page has a narrow form for the panel: the alerts' page (UX3); every other page opens wide and unchanged since UX2, and each page row adds its screens. |
| 122 | `Frame.ON_GROUND` | `0, WIDE = 1, PANEL = 2, MENU = 3` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 70 | `private final UserInterface ui` |  |
| 73 | `final StackPane ground` | The map's layer, at the bottom of the stage: the MapView's pane while the map is on the ground, nothing while it is in the office's hero. |
| 76 | `final Region dim` | The map dimmed under the wide sheet: what the gutter shows of it. |
| 79 | `final VBox sheet` | The page: the path line over the page's scroller, as the panel or the wide sheet. |
| 82 | `final HBox pathLine` | The path line, drawn kept. |
| 85 | `final VBox zoom` | The zoom and the legend's door, at the gutter's foot. |
| 88 | `final AlertRow alerts` | The alert row (UX3), laid with the rest of the frame at every draw. |
| 91 | `final NeedsBar needs` | The needs sidebar (UX4): the bar over the map, its circles alone in the gutter under the wide sheet. |
| 94 | `final VBox borrowDock` | The borrow screen's quote (UX15), docked over the map at the panel's right while its page is in the panel: laid here, drawn by the page's own draw (BorrowScreen.draw()). |
| 95 | `final Kept.Pool borrowPool` |  |
| 98 | `final BorrowTicket ticket` | The borrow ticket (UX15): the strip over the map the console's Borrow opens, at the stage's foot. |
| 100 | `final Kept.Pool pathPool` |  |
| 101 | `private final Kept.Pool groundPool` |  |
| 104 | `final Set<String> narrow` | The screens drawn in the panel: {@link #NARROW}, and any a check adds for its fixture. |
| 118 | `private boolean wide` | A page with a narrow form shown wide (its Wide pressed); a page with none is always wide. |
| 121 | `private int mode` | How the sheet is laid now: one of the four below, set only when it changes. |
| 125 | `private boolean cinematic` | Cinematic mode (ReplayMode): the zoom is chrome and goes with the rest. |
| 128 | `private final Map<String, Double> placeOf` | The page's scroll in pixels at each level of the path the player has left, so a crumb comes back to it. |
| 131 | `private String shownKey` | The level on show at the last place(): its scroll is filed under it at a press (file()). |
| 137 | `private int restoreTicket` | Moved by every change of level and by another city: a crumb's scroll, put back a pulse after its page opens (jump()), is put back only if nothing has moved it since, so it never lands on a page opened after it (REV-UX2). |
| 139 | `private final Label legendDoor` |  |
| 215 | `private MapView seen` | The map the frame last laid, kept so the menu's pages, which make none, can cover it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 50 | 688 | **type** `final class Frame` | The window's frame (UX2): the city's map as the ground of every screen, and the page laid over it - in the panel, {@link #PANEL_WIDTH} px beside the rail, or in the wide sheet from the rail to the map's gutter - with ... |
| 107 | 1 | `boolean narrowPage()` | Whether the page on show has a narrow form: its screen is one of {@link #narrow}, or it is Finances on Borrow (UX15), the one page of that tab that has. |
| 110 | 3 | `boolean borrowing()` | Whether the page on show is the borrow screen. |
| 115 | 1 | `boolean inPanel()` | Whether the page is in the panel now, for a page that has both forms. |
| 141 | 59 | `Frame(UserInterface ui, ScrollPane page)` |  |

### the layers (lines 201-317)

| line | len | member | says |
|---:|---:|---|---|
| 204 | 4 | `void layGround(Region pane)` | The map's pane laid on the ground (MapView, as it expands or comes back): the one child the ground has. |
| 210 | 3 | `void liftGround(Region pane)` | ...and taken off it, for the office's hero (MapView.collapse()). |
| 218 | 3 | `private MapView groundMap()` | The land office's map, made if it is not yet: the ground's. |
| 227 | 46 | `void place()` | The frame laid for the screen on show, with the rest of the frame at every draw: the sheet as the panel, wide, over the whole stage for the menu's own pages, or away for the ground; the map on the ground or in the off... |
| 275 | 25 | `private void lay(int now)` | The sheet laid for a mode, when the mode changes. |
| 302 | 9 | `String modeName()` | How the sheet is laid now, for the checks (FrameBench): "ground", "wide", "panel", "menu", or "" before the first place(). |
| 313 | 4 | `void cinematic(boolean on)` | Cinematic mode on or off (UserInterface.replayCinematic()): the zoom goes with the chrome. |

### going places (lines 318-481)

| line | len | member | says |
|---:|---:|---|---|
| 321 | 3 | `void showGround()` | The page put away: the ground, the map alone. |
| 326 | 3 | `boolean closes(String tabKey)` | Whether a rail button pressed now closes the frame: its page is open (the panel or the sheet, not the map's own head). |
| 331 | 4 | `void leaveMapTools()` | A rail button pressed leaves the land office's map head first: the office or another page comes in its place. |
| 337 | 13 | `boolean railKey(KeyCode code)` | The number keys: 1 to 9 and 0 press the first ten rail buttons. |
| 352 | 7 | `boolean escapeTakes()` | Whether Esc is the frame's now: it folds the wide sheet, steps the panel up, or takes the land office's map head away. |
| 366 | 15 | `boolean escape()` | Esc: the wide sheet folds - to the panel where the page has a narrow form, onto the map where it has none; the panel steps up a level, and at its top closes onto the map; on the map the borrow ticket closes (UX15), an... |
| 383 | 4 | `void widen(boolean on)` | A page with a narrow form shown wide, or in the panel again. |
| 389 | 6 | `void up()` | Back: the level above the page on show, or the map when the page is at its top. |
| 401 | 12 | `void jump(Crumb c)` | A crumb's level opened, the page at the scroll it had when it was left: a pulse later, once the page is laid, and only while that level is still the one on show in the same city (another navigation first, Follow's cat... |
| 416 | 10 | `void forget()` | Another city (a load, a founding: UserInterface.anotherCity()): the last one's scrolls, its Wide and any scroll still to be put back are forgotten, so none lands on the new city's pages. |
| 431 | 5 | `void file()` | The page's scroll filed under its level. |
| 441 | 8 | `ScrollPane scroller()` | The page's own scroller: the largest one on show in the sheet that has a run (an inner one where the page holds a fixed head over its body, as Finances and Government do), else the sheet's. |
| 450 | 11 | `private static void find(Node n, ScrollPane[] best, double[] area)` |  |
| 462 | 4 | `static double run(ScrollPane page)` |  |
| 467 | 4 | `static double scrollPx(ScrollPane page)` |  |
| 472 | 9 | `private void restore(double px)` |  |

### the path (lines 482-633)

| line | len | member | says |
|---:|---:|---|---|
| 488 | 1 | **type** `record Crumb(String words, String key, Runnable go)` | One level of the path: its words, its key (the state it lands on), and the hand that opens it, or null for the page's own last level where nothing else opens it. |
| 491 | 9 | `static Crumb parent(List<Crumb> path)` | The parent of the page on show: the nearest level above it that lands somewhere else, or null at the top. |
| 501 | 3 | `private static String key(List<Crumb> path)` |  |
| 509 | 124 | `List<Crumb> path()` | The path to the page on show, read from the screens' fields: the rail's area, then its levels as the page's own chips name them. |

### the path line, drawn kept (lines 634-710)

| line | len | member | says |
|---:|---:|---|---|
| 636 | 34 | `private void drawPath()` |  |
| 672 | 22 | `private HBox crumb(Crumb c, boolean separated, boolean last, boolean link)` | One crumb: a separator before it but the first, its words as a link to its level, the page's own in the heading's colour. |
| 696 | 14 | `private Label button(String svg, String words, String tip, Runnable go)` | A button of the path line: an outline icon, its words if any, its tip, and what it does. |

### the zoom, made once (lines 711-737)

| line | len | member | says |
|---:|---:|---|---|
| 713 | 16 | `private static Label zoomButton(String svg, String tip)` |  |
| 731 | 6 | `private void lightLegendDoor(boolean out)` | The legend's door lit while the legend is out. |

