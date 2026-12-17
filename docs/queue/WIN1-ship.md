<!-- readiness: provisional -->
## changelog
### {next} — WIN1, the game window's minimum size, 1280x720 — 2026-12-16, ready, see docs/queue/WIN1-notes.md
The game's window now shrinks no smaller than 1280 x 720 (a 1080p screen at
150%), or the screen's own size where the screen is smaller; it was 960 x 540
(Jerus, 2026-12-16: "Yes, 1280×720"). The checks test that size instead: every
bench window below it is held at it, so FirstHourCheck's, LaunchNoteCheck's,
PolicyPagesCheck's, MoneyPagesCheck's, ConsoleBench's, KeptCheck's and
PanelPagesCheck's small windows move to 1280 x 720 or above, and the tour's
scroll-in fixture moves onto a screen smaller than the least. Found in passing:
the docked household statement overlaps its own heading at 1280 x 720, on main
too. Display only: the month, the saves and LongPlaytest's trace are unchanged.
## cost
model: untouched. The diff is ui/LeastWindow.java (two constants), ui/ConsoleBench.java and ui/FirstHourBench.java (benches), harnesses and docs; the model never imports ui/, so nothing a month runs changed.
## pending
## queued
## known-reds
