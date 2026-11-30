# GamePrefs.java - 282 lines · 31 methods · 3 constants · model

`ham/citybuildersim/GamePrefs.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> How the player likes the window, kept between runs.
> 
> WHY THIS IS NOT IN THE SAVE FILE. Graphs and reports live in DataSave, which
> is right for them - they are settings ABOUT a city and a different city can
> reasonably want different ones. Whether the game runs full screen is a fact
> about the monitor it is running on, and filing it per city would mean loading
> slot 3 changed the shape of the window. So it lives beside the saves rather
> than inside one, and every city on this machine shares it.
> 
> WHY NOT java.util.prefs. That would work and takes about four lines, but on
> Windows it writes into the registry, where a player cannot find it, cannot
> back it up with the rest of the game folder, and cannot delete it when it
> goes wrong. Everything else this game keeps is a JSON file in one folder, and
> a settings file nobody can locate is a support problem waiting to happen.
> 
> NOTHING HERE IS LOAD-BEARING. A missing, empty or corrupt file is not an
> error - it is a player who has never changed a setting, and the defaults are
> the answer. That is why every method swallows and logs rather than throwing:
> a game that will not start because it could not read a preference is a worse
> game than one that starts windowed.

**Uses:** [GameFiles](GameFiles.md) (3), [GameLog](GameLog.md) (2)

**Used by (12):** [FollowBench](FollowBench.md), [FrameCheck](FrameCheck.md), [HistoryScreen](HistoryScreen.md), [MapCheck](MapCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [PagePictures](PagePictures.md), [ReplayCheck](ReplayCheck.md), [ReplayMoveProbe](ReplayMoveProbe.md), [TruckRouteCheck](TruckRouteCheck.md), [UiProbe](UiProbe.md), [UiSteadyCheck](UiSteadyCheck.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 219 | THE FILE |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 32 | `GamePrefs.FILE` | `"settings.json"` |  |
| 118 | `GamePrefs.DEFAULT_PINNED_LEFT` | `"realGdp"` | The two small charts pinned at the top of the Reports page, by series name - the name HistorySave and the page's own list know a line by. |
| 121 | `GamePrefs.DEFAULT_PINNED_RIGHT` | `"population"` | ...and the right-hand one, the population. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 42 | `private boolean fullScreen` | Full screen by default. |
| 59 | `private boolean panelDashboard` | Which of the two the city panel is showing. |
| 85 | `private boolean pauseOnEvents` | Whether the clock stops itself when something worth seeing happens. |
| 123 | `private String pinnedLeft` |  |
| 124 | `private String pinnedRight` |  |
| 145 | `private boolean drawerPinned` | Whether the City overview's drawer stays open across screens (0.7.24). |
| 156 | `private boolean constructionOpen` | Whether the construction panel is open over the stage or folded to its tab (0.7.24). |
| 170 | `private boolean trucksOnMap` | Whether Haulage's trucks are drawn on the map's roads at the near view (0.8.8, batch FR5). |
| 180 | `private boolean nationsOnMap` | Whether the expanded map on the real Earth writes the nations on it: a dot at each nation's largest place by its output, its name and figures where they fit, and the card a click opens (WN2; Jerus: "a toggle on the ma... |
| 191 | `private boolean resourcesOnMap` | Whether the map draws the deposits: at its far views (a view holding more tiles than MapFrame.NEAR_TILES_MOST, the scale bar's 2 km under 75 px or so) an icon a deposit in its resource's colour with its mark (DepositM... |
| 197 | `private boolean bordersOnMap` | Whether the map draws the nations' borders, dashed white - at the far views, and up close where one crosses the city's ground (WN2; Jerus: "a map button to ... |
| 208 | `private boolean tradeRoutesOnMap` | Whether the map draws the city's trade as routes: on the Earth's globe a lane from the city toward each partner over D$0.3M a month at today's prices (TradeLanes.minLane(): TP1), the lanes that go the same way shared,... |
| 214 | `private boolean mapLegendFolded` | Whether the expanded map's legend is folded to its head line (WN2; Jerus: "legend should be collapsable"). |
| 263 | `private transient boolean detached` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 30 | 253 | **type** `public final class GamePrefs` | How the player likes the window, kept between runs. |
| 44 | 1 | `public boolean isFullScreen()` |  |
| 45 | 1 | `public void setFullScreen(boolean value)` |  |
| 61 | 1 | `public boolean isPanelDashboard()` |  |
| 62 | 1 | `public void setPanelDashboard(boolean value)` |  |
| 87 | 1 | `public boolean isPauseOnEvents()` |  |
| 88 | 1 | `public void setPauseOnEvents(boolean value)` |  |
| 126 | 3 | `public String getPinnedLeft()` |  |
| 129 | 3 | `public String getPinnedRight()` |  |
| 132 | 1 | `public void setPinnedLeft(String key)` |  |
| 133 | 1 | `public void setPinnedRight(String key)` |  |
| 147 | 1 | `public boolean isDrawerPinned()` |  |
| 148 | 1 | `public void setDrawerPinned(boolean value)` |  |
| 158 | 1 | `public boolean isConstructionOpen()` |  |
| 159 | 1 | `public void setConstructionOpen(boolean value)` |  |
| 172 | 1 | `public boolean isTrucksOnMap()` |  |
| 173 | 1 | `public void setTrucksOnMap(boolean value)` |  |
| 182 | 1 | `public boolean isNationsOnMap()` |  |
| 183 | 1 | `public void setNationsOnMap(boolean value)` |  |
| 193 | 1 | `public boolean isResourcesOnMap()` |  |
| 194 | 1 | `public void setResourcesOnMap(boolean value)` |  |
| 199 | 1 | `public boolean isBordersOnMap()` |  |
| 200 | 1 | `public void setBordersOnMap(boolean value)` |  |
| 210 | 1 | `public boolean isTradeRoutesOnMap()` |  |
| 211 | 1 | `public void setTradeRoutesOnMap(boolean value)` |  |
| 216 | 1 | `public boolean isMapLegendFolded()` |  |
| 217 | 1 | `public void setMapLegendFolded(boolean value)` |  |

### THE FILE (lines 219-282)

| line | len | member | says |
|---:|---:|---|---|
| 223 | 3 | `private static Path fileIn(GameFiles files)` |  |
| 228 | 16 | `public static GamePrefs load(GameFiles files)` | Whatever is on disk, or the defaults. |
| 253 | 6 | `public GamePrefs copyForReplay()` | A copy of these for a replay's throwaway city to hold as its own (TR2-G): the same values, and a copy that never writes ({@link #save} on it does nothing and says no). |
| 261 | 1 | `public boolean isDetached()` | Whether this is a replay's copy ({@link #copyForReplay}), which never writes. |
| 272 | 10 | `public boolean save(GameFiles files)` | Writes them back, through the same atomic replace the saves use. |

