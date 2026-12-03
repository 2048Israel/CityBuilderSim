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

## The model's read-only getters (no figure, no month changed)

- `Crime.oneMoreStation(stationOfficers)`, a `Forecast` record: coverage and crimes now and with one station.
- `HouseholdAccounts.feePartsFor(shape, tier)`, a `FeeParts` record of seven parts summing to `statementFor`'s
  fees; `getRowParking(row)`.
- `HouseholdBalance.monthsOfCover(families, accounts, shape, tier)` (the stages together) and
  `monthsOfCover(..., stage)` (one band's row).
- `GovernmentView.withoutNonTax()`: the taxes less the expenses.
- `BudgetLines` (new): Revenue's and Spending's lines by name, which taxes are taxes, the gains.
- `HouseholdFlow`, `GovernmentFlow` (new): the two Sankeys, pure.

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

## The trace

(the proof that the one model change leaves the playtest trace byte-identical)

## Checks

(to fold at the end: the mutation tables in target/ux20/H-A1-mutations.md, H-A2-..., B-, C-, D-; PanelPagesCheck section 5's "a full ground with the ovens at 90% says both" on People, red since A1's alarms, moves in slice B)

## For the manual

(not this batch's: what the manual's People, Household money, Services and Government pages should say)
