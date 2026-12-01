# UserInterface.java - 7,378 lines · 247 methods · 50 constants · interface

`ham/citybuildersim/ui/UserInterface.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The window: the stage and its theme, the header - the clock and the speed,
> the money block, five headline tiles, the rating and the inbox - the rail
> down the left, the alert row (UX3; AlertRow) and the
> construction panel with its tab (0.7.24), the main menu over its backdrop,
> the save and settings dialogs, the time-skip dialog, and the scroller every
> screen draws into. Everything a tab SHOWS is a class of
> its own in this package since 2026-09-18 - one screen per class, listed
> below in rail order - and this is what is left once they are out: what the
> screens share, and the shell that holds them.
> 
> WHY. This file was 25,000 lines, every screen in one class, and a session
> working on the bank had to carry the policy tab's text in the same window.
> The split is mechanical and the screens' text is verbatim; see the
> project's splitting-the-interface.md for how it was done and what moved
> where. A screen reaches the window through the ui it is constructed with
> (ui.game, ui.rootMenu, ui.clearMenu()), and the window reaches a screen
> through its field (policyScreen.showPolicyMenu()). Nothing in the model
> imports this package.

**Uses:** [Palette](Palette.md) (347), [Kept](Kept.md) (234), [Icons](Icons.md) (17), [GameFiles](GameFiles.md) (14), [MapView](MapView.md) (14), [Pieces](Pieces.md) (13), [Game](Game.md) (11), [PeopleScreen](PeopleScreen.md) (11), [Currency](Currency.md) (11), [Expectations](Expectations.md) (11), [SaveHeader](SaveHeader.md) (10), [Notice](Notice.md) (9), [Alerts](Alerts.md) (8), [CityCalendar](CityCalendar.md) (8), [BuildScreen](BuildScreen.md) (6), [AlertsScreen](AlertsScreen.md) (6), [GameVersion](GameVersion.md) (6), [ReplayMode](ReplayMode.md) (6), [DemolitionLog](DemolitionLog.md) (6), [CameraPath](CameraPath.md) (6), [BankScreen](BankScreen.md) (5), [FoundingScreen](FoundingScreen.md) (5), [GamePrefs](GamePrefs.md) (5), [Migration](Migration.md) (5), [Formats](Formats.md) (5), [DebtManager](DebtManager.md) (5), [BuildingsStacks](BuildingsStacks.md) (5), [LandmassView](LandmassView.md) (5), [ServicesScreen](ServicesScreen.md) (4), [OpeningPolicies](OpeningPolicies.md) (4)... and 51 more

**Used by (59):** [AlertRow](AlertRow.md), [AlertsScreen](AlertsScreen.md), [BankScreen](BankScreen.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksBench](BooksBench.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildScreen](BuildScreen.md), [CentralBankScreen](CentralBankScreen.md), [ChartFitBench](ChartFitBench.md), [CityBuilderSim](CityBuilderSim.md), [ClockCheck](ClockCheck.md), [ConstructionScreen](ConstructionScreen.md), [FinancesScreen](FinancesScreen.md), [FollowBench](FollowBench.md), [FollowRules](FollowRules.md), [FoundingScreen](FoundingScreen.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [FundScreen](FundScreen.md), [GovernmentScreen](GovernmentScreen.md), [HistoryScreen](HistoryScreen.md), [InfrastructureScreen](InfrastructureScreen.md), [InputRecorder](InputRecorder.md), [KeptBench](KeptBench.md), [LandCheck](LandCheck.md), [LandScreen](LandScreen.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [NeedsBar](NeedsBar.md), [NewGameCheck](NewGameCheck.md), [OpeningBench](OpeningBench.md), [OpeningPolicies](OpeningPolicies.md), [PagePictures](PagePictures.md), [PanelPieces](PanelPieces.md), [PartnersPage](PartnersPage.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyScreen](PolicyScreen.md), [RankingsScreen](RankingsScreen.md), [Reenactor](Reenactor.md), [ReplayCamera](ReplayCamera.md), [ReplayGraphLayer](ReplayGraphLayer.md), [ReplayMode](ReplayMode.md), [ReplayMoveProbe](ReplayMoveProbe.md), [ResearchScreen](ResearchScreen.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [SteadyBench](SteadyBench.md), [SummaryScreen](SummaryScreen.md), [TimeChart](TimeChart.md), [TradeScreen](TradeScreen.md), [UiProbe](UiProbe.md), [VaultTable](VaultTable.md), [ZoningScreen](ZoningScreen.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 57 | · THE SCREENS, one class each since 2026-09-18, in the order the rail |
| 84 | · WHERE THE SCREENS WENT. Each line is a run of this file's banner |
| 222 | THE RECEIPT INDICATOR |
| 255 | THE THEME |
| 440 | THE CLOCK |
| 613 | · THE MIDDLE COLUMN SCROLLS NOW, and it should have from the start. |
| 662 | · WHERE THE PAGE IS SCROLLED TO IS A FACT, NOT SOMETHING RECAPTURED. |
| 714 | · THE RAIL, AND WHY IT WAS PART OF THE PANEL. |
| 745 | · THE STAGE IS A STACK NOW. |
| 814 | · AND THE TIME CONTROLS DID NOT FLOAT, WHICH WAS A CORRECTION. |
| 834 | · THE WHEEL WORKS WHERE THE POINTER ALREADY IS. |
| 888 | · FULL SCREEN, AND THE TWO THINGS JAVAFX DOES ABOUT IT THAT WE DO NOT |
| 1191 | A KEPT SCREEN (study UP4, 0.8.26; docs/studies/spec-screens-in-place.md). |
| 1264 | · AND THE SCROLL STAYS WHERE YOU PUT IT. |
| 1332 | · HOLD THE PAGE'S HEIGHT WHILE IT IS REBUILT, so the position is |
| 1376 | · A PAGE TORN DOWN HEARS NOTHING (0.7.50). |
| 1461 | A WHEEL NOTCH IS WORTH THE SAME EVERY TIME |
| 1926 | THE HEADER (0.7.21) |
| 2213 | · · POPULATION, and the month's net |
| 2255 | · · GDP, annualised from month 1, and real growth |
| 2291 | · · INFLATION, against the player's target |
| 2337 | · · OUT OF WORK, with a shortage read as watch |
| 2367 | · · RATE and the currency: the price of money |
| 2430 | · THE MONEY BLOCK (0.7.24) |
| 2937 | · THE INFLATION TILE'S WORDS (0.7.45), pure for the probe |
| 3059 | THE MAIN MENU (0.7.21) |
| 3335 | · WHAT "CONTINUE" MEANS DEPENDS ON WHETHER THERE IS ANYTHING TO CONTINUE |
| 3583 | THE SAVE SYSTEM |
| 3882 | WHAT THE WINDOW MAY KEEP OF A CITY (NGR1, 2026-11-30) |
| 3934 | THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) |
| 4076 | QUIT ASKS FIRST (0.7.20) |
| 4134 | A CONFIRMATION, WITH THE MONEY IN IT (0.7.22) |
| 4204 | EVERY TOOLTIP, DRESSED ONCE (0.7.20) |
| 4247 | SETTINGS. |
| 4334 | · the Credits page (CR1, 2026-11-09) |
| 4421 | THE MAIN SCREEN IS GONE, AND THAT IS THE POINT. |
| 4444 | ECONOMY IS GONE, AND IT SPLIT IN TWO. |
| 4461 | THE SCROLLER |
| 4545 | · WHAT THE HARNESS READS. BuildMenuCheck sits in the model package and |
| 4569 | SIMULATE MULTIPLE MONTHS |
| 4684 | · · headlines |
| 4700 | · · deltas |
| 4750 | · · land |
| 4758 | · · buildings |
| 4774 | · · demolitions |
| 4798 | · · health |
| 4842 | · · households |
| 5002 | THE FRAME FOLDS AWAY (0.7.24) |
| 5110 | CONSTRUCTION PANEL |
| 5482 | THE RAIL |
| 5763 | THE RAIL GOES TO THE TOP OF ITS SECTION, NOT TO WHERE YOU LEFT OFF |
| 5951 | THE INBOX |
| 6000 | · · what an urgent notice gets |
| 6018 | · · the list |
| 6090 | · the envelope |
| 6342 | AN ALERT DISMISSED (UX3) |
| 6396 | TOASTS (0.7.20) |
| 6501 | TIME, AND WHAT THE MONTH IS WORTH |
| 6708 | THE CHART OVER THE WHOLE WINDOW (0.7.23) |
| 6919 | TWELVE PIPS, AND ONE OF THEM MOVED. |
| 6954 | THE REPLAY AND THE RECORDING (TR1, 2026-10-31) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 289 | `UserInterface.STAGE` | `Palette.STAGE` | The middle of the window: the blackish blue everything else sits on (Palette.STAGE since 0.7.21). |
| 468 | `UserInterface.SECONDS_PER_MONTH` | `5.0` | Real seconds a month takes at 1x. |
| 471 | `UserInterface.SPEED_TOP` | `50` | The clock's top speed, the ladder's last rung: 50x, a month in a fiftieth of SECONDS_PER_MONTH (SL1, 2026-10-28: what a month's new routes must be found within, MapCheck's ROUTES_MONTH_MS). |
| 483 | `UserInterface.SPEEDS` | `{ 0.1, 0.25, 0.5, 1, 2, 5, 10, 20, SPEED_TOP }` | The ladder the speed steps along: a rung a click on the clock's two arrows since 0.7.21, and the stops the speed slider stuck to before. |
| 484 | `UserInterface.NORMAL_SPEED` | `3` | 1x |
| 493 | `UserInterface.COUNT_UP_TOP` | `10` | The fastest speed a figure still counts up at when a month lands (Jerus, 2026-10-23, the study's UP4 star 4: "Count up at 1x-10x only"); above it the figure is set at once. |
| 549 | `UserInterface.PRESS_HELD` | `"UserInterface.pressHeld"` | The scene property that says a button is down (0.7.40), for what waits on a timer outside this class (TimeChart's settle). |
| 1490 | `UserInterface.WHEEL_STEP` | `48` | The least the first wheel event of a gesture may move the page, in pixels (since 2026-09-18 the first only; see scrollPageBy). |
| 1526 | `UserInterface.GAME_MENUS` | `List.of("showMainMenu", "showSavingMenu", "showSaveSlotConfirm", "showLoadMen...` | The screens isGameMenu() names, in one list so a check can walk them (TR2's review: ReplayCheck kept a copy of it). |
| 1921 | `UserInterface.WHEEL_GESTURE_GAP_NANOS` | `150_000_000L` | A wheel event this long after the last one starts a new gesture; a burst is closer than this. |
| 1996 | `UserInterface.STRIP_INFLATION_QUIET` | `.03` | Inflation within this many points of the player's target (DebtManager.getInflationTarget()), either side, reads as on target. |
| 1999 | `UserInterface.STRIP_INFLATION_OVER_TARGET` | `.05` | Inflation more than this many points over the player's target reads red: prices running away from what the player asked for. |
| 2002 | `UserInterface.STRIP_DEFLATION_ALARM` | `Alerts.DEFLATION` | Deflation past this reads red, whatever the target: prices collapsing. |
| 2014 | `UserInterface.DATE_WIDTH` | `164` | How wide the clock's date is held, so the tiles do not move as the day's name changes width: "28 September 2151" at the date's size, and a little over (0.7.24: at 17 px, so the money block and five tiles fit a 1,280 w... |
| 2017 | `UserInterface.DATE_SIZE` | `17` | The date's size in the clock (0.7.24; it was 19). |
| 2020 | `UserInterface.SPARK_MONTHS` | `120` | How many months a tile's sparkline draws: ten years, or everything recorded if less. |
| 2023 | `UserInterface.SPARK_WIDTH` | `72` | A tile's sparkline at full size: on the label's row since 0.7.24, as the mockups draw it (it was 84 by 30, beside the words). |
| 2025 | `UserInterface.SPARK_HEIGHT` | `16` | ...and its height, the label's row (0.7.24; it was 30). |
| 2028 | `UserInterface.TILE_FIGURE` | `15` | The size of a tile's figure (0.7.24: 15, so the money block and five tiles fit a 1,280 window whole; it was 17). |
| 2030 | `UserInterface.TILE_LABEL` | `10.5` | The size of a tile's label, and of the money block's. |
| 2032 | `UserInterface.TILE_CHANGE` | `10.5` | The size of a tile's change line (0.7.24; it was 11). |
| 2034 | `UserInterface.TILE_GAP` | `6` | The gap between a figure and its change line beside it, in the strip (UX2). |
| 2512 | `UserInterface.MONEY_FIGURE` | `17` | The cash in the money block: 17 px in the 52 px strip (UX2; the mockups' 28 px in the 84 px header until then), a size over the tiles' figures. |
| 2598 | `UserInterface.GDP` | `"GDP"` | The tile of the city's output. |
| 3096 | `UserInterface.BACKDROP_BLOCK` | `"#121c28"` | The building blocks' fill and edge, and an unlit window, on the backdrop: the skyline's own darks, under the panels' ground. |
| 3097 | `UserInterface.BACKDROP_EDGE` | `"#1d2b3c"` |  |
| 3098 | `UserInterface.BACKDROP_WINDOW` | `"#22344a"` |  |
| 3101 | `UserInterface.FOUNDING_DIM` | `.72` | How dark the founding screen dims the backdrop under its panel: the mockups' 0.72. |
| 3104 | `UserInterface.MENU_CITIES` | `3` | Up to this many of the cities saved last, as cards at the menu's bottom right. |
| 3452 | `UserInterface.MENU_LEFT` | `96` | How far in from the window's left the menu's column and version sit. |
| 3455 | `UserInterface.MENU_BUTTON` | `360` | The menu's buttons' width, as the mockups draw them. |
| 3546 | `UserInterface.CITY_CARD` | `250` | A city card's width, as the mockups draw it. |
| 3595 | `UserInterface.SAVED_AT` | `java.time.format.DateTimeFormatter.ofPattern("d MMM HH:mm")` |  |
| 4224 | `UserInterface.TIP_WIDTH` | `420` | The width a tooltip's text wraps at, unless it asked for its own. |
| 4471 | `UserInterface.PAGE_FOOT` | `24` | Room left under the end of every scrolled page: a margin, since nothing floats over the stage's foot (0.7.21; it was 90, the dome's 74 and a margin). |
| 4473 | `UserInterface.PAGE_FOOT_ROOM` | `new javafx.geometry.Insets(0, 0, PAGE_FOOT, 0)` | One bottom margin for every kept scrolling page; the dimensions follow PAGE_FOOT. |
| 4543 | `UserInterface.SCROLLED_CHROME` | `"scrolled.chrome"` | The key in a scroller's properties for the chrome its height is bound to (scrolled()). |
| 5345 | `UserInterface.PANEL_TEXT` | `256` | How wide the construction panel's lines wrap: the panel less its padding. |
| 5504 | `UserInterface.RAIL_WIDTH` | `Palette.RAIL` | The rail's width: an icon over its name, as the mockups draw it (0.7.21; it was 46). |
| 5507 | `UserInterface.RAIL_BUTTON` | `54` | A rail button's height, and the least it may shrink to on a short window. |
| 5508 | `UserInterface.RAIL_BUTTON_MIN` | `40` |  |
| 5511 | `UserInterface.RAIL_ICON` | `20` | How big a rail icon is drawn: its 24-unit grid at 20 pixels. |
| 5975 | `UserInterface.INBOX_WIDTH` | `530` | See refreshInbox: sized to the notice bodies, not to the corner. |
| 6432 | `UserInterface.TOAST_SECONDS` | `8` | How long a toast stays before it fades, in seconds. |
| 6435 | `UserInterface.TOAST_MAX` | `3` | How many toasts at once. |
| 6438 | `UserInterface.TOAST_WIDTH` | `340` | How wide a toast's text wraps. |
| 6441 | `UserInterface.DISMISSED_SECONDS` | `6` | How long "Dismissed" stays, with its Undo, in seconds. |
| 6444 | `UserInterface.TOAST_LOOK` | `"-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 6;" + "...` | A toast's look: the panels' ground and edge, quiet beside the marks. |
| 6465 | `UserInterface.TOAST_LIFE` | `"cbs.toast.life"` | The property a toast carries its timer under, for the bench that runs it to its end (FrameBench.toastLeaves). |
| 6670 | `UserInterface.SPEED_MIN_WIDTH` | `34` | The least the reading is wide, in pixels: the width it held before UP7, so that at pace it sits where it did. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 55 | `Game game` | package-private since the split: the screens read it as ui.game |
| 64 | `final BuildScreen buildScreen` |  |
| 65 | `final LandScreen landScreen` |  |
| 66 | `final PeopleScreen peopleScreen` |  |
| 67 | `final ServicesScreen servicesScreen` |  |
| 68 | `final InfrastructureScreen infrastructureScreen` | the Infrastructure tab (0.7.28; ServicesScreen's until then) |
| 69 | `final SectorScreen sectorScreen` | the Infrastructure tab (0.7.28; ServicesScreen's until then) |
| 70 | `final GovernmentScreen governmentScreen` |  |
| 71 | `final FinancesScreen financesScreen` |  |
| 72 | `final BankScreen bankScreen` |  |
| 73 | `final TradeScreen tradeScreen` |  |
| 75 | `final AlertsScreen alertsScreen` | The alerts' page (UX3): what a mark of the alert row opens, beside the map. |
| 76 | `final PolicyScreen policyScreen` |  |
| 77 | `final HistoryScreen historyScreen` |  |
| 78 | `final RankingsScreen rankingsScreen` | the Rankings tab (LB2), after History |
| 79 | `final SummaryScreen summaryScreen` | the Rankings tab (LB2), after History |
| 80 | `final FoundingScreen foundingScreen` | the left panel's content, not a tab |
| 81 | `final OpeningPolicies openingPolicies` | New city's screen (0.7.10; Start New Game's until 0.7.21) |
| 82 | `final ConstructionScreen constructionScreen` | ...and the popup after it: the promises before the first month (FO2) |
| 186 | `private Stage stage` |  |
| 187 | `VBox rootMenu` |  |
| 190 | `VBox tabRail` | The navigation rail down the window's left edge (0.7.21; it was the panel's right edge); see start(). |
| 192 | `private StackPane stagePane` | The middle of the window, with the construction panel (0.7.24), the inbox's list and the toasts on top of it. |
| 194 | `Frame frame` | The frame (UX2): the map as the stage's ground, the page over it in the panel or the wide sheet, the path line, the zoom (Frame). |
| 196 | `VBox inboxCorner` | The inbox's list, dropped down at the stage's top right while it is open (its envelope is the header's since 0.7.21). |
| 198 | `VBox toastStack` | The toasts, stacked at the stage's bottom right (0.7.20); see TOASTS. |
| 200 | `ToastRoom toastRoom` | What gives the toasts' corner up on the page while one shows (TS1); see ToastRoom. |
| 202 | `StackPane windowStack` | The whole window, with a dialog laid over it when one is open (0.7.20). |
| 204 | `private StackPane quitDialog` | The dialog that is up - Quit's, or since 0.7.22 a confirmation (confirm()) - or null. |
| 212 | `private boolean cityOpen` | Whether a city has been founded or loaded this session (0.7.20; anotherCity()). |
| 214 | `javafx.scene.control.ScrollPane menuScroller` | The middle column's scroller. |
| 216 | `VBox constructionPanel` | The construction panel: over the stage's right edge while open, folded to constructionTab otherwise (0.7.24). |
| 218 | `HBox constructionTab` | The slim tab on the stage's right edge the construction panel folds to (0.7.24); made once, its parts kept since UP7 (tabPool). |
| 220 | `VBox cityPanel` | The City overview's content, drawn by SummaryScreen: on no window since UX3 took its drawer out, made by KeptBench until UX4's sidebar takes its rows. |
| 240 | `int receiptSeen` |  |
| 241 | `boolean receiptOpen` |  |
| 253 | `FadeTransition receiptPulse` | The pulse, held so it can be stopped. |
| 408 | `HBox header` | The always-visible strip on the BorderPane's top edge: the header (0.7.21; the date bar until then). |
| 409 | `private Scene scene` |  |
| 419 | `Kept.Pool headerPool` | The chrome kept between redraws (UP2, study UP4): the header's nodes and the rail's, made once and handed back to the code that draws them at every redraw, so a month that lands sets their figures and does not throw t... |
| 420 | `Kept.Pool inboxPool` |  |
| 421 | `Kept.Pool railPool` |  |
| 423 | `Kept.Pool cityPool` | The city panel's nodes (SummaryScreen.refreshCityPanel(); KeptBench's since UX3), the construction panel's, and the inbox's list's. |
| 424 | `Kept.Pool sitesPool` |  |
| 425 | `Kept.Pool listPool` |  |
| 427 | `Kept.Pool tabPool` | The construction tab's parts (constructionTab), kept since UP7: placeFrame() draws them at every redraw. |
| 486 | `int speedIndex` | 1x |
| 500 | `boolean clockRunning` |  |
| 501 | `private long lastFrame` |  |
| 510 | `ClockPace pace` | The clock's arithmetic (UP2): the share of the month run, the months a frame may take, how long a redraw has to wait and the speed achieved. |
| 525 | `private boolean redrawPending` | HOW OFTEN THE SCREEN MAY BE REBUILT WHILE TIME RUNS. |
| 526 | `private javafx.animation.AnimationTimer clock` |  |
| 542 | `private boolean pressHeld` | A PRESS IS NEVER REBUILT AWAY (0.7.40). |
| 544 | `private final java.util.EnumSet<javafx.scene.input.MouseButton> buttonsDown` | The buttons down, each counted from its press to its release, so one let go while another is held still holds. |
| 547 | `private boolean letGo` | Set when a release has been delivered, and spent by the next frame: the first frame after a release. |
| 552 | `private Label dayLabel` | The date line, kept so a day can be repainted without a whole redraw. |
| 555 | `String pausedBecause` | Why the clock stopped itself, shown until it is started again. |
| 558 | `private String pausedOnKey` | The notice that last stopped it, so one condition interrupts once. |
| 1450 | `int rebuiltInPlace` | How many draws rebuilt the screen on show in place - the same screen drawn again with its page emptied, the hold and the settle above (KP7): a menu screen's redraw, a kept screen's new page under one name. |
| 1453 | `private double pageScrollAt` | Where the player has scrolled the page to. |
| 1456 | `private boolean settlingScroll` | True while a rebuild is in flight, so its clamps are not mistaken for a hand. |
| 1459 | `private boolean correcting` | Guards the re-entry when the listener corrects a clamp of its own. |
| 1493 | `String currentScreen` | Which show*Menu drew what is on screen; see clearMenu. |
| 1496 | `private boolean tearingDown` | True while clearMenu empties the page: rootMenu swallows the pointer's exits from what it removes (0.7.50). |
| 1499 | `private Runnable redrawScreen` | How to draw it again after a month passes; see clearMenu. |
| 1510 | `private Runnable resumeTo` | The screen Esc was pressed on, so Continue (Resume until 0.7.21) can go back to it. |
| 1535 | `final java.util.Map<String, Double> innerScrollAt` | Where a scroller inside the CURRENT screen was left, by name. |
| 1545 | `private final java.util.Map<String, Double> panelScrollAt` | The same, for the two side panels - and this one is NEVER emptied. |
| 1924 | `private long lastWheelNanos` | When the last wheel event moved the page; see scrollPageBy. |
| 2037 | `private Label monthFigure` | The month's figure in the clock, kept so it pops when a month lands. |
| 2040 | `Label speedReading` | The speed's reading between its two arrows, kept so a click changes it in place (package-private: KeptBench reads it, UP7). |
| 2043 | `private int clockAt` | The month the clock last showed, so the month's figure pops only when it moves. |
| 2046 | `private StackPane inboxHolder` | Where the inbox's envelope is drawn in the header, so a notice read elsewhere can redraw its count. |
| 2624 | `private double[] points` |  |
| 2625 | `private int[] at` |  |
| 2626 | `private javafx.scene.paint.Color colour` |  |
| 2627 | `private javafx.scene.canvas.Canvas canvas` |  |
| 2628 | `private double drawnW` |  |
| 2629 | `private int firstMonth, lastMonth` |  |
| 2631 | `private boolean told` | Whether set() has been told a series yet: the first one always draws. |
| 3090 | `private StackPane titleLayer` | The layer the main menu, the founding screen and the opening policies (FO2) draw on - and, with no city open, Settings, Load and Save (0.7.22): the backdrop, a dimmer, and what the screen puts on it. |
| 3091 | `private javafx.scene.canvas.Canvas backdrop` |  |
| 3092 | `private Region titleDim` |  |
| 3093 | `private StackPane titleContent` |  |
| 3199 | `private Runnable placeMenu` | How the menu's column is placed for the window's height; run again when it changes. |
| 3284 | `private final java.util.Map<Integer, KnownSave> knownSaves` |  |
| 3949 | `private int savesAsked` | How many Saves this session has asked for: tells the last one's landing from an older one's. |
| 3952 | `private java.nio.file.Path savingFile` | Where the last Save goes, for the "Saving..." line. |
| 3955 | `private GameFiles.Result saveLanded` | The last Save's result, or null while it is in the writer. |
| 3958 | `private Label saveOutcome, saveDetail, saveAdvice` | The result page's three lines, set in place when the Save lands. |
| 4057 | `GamePrefs prefs` | How the player likes the window. |
| 5044 | `boolean benchNarrow` | The form a window with no frame draws its pages in (KeptBench). |
| 5869 | `private boolean railJump` | Set for exactly one clearMenu, by goHome(). |
| 5978 | `boolean inboxOpen` | Whether the list is dropped down. |
| 5981 | `String inboxExpanded` | Which notice's body is unfolded, by key. |
| 6449 | `private final java.util.Set<String> toasted` | The notices already toasted, as key@raised. |
| 6673 | `private double speedWidth` | The reading's one width, measured on its first draw. |
| 6727 | `private javafx.scene.Node chartFull` | The chart's pane while it has the window, its clock line, and what closes it; null otherwise. |
| 6728 | `private Label chartFullClock` |  |
| 6729 | `private java.util.function.Consumer<Boolean> chartFullLeave` |  |
| 6732 | `private String chartFullOwner` | The screen that laid the pane (a clearMenu() name): its own redraws keep it, any other screen closes it (0.7.61: City History's chart, the land office's map). |
| 6735 | `private MapView panKeys` | The map W, A, S and D pan while it is over the window (0.7.135, batch E9): MapView's expand() sets it, its collapse() clears it. |
| 6795 | `private double chartFullTop` | The overlay's top margin while it lies under the header (MS1): the header's height, 0 when it covers the window. |
| 6798 | `private javafx.beans.value.ChangeListener<Number> chartFullHeaderHeight` | ...and the listener holding it there, or null. |
| 6966 | `private ReplayMode replayMode` | The replay (the list of recordings, the copy on show, the time bar); null until first asked for (replayMode()). |
| 6969 | `private InputRecorder inputRecorder` | The input log's recorder (TR1); null until start() has made the scene. |
| 6972 | `private boolean cinematic` | Whether cinematic mode is on: the header, the rail, the construction panel and its tab, the toasts, the inbox's list, the time bar and the mouse cursor hidden. |
| 6975 | `private javafx.scene.Node cinematicLifted` | The expanded map's pane while cinematic mode holds it at the window's top (it lay under the header), to put back under the header when cinematic mode ends. |
| 6978 | `private boolean cinematicKeepsChrome` | Whether cinematic mode that is on keeps the header and the rail (TR2: Follow's clicks land where the player's layout put them). |
| 7025 | `private Reenactor reenactor` | Follow's re-enactor, made on first use (TR2). |
| 7083 | `private boolean replayMonth` | Set while a replay's other month of the city on show is put on (replayAnotherMonth()). |
| 7246 | `private GamePrefs playerPrefs` | The player's own prefs while a replay's copy is on screen holding prefs of its own (replayHoldPrefs); null when none is. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 53 | 7326 | **type** `public class UserInterface extends Application` | The window: the stage and its theme, the header - the clock and the speed, the money block, five headline tiles, the rating and the inbox - the rail down the left, the alert row (UX3; AlertRow) and the construction pa... |

### THE SCREENS, one class each since 2026-09-18, in the order the rail (lines 57-83)

### WHERE THE SCREENS WENT. Each line is a run of this file's banner (lines 84-221)

| line | len | member | says |
|---:|---:|---|---|
| 179 | 1 | `public UserInterface()` | JavaFX needs the no-arg one; a harness needs one bound to a city. |
| 181 | 4 | `public UserInterface(Game game)` |  |

### THE RECEIPT INDICATOR (lines 222-254)

### THE THEME (lines 255-439)

| line | len | member | says |
|---:|---:|---|---|
| 291 | 115 | `void applyTheme(Scene target)` |  |
| 430 | 9 | `void forgetChrome()` | Every kept node of the chrome let go: the next draw of the header, the envelope and the rail makes them all new. |

### THE CLOCK (lines 440-1190)

| line | len | member | says |
|---:|---:|---|---|
| 496 | 3 | `boolean countsUp()` | Whether a figure counts up to a month that lands now: the clock is paused (a month stepped by hand still counts), or runs no faster than COUNT_UP_TOP. |
| 561 | 617 | `public void start(Stage primaryStage)` |  |
| 1187 | 3 | `void clearMenu(String screen, Runnable again)` | Clears the menu area and refreshes the construction panel, for a screen that is built afresh at every draw: since KP7 only the menu's own screens (isGameMenu(): the main menu, Save, Load, Settings, Credits, the foundi... |

### A KEPT SCREEN (study UP4, 0.8.26; docs/studies/spec-screens-in-place.md). (lines 1191-1460)

| line | len | member | says |
|---:|---:|---|---|
| 1213 | 27 | `void keepMenu(String screen, Runnable again, Kept.Pool pool, Runnable page)` | Draws a kept screen: its page code run as a Kept draw from the screen's pool - over last time's nodes when the same screen is redrawn, afresh on arrival (the rail's own tab, pressed, arrives afresh: it goes to the top). |
| 1242 | 6 | `void setPage(javafx.scene.Node...nodes)` | The page's top nodes put in the menu column: left alone when they are already the ones there (a kept redraw). |
| 1254 | 190 | `private void clearMenu(String screen, Runnable again, boolean keepPage)` | clearMenu, and for a kept screen's redraw (keepPage, the same screen again) everything but the page: the chrome is refreshed and the screen's bookkeeping kept, but nothing is emptied, held or settled, since the page i... |

### A WHEEL NOTCH IS WORTH THE SAME EVERY TIME (lines 1461-1925)

| line | len | member | says |
|---:|---:|---|---|
| 1507 | 1 | `void redraw()` | Draw the screen that is showing, again, in place - the same call the clock makes after a month. |
| 1521 | 3 | `static boolean isGameMenu(String screen)` | The screens that are ABOUT the game rather than in it. |
| 1548 | 3 | `private javafx.scene.control.ScrollPane keptScroller(String key, javafx.scene.Node content)` | A scroller inside a screen, which remembers where it was while you stay. |
| 1565 | 3 | `private javafx.scene.control.ScrollPane keptScrollerFromBottom(String key, javafx.scene.Node content)` | The same, remembering the distance from the BOTTOM rather than the fraction - for a page whose top half changes height under the player. |
| 1570 | 4 | `javafx.scene.control.ScrollPane keptPanelScroller(String key, javafx.scene.Node content)` | A scroller in one of the side panels, which always remembers. |
| 1582 | 9 | `private javafx.scene.control.ScrollPane remembering(java.util.Map<String, Double> where, String key, javafx.scene.Node content,...` | A ScrollPane that files its own position under a name and comes back to it. |
| 1597 | 4 | `javafx.scene.control.ScrollPane keptScroller(java.util.Map<String, Double> where, String key, javafx.scene.Node content)` | A scroller in a panel that is drawn kept (UP2): the one the last draw made, given its content - which is the same node when its box is kept too, so it keeps its position by itself - and the position of the map put on ... |
| 1606 | 11 | `javafx.scene.control.ScrollPane keptScroller(java.util.Map<String, Double> where, String key, javafx.scene.Node content, boolea...` | ...and, with `fromBottom`, the kept form of keptScrollerFromBottom(): City History's page (KP1), whose position is the distance from the bottom, put on a scroller that is new only. |
| 1619 | 23 | `private void remember(javafx.scene.control.ScrollPane scroller, java.util.Map<String, Double> where, String key, boolean fromBo...` | The position under a name: written as the scroller moves, and put back on a new one. |
| 1644 | 6 | `private static double scrollSpan(javafx.scene.control.ScrollPane scroller)` | How far a scroller's content can travel, in pixels, as laid out right now. |
| 1680 | 3 | `private static void restoreScroll(javafx.scene.control.ScrollPane scroller, double to)` | Put it back, and put it back BEFORE anything is painted. |
| 1689 | 113 | `private static void restoreScroll(javafx.scene.control.ScrollPane scroller, java.util.function.DoubleSupplier target)` | The same, with the position asked for afresh at each of the three attempts - so a caller keeping pixels rather than a fraction can turn them into a fraction of the height the page actually has by then. |
| 1828 | 35 | `private double pageSpan(javafx.scene.Node page)` | How far the page can travel: what the content WANTS to be, less the viewport. |
| 1873 | 14 | `private void wheelToPage(javafx.scene.input.ScrollEvent wheel)` | A wheel turn nothing else wanted, spent on the page. |
| 1908 | 11 | `private void scrollPageBy(double deltaY, double span)` | Move the page by one wheel event's worth, with a floor under the FIRST event of a gesture and the rest taken as they come. |

### THE HEADER (0.7.21) (lines 1926-2429)

| line | len | member | says |
|---:|---:|---|---|
| 2055 | 10 | `static VBox constructionPanelBox()` | The construction panel's box, empty and styled. |
| 2075 | 8 | `static VBox cityPanelBox()` | The city panel's box, empty and styled. |
| 2085 | 5 | `static VBox inboxCornerBox()` | The box the inbox's list is dropped into, empty: start() puts it at the stage's top right. |
| 2092 | 10 | `static HBox headerBox()` | The header's box, empty and styled: start() puts it across the window's top and KeptBench in a scene of its own. |
| 2104 | 11 | `static VBox railBox()` | The rail's box, empty and styled: start() puts it at the window's left and KeptBench in a scene of its own. |
| 2121 | 10 | `static void dropFocusIn(javafx.scene.Node container)` | A node of the chrome that had the focus loses it, as it did when the chrome was rebuilt under it: a play button, a speed arrow or a tile clicked keeps no focus ring now that its node survives the redraw, and the keys ... |
| 2138 | 4 | `void refreshHeader()` | The header, drawn kept (UP2): the clock, the money block, the five tiles, the rating and the inbox. |
| 2143 | 20 | `private void drawHeader()` |  |
| 2168 | 5 | `private String realGdpLine()` | The GDP tile's line in real 2015 US$ (D29, WN6), where the city has the world market and so nations to compare with. |
| 2182 | 3 | **type** `record Headline(String label, String area, String value, String valueTone, String[] change, String changeTo...` | One tile, as the header draws it. |
| 2191 | 1 | `private static String[] words(String...longestFirst)` | A change line, longest wording first: the tile shows the longest that fits its width (HeadlineTile), so a line is shortened and never cut (0.7.24). |
| 2203 | 3 | `public static double[] sparkSeries(HistorySave h, String key)` | The series a header tile's sparkline draws (UP2): the last SPARK_MONTHS months of the line City History draws for the tile's key, and no more of the history than that. |
| 2208 | 182 | `private List<Headline> headlines()` | The five, in the mockups' order: people, output, prices, work, the price of money - TREASURY is its own block since 0.7.24 (moneyBlock()). |
| 2403 | 26 | `private String treasuryWhy(double income, double moved)` | The money block's (i) - the TREASURY tile's until 0.7.24: the three figures, EARNED, SURPLUS and BANKED (0.7.31's names, the same on the Government tab), and why they differ. |

### THE MONEY BLOCK (0.7.24) (lines 2430-2936)

| line | len | member | says |
|---:|---:|---|---|
| 2458 | 52 | `private Region moneyBlock()` | The cash at its own size, what the month EARNED under it (not how far the month moved the cash: see above), and a door to Finances. |
| 2522 | 36 | `private String moneyWhy(DebtManager market, ForeignAccounts fx)` | The rate tile's (i): the price of money three ways (0.7.4) - Jerus: "the bank rate, the central bank rate, both should be shown, as well as the rate you borrow in" - and the currency both ways, against its parity. |
| 2567 | 19 | `private Region headlineTile(Headline t)` | One tile (0.7.24, the mockups' shape): its label in its area's colour and a small sparkline on the top row, the figure under them, and the change line across the tile's whole width - in the longest of its wordings tha... |
| 2588 | 8 | `private void openHeadline(Headline t)` | What a tile's click opens: GDP its own page, Government's Output - which has its "Over the years" door to the line (UX10; GDP had no way in but that tab's fourth chip) - and the others their line in City History. |
| 2609 | 4 | `private void openHistory(String[] keys)` | Opens City History with these lines picked: the tiles' click. |
| 2623 | 121 | **type** `static final class Sparkline extends Region` | A tile's sparkline: the last SPARK_MONTHS of its series, a month a point, the months recorded as nothing (NaN) left out; a faint fill under the line and a dot on the latest month, in its area's colour. |
| 2634 | 7 | `Sparkline()` _(in UserInterface.Sparkline)_ | A sparkline with no series yet, told its figures by set() (the header's tiles keep theirs, UP2). |
| 2642 | 4 | `Sparkline(double[] series, List<Integer> months, String colour)` _(in UserInterface.Sparkline)_ |  |
| 2652 | 31 | `void set(double[] series, List<Integer> months, String colour)` _(in UserInterface.Sparkline)_ | The line told its figures: the points, the months they sit at and the colour. |
| 2684 | 5 | `protected void layoutChildren()` _(in UserInterface.Sparkline)_ |  |
| 2690 | 53 | `private void paint(double w, double h)` _(in UserInterface.Sparkline)_ |  |
| 2751 | 99 | `private HBox clockBlock(boolean inCity)` | The clock, docked at the header's left (0.7.21): the play button, the date, the month's figure and the speed - and why the clock stopped itself, when it did. |
| 2852 | 16 | `private Label speedArrow(String glyph, int step)` | One of the speed's two arrows: a rung down or up the ladder, the reading changed in place. |
| 2870 | 36 | `private HBox ratingAndInbox(boolean inCity)` | The credit rating's chip and the inbox's envelope, at the header's right ("Needs you" stood by them from 0.7.24 until the alert row, UX3). |
| 2911 | 16 | `private Label menuButton()` | The strip's Menu (UX2; the rail's foot from 0.7.21, where it replaced the gear): the game menu, lit while it is open. |
| 2929 | 7 | `static String ratingColour(String rating)` | A rating's verdict: investment grade is good, BB and B a watch, below that bad. |

### THE INFLATION TILE'S WORDS (0.7.45), pure for the probe (lines 2937-3058)

| line | len | member | says |
|---:|---:|---|---|
| 2945 | 10 | `static String[] anchorLine(Game g)` | The INFLATION tile's line, longest first: what people expect inflation to be and how far they believe the bank - "expect 2.2% · trust 82%", "exp 2.2% · 82%", "exp 2.2%" - and before the basket is based, when everyone ... |
| 2957 | 4 | `static String anchorTone(Game g)` | ...its tone: NEEDS YOU's PRICES row - plain at rest, amber in a month trust fell, red when it fell under half. |
| 2963 | 17 | `static String inflationTip(Game g, String off)` | ...its tooltip: the year's rate, how far off the target (`off`, the old line, or null with no rate yet), what people expect and why, and the level. |
| 2982 | 27 | `static String inflationMore(Game g)` | ...and its (i): the figure's colours, the trust paragraph, and before the first rate when it comes. |
| 3011 | 8 | `static String ordinal(int n)` | "sixtieth", "twenty-fourth": a month's share of the way, as the (i) says it. |
| 3035 | 6 | `private static String inflationColour(double inflation, double target)` | Good near the player's target, amber off it, red once prices run past it or collapse. |
| 3043 | 5 | `private static String rateColour(ForeignAccounts fx)` | Secondary grey near parity, amber past ForeignAccounts.PARITY_WATCH either side, red past PARITY_FAR (0.7.35: the one parity rule; a pinned rate is grey). |

### THE MAIN MENU (0.7.21) (lines 3059-3582)

| line | len | member | says |
|---:|---:|---|---|
| 3110 | 40 | `private void showTitleLayer(boolean show, boolean dim, boolean keep)` | The title layer shown or taken away, and emptied for the screen about to draw on it. |
| 3152 | 1 | `StackPane titleContent()` | Where the main menu and the founding screen put what they draw, and menuPage() its panel (0.7.22). |
| 3165 | 9 | `private static boolean coldMenu(String screen)` | The menu's own screens, which draw over the backdrop while no city is open. |
| 3176 | 21 | `private VBox menuPage()` | Where one of those screens draws: the middle column in a city; a panel over the backdrop, centred and scrolling if it must, when none is open. |
| 3209 | 72 | `static void drawBackdrop(javafx.scene.canvas.GraphicsContext g, double w, double h)` | The backdrop: the city's line rising behind a skyline of flat blocks, a few of their windows lit in the four area colours. |
| 3283 | 1 | **type** `private record KnownSave(long modified, long size, SaveHeader header)` | A save's header, kept while its file is unchanged, so the menu can read eleven slots without parsing eleven files every time it opens. |
| 3287 | 15 | `private SaveHeader headerOf(int slot)` | A slot's header, read again only when its file has changed; null for an empty or unreadable slot. |
| 3304 | 7 | `private static String savedWhen(long savedAt)` | "saved 20:38" today, "saved 29 Sep 20:38" this year, with the year before that. |
| 3312 | 138 | `void showMainMenu()` |  |
| 3458 | 27 | `private Button menuButton(String text, String under, boolean primary)` | One of the menu's buttons: a word, and under the primary one what it goes back to. |
| 3497 | 47 | `private VBox yourCities(double wide)` | YOUR CITIES: the slots saved last, newest first, as cards - the city's name, its slot, its people and its month, and when it was saved. |
| 3549 | 33 | `private VBox cityCard(int slot, SaveHeader header)` | One saved city: its name and slot, its people and month, when it was saved; a click loads it. |

### THE SAVE SYSTEM (lines 3583-3881)

| line | len | member | says |
|---:|---:|---|---|
| 3599 | 34 | `private String slotSummary(int slot)` | One line describing what is in a slot, or that it is empty. |
| 3634 | 13 | `private String slotTitle(int slot)` |  |
| 3649 | 30 | `private VBox slotRow(int slot, java.util.function.IntConsumer onPick, boolean disableEmpty)` | A slot row: the label on the button, the city underneath it. |
| 3680 | 25 | `void showSavingMenu()` |  |
| 3712 | 41 | `private void showSaveSlotConfirm(int slot)` | Confirms one slot, and takes the optional name. |
| 3754 | 22 | `private void showLoadMenu()` |  |
| 3777 | 29 | `private void loadSlot(int slot)` |  |
| 3814 | 13 | `void openCity()` | Where a city opens. |
| 3839 | 42 | `private void anotherCity()` | Another city has just replaced the one on screen - founded, or loaded (0.7.20): its toasts and its purchases are not this one's. |

### WHAT THE WINDOW MAY KEEP OF A CITY (NGR1, 2026-11-30) (lines 3882-3933)

| line | len | member | says |
|---:|---:|---|---|
| 3903 | 21 | `private void leaveTheLastCity()` | The player has opened another city - a founding, or a load that went through: nothing half made of the last one is this one's. |
| 3926 | 7 | `void foundCity(Founding choices)` | The founding screen's last step: found the city as chosen, and offer its opening policies (FO2), whose Start or Skip opens it. |

### THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) (lines 3934-4075)

| line | len | member | says |
|---:|---:|---|---|
| 3960 | 8 | `private void saveInBackground(int slot, String slotName)` |  |
| 3970 | 9 | `private void saveLanded(int ticket, GameFiles.Result result)` | The writer's report, on the FX thread: an older Save's is ignored; the page, if it is showing, is filled in place. |
| 3980 | 26 | `private void showSaveResult()` |  |
| 4008 | 47 | `private void fillSaveResult()` | Sets the three lines from saveLanded (null while the Save is in the writer); every value is set on both sides. |
| 4066 | 9 | `private void toggleFullScreen()` | In and out of full screen, and remembered. |

### QUIT ASKS FIRST (0.7.20) (lines 4076-4133)

| line | len | member | says |
|---:|---:|---|---|
| 4092 | 34 | `private void showQuitDialog()` |  |
| 4128 | 5 | `private void closeQuitDialog()` | Close the dialog that is up, Quit's or a confirmation: Cancel, or Esc. |

### A CONFIRMATION, WITH THE MONEY IN IT (0.7.22) (lines 4134-4203)

| line | len | member | says |
|---:|---:|---|---|
| 4146 | 57 | `void confirm(String ask, String why, java.util.List<String[]> lines, String yesText, Runnable yes)` |  |

### EVERY TOOLTIP, DRESSED ONCE (0.7.20) (lines 4204-4246)

| line | len | member | says |
|---:|---:|---|---|
| 4226 | 13 | `private void dressTooltips()` |  |
| 4241 | 5 | `static void hideTooltips()` | Every tooltip showing, put away - so one is not left hanging over the menu Esc opens. |

### SETTINGS. (lines 4247-4333)

| line | len | member | says |
|---:|---:|---|---|
| 4255 | 78 | `private void showSettingsMenu()` |  |

### the Credits page (CR1, 2026-11-09) (lines 4334-4420)

| line | len | member | says |
|---:|---:|---|---|
| 4343 | 37 | `private void showCreditsMenu()` | The Credits page: the data's, fonts', icons' and libraries' notices and licences in full, each as Credits reads it from the jar (the game is sold, and those licences ask that the credit reach the player). |
| 4391 | 29 | `private VBox toggleRow(String label, boolean on, String what, Runnable flip)` | A setting: what it is, what it does, and a switch that says which way it is set without having to read the word next to it. |

### THE MAIN SCREEN IS GONE, AND THAT IS THE POINT. (lines 4421-4443)

### ECONOMY IS GONE, AND IT SPLIT IN TWO. (lines 4444-4460)

### THE SCROLLER (lines 4461-4544)

| line | len | member | says |
|---:|---:|---|---|
| 4476 | 3 | `javafx.scene.control.ScrollPane scrolled(VBox column)` | A left-aligned column inside a scroll pane, which these screens all want. |
| 4487 | 3 | `javafx.scene.control.ScrollPane scrolled(VBox column, double chrome)` | this scroller - a title alone is about 150; a title with a vitals bar and two strips pinned over it is a good deal more, and getting it wrong is a scrollbar that appears when there is nothing to scroll. |
| 4496 | 45 | `javafx.scene.control.ScrollPane scrolled(VBox column, double chrome, boolean fromBottom)` | The same, with the position kept from the bottom of the page instead of as a fraction (fromBottom) - for a page that grows and shrinks ABOVE the controls the player is using; see keptScrollerFromBottom. |

### WHAT THE HARNESS READS. BuildMenuCheck sits in the model package and (lines 4545-4568)

| line | len | member | says |
|---:|---:|---|---|
| 4553 | 1 | `public List<String> whatItDoes(BuildingsTemplate t)` |  |
| 4554 | 1 | `public List<String> whatCareItGives(BuildingsTemplate t)` |  |
| 4555 | 1 | `public String jobLabel(JobType job)` |  |
| 4558 | 6 | `public List<String> buildPages()` | Build's pages as the window names them: where it opens (BuildScreen.BUILD_HOME), then the strip's categories in order. |
| 4566 | 1 | `public String buildOpensOn()` | The page Build opens on in this window now: the Overview, until the player opens a category (0.7.24). |

### SIMULATE MULTIPLE MONTHS (lines 4569-5001)

| line | len | member | says |
|---:|---:|---|---|
| 4577 | 54 | `private void showSimulateMonthsMenu()` |  |
| 4643 | 225 | `private void showSimulateResultMenu(int requested, int completed)` | What happened while the player was not watching. |
| 4870 | 10 | `private void addSkipLine(VBox section, String label, double start, double end, double change, boolean isMoney)` | "Population  192 -> 664  (+472)", coloured by direction. |
| 4889 | 22 | `private void addChangeLine(VBox section, String label, double change, boolean isMoney, boolean higherIsBetter)` | A signed change, coloured by whether it is good news. |
| 4913 | 3 | `void showSectorReport(String title, VBox column, Runnable back)` | Shared scaffolding for the sector report screens - of which none is left: Household money, the last, became a page of its own in 0.7.27, and nothing calls this now. |
| 4923 | 77 | `void showSectorReport(String title, VBox column, Runnable back, Button extra)` | somewhere else - e.g. the industrial report linking to its financial statements. |

### THE FRAME FOLDS AWAY (0.7.24) (lines 5002-5109)

| line | len | member | says |
|---:|---:|---|---|
| 5030 | 9 | `private void placeFrame()` | The construction panel and its tab, shown as the player left them - and none of it on the menus - and the frame. |
| 5041 | 1 | `boolean narrowNow()` | Whether the page on show is drawn in its narrow form, in the panel beside the map (UX10; Frame.narrowNow()); a window with no frame, a bench's, draws the form its bench asks for. |
| 5054 | 6 | `static HBox constructionTabBox()` | The building chip, empty: the construction panel's door in the strip (UX2; the panel's fold on the stage's right edge, 44 wide, until then), its parts in a row (refreshConstructionTab()). |
| 5071 | 4 | `void refreshConstructionTab(boolean inCity, boolean open)` | The tab the construction panel folds to, drawn kept (UP7; tabPool): a crane, how many sites, and the words down it. |
| 5076 | 33 | `private void drawConstructionTab(boolean inCity, boolean open)` |  |

### CONSTRUCTION PANEL (lines 5110-5481)

| line | len | member | says |
|---:|---:|---|---|
| 5135 | 4 | `void refreshConstructionPanel()` | The construction panel, drawn kept (UP2): the nodes the last draw made, with this month's sites set on them (sitesPool). |
| 5140 | 7 | `private void drawConstructionPanel()` |  |
| 5148 | 21 | `private HBox constructionHead()` |  |
| 5171 | 67 | `private void constructionBody(List<javafx.scene.Node> into, BuildingManager buildingManager)` | ...and what is under the head: the output, the sites or the idle line, the logs. |
| 5239 | 37 | `private void constructionSites(List<javafx.scene.Node> into, BuildingManager buildingManager, List<BuildingsStacks> sites, int ...` |  |
| 5278 | 55 | `private VBox siteRow(BuildingsStacks site, BuildingManager.Plan pacePlan)` | One site's row: its name, its bar, and its months. |
| 5335 | 8 | `static Region areaSwatch(String colour, double size)` | A small square in an area's colour, before a heading (0.7.21): the pages' titles' swatch, smaller. |
| 5357 | 11 | `private void addDemolitionLog(List<javafx.scene.Node> into)` | What the city has lost lately, under what it is building. |
| 5369 | 48 | `private javafx.scene.Node demolishedLog(List<javafx.scene.Node> into, java.util.List<DemolitionLog.Entry> lost)` |  |
| 5430 | 13 | `private void addBuildLog(List<javafx.scene.Node> into)` | What the city has GAINED lately, above what it has lost. |
| 5444 | 36 | `private javafx.scene.Node builtLog(List<javafx.scene.Node> into, java.util.List<BuildLog.Entry> built)` |  |

### THE RAIL (lines 5482-5762)

| line | len | member | says |
|---:|---:|---|---|
| 5523 | 1 | **type** `private record Tab(String key, String svg, String label, String name, Runnable go)` | One destination. |
| 5530 | 14 | `static String areaOf(String key)` | Which of the four areas a rail key is in (0.7.21): building and land, people and services, business and trade, money and policy. |
| 5551 | 16 | `Label pageTitle(String text)` | A page's title, with its area's swatch before it (0.7.21): a small square in the colour of the rail tab that owns the screen showing, as the mockups set the title. |
| 5598 | 56 | `private Tab[] tabs()` | The rail, in the order a city is actually run. |
| 5665 | 60 | `private String tabFor(String screen)` | Which tab owns the screen that is showing. |
| 5731 | 7 | `void refreshTabRail()` | The rail, drawn kept (UP2): the twelve destinations, the gap, the minimap and Menu. |
| 5739 | 12 | `private void drawTabRail()` |  |
| 5758 | 4 | `void openMapOn(MiniMapFrame.Box frame)` | The minimap's click (0.7.134): the land office, as its rail button opens it, and its map over the window on the minimap's frame - the city's built-up ground (MiniMapFrame.frame(); none yet, as Expand opens it). |

### THE RAIL GOES TO THE TOP OF ITS SECTION, NOT TO WHERE YOU LEFT OFF (lines 5763-5950)

| line | len | member | says |
|---:|---:|---|---|
| 5811 | 5 | `private void goHome(Tab tab)` | Press a tab: forget where you were inside it - Build's category apart, since 0.7.20 - and land at the top. |
| 5838 | 22 | `private void resetSection(String key)` | A section's own idea of where you were, forgotten. |
| 5886 | 64 | `private VBox railButton(String svg, String label, String name, String area, boolean active, Runnable go)` | One button on the rail: its icon over its name (0.7.21). |

### THE INBOX (lines 5951-6089)

| line | len | member | says |
|---:|---:|---|---|
| 5988 | 5 | `void refreshInbox()` | The envelope, the toasts and the list under the envelope when it is open. |
| 5995 | 16 | `void refreshInboxList()` | ...the part of it under the envelope: the toasts and the list. |
| 6012 | 77 | `private void drawInboxList()` |  |

### the envelope (lines 6090-6341)

| line | len | member | says |
|---:|---:|---|---|
| 6097 | 5 | `void refreshInboxButton()` |  |
| 6103 | 53 | `private void drawInboxButton()` |  |
| 6170 | 66 | `private VBox noticeRow(Notice notice)` | One notice: its title, and its body when it is unfolded. |
| 6238 | 5 | `private void openStory(Inbox.AlertStory story)` | An alert's story pressed in the list: the alert's own page, the list put away. |
| 6244 | 21 | `private String dealLabel(String key)` |  |
| 6275 | 55 | `private void deal(Notice notice)` | Take the player to the control that answers it. |
| 6332 | 9 | `void openLandmass(int island)` | The card that would link a landmass: its bridge's or its port's, or the land office where the shore must be bought first. |

### AN ALERT DISMISSED (UX3) (lines 6342-6395)

| line | len | member | says |
|---:|---:|---|---|
| 6351 | 1 | `AlertRow alertRow()` | The alert row. |
| 6354 | 7 | `void dismissAlert(Alerts.Kind kind)` | Puts an alert away until it worsens a step or for a year (Alerts.dismiss()), with the toast that takes it back. |
| 6363 | 5 | `void undismissAlert(Alerts.Kind kind)` | ...and back on the row. |
| 6370 | 25 | `private void toastDismissed(Alerts.Alert a)` | "Dismissed · Streets jammed · Undo", and when it is back. |

### TOASTS (0.7.20) (lines 6396-6500)

| line | len | member | says |
|---:|---:|---|---|
| 6452 | 11 | `private void refreshToasts()` | New urgent letters become toasts (an alert's notices are its mark's, UX3); read or settled ones leave the stack. |
| 6468 | 17 | `Label toast(Notice notice)` | One letter's toast: its title, a timer, and a door to the inbox. |
| 6487 | 13 | `private javafx.animation.Animation toastLives(Region toast, double seconds)` | A toast's life started: it stays, fades and leaves the stack; held while the pointer is on it, so it cannot fade under a click. |

### TIME, AND WHAT THE MONTH IS WORTH (lines 6501-6707)

| line | len | member | says |
|---:|---:|---|---|
| 6531 | 45 | `private void startClock()` | Starts the frame loop. |
| 6578 | 4 | `private void drawPaced()` | The clock's redraw of the open screen: begun for the pace, which takes its cost when the layout pass after it is done. |
| 6592 | 15 | `private void holdPresses()` | A PRESS IS NEVER REBUILT AWAY (0.7.40; see the clock's fields): a press anywhere in the window holds the clock's redraw, and the release lets it go once the release - and the click the scene makes of it - has been del... |
| 6609 | 4 | `private void letAllGo()` | No button is down after all: a move without one, or the window gone from under the pointer. |
| 6615 | 5 | `private void setPressHeld(boolean held)` | Holds the redraw, or lets it go - and says so on the scene, for TimeChart. |
| 6627 | 4 | `void redrawSoon()` | The open screen redrawn on the next frame no button is held on (0.7.40): for a change made as a press takes the focus - Finances' ask, set as its box is left - which a redraw at once would take from under the release. |
| 6633 | 4 | `static boolean pressHeld(javafx.scene.Node node)` | Whether a mouse button is down in the scene a node is in (0.7.40): what a redraw on a timer waits for. |
| 6645 | 6 | `private void paintDay()` | The day, repainted in place. |
| 6659 | 3 | `private String speedReached()` | The speed's reading between the arrows (UP2, UP7): the speed reached, alone and in amber, in place of the rung, when the months landed over the last two seconds add up to more than a tenth under the rung ("39×" for a ... |
| 6664 | 4 | `private static String speedStyle(boolean amber)` | The reading's style: the figures' face at 11 px, in the header's heading colour at pace and in amber (WARN) when the city is short of the rung. |
| 6684 | 10 | `double speedWidth()` | The reading's width, for ever (UP7): the widest text it can show - every rung's words and every speed ClockPace can say it reached under the top rung - measured once in the label's own font (the figures' face, 11 px),... |
| 6699 | 8 | `void paintSpeed()` | The reading, repainted in place and only where it changes (the words, the colour): no rebuild, and no layout for a figure that is the same. |

### THE CHART OVER THE WHOLE WINDOW (0.7.23) (lines 6708-6918)

| line | len | member | says |
|---:|---:|---|---|
| 6738 | 4 | `void panKeysTo(MapView map)` | ...set, or cleared with null: the map that had them lets go of any key held, whose key-up it would no longer hear (REV-UX2). |
| 6744 | 3 | `private MapView landMap()` | The land office's map with its own head on the ground (the map over the window until UX2), or null: what a replay moves and Follow opens and closes. |
| 6749 | 3 | `private MapView groundMap()` | The plain ground where it is in front of the page or beside the panel, or null: where a click opens a building's card (UX5). |
| 6759 | 3 | `void showChartFullScreen(Region pane, Label clockLine, java.util.function.Consumer<Boolean> leave)` | Lays the chart's pane over the whole window. |
| 6771 | 22 | `void showChartFullScreen(Region pane, Label clockLine, java.util.function.Consumer<Boolean> leave, boolean underHeader)` | ...or, with `underHeader` (MS1, the expanded map's: Jerus, 2026-10-26, "i should be able to see the top part of the screen aka population, gdp, treasury, rate, exchange rate inflation all that i already see"), laid ov... |
| 6801 | 3 | `private double headerHeight()` | The header's height as laid out, never under its own minimum (it has not been laid out before its first pulse). |
| 6806 | 1 | `double chartFullTop()` | How far down the window the overlay starts: the header's height while it lies under it (MapView.fitPane() sizes the canvas to the room under), 0 over the whole window. |
| 6809 | 9 | `private void letGoOfHeader()` | The header's listener removed and the overlay's margin back to none: the pane may be laid again, over all of the window or under it. |
| 6825 | 3 | `private void mapAwayFromHeader()` | A header control that opens a panel under the pane (the inbox's list) takes the map away first (MS1), as another screen's coming does (clearMenu()): the panel would open hidden under it. |
| 6830 | 8 | `void closeChartFullScreen()` | Takes the pane off the window; the screen redraws its page. |
| 6840 | 4 | `private void leaveChartFullScreen(boolean redraw)` | Esc, P or another screen: the screen's own way back, which calls closeChartFullScreen(). |
| 6846 | 1 | `boolean isChartFullScreen()` | Whether a chart has the whole window. |
| 6849 | 1 | `boolean isShowing(String screen)` | Whether this screen - a clearMenu() name, "showHistoryMenu" - is the one on show: a late redraw asks before it draws. |
| 6856 | 4 | `double clockMonths()` | The game's clock in months (0.7.97, batch O13): the month and the share of the next the clock has run - what the map's boats sail on (MapView.BOAT_GAME_MONTHS). |
| 6862 | 4 | `String clockWords()` | The date and what the clock is doing, for a line that stands in for the header: "14 February 2151 · paused". |
| 6868 | 8 | `private static boolean overAChart(Object target)` | Whether a wheel event's target is inside a chart that takes the wheel (TimeChart.WHEEL_OWNER). |
| 6890 | 11 | `private boolean stopIfSomethingHappened()` | Stops the clock when the city has something to say, if the player wants that. |
| 6903 | 9 | `private void setClockRunning(boolean run)` | Play, or pause. |
| 6914 | 4 | `static String speedLabel(int index)` | "0.25×", "1×", "10×" - no trailing zeros on the round ones; the header's speed reads it (0.7.21: "×", the mockups', for "x"). |

### TWELVE PIPS, AND ONE OF THEM MOVED. (lines 6919-6953)

| line | len | member | says |
|---:|---:|---|---|
| 6940 | 13 | `static void popPip(Region pip)` | A quarter second of "that landed", on the figure the month just changed - and since 0.7.26 on the land office's figures the month moved. |

### THE REPLAY AND THE RECORDING (TR1, 2026-10-31) (lines 6954-7378)

| line | len | member | says |
|---:|---:|---|---|
| 6981 | 4 | `ReplayMode replayMode()` | The replay's mode, made when first asked for: the first main menu is drawn in start() before the recorder is, and a harness's window never starts. |
| 6987 | 5 | `private void startReplayAndRecording()` | Called at the end of start(): the recorder listening to this scene. |
| 6998 | 8 | `public void stop()` | The platform calls this as the last window goes: the input log is closed (flushed) with it, and the city is autosaved as Quit autosaves it (UP6), unless a broken skip has suspended autosaves (UP6b). |
| 7008 | 3 | `private void stopRecorder()` | The input log closed, if one is open: before Quit's System.exit, and when the window closes. |
| 7013 | 3 | `boolean replayOn()` | Whether a replay is on: the game on screen is its throwaway copy. |
| 7018 | 5 | `private boolean replayKey(javafx.scene.input.KeyEvent e, boolean typing)` | A key the replay takes (ReplayMode.key()); false when none is on. |
| 7027 | 4 | `Reenactor reenactor()` |  |
| 7033 | 3 | `boolean typingNow()` | Whether the focus is in a text field: the key handler's `typing`. |
| 7042 | 4 | `boolean escapeOpensMenu()` | Whether Esc would open the game menu now (TR2: Follow drops it then). |
| 7048 | 3 | `boolean pOpensMenu()` | Whether P (not typing) would open the game menu now: it does whenever no dialog is up, and it leaves the full chart on the way. |
| 7053 | 3 | `private double replayClockMonths()` | The clock the map's boats, trains and trucks sail on in a replay (ReplayMode.clockMonths()). |
| 7058 | 3 | `private boolean replayMenu()` | In a replay: the replay's own menu drawn in place of the main menu; false otherwise, and the main menu draws. |
| 7063 | 3 | `private void addReplayEntries(VBox column)` | The menu's two entries (ReplayMode.menuEntries()), placed above Quit. |
| 7068 | 3 | `void showReplayList()` | The list of recordings. |
| 7073 | 3 | `private void replayRetitle()` | The window's title for a replay, after openCity() has set the city's. |
| 7078 | 3 | `private boolean replayKeepsMap()` | Whether a load in a replay leaves alone the map and its view: the land office's is the next shot's start, and the plain ground's (UX5) the one the sitting's next click is in. |
| 7086 | 8 | `void replayAnotherMonth()` | Another month of the replay's city on screen, loaded whole: as replayAnotherCity(), and the plain ground keeps its view, its card and its lit set, under a page too, as the sitting it replays did from month to month (U... |
| 7096 | 3 | `void replayMapChanged()` | The land office's map redrawn from the copy's new map (a quick step swapped it). |
| 7101 | 8 | `double[] loggedMapView()` | The view the input log keeps, {globe, a, b, scale, roll, plain} (MapView.replayView()): the land office's map's, else the plain ground's where that is in front of the page or beside the panel (UX5), else null. |
| 7111 | 4 | `double[] replayGroundView()` | The plain ground's view as the map reads it, or null while it is not in front. |
| 7117 | 3 | `boolean replayHoldsGround()` | Whether Follow holds the plain ground in front to the view its log has (ReplayMode.holdsGround()): the input re-enacted on it moves no view. |
| 7122 | 6 | `boolean replaySetGroundView(CameraPath.View view)` | A logged view put on the plain ground: false, and nothing done, while it is not in front. |
| 7130 | 3 | `ReplayCamera replayCamera()` | The replay's camera (MapView.replayCamera()), or null when no replay is on. |
| 7135 | 4 | `CameraPath.View expandedMapCameraView()` | The expanded map's view as a camera view (month 0), or null when it is not over the window (MapView.cameraView()). |
| 7141 | 4 | `CameraPath.View expandedMapWhole()` | ...and the widest view the camera flies out to (MapView.cameraWhole()). |
| 7147 | 4 | `void replayWake()` | The expanded map's frames asked for (the camera has a move to make). |
| 7153 | 4 | `void replayCancelMove(ReplayCamera camera)` | A cancelled camera move releases its store now, even when Ready has stopped the map's frames (CM1b). |
| 7159 | 1 | `void replayOpenMap()` | The land office's map over the window on the city, as Expand opens it (the replay's M key). |
| 7162 | 1 | `boolean replayMapOpen()` | Whether the land office's map is over the window (TR2: Follow opens, closes and moves it as the log says). |
| 7165 | 4 | `void replayCloseMap()` | The expanded map closed, the office drawn again, as Esc does it; nothing when it is not over the window. |
| 7171 | 4 | `void replaySetMapView(CameraPath.View view)` | A logged view put on the expanded map, as the camera puts a view (MapView.replayShowView()); nothing when the map is not over the window or is on the other kind of ground. |
| 7177 | 3 | `String replayTabOf(String screen)` | The rail tab a screen belongs to ("land", "bank"...), or "" for a screen that is on no tab (the game menus, the funding pages...). |
| 7182 | 11 | `boolean replayGoTab(String screen)` | Goes to the rail tab a screen belongs to, as pressing its rail button does (goHome); false when the screen is on no tab. |
| 7195 | 5 | `List<String> railKeys()` | The rail's keys, top to foot ("build", "land"... |
| 7205 | 8 | `void railPress(String key)` | A rail button pressed (UX2): its page again closes onto the map; any other opens it, the land office's map head put away first. |
| 7215 | 9 | `boolean pressRail(String key)` | The rail button with this key pressed, as the player's click does (goHome); false for a key the rail has not (UX1). |
| 7227 | 1 | `Stage replayStage()` | What ReplayMode needs of this class's private parts, one small method each. |
| 7229 | 1 | `Scene replayScene()` |  |
| 7231 | 1 | `VBox replayPage()` |  |
| 7233 | 1 | `Button replayButton(String text, String under, boolean primary)` |  |
| 7235 | 1 | `boolean replayCityOpen()` |  |
| 7237 | 1 | `void replaySetCityOpen(boolean open)` |  |
| 7239 | 1 | `Runnable replayResumeTo()` |  |
| 7241 | 1 | `void replaySetResumeTo(Runnable again)` |  |
| 7243 | 1 | `void replayStopClock()` |  |
| 7254 | 5 | `void replayHoldPrefs()` | The copy takes prefs of its own (TR2-G): the player's values, in a copy that never writes (GamePrefs.copyForReplay), so a click in the copy on the construction tab, a map toggle or the Reports' pins changes the copy's... |
| 7261 | 5 | `void replayReleasePrefs()` | The replay is left: the player's own prefs are the window's again, as they were when it was entered. |
| 7268 | 4 | `void replayAnotherCity()` | Another city on screen (the copy's month loaded, or the real city given back): the per-city reset a load does, and the notices it already had not toasted. |
| 7273 | 1 | `void replayOpenCity()` |  |
| 7275 | 1 | `void replayQuit()` |  |
| 7277 | 1 | `void replayPlaceMenu(Runnable place)` |  |
| 7280 | 1 | `javafx.scene.Node replayTitleLayer()` | The layers that stay above the time bar: the title layer (the menu) and the dialog that is up. |
| 7282 | 1 | `javafx.scene.Node replayDialog()` |  |
| 7285 | 1 | `boolean replayPressHeld()` | Whether a mouse button is down: nothing is rebuilt or loaded under a press (0.7.40). |
| 7288 | 1 | `boolean replayGameMenuUp()` | Whether a menu of the game's own is up (the replay's menu, the list): the screens' keys and the time bar's step aside. |
| 7290 | 1 | `void replayHideTooltips()` |  |
| 7293 | 4 | `BorderPane replayRoot()` | The window's root: the BorderPane the header, the rail and the stage hang off, the first layer of windowStack. |
| 7299 | 1 | `boolean isCinematic()` | Whether cinematic mode is on. |
| 7302 | 1 | `boolean cinematicHidesChrome()` | Whether cinematic mode is on and takes the chrome away (not the form Follow keeps, TR2): what a map expanded in it follows. |
| 7312 | 3 | `void replayCinematic(boolean on)` | Cinematic mode on or off (ReplayMode: the C key and the bar's button). |
| 7321 | 34 | `void replayCinematic(boolean on, boolean keepChrome)` | ...and, with {@code keepChrome} (TR2, while Follow plays), the header and the rail stay and the map's pane stays under the header: the player's clicks that Follow re-enacts land where his layout put them. |
| 7357 | 3 | `private void replayCinematicPane(boolean underHeader)` | A pane laid under the header while cinematic mode is on (showChartFullScreen()) starts at the window's top. |
| 7362 | 16 | `private void liftChartPane(boolean lift)` | The expanded map's pane at the window's top (chartFullTop() 0, no margin) or, ending cinematic mode, back under the header as it was. |

