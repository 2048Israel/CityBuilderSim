<!-- readiness: provisional -->
## changelog
### {next} — PLN2, the land at scale: buying and owning land costs what the land changed, not what the city owns — 2026-12-19, ready, see docs/queue/PLN2-notes.md
A purchase now costs what it changed, not everything the city owns. The ground's
figures are kept by tile, in regions of 16 x 16 tiles, and a purchase recounts
only the tiles it changed. The territorial sea is searched by block, and the bridge
survey starts from the far shore, not from every plot behind it. A draft whose square
would run off the planet at the world map's corners is not offered. Every price and
figure is the same to the cent: a four-city equivalence run matches byte for byte,
and so does LongPlaytest's trace. In PLN1's step probe the 1.5 million km2 purchase
now finishes with its months, save and load in 17.5 minutes; on main the buy never
finished. At 159,000 km2 the month after the purchase takes 1.3 s instead of 63 s.
