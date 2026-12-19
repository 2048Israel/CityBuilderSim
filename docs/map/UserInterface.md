# UserInterface.java - 8,637 lines · 331 methods · 71 constants · interface

`ham/citybuildersim/ui/UserInterface.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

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

**Uses:** [Palette](Palette.md) (370), [Kept](Kept.md) (223), [GameFiles](GameFiles.md) (45), [Game](Game.md) (27), [HeadlineTile](HeadlineTile.md) (22), [Icons](Icons.md) (17), [FirstHour](FirstHour.md) (16), [NightPictures](NightPictures.md) (16), [Pieces](Pieces.md) (14), [MapView](MapView.md) (14), [CityCalendar](CityCalendar.md) (12), [SaveHeader](SaveHeader.md) (12), [MoneyDraft](MoneyDraft.md) (11), [Alerts](Alerts.md) (11), [Expectations](Expectations.md) (11), [PeopleScreen](PeopleScreen.md) (10), [FoundingScreen](FoundingScreen.md) (9), [BuildScreen](BuildScreen.md) (8), [Currency](Currency.md) (8), [Sound](Sound.md) (8), [FinancesScreen](FinancesScreen.md) (7), [AlertsScreen](AlertsScreen.md) (7), [GameVersion](GameVersion.md) (7), [Notice](Notice.md) (7), [BankScreen](BankScreen.md) (6), [ReplayMode](ReplayMode.md) (6), [MoneyText](MoneyText.md) (6), [DemolitionLog](DemolitionLog.md) (6), [CameraPath](CameraPath.md) (6), [GamePrefs](GamePrefs.md) (5)... and 71 more

**Used by (82):** [AlertRow](AlertRow.md), [AlertsScreen](AlertsScreen.md), [Arrival](Arrival.md), [BankScreen](BankScreen.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksBench](BooksBench.md), [BorrowBench](BorrowBench.md), [BorrowScreen](BorrowScreen.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [BuildCatalogue](BuildCatalogue.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [ChartFitBench](ChartFitBench.md), [CityBuilderSim](CityBuilderSim.md), [ClockCheck](ClockCheck.md), [ConstructionScreen](ConstructionScreen.md), [Danger](Danger.md), [DemoEndScreen](DemoEndScreen.md), [EdgeBench](EdgeBench.md), [FeedbackScreen](FeedbackScreen.md), [FinancesScreen](FinancesScreen.md), [FirstHourBench](FirstHourBench.md), [FollowBench](FollowBench.md), [FollowRules](FollowRules.md), [FoundingScreen](FoundingScreen.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [FundScreen](FundScreen.md), [FundingBench](FundingBench.md), [GoalCard](GoalCard.md), [GovernmentScreen](GovernmentScreen.md), [HistoryScreen](HistoryScreen.md), [InfrastructureScreen](InfrastructureScreen.md), [InputRecorder](InputRecorder.md), [Kept](Kept.md), [KeptBench](KeptBench.md), [LandCheck](LandCheck.md), [LandScreen](LandScreen.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteScreen](LaunchNoteScreen.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MoneyBench](MoneyBench.md), [NeedsBar](NeedsBar.md), [NewGameCheck](NewGameCheck.md), [OpeningBench](OpeningBench.md), [OpeningPolicies](OpeningPolicies.md), [PageDock](PageDock.md), [PagePictures](PagePictures.md), [PanelPieces](PanelPieces.md), [PartnersPage](PartnersPage.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyScreen](PolicyScreen.md), [RankingsScreen](RankingsScreen.md), [Reenactor](Reenactor.md), [RendererBench](RendererBench.md), [ReplayCamera](ReplayCamera.md), [ReplayGraphLayer](ReplayGraphLayer.md), [ReplayMode](ReplayMode.md), [ReplayMoveProbe](ReplayMoveProbe.md), [ResearchScreen](ResearchScreen.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [SoundBench](SoundBench.md), [SteadyBench](SteadyBench.md), [SummaryScreen](SummaryScreen.md), [TimeChart](TimeChart.md), [Tour](Tour.md), [TradeScreen](TradeScreen.md), [UiProbe](UiProbe.md), [VaultTable](VaultTable.md), [ZoningScreen](ZoningScreen.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 58 | · THE SCREENS, one class each since 2026-09-18, in the order the rail |
| 89 | · WHERE THE SCREENS WENT. Each line is a run of this file's banner |
| 272 | THE RECEIPT INDICATOR |
| 305 | THE THEME |
| 488 | THE CLOCK |
| 685 | · THE MIDDLE COLUMN SCROLLS NOW, and it should have from the start. |
| 734 | · WHERE THE PAGE IS SCROLLED TO IS A FACT, NOT SOMETHING RECAPTURED. |
| 786 | · THE RAIL, AND WHY IT WAS PART OF THE PANEL. |
| 817 | · THE STAGE IS A STACK NOW. |
| 879 | · AND THE TIME CONTROLS DID NOT FLOAT, WHICH WAS A CORRECTION. |
| 899 | · THE WHEEL WORKS WHERE THE POINTER ALREADY IS. |
| 956 | · FULL SCREEN, AND THE TWO THINGS JAVAFX DOES ABOUT IT THAT WE DO NOT |
| 1245 | · THE INPUT FENCE (TOUR2, 2026-12-13; REV-TOUR2 deltas 4 and 5, 12-14) |
| 1284 | A KEPT SCREEN (study UP4, 0.8.26; docs/studies/spec-screens-in-place.md). |
| 1360 | · AND THE SCROLL STAYS WHERE YOU PUT IT. |
| 1423 | · HOLD THE PAGE'S HEIGHT WHILE IT IS REBUILT, so the position is |
| 1467 | · A PAGE TORN DOWN HEARS NOTHING (0.7.50). |
| 1552 | A WHEEL NOTCH IS WORTH THE SAME EVERY TIME |
| 2088 | THE HEADER (0.7.21) |
| 2458 | · · POPULATION, and the month's net |
| 2500 | · · GDP, annualised from month 1, and real growth |
| 2536 | · · INFLATION, against the player's target |
| 2584 | · · OUT OF WORK, with a shortage read as watch |
| 2614 | · · RATE and the currency: the price of money |
| 2682 | · THE MONEY BLOCK (0.7.24) |
| 3207 | · THE INFLATION TILE'S WORDS (0.7.45), pure for the probe |
| 3338 | THE MAIN MENU (0.7.21) |
| 3584 | ONE EARTH, AND A SEPARATE PAUSE BOX (GLB1-A) |
| 3964 | THE SAVE SYSTEM |
| 4325 | WHAT THE WINDOW MAY KEEP OF A CITY (NGR1, 2026-11-30) |
| 4401 | THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) |
| 4554 | QUIT ASKS FIRST (0.7.20) |
| 4628 | THE EXIT THAT COULD NOT SAVE, AND THE CITY THAT ASKS FIRST (SVS1, 2026-12-16) |
| 4993 | THE ONE COPY (SVS1, 2026-12-16) |
| 5028 | A CONFIRMATION, WITH THE MONEY IN IT (0.7.22) |
| 5098 | EVERY TOOLTIP, DRESSED ONCE (0.7.20) |
| 5141 | SETTINGS. |
| 5254 | · the Credits page (CR1, 2026-11-09) |
| 5393 | THE MAIN SCREEN IS GONE, AND THAT IS THE POINT. |
| 5416 | ECONOMY IS GONE, AND IT SPLIT IN TWO. |
| 5433 | THE SCROLLER |
| 5517 | · WHAT THE HARNESS READS. BuildMenuCheck sits in the model package and |
| 5541 | SIMULATE MULTIPLE MONTHS |
| 5656 | · · headlines |
| 5672 | · · deltas |
| 5722 | · · land |
| 5730 | · · buildings |
| 5746 | · · demolitions |
| 5770 | · · health |
| 5814 | · · households |
| 5970 | THE FRAME FOLDS AWAY (0.7.24) |
| 6133 | CONSTRUCTION PANEL |
| 6509 | THE RAIL |
| 6792 | THE RAIL GOES TO THE TOP OF ITS SECTION, NOT TO WHERE YOU LEFT OFF |
| 7031 | THE INBOX |
| 7068 | · · what an urgent notice gets |
| 7077 | · the envelope |
| 7327 | AN ALERT DISMISSED (UX3) |
| 7381 | TOASTS (0.7.20) |
| 7509 | TIME, AND WHAT THE MONTH IS WORTH |
| 7811 | THE CHART OVER THE WHOLE WINDOW (0.7.23) |
| 8021 | THE DEMO'S END (CAP1, 2026-12-12). |
| 8068 | TWELVE PIPS, AND ONE OF THEM MOVED. |
| 8103 | THE REPLAY AND THE RECORDING (TR1, 2026-10-31) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 339 | `UserInterface.STAGE` | `Palette.STAGE` | The middle of the window: the blackish blue everything else sits on (Palette.STAGE since 0.7.21). |
| 516 | `UserInterface.SECONDS_PER_MONTH` | `5.0` | Real seconds a month takes at 1x. |
| 519 | `UserInterface.SPEED_TOP` | `50` | The clock's top speed, the ladder's last rung: 50x, a month in a fiftieth of SECONDS_PER_MONTH (SL1, 2026-10-28: what a month's new routes must be found within, MapCheck's ROUTES_MONTH_MS). |
| 531 | `UserInterface.SPEEDS` | `{ 0.1, 0.25, 0.5, 1, 2, 5, 10, 20, SPEED_TOP }` | The ladder the speed steps along: a rung a click on the clock's two arrows since 0.7.21, and the stops the speed slider stuck to before. |
| 532 | `UserInterface.NORMAL_SPEED` | `3` | 1x (package-private since TOUR1: FirstHourBench starts a clock at another speed) |
| 541 | `UserInterface.COUNT_UP_TOP` | `10` | The fastest speed a figure still counts up at when a month lands (Jerus, 2026-10-23, the study's UP4 star 4: "Count up at 1x-10x only"); above it the figure is set at once. |
| 604 | `UserInterface.PRESS_HELD` | `"UserInterface.pressHeld"` | The scene property that says a button is down (0.7.40), for what waits on a timer outside this class (TimeChart's settle). |
| 611 | `UserInterface.HOLDS_CLOCK` | `"UserInterface.holdsClock"` | The property on a node whose press books the figures on it (UX15: Borrow): no month lands between the press and the release, as none does under a confirmation (0.7.22). |
| 1581 | `UserInterface.WHEEL_STEP` | `48` | The least the first wheel event of a gesture may move the page, in pixels (since 2026-09-18 the first only; see scrollPageBy). |
| 1687 | `UserInterface.GAME_MENUS` | `List.of("showMainMenu", "showSavingMenu", "showSaveSlotConfirm", "showLoadMen...` | The screens isGameMenu() names, in one list so a check can walk them (TR2's review: ReplayCheck kept a copy of it). |
| 2083 | `UserInterface.WHEEL_GESTURE_GAP_NANOS` | `150_000_000L` | A wheel event this long after the last one starts a new gesture; a burst is closer than this. |
| 2158 | `UserInterface.STRIP_INFLATION_QUIET` | `.03` | Inflation within this many points of the player's target (DebtManager.getInflationTarget()), either side, reads as on target. |
| 2161 | `UserInterface.STRIP_INFLATION_OVER_TARGET` | `.05` | Inflation more than this many points over the player's target reads red: prices running away from what the player asked for. |
| 2164 | `UserInterface.STRIP_DEFLATION_ALARM` | `Alerts.DEFLATION` | Deflation past this reads red, whatever the target: prices collapsing. |
| 2176 | `UserInterface.DATE_WIDTH` | `164` | How wide the clock's date is held, so the tiles do not move as the day's name changes width: "28 September 2151" at the date's size, and a little over (0.7.24: at 17 px, so the money block and five tiles fit a 1,280 w... |
| 2179 | `UserInterface.DATE_SIZE` | `17` | The date's size in the clock (0.7.24; it was 19). |
| 2182 | `UserInterface.SPARK_MONTHS` | `120` | How many months a tile's sparkline draws: ten years, or everything recorded if less. |
| 2185 | `UserInterface.SPARK_WIDTH` | `72` | A tile's sparkline at full size: on the label's row since 0.7.24, as the mockups draw it (it was 84 by 30, beside the words). |
| 2187 | `UserInterface.SPARK_HEIGHT` | `16` | ...and its height, the label's row (0.7.24; it was 30). |
| 2190 | `UserInterface.TILE_FIGURE` | `15` | The size of a tile's figure (0.7.24: 15, so the money block and five tiles fit a 1,280 window whole; it was 17). |
| 2192 | `UserInterface.TILE_LABEL` | `10.5` | The size of a tile's label, and of the money block's. |
| 2194 | `UserInterface.TILE_CHANGE` | `10.5` | The size of a tile's change line (0.7.24; it was 11). |
| 2196 | `UserInterface.TILE_GAP` | `6` | The gap between a figure and its change line beside it, in the strip (UX2). |
| 2430 | `UserInterface.FIRST_RATE` | `"first rate in "` | What the INFLATION tile's figure says ahead of the months before the first rate (TOUR1: it said "rate in ~37 mo"): "first rate in ~37 months". |
| 2433 | `UserInterface.FIRST_RATE_NARROW` | `"in "` | ...and the same in fewer words, drawn where the tile has not the room for the longer beside its shortest line (Headline.shorter): "in ~37 months". |
| 2441 | `UserInterface.NONE_FREE` | `"none free"` | What the OUT OF WORK tile's line says where the jobs have no one left to fill them, in its narrow form (TOUR1: "none spare"); the wide form is CityNeeds.NO_WORKERS_FREE. |
| 2444 | `UserInterface.JOBLESS_NORMAL` | `"normal"` | What the OUT OF WORK tile's line says where the share out of work is between the two lines (TOUR1: "healthy slack" and "slack"). |
| 2447 | `UserInterface.GROWTH_AT_24` | `"growth at month 24"` | What the GDP tile's line says in the year after the first, until two years of output give a growth to read (TOUR1: "growth from month 24"). |
| 2450 | `UserInterface.GROWTH_AT_24_NARROW` | `"growth at m24"` | ...and the same in the narrow form (TOUR1: "growth from m24"). |
| 2777 | `UserInterface.MONEY_FIGURE` | `17` | The cash in the money block: 17 px in the 52 px strip (UX2; the mockups' 28 px in the 84 px header until then), a size over the tiles' figures. |
| 2865 | `UserInterface.GDP` | `"GDP"` | The tile of the city's output. |
| 3374 | `UserInterface.BACKDROP_BLOCK` | `"#121c28"` | The building blocks' fill and edge, and an unlit window, on the backdrop: the skyline's own darks, under the panels' ground. |
| 3375 | `UserInterface.BACKDROP_EDGE` | `"#1d2b3c"` |  |
| 3376 | `UserInterface.BACKDROP_WINDOW` | `"#22344a"` |  |
| 3379 | `UserInterface.FOUNDING_DIM` | `.72` | How dark the founding screen dims the backdrop under its panel: the mockups' 0.72. |
| 3848 | `UserInterface.MENU_LEFT` | `96` | How far in from the window's left the menu's column and version sit. |
| 3851 | `UserInterface.MENU_FOOT` | `36` | How far above the window's foot the menu's version line sits. |
| 3854 | `UserInterface.MENU_TOP_LEAST` | `24` | The least distance from the window's top to the menu's column, on a short window. |
| 3857 | `UserInterface.MENU_GAP` | `12` | The gap between the menu column's rows where the window has room: the mockups' 12. |
| 3860 | `UserInterface.MENU_GAP_LEAST` | `4` | The least that gap closes to on a short window, so the column clears the version line (SCW1, MFT1). |
| 3863 | `UserInterface.MENU_HEAD_FOOT` | `30` | The room under the strapline, over Continue, where the window has room: the mockups' 30. |
| 3866 | `UserInterface.MENU_HEAD_FOOT_LEAST` | `8` | The least that room closes to on a short window (SCW1, MFT1). |
| 3869 | `UserInterface.MENU_FACE` | `56` | A menu button's least height where the window has room, the mockups' 56. |
| 3872 | `UserInterface.MENU_BUTTON_PAD` | `12` | The vertical padding on a menu button where the window has room. |
| 3875 | `UserInterface.MENU_BUTTON_PAD_LEAST` | `7` | The least vertical padding on the button when the column needs to shrink (SCW1, MFT1). |
| 3894 | `UserInterface.MENU_BUTTON` | `360` | The menu's buttons' width, as the mockups draw them. |
| 3897 | `UserInterface.MENU_FACE_BIG` | `96, MENU_WORD_BIG = 22, MENU_UNDER_BIG = 13` | A new player's first button (TOUR2): its least height where the window has room, as start-screen-new.png draws it, and its words' size and the line's under them. |
| 3976 | `UserInterface.SAVED_AT` | `java.time.format.DateTimeFormatter.ofPattern("d MMM HH:mm")` |  |
| 4673 | `UserInterface.COSTLY` | `"costly"` |  |
| 5006 | `UserInterface.ALREADY_RUNNING` | `"Only one copy of the game can use your saved cities at a time.Switch to the ...` | What the second copy's window says, the whole of it but its Close button. |
| 5118 | `UserInterface.TIP_WIDTH` | `420` | The width a tooltip's text wraps at, unless it asked for its own. |
| 5308 | `UserInterface.VOLUME_WIDTH` | `220` | How wide a volume's slider is on Settings (SND1). |
| 5311 | `UserInterface.VOLUME_STEP` | `5` | A volume's step on its slider, in points of 0 to 100. |
| 5443 | `UserInterface.PAGE_FOOT` | `24` | Room left under the end of every scrolled page: a margin, since nothing floats over the stage's foot (0.7.21; it was 90, the dome's 74 and a margin). |
| 5445 | `UserInterface.PAGE_FOOT_ROOM` | `new javafx.geometry.Insets(0, 0, PAGE_FOOT, 0)` | One bottom margin for every kept scrolling page; the dimensions follow PAGE_FOOT. |
| 5515 | `UserInterface.SCROLLED_CHROME` | `"scrolled.chrome"` | The key in a scroller's properties for the chrome its height is bound to (scrolled()). |
| 6087 | `UserInterface.MONTHS_LEAST` | `52` | The least width of the Building chip's months, "\u00b7 99 mo" at 11 px mono, so a month that changes a digit moves nothing at the strip's right. |
| 6370 | `UserInterface.PANEL_TEXT` | `256` | How wide the construction panel's lines wrap: the panel less its padding. |
| 6531 | `UserInterface.RAIL_WIDTH` | `Palette.RAIL` | The rail's width: an icon over its name, as the mockups draw it (0.7.21; it was 46). |
| 6534 | `UserInterface.RAIL_BUTTON` | `54` | A rail button's height, and the least it may shrink to on a short window. |
| 6535 | `UserInterface.RAIL_BUTTON_MIN` | `40` |  |
| 6538 | `UserInterface.RAIL_ICON` | `20` | How big a rail icon is drawn: its 24-unit grid at 20 pixels. |
| 7055 | `UserInterface.INBOX_WIDTH` | `530` | See noticeRow: sized to the notice bodies, which are hand-wrapped at about 62 characters. |
| 7417 | `UserInterface.TOAST_SECONDS` | `8` | How long a toast stays before it fades, in seconds. |
| 7420 | `UserInterface.TOAST_MAX` | `3` | How many toasts at once. |
| 7423 | `UserInterface.TOAST_WIDTH` | `340` | How wide a toast's text wraps. |
| 7426 | `UserInterface.TOAST_RIGHT` | `Frame.GUTTER + 8, TOAST_FOOT = 16` | The toasts' corner: this far in from the stage's right edge, left of the map's zoom in the gutter (UX2), and this far up from its foot. |
| 7429 | `UserInterface.DISMISSED_SECONDS` | `6` | How long "Dismissed" stays, with its Undo, in seconds. |
| 7432 | `UserInterface.TOAST_LOOK` | `"-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 6;" + "...` | A toast's look: the panels' ground and edge, quiet beside the marks. |
| 7467 | `UserInterface.TOAST_LIFE` | `"cbs.toast.life"` | The property a toast carries its timer under, for the bench that runs it to its end (FrameBench.toastLeaves). |
| 7773 | `UserInterface.SPEED_MIN_WIDTH` | `34` | The least the reading is wide, in pixels: the width it held before UP7, so that at pace it sits where it did. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 56 | `Game game` | package-private since the split: the screens read it as ui.game |
| 65 | `final BuildScreen buildScreen` |  |
| 66 | `final LandScreen landScreen` |  |
| 67 | `final PeopleScreen peopleScreen` |  |
| 68 | `final ServicesScreen servicesScreen` |  |
| 69 | `final InfrastructureScreen infrastructureScreen` | the Infrastructure tab (0.7.28; ServicesScreen's until then) |
| 70 | `final SectorScreen sectorScreen` | the Infrastructure tab (0.7.28; ServicesScreen's until then) |
| 71 | `final GovernmentScreen governmentScreen` |  |
| 72 | `final FinancesScreen financesScreen` |  |
| 73 | `final BankScreen bankScreen` |  |
| 74 | `final TradeScreen tradeScreen` |  |
| 76 | `final AlertsScreen alertsScreen` | The alerts' page (UX3): what a mark of the alert row opens, beside the map. |
| 77 | `final PolicyScreen policyScreen` |  |
| 78 | `final HistoryScreen historyScreen` |  |
| 79 | `final RankingsScreen rankingsScreen` | the Rankings tab (LB2), after History |
| 80 | `final SummaryScreen summaryScreen` | the Rankings tab (LB2), after History |
| 81 | `final FoundingScreen foundingScreen` | the left panel's content, not a tab |
| 82 | `final OpeningPolicies openingPolicies` | New city's screen (0.7.10; Start New Game's until 0.7.21) |
| 83 | `final LaunchNoteScreen launchNoteScreen` | ...and its step 2, the starting policies (GLB1-B; a popup after founding, FO2, until then) |
| 84 | `final FeedbackScreen feedbackScreen` | the launch note (LN1): a player's window opens on it while LaunchNote.SHOWN |
| 85 | `final DemoEndScreen demoEndScreen` | Send feedback's box (LN1), from the note and the main menu |
| 86 | `final Tour tour` | the demo's closing screen (CAP1): its clock stopped at January 1950 |
| 87 | `final ConstructionScreen constructionScreen` | the tutorial over the window (TOUR1): the offer at a founding, the eight cards (TOUR2), the menu's Tutorial |
| 218 | `private final boolean launched` | Whether JavaFX made this window at a player's launch (LN1). |
| 232 | `private Stage stage` |  |
| 235 | `final InputFence fence` | The window's input fence (TOUR2, InputFence): raised by every change of what the window shows, so no press begun before it acts after. |
| 237 | `VBox rootMenu` |  |
| 240 | `VBox tabRail` | The navigation rail down the window's left edge (0.7.21; it was the panel's right edge); see start(). |
| 242 | `private StackPane stagePane` | The middle of the window, with the construction panel (0.7.24), the inbox's list and the toasts on top of it. |
| 244 | `Frame frame` | The frame (UX2): the map as the stage's ground, the page over it in the panel or the wide sheet, the path line, the zoom (Frame). |
| 246 | `VBox toastStack` | The toasts, stacked at the stage's bottom right (0.7.20); see TOASTS. |
| 248 | `ToastRoom toastRoom` | What gives the toasts' corner up on the page while one shows (TS1); see ToastRoom. |
| 250 | `StackPane windowStack` | The whole window, with a dialog laid over it when one is open (0.7.20). |
| 252 | `private StackPane quitDialog` | The dialog that is up - Quit's, or since 0.7.22 a confirmation (confirm()) - or null. |
| 253 | `private List<Button> dialogButtons` |  |
| 254 | `private javafx.scene.Node focusBeforeDialog` |  |
| 262 | `private boolean cityOpen` | Whether a city has been founded or loaded this session (0.7.20; anotherCity()). |
| 264 | `javafx.scene.control.ScrollPane menuScroller` | The middle column's scroller. |
| 266 | `VBox constructionPanel` | The construction panel: over the stage's right edge while open, folded to constructionTab otherwise (0.7.24). |
| 268 | `HBox constructionTab` | The slim tab on the stage's right edge the construction panel folds to (0.7.24); made once, its parts kept since UP7 (tabPool). |
| 270 | `VBox cityPanel` | The City overview's content, drawn by SummaryScreen: on no window since UX3 took its drawer out, made by KeptBench until UX4's sidebar takes its rows. |
| 290 | `int receiptSeen` |  |
| 291 | `boolean receiptOpen` |  |
| 303 | `FadeTransition receiptPulse` | The pulse, held so it can be stopped. |
| 458 | `HBox header` | The always-visible strip on the BorderPane's top edge: the header (0.7.21; the date bar until then). |
| 459 | `private Scene scene` |  |
| 469 | `Kept.Pool headerPool` | The chrome kept between redraws (UP2, study UP4): the header's nodes and the rail's, made once and handed back to the code that draws them at every redraw, so a month that lands sets their figures and does not throw t... |
| 470 | `Kept.Pool inboxPool` |  |
| 471 | `Kept.Pool railPool` |  |
| 473 | `Kept.Pool cityPool` | The city panel's nodes (SummaryScreen.refreshCityPanel(); KeptBench's since UX3) and the construction panel's. |
| 474 | `Kept.Pool sitesPool` |  |
| 476 | `Kept.Pool tabPool` | The construction tab's parts (constructionTab), kept since UP7: placeFrame() draws them at every redraw. |
| 534 | `int speedIndex` | 1x (package-private since TOUR1: FirstHourBench starts a clock at another speed) |
| 548 | `boolean clockRunning` |  |
| 549 | `private long lastFrame` |  |
| 556 | `final EnumSet<FirstHour.Step> seenSteps` | The first hour's steps whose page the player opened in this window for this city (TOUR1): Build's screen, Policy's, the Finances tab's Borrow area, however each was reached. |
| 565 | `ClockPace pace` | The clock's arithmetic (UP2): the share of the month run, the months a frame may take, how long a redraw has to wait and the speed achieved. |
| 580 | `private boolean redrawPending` | HOW OFTEN THE SCREEN MAY BE REBUILT WHILE TIME RUNS. |
| 581 | `private javafx.animation.AnimationTimer clock` |  |
| 597 | `private boolean pressHeld` | A PRESS IS NEVER REBUILT AWAY (0.7.40). |
| 599 | `private final java.util.EnumSet<javafx.scene.input.MouseButton> buttonsDown` | The buttons down, each counted from its press to its release, so one let go while another is held still holds. |
| 602 | `private boolean letGo` | Set when a release has been delivered, and spent by the next frame: the first frame after a release. |
| 606 | `private boolean clockHeld` | Whether the button that is down went down on something the clock waits for (HOLDS_CLOCK): no month lands until it comes up. |
| 614 | `private Label dayLabel` | The date line, kept so a day can be repainted without a whole redraw. |
| 617 | `String pausedBecause` | Why the clock stopped itself, shown until it is started again. |
| 620 | `private String pausedOnKey` | The notice that last stopped it, so one condition interrupts once. |
| 1541 | `int rebuiltInPlace` | How many draws rebuilt the screen on show in place - the same screen drawn again with its page emptied, the hold and the settle above (KP7): a menu screen's redraw, a kept screen's new page under one name. |
| 1544 | `private double pageScrollAt` | Where the player has scrolled the page to. |
| 1547 | `private boolean settlingScroll` | True while a rebuild is in flight, so its clamps are not mistaken for a hand. |
| 1550 | `private boolean correcting` | Guards the re-entry when the listener corrects a clamp of its own. |
| 1584 | `String currentScreen` | Which show*Menu drew what is on screen; see clearMenu. |
| 1587 | `private boolean tearingDown` | True while clearMenu empties the page: rootMenu swallows the pointer's exits from what it removes (0.7.50). |
| 1590 | `private Runnable redrawScreen` | How to draw it again after a month passes; see clearMenu. |
| 1605 | `private String draftUnits` | The units the drafts were typed in: the city money's unit and the zeros of the eight moneys it deals in (another nation's drop moves no draft); null until a game has been seen. |
| 1671 | `private Runnable resumeTo` | The screen Esc was pressed on, so Continue (Resume until 0.7.21) can go back to it. |
| 1697 | `final java.util.Map<String, Double> innerScrollAt` | Where a scroller inside the CURRENT screen was left, by name. |
| 1707 | `private final java.util.Map<String, Double> panelScrollAt` | The same, for the two side panels - and this one is NEVER emptied. |
| 2086 | `private long lastWheelNanos` | When the last wheel event moved the page; see scrollPageBy. |
| 2199 | `private Label monthFigure` | The month's figure in the clock, kept so it pops when a month lands. |
| 2202 | `Label speedReading` | The speed's reading between its two arrows, kept so a click changes it in place (package-private: KeptBench reads it, UP7). |
| 2205 | `private int clockAt` | The month the clock last showed, so the month's figure pops only when it moves. |
| 2208 | `StackPane inboxHolder` | Where the inbox's envelope is drawn in the header, so a notice read elsewhere can redraw its count. |
| 2253 | `private final javafx.scene.transform.Scale fit` |  |
| 2276 | `private final javafx.scene.transform.Scale fit` |  |
| 2891 | `private double[] points` |  |
| 2892 | `private int[] at` |  |
| 2893 | `private javafx.scene.paint.Color colour` |  |
| 2894 | `private javafx.scene.canvas.Canvas canvas` |  |
| 2895 | `private double drawnW` |  |
| 2896 | `private int firstMonth, lastMonth` |  |
| 2898 | `private boolean told` | Whether set() has been told a series yet: the first one always draws. |
| 3368 | `private StackPane titleLayer` | The layer the main menu and the founding screen draw on - and, with no city open, Settings, Load and Save (0.7.22): the backdrop, a dimmer, and what the screen puts on it. |
| 3369 | `private javafx.scene.canvas.Canvas backdrop` |  |
| 3370 | `private Region titleDim` |  |
| 3371 | `private StackPane titleContent` |  |
| 3480 | `private Runnable placeMenu` | How the menu's column is placed for the window's height; run again when it changes. |
| 3565 | `private final java.util.Map<Integer, KnownSave> knownSaves` |  |
| 3587 | `private javafx.scene.image.WritableImage pausedCity` | Only while in the pause box or one of its pages. |
| 3838 | `boolean tourAfterFounding` | Set by the start screen's Tutorial with no city open (TOUR2): the city the founding page founds next opens as founded, its starting policies at None (the founding page has no step 2 for it), and the tour starts on it ... |
| 3932 | `private final boolean primary` |  |
| 3933 | `private double padding` |  |
| 3936 | `final double face` | Its least height where the window has room: MENU_FACE, or MENU_FACE_BIG for a new player's first button. |
| 4416 | `private int savesAsked` | How many Saves this session has asked for: tells the last one's landing from an older one's. |
| 4419 | `private java.nio.file.Path savingFile` | Where the last Save goes, for the "Saving..." line. |
| 4422 | `private GameFiles.Result saveLanded` | The last Save's result, or null while it is in the writer. |
| 4425 | `private Label saveOutcome, saveDetail, saveAdvice` | The result page's three lines, set in place when the Save lands. |
| 4532 | `GamePrefs prefs` | How the player likes the window. |
| 4535 | `Sound sound` | The game's sound (SND1): JavaFX's in a player's game, silent in every harness, bench and probe; SoundBench swaps in a recording one. |
| 4652 | `private boolean exitSaveTried` | Whether the window's close already autosaved the city it closes with (closeRequested): stop() does not write it a second time. |
| 4655 | `java.util.function.IntConsumer exitSeam` | (SVS1 REV #11) How the game ends after an exit: System.exit in play; FirstHourBench puts its own here, to see an exit without the JVM ending. |
| 4658 | `private StackPane savingCard` | (SVS1 REV #11) The "Saving <city>..." card while an exit's, a switch's or a Keep's save is in the writer, or null. |
| 4661 | `private boolean savingForExit` | (SVS1 REV #11) Whether the saving card that is up waits for an exit's save (Quit's or the close's) rather than a switch's. |
| 4664 | `private int savesWaited` | (SVS1 REV #11) The saves a card has waited for: a report whose number is not the last is an older, cancelled one. |
| 4667 | `private NightPictures pictureOut` | (SVS1 REV #11) The final night picture the waiting exit's save took, until that save reports; null when none is out. |
| 4670 | `GameFiles.Result failedSave` | (SVS1 REV #17) A numbered Save that failed while an exit waited for the writer, and its slot: shown before the exit goes ahead. |
| 4671 | `private int failedSlot` | package-private: FirstHourBench.saveFailureHeld reads it |
| 4870 | `private final java.util.Queue<SaveReport> reports` | (SVS1 REV #11) The reports the writer posted and this thread has not taken yet, in the writer's order. |
| 4873 | `private final java.util.Map<Integer, java.util.function.Consumer<GameFiles.Result>> onReport` | (SVS1 REV #11) The step each handed-over save runs on its report, by its number: put here on this thread as the save is handed over. |
| 4876 | `private int reportKeys` | (SVS1 REV #11) The numbers given so far. |
| 4879 | `private final javafx.animation.AnimationTimer reportTaker` | (SVS1 REV #11) Takes the reports at each pulse while a save is out, and stops when none is. |
| 4895 | `private java.util.function.Consumer<GameFiles.Result> handedOver` | (SVS1 REV #11) The writer's callback whenReported made last, returned read off this field. |
| 5003 | `GameFiles launchFiles` | For checks (SVS1 REV round 2 #8): the scratch folder a window started with no game claims and founds on; null is the player's. |
| 6054 | `boolean benchNarrow` | The form a window with no frame draws its pages in (KeptBench). |
| 6949 | `private boolean railJump` | Set for exactly one clearMenu, by goHome(). |
| 7058 | `String inboxExpanded` | Which letter's body is unfolded on Alerts' Letters tab, by key. |
| 7437 | `private final java.util.Set<String> toasted` | The notices already toasted, as key@raised. |
| 7439 | `private final java.util.Set<javafx.animation.Animation> toastLifetimes` | Every toast's running or hover-held lifetime, including one already removed by the stack's cap or filter. |
| 7685 | `private final List<javafx.scene.Node> pressedChain` | The node the gesture's press went to and the nodes it hung from then, while a button is down, each with a filter for a release sent to it out of the window. |
| 7686 | `private final javafx.event.EventHandler<javafx.scene.input.MouseEvent> releasedApart` |  |
| 7776 | `private double speedWidth` | The reading's one width, measured on its first draw. |
| 7830 | `private javafx.scene.Node chartFull` | The chart's pane while it has the window, its clock line, and what closes it; null otherwise. |
| 7831 | `private Label chartFullClock` |  |
| 7832 | `private java.util.function.Consumer<Boolean> chartFullLeave` |  |
| 7835 | `private String chartFullOwner` | The screen that laid the pane (a clearMenu() name): its own redraws keep it, any other screen closes it (0.7.61: City History's chart, the land office's map). |
| 7838 | `private MapView panKeys` | The map W, A, S and D pan while it is over the window (0.7.135, batch E9): MapView's expand() sets it, its collapse() clears it. |
| 7898 | `private double chartFullTop` | The overlay's top margin while it lies under the header (MS1): the header's height, 0 when it covers the window. |
| 7901 | `private javafx.beans.value.ChangeListener<Number> chartFullHeaderHeight` | ...and the listener holding it there, or null. |
| 8035 | `private boolean capToShow` | Asked for by the clock's frame when it stopped at the cap: the closing screen goes up after the frame, not inside it; leaveTheLastCity drops it (NGR1). |
| 8115 | `private ReplayMode replayMode` | The replay (the list of recordings, the copy on show, the time bar); null until first asked for (replayMode()). |
| 8118 | `private InputRecorder inputRecorder` | The input log's recorder (TR1); null until start() has made the scene. |
| 8121 | `private boolean cinematic` | Whether cinematic mode is on: the header, the rail, the construction panel and its tab, the toasts, the inbox's list, the time bar and the mouse cursor hidden. |
| 8124 | `private javafx.scene.Node cinematicLifted` | The expanded map's pane while cinematic mode holds it at the window's top (it lay under the header), to put back under the header when cinematic mode ends. |
| 8127 | `private boolean cinematicKeepsChrome` | Whether cinematic mode that is on keeps the header and the rail (TR2: Follow's clicks land where the player's layout put them). |
| 8197 | `private NightPictures exitPicture` | The close request's save landed with this final picture (SVS1): stop() finishes it rather than saving again. |
| 8199 | `private NightPictures pictures` |  |
| 8246 | `private Reenactor reenactor` | Follow's re-enactor, made on first use (TR2). |
| 8300 | `private boolean replayMonth` | Set while a replay's other month of the city on show is put on (replayAnotherMonth()). |
| 8505 | `private GamePrefs playerPrefs` | The player's own prefs while a replay's copy is on screen holding prefs of its own (replayHoldPrefs); null when none is. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 54 | 8584 | **type** `public class UserInterface extends Application` | The window: the stage and its theme, the header - the clock and the speed, the money block, five headline tiles, the rating and the inbox - the rail down the left, the alert row (UX3; AlertRow) and the construction pa... |

### THE SCREENS, one class each since 2026-09-18, in the order the rail (lines 58-88)

### WHERE THE SCREENS WENT. Each line is a run of this file's banner (lines 89-271)

| line | len | member | says |
|---:|---:|---|---|
| 186 | 3 | `{ ... }` | The window's money, for the presses its controls take (Kept, THE PRESS; REV-CUR1 delta 5): this window, handed to Kept as it is made and at each draw, so the presses read the window on show; Kept holds it weakly, so a... |
| 190 | 3 | `public UserInterface()` |  |
| 194 | 3 | `public UserInterface(Game game)` |  |
| 199 | 8 | `UserInterface(Game game, boolean launched)` | A window on this city, made as a player's launch makes it if launched: LaunchNoteBench's, to see the note on a scratch city (LN1). |
| 209 | 4 | `private void bindMoney()` | The window's static renderers use this city's sign and denomination. |
| 221 | 1 | `boolean launched()` | Whether this window is a player's launch (TOUR1): the founding screen's quick start opens its Random spot only in one, so no bench waits on a globe measure it did not ask for. |
| 228 | 3 | `void offerTour()` | The tutorial offered (TOUR1), as a city just founded opens: only in a player's window (launched()) and only while FirstHour.OFFERED, never in a replay. |

### THE RECEIPT INDICATOR (lines 272-304)

### THE THEME (lines 305-487)

| line | len | member | says |
|---:|---:|---|---|
| 341 | 115 | `void applyTheme(Scene target)` |  |
| 479 | 8 | `void forgetChrome()` | Every kept node of the chrome let go: the next draw of the header, the envelope and the rail makes them all new. |

### THE CLOCK (lines 488-1283)

| line | len | member | says |
|---:|---:|---|---|
| 544 | 3 | `boolean countsUp()` | Whether a figure counts up to a month that lands now: the clock is paused (a month stepped by hand still counts), or runs no faster than COUNT_UP_TOP. |
| 623 | 639 | `public void start(Stage primaryStage)` |  |
| 1268 | 3 | `void opening(boolean noteOn)` | The window's first screen: the launch note when the switch is on and a player's launch made this window (LaunchNote.shows), else the main menu (LN1). |
| 1280 | 3 | `void clearMenu(String screen, Runnable again)` | Clears the menu area and refreshes the construction panel, for a screen that is built afresh at every draw: since KP7 only the menu's own screens (isGameMenu(): the main menu, Save, Load, Settings, Credits, the foundi... |

### A KEPT SCREEN (study UP4, 0.8.26; docs/studies/spec-screens-in-place.md). (lines 1284-1551)

| line | len | member | says |
|---:|---:|---|---|
| 1306 | 27 | `void keepMenu(String screen, Runnable again, Kept.Pool pool, Runnable page)` | Draws a kept screen: its page code run as a Kept draw from the screen's pool - over last time's nodes when the same screen is redrawn, afresh on arrival (the rail's own tab, pressed, arrives afresh: it goes to the top). |
| 1335 | 6 | `void setPage(javafx.scene.Node...nodes)` | The page's top nodes put in the menu column: left alone when they are already the ones there (a kept redraw). |
| 1347 | 188 | `void clearMenu(String screen, Runnable again, boolean keepPage)` | clearMenu, and for a kept screen's redraw (keepPage, the same screen again) everything but the page: the chrome is refreshed and the screen's bookkeeping kept, but nothing is emptied, held or settled, since the page i... |

### A WHEEL NOTCH IS WORTH THE SAME EVERY TIME (lines 1552-2087)

| line | len | member | says |
|---:|---:|---|---|
| 1598 | 5 | `void redraw()` | Draw the screen that is showing, again, in place - the same call the clock makes after a month. |
| 1607 | 1 | `private static String unitsOf(Game g)` |  |
| 1610 | 33 | `boolean dropDraftsIfUnitsMoved()` | Money typed and not yet sent (Borrow, Trade, Policy, the fund's transfer, ticket and loans, a buyback's face) is cleared when a reform has moved the units under it, never to be sent in the new one (REV-CUR1 13, delta ... |
| 1649 | 17 | `private void dropStaleDrafts()` | A sum put back after the units moved - by a press held across the reform and let go on the page drawn before it, a preset, a step, a door or a toggle (REV-CUR1 delta 4, 3 and 4) - is of the old money (MoneyDraft): dro... |
| 1668 | 1 | `Runnable screenAgain()` | How the screen on show is drawn again (clearMenu's `again`): what the tour puts back when it ends (TOUR1), as Continue puts back the screen Esc was pressed on. |
| 1682 | 3 | `static boolean isGameMenu(String screen)` | The screens that are ABOUT the game rather than in it. |
| 1710 | 3 | `private javafx.scene.control.ScrollPane keptScroller(String key, javafx.scene.Node content)` | A scroller inside a screen, which remembers where it was while you stay. |
| 1727 | 3 | `private javafx.scene.control.ScrollPane keptScrollerFromBottom(String key, javafx.scene.Node content)` | The same, remembering the distance from the BOTTOM rather than the fraction - for a page whose top half changes height under the player. |
| 1732 | 4 | `javafx.scene.control.ScrollPane keptPanelScroller(String key, javafx.scene.Node content)` | A scroller in one of the side panels, which always remembers. |
| 1744 | 9 | `private javafx.scene.control.ScrollPane remembering(java.util.Map<String, Double> where, String key, javafx.scene.Node content,...` | A ScrollPane that files its own position under a name and comes back to it. |
| 1759 | 4 | `javafx.scene.control.ScrollPane keptScroller(java.util.Map<String, Double> where, String key, javafx.scene.Node content)` | A scroller in a panel that is drawn kept (UP2): the one the last draw made, given its content - which is the same node when its box is kept too, so it keeps its position by itself - and the position of the map put on ... |
| 1768 | 11 | `javafx.scene.control.ScrollPane keptScroller(java.util.Map<String, Double> where, String key, javafx.scene.Node content, boolea...` | ...and, with `fromBottom`, the kept form of keptScrollerFromBottom(): City History's page (KP1), whose position is the distance from the bottom, put on a scroller that is new only. |
| 1781 | 23 | `private void remember(javafx.scene.control.ScrollPane scroller, java.util.Map<String, Double> where, String key, boolean fromBo...` | The position under a name: written as the scroller moves, and put back on a new one. |
| 1806 | 6 | `private static double scrollSpan(javafx.scene.control.ScrollPane scroller)` | How far a scroller's content can travel, in pixels, as laid out right now. |
| 1842 | 3 | `private static void restoreScroll(javafx.scene.control.ScrollPane scroller, double to)` | Put it back, and put it back BEFORE anything is painted. |
| 1851 | 113 | `private static void restoreScroll(javafx.scene.control.ScrollPane scroller, java.util.function.DoubleSupplier target)` | The same, with the position asked for afresh at each of the three attempts - so a caller keeping pixels rather than a fraction can turn them into a fraction of the height the page actually has by then. |
| 1990 | 35 | `private double pageSpan(javafx.scene.Node page)` | How far the page can travel: what the content WANTS to be, less the viewport. |
| 2035 | 14 | `private void wheelToPage(javafx.scene.input.ScrollEvent wheel)` | A wheel turn nothing else wanted, spent on the page. |
| 2070 | 11 | `private void scrollPageBy(double deltaY, double span)` | Move the page by one wheel event's worth, with a floor under the FIRST event of a gesture and the rest taken as they come. |

### THE HEADER (0.7.21) (lines 2088-2681)

| line | len | member | says |
|---:|---:|---|---|
| 2217 | 10 | `static VBox constructionPanelBox()` | The construction panel's box, empty and styled. |
| 2237 | 8 | `static VBox cityPanelBox()` | The city panel's box, empty and styled. |
| 2252 | 20 | **type** `private static final class CityPane extends BorderPane` | Leave room for a panel, the console and the map controls beside it. |
| 2255 | 4 | `CityPane()` _(in UserInterface.CityPane)_ |  |
| 2260 | 11 | `public void resize(double w, double h)` _(in UserInterface.CityPane)_ |  |
| 2275 | 17 | **type** `private static final class CityHeader extends HBox` | When the order count or the treasury grows, fit the strip alone. |
| 2278 | 5 | `CityHeader()` _(in UserInterface.CityHeader)_ |  |
| 2284 | 7 | `public void resize(double w, double h)` _(in UserInterface.CityHeader)_ |  |
| 2294 | 10 | `static HBox headerBox()` | The header's box, empty and styled: start() puts it across the window's top and KeptBench in a scene of its own. |
| 2306 | 12 | `static VBox railBox()` | The rail's box, empty and styled: start() puts it at the window's left and KeptBench in a scene of its own. |
| 2324 | 10 | `static void dropFocusIn(javafx.scene.Node container)` | A node of the chrome that had the focus loses it, as it did when the chrome was rebuilt under it: a play button, a speed arrow or a tile clicked keeps no focus ring now that its node survives the redraw, and the keys ... |
| 2341 | 4 | `void refreshHeader()` | The header, drawn kept (UP2): the clock, the money block, the five tiles, the rating and the inbox. |
| 2346 | 20 | `private void drawHeader()` |  |
| 2371 | 5 | `private String realGdpLine()` | The GDP tile's line in real 2015 US$ (D29, WN6), where the city has the world market and so nations to compare with. |
| 2388 | 19 | **type** `record Headline(String label, String area, String value, String valueTone, String[] change, String changeTo...` | One tile, as the header draws it. |
| 2392 | 4 | `Headline(String label, String area, String value, String valueTone, String[] change, String changeTone, String tip, String more...` _(in UserInterface.Headline)_ |  |
| 2398 | 3 | `Headline footed(String colour)` _(in UserInterface.Headline)_ | The same tile with the foot an alert gives it. |
| 2403 | 3 | `Headline shortened(String words)` _(in UserInterface.Headline)_ | The same tile with its figure's shorter wording. |
| 2413 | 1 | `private static String[] words(String...longestFirst)` | A change line, longest wording first: the tile shows the longest that fits its width (HeadlineTile), so a line is shortened and never cut (0.7.24). |
| 2425 | 3 | `public static double[] sparkSeries(HistorySave h, String key)` | The series a header tile's sparkline draws (UP2): the last SPARK_MONTHS months of the line City History draws for the tile's key, and no more of the history than that. |
| 2436 | 3 | `static String firstRateFigure(boolean based, int months, boolean narrow)` | The INFLATION tile's figure before the first rate: FIRST_RATE (FIRST_RATE_NARROW where asked) and the months, with a ~ while the basket is not yet fixed (a month with no shopping does not count). |
| 2453 | 189 | `private List<Headline> headlines()` | The five, in the mockups' order: people, output, prices, work, the price of money - TREASURY is its own block since 0.7.24 (moneyBlock()). |
| 2655 | 26 | `private String treasuryWhy(double income, double moved)` | The money block's (i) - the TREASURY tile's until 0.7.24: the three figures, EARNED, SURPLUS and BANKED (0.7.31's names, the same on the Government tab), and why they differ. |

### THE MONEY BLOCK (0.7.24) (lines 2682-3206)

| line | len | member | says |
|---:|---:|---|---|
| 2710 | 65 | `private Region moneyBlock()` | The cash at its own size, what the month EARNED under it (not how far the month moved the cash: see above), and a door to Finances. |
| 2787 | 36 | `private String moneyWhy(DebtManager market, ForeignAccounts fx)` | The rate tile's (i): the price of money three ways (0.7.4) - Jerus: "the bank rate, the central bank rate, both should be shown, as well as the rate you borrow in" - and the currency both ways, against its parity. |
| 2832 | 21 | `private Region headlineTile(Headline t)` | One tile (0.7.24, the mockups' shape): its label in its area's colour and a small sparkline on the top row, the figure under them, and the change line across the tile's whole width - in the longest of its wordings tha... |
| 2855 | 8 | `private void openHeadline(Headline t)` | What a tile's click opens: GDP its own page, Sectors' The economy (UX20; it was Government's Output) - which has its door to the line in City History - and the others their line in City History. |
| 2876 | 4 | `private void openHistory(String[] keys)` | Opens City History with these lines picked: the tiles' click. |
| 2890 | 121 | **type** `static final class Sparkline extends Region` | A tile's sparkline: the last SPARK_MONTHS of its series, a month a point, the months recorded as nothing (NaN) left out; a faint fill under the line and a dot on the latest month, in its area's colour. |
| 2901 | 7 | `Sparkline()` _(in UserInterface.Sparkline)_ | A sparkline with no series yet, told its figures by set() (the header's tiles keep theirs, UP2). |
| 2909 | 4 | `Sparkline(double[] series, List<Integer> months, String colour)` _(in UserInterface.Sparkline)_ |  |
| 2919 | 31 | `void set(double[] series, List<Integer> months, String colour)` _(in UserInterface.Sparkline)_ | The line told its figures: the points, the months they sit at and the colour. |
| 2951 | 5 | `protected void layoutChildren()` _(in UserInterface.Sparkline)_ |  |
| 2957 | 53 | `private void paint(double w, double h)` _(in UserInterface.Sparkline)_ |  |
| 3018 | 102 | `private HBox clockBlock(boolean inCity)` | The clock, docked at the header's left (0.7.21): the play button, the date, the month's figure and the speed - and why the clock stopped itself, when it did. |
| 3122 | 16 | `private Label speedArrow(String glyph, int step)` | One of the speed's two arrows: a rung down or up the ladder, the reading changed in place. |
| 3140 | 36 | `private HBox ratingAndInbox(boolean inCity)` | The credit rating's chip and the inbox's envelope, at the header's right ("Needs you" stood by them from 0.7.24 until the alert row, UX3). |
| 3181 | 16 | `private Label menuButton()` | The strip's Menu (UX2; the rail's foot from 0.7.21, where it replaced the gear): the game menu, lit while it is open. |
| 3199 | 7 | `static String ratingColour(String rating)` | A rating's verdict: investment grade is good, BB and B a watch, below that bad. |

### THE INFLATION TILE'S WORDS (0.7.45), pure for the probe (lines 3207-3337)

| line | len | member | says |
|---:|---:|---|---|
| 3215 | 10 | `static String[] anchorLine(Game g)` | The INFLATION tile's line, longest first: what people expect inflation to be and how far they believe the bank - "expect 2.2% · trust 82%", "exp 2.2% · 82%", "exp 2.2%" - and before the basket is based, when everyone ... |
| 3227 | 7 | `private static String[] yearly(boolean rate, String[] line)` | "a year" ahead of the longest wording where the rate is a year's (UX23): said in the line, which gives way when the strip is tight, not in the figure, which never does. |
| 3236 | 4 | `static String anchorTone(Game g)` | ...its tone: NEEDS YOU's PRICES row - plain at rest, amber in a month trust fell, red when it fell under half. |
| 3242 | 17 | `static String inflationTip(Game g, String off)` | ...its tooltip: the year's rate, how far off the target (`off`, the old line, or null with no rate yet), what people expect and why, and the level. |
| 3261 | 27 | `static String inflationMore(Game g)` | ...and its (i): the figure's colours, the trust paragraph, and before the first rate when it comes. |
| 3290 | 8 | `static String ordinal(int n)` | "sixtieth", "twenty-fourth": a month's share of the way, as the (i) says it. |
| 3314 | 6 | `static String inflationColour(double inflation, double target)` | Good near the player's target, amber off it, red once prices run past it or collapse. |
| 3322 | 5 | `private static String rateColour(ForeignAccounts fx)` | Secondary grey near parity, amber past ForeignAccounts.PARITY_WATCH either side, red past PARITY_FAR (0.7.35: the one parity rule; a pinned rate is grey). |

### THE MAIN MENU (0.7.21) (lines 3338-3583)

| line | len | member | says |
|---:|---:|---|---|
| 3385 | 45 | `private void showTitleLayer(boolean show, boolean dim, boolean keep)` | The title layer shown or taken away, and emptied for the screen about to draw on it. |
| 3432 | 1 | `StackPane titleContent()` | Where the main menu and the founding screen put what they draw, and menuPage() its panel (0.7.22). |
| 3445 | 10 | `private static boolean coldMenu(String screen)` | The menu's own screens, which draw over the backdrop while no city is open. |
| 3457 | 21 | `VBox menuPage()` | Where one of those screens draws: the middle column in a city; a panel over the backdrop, centred and scrolling if it must, when none is open. |
| 3490 | 72 | `static void drawBackdrop(javafx.scene.canvas.GraphicsContext g, double w, double h)` | The backdrop: the city's line rising behind a skyline of flat blocks, a few of their windows lit in the four area colours. |
| 3564 | 1 | **type** `private record KnownSave(long modified, long size, SaveHeader header)` | A save's header, kept while its file is unchanged, so the menu can read eleven slots without parsing eleven files every time it opens. |
| 3568 | 15 | `SaveHeader headerOf(int slot)` | A slot's header, read again only when its file has changed; null for an empty or unreadable slot. |

### ONE EARTH, AND A SEPARATE PAUSE BOX (GLB1-A) (lines 3584-3963)

| line | len | member | says |
|---:|---:|---|---|
| 3589 | 8 | `void showMainMenu()` |  |
| 3599 | 6 | `void returnToGlobe()` | Leave the replay or the pause box directly, without taking the outgoing page for a city. |
| 3606 | 5 | `private void drawMainMenu()` |  |
| 3612 | 6 | `private void resumeCity()` |  |
| 3619 | 57 | `private void pauseBox()` |  |
| 3677 | 67 | `private void globeMenu()` |  |
| 3745 | 10 | `private static Button footLink(String words, Runnable action)` |  |
| 3757 | 56 | `private void cityMenu(SavedPlaces.City city, MenuGlobe globe)` | The globe remains behind a city without a picture, including every save made before GLB1. |
| 3814 | 18 | `private void placeColumn(VBox column, Label line, HBox foot)` |  |
| 3841 | 5 | `boolean anySaveFile()` | Whether the save folder holds a save file in any slot, the autosave included, readable here or not (TOUR2): a player with one, even one too old to load, is not new. |
| 3881 | 11 | `static void tightenMenu(VBox column, Label line, double gaps, double faces)` | The menu's column at two shares of closed, each from 0 (the mockups') to 1 (the least): its gaps and the strapline's foot, then its buttons' height and padding (SCW1, MFT1). |
| 3900 | 1 | `private Button menuButton(String text, String under, boolean primary)` | One of the menu's buttons: a word, and under the primary one what it goes back to. |
| 3903 | 26 | `private Button menuButton(String text, String under, boolean primary, boolean big)` | ...or, big, a new player's first button: the tutorial's, really visible (TOUR2). |
| 3931 | 32 | **type** `private static final class MenuButton extends Button` | The menu's face keeps its fitted padding when the pointer changes its colour. |
| 3938 | 7 | `MenuButton(boolean primary, double face)` _(in UserInterface.MenuButton)_ |  |
| 3946 | 6 | `void setVerticalPadding(double value)` _(in UserInterface.MenuButton)_ |  |
| 3953 | 9 | `private void paint()` _(in UserInterface.MenuButton)_ |  |

### THE SAVE SYSTEM (lines 3964-4324)

| line | len | member | says |
|---:|---:|---|---|
| 3980 | 3 | `private String slotSummary(int slot)` | One line describing what is in a slot, or that it is empty. |
| 3984 | 33 | `private String slotSummary(int slot, SaveHeader header)` |  |
| 4018 | 3 | `private String slotTitle(int slot)` |  |
| 4022 | 12 | `private String slotTitle(int slot, SaveHeader header)` |  |
| 4036 | 32 | `private VBox slotRow(int slot, java.util.function.IntConsumer onPick, boolean disableEmpty)` | A slot row: the label on the button, the city underneath it. |
| 4069 | 25 | `void showSavingMenu()` |  |
| 4101 | 41 | `private void showSaveSlotConfirm(int slot)` | Confirms one slot, and takes the optional name. |
| 4143 | 22 | `private void showLoadMenu()` |  |
| 4166 | 9 | `private void loadSlot(int slot)` |  |
| 4177 | 11 | `private void autosaveOverCity()` | (SVS1 REV #1) Load's autosave with a city open: save the city to a numbered slot first, load without saving, or cancel. |
| 4193 | 16 | `private void saveThenLoad(int slot)` | (SVS1 REV #1) The city in play saved to numbered slot {@code slot}, then the autosave loaded - only once that save landed whole. |
| 4211 | 3 | `private static String notWhole(int slot, GameFiles.Result saved)` | (SVS1 REV round 2 #9) A numbered Save that is not whole, in its message's terms: a city that landed without its history was saved. |
| 4215 | 29 | `private void loadSlotNow(int slot)` |  |
| 4252 | 13 | `void openCity()` | Where a city opens. |
| 4277 | 47 | `private void anotherCity()` | Another city has just replaced the one on screen - founded, or loaded (0.7.20): its toasts and its purchases are not this one's. |

### WHAT THE WINDOW MAY KEEP OF A CITY (NGR1, 2026-11-30) (lines 4325-4400)

| line | len | member | says |
|---:|---:|---|---|
| 4346 | 26 | `private void leaveTheLastCity()` | The player has opened another city - a founding, or a load that went through: nothing half made of the last one is this one's. |
| 4374 | 1 | `void foundCity(Founding choices)` | The founding screen's last step with no promises (a harness's or a picture's founding): the city as founded, nothing promised. |
| 4383 | 17 | `void foundCity(Founding choices, Map<String, Double> promises)` | The founding page's last step: found the city as chosen, put the promises its second step made on it, and open it (GLB1-B). |

### THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) (lines 4401-4553)

| line | len | member | says |
|---:|---:|---|---|
| 4427 | 8 | `private void saveInBackground(int slot, String slotName)` |  |
| 4437 | 17 | `private void saveLanded(int ticket, int slot, GameFiles.Result result)` | The writer's report, on the FX thread: an older Save's is ignored; the page, if it is showing, is filled in place. |
| 4455 | 26 | `private void showSaveResult()` |  |
| 4483 | 47 | `private void fillSaveResult()` | Sets the three lines from saveLanded (null while the Save is in the writer); every value is set on both sides. |
| 4544 | 9 | `private void toggleFullScreen()` | In and out of full screen, and remembered. |

### QUIT ASKS FIRST (0.7.20) (lines 4554-4627)

| line | len | member | says |
|---:|---:|---|---|
| 4570 | 31 | `void showQuitDialog()` |  |
| 4603 | 7 | `private void openDialog(StackPane layer, List<Button> buttons)` | Both confirmations start on their safe button and take over keyboard focus until closed. |
| 4616 | 1 | `boolean exitAsked()` | Whether a question is up that an exit may be waiting on: the quit question, an exit's saving card or the card of its failure, a confirmation. |
| 4619 | 8 | `void closeQuitDialog()` | Close the dialog that is up, Quit's or a confirmation: Cancel, or Esc. |

### THE EXIT THAT COULD NOT SAVE, AND THE CITY THAT ASKS FIRST (SVS1, 2026-12-16) (lines 4628-4992)

| line | len | member | says |
|---:|---:|---|---|
| 4676 | 3 | `private Game realCity()` | The city the exits save: the real one while a replay's throwaway copy is on screen (as stop() always picked it), or null before one exists. |
| 4681 | 12 | `private Button cardButton(String text, boolean costly, Runnable then)` | A card's button: closes the card, then does {@code then} (nothing for Cancel); {@code costly} is the alarm colour and never the first focus. |
| 4695 | 36 | `private void showCard(String headline, String text, Button...buttons)` | A card over the window: a headline, a text, buttons left to right as given; it replaces any dialog that is up. |
| 4733 | 3 | `private void quitNow()` | Quit's action: the autosave handed to the writer, then the exit once it landed - or the card of what to do when it did not. |
| 4738 | 7 | `private void closeRequested(javafx.stage.WindowEvent e)` | The window's close (the stage's close request): the real city autosaves as Quit saves it, and the window goes only once that landed. |
| 4750 | 14 | `private void exitSave(boolean close)` | (SVS1 REV #11) An exit's autosave handed to the writer, the window never waiting for it: "Saving <city>..." is up until it reports, with Cancel (play on; the save carries on) and Quit without saving. |
| 4766 | 27 | `private void exitSaved(boolean close, int ticket, Game city, NightPictures last, GameFiles.Result result)` | (SVS1 REV #11, #17) An exit's save reported, on this thread: the exit, the card of a refusal, or a numbered Save's failure first. |
| 4795 | 11 | `private void exitGoesAhead(boolean close, NightPictures last)` | (SVS1 REV #11) The exit's save landed: Quit closes the input log and exits; the close lets stop() finish the picture without saving again. |
| 4808 | 5 | `private void quitWithoutSaving()` | (SVS1 REV #11) Quit without saving: the pictures end, the input log closes, and the game goes. |
| 4815 | 12 | `private void exitNotSaved(GameFiles.Result failed, boolean close)` | What an exit that could not save says, and what the player may do about it: Try again only where a retry can mend it. |
| 4829 | 5 | `private void heldFailureShown()` | (SVS1) An exit given up while its save was in the writer: a numbered Save that failed meanwhile, held back for that exit, is shown now. |
| 4836 | 8 | `private void showSaving(String city, boolean exit)` | (SVS1 REV #11) The card while a save is in the writer: Cancel plays on (the save carries on); an exit's also has Quit without saving. |
| 4846 | 5 | `private boolean stillAsked(int ticket)` | (SVS1 REV #11) Whether the save with this number is the one the saving card still waits for: not cancelled, not replaced. |
| 4853 | 3 | `private boolean exitWaiting()` | (SVS1 REV #17) Whether an exit's save is in the writer, its saving card up. |
| 4867 | 1 | **type** `private record SaveReport(int key, GameFiles.Result result)` | (SVS1 REV #11) A save's report as the writer posts it: the number of the step it ends, and what the save did. |
| 4884 | 4 | `private java.util.function.Consumer<GameFiles.Result> whenReported(java.util.function.Consumer<GameFiles.Result> then)` | (SVS1 REV #11) The writer's callback for a save handed over now: its report goes to the mailbox, and {@code then} runs with it on this thread. |
| 4898 | 6 | `private int keepStep(java.util.function.Consumer<GameFiles.Result> then)` | (SVS1 REV #11) {@code then} kept to run on this thread when its report comes, and the number it is kept under. |
| 4906 | 3 | `private static java.util.function.Consumer<GameFiles.Result> reportTo(java.util.Queue<SaveReport> mailbox, int key)` | (SVS1 REV #11) The callback the writer's thread runs: the report put in the mailbox, nothing else. |
| 4911 | 7 | `private void takeReports()` | (SVS1 REV #11) The reports posted so far, taken in the writer's order, each running its step. |
| 4924 | 23 | `private void beforeAnotherCity(Runnable proceed)` | A New city or a Load is about to replace the city in play: it is autosaved first, so the autosave holds its latest month (a refusal asks whether to leave it), and when the autosave then holds a city no numbered slot h... |
| 4949 | 43 | `private void keepTheAutosave(Runnable proceed)` | The autosave's only copy of a city, offered a numbered slot before another city replaces it; {@code proceed} when nothing is in the way. |

### THE ONE COPY (SVS1, 2026-12-16) (lines 4993-5027)

| line | len | member | says |
|---:|---:|---|---|
| 5008 | 19 | `private void showAlreadyRunning(Stage window)` |  |

### A CONFIRMATION, WITH THE MONEY IN IT (0.7.22) (lines 5028-5097)

| line | len | member | says |
|---:|---:|---|---|
| 5040 | 57 | `void confirm(String ask, String why, java.util.List<String[]> lines, String yesText, Runnable yes)` |  |

### EVERY TOOLTIP, DRESSED ONCE (0.7.20) (lines 5098-5140)

| line | len | member | says |
|---:|---:|---|---|
| 5120 | 13 | `private void dressTooltips()` |  |
| 5135 | 5 | `static void hideTooltips()` | Every tooltip showing, put away - so one is not left hanging over the menu Esc opens. |

### SETTINGS. (lines 5141-5253)

| line | len | member | says |
|---:|---:|---|---|
| 5149 | 104 | `void showSettingsMenu()` |  |

### the Credits page (CR1, 2026-11-09) (lines 5254-5392)

| line | len | member | says |
|---:|---:|---|---|
| 5263 | 37 | `private void showCreditsMenu()` | The Credits page: the data's, fonts', icons' and libraries' notices and licences in full, each as Credits reads it from the jar (the game is sold, and those licences ask that the credit reach the player). |
| 5317 | 35 | `private VBox volumeRow(String label, int value, String what, java.util.function.IntConsumer set)` | A volume (SND1): its name, a slider from 0 to 100 in VOLUME_STEPs and the figure, what it is under them. |
| 5354 | 4 | `private void keepVolume()` | A volume let go: kept on disk, and a click at the new level. |
| 5363 | 29 | `private VBox toggleRow(String label, boolean on, String what, Runnable flip)` | A setting: what it is, what it does, and a switch that says which way it is set without having to read the word next to it. |

### THE MAIN SCREEN IS GONE, AND THAT IS THE POINT. (lines 5393-5415)

### ECONOMY IS GONE, AND IT SPLIT IN TWO. (lines 5416-5432)

### THE SCROLLER (lines 5433-5516)

| line | len | member | says |
|---:|---:|---|---|
| 5448 | 3 | `javafx.scene.control.ScrollPane scrolled(VBox column)` | A left-aligned column inside a scroll pane, which these screens all want. |
| 5459 | 3 | `javafx.scene.control.ScrollPane scrolled(VBox column, double chrome)` | this scroller - a title alone is about 150; a title with a vitals bar and two strips pinned over it is a good deal more, and getting it wrong is a scrollbar that appears when there is nothing to scroll. |
| 5468 | 45 | `javafx.scene.control.ScrollPane scrolled(VBox column, double chrome, boolean fromBottom)` | The same, with the position kept from the bottom of the page instead of as a fraction (fromBottom) - for a page that grows and shrinks ABOVE the controls the player is using; see keptScrollerFromBottom. |

### WHAT THE HARNESS READS. BuildMenuCheck sits in the model package and (lines 5517-5540)

| line | len | member | says |
|---:|---:|---|---|
| 5525 | 1 | `public List<String> whatItDoes(BuildingsTemplate t)` |  |
| 5526 | 1 | `public List<String> whatCareItGives(BuildingsTemplate t)` |  |
| 5527 | 1 | `public String jobLabel(JobType job)` |  |
| 5530 | 6 | `public List<String> buildPages()` | Build's pages as the window names them: where it opens (BuildScreen.BUILD_HOME), then the strip's categories in order. |
| 5538 | 1 | `public String buildOpensOn()` | The page Build opens on in this window now: the Overview, until the player opens a category (0.7.24). |

### SIMULATE MULTIPLE MONTHS (lines 5541-5969)

| line | len | member | says |
|---:|---:|---|---|
| 5549 | 54 | `private void showSimulateMonthsMenu()` |  |
| 5615 | 225 | `private void showSimulateResultMenu(int requested, int completed)` | What happened while the player was not watching. |
| 5842 | 10 | `private void addSkipLine(VBox section, String label, double start, double end, double change, boolean isMoney)` | "Population  192 -> 664  (+472)", coloured by direction. |
| 5861 | 20 | `private void addChangeLine(VBox section, String label, double change, boolean isMoney, boolean higherIsBetter)` | A signed change, coloured by whether it is good news. |
| 5883 | 3 | `void showSectorReport(String title, VBox column, Runnable back)` | Shared scaffolding for the sector report screens - of which none is left: Household money, the last, became a page of its own in 0.7.27, and nothing calls this now. |
| 5893 | 75 | `void showSectorReport(String title, VBox column, Runnable back, Button extra)` | somewhere else - e.g. the industrial report linking to its financial statements. |

### THE FRAME FOLDS AWAY (0.7.24) (lines 5970-6132)

| line | len | member | says |
|---:|---:|---|---|
| 5998 | 3 | `public void openBorrowTicket()` | The borrow ticket opened over the map (UX15; BorrowTicket): the one method a console's Borrow calls, and Finances' "Quick borrow". |
| 6003 | 4 | `public void openBorrowFor(ham.citybuildersim.Borrowing.Ask ask, int epoch)` | Finances' Borrow, At home, opened on a whole ask taken (UX16): Build's funding page's "More ways to borrow", the gap filled in as a bond's sale that raises it. |
| 6012 | 8 | `void toastsOver(double tall)` | The toasts stand over what lies at the stage's foot, `tall` pixels of it: the borrow ticket while it is out, the bottom console where it reaches their corner (UXE1); nothing for none. |
| 6022 | 3 | `double toastsLifted()` | How far over the stage's foot the toasts stand lifted (BorrowBench, ToastRoom). |
| 6027 | 10 | `private void placeFrame()` | The construction panel and its tab, shown as the player left them - and none of it on the menus - and the frame. |
| 6039 | 1 | `boolean narrowNow()` | Whether the page on show is drawn in its narrow form, in the panel beside the map (UX10; Frame.inPanel()); a window with no frame, a bench's, draws the form its bench asks for. |
| 6049 | 3 | `Object inputMeaning()` | What a held arrow or a second click on the same node means now, as one reading the input fence compares (InputFence, TOUR2): where it reads differently, the arrow's repeats, or the second click, act on nothing. |
| 6064 | 6 | `static HBox constructionTabBox()` | The building chip, empty: the construction panel's door in the strip (UX2; the panel's fold on the stage's right edge, 44 wide, until then), its parts in a row (refreshConstructionTab()). |
| 6081 | 4 | `void refreshConstructionTab(boolean inCity, boolean open)` | The tab the construction panel folds to, drawn kept (UP7; tabPool): a crane, how many sites, and the words down it. |
| 6089 | 43 | `private void drawConstructionTab(boolean inCity, boolean open)` |  |

### CONSTRUCTION PANEL (lines 6133-6508)

| line | len | member | says |
|---:|---:|---|---|
| 6158 | 6 | `void refreshConstructionPanel()` | The construction panel, drawn kept (UP2): the nodes the last draw made, with this month's sites set on them (sitesPool). |
| 6165 | 7 | `private void drawConstructionPanel()` |  |
| 6173 | 21 | `private HBox constructionHead()` |  |
| 6196 | 67 | `private void constructionBody(List<javafx.scene.Node> into, BuildingManager buildingManager)` | ...and what is under the head: the output, the sites or the idle line, the logs. |
| 6264 | 37 | `private void constructionSites(List<javafx.scene.Node> into, BuildingManager buildingManager, List<BuildingsStacks> sites, int ...` |  |
| 6303 | 55 | `private VBox siteRow(BuildingsStacks site, BuildingManager.Plan pacePlan)` | One site's row: its name, its bar, and its months. |
| 6360 | 8 | `static Region areaSwatch(String colour, double size)` | A small square in an area's colour, before a heading (0.7.21): the pages' titles' swatch, smaller. |
| 6382 | 11 | `private void addDemolitionLog(List<javafx.scene.Node> into)` | What the city has lost lately, under what it is building. |
| 6394 | 49 | `private javafx.scene.Node demolishedLog(List<javafx.scene.Node> into, java.util.List<DemolitionLog.Entry> lost)` |  |
| 6456 | 13 | `private void addBuildLog(List<javafx.scene.Node> into)` | What the city has GAINED lately, above what it has lost. |
| 6470 | 37 | `private javafx.scene.Node builtLog(List<javafx.scene.Node> into, java.util.List<BuildLog.Entry> built)` |  |

### THE RAIL (lines 6509-6791)

| line | len | member | says |
|---:|---:|---|---|
| 6550 | 1 | **type** `private record Tab(String key, String svg, String label, String name, Runnable go)` | One destination. |
| 6557 | 14 | `static String areaOf(String key)` | Which of the four areas a rail key is in (0.7.21): building and land, people and services, business and trade, money and policy. |
| 6578 | 16 | `Label pageTitle(String text)` | A page's title, with its area's swatch before it (0.7.21): a small square in the colour of the rail tab that owns the screen showing, as the mockups set the title. |
| 6625 | 56 | `private Tab[] tabs()` | The rail, in the order a city is actually run. |
| 6692 | 60 | `String tabFor(String screen)` | Which tab owns the screen that is showing. |
| 6758 | 7 | `void refreshTabRail()` | The rail, drawn kept (UP2): the twelve destinations, the gap, the minimap and Menu. |
| 6766 | 14 | `private void drawTabRail()` |  |
| 6787 | 4 | `void openMapOn(MiniMapFrame.Box frame)` | The minimap's click (0.7.134): the land office, as its rail button opens it, and its map over the window on the minimap's frame - the city's built-up ground (MiniMapFrame.frame(); none yet, as Expand opens it). |

### THE RAIL GOES TO THE TOP OF ITS SECTION, NOT TO WHERE YOU LEFT OFF (lines 6792-7030)

| line | len | member | says |
|---:|---:|---|---|
| 6840 | 5 | `private void goHome(Tab tab)` | Press a tab: forget where you were inside it - Build's category apart, since 0.7.20 - and land at the top. |
| 6867 | 27 | `private void resetSection(String key)` | A section's own idea of where you were, forgotten. |
| 6900 | 34 | `Runnable sectionsAgain()` | Every selection resetSection forgets, and Build's category, which the rail keeps, as they stand now: run, it puts them back (TOUR2, REV-TOUR2 1 and 8). |
| 6936 | 4 | `void openHome(String key)` | A rail page opened at its home, Build on its Overview though the rail keeps Build's category: the tour's cards (TOUR2, REV-TOUR2 1). |
| 6966 | 64 | `private VBox railButton(String svg, String label, String name, String area, boolean active, Runnable go)` | One button on the rail: its icon over its name (0.7.21). |

### THE INBOX (lines 7031-7076)

| line | len | member | says |
|---:|---:|---|---|
| 7064 | 12 | `void refreshInbox()` | The envelope and the toasts. |

### the envelope (lines 7077-7326)

| line | len | member | says |
|---:|---:|---|---|
| 7084 | 5 | `void refreshInboxButton()` |  |
| 7090 | 54 | `private void drawInboxButton()` |  |
| 7158 | 69 | `VBox noticeRow(Notice notice)` | One notice: its title, and its body when it is unfolded. |
| 7228 | 22 | `String dealLabel(String key)` |  |
| 7260 | 55 | `void deal(Notice notice)` | Take the player to the control that answers it. |
| 7317 | 9 | `void openLandmass(int island)` | The card that would link a landmass: its bridge's or its port's, or the land office where the shore must be bought first. |

### AN ALERT DISMISSED (UX3) (lines 7327-7380)

| line | len | member | says |
|---:|---:|---|---|
| 7336 | 1 | `AlertRow alertRow()` | The alert row. |
| 7339 | 7 | `void dismissAlert(Alerts.Kind kind)` | Puts an alert away until it worsens a step or for a year (Alerts.dismiss()), with the toast that takes it back. |
| 7348 | 5 | `void undismissAlert(Alerts.Kind kind)` | ...and back on the row. |
| 7355 | 25 | `private void toastDismissed(Alerts.Alert a)` | "Dismissed · Streets jammed · Undo", and when it is back. |

### TOASTS (0.7.20) (lines 7381-7508)

| line | len | member | says |
|---:|---:|---|---|
| 7442 | 1 | `int toastLifeCount()` |  |
| 7445 | 4 | `private void stopToastLives()` | The owning window or city is gone: no toast can finish against its old stack. |
| 7451 | 14 | `private void refreshToasts()` | New urgent letters become toasts (an alert's notices are its mark's, UX3); read or settled ones leave the stack. |
| 7470 | 17 | `Label toast(Notice notice)` | One letter's toast: its title, a timer, and a door to the inbox. |
| 7489 | 19 | `private javafx.animation.Animation toastLives(Region toast, double seconds)` | A toast's life started: it stays, fades and leaves the stack; held while the pointer is on it, so it cannot fade under a click. |

### TIME, AND WHAT THE MONTH IS WORTH (lines 7509-7810)

| line | len | member | says |
|---:|---:|---|---|
| 7539 | 77 | `private void startClock()` | Starts the frame loop. |
| 7623 | 10 | `void hearTheMonth()` | The month on show, told to the sound (SND1) as the frame lays it (placeFrame()): an alert red that was not, or a milestone, the People page's own (PeopleScreen.milestone()). |
| 7635 | 5 | `private void drawPaced()` | The clock's redraw of the open screen: begun for the pace, which takes its cost when the layout pass after it is done. |
| 7657 | 12 | `private void holdPresses()` | A PRESS IS NEVER REBUILT AWAY (0.7.40; see the clock's fields): a press anywhere in the window holds the clock's redraw, and the release lets it go once the release - and the click the scene makes of it - has been del... |
| 7674 | 9 | `private void released(javafx.scene.input.MouseEvent e)` | A release heard: its button up at once, and the hold let go once the release, and the click the scene makes of it, are delivered (a runLater, after both) - if no button is down by then: a fresh press before it keeps i... |
| 7690 | 10 | `private void watchPressed(Object target)` |  |
| 7702 | 5 | `private void letAllGo()` | No button is down after all: a move without one, or the window gone from under the pointer. |
| 7709 | 6 | `private static boolean holdsClock(Object target)` | Whether what is pressed, or what it stands on, is something the clock waits for (HOLDS_CLOCK). |
| 7717 | 6 | `private void setPressHeld(boolean held)` | Holds the redraw, or lets it go - and says so on the scene, for TimeChart. |
| 7730 | 4 | `void redrawSoon()` | The open screen redrawn on the next frame no button is held on (0.7.40): for a change made as a press takes the focus - Finances' ask, set as its box is left - which a redraw at once would take from under the release. |
| 7736 | 4 | `static boolean pressHeld(javafx.scene.Node node)` | Whether a mouse button is down in the scene a node is in (0.7.40): what a redraw on a timer waits for. |
| 7748 | 6 | `private void paintDay()` | The day, repainted in place. |
| 7762 | 3 | `private String speedReached()` | The speed's reading between the arrows (UP2, UP7): the speed reached, alone and in amber, in place of the rung, when the months landed over the last two seconds add up to more than a tenth under the rung ("39×" for a ... |
| 7767 | 4 | `private static String speedStyle(boolean amber)` | The reading's style: the figures' face at 11 px, in the header's heading colour at pace and in amber (WARN) when the city is short of the rung. |
| 7787 | 10 | `double speedWidth()` | The reading's width, for ever (UP7): the widest text it can show - every rung's words and every speed ClockPace can say it reached under the top rung - measured once in the label's own font (the figures' face, 11 px),... |
| 7802 | 8 | `void paintSpeed()` | The reading, repainted in place and only where it changes (the words, the colour): no rebuild, and no layout for a figure that is the same. |

### THE CHART OVER THE WHOLE WINDOW (0.7.23) (lines 7811-8020)

| line | len | member | says |
|---:|---:|---|---|
| 7841 | 4 | `void panKeysTo(MapView map)` | ...set, or cleared with null: the map that had them lets go of any key held, whose key-up it would no longer hear (REV-UX2). |
| 7847 | 3 | `private MapView landMap()` | The land office's map with its own head on the ground (the map over the window until UX2), or null: what a replay moves and Follow opens and closes. |
| 7852 | 3 | `private MapView groundMap()` | The plain ground where it is in front of the page or beside the panel, or null: where a click opens a building's card (UX5). |
| 7862 | 3 | `void showChartFullScreen(Region pane, Label clockLine, java.util.function.Consumer<Boolean> leave)` | Lays the chart's pane over the whole window. |
| 7874 | 22 | `void showChartFullScreen(Region pane, Label clockLine, java.util.function.Consumer<Boolean> leave, boolean underHeader)` | ...or, with `underHeader` (MS1, the expanded map's: Jerus, 2026-10-26, "i should be able to see the top part of the screen aka population, gdp, treasury, rate, exchange rate inflation all that i already see"), laid ov... |
| 7904 | 3 | `private double headerHeight()` | The header's height as laid out, never under its own minimum (it has not been laid out before its first pulse). |
| 7909 | 1 | `double chartFullTop()` | How far down the window the overlay starts: the header's height while it lies under it (MapView.fitPane() sizes the canvas to the room under), 0 over the whole window. |
| 7912 | 9 | `private void letGoOfHeader()` | The header's listener removed and the overlay's margin back to none: the pane may be laid again, over all of the window or under it. |
| 7928 | 3 | `private void mapAwayFromHeader()` | A header control that opens a panel under the pane (the inbox's list) takes the map away first (MS1), as another screen's coming does (clearMenu()): the panel would open hidden under it. |
| 7933 | 8 | `void closeChartFullScreen()` | Takes the pane off the window; the screen redraws its page. |
| 7943 | 4 | `private void leaveChartFullScreen(boolean redraw)` | Esc, P or another screen: the screen's own way back, which calls closeChartFullScreen(). |
| 7949 | 1 | `boolean isChartFullScreen()` | Whether a chart has the whole window. |
| 7952 | 1 | `boolean isShowing(String screen)` | Whether this screen - a clearMenu() name, "showHistoryMenu" - is the one on show: a late redraw asks before it draws. |
| 7959 | 4 | `double clockMonths()` | The game's clock in months (0.7.97, batch O13): the month and the share of the next the clock has run - what the map's boats sail on (MapView.BOAT_GAME_MONTHS). |
| 7965 | 4 | `String clockWords()` | The date and what the clock is doing, for a line that stands in for the header: "14 February 2151 · paused". |
| 7971 | 8 | `private static boolean overAChart(Object target)` | Whether a wheel event's target is inside a chart that takes the wheel (TimeChart.WHEEL_OWNER). |
| 7993 | 11 | `private boolean stopIfSomethingHappened()` | Stops the clock when the city has something to say, if the player wants that. |
| 8006 | 14 | `void setClockRunning(boolean run)` | Play, or pause. |

### THE DEMO'S END (CAP1, 2026-12-12). (lines 8021-8067)

| line | len | member | says |
|---:|---:|---|---|
| 8038 | 3 | `private boolean atTheCap()` | Whether the city on show is at the demo build's cap. |
| 8043 | 6 | `private boolean stopAtTheCap()` | At the cap, the clock stopped and the closing screen asked for; false, and nothing done, anywhere else. |
| 8051 | 4 | `void showDemoEnd()` | The closing screen, Continue's way back kept as Esc keeps it (showMainMenu) so "Read the city" returns to the screen it covered. |
| 8057 | 4 | `void backToTheCity()` | Back from the closing screen to the city, on the screen it covered: Continue's way (showMainMenu). |
| 8063 | 4 | `static String speedLabel(int index)` | "0.25×", "1×", "10×" - no trailing zeros on the round ones; the header's speed reads it (0.7.21: "×", the mockups', for "x"). |

### TWELVE PIPS, AND ONE OF THEM MOVED. (lines 8068-8102)

| line | len | member | says |
|---:|---:|---|---|
| 8089 | 13 | `static void popPip(Region pip)` | A quarter second of "that landed", on the figure the month just changed - and since 0.7.26 on the land office's figures the month moved. |

### THE REPLAY AND THE RECORDING (TR1, 2026-10-31) (lines 8103-8637)

| line | len | member | says |
|---:|---:|---|---|
| 8130 | 4 | `ReplayMode replayMode()` | The replay's mode, made when first asked for: the first main menu is drawn in start() before the recorder is, and a harness's window never starts. |
| 8136 | 6 | `private void startReplayAndRecording()` | Called at the end of start(): the recorder listening to this scene. |
| 8148 | 17 | `public void stop()` | The platform calls this as the last window goes: the input log is closed (flushed) with it, and the city is autosaved as Quit autosaves it (UP6), unless a broken skip has suspended autosaves (UP6b). |
| 8172 | 6 | `private NightPictures lastPicture()` | The final save's night picture (GLB1-A), set on the real city before its exit save, which takes it; with no city in play the pictures end and there is none. |
| 8180 | 7 | `private void closeForExit(NightPictures last)` | The exit goes ahead: the input log closed, if one is open, and the final picture finished by a shutdown hook. |
| 8189 | 6 | `private void picturesBack(Game city, NightPictures last)` | (SVS1) An exit save refused, the window stays: the final picture is dropped and the city's pictures carry on as before it. |
| 8201 | 5 | `private void beginPictures()` |  |
| 8207 | 8 | `private void endPictures()` |  |
| 8216 | 8 | `void saveForGlobe()` |  |
| 8226 | 6 | `private NightPictures finalPicture(Game city)` | Cancel the old queue before the last save. |
| 8234 | 3 | `boolean replayOn()` | Whether a replay is on: the game on screen is its throwaway copy. |
| 8239 | 5 | `private boolean replayKey(javafx.scene.input.KeyEvent e, boolean typing)` | A key the replay takes (ReplayMode.key()); false when none is on. |
| 8248 | 4 | `Reenactor reenactor()` |  |
| 8254 | 3 | `boolean typingNow()` | Whether the focus is in a text field: the key handler's `typing`. |
| 8264 | 4 | `boolean escapeOpensMenu()` | Whether Esc would open the game menu now (TR2: Follow drops it then). |
| 8270 | 3 | `boolean pOpensMenu()` | Whether P (not typing) would open the game menu now: it does whenever no dialog is up, and it leaves the full chart on the way. |
| 8275 | 3 | `private double replayClockMonths()` | The clock the map's boats, trains and trucks sail on in a replay (ReplayMode.clockMonths()). |
| 8280 | 3 | `private boolean replayMenu()` | In a replay: the replay's own menu drawn in place of the main menu; false otherwise, and the main menu draws. |
| 8285 | 3 | `void showReplayList()` | The list of recordings. |
| 8290 | 3 | `private void replayRetitle()` | The window's title for a replay, after openCity() has set the city's. |
| 8295 | 3 | `private boolean replayKeepsMap()` | Whether a load in a replay leaves alone the map and its view: the land office's is the next shot's start, and the plain ground's (UX5) the one the sitting's next click is in. |
| 8303 | 8 | `void replayAnotherMonth()` | Another month of the replay's city on screen, loaded whole: as replayAnotherCity(), and the plain ground keeps its view, its card and its lit set, under a page too, as the sitting it replays did from month to month (U... |
| 8313 | 3 | `void replayMapChanged()` | The land office's map redrawn from the copy's new map (a quick step swapped it). |
| 8318 | 8 | `double[] loggedMapView()` | The view the input log keeps, {globe, a, b, scale, roll, plain} (MapView.replayView()): the land office's map's, else the plain ground's where that is in front of the page or beside the panel (UX5), else null. |
| 8328 | 4 | `double[] replayGroundView()` | The plain ground's view as the map reads it, or null while it is not in front. |
| 8334 | 3 | `boolean replayHoldsGround()` | Whether Follow holds the plain ground in front to the view its log has (ReplayMode.holdsGround()): the input re-enacted on it moves no view. |
| 8339 | 6 | `boolean replaySetGroundView(CameraPath.View view)` | A logged view put on the plain ground: false, and nothing done, while it is not in front. |
| 8347 | 3 | `ReplayCamera replayCamera()` | The replay's camera (MapView.replayCamera()), or null when no replay is on. |
| 8352 | 4 | `CameraPath.View expandedMapCameraView()` | The expanded map's view as a camera view (month 0), or null when it is not over the window (MapView.cameraView()). |
| 8358 | 4 | `CameraPath.View expandedMapWhole()` | ...and the widest view the camera flies out to (MapView.cameraWhole()). |
| 8364 | 4 | `void replayWake()` | The expanded map's frames asked for (the camera has a move to make). |
| 8370 | 4 | `void replayCancelMove(ReplayCamera camera)` | A cancelled camera move releases its store now, even when Ready has stopped the map's frames (CM1b). |
| 8376 | 1 | `void replayOpenMap()` | The land office's map over the window on the city, as Expand opens it (the replay's M key). |
| 8379 | 1 | `boolean replayMapOpen()` | Whether the land office's map is over the window (TR2: Follow opens, closes and moves it as the log says). |
| 8382 | 4 | `void replayCloseMap()` | The land office closed back to plain ground, as Esc does it; nothing when buying tools are not open. |
| 8388 | 4 | `void replaySetMapView(CameraPath.View view)` | A logged view put on the expanded map, as the camera puts a view (MapView.replayShowView()); nothing when the map is not over the window or is on the other kind of ground. |
| 8394 | 3 | `String replayTabOf(String screen)` | The rail tab a screen belongs to ("land", "bank"...), or "" for a screen that is on no tab (the game menus, the funding pages...). |
| 8399 | 11 | `boolean replayGoTab(String screen)` | Goes to the rail tab a screen belongs to, as pressing its rail button does (goHome); false when the screen is on no tab. |
| 8412 | 5 | `List<String> railKeys()` | The rail's keys, top to foot ("build", "land"... |
| 8419 | 1 | `String railIcon(String key)` | A rail entry's icon and its name on the rail, by its key (null for no such entry): the tour's rail card draws the rail's own (TOUR2). |
| 8420 | 1 | `String railLabel(String key)` |  |
| 8426 | 8 | `void railPress(String key)` | A rail button pressed (UX2): its page again closes onto the map; any other opens it, the land office's map head put away first. |
| 8439 | 5 | `private void noteSeen(String screen)` | The first hour's seen steps (TOUR1): the one seam every screen passes, clearMenu(), names the screen drawn - Build's, Policy's, and the Finances tab with its Borrow area on - and the step it is is put in seenSteps, so... |
| 8450 | 16 | `void doNextStep(FirstHour.Next next)` | The advice box's next step done (TOUR1; the link in the console's quick-build wing): the game's own action for it, as its own control does it - the clock's play (then the redraw), the page the alert's card names, the ... |
| 8468 | 4 | `void openRail(String key)` | A rail page opened as its button opens it, the land office's map head put away first (railPress() without its toggle). |
| 8474 | 9 | `boolean pressRail(String key)` | The rail button with this key pressed, as the player's click does (goHome); false for a key the rail has not (UX1). |
| 8486 | 1 | `Stage replayStage()` | What ReplayMode needs of this class's private parts, one small method each. |
| 8488 | 1 | `Scene replayScene()` |  |
| 8490 | 1 | `VBox replayPage()` |  |
| 8492 | 1 | `Button replayButton(String text, String under, boolean primary)` |  |
| 8494 | 1 | `boolean replayCityOpen()` |  |
| 8496 | 1 | `void replaySetCityOpen(boolean open)` |  |
| 8498 | 1 | `Runnable replayResumeTo()` |  |
| 8500 | 1 | `void replaySetResumeTo(Runnable again)` |  |
| 8502 | 1 | `void replayStopClock()` |  |
| 8513 | 5 | `void replayHoldPrefs()` | The copy takes prefs of its own (TR2-G): the player's values, in a copy that never writes (GamePrefs.copyForReplay), so a click in the copy on the construction tab, a map toggle or the Reports' pins changes the copy's... |
| 8520 | 5 | `void replayReleasePrefs()` | The replay is left: the player's own prefs are the window's again, as they were when it was entered. |
| 8527 | 4 | `void replayAnotherCity()` | Another city on screen (the copy's month loaded, or the real city given back): the per-city reset a load does, and the notices it already had not toasted. |
| 8532 | 1 | `void replayOpenCity()` |  |
| 8534 | 1 | `void replayQuit()` |  |
| 8536 | 1 | `void replayPlaceMenu(Runnable place)` |  |
| 8539 | 1 | `javafx.scene.Node replayTitleLayer()` | The layers that stay above the time bar: the title layer (the menu) and the dialog that is up. |
| 8541 | 1 | `javafx.scene.Node replayDialog()` |  |
| 8544 | 1 | `boolean replayPressHeld()` | Whether a mouse button is down: nothing is rebuilt or loaded under a press (0.7.40). |
| 8547 | 1 | `boolean replayGameMenuUp()` | Whether a menu of the game's own is up (the replay's menu, the list): the screens' keys and the time bar's step aside. |
| 8549 | 1 | `void replayHideTooltips()` |  |
| 8552 | 4 | `BorderPane replayRoot()` | The window's root: the BorderPane the header, the rail and the stage hang off, the first layer of windowStack. |
| 8558 | 1 | `boolean isCinematic()` | Whether cinematic mode is on. |
| 8561 | 1 | `boolean cinematicHidesChrome()` | Whether cinematic mode is on and takes the chrome away (not the form Follow keeps, TR2): what a map expanded in it follows. |
| 8571 | 3 | `void replayCinematic(boolean on)` | Cinematic mode on or off (ReplayMode: the C key and the bar's button). |
| 8580 | 34 | `void replayCinematic(boolean on, boolean keepChrome)` | ...and, with {@code keepChrome} (TR2, while Follow plays), the header and the rail stay and the map's pane stays under the header: the player's clicks that Follow re-enacts land where his layout put them. |
| 8616 | 3 | `private void replayCinematicPane(boolean underHeader)` | A pane laid under the header while cinematic mode is on (showChartFullScreen()) starts at the window's top. |
| 8621 | 16 | `private void liftChartPane(boolean lift)` | The expanded map's pane at the window's top (chartFullTop() 0, no margin) or, ending cinematic mode, back under the header as it was. |

