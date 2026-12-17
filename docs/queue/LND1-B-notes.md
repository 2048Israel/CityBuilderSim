# LND1-B — The land office on the main map

Section 2 of [LND1](LND1.md) ("THE REST, in the drawing") with Jerus's 2026-12-14 desk-chat answer (removing every figure measured in houses and letting the builder pick a better metric; turning buying tools on immediately over the main map when the Land office opens) and Jerus's 2026-12-17 standing rule "Few words" (`docs/contract.md` §1, `419189551`). Builds on LND1-A (`0.9.350`, land receipts count water and "Buy the best N" stops at dry ground) and merges `0.9.351 MKT1` (`dc6034b43`), `419189551`, and `0.9.352 SVS1` (`c98b6f1b9`).

## 1. What was found and reproduced on `main` (`7e4c1433c`)

Captured on `main` (`7e4c1433c`, month-144 playtest city at `1280×720`, `target/LND1-B-pictures/before-land-panel.png` and `before-land-map.png`, never committed):

1. **Two separate modes and a clipped map head.** Opening the Land office opened a tall, scrolling panel (`scrollRun > 1000 px`) without buying tools on the map; clicking `"Pick on the map"` opened a second `"Land office › Map"` head that clipped its chips at `1280×720`, while the wide form embedded a separate `600×400` hero map canvas.
2. **Map clutter and house comparisons.** The map drew 22 numbered hatched offer rectangles with `NEW` tags; the panel measured free land and offers in houses (`"room for N houses"`, `"+N houses"`), alongside `THE BEST OFFERS` stepper, `BEST VALUE` card, `BY SIDE` chips, and plot rows.
3. **Map layers trapped inside the land map head.** `Resources`, `Borders`, `Nations`, and `Trade routes` lived in the Land office's map head rather than on every screen, and `MapView.click()` skipped `nationClick()` on plain ground (`!landTools`).

## 2. What changed and why

### Production UI (`src/main/java/ham/citybuildersim/ui/`) — zero model or save files changed

- **`ui/LandQuickPicks.java`** (new, pure Java, zero JavaFX imports)
  - Computes up to three compact, 4-connected dry-land patches joined to the city frontier (`TARGET_SHARES = {4%, 10%, 25%}` of linked owned dry land; `MIN_BLOCKS = {1, 3, 8}`; `MAX_BLOCKS = {6, 14, 28}`).
  - Recognizes dry standing offers in `LandMarket` as atomic block groups at their frozen listed price alongside fresh `LandMarket.Quoter` quotes so `LandMap.Picks.wholeOffers()` matches `Your pick` to the cent.
  - Strictly excludes water-only and ice-only blocks/offers, prefers linked buildable dry land (flat/foothill) over unlinked islands, and uses scale-free relative score tolerances (`MoneyWordsCheck` `TOLERANCE` clean).
- **`ui/MapView.java`**
  - Stopped drawing the 24 numbered hatched offer rectangles and `NEW` tags; left standing offers untouched in `LandMarket`.
  - Removed the separate `"Land office › Map"` head (`bigHead`), `SELECT_EVERY`/`selectAll()`, floating `buyBox` popup, and head layer chips.
  - Added `setLandTools(boolean)` (called by `Frame.place()` whenever the Land office's `Buy land` panel is open), `besideLeft(double)` (keeps hover cards and floating pick tags clear of the left panel), white hovered-square outline, unified solid pink pick shape (union of `picks.blocks()` and any whole standing offer absorbed by `picks`), and a dark floating price+area tag (`drawPickTag`, centered inside large patches and offset above/below compact ones).
  - Single-click on a pickable or picked square toggles add/drop seamlessly (expanding absorbed offers into blocks when dropping one square); dragging picks a connected patch.
  - Added `quickPicks()` (sync on generated worlds; async off-FX on `MapView.QUOTES` via `MapRead` on Earth, never auto-retrying on failure and retrying cleanly on reopen via `plainGround()`), `applyQuickPick()`, and `offersReady()` refreshing `Your pick` when `offerRead` finishes.
  - Enabled `nationClick()` and `Esc`-closing `nationBox` on plain ground too; exposed package-private `hasEarthLayers()`, `hasTradeRoutes()`, `tradeTip()` (keeping MKT1's dynamic `Money.unitPrice(tradeFeed().minLane())`), and `flipResources/Borders/Nations/Trade()`.
- **`ui/Frame.java`** *(shared file — new additions placed beside existing methods; no shared method signature altered)*
  - Added bottom-right `layersBox` (`SHOW ON THE MAP`: `Resources`, `Borders`, `Nations`, `Trade routes` pill switches + `Power, water and more ›` -> `console.open("lenses")`) with package-private `layersOpen()`, `layersShown()`, `layersShown(boolean)`, and `syncLayers()`.
  - `Frame.place()` keeps the map grounded on every screen (including wide Land office — no `600×400` hero canvas), activates `map.setLandTools("showLandMenu".equals(screen) && !ui.landScreen.zoningTab && now == PANEL)`, and passes `besideLeft` to `MapView`.
  - `Esc` closes `layersBox` first before clearing a pick or folding/closing the panel.
- **`ui/BottomConsole.java`** & **`ui/UserInterface.java`**
  - Wired the bottom-right `Icons.LAYERS` button to toggle `frame.layersBox` on every page; added `frame.layersBox` to `stagePane` after `toastStack` (beside `frame.alerts.tip`) so bottom-right toasts never cover `"Power, water and more ›"`.
  - Removed the `0` key special-case for the deleted map head; updated `replayCloseMap()` to use `frame.showGround()`.
- **`ui/LandScreen.java`**
  - Renamed first tab `"Buy ground"` -> `"Buy land"` (`TABS[0]`); removed the 600×400 hero map, stepper, `BEST VALUE` card, `BY SIDE` tabs, offer rows, `"Pick on the map"` door, and every house comparison.
  - Compact panel layout fitting `1280×720` without scrolling (`scrollRun = -2.4 px`):
    - Top room-left header: `BUILDABLE LAND FREE`, area in `km²`/`m²`, `% of X dry land built`, and red/amber warning line only when ground is full or a sector waits (plus amber unlinked-island warning when applicable).
    - `Pick it for me (i)`: up to 3 dry-land quick-pick cards (`+dry area` and price in Cash or Vault currency, pink-highlighted when active).
    - `Your pick (i)`: `Clear`, `Size`, `Free land after (+added)`, optional `Deposits` (with off-FX `READING_TYPES` -> exact type counts tooltip), `Cash after` / `Vault after` / `Short by` (using MKT1's `Formats.INSTANCE.reported()`), `Pay with [Cash | Vault]`, and full-width `Buy for $X` / `Buy for $X on credit` / disabled `Reading ground…` button (`sub = null`, Enter shortcut in tooltip).
    - Kept inline `fundingBlock`, `showLandFunding`, `offers`, `cardOffers`, `overdraftCard`, `topUpCard`, and `fellShortCard` in place where BRW1 will find and remove them; warms `rowTypes` for `fundingIds` off-FX on Earth.
    - `Prices and every number ▸ / ▾`: folds all detailed figures (`CITY`, `TREASURY`/`VAULT`, exchange/vault caption, relief/unlinked lines, `WAITING ON GROUND`, `THE WORLD ASKS`, `INVESTORS PAY`, `WHAT THE GROUND IS WORTH` cards, landmasses cards, and world price history chart) without prose sublines; nothing lost.
- **`CLAUDE.md`**: updated `ui/` file count (`133` -> `134` files for `LandQuickPicks.java`).

## 3. Design calls (`★`)

- **★1 Metric replacing houses: buildable dry land area (`km²`/`m²`) + `% built` + `{4%, 10%, 25%}` quick picks.**
  - Jerus asked to remove all house comparisons and pick what is more relevant and better. Land is shared by housing, factories, roads, schools, parks, and farms — counting it in houses misled players about industrial and public needs. Showing **buildable dry land free in `km²`/`m²`** alongside **`% of X dry land built`** directly tells players both absolute remaining area and how close the city is to full utilisation, and scaling `"Pick it for me"` to **`4%`, `10%`, and `25%`** of owned linked dry land (clamped to `{1..6}`, `{3..14}`, `{8..28}` blocks) labelled with `+dry km²` and price keeps all three choices meaningful from a 0.3 km² starter town to a large city. Desk chat reviewed and approved this at `1280×720`.
- **★2 Standing-offer-aware quick picks (`LandQuickPicks.java`).**
  - On mid-game cities with high crowding (e.g., month 144, crowding `62.9×`), standing offers listed earlier are far cheaper than fresh draft blocks (`$26k` vs `$1.67M`). Because `LandMap.Picks.wholeOffers()` already awards a standing offer's frozen listed price when selected blocks cover it wholly, `LandQuickPicks` evaluates dry standing offers as atomic whole-block groups alongside fresh quotes, giving players the genuinely cheapest compact dry land (`$26.0k / $52.0k / $104k`) matching `Your pick` to the penny while keeping water-only blocks excluded.
- **★3 Floating pick tag clearance (`MapView.drawPickTag`).**
  - Large patches center the dark price+area tag inside the pink shape; compact 1–4 block patches offset the tag cleanly above (or below) the shape so 100% of the selected blocks stay visible.
- **★4 Bottom-right layers menu over every screen (`Frame.layersBox`).**
  - Opaque `#0f1722` popover placed after `toastStack` in `stagePane` so bottom-right toasts never cover `"Power, water and more ›"`. Shows `Resources` and `Trade routes` on generated worlds plus `Borders` and `Nations` on Earth, keeping `MapView`'s existing `GamePrefs` keys and MKT1's live `tradeTip()`.
- **★5 "Few words" rule (`docs/contract.md` §1, `419189551`).**
  - Applied across the Land office panel and layers menu: removed small prose lines under the header (`"No sector waiting for land."`), under `"Pick it for me"`, the `"Or pick it yourself"` prose block, the empty-state prompt inside `Your pick`, the small sub-label inside the `Buy` button, and prose sublines inside `Prices and every number` (`"pays, converted at today's rate"`, `"to the city, today"`, `"every sector has room"`). Explanations moved into `(i)` tooltips (`Pieces.infoButton`), while figures and red/amber warnings stay.
- **★6 Preserving `LandMarket` standing offers and `LandScreen` funding path.**
  - Standing offers remain untouched in `LandMarket` (Jerus's 2026-10-07 rule; monthly simulation and saves byte-identical). Inline funding (`fundingBlock`, `showLandFunding`, `offers`, `cardOffers`, `overdraftCard`, `topUpCard`, `fellShortCard`) stays intact in `LandScreen` where BRW1 will find and remove it.

## 4. Audit of everything leaning on offers or the old page

- **Monthly simulation & saves**: zero edits outside `ui/` and harnesses (`tools/pick.sh` reports `scope: leaves the simulation alone: the pick at the gate`); `LongPlaytest` passes and its default 2,400-month trace is byte-identical to `origin/main` (`c98b6f1b9`). No 80-seed ensemble owed.
- **Keys & TOUR2 (`FirstHourCheck`)**: `Enter` buys the active pick when priced and holds back repeats while pricing (`FirstHourCheck` §3 green); `Esc` closes `layersBox` -> `nationBox` -> clears active pick -> folds/closes panel (`FrameCheck` §6 green); `WASD` pans while land tools are active; removed obsolete `Ctrl+A` ("Select every offer") and `0` map-head shortcut.
- **Harnesses restated to the new page (zero figures or warnings loosened)**:
  - `LandCheck` (§33 added): tests `LandQuickPicks` determinism (`Pick.equals`/`hashCode` value equality on `rects`), dry-only & connected blocks, exact price/area agreement with `LandMap.Picks` & `LandMap.card`, month-144 frozen-offer rate preference, `"Buy land"` tab label, and zero houses in `panelFigures()`.
  - `PanelBench` & `PanelPagesCheck` §13: restated to verify `landTools == true` on open, `BUILDABLE LAND FREE` + `% built` + zero house mentions + Few words compliance, 3 quick picks, `Your pick`, `Clear`, map click add/drop & city no-op, `Cash | Vault`, short-of-cash inline funding & `fellShort`, `Prices and every number` unfolding all figures/worth/chart, wide mode keeping map grounded, `Zoning` tab turning tools off & `Buy land` restoring them, and red/amber alarms.
  - `MapWaitBench` & `MapWaitCheck` §8, §9, §11: restated to verify zero FX-thread Earth reads (`fxReads == 0`) on cold office open (`quickPickRead` on `QUOTES` with failure non-auto-retry and reopen retry), real frontier map click beside panel, held `offerRead` disabled `"Reading ground…"` & `READING_TYPES` -> exact type counts on release, real panel purchase with post-purchase `quickPickRead` off-FX, and instant generated-world answers.
  - `FrameBench` & `FrameCheck` §6, `NeedsBarCheck` §6, `ConsoleBench`, `MapBench` & `MapHooksCheck` §14, `FundingBench` & `FundingPageCheck` §10, `PolicyBench` & `PolicyPagesCheck`, `NewGameCheck`, `KeptBench` & `KeptCheck` (unfolding `Prices and every number` for landmass/ore checks and matching `landOffer` hover preservation on quick-pick cards).
  - **`UiSteadyCheck` & `SteadyBench` (§4 KAN1 scroll-anchoring restatement)**: compacting `116..119` wide land pages below viewport height removed 4 `bench.month()` advances before `122-people-household-wide`, landing it on m20→21 where `PeopleScreen.drawWideHousehold()` inserts a 23 px row above the 1/3 scroll anchor and KAN1 (`bd978151e`, `Kept.Places.put()`) intentionally anchors the visible word (`604.3 -> 626.6 px`). `UiSteadyCheck` §4 had been missed by KAN1 and still checked the pre-KAN1 fixed-pixel law; restated to KAN1's independent `KeptScrollReading` word-in-view oracle at the exact same `0.5 px` tolerance (`SteadyBench.STILL`), green across all 216 pages.

## 5. Before and after pictures (`target/LND1-B-pictures/`, `1280×720`, uncommitted)

Mailed to `desk-chat` (`20261217-060705-112-LND1-B-a14f` and `20261217-150642-457-LND1-B-480a`; approved to proceed to review):

- `before-land-panel.png` & `before-land-map.png`: old scrolling Buy ground panel with house figures and 22 numbered hatched offers + clipped `"Land office › Map"` head at `1280×720`.
- `after-land-panel.png`: Land office open on the main map (`landTools=true`, `scrollRun=-2.4 px`, zero scrolling, zero houses, Few words).
- `after-quick-pick.png`: middle quick pick laid (`+0.0576 km²`, `$52.0k`, 4 blocks), solid pink patch with clear floating `$52.0k / +0.0576 km² dry` tag and single-line pink `Buy for $52.0k` button.
- `after-layers-menu.png` & `after-layers-earth.png`: opaque bottom-right `SHOW ON THE MAP` popover over toasts (generated world: `Resources`, `Trade routes`; Montreal Earth at `45.50°N, 73.57°W`: all 4 switches + 3 Earth quick picks). Verified desk-chat's question on `after-layers-earth.png`: the pale-blue area inside Montreal's white border is real owned fresh water (St. Lawrence River, `TileRaster.GROUND[World.FRESH]` `#78b4dc`, un-dimmed inside owned land vs dimmed slate-blue outside — identical to the owned lake in `after-land-panel.png`, not a selection or new overlay).
- `after-prices-open.png`: `"Prices and every number ▾"` unfolded showing all figures without prose sublines.

## 6. Checks and trace verification

- **Final `./batch-check.sh --pick` on `e02e40b84`** (merged with `0.9.351 MKT1`, `419189551 Few words`, and `0.9.352 SVS1` `c98b6f1b9`, run on `gatebox`, 1,251 s wall):
  - **71 harnesses run: 70 passed, 1 failed (`known red only - GroundSkipCheck`, main's existing known red in `docs/notes/gate.txt`), 0 NEW reds.**
  - All **31 Monocle display harnesses** started and passed (none skipped): `AlertsCheck`, `BooksPanelCheck`, `BorrowScreenCheck`, `ChartFitCheck`, `ConstructionPageCheck`, `DrawnEdgeCheck`, `FinancesPanelCheck`, `FirstHourCheck`, `FrameCheck`, `FundingPageCheck`, `KeptCheck`, `KeptSizesCheck`, `KeptTextCheck`, `KeptTimingCheck`, `MapCheck`, `MapHooksCheck`, `MapWaitCheck`, `MoneyPagesCheck`, `MoneyWordsCheck`, `NeedsBarCheck`, `NewUnitCheck`, `OpeningPoliciesCheck`, `PanelPagesCheck`, `PolicyPagesCheck`, `RankingsCheck`, `SankeyCheck`, `SectorPictureCheck`, `SoundCheck`, `StepsCheck`, `ToastCheck`, `UiSteadyCheck`.
  - Non-display land/save/sim harnesses including `LandCheck` (all 33 sections), `LandmassCheck`, `NewGameCheck`, `ZoningViewCheck`, `SaveFileCheck`, and `LongPlaytest` all passed.
  - `Stale`: **0 firm findings**, 265 soft.
  - `tools/pick.sh`: `scope leaves the simulation alone: the pick at the gate` (67 picked harnesses, not ALL -> no full-suite dry run owed).
- **`LongPlaytest` default trace**: **byte-identical** (zero simulation, economy, land-market, or save files modified; `LongPlaytest` green in the pick).

## For the manual

- **Buying land on the main map:** Opening the **Land office** (`Buy land` tab) activates land-buying tools immediately on the main map beside the panel — there is no separate map page or numbered hatched rectangles. Hover any border square on the map to see its size, terrain, and price; click to add or drop a square, or drag to select a connected patch. Selected squares appear as one solid pink shape with its price and dry area floating beside it. Water squares are bought only when you pick them yourself.
- **Pick it for me:** Three quick-pick cards at the top of the Land office offer small, medium, and large compact patches of the cheapest dry land joined to the city, sized to the city's owned dry land and showing added dry area (`km²` or `m²`) and price. Click one to lay it on the map, adjust it by clicking squares on or off, and click **Buy** (or press **Enter**; **Esc** or **Clear** clears the pick).
- **Your pick and Prices and every number:** **Your pick** shows the selected patch's total size (with dry/water split), buildable free land after purchase, any mineral or oil deposits (hover for exact deposit types), cash or vault balance after buying (or shortfall if short, with borrowing options below), and the **Cash | Vault** payment switch. Click **Prices and every number** to inspect the full city area, world land price, crowding multiplier, land margin, on-top-of-build share, ore and oil holdings, waiting sectors, landmasses, and price history chart.
- **Map layers button:** The layers button at the bottom-right corner of the main map is available on every screen and toggles **Resources**, **Trade routes**, and (on Earth) **Borders** and **Nations**, with **Power, water and more ›** opening the full map lenses menu.
