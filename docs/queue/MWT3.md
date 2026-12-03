# MWT3 - a purchase's own ground recount reads the Earth's file on the screen's thread

Found in passing by MWT2's mend (MWT2c2, 2026-12-02), outside its brief. After MWT2.

MWT2 moved every Earth read a map input or an office redraw makes onto the map's worker. The purchase itself still reads on FX: a row's Buy or the card's Buy calls `Game.buyLandParcels()` on the screen's thread, and `LandManager.landChanged()` recounts the city's ground there, `Landmasses.recount()` through `World.landmassAt()` (`LandManager.java` ~473, `Landmasses.java` ~247) and the water sites' recount (`HydroSites.java` ~125/192/283, `LandManager.java` ~474). In MapWaitCheck section 11's cold fixture (a fresh EarthData, the world's and CityLand's memories forgotten) one purchase made 51 Earth reads on FX; the section lets exactly those through (`MapWaitCheck.buyingLand()`) and holds everything else.

- First measure it on a played city (a copy of a slot on scratch, never the slot itself): if the month has already warmed every tile the recount reads, say so with the figure and close it with no code.
- If it is cold in play, the recount is model work in the purchase, not a read for the screen: warm its tiles on the worker before the Buy is offered (the card's and the rows' answers already read that ground), or prove another route keeps the purchase whole on the model's side. Never split a purchase across threads, and never let the month see half of one.
- The harness: MapWaitCheck section 11 holds the purchase's own reads too (drop `buyingLand()`), red by mutation with the cold read put back.
