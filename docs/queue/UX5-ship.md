<!-- readiness: provisional -->
## changelog
### {next} — UX5, the map's hooks: a card on a building, a page lights its buildings — 2026-11-30, ready, see docs/queue/UX5-notes.md
From UX1 (mockups 1, 2 and 9). A click on a building on the map opens a small card beside it: its icon, whose it is (the
city's in pink, the market's in violet, by its owner's name), what it does with its figure, its staff, its cost a month, how
many stand, and a link to its page; Esc, its ×, or a click elsewhere closes it, and it follows its building as the map moves.
A page about some buildings (a business's books, a service's page, Transit, Freight, Ports, Build with an order) has "On the
map" by its path: the map comes forward with them outlined, tinted by tile or district further out, a short legend of what
is lit, and the way back. In the panel they light by themselves. A need lights what answers it (UX4 calls it): no need has a
figure by district, so no district is tinted. The map's key has one fold, its button by the zoom. Every figure is a getter's
(MapBuildings, CityMap's read of what stands where); how the map is drawn is not touched, and no figure moves. A recorded sitting keeps the map's view and the card opened, and
replays to the same building; the lit frame and the pointer read the tiles in view, not the city. MapHooksCheck
(new) clicks all 149 kinds the young town draws and holds the set lit to the pixel; UiSteadyCheck 5 holds both still.
## queued
| EDL1 | The Earth reader's lock against the window: the globe's and the map's threads run at Java's lowest priority and hold EarthData's one lock while they inflate; on a full PC such a thread is not scheduled and the window waits on the lock (seen 2026-11-30: the first frame of a picture run stood still nine minutes, beside another session's runs; -XX:-UseThreadPriorities cleared it). Inflate outside the lock, or give those threads the window's priority | docs/queue/UX5-notes.md 8 |
