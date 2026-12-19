<!-- readiness: provisional -->
## changelog
### {next} — RW2, research dates and work, play unchanged — 2026-12-18, ready, see docs/queue/RW2-notes.md
The research model now knows a discovery's three dates apart, as RW1 proposed: its invention (the world's date), when
the city may first research it, and when it arrives from abroad if the city never finds it, with the wait between.
They come from a date rule each city holds: today's (every field's lag, no wait) for every city, so play is unchanged;
RW1's (research ten years early, the arrival twenty years late) kept for RW3, which switches it on, and for the checks.
The month's arrivals, the purse's deadline, the labs, the research preview and the timeline read the city's dates;
an arrival never comes before a discovery it needs, and research.json reports a loop of needs. Each project row on
Policy > Research now says when the discovery arrives from abroad, with the three dates in its (i). Nothing is saved.
## cost
The month runs today's arithmetic: on today's rule every date is the world's, by the same sums, and each
Research works its arrivals out once, when it is made. The new sections take about 3 s together on the laptop,
timed alone; no assertion was cut.
