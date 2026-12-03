<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-OBK1-cHv8pcWB -->
<!-- readiness: provisional -->
## changelog
### {next} — OBK1, the bond market's cost in household cells — 2026-12-02, ready, see docs/queue/OBK1-notes.md
The households' bonds cost a played month less, and nothing in it moves. Measured again on a played city at month
1,200, the three costs HS2 named (the order book's insertion, the settle's recount at every fill, the empty cells'
fold) had been mended already by AP8, AP11 and RES3, and none grew with the square of the cells. What the cells cost
now was each cell's bonds kept in a tree map: its lookups were 5% of the month and its recounts 2%. They are two
arrays in bond order now (BondFaces), so every walk and every sum is the one it was: the lookups fell to 1.8% of the
month, the recounts to 0.1%, the books' move of people from 12.3% to 7.2%. The saved city stepped on main and on OBK1
saves the same bytes, and the playtest's eight trace files are main's. BondFacesCheck holds the arrays to a tree map
operation by operation, and BondCheck checks the played city's cells against one.
