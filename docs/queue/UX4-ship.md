<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-UX4-q4EdEsS4 -->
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
With it, UX8, the figures read one way: every page now writes its money the same way. A figure in text is whole dollars under
$10,000, then three significant figures in k, M, B or T, and never past T: "$948k", "$14.2M", "$2.26T" (the sheet's
"$14,155,161.0k" and "$2,261.6B" are gone). A table takes the one unit its largest row needs, said once in its head ("in $
millions, rounded"), its cells bare figures to one decimal, an entry under that "<0.1": a sector's statements, the bank's and
the central bank's sheets, the fund's portfolio, the debt desk and the bonds. A chart's axis reads in its largest tick's unit
("$4T", not "$4000B"). The city's sign is one sign on every page ("D$" is gone), the minus stands before it, and "US$" or
another money's mark stands only where two moneys meet; a foreign mark that is the city's own sign gives way to its code. A
factor prints at most three significant figures ("×30.7k", "×0.0004"). The price of one share, bond, unit or building keeps its
cents to $10,000 and its dollars to $1M ("$10,049"); only totals and axes scale under that. What a city keeps is written in its
own money, and Zoning's pages read in km² throughout. Formats is the model's one place and ui/Money the interface's; the
planners' sentences keep their bytes and are read at the page (Formats.read()), so an old save's read the new way too.
FormatsCheck, MoneySignCheck, MoneyWordsCheck and CurrencyCheck hold it. docs/queue/UX8-notes.md.
With it, FAR1: the city fund's Activity drew a row for every lot each month its sector's bonds were written down: 3,974 nodes
on the nightly's city, and the nightly's KeptTimingCheck out of its 2 GB there. A month's write-downs of one sector's bonds are
now one line that opens to its lots, every figure the lots' sum and the record unchanged: 854 nodes, and the page's kept month
205.0 to 15.6 ms. The harness makes its months and its fresh pages in a call each of the toolkit's thread, which let them go,
and watches that they do: it found the sectors' hatched fill holding every page it was drawn on for the session, mended at the
cause. KT4: Household money's kept month, 25.7 and 38.6 ms with a cell's books open against a budget of 8, is 2.6 and 4.0: a
parking bill walked every lease of the city a household statement's cell; it reads a sum struck once a list of leases. The
trace's eight files equal main's. docs/queue/FAR1-notes.md.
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
## known-reds
KeptCheck | fixture: Term 20 callable sold through the model, its proceeds fund the treasury and its buyers owe the settle | HT1-H | 2026-11-30 | A sale of 599 billion thousands onto a treasury of 260 billion, read against the last bit of the treasury before it: cash 2.5953459787501007E11 to 8.586202286916831E11, paid 5.99085630816673E11, off by 1.220703125E-4, exactly one ulp of the new balance (2^-13, 12 cents in $599 trillion); the settle due is off by 0.0; the bound is two ulps of the OLD balance, 6.103515625E-5, and the sale crosses two binades. MoneyAudit's own tolerance at that size is 0.859, 7,000 times the miss: the money is whole. The other conditions pass (one sale, face 6.0E11 unsettled). main's 2026-11-26 row names the same signature on Term 10. Found in main's played city, which FC3 (0.9.237) moved: green on UX8's run on 0.9.236; UX4 touches no treasury, bond or booking code. The bound belongs on the larger balance.
## queued
| UX17 | UI section: the alert row's red from the one verdict (UX4, left to UX3's batch): an alert is red by the list's own level, so a road at 104 to 111% served is a red mark beside an amber "tight" circle; what its steps and its return read is decided with it | docs/queue/UX4-notes.md |
