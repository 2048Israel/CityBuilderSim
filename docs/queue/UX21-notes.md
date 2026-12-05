# UX21 - Sectors, Infrastructure, the Land office and Zoning redone: notes

Builder: Claude (Opus 5.5), headless, branch batch/UX21 cut from origin/main at 30f6d8a1c (12-04 05:1x).
The brief is docs/queue/UX21.md; the study docs/studies/ux19/b (mockups 1-19, moves.md).

## Plan (kept current: what survives a compaction)

Slices, in order, each committed whole:
1. S1 the icons (Icons.ofSector, GOLD_PAN, INFRA_ICONS Ports ANCHOR) + BuildingDataCheck's section; SectorsView + SectorsViewCheck.
2. S2 ChainView + ChainViewCheck.
3. S3 SectorStatements.sankey + SankeyCheck's section; FreightView's railway distance getter.
4. S4 Sectors' three tabs (on UX20's TOP_PAGES shape once it lands): The economy, The list (SectorsView), The chain (By stage, the breaks).
5. S5 a sector's three pages (The month, The books Picture/Statement, Investors) and the old page doors.
6. S6 Infrastructure's four modes (Books goes; Freight's carrier card).
7. S7 the Land office's two tabs, Zoning moved in (PolicyScreen untouched: UX23 drops its area and points its door).
8. S8 the harnesses: BooksPanelCheck 1, 5-7; PanelPagesCheck 9, 10, 13; KeptCheck; ZoningViewCheck.

Siblings: UX20 (cl-UX20) adds SectorScreen.TOP_PAGES {"The economy","The businesses"}, `economy`, ui/EconomyPage;
UX22 changes StatementView, Icons, Pieces, KeptCheck, SankeyCheck: merge each as it ships, before the Statement view work.

## What was found

- Eight sectors wore the bare `Icons.SECTOR` (Coal Mining, Quarrying, Cement & Concrete, Copper Mining, Copper Refining,
  Forestry, Wood Products, Gold Mining): 28 look-alike pairs. BuildingDataCheck's new section is red on main, green here.
- Figures the old screens worked out for themselves are now the model's: the list row's move (`SectorsView.Row.move`,
  `moved`, `moveTone`), the share's figures (`SectorBooks.shareFigures`, `Equity.boughtBackShare`), the sheet's and the
  cash's ratios (`SectorStatements.debtToEquity`, `paidToOwners`, `ownersShareOfFree`), Transit's binding ceiling and
  rider share (`InfrastructureManager.getTransitBinding`, `getRiderShare`).
- After an overdraft buy of every plot, the funding never folded: the bought plots price at 0 and `landNeedsFunding` stays
  true (FundingPageCheck, S7c). The office now folds it once every plot is bought.
- The office asked `MapView.rowTypes` with two keys a draw, so the map never settled (MapWaitCheck 9, S7d): one key a draw.
- KeptCheck found three Kept faults in this batch's own pages, all mended (S8a): a cursor set outside `Kept.give`, a
  `setPrefSize` on each draw, and the list's folds weighing 91 buildings a draw.
- No business pays rent, so the books' Sankey has no landlords node. Interest is a cost inside PROFIT, drawn to "its
  lenders". The console has no traffic lens for Roads' toggle to open.

## What was built

One line a slice under Progress (S1 to S8b, each its own commit). The model: `SectorsView` and `ChainView` (new),
`SectorStatements.sankey` and its four helpers, `SectorBooks.ShareFigures`, `Equity.boughtBackShare`,
`Freight.firstStationGap`, `FreightView`'s first station and three shares, `InfrastructureManager`'s two getters, and
`Icons` (every sector its own). The screens: `SectorScreen` and `SectorPanel` (Sectors' three tabs, a sector's three
pages), `InfrastructureScreen` (four modes), `LandScreen` (two tabs) and `ZoningScreen` (a host seam: Policy's host is
today's calls exactly, the office's host stages on Policy's one proposal). `BuildScreen` and `UserInterface` have their
doors repointed.

Shared pieces: `Pieces`, `Kept`, `Frame` and `UiSteadyCheck` are untouched. `KeptBench` gains members beside the old ones
(`landZoning*`, `sectors*`, `wordsUnder`). KeptCheck gains sections 108 to 113, and its zoning, infrastructure-fold, 48,
49, 51 and kp2bSets sections are repointed to the pages that replaced them. `BooksBench`, `PanelBench`, `FundingBench` and
`MapWaitBench` are repointed, with no member left dead.

Not built (queued as UXM1, because MapView and the console were not this batch's files):
- the list's row under the pointer lighting its plants on the map;
- a sector's buildings lit on the map from The month;
- the traffic lens toggle on Roads;
- mockup 6's call-outs at the town's edge.

Also not built, and not in the brief: mockup 9's queue pips under the investors' word.

## Checks

- SectorsViewCheck all OK: section 8 holds the month cache, and section 9 (REV-UX21) holds it through a rezone and a buy
  within the month. ChainViewCheck all OK.
- BooksPanelCheck: sections 1 and 5-7 rewritten; the old fit sections are now 9 and 10.
- SankeyCheck: section 8 (6 until UX22 merged), 113/0.
- PanelPagesCheck: sections 9, 10 and 13 rewritten. The moved doors are asserted at Books → Roads, Freight's row, and the
  land funding and short-buy doors.
- ZoningViewCheck: section 11 new; words open the Land office.
- BuildingDataCheck: the icon section. MapCheck: 14 and 14b unchanged and green.
- FreightViewCheck, FundingPageCheck, GapFundingCheck and MapWaitCheck green.
- KeptCheck ALL OK (box) after S8b. UiSteadyCheck and NewGameCheck OK after S5b. DrawnEdgeCheck OK after UXE1's merge.
- The 13 named harnesses: suite OK on the laptop, exit 0. `--fast`: exit 0, 0 firm Stale.
- The playtest's trace is byte-identical to main's (Progress, the trace line), so no ensemble is owed.
- `tools/pick.sh`: ALL (AllChecks changed). Review needed, money: `ui/FundingBench.java`. Review needed, threading:
  `synchronized` in `SectorsView.bestOfMonth`, plus `Platform.runLater` in `ui/SectorScreen.java` and
  `ui/UserInterface.java`.

## Calls taken

Every ★ in Progress. Each is listed here once:
- The economy chip is a door to Government › Output until UX20 lands.
- The gate doors:
  - staff → People;
  - power and water → Build › Utilities;
  - roads → Infrastructure › Roads;
  - health → Build › Healthcare;
  - freight → Infrastructure › Freight.
- Luxury shops and restaurants stand with the shops and services. Oil and Refining stand at the ground and in the works.
- CHAIN_VIEWS is By stage alone until UX26 adds the Picture. A break's figure is what is paid abroad.
- Landlords draw no gates card. Investors' Construction door opens Build's construction page.
- The list's folds and The chain weigh each sector's best building once a month (`SectorsView.bestOfMonth`). It is
  weighed afresh when its own free ground or deposit moves within the month (REV-UX21). Any other move, a policy put in
  place say, shows in the folds from the next month.
- Investors keeps its Summary | Statement switch for the investor report.
- The books' cash bridge grows on a fresh month, as the income waterfall did.
- The Land office's Zoning stages on Policy's one proposal. The forest law's two dials sit on the ground page.
- No traffic lens toggle on Roads.

## Pictures

By `ui.PagePictures playtest 115 0` (the young town, month 120) and `playtest 2400 1` (the big city, month 2,406,
1 June 2100), prefixes sectors, infrastructure, land and policy-zoning, on main 0.9.279 (1612482c0, from a spare worktree
with its own PagePictures) and on the branch at 1b16c7698 (0.9.279 merged, the last of the interface): the same two
cities, figure for figure. The whole walk is in `%TEMP%/ux21-pics` (34 pages before and 36 after per city: the five
business pages are now three, The chain is new under Sectors, and the Land office gains Zoning, in the panel and Wide).
Four pairs are kept in docs/queue/UX21/:
- `list-wide-big-before.png` / `-after.png`: Sectors' The list, Wide. The head is KEPT, LOSING (4 of 25, named), WORKERS
  and RUNNING AT, with the throttles under it. The power and ore alarms have their doors. Then the families in market
  order: each row says what the sector did and its pace bar, with workers and what it kept on the right.
- `income-wide-big-before.png` / `books-wide-big-after.png`: Manufacturing's Income, before, and The books, after. The
  switch reads Picture | Statement. Where the money went runs from what it sold to who got it. What it owns and whose
  it is is one bar each. Then where the cash went.
- `roads-wide-young-before.png` / `-after.png`: Infrastructure's Roads, Wide, one of the four modes.
- `policy-zoning-young-before.png` / `land-zoning-wide-young-after.png`: Policy › Zoning's ground, before; the Land
  office's Zoning tab, after. Policy › Zoning still draws until UX23 drops it.

## For the manual

Not this batch's to edit (the manual changes at a milestone or at Jerus's word); what its pages now say:
- **Sectors** has three tabs. The economy (for now a door to Government › Output). The list: one row a sector with
  something standing or on site - its icon, what it runs at, the gate holding it where that is not the one said on top,
  its workers, what it kept and the move on last month, and a word when it is losing or its investors are refused; the gate
  that holds the most plants and the word most investors share are said once at the top; the rest are folded by why they
  have nothing (no ground to dig, staff, a licence, ...). Sort by family, by what they kept or by what they run at.
  The chain: what the businesses buy abroad and sell there; every sector in its stage from the ground to the shops, what
  it bought (left) and sold (right), each split city and abroad; and where the chain breaks - each good bought abroad that
  a sector here makes, with the first gate that sector's best building meets.
- **A sector** has three pages. The month (once Operations): who it is, four figures (kept, margin, cash and the days it
  lasts, what it owes and what borrowing would cost), its picture where it has one, the month's flow, what holds the
  plant as six tiles with the binding one lit and its door, and its buildings. The books (once Income, Balance sheet and
  Cash & debt): a Picture of where the month's money went and a Statement view with all four statements. Investors: what
  they are doing at its head, each building with the first gate it meets, four figures for shareholders, the share as a
  ladder with its order book, who holds it. The old page names still open the right page.
- **Infrastructure** has four modes, each tab with its one figure: Roads (the alarm when the roads hold the plants, the
  flow curve, what is on the road, three ways to lift it), Transit (the ceiling that binds, the commute as one bar),
  Freight (one page, the carrier), Ports. Each says its cost in one line, which opens Government › Spending; the Books tab
  is gone.
- **The Land office** has two tabs. Buy ground is one page: the four tiles, what waits on ground, the best buy first, the
  offers with the ground they add, the sides with their plots cheapest first; Fund it unfolds in its row and a buy that
  fell short is its row's red line. Zoning moved in from Policy: the ground page (the zones, the choice that unfolds the
  picker, the forest law's two dials) and each zone's page.
- Every sector has its own icon (Gold Mining a pan, Oil a well, Freight a lorry, ...); Ports an anchor.

## Progress (kept current)

- S1 2d87f3c29: icons + SectorsView. RED ON MAIN (BuildingDataCheck's new section run on today's Icons): eight sectors wore
  `Icons.SECTOR` (Coal Mining, Quarrying, Cement & Concrete, Copper Mining, Copper Refining, Forestry, Wood Products, Gold
  Mining), 28 pairs clashing; green after. SectorsViewCheck 72/0. Young town: the gate held most is roads 43% over 6 plants
  (the brief said 7; one month on); the shared cause ORE, 7 sectors; folds staff 12, ore 6, licence 1.
- S2 2cec8f7a2: ChainView. ChainViewCheck 41/0. Young town: bought abroad 84.1% of $21.4k, sold abroad 7.2% of $74.5k
  (the brief's 81% of $98.4k and 21% of $331k were the study's town, another month); 13 breaks, building materials first.
  ★ Luxury shops and restaurants stand with the shops and services (the brief's "Build's market family"; mockup 6 too).
  ★ Oil and Refining (0.7.62, before ExtractionSector and ProcessingSector existed, 0.7.126) stand at the ground and in the
  works, as their bases would put them: an oil well is primary extraction. Industry (food mills) stays a maker by the brief's
  rule, though mockup 6 draws it under works.
- S3 fee0309bc: SectorStatements.sankey + SankeyCheck section 6 (113/0); Freight.firstStationGap()/FreightView.firstStation()
  (FreightViewCheck 135/0, InvestCheck 373/0). The statement has no rent row (no business pays rent): no landlords node.
  Interest and borrowing costs are cost rows inside PROFIT: they go to "its lenders". The profit drawn is PROFIT;
  sankeyFoot() = RESULT - PROFIT = outsideTotal(now) in every sector-month seen.
- CHECK to settle (Materials' investors count 12 units a month while Construction imports 57): settled by MTI1 (0.9.263),
  SectorFlow.In.imported's javadoc and InvestCheck ~2318: a builder draws a site's whole book of material in one month,
  and Materials' investors read that book as a rate over the months they plan on (BusinessInvestment.forecastTerms()); the
  word names the book since MTI1. Nothing for this batch.
- S6a 1f8233ee4 (two slices: the first stopped at its step limit, a fresh one finished): Infrastructure's frame, Roads,
  Transit. PanelPagesCheck all OK, UiSteadyCheck all OK (box). Getters: InfrastructureManager.getTransitBinding() (which
  ceiling binds: the screen had compared three getters) and getRiderShare() (main's screen divided two getters).
  ★ No traffic lens toggle on Roads: the console has no traffic lens (BottomConsole's lenses are Power, Water, Freight,
  Land, Districts and the needs'; roads are not drawn buildings, MapBuildings.need() null), and MapView is not this batch's.
  A slice's toggle that drew nothing was removed. Pending UX21-L.
- S6b 1294a086c: Freight one page with the carrier card; Ports' ring, money, four berth kinds, room for more.
  PanelPagesCheck 1335 OK (section 10: 135), UiSteadyCheck 894 OK. Getters: FreightView.movable, movingShare,
  dearestShare, PortsPage.use(); FreightView.firstStation public (both Roads and Freight read it).
- S7a 84d75839e: the Land office's two tabs; Zoning moved in. ★ A host seam in ZoningScreen (its file): Policy's host is
  today's calls exactly; the office's host has its own ZoningScreen instance that stages on Policy's one proposal
  (policyStaged, the one tray) and redraws the office (PolicyScreen.propose() redraws Policy, so the office's ladder
  re-binds its stage step to the same Levers.snapped/moved and PolicyScreen.bounded/changesAtCurrent, then its own
  redraw). PolicyScreen untouched: Policy › Zoning still draws (the new ground page) until UX23 drops the area and
  points its door and its hub flag at `ui.landScreen.openZoning(page)`. Build's "zoned" door opens the office now.
  ★ The forest law's two dials sit on the ground page's card (lawDialsCard(), the same staging); "Zone ground for an
  industry" unfolds the existing picker (ZoningView suggests no industry). ZoningViewCheck 104 OK (section 11 new).
- S7b 1dc4eefeb (cut by the 11:54 restart, finished by a fresh slice): Buy ground, one page both forms; the funding and
  Not bought pages go (doors kept). PanelPagesCheck 1354/0, MapCheck green with sections 14/14b unchanged, UiSteadyCheck OK.
- S7c 82c045cad: the benches read the unfolded funding; a real bug caught by FundingPageCheck: after an overdraft buy of
  every plot the bought plots price at 0 and landNeedsFunding stayed true, so the funding never folded: the office folds it
  once every plot is bought. GapFundingCheck 164/0, FundingPageCheck 262/0.
- S7d 811679d5a: MapWaitCheck red 9 on S7b (log kept: target/mapwait-red-82c045cad.log, lines 360-397): the office asked
  MapView.rowTypes (one answer, keyed by the offers asked) twice a draw, the best card's side and the shown side, so the
  two keys alternated and never settled. Mended: one key a draw (LandScreen.onShow). MapWaitCheck 326/0, MapCheck and
  PanelPagesCheck green. KeptBench's two land Pages draw the office through the doors' state.
- Merged origin/main 0.9.275 (EDU3) at 2fa48ea95, clean.
- S4a 80c829b2d: Sectors' three tabs (TOP_PAGES The economy / The list / The chain; the rail lands on The list) and the list
  in both forms from SectorsView (alarms once on top, sort chips by SectorsView.Order, rows, bare sectors folded by why);
  old cards, sparklines and Show more gone; SectorsView.Row.move()/moved()/moveTone() (the row's move was worked out in the
  screen). ★ The economy chip is a door to Government › Output until UX20 lands. ★ Gate doors: staff → People, power and
  water → Build › Utilities, roads → Infrastructure › Roads, health → Build › Healthcare, freight → Infrastructure › Freight.
  BooksPanelCheck section 1 rewritten; SectorsViewCheck 74/0; UiSteadyCheck OK.
- S4b 848b2130e: The chain: the four figures (KEPT, LOSING, BOUGHT ABROAD, SOLD ABROAD), By stage (one scale for every bar),
  where the chain breaks. ChainView.Break.abroadShare/allAbroad (dial ALL_ABROAD .995), bareReasons. ★ CHAIN_VIEWS is
  {"By stage"} and its switch is drawn only with two views: UX26 puts Picture first. ★ A break's figure is what is paid
  abroad; its line the maker's first gate, then its investors' word. ChainViewCheck 6-7; BooksPanelCheck's chain(); all OK.
  Mockup 6's map call-outs at the town's edge are MapView's (not this batch's file): not built.
- S5a ad9d122d7: a sector's three pages; today's five names doors through SectorScreen.land() (booksAt names the statement
  landed at); the head says who it is; four figures (CASH its days, SectorStatements.daysOfCash; OWES the rate,
  BusinessDebtManager.getRate); the status line on Investors alone; The month = Operations renamed, with What holds the
  plant (six tiles, the binding one lit with its door) and Its buildings (value added where BuildCard.valueAdded has it).
  ★ Landlords draw no gates card (their ring is homes let). The books drew the three old statements until S5b.
  BooksPanelCheck section 5 rewritten; UiSteadyCheck, NewGameCheck OK.
- S5c fa3a4daca: Investors to mockup 9 (word as head with Construction › = Build's construction page ★; buildings by first
  gate in both forms; four shareholder figures; the share as a ladder, the order book folded behind it; who holds it as one
  bar). The share's figures were worked out in the screen: now SectorBooks.ShareFigures/shareFigures; Equity.boughtBackShare.
  The mockup's queue pips under the word are not drawn.
- S8a b3a40eee2 (cut at its turn limit, finished by a fresh slice): KeptCheck's Zoning sections on the Land office's door
  (KeptBench.landZoning*, beside the policy ones), the infra folds that went, the landmasses box, sections 108-112 (Sectors'
  tabs, a sector's pages, Infrastructure's modes, the Land office's tabs). The run found real Kept faults, mended: the
  Sectors icons' cursor set outside Kept.give (every kept page parted from a fresh one), Transit's swatch setPrefSize each
  draw, and the list's folds weighing 91 buildings a draw. ★ The folds weigh each bare sector's best building once a month
  (SectorsView.bestOfMonth, held for the game and month): a player's move mid-month shows in the folds from the next month,
  as the list's other figures are the month's; the sector's own Investors page weighs live. SectorsViewCheck section 8
  holds it to the bare reading and shows it weighed afresh a month on. Section 80's hover moved from the old zone rows (now
  chips) to the ground page's vitals doors. KeptCheck ALL OK.
- S5b waits for UX22 (its StatementView.viewSwitch("Picture", ...) and ROW_ID): The books' Picture and Statement.
- The playtest's trace, unchanged: LongPlaytest (2,400 months, -Dplaytest.trace, --here on the laptop) on main d9d18e4aa
  (0.9.276, a spare worktree) and on this branch at cd7981bfa (main merged): all eight files byte-identical - bank, bonds,
  build, house, labour, month, pop (2,405 lines each) and borrow (32); both runs exit 0, all checks passed. Files in
  target/trace/. The model code this batch touched only reads (Freight's first-station figure the decision words already
  said, InfrastructureManager's two getters, SectorsView, ChainView, SectorStatements.sankey, SectorBooks.ShareFigures,
  Equity.boughtBackShare): no 80 is owed.
- 8958b6b1f merged main 0.9.277 (UXE1, clean); DrawnEdgeCheck OK on the branch (the laptop).
- S5b 2b55852e9 (cut at its turn limit; its checks had run green: BooksPanelCheck, SankeyCheck, UiSteadyCheck and
  NewGameCheck on the box): The books - the Picture (SectorStatements.sankey on SankeyPane, each band's door to the
  Statement view at its row; the sheet card and the cash card, their ratios now SectorStatements.debtToEquity,
  paidToOwners, ownersShareOfFree) and the Statement view (four statements, a chip each, cash flows and changes in equity
  folded to their bottom lines). The old Income, Balance sheet and Cash & debt pages are deleted. ★ Investors keeps its
  Summary | Statement switch for the investor report. The switch reads Summary | Statement until UX22 merges
  (StatementView.viewSwitch(PICTURE, ...)): one comment marks the spot. BooksPanelCheck 6 and 7 new; the old fit
  sections renumbered 9 and 10. Section 7 compares the revenue node with the row only where the flow foots (6 of 12 on
  its unplayed stocked town); SankeyCheck section 6 holds the footing on every played sector-month (47 of 47).
- S8b cab9ca844: KeptCheck section 113 (The books kept across months, an unfolded statement, the doors and the scroll);
  48, 49, 51 and kp2bSets repointed to The books. Section 51 was red (the income waterfall that grew went with S5b): ★
  the Picture's cash bridge grows on a fresh month at counting speeds as the income waterfall did. KeptCheck ALL OK (box).
- REV-UX21 (21:58, on f54bc94aa): HOLD on one P1, the month cache. Mended at f563ea687, all five findings:
  1. P1. `SectorsView.bestOfMonth` now holds each best building together with the free ground (`Game.freeGroundFor`)
     and the deposit answer (`hasDepositFor`) that its gates read. Every later reading compares the two and weighs
     afresh if either moved: a plot bought, ground rezoned, an order taking ground, or a parcel with ore. A redraw still
     weighs nothing (KeptCheck section 47).
     - New section 9 of SectorsViewCheck, on the city of millions: Retail's Commercial Bank is clear until 16.13 km² is
       zoned for Food Processing in the same month. The bare reading then says land, and so does the held one. One plot
       bought gives the ground back, and both readings say "nothing stops it" again.
     - Mutation: with `Held.stands()` returning true, the section is red at two lines. After the rezone the held reading
       says "nothing stops it" against the bare "land"; before the buy it still says "nothing stops it". The log is
       target/svc-mutation.log. No bare sector qualified for the fixture: in the city of millions each meets staff, ore
       or a licence first. So the fixture takes any sector, as The chain's breaks do.
  2. P3. The WeakReference is gone. The cache is keyed on the city's `Sectors` and the month: a load makes a new
     `Sectors` (buildWorld() builds a new EconomyManager), and the next reading lets the old city go. The comment now
     says it is held strongly, and for which city.
  3. P3. `ChainView`'s breaks and `bareReasons` read `bestOfMonth`, so the clock's redraws of The chain weigh nothing.
  4. P3. Transit's chip reads `getRiderShare()`.
  5. P3. PanelPagesCheck's Ports fixture asks for a transit bill above 0 again.
- f526dd595 merged main 0.9.278 (UX20). Five files conflicted: SectorScreen, SectorPanel, BooksPanelCheck, KeptCheck and
  NewGameCheck.
  - Sectors' row is three tabs: The economy is UX20's `EconomyPage` behind its `economy` flag, and the list and the chain
    are UX21's, behind `topPage`.
  - Every form draws one strip, UX20's `topStrip()`, widened to three. My `topChips()` is gone. `openTop` takes the
    list and the chain. `topOpen()` names the tab on show, and BooksBench's `sectorsTab` reads it. 7e0b7cff1: its chips
    are step chips, The economy's too. `Pieces.chipStrip`'s Buttons answer `onAction` alone, and `BooksBench.press()`
    clicks through `onMouseClicked`: the first run had 13 reds in BooksPanelCheck, the chain's tab unpressable.
  - In the panel the tabs sit at the head, above the figures, as on The economy.
  - BooksPanelCheck section 1: The economy's tab opens its page, with the three tabs over it, and The list comes back. The
    header's item 4 is UX20's, and fit section 9 covers The economy.
  - KeptCheck runs `ux21Pages` straight after `financesInThePanel`, as it was validated, then UX20's Government section,
    then its Services section, last as UX20 asks.
  - NewGameCheck takes UX20's fields, less `sectorsExpanded`.
  - d2467f262: the Sectors rail lands on The list, even when The economy was left open (UX20's flag reset beside
    `topPage`).
  - The rerun (--here, 7e0b7cff1): BooksPanelCheck, NewGameCheck, PanelPagesCheck and UiSteadyCheck all OK. KeptCheck
    has 9 reds, none on a UX21 page. One is section 83, Household money (UX20's): kept against new, pixels differ at x
    982-1023 at 2 of 3 months, the signature equal. Eight are fixtures from UX20's first dry-run mends: the panel's
    longest Term and Linked sold at the entry, months 6058 and 6140. The laptop's city runs to other months than the box's.
    The box decides it.
- 3f8aac0cd merged main 0.9.279 (UX22). One conflict: SankeyCheck, where both added a section 6. UX22's bank sheet and
  trade by partner keep 6 and 7, and the books' money is 8. The books' switch reads Picture | Statement
  (`SectorScreen.viewFirst()`, UX22's `viewSwitch(PICTURE, ...)`). Investors keeps Summary | Statement, wide and in the
  panel. BooksPanelCheck section 7 asserts both words in both views.
- The named reruns on the box (c4def25a0, the walk with The chain and the office's Zoning) and the pictures found three:
  - c2166ece2: S4a wrote SectorsView's minus, the range's en dash, the empty range's em dash and the throttles' middle dot as
    UTF-8 read back through Latin-1. The list's RUNNING AT read "82â□□90%". SectorsViewCheck section 7 reads the words' shapes
    and `readsWhole` (no C1 control, no Â or â); every check before compared the words with themselves. The branch's diff
    has no other such pair.
  - PanelPagesCheck, 11 reds: the forest law in the panel, "0 m³" past the side. Policy never drew Zoning in the panel; the
    Land office does. `ZoningScreen.multiDialCard` (the forest law, a zone's ITS TAXES) stacks WHAT IT WOULD DO under the
    dials in the panel, each ladder `PANEL_LADDER` across, each form in its own Kept scope. The other land pages' reds were
    the walk's: pressing the land rail kept the Zoning tab. `resetSection("land")` now lands on Buy ground and forgets the
    zone page, as the Sectors rail lands on The list (the rail's rule: "forget where you were inside it").
  - KeptCheck, 2 reds (section 71's paper, the bank under even the floor at month 2822). Main's gate (UX22's, on the box)
    passed them at 2847. Every block from Bank (KP5) to the UX10 panel ran 25 months early: Infrastructure's run 6 (the
    Books page's PICTURE_MONTHS) and Sectors' 19, mine both. `KeptCheck.handOn` plays `UX21_INFRA_HAND_ON` and
    `UX21_SECTORS_HAND_ON` at the end of each, so the later blocks read the city they were tuned on. The second box run
    (with those) found Infrastructure handing on at 944 and Sectors at 1762, main's months, and one red left: section 92's
    paper at month 5466 ("the city's books hold a piece of paper ... 0"). The panel's Sectors block ran 78 short (4071 to
    4423, main 4071 to 4501: 50 of it two business pages fewer at MONTHS 25, 28 the list's fewer reshape choices);
    `UX21_PANEL_HAND_ON` plays them after its list section. The third run (f50795bbb) reached every block at main's month
    to 4601 (one short after the land office's single fell-short section, three by 5373), and section 92 still went red at
    5543: the same months, not the same city (cash 4.0e14 to main's 3.7e15; the blocks' choices are not the old pages'),
    and the world in a panic there: no bid from abroad, the bank's room nothing, 3.4e13 bid for a 3.1e14 minimum. A city
    waits out a panic: `piecesOnTheBooksAfterAPanic` (beside `piecesOnTheBooks`) plays a month and asks again while the
    books are empty and the world panicking, at most `PAPER_WAIT_MONTHS` (PANIC_MONTHS and six). A refusal outside a panic,
    or past the wait, is still hard red.
  - Section 92 on the laptop at e39608c6f (the nightly took the box; the box's verdict is the dry run's): the same months
    as the box to 5543 (cash 4.01465e14 to the box's 4.01451e14), the world in a panic there, refused at 5543 and 5544,
    sold at 5545 once the panic lifted: "the books' piece came at month 5546, 3 months after 5543", premise OK. Three
    laptop reds, the laptop's own (main's HT1-H paper fixtures and section 83's pixels are red there too): section 83's
    picture at 3 months, and the line choices' room at 5784 (the bank on 0.65% of its weighted book, 1.2e17 to 1.84e19;
    its preferred bought, 8.7e14 of new shares from the households, none from the world, whose test is the dividend
    against its own rate, Equity.offer) and so their six papers. Box run 3 read 6.0% there at 5781 and passed.
- The dry run at e39608c6f (box, /home/jerus/cbs/runs/cbs-gate-UX21-fSq3jgoD, suite 3027 s): exit 1, two NEW reds, every
  other red in gate.txt. KeptCheck green there: section 92's panic lifted at 5545 ("2 months after 5543"), section 60's room
  before the line choices OK.
  - MoneyWordsCheck, mine: "pages head their tables with a unit" found 2 of the 4 it needs. Main's four were the Bank's
    Its books in both views and Sectors' Real Estate and Industry Balance sheet; those tables are The books' Statement now,
    behind the switch, which the walk never pressed. It walks The books as a statement now, as it walks the Bank's: 5 pages
    on the box (a714f31f0), each saying its figures are rounded.
  - PrizeCheck, main's: "IllegalArgumentException: Invalid housing quantity" (HousingChoice.quantity from
    Game.clearTypedHousing in advanceDemographics), red on tonight's nightly of 0.9.279 (1612482c0) on the same line.
    UX21 changes no housing code. A known-reds row in the ship file names NRD1, its fix, queued and building.
- The second dry run at 32b2fc950 (box, /home/jerus/cbs/runs/cbs-gate-UX21-FVueDLW5): exit 1 on one NEW red, MapHooksCheck
  "Terminating due to java.lang.OutOfMemoryError: Java heap space" in section 16, after "[175.284s] QuantumRenderer-0:
  Retried waiting for GCLocker too often allocating 1036802 words": JDK 21's spurious GCLocker OOM. Nothing the map draws
  changed between the dry runs (only MoneyWordsCheck's walk, 4 lines); the first passed it (all OK, 17 sections), and
  alone on the box at 32b2fc950 it passed again in 226 s. MoneyWordsCheck green in the suite; PrizeCheck passed by its
  known-reds row; every other red in gate.txt.
- The third dry run at dd7252307 (box, /home/jerus/cbs/runs/cbs-gate-UX21-CC0V9GxU, the code of 32b2fc950 and the notes):
  green, exit 0. MapHooksCheck passed in the suite; the second run's GCLocker line and its alone run (226 s, all OK) stand
  above. The ship file's first line names this run.
