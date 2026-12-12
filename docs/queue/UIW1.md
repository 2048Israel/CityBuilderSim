# UIW1: words and figures a page prints wrong

A combined batch, folded at the queue's merge (QM1, 2026-12-09; Jerus, 12-09: "yes small into one batch. see what that
does"). One batch for one session; each member's row stands below as QUEUE.md had it, and its own brief stays the detail.
It ships as UIW1: `ship.sh` deletes the UIW1 row, and every known-reds row of a member names UIW1 now, so it retires
with this batch. A follow-up in this area that passes the filter (`docs/contract.md`, section 1) is added to this brief
as a member, not queued as a row of its own. The links in the rows below are QUEUE.md's, from the repository's root.

- **What it is:** the interface and its checks: no model move, no ensemble (FC2-N sets a figure only a message reads; TXR1 adds getters).
- **Order of work:** FC2-N, TXR1, NZF1 and BSK1, each with its check, then FRP1 (SectorPictureCheck pairs in the drawn view again) and SRP1 (retained Sankey pictograms).
- **Known reds now UIW1's:** KeptCheck's Government Overview, Household Money and Sectors Chain picture comparisons (SRP1, found while mending R3b-R).
- **Members:** FC2-N, TXR1, NZF1, BSK1, FRP1, SRP1.

## The members

### FC2-N

Its brief: docs/queue/FC2-notes.md section 6

> Main's bug, found by FC2 (identical at b34277adc): Game.Slices.passes() returns before judged() for a banned sector whose order borrows, so firstRate stays NaN and Game.consider() prints "at NaN%" in the refusal (CreditCheck's banned retailer). Set firstRate before the early return

### TXR1

Its brief: docs/queue/UX20-notes.md, "★ Findings and calls"

> Government › Revenue shows no rate for the fuel duty, the port dues, the capital gains tax and the dividend tax, because `TaxPolicy` has no getter for them; add the getters and print each rate in its row as the other taxes do

### NZF1

Its brief: docs/queue/UX20-notes.md, "★ Findings and calls"

> Real Estate's Investors statement printed "$0.00000000000000048", cut short, once (BooksPanelCheck section 6 run alone): a near-zero figure formatted in full. Find the line and its formatter, and print it as $0

### BSK1

Its brief: docs/queue/UX20-notes.md, "★ Findings and calls"

> A share of a basket under one prints with its leading zero cut, and nothing at all as "got .00 of a basket" (`PolicyScreen.basketShare`): the young town's orphans alarm reads "2 orphans, fed .00 of a basket". Say "no basket" for nothing and keep the zero (or say it in words) for a share.

### FRP1

Its brief: [LP1 notes, "The mends' pick's reds"](docs/queue/LP1-notes.md)

> A sector with crews and revenue but no building of its own gets no picture: `SectorView.View.drawn()` wants a building standing, so a Freight that crews the city's berths and bills the shippers millions (LP1's big city: 36.08M, 98 workers, no building in 2,411 months) is undrawn while the shippers' pictures show it billing. Count crews or revenue in `drawn()`, or say why not on the page; SectorPictureCheck then pairs in the drawn view again

### SRP1

Its brief: [R3b-R notes, "Remaining reds: rendering and scroll-law classes"](docs/queue/R3b-R-notes.md#remaining-reds-rendering-and-scroll-law-classes)

> KeptCheck's retained Government Overview, Household Money and Sectors Chain pictures differ from fresh pictures inside Sankey SVG label pictograms. Main independently reproduces Government and Chain; original883 and final135 reproduce all three. The captured SVG content, paint, stroke, bounds, transforms, ancestor/clip records and stored Sankey inputs agree, while pixels exceed the existing channel bound. This identifies the component and failure class, not the missing native raster/history mechanism. Establish that mechanism and mend the retained pictograms through `SankeyPane.tag` / `Pieces.makeIcon`; preserve the existing 64-channel and .001 changed-share laws, native action cadence, wrong-figure controls and hard timing. Do not infer harmless antialiasing or full render-state equality from incomplete operands. The original883 priority capture and immutable raw hashes are retained at the paths in R3b-R's notes.

The native law prints the same body for all three pages. R3b-R's registry row matches that entire body, including `(1)`; its static source-scope receipt retains the three headings and contexts. The registry matcher itself has harness/body scope, not page scope.


KAN1 adds [independent full native picture controls](KAN1-picture-evidence.md)
to SRP1: the Sankey sector pictograms and Sectors > The chain pictograms have
complete kept/fresh PNG and ARGB comparisons across pinned main and candidate
arms. Government Overview's eight clipped monthly-flow-edge pixels are a
separate case in this area: the exact primitive remains unknown, so this
attachment does not identify its cause with those SVG pictograms. Preserve the
original transition counts, three-month shots, signature and wrong-figure
controls, 64-channel limit and .001 share. The attachment's main/source pins and
missing original950 raw arrays limit its claims. A later pristine main5696
full native run reproduces Household and Government Overview with all eight
kept/fresh PNG operands byte-identical to KAN1's eddb candidate, including
the original 64-channel failures. This supplies an independent pre-SND1
negative witness for Household. The newer Chain kept operands differ across
those runs, so its current comparison still needs a matched-fixture control;
neither this area assignment nor the earlier witnesses establish that boundary.

The subsequent full native `56ae62aa` recheck resolves that observed boundary:
all eight current Government/Chain operands match the independent pristine
main129 images completely. Household's fresh operands and every strict
violating pixel/channel, including both RGBA operands, match; its 96 other
kept-image differences per month are disjoint from all violations. The
current failures therefore have independent pre-batch witnesses under the
unchanged laws. This does not establish the private raster mechanism or
complete identity for those two Household kept images. The attachment records
the source limits and evidence; no additional main control was run.
