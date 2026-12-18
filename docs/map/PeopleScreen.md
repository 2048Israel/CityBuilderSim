# PeopleScreen.java - 7,556 lines · 363 methods · 95 constants · interface

`ham/citybuildersim/ui/PeopleScreen.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The People tab and its second page, Household money.
> 
> Since 0.7.27 in the style Build got in 0.7.24 and 0.7.25 and the land
> office in 0.7.26 (Jerus, on the screens not yet redone: "the others are
> still full of text and the design could be more intuitive and fun").
> People is one scrolling page that leads with pictures - the age pyramid
> with a settled city's shape as a ghost, the month as a waterfall, why
> people come as a bridge, care as Build's rings, the homes as a gauge, the
> households as a mosaic of who lives in them, the people outside the
> families as tiles, and the skill ladder as bars - with every table behind
> "details" and every paragraph behind an (i). Household money is a page of
> its own, joined to People by a two-chip strip in the head: the grid of
> household cells with the open cell's books beside it, the city's month as
> a waterfall, and what the households have put by.
> 
> Nothing the old page printed is gone: the design study's inventory (the
> project's spec-people-0727.md, section 1) says where each figure and each
> paragraph went. What the page says is worked out in methods that make no
> node - peopleCells(), homes(), bridge(), outsideTiles(),
> ladder(), verdict(), cityMonth() and the rest - so a probe can read every
> word on a played city without the toolkit; the drawing methods lay them
> out.
> 
> Split out of UserInterface on 2026-09-18. The panels the grid opens into
> (THE MONEY BLOCKS BOTH PANELS SHARE) and the tier table's bar are as they
> were, but for the fees named apart and the rows below the rule measured
> against a basket (0.7.27). The page reveals the open cell itself now:
> revealTop and revealBottom are its own, read by its own scroll.
> 
> Since 0.8.26 (study UP4, docs/studies/spec-screens-in-place.md) the People
> page is kept between redraws, the study's pilot: drawPage() runs through
> Kept over the nodes it made last month (UserInterface.keepMenu()), so a
> month that lands sets its figures on the page on show instead of building
> another. Since KP7 Household money has a pool of its own too. KeptCheck
> holds both kept pages to ones built new.

**Uses:** [Palette](Palette.md) (855), [Kept](Kept.md) (487), [PanelPieces](PanelPieces.md) (102), [Icons](Icons.md) (102), [Pieces](Pieces.md) (87), [AgeBand](AgeBand.md) (78), [HouseholdAccounts](HouseholdAccounts.md) (72), [PayTier](PayTier.md) (51), [Household](Household.md) (51), [HouseholdBalance](HouseholdBalance.md) (41), [FamilyStructure](FamilyStructure.md) (34), [HouseholdFlow](HouseholdFlow.md) (34), [FamilyModel](FamilyModel.md) (33), [HouseholdBooks](HouseholdBooks.md) (32), [WageBand](WageBand.md) (22), [Migration](Migration.md) (20), [AdultStage](AdultStage.md) (20), [CityNeeds](CityNeeds.md) (17), [Money](Money.md) (17), [HousingView](HousingView.md) (17), [Statement](Statement.md) (16), [PopulationManager](PopulationManager.md) (12), [Unemployment](Unemployment.md) (11), [PopulationCohorts](PopulationCohorts.md) (10), [UnemployedHousehold](UnemployedHousehold.md) (9), [EducationType](EducationType.md) (8), [JobType](JobType.md) (8), [BuildScreen](BuildScreen.md) (6), [LabourMarket](LabourMarket.md) (6), [Formats](Formats.md) (5)... and 33 more

**Used by (9):** [BankScreen](BankScreen.md), [FirstHourBench](FirstHourBench.md), [HouseholdDebtPanel](HouseholdDebtPanel.md), [KeptBench](KeptBench.md), [MoneyBench](MoneyBench.md), [PanelBench](PanelBench.md), [Pieces](Pieces.md), [SectorScreen](SectorScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 64 | PEOPLE (0.7.27) |
| 145 | · what the page remembers between draws |
| 223 | · THE PANEL'S FRAME (UX9, 2026-12-01) |
| 348 | THE PAGE AS SIX GROUPS (UX20, UX19A's mockup 1) |
| 569 | · the page's drawing |
| 946 | THE WORDS. Everything the page says, worked out without a node, each |
| 1068 | · homes |
| 1140 | · the month |
| 1278 | · why they come |
| 1376 | · outside the families |
| 1469 | · work |
| 1536 | THE DRAWING |
| 1626 | · the vitals |
| 1691 | · the pyramid |
| 1831 | · the month |
| 2026 | · why they come |
| 2180 | · homes |
| 2231 | · households |
| 2834 | · outside the families |
| 3061 | · work |
| 3337 | THE TABLES BEHIND "details", and the pieces they share with the |
| 3687 | HOUSEHOLD MONEY: CAN THE PEOPLE OF THIS CITY AFFORD TO LIVE IN IT? |
| 3966 | HOUSEHOLD MONEY, DRAWN |
| 4289 | · THE PANEL'S FORM OF THE PAGE (UX9, 2026-12-01) |
| 4684 | THE MONTH (HHS2). A family's estimate and the three short cards. Every number keeps the complete ledger. |
| 5338 | HOUSEHOLD MONEY BY LIFE STAGE (HS3): the month's transfers and taxes. |
| 5517 | THEIR HOMES (HO5; docs/studies/spec-credit-housing.md 7, HO3's row): who owns, what a home costs against what a house... |
| 6312 | · · the retired |
| 6326 | · · and outside the families |
| 6515 | THE MONEY BLOCKS BOTH PANELS SHARE |
| 7026 | · · the month |
| 7446 | THE TIER TABLE, AS A TABLE. |
| 7552 | · Small helpers so the report screens stay readable. Shared by the sector |

## Enum constants

| line | constant | says |
|---:|---|---|
| 4125 | `PeopleScreen.BookRow.Kind.HEAD` |  |
| 4125 | `PeopleScreen.BookRow.Kind.LINE` |  |
| 4125 | `PeopleScreen.BookRow.Kind.TOTAL` |  |
| 4125 | `PeopleScreen.BookRow.Kind.NOTE` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 124 | `PeopleScreen.OUT_OF_WORK_SHORT` | `CityNeeds.JOBLESS_SHORT` | Under this share out of work, nobody is spare: amber, "jobs going unfilled". |
| 127 | `PeopleScreen.OUT_OF_WORK_HIGH` | `CityNeeds.JOBLESS_HIGH` | Over this share out of work, high: amber (Toronto runs 8.0% and Madrid 9.0%, the high end of the big rich-country cities). |
| 130 | `PeopleScreen.OUT_OF_WORK_FAR` | `CityNeeds.JOBLESS_FAR` | Over this, a city in trouble: red, and the share at which nobody moves here for work (Migration.ARRIVALS_STOP_OUT_OF_WORK). |
| 218 | `PeopleScreen.PANEL_PAGES` | `{ "People", "Household money" }` | The two pages of People, as the panel's tabs and the wide head's chips: the page itself, then Household money. |
| 316 | `PeopleScreen.COUNT_MILLIS` | `600` | How long the headcount counts and the month's bars grow when a month lands (Jerus's "fun": the number moves). |
| 339 | `PeopleScreen.STILL_FAKED` | `"What this model does not do yet:\n" + "· Nobody has an age.Each band holds a...` | What the model does not do yet: the four lines of the old page's eight that are still true (0.7.27). |
| 558 | `PeopleScreen.SHADES` | `{ Palette.PEOPLE_DARK, Palette.PEOPLE, Palette.PEOPLE_LIGHT }` | The households bar's three teals, taken in turn so neighbours differ. |
| 561 | `PeopleScreen.SHAPES_NAMED` | `6` | How many shapes of household the households' chips name before "+n more". |
| 564 | `PeopleScreen.HOMES_FOLD` | `"today-homes"` | The fold of Wide's households card that "every shape, wide" opens. |
| 567 | `PeopleScreen.HEAD_COUNT` | `"people.head.count"` | The key in the head's properties that marks the headcount's label, for the count-up. |
| 1230 | `PeopleScreen.BORN` | `Palette.PEOPLE_LIGHT, MOVED_IN = Palette.PEOPLE` | The born and the arrived: the people teal's light step and the teal. |
| 1237 | `PeopleScreen.DIED_OF_AGE` | `Palette.PEOPLE_DARK, DIED_OF_ILLNESS = Palette.BUSINESS, DIED_KILLED = Palett...` | The dead by cause: of age the dark teal, of illness the violet, the killed the pink, the aged out a light blue, and since R0b the causes of 1900 (typhoid, TB, childbirth and the rest) CATEGORIES' sand, the fifth colou... |
| 1241 | `PeopleScreen.LEFT_WORK` | `Palette.PEOPLE_DARK, LEFT_BROKE = Palette.MONEY, LEFT_CRIME = Palette.BUILDING` | The leavers by why: for want of work the dark teal, broke the blue, driven out by crime the pink. |
| 1549 | `PeopleScreen.CARD` | `"-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";" + "...` | The Build card ground every card on both pages stands on. |
| 1694 | `PeopleScreen.PYRAMID_HALF` | `200` | How wide half of the widest band is drawn, at most. |
| 2029 | `PeopleScreen.WHY_INFO` | `"Jobs account for ¾ of potential population and housing ¼.High rent and crime...` | WHY PEOPLE COME's (i): what the bridge is. |
| 2061 | `PeopleScreen.JOBS_PULL_TIP` | `"What the rent and the crime make of the jobs' draw, never above ×1: a dear o...` | What the rent and the crime make of the jobs' draw, never above ×1: the chip's tip, the panel line's. |
| 2065 | `PeopleScreen.SENIOR_TIP` | `"Good senior care lifts the homes' draw only - a quarter of what brings peopl...` | Good senior care lifts the homes' draw only: its chip's tip, the panel line's. |
| 2077 | `PeopleScreen.ROOM_TIP` | `"Housing capacity in people · ¼ of migration target · Build › Homes"` | The homes' box's tip. |
| 2385 | `PeopleScreen.TILE_MIN` | `64` | The narrowest a tile is drawn; anything smaller folds into "+n more". |
| 2388 | `PeopleScreen.TILE_TEXT` | `TILE_MIN - 13` | The room a tile has for words at its narrowest: TILE_MIN less its padding and the gap between tiles; a short name wraps to two lines in it. |
| 2391 | `PeopleScreen.STRIPS` | `{ "retired", "families", "outside" }` | The mosaic's three strips' names, in the order mosaic() returns them. |
| 2394 | `PeopleScreen.HOUSEHOLDS_WIDE` | `"The treemap and every household by shape and pay tier"` | What the matrix's line says in the panel, where the treemap and the table are Wide's (UX9). |
| 2453 | `PeopleScreen.SHAPES_ACROSS` | `2` | The shape rows a panel strip has across. |
| 2483 | `PeopleScreen.DOTS_WIDE` | `6 * 11` | The width the members' dots are given in a panel row, so the names stand in a line: six dots and their gaps. |
| 2587 | `PeopleScreen.Strip.UNUSED` | `" "` | What the "+n more" label says while nothing folds: a space, never nothing (PT1-M4). |
| 2658 | `PeopleScreen.Strip.TILE_TALL` | `66` | How tall a strip is. |
| 2837 | `PeopleScreen.OUTSIDE_INFO` | `"Families are built from the adults who work, and their children." + "Everybo...` | OUTSIDE THE FAMILIES' (i): who they are, the old page's words. |
| 3179 | `PeopleScreen.WORK_WIDE` | `"The skill ladder, the licensed professions and every post in the city are ta...` | What the panel's one line says for the work's three tables (UX9). |
| 3214 | `PeopleScreen.LADDER_INFO` | `"Posts include filled jobs.Licensed posts count up to the number of licence h...` | The ladder's (i): the old legend. |
| 3759 | `PeopleScreen.PAID_IN_ORDER` | `"Households pay rent, fees and card minimums before shopping.Shortfalls use s...` | The order a household pays in, and what happens when it comes up short: the verdict's (i). |
| 3762 | `PeopleScreen.WITHOUT_ENOUGH` | `"We group working households by family type, pay tier and age group." + "A gr...` | WITHOUT ENOUGH's tooltip: what a kind of working household is, and what short of enough means. |
| 3971 | `PeopleScreen.BESIDE` | `1200` | The narrowest page that sets the open cell's books beside the grid; under it they stack. |
| 4033 | `PeopleScreen.COMMON_HOUSEHOLD` | `"The most common household; click a cell for another"` | What stands over the books of the household shown with no cell open: said so, with where to go for another. |
| 4039 | `PeopleScreen.TIER_KEY` | `"tier:"` | The key a tier's books open under, with the tier's row after it ("tier:0"): a column head's click, where a cell's key is "row:SHAPE" (UX20). |
| 4042 | `PeopleScreen.FLOW_HALF` | `"The month", STATEMENT_HALF = "Every number"` | The two halves of an open household's books, as the switch names them (UX20, mockup 13). |
| 4054 | `PeopleScreen.BOOKS_SWITCH` | `200` | The room the books' two-way switch takes before its chips wrap (the flow's and the statement's, and the gap between): the rest of the line is its caption's. |
| 4057 | `PeopleScreen.BOOKS_DOCK` | `"household books"` | The dock's page key for a household's books docked beside the panel (HHS1): the cards PageDock holds are drawn and kept under it. |
| 4060 | `PeopleScreen.CLOSE_BOOKS` | `"Close the books"` | The accessible text of the docked books' x (HHS1), which closes them. |
| 4063 | `PeopleScreen.FULL_BASKET` | `"Full basket", WANTED = "Wanted to spend", PLANNED = "Planned to spend", AT_T...` | The basket's rows as the docked books name them (HHS1): the full basket, what they wanted to spend, what they planned to spend, and the shops' figure. |
| 4067 | `PeopleScreen.BASKETS_GOT` | `"Baskets got", OF_TAKE_HOME = "Of take-home"` | The docked books' name of the sale's baskets (groceriesGot() of groceriesNeed(), REV-HHS1 4) and of the shares' basis at the head of their column (REV-HHS1 5). |
| 4074 | `PeopleScreen.CAPPED_PLAN` | `"Planned, capped"` | The planned line's name where the plan was capped below the want with no bill unpaid (HouseholdJournal.Activity.planCapped(): Household.plan() stopped it at what they could pay for). |
| 4077 | `PeopleScreen.PLAN_AND_SHOPS` | `"Shopping · City average per person, previous sale · Food help and baskets · ...` | What the books say under the shops' figure (HHS1): that it is a head's share of everyone's spending there. |
| 4080 | `PeopleScreen.OWED_ON_CARDS` | `"Owed on cards"` | Household.debt()'s one name, on the tile and in the column (REV-HHS1-c 3); Wide's long label is "Owed on their cards". |
| 4087 | `PeopleScreen.MISSING_DETAIL` | `"This save has only the totals for this month."` | The four figures over the docked books of a household (HHS1), the captions: take-home, what is left of it, savings, and what is owed on the cards (Household.debt(), the revolving credit alone: REV-HHS1-c 3, "Owed to l... |
| 4088 | `PeopleScreen.DOCK_TILES` | `{ "They take home", "Left over this month", "Savings", OWED_ON_CARDS }` |  |
| 4091 | `PeopleScreen.HOLD_A_CARD` | `"Hold a card balance"` | The share of a cell's households carrying a card balance, as its line is named (REV-HHS1-c 3: "Card balance 51.16%" read as a balance). |
| 4094 | `PeopleScreen.WORTH` | `"Worth, all debts off"` | What one of them is worth with every debt off, the student loan's too (HouseholdBooks.worth(), REV-HHS1-c 1a), as its line is named. |
| 4097 | `PeopleScreen.PAPER_HEAD` | `"BONDS AND MONEY ABROAD"` | The head of the docked books' block of money abroad, the city's paper and the businesses' bonds, under the shortest column (REV-HHS1-c 2). |
| 4100 | `PeopleScreen.BOOKS_MOST` | `760` | The widest the docked books are drawn (HHS1): the picture's width at 1536, since wider would only spread the same lines. |
| 4103 | `PeopleScreen.DOCK_FLOW_TALL` | `205` | The height of the flow's drawing in the docked books (HHS1): chosen so a family's card, with its three columns under it, is in one frame at 1536 x 958. |
| 4109 | `PeopleScreen.DOCK_FLOW_LEAST` | `110` | The least the flow's drawing gives way to keep the card in one frame (REV-HHS1-c 4: at 1536 x 864 the card stood 28 px over its room on the flow alone). |
| 4112 | `PeopleScreen.DOCK_PAD` | `14, DOCK_GAP = 4, DOCK_COLUMN_GAP = 12` | The docked card's padding and the gap between its blocks and between its three columns (HHS1). |
| 4114 | `PeopleScreen.DOCK_ROW_SLACK` | `8` | The pixels a docked row keeps free before its figure goes under its name (REV-HHS1 7): the measure is a canvas's, and a row's three nodes each snap to whole pixels, which drew up to 5 px wider at a 113 px column. |
| 4117 | `PeopleScreen.DOCK_ROW` | `Palette.SIZE_LABEL` | The type of the docked books' rows (HHS1): a label's size, the floor outside the flow. |
| 4129 | `PeopleScreen.TAX_DOOR` | `HouseholdFlow.TAX_DOOR, HOMES_DOOR = HouseholdFlow.HOMES_DOOR` | The doors of the books' flow, as HouseholdFlow names them: the tax's and the rent's. |
| 4213 | `PeopleScreen.VERDICT_WIDE` | `900` | How wide the verdict's sentence runs in Wide before it wraps. |
| 4216 | `PeopleScreen.KEEP_AT` | `0, RENT_AT = 1, SHORT_AT = 2, WITHOUT_AT = 4` | The indexes in moneyCells() of the four the head keeps and the hero it leads with (mockup 11's head has these, and not the income per resident). |
| 4219 | `PeopleScreen.RETIRED_PAY` | `"What the pension pays one retired person in a month.Every retired household ...` | What the retired companion's tooltip says: the pension is the model's (HouseholdAccounts.getPensionPerSenior()), the retired's cells are under the matrix. |
| 4393 | `PeopleScreen.MONTH_WIDE` | `"Cash flow chart"` | What stands for the two things of the lower half that keep their wide form in the panel: each one line and Open wide. |
| 4394 | `PeopleScreen.DEBT_WIDE` | `"Debt by type · 8 columns"` |  |
| 4397 | `PeopleScreen.SHORT_NAME` | `110` | The room a kind's name keeps in a row of the panel's one-line form, so it wraps at words and is never crushed by the figures beside it. |
| 4687 | `PeopleScreen.MONTH_TILES` | `{ "Comes in", "Goes out", "Left over", "Net worth" }` | Captions for the estimate above the flow. |
| 4808 | `PeopleScreen.LINE_ROOM` | `"-fx-padding: 3 0 3 0;", TIGHT_LINE_ROOM = "-fx-padding: 1 0 1 0;", HEAD_ROOM...` | Wide's room about a statement line and over a head (Statement.statementLine(), panelBlockHead()), and the docked statement's (tight()). |
| 4812 | `PeopleScreen.STUDENT_HEAD` | `"STUDENT LOAN"` | The docked books' head over a student loan's lines, under whichever column stands shortest (REV-HHS1 delta 2's 3, REV-HHS1-c 2). |
| 4978 | `PeopleScreen.DOCK_HEAD_ICON` | `11, DOCK_HEAD_GAP = 5` | A docked column's head's pictogram, px square, and its gap to the words beside it. |
| 5115 | `PeopleScreen.QUIET_BOOKS` | `"Select a household"` | The quiet card's first line. |
| 5363 | `PeopleScreen.LIFE_NOTE` | `"Excluded from wages and spending"` | What stands under the estates and taxes in both forms. |
| 5463 | `PeopleScreen.CARS_INFO` | `"Bought out of savings past the same cushion a share is, so income " + "decid...` | The cars' (i): the old note. |
| 5522 | `PeopleScreen.OWN_INFO` | `"Owner households / all households.Others rent."` | The (i) of OWN THEIR HOME: who is counted, and the rest. |
| 5525 | `PeopleScreen.HOME_COST_INFO` | `"Average asking price weighted by homes per class, with actual sales prices b...` | The (i) of A HOME COSTS: how the price is struck. |
| 5528 | `PeopleScreen.PRICE_OVER_PAY_INFO` | `"Mean home price / mean annual household wages and pensions before tax"` | The (i) of PRICE OVER PAY: the years of a household's pay a home costs. |
| 5531 | `PeopleScreen.HOMES_SOLD_INFO` | `"All sales this month, including repossessions.Months of supply = listings / ...` | The (i) of HOMES SOLD: what counts as a sale, and months' supply. |
| 5534 | `PeopleScreen.HOME_STAGES_INFO` | `"Ownership by life stage · Mark shows target share.Below target indicates pot...` | The (i) of the stage rows: the bar, and its mark. |
| 5715 | `PeopleScreen.BAR_ROOM` | `new javafx.geometry.Insets(8, 0, 0, 0)` | The room over the flow bar in a cell's statement: one object (KP2b), set where it is not that already (Pieces.vMargin). |
| 5717 | `PeopleScreen.TIER_COL` | `96` | How wide a tier column is, and the household's name column: wide enough for a cell and a head at the label's size (UX9; the page is 1,440 across). |
| 5718 | `PeopleScreen.SHAPE_COL` | `244` |  |
| 5721 | `PeopleScreen.MATRIX_COLUMNS` | `"people.matrixColumns"` | The key a matrix grid keeps its columns under, then the count of tiers and the form: one list for each, made once in the grid's life (KP2b). |
| 5747 | `PeopleScreen.MATRIX_NAME_WIDE` | `190, MATRIX_NAME_PANEL = 104` | How wide the matrix's name column is: in Wide an icon and a shape's whole name; in the panel an icon and its short name (shortShape), so that six tiers keep their columns at the panel's 560 px. |
| 5753 | `PeopleScreen.PANEL_TIER_LEAST` | `62, HEAD_CHAR = 6` | The least a tier's column is in the panel (a cell's widest word, "never short", and its room), and what a character of a tier's head takes at the label's size: a head's longest word, whole, sets its column, the six of... |
| 5756 | `PeopleScreen.MATRIX_GAP` | `2, MATRIX_ROW = 21` | The gap between the matrix's columns, and the height of a cell (px). |
| 5759 | `PeopleScreen.MATRIX_SWITCH` | `300` | The room the matrix's three-way switch takes before its chips wrap: the rest of the line is its heading's. |
| 5762 | `PeopleScreen.LEFT_VIEW` | `"Left over", WORTH_VIEW = "Net worth", COVER_VIEW = "Months of cover"` | The matrix's views in the switch's order. |
| 5765 | `PeopleScreen.NEVER_SHORT` | `"never short"` | What a cell says of a household that is never short: its month leaves it nothing below nothing, so there is no end to its cover. |
| 5774 | `PeopleScreen.LEFT_DEEPEST` | `.5` | How much of what a household takes in, kept or lacking, the left-over scale's deepest green or red stands for: a month short by half its pay is as red as it goes. |
| 5777 | `PeopleScreen.COVER_YEAR` | `12` | How many months of cover the cover scale takes for a household that is carried a full year; never short is above it. |
| 5780 | `PeopleScreen.COVER_YEAR_SHADE` | `.6` | Where on the cover scale a year of cover stands (0 months is -1, never short +1): below never short, so that a cell short for a year and one never short differ. |
| 5783 | `PeopleScreen.WASH_FAINTEST` | `.2, WASH_DEEPEST =.58` | How much of the verdict's colour the scale lets through over the ground at its faintest and at its deepest (an opacity). |
| 5786 | `PeopleScreen.LEGEND_AT` | `{ - 1, -.5,.25,.6, 1 }` | The scale's places the legend draws, from the deepest red to the deepest green. |
| 5884 | `PeopleScreen.MATRIX_INFO` | `"Select a household or pay tier for its accounts.Select it again to close." +...` | The matrix's heading (i): what a cell is, and what the three views say. |
| 6020 | `PeopleScreen.STAGE_INFO` | `"Each adult stage keeps its own households and books.The columns are their pa...` | What an adult stage's band says (i): each keeps its own households and books. |
| 6282 | `PeopleScreen.BELOW_THE_RULE` | `"Below the rule: the retired, on a pension and no wage; the out of work, " + ...` | The section captions' (i): who is below the rule, and what their one cell says. |
| 6359 | `PeopleScreen.WORTH_TIP` | `"\nNet worth per household, savings and investments less card and student debt"` |  |
| 6534 | `PeopleScreen.NOTE_LONG` | `200` | The length past which Wide's note is body size (HHS1): at Statement's width it is a paragraph of three lines or more, which is body size and no less. |
| 6949 | `PeopleScreen.SHOPPING_TAKES` | `"The shopping takes", PLAN_TAKES = "Planned spending takes", SHOPPING_SHARE =...` | What the shares' shopping line says: a family's shopping, the statement's; the plan, for the people outside the families and the retired, whose ledger keeps what they planned to spend and no shopping bill (REV-HHS1 de... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 60 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 152 | `private int shownMonth` | The month at the last draw of the page being watched, or -1: a month landing on it counts LIVING HERE up. |
| 155 | `boolean yearView` | Whether the month's waterfall shows the last twelve months, from the history, instead. |
| 158 | `final java.util.Set<String> detailsOpen` | Which "details" are open, by name; kept while the game runs, as the page's place is. |
| 161 | `Region monthAt, homesAt, workAt` | The groups the page's doors scroll to, as last drawn (UX20, REV-UX20): on the page in both forms, where a card behind Wide's "details" is not while its fold is shut. |
| 164 | `final Kept.Pool pool` | The People page's kept nodes (Kept; study UP4): the page is drawn over them on each redraw. |
| 170 | `final Kept.Pool moneyPool` | Household money's kept nodes (KP7): a pool of its own, since the two pages are two screens to keepMenu() - an arrival at either forgets the pool it draws from, and People's nodes are never handed to Household money's. |
| 221 | `private javafx.scene.control.ScrollPane panelBody` | The scroller of the page drawn in the panel (PanelPieces.body), which the cells' doors scroll; null before the first panel draw. |
| 1791 | `private double share, settled, widest` |  |
| 1792 | `private final Region bar` |  |
| 2514 | `private int[] shown` |  |
| 2572 | `private List<Piece> pieces` |  |
| 2573 | `private double total, widest` |  |
| 2575 | `private double[] counts` | The households' counts at the last set(), or null before the first. |
| 2576 | `private final List<TileNodes> tiles` |  |
| 2577 | `private final VBox more` |  |
| 2578 | `private final Label moreLabel` |  |
| 2579 | `private final Tooltip moreTip` |  |
| 2735 | `final String shape` |  |
| 2736 | `final VBox box` |  |
| 2737 | `final Label name` |  |
| 2738 | `final Tooltip tip` |  |
| 2740 | `final HBox ramp` | Under a family's tile, else null. |
| 3300 | `private double open, queue, scale` |  |
| 3301 | `private final Region q` |  |
| 3685 | `boolean householdPerFamily` | Whether the per-tier table shows one family or the whole city. |
| 3744 | `String openCell` | Which cell is open: "tier:shape", with ":YOUNG" for that stage, or "OUT:" and a ledger's key. |
| 3747 | `boolean revealOpened` | Set by a click that opens a cell, so the panel it opened is brought into view. |
| 3750 | `javafx.scene.Node revealTop` | What this draw should bring into view, once, when the books stack under the grid: the grid's top and the panel's foot. |
| 3751 | `javafx.scene.Node revealBottom` |  |
| 3974 | `private Books books` | The books' pane as last drawn, for the scroll to hold the panel at the top of the view. |
| 3977 | `final HouseholdDebtPanel debtPanel` | HC2's survey filters persist with this page, independently of the open household. |
| 3980 | `private boolean booksHooked` | Whether the scroll listener is on the menu's scroller yet: once, for the window's life. |
| 4036 | `private String shownCell` | The key whose books this draw shows: the cell open, or with none open the most common household's (never kept in openCell). |
| 4048 | `boolean statementView` | Which half of the books shows: false the month as a flow, which opens first, true its statement. |
| 4051 | `final SankeyPane.Camera booksCamera` | Where the books' flow is looked at from: the clock's redraw never moves it, and a household another opened starts at fit (Camera.on). |
| 4360 | `private double booksFlowTall` | The flow's drawing height in the docked books now: DOCK_FLOW_TALL, or less where the room is short of the card (dockOpen()). |
| 4892 | `private String placedFor` | The books whose blocks are placed (their key, "" with none open), and the column each block of them was given (dockColumns()). |
| 4893 | `private final java.util.Map<String, Integer> placed` |  |
| 5131 | `private VBox grid` |  |
| 5132 | `private javafx.scene.Node panel` |  |
| 5771 | `String matrixView` | Which view the matrix shows, including net worth (HHS2). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 57 | 7500 | **type** `final class PeopleScreen` | The People tab and its second page, Household money. |
| 62 | 1 | `PeopleScreen(UserInterface ui)` |  |

### PEOPLE (0.7.27) (lines 64-144)

| line | len | member | says |
|---:|---:|---|---|
| 133 | 1 | `static String outOfWorkTone(double jobless)` | The out-of-work rate's verdict: red far too high, amber high or short of hands, green between. |
| 136 | 3 | `static String goingShortTone(double hunger)` | GOING SHORT's verdict, on the share of people eating less than a basket (HouseholdBalance.getHungerRate()): NEEDS YOU's FOOD row's lines since UX4 (amber over 1%, red over 10% until then), as the sidebar's Food circle... |
| 141 | 3 | `static String sickTone(double sick)` | OFF SICK's verdict: red over 12% of the workforce, amber over 6%. |

### what the page remembers between draws (lines 145-222)

| line | len | member | says |
|---:|---:|---|---|
| 173 | 10 | `void forget()` | A new city or a load: nothing has just landed, and nothing of the last city's pages is kept. |
| 185 | 7 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): no household of the last one's is open. |
| 193 | 9 | `void showPopulationInfoMenu()` |  |
| 208 | 5 | `void drawPage(boolean landed)` | The People page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |
| 215 | 1 | `boolean narrow()` | Whether the page is drawn in the panel beside the map, so in its narrow form (UX9): the page's methods ask this too. |

### THE PANEL'S FRAME (UX9, 2026-12-01) (lines 223-347)

| line | len | member | says |
|---:|---:|---|---|
| 234 | 23 | `private void drawPanelPage(boolean landed)` | The page drawn in the panel: PanelPieces' head over its body. |
| 259 | 13 | `private void settle(boolean landed, javafx.scene.Node vitals, Pieces.Waterfall[] grow)` | The page's two moving parts as the month turns: the headcount counts and the bars grow on a month that landed, and a count still running is stopped otherwise. |
| 274 | 40 | `private void drawWidePage(boolean landed)` | The wide page: today's, the frame over the page's own scroller. |
| 319 | 12 | `javafx.scene.layout.FlowPane pageChips(boolean onPeople)` | The two-chip strip in both pages' wide heads: People, then Household money, the open one marked and no arrows (UX9: the way back is the path line's). |

### THE PAGE AS SIX GROUPS (UX20, UX19A's mockup 1) (lines 348-568)

| line | len | member | says |
|---:|---:|---|---|
| 360 | 1 | **type** `record Head(String count, String move, String draw, List<String[]> companions)` | The page's head (UX20): the headcount, the month's move with who came and who left, the sentence of the draw, and four companions as {label, figure, note}. |
| 362 | 23 | `Head head()` |  |
| 391 | 1 | **type** `record Alarm(String kind, int level, String icon, String tone, String figure, String line, String why, Stri...` | One of the town's alarms (UX20): what it is (the kind keeps its nodes), its level (2 red, 1 amber), its icon and tone, the figure, its words, what lies behind it, and the door that mends it ("schools", "build", "death... |
| 398 | 81 | `List<Alarm> alarms()` | The alarms the model's figures raise, the worst first: red before amber, and within a level in the order of harm - the dead unburied, an outbreak, the idle, the unhoused, the hungry, the doubled-up homes, the orphans,... |
| 481 | 5 | `String idleWhy(long unfilled)` | Eligible workers and posts at the lowest rung, plus total vacancies when the alarm leads with unemployment. |
| 487 | 6 | `static String idleWhy(Rung none, long unfilled)` |  |
| 495 | 5 | `List<String> wantedBands()` | The bands above no diploma whose open posts outnumber everyone queueing for them: the posts that stand empty for want of the diploma, college or university. |
| 502 | 5 | `String wantsWords()` | "a diploma or college": the bands wantedBands() names, as the posts want them. |
| 509 | 5 | `static String andList(String dotted)` | "2 babies · 2 teens" as a sentence's list: "2 babies and 2 teens". |
| 516 | 3 | `static String shortCause(String name)` | A cause of death or of leaving, short enough for a tile's note: the parts of its words that say who. |
| 521 | 7 | `static String causes(List<Slice> parts, String none)` | The three largest causes a month's slices name, of those of anybody, as a tile's note (the tip has them all); `none` where there are none. |
| 530 | 5 | `static String partsTip(String head, List<Slice> parts)` | What hovering a month's tile says: each part with its figure, one under another. |
| 537 | 10 | `static String bandIcon(AgeBand b)` | A band's icon on the pyramid's rows (UX20). |
| 549 | 7 | `static String shapeIcon(Piece p)` | A household shape's icon on the households' chips (UX20), from who is in it: a baby, a child, the retired, one adult, or a home of grown people. |

### the page's drawing (lines 569-945)

| line | len | member | says |
|---:|---:|---|---|
| 572 | 32 | `VBox headCard()` | The head (UX20): LIVING HERE's count and the month's move over the draw's sentence, and the four companions beside them. |
| 606 | 11 | `private VBox companion(String[] c)` | One of the head's companions: its small caps name, its figure and its note. |
| 619 | 13 | `List<javafx.scene.Node> alarmRows()` | The town's worst three alarms, each a row with the way to mend it, or the one line when nothing is wrong. |
| 634 | 14 | `private javafx.scene.Node alarmDoor(Alarm a)` | The way out of an alarm: a door to the page that mends it, or the page's one build button, which is the homes' as it stands today. |
| 650 | 6 | `private VBox group(String icon, String title, String hint, javafx.scene.Node right, javafx.scene.Node...body)` | A group (UX20): its head with its icon, then what it holds, on one card. |
| 658 | 7 | `VBox whoGroup()` | WHO LIVES HERE: the six bands as rows, each with its icon, a bar against the adults, the count and the share. |
| 666 | 27 | `private HBox bandRow(AgeBand b, PopulationCohorts cohorts, double adults)` |  |
| 695 | 32 | `VBox monthGroup()` | THIS MONTH (or the last twelve): born, died, moved in, moved out and the net as five tiles, with why in chips; the month and year switch is the head's. |
| 729 | 19 | `List<PanelPieces.Tile> monthTiles(Month m)` | The month's five tiles: the figures are the month's (month(year)), the notes say what made them up, and a click on who came or left opens who they were. |
| 750 | 17 | `VBox whyGroup()` | WHY THEY COME: work, room and the draw as three rows, the bars on one scale against the town's head count, then the verdict and how much of the draw finds a home. |
| 769 | 19 | `private HBox whyRow(String icon, String name, String sub, double amount, double scale, String colour, Tick tick, String figure,...` | One row of the draw: its icon, name and what it is made of, a bar on the draw's scale, and the figure with the pulls that scale it. |
| 790 | 46 | `VBox homesGroup()` | HOMES AND HOUSEHOLDS: four tiles, the households as one bar by shape with the largest named, and "light the homes on the map". |
| 838 | 5 | `private static HBox iconDoor(String icon, String words, Runnable go)` | A door with the icon of what it opens before it (UX20: a pictogram wherever a page or a lens is named), at the label's size. |
| 845 | 4 | `private void lightHomes()` | "Light the homes on the map": the map's lit set is every building the homes' count counts (those with a housing recipe), and its legend leads back to this page. |
| 851 | 49 | `VBox workGroup()` | WORK: five tiles, the ladder by diploma with its posts open, queue, chance and pay, the licensed professions' posts as chips, and the minimum wage. |
| 902 | 20 | `VBox outsideGroup()` | OUTSIDE THE FAMILIES: five tiles, a click on one opens who they are, and the EI line with the way to its dial. |
| 924 | 15 | `HBox careLine()` | The care as one line (UX20): the four rings' figures as Services says them, and the door to Services › Health, where the four cards are. |
| 941 | 4 | `private VBox today(String name, String caption, java.util.function.Supplier<javafx.scene.Node> card)` | A fold of Wide's holding one of the page's old cards, made only while it is open: nothing the page said before is lost. |

### THE WORDS. Everything the page says, worked out without a node, each (lines 946-1067)

| line | len | member | says |
|---:|---:|---|---|
| 952 | 1 | **type** `record Cell(String label, String value, String note, String tone, String where)` | One of the vitals: what it reads, its note, its verdict and where its door goes. |
| 955 | 37 | `Cell[] peopleCells()` | The seven vitals: living here, out of work, the homes, off sick, going short, orphans, no home. |
| 994 | 5 | `double[] unhousedByBand()` | The people with no door, by age: the children and others the families left (FamilyModel) and the adults who lost their home (Unemployment). |
| 1001 | 4 | `ShortRow orphansRow()` | The orphans' row of Household money's "who goes short": what they ate at the last sale and whether a voucher feeds them; null with no orphan counted. |
| 1010 | 8 | `String orphansWords(ShortRow fed)` | What is true of the orphans in the model, in full: nobody's wage feeds them, food assistance (when the dial is on) does, and they get sick and die as often as the unhoused (Unemployment's two constants). |
| 1020 | 6 | `String unhousedWords()` | What is true of the people with no home: they get sick and die faster (Unemployment's two constants). |
| 1028 | 9 | `static String outOfWorkNote(double jobless, double unemployed, long unfilled)` | OUT OF WORK's note: the count, and the verdict the old page printed under it. |
| 1042 | 10 | `String goingShortNote()` | GOING SHORT's note, short enough for its cell (UX9): the money half when there is one, else what the shops handed over. |
| 1054 | 1 | `String goingShortWords()` | GOING SHORT's whole, which of the two hungers it is and who was not measured: Pieces' note, for the tooltip. |
| 1057 | 3 | `static String goingShortToneOf(HouseholdBalance bal)` | GOING SHORT's colour: no reading (HouseholdBalance.isHungerMeasured()) is no verdict. |
| 1062 | 5 | `static String shareWords(double share)` | A share in words, "under 1%" when it rounds to nothing but is not nothing. |

### homes (lines 1068-1139)

| line | len | member | says |
|---:|---:|---|---|
| 1080 | 33 | **type** `record Homes(double built, double needed, double spare, double onSite, double shares, double doubled, boole...` | The homes, in one verdict (0.7.27). |
| 1082 | 4 | `String word()` _(in PeopleScreen.Homes)_ |  |
| 1087 | 8 | `String line()` _(in PeopleScreen.Homes)_ |  |
| 1096 | 6 | `String whole()` _(in PeopleScreen.Homes)_ |  |
| 1104 | 5 | `String cellNote()` _(in PeopleScreen.Homes)_ | SPARE HOMES' note: the old cell's words. |
| 1111 | 1 | `boolean isShort()` _(in PeopleScreen.Homes)_ | Fewer doors than households by a whole one or more: the gauge's last segment, the verdict's colour unless everybody is housed (by sharing). |
| 1115 | 1 | `static boolean isOne(double n)` | Whether a count of households reads "1": the one that takes the singular (UX9: "1 flatshares" was said). |
| 1118 | 1 | `static String flatshares(double n)` | "1 flatshare", "5 flatshares". |
| 1121 | 1 | `static String households(double n)` | "1 household", "5 households". |
| 1123 | 16 | `Homes homes()` |  |

### the month (lines 1140-1277)

| line | len | member | says |
|---:|---:|---|---|
| 1150 | 4 | **type** `record Month(boolean year, boolean available, double start, double end, double born, double died, double in...` | The month's flows, or the year's (yearView): where the headcount started, the four flows with what made up the dead and the leavers, and where it ended. |
| 1152 | 1 | `double net()` _(in PeopleScreen.Month)_ |  |
| 1155 | 49 | `Month month(boolean year)` |  |
| 1206 | 5 | `static void unsplit(List<Slice> parts, double total)` | Whatever of a total its parts do not account for, as a grey part of its own: an older save's month. |
| 1217 | 3 | `boolean drawStruck()` | Whether Migration struck (or the save carried) this month's draw: a city with people draws somebody. |
| 1221 | 1 | `private static double finite(double v)` |  |
| 1244 | 16 | `List<String[]> monthEvents()` | The month's events, as chips in the card's head: each a state of the model, nothing random. |
| 1262 | 15 | `String milestone()` | "100,000 people in March 2031": the last of 1k, 10k, 100k and 1M the history's population crossed in the last twelve months, or null. |

### why they come (lines 1278-1375)

| line | len | member | says |
|---:|---:|---|---|
| 1288 | 3 | **type** `record Bridge(double jobs, double perJob, double jobDraw, double jobsPull, double homesFor, double homeDraw...` | The draw as Migration struck it: the jobs' half and its pull (the rent's and the crime's, never above 1), the homes' half and its pulls (senior care, the rent, the crime), the target, and the city against it, with the... |
| 1292 | 58 | `Bridge bridge()` |  |
| 1352 | 6 | `static String firstSentence(String text)` | A paragraph's first sentence: what a card shows, the rest behind its (i). |
| 1360 | 6 | `static String noArrivals(double living, double potential, double crowding)` | Conditions on a month without arrivals. |
| 1368 | 4 | `static String roomWords(double draws, double living)` | The gap between residents and population potential. |
| 1374 | 1 | `static String times(double x)` | A multiplier: "×1.01". |

### outside the families (lines 1376-1468)

| line | len | member | says |
|---:|---:|---|---|
| 1379 | 1 | **type** `record Tile(String name, String icon, double count, String split, String tone, String series, String where)` | One of the five tiles: its name, icon, count, its split, the history series its sparkline draws, and its door. |
| 1381 | 26 | `List<Tile> outsideTiles()` |  |
| 1409 | 10 | `static String byBand(double[] perBand)` | "21 babies · 1 child · 27 teens": who, by age, where there is anybody; "nobody" where there is not. |
| 1421 | 10 | `static String oneOf(AgeBand b)` | One of a band: "baby", "child", "teen". |
| 1433 | 5 | **type** `record Pool(List<Slice> in, List<Slice> out, double droppedOffEi, double paid, double premiums, double perC...` | The pool's month: in, out, and the EI line under it. |
| 1435 | 1 | `double inTotal()` _(in PeopleScreen.Pool)_ |  |
| 1436 | 1 | `double outTotal()` _(in PeopleScreen.Pool)_ |  |
| 1439 | 29 | `Pool pool()` |  |

### work (lines 1469-1535)

| line | len | member | says |
|---:|---:|---|---|
| 1472 | 1 | **type** `record Rung(WageBand band, double open, double queue, double chance, double premium, double reach)` | One rung of the skill ladder: the posts this band can be put into, everyone queueing for them, the chance, the pay and how far it reaches. |
| 1474 | 16 | `List<Rung> ladder()` |  |
| 1492 | 3 | `static String payTone(double premium)` | The pay chip's verdict: red over 1.05x, the city paying over the odds to staff a band (as the ladder's rows were). |
| 1497 | 22 | `String[] labourWords()` | The labour line: surplus, shortage or balance, in the old page's words. |
| 1521 | 14 | `static String pulledWords(List<Rung> rungs)` | The wage component of recruitment, before job availability and the limits on arrivals. |

### THE DRAWING (lines 1536-1625)

| line | len | member | says |
|---:|---:|---|---|
| 1541 | 6 | `static VBox card(double gap)` | A card on the Build card ground: RAISED, radius 8, a 1 px EDGE. |
| 1553 | 13 | `static HBox cardHead(String title, String info, javafx.scene.Node...right)` | A card's own small heading, in the section heads' grey, and whatever sits at its right. |
| 1568 | 7 | `static Label words(String text, int size, String colour)` | Words that wrap, at a size, in a colour. |
| 1577 | 6 | `static Label figure(String text, int size, String colour)` | A figure, in the mono face, at a size, in a colour. |
| 1588 | 13 | `VBox details(String name, String caption, javafx.scene.Node...inside)` | "details ▸": a fold the player opens, remembered by `name` while the game runs - every table on the page is behind one. |
| 1603 | 1 | `javafx.scene.control.ScrollPane scroller()` | The scroller the page is in: the panel's body, or the menu's. |
| 1606 | 5 | `void scrollTo(javafx.scene.Node target)` | The page brought to a card: its scroller() set so the card sits near the top. |
| 1613 | 5 | `void toServices(String area, String page)` | Services on one of its pages: an area and a page of it, as its strips name them. |
| 1620 | 5 | `void toBooks(String cellKey)` | Household money with a cell open: its key as openCell keeps it. |

### the vitals (lines 1626-1690)

| line | len | member | says |
|---:|---:|---|---|
| 1629 | 13 | `VBox vitals()` | The seven cells, each a door: the waterfall, the Work card, the Homes card, Services, Household money, the orphans' books, the unhoused's. |
| 1644 | 11 | `private Runnable[] vitalDoors()` | Where each of peopleCells()' doors goes, in their order. |
| 1661 | 15 | `void countUp(javafx.scene.Node vitals)` | LIVING HERE counts from last month's headcount to this one's (the history's population a month back to the model's now) over COUNT_MILLIS - only on a month that landed while the page was watched. |
| 1678 | 12 | `static Label headcount(javafx.scene.Node vitals)` | LIVING HERE's figure in the head as drawn (UX20), or in the vitals (the wide bar's, or the panel's figures), or null. |

### the pyramid (lines 1691-1830)

| line | len | member | says |
|---:|---:|---|---|
| 1701 | 4 | `static String bandColour(AgeBand b)` | A band's colour: who it is, not how it is doing - the dependants the light teal, the working age the teal, the retired the dark (0.7.27; the working bands were GOOD green before, a verdict on nothing). |
| 1707 | 3 | `static String ages(AgeBand b)` | The ages a band holds, as its caption: "18–69", "85–120". |
| 1717 | 71 | `VBox pyramidCard()` | WHO LIVES HERE: the six bands mirrored about an axis, widest at the top's scale, each with the shape a settled city would have as a 1 px outline behind it (PopulationCohorts.equilibriumShare()) - the city's 68% adults... |
| 1790 | 40 | **type** `static final class Mirror extends javafx.scene.layout.Pane` | One band of the pyramid: a bar centred on the axis, `share` of the widest's scale, and the settled share's outline. |
| 1795 | 11 | `Mirror()` _(in PeopleScreen.Mirror)_ | Its three bars, made once in its life (Kept: a kept Mirror is told each month's figures by set()). |
| 1808 | 8 | `void set(double share, double settled, double widest, String colour)` _(in PeopleScreen.Mirror)_ | This band's share, the settled city's, the widest band's, and its colour: laid out again only when one moved. |
| 1817 | 12 | `protected void layoutChildren()` _(in PeopleScreen.Mirror)_ |  |

### the month (lines 1831-2025)

| line | len | member | says |
|---:|---:|---|---|
| 1834 | 3 | `static String signedPeople(double v)` | The people a waterfall column moves, signed: "+142", "−293", "under 1". |
| 1844 | 84 | `VBox monthCard(Pieces.Waterfall[] grow)` | THIS MONTH: the headcount at the start and the end over the columns, and the waterfall - born, died (stacked by cause), moved in, moved out (stacked by why), and the net. |
| 1934 | 5 | `String notStruck()` | What the bridge and the month's popovers say before the month's draw has been struck: a city that has not run its first month, or one saved before 0.7.27 kept the month, read before its first month here. |
| 1941 | 5 | `static List<Slice> negated(List<Slice> parts)` | The same parts taken away: a waterfall's step down is negative, and so are its parts. |
| 1948 | 14 | `VBox skillBar(double[] mix)` | A skill mix as a bar, in whole people, with its table under it. |
| 1964 | 33 | `void arrivalsPopover(javafx.scene.Node anchor)` | Moved in's popover: who arrived by skill, which of them hold a licence, and why. |
| 1999 | 7 | `static String arrivalNote(double[] mix)` | The mix includes licensed arrivals in the university band. |
| 2008 | 17 | `void departuresPopover(javafx.scene.Node anchor)` | Moved out's popover: who left by skill, and why the educated go first. |

### why they come (lines 2026-2179)

| line | len | member | says |
|---:|---:|---|---|
| 2034 | 17 | `VBox bridgeBox(String caption, String value, String under, String tone, Runnable go, String tip)` | One box of the bridge: a caption over a figure, and what a click on it does. |
| 2053 | 6 | `static Label op(String glyph)` | An operator between the bridge's boxes. |
| 2069 | 6 | `private static String jobsTip(Bridge b)` | The jobs' box's tip: what a post supports, and the door to the Work card. |
| 2080 | 5 | `private static String drawsTip()` | The draw's tip: the month's target, which arrivals chase. |
| 2087 | 1 | `private static String pullsTip(Bridge b)` | The three pulls on the homes' draw together: the tip of the senior, rent and crime chips. |
| 2090 | 8 | `static HBox housingRow(double crowding)` | Migration applies this factor to prospective arrivals, before the limit on placements. |
| 2100 | 18 | `private VBox whyBox(Bridge b, double wide)` | The draw's verdict as a chip with its reason and the (i), and under it the trades that are shrinking; `wide` is the room the reason has. |
| 2120 | 8 | `private VBox bridgeNotStruck()` | The card before the month's first draw: one sentence of why there is nothing yet. |
| 2129 | 50 | `VBox bridgeCard()` |  |

### homes (lines 2180-2230)

| line | len | member | says |
|---:|---:|---|---|
| 2183 | 47 | `VBox homesCard()` | HOMES: households wanting a door against the doors, what is on site, one verdict and one line. |

### households (lines 2231-2833)

| line | len | member | says |
|---:|---:|---|---|
| 2234 | 20 | `static String shortShape(FamilyStructure s)` | A household shape's tile words: short, the full name in its tooltip (0.7.27; the members are drawn). |
| 2262 | 9 | `static HBox members(int[] byBand)` | A household's members, drawn: an adult a full dot, a teen and a child smaller, a baby smaller still, a senior or an elder half filled - in the teal's steps, so "Large family" reads as two adults and four children and ... |
| 2273 | 27 | `static javafx.scene.Node member(AgeBand b)` | One member's glyph. |
| 2302 | 5 | `static int[] membersOf(FamilyStructure s)` | The members of a shape, as members() counts them. |
| 2309 | 5 | `static int[] one(AgeBand b)` | One adult, for the outside strip's tiles: a household of one. |
| 2316 | 1 | **type** `record Piece(String name, String full, double count, int[] members, double[] tiers, String cellKey)` | One tile of the mosaic: its members, its words, how many, its tier mix (families only) and where a click opens. |
| 2319 | 64 | `List<List<Piece>> mosaic()` | The mosaic's three strips: the retired, the families, and the people outside them. |
| 2397 | 27 | `VBox householdsCard()` | HOUSEHOLDS: the mosaic (the panel: a row to a shape), the totals, the (i) and the matrix behind details. |
| 2426 | 18 | `private VBox stripRows(List<List<Piece>> strips)` | The wide mosaic: a strip to a line, its tiles as long as their households. |
| 2446 | 5 | `private static double count(List<Piece> strip)` | The households a strip holds. |
| 2460 | 21 | `private VBox shapeRows(List<List<Piece>> strips)` | The panel's households (UX9): a line to a strip with its count, and under it a row to a shape, two across and the biggest first: its members drawn, its short name whole, its count, and under a family its tier ramp. |
| 2486 | 25 | `private VBox shapeRow(Piece p)` | One shape of household as a row of the panel: its members, its short name, its count, and its tier ramp under a family. |
| 2513 | 19 | **type** `static final class Dots extends HBox` | A household's members, drawn in a row of a width of its own: a picture of the game's own, told who by set(). |
| 2517 | 7 | `Dots()` _(in PeopleScreen.Dots)_ | Its width is made once in its life. |
| 2526 | 5 | `void set(int[] byBand)` _(in PeopleScreen.Dots)_ | Draws these members, only where they are not the ones drawn. |
| 2534 | 11 | `static String tileTip(Piece p)` | What hovering a shape's tile or row says: its full name, its households, its tiers, and where a click goes. |
| 2547 | 13 | `static HBox rampKey()` | The key to the ramp under a family's tile or row: a sample of the six steps and what they are. |
| 2571 | 262 | **type** `static final class Strip extends javafx.scene.layout.Pane` | One strip of the mosaic, laid out at whatever width the card gives it. |
| 2590 | 14 | `Strip()` _(in PeopleScreen.Strip)_ | The "+n more" tile and the strip's size, made once in its life (Kept: a kept Strip is told each month's households by set()). |
| 2611 | 38 | `void set(List<Piece> pieces, double total, double widest, boolean families, PeopleScreen screen)` _(in PeopleScreen.Strip)_ | This strip's households: the tiles of the last draw kept, and filled again, for every shape of household still here (a tile is its shape's: same name, members and tier ramp, wherever the sort now puts it); one for a s... |
| 2651 | 5 | `private static String shapeOf(Piece p, boolean families)` _(in PeopleScreen.Strip)_ | What a tile's nodes are made of: its members, its words, and under a family its tier ramp. |
| 2660 | 68 | `protected void layoutChildren()` _(in PeopleScreen.Strip)_ |  |
| 2734 | 46 | **type** `private static final class TileNodes` _(in PeopleScreen.Strip)_ | One tile's nodes: the members drawn, the short name, the count, and under a family the tier ramp. |
| 2742 | 16 | `TileNodes(Piece p, boolean families, String shape)` _(in PeopleScreen.Strip.TileNodes)_ |  |
| 2760 | 19 | `void fill(Piece p, PeopleScreen screen)` _(in PeopleScreen.Strip.TileNodes)_ | The piece's words, its click and its tooltip set again. |
| 2782 | 4 | `static String hex(javafx.scene.paint.Color c)` _(in PeopleScreen.Strip)_ | A colour as the style sheets write it: "#93e2da". |
| 2788 | 24 | `static HBox ramp(double[] tiers, boolean inDraw)` _(in PeopleScreen.Strip)_ | A family's tiers along its foot: six segments as wide as their households, unskilled light to elite dark. |
| 2814 | 7 | `static String rampShape(double[] tiers)` _(in PeopleScreen.Strip)_ | Which of a ramp's segments exist: the tiers with households, as a mask. |
| 2823 | 9 | `static void fillRamp(HBox r, double[] tiers)` _(in PeopleScreen.Strip)_ | A ramp's segments as wide as their households: the shape stands (rampShape), the widths move. |

### outside the families (lines 2834-3060)

| line | len | member | says |
|---:|---:|---|---|
| 2847 | 33 | `List<javafx.scene.Node> outsideRow()` | The five tiles (the panel: five rows in one card), the pool's month and EI, and the table by age behind details (Wide's, in the panel). |
| 2882 | 16 | `VBox outsideTile(Tile t)` | One tile: its icon, name, count, split, and a sparkline of the last ten years. |
| 2900 | 5 | `String outsideTip(Tile t)` | What hovering an outside tile or row says: its count, its split, the line, where a click goes, and what is true of the orphans and the unhoused. |
| 2910 | 24 | `VBox outsideLine(Tile t, boolean last)` | One outside tile as a row of the panel (UX9): its icon, its name with the count, the split in words under them, and the last ten years' line at the right; a hairline under it but the last. |
| 2936 | 26 | `void openOutside(String name)` | Where an outside tile's click goes: Services for the students and the prisons, the books for the rest. |
| 2964 | 44 | `javafx.scene.Node spark(double[] series, int months, double tall)` | A sparkline of the last `months` of a history series, in the people teal; a dash with no history. |
| 3010 | 33 | `VBox poolCard()` | The pool's month, in against out, and EI: what it paid against what the premiums raised. |
| 3045 | 15 | `VBox poolBar(String caption, List<Slice> parts, double scale)` | One of the pool's two bars, on the two's common scale, with its parts named under it. |

### work (lines 3061-3336)

| line | len | member | says |
|---:|---:|---|---|
| 3067 | 110 | `VBox workCard()` | WORK: its five figures, the labour line, the ladder drawn, the professions, three tables behind details (the panel: the figures as the page's row, each rung two lines, and one line for the three tables, which are Wide... |
| 3182 | 4 | `private List<javafx.scene.Node> ladderKey()` | The ladder's key: what the filled bar is, and what the outlined one, in label size. |
| 3193 | 19 | `static String wantedNote(WantedPosts wanted)` | The posts the wages are priced on beyond the open ones (LD1): what the city's businesses wanted and the staffing gate would not let them open for want of these workers (WantedPosts), as a sentence to follow the minimu... |
| 3221 | 3 | `static String capitalised(String s)` | "Doctors" from "doctors". |
| 3225 | 4 | `static VBox mini(String caption, String value, String tone)` | A small figure under a caption, for the Work card's strip. |
| 3230 | 3 | `static String eligibleWorkers(double count)` |  |
| 3235 | 3 | `static String rungFigures(Rung r)` | Staffable posts and eligible workers both include people already employed. |
| 3240 | 1 | `static String chanceChip(Rung r)` | A rung's chance chip's words. |
| 3243 | 1 | `static String payChip(Rung r)` | A rung's pay chip's words. |
| 3246 | 5 | `List<String> poolSmallWords()` | The pool's small lines as they start, for the bench to read their type: the two bars' words, the end of EI, the cover. |
| 3253 | 11 | `private HBox rungChips(Rung r, String pulled)` | A rung's chips, chance, pay and reach, and the (i) after them: label size on both forms. |
| 3266 | 15 | `HBox rung(Rung r, double scale, String pulled)` | One rung: its name, the queue as an outline with the open posts filled over it, the figures, the chips. |
| 3283 | 14 | `VBox rungLines(Rung r, double scale, String pulled)` | One rung in the panel (UX9): its name, its figures and its chips with the (i) on a line, and the bar under it at the card's width. |
| 3299 | 37 | **type** `static final class Pair extends javafx.scene.layout.Pane` | The queue as a tinted outline and the open posts filled over it, on one scale. |
| 3304 | 11 | `Pair()` _(in PeopleScreen.Pair)_ | Its three bars, made once in its life (Kept: a kept Pair is told each month's figures by set()). |
| 3317 | 7 | `void set(double open, double queue, double scale)` _(in PeopleScreen.Pair)_ | The posts open, the queue for them, and the scale they share: laid out again only when one moved. |
| 3325 | 10 | `protected void layoutChildren()` _(in PeopleScreen.Pair)_ |  |

### THE TABLES BEHIND "details", and the pieces they share with the (lines 3337-3686)

| line | len | member | says |
|---:|---:|---|---|
| 3343 | 18 | `javafx.scene.layout.GridPane mixTable(double[] mix, double total)` | Who arrived, or who left, by the skill they hold. |
| 3364 | 40 | `javafx.scene.layout.GridPane outsideTable(Unemployment u, FamilyModel families, double[] noDoor)` | Everybody outside the families, by age. |
| 3413 | 81 | `javafx.scene.layout.GridPane shapeMatrix(FamilyModel families)` | Household shape down the side, pay tier across the top. |
| 3500 | 23 | `String oneMarketNote(PopulationManager pm)` | The bands this month's fill joined into one market, in a sentence, or null when none were (0.7.18): workers take the best-paid post they qualify for, so bands paying the same share the shortage. |
| 3525 | 56 | `javafx.scene.layout.GridPane ladderTable(PopulationManager pm, LabourMarket market, double[] studying)` | The skill ladder: what each band has, what it can take, and what it costs. |
| 3583 | 58 | `javafx.scene.layout.GridPane professionTable(PopulationManager pm, LabourMarket market)` | The posts only a licence can fill. |
| 3643 | 32 | `javafx.scene.layout.GridPane jobTable(long[] jobs, long[] vacancies, double[] fillRates, double[] jobWage)` | Every kind of post the city has built, and how well it is staffed. |

### HOUSEHOLD MONEY: CAN THE PEOPLE OF THIS CITY AFFORD TO LIVE IN IT? (lines 3687-3965)

| line | len | member | says |
|---:|---:|---|---|
| 3754 | 3 | `static String householdUnits()` | The page's (i): what its money is counted in. |
| 3766 | 28 | `Cell[] moneyCells()` | The five money vitals: what they keep, what rent takes, who goes short, the income behind it, and how many kinds of working household end the month short. |
| 3796 | 3 | `private Runnable moneyDoor(Cell c)` | The door a money vital opens, or null: GOING SHORT's is the shops that feed them. |
| 3808 | 2 | **type** `record Verdict(String tone, String word, String words, String whole, int kinds, int shortKinds, List<Kind> ...` | The verdict over the grid (0.7.27), counting every row drawn: the working households' cells by what their month leaves; the rows below the rule - the retired, the out of work, the students, the orphans, the prison, th... |
| 3812 | 4 | **type** `record Kind(String label, double people, double households, String key)` | A kind of household below the rule that goes hungry or lives on savings: the ledger's label, its people and its households, and the key its cell opens under. |
| 3814 | 1 | `String words()` _(in PeopleScreen.Kind)_ | The kind and its count, as the fold of "who they are" lists it. |
| 3817 | 44 | `Verdict verdict()` |  |
| 3872 | 4 | `static boolean hungry(Household own)` | Going hungry, for a row below the rule: the baskets it asked for at the price were fewer than it needs - the money half of the hunger, as getHungryAtFullShelves() counts it, but for the meals eaten out, which that fig... |
| 3878 | 3 | `double rowLeft(Household own)` | The same estimate as the cell's books, against a full basket outside the families. |
| 3883 | 21 | `List<Household> belowTheRule(HouseholdBalance bal, FamilyModel families)` | The rows below the rule, in the grid's order: the retired, then everybody outside the families. |
| 3906 | 5 | `static String gridKey(Household c)` | A family's stage key (the young append ":YOUNG"), or "OUT:" and the ledger's key for the rest. |
| 3919 | 40 | `List<Pieces.Step> cityMonth()` | The city's month, as the waterfall's steps, in dollars: the wages, what comes off them and what is added, take-home, what it is spent on - the bank's account fees a step of their own (0.7.27; the statement left them o... |
| 3961 | 4 | `static String signedMoney(double dollars)` | Money on the waterfall, signed and compact: "−$36.8M". |

### HOUSEHOLD MONEY, DRAWN (lines 3966-4288)

| line | len | member | says |
|---:|---:|---|---|
| 3991 | 6 | `void showHouseholdMenu()` | The residents' own books - the last participant in this economy that did not have any. |
| 4003 | 5 | `void drawHousehold()` | The Household money page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the moneyPool, and what KeptBench runs kept and built new for KeptCheck. |
| 4010 | 21 | `String commonCell(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | The key of the most numerous kind of working household (or, with no family, of the most numerous row below the rule); empty for none. |
| 4123 | 4 | **type** `record BookRow(Kind kind, String label, String brief, String figure, String tone, double dollars)` | One line of the money blocks as the model has it, written once and drawn twice (HHS1): by the old blocks, call for call, and by the docked books with the brief name. |
| 4125 | 1 | **type** `enum Kind` _(in PeopleScreen.BookRow)_ | What a row is: a block's head, a line, the total a block adds up to, or a note under the lines. |
| 4132 | 69 | `private void drawWideHousehold()` | The page in Wide: the head with its chips and the money head, the matrix beside the books of a household, then the lower half. |
| 4203 | 8 | `VBox debtCard()` | HC2: the current month or latest annual survey, by tier, stage and counting unit. |
| 4226 | 48 | `VBox moneyHead()` | The page's head (UX20, mockup 11): the share going short as the hero with its note, the verdict's one sentence under it, and beside the hero four companions - the kinds in the red, the retired's pension, what they kee... |
| 4276 | 12 | `private VBox moneyCompanion(Cell c)` | One of the head's companions: its small caps name, its figure in its own tone and its note; the cell's words in its tooltip. |

### THE PANEL'S FORM OF THE PAGE (UX9, 2026-12-01) (lines 4289-4683)

| line | len | member | says |
|---:|---:|---|---|
| 4304 | 54 | `private void drawPanelHousehold()` | The page in the panel (UX20): the head, one line saying where the open household's books stand (docked beside the panel, HHS1), the matrix as the body - the families in their two bands, the retired, those outside the ... |
| 4369 | 16 | `private void dockOpen(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | Docks the open household's books at the width the stage gives them, and asks the dock to call again when the stage changes size (REV-HHS1-c 4: the width was the stage's at a draw alone, so a window resized while pause... |
| 4387 | 4 | `private void redock()` | The open books docked again at the stage's new size (PageDock's resized): their width and their flow's height follow it, the month unchanged. |
| 4404 | 21 | `VBox panelShortRows(List<ShortRow> rows)` | WHO GOES SHORT's rows in the panel: each kind of household's name and its voucher on one line, a bar of the baskets it got under it with the words for them at its end; every row, as Wide has them. |
| 4427 | 10 | `private VBox shortBar(ShortRow r, double scale)` | One kind's row with its bar: name and voucher over the bar and the baskets it got. |
| 4439 | 5 | `private VBox shortLine(ShortRow r)` | One kind's row on a line: the name, the baskets it got, and its voucher. |
| 4445 | 8 | `private Label shortName(ShortRow r)` |  |
| 4454 | 5 | `private Label shortGot(ShortRow r)` |  |
| 4460 | 7 | `private Label shortChip(ShortRow r)` |  |
| 4468 | 5 | `private static VBox shortRow(javafx.scene.Node...lines)` |  |
| 4475 | 5 | `private VBox panelDebt()` | HOUSEHOLD DEBT in the panel: the filters, the three figures and the month's line; its table by kind is Open wide. |
| 4482 | 4 | `javafx.scene.Node booksAt(double width)` | The open cell's books as dockBooks() draws them at `width`, inside the caller's draw (PanelBench's test of the dock's least width, REV-HHS1 7); null with none open. |
| 4495 | 109 | `private javafx.scene.Node dockBooks(String key, HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families, double width)` | The open household's books as one card docked beside the panel (HHS1; Jerus 2026-12-13: "a big sidebar such that all the info is in one frame without having to scroll"), `width` wide, for a family, the retired, a kind... |
| 4610 | 44 | `private HBox dockHead(String title, String who, String[] icons, String gap, double inner)` | The docked books' head: the pictograms, the title over the who-line, and the × that closes them, with the switch of the month's flow and statement on the title's line before the × (REV-HHS1-c 2); and `gap`, where ther... |
| 4656 | 27 | `private HBox dockTiles(String[] captions, double[] thousands, String[] tones, double inner)` | Four figures in a row of equal tiles: a caption over the figure, the figure in the model's dollars at the headings' size. |

### THE MONTH (HHS2). A family's estimate and the three short cards. Every number keeps the complete ledger. (lines 4684-5337)

| line | len | member | says |
|---:|---:|---|---|
| 4690 | 13 | `private void addMonth(VBox into, String key, HouseholdBalance bal, Household ledger, PayTier tier, HouseholdAccounts.Statement ...` | Draw the same month in Wide and beside the panel, including a retired household at its former tier. |
| 4704 | 5 | `static String shoppingEstimate(boolean detail, HouseholdAccounts.Basis basis)` |  |
| 4711 | 12 | `private VBox monthCard(String title, double width)` | A column can stack a long label above its value just as it does on Every number. |
| 4724 | 3 | `private void cardLine(VBox box, String label, String value, String tone, double width)` |  |
| 4728 | 35 | `private HBox monthCards(HouseholdBalance bal, Household c, double worth, double inner)` |  |
| 4765 | 4 | `private javafx.scene.Node dockFlow(Sankey flow, String key, PayTier tier, double inner)` | The month's flow at the docked books' width and DOCK_FLOW_TALL; a household with nothing in or out says so, no drawing. |
| 4775 | 17 | `private VBox dockStatement(HouseholdAccounts hh, Household ledger, PayTier tier, HouseholdAccounts.Statement s, int tierRow, do...` | The statement in two columns side by side, split at the take-home: what comes in and comes off it on the left, the flow's bar and its key under the take-home (a family's), what the month costs and what is left on the ... |
| 4798 | 8 | `private static void tight(VBox side)` | A docked statement's half at the columns' pitch (REV-HHS1 delta 2's 3): Wide's lines keep 3 px above and below and its heads 12 px over them, which at seven fee parts made an ordinary family's statement taller than th... |
| 4822 | 68 | `private VBox dockColumns(String key, List<BookRow> month, List<BookRow> position, List<BookRow> ratio, List<DockBlock> more, do...` | The three columns of the ledger's books: this month's basket, what they have and owe, where the money goes; then the blocks of `more` (a student loan, the holdings in paper and abroad), the tallest first, each under w... |
| 4896 | 1 | **type** `private record DockBlock(String key, String head, String icon, List<BookRow> rows)` | A block of the docked books' columns: its scope's key, its head, the head's pictogram, its rows. |
| 4899 | 3 | `private static boolean shows(List<BookRow> rows)` | Whether rows have a line with something in it (a block of only lines of nothing is not drawn). |
| 4909 | 16 | `static double tallOf(String head, List<BookRow> rows, double wide)` | How tall a docked column of these rows stands, in px, before it is drawn (dockColumn()'s parts, measured as dockRow() and dockNote() measure their words): a line for each of the head's lines at the column's width (WIN... |
| 4927 | 3 | `private static double tallOf(DockBlock block, double wide)` | How tall a block of the docked columns stands (tallOf() of its head and rows). |
| 4932 | 7 | `private static int headLines(String head, double wide)` | How many lines a docked column's head takes, wrapped beside its pictogram as dockColumn() draws it. |
| 4941 | 5 | `private static double lineTall()` | The height of a line of the docked books' words at their size. |
| 4948 | 7 | `private static String dockFigure(BookRow r)` | A docked row's figure as it is drawn: a share's basis cut, the column names it once at its head (REV-HHS1 5). |
| 4957 | 6 | `private static boolean stacks(BookRow r, double wide)` | Whether a docked row's figure goes under its name: where the two side by side would not keep DOCK_ROW_SLACK of the column free. |
| 4968 | 8 | `static boolean inColumn(String text, double wide)` | Keep a short note in its column. |
| 4984 | 32 | `private VBox dockColumn(String head, String icon, List<BookRow> rows, double wide)` | One column: its head with a pictogram, a row for each line with something in it, and a note that fits it (inColumn()) under the lines it speaks of, wrapped at the column. |
| 5018 | 3 | `private static boolean isNothing(BookRow r)` | Whether a line's figure is nothing, which the page would write "$0" (a share or a rate has no money to ask): it is named in the line of nothing, not drawn. |
| 5028 | 30 | `private VBox dockRow(BookRow r, double wide)` | One line of a column `wide` px across: its brief name at the left, its figure at the right, on one line where the two fit; where they do not (a narrow window's column, a figure with its face), the name over the figure... |
| 5060 | 8 | `private Label dockNote(String text, double wide)` | A sentence of the docked books, muted, label size, wrapped at `wide`: the notes and the lines of nothing. |
| 5070 | 4 | `private static String yearBasket(Consumption.YearPoint basket)` | The year's basket, in one sentence (both forms). |
| 5076 | 1 | **type** `record ShortRow(int row, String name, double got, String gotWords, String chip)` | One kind of household's groceries at the last sale, worked out without drawing it (pure: the probe reads them). |
| 5079 | 17 | `List<ShortRow> shortRows()` | Every kind of household with anybody in it, the hungriest first: its baskets got per basket needed, and how many hold a food voucher (0.7.45). |
| 5098 | 15 | `VBox goesShortRows()` | ...as ranked bars: a row a kind, its bar the baskets it got per basket needed. |
| 5118 | 5 | `VBox quietBooks()` | With no cell open, the books' place says what goes there. |
| 5130 | 76 | **type** `static final class Books extends javafx.scene.layout.Pane` | The grid and the open cell's books: side by side at BESIDE and wider - the grid at its own width, the books in the rest, held at the top of the view while the grid scrolls past - and the books under the grid below that. |
| 5135 | 1 | `Books()` _(in PeopleScreen.Books)_ | A picture on a kept page (KP7): made empty through Kept.of, and told its two children by set(). |
| 5141 | 5 | `void set(VBox grid, javafx.scene.Node panel)` _(in PeopleScreen.Books)_ | The grid and the books it is told to lay out, put in as its children only where they differ (a layout is asked for then; a month that changes neither the nodes nor which are there lays out as its parts ask). |
| 5147 | 1 | `boolean beside(double w)` _(in PeopleScreen.Books)_ |  |
| 5150 | 3 | `public javafx.geometry.Orientation getContentBias()` _(in PeopleScreen.Books)_ | Its height follows its width: beside or stacked. |
| 5154 | 8 | `protected double computePrefHeight(double width)` _(in PeopleScreen.Books)_ |  |
| 5163 | 1 | `protected double computeMinHeight(double width)` _(in PeopleScreen.Books)_ |  |
| 5165 | 1 | `protected double computePrefWidth(double height)` _(in PeopleScreen.Books)_ |  |
| 5167 | 15 | `protected void layoutChildren()` _(in PeopleScreen.Books)_ |  |
| 5184 | 13 | `private double held(double panelHeight)` _(in PeopleScreen.Books)_ | How far down the books sit so their top stays at the top of the view, within the grid's height. |
| 5199 | 6 | `static javafx.scene.control.ScrollPane scrollerOf(javafx.scene.Node n)` _(in PeopleScreen.Books)_ | The scroll pane this sits in - up through its skin's viewport - or null. |
| 5208 | 11 | `void hookBooks()` | The menu's scroll moves the books with it: one listener, for the window's life, laying the books out again. |
| 5228 | 35 | `void reveal()` | THE GRID AND ITS BOOKS ARE WHAT GETS REVEALED, when they stack: the top of the grid to the top of the view and the panel landing under it, both on screen at once - or, when they do not both fit, the panel's foot, whic... |
| 5265 | 1 | `static boolean nothing(double dollars)` | Under half a founding dollar either way, for the flow's optional rows and signs. |
| 5268 | 4 | `static String lower(String name)` | A line's name for the sentence that names the lines of nothing: its first letter small, unless it opens an acronym ("EI premiums"). |
| 5274 | 3 | `static String nothingWords(List<String> names)` | The statement, chart and estate rows fold small amounts of either sign at the same local cutoff. |
| 5279 | 1 | **type** `record ChartMonth(List<Pieces.Step> drawn, List<String> nothing)` | The city's month as the chart draws it: the steps with something in them, and the names of the steps with nothing, in the chart's order. |
| 5282 | 9 | `ChartMonth chartMonth()` | cityMonth() without its $0 steps (a total is always drawn), which are named in a line under the chart instead. |
| 5293 | 20 | `VBox cityMonthCard(HouseholdAccounts hh)` | THE CITY'S MONTH in Wide: the chart without its $0 steps, what was saved since the founding, the estates and taxes, and the statement behind details. |
| 5315 | 22 | `private List<javafx.scene.Node> panelMonth(HouseholdAccounts hh)` | THE CITY'S MONTH in the panel: the month's net first, then the statement's lines with something in them, the lines of nothing named in one, and the chart behind Open wide. |

### HOUSEHOLD MONEY BY LIFE STAGE (HS3): the month's transfers and taxes. (lines 5338-5516)

| line | len | member | says |
|---:|---:|---|---|
| 5346 | 1 | **type** `record MoneyLine(String label, double amount)` | The model's month, in dollars; every amount comes from its owning ledger. |
| 5348 | 13 | `List<MoneyLine> lifeMoney()` |  |
| 5366 | 19 | `VBox lifeMoneyLines()` | The estates and investment taxes in Wide: the lines with something in them, the lines of nothing named in one. |
| 5387 | 15 | `VBox lifeMoneyPanel()` | ...and in the panel, as the statement's lines are. |
| 5407 | 4 | **type** `record MonthLine(String label, String shortName, double dollars, String tone, boolean total)` | One line of the city's month as the statement says it: its words, the short name the line for what is nothing uses (and a scope's key), its dollars, the tone of its figure (null: plain) and whether it is a total. |
| 5409 | 1 | `boolean nothing()` _(in PeopleScreen.MonthLine)_ | Whether the page would write it "$0": a total never is left out. |
| 5413 | 38 | `List<MonthLine> monthLines(HouseholdAccounts hh)` | The city's month as the statement it was, with the bank's account fees on a line of their own (0.7.7): every line, the zeros too, the net last. |
| 5453 | 8 | `VBox cityStatement(HouseholdAccounts hh)` | The statement in Wide, whole: every line of monthLines(), the zeros too. |
| 5469 | 6 | `static VBox statCard(String caption, String value, String tone, String line, String info)` | A small figure card: a caption, the figure, a line, and its (i). |
| 5477 | 1 | **type** `record PutBy(String label, String value, String tone, String note, String info)` | One of WHAT THEY HAVE PUT BY's four figures as both forms say it: its label, the figure, its tone, the line under it and its (i) (null for none). |
| 5480 | 18 | `List<PutBy> putBy(HouseholdBalance bal)` | The four figures, from the model's own sums: saved, owed, the month's dividends and the cars. |
| 5500 | 9 | `javafx.scene.layout.GridPane putByCards(HouseholdBalance bal)` | WHAT THEY HAVE PUT BY: saved, owed, the month's dividends, and the cars. |
| 5511 | 5 | `private javafx.scene.layout.GridPane putByFigures(HouseholdBalance bal)` | ...as the panel's figures in one row, with the cars' (i) as the tooltip. |

### THEIR HOMES (HO5; docs/studies/spec-credit-housing.md 7, HO3's row): who owns, what a home costs against what a house... (lines 5517-6514)

| line | len | member | says |
|---:|---:|---|---|
| 5537 | 3 | `static String homeCount(double n)` | A count of homes or households, which the model holds as numbers that need not be whole: under 10 with one decimal, else whole with grouping. |
| 5542 | 3 | `private static String noteCount(double n)` | A count in a figure's note, which has one line of a panel's width: from 100,000 short ("1.2M"), else as homeCount. |
| 5547 | 4 | `private static String homeShare(double share)` | A share as a percent: under 10 with one decimal, else whole. |
| 5553 | 3 | `private static String homeMoney(double model)` | Model money as the page writes it. |
| 5558 | 14 | `List<PutBy> homeFigures(HousingView.Homes h)` | The four figures of THEIR HOMES, from the model's own sums: who owns, what a home costs, the years of pay it takes, and the month's sales. |
| 5574 | 1 | **type** `record HomeStage(String name, double households, double owners, double share, double wanted)` | One stage's row: its name, the households and owners in it, the share of them that own, and the share the market's buyers would take it to. |
| 5577 | 7 | `List<HomeStage> homeStages(HousingView.Homes h)` | The three stages the market's buyers go by - the young, the established, the retired - with who owns in each and the share wanted. |
| 5586 | 3 | `String stageWords(HomeStage s)` | What a stage row says at its right: the share that own, and the share that would. |
| 5591 | 4 | `String stageTip(HomeStage s)` | What the mark and the bar of a stage row say when the pointer rests on them. |
| 5597 | 13 | `String ownersBook(HousingView.Homes h)` | What the owners owe on their homes: the book, its rate, the homes behind, what the homes are worth - one sentence; with no owner, nobody. |
| 5612 | 7 | `String movingOn(HousingView.Homes h)` | The month's stage traders: the owners whose stage moved them on, and what became of the homes they sought. |
| 5621 | 9 | `javafx.scene.layout.GridPane homeCards(HousingView.Homes h)` | THEIR HOMES' figures: who owns, what a home costs, the years of pay, the month's sales. |
| 5632 | 5 | `private javafx.scene.layout.GridPane homeFigureRow(HousingView.Homes h)` | ...as the panel's figures in one row, with each (i) as the tooltip. |
| 5639 | 5 | `private VBox homeStageRows(HousingView.Homes h)` | The three stage rows, each a scope: a name and what it says over a bar of the share that own, with a mark at the share that would. |
| 5645 | 17 | `private VBox homeStageRow(HomeStage s)` |  |
| 5664 | 5 | `private VBox homeStagesCard(HousingView.Homes h)` | THEIR HOMES' stage rows in Wide: a card of its own, with the bar's and the mark's (i). |
| 5674 | 39 | `List<javafx.scene.Node> putByChips(HouseholdBalance bal, FamilyModel families, boolean lines)` | The two chips under the figures: who is at the credit ceiling, and who flatshares because one wage won't cover a home - each opens the cell. |
| 5724 | 8 | `List<Integer> earningTiers(HouseholdAccounts hh, FamilyModel families)` | The pay tiers drawn as columns, by index: those with earners in some family, or with households; every tier when none has (a column of dashes is worse than none). |
| 5734 | 8 | `String noEarnersWords(HouseholdAccounts hh, List<Integer> shown)` | The tiers that have no column or row, said once: "No senior professional, professional or elite earns here", or null when every tier earns. |
| 5793 | 4 | `static double leftOverShade(double left, double base)` | The left-over scale: where a month that leaves `left` a household taking in `base` (both dollars) stands, -1 the deepest red, +1 the deepest green, exactly 0 for a month that leaves exactly nothing. |
| 5799 | 4 | `private double worthShade(double dollars)` | One scale across tiers. |
| 5804 | 5 | `private Label worthCell(double worth, String key, String tip)` |  |
| 5811 | 4 | `static double coverShade(double months)` | The cover scale: where `months` of cover stands, 0 months the deepest red, a year of it COVER_YEAR_SHADE, never short (infinity) +1. |
| 5820 | 7 | `static String matrixWash(double at)` | The one function for the matrix's colour: the wash behind a cell at a place on either scale - the verdict's red (Palette.BAD) below nothing and its green (Palette.GOOD) above, the deeper the further from the middle; n... |
| 5832 | 9 | `static String coverWords(double months)` | A cell's months of cover in words: "never short", "0.4 mo" to a decimal under ten months, "12 mo" from ten, "3 mo" where the decimal is a nought; null for NaN, a cell nobody lives in, which is blank. |
| 5843 | 12 | `private static List<javafx.scene.layout.ColumnConstraints> matrixColumns(double name, double[] tiers)` | The matrix's columns: the household's name, then the tiers shown, each at its width (made once for each set of widths in a grid's life, KP2b). |
| 5857 | 16 | `private List<Integer> matrixTiers(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | The pay tiers drawn as columns, by index: those with earners or households, and any a retired household retired from (no household is left without its cell). |
| 5875 | 7 | `private String theftNote()` | Theft moves savings before the census. |
| 5895 | 123 | `VBox householdMatrix(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | Everyone's month (UX20, mockup 11): the page's body in both forms. |
| 6023 | 11 | `private HBox matrixHead()` | The matrix's heading with one switch for all three views. |
| 6036 | 20 | `private HBox matrixLegend()` | The scale's key under the heading: its two ends in words and its steps in colour, from the one function. |
| 6058 | 15 | `private HBox bandHead(String caption, String note, String info)` | A band's head: its name in small capitals, what it holds in quiet words, and the (i) that says who is in it. |
| 6075 | 8 | `private int bandRow(javafx.scene.layout.GridPane grid, String key, String caption, String note, String info, int span, int line)` | A band's head as a line of the grid, across every column; the next line's number. |
| 6085 | 10 | `private HBox matrixName(String icon, String text, String tone, String tip)` | A row's name: its icon and its words, whole (the column is made to take them). |
| 6097 | 16 | `static String matrixShape(FamilyStructure shape)` | A family shape's row name: its icon (Icons.ofShape) and its name, whole in Wide and short in the panel (shortShape), the whole one in its tooltip. |
| 6114 | 3 | `private HBox shapeName(FamilyStructure shape, boolean narrow)` |  |
| 6123 | 22 | `private Label matrixCell(String text, double at, String key, String tip, boolean word, String more)` | One cell of the matrix: its words on the wash of its place on the scale, clickable to its books where it has a key and ringed when those are the books on show; blank, with no wash and no click, where `text` is null (n... |
| 6147 | 16 | `private Label familyCell(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families, FamilyStructure shape, int tierIndex...` | A family cell: what one household of that shape, tier and stage has left (or its months of cover); blank where none lives there. |
| 6165 | 17 | `private Label retiredCell(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families, FamilyStructure shape, int tierIndex)` | A retired cell: what the pension leaves one household that retired from this tier (or its months of cover); blank where none did. |
| 6188 | 11 | `private Label footCell(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families, int tierIndex)` | The foot of a tier's column, "every household of that tier": one household of it, the model's rows (HouseholdAccounts.getRowLeftOverPerHousehold, the tier's flow's left over a household, against what its wages were), ... |
| 6204 | 20 | `private VBox tierHead(HouseholdAccounts hh, FamilyModel families, int t, boolean narrow)` | A tier's head over its column: its icon (Icons.ofTier), its name, and under it what one earner of the tier was paid. |
| 6226 | 9 | `private javafx.scene.Node outsideTiles(List<Other> outside)` | The people outside the families as tiles, a few across: each its icon and name, how many of them, and the month one of them is left. |
| 6237 | 34 | `private VBox outsideTile(Other o)` | One outside tile: tinted by the same scale, against a full basket as the verdict measures them, and opening what its old row opened. |
| 6273 | 7 | `private static String outsideIcon(Household own)` | The icon of a household outside the families: the out of work the worker's, the students the school's, the orphans the child's, the prison the guard's, the owners the banknote. |
| 6296 | 1 | **type** `record Other(String section, String caption, String label, Household own, double perHousehold)` | One row below the rule: the section it is under (its key and its caption), the ledger, and what a month leaves one household of it, in dollars. |
| 6308 | 50 | `List<Other> others(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | The retired, the out of work, the students, the orphans, the prison and the owner families, as rows of the same matrix. |
| 6361 | 7 | `private String otherTip(Household own)` |  |
| 6370 | 5 | `private void toggleCell(String key)` | A cell clicked: its books open, or close when they are the ones open; the page is drawn again and brings them into view. |
| 6377 | 1 | `private static String ofThem(double homes)` | What "N of them" says of a row's households. |
| 6394 | 6 | `VBox basketBlock(Household cell, double shopping)` | What a full basket would have been, what they planned to spend, and where the difference came from. |
| 6406 | 54 | `List<BookRow> basketRows(Household cell, double shopping)` | The basket's lines as the model has them, in the order the books draw them (HHS1: written once, drawn twice - by basketBlock() in Wide and by the docked books, with their brief names): the full basket, what they wante... |
| 6465 | 19 | `private void drawRows(VBox into, List<BookRow> rows, boolean basket)` | A list of rows drawn in the old blocks' way (HHS1), call for call as each block drew its own before the rows were a list: a head by panelBlockHead() (the basket's by its own label, `basket`), a line by statementLine()... |
| 6486 | 3 | `private static BookRow headRow(String text)` | A block's head as a row (HHS1). |
| 6491 | 3 | `private static BookRow lineRow(String label, String brief, String figure, String tone, double dollars)` | A line as a row: its words, its brief name in the docked books, its figure, the figure's tone, and the figure's money (NaN where it is a share or a rate). |
| 6496 | 3 | `private static BookRow lineRow(String label, String brief, String figure, String tone)` | A line of a share or a rate: no money to ask whether it is nothing. |
| 6501 | 3 | `private static double nothingIfBoth(double value, double face)` | The local value can be hidden with the other zero lines only if its face is also zero (REV-HHS1 1). |
| 6506 | 3 | `private static BookRow totalRow(String label, String brief, String figure, String tone, double dollars)` | The line a block adds up to, as a row. |
| 6511 | 3 | `private static BookRow noteRow(String text)` | A note under a block's lines, as a row: the sentence is its label. |

### THE MONEY BLOCKS BOTH PANELS SHARE (lines 6515-7445)

| line | len | member | says |
|---:|---:|---|---|
| 6540 | 19 | `private Label note(String text)` | A statement's note under a line, in a scope of its own (Kept, KP7): a note that comes and goes in a panel shifts no other label, and the notes are one kind, so any of them may be handed to any. |
| 6561 | 1 | `double booksWidth()` | How wide the open household's books are drawn: Statement's column, or the panel's own width in the panel (UX9). |
| 6564 | 1 | `double booksBar()` | How wide the flow bar is: the books' inside, less their padding. |
| 6567 | 1 | `static String bookMoney(double dollars)` | The books show fractional amounts at the shared money formatter's precision. |
| 6570 | 1 | `String costMoney(double dollars)` | A cost, printed negative - but a cost of nothing reads "$0", never "-$0". |
| 6573 | 7 | `static String stakePct(double share)` | A stake, with enough decimals left on it to still say something. |
| 6589 | 7 | `static String pct(double share)` | A share the model gives (HouseholdBooks' shares), as the page says one: a dash for NaN, where there is no whole to be part of. |
| 6598 | 6 | `static String monthsRun(double months)` | A run of months, said the way a person would say it. |
| 6606 | 9 | `Label panelBlockHead(String text)` | The small heading that divides a statement panel into blocks. |
| 6617 | 7 | `String whoWords(HouseholdBalance bal, Household cell)` | How many of them there are, how big each one is, and how much of the city that is, in words (HHS1: the docked books' who-line says the same). |
| 6626 | 11 | `Label panelWho(HouseholdBalance bal, Household cell)` | How many of them there are, how big each one is, and how much of the city that is. |
| 6647 | 3 | `void positionBlock(VBox panel, HouseholdBalance bal, Household own, HouseholdBooks books)` | What one of these households HAS, what it OWES, what it OWNS and what all of that leaves it worth. |
| 6656 | 22 | `List<BookRow> studentRows(Household own)` | A student loan's lines, as rows: what is outstanding, what was drawn and repaid this month with the interest on it, and how long it has to run; none without a loan. |
| 6684 | 1 | `List<BookRow> positionRows(HouseholdBalance bal, Household own, HouseholdBooks books)` | What one of these households has, owes and owns, as rows (HHS1: written once, drawn twice - by positionBlock() in Wide and by the docked books, with their brief names), each from its getter; what one of them is worth ... |
| 6691 | 159 | `List<BookRow> positionRows(HouseholdBalance bal, Household own, HouseholdBooks books, boolean docked)` | ...and `docked`, the docked books' (REV-HHS1 delta 2's 3): no "Borrowed", which their first column's basket already says, no student loan, which stands in a block of its own (studentRows()), and no holdings in paper o... |
| 6852 | 7 | `static String shortNote(HouseholdBooks books)` | The books' note of a month that leaves them short and the months of savings behind it (positionRows()); null where it does not. |
| 6865 | 67 | `List<BookRow> paperRows(HouseholdBalance bal, Household own)` | What one of these households keeps abroad, in the city's paper and in the businesses' bonds, each at this month's value with its face, and what each paid, sent or sold this month (REV-HHS1-c 2): under "What one of the... |
| 6941 | 3 | `void ratioBlock(VBox panel, HouseholdBooks books, String billsLabel, String shopLabel)` | The same month again, as shares rather than figures. |
| 6957 | 31 | `List<BookRow> ratioRows(HouseholdBooks books, String billsLabel, String shopLabel)` | The same month as shares, as rows (HHS1: written once, drawn twice - by ratioBlock() in Wide and by the docked books, with their brief names); none where there is no take-home to share. |
| 6998 | 50 | `VBox outsideStatement(HouseholdBalance bal, String cellKey)` | One of the people outside the families, and what a month does to them. |
| 7054 | 3 | `private void closeGone(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | The open cell's key put away where its households have gone, before a page is drawn: the page is then the one with no cell open, at once. |
| 7059 | 14 | `private static boolean stands(String cellKey, HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | Whether the cell under `cellKey` has households now, so books to show: statementOf() draws them where this says so. |
| 7075 | 17 | **type** `private record FamilyCell(int row, FamilyStructure shape, AdultStage stage)` | A cell of the grid as its key names it ("tier:SHAPE" or "tier:SHAPE:STAGE"). |
| 7077 | 1 | `PayTier tier()` _(in PeopleScreen.FamilyCell)_ |  |
| 7080 | 11 | `static FamilyCell of(String cellKey)` _(in PeopleScreen.FamilyCell)_ | ...null for a key that names none. |
| 7101 | 61 | `VBox statementOf(String cellKey, HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | The month of the cell under `cellKey` (the one open, or the default the page shows with none open), in full; null where it has no households. |
| 7164 | 6 | `private static String gapWords(HouseholdBooks books)` | Board received is already in the cash tile. |
| 7172 | 19 | `private void incomeLines(VBox panel, HouseholdAccounts.Statement s, FamilyStructure shape, String tier, boolean supplements)` | The same receipts as the flow. |
| 7193 | 44 | `private void statementLines(VBox panel, VBox costs, VBox foot, double barWidth, HouseholdAccounts hh, FamilyStructure shape, Pa...` | Every number, in two columns in the dock and one in Wide. |
| 7239 | 28 | `private void costLines(VBox costs, HouseholdAccounts.Statement s)` | Each charge of the fees band in the same order as HouseholdFlow.FEE_PARTS, including for pensioners. |
| 7268 | 5 | `private void leftLine(VBox costs, HouseholdAccounts.Statement s)` |  |
| 7275 | 11 | `private javafx.scene.layout.FlowPane booksToggle()` | The two chips of the books' halves, the flow and the statement: Wide's switch row's (dockSwitch()) and the docked head's. |
| 7288 | 1 | `private HBox booksSwitch()` | Wide's switch (dockSwitch() with no gap note): what each half says of itself on its right. |
| 7291 | 17 | `private HBox dockSwitch(String gap, double inner)` | The switch of the books' two halves, and what each says of itself on its right (UX20, mockup 13); or there, `gap`, the books' note that the ledger and the statement disagree (gapWords(), null where they agree). |
| 7314 | 5 | `private javafx.scene.Node booksFlow(Sankey flow, String key, PayTier tier)` | A household's month, or a tier's, as the books draw it: its flow at the books' width, every label with its pictogram, the tax's door to Government and the rent's to the homes. |
| 7321 | 4 | `private void flowDoor(String door)` | Where a node's door of the books' flow goes: the tax to Government's overview, the rent to the homes on People. |
| 7327 | 11 | `void openHomes()` | People's homes group, scrolled to once the page is laid out: in the panel and in Wide, its "details" open or shut (REV-UX20: the card behind the fold is not there while it is shut). |
| 7343 | 23 | `static String flowIcon(String key, PayTier tier)` | The pictogram a node of a household's flow wears (HouseholdFlow's keys): the pay the pay tier's, the tax Government's, the rent the homes', the basket the shops', the fees each part's own; null for a key it does not k... |
| 7368 | 9 | `static int tierRowOf(String cellKey)` | The row a tier's key names ("tier:2" is 2), or -1 for a key that names none. |
| 7382 | 32 | `private VBox tierBooks(String cellKey, HouseholdAccounts hh)` | A pay tier's books, opened by its column head (UX20): its month as a flow, every household of the tier, from the accounts' rows, and the statement of the same rows one click away. |
| 7416 | 21 | `private void tierStatement(VBox panel, VBox costs, HouseholdAccounts hh, int row)` | Every household of this tier together. |
| 7438 | 7 | `private HBox charge(VBox panel, String label, double thousands, String tone)` |  |

### THE TIER TABLE, AS A TABLE. (lines 7446-7551)

| line | len | member | says |
|---:|---:|---|---|
| 7489 | 26 | `HBox flowBar(double tax, double rent, double fees, double shops, double left, double width)` | Where a household's month went, as one bar. |
| 7517 | 11 | `Region barPart(double width, String colour, String what)` | One segment. |
| 7530 | 21 | `javafx.scene.layout.FlowPane flowKey()` | The key under the bar, so the colours mean something the first time; it wraps where its box is narrower than its five parts (the docked statement's half, REV-HHS1 delta 2's 3). |

