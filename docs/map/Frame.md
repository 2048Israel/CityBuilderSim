# Frame.java - 1,011 lines · 48 methods · 8 constants · interface

`ham/citybuildersim/ui/Frame.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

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

**Uses:** [Palette](Palette.md) (47), [Kept](Kept.md) (34), [MapView](MapView.md) (19), [Pieces](Pieces.md) (14), [ConstructionScreen](ConstructionScreen.md) (13), [Icons](Icons.md) (12), [BankScreen](BankScreen.md) (7), [AlertRow](AlertRow.md) (6), [SectorScreen](SectorScreen.md) (6), [AlertsScreen](AlertsScreen.md) (4), [BuildScreen](BuildScreen.md) (4), [UserInterface](UserInterface.md) (4), [FinancesScreen](FinancesScreen.md) (4), [TradeScreen](TradeScreen.md) (4), [ServicesScreen](ServicesScreen.md) (3), [PolicyScreen](PolicyScreen.md) (3), [NeedsBar](NeedsBar.md) (2), [GoalCard](GoalCard.md) (2), [PageDock](PageDock.md) (2), [BorrowTicket](BorrowTicket.md) (2), [MapCards](MapCards.md) (2), [BottomConsole](BottomConsole.md) (2), [BorrowScreen](BorrowScreen.md) (2), [GamePrefs](GamePrefs.md) (2), [InfrastructureScreen](InfrastructureScreen.md) (2), [GovernmentScreen](GovernmentScreen.md) (2), [Sector](Sector.md) (1), [CentralBankScreen](CentralBankScreen.md) (1), [Alerts](Alerts.md) (1)

**Used by (24):** [AlertRow](AlertRow.md), [AlertsScreen](AlertsScreen.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [ConsoleBench](ConsoleBench.md), [EdgeBench](EdgeBench.md), [FirstHourBench](FirstHourBench.md), [FollowBench](FollowBench.md), [FrameBench](FrameBench.md), [HarbourRenders](HarbourRenders.md), [JavaScan](JavaScan.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [NeedsBar](NeedsBar.md), [NeedsBench](NeedsBench.md), [OpeningBench](OpeningBench.md), [PageDock](PageDock.md), [PanelBench](PanelBench.md), [PanelPieces](PanelPieces.md), [PolicyBench](PolicyBench.md), [ReplayMode](ReplayMode.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 395 | · the layers |
| 539 | · going places |
| 718 | · the path |
| 882 | · the path line, drawn kept |
| 976 | · the zoom, made once |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 53 | `Frame.GROUND` | `"showGround"` | The screen with no page on show: the map alone, under the strip and beside the rail. |
| 56 | `Frame.PANEL_WIDTH` | `560` | The panel's width (UX1's P1 A): a 560 px column beside the rail, two thirds of a full-HD window left to the map. |
| 59 | `Frame.GUTTER` | `44` | The map's own strip at the wide sheet's right, where the zoom stands: the construction tab's 44 px until UX2, so the sheet is today's page width. |
| 62 | `Frame.PATH_HEIGHT` | `40` | The path line's height: the back arrow, the crumbs, Wide and close in one row. |
| 65 | `Frame.ZOOM_BUTTON` | `32` | A zoom button's side: the gutter less 6 px either side. |
| 68 | `Frame.NARROW` | `Set.of(AlertsScreen.SCREEN, BuildScreen.SCREEN, "showSectorMenu", "showGovern...` | The screens whose page has a narrow form for the panel: the alerts' page (UX3), Build's Overview and categories (UX7), Sectors and Government (UX10), People, Services, Infrastructure and the Land office (UX9), Finance... |
| 142 | `Frame.ON_GROUND` | `0, WIDE = 1, PANEL = 2, MENU = 3` |  |
| 170 | `Frame.LIGHTS_MARGIN` | `new Insets(0, 0, 0, 10)` | "On the map", clear of the path's last words. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 72 | `private final UserInterface ui` |  |
| 75 | `final StackPane ground` | The map's layer, at the bottom of the stage: the MapView's pane while the map is on the ground, nothing while it is in the office's hero. |
| 78 | `final Region dim` | The map dimmed under the wide sheet: what the gutter shows of it. |
| 81 | `final VBox sheet` | The page: the path line over the page's scroller, as the panel or the wide sheet. |
| 84 | `final HBox pathLine` | The path line, drawn kept. |
| 87 | `final VBox zoom` | The zoom and the legend's door, at the gutter's foot. |
| 90 | `final AlertRow alerts` | The alert row (UX3), laid with the rest of the frame at every draw. |
| 93 | `final NeedsBar needs` | The needs sidebar (UX4): the bar over the map, its circles alone in the gutter under the wide sheet. |
| 96 | `final GoalCard goal` | The city's first goal (FG1): a card under the needs sidebar, shown where the bar stands whole. |
| 99 | `final VBox borrowDock` | The borrow screen's quote (UX15), docked over the map at the panel's right while its page is in the panel: laid here, drawn by the page's own draw (BorrowScreen.draw()). |
| 100 | `final Kept.Pool borrowPool` |  |
| 103 | `final PageDock dock` | Every other page's docked cards (UX22): beside the borrow dock, the same place over the map, shown by its own page's draw. |
| 106 | `final BorrowTicket ticket` | The borrow ticket (UX15): the strip over the map the console's Borrow opens, at the stage's foot. |
| 108 | `final Kept.Pool pathPool` |  |
| 109 | `private final Kept.Pool groundPool` |  |
| 112 | `final Set<String> narrow` | The screens drawn in the panel: {@link #NARROW}, and any a check adds for its fixture. |
| 131 | `private boolean wide` | A page with a narrow form shown wide (its Wide pressed); a page with none is always wide. |
| 134 | `private String lastScreen` | Screen name from the previous place() call: entering Land from another screen opens in panel mode beside the map (REV-LND1-B r2 #3). |
| 141 | `private int mode` | How the sheet is laid now: one of the four below, set only when it changes. |
| 145 | `private boolean cinematic` | Cinematic mode (ReplayMode): the zoom is chrome and goes with the rest. |
| 148 | `private final Map<String, Double> placeOf` | The page's scroll in pixels at each level of the path the player has left, so a crumb comes back to it. |
| 151 | `private String shownKey` | The level on show at the last place(): its scroll is filed under it at a press (file()). |
| 157 | `private int restoreTicket` | Moved by every change of level and by another city: a crumb's scroll, put back a pulse after its page opens (jump()), is put back only if nothing has moved it since, so it never lands on a page opened after it (REV-UX2). |
| 159 | `private final Label legendDoor` |  |
| 160 | `private final Label layersDoor` |  |
| 162 | `final VBox layersBox` | (LND1-B) Bottom-right map layers popover: Resources, Borders, Nations, Trade routes, plus a link to Map lenses. |
| 163 | `private boolean layersOpen` |  |
| 164 | `private HBox layerBordersRow, layerNationsRow, layerTradeRow` |  |
| 165 | `private Region layerResourcesTrack, layerBordersTrack, layerNationsTrack, layerTradeTrack` |  |
| 166 | `private Region layerResourcesKnob, layerBordersKnob, layerNationsKnob, layerTradeKnob` |  |
| 167 | `private Tooltip layerTradeTip` |  |
| 173 | `final MapCards cards` | What stands over the map on the ground (UX5): the clicked building's card and the lit set's legend. |
| 175 | `final BottomConsole console` | UX14's crowned shell, kept beside the panel and clear of the zoom. |
| 176 | `private final Label quickDoor` |  |
| 418 | `private MapView seen` | The map the frame last laid, kept so the menu's pages, which make none, can cover it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 50 | 962 | **type** `final class Frame` | The window's frame (UX2): the city's map as the ground of every screen, and the page laid over it - in the panel, {@link #PANEL_WIDTH} px beside the rail, or in the wide sheet from the rail to the map's gutter - with ... |
| 115 | 1 | `boolean narrowPage()` | Whether the page on show has a narrow form: its screen is one of {@link #narrow}, or it is Finances on Borrow (UX15). |
| 118 | 3 | `boolean borrowing()` | Whether the page on show is the borrow screen. |
| 123 | 3 | `boolean policyPanel()` | Whether the page on show is Policy's hub or a page of one of its areas (PolicyScreen.AREAS), drawn in the panel (UX23): an old door's page (Money's currency page, PolicyScreen.OLD_DOORS) stays wide, as today, until wh... |
| 128 | 1 | `boolean inPanel()` | Whether the page on show is drawn in the panel, so in its narrow form: the sheet is laid before the page is drawn. |
| 136 | 3 | `private static boolean isLandScreen(String s)` |  |
| 178 | 69 | `Frame(UserInterface ui, ScrollPane page)` |  |
| 249 | 70 | `private void buildLayersBox()` | (LND1-B) Builds the bottom-right "Show on the map" layers popover once. |
| 321 | 17 | `private static Region[] layerSwitch()` | Creates one pill toggle switch: {track, knob, wrapper StackPane}. |
| 339 | 6 | `private static void styleSwitch(Region track, Region knob, boolean on)` |  |
| 346 | 15 | `private static HBox layerRow(String name, String tip, Region toggle, Runnable flip)` |  |
| 363 | 9 | `void layersShown(boolean out)` | (LND1-B) Opens or closes the bottom-right layers popover. |
| 373 | 1 | `boolean layersOpen()` |  |
| 376 | 18 | `void syncLayers()` | Refreshes the layers popover's visible switches, toggle positions and door highlight. |

### the layers (lines 395-538)

| line | len | member | says |
|---:|---:|---|---|
| 398 | 7 | `void keyShown(boolean out)` | The map's key out, or folded to its button by the zoom (UX5: the button, and the key's own head). |
| 407 | 4 | `void layGround(Region pane)` | The map's pane laid on the ground (MapView, as it expands or comes back): the one child the ground has. |
| 413 | 3 | `void liftGround(Region pane)` | ...and taken off it, for the office's hero (MapView.collapse()). |
| 421 | 3 | `private MapView groundMap()` | The land office's map, made if it is not yet: the ground's. |
| 430 | 61 | `void place()` | The frame laid for the screen on show, with the rest of the frame at every draw: the sheet as the panel, wide, over the whole stage for the menu's own pages, or away for the ground; the map on the ground or in the off... |
| 493 | 25 | `private void lay(int now)` | The sheet laid for a mode, when the mode changes. |
| 520 | 9 | `String modeName()` | How the sheet is laid now, for the checks (FrameBench): "ground", "wide", "panel", "menu", or "" before the first place(). |
| 531 | 1 | `boolean filming()` | Whether a replay is filming the map's picture alone. |
| 534 | 4 | `void cinematic(boolean on)` | Cinematic mode on or off (UserInterface.replayCinematic()): the zoom goes with the chrome. |

### going places (lines 539-717)

| line | len | member | says |
|---:|---:|---|---|
| 542 | 3 | `void showGround()` | The page put away: the ground, the map alone. |
| 547 | 3 | `boolean closes(String tabKey)` | Whether a rail button pressed now closes the frame: its page is open (the panel or the sheet, not the map's own head). |
| 552 | 4 | `void leaveMapTools()` | A rail button pressed puts the land office's buying tools away if open. |
| 558 | 13 | `boolean railKey(KeyCode code)` | The number keys: 1 to 9 and 0 press the first ten rail buttons. |
| 573 | 7 | `boolean escapeTakes()` | Whether Esc is the frame's now: closes the layers popover, a mark's card, console card, borrow ticket, folds wide, or steps/closes the panel. |
| 584 | 21 | `boolean escape()` | Esc: closes the layers menu first, then alert card, console card, borrow ticket, wide sheet, or panel. |
| 607 | 4 | `void widen(boolean on)` | A page with a narrow form shown wide (the path line's Wide, and a page's own "Open wide"), or in the panel again. |
| 613 | 6 | `void up()` | Back: the level above the page on show, or the map when the page is at its top. |
| 625 | 12 | `void jump(Crumb c)` | A crumb's level opened, the page at the scroll it had when it was left: a pulse later, once the page is laid, and only while that level is still the one on show in the same city (another navigation first, Follow's cat... |
| 641 | 21 | `void forget(boolean keepsCards)` | Another city (a load, a founding: UserInterface.anotherCity()): the last one's scrolls, its Wide and any scroll still to be put back are forgotten, so none lands on the new city's pages; and what its map had open and ... |
| 667 | 5 | `void file()` | The page's scroll filed under its level. |
| 677 | 8 | `ScrollPane scroller()` | The page's own scroller: the largest one on show in the sheet that has a run (an inner one where the page holds a fixed head over its body, as Finances and Government do), else the sheet's. |
| 686 | 11 | `private static void find(Node n, ScrollPane[] best, double[] area)` |  |
| 698 | 4 | `static double run(ScrollPane page)` |  |
| 703 | 4 | `static double scrollPx(ScrollPane page)` |  |
| 708 | 9 | `private void restore(double px)` |  |

### the path (lines 718-881)

| line | len | member | says |
|---:|---:|---|---|
| 724 | 1 | **type** `record Crumb(String words, String key, Runnable go)` | One level of the path: its words, its key (the state it lands on), and the hand that opens it, or null for the page's own last level where nothing else opens it. |
| 727 | 9 | `static Crumb parent(List<Crumb> path)` | The parent of the page on show: the nearest level above it that lands somewhere else, or null at the top. |
| 737 | 3 | `private static String key(List<Crumb> path)` |  |
| 745 | 136 | `List<Crumb> path()` | The path to the page on show, read from the screens' fields: the rail's area, then its levels as the page's own chips name them. |

### the path line, drawn kept (lines 882-975)

| line | len | member | says |
|---:|---:|---|---|
| 884 | 51 | `private void drawPath()` |  |
| 937 | 22 | `private HBox crumb(Crumb c, boolean separated, boolean last, boolean link)` | One crumb: a separator before it but the first, its words as a link to its level, the page's own in the heading's colour. |
| 961 | 14 | `private Label button(String svg, String words, String tip, Runnable go)` | A button of the path line: an outline icon, its words if any, its tip, and what it does. |

### the zoom, made once (lines 976-1011)

| line | len | member | says |
|---:|---:|---|---|
| 978 | 16 | `private static Label zoomButton(String svg, String tip)` |  |
| 996 | 3 | `private void lightLegendDoor(boolean out)` | The legend's door lit while the legend is out. |
| 1001 | 3 | `private void lightLayersDoor(boolean out)` | The layers door lit while the layers popover is out. |
| 1005 | 6 | `private static void lightZoomDoor(Label door, boolean out)` |  |

