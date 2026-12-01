<!-- readiness: provisional -->
## changelog
### {next} — NGR1, a new city in a played game is the city founded in a fresh one (with LPM1, FO2, BMD1, UX5) — 2026-11-30, ready, see docs/queue/NGR1-notes.md
A city founded, or a save loaded, in a game that had played another kept 104 fields of it after a year: the bank's customers and
equity stood, so its founders' issue was not made, and the cash was 829.30 off at the second month, 9 people at the third.
buildWorld() cleared what was final by a list; the list is gone. Every field of Game is the city's and is put back to a new Game's own as
a city is founded or loaded, unless it says it outlives the city, with its reason (OutlivesTheCity, 27 do); a final field that does
not say so stops the class. The window's half-made state of the last city (a loan typed, an order's ticket, a security open, drawn-month marks,
the Sector tab's own Sector) goes at Found and Load, by each screen's leaveCity(), and the clock stands stopped; pages, views and
preferences stay. NewGameCheck 17-19: ten lives then a founding, every field and two months to the bit; every field poisoned; every
number and flag of the window. SaveFileCheck's walk reads which object too, and HBS1's exemptions for a used game are gone. LPM1: the land bought
since the last press is saved, with its dollars, so the month to come books it; older saves read none. The default trace does not move.
With it, FO2, the opening policies: Jerus, 2026-11-24: "just when they click found city a popup appears that of you want to put up some policies before game start, aka pension
food assistance amd ei, subsidy. like same as in policy acreen ... click and set or just skip and done". "Found the city" founds it as before
and shows the opening policies before the map: Pensions, Out of work, Food and Subsidies, the Policy tab's own cards over the same staged set
(`ui/OpeningPolicies`, drawn through `Kept`), nothing on the city until "Start the city" or Enter puts them on by the cards' own setters; "Skip"
or Esc is a founding nobody touched, with no line in the decision log. A city started with promises pays its first pensions in the first month
and collects contributions in the second, saves before the first press and plays on to the bit, and nothing of the last city is in the dials.
Nothing new is saved; the test players never see it; "Found with defaults" has been gone since 0.7.21. `OpeningPoliciesCheck` (the real window,
nine mutants red) and four promise cases in `SaveFileCheck` prove it. Main's pictures do not move but for the popup's five; the trace is main's. docs/queue/FO2-notes.md.
With it, BMD1, the research labs' descriptions and BuildMenuCheck's exit: The four Research Labs' build cards were empty (FS5). Each now says what it does in the model: 100 research posts in its
field that work the open problems the field's prize pays for, cheapest first; it sells nothing; a find pays the purse once,
split by the work done, the labs' part to Business Services; and one line on the state now (nothing open in a city founded the default
way, no prize set, a prize that pays for nothing, or the first problem a lab would take, from the model's own labTarget). BuildMenuCheck now
exits 1 on any failure; its assertions also find a description that says it does nothing ("Carries 0 trips") or counts a
thing of itself ("120 cars of cars"), and red on a mutated lab, transit line and prize. Read once, every other card's
sentence was mended where it was plainly false: the planted stand, transit lines, highways, substations, the refinery's units,
the sea terminals, the filling station, the Tank Farm, platforms, the Strategic Reserve, groceries, schools, childcare and
general care, and the iron mine's field. No figure moves and buildings.json is untouched; what is a design question is listed in the notes. docs/queue/BMD1-notes.md.
With it, UX5, the map's hooks, a card on a building and a page that lights its buildings: From UX1 (mockups 1, 2 and 9). A click on a building on the map opens a small card beside it: its icon, whose it is (the
city's in pink, the market's in violet, by its owner's name), what it does with its figure, its staff, its cost a month, how
many stand, and a link to its page; Esc, its ×, or a click elsewhere closes it, and it follows its building as the map moves.
A page about some buildings (a business's books, a service's page, Transit, Freight, Ports, Build with an order) has "On the
map" by its path: the map comes forward with them outlined, tinted by tile or district further out, a short legend of what
is lit, and the way back. In the panel they light by themselves. A need lights what answers it (UX4 calls it): no need has a
figure by district, so no district is tinted. The map's key has one fold, its button by the zoom. Every figure is a getter's
(MapBuildings, CityMap's read of what stands where); how the map is drawn is not touched, and no figure moves. A recorded sitting keeps the map's view and the card opened, and
replays to the same building; the lit frame and the pointer read the tiles in view, not the city. MapHooksCheck
(new) clicks all 149 kinds the young town draws and holds the set lit to the pixel; UiSteadyCheck 5 holds both still. docs/queue/UX5-notes.md.
## queued
| EIF1 | P3: before a city's first month the EI card reads "up to the insured maximum of $0 a month" and the pension card's figures stand against last month's payroll of $0, the Policy tab's words since OP1 and now the first a player sees, on the opening policies (FO2) | docs/queue/FO2-notes.md |
| EDL1 | The Earth reader's lock against the window: the globe's and the map's threads run at Java's lowest priority and hold EarthData's one lock while they inflate; on a full PC such a thread is not scheduled and the window waits on the lock (seen 2026-11-30: the first frame of a picture run stood still nine minutes, beside another session's runs; -XX:-UseThreadPriorities cleared it). Inflate outside the lock, or give those threads the window's priority. With it, three P3s of REV-UX5: the sea's path (CityMap.atSeaApart) is in no fixture of MapHooksCheck; section 12's held W is heard only in a focused window, and the globe's hold is not driven; ui/MapLit.java:268, a neighbouring district's site that reaches over 8 plots outside the view is neither counted nor tints its tile until a pan | docs/queue/UX5-notes.md 8 |
