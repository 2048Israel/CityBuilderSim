# UserInterface.java - 8,039 lines · 291 methods · 73 constants · interface

`ham/citybuildersim/ui/UserInterface.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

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

**Uses:** [Palette](Palette.md) (351), [Kept](Kept.md) (233), [HeadlineTile](HeadlineTile.md) (22), [Icons](Icons.md) (17), [GameFiles](GameFiles.md) (16), [FirstHour](FirstHour.md) (15), [Pieces](Pieces.md) (15), [MapView](MapView.md) (14), [Game](Game.md) (12), [Alerts](Alerts.md) (11), [Expectations](Expectations.md) (11), [SaveHeader](SaveHeader.md) (11), [PeopleScreen](PeopleScreen.md) (10), [BuildScreen](BuildScreen.md) (8), [Currency](Currency.md) (8), [Sound](Sound.md) (8), [CityCalendar](CityCalendar.md) (8), [AlertsScreen](AlertsScreen.md) (7), [Notice](Notice.md) (7), [BankScreen](BankScreen.md) (6), [GameVersion](GameVersion.md) (6), [ReplayMode](ReplayMode.md) (6), [MoneyText](MoneyText.md) (6), [DemolitionLog](DemolitionLog.md) (6), [CameraPath](CameraPath.md) (6), [FoundingScreen](FoundingScreen.md) (5), [FeedbackScreen](FeedbackScreen.md) (5), [GamePrefs](GamePrefs.md) (5), [Migration](Migration.md) (5), [DebtManager](DebtManager.md) (5)... and 64 more

**Used by (81):** [AlertRow](AlertRow.md), [AlertsScreen](AlertsScreen.md), [Arrival](Arrival.md), [BankScreen](BankScreen.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksBench](BooksBench.md), [BorrowBench](BorrowBench.md), [BorrowScreen](BorrowScreen.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [BuildCatalogue](BuildCatalogue.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [ChartFitBench](ChartFitBench.md), [CityBuilderSim](CityBuilderSim.md), [ClockCheck](ClockCheck.md), [ConstructionScreen](ConstructionScreen.md), [Danger](Danger.md), [DemoEndScreen](DemoEndScreen.md), [EdgeBench](EdgeBench.md), [FeedbackScreen](FeedbackScreen.md), [FinancesScreen](FinancesScreen.md), [FirstHourBench](FirstHourBench.md), [FollowBench](FollowBench.md), [FollowRules](FollowRules.md), [FoundingScreen](FoundingScreen.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [FundScreen](FundScreen.md), [FundingBench](FundingBench.md), [GoalCard](GoalCard.md), [GovernmentScreen](GovernmentScreen.md), [HistoryScreen](HistoryScreen.md), [InfrastructureScreen](InfrastructureScreen.md), [InputRecorder](InputRecorder.md), [KeptBench](KeptBench.md), [LandCheck](LandCheck.md), [LandScreen](LandScreen.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteScreen](LaunchNoteScreen.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MoneyBench](MoneyBench.md), [NeedsBar](NeedsBar.md), [NewGameCheck](NewGameCheck.md), [OpeningBench](OpeningBench.md), [OpeningPolicies](OpeningPolicies.md), [PageDock](PageDock.md), [PagePictures](PagePictures.md), [PanelPieces](PanelPieces.md), [PartnersPage](PartnersPage.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyScreen](PolicyScreen.md), [RankingsScreen](RankingsScreen.md), [Reenactor](Reenactor.md), [RendererBench](RendererBench.md), [ReplayCamera](ReplayCamera.md), [ReplayGraphLayer](ReplayGraphLayer.md), [ReplayMode](ReplayMode.md), [ReplayMoveProbe](ReplayMoveProbe.md), [ResearchScreen](ResearchScreen.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [SoundBench](SoundBench.md), [SteadyBench](SteadyBench.md), [SummaryScreen](SummaryScreen.md), [TimeChart](TimeChart.md), [Tour](Tour.md), [TradeScreen](TradeScreen.md), [UiProbe](UiProbe.md), [VaultTable](VaultTable.md), [ZoningScreen](ZoningScreen.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 57 | · THE SCREENS, one class each since 2026-09-18, in the order the rail |
| 88 | · WHERE THE SCREENS WENT. Each line is a run of this file's banner |
| 262 | THE RECEIPT INDICATOR |
| 295 | THE THEME |
| 478 | THE CLOCK |
| 665 | · THE MIDDLE COLUMN SCROLLS NOW, and it should have from the start. |
| 714 | · WHERE THE PAGE IS SCROLLED TO IS A FACT, NOT SOMETHING RECAPTURED. |
| 766 | · THE RAIL, AND WHY IT WAS PART OF THE PANEL. |
| 797 | · THE STAGE IS A STACK NOW. |
| 859 | · AND THE TIME CONTROLS DID NOT FLOAT, WHICH WAS A CORRECTION. |
| 879 | · THE WHEEL WORKS WHERE THE POINTER ALREADY IS. |
| 936 | · FULL SCREEN, AND THE TWO THINGS JAVAFX DOES ABOUT IT THAT WE DO NOT |
| 1222 | · THE INPUT FENCE (TOUR2, 2026-12-13; REV-TOUR2 deltas 4 and 5, 12-14) |
| 1261 | A KEPT SCREEN (study UP4, 0.8.26; docs/studies/spec-screens-in-place.md). |
| 1334 | · AND THE SCROLL STAYS WHERE YOU PUT IT. |
| 1395 | · HOLD THE PAGE'S HEIGHT WHILE IT IS REBUILT, so the position is |
| 1439 | · A PAGE TORN DOWN HEARS NOTHING (0.7.50). |
| 1524 | A WHEEL NOTCH IS WORTH THE SAME EVERY TIME |
| 1993 | THE HEADER (0.7.21) |
| 2363 | · · POPULATION, and the month's net |
| 2405 | · · GDP, annualised from month 1, and real growth |
| 2441 | · · INFLATION, against the player's target |
| 2489 | · · OUT OF WORK, with a shortage read as watch |
| 2519 | · · RATE and the currency: the price of money |
| 2587 | · THE MONEY BLOCK (0.7.24) |
| 3112 | · THE INFLATION TILE'S WORDS (0.7.45), pure for the probe |
| 3243 | THE MAIN MENU (0.7.21) |
| 3521 | · WHAT "CONTINUE" MEANS DEPENDS ON WHETHER THERE IS ANYTHING TO CONTINUE |
| 3942 | THE SAVE SYSTEM |
| 4244 | WHAT THE WINDOW MAY KEEP OF A CITY (NGR1, 2026-11-30) |
| 4309 | THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) |
| 4454 | QUIT ASKS FIRST (0.7.20) |
| 4521 | A CONFIRMATION, WITH THE MONEY IN IT (0.7.22) |
| 4591 | EVERY TOOLTIP, DRESSED ONCE (0.7.20) |
| 4634 | SETTINGS. |
| 4737 | · the Credits page (CR1, 2026-11-09) |
| 4876 | THE MAIN SCREEN IS GONE, AND THAT IS THE POINT. |
| 4899 | ECONOMY IS GONE, AND IT SPLIT IN TWO. |
| 4916 | THE SCROLLER |
| 5000 | · WHAT THE HARNESS READS. BuildMenuCheck sits in the model package and |
| 5024 | SIMULATE MULTIPLE MONTHS |
| 5139 | · · headlines |
| 5155 | · · deltas |
| 5205 | · · land |
| 5213 | · · buildings |
| 5229 | · · demolitions |
| 5253 | · · health |
| 5297 | · · households |
| 5453 | THE FRAME FOLDS AWAY (0.7.24) |
| 5616 | CONSTRUCTION PANEL |
| 5992 | THE RAIL |
| 6275 | THE RAIL GOES TO THE TOP OF ITS SECTION, NOT TO WHERE YOU LEFT OFF |
| 6514 | THE INBOX |
| 6551 | · · what an urgent notice gets |
| 6560 | · the envelope |
| 6810 | AN ALERT DISMISSED (UX3) |
| 6864 | TOASTS (0.7.20) |
| 6992 | TIME, AND WHAT THE MONTH IS WORTH |
| 7278 | THE CHART OVER THE WHOLE WINDOW (0.7.23) |
| 7488 | THE DEMO'S END (CAP1, 2026-12-12). |
| 7535 | TWELVE PIPS, AND ONE OF THEM MOVED. |
| 7570 | THE REPLAY AND THE RECORDING (TR1, 2026-10-31) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 329 | `UserInterface.STAGE` | `Palette.STAGE` | The middle of the window: the blackish blue everything else sits on (Palette.STAGE since 0.7.21). |
| 506 | `UserInterface.SECONDS_PER_MONTH` | `5.0` | Real seconds a month takes at 1x. |
| 509 | `UserInterface.SPEED_TOP` | `50` | The clock's top speed, the ladder's last rung: 50x, a month in a fiftieth of SECONDS_PER_MONTH (SL1, 2026-10-28: what a month's new routes must be found within, MapCheck's ROUTES_MONTH_MS). |
| 521 | `UserInterface.SPEEDS` | `{ 0.1, 0.25, 0.5, 1, 2, 5, 10, 20, SPEED_TOP }` | The ladder the speed steps along: a rung a click on the clock's two arrows since 0.7.21, and the stops the speed slider stuck to before. |
| 522 | `UserInterface.NORMAL_SPEED` | `3` | 1x (package-private since TOUR1: FirstHourBench starts a clock at another speed) |
| 531 | `UserInterface.COUNT_UP_TOP` | `10` | The fastest speed a figure still counts up at when a month lands (Jerus, 2026-10-23, the study's UP4 star 4: "Count up at 1x-10x only"); above it the figure is set at once. |
| 594 | `UserInterface.PRESS_HELD` | `"UserInterface.pressHeld"` | The scene property that says a button is down (0.7.40), for what waits on a timer outside this class (TimeChart's settle). |
| 601 | `UserInterface.HOLDS_CLOCK` | `"UserInterface.holdsClock"` | The property on a node whose press books the figures on it (UX15: Borrow): no month lands between the press and the release, as none does under a confirmation (0.7.22). |
| 1553 | `UserInterface.WHEEL_STEP` | `48` | The least the first wheel event of a gesture may move the page, in pixels (since 2026-09-18 the first only; see scrollPageBy). |
| 1592 | `UserInterface.GAME_MENUS` | `List.of("showMainMenu", "showSavingMenu", "showSaveSlotConfirm", "showLoadMen...` | The screens isGameMenu() names, in one list so a check can walk them (TR2's review: ReplayCheck kept a copy of it). |
| 1988 | `UserInterface.WHEEL_GESTURE_GAP_NANOS` | `150_000_000L` | A wheel event this long after the last one starts a new gesture; a burst is closer than this. |
| 2063 | `UserInterface.STRIP_INFLATION_QUIET` | `.03` | Inflation within this many points of the player's target (DebtManager.getInflationTarget()), either side, reads as on target. |
| 2066 | `UserInterface.STRIP_INFLATION_OVER_TARGET` | `.05` | Inflation more than this many points over the player's target reads red: prices running away from what the player asked for. |
| 2069 | `UserInterface.STRIP_DEFLATION_ALARM` | `Alerts.DEFLATION` | Deflation past this reads red, whatever the target: prices collapsing. |
| 2081 | `UserInterface.DATE_WIDTH` | `164` | How wide the clock's date is held, so the tiles do not move as the day's name changes width: "28 September 2151" at the date's size, and a little over (0.7.24: at 17 px, so the money block and five tiles fit a 1,280 w... |
| 2084 | `UserInterface.DATE_SIZE` | `17` | The date's size in the clock (0.7.24; it was 19). |
| 2087 | `UserInterface.SPARK_MONTHS` | `120` | How many months a tile's sparkline draws: ten years, or everything recorded if less. |
| 2090 | `UserInterface.SPARK_WIDTH` | `72` | A tile's sparkline at full size: on the label's row since 0.7.24, as the mockups draw it (it was 84 by 30, beside the words). |
| 2092 | `UserInterface.SPARK_HEIGHT` | `16` | ...and its height, the label's row (0.7.24; it was 30). |
| 2095 | `UserInterface.TILE_FIGURE` | `15` | The size of a tile's figure (0.7.24: 15, so the money block and five tiles fit a 1,280 window whole; it was 17). |
| 2097 | `UserInterface.TILE_LABEL` | `10.5` | The size of a tile's label, and of the money block's. |
| 2099 | `UserInterface.TILE_CHANGE` | `10.5` | The size of a tile's change line (0.7.24; it was 11). |
| 2101 | `UserInterface.TILE_GAP` | `6` | The gap between a figure and its change line beside it, in the strip (UX2). |
| 2335 | `UserInterface.FIRST_RATE` | `"first rate in "` | What the INFLATION tile's figure says ahead of the months before the first rate (TOUR1: it said "rate in ~37 mo"): "first rate in ~37 months". |
| 2338 | `UserInterface.FIRST_RATE_NARROW` | `"in "` | ...and the same in fewer words, drawn where the tile has not the room for the longer beside its shortest line (Headline.shorter): "in ~37 months". |
| 2346 | `UserInterface.NONE_FREE` | `"none free"` | What the OUT OF WORK tile's line says where the jobs have no one left to fill them, in its narrow form (TOUR1: "none spare"); the wide form is CityNeeds.NO_WORKERS_FREE. |
| 2349 | `UserInterface.JOBLESS_NORMAL` | `"normal"` | What the OUT OF WORK tile's line says where the share out of work is between the two lines (TOUR1: "healthy slack" and "slack"). |
| 2352 | `UserInterface.GROWTH_AT_24` | `"growth at month 24"` | What the GDP tile's line says in the year after the first, until two years of output give a growth to read (TOUR1: "growth from month 24"). |
| 2355 | `UserInterface.GROWTH_AT_24_NARROW` | `"growth at m24"` | ...and the same in the narrow form (TOUR1: "growth from m24"). |
| 2682 | `UserInterface.MONEY_FIGURE` | `17` | The cash in the money block: 17 px in the 52 px strip (UX2; the mockups' 28 px in the 84 px header until then), a size over the tiles' figures. |
| 2770 | `UserInterface.GDP` | `"GDP"` | The tile of the city's output. |
| 3280 | `UserInterface.BACKDROP_BLOCK` | `"#121c28"` | The building blocks' fill and edge, and an unlit window, on the backdrop: the skyline's own darks, under the panels' ground. |
| 3281 | `UserInterface.BACKDROP_EDGE` | `"#1d2b3c"` |  |
| 3282 | `UserInterface.BACKDROP_WINDOW` | `"#22344a"` |  |
| 3285 | `UserInterface.FOUNDING_DIM` | `.72` | How dark the founding screen dims the backdrop under its panel: the mockups' 0.72. |
| 3288 | `UserInterface.MENU_CITIES` | `3` | Up to this many of the cities saved last, as cards at the menu's bottom right. |
| 3717 | `UserInterface.MENU_LEFT` | `96` | How far in from the window's left the menu's column and version sit. |
| 3720 | `UserInterface.MENU_FOOT` | `36` | How far above the window's foot the menu's version line sits. |
| 3723 | `UserInterface.MENU_EDGE` | `8` | The least inset of the column or version from the nearest window edge on a short window. |
| 3726 | `UserInterface.MENU_CLEAR` | `12` | The room the menu keeps between its column's last button and the version line's top (SCW1, MFT1). |
| 3729 | `UserInterface.MENU_TOP_LEAST` | `24` | The least distance from the window's top to the menu's column, on a short window. |
| 3732 | `UserInterface.MENU_GAP` | `12` | The gap between the menu column's rows where the window has room: the mockups' 12. |
| 3735 | `UserInterface.MENU_GAP_LEAST` | `4` | The least that gap closes to on a short window, so the column clears the version line (SCW1, MFT1). |
| 3738 | `UserInterface.MENU_HEAD_FOOT` | `30` | The room under the strapline, over Continue, where the window has room: the mockups' 30. |
| 3741 | `UserInterface.MENU_HEAD_FOOT_LEAST` | `8` | The least that room closes to on a short window (SCW1, MFT1). |
| 3744 | `UserInterface.MENU_FACE` | `56` | A menu button's least height where the window has room, the mockups' 56. |
| 3747 | `UserInterface.MENU_BUTTON_PAD` | `12` | The vertical padding on a menu button where the window has room. |
| 3750 | `UserInterface.MENU_BUTTON_PAD_LEAST` | `7` | The least vertical padding on the button when the column needs to shrink (SCW1, MFT1). |
| 3774 | `UserInterface.MENU_BUTTON` | `360` | The menu's buttons' width, as the mockups draw them. |
| 3777 | `UserInterface.MENU_FACE_BIG` | `96, MENU_WORD_BIG = 22, MENU_UNDER_BIG = 13` | A new player's first button (TOUR2): its least height where the window has room, as start-screen-new.png draws it, and its words' size and the line's under them. |
| 3905 | `UserInterface.CITY_CARD` | `250` | A city card's width, as the mockups draw it. |
| 3954 | `UserInterface.SAVED_AT` | `java.time.format.DateTimeFormatter.ofPattern("d MMM HH:mm")` |  |
| 4611 | `UserInterface.TIP_WIDTH` | `420` | The width a tooltip's text wraps at, unless it asked for its own. |
| 4791 | `UserInterface.VOLUME_WIDTH` | `220` | How wide a volume's slider is on Settings (SND1). |
| 4794 | `UserInterface.VOLUME_STEP` | `5` | A volume's step on its slider, in points of 0 to 100. |
| 4926 | `UserInterface.PAGE_FOOT` | `24` | Room left under the end of every scrolled page: a margin, since nothing floats over the stage's foot (0.7.21; it was 90, the dome's 74 and a margin). |
| 4928 | `UserInterface.PAGE_FOOT_ROOM` | `new javafx.geometry.Insets(0, 0, PAGE_FOOT, 0)` | One bottom margin for every kept scrolling page; the dimensions follow PAGE_FOOT. |
| 4998 | `UserInterface.SCROLLED_CHROME` | `"scrolled.chrome"` | The key in a scroller's properties for the chrome its height is bound to (scrolled()). |
| 5570 | `UserInterface.MONTHS_LEAST` | `52` | The least width of the Building chip's months, "\u00b7 99 mo" at 11 px mono, so a month that changes a digit moves nothing at the strip's right. |
| 5853 | `UserInterface.PANEL_TEXT` | `256` | How wide the construction panel's lines wrap: the panel less its padding. |
| 6014 | `UserInterface.RAIL_WIDTH` | `Palette.RAIL` | The rail's width: an icon over its name, as the mockups draw it (0.7.21; it was 46). |
| 6017 | `UserInterface.RAIL_BUTTON` | `54` | A rail button's height, and the least it may shrink to on a short window. |
| 6018 | `UserInterface.RAIL_BUTTON_MIN` | `40` |  |
| 6021 | `UserInterface.RAIL_ICON` | `20` | How big a rail icon is drawn: its 24-unit grid at 20 pixels. |
| 6538 | `UserInterface.INBOX_WIDTH` | `530` | See noticeRow: sized to the notice bodies, which are hand-wrapped at about 62 characters. |
| 6900 | `UserInterface.TOAST_SECONDS` | `8` | How long a toast stays before it fades, in seconds. |
| 6903 | `UserInterface.TOAST_MAX` | `3` | How many toasts at once. |
| 6906 | `UserInterface.TOAST_WIDTH` | `340` | How wide a toast's text wraps. |
| 6909 | `UserInterface.TOAST_RIGHT` | `Frame.GUTTER + 8, TOAST_FOOT = 16` | The toasts' corner: this far in from the stage's right edge, left of the map's zoom in the gutter (UX2), and this far up from its foot. |
| 6912 | `UserInterface.DISMISSED_SECONDS` | `6` | How long "Dismissed" stays, with its Undo, in seconds. |
| 6915 | `UserInterface.TOAST_LOOK` | `"-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 6;" + "...` | A toast's look: the panels' ground and edge, quiet beside the marks. |
| 6950 | `UserInterface.TOAST_LIFE` | `"cbs.toast.life"` | The property a toast carries its timer under, for the bench that runs it to its end (FrameBench.toastLeaves). |
| 7240 | `UserInterface.SPEED_MIN_WIDTH` | `34` | The least the reading is wide, in pixels: the width it held before UP7, so that at pace it sits where it did. |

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
| 84 | `final DemoEndScreen demoEndScreen` | Send feedback's box (LN1), from the note and the main menu |
| 85 | `final Tour tour` | the demo's closing screen (CAP1): its clock stopped at January 1950 |
| 86 | `final ConstructionScreen constructionScreen` | the tutorial over the window (TOUR1): the offer at a founding, the eight cards (TOUR2), the menu's Tutorial |
| 208 | `private final boolean launched` | Whether JavaFX made this window at a player's launch (LN1). |
| 222 | `private Stage stage` |  |
| 225 | `final InputFence fence` | The window's input fence (TOUR2, InputFence): raised by every change of what the window shows, so no press begun before it acts after. |
| 227 | `VBox rootMenu` |  |
| 230 | `VBox tabRail` | The navigation rail down the window's left edge (0.7.21; it was the panel's right edge); see start(). |
| 232 | `private StackPane stagePane` | The middle of the window, with the construction panel (0.7.24), the inbox's list and the toasts on top of it. |
| 234 | `Frame frame` | The frame (UX2): the map as the stage's ground, the page over it in the panel or the wide sheet, the path line, the zoom (Frame). |
| 236 | `VBox toastStack` | The toasts, stacked at the stage's bottom right (0.7.20); see TOASTS. |
| 238 | `ToastRoom toastRoom` | What gives the toasts' corner up on the page while one shows (TS1); see ToastRoom. |
| 240 | `StackPane windowStack` | The whole window, with a dialog laid over it when one is open (0.7.20). |
| 242 | `private StackPane quitDialog` | The dialog that is up - Quit's, or since 0.7.22 a confirmation (confirm()) - or null. |
| 243 | `private List<Button> dialogButtons` |  |
| 244 | `private javafx.scene.Node focusBeforeDialog` |  |
| 252 | `private boolean cityOpen` | Whether a city has been founded or loaded this session (0.7.20; anotherCity()). |
| 254 | `javafx.scene.control.ScrollPane menuScroller` | The middle column's scroller. |
| 256 | `VBox constructionPanel` | The construction panel: over the stage's right edge while open, folded to constructionTab otherwise (0.7.24). |
| 258 | `HBox constructionTab` | The slim tab on the stage's right edge the construction panel folds to (0.7.24); made once, its parts kept since UP7 (tabPool). |
| 260 | `VBox cityPanel` | The City overview's content, drawn by SummaryScreen: on no window since UX3 took its drawer out, made by KeptBench until UX4's sidebar takes its rows. |
| 280 | `int receiptSeen` |  |
| 281 | `boolean receiptOpen` |  |
| 293 | `FadeTransition receiptPulse` | The pulse, held so it can be stopped. |
| 448 | `HBox header` | The always-visible strip on the BorderPane's top edge: the header (0.7.21; the date bar until then). |
| 449 | `private Scene scene` |  |
| 459 | `Kept.Pool headerPool` | The chrome kept between redraws (UP2, study UP4): the header's nodes and the rail's, made once and handed back to the code that draws them at every redraw, so a month that lands sets their figures and does not throw t... |
| 460 | `Kept.Pool inboxPool` |  |
| 461 | `Kept.Pool railPool` |  |
| 463 | `Kept.Pool cityPool` | The city panel's nodes (SummaryScreen.refreshCityPanel(); KeptBench's since UX3) and the construction panel's. |
| 464 | `Kept.Pool sitesPool` |  |
| 466 | `Kept.Pool tabPool` | The construction tab's parts (constructionTab), kept since UP7: placeFrame() draws them at every redraw. |
| 524 | `int speedIndex` | 1x (package-private since TOUR1: FirstHourBench starts a clock at another speed) |
| 538 | `boolean clockRunning` |  |
| 539 | `private long lastFrame` |  |
| 546 | `final EnumSet<FirstHour.Step> seenSteps` | The first hour's steps whose page the player opened in this window for this city (TOUR1): Build's screen, Policy's, the Finances tab's Borrow area, however each was reached. |
| 555 | `ClockPace pace` | The clock's arithmetic (UP2): the share of the month run, the months a frame may take, how long a redraw has to wait and the speed achieved. |
| 570 | `private boolean redrawPending` | HOW OFTEN THE SCREEN MAY BE REBUILT WHILE TIME RUNS. |
| 571 | `private javafx.animation.AnimationTimer clock` |  |
| 587 | `private boolean pressHeld` | A PRESS IS NEVER REBUILT AWAY (0.7.40). |
| 589 | `private final java.util.EnumSet<javafx.scene.input.MouseButton> buttonsDown` | The buttons down, each counted from its press to its release, so one let go while another is held still holds. |
| 592 | `private boolean letGo` | Set when a release has been delivered, and spent by the next frame: the first frame after a release. |
| 596 | `private boolean clockHeld` | Whether the button that is down went down on something the clock waits for (HOLDS_CLOCK): no month lands until it comes up. |
| 604 | `private Label dayLabel` | The date line, kept so a day can be repainted without a whole redraw. |
| 607 | `String pausedBecause` | Why the clock stopped itself, shown until it is started again. |
| 610 | `private String pausedOnKey` | The notice that last stopped it, so one condition interrupts once. |
| 1513 | `int rebuiltInPlace` | How many draws rebuilt the screen on show in place - the same screen drawn again with its page emptied, the hold and the settle above (KP7): a menu screen's redraw, a kept screen's new page under one name. |
| 1516 | `private double pageScrollAt` | Where the player has scrolled the page to. |
| 1519 | `private boolean settlingScroll` | True while a rebuild is in flight, so its clamps are not mistaken for a hand. |
| 1522 | `private boolean correcting` | Guards the re-entry when the listener corrects a clamp of its own. |
| 1556 | `String currentScreen` | Which show*Menu drew what is on screen; see clearMenu. |
| 1559 | `private boolean tearingDown` | True while clearMenu empties the page: rootMenu swallows the pointer's exits from what it removes (0.7.50). |
| 1562 | `private Runnable redrawScreen` | How to draw it again after a month passes; see clearMenu. |
| 1576 | `private Runnable resumeTo` | The screen Esc was pressed on, so Continue (Resume until 0.7.21) can go back to it. |
| 1602 | `final java.util.Map<String, Double> innerScrollAt` | Where a scroller inside the CURRENT screen was left, by name. |
| 1612 | `private final java.util.Map<String, Double> panelScrollAt` | The same, for the two side panels - and this one is NEVER emptied. |
| 1991 | `private long lastWheelNanos` | When the last wheel event moved the page; see scrollPageBy. |
| 2104 | `private Label monthFigure` | The month's figure in the clock, kept so it pops when a month lands. |
| 2107 | `Label speedReading` | The speed's reading between its two arrows, kept so a click changes it in place (package-private: KeptBench reads it, UP7). |
| 2110 | `private int clockAt` | The month the clock last showed, so the month's figure pops only when it moves. |
| 2113 | `StackPane inboxHolder` | Where the inbox's envelope is drawn in the header, so a notice read elsewhere can redraw its count. |
| 2158 | `private final javafx.scene.transform.Scale fit` |  |
| 2181 | `private final javafx.scene.transform.Scale fit` |  |
| 2796 | `private double[] points` |  |
| 2797 | `private int[] at` |  |
| 2798 | `private javafx.scene.paint.Color colour` |  |
| 2799 | `private javafx.scene.canvas.Canvas canvas` |  |
| 2800 | `private double drawnW` |  |
| 2801 | `private int firstMonth, lastMonth` |  |
| 2803 | `private boolean told` | Whether set() has been told a series yet: the first one always draws. |
| 3274 | `private StackPane titleLayer` | The layer the main menu, the founding screen and the opening policies (FO2) draw on - and, with no city open, Settings, Load and Save (0.7.22): the backdrop, a dimmer, and what the screen puts on it. |
| 3275 | `private javafx.scene.canvas.Canvas backdrop` |  |
| 3276 | `private Region titleDim` |  |
| 3277 | `private StackPane titleContent` |  |
| 3384 | `private Runnable placeMenu` | How the menu's column is placed for the window's height; run again when it changes. |
| 3469 | `private final java.util.Map<Integer, KnownSave> knownSaves` |  |
| 3707 | `private boolean tourAfterFounding` | Set by the start screen's Tutorial with no city open (TOUR2): the city the founding page founds next opens as founded, its opening policies at their defaults with no popup, and the tour starts on it with no offer first. |
| 3806 | `private final boolean primary` |  |
| 3807 | `private double padding` |  |
| 3810 | `final double face` | Its least height where the window has room: MENU_FACE, or MENU_FACE_BIG for a new player's first button. |
| 4324 | `private int savesAsked` | How many Saves this session has asked for: tells the last one's landing from an older one's. |
| 4327 | `private java.nio.file.Path savingFile` | Where the last Save goes, for the "Saving..." line. |
| 4330 | `private GameFiles.Result saveLanded` | The last Save's result, or null while it is in the writer. |
| 4333 | `private Label saveOutcome, saveDetail, saveAdvice` | The result page's three lines, set in place when the Save lands. |
| 4432 | `GamePrefs prefs` | How the player likes the window. |
| 4435 | `Sound sound` | The game's sound (SND1): JavaFX's in a player's game, silent in every harness, bench and probe; SoundBench swaps in a recording one. |
| 5537 | `boolean benchNarrow` | The form a window with no frame draws its pages in (KeptBench). |
| 6432 | `private boolean railJump` | Set for exactly one clearMenu, by goHome(). |
| 6541 | `String inboxExpanded` | Which letter's body is unfolded on Alerts' Letters tab, by key. |
| 6920 | `private final java.util.Set<String> toasted` | The notices already toasted, as key@raised. |
| 6922 | `private final java.util.Set<javafx.animation.Animation> toastLifetimes` | Every toast's running or hover-held lifetime, including one already removed by the stack's cap or filter. |
| 7152 | `private final List<javafx.scene.Node> pressedChain` | The node the gesture's press went to and the nodes it hung from then, while a button is down, each with a filter for a release sent to it out of the window. |
| 7153 | `private final javafx.event.EventHandler<javafx.scene.input.MouseEvent> releasedApart` |  |
| 7243 | `private double speedWidth` | The reading's one width, measured on its first draw. |
| 7297 | `private javafx.scene.Node chartFull` | The chart's pane while it has the window, its clock line, and what closes it; null otherwise. |
| 7298 | `private Label chartFullClock` |  |
| 7299 | `private java.util.function.Consumer<Boolean> chartFullLeave` |  |
| 7302 | `private String chartFullOwner` | The screen that laid the pane (a clearMenu() name): its own redraws keep it, any other screen closes it (0.7.61: City History's chart, the land office's map). |
| 7305 | `private MapView panKeys` | The map W, A, S and D pan while it is over the window (0.7.135, batch E9): MapView's expand() sets it, its collapse() clears it. |
| 7365 | `private double chartFullTop` | The overlay's top margin while it lies under the header (MS1): the header's height, 0 when it covers the window. |
| 7368 | `private javafx.beans.value.ChangeListener<Number> chartFullHeaderHeight` | ...and the listener holding it there, or null. |
| 7502 | `private boolean capToShow` | Asked for by the clock's frame when it stopped at the cap: the closing screen goes up after the frame, not inside it; leaveTheLastCity drops it (NGR1). |
| 7582 | `private ReplayMode replayMode` | The replay (the list of recordings, the copy on show, the time bar); null until first asked for (replayMode()). |
| 7585 | `private InputRecorder inputRecorder` | The input log's recorder (TR1); null until start() has made the scene. |
| 7588 | `private boolean cinematic` | Whether cinematic mode is on: the header, the rail, the construction panel and its tab, the toasts, the inbox's list, the time bar and the mouse cursor hidden. |
| 7591 | `private javafx.scene.Node cinematicLifted` | The expanded map's pane while cinematic mode holds it at the window's top (it lay under the header), to put back under the header when cinematic mode ends. |
| 7594 | `private boolean cinematicKeepsChrome` | Whether cinematic mode that is on keeps the header and the rail (TR2: Follow's clicks land where the player's layout put them). |
| 7643 | `private Reenactor reenactor` | Follow's re-enactor, made on first use (TR2). |
| 7702 | `private boolean replayMonth` | Set while a replay's other month of the city on show is put on (replayAnotherMonth()). |
| 7907 | `private GamePrefs playerPrefs` | The player's own prefs while a replay's copy is on screen holding prefs of its own (replayHoldPrefs); null when none is. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 53 | 7987 | **type** `public class UserInterface extends Application` | The window: the stage and its theme, the header - the clock and the speed, the money block, five headline tiles, the rating and the inbox - the rail down the left, the alert row (UX3; AlertRow) and the construction pa... |

### THE SCREENS, one class each since 2026-09-18, in the order the rail (lines 57-87)

### WHERE THE SCREENS WENT. Each line is a run of this file's banner (lines 88-261)

| line | len | member | says |
|---:|---:|---|---|
| 183 | 3 | `public UserInterface()` | JavaFX needs the no-arg one; a harness needs one bound to a city. |
| 187 | 3 | `public UserInterface(Game game)` |  |
| 192 | 5 | `UserInterface(Game game, boolean launched)` | A window on this city, made as a player's launch makes it if launched: LaunchNoteBench's, to see the note on a scratch city (LN1). |
| 199 | 4 | `private void bindMoney()` | The window's static renderers use this city's sign and denomination. |
| 211 | 1 | `boolean launched()` | Whether this window is a player's launch (TOUR1): the founding screen's quick start opens its Random spot only in one, so no bench waits on a globe measure it did not ask for. |
| 218 | 3 | `void offerTour()` | The tutorial offered (TOUR1), as the opening policies close on a city just founded: only in a player's window (launched()) and only while FirstHour.OFFERED, never in a replay. |

### THE RECEIPT INDICATOR (lines 262-294)

### THE THEME (lines 295-477)

| line | len | member | says |
|---:|---:|---|---|
| 331 | 115 | `void applyTheme(Scene target)` |  |
| 469 | 8 | `void forgetChrome()` | Every kept node of the chrome let go: the next draw of the header, the envelope and the rail makes them all new. |

### THE CLOCK (lines 478-1260)

| line | len | member | says |
|---:|---:|---|---|
| 534 | 3 | `boolean countsUp()` | Whether a figure counts up to a month that lands now: the clock is paused (a month stepped by hand still counts), or runs no faster than COUNT_UP_TOP. |
| 613 | 626 | `public void start(Stage primaryStage)` |  |
| 1245 | 3 | `void opening(boolean noteOn)` | The window's first screen: the launch note when the switch is on and a player's launch made this window (LaunchNote.shows), else the main menu (LN1). |
| 1257 | 3 | `void clearMenu(String screen, Runnable again)` | Clears the menu area and refreshes the construction panel, for a screen that is built afresh at every draw: since KP7 only the menu's own screens (isGameMenu(): the main menu, Save, Load, Settings, Credits, the foundi... |

### A KEPT SCREEN (study UP4, 0.8.26; docs/studies/spec-screens-in-place.md). (lines 1261-1523)

| line | len | member | says |
|---:|---:|---|---|
| 1283 | 27 | `void keepMenu(String screen, Runnable again, Kept.Pool pool, Runnable page)` | Draws a kept screen: its page code run as a Kept draw from the screen's pool - over last time's nodes when the same screen is redrawn, afresh on arrival (the rail's own tab, pressed, arrives afresh: it goes to the top). |
| 1312 | 6 | `void setPage(javafx.scene.Node...nodes)` | The page's top nodes put in the menu column: left alone when they are already the ones there (a kept redraw). |
| 1324 | 183 | `private void clearMenu(String screen, Runnable again, boolean keepPage)` | clearMenu, and for a kept screen's redraw (keepPage, the same screen again) everything but the page: the chrome is refreshed and the screen's bookkeeping kept, but nothing is emptied, held or settled, since the page i... |

### A WHEEL NOTCH IS WORTH THE SAME EVERY TIME (lines 1524-1992)

| line | len | member | says |
|---:|---:|---|---|
| 1570 | 1 | `void redraw()` | Draw the screen that is showing, again, in place - the same call the clock makes after a month. |
| 1573 | 1 | `Runnable screenAgain()` | How the screen on show is drawn again (clearMenu's `again`): what the tour puts back when it ends (TOUR1), as Continue puts back the screen Esc was pressed on. |
| 1587 | 3 | `static boolean isGameMenu(String screen)` | The screens that are ABOUT the game rather than in it. |
| 1615 | 3 | `private javafx.scene.control.ScrollPane keptScroller(String key, javafx.scene.Node content)` | A scroller inside a screen, which remembers where it was while you stay. |
| 1632 | 3 | `private javafx.scene.control.ScrollPane keptScrollerFromBottom(String key, javafx.scene.Node content)` | The same, remembering the distance from the BOTTOM rather than the fraction - for a page whose top half changes height under the player. |
| 1637 | 4 | `javafx.scene.control.ScrollPane keptPanelScroller(String key, javafx.scene.Node content)` | A scroller in one of the side panels, which always remembers. |
| 1649 | 9 | `private javafx.scene.control.ScrollPane remembering(java.util.Map<String, Double> where, String key, javafx.scene.Node content,...` | A ScrollPane that files its own position under a name and comes back to it. |
| 1664 | 4 | `javafx.scene.control.ScrollPane keptScroller(java.util.Map<String, Double> where, String key, javafx.scene.Node content)` | A scroller in a panel that is drawn kept (UP2): the one the last draw made, given its content - which is the same node when its box is kept too, so it keeps its position by itself - and the position of the map put on ... |
| 1673 | 11 | `javafx.scene.control.ScrollPane keptScroller(java.util.Map<String, Double> where, String key, javafx.scene.Node content, boolea...` | ...and, with `fromBottom`, the kept form of keptScrollerFromBottom(): City History's page (KP1), whose position is the distance from the bottom, put on a scroller that is new only. |
| 1686 | 23 | `private void remember(javafx.scene.control.ScrollPane scroller, java.util.Map<String, Double> where, String key, boolean fromBo...` | The position under a name: written as the scroller moves, and put back on a new one. |
| 1711 | 6 | `private static double scrollSpan(javafx.scene.control.ScrollPane scroller)` | How far a scroller's content can travel, in pixels, as laid out right now. |
| 1747 | 3 | `private static void restoreScroll(javafx.scene.control.ScrollPane scroller, double to)` | Put it back, and put it back BEFORE anything is painted. |
| 1756 | 113 | `private static void restoreScroll(javafx.scene.control.ScrollPane scroller, java.util.function.DoubleSupplier target)` | The same, with the position asked for afresh at each of the three attempts - so a caller keeping pixels rather than a fraction can turn them into a fraction of the height the page actually has by then. |
| 1895 | 35 | `private double pageSpan(javafx.scene.Node page)` | How far the page can travel: what the content WANTS to be, less the viewport. |
| 1940 | 14 | `private void wheelToPage(javafx.scene.input.ScrollEvent wheel)` | A wheel turn nothing else wanted, spent on the page. |
| 1975 | 11 | `private void scrollPageBy(double deltaY, double span)` | Move the page by one wheel event's worth, with a floor under the FIRST event of a gesture and the rest taken as they come. |

### THE HEADER (0.7.21) (lines 1993-2586)

| line | len | member | says |
|---:|---:|---|---|
| 2122 | 10 | `static VBox constructionPanelBox()` | The construction panel's box, empty and styled. |
| 2142 | 8 | `static VBox cityPanelBox()` | The city panel's box, empty and styled. |
| 2157 | 20 | **type** `private static final class CityPane extends BorderPane` | Leave room for a panel, the console and the map controls beside it. |
| 2160 | 4 | `CityPane()` _(in UserInterface.CityPane)_ |  |
| 2165 | 11 | `public void resize(double w, double h)` _(in UserInterface.CityPane)_ |  |
| 2180 | 17 | **type** `private static final class CityHeader extends HBox` | When the order count or the treasury grows, fit the strip alone. |
| 2183 | 5 | `CityHeader()` _(in UserInterface.CityHeader)_ |  |
| 2189 | 7 | `public void resize(double w, double h)` _(in UserInterface.CityHeader)_ |  |
| 2199 | 10 | `static HBox headerBox()` | The header's box, empty and styled: start() puts it across the window's top and KeptBench in a scene of its own. |
| 2211 | 12 | `static VBox railBox()` | The rail's box, empty and styled: start() puts it at the window's left and KeptBench in a scene of its own. |
| 2229 | 10 | `static void dropFocusIn(javafx.scene.Node container)` | A node of the chrome that had the focus loses it, as it did when the chrome was rebuilt under it: a play button, a speed arrow or a tile clicked keeps no focus ring now that its node survives the redraw, and the keys ... |
| 2246 | 4 | `void refreshHeader()` | The header, drawn kept (UP2): the clock, the money block, the five tiles, the rating and the inbox. |
| 2251 | 20 | `private void drawHeader()` |  |
| 2276 | 5 | `private String realGdpLine()` | The GDP tile's line in real 2015 US$ (D29, WN6), where the city has the world market and so nations to compare with. |
| 2293 | 19 | **type** `record Headline(String label, String area, String value, String valueTone, String[] change, String changeTo...` | One tile, as the header draws it. |
| 2297 | 4 | `Headline(String label, String area, String value, String valueTone, String[] change, String changeTone, String tip, String more...` _(in UserInterface.Headline)_ |  |
| 2303 | 3 | `Headline footed(String colour)` _(in UserInterface.Headline)_ | The same tile with the foot an alert gives it. |
| 2308 | 3 | `Headline shortened(String words)` _(in UserInterface.Headline)_ | The same tile with its figure's shorter wording. |
| 2318 | 1 | `private static String[] words(String...longestFirst)` | A change line, longest wording first: the tile shows the longest that fits its width (HeadlineTile), so a line is shortened and never cut (0.7.24). |
| 2330 | 3 | `public static double[] sparkSeries(HistorySave h, String key)` | The series a header tile's sparkline draws (UP2): the last SPARK_MONTHS months of the line City History draws for the tile's key, and no more of the history than that. |
| 2341 | 3 | `static String firstRateFigure(boolean based, int months, boolean narrow)` | The INFLATION tile's figure before the first rate: FIRST_RATE (FIRST_RATE_NARROW where asked) and the months, with a ~ while the basket is not yet fixed (a month with no shopping does not count). |
| 2358 | 189 | `private List<Headline> headlines()` | The five, in the mockups' order: people, output, prices, work, the price of money - TREASURY is its own block since 0.7.24 (moneyBlock()). |
| 2560 | 26 | `private String treasuryWhy(double income, double moved)` | The money block's (i) - the TREASURY tile's until 0.7.24: the three figures, EARNED, SURPLUS and BANKED (0.7.31's names, the same on the Government tab), and why they differ. |

### THE MONEY BLOCK (0.7.24) (lines 2587-3111)

| line | len | member | says |
|---:|---:|---|---|
| 2615 | 65 | `private Region moneyBlock()` | The cash at its own size, what the month EARNED under it (not how far the month moved the cash: see above), and a door to Finances. |
| 2692 | 36 | `private String moneyWhy(DebtManager market, ForeignAccounts fx)` | The rate tile's (i): the price of money three ways (0.7.4) - Jerus: "the bank rate, the central bank rate, both should be shown, as well as the rate you borrow in" - and the currency both ways, against its parity. |
| 2737 | 21 | `private Region headlineTile(Headline t)` | One tile (0.7.24, the mockups' shape): its label in its area's colour and a small sparkline on the top row, the figure under them, and the change line across the tile's whole width - in the longest of its wordings tha... |
| 2760 | 8 | `private void openHeadline(Headline t)` | What a tile's click opens: GDP its own page, Sectors' The economy (UX20; it was Government's Output) - which has its door to the line in City History - and the others their line in City History. |
| 2781 | 4 | `private void openHistory(String[] keys)` | Opens City History with these lines picked: the tiles' click. |
| 2795 | 121 | **type** `static final class Sparkline extends Region` | A tile's sparkline: the last SPARK_MONTHS of its series, a month a point, the months recorded as nothing (NaN) left out; a faint fill under the line and a dot on the latest month, in its area's colour. |
| 2806 | 7 | `Sparkline()` _(in UserInterface.Sparkline)_ | A sparkline with no series yet, told its figures by set() (the header's tiles keep theirs, UP2). |
| 2814 | 4 | `Sparkline(double[] series, List<Integer> months, String colour)` _(in UserInterface.Sparkline)_ |  |
| 2824 | 31 | `void set(double[] series, List<Integer> months, String colour)` _(in UserInterface.Sparkline)_ | The line told its figures: the points, the months they sit at and the colour. |
| 2856 | 5 | `protected void layoutChildren()` _(in UserInterface.Sparkline)_ |  |
| 2862 | 53 | `private void paint(double w, double h)` _(in UserInterface.Sparkline)_ |  |
| 2923 | 102 | `private HBox clockBlock(boolean inCity)` | The clock, docked at the header's left (0.7.21): the play button, the date, the month's figure and the speed - and why the clock stopped itself, when it did. |
| 3027 | 16 | `private Label speedArrow(String glyph, int step)` | One of the speed's two arrows: a rung down or up the ladder, the reading changed in place. |
| 3045 | 36 | `private HBox ratingAndInbox(boolean inCity)` | The credit rating's chip and the inbox's envelope, at the header's right ("Needs you" stood by them from 0.7.24 until the alert row, UX3). |
| 3086 | 16 | `private Label menuButton()` | The strip's Menu (UX2; the rail's foot from 0.7.21, where it replaced the gear): the game menu, lit while it is open. |
| 3104 | 7 | `static String ratingColour(String rating)` | A rating's verdict: investment grade is good, BB and B a watch, below that bad. |

### THE INFLATION TILE'S WORDS (0.7.45), pure for the probe (lines 3112-3242)

| line | len | member | says |
|---:|---:|---|---|
| 3120 | 10 | `static String[] anchorLine(Game g)` | The INFLATION tile's line, longest first: what people expect inflation to be and how far they believe the bank - "expect 2.2% · trust 82%", "exp 2.2% · 82%", "exp 2.2%" - and before the basket is based, when everyone ... |
| 3132 | 7 | `private static String[] yearly(boolean rate, String[] line)` | "a year" ahead of the longest wording where the rate is a year's (UX23): said in the line, which gives way when the strip is tight, not in the figure, which never does. |
| 3141 | 4 | `static String anchorTone(Game g)` | ...its tone: NEEDS YOU's PRICES row - plain at rest, amber in a month trust fell, red when it fell under half. |
| 3147 | 17 | `static String inflationTip(Game g, String off)` | ...its tooltip: the year's rate, how far off the target (`off`, the old line, or null with no rate yet), what people expect and why, and the level. |
| 3166 | 27 | `static String inflationMore(Game g)` | ...and its (i): the figure's colours, the trust paragraph, and before the first rate when it comes. |
| 3195 | 8 | `static String ordinal(int n)` | "sixtieth", "twenty-fourth": a month's share of the way, as the (i) says it. |
| 3219 | 6 | `static String inflationColour(double inflation, double target)` | Good near the player's target, amber off it, red once prices run past it or collapse. |
| 3227 | 5 | `private static String rateColour(ForeignAccounts fx)` | Secondary grey near parity, amber past ForeignAccounts.PARITY_WATCH either side, red past PARITY_FAR (0.7.35: the one parity rule; a pinned rate is grey). |

### THE MAIN MENU (0.7.21) (lines 3243-3941)

| line | len | member | says |
|---:|---:|---|---|
| 3294 | 40 | `private void showTitleLayer(boolean show, boolean dim, boolean keep)` | The title layer shown or taken away, and emptied for the screen about to draw on it. |
| 3336 | 1 | `StackPane titleContent()` | Where the main menu and the founding screen put what they draw, and menuPage() its panel (0.7.22). |
| 3349 | 10 | `private static boolean coldMenu(String screen)` | The menu's own screens, which draw over the backdrop while no city is open. |
| 3361 | 21 | `VBox menuPage()` | Where one of those screens draws: the middle column in a city; a panel over the backdrop, centred and scrolling if it must, when none is open. |
| 3394 | 72 | `static void drawBackdrop(javafx.scene.canvas.GraphicsContext g, double w, double h)` | The backdrop: the city's line rising behind a skyline of flat blocks, a few of their windows lit in the four area colours. |
| 3468 | 1 | **type** `private record KnownSave(long modified, long size, SaveHeader header)` | A save's header, kept while its file is unchanged, so the menu can read eleven slots without parsing eleven files every time it opens. |
| 3472 | 15 | `SaveHeader headerOf(int slot)` | A slot's header, read again only when its file has changed; null for an empty or unreadable slot. |
| 3489 | 7 | `private static String savedWhen(long savedAt)` | "saved 20:38" today, "saved 29 Sep 20:38" this year, with the year before that. |
| 3497 | 204 | `void showMainMenu()` |  |
| 3710 | 5 | `boolean anySaveFile()` | Whether the save folder holds a save file in any slot, the autosave included, readable here or not (TOUR2): a player with one, even one too old to load, is not new. |
| 3756 | 11 | `static void tightenMenu(VBox column, Label line, double gaps, double faces)` | The menu's column at two shares of closed, each from 0 (the mockups') to 1 (the least): its gaps and the strapline's foot, then its buttons' height and padding (SCW1, MFT1). |
| 3769 | 3 | `static void bareMenu(VBox column, boolean bare)` | The menu's buttons with the words under them, or bare, the word alone: the last room a short window's column gives (TOUR2). |
| 3780 | 1 | `private Button menuButton(String text, String under, boolean primary)` | One of the menu's buttons: a word, and under the primary one what it goes back to. |
| 3783 | 20 | `private Button menuButton(String text, String under, boolean primary, boolean big)` | ...or, big, a new player's first button: the tutorial's, really visible (TOUR2). |
| 3805 | 39 | **type** `private static final class MenuButton extends Button` | The menu's face keeps its fitted padding when the pointer changes its colour. |
| 3812 | 6 | `MenuButton(boolean primary, double face)` _(in UserInterface.MenuButton)_ |  |
| 3820 | 7 | `void bare(boolean bare)` _(in UserInterface.MenuButton)_ | The words under its word shown, or not (bareMenu). |
| 3828 | 6 | `void setVerticalPadding(double value)` _(in UserInterface.MenuButton)_ |  |
| 3835 | 8 | `private void paint()` _(in UserInterface.MenuButton)_ |  |
| 3856 | 47 | `private VBox yourCities(double wide)` | YOUR CITIES: the slots saved last, newest first, as cards - the city's name, its slot, its people and its month, and when it was saved. |
| 3908 | 33 | `private VBox cityCard(int slot, SaveHeader header)` | One saved city: its name and slot, its people and month, when it was saved; a click loads it. |

### THE SAVE SYSTEM (lines 3942-4243)

| line | len | member | says |
|---:|---:|---|---|
| 3958 | 34 | `private String slotSummary(int slot)` | One line describing what is in a slot, or that it is empty. |
| 3993 | 13 | `private String slotTitle(int slot)` |  |
| 4008 | 30 | `private VBox slotRow(int slot, java.util.function.IntConsumer onPick, boolean disableEmpty)` | A slot row: the label on the button, the city underneath it. |
| 4039 | 25 | `void showSavingMenu()` |  |
| 4071 | 41 | `private void showSaveSlotConfirm(int slot)` | Confirms one slot, and takes the optional name. |
| 4113 | 22 | `private void showLoadMenu()` |  |
| 4136 | 29 | `private void loadSlot(int slot)` |  |
| 4173 | 13 | `void openCity()` | Where a city opens. |
| 4198 | 45 | `private void anotherCity()` | Another city has just replaced the one on screen - founded, or loaded (0.7.20): its toasts and its purchases are not this one's. |

### WHAT THE WINDOW MAY KEEP OF A CITY (NGR1, 2026-11-30) (lines 4244-4308)

| line | len | member | says |
|---:|---:|---|---|
| 4265 | 25 | `private void leaveTheLastCity()` | The player has opened another city - a founding, or a load that went through: nothing half made of the last one is this one's. |
| 4292 | 16 | `void foundCity(Founding choices)` | The founding screen's last step: found the city as chosen, and offer its opening policies (FO2), whose Start or Skip opens it. |

### THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) (lines 4309-4453)

| line | len | member | says |
|---:|---:|---|---|
| 4335 | 8 | `private void saveInBackground(int slot, String slotName)` |  |
| 4345 | 9 | `private void saveLanded(int ticket, GameFiles.Result result)` | The writer's report, on the FX thread: an older Save's is ignored; the page, if it is showing, is filled in place. |
| 4355 | 26 | `private void showSaveResult()` |  |
| 4383 | 47 | `private void fillSaveResult()` | Sets the three lines from saveLanded (null while the Save is in the writer); every value is set on both sides. |
| 4444 | 9 | `private void toggleFullScreen()` | In and out of full screen, and remembered. |

### QUIT ASKS FIRST (0.7.20) (lines 4454-4520)

| line | len | member | says |
|---:|---:|---|---|
| 4470 | 31 | `private void showQuitDialog()` |  |
| 4503 | 7 | `private void openDialog(StackPane layer, List<Button> buttons)` | Both confirmations start on their safe button and take over keyboard focus until closed. |
| 4512 | 8 | `private void closeQuitDialog()` | Close the dialog that is up, Quit's or a confirmation: Cancel, or Esc. |

### A CONFIRMATION, WITH THE MONEY IN IT (0.7.22) (lines 4521-4590)

| line | len | member | says |
|---:|---:|---|---|
| 4533 | 57 | `void confirm(String ask, String why, java.util.List<String[]> lines, String yesText, Runnable yes)` |  |

### EVERY TOOLTIP, DRESSED ONCE (0.7.20) (lines 4591-4633)

| line | len | member | says |
|---:|---:|---|---|
| 4613 | 13 | `private void dressTooltips()` |  |
| 4628 | 5 | `static void hideTooltips()` | Every tooltip showing, put away - so one is not left hanging over the menu Esc opens. |

### SETTINGS. (lines 4634-4736)

| line | len | member | says |
|---:|---:|---|---|
| 4642 | 94 | `void showSettingsMenu()` |  |

### the Credits page (CR1, 2026-11-09) (lines 4737-4875)

| line | len | member | says |
|---:|---:|---|---|
| 4746 | 37 | `private void showCreditsMenu()` | The Credits page: the data's, fonts', icons' and libraries' notices and licences in full, each as Credits reads it from the jar (the game is sold, and those licences ask that the credit reach the player). |
| 4800 | 35 | `private VBox volumeRow(String label, int value, String what, java.util.function.IntConsumer set)` | A volume (SND1): its name, a slider from 0 to 100 in VOLUME_STEPs and the figure, what it is under them. |
| 4837 | 4 | `private void keepVolume()` | A volume let go: kept on disk, and a click at the new level. |
| 4846 | 29 | `private VBox toggleRow(String label, boolean on, String what, Runnable flip)` | A setting: what it is, what it does, and a switch that says which way it is set without having to read the word next to it. |

### THE MAIN SCREEN IS GONE, AND THAT IS THE POINT. (lines 4876-4898)

### ECONOMY IS GONE, AND IT SPLIT IN TWO. (lines 4899-4915)

### THE SCROLLER (lines 4916-4999)

| line | len | member | says |
|---:|---:|---|---|
| 4931 | 3 | `javafx.scene.control.ScrollPane scrolled(VBox column)` | A left-aligned column inside a scroll pane, which these screens all want. |
| 4942 | 3 | `javafx.scene.control.ScrollPane scrolled(VBox column, double chrome)` | this scroller - a title alone is about 150; a title with a vitals bar and two strips pinned over it is a good deal more, and getting it wrong is a scrollbar that appears when there is nothing to scroll. |
| 4951 | 45 | `javafx.scene.control.ScrollPane scrolled(VBox column, double chrome, boolean fromBottom)` | The same, with the position kept from the bottom of the page instead of as a fraction (fromBottom) - for a page that grows and shrinks ABOVE the controls the player is using; see keptScrollerFromBottom. |

### WHAT THE HARNESS READS. BuildMenuCheck sits in the model package and (lines 5000-5023)

| line | len | member | says |
|---:|---:|---|---|
| 5008 | 1 | `public List<String> whatItDoes(BuildingsTemplate t)` |  |
| 5009 | 1 | `public List<String> whatCareItGives(BuildingsTemplate t)` |  |
| 5010 | 1 | `public String jobLabel(JobType job)` |  |
| 5013 | 6 | `public List<String> buildPages()` | Build's pages as the window names them: where it opens (BuildScreen.BUILD_HOME), then the strip's categories in order. |
| 5021 | 1 | `public String buildOpensOn()` | The page Build opens on in this window now: the Overview, until the player opens a category (0.7.24). |

### SIMULATE MULTIPLE MONTHS (lines 5024-5452)

| line | len | member | says |
|---:|---:|---|---|
| 5032 | 54 | `private void showSimulateMonthsMenu()` |  |
| 5098 | 225 | `private void showSimulateResultMenu(int requested, int completed)` | What happened while the player was not watching. |
| 5325 | 10 | `private void addSkipLine(VBox section, String label, double start, double end, double change, boolean isMoney)` | "Population  192 -> 664  (+472)", coloured by direction. |
| 5344 | 20 | `private void addChangeLine(VBox section, String label, double change, boolean isMoney, boolean higherIsBetter)` | A signed change, coloured by whether it is good news. |
| 5366 | 3 | `void showSectorReport(String title, VBox column, Runnable back)` | Shared scaffolding for the sector report screens - of which none is left: Household money, the last, became a page of its own in 0.7.27, and nothing calls this now. |
| 5376 | 75 | `void showSectorReport(String title, VBox column, Runnable back, Button extra)` | somewhere else - e.g. the industrial report linking to its financial statements. |

### THE FRAME FOLDS AWAY (0.7.24) (lines 5453-5615)

| line | len | member | says |
|---:|---:|---|---|
| 5481 | 3 | `public void openBorrowTicket()` | The borrow ticket opened over the map (UX15; BorrowTicket): the one method a console's Borrow calls, and Finances' "Quick borrow". |
| 5486 | 4 | `public void openBorrowFor(ham.citybuildersim.Borrowing.Ask ask)` | Finances' Borrow, At home, opened on a whole ask taken (UX16): Build's funding page's "More ways to borrow", the gap filled in as a bond's sale that raises it. |
| 5495 | 8 | `void toastsOver(double tall)` | The toasts stand over what lies at the stage's foot, `tall` pixels of it: the borrow ticket while it is out, the bottom console where it reaches their corner (UXE1); nothing for none. |
| 5505 | 3 | `double toastsLifted()` | How far over the stage's foot the toasts stand lifted (BorrowBench, ToastRoom). |
| 5510 | 10 | `private void placeFrame()` | The construction panel and its tab, shown as the player left them - and none of it on the menus - and the frame. |
| 5522 | 1 | `boolean narrowNow()` | Whether the page on show is drawn in its narrow form, in the panel beside the map (UX10; Frame.inPanel()); a window with no frame, a bench's, draws the form its bench asks for. |
| 5532 | 3 | `Object inputMeaning()` | What a held arrow or a second click on the same node means now, as one reading the input fence compares (InputFence, TOUR2): where it reads differently, the arrow's repeats, or the second click, act on nothing. |
| 5547 | 6 | `static HBox constructionTabBox()` | The building chip, empty: the construction panel's door in the strip (UX2; the panel's fold on the stage's right edge, 44 wide, until then), its parts in a row (refreshConstructionTab()). |
| 5564 | 4 | `void refreshConstructionTab(boolean inCity, boolean open)` | The tab the construction panel folds to, drawn kept (UP7; tabPool): a crane, how many sites, and the words down it. |
| 5572 | 43 | `private void drawConstructionTab(boolean inCity, boolean open)` |  |

### CONSTRUCTION PANEL (lines 5616-5991)

| line | len | member | says |
|---:|---:|---|---|
| 5641 | 6 | `void refreshConstructionPanel()` | The construction panel, drawn kept (UP2): the nodes the last draw made, with this month's sites set on them (sitesPool). |
| 5648 | 7 | `private void drawConstructionPanel()` |  |
| 5656 | 21 | `private HBox constructionHead()` |  |
| 5679 | 67 | `private void constructionBody(List<javafx.scene.Node> into, BuildingManager buildingManager)` | ...and what is under the head: the output, the sites or the idle line, the logs. |
| 5747 | 37 | `private void constructionSites(List<javafx.scene.Node> into, BuildingManager buildingManager, List<BuildingsStacks> sites, int ...` |  |
| 5786 | 55 | `private VBox siteRow(BuildingsStacks site, BuildingManager.Plan pacePlan)` | One site's row: its name, its bar, and its months. |
| 5843 | 8 | `static Region areaSwatch(String colour, double size)` | A small square in an area's colour, before a heading (0.7.21): the pages' titles' swatch, smaller. |
| 5865 | 11 | `private void addDemolitionLog(List<javafx.scene.Node> into)` | What the city has lost lately, under what it is building. |
| 5877 | 49 | `private javafx.scene.Node demolishedLog(List<javafx.scene.Node> into, java.util.List<DemolitionLog.Entry> lost)` |  |
| 5939 | 13 | `private void addBuildLog(List<javafx.scene.Node> into)` | What the city has GAINED lately, above what it has lost. |
| 5953 | 37 | `private javafx.scene.Node builtLog(List<javafx.scene.Node> into, java.util.List<BuildLog.Entry> built)` |  |

### THE RAIL (lines 5992-6274)

| line | len | member | says |
|---:|---:|---|---|
| 6033 | 1 | **type** `private record Tab(String key, String svg, String label, String name, Runnable go)` | One destination. |
| 6040 | 14 | `static String areaOf(String key)` | Which of the four areas a rail key is in (0.7.21): building and land, people and services, business and trade, money and policy. |
| 6061 | 16 | `Label pageTitle(String text)` | A page's title, with its area's swatch before it (0.7.21): a small square in the colour of the rail tab that owns the screen showing, as the mockups set the title. |
| 6108 | 56 | `private Tab[] tabs()` | The rail, in the order a city is actually run. |
| 6175 | 60 | `String tabFor(String screen)` | Which tab owns the screen that is showing. |
| 6241 | 7 | `void refreshTabRail()` | The rail, drawn kept (UP2): the twelve destinations, the gap, the minimap and Menu. |
| 6249 | 14 | `private void drawTabRail()` |  |
| 6270 | 4 | `void openMapOn(MiniMapFrame.Box frame)` | The minimap's click (0.7.134): the land office, as its rail button opens it, and its map over the window on the minimap's frame - the city's built-up ground (MiniMapFrame.frame(); none yet, as Expand opens it). |

### THE RAIL GOES TO THE TOP OF ITS SECTION, NOT TO WHERE YOU LEFT OFF (lines 6275-6513)

| line | len | member | says |
|---:|---:|---|---|
| 6323 | 5 | `private void goHome(Tab tab)` | Press a tab: forget where you were inside it - Build's category apart, since 0.7.20 - and land at the top. |
| 6350 | 27 | `private void resetSection(String key)` | A section's own idea of where you were, forgotten. |
| 6383 | 34 | `Runnable sectionsAgain()` | Every selection resetSection forgets, and Build's category, which the rail keeps, as they stand now: run, it puts them back (TOUR2, REV-TOUR2 1 and 8). |
| 6419 | 4 | `void openHome(String key)` | A rail page opened at its home, Build on its Overview though the rail keeps Build's category: the tour's cards (TOUR2, REV-TOUR2 1). |
| 6449 | 64 | `private VBox railButton(String svg, String label, String name, String area, boolean active, Runnable go)` | One button on the rail: its icon over its name (0.7.21). |

### THE INBOX (lines 6514-6559)

| line | len | member | says |
|---:|---:|---|---|
| 6547 | 12 | `void refreshInbox()` | The envelope and the toasts. |

### the envelope (lines 6560-6809)

| line | len | member | says |
|---:|---:|---|---|
| 6567 | 5 | `void refreshInboxButton()` |  |
| 6573 | 54 | `private void drawInboxButton()` |  |
| 6641 | 69 | `VBox noticeRow(Notice notice)` | One notice: its title, and its body when it is unfolded. |
| 6711 | 22 | `String dealLabel(String key)` |  |
| 6743 | 55 | `void deal(Notice notice)` | Take the player to the control that answers it. |
| 6800 | 9 | `void openLandmass(int island)` | The card that would link a landmass: its bridge's or its port's, or the land office where the shore must be bought first. |

### AN ALERT DISMISSED (UX3) (lines 6810-6863)

| line | len | member | says |
|---:|---:|---|---|
| 6819 | 1 | `AlertRow alertRow()` | The alert row. |
| 6822 | 7 | `void dismissAlert(Alerts.Kind kind)` | Puts an alert away until it worsens a step or for a year (Alerts.dismiss()), with the toast that takes it back. |
| 6831 | 5 | `void undismissAlert(Alerts.Kind kind)` | ...and back on the row. |
| 6838 | 25 | `private void toastDismissed(Alerts.Alert a)` | "Dismissed · Streets jammed · Undo", and when it is back. |

### TOASTS (0.7.20) (lines 6864-6991)

| line | len | member | says |
|---:|---:|---|---|
| 6925 | 1 | `int toastLifeCount()` |  |
| 6928 | 4 | `private void stopToastLives()` | The owning window or city is gone: no toast can finish against its old stack. |
| 6934 | 14 | `private void refreshToasts()` | New urgent letters become toasts (an alert's notices are its mark's, UX3); read or settled ones leave the stack. |
| 6953 | 17 | `Label toast(Notice notice)` | One letter's toast: its title, a timer, and a door to the inbox. |
| 6972 | 19 | `private javafx.animation.Animation toastLives(Region toast, double seconds)` | A toast's life started: it stays, fades and leaves the stack; held while the pointer is on it, so it cannot fade under a click. |

### TIME, AND WHAT THE MONTH IS WORTH (lines 6992-7277)

| line | len | member | says |
|---:|---:|---|---|
| 7022 | 62 | `private void startClock()` | Starts the frame loop. |
| 7091 | 10 | `void hearTheMonth()` | The month on show, told to the sound (SND1) as the frame lays it (placeFrame()): an alert red that was not, or a milestone, the People page's own (PeopleScreen.milestone()). |
| 7103 | 4 | `private void drawPaced()` | The clock's redraw of the open screen: begun for the pace, which takes its cost when the layout pass after it is done. |
| 7124 | 12 | `private void holdPresses()` | A PRESS IS NEVER REBUILT AWAY (0.7.40; see the clock's fields): a press anywhere in the window holds the clock's redraw, and the release lets it go once the release - and the click the scene makes of it - has been del... |
| 7141 | 9 | `private void released(javafx.scene.input.MouseEvent e)` | A release heard: its button up at once, and the hold let go once the release, and the click the scene makes of it, are delivered (a runLater, after both) - if no button is down by then: a fresh press before it keeps i... |
| 7157 | 10 | `private void watchPressed(Object target)` |  |
| 7169 | 5 | `private void letAllGo()` | No button is down after all: a move without one, or the window gone from under the pointer. |
| 7176 | 6 | `private static boolean holdsClock(Object target)` | Whether what is pressed, or what it stands on, is something the clock waits for (HOLDS_CLOCK). |
| 7184 | 6 | `private void setPressHeld(boolean held)` | Holds the redraw, or lets it go - and says so on the scene, for TimeChart. |
| 7197 | 4 | `void redrawSoon()` | The open screen redrawn on the next frame no button is held on (0.7.40): for a change made as a press takes the focus - Finances' ask, set as its box is left - which a redraw at once would take from under the release. |
| 7203 | 4 | `static boolean pressHeld(javafx.scene.Node node)` | Whether a mouse button is down in the scene a node is in (0.7.40): what a redraw on a timer waits for. |
| 7215 | 6 | `private void paintDay()` | The day, repainted in place. |
| 7229 | 3 | `private String speedReached()` | The speed's reading between the arrows (UP2, UP7): the speed reached, alone and in amber, in place of the rung, when the months landed over the last two seconds add up to more than a tenth under the rung ("39×" for a ... |
| 7234 | 4 | `private static String speedStyle(boolean amber)` | The reading's style: the figures' face at 11 px, in the header's heading colour at pace and in amber (WARN) when the city is short of the rung. |
| 7254 | 10 | `double speedWidth()` | The reading's width, for ever (UP7): the widest text it can show - every rung's words and every speed ClockPace can say it reached under the top rung - measured once in the label's own font (the figures' face, 11 px),... |
| 7269 | 8 | `void paintSpeed()` | The reading, repainted in place and only where it changes (the words, the colour): no rebuild, and no layout for a figure that is the same. |

### THE CHART OVER THE WHOLE WINDOW (0.7.23) (lines 7278-7487)

| line | len | member | says |
|---:|---:|---|---|
| 7308 | 4 | `void panKeysTo(MapView map)` | ...set, or cleared with null: the map that had them lets go of any key held, whose key-up it would no longer hear (REV-UX2). |
| 7314 | 3 | `private MapView landMap()` | The land office's map with its own head on the ground (the map over the window until UX2), or null: what a replay moves and Follow opens and closes. |
| 7319 | 3 | `private MapView groundMap()` | The plain ground where it is in front of the page or beside the panel, or null: where a click opens a building's card (UX5). |
| 7329 | 3 | `void showChartFullScreen(Region pane, Label clockLine, java.util.function.Consumer<Boolean> leave)` | Lays the chart's pane over the whole window. |
| 7341 | 22 | `void showChartFullScreen(Region pane, Label clockLine, java.util.function.Consumer<Boolean> leave, boolean underHeader)` | ...or, with `underHeader` (MS1, the expanded map's: Jerus, 2026-10-26, "i should be able to see the top part of the screen aka population, gdp, treasury, rate, exchange rate inflation all that i already see"), laid ov... |
| 7371 | 3 | `private double headerHeight()` | The header's height as laid out, never under its own minimum (it has not been laid out before its first pulse). |
| 7376 | 1 | `double chartFullTop()` | How far down the window the overlay starts: the header's height while it lies under it (MapView.fitPane() sizes the canvas to the room under), 0 over the whole window. |
| 7379 | 9 | `private void letGoOfHeader()` | The header's listener removed and the overlay's margin back to none: the pane may be laid again, over all of the window or under it. |
| 7395 | 3 | `private void mapAwayFromHeader()` | A header control that opens a panel under the pane (the inbox's list) takes the map away first (MS1), as another screen's coming does (clearMenu()): the panel would open hidden under it. |
| 7400 | 8 | `void closeChartFullScreen()` | Takes the pane off the window; the screen redraws its page. |
| 7410 | 4 | `private void leaveChartFullScreen(boolean redraw)` | Esc, P or another screen: the screen's own way back, which calls closeChartFullScreen(). |
| 7416 | 1 | `boolean isChartFullScreen()` | Whether a chart has the whole window. |
| 7419 | 1 | `boolean isShowing(String screen)` | Whether this screen - a clearMenu() name, "showHistoryMenu" - is the one on show: a late redraw asks before it draws. |
| 7426 | 4 | `double clockMonths()` | The game's clock in months (0.7.97, batch O13): the month and the share of the next the clock has run - what the map's boats sail on (MapView.BOAT_GAME_MONTHS). |
| 7432 | 4 | `String clockWords()` | The date and what the clock is doing, for a line that stands in for the header: "14 February 2151 · paused". |
| 7438 | 8 | `private static boolean overAChart(Object target)` | Whether a wheel event's target is inside a chart that takes the wheel (TimeChart.WHEEL_OWNER). |
| 7460 | 11 | `private boolean stopIfSomethingHappened()` | Stops the clock when the city has something to say, if the player wants that. |
| 7473 | 14 | `void setClockRunning(boolean run)` | Play, or pause. |

### THE DEMO'S END (CAP1, 2026-12-12). (lines 7488-7534)

| line | len | member | says |
|---:|---:|---|---|
| 7505 | 3 | `private boolean atTheCap()` | Whether the city on show is at the demo build's cap. |
| 7510 | 6 | `private boolean stopAtTheCap()` | At the cap, the clock stopped and the closing screen asked for; false, and nothing done, anywhere else. |
| 7518 | 4 | `void showDemoEnd()` | The closing screen, Continue's way back kept as Esc keeps it (showMainMenu) so "Read the city" returns to the screen it covered. |
| 7524 | 4 | `void backToTheCity()` | Back from the closing screen to the city, on the screen it covered: Continue's way (showMainMenu). |
| 7530 | 4 | `static String speedLabel(int index)` | "0.25×", "1×", "10×" - no trailing zeros on the round ones; the header's speed reads it (0.7.21: "×", the mockups', for "x"). |

### TWELVE PIPS, AND ONE OF THEM MOVED. (lines 7535-7569)

| line | len | member | says |
|---:|---:|---|---|
| 7556 | 13 | `static void popPip(Region pip)` | A quarter second of "that landed", on the figure the month just changed - and since 0.7.26 on the land office's figures the month moved. |

### THE REPLAY AND THE RECORDING (TR1, 2026-10-31) (lines 7570-8039)

| line | len | member | says |
|---:|---:|---|---|
| 7597 | 4 | `ReplayMode replayMode()` | The replay's mode, made when first asked for: the first main menu is drawn in start() before the recorder is, and a harness's window never starts. |
| 7603 | 5 | `private void startReplayAndRecording()` | Called at the end of start(): the recorder listening to this scene. |
| 7614 | 10 | `public void stop()` | The platform calls this as the last window goes: the input log is closed (flushed) with it, and the city is autosaved as Quit autosaves it (UP6), unless a broken skip has suspended autosaves (UP6b). |
| 7626 | 3 | `private void stopRecorder()` | The input log closed, if one is open: before Quit's System.exit, and when the window closes. |
| 7631 | 3 | `boolean replayOn()` | Whether a replay is on: the game on screen is its throwaway copy. |
| 7636 | 5 | `private boolean replayKey(javafx.scene.input.KeyEvent e, boolean typing)` | A key the replay takes (ReplayMode.key()); false when none is on. |
| 7645 | 4 | `Reenactor reenactor()` |  |
| 7651 | 3 | `boolean typingNow()` | Whether the focus is in a text field: the key handler's `typing`. |
| 7661 | 4 | `boolean escapeOpensMenu()` | Whether Esc would open the game menu now (TR2: Follow drops it then). |
| 7667 | 3 | `boolean pOpensMenu()` | Whether P (not typing) would open the game menu now: it does whenever no dialog is up, and it leaves the full chart on the way. |
| 7672 | 3 | `private double replayClockMonths()` | The clock the map's boats, trains and trucks sail on in a replay (ReplayMode.clockMonths()). |
| 7677 | 3 | `private boolean replayMenu()` | In a replay: the replay's own menu drawn in place of the main menu; false otherwise, and the main menu draws. |
| 7682 | 3 | `private void addReplayEntries(VBox column)` | The menu's two entries (ReplayMode.menuEntries()), placed above Quit. |
| 7687 | 3 | `void showReplayList()` | The list of recordings. |
| 7692 | 3 | `private void replayRetitle()` | The window's title for a replay, after openCity() has set the city's. |
| 7697 | 3 | `private boolean replayKeepsMap()` | Whether a load in a replay leaves alone the map and its view: the land office's is the next shot's start, and the plain ground's (UX5) the one the sitting's next click is in. |
| 7705 | 8 | `void replayAnotherMonth()` | Another month of the replay's city on screen, loaded whole: as replayAnotherCity(), and the plain ground keeps its view, its card and its lit set, under a page too, as the sitting it replays did from month to month (U... |
| 7715 | 3 | `void replayMapChanged()` | The land office's map redrawn from the copy's new map (a quick step swapped it). |
| 7720 | 8 | `double[] loggedMapView()` | The view the input log keeps, {globe, a, b, scale, roll, plain} (MapView.replayView()): the land office's map's, else the plain ground's where that is in front of the page or beside the panel (UX5), else null. |
| 7730 | 4 | `double[] replayGroundView()` | The plain ground's view as the map reads it, or null while it is not in front. |
| 7736 | 3 | `boolean replayHoldsGround()` | Whether Follow holds the plain ground in front to the view its log has (ReplayMode.holdsGround()): the input re-enacted on it moves no view. |
| 7741 | 6 | `boolean replaySetGroundView(CameraPath.View view)` | A logged view put on the plain ground: false, and nothing done, while it is not in front. |
| 7749 | 3 | `ReplayCamera replayCamera()` | The replay's camera (MapView.replayCamera()), or null when no replay is on. |
| 7754 | 4 | `CameraPath.View expandedMapCameraView()` | The expanded map's view as a camera view (month 0), or null when it is not over the window (MapView.cameraView()). |
| 7760 | 4 | `CameraPath.View expandedMapWhole()` | ...and the widest view the camera flies out to (MapView.cameraWhole()). |
| 7766 | 4 | `void replayWake()` | The expanded map's frames asked for (the camera has a move to make). |
| 7772 | 4 | `void replayCancelMove(ReplayCamera camera)` | A cancelled camera move releases its store now, even when Ready has stopped the map's frames (CM1b). |
| 7778 | 1 | `void replayOpenMap()` | The land office's map over the window on the city, as Expand opens it (the replay's M key). |
| 7781 | 1 | `boolean replayMapOpen()` | Whether the land office's map is over the window (TR2: Follow opens, closes and moves it as the log says). |
| 7784 | 4 | `void replayCloseMap()` | The expanded map closed, the office drawn again, as Esc does it; nothing when it is not over the window. |
| 7790 | 4 | `void replaySetMapView(CameraPath.View view)` | A logged view put on the expanded map, as the camera puts a view (MapView.replayShowView()); nothing when the map is not over the window or is on the other kind of ground. |
| 7796 | 3 | `String replayTabOf(String screen)` | The rail tab a screen belongs to ("land", "bank"...), or "" for a screen that is on no tab (the game menus, the funding pages...). |
| 7801 | 11 | `boolean replayGoTab(String screen)` | Goes to the rail tab a screen belongs to, as pressing its rail button does (goHome); false when the screen is on no tab. |
| 7814 | 5 | `List<String> railKeys()` | The rail's keys, top to foot ("build", "land"... |
| 7821 | 1 | `String railIcon(String key)` | A rail entry's icon and its name on the rail, by its key (null for no such entry): the tour's rail card draws the rail's own (TOUR2). |
| 7822 | 1 | `String railLabel(String key)` |  |
| 7828 | 8 | `void railPress(String key)` | A rail button pressed (UX2): its page again closes onto the map; any other opens it, the land office's map head put away first. |
| 7841 | 5 | `private void noteSeen(String screen)` | The first hour's seen steps (TOUR1): the one seam every screen passes, clearMenu(), names the screen drawn - Build's, Policy's, and the Finances tab with its Borrow area on - and the step it is is put in seenSteps, so... |
| 7852 | 16 | `void doNextStep(FirstHour.Next next)` | The advice box's next step done (TOUR1; the link in the console's quick-build wing): the game's own action for it, as its own control does it - the clock's play (then the redraw), the page the alert's card names, the ... |
| 7870 | 4 | `void openRail(String key)` | A rail page opened as its button opens it, the land office's map head put away first (railPress() without its toggle). |
| 7876 | 9 | `boolean pressRail(String key)` | The rail button with this key pressed, as the player's click does (goHome); false for a key the rail has not (UX1). |
| 7888 | 1 | `Stage replayStage()` | What ReplayMode needs of this class's private parts, one small method each. |
| 7890 | 1 | `Scene replayScene()` |  |
| 7892 | 1 | `VBox replayPage()` |  |
| 7894 | 1 | `Button replayButton(String text, String under, boolean primary)` |  |
| 7896 | 1 | `boolean replayCityOpen()` |  |
| 7898 | 1 | `void replaySetCityOpen(boolean open)` |  |
| 7900 | 1 | `Runnable replayResumeTo()` |  |
| 7902 | 1 | `void replaySetResumeTo(Runnable again)` |  |
| 7904 | 1 | `void replayStopClock()` |  |
| 7915 | 5 | `void replayHoldPrefs()` | The copy takes prefs of its own (TR2-G): the player's values, in a copy that never writes (GamePrefs.copyForReplay), so a click in the copy on the construction tab, a map toggle or the Reports' pins changes the copy's... |
| 7922 | 5 | `void replayReleasePrefs()` | The replay is left: the player's own prefs are the window's again, as they were when it was entered. |
| 7929 | 4 | `void replayAnotherCity()` | Another city on screen (the copy's month loaded, or the real city given back): the per-city reset a load does, and the notices it already had not toasted. |
| 7934 | 1 | `void replayOpenCity()` |  |
| 7936 | 1 | `void replayQuit()` |  |
| 7938 | 1 | `void replayPlaceMenu(Runnable place)` |  |
| 7941 | 1 | `javafx.scene.Node replayTitleLayer()` | The layers that stay above the time bar: the title layer (the menu) and the dialog that is up. |
| 7943 | 1 | `javafx.scene.Node replayDialog()` |  |
| 7946 | 1 | `boolean replayPressHeld()` | Whether a mouse button is down: nothing is rebuilt or loaded under a press (0.7.40). |
| 7949 | 1 | `boolean replayGameMenuUp()` | Whether a menu of the game's own is up (the replay's menu, the list): the screens' keys and the time bar's step aside. |
| 7951 | 1 | `void replayHideTooltips()` |  |
| 7954 | 4 | `BorderPane replayRoot()` | The window's root: the BorderPane the header, the rail and the stage hang off, the first layer of windowStack. |
| 7960 | 1 | `boolean isCinematic()` | Whether cinematic mode is on. |
| 7963 | 1 | `boolean cinematicHidesChrome()` | Whether cinematic mode is on and takes the chrome away (not the form Follow keeps, TR2): what a map expanded in it follows. |
| 7973 | 3 | `void replayCinematic(boolean on)` | Cinematic mode on or off (ReplayMode: the C key and the bar's button). |
| 7982 | 34 | `void replayCinematic(boolean on, boolean keepChrome)` | ...and, with {@code keepChrome} (TR2, while Follow plays), the header and the rail stay and the map's pane stays under the header: the player's clicks that Follow re-enacts land where his layout put them. |
| 8018 | 3 | `private void replayCinematicPane(boolean underHeader)` | A pane laid under the header while cinematic mode is on (showChartFullScreen()) starts at the window's top. |
| 8023 | 16 | `private void liftChartPane(boolean lift)` | The expanded map's pane at the window's top (chartFullTop() 0, no margin) or, ending cinematic mode, back under the header as it was. |

