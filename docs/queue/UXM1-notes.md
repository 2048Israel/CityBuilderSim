# UXM1 - the map's half of UX21: plants lit, the traffic lens, the chain's call-outs: notes

Builder: Claude (Opus 5.5), headless, branch batch/UXM1 cut from origin/main at e6b876934 (0.9.280), 12-05.
The brief is QUEUE.md's UXM1 row, docs/queue/UX21-notes.md "Not built", and docs/studies/ux19/b (mockups 1, 4, 5, 6).
Interface only: no model class, no save, no dial of the model.

## What was built

1. **The list's row lights its plants** (mockup 1). In the panel, the Sectors list's row under the pointer lights its
   sector's works on the map beside it (MapBuildings.works(), the set a sector's page lights), in its owners' colours, or
   red (Palette.BAD) where SectorsView says the sector is losing, the legend then saying "losing $4,573 a month" from the
   row's own `kept()`. Onto the map, or onto another row, it goes out or moves. SectorScreen.opensLighting() is opens()
   with the lighting beside it; MapCards.pageSet()'s "sector" case asks SectorScreen.underPointer() first.
2. **The month lights its buildings** (mockup 4). As found, a sector's page in the panel (The month included) already lit
   its works on main (MapCards.pageSet, MapHooksCheck 7 "the same books in the panel"): the brief's item was true on main
   for the page, so it is asserted again (MapHooksCheck 19's first line) and not built twice. What mockup 4 has that main
   did not is ITS BUILDINGS "lit on the map" row by row: the building row under the pointer lights its own kind alone
   (MapBuildings.kind(), what Build's selected kind lights), and off it the works again. ITS BUILDINGS' info says so.
3. **The traffic lens** (mockup 5's "traffic lens on the map"). ui/MapLenses (new): every street on the map tinted in
   one colour, the model's word for the streets' flow (InfrastructureManager.isCongested() red, isStrained() amber, else
   green), a key at the free map's foot with the flow (getThroughputRatio(), Roads' "43% flow") and the thresholds
   (FREE_FLOW, STRAINED). Put on by the console's card of all the lenses ("Traffic") and by Roads' chip "Traffic on the
   map", which shows on in the accent; Traffic or the chip again, the console's None, and another city put it out.
4. **The chain's call-outs** (mockup 6). With The chain in the panel, two cards at the town's edge on the map: "In from
   abroad" at its west, an arrow in (ChainView's bought().abroad(), then the breaks - goods a sector here would make -
   most abroad first, three and the rest counted), and "Out to the world" under it, an arrow out (sold().abroad(), then
   the sectors that sell most abroad). Read once a month (ChainView.of), clamped into the map's free part.

## The calls (★), each with its recommendation

- ★1 Item 2 as found, not as written: The month already lit its works beside the panel on main; built the row-by-row
  lighting mockup 4 draws. Keep.
- ★2 The lighting only in the panel, where the map is beside the page; wide, the map is under the page and nothing is
  lit (as main's page sets). Keep.
- ★3 A losing sector's plants red, and the legend's one line the loss a month: mockup 1's red row on the map. Keep.
- ★4 THE GRAIN. The model keeps one flow for the city's streets (InfrastructureManager: trips, room, the streams;
  streets and highways split, both city-wide; highways at free flow by construction). No street, block or district has
  a figure, so the lens draws at that grain: every street one colour, and the key says so in its third line ("one flow
  for every street: the model keeps the city's, not a street's"). A street-by-street lens needs a model figure first:
  for Jerus, not queued.
- ★5 The streets tinted are the plan's surfaced streets (gravel, paved, the seams, under a highway); tracks (no road
  bought) and the highways themselves are not, the highways running at free flow by the model's construction. Keep.
- ★6 The key and the call-outs are drawn on the map's canvas, not as nodes: no scene graph, no Kept rules, no other
  batch's file; MapLenses records what the last frame drew for the checks. Keep.
- ★7 Traffic sits in the console's card of all the lenses, not in the wing's five (the wing is one height; a sixth
  button would wrap past it); Roads' chip is the near door. Keep, or Jerus moves it to the wing.
- ★8 The lens is a view, not saved (as a lit set is not): no save change, no SaveFileCheck owed; another city puts it out.
- ★9 Cheap: a district's street picture (256x256, one pixel a plot) is made once a plan, at most MADE_A_FRAME (4) a
  frame, the next frame asked while any is owed, and drawn as one image a district; nothing per pointer move (a row's
  enter and exit relight the map once, MapLit.set() keeps a set of the same kinds, and MapHooksCheck 18 counts no frame
  while the pointer moves on a row).

## Files, and the shared ones by name

- New: ui/MapLenses.java.
- SectorScreen (UX25's file; none of operationsPage, sectorCard, SectorPane or flowCard touched): listRow's one
  opens() call, buildingRow's two handlers, buildingsCard's info words, leaveCity's three lines, and its own section
  "UXM1: the row under the pointer lights its buildings on the map".
- MapCards (UX23's file), three edits beside: pageSet()'s "sector" case asks the row under the pointer first; relight()
  (new); toneLines()'s words are the credit legend only for the bank's set, else the row's.
- MapView: the lens field and four small methods in a section of their own; two lines in drawView, one in forget().
- BottomConsole: place()'s last lines tell the map its free part; trafficOn()/traffic(); Traffic in the card of all
  lenses; None puts the lens out too.
- InfrastructureScreen: Roads' one line and its chip, trafficSwitch().
- MapBench (shared bench): a section of its own (the pointer through the scene's mouse handling, rows, the lens's and
  the call-outs' records) and two pictures; PagePictures: the two pages after the opening policies, so that no other
  page's number moves. MapHooksCheck: sections 18-21, beside.

## The checks

(filled in below as they run)

## The trace

Interface only, so the playtest's trace cannot move: the model package's one changed file is MapHooksCheck (a harness
the playtest never runs), and every other change is in ui/, which no class the month runs imports (LongPlaytest
imports nothing of ui; the only main classes that do are AllChecks, the launcher CityBuilderSim and
SankeyPaneSections, none on the month's path). No 80 is owed.

## For the manual (not this batch's)

- Sectors, the list: in the panel, the row under the pointer lights the sector's plants on the map beside it; red for a
  sector losing money, the map's key saying how much a month.
- A sector's The month: its buildings are lit on the map beside the panel; the row of ITS BUILDINGS under the pointer
  lights that kind alone.
- The traffic lens: the console's lenses card, Traffic, or Roads' "Traffic on the map". Every street takes one colour:
  red congested (past 90% of the room, the flow falls), amber busy (85% or more), green clear. The city keeps one flow
  for all its streets, so the lens shows the city's, not a street's. None puts it out.
- The chain: in the panel, the map shows what the businesses buy abroad (and the goods a sector here would make) coming
  in at the town's west edge, and what they sell abroad going out under it.

## Left for Jerus

- A street-by-street traffic figure, if the lens should ever say which street is jammed (★4): a model batch first.
- Traffic in the console's wing beside Water and Freight, if wanted there (★7).
