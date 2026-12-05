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
  bought) and the highways themselves are not, the highways running at free flow by the model's construction. Over the
  ground and under the boats, trains and lorries; but a notch inside the handoff, where the globe's picture is laid over
  the plane (MapView's swap, GlobeFrame.crossfade()), over that picture, or it hides them (MapHooksCheck 13). Keep.
- ★5b FAR OUT, THE FAR VIEW'S GRAIN. The lens plans nothing: it reads a district's plan where the map keeps it current.
  A map keeps CityMap.PLANS_KEPT (64) plans and the far view draws PICTURES_KEPT (128) district pictures, and an edge
  district's plan waits on its band's packing, which a picture does not draw: the big city's whole view had its pictures
  and no plan the lens could read, and its first two pictures showed no street. Where the plan is let go the lens reads
  the district's far picture (DistrictPicture, 8 plots a pixel, each pixel one plot of its 64 picked by a hash): its
  PAVED pixels, a sample of the paved streets in proportion, as the far view itself draws them, its gravel ground as
  there. Planning on the FX thread to draw every street would cost a frame its budget. Keep.
- ★6 The key and the call-outs are drawn on the map's canvas, not as nodes: no scene graph, no Kept rules, no other
  batch's file; MapLenses records what the last frame drew for the checks. Keep.
- ★7 Traffic sits in the console's card of all the lenses, not in the wing's five (the wing is one height; a sixth
  button would wrap past it); Roads' chip is the near door. Keep, or Jerus moves it to the wing.
- ★8 The lens is a view, not saved (as a lit set is not): no save change, no SaveFileCheck owed; another city puts it out.
- ★9 Cheap: a district's street picture (one pixel a plot near; farther out its plots pooled in blocks of 2, 4, 8... so a
  pixel is never under LEAST_PX, the block a street's where any plot of it is one, drawn unsmoothed: a one-plot street
  scaled under a pixel and smoothed would fade into the ground) is made once a plan (or far picture) and pooling, at most MADE_A_FRAME
  (4) a frame, the last pooling's standing in across a zoom's step, the next frame asked while any is owed, and drawn as
  one image a district; nothing per pointer move (a row's enter and exit relight the map once, MapLit.set() keeps a set
  of the same kinds, and MapHooksCheck 18 counts no frame while the pointer moves on a row).

## Files, and the shared ones by name

- New: ui/MapLenses.java.
- SectorScreen (UX25's file; none of operationsPage, sectorCard, SectorPane or flowCard touched): listRow's one
  opens() call, buildingRow's two handlers, buildingsCard's info words, leaveCity's three lines, and its own section
  "UXM1: the row under the pointer lights its buildings on the map".
- MapCards (UX23's file), three edits beside: pageSet()'s "sector" case asks the row under the pointer first; relight()
  (new); toneLines()'s words are the credit legend only for the bank's set, else the row's.
- MapView: the lens field and five small methods in a section of their own (streetsOverSwap() the checks': the layers
  a frame lays, counted); in drawView the streets (after the swap's globe picture where one is laid) and the key; two
  lines in forget().
- BottomConsole: place()'s last lines tell the map its free part; trafficOn()/traffic(); Traffic in the card of all
  lenses; None puts the lens out too.
- InfrastructureScreen: Roads' one line and its chip, trafficSwitch().
- MapBench (shared bench): a section of its own (the pointer through the scene's mouse handling, rows, the lens's and
  the call-outs' records, a still picture and the share of the way to a tone) and two pictures; PagePictures: the two
  pages after the opening policies, so that no other page's number moves. MapHooksCheck: sections 18-21 and one line
  at the end of 13, beside.

## The checks

The box held HF1's and GCL1's dry runs, NRD1's gate, DK1's dry run and HF1's ensemble all day, so these ran on the
laptop, one at a time (timing soft there); the hard timing is the gate's.

- The pick (`sh tools/pick.sh origin/main HEAD`): KnownRedsCheck (the ship file) MapCheck MapHooksCheck NewGameCheck
  TimingCheck, 5 of 305, all green (MapCheck and NewGameCheck merged with 0.9.280, the rest with 0.9.281); review not
  needed (no money, saves or threading in the diff).
- MapCheck (BridgeMapCheck with it), MapWaitCheck, NewGameCheck, PanelPagesCheck, DrawnEdgeCheck, MapHooksCheck: all OK.
- UiSteadyCheck: all OK, 191 pages (the two new pictures among them): none moves, rebuilds, grows or loses its place.
- MapHooksCheck, sections 18-21 (new) and 13's new last line: all OK, 252 OK.
  Each was red before its fix as it was built: 19's second row pointed at with the first row's place after a reveal
  scrolled the page (each row is now found just before it is pointed at); 20's None that did not redraw the page, so Roads' switch still showed on.
- The far view, found by the big city's pictures (★5, ★5b), each red by mutation first:
  - 20 "far out ... seen": the pictures with the lens on and off are taken once the map holds still (two running the
    same, MapBench.stillPicture()), and only the lens is put out, its key left out of the count: the first form, by
    None and at once, counted 200,484 pixels, most of them nodes still coming in, and passed with the lens doing
    nothing. Read as the share of the way each pixel moved to the tone (MapBench.toned(), a third or more): a green
    tint over grass moves no channel by 80. 117 pixels now, the young town far out.
  - 20 "a district whose plan is let go is tinted from its far picture": a picture of a paved band across, one down
    and a highway's band, through DistrictPicture.of(): its 63 paved pixels at 8 plots a pixel, 15 blocks at 32, the
    highway's none. Red before the lens read pictures (it drew nothing there).
  - 13 "a notch inside the handoff ... laid after it, over it": the Earth town is a street pixel or two at that scale,
    too few to read by pixels (one pixel moved a tenth of the way, on the image's edge), so the frame's order is read
    (MapView numbers the layers it lays). Red with the fix mutated off (the streets drawn before the swap), green with
    it. Its first form, by pixels, passed under the mutation: dropped.
- KeptCheck on the laptop: 3 reds, none of this batch's pages. Two are the HT1-H paper fixtures (the bank rules pane's
  floor, the six papers), box-tuned and red on main on the laptop; the third is section 83, Household money's kept page
  against a page built new, 200 to 327 pixels apart in its column at 2 of 3 months (the page's own column; nothing of
  this batch draws there). These are main's on the laptop: NRD1's control, main 0.9.280 (`e6b876934`, this branch's
  base) run with `--here KeptCheck` on the laptop, has "3 FAILED", the same picture and the two paper fixtures
  (NRD1-notes, The checks). After merging main 0.9.281 the same three lines again, word for word, and none other.
- Stale: one firm finding (CLAUDE.md's count of the interface's files, 106, now 107 with MapLenses): fixed. 0 firm since.
- After merging main 0.9.281 (NRD1): `--fast` green; KeptCheck the three lines above; PrizeCheck "all 283 ok" (NRD1's
  row retired); MapHooksCheck all OK, 252; TimingCheck (KeptTimingCheck with it) green, soft on the laptop.
- After merging main 0.9.282 (DK1, no interface): `--fast` green. The orchestrator's go (no review owed: interface
  only, every changed file in ui/ or a check; the pick is 5, so no dry run).
- Timing on the laptop: the pick's MapCheck read nine timing lines soft, among them 18's month of map work at 5B, 67.2
  ms median against 19, with the full redraw it is measured against at 131.0 in the same run: the laptop's load.
  18 draws no MapView or lens; the lens's streets are one boolean read with the lens out (★9). No budget
  raised; the box was never free for `--timing`, so the gate's run is the hard verdict.

## Pictures

In docs/queue/UXM1/. By `ui.PagePictures playtest 115 0` (the young town, month 120) and `playtest 2400 1` (the big
city, month 2,406), the before on main at e6b876934 (a spare worktree, its own PagePictures) and the after on the
branch. PagePictures has two new pages, `map-traffic` (Roads, the lens on) and `map-list-hover` (the list, the pointer
on the first losing sector with works, or the largest).

- `roads-young-before.png` / `traffic-young-after.png`: Roads in the panel; after, the town's streets green (100% flow,
  clear) and the key at the map's foot, its third line the grain.
- `traffic-big-after.png`: the big city's whole view, 93% flow, congested, red. Its districts' plans are let go there, so
  the lens tints their far pictures' paved pixels (★5b): the grey street dots of the far view turn red, at its grain. The
  two takes before showed no street at all.
- `list-big-before.png` / `list-hover-big-after.png`: The list; after, the pointer on Retail, losing $10.7B a month: its
  districts red on the map (far out, the districts that hold its works tinted, as a page's lit set is there), the
  legend's line the loss.
- `list-young-before.png` / `list-hover-young-after.png`: The list in the young town, which has no losing sector (0 of 25),
  so the pointer is on the largest with works, Construction: its Construction Depots and Builders' Yard lit on the map,
  the map's card naming them, 5 and 1, one more on site.
- `chain-big-before.png` / `chain-big-after.png`: The chain in the big city; after, "In from abroad $246B a month" at
  the town's west (steel, building materials, thermal coal and 14 more a sector here would make) and "Out to the world
  $605B a month" under it (Manufacturing, Automotive, Industry). Its districts are still drawing (hatched) when the
  picture is taken, as on the before.
- `chain-young-before.png` / `chain-young-after.png`: The chain; after, "In from abroad $33.7k a month" at the town's
  west (crops, fruit, drinks, and 11 more a sector here would make) and "Out to the world $44.3k a month" under it
  (Industry), the figures the page's BOUGHT ABROAD and SOLD ABROAD.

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
