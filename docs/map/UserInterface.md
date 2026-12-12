# UserInterface.java - 7,700 lines · 267 methods · 70 constants · interface

`ham/citybuildersim/ui/UserInterface.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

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

**Uses:** [Palette](Palette.md) (350), [Kept](Kept.md) (227), [HeadlineTile](HeadlineTile.md) (22), [Icons](Icons.md) (17), [GameFiles](GameFiles.md) (14), [MapView](MapView.md) (14), [Pieces](Pieces.md) (13), [Game](Game.md) (12), [Currency](Currency.md) (11), [Alerts](Alerts.md) (11), [Expectations](Expectations.md) (11), [SaveHeader](SaveHeader.md) (11), [PeopleScreen](PeopleScreen.md) (10), [FirstHour](FirstHour.md) (10), [Sound](Sound.md) (8), [CityCalendar](CityCalendar.md) (8), [BuildScreen](BuildScreen.md) (7), [AlertsScreen](AlertsScreen.md) (7), [Notice](Notice.md) (7), [BankScreen](BankScreen.md) (6), [FeedbackScreen](FeedbackScreen.md) (6), [GameVersion](GameVersion.md) (6), [ReplayMode](ReplayMode.md) (6), [DemolitionLog](DemolitionLog.md) (6), [CameraPath](CameraPath.md) (6), [FoundingScreen](FoundingScreen.md) (5), [GamePrefs](GamePrefs.md) (5), [Migration](Migration.md) (5), [DebtManager](DebtManager.md) (5), [BuildingsStacks](BuildingsStacks.md) (5)... and 58 more

**Used by (79):** [AlertRow](AlertRow.md), [AlertsScreen](AlertsScreen.md), [Arrival](Arrival.md), [BankScreen](BankScreen.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksBench](BooksBench.md), [BorrowBench](BorrowBench.md), [BorrowScreen](BorrowScreen.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [BuildCatalogue](BuildCatalogue.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [ChartFitBench](ChartFitBench.md), [CityBuilderSim](CityBuilderSim.md), [ClockCheck](ClockCheck.md), [ConstructionScreen](ConstructionScreen.md), [Danger](Danger.md), [EdgeBench](EdgeBench.md), [FeedbackScreen](FeedbackScreen.md), [FinancesScreen](FinancesScreen.md), [FirstHourBench](FirstHourBench.md), [FollowBench](FollowBench.md), [FollowRules](FollowRules.md), [FoundingScreen](FoundingScreen.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [FundScreen](FundScreen.md), [FundingBench](FundingBench.md), [GovernmentScreen](GovernmentScreen.md), [HistoryScreen](HistoryScreen.md), [InfrastructureScreen](InfrastructureScreen.md), [InputRecorder](InputRecorder.md), [KeptBench](KeptBench.md), [LandCheck](LandCheck.md), [LandScreen](LandScreen.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteScreen](LaunchNoteScreen.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MoneyBench](MoneyBench.md), [NeedsBar](NeedsBar.md), [NewGameCheck](NewGameCheck.md), [OpeningBench](OpeningBench.md), [OpeningPolicies](OpeningPolicies.md), [PageDock](PageDock.md), [PagePictures](PagePictures.md), [PanelPieces](PanelPieces.md), [PartnersPage](PartnersPage.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyScreen](PolicyScreen.md), [RankingsScreen](RankingsScreen.md), [Reenactor](Reenactor.md), [RendererBench](RendererBench.md), [ReplayCamera](ReplayCamera.md), [ReplayGraphLayer](ReplayGraphLayer.md), [ReplayMode](ReplayMode.md), [ReplayMoveProbe](ReplayMoveProbe.md), [ResearchScreen](ResearchScreen.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [SoundBench](SoundBench.md), [SteadyBench](SteadyBench.md), [SummaryScreen](SummaryScreen.md), [TimeChart](TimeChart.md), [Tour](Tour.md), [TradeScreen](TradeScreen.md), [UiProbe](UiProbe.md), [VaultTable](VaultTable.md), [ZoningScreen](ZoningScreen.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 57 | · THE SCREENS, one class each since 2026-09-18, in the order the rail |
| 87 | · WHERE THE SCREENS WENT. Each line is a run of this file's banner |
| 249 | THE RECEIPT INDICATOR |
| 282 | THE THEME |
| 465 | THE CLOCK |
| 652 | · THE MIDDLE COLUMN SCROLLS NOW, and it should have from the start. |
| 701 | · WHERE THE PAGE IS SCROLLED TO IS A FACT, NOT SOMETHING RECAPTURED. |
| 753 | · THE RAIL, AND WHY IT WAS PART OF THE PANEL. |
| 784 | · THE STAGE IS A STACK NOW. |
| 846 | · AND THE TIME CONTROLS DID NOT FLOAT, WHICH WAS A CORRECTION. |
| 866 | · THE WHEEL WORKS WHERE THE POINTER ALREADY IS. |
| 920 | · FULL SCREEN, AND THE TWO THINGS JAVAFX DOES ABOUT IT THAT WE DO NOT |
| 1230 | A KEPT SCREEN (study UP4, 0.8.26; docs/studies/spec-screens-in-place.md). |
| 1303 | · AND THE SCROLL STAYS WHERE YOU PUT IT. |
| 1364 | · HOLD THE PAGE'S HEIGHT WHILE IT IS REBUILT, so the position is |
| 1408 | · A PAGE TORN DOWN HEARS NOTHING (0.7.50). |
| 1493 | A WHEEL NOTCH IS WORTH THE SAME EVERY TIME |
| 1962 | THE HEADER (0.7.21) |
| 2284 | · · POPULATION, and the month's net |
| 2326 | · · GDP, annualised from month 1, and real growth |
| 2362 | · · INFLATION, against the player's target |
| 2410 | · · OUT OF WORK, with a shortage read as watch |
| 2440 | · · RATE and the currency: the price of money |
| 2508 | · THE MONEY BLOCK (0.7.24) |
| 3031 | · THE INFLATION TILE'S WORDS (0.7.45), pure for the probe |
| 3162 | THE MAIN MENU (0.7.21) |
| 3439 | · WHAT "CONTINUE" MEANS DEPENDS ON WHETHER THERE IS ANYTHING TO CONTINUE |
| 3776 | THE SAVE SYSTEM |
| 4077 | WHAT THE WINDOW MAY KEEP OF A CITY (NGR1, 2026-11-30) |
| 4132 | THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) |
| 4277 | QUIT ASKS FIRST (0.7.20) |
| 4335 | A CONFIRMATION, WITH THE MONEY IN IT (0.7.22) |
| 4405 | EVERY TOOLTIP, DRESSED ONCE (0.7.20) |
| 4448 | SETTINGS. |
| 4551 | · the Credits page (CR1, 2026-11-09) |
| 4690 | THE MAIN SCREEN IS GONE, AND THAT IS THE POINT. |
| 4713 | ECONOMY IS GONE, AND IT SPLIT IN TWO. |
| 4730 | THE SCROLLER |
| 4814 | · WHAT THE HARNESS READS. BuildMenuCheck sits in the model package and |
| 4838 | SIMULATE MULTIPLE MONTHS |
| 4953 | · · headlines |
| 4969 | · · deltas |
| 5019 | · · land |
| 5027 | · · buildings |
| 5043 | · · demolitions |
| 5067 | · · health |
| 5111 | · · households |
| 5271 | THE FRAME FOLDS AWAY (0.7.24) |
| 5422 | CONSTRUCTION PANEL |
| 5794 | THE RAIL |
| 6077 | THE RAIL GOES TO THE TOP OF ITS SECTION, NOT TO WHERE YOU LEFT OFF |
| 6270 | THE INBOX |
| 6307 | · · what an urgent notice gets |
| 6316 | · the envelope |
| 6563 | AN ALERT DISMISSED (UX3) |
| 6617 | TOASTS (0.7.20) |
| 6745 | TIME, AND WHAT THE MONTH IS WORTH |
| 6989 | THE CHART OVER THE WHOLE WINDOW (0.7.23) |
| 7200 | TWELVE PIPS, AND ONE OF THEM MOVED. |
| 7235 | THE REPLAY AND THE RECORDING (TR1, 2026-10-31) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 316 | `UserInterface.STAGE` | `Palette.STAGE` | The middle of the window: the blackish blue everything else sits on (Palette.STAGE since 0.7.21). |
| 493 | `UserInterface.SECONDS_PER_MONTH` | `5.0` | Real seconds a month takes at 1x. |
| 496 | `UserInterface.SPEED_TOP` | `50` | The clock's top speed, the ladder's last rung: 50x, a month in a fiftieth of SECONDS_PER_MONTH (SL1, 2026-10-28: what a month's new routes must be found within, MapCheck's ROUTES_MONTH_MS). |
| 508 | `UserInterface.SPEEDS` | `{ 0.1, 0.25, 0.5, 1, 2, 5, 10, 20, SPEED_TOP }` | The ladder the speed steps along: a rung a click on the clock's two arrows since 0.7.21, and the stops the speed slider stuck to before. |
| 509 | `UserInterface.NORMAL_SPEED` | `3` | 1x (package-private since TOUR1: FirstHourBench starts a clock at another speed) |
| 518 | `UserInterface.COUNT_UP_TOP` | `10` | The fastest speed a figure still counts up at when a month lands (Jerus, 2026-10-23, the study's UP4 star 4: "Count up at 1x-10x only"); above it the figure is set at once. |
| 581 | `UserInterface.PRESS_HELD` | `"UserInterface.pressHeld"` | The scene property that says a button is down (0.7.40), for what waits on a timer outside this class (TimeChart's settle). |
| 588 | `UserInterface.HOLDS_CLOCK` | `"UserInterface.holdsClock"` | The property on a node whose press books the figures on it (UX15: Borrow): no month lands between the press and the release, as none does under a confirmation (0.7.22). |
| 1522 | `UserInterface.WHEEL_STEP` | `48` | The least the first wheel event of a gesture may move the page, in pixels (since 2026-09-18 the first only; see scrollPageBy). |
| 1561 | `UserInterface.GAME_MENUS` | `List.of("showMainMenu", "showSavingMenu", "showSaveSlotConfirm", "showLoadMen...` | The screens isGameMenu() names, in one list so a check can walk them (TR2's review: ReplayCheck kept a copy of it). |
| 1957 | `UserInterface.WHEEL_GESTURE_GAP_NANOS` | `150_000_000L` | A wheel event this long after the last one starts a new gesture; a burst is closer than this. |
| 2032 | `UserInterface.STRIP_INFLATION_QUIET` | `.03` | Inflation within this many points of the player's target (DebtManager.getInflationTarget()), either side, reads as on target. |
| 2035 | `UserInterface.STRIP_INFLATION_OVER_TARGET` | `.05` | Inflation more than this many points over the player's target reads red: prices running away from what the player asked for. |
| 2038 | `UserInterface.STRIP_DEFLATION_ALARM` | `Alerts.DEFLATION` | Deflation past this reads red, whatever the target: prices collapsing. |
| 2050 | `UserInterface.DATE_WIDTH` | `164` | How wide the clock's date is held, so the tiles do not move as the day's name changes width: "28 September 2151" at the date's size, and a little over (0.7.24: at 17 px, so the money block and five tiles fit a 1,280 w... |
| 2053 | `UserInterface.DATE_SIZE` | `17` | The date's size in the clock (0.7.24; it was 19). |
| 2056 | `UserInterface.SPARK_MONTHS` | `120` | How many months a tile's sparkline draws: ten years, or everything recorded if less. |
| 2059 | `UserInterface.SPARK_WIDTH` | `72` | A tile's sparkline at full size: on the label's row since 0.7.24, as the mockups draw it (it was 84 by 30, beside the words). |
| 2061 | `UserInterface.SPARK_HEIGHT` | `16` | ...and its height, the label's row (0.7.24; it was 30). |
| 2064 | `UserInterface.TILE_FIGURE` | `15` | The size of a tile's figure (0.7.24: 15, so the money block and five tiles fit a 1,280 window whole; it was 17). |
| 2066 | `UserInterface.TILE_LABEL` | `10.5` | The size of a tile's label, and of the money block's. |
| 2068 | `UserInterface.TILE_CHANGE` | `10.5` | The size of a tile's change line (0.7.24; it was 11). |
| 2070 | `UserInterface.TILE_GAP` | `6` | The gap between a figure and its change line beside it, in the strip (UX2). |
| 2256 | `UserInterface.FIRST_RATE` | `"first rate in "` | What the INFLATION tile's figure says ahead of the months before the first rate (TOUR1: it said "rate in ~37 mo"): "first rate in ~37 months". |
| 2259 | `UserInterface.FIRST_RATE_NARROW` | `"in "` | ...and the same in fewer words, drawn where the tile has not the room for the longer beside its shortest line (Headline.shorter): "in ~37 months". |
| 2267 | `UserInterface.NONE_FREE` | `"none free"` | What the OUT OF WORK tile's line says where the jobs have no one left to fill them, in its narrow form (TOUR1: "none spare"); the wide form is CityNeeds.NO_WORKERS_FREE. |
| 2270 | `UserInterface.JOBLESS_NORMAL` | `"normal"` | What the OUT OF WORK tile's line says where the share out of work is between the two lines (TOUR1: "healthy slack" and "slack"). |
| 2273 | `UserInterface.GROWTH_AT_24` | `"growth at month 24"` | What the GDP tile's line says in the year after the first, until two years of output give a growth to read (TOUR1: "growth from month 24"). |
| 2276 | `UserInterface.GROWTH_AT_24_NARROW` | `"growth at m24"` | ...and the same in the narrow form (TOUR1: "growth from m24"). |
| 2603 | `UserInterface.MONEY_FIGURE` | `17` | The cash in the money block: 17 px in the 52 px strip (UX2; the mockups' 28 px in the 84 px header until then), a size over the tiles' figures. |
| 2691 | `UserInterface.GDP` | `"GDP"` | The tile of the city's output. |
| 3199 | `UserInterface.BACKDROP_BLOCK` | `"#121c28"` | The building blocks' fill and edge, and an unlit window, on the backdrop: the skyline's own darks, under the panels' ground. |
| 3200 | `UserInterface.BACKDROP_EDGE` | `"#1d2b3c"` |  |
| 3201 | `UserInterface.BACKDROP_WINDOW` | `"#22344a"` |  |
| 3204 | `UserInterface.FOUNDING_DIM` | `.72` | How dark the founding screen dims the backdrop under its panel: the mockups' 0.72. |
| 3207 | `UserInterface.MENU_CITIES` | `3` | Up to this many of the cities saved last, as cards at the menu's bottom right. |
| 3608 | `UserInterface.MENU_LEFT` | `96` | How far in from the window's left the menu's column and version sit. |
| 3611 | `UserInterface.MENU_FOOT` | `36` | How far above the window's foot the menu's version line sits. |
| 3614 | `UserInterface.MENU_FOOT_LEAST` | `8` | The least it comes down to, on a window too short for the column closed (SCW1, MFT1). |
| 3617 | `UserInterface.MENU_CLEAR` | `12` | The room the menu keeps between its column's last button and the version line's top (SCW1, MFT1). |
| 3620 | `UserInterface.MENU_TOP_LEAST` | `24` | The least distance from the window's top to the menu's column, on a short window. |
| 3623 | `UserInterface.MENU_GAP` | `12` | The gap between the menu column's rows where the window has room: the mockups' 12. |
| 3626 | `UserInterface.MENU_GAP_LEAST` | `4` | The least that gap closes to on a short window, so the column clears the version line (SCW1, MFT1). |
| 3629 | `UserInterface.MENU_HEAD_FOOT` | `30` | The room under the strapline, over Continue, where the window has room: the mockups' 30. |
| 3632 | `UserInterface.MENU_HEAD_FOOT_LEAST` | `8` | The least that room closes to on a short window (SCW1, MFT1). |
| 3635 | `UserInterface.MENU_FACE` | `56` | A menu button's least height where the window has room, the mockups' 56; on a short window it falls to its face, words and padding. |
| 3648 | `UserInterface.MENU_BUTTON` | `360` | The menu's buttons' width, as the mockups draw them. |
| 3739 | `UserInterface.CITY_CARD` | `250` | A city card's width, as the mockups draw it. |
| 3788 | `UserInterface.SAVED_AT` | `java.time.format.DateTimeFormatter.ofPattern("d MMM HH:mm")` |  |
| 4425 | `UserInterface.TIP_WIDTH` | `420` | The width a tooltip's text wraps at, unless it asked for its own. |
| 4605 | `UserInterface.VOLUME_WIDTH` | `220` | How wide a volume's slider is on Settings (SND1). |
| 4608 | `UserInterface.VOLUME_STEP` | `5` | A volume's step on its slider, in points of 0 to 100. |
| 4740 | `UserInterface.PAGE_FOOT` | `24` | Room left under the end of every scrolled page: a margin, since nothing floats over the stage's foot (0.7.21; it was 90, the dome's 74 and a margin). |
| 4742 | `UserInterface.PAGE_FOOT_ROOM` | `new javafx.geometry.Insets(0, 0, PAGE_FOOT, 0)` | One bottom margin for every kept scrolling page; the dimensions follow PAGE_FOOT. |
| 4812 | `UserInterface.SCROLLED_CHROME` | `"scrolled.chrome"` | The key in a scroller's properties for the chrome its height is bound to (scrolled()). |
| 5376 | `UserInterface.MONTHS_LEAST` | `52` | The least width of the Building chip's months, "\u00b7 99 mo" at 11 px mono, so a month that changes a digit moves nothing at the strip's right. |
| 5657 | `UserInterface.PANEL_TEXT` | `256` | How wide the construction panel's lines wrap: the panel less its padding. |
| 5816 | `UserInterface.RAIL_WIDTH` | `Palette.RAIL` | The rail's width: an icon over its name, as the mockups draw it (0.7.21; it was 46). |
| 5819 | `UserInterface.RAIL_BUTTON` | `54` | A rail button's height, and the least it may shrink to on a short window. |
| 5820 | `UserInterface.RAIL_BUTTON_MIN` | `40` |  |
| 5823 | `UserInterface.RAIL_ICON` | `20` | How big a rail icon is drawn: its 24-unit grid at 20 pixels. |
| 6294 | `UserInterface.INBOX_WIDTH` | `530` | See noticeRow: sized to the notice bodies, which are hand-wrapped at about 62 characters. |
| 6653 | `UserInterface.TOAST_SECONDS` | `8` | How long a toast stays before it fades, in seconds. |
| 6656 | `UserInterface.TOAST_MAX` | `3` | How many toasts at once. |
| 6659 | `UserInterface.TOAST_WIDTH` | `340` | How wide a toast's text wraps. |
| 6662 | `UserInterface.TOAST_RIGHT` | `Frame.GUTTER + 8, TOAST_FOOT = 16` | The toasts' corner: this far in from the stage's right edge, left of the map's zoom in the gutter (UX2), and this far up from its foot. |
| 6665 | `UserInterface.DISMISSED_SECONDS` | `6` | How long "Dismissed" stays, with its Undo, in seconds. |
| 6668 | `UserInterface.TOAST_LOOK` | `"-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 6;" + "...` | A toast's look: the panels' ground and edge, quiet beside the marks. |
| 6703 | `UserInterface.TOAST_LIFE` | `"cbs.toast.life"` | The property a toast carries its timer under, for the bench that runs it to its end (FrameBench.toastLeaves). |
| 6951 | `UserInterface.SPEED_MIN_WIDTH` | `34` | The least the reading is wide, in pixels: the width it held before UP7, so that at pace it sits where it did. |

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
| 82 | `final LaunchNoteScreen launchNoteScreen` | ...and the popup after it: the promises before the first month (FO2) |
| 83 | `final FeedbackScreen feedbackScreen` | the launch note (LN1): a player's window opens on it while LaunchNote.SHOWN |
| 84 | `final Tour tour` | Send feedback's box (LN1), from the note and the main menu |
| 85 | `final ConstructionScreen constructionScreen` | the tutorial over the window (TOUR1): the offer at a founding, the stops, the menu's Tutorial |
| 201 | `private final boolean launched` | Whether JavaFX made this window at a player's launch (LN1). |
| 215 | `private Stage stage` |  |
| 216 | `VBox rootMenu` |  |
| 219 | `VBox tabRail` | The navigation rail down the window's left edge (0.7.21; it was the panel's right edge); see start(). |
| 221 | `private StackPane stagePane` | The middle of the window, with the construction panel (0.7.24), the inbox's list and the toasts on top of it. |
| 223 | `Frame frame` | The frame (UX2): the map as the stage's ground, the page over it in the panel or the wide sheet, the path line, the zoom (Frame). |
| 225 | `VBox toastStack` | The toasts, stacked at the stage's bottom right (0.7.20); see TOASTS. |
| 227 | `ToastRoom toastRoom` | What gives the toasts' corner up on the page while one shows (TS1); see ToastRoom. |
| 229 | `StackPane windowStack` | The whole window, with a dialog laid over it when one is open (0.7.20). |
| 231 | `private StackPane quitDialog` | The dialog that is up - Quit's, or since 0.7.22 a confirmation (confirm()) - or null. |
| 239 | `private boolean cityOpen` | Whether a city has been founded or loaded this session (0.7.20; anotherCity()). |
| 241 | `javafx.scene.control.ScrollPane menuScroller` | The middle column's scroller. |
| 243 | `VBox constructionPanel` | The construction panel: over the stage's right edge while open, folded to constructionTab otherwise (0.7.24). |
| 245 | `HBox constructionTab` | The slim tab on the stage's right edge the construction panel folds to (0.7.24); made once, its parts kept since UP7 (tabPool). |
| 247 | `VBox cityPanel` | The City overview's content, drawn by SummaryScreen: on no window since UX3 took its drawer out, made by KeptBench until UX4's sidebar takes its rows. |
| 267 | `int receiptSeen` |  |
| 268 | `boolean receiptOpen` |  |
| 280 | `FadeTransition receiptPulse` | The pulse, held so it can be stopped. |
| 435 | `HBox header` | The always-visible strip on the BorderPane's top edge: the header (0.7.21; the date bar until then). |
| 436 | `private Scene scene` |  |
| 446 | `Kept.Pool headerPool` | The chrome kept between redraws (UP2, study UP4): the header's nodes and the rail's, made once and handed back to the code that draws them at every redraw, so a month that lands sets their figures and does not throw t... |
| 447 | `Kept.Pool inboxPool` |  |
| 448 | `Kept.Pool railPool` |  |
| 450 | `Kept.Pool cityPool` | The city panel's nodes (SummaryScreen.refreshCityPanel(); KeptBench's since UX3) and the construction panel's. |
| 451 | `Kept.Pool sitesPool` |  |
| 453 | `Kept.Pool tabPool` | The construction tab's parts (constructionTab), kept since UP7: placeFrame() draws them at every redraw. |
| 511 | `int speedIndex` | 1x (package-private since TOUR1: FirstHourBench starts a clock at another speed) |
| 525 | `boolean clockRunning` |  |
| 526 | `private long lastFrame` |  |
| 533 | `final EnumSet<FirstHour.Step> seenSteps` | The first hour's steps whose page the player opened in this window for this city (TOUR1): Build's screen, Policy's, the Finances tab's Borrow area, however each was reached. |
| 542 | `ClockPace pace` | The clock's arithmetic (UP2): the share of the month run, the months a frame may take, how long a redraw has to wait and the speed achieved. |
| 557 | `private boolean redrawPending` | HOW OFTEN THE SCREEN MAY BE REBUILT WHILE TIME RUNS. |
| 558 | `private javafx.animation.AnimationTimer clock` |  |
| 574 | `private boolean pressHeld` | A PRESS IS NEVER REBUILT AWAY (0.7.40). |
| 576 | `private final java.util.EnumSet<javafx.scene.input.MouseButton> buttonsDown` | The buttons down, each counted from its press to its release, so one let go while another is held still holds. |
| 579 | `private boolean letGo` | Set when a release has been delivered, and spent by the next frame: the first frame after a release. |
| 583 | `private boolean clockHeld` | Whether the button that is down went down on something the clock waits for (HOLDS_CLOCK): no month lands until it comes up. |
| 591 | `private Label dayLabel` | The date line, kept so a day can be repainted without a whole redraw. |
| 594 | `String pausedBecause` | Why the clock stopped itself, shown until it is started again. |
| 597 | `private String pausedOnKey` | The notice that last stopped it, so one condition interrupts once. |
| 1482 | `int rebuiltInPlace` | How many draws rebuilt the screen on show in place - the same screen drawn again with its page emptied, the hold and the settle above (KP7): a menu screen's redraw, a kept screen's new page under one name. |
| 1485 | `private double pageScrollAt` | Where the player has scrolled the page to. |
| 1488 | `private boolean settlingScroll` | True while a rebuild is in flight, so its clamps are not mistaken for a hand. |
| 1491 | `private boolean correcting` | Guards the re-entry when the listener corrects a clamp of its own. |
| 1525 | `String currentScreen` | Which show*Menu drew what is on screen; see clearMenu. |
| 1528 | `private boolean tearingDown` | True while clearMenu empties the page: rootMenu swallows the pointer's exits from what it removes (0.7.50). |
| 1531 | `private Runnable redrawScreen` | How to draw it again after a month passes; see clearMenu. |
| 1545 | `private Runnable resumeTo` | The screen Esc was pressed on, so Continue (Resume until 0.7.21) can go back to it. |
| 1571 | `final java.util.Map<String, Double> innerScrollAt` | Where a scroller inside the CURRENT screen was left, by name. |
| 1581 | `private final java.util.Map<String, Double> panelScrollAt` | The same, for the two side panels - and this one is NEVER emptied. |
| 1960 | `private long lastWheelNanos` | When the last wheel event moved the page; see scrollPageBy. |
| 2073 | `private Label monthFigure` | The month's figure in the clock, kept so it pops when a month lands. |
| 2076 | `Label speedReading` | The speed's reading between its two arrows, kept so a click changes it in place (package-private: KeptBench reads it, UP7). |
| 2079 | `private int clockAt` | The month the clock last showed, so the month's figure pops only when it moves. |
| 2082 | `StackPane inboxHolder` | Where the inbox's envelope is drawn in the header, so a notice read elsewhere can redraw its count. |
| 2717 | `private double[] points` |  |
| 2718 | `private int[] at` |  |
| 2719 | `private javafx.scene.paint.Color colour` |  |
| 2720 | `private javafx.scene.canvas.Canvas canvas` |  |
| 2721 | `private double drawnW` |  |
| 2722 | `private int firstMonth, lastMonth` |  |
| 2724 | `private boolean told` | Whether set() has been told a series yet: the first one always draws. |
| 3193 | `private StackPane titleLayer` | The layer the main menu, the founding screen and the opening policies (FO2) draw on - and, with no city open, Settings, Load and Save (0.7.22): the backdrop, a dimmer, and what the screen puts on it. |
| 3194 | `private javafx.scene.canvas.Canvas backdrop` |  |
| 3195 | `private Region titleDim` |  |
| 3196 | `private StackPane titleContent` |  |
| 3303 | `private Runnable placeMenu` | How the menu's column is placed for the window's height; run again when it changes. |
| 3388 | `private final java.util.Map<Integer, KnownSave> knownSaves` |  |
| 4147 | `private int savesAsked` | How many Saves this session has asked for: tells the last one's landing from an older one's. |
| 4150 | `private java.nio.file.Path savingFile` | Where the last Save goes, for the "Saving..." line. |
| 4153 | `private GameFiles.Result saveLanded` | The last Save's result, or null while it is in the writer. |
| 4156 | `private Label saveOutcome, saveDetail, saveAdvice` | The result page's three lines, set in place when the Save lands. |
| 4255 | `GamePrefs prefs` | How the player likes the window. |
| 4258 | `Sound sound` | The game's sound (SND1): JavaFX's in a player's game, silent in every harness, bench and probe; SoundBench swaps in a recording one. |
| 5343 | `boolean benchNarrow` | The form a window with no frame draws its pages in (KeptBench). |
| 6188 | `private boolean railJump` | Set for exactly one clearMenu, by goHome(). |
| 6297 | `String inboxExpanded` | Which letter's body is unfolded on Alerts' Letters tab, by key. |
| 6673 | `private final java.util.Set<String> toasted` | The notices already toasted, as key@raised. |
| 6675 | `private final java.util.Set<javafx.animation.Animation> toastLifetimes` | Every toast's running or hover-held lifetime, including one already removed by the stack's cap or filter. |
| 6954 | `private double speedWidth` | The reading's one width, measured on its first draw. |
| 7008 | `private javafx.scene.Node chartFull` | The chart's pane while it has the window, its clock line, and what closes it; null otherwise. |
| 7009 | `private Label chartFullClock` |  |
| 7010 | `private java.util.function.Consumer<Boolean> chartFullLeave` |  |
| 7013 | `private String chartFullOwner` | The screen that laid the pane (a clearMenu() name): its own redraws keep it, any other screen closes it (0.7.61: City History's chart, the land office's map). |
| 7016 | `private MapView panKeys` | The map W, A, S and D pan while it is over the window (0.7.135, batch E9): MapView's expand() sets it, its collapse() clears it. |
| 7076 | `private double chartFullTop` | The overlay's top margin while it lies under the header (MS1): the header's height, 0 when it covers the window. |
| 7079 | `private javafx.beans.value.ChangeListener<Number> chartFullHeaderHeight` | ...and the listener holding it there, or null. |
| 7247 | `private ReplayMode replayMode` | The replay (the list of recordings, the copy on show, the time bar); null until first asked for (replayMode()). |
| 7250 | `private InputRecorder inputRecorder` | The input log's recorder (TR1); null until start() has made the scene. |
| 7253 | `private boolean cinematic` | Whether cinematic mode is on: the header, the rail, the construction panel and its tab, the toasts, the inbox's list, the time bar and the mouse cursor hidden. |
| 7256 | `private javafx.scene.Node cinematicLifted` | The expanded map's pane while cinematic mode holds it at the window's top (it lay under the header), to put back under the header when cinematic mode ends. |
| 7259 | `private boolean cinematicKeepsChrome` | Whether cinematic mode that is on keeps the header and the rail (TR2: Follow's clicks land where the player's layout put them). |
| 7308 | `private Reenactor reenactor` | Follow's re-enactor, made on first use (TR2). |
| 7367 | `private boolean replayMonth` | Set while a replay's other month of the city on show is put on (replayAnotherMonth()). |
| 7568 | `private GamePrefs playerPrefs` | The player's own prefs while a replay's copy is on screen holding prefs of its own (replayHoldPrefs); null when none is. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 53 | 7648 | **type** `public class UserInterface extends Application` | The window: the stage and its theme, the header - the clock and the speed, the money block, five headline tiles, the rating and the inbox - the rail down the left, the alert row (UX3; AlertRow) and the construction pa... |

### THE SCREENS, one class each since 2026-09-18, in the order the rail (lines 57-86)

### WHERE THE SCREENS WENT. Each line is a run of this file's banner (lines 87-248)

| line | len | member | says |
|---:|---:|---|---|
| 182 | 3 | `public UserInterface()` | JavaFX needs the no-arg one; a harness needs one bound to a city. |
| 186 | 3 | `public UserInterface(Game game)` |  |
| 191 | 5 | `UserInterface(Game game, boolean launched)` | A window on this city, made as a player's launch makes it if launched: LaunchNoteBench's, to see the note on a scratch city (LN1). |
| 204 | 1 | `boolean launched()` | Whether this window is a player's launch (TOUR1): the founding screen's quick start opens its Random spot only in one, so no bench waits on a globe measure it did not ask for. |
| 211 | 3 | `void offerTour()` | The tutorial offered (TOUR1), as the opening policies close on a city just founded: only in a player's window (launched()) and only while FirstHour.OFFERED, never in a replay. |

### THE RECEIPT INDICATOR (lines 249-281)

### THE THEME (lines 282-464)

| line | len | member | says |
|---:|---:|---|---|
| 318 | 115 | `void applyTheme(Scene target)` |  |
| 456 | 8 | `void forgetChrome()` | Every kept node of the chrome let go: the next draw of the header, the envelope and the rail makes them all new. |

### THE CLOCK (lines 465-1229)

| line | len | member | says |
|---:|---:|---|---|
| 521 | 3 | `boolean countsUp()` | Whether a figure counts up to a month that lands now: the clock is paused (a month stepped by hand still counts), or runs no faster than COUNT_UP_TOP. |
| 600 | 608 | `public void start(Stage primaryStage)` |  |
| 1214 | 3 | `void opening(boolean noteOn)` | The window's first screen: the launch note when the switch is on and a player's launch made this window (LaunchNote.shows), else the main menu (LN1). |
| 1226 | 3 | `void clearMenu(String screen, Runnable again)` | Clears the menu area and refreshes the construction panel, for a screen that is built afresh at every draw: since KP7 only the menu's own screens (isGameMenu(): the main menu, Save, Load, Settings, Credits, the foundi... |

### A KEPT SCREEN (study UP4, 0.8.26; docs/studies/spec-screens-in-place.md). (lines 1230-1492)

| line | len | member | says |
|---:|---:|---|---|
| 1252 | 27 | `void keepMenu(String screen, Runnable again, Kept.Pool pool, Runnable page)` | Draws a kept screen: its page code run as a Kept draw from the screen's pool - over last time's nodes when the same screen is redrawn, afresh on arrival (the rail's own tab, pressed, arrives afresh: it goes to the top). |
| 1281 | 6 | `void setPage(javafx.scene.Node...nodes)` | The page's top nodes put in the menu column: left alone when they are already the ones there (a kept redraw). |
| 1293 | 183 | `private void clearMenu(String screen, Runnable again, boolean keepPage)` | clearMenu, and for a kept screen's redraw (keepPage, the same screen again) everything but the page: the chrome is refreshed and the screen's bookkeeping kept, but nothing is emptied, held or settled, since the page i... |

### A WHEEL NOTCH IS WORTH THE SAME EVERY TIME (lines 1493-1961)

| line | len | member | says |
|---:|---:|---|---|
| 1539 | 1 | `void redraw()` | Draw the screen that is showing, again, in place - the same call the clock makes after a month. |
| 1542 | 1 | `Runnable screenAgain()` | How the screen on show is drawn again (clearMenu's `again`): what the tour puts back when it ends (TOUR1), as Continue puts back the screen Esc was pressed on. |
| 1556 | 3 | `static boolean isGameMenu(String screen)` | The screens that are ABOUT the game rather than in it. |
| 1584 | 3 | `private javafx.scene.control.ScrollPane keptScroller(String key, javafx.scene.Node content)` | A scroller inside a screen, which remembers where it was while you stay. |
| 1601 | 3 | `private javafx.scene.control.ScrollPane keptScrollerFromBottom(String key, javafx.scene.Node content)` | The same, remembering the distance from the BOTTOM rather than the fraction - for a page whose top half changes height under the player. |
| 1606 | 4 | `javafx.scene.control.ScrollPane keptPanelScroller(String key, javafx.scene.Node content)` | A scroller in one of the side panels, which always remembers. |
| 1618 | 9 | `private javafx.scene.control.ScrollPane remembering(java.util.Map<String, Double> where, String key, javafx.scene.Node content,...` | A ScrollPane that files its own position under a name and comes back to it. |
| 1633 | 4 | `javafx.scene.control.ScrollPane keptScroller(java.util.Map<String, Double> where, String key, javafx.scene.Node content)` | A scroller in a panel that is drawn kept (UP2): the one the last draw made, given its content - which is the same node when its box is kept too, so it keeps its position by itself - and the position of the map put on ... |
| 1642 | 11 | `javafx.scene.control.ScrollPane keptScroller(java.util.Map<String, Double> where, String key, javafx.scene.Node content, boolea...` | ...and, with `fromBottom`, the kept form of keptScrollerFromBottom(): City History's page (KP1), whose position is the distance from the bottom, put on a scroller that is new only. |
| 1655 | 23 | `private void remember(javafx.scene.control.ScrollPane scroller, java.util.Map<String, Double> where, String key, boolean fromBo...` | The position under a name: written as the scroller moves, and put back on a new one. |
| 1680 | 6 | `private static double scrollSpan(javafx.scene.control.ScrollPane scroller)` | How far a scroller's content can travel, in pixels, as laid out right now. |
| 1716 | 3 | `private static void restoreScroll(javafx.scene.control.ScrollPane scroller, double to)` | Put it back, and put it back BEFORE anything is painted. |
| 1725 | 113 | `private static void restoreScroll(javafx.scene.control.ScrollPane scroller, java.util.function.DoubleSupplier target)` | The same, with the position asked for afresh at each of the three attempts - so a caller keeping pixels rather than a fraction can turn them into a fraction of the height the page actually has by then. |
| 1864 | 35 | `private double pageSpan(javafx.scene.Node page)` | How far the page can travel: what the content WANTS to be, less the viewport. |
| 1909 | 14 | `private void wheelToPage(javafx.scene.input.ScrollEvent wheel)` | A wheel turn nothing else wanted, spent on the page. |
| 1944 | 11 | `private void scrollPageBy(double deltaY, double span)` | Move the page by one wheel event's worth, with a floor under the FIRST event of a gesture and the rest taken as they come. |

### THE HEADER (0.7.21) (lines 1962-2507)

| line | len | member | says |
|---:|---:|---|---|
| 2091 | 10 | `static VBox constructionPanelBox()` | The construction panel's box, empty and styled. |
| 2111 | 8 | `static VBox cityPanelBox()` | The city panel's box, empty and styled. |
| 2121 | 10 | `static HBox headerBox()` | The header's box, empty and styled: start() puts it across the window's top and KeptBench in a scene of its own. |
| 2133 | 11 | `static VBox railBox()` | The rail's box, empty and styled: start() puts it at the window's left and KeptBench in a scene of its own. |
| 2150 | 10 | `static void dropFocusIn(javafx.scene.Node container)` | A node of the chrome that had the focus loses it, as it did when the chrome was rebuilt under it: a play button, a speed arrow or a tile clicked keeps no focus ring now that its node survives the redraw, and the keys ... |
| 2167 | 4 | `void refreshHeader()` | The header, drawn kept (UP2): the clock, the money block, the five tiles, the rating and the inbox. |
| 2172 | 20 | `private void drawHeader()` |  |
| 2197 | 5 | `private String realGdpLine()` | The GDP tile's line in real 2015 US$ (D29, WN6), where the city has the world market and so nations to compare with. |
| 2214 | 19 | **type** `record Headline(String label, String area, String value, String valueTone, String[] change, String changeTo...` | One tile, as the header draws it. |
| 2218 | 4 | `Headline(String label, String area, String value, String valueTone, String[] change, String changeTone, String tip, String more...` _(in UserInterface.Headline)_ |  |
| 2224 | 3 | `Headline footed(String colour)` _(in UserInterface.Headline)_ | The same tile with the foot an alert gives it. |
| 2229 | 3 | `Headline shortened(String words)` _(in UserInterface.Headline)_ | The same tile with its figure's shorter wording. |
| 2239 | 1 | `private static String[] words(String...longestFirst)` | A change line, longest wording first: the tile shows the longest that fits its width (HeadlineTile), so a line is shortened and never cut (0.7.24). |
| 2251 | 3 | `public static double[] sparkSeries(HistorySave h, String key)` | The series a header tile's sparkline draws (UP2): the last SPARK_MONTHS months of the line City History draws for the tile's key, and no more of the history than that. |
| 2262 | 3 | `static String firstRateFigure(boolean based, int months, boolean narrow)` | The INFLATION tile's figure before the first rate: FIRST_RATE (FIRST_RATE_NARROW where asked) and the months, with a ~ while the basket is not yet fixed (a month with no shopping does not count). |
| 2279 | 189 | `private List<Headline> headlines()` | The five, in the mockups' order: people, output, prices, work, the price of money - TREASURY is its own block since 0.7.24 (moneyBlock()). |
| 2481 | 26 | `private String treasuryWhy(double income, double moved)` | The money block's (i) - the TREASURY tile's until 0.7.24: the three figures, EARNED, SURPLUS and BANKED (0.7.31's names, the same on the Government tab), and why they differ. |

### THE MONEY BLOCK (0.7.24) (lines 2508-3030)

| line | len | member | says |
|---:|---:|---|---|
| 2536 | 65 | `private Region moneyBlock()` | The cash at its own size, what the month EARNED under it (not how far the month moved the cash: see above), and a door to Finances. |
| 2613 | 36 | `private String moneyWhy(DebtManager market, ForeignAccounts fx)` | The rate tile's (i): the price of money three ways (0.7.4) - Jerus: "the bank rate, the central bank rate, both should be shown, as well as the rate you borrow in" - and the currency both ways, against its parity. |
| 2658 | 21 | `private Region headlineTile(Headline t)` | One tile (0.7.24, the mockups' shape): its label in its area's colour and a small sparkline on the top row, the figure under them, and the change line across the tile's whole width - in the longest of its wordings tha... |
| 2681 | 8 | `private void openHeadline(Headline t)` | What a tile's click opens: GDP its own page, Sectors' The economy (UX20; it was Government's Output) - which has its door to the line in City History - and the others their line in City History. |
| 2702 | 4 | `private void openHistory(String[] keys)` | Opens City History with these lines picked: the tiles' click. |
| 2716 | 121 | **type** `static final class Sparkline extends Region` | A tile's sparkline: the last SPARK_MONTHS of its series, a month a point, the months recorded as nothing (NaN) left out; a faint fill under the line and a dot on the latest month, in its area's colour. |
| 2727 | 7 | `Sparkline()` _(in UserInterface.Sparkline)_ | A sparkline with no series yet, told its figures by set() (the header's tiles keep theirs, UP2). |
| 2735 | 4 | `Sparkline(double[] series, List<Integer> months, String colour)` _(in UserInterface.Sparkline)_ |  |
| 2745 | 31 | `void set(double[] series, List<Integer> months, String colour)` _(in UserInterface.Sparkline)_ | The line told its figures: the points, the months they sit at and the colour. |
| 2777 | 5 | `protected void layoutChildren()` _(in UserInterface.Sparkline)_ |  |
| 2783 | 53 | `private void paint(double w, double h)` _(in UserInterface.Sparkline)_ |  |
| 2844 | 100 | `private HBox clockBlock(boolean inCity)` | The clock, docked at the header's left (0.7.21): the play button, the date, the month's figure and the speed - and why the clock stopped itself, when it did. |
| 2946 | 16 | `private Label speedArrow(String glyph, int step)` | One of the speed's two arrows: a rung down or up the ladder, the reading changed in place. |
| 2964 | 36 | `private HBox ratingAndInbox(boolean inCity)` | The credit rating's chip and the inbox's envelope, at the header's right ("Needs you" stood by them from 0.7.24 until the alert row, UX3). |
| 3005 | 16 | `private Label menuButton()` | The strip's Menu (UX2; the rail's foot from 0.7.21, where it replaced the gear): the game menu, lit while it is open. |
| 3023 | 7 | `static String ratingColour(String rating)` | A rating's verdict: investment grade is good, BB and B a watch, below that bad. |

### THE INFLATION TILE'S WORDS (0.7.45), pure for the probe (lines 3031-3161)

| line | len | member | says |
|---:|---:|---|---|
| 3039 | 10 | `static String[] anchorLine(Game g)` | The INFLATION tile's line, longest first: what people expect inflation to be and how far they believe the bank - "expect 2.2% · trust 82%", "exp 2.2% · 82%", "exp 2.2%" - and before the basket is based, when everyone ... |
| 3051 | 7 | `private static String[] yearly(boolean rate, String[] line)` | "a year" ahead of the longest wording where the rate is a year's (UX23): said in the line, which gives way when the strip is tight, not in the figure, which never does. |
| 3060 | 4 | `static String anchorTone(Game g)` | ...its tone: NEEDS YOU's PRICES row - plain at rest, amber in a month trust fell, red when it fell under half. |
| 3066 | 17 | `static String inflationTip(Game g, String off)` | ...its tooltip: the year's rate, how far off the target (`off`, the old line, or null with no rate yet), what people expect and why, and the level. |
| 3085 | 27 | `static String inflationMore(Game g)` | ...and its (i): the figure's colours, the trust paragraph, and before the first rate when it comes. |
| 3114 | 8 | `static String ordinal(int n)` | "sixtieth", "twenty-fourth": a month's share of the way, as the (i) says it. |
| 3138 | 6 | `static String inflationColour(double inflation, double target)` | Good near the player's target, amber off it, red once prices run past it or collapse. |
| 3146 | 5 | `private static String rateColour(ForeignAccounts fx)` | Secondary grey near parity, amber past ForeignAccounts.PARITY_WATCH either side, red past PARITY_FAR (0.7.35: the one parity rule; a pinned rate is grey). |

### THE MAIN MENU (0.7.21) (lines 3162-3775)

| line | len | member | says |
|---:|---:|---|---|
| 3213 | 40 | `private void showTitleLayer(boolean show, boolean dim, boolean keep)` | The title layer shown or taken away, and emptied for the screen about to draw on it. |
| 3255 | 1 | `StackPane titleContent()` | Where the main menu and the founding screen put what they draw, and menuPage() its panel (0.7.22). |
| 3268 | 10 | `private static boolean coldMenu(String screen)` | The menu's own screens, which draw over the backdrop while no city is open. |
| 3280 | 21 | `VBox menuPage()` | Where one of those screens draws: the middle column in a city; a panel over the backdrop, centred and scrolling if it must, when none is open. |
| 3313 | 72 | `static void drawBackdrop(javafx.scene.canvas.GraphicsContext g, double w, double h)` | The backdrop: the city's line rising behind a skyline of flat blocks, a few of their windows lit in the four area colours. |
| 3387 | 1 | **type** `private record KnownSave(long modified, long size, SaveHeader header)` | A save's header, kept while its file is unchanged, so the menu can read eleven slots without parsing eleven files every time it opens. |
| 3391 | 15 | `SaveHeader headerOf(int slot)` | A slot's header, read again only when its file has changed; null for an empty or unreadable slot. |
| 3408 | 7 | `private static String savedWhen(long savedAt)` | "saved 20:38" today, "saved 29 Sep 20:38" this year, with the year before that. |
| 3416 | 190 | `void showMainMenu()` |  |
| 3641 | 5 | `static void tightenMenu(VBox column, Label line, double gaps, double faces)` | The menu's column at two shares of closed, each from 0 (the mockups') to 1 (the least): its gaps and the strapline's foot, then its buttons' height over their faces (SCW1, MFT1). |
| 3651 | 27 | `private Button menuButton(String text, String under, boolean primary)` | One of the menu's buttons: a word, and under the primary one what it goes back to. |
| 3690 | 47 | `private VBox yourCities(double wide)` | YOUR CITIES: the slots saved last, newest first, as cards - the city's name, its slot, its people and its month, and when it was saved. |
| 3742 | 33 | `private VBox cityCard(int slot, SaveHeader header)` | One saved city: its name and slot, its people and month, when it was saved; a click loads it. |

### THE SAVE SYSTEM (lines 3776-4076)

| line | len | member | says |
|---:|---:|---|---|
| 3792 | 34 | `private String slotSummary(int slot)` | One line describing what is in a slot, or that it is empty. |
| 3827 | 13 | `private String slotTitle(int slot)` |  |
| 3842 | 30 | `private VBox slotRow(int slot, java.util.function.IntConsumer onPick, boolean disableEmpty)` | A slot row: the label on the button, the city underneath it. |
| 3873 | 25 | `void showSavingMenu()` |  |
| 3905 | 41 | `private void showSaveSlotConfirm(int slot)` | Confirms one slot, and takes the optional name. |
| 3947 | 22 | `private void showLoadMenu()` |  |
| 3970 | 29 | `private void loadSlot(int slot)` |  |
| 4007 | 13 | `void openCity()` | Where a city opens. |
| 4032 | 44 | `private void anotherCity()` | Another city has just replaced the one on screen - founded, or loaded (0.7.20): its toasts and its purchases are not this one's. |

### WHAT THE WINDOW MAY KEEP OF A CITY (NGR1, 2026-11-30) (lines 4077-4131)

| line | len | member | says |
|---:|---:|---|---|
| 4098 | 24 | `private void leaveTheLastCity()` | The player has opened another city - a founding, or a load that went through: nothing half made of the last one is this one's. |
| 4124 | 7 | `void foundCity(Founding choices)` | The founding screen's last step: found the city as chosen, and offer its opening policies (FO2), whose Start or Skip opens it. |

### THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) (lines 4132-4276)

| line | len | member | says |
|---:|---:|---|---|
| 4158 | 8 | `private void saveInBackground(int slot, String slotName)` |  |
| 4168 | 9 | `private void saveLanded(int ticket, GameFiles.Result result)` | The writer's report, on the FX thread: an older Save's is ignored; the page, if it is showing, is filled in place. |
| 4178 | 26 | `private void showSaveResult()` |  |
| 4206 | 47 | `private void fillSaveResult()` | Sets the three lines from saveLanded (null while the Save is in the writer); every value is set on both sides. |
| 4267 | 9 | `private void toggleFullScreen()` | In and out of full screen, and remembered. |

### QUIT ASKS FIRST (0.7.20) (lines 4277-4334)

| line | len | member | says |
|---:|---:|---|---|
| 4293 | 34 | `private void showQuitDialog()` |  |
| 4329 | 5 | `private void closeQuitDialog()` | Close the dialog that is up, Quit's or a confirmation: Cancel, or Esc. |

### A CONFIRMATION, WITH THE MONEY IN IT (0.7.22) (lines 4335-4404)

| line | len | member | says |
|---:|---:|---|---|
| 4347 | 57 | `void confirm(String ask, String why, java.util.List<String[]> lines, String yesText, Runnable yes)` |  |

### EVERY TOOLTIP, DRESSED ONCE (0.7.20) (lines 4405-4447)

| line | len | member | says |
|---:|---:|---|---|
| 4427 | 13 | `private void dressTooltips()` |  |
| 4442 | 5 | `static void hideTooltips()` | Every tooltip showing, put away - so one is not left hanging over the menu Esc opens. |

### SETTINGS. (lines 4448-4550)

| line | len | member | says |
|---:|---:|---|---|
| 4456 | 94 | `void showSettingsMenu()` |  |

### the Credits page (CR1, 2026-11-09) (lines 4551-4689)

| line | len | member | says |
|---:|---:|---|---|
| 4560 | 37 | `private void showCreditsMenu()` | The Credits page: the data's, fonts', icons' and libraries' notices and licences in full, each as Credits reads it from the jar (the game is sold, and those licences ask that the credit reach the player). |
| 4614 | 35 | `private VBox volumeRow(String label, int value, String what, java.util.function.IntConsumer set)` | A volume (SND1): its name, a slider from 0 to 100 in VOLUME_STEPs and the figure, what it is under them. |
| 4651 | 4 | `private void keepVolume()` | A volume let go: kept on disk, and a click at the new level. |
| 4660 | 29 | `private VBox toggleRow(String label, boolean on, String what, Runnable flip)` | A setting: what it is, what it does, and a switch that says which way it is set without having to read the word next to it. |

### THE MAIN SCREEN IS GONE, AND THAT IS THE POINT. (lines 4690-4712)

### ECONOMY IS GONE, AND IT SPLIT IN TWO. (lines 4713-4729)

### THE SCROLLER (lines 4730-4813)

| line | len | member | says |
|---:|---:|---|---|
| 4745 | 3 | `javafx.scene.control.ScrollPane scrolled(VBox column)` | A left-aligned column inside a scroll pane, which these screens all want. |
| 4756 | 3 | `javafx.scene.control.ScrollPane scrolled(VBox column, double chrome)` | this scroller - a title alone is about 150; a title with a vitals bar and two strips pinned over it is a good deal more, and getting it wrong is a scrollbar that appears when there is nothing to scroll. |
| 4765 | 45 | `javafx.scene.control.ScrollPane scrolled(VBox column, double chrome, boolean fromBottom)` | The same, with the position kept from the bottom of the page instead of as a fraction (fromBottom) - for a page that grows and shrinks ABOVE the controls the player is using; see keptScrollerFromBottom. |

### WHAT THE HARNESS READS. BuildMenuCheck sits in the model package and (lines 4814-4837)

| line | len | member | says |
|---:|---:|---|---|
| 4822 | 1 | `public List<String> whatItDoes(BuildingsTemplate t)` |  |
| 4823 | 1 | `public List<String> whatCareItGives(BuildingsTemplate t)` |  |
| 4824 | 1 | `public String jobLabel(JobType job)` |  |
| 4827 | 6 | `public List<String> buildPages()` | Build's pages as the window names them: where it opens (BuildScreen.BUILD_HOME), then the strip's categories in order. |
| 4835 | 1 | `public String buildOpensOn()` | The page Build opens on in this window now: the Overview, until the player opens a category (0.7.24). |

### SIMULATE MULTIPLE MONTHS (lines 4838-5270)

| line | len | member | says |
|---:|---:|---|---|
| 4846 | 54 | `private void showSimulateMonthsMenu()` |  |
| 4912 | 225 | `private void showSimulateResultMenu(int requested, int completed)` | What happened while the player was not watching. |
| 5139 | 10 | `private void addSkipLine(VBox section, String label, double start, double end, double change, boolean isMoney)` | "Population  192 -> 664  (+472)", coloured by direction. |
| 5158 | 22 | `private void addChangeLine(VBox section, String label, double change, boolean isMoney, boolean higherIsBetter)` | A signed change, coloured by whether it is good news. |
| 5182 | 3 | `void showSectorReport(String title, VBox column, Runnable back)` | Shared scaffolding for the sector report screens - of which none is left: Household money, the last, became a page of its own in 0.7.27, and nothing calls this now. |
| 5192 | 77 | `void showSectorReport(String title, VBox column, Runnable back, Button extra)` | somewhere else - e.g. the industrial report linking to its financial statements. |

### THE FRAME FOLDS AWAY (0.7.24) (lines 5271-5421)

| line | len | member | says |
|---:|---:|---|---|
| 5299 | 3 | `public void openBorrowTicket()` | The borrow ticket opened over the map (UX15; BorrowTicket): the one method a console's Borrow calls, and Finances' "Quick borrow". |
| 5304 | 4 | `public void openBorrowFor(ham.citybuildersim.Borrowing.Ask ask)` | Finances' Borrow, At home, opened on a whole ask taken (UX16): Build's funding page's "More ways to borrow", the gap filled in as a bond's sale that raises it. |
| 5313 | 8 | `void toastsOver(double tall)` | The toasts stand over what lies at the stage's foot, `tall` pixels of it: the borrow ticket while it is out, the bottom console where it reaches their corner (UXE1); nothing for none. |
| 5323 | 3 | `double toastsLifted()` | How far over the stage's foot the toasts stand lifted (BorrowBench, ToastRoom). |
| 5328 | 10 | `private void placeFrame()` | The construction panel and its tab, shown as the player left them - and none of it on the menus - and the frame. |
| 5340 | 1 | `boolean narrowNow()` | Whether the page on show is drawn in its narrow form, in the panel beside the map (UX10; Frame.inPanel()); a window with no frame, a bench's, draws the form its bench asks for. |
| 5353 | 6 | `static HBox constructionTabBox()` | The building chip, empty: the construction panel's door in the strip (UX2; the panel's fold on the stage's right edge, 44 wide, until then), its parts in a row (refreshConstructionTab()). |
| 5370 | 4 | `void refreshConstructionTab(boolean inCity, boolean open)` | The tab the construction panel folds to, drawn kept (UP7; tabPool): a crane, how many sites, and the words down it. |
| 5378 | 43 | `private void drawConstructionTab(boolean inCity, boolean open)` |  |

### CONSTRUCTION PANEL (lines 5422-5793)

| line | len | member | says |
|---:|---:|---|---|
| 5447 | 4 | `void refreshConstructionPanel()` | The construction panel, drawn kept (UP2): the nodes the last draw made, with this month's sites set on them (sitesPool). |
| 5452 | 7 | `private void drawConstructionPanel()` |  |
| 5460 | 21 | `private HBox constructionHead()` |  |
| 5483 | 67 | `private void constructionBody(List<javafx.scene.Node> into, BuildingManager buildingManager)` | ...and what is under the head: the output, the sites or the idle line, the logs. |
| 5551 | 37 | `private void constructionSites(List<javafx.scene.Node> into, BuildingManager buildingManager, List<BuildingsStacks> sites, int ...` |  |
| 5590 | 55 | `private VBox siteRow(BuildingsStacks site, BuildingManager.Plan pacePlan)` | One site's row: its name, its bar, and its months. |
| 5647 | 8 | `static Region areaSwatch(String colour, double size)` | A small square in an area's colour, before a heading (0.7.21): the pages' titles' swatch, smaller. |
| 5669 | 11 | `private void addDemolitionLog(List<javafx.scene.Node> into)` | What the city has lost lately, under what it is building. |
| 5681 | 48 | `private javafx.scene.Node demolishedLog(List<javafx.scene.Node> into, java.util.List<DemolitionLog.Entry> lost)` |  |
| 5742 | 13 | `private void addBuildLog(List<javafx.scene.Node> into)` | What the city has GAINED lately, above what it has lost. |
| 5756 | 36 | `private javafx.scene.Node builtLog(List<javafx.scene.Node> into, java.util.List<BuildLog.Entry> built)` |  |

### THE RAIL (lines 5794-6076)

| line | len | member | says |
|---:|---:|---|---|
| 5835 | 1 | **type** `private record Tab(String key, String svg, String label, String name, Runnable go)` | One destination. |
| 5842 | 14 | `static String areaOf(String key)` | Which of the four areas a rail key is in (0.7.21): building and land, people and services, business and trade, money and policy. |
| 5863 | 16 | `Label pageTitle(String text)` | A page's title, with its area's swatch before it (0.7.21): a small square in the colour of the rail tab that owns the screen showing, as the mockups set the title. |
| 5910 | 56 | `private Tab[] tabs()` | The rail, in the order a city is actually run. |
| 5977 | 60 | `String tabFor(String screen)` | Which tab owns the screen that is showing. |
| 6043 | 7 | `void refreshTabRail()` | The rail, drawn kept (UP2): the twelve destinations, the gap, the minimap and Menu. |
| 6051 | 14 | `private void drawTabRail()` |  |
| 6072 | 4 | `void openMapOn(MiniMapFrame.Box frame)` | The minimap's click (0.7.134): the land office, as its rail button opens it, and its map over the window on the minimap's frame - the city's built-up ground (MiniMapFrame.frame(); none yet, as Expand opens it). |

### THE RAIL GOES TO THE TOP OF ITS SECTION, NOT TO WHERE YOU LEFT OFF (lines 6077-6269)

| line | len | member | says |
|---:|---:|---|---|
| 6125 | 5 | `private void goHome(Tab tab)` | Press a tab: forget where you were inside it - Build's category apart, since 0.7.20 - and land at the top. |
| 6152 | 27 | `private void resetSection(String key)` | A section's own idea of where you were, forgotten. |
| 6205 | 64 | `private VBox railButton(String svg, String label, String name, String area, boolean active, Runnable go)` | One button on the rail: its icon over its name (0.7.21). |

### THE INBOX (lines 6270-6315)

| line | len | member | says |
|---:|---:|---|---|
| 6303 | 12 | `void refreshInbox()` | The envelope and the toasts. |

### the envelope (lines 6316-6562)

| line | len | member | says |
|---:|---:|---|---|
| 6323 | 5 | `void refreshInboxButton()` |  |
| 6329 | 54 | `private void drawInboxButton()` |  |
| 6397 | 68 | `VBox noticeRow(Notice notice)` | One notice: its title, and its body when it is unfolded. |
| 6466 | 21 | `String dealLabel(String key)` |  |
| 6497 | 54 | `void deal(Notice notice)` | Take the player to the control that answers it. |
| 6553 | 9 | `void openLandmass(int island)` | The card that would link a landmass: its bridge's or its port's, or the land office where the shore must be bought first. |

### AN ALERT DISMISSED (UX3) (lines 6563-6616)

| line | len | member | says |
|---:|---:|---|---|
| 6572 | 1 | `AlertRow alertRow()` | The alert row. |
| 6575 | 7 | `void dismissAlert(Alerts.Kind kind)` | Puts an alert away until it worsens a step or for a year (Alerts.dismiss()), with the toast that takes it back. |
| 6584 | 5 | `void undismissAlert(Alerts.Kind kind)` | ...and back on the row. |
| 6591 | 25 | `private void toastDismissed(Alerts.Alert a)` | "Dismissed · Streets jammed · Undo", and when it is back. |

### TOASTS (0.7.20) (lines 6617-6744)

| line | len | member | says |
|---:|---:|---|---|
| 6678 | 1 | `int toastLifeCount()` |  |
| 6681 | 4 | `private void stopToastLives()` | The owning window or city is gone: no toast can finish against its old stack. |
| 6687 | 14 | `private void refreshToasts()` | New urgent letters become toasts (an alert's notices are its mark's, UX3); read or settled ones leave the stack. |
| 6706 | 17 | `Label toast(Notice notice)` | One letter's toast: its title, a timer, and a door to the inbox. |
| 6725 | 19 | `private javafx.animation.Animation toastLives(Region toast, double seconds)` | A toast's life started: it stays, fades and leaves the stack; held while the pointer is on it, so it cannot fade under a click. |

### TIME, AND WHAT THE MONTH IS WORTH (lines 6745-6988)

| line | len | member | says |
|---:|---:|---|---|
| 6775 | 55 | `private void startClock()` | Starts the frame loop. |
| 6837 | 10 | `void hearTheMonth()` | The month on show, told to the sound (SND1) as the frame lays it (placeFrame()): an alert red that was not, or a milestone, the People page's own (PeopleScreen.milestone()). |
| 6849 | 4 | `private void drawPaced()` | The clock's redraw of the open screen: begun for the pace, which takes its cost when the layout pass after it is done. |
| 6863 | 16 | `private void holdPresses()` | A PRESS IS NEVER REBUILT AWAY (0.7.40; see the clock's fields): a press anywhere in the window holds the clock's redraw, and the release lets it go once the release - and the click the scene makes of it - has been del... |
| 6881 | 4 | `private void letAllGo()` | No button is down after all: a move without one, or the window gone from under the pointer. |
| 6887 | 6 | `private static boolean holdsClock(Object target)` | Whether what is pressed, or what it stands on, is something the clock waits for (HOLDS_CLOCK). |
| 6895 | 6 | `private void setPressHeld(boolean held)` | Holds the redraw, or lets it go - and says so on the scene, for TimeChart. |
| 6908 | 4 | `void redrawSoon()` | The open screen redrawn on the next frame no button is held on (0.7.40): for a change made as a press takes the focus - Finances' ask, set as its box is left - which a redraw at once would take from under the release. |
| 6914 | 4 | `static boolean pressHeld(javafx.scene.Node node)` | Whether a mouse button is down in the scene a node is in (0.7.40): what a redraw on a timer waits for. |
| 6926 | 6 | `private void paintDay()` | The day, repainted in place. |
| 6940 | 3 | `private String speedReached()` | The speed's reading between the arrows (UP2, UP7): the speed reached, alone and in amber, in place of the rung, when the months landed over the last two seconds add up to more than a tenth under the rung ("39×" for a ... |
| 6945 | 4 | `private static String speedStyle(boolean amber)` | The reading's style: the figures' face at 11 px, in the header's heading colour at pace and in amber (WARN) when the city is short of the rung. |
| 6965 | 10 | `double speedWidth()` | The reading's width, for ever (UP7): the widest text it can show - every rung's words and every speed ClockPace can say it reached under the top rung - measured once in the label's own font (the figures' face, 11 px),... |
| 6980 | 8 | `void paintSpeed()` | The reading, repainted in place and only where it changes (the words, the colour): no rebuild, and no layout for a figure that is the same. |

### THE CHART OVER THE WHOLE WINDOW (0.7.23) (lines 6989-7199)

| line | len | member | says |
|---:|---:|---|---|
| 7019 | 4 | `void panKeysTo(MapView map)` | ...set, or cleared with null: the map that had them lets go of any key held, whose key-up it would no longer hear (REV-UX2). |
| 7025 | 3 | `private MapView landMap()` | The land office's map with its own head on the ground (the map over the window until UX2), or null: what a replay moves and Follow opens and closes. |
| 7030 | 3 | `private MapView groundMap()` | The plain ground where it is in front of the page or beside the panel, or null: where a click opens a building's card (UX5). |
| 7040 | 3 | `void showChartFullScreen(Region pane, Label clockLine, java.util.function.Consumer<Boolean> leave)` | Lays the chart's pane over the whole window. |
| 7052 | 22 | `void showChartFullScreen(Region pane, Label clockLine, java.util.function.Consumer<Boolean> leave, boolean underHeader)` | ...or, with `underHeader` (MS1, the expanded map's: Jerus, 2026-10-26, "i should be able to see the top part of the screen aka population, gdp, treasury, rate, exchange rate inflation all that i already see"), laid ov... |
| 7082 | 3 | `private double headerHeight()` | The header's height as laid out, never under its own minimum (it has not been laid out before its first pulse). |
| 7087 | 1 | `double chartFullTop()` | How far down the window the overlay starts: the header's height while it lies under it (MapView.fitPane() sizes the canvas to the room under), 0 over the whole window. |
| 7090 | 9 | `private void letGoOfHeader()` | The header's listener removed and the overlay's margin back to none: the pane may be laid again, over all of the window or under it. |
| 7106 | 3 | `private void mapAwayFromHeader()` | A header control that opens a panel under the pane (the inbox's list) takes the map away first (MS1), as another screen's coming does (clearMenu()): the panel would open hidden under it. |
| 7111 | 8 | `void closeChartFullScreen()` | Takes the pane off the window; the screen redraws its page. |
| 7121 | 4 | `private void leaveChartFullScreen(boolean redraw)` | Esc, P or another screen: the screen's own way back, which calls closeChartFullScreen(). |
| 7127 | 1 | `boolean isChartFullScreen()` | Whether a chart has the whole window. |
| 7130 | 1 | `boolean isShowing(String screen)` | Whether this screen - a clearMenu() name, "showHistoryMenu" - is the one on show: a late redraw asks before it draws. |
| 7137 | 4 | `double clockMonths()` | The game's clock in months (0.7.97, batch O13): the month and the share of the next the clock has run - what the map's boats sail on (MapView.BOAT_GAME_MONTHS). |
| 7143 | 4 | `String clockWords()` | The date and what the clock is doing, for a line that stands in for the header: "14 February 2151 · paused". |
| 7149 | 8 | `private static boolean overAChart(Object target)` | Whether a wheel event's target is inside a chart that takes the wheel (TimeChart.WHEEL_OWNER). |
| 7171 | 11 | `private boolean stopIfSomethingHappened()` | Stops the clock when the city has something to say, if the player wants that. |
| 7184 | 9 | `void setClockRunning(boolean run)` | Play, or pause. |
| 7195 | 4 | `static String speedLabel(int index)` | "0.25×", "1×", "10×" - no trailing zeros on the round ones; the header's speed reads it (0.7.21: "×", the mockups', for "x"). |

### TWELVE PIPS, AND ONE OF THEM MOVED. (lines 7200-7234)

| line | len | member | says |
|---:|---:|---|---|
| 7221 | 13 | `static void popPip(Region pip)` | A quarter second of "that landed", on the figure the month just changed - and since 0.7.26 on the land office's figures the month moved. |

### THE REPLAY AND THE RECORDING (TR1, 2026-10-31) (lines 7235-7700)

| line | len | member | says |
|---:|---:|---|---|
| 7262 | 4 | `ReplayMode replayMode()` | The replay's mode, made when first asked for: the first main menu is drawn in start() before the recorder is, and a harness's window never starts. |
| 7268 | 5 | `private void startReplayAndRecording()` | Called at the end of start(): the recorder listening to this scene. |
| 7279 | 10 | `public void stop()` | The platform calls this as the last window goes: the input log is closed (flushed) with it, and the city is autosaved as Quit autosaves it (UP6), unless a broken skip has suspended autosaves (UP6b). |
| 7291 | 3 | `private void stopRecorder()` | The input log closed, if one is open: before Quit's System.exit, and when the window closes. |
| 7296 | 3 | `boolean replayOn()` | Whether a replay is on: the game on screen is its throwaway copy. |
| 7301 | 5 | `private boolean replayKey(javafx.scene.input.KeyEvent e, boolean typing)` | A key the replay takes (ReplayMode.key()); false when none is on. |
| 7310 | 4 | `Reenactor reenactor()` |  |
| 7316 | 3 | `boolean typingNow()` | Whether the focus is in a text field: the key handler's `typing`. |
| 7326 | 4 | `boolean escapeOpensMenu()` | Whether Esc would open the game menu now (TR2: Follow drops it then). |
| 7332 | 3 | `boolean pOpensMenu()` | Whether P (not typing) would open the game menu now: it does whenever no dialog is up, and it leaves the full chart on the way. |
| 7337 | 3 | `private double replayClockMonths()` | The clock the map's boats, trains and trucks sail on in a replay (ReplayMode.clockMonths()). |
| 7342 | 3 | `private boolean replayMenu()` | In a replay: the replay's own menu drawn in place of the main menu; false otherwise, and the main menu draws. |
| 7347 | 3 | `private void addReplayEntries(VBox column)` | The menu's two entries (ReplayMode.menuEntries()), placed above Quit. |
| 7352 | 3 | `void showReplayList()` | The list of recordings. |
| 7357 | 3 | `private void replayRetitle()` | The window's title for a replay, after openCity() has set the city's. |
| 7362 | 3 | `private boolean replayKeepsMap()` | Whether a load in a replay leaves alone the map and its view: the land office's is the next shot's start, and the plain ground's (UX5) the one the sitting's next click is in. |
| 7370 | 8 | `void replayAnotherMonth()` | Another month of the replay's city on screen, loaded whole: as replayAnotherCity(), and the plain ground keeps its view, its card and its lit set, under a page too, as the sitting it replays did from month to month (U... |
| 7380 | 3 | `void replayMapChanged()` | The land office's map redrawn from the copy's new map (a quick step swapped it). |
| 7385 | 8 | `double[] loggedMapView()` | The view the input log keeps, {globe, a, b, scale, roll, plain} (MapView.replayView()): the land office's map's, else the plain ground's where that is in front of the page or beside the panel (UX5), else null. |
| 7395 | 4 | `double[] replayGroundView()` | The plain ground's view as the map reads it, or null while it is not in front. |
| 7401 | 3 | `boolean replayHoldsGround()` | Whether Follow holds the plain ground in front to the view its log has (ReplayMode.holdsGround()): the input re-enacted on it moves no view. |
| 7406 | 6 | `boolean replaySetGroundView(CameraPath.View view)` | A logged view put on the plain ground: false, and nothing done, while it is not in front. |
| 7414 | 3 | `ReplayCamera replayCamera()` | The replay's camera (MapView.replayCamera()), or null when no replay is on. |
| 7419 | 4 | `CameraPath.View expandedMapCameraView()` | The expanded map's view as a camera view (month 0), or null when it is not over the window (MapView.cameraView()). |
| 7425 | 4 | `CameraPath.View expandedMapWhole()` | ...and the widest view the camera flies out to (MapView.cameraWhole()). |
| 7431 | 4 | `void replayWake()` | The expanded map's frames asked for (the camera has a move to make). |
| 7437 | 4 | `void replayCancelMove(ReplayCamera camera)` | A cancelled camera move releases its store now, even when Ready has stopped the map's frames (CM1b). |
| 7443 | 1 | `void replayOpenMap()` | The land office's map over the window on the city, as Expand opens it (the replay's M key). |
| 7446 | 1 | `boolean replayMapOpen()` | Whether the land office's map is over the window (TR2: Follow opens, closes and moves it as the log says). |
| 7449 | 4 | `void replayCloseMap()` | The expanded map closed, the office drawn again, as Esc does it; nothing when it is not over the window. |
| 7455 | 4 | `void replaySetMapView(CameraPath.View view)` | A logged view put on the expanded map, as the camera puts a view (MapView.replayShowView()); nothing when the map is not over the window or is on the other kind of ground. |
| 7461 | 3 | `String replayTabOf(String screen)` | The rail tab a screen belongs to ("land", "bank"...), or "" for a screen that is on no tab (the game menus, the funding pages...). |
| 7466 | 11 | `boolean replayGoTab(String screen)` | Goes to the rail tab a screen belongs to, as pressing its rail button does (goHome); false when the screen is on no tab. |
| 7479 | 5 | `List<String> railKeys()` | The rail's keys, top to foot ("build", "land"... |
| 7489 | 8 | `void railPress(String key)` | A rail button pressed (UX2): its page again closes onto the map; any other opens it, the land office's map head put away first. |
| 7502 | 5 | `private void noteSeen(String screen)` | The first hour's seen steps (TOUR1): the one seam every screen passes, clearMenu(), names the screen drawn - Build's, Policy's, and the Finances tab with its Borrow area on - and the step it is is put in seenSteps, so... |
| 7513 | 16 | `void doNextStep(FirstHour.Next next)` | The advice box's next step done (TOUR1; the link in the console's quick-build wing): the game's own action for it, as its own control does it - the clock's play (then the redraw), the page the alert's card names, the ... |
| 7531 | 4 | `void openRail(String key)` | A rail page opened as its button opens it, the land office's map head put away first (railPress() without its toggle). |
| 7537 | 9 | `boolean pressRail(String key)` | The rail button with this key pressed, as the player's click does (goHome); false for a key the rail has not (UX1). |
| 7549 | 1 | `Stage replayStage()` | What ReplayMode needs of this class's private parts, one small method each. |
| 7551 | 1 | `Scene replayScene()` |  |
| 7553 | 1 | `VBox replayPage()` |  |
| 7555 | 1 | `Button replayButton(String text, String under, boolean primary)` |  |
| 7557 | 1 | `boolean replayCityOpen()` |  |
| 7559 | 1 | `void replaySetCityOpen(boolean open)` |  |
| 7561 | 1 | `Runnable replayResumeTo()` |  |
| 7563 | 1 | `void replaySetResumeTo(Runnable again)` |  |
| 7565 | 1 | `void replayStopClock()` |  |
| 7576 | 5 | `void replayHoldPrefs()` | The copy takes prefs of its own (TR2-G): the player's values, in a copy that never writes (GamePrefs.copyForReplay), so a click in the copy on the construction tab, a map toggle or the Reports' pins changes the copy's... |
| 7583 | 5 | `void replayReleasePrefs()` | The replay is left: the player's own prefs are the window's again, as they were when it was entered. |
| 7590 | 4 | `void replayAnotherCity()` | Another city on screen (the copy's month loaded, or the real city given back): the per-city reset a load does, and the notices it already had not toasted. |
| 7595 | 1 | `void replayOpenCity()` |  |
| 7597 | 1 | `void replayQuit()` |  |
| 7599 | 1 | `void replayPlaceMenu(Runnable place)` |  |
| 7602 | 1 | `javafx.scene.Node replayTitleLayer()` | The layers that stay above the time bar: the title layer (the menu) and the dialog that is up. |
| 7604 | 1 | `javafx.scene.Node replayDialog()` |  |
| 7607 | 1 | `boolean replayPressHeld()` | Whether a mouse button is down: nothing is rebuilt or loaded under a press (0.7.40). |
| 7610 | 1 | `boolean replayGameMenuUp()` | Whether a menu of the game's own is up (the replay's menu, the list): the screens' keys and the time bar's step aside. |
| 7612 | 1 | `void replayHideTooltips()` |  |
| 7615 | 4 | `BorderPane replayRoot()` | The window's root: the BorderPane the header, the rail and the stage hang off, the first layer of windowStack. |
| 7621 | 1 | `boolean isCinematic()` | Whether cinematic mode is on. |
| 7624 | 1 | `boolean cinematicHidesChrome()` | Whether cinematic mode is on and takes the chrome away (not the form Follow keeps, TR2): what a map expanded in it follows. |
| 7634 | 3 | `void replayCinematic(boolean on)` | Cinematic mode on or off (ReplayMode: the C key and the bar's button). |
| 7643 | 34 | `void replayCinematic(boolean on, boolean keepChrome)` | ...and, with {@code keepChrome} (TR2, while Follow plays), the header and the rail stay and the map's pane stays under the header: the player's clicks that Follow re-enacts land where his layout put them. |
| 7679 | 3 | `private void replayCinematicPane(boolean underHeader)` | A pane laid under the header while cinematic mode is on (showChartFullScreen()) starts at the window's top. |
| 7684 | 16 | `private void liftChartPane(boolean lift)` | The expanded map's pane at the window's top (chartFullTop() 0, no margin) or, ending cinematic mode, back under the header as it was. |

