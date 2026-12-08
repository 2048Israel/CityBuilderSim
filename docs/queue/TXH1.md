# TXH1 - a measuring Text's height under JavaFX's string cache (queued by KLB1, 2026-12-07)

KLB1 found that JavaFX 21 keeps one cache of laid-out strings for the whole JVM (`PrismTextLayout.stringCache`, keyed by the words
and the font, emptied at `prism.cacheLayoutSize` characters). Only centred layouts, a label's, write it. A Text in the default
LOGICAL bounds that finds an entry takes the centred line's metrics: in IBM Plex Mono 10 it is 15 px high, where one that finds
none is 13 (KLB1-notes, sections 1 and 2). So a Text's height depends on which labels with its words were laid out since the
cache last emptied.

KLB1 mended the Texts that stand on their own on kept pages (`Kept.text()`, SectorScreen's runs and halos). It left two measuring
Texts that read a height, because making them centred moves what they measure by 2 px a line:

- `ui/TimeChart.java` `MEASURE` (~L1988): the Drawn boxes, `s.y() + b.getMinY()` and `b.getHeight()`, that DrawnEdgeCheck and the
  flag words read.
- `ui/SheetTable.java` ~L341: a group header's height, its wrapped Text's height less one line, in `sansStrongFont(SIZE_CAPTION)`.

What must hold: first, a caused fixture, red on main. A label of the words laid out before one draw and the cache emptied before
the other (KeptTextBench.emptyCache() does it against the constant) must part a kept table or chart from one built new, or a
measured height from itself. Then mend each at its cause: take the centred line's height, or measure through a TextFlow span,
which the cache never holds. Check whether the header or the word boxes visibly move, with before and after pictures if they do.
Interface only. KeptTextCheck is the model.
