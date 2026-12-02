# SW5 — the crews and site clock together

REV-SW3 finding 5, left explicitly by SW3 with SW4. The current quote takes
the maximum of its crews' wait and its own build-time floor. These limits
change as individual units open; their maximum is not their combined clock.
Two Coal Power Plants at output equal to 4/3 of one plant's monthly cap
quote 90 months but actually open in 105: 45 held by the crews, then 60 by
the remaining unit's cap. A player's queue [School, Coal] also needs the
plant's floor after the wait ahead, rather than the larger of those waits.

SW3's constant-output old-unit diagnostic also isolates the held crew
weights: with two old Small Steam units plus one new, the combined prefix
quotes 81.403/162.806/244.209 months but opens in 82/198/364. Its ordinary
rule weight falls from 150.643 to 100.428 to 50.214 as units open; actual
shares fall from 3.30455 to 2.30901 to 1.21285 points per month. The caps
53.8/35.8667/17.9333 never bind. Two grid units' first opening in m303
then frees crew weight. The baseline's two old units finish in m318,
versus its held quote 233.001. Thus a held full-batch share is also not a
native completion bound, even without a cap-held phase. Keep the true
native sequence: added old units m82/m198, grid m303, new unit m364.

Project both limits through the units and queue phases. Cover all eight
build-time kinds at crew-limited and cap-limited output, and observe the
actual first and final opening through the unchanged advance. The quoted
opening, shared site reader, automatic promise and WorksValue schedule
must agree. Keep the player's order, both owners' queue shares, money and
old saves intact. The finding belongs in ConstructionControlCheck section
11 and the queue cases of WaterFirstCheck; never weaken a conservation or
save assertion to pass it. SW3's retained red and characterization are in
docs/queue/SW3-notes.md.
