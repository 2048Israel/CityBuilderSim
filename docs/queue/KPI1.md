# KPI1: a kept sector pictogram paints as a fresh one

KAN1's native main control finds a pre-existing failure of SankeyCheck's
exact-pixel law. This follow-up passes the filter because that named check
is red without it. It is separate from CKP1's uncaused check premises:
the refund fixture here causes all three transitions and preserves its
graphic ownership, pane identity and signatures.

## The finding

Pristine main c73b3ca551e4603fd40ac4ce4c951acd4c38f167, also the application
source of main 3003617b88ad3dca0fa8db0b056d362a190552fa, fails the original
full native SankeyCheck. At remove, re-add and remove, its kept/fresh
1456 by 450 snapshots differ at the same 257 pixels in 558,136..1036,145.
Those pixels belong to three Icons.SECTOR graphics attached to the fixed
labels, not their text. The maximum RGBA difference is 82/83/82/0.

The independent 950 candidate arm produces byte-identical corresponding
full images and ARGB arrays at all six capture points. Its benchmark has
the complete Scene pulse; main's original benchmark does not. Both
produce this exact existing failure. Saved label text, bounds and
local-to-scene coordinates match within pairs and across revisions.

The changed clusters are 83 pixels at 558,136..568,145, 91 at
770,136..781,145, and 83 at 1026,136..1036,145. Ownership follows
KeptBench.tagOwnershipPane to SankeyPane.tag, Pieces.icon/makeIcon and
Icons.SECTOR. Those production source blobs are identical in the two
arms. The precise inner SVG geometry, property or renderer mechanism is
not yet established; no GPU, cache, antialiasing or disposal explanation
has been inferred from the picture alone.

## Build and check

Reproduce the original full named SankeyCheck on current main first.
Trace the reused pictogram and its fresh counterpart at the existing
snapshot points: primitive inner-path and holder bounds, transforms,
stroke, style, clipping and lifecycle receipts can identify the cause
without retaining the UI graph. Check the actual Scene pulse when deciding
whether the defect is in drawing or in the harness's comparison premise.
Mend the proven cause so the exact original pixel law passes alongside
the four ownership, identity and signature assertions.

Keep every transition and all five existing laws. Do not drop pictogram
pixels, change the backend, add tolerance, remove the comparison or mask
the effect with a different fixture. No model or save change is intended.

KAN1 records the source pins, native run receipts and diagnostic limitation
in [its notes](KAN1-notes.md). The captured images and decoded per-pixel
evidence are retained locally in `target/KAN1-Sankey-ARGB-main-result`,
`target/KAN1-Sankey-ARGB-950-result` and the helper worktree's
`target/KAN1-Sankey-pixels62`. The original named main run is retained at
`target/KAN1-main-Sankey-reconciled-result`; its missing model native-exit
timestamp is an observer receipt gap, while the driver wait and fresh TSV
both record the real child result as exit 1.
