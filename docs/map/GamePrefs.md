# GamePrefs.java - 376 lines · 51 methods · 6 constants · model

`ham/citybuildersim/GamePrefs.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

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

**Uses:** [GameFiles](GameFiles.md) (4), [SaveInputs](SaveInputs.md) (2), [GameLog](GameLog.md) (2), [OptionalReads](OptionalReads.md) (1)

**Used by (36):** [AlertsCheck](AlertsCheck.md), [BooksPanelCheck](BooksPanelCheck.md), [BorrowScreenCheck](BorrowScreenCheck.md), [ConsoleBench](ConsoleBench.md), [ConstructionPageCheck](ConstructionPageCheck.md), [DemoCapCheck](DemoCapCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [EdgeBench](EdgeBench.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [FollowBench](FollowBench.md), [Frame](Frame.md), [FrameCheck](FrameCheck.md), [FundingPageCheck](FundingPageCheck.md), [KeptCheck](KeptCheck.md), [LaunchNoteCheck](LaunchNoteCheck.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [PagePictures](PagePictures.md), [PanelPagesCheck](PanelPagesCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [RankingsCheck](RankingsCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayMoveProbe](ReplayMoveProbe.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [Sound](Sound.md), [SoundBench](SoundBench.md), [SoundCheck](SoundCheck.md), [TruckRouteCheck](TruckRouteCheck.md), [UiProbe](UiProbe.md), [UiSteadyCheck](UiSteadyCheck.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 200 | THE SOUND (SND1) |
| 235 | THE BOTTOM CONSOLE (UX14) |
| 308 | THE FILE |

## Enum constants

| line | constant | says |
|---:|---|---|
| 240 | `GamePrefs.ConsoleWing.QUICK_BUILD` |  |
| 240 | `GamePrefs.ConsoleWing.DEBT` |  |
| 240 | `GamePrefs.ConsoleWing.GAUGES` |  |
| 240 | `GamePrefs.ConsoleWing.LENSES` |  |
| 243 | `GamePrefs.ConsoleFigure.DEBT_TO_GDP` |  |
| 243 | `GamePrefs.ConsoleFigure.OWED` |  |
| 243 | `GamePrefs.ConsoleFigure.RATING` |  |
| 243 | `GamePrefs.ConsoleFigure.NEXT_DUE` |  |
| 243 | `GamePrefs.ConsoleFigure.YOUR_RATE` |  |
| 243 | `GamePrefs.ConsoleFigure.INFLATION` |  |
| 243 | `GamePrefs.ConsoleFigure.UNEMPLOYMENT` |  |
| 243 | `GamePrefs.ConsoleFigure.BUDGET` |  |
| 243 | `GamePrefs.ConsoleFigure.POLICY_RATE` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `GamePrefs.FILE` | `"settings.json"` |  |
| 120 | `GamePrefs.DEFAULT_PINNED_LEFT` | `"realGdp"` | The two small charts pinned at the top of the Reports page, by series name - the name HistorySave and the page's own list know a line by. |
| 123 | `GamePrefs.DEFAULT_PINNED_RIGHT` | `"population"` | ...and the right-hand one, the population. |
| 210 | `GamePrefs.DEFAULT_SOUND_MASTER` | `80` | The master volume a first launch plays at, 0 to 100: the music and the effects are each a share of it. |
| 213 | `GamePrefs.DEFAULT_SOUND_MUSIC` | `40` | The music's volume a first launch plays at, 0 to 100: low, under the game, as the brief asks. |
| 216 | `GamePrefs.DEFAULT_SOUND_EFFECTS` | `70` | The effects' volume a first launch plays at, 0 to 100. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 44 | `private boolean fullScreen` | Full screen by default. |
| 61 | `private boolean panelDashboard` | Which of the two the city panel is showing. |
| 87 | `private boolean pauseOnEvents` | Whether the clock stops itself when something worth seeing happens. |
| 125 | `private String pinnedLeft` |  |
| 126 | `private String pinnedRight` |  |
| 143 | `private boolean constructionOpen` | Whether the construction panel is open over the stage or folded to its tab (0.7.24). |
| 157 | `private boolean trucksOnMap` | Whether Haulage's trucks are drawn on the map's roads at the near view (0.8.8, batch FR5). |
| 167 | `private boolean nationsOnMap` | Whether the expanded map on the real Earth writes the nations on it: a dot at each nation's largest place by its output, its name and figures where they fit, and the card a click opens (WN2; Jerus: "a toggle on the ma... |
| 178 | `private boolean resourcesOnMap` | Whether the map draws the deposits: at its far views (a view holding more tiles than MapFrame.NEAR_TILES_MOST, the scale bar's 2 km under 75 px or so) an icon a deposit in its resource's colour with its mark (DepositM... |
| 184 | `private boolean bordersOnMap` | Whether the map draws the nations' borders, dashed white - at the far views, and up close where one crosses the city's ground (WN2; Jerus: "a map button to ... |
| 195 | `private boolean tradeRoutesOnMap` | Whether the map draws the city's trade as routes: on the Earth's globe a lane from the city toward each partner over D$0.3M a month at today's prices (TradeLanes.minLane(): TP1), the lanes that go the same way shared,... |
| 218 | `private boolean soundMuted` |  |
| 219 | `private int soundMaster` |  |
| 220 | `private int soundMusic` |  |
| 221 | `private int soundEffects` |  |
| 245 | `private String consoleLeft` |  |
| 246 | `private String consoleRight` |  |
| 247 | `private List<String> consoleLeftFigures` |  |
| 248 | `private List<String> consoleRightFigures` |  |
| 357 | `private transient boolean detached` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 32 | 345 | **type** `public final class GamePrefs` | How the player likes the window, kept between runs. |
| 46 | 1 | `public boolean isFullScreen()` |  |
| 47 | 1 | `public void setFullScreen(boolean value)` |  |
| 63 | 1 | `public boolean isPanelDashboard()` |  |
| 64 | 1 | `public void setPanelDashboard(boolean value)` |  |
| 89 | 1 | `public boolean isPauseOnEvents()` |  |
| 90 | 1 | `public void setPauseOnEvents(boolean value)` |  |
| 128 | 3 | `public String getPinnedLeft()` |  |
| 131 | 3 | `public String getPinnedRight()` |  |
| 134 | 1 | `public void setPinnedLeft(String key)` |  |
| 135 | 1 | `public void setPinnedRight(String key)` |  |
| 145 | 1 | `public boolean isConstructionOpen()` |  |
| 146 | 1 | `public void setConstructionOpen(boolean value)` |  |
| 159 | 1 | `public boolean isTrucksOnMap()` |  |
| 160 | 1 | `public void setTrucksOnMap(boolean value)` |  |
| 169 | 1 | `public boolean isNationsOnMap()` |  |
| 170 | 1 | `public void setNationsOnMap(boolean value)` |  |
| 180 | 1 | `public boolean isResourcesOnMap()` |  |
| 181 | 1 | `public void setResourcesOnMap(boolean value)` |  |
| 186 | 1 | `public boolean isBordersOnMap()` |  |
| 187 | 1 | `public void setBordersOnMap(boolean value)` |  |
| 197 | 1 | `public boolean isTradeRoutesOnMap()` |  |
| 198 | 1 | `public void setTradeRoutesOnMap(boolean value)` |  |

### THE SOUND (SND1) (lines 200-234)

| line | len | member | says |
|---:|---:|---|---|
| 223 | 1 | `public boolean isSoundMuted()` |  |
| 224 | 1 | `public void setSoundMuted(boolean value)` |  |
| 225 | 1 | `public int getSoundMaster()` |  |
| 226 | 1 | `public void setSoundMaster(int value)` |  |
| 227 | 1 | `public int getSoundMusic()` |  |
| 228 | 1 | `public void setSoundMusic(int value)` |  |
| 229 | 1 | `public int getSoundEffects()` |  |
| 230 | 1 | `public void setSoundEffects(int value)` |  |
| 233 | 1 | `static int volume(int v)` | A volume held to 0 to 100. |

### THE BOTTOM CONSOLE (UX14) (lines 235-307)

| line | len | member | says |
|---:|---:|---|---|
| 240 | 1 | **type** `public enum ConsoleWing` | The console's two wings, each chosen independently of the city on show. |
| 243 | 1 | **type** `public enum ConsoleFigure` | The figures a player can keep on either wing. |
| 251 | 7 | `public static List<ConsoleFigure> defaultConsoleFigures(ConsoleWing wing)` | A wing's initial figures: the debt's five, C's four gauges, and none for building or lenses. |
| 260 | 5 | `public ConsoleWing getConsoleWing(boolean left)` | Missing or unrecognised choices read as A: quick build left, money and debt right. |
| 267 | 6 | `public void setConsoleWing(boolean left, ConsoleWing wing)` | A whole wing swapped starts with its own figures; the other wing is untouched. |
| 275 | 11 | `public List<ConsoleFigure> getConsoleFigures(boolean left)` | A validated, immutable selection; unknown or repeated names in an older settings file are harmless. |
| 288 | 6 | `public void setConsoleFigures(boolean left, List<ConsoleFigure> figures)` | The selection is copied, so a caller cannot change a preference by keeping its list. |
| 295 | 3 | `private static List<String> names(List<ConsoleFigure> figures)` |  |
| 299 | 1 | `public ConsoleWing getConsoleLeft()` |  |
| 300 | 1 | `public ConsoleWing getConsoleRight()` |  |
| 301 | 1 | `public void setConsoleLeft(ConsoleWing wing)` |  |
| 302 | 1 | `public void setConsoleRight(ConsoleWing wing)` |  |
| 303 | 1 | `public List<ConsoleFigure> getConsoleLeftFigures()` |  |
| 304 | 1 | `public List<ConsoleFigure> getConsoleRightFigures()` |  |
| 305 | 1 | `public void setConsoleLeftFigures(List<ConsoleFigure> figures)` |  |
| 306 | 1 | `public void setConsoleRightFigures(List<ConsoleFigure> figures)` |  |

### THE FILE (lines 308-376)

| line | len | member | says |
|---:|---:|---|---|
| 312 | 3 | `private static Path fileIn(GameFiles files)` |  |
| 317 | 4 | `public static GamePrefs load(GameFiles files)` | Whatever is on disk, or the defaults. |
| 322 | 16 | `public static GamePrefs loadInputs(GameFiles files) throws java.io.IOException` |  |
| 347 | 6 | `public GamePrefs copyForReplay()` | A copy of these for a replay's throwaway city to hold as its own (TR2-G): the same values, and a copy that never writes ({@link #save} on it does nothing and says no). |
| 355 | 1 | `public boolean isDetached()` | Whether this is a replay's copy ({@link #copyForReplay}), which never writes. |
| 366 | 10 | `public boolean save(GameFiles files)` | Writes them back, through the same atomic replace the saves use. |

