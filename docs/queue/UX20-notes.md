# UX20 - People, Household money, Services and Government redone

Brief: `docs/queue/UX20.md`. Mockups: `docs/studies/ux19/a/` (1, 4-14; 2 and 3 not built). Moves: `moves.md`.
Cut from main at 49d6b1684 (HO4, 0.9.262); main merged at UX18 (0.9.264) and OBK1 (0.9.265).

## What changed

Slice A (People, Household money):
- **People** (mockup 1): one head (living here, the month's change, working age, households, each 100 working
  carry, live outside a family); the worst alarms, each with its mend as a door with its page's icon, or
  "Nothing needs you here"; six groups with an icon each (WHO LIVES HERE, THIS MONTH, WHY THEY COME, HOMES AND
  HOUSEHOLDS, WORK, OUTSIDE THE FAMILIES); the four care cards one line to Services › Health. New: "light the
  homes on the map" (every building with a housing recipe, the Homes count's) and "the EI dial ›". Wide keeps
  today's cards behind "details".
- **Household money** (mockups 11, 13): the matrix is the page in both forms. Shapes down the side in the young
  adults' and the established's bands with `Icons.ofShape`, tiers across with `Icons.ofTier`, name and wage;
  each cell the month's left over on one red-to-green scale; the retired by the tier they retired from; the
  outside as tiles; "every household" foots the columns. A switch "Left over | Months of cover". A cell opens
  its books as its month's flow (`HouseholdFlow.of`), "The statement" one click away with all seven fee parts;
  a tier's head opens the tier's flow (`HouseholdFlow.ofTier`).

Slices B and C (Services; from their commits, 7db982a43, 31a266823, bba4a0248):
- **Services' tabs** carry their worst figure and a dot.
- **Health** (mockups 4, 5): the overview is the sick rate and what drives it, the short cares as alarms, the four cares as
  cards, the bill the last line with "The books, wide"; the care pages to mockup 5. The Books tab goes; its sheet opens by the door.
- **Education** (mockup 6): Overview, Schools and After school. The qualification ladder moves here from Policy › Wages with College,
  University and the professions. Each step says its own seat price and who pays it, the posts as People › Work counts them, the
  openings named, the bill and the net by sign. The Books tab goes.
- **Utilities** (mockup 7): Overview, Power and Water; power's sale to the water works is one internal transfer line in each book,
  netting to $0 together. **Safety** (mockup 8): one page, with the forecast of one more station (`Crime.oneMoreStation`). Their Books
  tabs go.

Slice D (Government, Sectors):
- **Government** (mockups 9, 10, 14; D1, 42d11a760): the Overview's month is `GovernmentFlow`'s Sankey in place of the two bars, drawn
  without the non-tax lines; a broke-to-hoarding scale; earned, surplus and banked in one line (the bridge's steps in the fold "the
  bridge, line by line"); the central bank one line (`GovernmentScreen.centralLine`: what it is owed of its ceiling, the arrears) with
  a door to the Bank. Revenue: each tax's rate in its row, what is not a tax apart after the taxes. Spending: its alarm,
  Infrastructure's cost as a line, the debt as a statement (owed, the coupons paid in cash, the discount or premium wearing off, the
  budget's interest). Both lists are `BudgetLines`'.
- **Sectors › The economy** (mockup 12; D2, a021c32b2; `ui/EconomyPage.java`): Output leaves Government for Sectors' first tab. The
  year's output on top; the construction and trade alarms; the month as one bar with GDP as a tick, and four tiles (consumption,
  investment, government, net exports); the imports by who buys them; the rolling-year chart moved as it stands
  (`TimeChart.kept("sectors:economy")`, Wide only; the panel a line to Wide and History). `GOV_PAGES` is the three. Every Output door
  opens The economy: the top strip's GDP (`UserInterface.openHeadline`), Finances' debt-against-output cell, Government's "Against the
  economy" card.

Polish (P1, dfcf67280): Health's head bill is the gross (`Healthcare.getGrossCost()`) with the net by sign under it, as Education's (its
tile and books by sign too). Household money Wide's statement notes are 10 px outside the flow. Then 2a4a13bbf: that note's style is set
once, so a kept redraw sets none.

## The model's read-only getters (no figure, no month changed)

- `Crime.oneMoreStation(stationOfficers)`, a `Forecast` record: coverage and crimes now and with one station.
- `HouseholdAccounts.feePartsFor(shape, tier)`, a `FeeParts` record of seven parts summing to `statementFor`'s
  fees; `getRowParking(row)`.
- `HouseholdBalance.monthsOfCover(families, accounts, shape, tier)` (the stages together) and
  `monthsOfCover(..., stage)` (one band's row), both over `HouseholdAccounts.cellStatement(families, shape, tier)`:
  a working shape's `statementFor` at its tier, a retired shape's at the retired slot (`PayTier.values()[0]`), the
  statement a retired cell's left over prints (REV-UX20 P1).
- `HouseholdAccounts.getRowLeftOver(row)` and `getRowLeftOverPerHousehold(row)` (0 for a row with no household).
- `UtilitiesHandler.getPowerNetOutside()`, `getWaterNetOutside()`: the books' nets less and plus the water works'
  payment to the power (REV-UX20 P3; they were `ServicesScreen` statics).
- `GovernmentView.withoutNonTax()`: the taxes less the expenses.
- `BudgetLines` (new): Revenue's and Spending's lines by name, which taxes are taxes, the gains.
- `HouseholdFlow`, `GovernmentFlow` (new): the two Sankeys, pure.

## Shared pieces

Added beside what was there, for any lane that needs them; no shared method draws or reads otherwise. The bench lists that changed
with their own pages are in the last paragraph.
- `ui/Icons`: `RIGHT`, `PERSON`, `COUPLE`; `ofShape(FamilyStructure)`, `ofTier(PayTier)`, `ofSchool(EducationType)`.
- `ui/Palette`: `MONEY_OUT`, `MONEY_OUT_LIGHT`, `MONEY_OUT_DARK` (orange, the spending side of every flow).
- `ui/SankeyPane`: `of(s, width, height, open, icon)` and `of(s, width, height, open, camera, icon)`, the icon a
  `Function<Sankey.Node, String>` (an SVG path) drawn on the band's label (`TAG_ICON`); the old `of(...)` passes null and draws as before.
- `ui/Frame`: the crumb "The economy", key "sector|economy", no door (while no business is open and `SectorScreen.economy`).
- `ui/PanelPieces` (package): `groupHead(svg, colour, title, hint, right)`, `Tile` and `tiles(List<Tile>)`,
  `alarm(svg, tone, figure, words, why, door)`, `iconChip(text, colour, svg)`, `allWell(words)`.
- `ui/PanelBench` readers: `alarms()` (`AlarmFacts`), `matrixRows()`, `matrixHeads()` (`MatrixRow`, `MatrixHead`), `pressMatrix`,
  `coverView`, `homesShapes`, `iconsBeside`, `tipNear`, `pressStarting`, `servicesAt`, `policyAt`, `openServices`, `litNow`,
  `legendWords`, `costWords`, `leastTypeOutsideFlow`, `booksTypeWide`, `foldPeople`, `hasFlow`, `inPanel`, `picturesBelow`,
  `peopleWorkOpen`; statics `overviewPage`, `coverWords`, `matrixShapeName`, `washOf`, `coverViewName`, `leftViewName`, `flowHalf`,
  `statementHalf`, `pct`, `times`, `wouldComeRows`, `policyWagePages`.
- `ui/KeptBench` readers: `servicesTabs()` (`Tab`), `servicesScroller`, `servicesParts`, `servicesBooks`, `foldToggles`, `foldOpen`,
  `afterSchoolSwitch`, `afterSchoolStage` (get and set), `economy(name)` (a `Page`, panel and wide), `governmentAllFolds`,
  `shownScroller`, `shownParts`, `shownCharts`, `governmentFlowFit`, `PEOPLE_GROUPS`, `peopleParts`, `householdMatrix()` (`GridCell`),
  `householdMatrixByName`, `chips`, `householdSwitch`, `booksSwitch`, `lit`, `householdCoverView`, `householdStatementHalf`,
  `householdBooksHalf`, `householdTiers`, `householdBooks`, `nodesUnder`; statics `leftViewName`, `coverViewName`, `flowHalf`,
  `statementHalf`.
- `ui/BooksBench`: `economy()`, `finances(area, page)`, `govPages()`, `CONSTRUCTION_HEAVY`; `showing()` names "The economy".
- `ui/SankeyPane.paint()` (REV-UX20, timing): the same Sankey at the same size and zoom reuses the layout it painted
  instead of laying it out again; the repaint was already skipped then (UX24). Every flow's pane has it.
- `ui/PanelBench` (REV-UX20): `pressFlowNode(key)`, `governmentPage()`, `homesInView()`, `peopleFoldOpen(key)`;
  `PeopleScreen.scroller()` and its `monthAt`, `homesAt`, `workAt` are package-visible for them.

Changed with their pages, not added: `PanelBench.TierFacts`, `tiers()` and `gridWide()` are removed with Household money's table;
`KeptBench.PEOPLE_FOLDS` is People's seven `today-*` folds; `KeptBench.governmentFolds()` has no "output"; `householdView(s)` are the
matrix's two views.

UX21 receives The economy as Sectors' first tab (`SectorScreen.TOP_PAGES`); UX23 the ladder in Education › After school.

- `FinancesScreen.hubPage`: the rollover card is made before the doors (1e042a477, below). UX22 redraws Finances: keep
  the rollover's plan read before any figure the debt market prices, until MKT1 prices the month's end.

## ★ Findings and calls

- ★ Mockup 9's "−$8k" is the surplus less the remittance and the exchange gain; mockup 10 also lists the fees as
  not taxes. `withoutNonTax()` is the taxes less the expenses: every non-tax line out, the gains with them.
- ★ "Money out amber" would put a verdict colour on a kind: Palette gains an area tone, `MONEY_OUT` (orange,
  with its light and dark steps), and every flow's spending side wears it.
- ★ SankeyPane drew no `Sankey.Icon`; an additive overload takes an icon function (node to SVG path), so the
  older callers draw exactly as before and these pages put their pictograms on the bands' labels.
- ★ The household flow's short band says "Short: savings or loans" (`HouseholdFlow.SHORT_WORDS`): the longer
  words did not stand whole in the first column's label room at the panel's width.
- ★ The matrix's scale is the left over as a share of the cell's income, not dollar steps (mockup 11's legend):
  a −$14 month is deep for an unskilled single adult and shallow for a senior professional's family, and one
  scale must read alike in every tier. Months of cover runs from none (deep red) through twelve months to
  never short (green).
- ★ The months of cover of a band's row reads that stage's own savings; the shape's cell is both stages, a
  household's share (`HouseholdCheck`).
- ★ People: the mockup's "so the town shrinks to meet it" is left out; the model has nobody leave a town over its
  draw unless broke, jobless or driven out by crime. A full cemetery is an alarm only while fewer than three
  worse alarms stand; the care line always says "death full".
- ★ A tier row's saving (`HouseholdAccounts.getRowSaving`) leaves out the fuel to work, the fares, the homes'
  fuel and the bays: `getRowSpending` was written before them, and a household's statement charges all four. The
  matrix's "every household" row and the tier's flow read a new getter, `getRowLeftOver` (the saving less the
  four), so the page has one left over per tier. Not mended here, since the month reads it: `Game.burialShare()`
  counts a household able to afford a burial by `getRowSaving`, so a commuting household reads richer than its
  statement. For a later batch (a figure change, with its ensemble).
- ★ The study's CHECK list, traced (each a right figure under a wrong label, none a mischarge):
  - Education's seat price: $21,070 is High school's full price a seat a month, which the basic ladder printed
    for every step (`tuitionLine(HIGH)`); the Books' $11,705 is the elementary's. Each step now says its own
    seat, the households' 40% and the city's 60% (`Education.feeFor`, the subsidy on Policy › Promises).
  - "Posts for them": Services read `CityNeeds.hires` (openings: vacancies plus holders leaving during the
    course), Policy's ladder `SchoolingLadder.posts` (standing posts, licensed left out), People › Work
    `staffablePostsByBand` (licensed added, capped at the holders). Three things under one word.
  - Education's "bill" printed `-getNetCost()` (tuition less cost), so a surplus stood under a cost; the bill
    is `getGrossCost()` (teachers and buildings), tuition in is `getFees()`.
  - Power's sale to the water works counts nowhere in the treasury (city buildings are not billed; the
    transfer is added to power and taken off water) but stood on both books' sides; it is now one internal
    transfer line in each, netting to $0 in "both together".
- Home fuel is 0 in every played city today (R0c is not saved), so the big city's statement gap was parking.
- ★ The construction alarm stands when construction is half of the month's GDP or more (`EconomyPage.CONSTRUCTION_HEAVY = .5`,
  EconomyPage.java:35, used at :225). Mockup 12 gives no threshold.
- The panel's Economy draws no chart: a line with doors to Wide and History (mockup 12's note 4). Wide draws the rolling-year chart as
  it stood on Output.
- ★ Sectors' rows are "The economy" first and "The businesses" second (`SectorScreen.TOP_PAGES`); the list of businesses is still the
  tab's default page.
- ★ The import rows name the goods in the row's name ("The builders' materials", "The shops' food", EconomyPage.java:325-328), since
  ScaleRow's tag sits after the bar.
- ★ Health's bill is printed with a minus, as Crime's; Education's is printed positive.
- Revenue's fuel duty, port dues, capital gains tax and dividend tax show no rate: `TaxPolicy` has no getter for them. The rate needs
  the getter first (a later batch).
- ★ The Infrastructure line's door opens Infrastructure › Roads.
- ★ The flow lists revenue in `BudgetLines`' order, not by size.
- ★ The Finances hub makes its rollover card first and lays it out last (`FinancesScreen.hubPage`, 1e042a477). The
  rollover's plan prices the debt market (`Game.rolloverPlan()` -> `quoteTBill()` -> `priceTheDebtMarket()`) on the
  month's cash, and a month moves the cash after the market was last priced: at KeptCheck's month 6097 (the city's cash
  first below nothing) the doors' "Borrow at home" read 9.66% ahead of it and 9.71% after, on the same page. Main never
  showed it because its section 59 window began at month 6139; UX20's longer sections moved the window over 6097. Interface
  only: a draw prices the market where it priced it before, in the order the page reads it.
- Latent, main's, queued as MKT1: drawing a page prices the debt market, so a draw changes the model (a strike added in
  the wrong place moved the city's path in the trial above). The month should end priced, and a page only read.
- CHECK, for a later batch, not ours: BooksPanelCheck's section 6 run alone once showed Real Estate's Investors statement
  "$0.00000000000000048" cut short (a near-zero figure formatted in full). Not seen in the full run.
- Main's, queued as BSK1: the young town's orphans alarm reads "2 orphans, fed .00 of a basket" (the pictures below).
  `PolicyScreen.basketShare(0)` prints "got .00 of a basket" (`%.2f` with its leading zero cut), the words main's ORPHANS
  vital already used; nothing at all should read as "no basket", and a share under one as "a third of a basket" or ".33".

## Pictures

By `ui.PagePictures playtest 115 0` (the young town, month 120, 1 December 1909) and `playtest 2400 1` (the big city,
month 2,406, 1 June 2100), pages people, services, government and sectors-economy, on main 0.9.277 (6f98e56b6, a spare
worktree, its own PagePictures) and on the branch at 7815f369a (0.9.277 merged): the same two cities, figure for figure.
The whole walk is target/ux20/pp (48 pages before, 36 after: Services' books and its old sub-pages and Government's
Output are gone, The economy is new). Four pairs are kept in docs/queue/UX20/:
- `people-young-before.png` / `people-young-after.png`: People in the panel. One head (1,421 living here, 772 of working
  age, 541 households), three alarms with their doors (going short of food, doubled up, orphans), then the groups.
- `household-money-wide-young-before.png` / `-after.png`: Household money, Wide. The matrix by left over, three tier
  columns with "No professional, senior professional or elite earns here", the retired by the tier they left (one
  pension month each, -$26 and -$37 in every column), and the most common household's month as its flow.
- `government-wide-big-before.png` / `-after.png`: Government's Overview, Wide: the budget's month, the wealth gauge and
  its three ways back, the lines that are not tax, then from earned to banked and the month as a flow.
- `output-wide-big-before.png` / `economy-wide-big-after.png`: Government › Output, before; Sectors › The economy, after.

## Retired and moved assertions

Old lines are those of the file before this slice (main's at 49d6b1684). "P" is the panel form, "W" Wide. An
assertion that still passed was kept word for word (A1-section11.md's last paragraph, and A2-section12.md's "the rest of 12").
"New label" is the start of the label in PanelPagesCheck's run . Nothing was loosened: where the page keeps less
than the old page said, the subject that went is RETIRED here with its reason, and what stayed is asserted as strongly as before.

### PanelPagesCheck section 11, People

| old line | old label | disposition | reason | new label that holds the subject |
|---:|---|---|---|---|
| 1444 | each figure is on the page with its label and the model's figure | moved (P, W) | the seven figures are no row: LIVING HERE is the head's count, SPARE HOMES, ORPHANS and NO HOME are tiles; the same "every" and the same model figures | "each of the seven the page holds is on it with its label and the model's figure"; Wide with every fold open: "each of the seven figures is on the page ... in the fold today-vitals" (all seven, the old strength) |
| 1444 | ...OUT OF WORK, OFF SICK, GOING SHORT as figures | retired as figures (P, W) | the page shows each only as an alarm while it is amber or red; with none raised there is no figure by design | "every alarm's figure is the model's: orphans FamilyModel.getOrphansTotal() ..., hunger HouseholdBalance.getHungerRate(), sick Health.getSickRate(), idle ..." |
| 1450 | going short: its note is short and its tooltip has the split in full | moved (P, W) | going short is the hunger alarm while amber or red, its note the alarm's second line; the split's tooltip is Household money's hero | "going short is an alarm only while amber or red ..., with the short note (36 characters or fewer) under it"; the tooltip half: Section 12 "going short's note is People's short note, under the hero, and its tooltip has the split in full" |
| 1455 | living here is in the head's colour, never red (P) | moved | the count is the head's own label, not a figures-row cell | "living here is the head's count in the head's colour, never red" |
| 1460 | orphans is the model's count in the bad tone, and its note is the Household money row's words | moved (P, W) | the count is a tile and an amber alarm; the alarm says "fed" where the row says "got" (mockup 1's word), the rest of the words are the row's | "...the orphans' tile says the model's count (FamilyModel.getOrphansTotal() ...)" and "the orphans' alarm is amber and says what they got at the sale ..." |
| 1480 | why people come says each figure of the model's bridge (and " living here against the draw · ", "a city this good draws") | moved (P, W); two phrases retired | the figures are the three rows' and their pulls; the two phrases are not the page's words any more | "why they come says each figure of the model's bridge ..., the draw against the people living here, and how big a town this good draws" |
| 1486 | the formula stands as lines: jobs, rent and crime, room for, senior care, rent, crime, the draw | moved (P) | the formula is three rows (Work, Room, The draw) | "the formula stands as rows: jobs and their people, rent and crime, room for, senior care, the draw" |
| 1483 | the formula "rent ×..." and "crime ×..." are 10 px or more (W) | moved | the wide bridge of boxes is Wide's fold today-why; its two bare chips live there. In the visible page "rent ×" and "crime ×" are inside the label "senior care ×..." | "the formula "rent ×..." is 10 px or more, in the fold today-why" (and "crime ×"); "\"senior care ×\" says \"rent ×\" and \"crime ×\" after it" |
| 1492 | General care / Childcare / Senior care / Death care says the ring Services says (4) | moved (P, W) | the four care cards are one line | "the care line says the four rings Services says (...)" (ServicesScreen.careWords' figures) |
| 1496 | General care's / Childcare's / Senior care's ring is the model's served figure (3) | moved (P, W) | same | "General care's ring is the model's served figure (...), in the care line" (x3) |
| 1498 | the care's build buttons all say "Build for it", one to a ring and one for the homes | moved (P, W); the rings' buttons retired | the rings' build buttons went to Services > Health with the cards; the homes alarm's one stays | "the page's one build button is the homes alarm's (the care rings' went to Services > Health) ..." |
| 1508 | figures, who lives here, this month, why people come, care, homes, outside, work, in that order (P) | moved | new headings, new order (head, alarms, six groups, the care line last) | "head, alarms, who lives here, this month, why they come, homes and households, work, outside the families, then the care line, in that order"; each head's icon: "the group ... is headed by its icon" |
| 1532 | a full cemetery is the ground's warning tone in the ring, and says every plot is taken, and the alert says the ground is full (P, W) | moved; the ring retired | no ring on People; the ground's alarm is one of the worst three only while fewer than three worse stand, the care line always says "death full" | "a full cemetery is an alarm in the ground's warning tone ...", "...it is one of the worst three only while fewer than three worse alarms stand", "...the care line says death full ..." |
| 1536 | ...the alert is the warning's colour, as the ring is, while all of the dead are dealt with | moved (P, W) | the alarm's figure carries the tone | "...the care line says death full, as the ring did, and the warning's colour is the ground's while all of the dead are dealt with" |
| 2011 | the pool's small lines are 11 px or more (in 1, out 0, ran out, Nobody is drawing EI) | moved (W) and retired (P) | the pool's month is one line "EI paid ..." under OUTSIDE THE FAMILIES; the in/out/ran-out lines are Wide's fold today-outside only, not in the panel | P: "the pool's month is one line of 11 px or more (\"EI paid\"), its door \"the EI dial\" a label's"; W: "the pool's small lines are 11 px or more, in the fold today-outside" |
| 2038 | work's five figures are the model's (WORKERS, POSTS, UNFILLED, IN A JOB, LOOKING) | moved (P, W) | five tiles in sentence case; same getters; stricter: the figure is the word after the name | "work's five tiles are the model's (PopulationManager getWorkforce, ...)" |
| 2044 | the three tables' links stand on one line (W) | moved | the three links are inside Wide's fold today-work | "the three tables' links stand on one line, in the fold today-work" |
| 2054 | every household shape of the mosaic is a row with its count and its whole short name (P) | moved | the six largest shapes are chips, "+n more", and "every shape, wide" | "the six largest household shapes are chips with their whole short name and count, and \"+n more\"" (P, W; Wide's fold: "...it lays the page wide with every shape named") |
| 2055 | the strips are a line each ("Retired", "Families", "Outside", "click one for its books") | moved and retired in part (P) | one sentence "N households: n retired, m families" (model's totals); the Outside strip and its caption went (the outside are OUTSIDE THE FAMILIES' tiles) | "the households are one sentence, the model's (FamilyModel.totalHouseholds(), retiredHouseholds())" |
| 2061 | the households have exactly one Open wide, worded "The treemap and every household by shape and pay tier" (P) | moved | the door is "every shape, wide" | "the homes have exactly one door to every shape, \"every shape, wide\"", "the households' old Open wide (...) is gone" |
| 2062 | the work has exactly one Open wide, for its three tables (P) | retired | WORK has no Open wide; its three tables are Wide's fold (asserted above) | "the work has no Open wide (the three tables are Wide's fold) and no \"details ▸\" link" |
| (new run) | the care line's old four cards' hard-built "ring" tone of the death card (deathRingFull) | retired | the ring card is Services > Health's | none: the subject is gone (the ring is asserted on Services' page in section 5) |

### PanelPagesCheck section 12, Household money

| old line | old label | disposition | reason | new label that holds the subject |
|---:|---|---|---|---|
| 1608 | each of the five is on the page with its label and its figure | moved (P, W); INCOME PER RESIDENT retired | the head is mockup 11's: GOING SHORT, WITHOUT ENOUGH, THE RETIRED (new), THEY KEEP, RENT TAKES; income per resident is not on it | "the head's GOING SHORT is the model's HouseholdBalance.getHungerRate() (...)" and the four others; "income per resident is not on the page" |
| 1610 | going short's note is People's short note and its tooltip has the split in full | moved (P) | the note and the tooltip are the hero's, not a figures-row cell's | "going short's note is People's short note, under the hero, and its tooltip has the split in full" (tipNear of the hero) |
| 1623 | ...it is body size or more, its chip a label's | moved (sentence), retired (chip) | the verdict is the sentence alone | "...its sentence is body size or more (its chip is gone: the head is mockup 11's)" |
| 1628 | the strip says One household and All of them | retired | no strip: a cell is always one household's month | none: the subject is gone (a tier's every household is the head click's flow: "a click on the head of ... opens that tier's flow, every household of it") |
| 1630 | All of them is the view, as the grid counts it | retired | no such view | none: the subject is gone (PeopleScreen.householdPerFamily stays: KeptBench writes it) |
| 1631 | ...BY PAY TIER says what each tier keeps, no household's | moved (P) | the tier's per-household figure is the "every household" row | "the \"every household\" row ... foots each column as the model's tier row says (HouseholdAccounts.getRowSaving over getRowHouseholds)" |
| 1632 | One household is the view again | retired | no strip | none: the subject is gone |
| 1647, 1648 | every kind going hungry or on savings is in the fold "who they are" by name and count; two or three kinds across (W) | moved / retired | no fold: an outside kind is a tile, a retired kind a matrix cell. The layout ("two or three across") retired with the fold | "every kind going hungry or on savings is a tile outside the families with its count, or a cell of the retired band" |
| 1656 | every kind going hungry or on savings is a row of the retired or the outside with its count (P) | moved | same | same label |
| 1664 | a tier with no earners is named once, in "No ... earns here" | moved | a tier is a column also while a retired household retired from it: then it is "no earners" in its head and blank in its foot | "a tier with no column is named once, in \"No ... earns here\"" and "every tier with earners is a column whose head has its icon ..." |
| 1671 | the grid has a column for each tier with earners and none for the others (W) | moved (P, W) | from the matrix's heads | "every tier with earners is a column whose head has its icon (Icons.ofTier), its name and the wage one earner was paid ..." |
| 1673 | the grid's cells and heads are 10 px or more (W) | moved (P, W) | the matrix is the page in both forms | "the matrix's heads, cells and tiles are 10 px or more" |
| 1683 | every tier with earners is a row with its wage, its kinds short and what its households keep (P) | moved | a column head (wage, icon) and the foot cell (what its households keep); "N of 16 kinds short" is no longer said | the two labels above |
| 1685 | ...the figure is toned by the model ($188) | moved | the foot cell is a wash, not a coloured text | "...every cell is the month left over ..., red or green by the month's sign" (the families' cells, the wash) |
| 1687 | the table is one Open wide, "Every kind of household by pay tier is a table" | retired | the matrix is the page; PeopleScreen.GRID_WIDE and PanelBench.gridWide() are removed | none: the subject is gone |
| 1689 | the tiers, the retired and the outside rows are 10 px or more | moved | the heads, cells and tiles | "the matrix's heads, cells and tiles are 10 px or more" |
| 1700 | the retired and the outside are rows, each with its count and its month, the model's | moved (P, W) | outside: tiles with name, "N of them", month; retired: cells, the count in the tooltip | "each tile outside the families (n) has its name with an icon, \"N of them\" and its month ..."; "the retired are one row to a shape, each cell cell(retiredShape, tier) with ... its count in the tooltip" |
| 1707, 1709 | a click on <first retired row> opens its books; a second click closes them | moved (P, W) | the retired row's text is not on the page | "a click on the first retired cell opens its books", "a click on the outside tile ... opens its books", and "...and a second click closes them" (x2) |
| 1715 | with no cell open the books are the most common household's, said so, openCell stays empty (W) | moved | the common household's books are its flow | "with no cell open the books are the most common household's (...), said so, drawn as its flow with every node's label, and openCell stays empty" |
| 1725 (x4) | the books of 0:SINGLE_ADULT:YOUNG / 1:SINGLE_ADULT say the statement's lines the model has (P, W) | moved | the books open as the flow; "The statement" is the other half | "a click on <key> opens its month as a flow: the books show its nodes' labels (HouseholdFlow.of)" and "\"The statement\" of <key> says every line of statementFor() and the fee parts of feePartsFor() with their figures" (the first, the common, the last family cell, and one for each fee part the town charges) |
| 1729 (x2) | ...the books are 10 px or more, the notes 11 (P) | moved | the Sankey's own labels (9 px, SankeyPane's SIZE_CAPTION for every caller) are UX24's size, which SankeyCheck guards | "...the books' type is 10 px or more outside the flow's drawing (the drawer's own labels are UX24's size, which SankeyCheck guards)" and "...the statement's type is 10 px or more" (P only, as before: Wide's books hold a 9 px label of their own outside the flow, never asserted) |
| 1734 | "× close" clears the open cell (P) | retired | the books have no close button: a second click on the cell closes them | "a second click on <key> closes its books" |
| 1741 | the cell <key>, with no household in it, is no cell open | kept | passes | unchanged |
| 1607, 1612, 1620, 1625, 1657 | the five figures are the model's; without enough; the verdict; the year's basket; no fold of names in the panel | kept | pass | unchanged |
| (new) | the Icons guard | new | Icons.ofShape / ofTier for every FamilyStructure and PayTier, with no page | "icons: every FamilyStructure value has a non-null, non-empty icon from Icons.ofShape", "...PayTier... Icons.ofTier" |

Old lines are HEAD's PanelPagesCheck (before this slice). "moved" keeps the figure, the tolerance and the "every"; where a part of a
conjunction has no subject on the new page that part alone is RETIRED, said so in its own row. Nothing was loosened.
Unlisted old assertions of sections 5 and 6 are kept byte for byte (same label, same condition).

### Section 5: Services > Health

| old line | old label | moved / retired | reason | new label |
|---:|---|---|---|---|
| 416-420 | overview: the figures row holds the served share of the least served care (8%) | moved | no figures row; the head's LEAST SERVED companion holds the figure (CityNeeds.least(): the verdict's figure), asserted by position, `after(words, "LEAST SERVED")` | overview: the head's LEAST SERVED companion holds the served share of the least served care (..., CityNeeds.least(): the verdict's figure) |
| 440 | childcare: its 1% is in the figures row, in the bad tone | moved | the 1% is the head's big figure after the caption CHILDCARE, in the bad tone (first label reading exactly "1%") | childcare: its 1% is the head's big figure, in the bad tone |
| 441 | ...and the page's first card says it again | moved | the page says it once (the head); the second saying is the Health tab's own worst figure ("1% · short"), asserted by words | ...and the Health tab says it again, as the worst figure ("1% · short") |
| 444 | ...and the funnel's short line says how many the fee turned away (13 of them priced out), not that many places | moved, one conjunct retired | kept: `saying(turned) == 1` (Healthcare.getPricedOut(CHILDCARE)). RETIRED: "no word 'short by N places'": mockup 4 gives the page the chip row "short by N places" with the care's Build (and the head's "short by N"), so the subject of the negative is gone | ...and the funnel's short line says how many the fee turned away (..., Healthcare.getPricedOut(CHILDCARE)) |
| (new beside 444) | | new | the chip says the places the care is short of, with the page's Build | ...and the chip says the places it is short of, with the page's Build |
| 447 | overview: the thinnest care is in the figures row in the bad tone too | moved | the head's LEAST SERVED companion, in the bad tone (the first label reading exactly "1%" is the companion) | overview: the thinnest care is the head's LEAST SERVED companion, in the bad tone too |
| 477-485 | books: the statement says "<line>" with no click (8 lines), ...the chart is above the statement, books wide: the statement's lines are there too | moved | Health has no Books tab (page gone: PanelBench.open threw); the sheet is opened by the overview's door "The books, wide" (ServicesScreen.openHealthBooks), wide; same eight lines, same chart-above-statement and "details" conditions, now on the wide sheet; 3 more lines added (What care charges for, What it costs, Which kind of care the money goes on) | books wide: the statement says "<line>" with no click; ...the chart is above the statement...; books wide: the statement's lines are there too |
| 501 | overview: the death care card says full in its ring, its words and the figures row, not the dead dealt with | moved | the three places are the card's ring and words, the ground alarm's figure and the head's BURIAL GROUND companion; count of "full" words stays >= 3 and the words "every plot is taken" | overview: the death care card, the ground alarm and the head's BURIAL GROUND say full, not the dead dealt with |
| 502 | ...and the figures row's GROUND LEFT is full, in the warning tone | moved | the head's BURIAL GROUND companion is "full", in the warning tone | ...and the head's BURIAL GROUND is full, in the warning tone |
| 504 | death care: the ring, the figure and the notice say the ground is full | moved, two parts retired | kept: the figure ("full" after DEATH CARE, in the warning tone) and the notice ("the ground is full"). RETIRED: the ring (Death care's page has no ring card: it is the overview's card, asserted at 498/501) and the count `>= 3` of "full" words (the ring's word is gone; the figure and the notice are asserted by position and words) and the words "every plot is taken" (the card's, on the overview) replaced by the notice's "Every burial plot is taken" | death care: the head's figure and the notice say the ground is full |
| 517 (overview) | overview: a full ground with the ovens at 90% says both, the ground is full and death care is filling up (and wide) | moved | the overview has no notices (they stay on Death care, deathNotices); its one ground alarm says both facts in its own words: "every burial plot is taken" and "the crematoria at 90%" (Healthcare.getCremationUtilisation()) | same label (the condition for the overview is the alarm's words) |
| 517 (people) | people: a full ground with the ovens at 90% says both, the ground is full and death care is filling up (and people wide) | moved | People now draws the worst three alarms and one care line. Strength kept: the ground ("the ground is full") and death care filling up (the "filling" alarm's figure Healthcare.getCremationUtilisation() and line) are each said exactly while that alarm is among the worst three, and the care line says "death full" always; the old assertion said both words always, the new one cannot, People drops a fourth alarm by design (PeopleScreen shows three) | people[ wide]: a full ground with the ovens at 90%: the care line says death full, and each of the ground's and the ovens' alarms is drawn exactly while it is among the worst three (...) |
| 534, 545-549 | books: nothing spent is ONE line (...), and no picture; books wide: the same one line, and no chart of costs | moved | opened by the overview's door (wide sheet); the bill's overview line is also asserted to be that one line. "no picture": `pictures() == 0` becomes `picturesBelow("Overview") == 0`: the wide sheet's figures row, above its tabs, draws two canvases of its own (Canvas@227, measured) that are no chart of costs | books: nothing spent is ONE line (...), and no picture; overview: the bill is ONE line (...), and no other |

### Section 6: Services > Education

| old line | old label | moved / retired | reason | new label |
|---:|---|---|---|---|
| 631-636 | founding schools: the books never say that no school stands, ...; ...nor wide | moved | Education has no Books tab; the sheet by the overview's door "The books, wide" (panel), and from Wide's own overview (the second) | same labels; "...nor from Wide's own overview" |
| 649-653 | no school: the first figure's note says "no school stands", the ladder in the bad tone; ...and it is the first thing on the page, above the ladder's rows | moved | no figures row: the head's big figure "0%" (CityNeeds.servedPct(Education.basicCoverage())) in the bad tone and its sentence noLadderWords(); it is above the ladder's group ("THE LADDER") | no school: the head's big figure is the ladder served (...), in the bad tone, and its sentence says "..."; ...and it is the first thing on the page, above the ladder's group |
| 655-659 | ladder: no school is one line, with no bar of a stage; ladder wide: the same one line, ... first figure says no school stands | moved | "Basic ladder" is Schools; no first figure on Schools: the ladder's one line says "no school stands" (case-folded) | schools: no school is one line, with no bar of a stage; schools wide: ... the line says no school stands |
| 660-665 | books: no school and nothing spent is ONE line, and no picture; books wide: ... | moved | the sheet by the door; `pictures() == 0` becomes `picturesBelow("Overview") == 0` (the sheet's figures row draws two canvases of its own); the overview's money line is also that one line | books: no school and nothing spent is ONE line, and no picture (below the sheet's tabs: ...) |
| 669 | books: the founding schools with nothing billed yet are ONE line ..., not that no school stands | moved | split: the overview's money line (one line, no "no school stands"), and the sheet (one line, no picture below its tabs) | overview: the founding schools with nothing billed yet are ONE line ...; books: ... and no picture (below the sheet's tabs: ...) |
| 692 | overview: a build button for each stage and each school somebody would come to (4), none where nobody would | moved | a stage has its Build only while it is the narrowest and short (none while all are served); an unbuilt school somebody would come to has one in the ranked rows, the most the group draws is ServicesScreen.WOULD_COME_ROWS (4: PanelBench.wouldComeRows()); where nobody would, the school is in the group's one line as "nobody" | overview: a build button for each school somebody would come to (n of m, the most the group draws is 4), none for a stage that is served and none where nobody would; ...and each school nobody would come to is in the group's one line, as "nobody" |
| 694-699 | ladder: every stage is served, so it does not say it is held up (and wide, and ladder wide: its table marks no stage) | moved | "Basic ladder" is Schools, same conditions (the fold "education:ladder" is on Schools) | schools: ...; schools wide: ... |
| 703-706 | college: somebody would come, so it has its build button, and the seat's price is in the first card, above the sentence | moved, one part retired | After school's rung: Build and "N would come" (CityNeeds.wouldCome()), and the seat's price is the step's own (SchoolingLadder.Row.fees()). RETIRED: "above the sentence" (the page is rungs, there is no sentence) | after school: the college somebody would come to has its Build and says how many would come (...) and its seat's price (...) |
| 708-711 | university: nobody would come, so it says so first and has no build button | moved, one part retired | the university's rung says "not built · nobody would come" with no Build (asserted over the words between its name and the next rung's). RETIRED: "first" (no card with a sentence above) | after school: the university, which nobody would come to, says so and has no Build in its rung |
| 712-714 | university wide: no build button in the card, only the head's own ... | moved | after school wide: the same Builds, and the page's own head Build besides (wanted + 1) | after school wide: the same rungs, the college's Build and the university's none (and the page's own head Build besides) |
| 717-725 | professions: the seat's price stands once; ...and so does what the gauges are, and each of the four says it is not built once; wide copies | moved, one part retired | the professions are rungs: each says "not built" once (counted against the model's own unbuilt, nobody-would-come courses, which contain the four), "The city has not built one" is said nowhere, the seat's price is a rung's own and stands once to a step with a course. RETIRED: "what the gauges are stand once" (GAUGES_WORDS is under each unbuilt course inside the fold "each course: why that many and not more", shut by default: no page rule left) | after school: the seat's price stands once to a step with a course; after school: each school that stands nowhere and nobody would come to says it is not built, once; after school wide: ... |
| 728-735 | books: the statement says "<line>" with no click (8 lines); the chart is above the statement; books wide | moved | the sheet by the door, wide; "Net cost to the city" is worded by the net's sign (CHECK fix: Net surplus where the tuition is more than the cost); 3 more lines | books wide: the statement says "<line>" with no click; ... |
| 744 | overview: the college's ring says what the model serves of it, and it is no longer a row of "not built" | moved, one part retired | the overview lists only what is not built; a built college is a rung ("built") of After school with no Build and no "would come". RETIRED: the served ring of a built school (no page of Education draws it: Build and NEEDS YOU do). The "not built" count moves to After school against the model's own count | overview: the college is no row of the unbuilt schools any more, and the one line of those nobody would come to does not name it; after school: a college that stands says built, ...; after school: the schools nobody built and nobody would come to are the model's (n) and each says not built once |
| 752-753 | overview: a stage is short, so the strip says what holds the ladder up, naming it | moved | no strip: the head's sentence names the stage ("High school has no seat for any of its ... The ladder is as wide as its narrowest stage") and the alarm names it with its Build | overview: a stage is short, so the head's sentence names the stage ...; overview: ...and the alarm names it ... |
| 754-760 | ladder: ...and so does the page's heading; ladder wide: ...; ...its table has the narrowest stage in its verdict's colour | moved | the stages' heading is Schools' "Seats, stage by stage" hint | schools: ...; schools wide: ... |

### SchoolingPageCheck and SchoolingProbe (WG3/WS2): Policy > Wages > The ladder is After school

The ladder's page moved; SchoolingProbe.differences() now reads ServicesScreen.rungFacts()/rungScale() (the page's own drawing inputs, extracted from
ServicesScreen.rung() so the probe can read them without a window; the same strings and numbers the rung draws), not PolicyScreen.schoolingBars (removed with
SchoolingBars: nothing else read them; Pieces.ScaleRow and the rest of PolicyScreen's imports stay, other pages use them).

| old assertion | moved / retired | new |
|---|---|---|
| "Wages navigation does not expose the ladder" (POLICY_WAGE_PAGES contains "The ladder", lengths equal WAGE_ICONS) | moved | Education lists After school, Policy > Wages does not list "The ladder", and the Wages pages and icons are still one to a page |
| not one bar and one detail row per qualification | moved | one RungFacts per qualification of the model's ladder (the loop is over the model's rows, the page draws one step to each: ServicesScreen.qualificationGroup) |
| bar shape: two runs | moved | the bar is two runs, left (what is left of the pay after the course) and cost (what the course costs of it) |
| paid bar differs from model (paid run from zero with amount paid, not hollow) | moved | left + cost == Row.paid() (tolerance 1e-10), left == max(0, afterCost) |
| after-cost bar differs from model (end == afterCost with its sign, hollow, amount == abs(afterCost)) | moved | the figure at the bar's end is Row.afterCost() with its sign, the bar's left never goes under nothing and is 0 where afterCost < 0 |
| bar clipped by scale | moved | left + cost <= rungScale(view) == the longest paid (1e-6 floor) |
| posts, holders or verdict differs from model: contains people(SchoolingLadder.posts(row)) + " posts", holders, verdict.words() | moved, the figure of posts changed as the batch's CHECK fix says | the posts a step says are People > Work's (PopulationManager.staffablePostsByBand() of the band, a licence's own getJobs()), singular "post" at 1; holders and the verdict (struck on SchoolingLadder.posts(), the ladder's standing posts) as before; the verdict is compared as the model's enum, not its words |
| course costs differ from model (months, fees, wages forgone) | moved | same, and "no course" where it has no months |
| wage-walk tick differs from model | RETIRED | the new bar draws no tick (the old bar's tick showed where a job's wage is walking, Run/Tick of Pieces.ScaleRow); there is no tick to compare |

SchoolingPageCheck's fixture was widened, never narrowed: four holders of every licence (so People > Work's open posts differ from the ladder's
standing posts, and the moved posts assertion can tell them apart; with none the two were always equal), a "fixture:" line saying so, and a fourth
scenario where only licensed jobs have posts (a licensed job is no prospect of a degree: the ladder step says "No posts here" where People > Work
still counts them open). The first three scenarios and every assertion on them are as they were.

### Section 7: Services > Utilities

| old line | old label | moved / retired | reason | new label |
|---:|---|---|---|---|
| 1205 | "overview: the first figure is that ring, its note is the story's, and the unserved figure is red" | moved | no row of four figures: the head's POWER companion holds the ring (b.stylesOf: not green over a short power), the story's words (p.note()) are said by the power card (saying >= 1), no "served, enough at the peak hour" on the whole page (stronger than the figures row); the unserved figure red is its own assertion (UNSERVED companion's style is BAD) | overview: the head's POWER is that ring, its words are the story's (the card says them), and the head's figure is not green over a short power; ...and the head's UNSERVED is red (...) |
| 1208 | "...and the dispatch's head says how much of the load asked was delivered, as the card does" | moved | the dispatch card is gone; the head's sentence says it ("the wires carried 40% of its load: N MWh went unserved.", from getEnergyRatio() and getUnservedKwh()) and the card still says p.words() | ...and the head's sentence says how much of the load asked was delivered (UtilitiesHandler.getEnergyRatio(), getUnservedKwh()), as the card does |
| 1210 | "overview wide: the same story - the head, the card's words, no \"enough\" over the power" | moved | same label, condition on the head's sentence (b.says(delivered)) and the card's words, plus the whole-page "no enough" test | overview wide: the same story - the head, the card's words, no "enough" over the power |
| 1160 | b.open(page); | moved | services-utilities-books is no page: the sheet is opened by its door and wide, so the panel and wide statements are one: no word of the road on the sheet (and the loop gains power and water pages: new) | services-utilities-books (by its door, opened wide): no word of the road |
| 1171 | "books: the statement says \"" + line | moved | the six lines are on the wide sheet by its door; "Sales" is renamed "Sales to business" (the books lead with the outside figures); "Net income" stays as the sum line; 4 new lines added | books: the statement says "<line>" with no click (Electric power, Sales to business, Wages, Net income, Both together, Staff turnout, + Net income, outside the city, Water, Revenue, Payroll) |
| 1173 | "books: the bars are named the same | moved | same condition, on the sheet by its door | same label |
| 1176 | "books: power that bills load and sells nothing | moved | same condition, on the sheet by its door | same label |
| 1178 | "books wide: the same lines, the sum of both | moved | same condition, on the sheet opened from Wide's own overview (the panel's door already opens it wide) | same label |

### Section 8: Services > Safety

| old line | old label | moved / retired | reason | new label |
|---:|---|---|---|---|
| 1254 | "overview: the Police ring is one reading | RETIRED | the page has no ring for the police (mockup 8: one supply bar "The police" and the Build); the ring is Build's own card's and is asserted where Build is (BuildScreen); nothing to compare on this page | (none) |
| 1256 | "overview: the figure on the page is in that tone" | moved | the figure is the head's big figure (the month's crimes), in the crime verdict's warning tone; the old figure (the rate a year per 100,000) is the sheet's and the head's sentence | overview: the head's big figure is the month's crimes (Crime.getCrimes(), ...), in the crime verdict's warning tone |
| 1267 | "the officers on shift are the month's " | moved | no figures row: the head's POLICE COVER companion says "N on shift" and the police group's line; the Police page is the overview (its old door is opened by b.openServices("Safety","Police")) | the officers on shift are the month's N in the head and on <page>, nowhere another number (x2) |
| 1277 | "prisons: no prison is exactly ONE line | moved, one conjunct retired | no Prisons page: no prison is said once, by the alarm "N caught this month, and let go: no prison stands" (Crime.getNotHeld()), nothing else of prisons (no BY MONTHS SERVED, no staffed cells, no fractions). RETIRED: "no picture on the page": the page has its own pictures (the reasons' bar, the police bar, the tiles), so a count of zero is no longer a property of the page | overview: no prison stands: the page says it once, in the alarm that counts the caught let go (...), and nothing else of prisons |
| 1280 | "prisons wide: the same one line | moved | same, wide | overview wide: the same one alarm and no chart of zeros |
| 1287 | "the founding constabulary's words stand while | moved | "in the first row" becomes the police group's sentence (b.says(founding + ".")) and the head-of-group count; the kpis note and foundingShort kept; the figures row's foundingShort is on the sheet (new) | the founding constabulary's words stand while the police cost 0 and officers are on shift, in the police group |
| 1292 | "books: no police station and no prison is ONE line | moved | the sheet by its door ("The books, wide"); "no chart": picturesBelow(the one line) == 0 (the sheet's figures row above it draws canvases of its own); also said once on the overview's bill | books: no police station and no prison is ONE line, with the constabulary said in it, and no chart; overview: nothing spent is the bill's ONE line |
| 1294 | "...and what crime took is still there | moved | the sheet by its door | same label |
| 1299 | "police: the forecast of one more station | moved, one conjunct retired | the forecast is the model's (Crime.oneMoreStation()); kept: it is on the page once and beside a Build button (the chip "A station: a -> b" within 60 px of one), and its words are the model's figures. RETIRED: "b.buildButtons().size() == 1" - the page now has the alarms' Build buttons too (cells, homes) beside the police's | police: the forecast is the chip "A station: ..." on the page once, beside a Build button; police: the forecast's words are Crime.oneMoreStation()'s figures |
| 1302 | "police wide: the forecast is in the officers' card too | moved, one conjunct retired | same, wide; the count of two Build buttons retired for the same reason; !fractions() kept | police wide: the chip is on the page too, once, beside a Build button |
| 1315 | "books: the police cost is a chart | moved | the sheet by its door | same label |
| 705 | "books wide: the same" | moved | the sheet by its door | same label |
| 1331 | "prisons: the cells and the cells needed are one supply bar | moved | no Prisons page: a prison standing, its group is on the overview; same condition | overview: the cells and the cells needed are one supply bar, and the page says the spare (...) |
| 1334 | "prisons wide: the spare is said too" | moved | same, wide | overview wide: the spare is said too |

### Section 9 (Infrastructure), the loop over Services' books

| old line | old label | moved / retired | reason | new label |
|---:|---|---|---|---|
| 1521 | <page>: the roads' upkeep is not said here, in the panel; <page> wide: nor on the wide page (page = services-utilities-books, services-health-books) | moved | both pages are gone; each sheet is opened by its door ("The books, wide"), wide, and from Wide's own overview; same two conditions | <sheet> (by its door, opened wide): the roads' upkeep is not said here; <sheet> wide (from Wide's own overview): nor on the wide page |

### KeptCheck

Old lines are those of KeptCheck.java and KeptBench.java at HEAD (dc2e72c51). The baseline run of HEAD's
KeptCheck with only this slice's SankeyCheck change (on the gate box) was green but for two lines: the known paper
fixture (docs/notes/known-reds.txt) and the one below that is RETIRED here. Most of the old assertions below still passed on the new page *because
the field or fold they set no longer drew anything* (householdPerFamily, the "matrix" fold): a pass with no subject, so they are moved to what the
page has, not left to pass.

| old line | old label | disposition | reason | new label |
|---:|---|---|---|---|
| KeptBench 5827, 5835-5845 | `householdView("One household")` / `householdViews()` set `PeopleScreen.householdPerFamily` | moved | the One household / All of them strip went into the matrix (UX20); the page's one two-way view is Left over \| Months of cover (`coverView`); `householdViews()` now names those two and `householdView()` sets `coverView` | every "the view ..." choice below |
| 1852 (panel) | "the view One household" / "the view All of them" (Household money in the panel, pageReshapedCaused 84) | moved | the same two choices, now the matrix's two views | "the view Left over", "the view Months of cover" |
| 10346 | "the view One household", "the view All of them" (section 84) | moved | same | "the view Left over", "the view Months of cover" |
| 10347 | "the view One household again" | moved | same | "the view Left over again" |
| 10352 | "the view All of them with the first cell open" | moved | same | "the view Months of cover with the first cell open" |
| 10355 | "...and the books beside the grid again (the page full width)" set the view One household | moved | same | same label, sets Left over |
| 10587 | tooltips: "Household money, all of them" (89, kp7Tips) | moved | same; the tooltips of the cells in the cover view are 158, in Left over 164, all kept | "Household money, months of cover" |
| 10970-10971 | nothing set on a quiet redraw: "Household money, the view All of them with the first cell open" (92) | moved | same | "Household money, the view Months of cover with the first cell open" |
| 10949 | nothing set: "Household money, the view <v>" for each of householdViews() | moved (by the list) | follows householdViews() | "Household money, the view Left over / Months of cover" |
| KeptBench 1136, KeptCheck 1841-1843 | "People's fold matrix / outside / ladder / professions / posts opened ... closed" (People in the panel, 82) | moved | those folds are gone: the matrix is Household money's, the ladder, professions and posts are inside Wide's `today-work`, the five tiles inside `today-outside`; Wide's page now folds each old card under `today-<group>` (PeopleScreen.today()). `KeptBench.PEOPLE_FOLDS` is the seven new names; the choices are made in the panel and drawn by the "People wide" choice after them, as before | "People's fold today-who opened" ... "...and today-vitals closed" |
| 12056, 12059 | "the households' matrix opened / closed" (section 4) | moved | the matrix left People; what is left of "every shape by pay tier" is the `today-homes` fold | "the homes fold (every shape by pay tier, where the households' matrix was) opened", "the homes fold closed" |
| 12057, 12060 | "the skill ladder's table opened / closed" (section 4) | moved | the ladder is inside `today-work` | "the work fold (the skill ladder's table, the professions and the posts) opened", "the work fold closed" |
| 10556 | hover on Household money: "the limitCell under the pointer keeps its look across a kept redraw, and loses it when the pointer goes" (and the "door" line beside it, which was always "not checked") | retired | the head is the head card (`moneyHead`): its companions are figures, not doors, so the page has no vitals cell that is a door; a probe of the page: its only nodes with a mouse-entered look are the panel's two tabs, WHO GOES SHORT's rows and the segment bars, none of which is the subject, and the matrix's cells and tier heads have a hand cursor and a tooltip, no look (their tooltips are kept: 89's tooltips half, 164 of them, unchanged and green) | none |
| 10572 | "Household money: a limitCell was found on the page of this city, to put the pointer on" | retired | the baseline's one red from the redone page (a premise of the retired line above) | none |

Kept as they were (they pass on the new page with their subject present): section 19's "a month landing on People starts the headcount's count-up exactly at
the rungs countsUp() allows" (the head count is the head card's second label, KeptBench.livingHere()), sections 1 to 3's People signatures, pixels and
counts, 82 to 84 for Household money's cells (`householdCells()` opens each family cell's books, and the tier keys are in the new section), 92's
nothing-set lines, and "the open cell's books sit beside the grid at the full width and under it at 1000 wide".

`householdPerFamily` itself is NOT removed from PeopleScreen: nothing in PeopleScreen reads it, but `PanelBench.others()` (L869, a multiplier that is always 1)
and `PanelBench.perFamily()` (L969, no caller) read it and `NewGameCheck` L1735 names it in its windows list; PanelBench and NewGameCheck are not this
slice's files. KeptBench no longer writes it. The next slice that may touch PanelBench and NewGameCheck can delete the field, its comment (stale:
"whether the per-tier table shows one family or the whole city") and those two reads.

### KeptCheck, Services (harness H-K1)

Old lines are KeptCheck.java at b476897b3 (before the slice). Each row is the same assertion on the new page, or retired where its subject is gone.

| old line | old label | disposition | reason | new label |
|---:|---|---|---|---|
| 1887-1895 | "Health, X: the fold health:K opened / closed" (`SERVICES_FOLDS`, Health's five pages) | kept, widened | the five pages and their statement folds stand; the fee folds they now carry (health:fee:general, CHILDCARE, SENIOR, death) are added to each row | "Health, General care: the fold health:fee:general opened" and so on, same sentence |
| 1891 | "Education, Basic ladder: the fold education:ladder opened / closed" | moved | the basic ladder is Schools' (`ServicesScreen.homeOf`); `servicesFoldStands` still asks `noBasicStands()` | "Education, Schools: the fold education:ladder opened / closed" |
| 1891-1892 | "Education, College / University / Professions: the fold education:COLLEGE / UNIVERSITY / professions ..." | moved | the three are After school's; its one fold is `education:courses` ("each course: why that many and not more") | "Education, After school: the fold education:courses opened / closed" |
| 1893 | "Utilities, Overview: the fold utilities:power / utilities:water opened / closed" | moved | the statements are on Power's and Water's own pages (the Overview is the one picture and the bill); Power also has the dispatch fold | "Utilities, Power: the fold utilities:power / utilities:dispatch ...", "Utilities, Water: the fold utilities:water ..." |
| 1894 | "Safety, Overview: the fold safety:causes ..." | kept | Safety is one page; the reasons table still folds on it | same |
| 1894 | "Safety, Police / Prisons: the fold safety:police / safety:prisons ..." | moved | both are the Overview (`homeOf`); `servicesFoldStands` still asks `noPrison()` | "Safety, Overview: the fold safety:police / safety:prisons opened / closed" |
| (from `KeptBench.servicesPages()`) | the page choices "Education, Basic ladder / College / University / Professions / Books", "Utilities, Books", "Safety, Police / Prisons / Books", "Health, Books" (section 27, cityInThePanel, the hover sweep L2618, the nothingSet sweep L11328) | moved | the list reads the new pages by itself; each Books tab went with "The books, wide" (a hidden page), held by the new `ux20Services` | "Education, Schools", "Education, After school", "Utilities, Power", "Utilities, Water"; "Services wide, Health, Books" and the same for Education, Utilities and Safety |
| 10365-10369 | section 101: "each kind of school that hosts research and stands has its research posts line ..." and "...and no other card has one ..." | retired | the redone Education has no "Research posts" line on any card: its posts are the ladder's and People › Work's, its schools' figure "openings for graduates" (`ServicesScreen.postsWords`) | none (the `schools` fixture line it read went with it) |
| 10370 | "Services, Education in the town (the schools' research posts)" (`nothingSet`) | moved | the page (Education's Overview) stands; only the label named the research posts | "Services, Education in the town (the Overview)" |
| 10371 | "Services, Education in the town" (`monthsAgainstNew`) | kept | the page stands | same |

The slice mended one red in the page, not in the assertion: B1's "Health, Overview: the redraw and the next equal a page built new".
`ServicesScreen.careCard()` built the "Build for it" pill in the card's own scope ahead of the name row, so in a month the care was met
the name row took the pill's Row, still dressed as the pill (13 px taller). Kept hands nodes back by their order in a scope. A conditional
door is now a scope of its own (`Kept.scope("build", ...)`): in `careCard()`, the burial ground's door (Death care) and the no-prison
card's (Safety). target/ux20/K1's HkAll: 0 of 96 pages differ after it (panel and Wide, the books sheets too, three months).

### BooksPanelCheck (slices D1, D2; harness H-D)

Old lines are BooksPanelCheck.java at a021c32b2. D1 left 5 reds by design and D2 10 (target/ux20/D1-books.md, D2-books.md); H-D rewrote
the 15 and retired 1. None loosened: each asks the page for the model's figure where the page now says it.

| old line | old label | disposition | reason | new label |
|---:|---|---|---|---|
| 349 | ...the gain on its own paper a step of it | moved | the bridge's lines left the card for the fold "the bridge, line by line" (shut); the counts line keeps EARNED, SURPLUS, BANKED and the three largest steps as chips. The check opens the fold, reads the step (still -CUSTODY) and shuts it | "...the gain on its own paper a step of it, in the bridge's fold" |
| 450 (x2) | Revenue / Spending: the Overview's ring says so | moved | the two rings are gone (ids gov.ring.* with them); THE BUDGET, THIS MONTH's key says "$X taken in", "$Y paid out" | "Revenue / Spending: the Overview's head says so" |
| 452 (x2) | Revenue / Spending: and its bar (Taken in / Paid out for $X) | moved | the two bars are gone; THE MONTH, AS A FLOW's head says "$X in, $Y out", the accounts' totals | "Revenue / Spending: and its flow card's head" |
| 404 (x4) | the output's CONSUMPTION / INVESTMENT / GOVERNMENT / NET EXPORTS is the accounts' | moved | no gov.part.* card: the four are tiles of sectors.economy.tiles (m() of the getter; s() for net exports, a true minus) | "The economy's Consumption / Investment / Government / Net exports tile is the accounts'" |
| 407 | the page's figure is GDP | moved | no gov.gdp: sectors.economy.figures "THIS MONTH \| $X" and sectors.economy.year "$X this month" | "the page's figure is GDP: this month's, in the year's line and the figures" |
| 416 | the bar's key has the four parts | moved | sectors.economy.bar: names in lower case, m() of each, no plus sign | same label |
| 417 | what is past the bar's mark is the parts below nothing; no part is below nothing, and the bar has no mark | moved | "GDP $x ends at the mark: $y past it" is now the key's "the tick: GDP, $x" and the line "The bar runs $y past the $x: ..."; both only while a part is below nothing | same labels |
| 518 | a click on the top strip's GDP opens Government's Output | moved | it opens Sectors › The economy; `BooksBench.showing()` says "showSectorMenu\|The economy" | "...opens Sectors' The economy" |
| 520 | ...which says the month's GDP | moved | sectors.economy.figures and .year, not gov.gdp | same label |
| 524 | ...and from Government's own Overview | moved | it lands on The economy | same label |
| 79 (section 6) | "Government's Output fits" and "...with its N folds open fits" | retired | GOV_PAGES' copy named "Output", which opens the Overview now, so both passed on the wrong page | The economy's own fit checks, panel and wide; "the pages walked are the tab's own three" (GOV_PAGES = `BooksBench.govPages()`) |

Added beside them: section 4's doors to The economy from Government's AGAINST THE ECONOMY and from Finances' debt against output (wide).
Unchanged and passing on The economy: 406 "the four parts are GDP" (model getters only) and 519 "...beside the map". By design and never
red: the central bank's box is one line (`centralLine()`); its "Printed this month / since founding / Repaid this month" rows and the
arrears by line left with it.

### GovernmentViewCheck and SankeyCheck (harness H-D)

Nothing moved or retired. GovernmentViewCheck section 6 (`withoutNonTax()`) and SankeyCheck section 3's government flow
(`GovernmentFlow.of`, on both cities and a deficit month) are new.

### KeptCheck, Government and The economy (harness H-K2)

Old places are KeptBench.java and KeptCheck.java at dfcf67280.

| old place | old label | disposition | reason | new label or place |
|---|---|---|---|---|
| `KeptBench.governmentFolds()` | the fold "output" (Output's "how many months are recorded") | retired | the fold left with the page; the months recorded are in The economy's hero when the year is annualised, and nothing folds | the list is the six folds the three pages hold; `governmentAllFolds()` adds "bridge lines" (the Overview's "the bridge, line by line") for the new sections |
| KeptCheck.governmentChoices 8065-8069 | `here = (f.equals("output") && p.equals("Output")) \|\| ...` | retired | the key and the page are gone; the term was dead | the other two terms (Overview's treasury, Spending's debt) as they were |
| KeptCheck.governmentChoices | "Output page", "Output: fold treasury / debt / output / bridge:0 / bridge:1 / claims / ways back opened" and "closed", "Output: every fold and line open / closed" | retired | `governmentPages()` is Overview, Revenue and Spending; the loop makes no Output choice | the three pages' choices unchanged; Output's figures are The economy's, held by the new `ux20Government` |
| the same loop | "Overview / Revenue / Spending: fold output opened / closed" | retired | "output" is not in `governmentFolds()` | none (no page has the fold) |
| cityInThePanel | "the Government Output page in the panel" (`pageKeptCaused(..., 49)`) | moved | the page is The economy | "Sectors' The economy page in the panel" (same sweep, same 49) |
| loops of `governmentPages()` (8493, 8507, 8518, 8585, 9856, 9948) | one choice or section per page | kept | three pages now, from the list | unchanged |
| kp6Government (section 71), the deficit fixture | "the central bank's printing and the arrears owed cause the cards they are meant to (CENTRAL BANK lines N, OWED AND UNPAID lines N)" | moved | the Overview says both in one line, `centralLine()` ("Central bank · owes $X of a $Y ceiling (N months of revenue) · $Z owed and unpaid"), drawn where `showsCentralBank()`; the markers are "Central bank · owes" and "owed and unpaid", the condition the same | "...cause the line they are meant to (central bank lines N, owed and unpaid lines N)" |
| kp6Hover (section 80) | "the Government Overview: a ringKeyRow was found on the page of this city, to put the pointer on" | retired | the rings and their key rows (`Pieces.ringKey`) are gone: the month is a SankeyPane | none |
| kp6Hover (section 80) | "the Government Overview: a bridgeRow was found on the page of this city, ..." | moved | the bridge's rows are inside the fold "the bridge, line by line" (key "bridge lines"), shut as the page opens; the look is taken with it open | same label; `hoverKP6(..., bridgeOpen, "bridgeRow")` |

Added, not moves: KeptCheck.sectors section 47, "Sectors' The economy page" (`pageKeptCaused(..., 47)`); `ux20Government`, `ux20Held`,
`ux20Flow`, `ux20Chart`; FrameCheck section 5's `economyPath` (Government's door "The economy", two crumbs, the last no door, Back to the
Sectors list). H-K2 moved or retired nothing in FrameCheck. Section 48's `pageShows` was not added for The economy (see Mutations).

### Restated by hand (P1, dfcf67280, and after H-K2)

| file:line | old label | new label | why |
|---|---|---|---|
| PanelPagesCheck:475 (section 5) | "overview: the head's THE BILL is the net the books say, in the sign they say it (Healthcare.getNetCost(), ...)" | "overview: the head's THE BILL is what health costs the city as spending (Healthcare.getGrossCost(), ...), as Education's and Safety's" | P1 made Health's head bill the gross, as Education's |
| PanelPagesCheck:478 (section 5, new) | none | "overview: ...and under it the net by its sign (Healthcare.getNetCost(), "...")" | the net stays on the page under the bill, worded by its sign, so the old line's figure is still asserted |
| PanelPagesCheck:2114 (section 11, panel and wide) | "people: the idle alarm's door "Schools" lands where it mends", landing on Education's Overview (`PanelBench.overviewPage()`) | same label, landing on Education › Schools (`EDUCATION_PAGES[1][1]`) | slice B2 sent the door to Schools; the idle alarm first stood in the check's city at 0.9.272, so the old landing had not been run against B2's door |
| FrameCheck:772 (section 12) | "a scroll the player makes between months is theirs", at `SCROLLED + SCROLLED / 2` (360 px) | same label, at `SCROLLED / 2` (120 px) | People (mockup 1) is about 680 px shorter; its run at the laptop window is 311 px, so a scroll to 360 px stops at the foot (311.2 px) and the foot rule carries it on a month (379.2 px): target/ux20/F1/probe-run.txt. Main and the base are green at 360. The new place is still the player's own, not the foot |
| MoneyWordsCheck:562 (section 3, both stages; dry run 1) | "the page names Young adults" (and Established adults): the word "Young adults · 18-34" | "the page names Young adults, its band headed YOUNG ADULTS beside 18-34": one row of the page holds both labels | the matrix heads a stage's band in capitals with its ages beside it (`PeopleScreen.bandHead`, mockup 3), no longer one label; the name and its ages are still asserted together, in one row |
| MoneyWordsCheck:577 (section 3; dry run 1) | "both former tiers are named on the page": each `RetiredHousehold.label()` ("..., formerly College") a word | "both former tiers are named on the page, each its own retired cell": a word that opens with each label and a line break (the cell's tip, `PeopleScreen.otherTip`), and both tiers' column heads (`HouseholdAccounts.getRowLabel`) | main gave each former tier a row named by that label; the matrix gives the shape one row and each former tier the cell in its own column. The label is still on the page, now at the head of its cell's tip, and the column it sits in is named too |

## Mutations

Each new or rewritten assertion was shown red by a scratch edit: a copy of the source compiled into a scratch directory put first on the
class path, the tree never edited (H-A1 edited in place and put the files back with `cp`, `cmp` byte for byte). Drivers and logs are in
target/ux20/ (H-*-mutations.md name them). "yes": red under the mutation.

### H-A1: PanelPagesCheck 11 and 12 (People, Household money)

| assertion | mutation | red |
|---|---|---|
| people: the head's HOUSEHOLDS is FamilyModel.totalHouseholds() | headCard: `totalHouseholds() + 1` | yes |
| people: the idle alarm's door "Schools" lands where it mends | alarmDoor: "schools" opens Health | yes |
| people: the group WHO LIVES HERE is headed by its icon | whoGroup headed by Icons.HOMES | yes |
| people: the care line says the four rings Services says; Childcare's ring is the model's | careLine: childcare's figure is General care's | yes |
| people: "light the homes on the map" lights exactly the buildings with a housing recipe | lightHomes takes those with none | yes |
| people: the EI dial's door opens Policy › Promises › Out of work | the door opens Promises › Health | yes |
| icons: every FamilyStructure has an icon from Icons.ofShape | ofShape(SINGLE_ADULT) empty | yes |
| household money: the head's GOING SHORT is getHungerRate(); the five figures in order | GOING SHORT ends in "!" | yes |
| household money: every tier with earners is a column headed by Icons.ofTier, its name and wage | tierHead's icon Icons.POPULATION | yes |
| household money: the two bands' cells are the month left over; in Months of cover, monthsOfCover(..., stage) | familyCell + 1; cover taken with no stage; NEVER_SHORT "never" | yes (each) |
| household money: the retired row, the "every household" foot, each outside tile are the model's | retiredCell, footCell, outsideTile + 1 | yes (each) |
| household money: a click on a tier's head opens that tier's flow (HouseholdFlow.ofTier) | the click opens the next tier | yes |
| household money: "The statement" says every line of statementFor() and feePartsFor() | "Healthcare and school fees" + 1 | yes |
| people: the alarms stand worst first and the page draws the worst three | the sort reversed | no on the young town (every alarm amber); yes on the 1900 city, where the assertion now runs (HA1-mut2.txt) |

Not shown red: "stays Months of cover across a month" (not mutated: it would need a hook in the clock's redraw); the foot row's "never $0
under a tier with no earners" (this town has no such tier; true to the model, it goes red on a city whose retired came from a tier nobody
earns in now); "Nothing needs you here" (no fixture city is free of every alarm).

### H-A2: SankeyCheck 3 (the household flows), KeptCheck ux20Kept

| assertion | mutation | red |
|---|---|---|
| household flow: the fees node is fees(), its seven parts feePartsFor()'s; foot() empty | HouseholdFlow.of: the fuel part 0 | yes |
| tier flow: the fees node is the row's seven parts; it ends in the row's disposable and vouchers less spending and the four parts | ofTier: home fuel + 1; pensions + 1 | yes |
| refused() empty; every tone a Palette colour (so common()'s laws run on these flows) | the wages-to-tax band negative; a tone "NOPE" | yes |
| every household's flow ends in statementFor().left(); the flows drawn for the city's cells and tiers | left() + 1; the left-over node keyed "kept" | yes |
| People: the head card, the six groups, the alarm rows the same nodes every month; the page has its head, alarms and six groups | scopes keyed by the month; WORK titled "Jobs" | yes |
| Household money: the matrix's grid children the same nodes; it stays on Months of cover, its chips the same buttons | a new Label each draw; coverView reset on a month; the head's scope keyed by the month | yes |
| the books: the flow pane the same pane, the card the same node, the switch held on The statement | the pane's and the books' scope keyed by the month; statementView reset | yes |
| the zoom put by hand held, the camera never reset, and as put back on The flow | the camera reset every draw; on a new month | yes |
| the figures are the new month's: the page and the statement equal a page built new | matrixCell keeps its first text; the total alternates "!" | yes |
| the switches light what is put (Left over, Months of cover, The flow, The statement) | each switch always lights one side | yes |

Not shown red: the layout law on its own (the same common() call as the tone law, which went red); the parking part (0 in every cell of both
cities; the fuel part was used); the premises ("fixture: ... a family cell and a tier", "with cells that say something", "the card and a
SankeyPane are on the page"), red only when the page has nothing.

### H-B: PanelPagesCheck 5 and 6 (Health, Education), SchoolingPageCheck

| assertion | mutation | red |
|---|---|---|
| Health's head: OFF SICK, BURIAL GROUND, THE BILL, BACK IN FEES the model's | H1-H4 | yes |
| a care is an alarm with its Build exactly while short | H5: an alarm while enough | yes |
| the bill is the last line, its wages, buildings and fees the books' | H6 (with a fixture where wages and buildings differ) | yes |
| the four care pages' heads are the model's | H7-H10 | yes |
| "The books, wide" opens the sheet wide; its lines; the old door Health › Books lands there | H11 hiddenPage() false; H12 no widening | yes |
| people: a full ground with the ovens at 90%: the care line and the alarms | P1: the filling alarm's figure at half | yes |
| each step its own seat's price; the household's and the city's shares | E1, E2 | yes |
| College's posts are People › Work's; "openings for graduates", never posts | E3, E4 | yes |
| the money line's gross bill, tuition and net by sign; the sheet's net worded by sign; the tuition back the households' share | E5, E6, E7 | yes |
| the old doors College / University / Professions land on After school | E8 | yes |
| the heads' companions (Education, After school) and After school's big figure | E9, E10, E14 | yes |
| a Build for each school somebody would come to, none where nobody would; the university says nobody would come | E11, E12 | yes |
| a short stage named in the head's sentence | E13 | yes |
| the strips: Health's five pages, Education's three, no Books tab | C1, C2 | yes |
| UNBURIED; schools that cost nothing; the rungs' facts; a built college "built"; the unbuilt list | C3-C7 | yes |
| Policy › Wages has no "The ladder", After school has it | C8, C9 | yes |
| the pages' own doors; every word fits, panel and wide, both windows | D1 homeOf falls to the overview; D2 the big figure at 300 px | yes |
| SchoolingPageCheck: two runs, left + cost = paid, the end figure afterCost, the scale the longest pay | R1, R4 | yes |
| SchoolingPageCheck: the posts People › Work's, the verdict on the ladder's standing posts; Wages without the ladder | R2, R3, R5 | yes |

Not shown red: "after school: each school that stands nowhere and nobody would come to says it is not built, once" in the panel (E12 turned
the sentence off; the wide copy went red, the panel label did not); the per-window `inPanel()` half of pagesFit's door label (no screen
mutation opens a page wide by itself).

### H-C: PanelPagesCheck 7 and 8 (Utilities, Safety), CrimeCheck

| assertion | mutation | red |
|---|---|---|
| Utilities' head: POWER DELIVERED, UNSERVED (and red), THEY EARN, WATER, POWER (not green over a short power); the sentence's delivered share | U1-U5, U22, U23, U24 | yes |
| Power's and Water's heads (PLANTS, MADE, ASKED); what power earns; water's wages | U6-U9 (U9 with a fixture where wages differ) | yes |
| the strip's three pages, no Books tab; the old door Utilities › Books; the sheet opens wide; "Sales to business"; no word of the road | U17-U19, U21, U25 | yes |
| each book leads with its outside figure; the transfer one line in each book, $0 together; no transfer line without a sale | U10-U16 | yes |
| Safety's head: the crimes in the warning tone, POLICE COVER, TAKEN OFF, IN PRISON; the officers on shift one number | S1-S5, S24 | yes |
| the police group's line and chips; what it did; no prison said once, in the alarm | S7, S8, S9, S12 | yes |
| the forecast's words are Crime.oneMoreStation()'s; the chip once beside a Build | S10a, S10b, S11 | yes |
| the bill line; nothing spent one line; the founding constabulary in the police group; THE BILL with a station paid | S13, S14, S21, S6 | yes |
| the books' costs; what crime took | S16, S17, S15n | yes |
| Safety's strip one page; the old door Safety › Prisons lands on the Overview | S18, S19 | yes |
| CrimeCheck: the coverage and the crimes, now and with one more station; no forecast for a city nobody lives in | Ka-Kd | yes |

H-C-mutations.md names no assertion left unshown.

### H-K1: KeptCheck ux20Services, ux20Tabs, ux20ServicesPage, ux20AfterSchool

| assertion | mutation | red |
|---|---|---|
| each tab's chip, name, worst figure and dot the same nodes every month | M1, M10, M11: new nodes for Kept's | yes |
| each tab's figure says the new month's worst | M2: words cached from the first draw | yes |
| each part of Health's Overview the same node every month | M3: a group's scope keyed by the month | yes |
| the scroll where it was put; some page scrolled and was held | M4: `setVvalue(0)` after the page is set | yes |
| the fold toggles the same nodes, and stay open | M5 (open in even months only), M6 (a new Label) | yes |
| After school's switch lights the stage put and holds it | M7: the stage reset each draw | yes |
| each books sheet's parts the same nodes | M8: the sheet's scope keyed by the month | yes (all four sheets) |

Not shown red: "...and the page equals a page built new at each month" was not mutated in the narrowed run. The same assertion
(`againstNewHeld`) was red on Health's Overview before the mend above and is green after it.

### H-D: BooksPanelCheck 2, 4 and 6; SankeyCheck 3 (the government flow); GovernmentViewCheck 6

| assertion | mutation | red |
|---|---|---|
| Revenue / Spending: the Overview's head and the flow card's head say the totals | the head's and the flow head's figure + 1 | yes |
| the gain on its own paper a step of it, in the bridge's fold | the custody step's sign | yes |
| the flow closes on Surplus and its figure; the gains join by name | "Surplus" to "Kept"; "Exchange gain" to "Exch gain" | yes |
| EARNED, the budget tile, BANKED from opening to closing | each + 1; the opening for the closing | yes |
| each tax with a dial has its rate in its row, no non-tax has one | the property tax reads the profit rate; a non-tax row given a rate | yes |
| the taxes first, the non-taxes apart; together what was taken in; their heads | the order inverted; notTaxes() skips "Land sold"; the heads + 100 | yes |
| Spending's lines are BudgetLines'; a row for each with something; the empty ones one line | the first figure + 1; every row + 1; the separator | yes |
| Infrastructure's cost is EconomyManager's | + 1 | yes |
| THE DEBT: what is owed; the cash coupons; the wearing off only when something; the interest and what it comes to | owed + 100 (+ 1 hid in the rounding); coupons + 1; `if (true)`; the interest + 1 on the page and in NationalAccounts | yes |
| The economy's four tiles and each tile's parts are the accounts'; the four parts are GDP | a tile's getter wrong; the shops read rent; NationalAccounts' gdp + 1 | yes |
| the page's figure is GDP; the year a year of output | THIS MONTH + 1; the year x 2 | yes |
| the bar's key; what is past the mark | s() for m(); the tick's key never added | yes |
| who buys abroad: the three imports, the biggest first, the head their sum | the builders read food; the sort not reversed; the head + 1 | yes |
| the alarms stand by their conditions | `>=` to `>`, `<` to `<=`, the building alarm's figure reads GDP | yes |
| the doors to The economy: the top strip's GDP, Government's Overview, AGAINST THE ECONOMY, Finances' debt (wide) | openHeadline to the list; the door to Revenue; Finances' door to the list | yes |
| the pages walked are the tab's own three | GOV_PAGES gains "Output" | yes |
| Sectors' The economy fits, panel and wide | HERO_FIGURES_PANEL 220 to 900; HERO_FIGURES_WIDE 560 to 3000 | yes |
| SankeyCheck: refused() and foot() empty; each band its line's figure; it comes to getBalance(); SURPLUS or DEFICIT closes it; each door a GOV_PAGES page | the closing removed, swapped or not negated; revenue in column 2; bands x 1.1; doors "Output" | yes |
| GovernmentViewCheck 6: withoutNonTax() the taxes less the spending; it differs from the balance by the non-tax lines and the gains; below nothing in a month of no tax | returns getBalance(); its absolute value; notTaxes() skips "Land sold" | yes |

Not mutated: the three fixture premises (a month that kept money with gains; taxes with a rate and lines that are not taxes; the four ways
the two alarms can stand); The economy "with its N folds open" (the page has no fold); the deficit month's flow to scale in Palette's tones
(common()'s law). CHART_WIDE at 3000 alone is no fault the fit check sees: the chart's Canvas is clipped by its card.

### H-K2: KeptCheck ux20Government, ux20Held, ux20Flow, ux20Chart; FrameCheck economyPath; PanelPagesCheck's two P1 restatements

| assertion | mutation | red |
|---|---|---|
| Overview: the zoom put by hand held, the camera not reset; the page zoomed equals a page built new | G1: a new Camera each draw | yes |
| each part of the Overview the same node; the flow's SankeyPane the same pane, the only one | G2, G3: the cards' scopes keyed by the month | yes |
| the scroll where it was put, wide and panel; some page scrolled and was held | G4, G5: `setVvalue(0)` | yes |
| the fold toggles the same nodes, and stay open | G6 (a new Label), G8 (open every other draw) | yes |
| The economy wide: the chart the same TimeChart, card and width | E1: the chart's key keyed by the month | yes |
| The economy: each part the same node | E2: the tiles' scope keyed by the month | yes |
| The economy: the scroll held | E3: `setVvalue(0)` | yes wide; no in the panel (the page fits the window there: no scroll to lose) |
| The economy in the panel draws no chart | E4: the chart in the panel too | yes |
| "Sectors' The economy page": nine in ten of its nodes handed back each month (`pageKeptCaused(..., 47)`) | E6: the page's scope keyed by the month | yes |
| economyPath: two crumbs drawn, the last no door, Back to the Sectors list, the door again lands | F1 no crumb; F2 a door on the crumb; F3 the key "sector" | yes |
| PanelPagesCheck: Health's THE BILL the gross, the net by sign under it | P1: the old `-getNetCost()` | yes |
| PanelPagesCheck: the idle alarm's door "Schools" lands where it mends | P2: the door to Education's Overview | yes |
| `ux20Held`: "...and the page equals a page built new at each month" (Government's three pages and The economy, shut or open) | G7 a figure cached statically (inert: the built-new page read the same cache); G9 a figure keeps its first words; H-K3 `k3stale` a figure per page keeps the words it first had (Overview's balance, Revenue's and Spending's lead, The economy's year) | yes: G9 red on all 14 (H-K2 read the label line, and the FAIL stands at the end of the message's last line); H-K3 red on each page alone, both forms, shut and open, the other pages "0 differ", clean fails=0 |
| "Sectors' The economy page in the panel" (cityInThePanel, 49) | not run: its mutant needs the whole panel section | not shown (green in the full run) |

The gaps, as H-K2-mutations.md names them:
- (Closed by H-K3.) `ux20Held`'s "...and the page equals a page built new at each month" was thought green under G9: it was red on all 14
  lines; the label is printed before a multi-line message and FAIL ends the message. It compares the kept redraw with a page built new in the
  same month (`againstNewHeld`, a new `Kept.Pool`), so it catches state a redraw keeps in a node (words, a style) and not state outside the
  nodes both pages read (G7). A stale style alone was not mutated.
- The panel sweep's The economy (cityInThePanel, 49) is not mutated.
- Section 48's `pageShows` is not made for The economy wide. Its last fixture ("one figure made wrong on the kept page ($136M / $222M)
  parts its signature from the new page's") is green on the signature and red on the picture: the spoilt figure is the hero's year
  figure, a visible label, and the two pages' pixels stay the same to SHADE_LEVELS. Not a redraw fault (the kept page equals a page built
  new at each month, in signature and in pixels at 3 months); the cause was not found.
- E6's narrowed run also showed "a materials industry's picture (Wood Products): each month keeps nine in ten of the parts it had (168 of
  190)" red. Not The economy's, green in the full run: a narrowed-city effect, not looked into.

## The review's mends (REV-UX20, HOLD at 4c243c2e7; mended at 03532cb70)

- **P1, a retired cell's two views.** Left over printed the retired slot's statement (`statementFor(shape,
  PayTier.values()[0])`, where the families keep the shape's whole census, one pension a head), and
  `monthsOfCover(shape, tier)` divided by the former tier's, which charges that working tier's fares, fuel to work,
  interest and bank fee a household. Now both read `HouseholdAccounts.cellStatement(families, shape, tier)`: the slot's
  for a retired shape, `statementFor` at the tier for a working one (whose cover is unchanged: the stage overload's
  left over was the same statement's). `PeopleScreen.retiredCell` prints it. Asserted twice:
  - HouseholdCheck, months of cover: the disagreement caused (the fee town's unskilled row, the slot, pays the six fees
    and a skilled one nothing; the pension set halfway between the two statements, so the slot's month is short and the
    former tier's is not), then a retired cell reads the slot's statement, its cover is its savings over that shortfall
    (16.55 months, not "never short"), the band's row the same, and a working cell its own tier's statement.
  - PanelPagesCheck 12, both forms, after "Left over again": the page's two views of the same month side by side, "never
    short" exactly where Left over has no minus, blank where blank. The played city's retired are all short (5 and 6
    cells, none never short), so this line guards the page's wiring; the model line above is the one that sees the two
    statements part.
- **P2, the flow's doors.** The rent door scrolled to `homesCard`, set only inside Wide's homes "details" while open, so
  in the panel and in Wide with the fold shut it left People at its top. The same held for the Wide vitals' doors and the
  bridge's jobs box (`monthCard`, `workCard`, `homesCard`, each behind a fold since this batch). All now scroll to the
  group (`monthAt`, `homesAt`, `workAt`), on the page in both forms; the cards are no longer kept in fields.
  PanelPagesCheck 12 (`flowDoors`, both forms, a tier's flow open, Wide with the homes' details shut) presses the Tax
  node: Government on its Overview; and the Rent node: People, with the homes group 12 px below the scroller's top, as
  `scrollTo()` places a target (or in view with the scroller at its end).
- **P3, money in a screen.** `ServicesScreen.powerNetOutside/waterNetOutside` are `UtilitiesHandler.getPowerNetOutside()`
  and `getWaterNetOutside()`; PanelPagesCheck 7b keeps its tie (the books' nets less and plus the payment, together
  `getServiceNetIncome()`) and asserts the getters against it. The foot cell reads
  `HouseholdAccounts.getRowLeftOverPerHousehold(row)` (0 for a row with none); HouseholdCheck asserts it against
  `getRowLeftOver / getRowHouseholds` and 0, not NaN, for an empty row. PanelPagesCheck:2456's label names
  `getRowLeftOver` (the assertion was already that; label only).
- **Threading:** the reviewer found the one `runLater` safe; it now scrolls to `homesAt`, with the same null and
  detached guards (`PeopleScreen.scroller()` is the one place the panel's body or the menu's scroller is chosen).
- **Timing:** `SankeyPane.paint()` already skipped the repaint of an unchanged flow (UX24: the same layout, Sankey and
  icons); it now skips laying it out as well (the same Sankey at the same size and zoom reuses the painted layout). A
  month that moves a figure still repaints; that is the page's work. KeptTimingCheck not run here, by the orchestrator's
  word; the gate's `--timing` reads sections 5, 28, 81 and 90.

Mutations (target/ux20/M/mut-*.txt, one run, all six at once; the mended tree's narrowed run green, target/ux20/M/green-*):

| mutation | red |
|---|---|
| `monthsOfCover` back to the former tier's statement (both overloads) | HouseholdCheck "...and its months of cover divide by it: short, not never short" (Infinity, expected 16.55) and "...the band's row the same" |
| the page's retired cover always "never short" | PanelPagesCheck 12 "a retired cell's two views read one statement", panel and Wide (and the old per-view cover checks) |
| the rent door scrolls to nothing (the reviewed panel and fold-shut state) | "the flow's rent door (Homes) opens People with its homes group at the top", panel (991 px down) and Wide (306 px) |
| the tax door opens Revenue | "the flow's tax door (Taxes) opens Government on its Overview", panel and Wide |
| `getPowerNetOutside` adds the payment | PanelPagesCheck 7b "UtilitiesHandler.getPowerNetOutside() is the power's net less the payment..." (and the screen's three lines) |
| `getRowLeftOverPerHousehold` the saving over the households | HouseholdCheck "one household's left over is the row's over its households" and "...a row with no household has none, not NaN" |

The delta look's nit (SHIP at 7815f369a, 19:23): `homesInView()` measures `homesAt` itself, so a wrong group behind both
the door and the field would pass. The rent door's line now also asserts the group's head, `PanelBench.homesTitle()`
(the first words under `homesAt`), is "Homes and households"; green on the narrowed run (target/ux20/M/nit-green-ppc.txt).
Red by mutation (target/ux20/M/nit-mut-ppc.txt): `homesAt` and `workAt` swapped in both draws, so the door scrolls to the
work group and the field measures it. Before the nit the line passed (the group sat in view, 212 px down at the page's
foot); now the rent door's line is red in the panel and Wide, "headed WORK", and nothing else in the run is.

The played city's foot check stayed green under the last: its cells print the saving and the left over a household
alike (the four that part them, fuel, fares, home fuel and bays, are none there or round away in the cell's figure; not
looked into further). HouseholdCheck's fixture pays all four, and its line is red.

Checks at 03532cb70 (`batch-check.sh HouseholdCheck PanelPagesCheck SankeyCheck KeptCheck BooksPanelCheck`, on the
laptop, the box held by HF1's ensemble and UXE1's dry run): all green but KeptCheck's one laptop line, section 83's
pixels (197 and 341 pixels in 982,322 to 1131,479, the flow's pictograms; 192 and 301 before the mends, the renderer
artefact under Checks below). Section 70 and the Spending scroll were green this time on the laptop.

## Dry run 1 (727501580, red) and its mends

`sh tools/gate.sh UX20 --dry-run` on the box, run /home/jerus/cbs/runs/cbs-gate-UX20-O4w6061h: three harnesses red, none
of them named in my named runs (pick.sh did not reach NewGameCheck or MoneyWordsCheck from this diff).

- **NewGameCheck 19** ("every figure, flag and word of the last city's is put back, or is named as the window's"): the
  two flows UX20 added kept their cameras (`Camera.x`, `y`, `zoom`) into another city, and People's two new switches,
  `coverView` (left over or months of cover) and `statementView` (the books' flow or statement), were neither put back
  nor named. "...and every one so named is there to be": `PolicyScreen.schoolingStage` is `ServicesScreen`'s since
  Schooling moved to Services. Mended as main's flows are: `GovernmentScreen.leaveCity()` (new, called from
  `leaveTheLastCity()` beside Sectors') fits `flowCamera`, `PeopleScreen.leaveCity()` fits `booksCamera`, as
  `SectorScreen` and `TradeScreen` fit theirs. The two switches are named in `WINDOWS` beside `PeopleScreen.yearView`
  ("what a view shows ... as the player set it"), as `SectorScreen.statementView` is: a player's view choice, kept from
  one visit to the next by design (their javadocs say so). The moved name follows the field. Red before the mends, the
  dry run itself; no assertion changed.
- **MoneyWordsCheck 3**: two lines restated, in the by-hand table above (the stage band heads, the former tiers' cells).
  Red by mutation (target/ux20/MW/mut.txt, a scratch copy of PeopleScreen compiled first on the classpath): the stage
  band's ages blank and the retired cell's tip opening with the shape's name only made exactly those three lines red
  (both stages and the former tiers), nothing else.
- **KeptCheck's five HT1-H paper lines** (the panel's longest Term 50 and Linked 30 refused, so never settled and never
  live): not main's. Main's KeptCheck on the box at 6f98e56b6 is green (the control, 512 s: the panel entered at month
  6131). This tree's city enters it at 6061 (UX22's at 5708): the page count moves the shared city's months. The entry's
  room covered its eight sales (`PAPER.length + 2`: the six and the longest two), but the longest two were sold a month
  on, after `sellPaper()`'s settle had played, and by then the bank's equity was 3.08e16 (7.34e17 at the entry, a weighted
  book of 6.65e18), room 0. UX22's mend for the same five (46b205f06, the room read again before the longest two) was taken
  first, then its whole room method and `Game.capitaliseBankForTest()` byte for byte (1f9408e9a, new shares sold through
  `Game.capitaliseBank()`): still red here (preferred bought to 2.30e17, the world took 2.2e14 of shares, room 0).
  **The mend, by the orchestrator's word:** the longest Term and Linked are sold at the entry, inside the room it already
  read for them, before `sellPaper()` and its settle month; the second room read is dropped. A new line asserts what the
  fixture is for, "fixture: the panel's longest native noncallable Term 50 and Linked 30 are sold at the entry, inside the
  room it read for them, neither refused". Green on the box (target/ux20/M/kept-green-KeptCheck.log, 0 FAIL, entry at
  6061). Red by mutation, the old order put back (`sellPaper()` first) on the same tree: the new line and the five
  (target/ux20/M/kept-mut-KeptCheck.log, "no sale of Term 50 ... Nothing issued"), so the order is the fix, not luck.
  UX22's room method and test hook stay as taken (its caller list corrected: the entry's six and its longest two), so
  UX22 takes these same lines. No figure of the model changes (a harness hook and a harness's order).

**Dry run 2** (a1ad97569 on main 6f98e56b6, run /home/jerus/cbs/runs/cbs-gate-UX20-C3yP2yon): green, gate exit 0. The
suite in 3,135 s, exit 3: known reds only (AutoBuildCheck, GroundSkipCheck, HousingDoorCheck, MonetaryCheck, OilCheck,
OrderDoorCheck, PlanCheck, PowerPlanCheck, RailDrawCheck, RoadCheck, ScaleCheck, main's by docs/notes/gate.txt); "the tree
is as it was".

## The trace

The default `LongPlaytest`, traced (`-Dplaytest.trace`, both data files named, `-Xmx4g`, one JVM at a time, on the
laptop), on main as UX20 last merged it (30f6d8a1c, 0.9.274) and on UX20 at 7e756c132. All eight files are
byte-identical, so no ensemble is owed:

| file | main 30f6d8a1c | UX20 7e756c132 |
|---|---|---|
| t-month.csv | 9f3a3a4610a347370f9ad2bfef26c763 | 9f3a3a4610a347370f9ad2bfef26c763 |
| t-borrow.csv | 7616420e056dccfb847882378b654e5f | 7616420e056dccfb847882378b654e5f |
| t-house.csv | 4fe0e03f42a726cb93f683c61becd7c3 | 4fe0e03f42a726cb93f683c61becd7c3 |
| t-pop.csv | 6f751f4eb5b40e3b5aefcc18a9e409d5 | 6f751f4eb5b40e3b5aefcc18a9e409d5 |
| t-bank.csv | 40e11de13167035098092b5590b18205 | 40e11de13167035098092b5590b18205 |
| t-bonds.csv | 65606a3762f24e0d6d0540db90ff24bd | 65606a3762f24e0d6d0540db90ff24bd |
| t-build.csv | 1f588c86848571960765500b0a1e048d | 1f588c86848571960765500b0a1e048d |
| t-labour.csv | 2024a23474fef56984929cc8f9756a1f | 2024a23474fef56984929cc8f9756a1f |

Both runs exit 1 on the same one line, main's own ("industry stands farther out than the homes 1 time(s), months
2400-2400"); the logs differ in 6 of 808 lines, all run times, clock stamps and identity hashes. The one commit
after 7e756c132 that touches src (1e042a477) is the Finances hub's order of cards, interface only, which the
playtest never draws. The fee parts change no figure: `statementFor` splits `fees` into its parts and adds the
home fuel and the bays it charged and did not print; nothing in the month reads a statement.

## Checks

- DrawnEdgeCheck (UXE1's, 0.9.277) green after its merge (0d14a3ddf).
- KeptCheck on the gate box at 1e042a477: all OK (section 59's hub "(0 differ)"). Before the hub's mend, the box's one
  red was section 59 (below); main's KeptCheck on the box at 30f6d8a1c is all OK (the control).
- On the laptop, KeptCheck's "the kept page and the new page are the same picture at 3 months, to SHADE_LEVELS" is red at
  sections 70 (Government's Overview, 2 and 4 pixels) and 83 (Household money, 192 and 301 pixels), signatures equal, and
  "Government in the panel, Spending: ...the scroll is where it was put" once (3.3 px at month 6341). None of the three is
  red on the box, with or without a mend (three box runs, target/ux20/F2-*). The pixels are the flows' pictograms: Prism
  keeps a small stroked shape's mask from where it was first drawn and moves it by whole pixels, and a month moves the
  Sankey's tags by a fraction of one, so a kept pictogram is a shade off a new one on the laptop's renderer. A mend that
  changed the path every other month to force a new mask was tried and not taken: it beats the renderer, not a fault.
- FrameCheck, BooksPanelCheck, PanelPagesCheck, GovernmentViewCheck, SankeyCheck (one known line, KFS1's young town),
  HouseholdCheck and CrimeCheck green at their slices' runs; the whole suite at the end (below).
- No KeptTimingCheck budget is raised: the batch does not touch KeptTimingCheck.
- The pick is ALL (`HouseholdBalance.java`, 59 readers). The suite ran as twelve named sets on the gate box at c78482136
  (0.9.275 merged; target/ux20/sets): sets 1-3 green (BankCheck, CentralBankCheck, YoungBankCheck; then six more,
  UiSteadyCheck, BooksPanelCheck and CapitalGainsCheck among them). Sets 4-12 waited from 15:57 behind LE1's gate, HF1's
  ensemble and UXE1's dry run; the orchestrator took them off (17:39: "let the dry run be the suite"). `--fast` green at
  the 0.9.276 merge, Stale 0 firm.

## For the manual

Not this batch's. For the next edition, what a reader of the manual will find moved:
- Output is Sectors › The economy, the tab's first row. The top strip's GDP, Finances' debt against output and Government's "Against the
  economy" open it. The rolling-year chart is Wide's; the panel has a line to Wide and History.
- The ladder is Education › After school, with College, University and the professions; Policy › Wages has no The ladder.
- Government's Overview is the month as a flow, with earned, surplus and banked in one line and the central bank one line to the Bank.
  Revenue has each tax's rate in its row and the non-taxes apart; Spending its alarm, Infrastructure's cost and the debt as a statement.
- People: one head, the worst alarms with their doors, six groups, the care in one line, "light the homes on the map".
- Household money: the matrix (household shapes by pay tier, the left over on one scale), the switch to Months of cover, a cell's month
  as a flow with "The statement" one click away, a tier's head its tier's flow. A retired cell's months of cover are its savings over
  the same pension month its left over shows. In a flow, Tax opens Government's Overview and Rent People's homes.
- Health: the overview's short cares as alarms and the four cares as cards; the bill the gross with the net under it; the books by "The
  books, wide", no Books tab.
- Education: Overview, Schools and After school; each step its seat price and who pays it.
- Utilities: Overview, Power and Water; the sale to the water works an internal transfer, $0 together.
- Safety: one page, the forecast of one more station beside its Build.
- Services' tabs carry their worst figure and a dot.
