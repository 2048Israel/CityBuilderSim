<!-- readiness: provisional -->
## changelog
### {next} — UX4, the needs sidebar — 2026-11-30, ready, see docs/queue/UX4-notes.md
The city's eleven needs stand as small circles at the window's right edge, 112 px wide over the map (UX1, mockup 1): homes,
jobs, food; power, water, health, schools, safety; streets, freight, land. A ring is how far the need is met, in its colour,
its word and a short figure beside it ("48% · short"); pointing tells its line, a click opens its page, and the one whose page
is open is lit. On a wide page the circles alone stand in the map's gutter. One reading: CityNeeds has one verdict for every
need (share, colour, word), which the sidebar, Build's tiles and rings, the Services rings, and the People page's homes and
hunger read. "Served" is said only of a need wholly met, red only under 100%, a ring is full exactly when its need is met.
Services' power is the peak hour's, the lesser of the plants and the wires: 5%, where it read "320% served, enough" in green
over a brownout; a care's is who is treated, so a fee half its people cannot pay reads 50%. The map's cards stand clear of the
bar. A month makes no node of it and moves no circle; NeedsBarCheck (new) holds it. The figures' trace is unmoved.
With it, KT3: since RES3 a landlord's home is weighed on the housing forecast, and each of the 14 built three of its own: for
its estimate, for the lender's rent, for the lender's roll. The landlords' Investors page built 42 a draw, its statement 42,
and the Build tab's Homes cards 84, each card being weighed twice. A draw builds one now (`BuildCard.homes()`) and hands it to
every home it weighs; a card is weighed once. Passed, not held: nothing outlives the draw. The month's catalogue was on one
already; an order built three (an estimate its lender never read, the lender's, and its count asked again) and builds one, so
LongPlaytest's 2,400 months build 6,738 forecasts for 11,321. On the laptop, loaded, at 9,547 people: the Investors page 264 to
38 ms, its statement 284 to 40, the Homes cards 729 to 62. No figure moves: the trace's eight md5s are main's, and 106 drawings
of the pages are main's node for node and pixel for pixel. BuildCardCheck section 15 (new) holds each home, weighed together,
to what it says alone, to the bit; KeptCheck section 47 counts the forecasts; seventeen mutations each read red.
docs/queue/KT3-notes.md.
## queued
| UX17 | UI section: the alert row's red from the one verdict (UX4, left to UX3's batch): an alert is red by the list's own level, so a road at 104 to 111% served is a red mark beside an amber "tight" circle; what its steps and its return read is decided with it | docs/queue/UX4-notes.md |
