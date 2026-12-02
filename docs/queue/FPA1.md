# FPA1 — the empty book and the panel's alert

The Finances panel must read its alert bands after every market-dependent read
used by that same draw, including an empty book. Keep the wide page and the
panel equivalent through a redraw, resize and return.

On SFP1 source `f70d404409`, merged with main `62a04e49b` (0.9.249), the full
native KeptCheck reaches an empty book. Its last section's “The book, Every
piece” panel draws content 189 pixels high kept and 281 freshly built. The
hard kept/fresh comparison fails; wide and return comparisons pass. The full
log is the returned box run `check-SFP1.e8bBYy`, `checks/KeptCheck.log`, lines
7090–7112, also retained under SFP1's boxed-groups/full-long-kept-0249 archive.

A separate, unadapted main `62a04e49b` KeptCheck run passes in 397.3 seconds,
run `check-SFP1.g1Di3Y`: its paper premise has one piece and its panel
comparisons pass. It plays six fewer shared fixture months. The red above is
the added watch's later empty-book path, not a claimed red on main's earlier
fixture path. FinancesPanel is byte-identical to main (blob
`5a850eab196e175ad50a33a22ef64ee50b7fec3c`); SFP1's FinancesScreen production
diff is confined to AuctionChart, leaving the book/head/bands code unchanged.

Source trace: `FinancesScreen.bookPage` returns on an empty book before
`g.bookDesk()`. `FinancesPanel.draw` builds its page and asks `alertBands`
before asking the head's `figures`. The book's `figures` then asks `bookDesk`,
which prices the debt market and updates the rate. The alert can consequently
be one draw late. UX11's notes describe and mend the same ordering fault when
a nonempty page's quote prices the market; that mend still leaves the empty
page's head read after the bands. The exact absent band's words were clipped
in the signature log; PINNED is the source-based inference, not captured text.

Cause an empty-book rate/pin transition with the model's own pricing inputs;
do not depend on the shared played city happening to have paper or no paper.
Prepare all market-dependent head/page figures before the bands, and assert
the drawn words and hard kept/fresh signatures through panel, wide and return.
Retain the existing equality and the genuine empty-book case.

SFP1's added AU watch advances the shared harness fixture six extra months;
it exposes this path but changes no model writer. The auction chart and sector
output controls pass. SFP1 keeps the failing panel comparison rather than
removing those six months to conceal it. This is a UI read-order fault, not a
new money law or a reason to weaken a save or conservation assertion.

SFP1's post-review diagnostic rename distinguishes this panel assertion from
section 60's separate wide-page walk. The FPA1 known-red part is now
`Finances panel, The book, Every piece: the redraw and the next equal a page built new`.
The wide walk keeps its original unqualified label. Retire FPA1's row by the
new panel label when the caused empty-book regression passes; never approve
the unqualified walk under this record. The rename changes no fixture, month,
action or assertion; the source line count is unchanged.

REV-SFP1's SHIP review assigned these two additional, nonblocking items to
FPA1; they are recorded here, not mended in SFP1:

- N1: `SectorScreen.outputWords` recognizes the power row by repeating the
  literal from `SectorFlow`. Share that identifier through a constant and
  give the row a real explanatory caption, used by both caption sites.
  Renaming the label must not silently send the row to “billed: work”.
- N2: add a steady AuctionChart fixture with a mid-height band and face dust
  larger than one ulp (the observed scale is 9 in 4.3 billion, about ten
  million ulps). The current nextUp probe moves only one ulp, and Borrow's
  watched bands sit near the edges. Require an unchanged raster to avoid a
  repaint even when bids/face crosses a float vertex, while retaining every
  positive changed-pixel and resize assertion. Cause the mid-height case;
  do not wait for the played city to supply it.
