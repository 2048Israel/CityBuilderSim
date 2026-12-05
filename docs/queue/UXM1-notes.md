# UXM1 - the map's half of UX21: plants lit, the traffic lens, the chain's call-outs: notes

Builder: Claude (Opus 5.5), headless, branch batch/UXM1 cut from origin/main at e6b876934 (0.9.280), 12-05.
The brief is QUEUE.md's UXM1 row, docs/queue/UX21-notes.md "Not built", and docs/studies/ux19/b (mockups 1, 4, 5, 6).

## Plan (kept current: what survives a compaction)

Slices, each committed whole:
1. L - the lighting (items 1, 2): SectorScreen.listRow's row under the pointer and buildingRow's (The month's ITS
   BUILDINGS) set a hovered Lit; MapCards.pageSet's "sector" case returns it first (UX23's file: three small edits beside,
   pageSet's case, relight(), toneLines by the set's key); red (Palette.BAD) for a losing sector (SectorsView.LOSING).
2. T - the traffic lens (item 3): ui/MapLenses (new): every street tinted by InfrastructureManager.getStatus()
   (Congested BAD, Busy WARN, Clear GOOD); per district a 256x256 street picture from CityMap.drawn(d).codeAt once
   planned(d) (no planning; MapLit's standOf path), MADE_A_FRAME a frame; MapView: field, traffic(on), two draw lines,
   forget. Console: "Traffic" lens button (BottomConsole.lensButtons), None puts it out; Roads: "Traffic on the map" chip.
   Key drawn on the canvas at the free map's bottom centre above the console (BottomConsole.place tells MapView the room).
3. C - the call-outs (item 4): The chain in the panel: "In from abroad" (ChainView.Chain.bought().abroad(), its breaks by
   abroad $) left of the city's edge box (LandMap.outline), "Out to the world" (sold().abroad(), links by sold abroad) below.
4. Checks: MapHooksCheck sections 18-21 (beside), pictures by PagePictures, notes, ship file.

Found so far:
- Item 2's account differs from the source: a sector's page in the panel (The month included) already lights its works
  (MapCards.pageSet "sector" case; MapHooksCheck 7 "the same books in the panel"). What mockup 4 has that main lacks is
  ITS BUILDINGS "lit on the map": built as the row under the pointer lighting its kind alone.
- Traffic grain: one city-wide figure (InfrastructureManager: load, capacity, streams; streets vs highways, both
  city-wide; highways at free flow by construction). No per-street, district or block figure: the lens draws at that grain.
