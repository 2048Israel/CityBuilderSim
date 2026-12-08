# UXE2 — Words at an edge on single screens

Base: `d36f035c6`, main 0.9.304. Interface only; no model, save, type-scale or timing-budget change.

## Findings and calls

- Research's old canvas still puts `+1.5y` to a found-here dot's right even at the last month (`Timeline.paint`). UX23 did not mend this.
- Rankings is already clear after UX23: its endpoint type is now `SIZE_LABEL` (10 px), in 36 px gutters. Main's measured `#212`/`#213` words are whole at all three widths. The shipped file has 258 places; even adding the active city and all ten saved slots gives at most 269. Retain the actual-drawing check at that ceiling; no rank placement or type change.
- Finances' price-path time ticks still use a centred 56 px box at the first and last month (`PathChart.draw`). UX22 did not mend this.
- FinancesBench already takes the control's ellipsis, `…`, and empty skin text (UX22); its rule is retained. BorrowBench still only takes `...`.
- ★ Keep the existing type sizes. Turn Research's lead time to the dot's other side near the plot edge; clamp Finances' time-label boxes inside the plot. These follow each picture's existing convention.
- ★ Add single-screen readings beside the existing benches, with the original drawing coordinates recorded at their canvas calls. No shared Pieces or Kept method changes. The benches' cut rule changes are a review trigger.

## Checks

In progress. `--fast` on untouched main: compile, generated maps, Stale (0 firm), tree green.
The baseline edge check instruments the unchanged painters and extracts BorrowBench's unchanged predicate; it changes no drawing or cut behavior.

Main reproduced on the gate box (`target/uxe2/red-main.log`, preserved suite in `target/uxe2/red-evidence/`): **18 failures**, all the expected conditions. Research's `+1.5y` at a last-month dot is 27.1802 px wide, starts 8 px beyond the dot, and overruns the plot at 760, 420 and 300 px (at 300: [292, 319.1802] against [150, 284]). Finances' January 2000–January 2010 and January 2000–January 2001 paths cut **both** endpoint ticks, not just the brief's last one: at 420, `2010` ends at 415.9043 beyond 404; `Jan 2000` begins at 20 before 40 and `Jan 2001` ends at 423.6387. Borrow misses an emptied default skin and both the emptied and shortened `…` skins. FinancesBench passes all six caused skin cases. Rankings passes both endpoints at each width.

## The uncertain sweep

The seven sites are being read in caused cities by the foreground `UXE2-audit` helper, in its own main worktree.

## Pictures and trace

In progress; before and after are to use the same main and the same PagePictures cities.

## For the manual

Lead times near Research's edge turn to the dot's left. Rankings keeps both endpoint ranks whole. A price path's time words remain inside its plot after resizing.

## Left for Jerus

No decision requested. The manual itself is outside this batch.
