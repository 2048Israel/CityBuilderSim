# Pieces.java - 7,269 lines · 345 methods · 50 constants · interface

`ham/citybuildersim/ui/Pieces.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> The small pieces of text and layout every screen is made from: a sentence,
> an alert, a sub-heading, a grid and its cells, a chip strip, a vitals bar, a
> stacked bar, a limit cell - and, under the divider half way down, the
> helpers two screens turned out to share: the trend chart, the swatch, the
> step chip, the keyed bar, the (i) and its popover (0.7.21), the payer row,
> the icon, the ring and the bar (0.7.24), and since 0.7.26 what a redrawn
> screen is built from - the wide page, the section head and its hint, the
> grid of equal columns, the icon square, the tag, the stepper, a bar of
> segments and ticks, and a loan offered as a card; and since 0.7.27 the
> page's head, the chip, a ring as a card, a waterfall and a bullet bar;
> and since 0.7.28 a cause bar, a supply bar, a funnel, an effect scale,
> cohort bars, a door and the header's sparkline at any size; and since
> 0.7.29 rows on one scale, a hero card, a details fold kept on its
> screen, and a chip strip with an icon a chip; and since 0.7.30 pips and a
> grid of a sector's own figures; and since 0.7.31 a split ring and its
> key, ranked bars, and a bridge of figures with the steps between them;
> and since 0.7.32 columns of stacked segments and a setting's chips with
> the chosen one's line; and since 0.7.33 a ratio in its band, a ladder of
> rates drawn in their parts, two bars on one scale and a status banner;
> and since 0.7.34 a button that asks to be pressed and a door as a pill;
> and since 0.7.35 mirrored bars, a band track and a gauge card around it,
> diverging bars, and the Trade tab's band meter, moved here; and since
> 0.7.36 a figure before and after a move, and the staged tray; and since
> 0.7.37 a chart card's head and a range bar; and since 0.7.39 a search box
> and a gain or a loss in its colour; and since 0.7.45 who goes without,
> the hunger in its two halves.
> 
> Since 0.8.26 (study UP4) the helpers the People page reaches make their
> nodes through Kept, and the pictures among them (SegmentBar, Waterfall) are
> told their figures by set(); outside a kept draw Kept makes a new node, so
> every other screen gets what it got before. Since KP2 so do the helpers the
> Infrastructure, Services and Land pages reach, and the cause bar, cohort
> bars, effect scale and rows on one scale are told their figures by set()
> as the segment bar and the waterfall are; a style a hover changes is
> chosen from isHover() where it is set. Since KP6 so do the Government tab's: the split ring and its key, the ranked bars (a scope a
> line, keyed by the line, so the Policy tab's list shares them), the payer rows and the bridge.
> 
> Static for the same reason as Money and Statement: no state, used
> everywhere, called unqualified through an import static. The scroller is
> not here: scrolled() reads the shell's current screen, so it stayed there.

**Uses:** [Palette](Palette.md) (625), [Kept](Kept.md) (554), [DebtQuote](DebtQuote.md) (15), [Money](Money.md) (12), [PolicyScreen](PolicyScreen.md) (5), [UserInterface](UserInterface.md) (4), [MagnitudeSteps](MagnitudeSteps.md) (4), [HouseholdBalance](HouseholdBalance.md) (4), [StatementView](StatementView.md) (3), [ChartModel](ChartModel.md) (3), [NationalAccounts](NationalAccounts.md) (3), [Icons](Icons.md) (3), [Sector](Sector.md) (3), [Game](Game.md) (2), [CityNeeds](CityNeeds.md) (2), [PayTier](PayTier.md) (1), [PanelPieces](PanelPieces.md) (1), [TimeChart](TimeChart.md) (1), [DebtManager](DebtManager.md) (1), [Formats](Formats.md) (1), [BuildScreen](BuildScreen.md) (1), [PeopleScreen](PeopleScreen.md) (1)

**Used by (78):** [AlertRow](AlertRow.md), [AlertsScreen](AlertsScreen.md), [BankPanel](BankPanel.md), [BankScreen](BankScreen.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksBench](BooksBench.md), [BorrowBench](BorrowBench.md), [BorrowScreen](BorrowScreen.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [BuildCatalogue](BuildCatalogue.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [CityMap](CityMap.md), [CityRuns](CityRuns.md), [ConsoleBench](ConsoleBench.md), [ConstructionScreen](ConstructionScreen.md), [EconomyPage](EconomyPage.md), [FinancesBench](FinancesBench.md), [FinancesPanel](FinancesPanel.md), [FinancesScreen](FinancesScreen.md), [FirstHourBench](FirstHourBench.md), [Frame](Frame.md), [FundScreen](FundScreen.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [GatewayCheck](GatewayCheck.md), [GovernmentPanel](GovernmentPanel.md), [GovernmentScreen](GovernmentScreen.md), [HistoryScreen](HistoryScreen.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HungerCheck](HungerCheck.md), [InfrastructureScreen](InfrastructureScreen.md), [IslandNetCheck](IslandNetCheck.md), [IslandRailCheck](IslandRailCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [KeptSizesBench](KeptSizesBench.md), [KeptTextBench](KeptTextBench.md), [Ladder](Ladder.md), [LandScreen](LandScreen.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MoneyBench](MoneyBench.md), [NeedsBar](NeedsBar.md), [OpeningBench](OpeningBench.md), [PageDock](PageDock.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [PanelPieces](PanelPieces.md), [PartnersPage](PartnersPage.md), [PeopleScreen](PeopleScreen.md), [PolicyBench](PolicyBench.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyScreen](PolicyScreen.md), [RankingsScreen](RankingsScreen.md), [ResearchScreen](ResearchScreen.md), [ResearchView](ResearchView.md), [ResearchViewCheck](ResearchViewCheck.md), [SankeyPane](SankeyPane.md), [SectorPanel](SectorPanel.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [Settings](Settings.md), [SheetTable](SheetTable.md), [SummaryScreen](SummaryScreen.md), [TimeChart](TimeChart.md), [Tour](Tour.md), [TradePanel](TradePanel.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md), [WalkRows](WalkRows.md), [ZoningScreen](ZoningScreen.md)

## Sections

| line | section |
|---:|---|
| 85 | A FIGURE THAT GOES WHERE IT IS DECIDED. |
| 483 | · THE HELPERS THE SCREENS SHARE WITH EACH OTHER, moved 2026-09-18 (second pass): |
| 611 | · · where the recording starts |
| 639 | · · the scale |
| 670 | · · the grid |
| 682 | · · the years (0.7.23) |
| 717 | · · the lines |
| 750 | · · the labels |
| 767 | · · the key |
| 970 | TEXT IN THREE LAYERS: THE (i) (0.7.21) |
| 1178 | AN ICON, AND A RING (0.7.24) |
| 1327 | THE PIECES A REDRAWN SCREEN IS BUILT FROM (0.7.26) |
| 1573 | · a bar of segments |
| 1891 | · a loan as a card |
| 2150 | THE PIECES THE PEOPLE PAGE ADDED (0.7.27) |
| 2279 | · a ring as a card |
| 2362 | · a waterfall |
| 2675 | · a bullet bar |
| 2704 | THE PIECES THE SERVICES SCREEN ADDED (0.7.28) |
| 2727 | · a cause bar |
| 2961 | · a supply bar |
| 2989 | · a funnel |
| 3062 | · an effect scale |
| 3180 | · cohort bars |
| 3310 | · a door, and a spark |
| 3354 | THE PIECES THE INFRASTRUCTURE SCREEN ADDED (0.7.29) |
| 3424 | · rows on one scale |
| 3947 | THE PIECES THE SECTORS SCREEN ADDED (0.7.30) |
| 4120 | THE PIECES THE GOVERNMENT SCREEN ADDED (0.7.31) |
| 4321 | · ranked bars |
| 4517 | · a bridge |
| 4735 | THE PIECES THE FINANCES SCREEN ADDED (0.7.32) |
| 5068 | THE PIECES THE BANK SCREEN ADDED (0.7.33) |
| 5117 | · a ladder of rates |
| 5256 | · two bars on one scale |
| 5292 | · a status banner |
| 5319 | THE BUTTON THAT ASKS TO BE PRESSED (0.7.34) |
| 5588 | THE PIECES THE TRADE SCREEN ADDED (0.7.35) |
| 5683 | · a band track |
| 5843 | · a gauge card |
| 5901 | · mirrored bars |
| 6246 | · diverging bars |
| 6487 | THE PIECES THE POLICY SCREEN ADDED (0.7.36) |
| 6940 | THE PIECES CITY HISTORY ADDED (0.7.37) |
| 7040 | THE PIECES THE FUND ADDED (0.7.39) |
| 7159 | WHO GOES WITHOUT (0.7.45) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 5354 | `Pieces.Look.GO` |  |
| 5354 | `Pieces.Look.CHOOSE` |  |
| 5354 | `Pieces.Look.CREDIT` |  |
| 5354 | `Pieces.Look.HELD` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 147 | `Pieces.LAST_CELL` | `"pieces.lastCell"` | What vitalsBar leaves on its last cell, so that the cell is made at the next draw in the look the bar gives it (KP2b). |
| 149 | `Pieces.LIMIT_LOOK` | `"pieces.limitLook"` | The look limitCell supplied: a different maker's style must still be finished by vitalsBar. |
| 173 | `Pieces.LIMIT_CELL` | `190` | How wide a limit cell is, its padding included; its note wraps inside it. |
| 990 | `Pieces.POPOVER_WIDTH` | `360` | How wide a popover's text wraps. |
| 993 | `Pieces.MORE_IN_THE_MANUAL` | `"More in the manual"` | The line a popover may end with: the third layer's door, with no link until the manual has one. |
| 1047 | `Pieces.INFO_SIZE` | `16` | How big the (i) is drawn: its 24-unit grid at this many pixels. |
| 1113 | `Pieces.PAYER_NOTE` | `12` | The letters a payer's note has in its own column; a longer one stands under the payer's name. |
| 1116 | `Pieces.PAYER_NOTED` | `240` | ...and the room it has there (px). |
| 1176 | `Pieces.TILE_GAP` | `10` | The gap between cards in a row or a grid: Build's cards in their flow, the land office's shelf. |
| 1348 | `Pieces.PAGE_WIDE` | `1480` | The widest a redrawn page is laid out - Build's Overview and categories since 0.7.24, the land office since 0.7.26 - so a 1,920 window does not stretch a row of cards across the glass. |
| 1354 | `Pieces.PAGE_ROOM` | `new javafx.geometry.Insets(0, 18, UserInterface.PAGE_FOOT, 18)` | The room a wide page keeps around it: one object (KP2b). |
| 1366 | `Pieces.FRAME_ROOM` | `new javafx.geometry.Insets(0, 18, 4, 18)` | The room round the fixed frame over a scrolling page (KP2b: one object, for the frames of Sectors, the Bank, Finances and Trade). |
| 2436 | `Pieces.Waterfall.FIGURE_ROOM` | `16, NAME_ROOM = 12, ICON = 13` | The figures' line over the plot, the least the names under it take, and an icon's size. |
| 2747 | `Pieces.CAUSE_LABEL_ROOM` | `70` | How wide a part must be drawn to carry its name and figure under it; a narrower one is keyed. |
| 2783 | `Pieces.CauseBar.GAP` | `2, UNDER = 3, KEY_GAP = 12, KEY_ROW = 3` | Between the parts, under the bar, and between the key's entries and rows. |
| 2995 | `Pieces.FUNNEL_SHARE` | `"pieces.funnelShare", FUNNEL_HOLDER = "pieces.funnelHolder"` | What a funnel's bar keeps on itself (KP2b): the share of its holder's width it is bound to, and the holder it is bound to. |
| 3122 | `Pieces.EffectScale.TALL` | `44, Y = 22, DOT = 10` | Its height, how far down it the line runs, and the mark's size. |
| 3218 | `Pieces.CohortBars.AXIS` | `15` | Room under the bars for the near and far names. |
| 3521 | `Pieces.ScaleRows.ROW` | `26, GAP = 10, RULE_NAMES = 16, TAG_GAP = 6, ICON = 12` | A row's least height, the gap either side of the bar, the room the rules' names take over the rows, the gap before a tag, and an icon's size. |
| 3988 | `Pieces.FACT_WORD` | `6.4, FACT_FIGURE = 7.7, FACT_LINE = 430` | What a letter of a fact's label takes, what one of its figure takes, and what the two have of a line in the panel (UX10): past it the figure stands under its label. |
| 4174 | `Pieces.EVERYTHING_ELSE` | `"Everything else"` | What topSlices() calls the slices past its ramp, folded into one. |
| 4338 | `Pieces.RANK_BAND` | `12, RANK_ROW = 36` | How tall a ranked bar's band is, and the least a row takes. |
| 4341 | `Pieces.RANK_KEY` | `"rankBars.key"` | The property a ranked bar's row carries its line's key under, so a screen can find the row to scroll to. |
| 4544 | `Pieces.BRIDGE_TILE` | `200, BRIDGE_BAR = 56, BRIDGE_FIGURE = 64` | A bridge's tiles' width, its step bars' and its figures' (0.7.31). |
| 4547 | `Pieces.BRIDGE_NOTHING` | `.5` | A step under this, in the model's thousands, is nothing: half a thousand, below which signedTight() writes "$0". |
| 4798 | `Pieces.Columns.TOP` | `34, FOOT = 30, GAP = 8` | The room over the plot for a tag and a figure, under it for a label and its second line, and the gap between columns. |
| 5087 | `Pieces.BAND_SCALE` | `1.6` | How far past the top of its band a ratio's bar runs, as a multiple of the top: the band sits in the left of it, so a ratio well over its band reads as full (BankScreen's capital band's since 0.7.9). |
| 5151 | `Pieces.RUNG_ROW` | `30, RUNG_BAND = 12` | A rung's least height, and its bar's band. |
| 5363 | `Pieces.ACTION_TALL` | `40` | An action button's height on a card, where it is the thing the card is for. |
| 5366 | `Pieces.ACTION_INLINE` | `32` | ...beside a heading, where it shares a row with words: Build's "Build all three", the land office's "Buy the next 5". |
| 5369 | `Pieces.DOOR_TALL` | `30` | A door pill's height. |
| 5475 | `Pieces.ActionButton.GO` | `"pieces.actionButton.go"` | What a held button's go waits under while its press lasts (Kept.whenLetGo()). |
| 5578 | `Pieces.DOOR_ACCENT` | `"pieces.doorAccent"` | The key under which a door pill carries its accent, for the listeners added once to read. |
| 5956 | `Pieces.MirrorRows.ROW` | `28, BAR = 12, ICON = 18, GAP = 8` | A row's least height, its bar's thickness, an icon's size and the gaps between the columns. |
| 6298 | `Pieces.DivergingBars.ROW` | `30, BAR = 12` | A row's least height and its bar's thickness. |
| 6673 | `Pieces.TRAY_CHIPS_SHOWN` | `6` | How many staged changes show as chips, the newest: 25 sector rates staged on Who pays > Property made 13 rows of chips and put Apply under an 864 px window (REV-TXS1-T). |
| 6676 | `Pieces.TRAY_BUDGET_MIN` | `300, TRAY_BUDGET_PREF = 320` | THE BUDGET's width in the row at its narrowest and at its own, as the wide sheet's row had it (0.7.36). |
| 6679 | `Pieces.TRAY_BUTTONS` | `220` | The width of the row's column of buttons, Apply over Discard. |
| 6682 | `Pieces.TRAY_ROW_GAP` | `18` | The gap between the row's three parts. |
| 6685 | `Pieces.TRAY_BUTTON_GAP` | `6` | The gap between Apply and Discard one over the other in the row. |
| 6688 | `Pieces.TRAY_STACK_GAP` | `10` | The gap between Apply and Discard side by side in the stacked tray, and between its three layers. |
| 6691 | `Pieces.TRAY_PART` | `"tray.part", TRAY_CHANGES = "changes", TRAY_BUDGET = "budget", TRAY_EARLIER =...` | The key in a tray part's properties that names it for the benches, and its values: the changes' flow, THE BUDGET, the earlier changes' chip, the fold's scroller and the flow of chips in it. |
| 6695 | `Pieces.TRAY_FOLD_MAX` | `100` | The open fold's height at most, about three rows of chips: 25 changes staged leave 19 in it, and Apply stays in a 720 px window over PolicyScreen.PAGE_LEAST of page (REV-TXS1-T delta 2, REV-TXS1-B). |
| 6698 | `Pieces.TRAY_FOLD_GAP` | `6` | The gap between the newest changes and the open fold under them. |
| 6977 | `Pieces.RangeBar.TRACK` | `6, DOT = 10, TICK_W = 5, TICK_H = 14, PAD = 6` | The track's height, the dot's size, the tick's width and height, and the room either end so the dot is never cut. |
| 7112 | `Pieces.KEYED` | `"pieces.keyed"` | The key in a row's properties for its focus ring's listener being on it, and the ring. |
| 7113 | `Pieces.FOCUS_RING` | `new javafx.scene.layout.Border(new javafx.scene.layout.BorderStroke(javafx.sc...` |  |
| 7117 | `Pieces.TYPED` | `"pieces.typed"` | The key under which a search box carries the consumer of what is typed in it, for the listener added once to call. |
| 7177 | `Pieces.HUNGER_INFO` | `"The measure is struck at the top of the month on the last sale: what each " ...` | The (i): when the measure is struck, and what each half means. |
| 7204 | `Pieces.HUNGER_UNMEASURED` | `"nobody here at the last sale"` | GOING SHORT's note where the last sale measured nobody who is here (HouseholdBalance.isHungerMeasured()): a first month, or newcomers alone. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 996 | `private static javafx.stage.Popup popover` | The popover showing now, so opening another puts the first away. |
| 1632 | `private List<Segment> parts` |  |
| 1633 | `private List<Tick> ticks` |  |
| 1634 | `private double scale, band` |  |
| 1635 | `private boolean told` |  |
| 1637 | `private int caption` | The size of the numbers on its segments and the names under its ticks: a caption, or what captions() sets before the first set(). |
| 1638 | `private final Region track` |  |
| 1639 | `private final List<Region> drawn` |  |
| 1640 | `private final List<Label> labels` |  |
| 1641 | `private final List<Region> marks` |  |
| 1643 | `private final List<Tooltip> segTips` | The tooltip each segment's and each tick's region carries, or null where it has none. |
| 1645 | `private final javafx.beans.property.DoubleProperty first` | The first segment's amount while it grows (animateFirst()), or NaN when it stands still. |
| 2422 | `private List<Step> steps` |  |
| 2424 | `private int size` | The size of the figures and names, as waterfall() was told (the caption's unless a page asks for more). |
| 2425 | `private double[] from` |  |
| 2426 | `private double low, high` |  |
| 2427 | `private final List<StepColumn> columns` |  |
| 2428 | `private final javafx.scene.shape.Line zero` |  |
| 2430 | `private final javafx.beans.property.DoubleProperty grown` | How far the bars have grown out of the zero line, 0 to 1 (animate()). |
| 2432 | `private double[] layoutKey` | The figures the layout read at the last set(): the amounts and the words, to lay out again only when one moved. |
| 2433 | `private String layoutText` |  |
| 2440 | `final String shape` |  |
| 2441 | `final List<Region> bars` |  |
| 2442 | `final List<Tooltip> tips` |  |
| 2443 | `final Label figure` |  |
| 2444 | `final javafx.scene.Node mark` |  |
| 2445 | `final javafx.scene.shape.Line link` |  |
| 2775 | `private List<Part> parts` |  |
| 2776 | `private double band, total` |  |
| 2777 | `private final List<Region> blocks` |  |
| 2778 | `private final List<VBox> names` |  |
| 2779 | `private final List<HBox> keys` |  |
| 2781 | `private String laidOut` | What each part drew at the last set(), its figures and words in one string: the layout reads exactly these. |
| 3117 | `private double at` |  |
| 3118 | `private final Region line` |  |
| 3119 | `private final Label now` |  |
| 3120 | `private boolean told` |  |
| 3209 | `private double[] counts` |  |
| 3210 | `private double peak` |  |
| 3211 | `private int dangerFrom` |  |
| 3212 | `private double height` |  |
| 3213 | `private boolean told` |  |
| 3214 | `private final List<Region> bars` |  |
| 3215 | `private final javafx.scene.shape.Line divider` |  |
| 3216 | `private final Label dividerName` |  |
| 3522 | `private List<ScaleRow> rows` |  |
| 3523 | `private List<Rule> rules` |  |
| 3524 | `private double scale` |  |
| 3525 | `private final List<Label> names` |  |
| 3526 | `private final List<Label> empties` |  |
| 3527 | `private final List<Label> overs` |  |
| 3528 | `private final List<javafx.scene.Node> infos` |  |
| 3529 | `private final List<Region> tracks` |  |
| 3530 | `private final List<List<Region>> drawn` |  |
| 3531 | `private final List<javafx.scene.shape.Line> lines` |  |
| 3532 | `private final List<Label> ruleNames` |  |
| 3534 | `private String shape` | What the parts were made for at the last set(): see shapeOf(). |
| 3536 | `private String laidOut` | What the layout read at the last set(): see layoutKey(). |
| 4467 | `double amount, pos, neg` | The figures it was last told: KeptCheck reads them to tell a bar told other figures from one told the same. |
| 4468 | `private boolean told` |  |
| 4469 | `private final Region track` |  |
| 4799 | `private List<Column> cols` |  |
| 4800 | `private double scale` |  |
| 4801 | `private final List<List<Region>> drawn` |  |
| 4802 | `private final List<Label> figures` |  |
| 4804 | `private final List<javafx.scene.Node> tags` |  |
| 4805 | `private final List<Region> hits` |  |
| 4807 | `private final List<javafx.scene.shape.Shape[]> breaks` | A broken column's break (0.7.34): the gap, in the card's ground, and its two slashes; null for a whole column. |
| 4809 | `private Object[] built` | The figures its parts were built from, by content: set() builds them again only when these move. |
| 5386 | `private String svg, accent` |  |
| 5387 | `private double tall` |  |
| 5388 | `private final HBox row` |  |
| 5389 | `private final Label main` |  |
| 5391 | `private Label sub` | The line under the words, or null while the button has none (see show()). |
| 5392 | `private final VBox words` |  |
| 5393 | `private Press press` |  |
| 5394 | `private Runnable go` |  |
| 5708 | `private double at, band` |  |
| 5709 | `private double[] edges` |  |
| 5710 | `private List<Tick> ticks` |  |
| 5711 | `private boolean muted` |  |
| 5713 | `private String shape, laidOut` | What the parts were made for at the last set() (see shapeOf()), and what the layout read (see layoutKey()): null before the first. |
| 5714 | `private final List<Region> bands` |  |
| 5715 | `private final List<Label> names` |  |
| 5716 | `private final Region mark` |  |
| 5939 | `private List<Mirror> rows` |  |
| 5940 | `private double scale, nameWidth, netWidth` |  |
| 5941 | `private String leftColour, rightColour, leftHeadWords, rightHeadWords` |  |
| 5942 | `private final List<javafx.scene.Node> icons` |  |
| 5943 | `private final List<Label> names` |  |
| 5945 | `private final List<Region> leftBars` |  |
| 5947 | `private final Region axis` |  |
| 5948 | `private Label leftHead, rightHead` |  |
| 5949 | `private Region leftSwatch, rightSwatch` |  |
| 5951 | `private String shape, laidOut` | What the parts were made for at the last set() (see shapeOf()), and what the layout read (see layoutKey()): null before the first. |
| 5953 | `private final javafx.beans.property.DoubleProperty grown` | How far the bars have grown out of the axis, 0 to 1 (grow()). |
| 6285 | `private List<Force> rows` |  |
| 6286 | `private double scale` |  |
| 6287 | `private String leftWordsText, rightWordsText` |  |
| 6288 | `private final List<VBox> names` |  |
| 6289 | `private final List<Label> nameLabels` |  |
| 6291 | `private final List<Region> bars` |  |
| 6292 | `private final Region axis` |  |
| 6293 | `private Label leftWords, rightWords` |  |
| 6295 | `private String shape, laidOut` | What the parts were made for at the last set() (see shapeOf()), and what the layout read (see layoutKey()): null before the first. |
| 6782 | `private Region changes, fold, made, budget` |  |
| 6783 | `private javafx.scene.Node apply, discard` |  |
| 6786 | `boolean foldOpen` | Whether the earlier changes' fold is open: the tray's own, kept with it from draw to draw (Kept hands the same pane back). |
| 6978 | `private double lo, hi, first, last` |  |
| 6979 | `private final Region track` |  |
| 6981 | `private final javafx.beans.property.DoubleProperty at` | Where the dot is drawn, as a share of the track: the end's own, or on its way there (slideFrom()). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 62 | 7208 | **type** `public final class Pieces` | The small pieces of text and layout every screen is made from: a sentence, an alert, a sub-heading, a grid and its cells, a chip strip, a vitals bar, a stacked bar, a limit cell - and, under the divider half way down,... |
| 66 | 3 | `static double scrollY(javafx.scene.Node base, javafx.scene.Node target, double y)` | Scroll ranges and insets are in local units. |
| 70 | 9 | `static void scrollTo(javafx.scene.control.ScrollPane body, javafx.scene.Node target, double inset)` |  |
| 81 | 3 | `public static VBox limitCell(String label, String value, String note, String tone)` | One figure in the constraints bar: what it is, what it reads, what it means. |

### A FIGURE THAT GOES WHERE IT IS DECIDED. (lines 85-482)

| line | len | member | says |
|---:|---:|---|---|
| 105 | 4 | `public static VBox limitCell(String label, String value, String note, String tone, String where, Runnable go)` |  |
| 114 | 31 | `public static VBox limitCell(String label, String value, String note, String tone, String noteTone, String where, Runnable go)` | ...with the note in a colour of its own (a move on last month, up or down). |
| 157 | 14 | `private static void cellLook(VBox cell, boolean last, boolean door)` | A limit cell's look: its padding and the rule at its right (the last cell of a bar has none), and for a door the hand and the look the pointer calls for. |
| 182 | 4 | `public static javafx.scene.layout.FlowPane chipStrip(String[] names, String current, int size, Consumer<String> pick)` | A row of chips, which is the build strip's shape at two sizes. |
| 191 | 4 | `public static javafx.scene.layout.FlowPane chipStrip(String[] names, javafx.scene.Node[] graphics, double gap, String current, ...` | ...with a graphic of the caller's own on each chip, `gap` from its name (KP2: the land office's sides, each its cheapest ground and BEST VALUE): handed over where the chip is made, as the icons are. |
| 201 | 4 | `public static javafx.scene.layout.FlowPane chipStripSaying(String[] names, String[] says, java.util.function.Predicate<String> ...` | ...with words on each chip that are not its name (KP2b: the Borrow page's moneys, each with the yield it would pay under its code) and, for a chip `spent` names, the spent look and no action: given where the chip is m... |
| 206 | 43 | `private static javafx.scene.layout.FlowPane chipStrip(String[] names, String[] icons, javafx.scene.Node[] graphics, double gap,...` |  |
| 256 | 4 | `public static javafx.scene.layout.FlowPane chipStrip(String[] names, String[] icons, String current, int size, Consumer<String>...` | ...with an icon before each name (0.7.29: the Infrastructure tab's pages, the road, the bus, the train and the lorry), in the accent while its page is open and the label grey otherwise. |
| 262 | 24 | `public static HBox vitalsBar(VBox...cells)` | The bar itself: its cells - four, and People's five since 0.7.27 - the last one without its dividing rule. |
| 288 | 8 | `public static Label sentence(String text, String tone)` | A paragraph in the statement column: wrapped, at body size, in a tone. |
| 298 | 8 | `public static Label subHead(String text)` | A heading inside a section, for a table that needs naming. |
| 315 | 3 | `public static VBox alert(String heading, String body)` | Something that is going wrong, in a block of its own. |
| 320 | 4 | `public static VBox alert(String heading, String body, String tone)` | ...in the colour of what it says: a warning's is not an emergency's (UX9). |
| 325 | 17 | `private static VBox alert(String heading, String body, String tone, String text, String ground, String edge)` |  |
| 344 | 13 | `public static javafx.scene.layout.GridPane grid(double[] widths, javafx.geometry.HPos[] align)` | A table with fixed columns, each aligned the way its figures want. |
| 359 | 3 | `public static void gridHead(javafx.scene.layout.GridPane table, String...names)` | Row zero: the column names, in the label grey, aligned as their column is. |
| 364 | 8 | `public static void gridHead(javafx.scene.layout.GridPane table, boolean words, String...names)` | ...the headings in the words' face on both sides when `words` (KP2b: see gridCell). |
| 374 | 6 | `public static javafx.geometry.HPos[] rightAfterFirst(int columns)` | Right-hand columns are all the same width in every table on this screen. |
| 382 | 3 | `public static Label gridCell(String text, String tone, int size, boolean rightAlign)` | One cell of a table: a figure right, a name left. |
| 390 | 9 | `public static Label gridCell(String text, String tone, int size, boolean rightAlign, boolean words)` | ...in the words' face on whichever side it sits when `words` (KP2b: the desk's headings, which were made in the figures' face on the right and set again in the words' - two writes to the style of a node a kept page ha... |
| 405 | 13 | `public static javafx.scene.layout.GridPane fittedGrid(double[] least, javafx.geometry.HPos[] align)` | A table whose columns are as wide as their widest cell (UX22): `least` is each column's least width, a floor a figure may outgrow and never a ceiling - grid() holds each column to the width it is given, and a figure w... |
| 420 | 5 | `public static Label fitCell(String text, String tone, int size, boolean rightAlign)` | One cell of such a table: gridCell(), held to the width of its own words, so its column grows to it rather than cutting it. |
| 426 | 5 | `public static Label monoLabel(String text)` |  |
| 433 | 1 | **type** `public record Slice(String name, double amount, String colour)` | A named amount, with the colour it was assigned and what it opens into. |
| 442 | 3 | `public static VBox stackedBar(java.util.List<Slice> parts, double width)` | A part-to-whole bar, which is the right form when the parts can be negative and a ring cannot be drawn at all. |
| 451 | 31 | `public static VBox stackedBar(java.util.List<Slice> parts, double width, java.util.function.DoubleFunction<String> figure)` | ...with each part's tooltip figure written by `figure` (0.7.27): the bar printed money whatever it held, so it could not carry people. |

### THE HELPERS THE SCREENS SHARE WITH EACH OTHER, moved 2026-09-18 (second pass): (lines 483-969)

| line | len | member | says |
|---:|---:|---|---|
| 489 | 5 | `public static void showIf(javafx.scene.Node node, boolean visible)` | Show or hide an overlay without it still taking up its space. |
| 500 | 14 | `static void tipFor(javafx.scene.Node on, String text, double delayMillis)` | A tooltip on a node with this text (null: none) - the node's own with its text set when it has one, else a new one installed, or the node's taken off. |
| 522 | 3 | `public static String cell(double value)` | A count, or a dot where there is nothing - a grid of zeros reads as data. |
| 533 | 10 | `public static String shortTier(PayTier tier)` | Pay tiers, shortened to fit six across. |
| 557 | 5 | `public static String flowText(double value)` | A monthly flow of people, in whole people (0.7.20). |
| 567 | 4 | `public static String flowSigned(String sign, double value)` | The same with its direction in front - "+12", "-3" - and none on a flow that reads "0" or "under 1", which have no direction to give. |
| 593 | 3 | `public static VBox trendChart(List<Integer> axis, String[] names, double[][] series, String[] colours)` | A small line chart, in the statement's own language. |
| 603 | 186 | `public static VBox trendChart(List<Integer> axis, String[] names, double[][] series, String[] colours, java.util.function.Doubl...` | ...with the figures written by `figure` rather than by the first series' name (chartFigure()): for a chart whose unit no name says - a rate, a ratio. |
| 791 | 6 | `public static double latest(double[] series)` | The last recorded value of a series, or NaN if there is none. |
| 805 | 12 | `public static String chartFigure(double value, String name)` | A figure on a chart axis, in whatever the series is counted in. |
| 818 | 3 | `public static HBox keySwatch(String colour, String name)` |  |
| 823 | 3 | `public static HBox keySwatch(String colour, String name, boolean ghost)` | ...the swatch outlined when `ghost` (KP2b: set so where it is made, not made solid and set again). |
| 828 | 13 | `public static HBox keySwatch(String colour, String name, boolean ghost, int size)` | ...with its words in a size of the caller's (UX9: the panel's keys are label size). |
| 843 | 3 | `public static Label stepChip(String text, Runnable act, boolean quiet)` | A small clickable chip that does something rather than picking a page. |
| 848 | 3 | `public static Label stepChip(String text, Runnable act, boolean quiet, boolean picked)` | ...underlined in the accent when it is the one picked (KP2b: in the style where it is made, not added to it after). |
| 853 | 3 | `public static Label stepChip(String text, Runnable act, boolean quiet, boolean picked, javafx.scene.Node graphic)` | ...with a graphic of the caller's own before the words, handed over where the chip is made (KP2b: Kept.label(text) clears one, and set after it is a second write). |
| 858 | 13 | `public static Label stepChip(String text, Runnable act, boolean quiet, boolean picked, javafx.scene.Node graphic, int size)` | ...in a size of the caller's (UX9: Household money's chips are label size). |
| 879 | 3 | `public static VBox keyedBar(java.util.List<Slice> parts, double width)` | A stacked bar with its own swatch legend under it. |
| 884 | 28 | `public static VBox keyedBar(java.util.List<Slice> parts, double width, java.util.function.DoubleFunction<String> figure)` | ...with its tooltips' figures written by `figure` (0.7.27), as stackedBar's. |
| 926 | 3 | `public static double annualGdp(NationalAccounts na)` | A year of output — annualised when the city has not lived a year yet. |
| 935 | 4 | `public static String monthsWait(double months)` | A build time, as every place that quotes one writes it (0.7.20): "~8 mo", "under a month" below one, "stalled" with no site output (NaN) - the order line's own forms. |
| 949 | 4 | `public static String atTodaysQueue(double months)` | ...and said for what it is (0.7.20): "~5 mo at today's queue". |
| 961 | 3 | `public static String ofAnnualGdp(NationalAccounts na)` | What a ratio to that year of output is OF (0.7.20): "of annual GDP", or "of GDP, annualised" while the year is scaled up from fewer than twelve months - so a founding city's "169.7%" says which kind of year it is agai... |
| 965 | 4 | `public static boolean gdpEstimated(NationalAccounts na)` |  |

### TEXT IN THREE LAYERS: THE (i) (0.7.21) (lines 970-1177)

| line | len | member | says |
|---:|---:|---|---|
| 1005 | 3 | `public static javafx.scene.Node infoButton(String whole, boolean manual)` | The (i): a small circled i that opens `whole` in a popover under it. |
| 1013 | 32 | `static javafx.scene.Node makeInfo(String whole, boolean manual, boolean kept)` | ...made through Kept where `kept` (a page's own (i), handed back each redraw), with new where not (an (i) a picture owns, as the rows-on-one-scale's: Kept's pool is the page's and a picture's parts are its own). |
| 1053 | 10 | `public static HBox infoLine(String shown, String whole, boolean manual, int size, String tone, double wide)` | A short line with its (i): `shown` on the screen, `whole` one click away. |
| 1065 | 17 | `static void openPopover(javafx.scene.Node anchor, String whole, boolean manual)` | The popover itself: the whole text on the raised ground, under the (i), until a click elsewhere or Esc. |
| 1088 | 18 | `public static void openPopover(javafx.scene.Node anchor, javafx.scene.Node body)` | ...or anything else on the same card (0.7.27): the People page's "Moved in" opens a skill bar with its note under it. |
| 1108 | 3 | `public static void closePopover()` | The popover put away, if one is open: clearMenu() calls it when the screen changes; a redraw of the same screen (a month landing) leaves it up. |
| 1119 | 55 | `public static HBox payerRow(String who, double amount, double total, String rate)` | One payer inside an opened line: who, how much, at what rate. |

### AN ICON, AND A RING (0.7.24) (lines 1178-1326)

| line | len | member | says |
|---:|---:|---|---|
| 1193 | 3 | `public static Region icon(String svg, String colour, double size)` | An outline icon from Icons, stroked in a colour at a size: its 24-unit grid in a Pane of exactly that size, scaled - the rail's way (UserInterface.railButton()), so every icon sits at the coordinates it was drawn at w... |
| 1202 | 26 | `static Region makeIcon(String svg, String colour, double size, boolean kept)` | ...made through Kept where `kept` (a page's own icon, handed back each redraw), with new where not (an icon a picture owns, as the waterfall's under its columns: Kept's pool is the page's and a picture's parts are its... |
| 1236 | 64 | `public static Region ring(double share, String colour, double size, double stroke, String label, double labelSize)` | A ring: a track, an arc of `share` round it from twelve o'clock in a colour, and a label in the middle - or a tick, for "nothing needed". |
| 1306 | 20 | `public static Region bar(double share, String colour, double width, double height)` | A bar: a track the width given and a fill of `share` of it, in a colour - the Build cards' two bars (0.7.24 on the city's, every building's since 0.7.25). |

### THE PIECES A REDRAWN SCREEN IS BUILT FROM (0.7.26) (lines 1327-1572)

| line | len | member | says |
|---:|---:|---|---|
| 1357 | 7 | `public static VBox widePage()` | A page as wide as the stage, up to PAGE_WIDE, with the room under it every page keeps. |
| 1372 | 3 | `public static void gridMargin(javafx.scene.Node cell, javafx.geometry.Insets room)` | A grid cell's margin set where it is not that already (KP2b): setMargin asks the grid for a layout whatever it is given, so a margin set at each draw of a kept page is a layout asked for at each. |
| 1377 | 3 | `public static void hMargin(javafx.scene.Node cell, javafx.geometry.Insets room)` | A node's margin in an HBox, and in a VBox, set where it is not that already (KP2b): setMargin asks the box for a layout whatever it is given. |
| 1381 | 3 | `public static void vMargin(javafx.scene.Node cell, javafx.geometry.Insets room)` |  |
| 1389 | 3 | `public static void pad(Region node, javafx.geometry.Insets room)` | A padding set where it is not that already (KP2b): for a padding worked out at the draw, which is a new object at each. |
| 1400 | 7 | `public static void prefSize(Region node, double width, double height)` | A preferred size set only when it changes: Region.setPrefSize requests layout even for equal dimensions. |
| 1409 | 3 | `public static HBox sectionHead(String title, javafx.scene.Node right)` | A section's heading, and whatever sits at its right. |
| 1418 | 14 | `public static HBox sectionHead(String title, String info, javafx.scene.Node right)` | ...with an (i) after the heading when `info` is not null (0.7.26: the land office's "ON OFFER", whose paragraph moved in there). |
| 1434 | 5 | `public static Label hint(String text)` | A section heading's quiet words at its right: "tap one to build for it". |
| 1441 | 14 | `public static javafx.scene.layout.GridPane equalColumns(int n, double gap)` | A grid of equal columns, as wide as its page. |
| 1457 | 8 | `public static Region iconSquare(String svg, String colour, double box, double size)` | An icon in a rounded square tinted with its colour, as the mockups set one beside a heading (0.7.24; the window's until 0.7.26). |
| 1472 | 3 | `public static Label tag(String text, String colour)` | A tag: a few words in a pill outlined and tinted in a colour - a Build card's "cheapest per resident" in green, and since 0.7.26 the land office's BEST VALUE (green), ORE and MOST ORE (Palette.ORE) and NEW (the buildi... |
| 1480 | 3 | `static Label ownTag(String text, String colour)` | ...on a label of the caller's own: a picture's parts are its own, made with new (Kept.label would take the next label of the page's scope, which the next draw hands to someone else - KP5, slice D: Columns' tag took th... |
| 1484 | 7 | `private static Label tagged(Label l, String colour)` |  |
| 1493 | 1 | **type** `public record CountSteps(HBox row, Runnable refresh)` | A magnitude's buttons and their in-place refresh, shared by the building cards and the land office. |
| 1496 | 6 | `static String countStepWords(double value)` | A whole count step, compact enough for all four buttons on a building card. |
| 1504 | 38 | `public static CountSteps countSteps(java.util.function.LongSupplier value, java.util.function.LongConsumer set, Runnable changed)` | A count's ± leading unit and its tenth, never below one; refresh changes every label after a press without redrawing the page. |
| 1544 | 28 | `public static Button stepper(String glyph, double width, Runnable go)` | A small button in a stepper, including magnitude labels and reset; a negative width fits its words, with a 26px minimum. |

### a bar of segments (lines 1573-1890)

| line | len | member | says |
|---:|---:|---|---|
| 1582 | 7 | **type** `public record Segment(double amount, String colour, boolean ghost, String stripe, String label, String tip,...` | One stretch of a segment bar: how much of the bar's units, its colour, and - each may be null - whether it is a GHOST (outlined and tinted, not filled: what would be there, not what is), a stripe along its foot in ano... |
| 1585 | 3 | `public static Segment of(double amount, String colour)` _(in Pieces.Segment)_ | A plain filled stretch. |
| 1591 | 1 | **type** `public record Tick(double at, String colour, double width, String name, String tip)` | A mark across a segment bar: where, in the bar's units; its colour and width in pixels; its name under the bar, and a tooltip (either may be null). |
| 1610 | 4 | `public static SegmentBar segmentBar(List<Segment> parts, double scale, List<Tick> ticks, double width, double band)` | A bar of segments and ticks (0.7.26): a track, the segments laid end to end from the left, each `amount` of `scale` (scale 0 or less: their sum), and the ticks drawn across it, each named under the bar if it has a name. |
| 1616 | 8 | `public static SegmentBar segmentBar(List<Segment> parts, double scale, List<Tick> ticks, double width, double band, int caption)` | ...with its segments' numbers and its ticks' names in a size of the caller's (UX9: no type under 10 px on the land office's bar). |
| 1631 | 259 | **type** `public static final class SegmentBar extends javafx.scene.layout.Pane` | The bar segmentBar() draws: a Pane that lays its parts out at whatever width it is given. |
| 1649 | 4 | `SegmentBar()` _(in Pieces.SegmentBar)_ | Its track and its listener, made once in its life; the segments and ticks come with set(). |
| 1659 | 123 | `void set(List<Segment> parts, double scale, List<Tick> ticks, double width, double band)` _(in Pieces.SegmentBar)_ | What the bar draws now: the parts and ticks, the scale (0 or less: their sum), the width (0 or less: what holds it) and the band. |
| 1784 | 14 | `private static Tooltip tipped(Region on, Tooltip had, String text)` _(in Pieces.SegmentBar)_ | The tooltip a region should carry for this text: its own, its text set, or a new one installed, or none (and the old one taken off). |
| 1800 | 1 | `private double proud()` _(in Pieces.SegmentBar)_ | How far the ticks stand proud of the band, each way. |
| 1803 | 4 | `private boolean named()` _(in Pieces.SegmentBar)_ | Whether any tick carries a name, which takes a line under the bar. |
| 1809 | 1 | `private double tall()` _(in Pieces.SegmentBar)_ | The bar's own height: the band, the ticks proud of it, and the names' line. |
| 1816 | 11 | `public void animateFirst(double from, double millis)` _(in Pieces.SegmentBar)_ | The first segment grows from `from` to its own amount over `millis` - the land office's free ground widening after a purchase - with the segments after it carried along. |
| 1834 | 5 | `public void stand()` _(in Pieces.SegmentBar)_ | The bar standing at its own figures (KP5): a growth still running from the last draw (animateFirst()) stopped and the first segment at its amount, for a draw that does not animate - a month that lands past the clock s... |
| 1840 | 49 | `protected void layoutChildren()` _(in Pieces.SegmentBar)_ |  |

### a loan as a card (lines 1891-2149)

| line | len | member | says |
|---:|---:|---|---|
| 1908 | 8 | `public static String rateColour(DebtQuote quote, DebtManager market)` | A quoted rate's verdict colour, by how far up the market's own band it sits - the rule Build's old credit page coloured its rates by, here since 0.7.26 so a card can colour its offer. |
| 1926 | 7 | `public static String askColour(DebtQuote quote, double askingNothing, String fallback)` | The offer card's credit line's colour (WGB1): what the SIZE of the ask costs, the stop over the same paper at the same term with nothing asked - bad past DebtQuote.ASK_DEAR_POINTS (the line says to ask for less), the ... |
| 1950 | 14 | `public static VBox offerCard(String name, String info, DebtQuote quote, DebtQuote.Baseline baseline, String rate, String tone, ...` | A loan on offer, as a card (0.7.26): the land office's funding page sets two or three side by side, and Build's two since 0.7.40 (it stacked the same figures as a statement, INSUFFICIENT FUNDS, until then). |
| 1971 | 5 | `public static VBox offerCard(String name, String info, DebtQuote quote, DebtQuote.Baseline baseline, String rate, String tone, ...` | ...with the action button across its foot (0.7.34): the land office's offers, whose press borrows and then buys - "Buy 5 plots · D$9.8B", and the paper under it - and since 0.7.40 Build's, whose press borrows and then... |
| 1981 | 5 | `public static VBox offerCard(String name, String info, DebtQuote quote, DebtQuote.Baseline baseline, String rate, String tone, ...` | ...with `under` drawn beneath the card's name (UX16): Build's paper cards carry the term's dropdown there (termDropdown()), the card's own piece so that it is the card's nodes' to keep. |
| 1987 | 4 | `static VBox offerCard(String name, String info, DebtQuote quote, DebtQuote.Baseline baseline, String rate, String tone, String ...` |  |
| 1992 | 43 | `static VBox offerCard(String name, String info, DebtQuote quote, DebtQuote.Baseline baseline, String rate, String tone, String ...` |  |
| 2041 | 32 | `public static VBox figuresCard(String name, String info, String rate, String tone, java.util.List<String[]> lines, String endin...` | A card in offerCard()'s look for a way to pay that is not a quote of paper (UX16: the overdraft): its name with its (i) when `info` is not null, the rate in `tone`, a line for each of `lines` ({what, figure, the figur... |
| 2080 | 25 | `public static VBox termDropdown(String[] names, int picked, boolean open, Runnable toggle, java.util.function.IntConsumer pick)` | A term's quick dropdown on a paper card (UX16; Jerus, 2026-11-27: "a quick (change duration) dropdown"): a chip showing the term picked, `names[picked]`, with a "▾" (a "▴" while it is unfolded); pressing it calls `tog... |
| 2115 | 16 | `public static VBox coverCash(VBox card, DebtQuote quote)` | A funding card's loan that came up short (CD2): the auction could not sell the paper that raises the cash this card is for at the highest yield the city takes. |
| 2133 | 16 | `static HBox offerLine(String label, String value, String tone)` | One figure on an offer card: what it is at the left, wrapping, and the figure at the right. |

### THE PIECES THE PEOPLE PAGE ADDED (0.7.27) (lines 2150-2278)

| line | len | member | says |
|---:|---:|---|---|
| 2167 | 3 | `public static HBox pageHead(String title, String areaColour, javafx.scene.Node...right)` | A page's head: its title, its area's swatch, and what sits at its right. |
| 2177 | 4 | `public static HBox pageHead(String title, String areaColour, Runnable back, String sub, String info, javafx.scene.Node...right)` | ...with a sub-page after "›" - the title is then a way back, `back` - and an (i) holding `info` after them when it is not null: "People › Household money (i)". |
| 2187 | 51 | `public static HBox pageHeadTo(String title, String areaColour, Runnable back, String sub, Runnable subBack, String info, javafx...` | ...with the sub-page's name a way back too when `subBack` is not null (KP2b: "Finances › The city's fund › Automotive", the fund's name a door to the fund): the hand and the click are given where the name is made, not... |
| 2240 | 5 | `public static Label chip(String text, String colour)` | A chip: the words in a colour on a faint ground of it (Construction's, 0.7.22; here since 0.7.27). |
| 2247 | 5 | `public static Label chip(String text, String colour, javafx.scene.Node graphic)` | ...with a graphic of the caller's own before the words (KP6): handed over where the chip is made, so a kept chip is not stripped of it and given it back. |
| 2254 | 5 | `public static Label chip(String text, String colour, int size)` | ...in a size of its own (KP2b: a ratio's chip, a rule's), given where the chip is made and not added to its style after. |
| 2261 | 3 | `private static void chipLook(Label l, String colour)` | A chip's look: the words in a colour on a faint ground of it. |
| 2265 | 6 | `private static void chipLook(Label l, String colour, int size)` |  |
| 2273 | 5 | `public static String tint(String hex, double alpha)` | A colour at an opacity, for a chip's ground. |

### a ring as a card (lines 2279-2361)

| line | len | member | says |
|---:|---:|---|---|
| 2288 | 5 | `public static HBox ringCard(String figure, double arc, String tone, String title, String line, String foot, double ringSize, Ru...` | A ring as a card: the ring at the left with its figure in it, and beside it a title, a line and a foot - Build's measure card (0.7.24), on the Build card ground (RAISED, radius 8, a 1 px EDGE that turns ACCENT under t... |
| 2301 | 60 | `public static HBox ringCard(String figure, double arc, String tone, String title, String info, String line, String foot, String...` | ...with an (i) after the title holding `info`, the foot in a colour of its own (Build's "N on site" in the building pink), the PICKED form - the pinned ground and a pink edge, Build's ring whose buildings are shown un... |

### a waterfall (lines 2362-2674)

| line | len | member | says |
|---:|---:|---|---|
| 2373 | 17 | **type** `public record Step(String name, double amount, String colour, boolean total, List<Slice> parts, String icon...` | One column of a waterfall: its name; its amount, which a plain step adds to the running total (negative takes away) and a TOTAL step sets - drawn from zero, the model's own figure, so a column the model sums is never ... |
| 2376 | 3 | `public static Step of(String name, double amount, String colour)` _(in Pieces.Step)_ | A plain step. |
| 2380 | 3 | `public static Step total(String name, double amount, String colour)` _(in Pieces.Step)_ | A total, drawn from zero to the figure given. |
| 2383 | 1 | `public Step parts(List<Slice> p)` _(in Pieces.Step)_ |  |
| 2384 | 1 | `public Step icon(String svg)` _(in Pieces.Step)_ |  |
| 2385 | 1 | `public Step tip(String t)` _(in Pieces.Step)_ |  |
| 2386 | 3 | `public Step go(java.util.function.Consumer<javafx.scene.Node> g)` _(in Pieces.Step)_ |  |
| 2400 | 4 | `public static Waterfall waterfall(List<Step> steps, java.util.function.DoubleFunction<String> figure, double width, double height)` | A waterfall (0.7.27): the steps as columns, each bar standing where the running total was before it and reaching where it is after, a zero line across, a hairline from each bar to the next, the figure over each bar wr... |
| 2406 | 8 | `public static Waterfall waterfall(List<Step> steps, java.util.function.DoubleFunction<String> figure, double width, double heig...` | ...with its figures and names at a size of the caller's (UX9: Household money's month is label size). |
| 2421 | 253 | **type** `public static final class Waterfall extends javafx.scene.layout.Pane` | The bars waterfall() draws: a Pane that lays its columns out at whatever width it is given. |
| 2439 | 52 | **type** `private static final class StepColumn` _(in Pieces.Waterfall)_ | One column: the bars it stands on (one, or a bar per part), the figure over them, its name, its icon and the hairline to the next column. |
| 2447 | 18 | `StepColumn(String shape, int bars, String icon)` _(in Pieces.Waterfall.StepColumn)_ |  |
| 2467 | 23 | `void fill(Step s, List<Slice> slices, java.util.function.DoubleFunction<String> written, int size)` _(in Pieces.Waterfall.StepColumn)_ | The step's bars, words and click set again. |
| 2493 | 1 | `public List<Step> steps()` _(in Pieces.Waterfall)_ | The steps it draws now: what a page's probe reads to see which columns stand. |
| 2496 | 5 | `Waterfall()` _(in Pieces.Waterfall)_ | Its zero line and its listener, made once in its life; the columns come with set(). |
| 2503 | 4 | `private static List<Slice> slicesOf(Step s)` _(in Pieces.Waterfall)_ | The slices a step's bar is stacked from: its parts, or one slice of its own. |
| 2512 | 76 | `void set(List<Step> steps, java.util.function.DoubleFunction<String> written, double width, double height)` _(in Pieces.Waterfall)_ | The steps drawn now, the written figures, the width (0 or less: what holds it) and the whole height. |
| 2594 | 5 | `public void stand()` _(in Pieces.Waterfall)_ | The bars standing at this month's figures (KP4): a growth still running from the last draw stopped and the bars all the way out of the zero line, for a draw that does not animate - a month that lands past the clock sp... |
| 2601 | 8 | `public void animate(double millis)` _(in Pieces.Waterfall)_ | The bars grow out of the zero line over `millis` - the People page's month landing. |
| 2610 | 63 | `protected void layoutChildren()` _(in Pieces.Waterfall)_ |  |

### a bullet bar (lines 2675-2703)

| line | len | member | says |
|---:|---:|---|---|
| 2685 | 18 | `public static VBox bulletBar(double value, double target, String colour, double width, String label)` | A figure against the line it is read against (0.7.27): a bar of `value` in a colour with a tick at `target`, on a scale of the larger of the two, and `label` under it - the People page's living here against what the c... |

### THE PIECES THE SERVICES SCREEN ADDED (0.7.28) (lines 2704-2726)

### a cause bar (lines 2727-2960)

| line | len | member | says |
|---:|---:|---|---|
| 2736 | 9 | **type** `public record Part(String name, double amount, String colour, Runnable go, boolean hatched, String tip)` | One part of a cause bar: its name, its amount in the bar's units (one at zero or below draws nothing and is keyed as "none"), its colour, what a click on it opens (null: nothing), whether it is HATCHED - what is left ... |
| 2738 | 3 | `public static Part of(String name, double amount, String colour)` _(in Pieces.Part)_ | A plain part. |
| 2741 | 1 | `public Part go(Runnable g)` _(in Pieces.Part)_ |  |
| 2742 | 1 | `public Part tip(String t)` _(in Pieces.Part)_ |  |
| 2743 | 1 | `public Part leftOver()` _(in Pieces.Part)_ |  |
| 2760 | 7 | `public static CauseBar causeBar(List<Part> parts, double width, double band, java.util.function.DoubleFunction<String> figure)` | A cause bar (0.7.28): the parts laid end to end on a scale of their sum, so the bar is the whole they make - a part wide enough named under itself with its figure, the narrower ones and the parts at nothing in a key u... |
| 2774 | 186 | **type** `public static final class CauseBar extends javafx.scene.layout.Pane` | The bar causeBar() draws: a Pane that lays its parts, their names and its key out at whatever width it is given. |
| 2785 | 1 | `CauseBar()` _(in Pieces.CauseBar)_ |  |
| 2788 | 84 | `void set(List<Part> parts, double width, double band, java.util.function.DoubleFunction<String> figure)` _(in Pieces.CauseBar)_ | The parts drawn now, the width (0 or less: what holds it), the band and the figures' words. |
| 2873 | 1 | `private static double finite(double v)` _(in Pieces.CauseBar)_ |  |
| 2876 | 11 | `private double[] widths(double w)` _(in Pieces.CauseBar)_ | Each part's drawn width at a bar this wide, 0 for a part at nothing. |
| 2889 | 1 | `private static boolean named(double drawn)` _(in Pieces.CauseBar)_ | Whether a part is named under the bar, at that width. |
| 2891 | 1 | `public javafx.geometry.Orientation getContentBias()` _(in Pieces.CauseBar)_ |  |
| 2893 | 1 | `protected double computeMinHeight(double width)` _(in Pieces.CauseBar)_ |  |
| 2895 | 22 | `protected double computePrefHeight(double width)` _(in Pieces.CauseBar)_ |  |
| 2918 | 41 | `protected void layoutChildren()` _(in Pieces.CauseBar)_ |  |

### a supply bar (lines 2961-2988)

| line | len | member | says |
|---:|---:|---|---|
| 2973 | 15 | `public static SegmentBar supplyBar(double need, double built, double working, String colour, String needName, List<Tick> more, ...` | A supply bar (0.7.28): what is working, inside what is built, against what is needed - a segment bar of `working` in `colour` and the rest of `built` in a light step of it, on a scale of the larger of the need and wha... |

### a funnel (lines 2989-3061)

| line | len | member | says |
|---:|---:|---|---|
| 2992 | 1 | **type** `public record FunnelStep(String name, double amount, String figure, String tip)` | One step of a funnel: its name, its amount on the funnel's scale, its figure as written, and its tooltip (null: none). |
| 3006 | 55 | `public static VBox funnel(List<FunnelStep> steps, double width, int binding, String colour)` | A funnel (0.7.28): the steps a figure narrows through, a row each - its name at the left, a bar on the scale of the largest step, its figure at the right - with the step at `binding` (-1: none) outlined and its name i... |

### an effect scale (lines 3062-3179)

| line | len | member | says |
|---:|---:|---|---|
| 3075 | 35 | `public static HBox effectScale(String label, double now, double atNone, double atAll, boolean log, java.util.function.DoubleFun...` | An effect scale (0.7.28): what a coverage buys, as a line from what it is with nobody covered to what it is with everybody, today marked on it with its figure over the mark - `label` at the left in a column `labelWidt... |
| 3116 | 63 | **type** `public static final class EffectScale extends javafx.scene.layout.Pane` | The line effectScale() draws: a Pane that lays its ends and today's mark out at whatever width it is given. |
| 3124 | 14 | `EffectScale()` _(in Pieces.EffectScale)_ |  |
| 3140 | 22 | `void set(double today, double atNone, double atAll, boolean log, java.util.function.DoubleFunction<String> figure, String colour)` _(in Pieces.EffectScale)_ | What the scale shows now: today's figure between the two ends, in a colour. |
| 3163 | 15 | `protected void layoutChildren()` _(in Pieces.EffectScale)_ |  |

### cohort bars (lines 3180-3309)

| line | len | member | says |
|---:|---:|---|---|
| 3193 | 9 | `public static CohortBars cohortBars(double[] counts, double width, double height, String colour, int dangerFrom, String danger,...` | Cohort bars (0.7.28): everybody part way through something, a bar each on the tallest bar's scale - the nearest end at the left, named `near` under it, the farthest at the right, `far` - each bar's figure and `slotNam... |
| 3208 | 101 | **type** `public static final class CohortBars extends javafx.scene.layout.Pane` | The bars cohortBars() draws: a Pane that lays them out at whatever width it is given. |
| 3220 | 8 | `CohortBars()` _(in Pieces.CohortBars)_ |  |
| 3230 | 52 | `void set(double[] counts, double width, double height, String colour, int dangerFrom, String danger, String dangerName, String ...` _(in Pieces.CohortBars)_ | The bars drawn now; see cohortBars() for what each is. |
| 3283 | 25 | `protected void layoutChildren()` _(in Pieces.CohortBars)_ |  |

### a door, and a spark (lines 3310-3353)

| line | len | member | says |
|---:|---:|---|---|
| 3319 | 18 | `public static Label door(String text, String colour, Runnable go)` | A door (0.7.28): a few words and a "›" in a colour, underlined under the pointer - Build's "why ›" in the people teal, "Set the fee ›"; the Services cards' "Build for it ›" was one until 0.7.34, when a door to Build o... |
| 3344 | 9 | `public static Region sparkline(double[] series, List<Integer> months, String colour, double width, double height)` | A sparkline of a history series (0.7.28): the header tiles' own (UserInterface.Sparkline - the last ten years, a dot on the latest month, each January marked), at the caller's size: the Services KPI cells' 64 x 16. |

### THE PIECES THE INFRASTRUCTURE SCREEN ADDED (0.7.29) (lines 3354-3423)

| line | len | member | says |
|---:|---:|---|---|
| 3373 | 23 | `public static HBox heroCard(javafx.scene.Node left, double leftWidth, javafx.scene.Node right)` | A page's lead picture as a card (0.7.29): `left`, `leftWidth` wide, its words; `right`, taking the rest, the picture. |
| 3405 | 18 | `public static VBox details(String key, String caption, java.util.Set<String> open, Runnable redraw, java.util.function.Supplier...` | A fold (0.7.29): "details ▸ caption", and what is inside when it is open - built only then, by `body`. |

### rows on one scale (lines 3424-3946)

| line | len | member | says |
|---:|---:|---|---|
| 3433 | 9 | **type** `public record Run(double from, double amount, String colour, boolean hollow, String tip, Runnable go)` | One stretch of a row on a shared scale (0.7.29): where it starts and how long it is, in the scale's units; its colour; whether it is HOLLOW (outlined()) - outlined and faintly tinted, what is taken away or what is not... |
| 3435 | 3 | `public static Run of(double from, double amount, String colour)` _(in Pieces.Run)_ | A filled stretch. |
| 3438 | 1 | `public Run outlined()` _(in Pieces.Run)_ |  |
| 3439 | 1 | `public Run tip(String t)` _(in Pieces.Run)_ |  |
| 3440 | 1 | `public Run go(Runnable g)` _(in Pieces.Run)_ |  |
| 3455 | 34 | **type** `public record ScaleRow(String name, String figure, List<Run> runs, List<Tick> marks, String empty, String i...` | One row of scaleRows() (0.7.29): its name at the left, which wraps and is never cut; its runs; its figure at the right; and - each may be null - marks across this row alone (a good's "by lorry"), the words a row at no... |
| 3458 | 3 | `public static ScaleRow of(String name, String figure, List<Run> runs)` _(in Pieces.ScaleRow)_ |  |
| 3461 | 3 | `public static ScaleRow caption(String name, String info)` _(in Pieces.ScaleRow)_ |  |
| 3464 | 3 | `public ScaleRow marks(List<Tick> m)` _(in Pieces.ScaleRow)_ |  |
| 3467 | 3 | `public ScaleRow empty(String words)` _(in Pieces.ScaleRow)_ |  |
| 3470 | 3 | `public ScaleRow info(String i)` _(in Pieces.ScaleRow)_ |  |
| 3473 | 3 | `public ScaleRow tag(String t, String colour)` _(in Pieces.ScaleRow)_ |  |
| 3476 | 3 | `public ScaleRow icon(String svg)` _(in Pieces.ScaleRow)_ |  |
| 3479 | 3 | `public ScaleRow tip(String t)` _(in Pieces.ScaleRow)_ |  |
| 3482 | 3 | `public ScaleRow go(Runnable g)` _(in Pieces.ScaleRow)_ |  |
| 3485 | 3 | `public ScaleRow strong()` _(in Pieces.ScaleRow)_ |  |
| 3491 | 1 | **type** `public record Rule(double at, String colour, boolean dashed, String name, String tip, Runnable go)` | A rule through every row of scaleRows() (0.7.29): where, in the scale's units; its colour; dashed or solid; its name over the rows, its tooltip, and what a click on the name does (each may be null). |
| 3504 | 7 | `public static ScaleRows scaleRows(List<ScaleRow> rows, double scale, List<Rule> rules, double nameWidth, double figureWidth, do...` | Rows on one scale (0.7.29): each row's name in a column `nameWidth` wide, its bar - a track `band` tall with its runs laid on it where they start, on a scale of `scale` - and its figure in a column `figureWidth` wide;... |
| 3519 | 427 | **type** `public static final class ScaleRows extends javafx.scene.layout.Pane` | The stack scaleRows() draws: a Pane that lays its rows, their runs and its rules out at whatever width it is given. |
| 3538 | 1 | `ScaleRows()` _(in Pieces.ScaleRows)_ |  |
| 3541 | 23 | `void set(List<ScaleRow> rows, double scale, List<Rule> rules, double nameWidth, double figureWidth, double band)` _(in Pieces.ScaleRows)_ | The rows and rules drawn now; see scaleRows() for what each is. |
| 3573 | 12 | `private String shapeOf()` _(in Pieces.ScaleRows)_ | What the parts depend on: per row, whether it is a caption, has an (i), its icon, how many runs and marks, and which of its four texts say anything; and how many rules, and which are named. |
| 3587 | 3 | `private static char says(String words)` _(in Pieces.ScaleRows)_ | 't' for words, '-' for none: what a part's label needs to be told apart by. |
| 3592 | 12 | `private String layoutKey()` _(in Pieces.ScaleRows)_ | Every figure and word the layout reads, in one string: laid out again only when it differs. |
| 3606 | 73 | `private void build()` _(in Pieces.ScaleRows)_ | The parts made afresh, in the order a row's and a rule's are drawn (later ones over earlier). |
| 3684 | 82 | `private void fill()` _(in Pieces.ScaleRows)_ | What the parts say and do now: their words, styles, tooltips and clicks, each set and never added to, and on both sides of every condition (a kept row may have had a tooltip or a click last month). |
| 3777 | 37 | `private double[][] ruleNameAt(double w)` _(in Pieces.ScaleRows)_ | Where each rule's name goes at a width, as {left, line} per rule, and how many lines of names that takes (the last entry's line + 1, 0 with none named). |
| 3816 | 3 | `private double ruleRoom(double w)` _(in Pieces.ScaleRows)_ | The room the rules' names take over the rows, at a width. |
| 3821 | 7 | `private double nameRoom(int i, double w)` _(in Pieces.ScaleRows)_ | The room a row's name has, after its icon and its (i). |
| 3830 | 5 | `private double rowHeight(int i, double w)` _(in Pieces.ScaleRows)_ | A row's height: its name's lines, and never less than ROW (a caption a little less). |
| 3837 | 1 | `public javafx.geometry.Orientation getContentBias()` _(in Pieces.ScaleRows)_ | Its height follows its width - the rules' names take a second line when two would touch - so a parent asks at the width it will give. |
| 3839 | 6 | `protected double computePrefHeight(double width)` _(in Pieces.ScaleRows)_ |  |
| 3846 | 1 | `protected double computeMinHeight(double width)` _(in Pieces.ScaleRows)_ |  |
| 3848 | 97 | `protected void layoutChildren()` _(in Pieces.ScaleRows)_ |  |

### THE PIECES THE SECTORS SCREEN ADDED (0.7.30) (lines 3947-4119)

| line | len | member | says |
|---:|---:|---|---|
| 3967 | 19 | `public static HBox pips(int n, int of, String colour, double size)` | Pips: `of` dots in a row, the first `n` filled in `colour` and the rest an outline - "4 of 6". |
| 4000 | 113 | `public static javafx.scene.layout.GridPane factGrid(List<ham.citybuildersim.Sector.Line> lines, int columns, java.util.function...` | A fact grid: a sector's lines as figures. |
| 4115 | 4 | `static String firstWords(String text)` | A note's first sentence, for a note shown on its own line with the whole of it behind the (i). |

### THE PIECES THE GOVERNMENT SCREEN ADDED (0.7.31) (lines 4120-4320)

| line | len | member | says |
|---:|---:|---|---|
| 4152 | 20 | `public static List<Slice> topSlices(List<String> names, List<Double> amounts, String[] ramp)` | Slices, biggest first, with everything past the ramp's last folded into one grey "Everything else" (RAMP_REST). |
| 4189 | 61 | `public static javafx.scene.layout.StackPane splitRing(List<Slice> slices, String top, String figure, String tone, double size, ...` | A ring split into its slices, with a caption and a figure in the hole - the Government's two (GovernmentScreen's own donut until 0.7.31). |
| 4265 | 55 | `public static VBox ringKey(List<Slice> slices, double width, Consumer<Slice> pick)` | The key beside a split ring: a row a slice - its swatch, its name (wrapping, never cut), its share of the arcs drawn and its money - each a click that hands its slice to `pick` (null: none). |

### ranked bars (lines 4321-4516)

| line | len | member | says |
|---:|---:|---|---|
| 4333 | 3 | **type** `public record RankRow(String key, String icon, String name, double amount, String colour, List<String> figu...` | One line of rankBars() (0.7.31): `key`, the name its open state is kept under; its icon (null: none) and its name, which wraps and is never cut; its amount, which the bar draws - leftward from the axis when it is belo... |
| 4355 | 19 | `public static VBox rankBars(List<RankRow> rows, double scale, double[] columns, double doorWidth, java.util.Set<String> open, R...` | Ranked bars (0.7.31): a row a line - its icon in a square tinted in its colour, its name and, when it opens, "▸ who"; its bar on one scale for every row, `scale` of the bar's units across (widened to the largest line ... |
| 4376 | 87 | `private static List<javafx.scene.Node> rankRow(RankRow r, double pos, double neg, double[] columns, double doorWidth, java.util...` | One line of rankBars(): its row, and under it what it opens into while it is open. |
| 4465 | 51 | **type** `static final class RankBar extends javafx.scene.layout.Pane` | The bar rankBars() draws for one row: a Pane that lays its track, its fill and its axis out at whatever width it is given. |
| 4472 | 4 | `RankBar(double amount, double pos, double neg, String colour)` _(in Pieces.RankBar)_ | A bar told its figures, as rankBars() makes it. |
| 4478 | 6 | `RankBar()` _(in Pieces.RankBar)_ | A bar's track, fill and axis, made once in its life; the figures come with set() (KP5: BankScreen's equity parts keep one). |
| 4486 | 16 | `void set(double amount, double pos, double neg, String colour)` _(in Pieces.RankBar)_ | What the bar draws now; laid out again only where a figure the layout reads moved. |
| 4503 | 12 | `protected void layoutChildren()` _(in Pieces.RankBar)_ |  |

### a bridge (lines 4517-4734)

| line | len | member | says |
|---:|---:|---|---|
| 4524 | 2 | **type** `public record Anchor(String caption, String icon, String figure, String line, List<javafx.scene.Node> chips...` | One figure a bridge walks from or to (0.7.31): its caption and its icon, the figure in large type, one line under it, any chips, and what a click on it does (null: nothing). |
| 4534 | 8 | **type** `public record BridgeStep(String label, double amount, String icon, String tip, Runnable go, boolean atNothing)` | One step between two anchors (0.7.31): its words, its amount as it moves the figure (+ adds, - takes away), its icon (null: none), its tooltip (null: none), what a click on it opens (null: nothing), and whether it is ... |
| 4535 | 3 | `public static BridgeStep of(String label, double amount, String icon)` _(in Pieces.BridgeStep)_ |  |
| 4538 | 1 | `public BridgeStep tip(String t)` _(in Pieces.BridgeStep)_ |  |
| 4539 | 1 | `public BridgeStep go(Runnable g)` _(in Pieces.BridgeStep)_ |  |
| 4540 | 1 | `public BridgeStep always()` _(in Pieces.BridgeStep)_ |  |
| 4561 | 29 | `public static HBox bridge(List<Anchor> anchors, List<List<BridgeStep>> steps, java.util.function.DoubleFunction<String> figure,...` | A bridge (0.7.31): the anchors as tiles with a column of steps between each pair and a muted "›" between each - steps.get(i) between anchor i and anchor i + 1. |
| 4592 | 6 | `static Label bridgeChevron()` | The muted "›" between a tile and a column. |
| 4600 | 37 | `static VBox bridgeTile(Anchor a)` | One anchor as a tile: caption and icon, the figure, its line, its chips. |
| 4639 | 46 | `static VBox bridgeColumn(List<BridgeStep> col, double scale, java.util.function.DoubleFunction<String> figure, String in, Strin...` | One column of a bridge's steps. |
| 4687 | 47 | `static HBox bridgeRow(BridgeStep s, double scale, java.util.function.DoubleFunction<String> figure, String in, String out)` | One step: sign, icon, words, bar, figure. |

### THE PIECES THE FINANCES SCREEN ADDED (0.7.32) (lines 4735-5067)

| line | len | member | says |
|---:|---:|---|---|
| 4764 | 9 | **type** `public record Column(String label, String sub, String figure, List<Segment> parts, boolean ghost, String ta...` | One column of columns() (0.7.32): its label and a second line under it (either may be null); its figure, written over its top (null: none - the caller says only what is worth saying); its segments, stacked from the fo... |
| 4768 | 4 | `public Column(String label, String sub, String figure, List<Segment> parts, boolean ghost, String tag, String tagColour, String...` _(in Pieces.Column)_ | ...whole, as every column was until 0.7.34. |
| 4785 | 6 | `public static Columns columns(List<Column> cols, double scale, double width, double height)` | Columns (0.7.32): each column's segments stacked from the foot on one scale - `scale` of its units to the plot's height, the largest column's total when it is 0 or less - the columns side by side across `width` (0 or ... |
| 4796 | 224 | **type** `public static final class Columns extends javafx.scene.layout.Pane` | The chart columns() draws: a Pane that lays its columns out at whatever width it is given. |
| 4812 | 1 | `Columns()` _(in Pieces.Columns)_ | A chart to be told its columns: nothing in it until set(). |
| 4819 | 15 | `void set(List<Column> cols, double scale, double width, double height)` _(in Pieces.Columns)_ | What the chart draws now: `cols` stacked on `scale` (0 or less: the largest column's total) across `width` (0 or less: what holds it), `height` tall. |
| 4836 | 15 | `private static Object[] key(List<Column> cols, double scale)` _(in Pieces.Columns)_ | The columns as the figures they are, nested arrays that compare by content: everything a part is built from, and whether a click is there. |
| 4853 | 103 | `private void build(List<Column> cols, double scale)` _(in Pieces.Columns)_ | The parts of every column, made new. |
| 4957 | 62 | `protected void layoutChildren()` _(in Pieces.Columns)_ |  |
| 5028 | 39 | `public static VBox setting(String title, String info, String[] names, String current, String[] lines, String[] tips, Consumer<S...` | A setting (0.7.32): its title in capitals with an (i) holding `info` (either may be null), its choices as chips with `tips` as their tooltips (null: none), and under them the chosen one's line from `lines` - what the ... |

### THE PIECES THE BANK SCREEN ADDED (0.7.33) (lines 5068-5116)

| line | len | member | says |
|---:|---:|---|---|
| 5098 | 18 | `public static SegmentBar bandBar(double value, double min, double target, double top, String tone, double width, double band, b...` | A ratio in its band (0.7.33): a bar of `value` in `tone` on a scale of BAND_SCALE times the top, pinned at the end past it, with ticks at the minimum and the top in the muted grey and at the target in the heading ink ... |

### a ladder of rates (lines 5117-5255)

| line | len | member | says |
|---:|---:|---|---|
| 5131 | 18 | **type** `public record Rung(String svg, String colour, String name, String nameTone, List<Segment> parts, List<Tick>...` | One rung of rateLadder() (0.7.33): its icon and the icon's colour (null: none); its name, which wraps and is never cut, and the name's ink (null: the body's; a rung that is shut out reads red); its rate's parts as seg... |
| 5134 | 3 | `public static Rung of(String svg, String colour, String name, List<Segment> parts, double rate, String step)` _(in Pieces.Rung)_ |  |
| 5137 | 4 | `public static Rung caption(String heading)` _(in Pieces.Rung)_ |  |
| 5141 | 1 | `public Rung ticks(List<Tick> t)` _(in Pieces.Rung)_ |  |
| 5142 | 1 | `public Rung info(String i)` _(in Pieces.Rung)_ |  |
| 5143 | 1 | `public Rung go(Runnable g)` _(in Pieces.Rung)_ |  |
| 5144 | 1 | `public Rung tone(String c)` _(in Pieces.Rung)_ |  |
| 5145 | 1 | `public Rung tag(String t, String c)` _(in Pieces.Rung)_ |  |
| 5147 | 1 | `public Rung under()` _(in Pieces.Rung)_ | ...set under the rung before it. |
| 5163 | 17 | `public static VBox rateLadder(List<Rung> rungs, double scale, double nameWidth, double rateWidth, double stepWidth)` | A ladder of rates drawn in their parts (0.7.33): a row a rung - its icon, its name (in the accent with "›" when it is a door: a click opens where the rate is decided; in its own tone when it has one, a door or not), i... |
| 5182 | 6 | `private static Label captionRung(Rung r)` | A caption rung: a sub-heading across the rows. |
| 5190 | 65 | `private static HBox rungRow(Rung r, double scale, double nameWidth, double rateWidth, double stepWidth)` | One rung's row: its icon, its name (and tag), its bar, its rate, its step and its (i). |

### two bars on one scale (lines 5256-5291)

| line | len | member | says |
|---:|---:|---|---|
| 5265 | 26 | `public static VBox balanceBars(String topWords, List<Segment> top, List<Tick> topTicks, String underWords, List<Segment> under,...` | Two bars on one scale (0.7.33): `top` and `under`, each a segment bar on `scale` with its own ticks, and each with its words in a column `labelWidth` wide at its left, which wrap and are never cut - the Bank's balance... |

### a status banner (lines 5292-5318)

| line | len | member | says |
|---:|---:|---|---|
| 5301 | 17 | `public static HBox statusBanner(String word, String tone, String sentence, String svg)` | A status banner (0.7.33): a state's icon in a square tinted in its colour, its word as a chip, and the model's own sentence for it, whole and wrapping - on the raised ground with a 3 px edge at the left in the same co... |

### THE BUTTON THAT ASKS TO BE PRESSED (0.7.34) (lines 5319-5587)

| line | len | member | says |
|---:|---:|---|---|
| 5354 | 1 | **type** `public enum Look` | How an action button looks: GO filled, ready; CHOOSE outlined, nothing chosen yet; CREDIT outlined, it goes ahead on a loan; HELD neutral, it cannot go ahead as it stands. |
| 5357 | 4 | **type** `public record Press(Look look, String main, String sub)` | What an action button says: its look, its words, and a smaller line under them (null: none). |
| 5359 | 1 | `public String words()` _(in Pieces.Press)_ | Both lines as one, for a probe and the reader's accessible text. |
| 5372 | 6 | `public static ActionButton actionButton(String svg, String accent, double tall, Press press, Runnable go)` | An action button: a Press in its look, and what a press does. |
| 5385 | 143 | **type** `public static final class ActionButton extends javafx.scene.layout.StackPane` | The action button (0.7.34): a region the height of `tall` or what its words need, as wide as its parent gives it, its words wrapping inside it; show() changes what it says in place - a card's stepper reprices it witho... |
| 5396 | 28 | `ActionButton(String svg, String accent, double tall, Press press, Runnable go)` _(in Pieces.ActionButton)_ |  |
| 5430 | 11 | `void retell(String svg, String accent, double tall, Press press, Runnable go)` _(in Pieces.ActionButton)_ | A kept button (KP1) handed back for another draw: told what it is for and what a press does, and said again. |
| 5443 | 24 | `public ActionButton show(Press p)` _(in Pieces.ActionButton)_ | Says a new Press, restyled in place. |
| 5469 | 1 | `public Press press()` _(in Pieces.ActionButton)_ | What it says now. |
| 5472 | 1 | `public void onPress(Runnable go)` _(in Pieces.ActionButton)_ | What a press does from now on. |
| 5477 | 38 | `private void dress()` _(in Pieces.ActionButton)_ |  |
| 5516 | 3 | `protected double computeMinHeight(double width)` _(in Pieces.ActionButton)_ |  |
| 5520 | 3 | `protected double computePrefHeight(double width)` _(in Pieces.ActionButton)_ |  |
| 5524 | 3 | `protected double computeMaxHeight(double width)` _(in Pieces.ActionButton)_ |  |
| 5530 | 5 | `static String mix(String a, String b, double t)` | Two colours mixed, `t` of the way from `a` to `b`, as "#rrggbb". |
| 5544 | 32 | `public static HBox doorPill(String text, String svg, String accent, Runnable go)` | A door as a pill (0.7.34): a way to Build or the land office - "Build for it", "Build · Roads & transit", "Land office" - outlined in the area's colour, its icon, its words whole and an arrow; tinted a little deeper u... |
| 5581 | 6 | `private static void dressDoor(HBox pill)` | A door pill's style: its accent, tinted a little deeper under the pointer and deeper again pressed. |

### THE PIECES THE TRADE SCREEN ADDED (0.7.35) (lines 5588-5682)

| line | len | member | says |
|---:|---:|---|---|
| 5621 | 61 | `public static VBox bandMeter(String label, String reading, double at, double[] edges, String[] tones, String note, boolean muted)` | A meter with named bands and the city's mark on it (TradeScreen's THE THREE QUIET GAUGES until 0.7.35, moved unchanged; the gauge cards draw the same bands with bandTrack()). |

### a band track (lines 5683-5842)

| line | len | member | says |
|---:|---:|---|---|
| 5693 | 7 | `public static BandTrack bandTrack(double at, double[] edges, String[] tones, List<Tick> ticks, double width, double band, boole...` | A meter's bands at any width (0.7.35): the bands laid end to end in their tones, faint, each `edges[i]` the right-hand end of band i in a 0-to-1 space; the city's mark at `at` (0 to 1), standing proud of the band, or ... |
| 5707 | 135 | **type** `public static final class BandTrack extends javafx.scene.layout.Pane` | The track bandTrack() draws: a Pane that lays its bands, ticks and mark out at whatever width it is given. |
| 5719 | 3 | `BandTrack()` _(in Pieces.BandTrack)_ | The mark, made once in its life; the bands and ticks come with set(). |
| 5724 | 38 | `void set(double at, double[] edges, String[] tones, List<Tick> ticks, double width, double band, boolean muted)` _(in Pieces.BandTrack)_ | What the track draws now; see bandTrack() for what each is. |
| 5768 | 5 | `private String shapeOf()` _(in Pieces.BandTrack)_ | What the parts depend on: how many bands, how many ticks and which of them are named. |
| 5775 | 7 | `private String layoutKey()` _(in Pieces.BandTrack)_ | Every figure the layout reads, in one string: laid out again only when it differs. |
| 5784 | 22 | `private void build()` _(in Pieces.BandTrack)_ | The parts made afresh, in the order they are drawn (the mark over them all). |
| 5807 | 4 | `private boolean named()` _(in Pieces.BandTrack)_ |  |
| 5813 | 1 | `private double tall()` _(in Pieces.BandTrack)_ | The band, the mark standing 4 px proud of it each way, and a line of names under it when a tick has one. |
| 5815 | 26 | `protected void layoutChildren()` _(in Pieces.BandTrack)_ |  |

### a gauge card (lines 5843-5900)

| line | len | member | says |
|---:|---:|---|---|
| 5853 | 47 | `public static VBox gaugeCard(String svg, String colour, String title, String info, String reading, String readingTone, String c...` | A gauge as a card (0.7.35): its icon in a tinted square, its title and an (i) holding `info`; the reading in mono 22 beside its verdict as a chip in `chipTone` (no chip when `chip` is null); the bands with the city's ... |

### mirrored bars (lines 5901-6245)

| line | len | member | says |
|---:|---:|---|---|
| 5911 | 2 | **type** `public record Mirror(String svg, String name, double left, double right, String leftFigure, String rightFig...` | One row of mirrorRows() (0.7.35): its icon (null: none) and its name, which wraps and is never cut; what goes left of the axis and what goes right, in the rows' one unit, each with its figure as written (null: the sid... |
| 5924 | 7 | `public static MirrorRows mirrorRows(List<Mirror> rows, double scale, String leftColour, String rightColour, String leftHead, St...` | Mirrored bars (0.7.35): a row each, its icon and name at the left, then a lane either side of a centre axis - `left` growing leftward from it in `leftColour`, `right` rightward in `rightColour`, both on `scale` (0 or ... |
| 5938 | 307 | **type** `public static final class MirrorRows extends javafx.scene.layout.Pane` | The rows mirrorRows() draws: a Pane that lays them out at whatever width it is given. |
| 5959 | 7 | `MirrorRows()` _(in Pieces.MirrorRows)_ | The axis and the picture's size, made once in its life; the rows come with set(). |
| 5968 | 25 | `void set(List<Mirror> rows, double scale, String leftColour, String rightColour, String leftHead, String rightHead, double name...` _(in Pieces.MirrorRows)_ | What the picture draws now; see mirrorRows() for what each is. |
| 5999 | 8 | `private String shapeOf()` _(in Pieces.MirrorRows)_ | What the parts depend on: whether each head is there, and per row its icon and which of its three figures say anything. |
| 6009 | 9 | `private String layoutKey()` _(in Pieces.MirrorRows)_ | Every figure and word the layout reads, in one string: laid out again only when it differs. |
| 6019 | 1 | `private static double finite(double v)` _(in Pieces.MirrorRows)_ |  |
| 6022 | 1 | `public Region row(int i)` _(in Pieces.MirrorRows)_ | Row i's ground - the node its click is handed, to anchor a popover - or null past the rows. |
| 6025 | 43 | `private void build()` _(in Pieces.MirrorRows)_ | The parts made afresh: the grounds behind, then the axis, the heads and each row's icon, name, bars and figures. |
| 6069 | 11 | `private Label head()` _(in Pieces.MirrorRows)_ |  |
| 6081 | 6 | `private Label figure(List<javafx.scene.Node> into)` _(in Pieces.MirrorRows)_ |  |
| 6092 | 56 | `private void fill()` _(in Pieces.MirrorRows)_ | What the parts say and do now: their words, styles, tooltips and clicks, each set and never added to, and on both sides of every condition (a kept ground may have had a tooltip or a click last month). |
| 6150 | 7 | `public void grow(double millis)` _(in Pieces.MirrorRows)_ | The bars grow out of the axis over `millis` - a month landing on the page. |
| 6163 | 5 | `public void stand()` _(in Pieces.MirrorRows)_ | The bars standing at their lengths (KP6): a growth still running from the last draw stopped and the bars full, for a draw that does not grow them - a month that lands past the clock speed the figures can follow (UserI... |
| 6169 | 1 | `private double headRoom()` _(in Pieces.MirrorRows)_ |  |
| 6172 | 1 | `private double nameRoom()` _(in Pieces.MirrorRows)_ | The name column's own width: what is left of it after the icon. |
| 6174 | 3 | `private double rowHeight(int i)` _(in Pieces.MirrorRows)_ |  |
| 6178 | 1 | `public javafx.geometry.Orientation getContentBias()` _(in Pieces.MirrorRows)_ |  |
| 6180 | 5 | `protected double computePrefHeight(double width)` _(in Pieces.MirrorRows)_ |  |
| 6186 | 1 | `protected double computeMinHeight(double width)` _(in Pieces.MirrorRows)_ |  |
| 6188 | 56 | `protected void layoutChildren()` _(in Pieces.MirrorRows)_ |  |

### diverging bars (lines 6246-6486)

| line | len | member | says |
|---:|---:|---|---|
| 6256 | 1 | **type** `public record Force(String name, double value, boolean total, boolean ghost, String info, String line)` | One row of divergingBars() (0.7.35): its name; its value, signed - below nothing drawn left of the centre line, above it right; a TOTAL row is the model's own sum, drawn in the stronger colour; a GHOST row is outlined... |
| 6269 | 8 | `public static DivergingBars divergingBars(List<Force> rows, double scale, double nameWidth, double figureWidth, String colour, ...` | Diverging bars (0.7.35): a row each - its name with its (i) and line in a column `nameWidth` wide, a lane split by a centre line, the bar from the line to the value on a scale of plus or minus `scale` (one past it sto... |
| 6284 | 202 | **type** `public static final class DivergingBars extends javafx.scene.layout.Pane` | The rows divergingBars() draws: a Pane that lays them out at whatever width it is given. |
| 6301 | 6 | `DivergingBars()` _(in Pieces.DivergingBars)_ | The axis and the picture's size, made once in its life; the rows come with set(). |
| 6309 | 21 | `void set(List<Force> rows, double scale, double nameWidth, double figureWidth, String colour, String totalColour, String leftWo...` _(in Pieces.DivergingBars)_ | What the picture draws now; see divergingBars() for what each is. |
| 6335 | 5 | `private String shapeOf()` _(in Pieces.DivergingBars)_ | What the parts depend on: whether each direction is named, and per row its (i)'s sentence and whether it has a line under its name. |
| 6342 | 6 | `private String layoutKey()` _(in Pieces.DivergingBars)_ | Every figure and word the layout reads, in one string: laid out again only when it differs. |
| 6350 | 48 | `private void build()` _(in Pieces.DivergingBars)_ | The parts made afresh, in the order they are drawn. |
| 6399 | 5 | `private Label wordsLabel()` _(in Pieces.DivergingBars)_ |  |
| 6406 | 31 | `private void fill(String colour, String totalColour, java.util.function.DoubleFunction<String> fmt)` _(in Pieces.DivergingBars)_ | What the parts say now: their words and styles, each set and never added to. |
| 6438 | 1 | `private double headRoom()` _(in Pieces.DivergingBars)_ |  |
| 6440 | 1 | `private double rowHeight(int i)` _(in Pieces.DivergingBars)_ |  |
| 6442 | 5 | `protected double computePrefHeight(double width)` _(in Pieces.DivergingBars)_ |  |
| 6448 | 1 | `protected double computeMinHeight(double width)` _(in Pieces.DivergingBars)_ |  |
| 6450 | 35 | `protected void layoutChildren()` _(in Pieces.DivergingBars)_ |  |

### THE PIECES THE POLICY SCREEN ADDED (0.7.36) (lines 6487-6939)

| line | len | member | says |
|---:|---:|---|---|
| 6510 | 26 | **type** `public record Effect(String label, double before, double after, java.util.function.DoubleFunction<String> f...` | One effect of a move (0.7.36): its words; the figure before and after, written by `fmt`; the move written by `delta` (null: no chip); the bars' colour; the move's VERDICT colour when the after crosses a line the model... |
| 6514 | 3 | `public static Effect of(String label, double before, double after, java.util.function.DoubleFunction<String> fmt)` _(in Pieces.Effect)_ | An effect in money's blue with no chip, no verdict and its own scale. |
| 6517 | 3 | `public Effect delta(java.util.function.DoubleFunction<String> d)` _(in Pieces.Effect)_ |  |
| 6520 | 1 | `public Effect colour(String c)` _(in Pieces.Effect)_ |  |
| 6521 | 1 | `public Effect verdict(String v)` _(in Pieces.Effect)_ |  |
| 6522 | 1 | `public Effect scale(double s)` _(in Pieces.Effect)_ |  |
| 6523 | 1 | `public Effect info(String i)` _(in Pieces.Effect)_ |  |
| 6525 | 4 | `public boolean moved()` _(in Pieces.Effect)_ | Whether the move shows: the two figures are written differently, or the move's chip says something (a $52k move on a $5.1M budget). |
| 6530 | 5 | `public String words()` _(in Pieces.Effect)_ | The row in words, for a probe: "Profit tax $23.3M -> $24.8M (+$1.5M)". |
| 6545 | 61 | `public static VBox beforeAfter(Effect e, double width)` | An effect as a row (0.7.36): its words at the left, wrapping and never cut, with its (i); at the right the figure before and, once something has moved it, an arrow and the after in the accent and the move as a chip; u... |
| 6608 | 22 | `public static HBox stagedChip(String text, Runnable remove)` | A staged change as a chip in the tray (0.7.36): its words in the accent, and a × that takes it back out of the set. |
| 6644 | 27 | `public static TrayPane stagedTray(List<? extends javafx.scene.Node> chips, Effect budget, javafx.scene.Node apply, javafx.scene...` | The staged tray (0.7.36): what a page has staged, as chips that each come out with their ×, THE BUDGET before and after the set (`budget`, null: none), and the page's Apply and Discard - on the raised ground with an a... |
| 6701 | 1 | `public static String earlierWords(int n, boolean open)` | The earlier changes' chip's words: "+19 earlier" while the fold is shut, "Hide 19 earlier" while it is open. |
| 6709 | 16 | `private static Label earlierChip(TrayPane tray, List<javafx.scene.Node> hidden)` | The earlier changes past {@link #TRAY_CHIPS_SHOWN} as one chip, "+N earlier", their words in its tooltip; pressed, it opens the fold under the newest (each change in it with its own ×, REV-TXS1-T delta 2: the shared d... |
| 6727 | 15 | `private static javafx.scene.control.ScrollPane foldOf(List<javafx.scene.Node> hidden)` | The fold: the earlier changes' chips, each with its ×, in the order moved, in a scroller under the newest no taller than {@link #TRAY_FOLD_MAX}. |
| 6744 | 12 | `private static String wordsOf(javafx.scene.Node n)` | A chip's words, its × left out. |
| 6758 | 9 | `private static HBox trayHead(String info)` | The tray's caption, STAGED, with its (i) after it: the first thing in the changes' flow. |
| 6769 | 4 | `private static void trayGround(Region tray)` | The tray's ground: the raised ground with the accent edge on top. |
| 6781 | 158 | **type** `public static final class TrayPane extends Region` | The staged tray's pane (REV-TXS1-T): its parts laid in the wide sheet's row - the changes, THE BUDGET, then Apply over Discard - when the width it is given holds the widest change beside THE BUDGET at its narrowest an... |
| 6789 | 16 | `void set(Region changes, Region made, Region budget, javafx.scene.Node apply, javafx.scene.Node discard)` _(in Pieces.TrayPane)_ | Its parts, set at every draw (Kept: the list set whole); `made` the fold the draw made (null with nothing folded), shown while it is open. |
| 6807 | 1 | `void showFold()` _(in Pieces.TrayPane)_ | The fold opened or shut by its chip's press, between draws: the last draw's fold shown or put away, the other parts as they are. |
| 6810 | 5 | `private double foldHeight(double width)` _(in Pieces.TrayPane)_ | The open fold's height at a width: its chips' as they wrap there, held to {@link #TRAY_FOLD_MAX} (the rest scrolls); 0 while it is shut. |
| 6817 | 3 | `private double changesHeight(double width)` _(in Pieces.TrayPane)_ | The changes' column at a width: the newest, and the open fold under them. |
| 6822 | 1 | `double rowWidth()` _(in Pieces.TrayPane)_ | The least width its row needs, the padding with it: narrower, it is stacked. |
| 6825 | 1 | `public boolean stackedAt(double width)` _(in Pieces.TrayPane)_ | Whether a tray this wide is stacked: its width, the padding off, short of the row's least. |
| 6827 | 1 | `private double inner(double width)` _(in Pieces.TrayPane)_ |  |
| 6829 | 1 | `private boolean hasButtons()` _(in Pieces.TrayPane)_ |  |
| 6832 | 5 | `private double widest()` _(in Pieces.TrayPane)_ | The widest thing in the changes' flow: the caption or a chip. |
| 6839 | 3 | `private double rowNeeds()` _(in Pieces.TrayPane)_ | The row's least width: the widest change, THE BUDGET at its narrowest, the buttons' column and the gaps between. |
| 6844 | 1 | **type** `private record Laid(double[] changes, double[] fold, double[] budget, double[] apply, double[] discard, dou...` _(in Pieces.TrayPane)_ | Where each part goes at a width: {x, y, width, height} for the changes, the open fold, THE BUDGET, Apply and Discard (null for one not there), and the tray's height. |
| 6846 | 61 | `private Laid lay(double width)` _(in Pieces.TrayPane)_ |  |
| 6908 | 1 | `public javafx.geometry.Orientation getContentBias()` _(in Pieces.TrayPane)_ |  |
| 6910 | 1 | `protected double computePrefWidth(double height)` _(in Pieces.TrayPane)_ |  |
| 6913 | 8 | `protected double computeMinWidth(double height)` _(in Pieces.TrayPane)_ | As narrow as its widest chip, or its buttons side by side at their least, whichever is wider: stacked, nothing else needs more. |
| 6922 | 1 | `protected double computePrefHeight(double width)` _(in Pieces.TrayPane)_ |  |
| 6924 | 1 | `protected double computeMinHeight(double width)` _(in Pieces.TrayPane)_ |  |
| 6926 | 8 | `protected void layoutChildren()` _(in Pieces.TrayPane)_ |  |
| 6935 | 3 | `private void place(javafx.scene.Node n, double[] box)` _(in Pieces.TrayPane)_ |  |

### THE PIECES CITY HISTORY ADDED (0.7.37) (lines 6940-7039)

| line | len | member | says |
|---:|---:|---|---|
| 6964 | 5 | `public static RangeBar rangeBar(double lo, double hi, double first, double last, String colour, double width)` | A range bar (0.7.37): where a line ended in its own range over a window. |
| 6975 | 64 | **type** `public static final class RangeBar extends javafx.scene.layout.Pane` | The bar rangeBar() draws: a Pane that lays its track, its tick and its dot out at whatever width it is given. |
| 6983 | 9 | `RangeBar()` _(in Pieces.RangeBar)_ |  |
| 6994 | 17 | `public void set(double lo, double hi, double first, double last, String colour, double width)` _(in Pieces.RangeBar)_ | Told this month's figures: a slide still running is for the figures before them, so it stops and the dot goes to where the line ends. |
| 7013 | 1 | `public boolean flat()` _(in Pieces.RangeBar)_ | Whether the line never moved over the window: one dot, no tick. |
| 7016 | 4 | `public double share(double v)` _(in Pieces.RangeBar)_ | Where a value sits on the track, 0 at the low and 1 at the high; a flat line's one value in the middle. |
| 7022 | 9 | `public void slideFrom(double was, double millis)` _(in Pieces.RangeBar)_ | The dot slides to where it ends from `was` (a share of the track) over `millis` - a month landing on the page. |
| 7032 | 6 | `protected void layoutChildren()` _(in Pieces.RangeBar)_ |  |

### THE PIECES THE FUND ADDED (0.7.39) (lines 7040-7158)

| line | len | member | says |
|---:|---:|---|---|
| 7062 | 31 | `public static javafx.scene.control.TextField searchBox(String text, String prompt, double width, Consumer<String> typed, Runnab...` | A search box (0.7.39): `text` in it, `prompt` when empty, `width` wide; `typed` on every key, `entered` on Enter. |
| 7100 | 10 | `static void keyed(Region row, Runnable go)` | A row that is pressed made one the keyboard presses too (UX11): Tab reaches it, Enter does `go`, and a ring is round it while it has the focus; a null `go` is no door. |
| 7120 | 1 | **type** `public record Pnl(String text, String tone)` | A gain or a loss in words and its colour: "▲ +D$149.6M (+420.2%)" green, "▼ −D$5,141 (−87.0%)" red, "▲ +D$368 (+0.2%)" and "D$0" in the body's ink. |
| 7128 | 15 | `public static Pnl pnl(String sym, double amount, double share)` | P&L (0.7.39, the spec's D7): `amount` in the city's money with its mark `sym`, signed, with an arrow, and `share` of the cost after it as a percentage (NaN: none). |
| 7145 | 4 | `public static String tidyMoney(String shown)` | Money.money()'s words at a unit's edge in the next unit's: "$1000k" is "$1.0M", "$1000.0M" "$1.0B", "$1000.0B" "$1.0T" (0.7.39) - none of which Money writes since 0.7.40 (tightMoney()), so it changes nothing now. |
| 7151 | 7 | `public static Label pnlLabel(String sym, double amount, double share, double size)` | ...as a figure that is never cut, at a size. |

### WHO GOES WITHOUT (0.7.45) (lines 7159-7269)

| line | len | member | says |
|---:|---:|---|---|
| 7173 | 2 | **type** `public record Hunger(double rate, double pricedOut, double shortOfStock, String figure, String pricedOutWor...` | WHO GOES WITHOUT's words (pure: the probe reads them): the figure, each half's key, whether the shelves are the larger half, the sentence and the (i). |
| 7183 | 1 | `public static Hunger hunger(Game g)` |  |
| 7185 | 17 | `public static Hunger hunger(HouseholdBalance hb)` |  |
| 7207 | 3 | `public static String goingShortFigure(HouseholdBalance bal)` | GOING SHORT's figure: the share of the people measured, or none where nobody was. |
| 7221 | 5 | `public static String goingShortNote(HouseholdBalance bal)` | GOING SHORT's note: which of the two hungers it is (0.7.27). |
| 7227 | 12 | `private static String goingShortOf(HouseholdBalance bal, String nobody)` |  |
| 7241 | 6 | `public static String smallShare(double share)` | A share of the people, to one place, two under a tenth of a point: "26.8%", "0.04%", "none". |
| 7249 | 20 | `public static VBox whoGoesWithout(Game g, Runnable shops)` | WHO GOES WITHOUT as a card: the figure, the two halves on a bar of the whole city, the sentence, and a door to the shops when they are the larger half. |

