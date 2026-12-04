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
