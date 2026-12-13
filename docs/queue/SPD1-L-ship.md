<!-- readiness: provisional -->
<!-- At merge keep the existing SPD1 row. Mark the land part (AP3 and MWT3) shipped in SPD1-L, leaving AP9, AP4, AP14, MSC1, HA1-CLOCK and finally MKT1. -->
## changelog
### {next} — SPD1-L, faster land purchases in large cities — 2026-12-13, ready, see docs/queue/SPD1-L-notes.md
Buying the first plot in a city of 19.2 million took 7,026 ms, down from 47,830 ms.
Buying the next ten together took 5,936 ms, down from 529,877 ms. These were single trials
on the same laptop and a scratch copy of slot 6. The Land office prepared the ground separately
in 1,366 ms and 2.9 ms. Both purchases made zero Earth file reads on the screen thread.
The city reuses unchanged terrain counts and recounts water and unlinked resource sites once per order.
It still prices each plot in turn. A stuck highway link keeps its failed search until a purchase
touches the ground it read or another input changes. Prices, payments and receipts matched
exactly, as did all eight playtest traces. The save format stays the same.

## cost
The existing land and map checks reuse their cities. GatewayCheck trims the search area around
one hub to pay for the extra cases. The focused run fell from 2.774 to 2.483 seconds.
The two additional review cases reused the same pieces and took 2.506 seconds for the section
against 2.524 seconds in the paired run. The cold office check reuses its first draw for recovery.

## pending

## queued

## known-reds
