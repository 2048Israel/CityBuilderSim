<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-UX24-3Qc9uNc7 -->
<!-- readiness: provisional -->
## changelog
### {next} — UX24, one Sankey drawer for every flow — 2026-12-03, ready, see docs/queue/UX24-notes.md
Trade's river and every business's Operations card are drawn by one Sankey drawer (Jerus, 12-02: "diagrams like
sankeydiagrams"): `Sankey` (pure: nodes, links FLOW, ABROAD or CLOSING, a builder that refuses a negative and adds the one
closing band a node needs, `foot()`, the layout to scale with its MIN_PX hairlines counted) and `ui/SankeyPane` through Kept,
with a camera (the wheel, a drag, a double-click to focus, Fit, an overview; laid out again at the zoom, so the text keeps its
size). `TradeRiver.of` replaces `TradeScreen.bopRiver` (its deficit or surplus the closing band, `|balance()|`);
`SectorFlow.sankey` draws what goes in, the plant and what comes out over the Operations rows; the refinery's and the industries'
pictures paint with the same ribbon. SankeyCheck (new) holds every width to the figures it splits within a cent on the young
town month by month and the city of millions, the pane kept across the clock, and its camera; each of its five sections is red
by a mutant. No month moves.
