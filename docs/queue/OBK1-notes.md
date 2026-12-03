# OBK1 - the bond market's cost in household cells, the same to the bit

Built by Claude (Opus) headless, 2026-12-02, on `batch/OBK1` cut from main fda9674de (KPZ1's 8b804ae18 merged in). The brief:
QUEUE.md's OBK1 row and `docs/queue/HS2-notes.md`, "The month's cost". No ensemble (the trace is the same byte for byte);
no save field; no screen; the manual is not this batch's.

## 1. What was found: the brief's three costs were mended before OBK1 measured them

HS2 measured the brief on main 24b7bfcbc (2026-11-19), before AP8 (0.9.217, 11-27), AP11 (inside HO1, 0.9.247) and RES3
(0.9.216). Measured again on today's main, the three costs it names are 0.05% to 2.2% of a month, and none of them grows
with the square of the cells any more:

| the brief's cost | what mended it | today's main, m1200, share of the month (two JFR runs) |
|---|---|---|
| `OrderBook.rest` inserts by a linear scan | AP8: a side in known order finds the place by halving | 0.85 / 0.46%; in play **0 orders walked** a rest from the second month after a load |
| `Household.recountBonds` at every fill | AP11: `postHouseholds` and `sellForCell` defer the settle's recounts to one a cell | 2.08 / 2.33%, of it the settle 0.3 and `foldTouched` 0.25; the rest the write-downs (0.9) and `followThePeople` (0.5) |
| `foldEmptyCells` spreads every bond of an emptied cell over its group | RES3: only cells with no households are cleared, and their amount is the face times 0 households | 0.05%; `spread` never runs (0 samples: an amount of 0 is skipped) |

**The city.** The test player's city (LongPlaytest's founding as `probeFounded()` sets it up, auto-built), played on main's
classes to m1200 and saved on scratch (`C:/Users/Jerus/AppData/Local/Temp/obk1-scratch/city`, never a slot of Jerus's):
69,235 people, 141 cells (130-136 with households, 105 not empty), 26,400 households, 68-70 corporate bonds of 8
issuers, each cell holding 53-56 of them (70 at most), 2,300-3,000 orders resting. JFR (`profile`) of 120 months
(m1207-m1326) after 6 warm, on the laptop beside other builders: the shares are the finding, the milliseconds are not.

**The book in play** (an `OrderBook.Probe` on every bond book of the saved city, main's path, 6 months; the probe's
extra counters were a measuring build only, not shipped): m1201, the month after the load, 3,903 rests, 3,075 halved and
23,818 orders walked (the loaded sides are unknown until they empty, as AP8 says); m1202-m1206, 4,635-5,213 rests a
month, **every one halved and 0 walked**, and the scans of the other side read 5,695-6,852 orders a month, about 1.3 an
order. So neither the insertion nor the scan grows with the square of the cells on today's main.

**What the cells cost now** (main, the two runs): every bond is a stock of the books (`HouseholdBalance.stocks()`), read
for every cell and every move of people, from each cell's `TreeMap<Integer, Double>` of holdings. Its lookups
(`Household.bondFace`) were **5.10 / 4.70%** of the month, through `carryTheFlows`, `moveStock`, `heirsTake` and
`passOn`; its recounts 2.1 / 2.3%. `followThePeople` (run twice a month: the books' and the housing census's) was
12.3 / 12.5%. That is the cause this batch builds to (★ call 1). It grows with the cells times the bonds, not the
square of the cells.

**99 cells** (★ call 4): every city on today's main has 141 (HS2's stages), so 99 would be the tree before HS2, which
lacks AP8, AP11 and RES3: that comparison is HS2's own table. The scaling is shown by the counts above instead.

## 2. What changed

- **`BondFaces`** (new, `src/main/java/ham/citybuildersim/BondFaces.java`): a cell's bonds as two arrays in id order,
  the ids and the faces, the order the TreeMap kept them in. `face(id)` is a binary search of an `int[]`, `total()` the
  faces summed from the first id, exactly the TreeMap's `values()` summed; `putFace` and `removeFace` shift the
  arrays. It is a `Map<Integer, Double>` (`AbstractMap`) for every caller that walks or compares the holdings (the bond
  market's walk of a cell, the save, the financial owners' finding, the harnesses), unchanged; its walks are in id order,
  `remove()` on a walk drops the last one returned, an entry's `setValue` writes through, a bond added during a walk
  stops it (fail-fast, as TreeMap's), and a null key or value is refused (no caller sets one).
- **`Household`**: `bondFace` is a `BondFaces`; `bondFace(id)`, `putBondFace` and `recountBonds()` call its unboxed
  `face`, `putFace`/`removeFace` and `total()`. Nothing else in the file (LQ2's dead flag is elsewhere in it).
- **`HouseholdBalance.stocks()`**: a bond stock's `set` is `c.putBondFace(bond, v)`, the same rule it spelled out (a
  positive face put, anything else removed). One line.
- No held figure (★ call 3): the total is recounted at the same calls as before, from the same faces in the same
  order; nothing is cached that a path could leave stale.

**After** (the same saved city, the same 120 months, the build's classes): `Household.bondFace` 1.81%, `recountBonds`
0.11%, the write-down (`BondMarket.writeDown`) 1.93 -> 0.53%, `followThePeople` 12.3 -> 7.19%, `advanceMonth` 11.2 ->
7.91%, `BondMarket.takeMonth` 4.9 -> 4.1%. The population at the end, 107,418 at m1326, is main's in both runs.

## 3. The same to the bit: how it was proved

- **The saved city, both trees** (main 8b804ae18's classes, built from `git archive` on scratch, against the branch's):
  m1200 loaded, 24 months stepped, saved. Every file of the save is the same byte for byte (the slot's history, map
  and their `.bak`s, the autosave's history and map, the slot's `.bak`) but the slot's JSON and the autosave's JSON,
  which read key by key differ in `savedAt` alone; and a month-by-month trace of the people, the treasury's cash and
  the cells' bonds (raw bits) is the same.
- **The auto-built city from its founding, both trees** (`OBK1Played`: LongPlaytest's founding as `probeFounded()` sets it
  up, automatic building on, played to m1200 and saved): 69,235 people and the same cash on both; the slot's history and
  map the same byte for byte, its JSON different in `savedAt` alone, read key by key. (The autosaves are of different
  months, 1153 and 1177, as the clock times them, so they are not compared.)
- **LongPlaytest's 2,400 months with `-Dplaytest.trace`, both trees** (the default founding, 2,405 months, main 8b804ae18
  against the branch at e2ab8a200's classes, the laptop): the eight trace CSVs the same byte for byte, so no ensemble:

  | trace | main = OBK1 |
  |---|---|
  | t-bank.csv | 97118f4ce42bf5a727ba52f4ae21a70b |
  | t-bonds.csv | aebf8dc34e857edeafce935384b72290 |
  | t-borrow.csv | 4d6718461476e29373b55dd4f90c7df9 |
  | t-build.csv | ce62a28936d4bb3f449d32e29e83a821 |
  | t-house.csv | 77278782ab5fa00bf9f7395258bf831c |
  | t-labour.csv | edf115052b6c05ef3b1f4ea050611449 |
  | t-month.csv | 6cbc8d5b9b0b07f5e371ad9a8bfc59e1 |
  | t-pop.csv | b7b2568edaa2d7ce646fa7a5e6765d91 |

  The printed report the same line for line but its clock times (the run's 2,735 s on main against 1,905 s, under
  different loads); both red on main's own known `LongPlaytest | industry stands farther out than the homes` at m2400
  (CL7's row in known-reds).
- **`BondFacesCheck`** (new, 2.5 s, registered in `AllChecks` after `BondCheck`): 1. 400,000 seeded operations of every
  kind a caller makes, on the arrays and on a TreeMap, with faces that tie, vanish, go negative, sit at a double's
  edges and are NaN: every read, every walk (entries, ids, faces), the total after every operation, equals and
  hashCode both ways, the same to the bit (0 differed); a bond added during a walk stops it, and so does a bond removed
  (by `remove` or `removeFace`) or a `clear()` while one is still to walk, as the TreeMap's walk does, where a walk
  that removed its own bond and read the last ends quietly when that last is removed, as the TreeMap's does
  (REV-OBK1's P2, 93f1741b6). 2. A total whose order
  matters (1e16 and two 1s put in descending id order: 1.0E16 in id order, 1.0000000000000002E16 in the order they
  came): the total is the id order's. 3. A cell's `setBondFace`, `putBondFace`, `recountBonds`, a reform's scale and
  `clearAll` against a TreeMap twin, 20,000 steps, 0 differed.
- **`BondCheck` 9d** (new section, after 9c): the played city's cells (103 holding bonds, 19 bonds) each walked, read
  bond by bond and summed as a TreeMap of the same holdings gives, 0 differed.
- **Mutations** (each into a scratch class folder ahead of the build's, `BondFacesCheck` run): the total summed from the
  last id: 4 FAIL; a new bond appended rather than placed: red (the walk's equality stops on a bond not found); a
  walk's `remove()` that skips the next bond: red (the twin walks past its end); `replaceAll` missing the last bond:
  5 FAIL; `removeAt` leaving the faces unshifted: 6 FAIL; the walk's `hasNext()` back to `next < size` (the P2 as it
  was): 2 FAIL, the removal and the clear; the walk's `remove()` not resetting `end`: 1 FAIL, the quiet ending.
- **The review:** REV-OBK1 (Claude, a stranger) gave SHIP on fb9e8e60c (the faces survive, the order holds, no caller
  changes a cell's bonds inside its own walk, the save is unchanged, nothing is weakened), with one P2: the walk read
  `next < size`, so a removal from outside with one bond still to walk, or a `clear()` mid-walk, ended it quietly and
  skipped that bond, where TreeMap's throws. Mended to its words at 93f1741b6 (`end`, the size the walk last knew;
  `hasNext()` reads it once the map has changed from outside). The proof of the same to the bit stands: with no change
  from outside, `hasNext()` reads `next < size` as before, and no caller changes a cell's bonds inside its walk.

## 4. The checks

- `./batch-check.sh BondCheck BondFacesCheck` on fab25b0a5 (the laptop; the box had LQ2): both exit 0.
- `./batch-check.sh --fast` on 1cc46bcc2 (MSB1's main merged): compile OK, the maps regenerated (c126f9eec), Stale 0 firm
  findings, exit 0.
- `./batch-check.sh BondFacesCheck BondCheck HouseholdCheck HouseholdFlowCheck DenominationCheck SaveFileCheck
  CapitalGainsCheck ReadPathCheck HousingMarketCheck` on c126f9eec (the gate box): exit 3, main's known reds only:
  `DenominationCheck`'s decade twins (HCT1's rows in known-reds, the housing clearing's served order); the other eight
  green.
- The pick (`sh tools/pick.sh origin/main HEAD`): ALL (294; `AllChecks.java` runs the suite, and `Household.java` has 74
  readers); review needed, money: `BondFaces.java` (the threading word is its fail-fast walk's
  `ConcurrentModificationException`: no thread is added, and the save still reads the cells on the month's thread,
  `Game.prepareSave`/`fillSave`, as with the TreeMap).
- The dry run (`sh tools/gate.sh OBK1 --dry-run`, the gate box) on bd4985e71, main 4b63145c6 (0.9.264, UX18) merged:
  gate exit 0; the suite 2,708 s, exit 3, known reds only (DenominationCheck, GroundSkipCheck, HoldersCheck,
  HousingDoorCheck, KeptCheck, LongPlaytest, MonetaryCheck, OrderDoorCheck, PlanCheck, RailDrawCheck, RoadCheck), none
  NEW; run `/home/jerus/cbs/runs/cbs-gate-OBK1-cHv8pcWB`.

## 5. The calls

1. ★ **Built to the cause, not the brief's three.** The three were mended by AP8, AP11 and RES3 (section 1); the cells'
   cost left is the TreeMap of holdings. Recommended: this, and say so (the brief: "If the cause differs from the
   brief, build to the cause and say so").
2. ★ **The scan of the other side left as it is.** I built a stop for `OrderBook.submit`'s scan on a side in known order
   (no order past twice the rounding band can cross) and measured first: 1.3 orders read an order in play, so it would
   save nothing measurable, and it is money code. Withdrawn before any commit. Recommended: leave it until a city shows
   the scan growing.
3. ★ **No held figure.** The arrays change how the faces are kept, not when the total is struck.
4. ★ **No 99-cell city** (section 1): measured on today's main at 141, with counts.
5. ★ **A harness of its own** (`BondFacesCheck`), pure and fast, for the map's contract; the played cells in
   `BondCheck`, which already plays the bond market.
6. **Kept off:** HF1's `Unemployment`, `PopulationCohorts` and family builder are not touched; `Household.java` only at
   the bond map's field and its three methods, beside LQ2's dead flag, not in it; `HouseholdBalance.java` one line in
   `stocks()`. Nothing in `ui/`.

## 6. What is left (not queued: observations, not decided batches)

- `followThePeople` runs twice a month (the books' and `housingCensusCells`'s), 7.2% of the month after OBK1; the second
  is the housing census's, HCT1's neighbourhood.
- The bond settle's participant lookups by name (`CELL + key`, a HashMap of strings) are about 0.7% of the month.
- `stocks()` gathers every cell's bond ids into a `TreeSet` at every call: 0.4%.

## For the manual

Nothing: no figure, rule or screen moves.

## Evidence

`C:/Users/Jerus/AppData/Local/Temp/obk1-scratch/`: the saved city (`city/`), the drivers (`src/`, `src2/`: `OBK1Played`,
`OBK1Prof`, `OBK1Sizes`, `OBK1Book`, `OBK1Same`, `obk1/JfrShares`), `profile.sh`, `same.sh`, `long.sh`, main's tree
(`main-tree/`, 8b804ae18), the JFRs and their shares (`main`, `main2`, `after1`), `sizes.txt`, the saves stepped
(`same-main/`, `same-obk1/`), the cities from the founding (`played-main/`, `played-obk1/`), the traces
(`trace-main/`, `trace-obk1/`, each with its report), `jsondiff.py`.
