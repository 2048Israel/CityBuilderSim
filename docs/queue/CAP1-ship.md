<!-- readiness: provisional -->
## changelog
### {next} — CAP1, the demo stops at January 1950 — 2026-12-12, ready, see docs/queue/CAP1-notes.md
Jerus (12-11): Early Access in late January 2027, "and then cap the demo" at
1950. The demo build (Build EXE.bat demo, docs/steam/demo.md) carries a marker
in its jar; CityBuilderSim.main reads it (DemoCap). There the clock stops when a
city reaches January 1950 (Game.ourMonth refuses the month, the window's clock
stops), and a closing screen gives the city's fifty years, says the save carries
over to the full game and opens its store page (app 5571850); every screen stays
open, play brings the screen back, a new city gets its own fifty years. The paid
build has no marker: its month is unchanged, no 80, no saved field. DemoCapCheck
(new, ~90 s on the laptop) proves both builds and a capped save playing on in
the paid one. It replaced no harness's seconds: none on main asserted the cap,
and 85 s of its own are one fixture every window section shares, a city the paid
build plays 587 months to January 1949; a month counter jumped on a young city
would cost less and prove no fifty-year save.
## pending
## queued
## known-reds
