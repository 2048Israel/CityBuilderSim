# KSV1 — Services' kept fixtures: native event identity and the real page hold

Found while finishing UX23. Harness and bench repair only; no model or save
change. Keep the existing common-part identity and 1.5 px scroll laws.

UX23's native month-7147 scratch checkpoint, history, map and preferences was
replayed through the existing Services tests on both main d76c762e4 and branch
831d1d18e. Both reproduce Health / General care 25/26 common parts and Power's
month-7219 scroll 6.0 to 4.2 px, with zero renderer faults. All 112 diagnostic
state lines match after removing node addresses. See
[the control report](UX23/services-controls.txt); the snapshot stays in scratch.

`ui/KeptBench.servicesParts` gives the outbreak news and subsequent running
row the same generic `Row: (after the top)` key. Native outbreak 7161 moves
from its news scope to its running scope at 7162; the running node then stays
the same while severity changes. Identify logical event and display phase,
without putting changing numeric captions in the key or exempting all rows.
Cause that transition and prove a rebuilt stable running row still goes red.

`KeptBench.services` draws directly through `Kept.draw`, bypassing the normal
page's `Places` hold; no hold is pending in the failing Power path. Route the
bench through the real page draw, preserving form/folds and the physical-pixel
scroll assertion. Record content layout/local bounds, viewport, vvalue and
scene anchor; an effect-bounds hypothesis was disproved in this case. Cause
growth and prove bypassing the hold makes the strict scroll guard red.

Expected files: `ui/KeptBench.java`, `KeptCheck.java`; a read-only semantic
tag on Services' event row only if necessary. No page redesign or budget rise.
Run KeptCheck and retire both KSV1 known-red rows when repaired.

End only process trees you started, by their own process ids (capture the PID when you start it), never by image name, a name filter or pkill -f. Other sessions and a tray program called MemWatch run on this PC and must survive.
