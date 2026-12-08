# KLB1 - a kept node keeps the layout of its last use (2026-12-07)

The brief: QUEUE.md's KLB1 row and RES5-notes section 8. RES5's ALL dry run (cbs-gate-RES5-w7oF3j8d) had two reds where a kept node
parted from one built new in its bounds alone. KeptCheck 31 (the land office after a plot bought) had a hidden empty Plex Mono label
at 0 x 15 kept against 0 x 0 new. SectorPictureCheck 8 (the big city's Manufacturing picture, month 2416) had the words "132k t"
36 x 15 at y 255.9 kept against 36 x 13 at y 256.7 new. Both are main's known reds now (known-reds.txt rows 83-86, naming KLB1).
KMW1's section 4 had found that its size mend could not reach either.

## 1. The account against main

Both lines are green on main's own path: KMW1's ALL dry run on the box (a1b124aab, cbs-gate-KMW1-HpnKZxDp) had KeptCheck all OK,
section 31 included, and SectorPictureCheck "All checks passed". RES5's played path reached the two states, main's does not. So
each case needs a fixture that causes it, and the first job was to find what carries.

A helper probed both on main's classes (its probe is `target/klb1-probe/src/ham/citybuildersim/ui/Klb1Probe.java`, scratch). It
reproduced each exactly, and **neither cause is Kept's handing nor a size: each is a state of JavaFX 21's own.** Line numbers are
from the 21-ga sources.

- **A, the label.** It is SegmentBar's own segment label (Pieces.java, made with `new Label()` in `set()`). JavaFX's label skin
  keeps the wrap size of its last words: `LabeledSkinBase.wrapWidth`/`wrapHeight` are set only in `updateDisplayedText` (:1072,
  :1095), and an empty label's layout skips that call (:548-551 only sets the text node to ""). The empty text line is still one
  line high, 15 px at 10 px under modena's `.text` rule (logical_vertical_center). The skin clips the text to the wrap size only
  where the line is taller (:708-738). A label that never had words has wrap 0 x 0, so its empty line is clipped to nothing; one
  emptied after "12 ha" still has 30 x 15, so the line goes unclipped. The label's bounds take its visible children's bounds
  (Region:3301-3323, Node:3832 the clip, Parent:1637 visible children only), so the hidden label reads 0 x 15 against 0 x 0. The
  label's own `visible=false` plays no part.
  Every label `Kept.label()` hands out was already immune. `Kept.newLabel()` binds the skin's Text's `visible` to
  "the text is not empty", so the empty line is a hidden child and adds nothing. SegmentBar's labels never went through it.
- **B, the words.** Nothing on the node carries: other prior words, faces, sizes, two lines or empty text all come out the same.
  The cause is `PrismTextLayout`'s one JVM-wide `stringCache`, keyed by the words and the font (:136-148). Only centred layouts
  (labels) write it (:1331, `!copyCache()`). A Text in the default LOGICAL bounds that finds an entry copies its runs (:718-761),
  and a run's metrics are recomputed only when its ascent is 0 (:845-873), so the Text takes the centred line's metrics. For IBM
  Plex Mono 10 that is ascent 11 + descent 4 = 15 px, against the logical 10.25 + 2.75 = 13. The cache empties itself when it
  passes `prism.cacheLayoutSize` characters (65,536; PrismFontFactory:139, PrismTextLayout:1343). So a Text's height depends on
  whether a label of its words and font was laid out since the cache last emptied. On the Manufacturing page some label shows
  "132k t" in Plex Mono 10. A kept Text is laid out again at every draw (SectorScreen.font() returns a new Font, and Text:575
  rebuilds its layout on a new font), and a page built new lays its Texts out during the draw, before its labels. The kept page
  and the new one then read the cache at different moments.

## 2. The mend (★ = a call of mine)

**Each case is mended at its own cause, in Kept's factories, because the two causes differ.** Neither is a state a draw sets and
Kept could reset: A is a skin's private field, and B is nothing on the node at all. Kept's rule is that a node handed back equals
one built new. For a Label and a Text that holds only if the node is made so that these JavaFX states cannot show. Kept makes them.

- **A: `Kept.newLabel()` is package-private now** (it was private), with its WHY. Every Label a picture or screen keeps across its
  draws and can empty is made with it in place of `new Label()`. ★ I took every site a read-only audit found (a helper's grep of
  every `new Label()` in ui/), not SegmentBar alone. One rule is easier to hold than a judgement of which empty labels show:
  - `Pieces.SegmentBar`'s segment labels and its tick names. This is KeptCheck 31's label.
  - `ConstructionScreen.Gauge`'s `nowSays` and `foreignSays`. The construction page's kept gauge empties and hides them when the
    queue stalls or foreign trade ends: the same shape as the segment bar's.
  - `Pieces.CohortBars`' divider name and `Pieces.MirrorRows`' figures.
  - `ReplayMode`'s note and drift labels, which are never hidden.
  - `MapView`'s head note and `FoundingScreen`'s `whyNot`. These two are hidden and unmanaged when empty, so nothing shows today,
    but they follow the rule.
  The labels never emptied keep `new Label()`. So do the `Kept.of(Button.class, Button::new)` buttons, which are never given "".
- **B: `Kept.text()`**, a Text on its own, kept like any node, with `LOGICAL_VERTICAL_CENTER` bounds set at every call. Its
  bounds are the centred line's, so it reads and writes the cache alike and is one height always. Its words still stand on
  their baseline at its x and y, and are as wide. `SectorScreen.run()` and `halo()` take it.
  ★ **Rejected: turning the cache off** (`-Dprism.cacheLayoutSize=0`, set before the toolkit starts, in the launcher and
  FollowBench). It mends the cause for every Text in the JVM, but it costs every kept page its text measuring. A/B on the young
  town, month 29, this laptop, KeptTimingCheck.pageCost, kept month ms (built new in brackets), A the cache on, B off:

  | page | A1 | A2 | B1 | B2 |
  |---|---|---|---|---|
  | Land | 11.3 (56.5) | 10.2 (53.2) | 13.2 (63.3) | 16.9 (63.3) |
  | Services | 10.5 (55.7) | 11.3 (53.8) | 17.4 (52.4) | 20.9 (65.1) |
  | Government | 14.3 (52.3) | 14.4 (54.8) | 21.0 (58.6) | 20.0 (60.4) |
  | Policy hub | 7.8 (37.9) | 7.2 (37.5) | 15.1 (40.9) | 16.0 (49.4) |
  | Sectors list | 19.5 (47.2) | 24.7 (52.4) | 29.7 (47.9) | 25.5 (54.4) |
  | Construction | 1.7 (5.3) | 1.6 (5.9) | 3.5 (6.9) | 3.3 (7.1) |

  The kept month runs 1.4 to 2 times main's on five of six pages, which would put Policy (KEPT_POLICY_MS) and others near or past
  their dials. Also rejected: a reset at hand-back, since nothing on the node carries; and emptying the cache in the harness
  before a page is built new, which would hide the fault, not mend it.
  ★ **Scope: the Texts on their own on kept pages, which are SectorScreen's runs and halos.** The other Texts are left as they
  are, for these reasons:
  - A TextFlow's runs (BuildScreen.textRun, ServicesScreen.textRun, both `Kept.of(Text.class)`) are laid out by their flow as
    spans, and spans never take a cache key (PrismTextLayout:130).
  - The measuring Texts that read a width alone (AlertRow, MapLenses, MapView, RankingsScreen, ResearchScreen, TimeChart's ruler)
    are not touched by it: the runs' advances are the same whichever metrics they carry.
  - Two measuring Texts read a height: `TimeChart.MEASURE` (the Drawn boxes, `s.y() + minY` and the height) and SheetTable's group
    header (its wrapped height less one line). These carry the same JavaFX cause. Making them centred would move what they measure,
    and so the header's height and the chart's word boxes, by 2 px a line. That is a visible change and outside this brief, so it
    is queued as **TXH1** (the ship file), with a caused fixture red on main first.

`SegmentBar`'s comments from FB2 and KP5 slice D (names off the bar while unnamed, the empty label resized to 0 x 0) are left. They
are still true and do no harm.

## 3. The fixture: KeptTextCheck (new) and ui/KeptTextBench (new)

Both pages go through the code that makes the nodes, `Pieces.segmentBar()` and `SectorScreen.text()`, never through
`Kept.newLabel()` or `Kept.text()` directly, so a build without the two factories fails them. They are modelled on
KeptSizesBench: the same Shelf and `KeptBench.signatureOf()`, and a kept page against the same page built new.

- **Section 1 (A): a segment label emptied after it had words.**
  - Premise: a plain `new Label()` told words, laid out and emptied has a taller box in its parent (15 px) than one never told any
    (0). This is the JavaFX state the fixture rests on.
  - A kept bar drawn with a segment labelled "12 ha", shown, then redrawn with that label null. Premises: the bar and the label are
    handed back; the label had words and was shown; it is empty and hidden now. The law: the kept bar equals a bar built new.
  - Three variants, each with its premise and its law: the label "" instead of null; the segment 0 wide in the second draw; the
    label hidden in the first draw too (its segment too narrow for its words).
  - A control: a label never told words, the bar drawn twice.
- **Section 2 (B): a picture's words laid out after a label of them.**
  - Premise: a plain LOGICAL Text of "132k t" in Plex Mono 10 laid out right after a Label of those words is 15.0 px high, and
    13.0 px after the cache was emptied. The fixture empties the cache by laying out centred strings of its own, 256 characters
    each, past `PrismFontFactory.cacheLayoutSize` (66,048 characters against 65,536). It reads the constant, not the number.
  - The law, "the kept words equal the words built new", in both orders: a label laid out before the kept redraw and the cache
    emptied before the new page; and the cache emptied before the kept redraw and a label laid out before the new page. Each
    order is run with and without the halo.
  - "Nothing drawn moves": "132k t" (Mono 10) and "Iron ore" (Sans Strong 12), each drawn by SectorScreen.text() and by a plain
    LOGICAL Text of the same words, font, fill, x and y on a fixed opaque plate, are the same pixels.

**Red on main.** I compiled main's Kept, Pieces and SectorScreen over the branch's classes: **8 FAILED of 25**, every one an
equality line. Section 1's four are the label null, "", 0 wide and hidden first. Section 2's four are the two orders, kept 15 against
13 new and kept 13 against 15 new, each with and without the halo. Every premise line is OK on main and on the branch. On the
branch all 25 are OK (2 s). It is registered in AllChecks.HARNESSES and DISPLAY, with its row in docs/tree.md. CLAUDE.md's "114
files" for ui/ is now 115.

## 4. KCP1 and CPK1 (HO2's, on main since 0.9.300)

★ **KCP1 stays queued: it needs a second mend, which is not this batch's.** The orchestrator said to take it only if KLB1's mend
closes it. KeptCheck 41's construction page, on HO2's path at month 1316, keeps two parts where a fresh page has them at 0 x 0:
- a hidden Region (#e6edf3, Palette.TEXT_HEAD) at 3 x 20, at (1141, 13). That is ConstructionScreen.Gauge's `now` mark, at
  `TOP - 5` and `BAR_BAND + 10`.
- the hidden empty label after it, which is `nowSays`.

The cause is in `Gauge.layoutChildren()`. It lays `now` and `nowSays` out only while the queue is a figure
(`if (!Double.isNaN(queue))`), and `foreign` and `foreignSays` only while there are foreign crews. A stalled month hides them and
skips their layout, so the kept gauge keeps them at last month's place and size; a gauge built new never laid them out. KLB1 makes
`nowSays` and `foreignSays` with `Kept.newLabel()`, so their emptied text line no longer adds its 15 px. That is half of it: the
mark and the label keep their own last size and place. Recommended for KCP1: lay a hidden part out as a fresh gauge has it
(`resizeRelocate(0, 0, 0, 0)`, as SegmentBar does its emptied labels since KP5), with a fixture of a gauge drawn with a queue,
then stalled. KeptCheck 41's two rows stay as they are on the merged tree (section 5).

**CPK1** (ChainPictureCheck 7, 691 pixels a level apart along a ribbon edge) is the orchestrator's laptop red and not this batch's.
Neither mend moves a pixel (section 3's pixel lines), so I expect it neither closes nor worsens it.

## 5. The checks

**Named, on the merged tree (HO2's main df3cb0b41), laptop.** The box had MA3's ensemble, so `batch-check.sh` ran on the laptop
one harness at a time: KeptCheck, KeptSizesCheck, KeptTextCheck, SectorPictureCheck, ConstructionPageCheck, PanelPagesCheck and
PolicyPagesCheck. All are green except KeptCheck, which has four lines red (exit 4):
- two lines "the kept page and the new page are the same picture at 3 months, to SHADE_LEVELS (1)", sections 83 (Household money)
  and 108 (Sectors, The chain);
- "Government in the panel, Overview: ...its 3 fold toggles are the same nodes after every month (3 of 4)";
- "Government wide, Overview, every fold and line open: ...its 2 fold toggles ... (3 of 4)".

★ **None of the four is this batch's.** As a control, main df3cb0b41 was run in a clean worktree on the same laptop
(`batch-check.sh --here KeptCheck`). It is red on the same four lines and nothing else, with 7,875 OK lines on each tree. The two
picture lines are the laptop's shape-cache artifact that KMW1's notes record (red on main's laptop runs, green on the box).
The fold-toggle lines depend on which node `Kept.of` hands for a toggle, and KLB1 changes no handing: `Kept.newLabel()` is a
`new Label()` with a listener, and `Kept.text()` hands Texts through the same `Kept.of(Text.class, ...)` call SectorScreen made
before. The ALL dry run judges all four on the box.

On the laptop, KeptCheck 31 (a plot bought) and every section 41 line are green on both trees. The laptop's city never reaches
the box's month 1044 or 1316 (the laptop and the box run KeptCheck's city to different months), so the laptop does not show
the land office's case either way. KeptTextCheck is the caused proof (section 3), and the dry run is the box's word. KeptCheck
31's row (known-reds 83) and KCP1's two rows (105 and 106) stay as they are until then.

**REV-KLB1 (a stranger's review on Claude, at 217a64c5e): SHIP**, with no finding that blocks the gate. It read JavaFX 21-ga's
sources and confirms both causes and both mends at the cause. ★ I took its one optional nit. ShareLadder (SectorScreen's share
ladder) made its labels with the same listener as `Kept.newLabel()`, written out inline; it now calls `Kept.newLabel()`. The
code that runs is the same, so nothing moves. BooksPanelCheck (the ladder's harness) and KeptTextCheck are green on the laptop.

**The ALL dry run** (`/home/jerus/cbs/runs/cbs-gate-KLB1-yRtSLhAk`, at 217ee8fdf, the box, ALL 316 harnesses, 4,009 s) exits 1
on one NEW line:
- KeptCheck "Government in the panel, Overview: ...its 2 fold toggles are the same nodes after every month (3 of 4) and stay shut
  (4 of 4)".

Everything else is green or a known red of main's. KeptCheck has 7,878 OK lines and this 1 FAIL. KeptCheck 31 and every section 41
line are OK, and so are SectorPictureCheck and KeptTextCheck. With the KGF1 row below, `known-reds.sh KLB1` exits 0. The kept suite
log, judged again (`CBS_REJUDGE=1 ./batch-check.sh --judge`), exits 3: known reds only, 12 harnesses.

★ **The red is main's, on HO2's path, and deterministic. KGF1 is queued for it, and this batch carries its known-reds row.** The
trace ran KeptCheck twice on the box, side by side in scratch clones: at main df3cb0b41 and at this tip, each with one print added,
the fold toggles' words in a month the set changes. Both runs print the same thing, word for word, apart from the node hashes:

    KLB1 toggles, Government in the panel, Overview, month 7092: were [details ▸  the bridge, line by line, details ▸  the
    treasury's month, line by line], now [details ▸  nothing to give back now: what three ways of it would cost, details ▸  the
    bridge, line by line, details ▸  the treasury's month, line by line]

Both end with 7,878 OK and the same 1 FAIL, as do the dry run and HO5's control on main (~/cbs/scratch/HO5-ctl-out). So two runs
of one commit do not differ, and nothing nondeterministic reaches the city. GovernmentScreen's wealth card shows "nothing to give
back now" as a fold only while `GovernmentView.band()` is BROKE or THIN; otherwise the three ways back stand open (UX10). At month
7092 the city's band falls into THIN or BROKE, the fold comes onto the page, and the toggle set goes from 2 to 3. The page is right
to gain it. The check asks that the set never change across its 4 months, a premise the fixture does not cause.

KMW1's gate, before HO2, had 3 toggles, the same all 4 months. No gate ran KeptCheck on df3cb0b41's tree, because it is in
AllChecks.NIGHTLY and an ALL pick skips it, so HO2's path moving the city here went unseen until HO5 and this dry run.
KGF1 (in the ship file's queued rows, the orchestrator's id, first written by HO5) is a test-only restatement by the check-reality
rule: the toggles on the page both months are the same nodes, as the parts are, or the city held in one band.

The two trace clones were removed after; the lines above are their record. The laptop meets the same class, red on main's
laptop control too (section 5's first paragraph: 3 toggles, and "Government wide, every fold open").

**KCP1's rows.** In both traces, main df3cb0b41 on the box has every KeptCheck 41 line OK, and KeptCheck 31 too. KCP1's two rows
(known-reds 105 and 106), written on HO2's dry-run path at month 1316, do not reproduce on main's own city on the box. KLB1 still
leaves KCP1 queued (section 4: the gauge's skipped layout is real, and only a stalled month causes it), but the rows match nothing
on main today.

## 6. Timing

**The mend against main (KeptTimingCheck.pageCost, laptop).** The driver is target/ab's Klb1Ab, a scratch class outside the tracked
tree. It runs on the young town (`LongPlaytest.probeTodayCity`, played to month 29), 9 samples a page, medians. A is main's seven ui
files (Kept, Pieces, SectorScreen, ConstructionScreen, ReplayMode, MapView, FoundingScreen) compiled over the branch's classes; B is
the branch. The runs alternated A B A B A B, one JVM at a time, committed 50%. Kept month, ms (built new in brackets):

| page | A1 | A2 | A3 | B1 | B2 | B3 |
|---|---|---|---|---|---|---|
| Land (the segment bar) | 11.5 (55.7) | 11.6 (57.9) | 11.0 (56.7) | 10.7 (56.7) | 11.5 (56.0) | 11.4 (57.1) |
| Services | 10.6 (54.0) | 10.4 (54.9) | 11.4 (54.0) | 11.1 (54.6) | 11.6 (53.2) | 11.3 (54.9) |
| Government | 14.2 (52.3) | 13.8 (50.7) | 14.2 (55.4) | 13.9 (51.6) | 15.2 (53.3) | 14.9 (53.4) |
| Policy hub | 7.8 (35.3) | 7.7 (39.6) | 7.5 (36.6) | 7.3 (37.2) | 7.9 (37.9) | 7.7 (36.9) |
| Sectors list | 22.2 (53.5) | 21.4 (53.0) | 21.7 (52.2) | 21.8 (53.9) | 22.6 (55.5) | 23.0 (54.1) |
| Construction (the gauge) | 1.7 (5.4) | 1.6 (5.2) | 1.7 (5.4) | 1.7 (5.4) | 1.6 (5.4) | 1.7 (5.3) |
| Retail's month (the picture's words) | 31.1 (137.2) | 31.5 (137.9) | 34.1 (146.2) | 31.8 (135.7) | 31.6 (135.2) | 31.5 (134.7) |

The two trees overlap on every page. The branch's figures lie within main's spread or within 1 ms of it (Government 15.2 against
13.8-14.2, a single run). The added work is one bounds-type set per picture Text per draw (an unchanged set fires nothing) and one
binding per label in its life. The laptop gives no hard verdict; that is the box's, KeptTimingCheck alone in a scratch clone.

**The hard verdict (the box, `batch-check.sh --timing KeptTimingCheck` alone and hard).** The runs used scratch clones on the gate
box under ~/cbs/scratch, with a gate's JVM options (Monocle, software Prism). Each run logged every java outside its own session,
and none showed one, except B1's single sample at its end. The nightly took the box between B1 and the rest, so B2, A2 and B3 ran
after it left, one at a time, each started after a quiet minute. Every run exits 0, with all 34 lines OK against their dials.
The columns are:
- B1: 217a64c5e (06:24 box time).
- B2 and B3: 1c9b43021, the final commit with REV-KLB1's nit (07:07 and 07:14).
- A2: main df3cb0b41 between them (07:11).

Kept month, ms (median of 9; the fund's Portfolio of 5):

| page | dial | B1 | B2 | A2 (main) | B3 |
|---|---|---|---|---|---|
| month | 12.0 | 3.3 | 3.3 | 3.7 | 3.8 |
| chrome's month | 4.0 | 1.0 | 1.2 | 0.9 | 0.9 |
| whole kept chrome's month | 8.0 | 2.3 | 2.2 | 2.4 | 1.9 |
| City History month | 13.0 | 3.6 | 3.7 | 3.5 | 3.5 |
| Infrastructure | 9.0 | 0.9 | 0.8 | 0.8 | 1.0 |
| Services | 13.0 | 1.6 | 1.7 | 1.8 | 1.7 |
| the land office | 5.0 | 2.4 | 2.1 | 2.1 | 2.2 |
| the Build Overview | 12.0 | 3.2 | 5.2 | 4.8 | 3.5 |
| Build, Healthcare, orders dialled up, a card and its details open | 12.0 | 2.8 | 3.0 | 3.1 | 3.1 |
| Build, Industry, every family open | 40.0 | 6.7 | 7.3 | 6.8 | 7.1 |
| Build, Industry, wide | 40.0 | 9.5 | 9.3 | 10.0 | 9.5 |
| the construction page | 4.0 | 0.9 | 1.2 | 1.3 | 1.1 |
| the Sectors list | 18.0 | 3.8 | 3.8 | 3.8 | 4.1 |
| Retail's Operations page | 15.0 | 6.8 | 7.0 | 6.9 | 6.8 |
| Industry's Income page as a statement | 15.0 | 3.6 | 3.7 | 3.8 | 3.8 |
| Wood Products' Operations page | 15.0 | 3.6 | 3.0 | 3.2 | 2.9 |
| Real Estate's Operations page | 15.0 | 6.6 | 7.6 | 7.4 | 7.0 |
| the Bank's Its books page as a statement | 12.0 | 1.6 | 1.7 | 1.7 | 1.9 |
| the Bank's Lending page in the panel | 12.0 | 2.3 | 2.3 | 2.5 | 2.6 |
| The position, Overview | 18.0 | 6.1 | 5.2 | 5.2 | 6.0 |
| Borrow at home, asking for a sixth of the cash | 18.0 | 5.5 | 5.3 | 5.1 | 5.2 |
| the fund's Portfolio | 92.0 | 17.5 | 17.7 | 17.0 | 17.3 |
| the Government Overview | 7.0 | 2.2 | 2.2 | 2.3 | 2.2 |
| the Trade tab's Overview page | 10.0 | 1.8 | 1.8 | 1.8 | 1.8 |
| the Trade tab's The vault and the $ page | 10.0 | 3.3 | 4.1 | 3.2 | 3.7 |
| Trade's Overview page in the panel | 10.0 | 1.2 | 1.2 | 1.2 | 1.4 |
| Trade's The vault and the $ page in the panel | 10.0 | 3.0 | 3.1 | 2.9 | 3.0 |
| the Policy hub | 10.0 | 1.1 | 1.2 | 1.2 | 1.3 |
| Policy, Taxes' Profit page | 10.0 | 0.6 | 0.6 | 0.6 | 0.6 |
| Policy, Money's currency page | 10.0 | 0.7 | 0.7 | 0.6 | 0.6 |
| Household money | 8.0 | 4.3 | 4.3 | 4.2 | 4.3 |
| Household money with the cell 0:SINGLE_ADULT:YOUNG open | 8.0 | 3.9 | 4.0 | 4.0 | 4.0 |
| the Rankings tab | 7.0 | 1.7 | 1.6 | 1.6 | 1.6 |
| the Rankings tab with every measure open | 7.0 | 1.9 | 1.9 | 1.9 | 1.9 |

The branch lies within main's figure or close to it on every page. The widest spread is the Build Overview: 3.2, 5.2 and 3.5 on
the branch against 4.8 on main, with a dial of 12.0. That is the box's noise between runs, not the mend; the laptop's A/B above
shows the same page-for-page overlap. The scratch clones were removed after.


## 7. Pictures

None. Neither mend changes a pixel. The label mend hides an empty text line, which draws nothing. The Text mend changes a box,
not where the words stand: KeptTextCheck's pixel lines show the words the same pixels drawn either way.

## 8. Where it stands

2026-12-08 07:15: REV-KLB1 says SHIP, its nit taken (1c9b43021), and the hard timing is green on the box (section 6). The ALL dry run
(yRtSLhAk, at 217ee8fdf) is red only on main's KGF1 line (section 5). That line has its known-reds row and its queued row in the
ship file, and the rejudge exits 3. The ship file carries the gate-run line. Nothing runs, on the laptop or the box.

## For the manual

Nothing the player reads changes. A bar's emptied figure and a picture's words no longer carry a box from an earlier month.
