# LND1-A — Land receipts that count water, and the best N that stops at dry ground

Section 1 of [LND1](LND1.md) ("TWO WRONG THINGS IN HIS PICTURES", Jerus's own row from 2026-12-14 desk chat, `today-1.png` to `today-5.png` in `C:\Users\Jerus\Documents\Civic Ledger\land-office-2026-12-14`). Section 2 (buying on the main map, the panel redesign, the layers) is a later batch; `LandScreen`'s layout is untouched.

## 1. What was found and reproduced on `main` (`6457ced93`)

Source inspection confirmed both causes exactly as described in `docs/queue/LND1.md`:

1. **Fault 1 — receipts omitted water and printed `0 m²` for water plots.**
   - `Game.buyLandParcel()` formatted `String area = LandManager.areaWords(parcel.getSizeSqFt());`, where `LandParcel.getSizeSqFt()` is dry ground alone (`km2[CityLand.DRY] * SQ_FT_PER_KM2`). Buying a plot of water therefore logged and showed `Bought 0 m² for US$...`, and buying a mixed dry/water plot left its water out.
   - `Game.buyLandParcels()` accumulated only `sqFt += parcel.getSizeSqFt()` and formatted `Bought %d plots, %s in all, for %s.` in both `lastLandReceipt` and `GameLog.note`, dropping every square metre of water bought in a batch.
2. **Fault 2 — "Buy the best N" bought water-only (`no dry ground`) offers too.**
   - `Game.nextLandParcels(int n)` took the first `n` offers of `landShelf()` without stopping where dry ground ended (`LandParcel.getUsdPerSqFt()` puts zero-dry-ground offers at `Double.POSITIVE_INFINITY` at the tail of `landShelf()`, so any `n` past the dry count swept in the pure-water offers).
   - `LandScreen.next()` set `int listed = g.landShelf().size()`, clamped `nextCount` to `1..listed`, and priced/labelled the button and stepper for all listed offers including water-only plots.

### Red reproduction on `main` (`6457ced93`)

`LandCheck` section 32 (`waterReceiptsAndBestDry()`) builds a real coastal city on the default generated world (`dollarCity`, rate pinned at `$1.60/US$`, month 2) pushed 42 buys toward `World.SALT` until its shelf holds all three kinds simultaneously: **23 listed offers** (`12` dry-only, `8` mixed dry + water, `3` pure-water `no dry ground`), dry offers totalling **US$132.52k (`$212k`)** versus the whole shelf's **US$145.08k (`$232k`)**, plus synthetic all-water and ice-only shelves.

Running `./batch-check.sh LandCheck` on untouched `Game.java` and `LandScreen.java` (`6457ced93`) passed sections 1–31 and failed **18 assertions**, all in section 32 (30 s on `gatebox`):

- `nextLandParcels(24)` returned **23** instead of **20** (taking all 3 water-only offers).
- `LandScreen.next()` reported `n=23`, `listed=23`, `ids=23`, button `"Buy the best 23"` / `"Buy the best 23 on credit"`, total `"$232k"` (`"US$145k"` from the vault) instead of `"Buy the best 20"` at `"$212k"` (`"US$133k"`).
- Buying `nextLandParcels(24)` bought all 23 plots and left 0 of the 3 water-only offers standing.
- Single mixed plot (`0.0279 km²` dry + `900 m²` water): `"Bought 0.0279 km² for US$5,564.94, converting $8,903.91 of cash at $1.6000 to the dollar."` (water omitted).
- Single pure-water plot (`0.115 km²` sea): `"Bought 0 m² for US$1,811.84, converting $2,898.95 of cash at $1.6000 to the dollar."`
- Batch of 3 plots (dry-only + mixed + pure-water, ending on pure-water): `"Bought 3 plots, 0.0549 km² in all, for US$12.7k. The last: Bought 0 m² for US$1,811.84, converting $2,898.95 of cash at $1.6000 to the dollar."` (and matching `GameLog.note` omitted all `0.118 km²` of water).
- All-water shelf (3 water-only plots): `nextLandParcels(5)` returned 3 plots, `LandScreen.next()` showed `n=3, listed=3, ids=3`; single vault buy read `"Bought 0 m² for US$1,500.00 out of the vault..."`; two-plot short-vault batch read `"Bought 2 plots, 0 m² in all, for US$5,500. The last: Bought 0 m² for US$3,500.00..."`.
- Ice-only plot (`0.115 km²` polar ice): `nextLandParcels(5)` returned 1 plot and its receipt read `"Bought 0 m² for US$1,000.00..."`.

## 2. What changed and why

- **`src/main/java/ham/citybuildersim/Game.java`**
  - Added package-private `landAreaWords(double dryKm2, double waterKm2, double totalKm2)`: formats dry ground (`<area> of dry ground`), water (`<area> of water`, fresh + sea combined), and any ice (`<area> of ice` when `total - dry - water > 1e-9 * max(1, total)`), each through `LandManager.areaWords()`, joined with `" and "` (or `", "` + `" and "`). Falls back to `LandManager.areaWords(0)` only if all areas are zero.
  - Updated `buyLandParcel()` to pass `landAreaWords(parcel.getDryKm2(), parcel.getKm2(CityLand.FRESH) + parcel.getKm2(CityLand.SEA), parcel.getKm2())` into all three receipt strings (converting, out of the vault, vault top-up) and `GameLog.note`.
  - Updated `buyLandParcels()` to accumulate `dryKm2`, `waterKm2`, and `totalKm2` across bought parcels and pass `landAreaWords(dryKm2, waterKm2, totalKm2)` into both `lastLandReceipt` and `GameLog.note`.
  - Updated `nextLandParcels(int n)` to skip any offer with `!(parcel.getDryKm2() > 0)` so "Buy the best N" stops where dry ground ends. Manual purchases (`buyLandParcel`, `buyLandParcels`, row Buy, map pick) still buy water offers when the player picks them.
- **`src/main/java/ham/citybuildersim/ui/LandScreen.java`**
  - Updated `next()` to call `g.nextLandParcels(Integer.MAX_VALUE)` so `listed` is the count of dry-ground offers, `nextCount` clamps to `1..Math.max(1, listed)`, `ids` holds only the dry offers it will buy (`List.of()` when `listed == 0`), `count = ids.size()`, and the stepper cap, button label (`"Buy the best N"` / `"... on credit"`), tooltip, total price, other-currency caption, ground bar, and room line all reflect only those dry offers.
  - Added `NONE_DRY` (`"No offer has dry ground today. Pick a plot from a side or on the map."`) and `bestEmptyLine()`, used by `panelBest()` when `next.ids().isEmpty()` so a shelf with no dry ground (water-only or ice-only) gives a clear explanation rather than claiming no ground is listed.
  - Updated `offerInfo()` to fix `"waits. Pick"` spacing and state that "Buy the best N" buys up to the N offers with the lowest price per dry km², with plots without dry ground bought only when picked directly.
- **`src/main/java/ham/citybuildersim/LandCheck.java`**
  - Added section 32 (`waterReceiptsAndBestDry()`) covering both faults across dry-only, mixed, pure-water, multi-plot batch, converting/vault/top-up payment paths, `GameLog.note`, `LandScreen.next()` (converting, short on credit, vault, all-water shelf), leaving water plots untouched on batch best-N purchase, and polar ice-only plots.
- **Generated docs** (`docs/map/`, `docs/dials.md`, `docs/harnesses.md`, `docs/month-order.md`) regenerated by `batch-check.sh`.

## 3. Design calls

- **★1 Plain-words receipt phrasing (`X of dry ground`, `Y of water`, `X of dry ground and Y of water`, `Z of ice`).**
  - Fresh water and sea are summed as `"water"` to match the brief ("so much dry ground, so much water") and keep receipts short and natural in the narrow Land Office panel. Each area uses `LandManager.areaWords()` so sub-0.01 km² water reads in m² (e.g., `"0.0279 km² of dry ground and 900 m² of water"`) while preserving exact `areaWords(parcel.getSizeSqFt())` substring compatibility for existing checks (`LandCheck` 13, 16, 17, 29; `CurrencyCheck`; `LandmassCheck`; `LandNationsCheck`). Polar ice (`total - dry - water > 1e-9 * max(1, total)`) is also named so no real Earth plot can ever print `"0 m²"`.
- **★2 Filter inside `Game.nextLandParcels(int n)`, keep `Game.landShelf()` whole.**
  - `landShelf()` still lists every offer on the market (needed by `LandScreen.noteShelf()`, `officeBest()`, `MapView.selectAll()`, `LandClassCheck`, `PanelPagesCheck`). `nextLandParcels(n)` skips offers with `!(parcel.getDryKm2() > 0)`. `LandScreen.next()` reads `g.nextLandParcels(Integer.MAX_VALUE)` rather than duplicating the dry-ground filter in the UI.
- **★3 All-water shelf empty state (`NONE_DRY`).**
  - When water offers stand on the shelf (`!g.landShelf().isEmpty()`) but none has dry ground, `Next` has `n=0, listed=0, ids=[]` (leaving `nextCount` at `1` so stepping recovers cleanly once dry ground lists again) and `panelBest()` renders `NONE_DRY` instead of `NONE_LISTED` (`"No ground is listed today"`).
- **★4 Overlap and API restraint.**
  - Left `LandScreen`'s layout untouched (shared with BRW1 and LND1 section 2). Kept `Game.landAreaWords()` package-private so `Game`'s public method list (audited by `MoneyReformCheck`) is unchanged.

## 4. Before and after pictures (`target/LND1-A-pictures/`, not committed)

Captured on the same month-2 coastal city (`default` world pushed 42 buys to sea, `$1.60/US$`, 1440×900, `nextCount = 24`) before (`6457ced93`) and after (`dfc10ba03`):

| Pair | Before (`main` `6457ced93`) | After (`batch/LND1-A` `dfc10ba03`) |
| --- | --- | --- |
| `before-button.png` / `after-button.png` | Receipt: `Bought 0.0549 km² for US$12,295...`; stepper `23`, `$232k` (`US$145k listed`), `Buy the best 23`, 3 zero-width slivers at the right of the bar | Receipt: `Bought 0.0549 km² of dry ground and 0.0171 km² of water for US$12,295...`; stepper `20` (`+`/`+10` disabled), `$212k` (`US$133k listed`), `Buy the best 20`, same `1.55 km²` free ground |
| `before-receipt-and-button.png` / `after-receipt-and-button.png` | Receipt: `Bought 3 plots, 0.0567 km² in all, for US$12.9k. The last: Bought 0 m² for US$1,811.84...`; button `Buy the best 23` (`$286k` / `US$178k listed`) | Receipt: `Bought 3 plots, 0.0567 km² of dry ground and 0.116 km² of water in all, for US$12.9k. The last: Bought 0.115 km² of water for US$1,811.84...`; button `Buy the best 20` (`$265k` / `US$166k listed`) |
| `before-water-receipt.png` / `after-water-receipt.png` | Receipt: `Bought 0 m² for US$1,811.84, converting $2,898.95 of cash at $1.6000 to the dollar.` | Receipt: `Bought 0.115 km² of water for US$1,811.84, converting $2,898.95 of cash at $1.6000 to the dollar.` |

## 5. Checks and trace verification

### Harnesses

1. **`LandCheck` on `main` (`6457ced93`) with section 32 added**: exit `4`, 18 failed (all in section 32), sections 1–31 green (30 s on `gatebox`).
2. **`LandCheck` on `dfc10ba03`**: exit `0`, `All checks passed` (19.6 s on `gatebox`; 0 firm `Stale` findings).
3. **15 related harnesses on `gatebox` (`dfc10ba03`)**: `./batch-check.sh LandCheck FundingPageCheck GapFundingCheck KeptCheck PanelPagesCheck MapCheck CurrencyCheck LandmassCheck LandNationsCheck MoneyReformCheck TimingCheck ReadPathCheck SoundCheck` -> exit `0`, **15 passed, 0 failed** in 756 s wall (6 Monocle display harnesses started, none skipped; 4 soft timing assertions in `MapCheck`; 0 firm `Stale` findings):
   - `KeptCheck` 752.0 s, `PanelPagesCheck` 354.1 s, `MapCheck` 145.2 s, `LandmassCheck` 133.4 s, `FundingPageCheck` 117.7 s, `LandNationsCheck` 28.5 s, `ReadPathCheck` 22.0 s, `LandCheck` 19.6 s, `CurrencyCheck` 13.3 s, `MoneyReformCheck` 10.9 s, `BridgeMapCheck` 10.4 s, `TimingCheck` 8.9 s, `GapFundingCheck` 7.5 s, `SoundCheck` 7.0 s, `KeptTimingCheck` 0.0 s.

### `LongPlaytest` default trace — byte-identical

Both runs executed `./batch-check.sh --here LongPlaytest` with `-Dplaytest.trace=...` and `cbs.earth`/`cbs.world` set (2,400 months, both exit `0`). All 8 CSVs are byte-identical between `main` (`6457ced93`, `target/LND1-A-trace-main/`) and `batch/LND1-A` (`dfc10ba03`, `target/LND1-A-trace-mend/`):

| Trace CSV | Size (bytes) | SHA-256 (prefix) | Match |
| --- | ---: | --- | --- |
| `t-bank.csv` | 873,668 | `34AE05ECA54F7A4A` | identical |
| `t-bonds.csv` | 5,237,107 | `626608733CFC8CD9` | identical |
| `t-borrow.csv` | 2,695 | `75D121EBE4685AAD` | identical |
| `t-build.csv` | 667,491 | `4E30CA182EA45015` | identical |
| `t-house.csv` | 951,882 | `8426DEFD384D2EBA` | identical |
| `t-labour.csv` | 781,083 | `13128978420BB9E1` | identical |
| `t-month.csv` | 918,700 | `1E8B6B937BDE2405` | identical |
| `t-pop.csv` | 449,645 | `445621AFEA24FA2C` | identical |

No ensemble is owed because the default playtest trace did not move.

### Cost and suite budget

- **Month cost**: untouched (`model: untouched`); `Game.landAreaWords()` only formats strings on land purchases and `Game.nextLandParcels()` is never called by the monthly simulation.
- **Suite budget**: no new harness; `LandCheck` section 32 runs on the default generated world and brings `LandCheck` to 19.6 s on the gate box.

## 6. Round 1 review (`REV-LND1-A`) mends (`eabb93559`) and `origin/main` merge (`b1c860c54`)

`REV-LND1-A` round 1 on `70338066b` returned **NOT SHIP** with 6 findings (2 P1, 4 P2). All 6 were verified against source and confirmed real. Red-before fixtures were added to `LandCheck` section 32 and `FundingPageCheck` section 5 and run on `70338066b` before applying any code mend: **17 new assertions failed** (11 in `LandCheck`, 6 in `FundingPageCheck`), zero unexpected failures. After mending (`eabb93559`) and merging `origin/main` (`f793590a6`, including GLB1-A 0.9.348, at `b1c860c54`), every check passed green:

1. **P1 — Stale land funding IDs after partial cash buy (`ui/LandScreen.java`, `Game.java`)**
   - *Red before*: After buying 2 of 5 funded plots with cash, `fundingIds` stayed `[23, 21, 24, 25, 26]` (`"5 plots cost $26.7k"`, `"Buy 5 plots · $89.5k"`), a stale loan press issued real bond debt and bought 0 plots (`Game.buyLandParcels` broke at the first `parcel == null`), and `Game.landCovered` included missing IDs.
   - *Mended*: Added `LandScreen.liveFunding()` and `stillListed()`; `fundingMore()`'s `"Buy k of n plots, nothing borrowed"` clears `fundingIds = null` before `buyOrFund(covered)` (matching `BuildScreen.placeCovered`, `Cancel`, and loan/overdraft completion); `settleFunding()` prunes bought/gone IDs from `fundingIds` (closing if empty or covered, calling `pointAt()` if shrunk); `funding()`, `buyWords()`, `offers()`, `overdraftCard()`, `topUpCard()`, `fundingMore()`, `showLandFunding()`, `stageFunding()`, and `buyOrFund()` normalize to live IDs; all four loan lambdas, `buyOnTheOverdraft()`, and `topUpCard()` check `stillListed()` BEFORE issuing any debt or overdraft (refreshing funding instead); `Game.landCovered()` and `Game.buyLandParcels()` skip `parcel == null` rather than including or breaking on missing IDs.
   - *Green after*: Verified in `LandCheck` §32(g) and live JavaFX `FundingPageCheck` §5 (`fp-cash-land` and `fp-cash-land-stale`, 686/686 assertions passed).
2. **P1 — Zero-priced bare-ice plot treated as failure (`Game.java:3478-3522`, `LandCheck.java:4201`)**
   - *Red before*: Pricing bare ice through `LandMarket.price()` gave `US$0`; `LandManager.buyParcel()` took the plot and returned `0.0`, then `Game.buyLandParcel()` rejected `cost <= 0` (`bought=false`, empty receipt, and a 2-plot batch `[pIce, pDry]` stopped at `bought=0`).
   - *Mended*: `Game.buyLandParcel()` now checks whether `landManager.getBlocksPurchased()` incremented rather than `cost <= 0`, and formats `usd <= 0` receipts as `"Bought <area> for US$0."` without claiming conversion or vault spending. `LandCheck` §32(f) prices bare ice via `LandMarket.price()` and checks both single-plot and 2-plot batch purchases.
   - *Green after*: `bought=true`, receipt `"Bought 0.115 km² of ice for US$0."` logged to `GameLog`, and 2-plot batch buys both plots (`bought=2`).
3. **P2 — Single dry offer in `LandScreen.next()` used rounded totals (`ui/LandScreen.java:865-867`)**
   - *Red before*: On a single `$8,903.91` (`US$5,564.94`) dry offer, `next()` returned `"$8,904"` / `"US$5,565 listed"` (and `"US$5,565"` / `"$8,904 at today's rate"` from the vault).
   - *Mended*: Switched `LandScreen.next()` to `paid(localTotal, count)` and `usdPaid(mr().shownUsd(usdTotal), count)`, matching `funding()` and `buyWords()`.
   - *Green after*: `LandCheck` §32(h) confirms `"$8,903.91"` / `"US$5,564.94 listed"` (converting) and `"US$5,564.94"` / `"$8,903.91 at today's rate"` (vault).
4. **P2 — Non-dry shelves tagged `BEST VALUE` and ice-only empty line said "water" (`ui/LandScreen.java:997,2154`)**
   - *Red before*: On all-water and ice-only shelves, `officeBest()` returned `shelf.get(0)` (marking a non-dry plot and its side chip `BEST VALUE`), and `NONE_DRY` told an ice-only shelf to `"Pick a water plot"`.
   - *Mended*: `LandScreen.officeBest()` now requires `shelf.get(0).getDryKm2() > 0` (returning `null` when no offer has dry ground, hiding `bestCard()` and all `BEST VALUE` badges), and `NONE_DRY` reads `"No offer has dry ground today. Pick a plot from a side or on the map."`.
   - *Green after*: `LandCheck` §32(f) verifies `officeBest() == null`, no `BEST VALUE` side chip on either shelf, and ice-only empty line omits `"water"`.
5. **P2 — Overdrawn all-water shelf caused `KeptBench.landFundingIds()` to stage funding for zero plots (`Game.java:3903,3926`, `ui/KeptBench.java:2384`)**
   - *Red before*: With `cash = -500` on an all-water shelf, `landCashGap(List.of())` returned `500.0`, `landNeedsFunding(List.of())` returned `true`, `LandScreen.next().funding()` was `true`, and `KeptBench.landFundingIds()` returned `[]` instead of `null`.
   - *Mended*: `Game.landCashGap(ids)` returns `0` when `landPriceLocal(ids) <= 0`, `Game.landNeedsFunding(ids)` returns `false` on null/empty `ids`, and `KeptBench.landFundingIds()` iterates `1..dryAll.size()` over `nextLandParcels(Integer.MAX_VALUE)` (returning `null` when no dry offers stand).
   - *Green after*: `LandCheck` §32(i) confirms `gap=0.0, needs=false, nextFunding=false`, and `FundingPageCheck` §5 confirms `new KeptBench(overdrawnWater).landFundingIds() == null`.
6. **P2 — `LandScreen.offerInfo()` wording and missing space (`ui/LandScreen.java:891-895`)**
   - *Red before*: Contained `"waits.Pick"` and `"N cheapest offers with dry ground"` / `"water-only plots"`.
   - *Mended*: Fixed `"waits. Pick"` and restated as `"up to the N offers with the lowest price per dry km², from every side (plots without dry ground are bought only when you pick them)"`.
   - *Green after*: Verified in `LandCheck` §32(j).

### Post-mend & post-merge checks (`b1c860c54`)

- `./batch-check.sh --fast` after merging `origin/main` (`f793590a6`): exit `0`, clean compile, maps regenerated, `0 firm findings` in `Stale`.
- **15 related harnesses on `gatebox` (`b1c860c54`)**: `LandCheck`, `FundingPageCheck`, `GapFundingCheck`, `KeptCheck`, `PanelPagesCheck`, `MapCheck`, `CurrencyCheck`, `LandmassCheck`, `LandNationsCheck`, `MoneyReformCheck`, `TimingCheck`, `ReadPathCheck`, `SoundCheck`, `BridgeMapCheck`, `KeptTimingCheck` -> exit `0`, **15 passed, 0 failed** in 787 s (6 Monocle display harnesses started, none skipped; 1 soft timing assertion in `MapCheck`; 0 firm `Stale` findings).
- **`LongPlaytest` 2,400-month trace on `b1c860c54`** (`./batch-check.sh --here LongPlaytest`, `target/LND1-A-trace-r1/`): exit `0`; all 8 trace CSVs (`t-bank.csv`, `t-bonds.csv`, `t-borrow.csv`, `t-build.csv`, `t-house.csv`, `t-labour.csv`, `t-month.csv`, `t-pop.csv`, 9,882,071 bytes total) remain **100% SHA-256 byte-identical** to `main` (`target/LND1-A-trace-main/`).
- **Refreshed after-pictures**: re-rendered `after-button.png`, `after-receipt-and-button.png`, and `after-water-receipt.png` in `target/LND1-A-pictures/` on `b1c860c54` and visually verified.

### Round 2 review (`REV-LND1-A`: SHIP) and WIN1 (`0.9.349`) merge (`519c6ddee`)

- `REV-LND1-A` round 2 returned **SHIP** on `eabb93559` (all six findings fixed, no weakened assertions).
- Merged `origin/main` `a3bdcf295` (`0.9.349` WIN1: window minimum 1280×720) cleanly at `519c6ddee`. Confirmed neither `LandCheck` (headless) nor `FundingPageCheck` (`FundingBench` at default 1600×900, `KeptBench` at 1456×900 / 1600×900) opens a window below 1280×720.
- `./batch-check.sh --fast` on the merge: exit `0`, maps regenerated, `0 firm findings` in `Stale`.
- `./batch-check.sh LandCheck FundingPageCheck` on `519c6ddee` (`gatebox`): exit `0`, **2 passed, 0 failed** in 130 s (`FundingPageCheck` ran under Monocle, `0 firm findings`, `0 changed`).

## 7. For the manual

Not edited in this batch (`docs/manual.md` is generated from the published manual artifact). When updating the Land Office section of the manual:

- Note that land purchase receipts and log entries report dry ground and water separately (and ice on polar plots) rather than dry ground alone, so buying a water plot shows its water area instead of `0 m²` and buying several plots sums both dry ground and water.
- Note that **Buy the best N** stops at offers that hold dry ground (skipping `no dry ground` water offers), with its stepper, count and total price reflecting only those dry-ground offers; water-only plots are bought only when picked directly from a side or on the map.
