# FAR1 and KT4: the fund's write-downs one line a sector, the kept-page harness's heap, and Household money's kept month

The requirements are FAR1's and KT4's rows in `QUEUE.md`, and OX2's notes ("The nightly's KeptTimingCheck"). Cut from
origin/main 4a915970b (0.9.234); 0.9.235 (WM1, GB7) merged. Two batches in one branch, FAR1 first, each its own commits.
All times are the gate box's: nice 19, one JVM at a time, no gate and no other JVM beside it, medians as KeptTimingCheck
prints them, kept / built new in ms. The city is the harness's own (the nightly's), at the months said.

## 1. Reproduced on main first

KeptTimingCheck on main 4a915970b:

- **at 2 GB (the nightly's):** out of heap in section 68, "the fund's Activity", 3,974 nodes, exit 3. The evening's red.
- **at 4 GB, whole:** five lines red: Activity 205.0 / 146.6 (budget 92), Household money 25.7 / 36.6 (8) and with a
  cell's books open 38.6 / 40.1 (8), and the two the runs share with those. Live heap after the sections grew 580 (52),
  595 (month 2,100), 751 (68), 823 (81), 876 MB (90); the peaks were 1,667 to 4,165 MB.
- Month 2,100: 56 lots held, 181 rows in the last 12 months, 120 of them write-downs (Freight 94, Retail 26). Month
  2,299: 113 lots, 515 rows, 430 write-downs (Retail 186, Freight 177, Luxury Retail 67).

## 2. FAR1 (1): the screen

`FundScreen.acts` made one line of a month's rule trades and a line of every other row. Now a month's write-downs of one
sector's bonds are one line too, at the newest of them, wherever the month's other rows stand between; it opens to its
lots as the trades' line does. Every figure is `FundView.activityTotals` over the lots' own rows (the face taken, the
money if any, the realized loss, how many were written off whole). The record keeps its row a lot; a lot's own page
keeps its own line; one lot alone, or a company's shares gone, stays the plain line it was.

- **Nodes** of Activity on the nightly's city: **3,974 to 854** (Portfolio 615, Search 815, Rules & cash 275, as main).
- **Its kept month: 205.0 / 146.6 to 15.6 / 23.4 ms** (budget 92, unchanged).
- **Open across a month.** A line is kept and opened under its month and sector (`Act.fold`), not under its words: the
  words are figures and change when a later row of the same month arrives. A line opened stays open, the same nodes,
  and the page stays at the pixel it was scrolled to.

## 3. FAR1 (2): the harness

- `KeptTimingCheck.cost` is a call of the toolkit's thread a month, and `pageCost` a call a fresh page (`Fresh`'s loops
  as well): `UserInterface.restoreScroll` posts a call that holds the page it was drawn on until the posting call
  returns, so ~30 fresh pages of a call were live together. The figure measured is the same: the same draws, passes and
  medians; the line's months and counts are unchanged; no budget moved.
- **The assertion that shows it:** each page built new is watched (a weak reference to its top node) and, after the
  line, at most `FRESH_HELD` 3 of its pages may still be held within `HELD_SECONDS` 5 (polled every 100 ms: a count-up's
  timeline holds its page 400 to 700 ms, which is the game's own).
- **The heap.** The whole harness ends at 2 GB on both the mend of the screen alone and the branch. Live after sections
  52, month 2,100, 68, 81, 90: 580, 594, 654, 724, 767 MB (main's 580, 595, 751, 823, 876 at 4 GB); the peaks 1,308 to
  1,621 MB. What still grows is the city played on (2,100 to 2,299 months), about 150 MB, and main's is 296.
- **The line found a leak in the game.** With the calls apart, every page let its fresh pages go but the two Operations
  pages (Retail's, Wood Products'): 34 of 34 held 5 s after. A heap dump's shortest paths all ran: `SectorScreen.HATCHES`
  (static), an `ImagePattern`, its `WritableImage`, the image's platform-image property's listeners (709 after 12 pages),
  a `Rectangle`, its parents, the page. A shape filled with a pattern over an image that can change listens to the image
  for as long as it lives, and these live as long as the game: every hatched bar and stripe drawn on a sector's page,
  Trade's or the refinery's held its page for the session. **Mended in the game** (`SectorScreen.stillImage`): the tile is
  an image read from a PNG made in memory, which cannot change, so a shape listens to nothing. Its 906 colour and opacity
  pairs tried (the 51 colours of `Palette`, 100 random, six opacities) are the same pixels, all 906. MapView's patterns
  draw on a canvas, which does not listen. Proof: the branch's end (08f0f87eb) whole at 2 GB, KeptTimingCheck hard, beside an
  ensemble: 59 assertions, no red, at most 3 pages held on any line (Operations pages 1 of 34 and 1 of 34, were 34), and
  the live heap after 52, 68, 81, 90 is **205, 266, 321, 358 MB** (with the hatch held, the branch's 580, 654, 724, 767; main's 580,
  751, 823, 876), the peak 1,064 MB. So the calls were half of the heap's growth and the hatch the other half. The pace line
  beside it (Household 6.1 and 6.1, Activity 22.1) is a loaded box's, within every budget.

## 4. KT4: Household money's kept month

- **Profile** (a recording of 300 unchanged redraws, month 2,229, 4 GB, on main): the shut page's draw 39.35 ms, the open
  one's 38.70 ms, css and layout about 1 ms, nodes made 0 of 567 and 767 kept, so nothing is rebuilt. `Parking.billFor`
  is on 978 of 1,033 samples (95%) of the toolkit's thread shut, and 963 of 1,016 open; `HouseholdAccounts.statementFor`
  calls it for each cell of a row, several hundred statements a draw, and it walked every lease of the city with a string
  made a lease, for a figure that changes only when the list does.
- **Cause and bisect.** RES4 (0.9.225) put parking bills in the household statement (`Game.wireTypedStatements`), and
  the scan came with it. At month 2,229 the mains are: 0.9.224 (d5a283570) 2.7 / 14.5 and 2.8 / 15.5; RES4 (023c5f865) 3.1 / 15.2 and 3.0 /
  16.3, and that city has 0 parking leases. Then, beside an ensemble (where RES4's line reads 7.6, so about 2.5 times a quiet
  box's): 0.9.226 (ASH2) and 0.9.227 (BPM1) 14.1 and 19.0 with 122 leases; 0.9.228 (MKR1) 79.3 and 79.1 with **867**. So
  **RES4 put the scan in and 0.9.228's city, the nightly's, the leases that made it red**, as the write-downs of section 1
  came with it. It is not KT3's: the housing forecast is not on the profile.
- **Mended at the cause**, not restated: `Parking.billFor` reads a cell's sum from `Bills`, struck once a list of leases.
  The list is immutable and only ever replaced, so its identity says whether the sums are its own; each lease goes to its
  own cell and to every prefix before a `#`, the rule the scan had. No budget moved.
- **The pair** (month 2,229, 4 GB): main 44.5 / 56.0 and open 43.0 / 53.7; the branch **4.7 / 16.3 and 5.5 / 17.5**; an
  unchanged redraw 39.35 and 38.70 ms to 1.72 and 1.50; `billFor` on none of 42 samples. In the whole harness the lines
  are 25.7 / 36.6 and 38.6 / 40.1 on main, and **2.6 / 11.8 and 4.0 / 14.7** on the branch (budget 8).
- **The model reads it too** (the settlement, `Game`), so a wrong sum would be money. `ParkingCheck` section 22 strikes
  each bill bare, over the leases, and compares it after every change the list can have (the month's leases, allocate,
  restore, reset, redenominate, a sharing cell's, a replaced list, a count of none); section 10 compares it every month of a
  played city. Eleven mutations of it, eleven red.
- **The trace:** LongPlaytest with `-Dplaytest.trace`, 2,400 months, the box, main 4a915970b beside fbc628b7a (the branch's last
  change of the model): **the eight files' md5s are equal** (bank 9f6ad9dd, bonds 0fb9572b, borrow 54156a66, build
  d3876777, house 971d530c, labour 854e3438, month 1ae29e56, pop 41ebc7e9). The same one finding in both, main's own
  ("industry stands farther out than the homes", m2400; gate.txt). So no ensemble.

## 5. Where it meets the other batches

- KT3 (Game, HousingMarket, RealEstate, KeptCheck 47): not met; this is section 63 of KeptCheck, beside 62, and it is not the
  forecast. UX8 edits `SectorScreen` elsewhere in the file. GB7 and WM1 merged; none of their files touched.
- The kept month of every other page is within main's spread on the branch (`target`'s logs, section 6).

## 6. Checks

- `./batch-check.sh --fast`: compiled, stale 0 firm, maps regenerated and committed, the tree the generated docs only.
- The pick (`sh tools/pick.sh origin/main HEAD`), 22 of 276: KeptCheck (section 63 and the rest; its one red is main's, `known-reds.txt`'s
  "a policyRow was found", and gate.txt), UiSteadyCheck (its one red is main's 055-government-revenue, UX10's row),
  FundCheck (main's "a limit posts at its limit"), ParkingCheck, FundLedgerCheck and HousingMarketCheck green, KeptTimingCheck
  green (above), all on 08f0f87eb on the box; BankCheck green on it on the laptop, ShortSellingCheck on the branch before it.
  The other thirteen of the pick were left to the gate (the orchestrator, 14:57); it ran them, and TimingCheck alone was red
  for the batch (next).
- Mutations, on scratch copies, each red: `FundScreen`/`FundView` (no grouping at all; the fold by the line's words; only a
  run of the month's rows; the realized loss the first lot's; every sector's lots in one line; the units the last lot's) 6
  of 6, and one equivalent (a lot's own page grouping too: one lot has one row a month); `Parking`, 11 of 11 (the sums
  never struck again; not again after allocate, restore, reset, redenominate, a replaced list; the `#` rule left out, its
  first only, its last only; the lease's own cell left out; the count left out).
- **Pictures** (`ui/PagePictures`, the nightly's city): the fund's Activity at 1,536 and 1,920, shut and opened on its first
  write-downs' line, looked at all four (main's at 1,536 shut beside them): shut, July 2091 is seven lines (main's is 69 of them);
  "Written down: 28 Freight bonds, D$146k of their face, −D$138k", "Written down: 36 Retail bonds, D$9.6M of their face,
  −D$9.1M"; opened, the 28 lots stand indented under their line, each with its own loss and its own way in. 136 pages a
  run, main twice and the branch twice: 129 the same in all four; of the other seven the Activity page alone differs
  between main and the branch and not within either, five sector pages (049 to 053) and the Sectors list (048) differ
  main against main too (a figure counting up, in the same boxes).
- The stranger's review (REV-FAR1) at 03e0632e3: SHIP, no findings. It asked for the trace's eight md5s (section 4). Since
  then: the hatch's mend (08f0f87eb) only.

- **The gate's stop (2026-11-30, 16:15):** TimingCheck, one of the pick this batch had not run, red on one line: the wait for
  the held pages compared a figure with a `*_MS` dial outside `Timing`. The bound is a wait's patience and judges no figure, so
  the dial is `HELD_SECONDS` and the wait a `nanoTime` deadline; TimingCheck's rule is untouched. TimingCheck green on the mend (all its checks), run on the laptop through `./batch-check.sh TimingCheck`.

## 7. Calls taken (★)

- ★1 A line is **one sector's** month, not the month's whole: a defaulting sector is what a holder looks for, and
  the rule's trades make one line a side and market, not a whole month. Recommended: as built.
- ★2 The line's words are "Written down: N SECTOR bonds, D$X of their face", and ", M of them written off" when a
  backstop or a default took whole bonds; a month of only whole write-offs says "Written off: N SECTOR bonds, their
  face gone". The old lines' words are untouched inside.
- ★3 The line stands at the newest of its rows, and it takes the month's rows of its sector wherever the rest of the
  month stands between (a default reached a sector's lots in two runs of the record in places).
- ★4 One lot keeps its plain line: a group of one hides nothing and would add a press.
- ★5 `FRESH_HELD` 3 and `HELD_SECONDS` 5: three because the last page drawn is on show and two may wait on the toolkit's
  next calls; 5 s because a count-up's timeline ends inside one. Above both a page is held.
- ★6 The hatch is a still image and not a pattern made for each draw: a pattern has no `equals`, so a fresh one each
  redraw would set every hatched bar's fill, and dirty it, every month.
- ★7 A bill's sums are the list's, not the lease's: a lease never changes a figure once leased, and a list that
  changes is another list, so no invalidation is written by hand.

## 8. For the manual

- The fund's Activity: a month's write-downs of one sector's bonds are one line; press it to see the lots. (Edition: a
  milestone's or Jerus's; not this batch's.)

## 9. Left

Nothing. KT4 is done here; its row leaves with this batch (the orchestrator's records push).
