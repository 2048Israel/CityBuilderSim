# UX23-C: the time chart once for every chart - pictures before and after

Drawn by `ui.PagePictures` at 1920 by 1080, main 621594042 (0.9.259) before, the branch after (redrawn
on the review's mends, over 0.9.265), on the playtest's city at month 124 (the young town, `PagePictures
playtest 120 1`) and month 2,406 (the big city, `PagePictures playtest 2400 1`), with the prefixes `history
trade bank-central` (29 pictures a run; these are six pairs of them). The rest are in the builder's
`target/ux23c-pics/`, not kept.

- `*-history-*`: City History's big chart with its default lines (the borrowing rate, the price level, the
  inflation). Before, the borrowing rate shared the per-cent axis with the inflation and was drawn flat
  (5.2% of movement against 25.2% in the big city); after, it stands in a pane of its own under the first,
  whose title says why. Above the plot: the From and To boxes, the window's length and the index switch;
  each chip has its left, right and own buttons and a cross, and "+ a series" opens the picker.
- `*-trade-the-currency-*`: Trade's rate over time in the narrow panel. The chart's toolbar is stacked
  as before (the title, the ranges, the legend wrapped), now with the window's row under it. The three
  lines are the screen's own; each moves over a third as far as the rate, so they share its left axis.
- `*-bank-central-history-*`: the central bank's small charts: their look kept, with the open button at
  each plot's top right (the same chart full size, every control). Before, M0 lay flat on $0 under M2 on
  the one money axis; after, a screen's own lines are laid by the rule too, so M0 stands in a pane of its
  own under M2, read in the screen's money words (the review's P1).
