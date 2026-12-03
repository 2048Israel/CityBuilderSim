# KPZ1 — three seams of Kept: the Profit axis, the book panel's node, the Finances panel's empty book (with KBQ1 and FPA1)

Requirements: the KPZ1, KBQ1 and FPA1 rows in `QUEUE.md`, `docs/queue/KBQ1.md`,
`docs/queue/FPA1.md` (with its N1 and N2), HCT1's notes (origin/batch/HCT1,
`docs/queue/HCT1-notes.md`, the Profit pair and section 58) and SFP1's notes.
Cut from origin/main `4900d053f`; merged main `29b348201` (HT1-H, 0.9.254) and
`77376cddf` (WM2, 0.9.255), `2323f9252` (CRL2, 0.9.256) and `fda9674de` (MWT2,
0.9.257).
Interface only: no model, save or month-order line changes, so no trace moves
and no ensemble is owed.

## KPZ1: the Profit page's axis, -0.0 against 0.0

**Cause, confirmed as HCT1's helper traced it.** `WalkRows.rows` starts
`low` at +0.0 and sets `zero = -low * scale`; a walk that never goes below
zero (and a zero range, scale 0) gives `zero = -0.0`, and the one-pixel axis
is given `translateX = Math.min(zero, BAR - 1) = -0.0`. OpenJFX's
`DoublePropertyBase.set` skips `0.0 == -0.0`, so an axis built new keeps its
default +0.0, while an axis Kept hands back from an earlier walk below zero
(translateX > 0) takes -0.0. `KeptBench.codeSet` compares boxed values
(`Objects.equals`), so the kept signature alone carries
` -fx-translate-x=-0.0`. Not only a zero range: any walk whose low is +0.0.

**The caused proof** (`KeptCheck.walkAxisProof`, `KeptBench.walkAxisProbe`,
run in `main` after the gutter proof, on an isolated bench): walks in units of
100 (A: 2, -5, total -3, axis at 126.0; B: 5, -2, total 3; Z: all nothing;
C: 1, -5, total -4, axis at 168.0), each move its own pool, the kept page
against the walk built new by signature, every double property to the bit
(translate, layout, scale, rotate, opacity, a region's six sizes), bounds to
the bit, pixels, and the unchanged redraw's made count. Red on main (4 of
19): A to B and A to Z, signature and bits, kept -0.0 against 0.0 at
`.../Row[0]/Stack[1]/SizedRegion[0] translateX`; bounds, pixels and the
unchanged redraw green (the signed zero moves no pixel). The two controls
green on main and after: C kept against B built new parts every comparison
(168.0 against 0.0), and B kept with its axis alone moved a pixel parts
signature, bits and pixels: the comparisons see a real translation.

**The mend**, the walk, not the comparison: `zero = low < 0 ? -low * scale : 0`.
The proof 19/19 green.

## KBQ1 and FPA1: one cause, the panel's bands read before its head's price

**Cause.** `FinancesPanel.draw` built the page, asked `fin.alertBands()`,
then the head's `fin.figures(all)`. A nonempty book's page calls
`g.bookDesk()` (priceTheDebtMarket + updateInterest) itself, before the bands;
the EMPTY book's page returns first ("Nothing outstanding."), so its first
price of the draw was the head's, after the bands. The bands then read the
month's last rate and overdraft, one draw late: the next draw, unchanged,
makes the band (KBQ1), and a page built new after the kept draw already has
it (FPA1). The wide sheet asks its head's figures before its bands, so it was
right. `bookDesk` is idempotent once priced (same inputs, same rate): there is
no feedback; the one transition is the stale month-end price.

**The caused proof** (`KeptCheck.emptyBookPinProof`, its own scratch city,
two months played): the book empty, cash D$2,591.08, a month's GDP D$6.70 and
tax revenue D$1.57, the rate -10.000000000 points below a 13-point ceiling.
The overdraft the model's own price pins at, bisected on
`DebtManager.rateOwing` to D$4: D = D$12,052.22. The treasury put at -2D
(`setCashForTest`, not repriced), then drawn: into the pin and out of it in
the panel, wide and back, and the wide control into the pin. Red on main, 9
fails: into the pin the bands read -10.0 not pinned and the draw left 0.0
pinned; the page lacked the band; kept content 119 px against 211 built new
(SFP1's 189 against 281: the same 92-px band); the unchanged draw made 21
nodes, "Overdrawn by $24.1M..." and "Your rate is pinned at the top of the
curve" with its door (KBQ1). Out of the pin the stale band stayed (211 against
119); its unchanged draw only drops, so only the signature and pixels see it.
Wide, back, and the wide control green on main.

**KBQ1's receipt** in `pageKeptCaused`: an unchanged draw that makes a node
prints its count, the made and dropped words, and `getRate()-ceilingRate()`
with `atCeiling()` before the draw, at each read of the bands (the bench hook
`FinancesScreen.bandsRead`, null in play, set by `KeptBench.onBandsRead`), and
after. The check itself is unchanged.

**The mend**: the panel asks its head's figures after the page and before the
bands, as the wide sheet does (data only, no node made, so no Kept order
moves). The proof 28/28 green.

## FPA1's N1 and N2 (REV-SFP1)

**N1.** The power row is known by `SectorFlow.POWER_SOLD`, used by
`SectorFlow.of`, `SectorScreen.outputWords`, `SectorFlowCheck` and KeptCheck's
SFP1 rows; its caption is `SectorFlow.POWER_SOLD_WORDS` ("made by its own
plant past its draw, sold to the grid at the tariff") instead of its name
again. Renaming the row now renames what the screen knows it by.

**N2.** Caused on main: a steady sale at the observed face, 4,313,910,641,
its four bidders each a fraction of it so 231 band vertices stand mid-height,
a pixel clear of foot and top; the dust takes the face to 4,313,910,650
(9,437,184 ulps). It moves four mid-height vertices across a float's rounding
(band 2, sample 53: y 94.8256339792037 to 94.82563422783407, its float
94.82563 to 94.82564, 7.63e-6 px) and leaves the raster identical, and the
float path repainted it: red, "unchanged drawing does not repaint" (1 paint, 0
pixels), with the two "on that grid" checks. Mend: `AuctionChart.path()` puts
a shape's coordinate on 1/`PATH_GRID` px, 256, Marlin's subpixel positions
across a pixel (javafx-graphics-21-win.jar, `com.sun.marlin.MarlinProperties`:
subPixel_lg_X default 8, subPixel_lg_Y 3 under "quality"; the harness reads
`MarlinConst.SUBPIXEL_POSITIONS_X` at run time and holds the dial to it). A
multiple of 1/256 under 2^16 px is exactly a float, so what is stored,
compared and painted is still one value (AU1's law). The y mapping and the
yield range are `heightOf` and `yieldRange`, which `prepare()` calls and the
harness calls by reflection (the 1.4 is the dial `FACE_AT_TOP`). AU1 145/145
(was 122): the subpixel bank step still moves its dot 0.074 px and repaints,
every resize repaints and equals fresh, both new mid-height positive controls
paint (12,828 and 1,320 pixels).

## Calls

- ★ KPZ1 mends the walk (`low < 0 ? -low * scale : 0`), as the row says; the
  signature, its boxed comparison and every bit stay as they are. A signed
  zero in a geometry is the one difference a kept node can carry that a new
  one cannot, and only where code computes -0.0.
- ★ KBQ1 is FPA1's cause, not a separate one: the receipt and the caused
  proof both show the bands one draw late, the made words the pin's band and
  the overdraft's. One mend for both, the panel's read order.
- ★ The bench hook in `FinancesScreen.alertBands` (a static Runnable, null in
  play) follows `Kept.layoutObserver`: the only way to read the rate "between
  the page's and the head's strikes", as KBQ1's brief asks.
- ★ The caused proofs run on their own benches and cities before the played
  city's sections, so no played month moves and the shared fixture is the
  same city it was.
- ★ N2's grid is the rasterizer's (Marlin's 256 horizontal positions), not a
  tolerance on money: AU1 refused a whole-pixel quantum, which would miss
  antialiasing, and this is 1/256 px. A dust that straddles a grid step still
  repaints, painting a geometry that differs by a step: a vertex moved
  2.5e-7 px straddles one once in about 16,000, so with the fixture's 231
  mid-height vertices about one dusty month in 70, where the float path
  repainted nearly every one.
- Retiring the known reds: `tools/known-reds.sh` vetoes only rows whose queued
  fix is the batch's own id, so FPA1's row is re-filed in the ship file under
  KPZ1 (it replaces main's and is removed at the gate). HCT1 files KPZ1's and
  KBQ1's; if HCT1 ships first they are re-filed the same way.

## Checks

- Drivers (throwaway, outside src, a fresh scratch city): KPZ1 4 red of 19 on
  main, 19/19 mended; FPA1/KBQ1 9 red of 28 on main, 28/28 mended; AU1 3 red
  of 145 on the float path, 145/145 on the grid; SFP1's output rows 4/4 with
  the new caption.
- KeptCheck whole on the laptop (the box held by WM2's and CRL2's dry runs).
  Before the mends, on `4900d053f` with the proofs: the 9 caused reds above,
  and the played city's section 58 (m6176) drew the empty book without the
  pin, so FPA1's panel line passed there: the caused proof carries it. Mended,
  on 0.9.254: 8 FAILs, all played-city fixtures (PAPER 0 of 6 at m6138 and
  m6296, the native Term and Linked through m6228 and m6286, the lasting
  line). Control, main `77376cddf` (0.9.255) on the laptop, `--here`: the
  same 8, word for word. The two logs past the played city are equal, object
  identities aside, but for AU1's N2 lines and the subpixel fixture's dot
  (0.0778 to 0.0742 px, the grid): the proofs move no played month, and the
  8 are this PC's city (HT1-H's PassThroughCheck notes: the box's and the
  laptop's played cities part), green in HT1-H's 0.9.254 box control (6801
  OK, PAPER 6/6). FPA1's panel line OK in both. ★ The ship file names six of
  them as main's (the orchestrator, 12-02) under HT1-H2, the queued row that
  carries HT1-H's played-city premises; the seventh, the PAPER line (red
  twice here), is main's own row under HT1-H2, filed by CRL2.
- `./batch-check.sh --fast` on the merges of 0.9.255, 0.9.256 and 0.9.257:
  exit 0, maps regenerated, Stale 0 firm; SectorFlowCheck green.
- **The dry run on the box** (the go 12-02 21:03, merged 0.9.257 at
  `51220bd34`; run `/home/jerus/cbs/runs/cbs-gate-KPZ1-qHDNFsix`): gate exit
  0, the whole suite in 2,877 s, exit 3, known red only (DenominationCheck,
  GroundSkipCheck, HoldersCheck, HousingDoorCheck, KeptCheck, LongPlaytest,
  MonetaryCheck, OrderDoorCheck, PlanCheck, RailDrawCheck, RoadCheck), no
  unnamed line. KeptCheck 1 FAIL of 6,860 in 425.8 s: the PAPER fixture's
  second reading (0 of 6), main's row under HT1-H2 (CRL2's dry run had it
  too, at m6298). The three Profit lines CRL2 filed under KPZ1 (the Profit
  page and both waterfalls) and FPA1's panel line are OK on the played city,
  as are 1,977 unchanged-draw lines and the 70 KPZ1, FPA1, KBQ1 and N2 proof
  lines: the four rows are retired by the ship file (KPZ1's own vetoed, FPA1's
  re-filed under KPZ1).

## For the manual

None: a kept page now equals a page built new where it did not (the Profit
page's axis, the Finances panel's alert bands on an empty book), and the power
row in a sector's output says what it is. No figure or rule a player reads
changes.
