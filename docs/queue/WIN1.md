# WIN1: the game window's minimum size, 1280x720

Jerus, 2026-12-16 19:05, desk chat. He was shown that no real screen is smaller
than about 1280x720 logical pixels: a 1080p laptop at 150% scaling is
1280x720, the Steam Deck 1280x800, old laptops 1366x768. Asked "make 1280×720
the minimum, and checks test that size instead", he answered:
"Yes, 1280×720". This is his own row, so the queue cut does not apply.

## What

- The window shrinks no smaller than 1280x720. On a screen smaller than that,
  the minimum is the screen's size. That second rule stays, so a small or
  high-scaling screen still fits. TOUR2 (0.9.338) set the current 960x540
  minimum: `ui/LeastWindow.java` (`WIDE`, `HIGH`), and TOUR2's notes say where
  else it reaches.
- Checks that test the 960x540 window move to 1280x720. About 19 `*Check` and
  `*Bench` files name 960, among them FirstHourCheck (around line 1482),
  LaunchNoteCheck (around 469) and PolicyPagesCheck (around 2763). Not every
  960 is the window: DrawnEdgeCheck's 1536x960 is a 16:10 window and stays.
  Read each before changing it. A check pinned to the old size is restated to
  the new one; a fit check is never loosened.
- Comments and briefs that say 960x540 is the stage minimum say 1280x720.
  That includes GLB1-B's fit line in `docs/queue/GLB1.md`.

## Order and checks

Display only: no model, save or trace change, so no 80. Start it before
GLB1-B, which then proves founding at 1280x720. The pick
(`batch-check.sh --pick`), plus every harness whose 960 was changed, named.
No stranger's review is needed unless the diff reaches beyond the minimum and
the checks. Pictures are not needed.

Not this batch's: any screen's layout at 1280x720 (a screen that does not fit
is a finding for its own row), the manual, Steam uploads, the store page.
Queue no rows (contract 1).
