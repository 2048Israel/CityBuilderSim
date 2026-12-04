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

## What was built

## Checks

## Calls taken

## For the manual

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
