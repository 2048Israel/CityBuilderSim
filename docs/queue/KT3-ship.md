<!-- readiness: provisional -->
## changelog
### {next} — KT3, one housing forecast a draw, not one a home — 2026-11-30, ready, see docs/queue/KT3-notes.md
Since RES3 a landlord's home is weighed on the housing forecast, and each of the 14 built three of its own: for its estimate,
for the lender's rent, for the lender's roll. The landlords' Investors page built 42 a draw, its statement 42, and the Build
tab's Homes cards 84, each card being weighed twice. A draw builds one now (`BuildCard.homes()`) and hands it to every home it
weighs; a card is weighed once. Passed, not held: nothing outlives the draw. The month's catalogue was on one already; an
order built three (an estimate its lender never read, the lender's, and its count asked again) and builds one, so
LongPlaytest's 2,400 months build 6,738 forecasts for 11,321. On the laptop, loaded, at 9,547 people: the Investors page 264
to 38 ms, its statement 284 to 40, the Homes cards 729 to 62. No figure moves: the trace's eight md5s are main's, and 106
drawings of the pages are main's node for node and pixel for pixel. BuildCardCheck section 15 (new) holds each home, weighed
together, to what it says alone, to the bit; KeptCheck section 47 counts the forecasts; seventeen mutations each read red.
