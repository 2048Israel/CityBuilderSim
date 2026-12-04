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

## The trace

(the proof that the one model change leaves the playtest trace byte-identical)

## Checks

(to fold at the end: the mutation tables in target/ux20/H-A1-mutations.md, H-A2-..., B-, C-, D-; PanelPagesCheck section 5's "a full ground with the ovens at 90% says both" on People, red since A1's alarms, moves in slice B)

## For the manual

(not this batch's: what the manual's People, Household money, Services and Government pages should say)
