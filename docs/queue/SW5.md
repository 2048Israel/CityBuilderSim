# SW5 — the crews and site clock together

REV-SW3 finding 5, left explicitly by SW3 with SW4. The current quote takes
the maximum of its crews' wait and its own build-time floor. These limits
change as individual units open; their maximum is not their combined clock.
Two Coal Power Plants at output equal to 4/3 of one plant's monthly cap
quote 90 months but actually open in 105: 45 held by the crews, then 60 by
the remaining unit's cap. A player's queue [School, Coal] also needs the
plant's floor after the wait ahead, rather than the larger of those waits.

Project both limits through the units and queue phases. Cover all eight
build-time kinds at crew-limited and cap-limited output, and observe the
actual first and final opening through the unchanged advance. The quoted
opening, shared site reader, automatic promise and WorksValue schedule
must agree. Keep the player's order, both owners' queue shares, money and
old saves intact. The finding belongs in ConstructionControlCheck section
11 and the queue cases of WaterFirstCheck; never weaken a conservation or
save assertion to pass it. SW3's retained red and characterization are in
docs/queue/SW3-notes.md.
