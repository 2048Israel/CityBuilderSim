<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-UX18-jruaKYiJ -->
<!-- readiness: provisional -->
## changelog
### {next} — UX18, placing on the map goes — 2026-12-03, ready, see docs/queue/UX18-notes.md
Placing on the map is gone (Jerus, 12-02: "get rid of it and remove the option to place it on the map"). The
Build card's "Place on the map", the footprint that followed the pointer, its tag and its reading of the ground
retire with PlaceGhost, PlaceBench and MapView's ghost; the card's one button orders where the map itself puts
it and says just the order, "Build n · $X" (or on credit, or why it is held), with no "on the best plot" under
it. The card, the console's quick-build tiles and the order bar all order through one path. Buying land from
the map stays as it was: the land tools, a click on an offer, its card. MapHooksCheck's section 14 now proves
the card has one order, the bare ground orders nothing and an offer's click opens its card. No model change:
the default playtest's trace is byte-identical before and after.
