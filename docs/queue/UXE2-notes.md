# UXE2 — Words at an edge on single screens

Base: `d36f035c6`, main 0.9.304. Interface only; no model, save, type-scale or timing-budget change.

## Findings and calls

- Research's old canvas still puts `+1.5y` to a found-here dot's right even at the last month (`Timeline.paint`). UX23 did not mend this.
- Rankings is already clear after UX23: its endpoint type is now `SIZE_LABEL` (10 px), in 36 px gutters. Main's measured `#212`/`#213` words are whole at all three widths. The shipped file has 258 places; even adding the active city and all ten saved slots gives at most 269. Retain the actual-drawing check at that ceiling; no rank placement or type change.
- Finances' price-path time ticks still use a centred 56 px box at the first and last month (`PathChart.draw`). UX22 did not mend this.
- FinancesBench already takes the control's ellipsis, `…`, and empty skin text (UX22); its rule is retained. BorrowBench still only takes `...`.
- ★ Keep the existing type sizes. Turn Research's lead time to the dot's other side near the plot edge; clamp Finances' time-label boxes inside the plot. These follow each picture's existing convention.
- ★ Add single-screen readings beside the existing benches, with the original drawing coordinates recorded at their canvas calls. No shared Pieces or Kept method changes. A stranger's review is owed for BorrowBench's broader cut rule and the shared IslandChip painter; FinancesBench's predicate is unchanged, only made package-visible to the caused guard.
- ★ IslandChip is a genuine extra finding: Rotterdam's owned unlinked landmass 648, with a valid map pan placing the chip's centre at y=2 or height−2, loses 9.85 px of its first or last line in both window sizes. Clamp the entire existing plate vertically to the canvas; retain its font, lines and horizontal placement.

## Checks

`--fast` on untouched main: compile, generated maps, Stale (0 firm), tree green.
The baseline edge check instruments the unchanged painters and extracts BorrowBench's unchanged predicate; it changes no drawing or cut behavior.

Main reproduced on the gate box (`target/uxe2/red-main.log`, preserved suite in `target/uxe2/red-evidence/`): **18 failures**, all the expected conditions. Research's `+1.5y` at a last-month dot is 27.1802 px wide, starts 8 px beyond the dot, and overruns the plot at 760, 420 and 300 px (at 300: [292, 319.1802] against [150, 284]). Finances' January 2000–January 2010 and January 2000–January 2001 paths cut **both** endpoint ticks, not just the brief's last one: at 420, `2010` ends at 415.9043 beyond 404; `Jan 2000` begins at 20 before 40 and `Jan 2001` ends at 423.6387. Borrow misses an emptied default skin and both the emptied and shortened `…` skins. FinancesBench passes all six caused skin cases. Rankings passes both endpoints at each width.

The first mends are green on the box: `target/uxe2/green-edge.log`, suite preserved in `target/uxe2/green-evidence/`. `DrawnEdgeCheck` all OK, including actual Research, Rankings and Finances pages after each real-window resize. The rank fixture now uses the shipped real-board ceiling (`places + active city + SLOT_COUNT`), #268 and #269. This run preceded the island addition and the extra fixture-count assertions.

The island's original main painter is **red in DrawnEdgeCheck on the box**, with exactly four failures: top and bottom at each window (`target/uxe2/red-island.log`, preserved in `target/uxe2/red-island-evidence/`). Monocle's fully visible control has 564 amber glyph pixels; the top retains 419, the bottom 145. The native Windows audit's counts differ with the rasterizer (44, 34, 10), so the check compares each painter with its own centred control and never pins either platform's pixel count. No other line failed. The mend clamps the existing rounded plate's top to [0, canvas height−plate height], without changing its words, font or horizontal geometry.

Final `DrawnEdgeCheck`, including the island fixture and all six skin states: **all OK** on the box, 340 s (`target/uxe2/final-DrawnEdgeCheck.log`). The original-main suites and final edge suite are retained in [the checks folder](../studies/uxe2/checks/). `BorrowScreenCheck`: **all OK**, 234 s on the box, with the stronger cut rule.
`FinancesPanelCheck`: **all OK**, 414 s on the box.

## The uncertain sweep

The foreground `UXE2-audit` helper read all seven on unchanged main, in its own worktree, at 1536×864 and 1920×1080. It used the young town and inflated city, adding the owned-island and world-line fixtures where those cities could not cause the condition. Its report was reviewed before taking the island mend. No other uncertain site needs a mend. The retained actual bounds are [reads.tsv](../studies/uxe2/audit/reads.tsv) and [world-reads.tsv](../studies/uxe2/audit/world-reads.tsv).

| Site | Caused reading that cleared it |
|---|---|
| NeedsBar.row | 88 word and figure reads in the young town and inflated 3.09-million city; minimum clearance 0.80 px. |
| MapCards.legendKids / kindRow | 1,612 reads with 21 young and 59 inflated real lit sets; minimum clearance 8.80 px, no changed skin text. |
| Pieces.EffectScale.layoutChildren | 96 actual health-effect labels, minimum 0 px inside their scales. |
| SankeyPane.head | 48 actual Bank and Trade heads, minimum 0 px inside the head strips; no ellipses. |
| MapView.tradeArrows | Eight actual inflated-city names (Canada, Cuba, Bahamas, Haiti), minimum 48.05 px. The young playtest has no arrow names and was not used to claim clearance. |
| LandMap.worldLabels | 86 actual label reads from GatewayCheck's city with 100 highways and 10 track, two world lines, 27 pans and scales per window; minimum 6 px. The first two cities had no world lines, so a caused city was added. |
| IslandChip.draw | A real cut. LandmassCheck's owned unlinked Rotterdam island 648; centre, y=2 and y=height−2 pans. The original painter retains 44/44 amber glyph pixels in the centre, 34/44 at the top, 10/44 at the bottom, at both window sizes. Its exact painter, not copied placement arithmetic, supplies the regression's pixels. |

IslandChip is decorative canvas paint with no chip-specific node, stored hit box or click handler. Clamping its plate needs no hit-target change. No MapView, Pieces, Kept, PeopleScreen or BankScreen method changes.

Stale's one firm finding after adding a bench was its file count: CLAUDE said 115 UI files, now 116. Update that count, with no rule change.

## Pictures and trace

The original and mended native Windows pictures use **the same main `d36f035c6`**, the same fixture driver and `ui.PagePictures.shoot`, at both required windows. Before uses the compiled snapshot of main's original painters (only read-only edge instrumentation added); after uses `7ebb717c1`. The retained [driver](../studies/uxe2/drivers/UXE2CausedPictures.java) opens real pages, opens the price fold, scrolls the actual chart into view and shoots the whole scene. No edited or reconstructed picture.

★ Cause the words before photographing them. The normal playtest's early town has no outstanding debt; a closed price fold proves nothing. The page fixture plays to month 72, advances one actual model month to **73, January 1906**, and seeds a real catalogue discovery found here at that current edge (`E1`, world month 635) and a live line with thirteen recorded prices, months **61–73, January 1905–January 1906**. The young town has **1,700.019** people; the second copies PanelPagesCheck's TIMES/EACH inflation recipe before seeding, with no month after it: **17,000,190.472** people. Research's `+1.5y` is separately caused and measured by the harness; this page's longer lead time exercises the same right edge. The island fixture is LandmassCheck's owned Rotterdam island 648, with 2,000 migrants before the same inflation recipe, giving **20,000,000** people in the inflated city, and no subsequent month. Its camera anchor is y=2 or canvas height−2 (actual map heights 812 and 1,028). The console is folded to keep the lower chip visible.

The first picture-driver attempt assumed probePlay(68) returned 73. It returned 72: advice and the two trailing months can overshoot a requested probe target. The helper confirmed that source mechanism; the final driver advances the remaining month with the normal harness month's runner and still asserts exactly 73. The first price-chart lookup searched only the sheet; in the narrow frame the ticket lives in the dock. The final driver searches the actual scene root. The empty LandmassCheck city's cohorts also needed the stated migrants before inflation; the driver asserts both population scales. PopulationManager's monthly population cache is then set to the fixture's rounded cohort total through its public setter, so the header visibly names that same population without advancing a month. These are caused-picture fixture corrections, with no production change.

| City / window | Research | Price path | Island top | Island bottom |
|---|---|---|---|---|
| Young, 1536×864 | [before](../studies/uxe2/before/before-young-1536x864-research.png) · [after](../studies/uxe2/after/after-young-1536x864-research.png) | [before](../studies/uxe2/before/before-young-1536x864-line-price.png) · [after](../studies/uxe2/after/after-young-1536x864-line-price.png) | [before](../studies/uxe2/before/before-young-1536x864-island-top.png) · [after](../studies/uxe2/after/after-young-1536x864-island-top.png) | [before](../studies/uxe2/before/before-young-1536x864-island-bottom.png) · [after](../studies/uxe2/after/after-young-1536x864-island-bottom.png) |
| Young, 1920×1080 | [before](../studies/uxe2/before/before-young-1920x1080-research.png) · [after](../studies/uxe2/after/after-young-1920x1080-research.png) | [before](../studies/uxe2/before/before-young-1920x1080-line-price.png) · [after](../studies/uxe2/after/after-young-1920x1080-line-price.png) | [before](../studies/uxe2/before/before-young-1920x1080-island-top.png) · [after](../studies/uxe2/after/after-young-1920x1080-island-top.png) | [before](../studies/uxe2/before/before-young-1920x1080-island-bottom.png) · [after](../studies/uxe2/after/after-young-1920x1080-island-bottom.png) |
| Inflated, 1536×864 | [before](../studies/uxe2/before/before-inflated-1536x864-research.png) · [after](../studies/uxe2/after/after-inflated-1536x864-research.png) | [before](../studies/uxe2/before/before-inflated-1536x864-line-price.png) · [after](../studies/uxe2/after/after-inflated-1536x864-line-price.png) | [before](../studies/uxe2/before/before-inflated-1536x864-island-top.png) · [after](../studies/uxe2/after/after-inflated-1536x864-island-top.png) | [before](../studies/uxe2/before/before-inflated-1536x864-island-bottom.png) · [after](../studies/uxe2/after/after-inflated-1536x864-island-bottom.png) |
| Inflated, 1920×1080 | [before](../studies/uxe2/before/before-inflated-1920x1080-research.png) · [after](../studies/uxe2/after/after-inflated-1920x1080-research.png) | [before](../studies/uxe2/before/before-inflated-1920x1080-line-price.png) · [after](../studies/uxe2/after/after-inflated-1920x1080-line-price.png) | [before](../studies/uxe2/before/before-inflated-1920x1080-island-top.png) · [after](../studies/uxe2/after/after-inflated-1920x1080-island-top.png) | [before](../studies/uxe2/before/before-inflated-1920x1080-island-bottom.png) · [after](../studies/uxe2/after/after-inflated-1920x1080-island-bottom.png) |

All 32 PNG dimensions match their named windows; both runs' four fixture records match byte for byte. Representative young and inflated pictures were inspected at both windows: the edge lead time and both dates are whole; the island's two lines are visible at top and bottom. [The picture manifest](../studies/uxe2/picture-manifest.csv) records dimensions, sizes and SHA-256. The **16 after PNGs** were copied to `C:\Users\Jerus\Documents\Civic Ledger\trailer-pictures\UXE2`, and every copied hash equals its source. No source save slot or Jerus save folder was written.

The paired default playtest trace comparison is in progress; no model or save source changes.

## For the manual

Lead times near Research's edge turn to the dot's left. Rankings keeps both endpoint ranks whole. A price path's time words remain inside its plot after resizing. Unlinked-island chips stay whole when the map is panned to the top or bottom.

## Left for Jerus

No decision requested. The manual itself is outside this batch.
