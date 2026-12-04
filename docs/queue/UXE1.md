# UXE1 - no word at or past a drawn edge

Jerus, 2026-12-03, on UX27's console: "loving it, just some words are right on the edge, and
sometimes outside, which is unprofessional". UX27 mended its console. UX22's pictures (2026-12-04)
found two more cases outside its own pages, and did not mend them:

- `ui.TimeChart`'s flag labels are cut at the chart's right edge: the fund's WHAT IT IS WORTH reads
  "Bough...", and Bank History's ITS RATES reads "Bought $3.22B...". The chart is shared (UX23-C), so
  every chart with a flag near its right edge does the same.
- The toast "The bank failed, and the city took it over" is drawn over the bottom console's figures.

What must hold:

- A flag label near an edge is placed inside the plot, mirrored or wrapped, and never cut.
- A toast never covers the console. It sits above it or beside it.
- A check asserts both: every label's bounds lie inside its chart's, and the toast's bounds miss the
  console's. Each assertion is shown red by mutation.
- Interface only, with no model change. `KeptCheck` holds, and no `KeptTimingCheck` budget is raised.
- Pictures before and after, by `ui.PagePictures`, go in the notes. It is for the trailer, so it goes
  first on the box with the UI line.
- Grep the whole interface for other text cut at an edge. Mend what is shared, and name the rest in
  the notes.
