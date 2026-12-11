# FG1 - a first goal: the next city region to pass

Jerus, 2026-12-11, from the desk chat ("Yes, send it", with TOUR1's widening):
a new player at 30 minutes cannot tell whether they are doing well. Give them
a first goal.

- The Rankings board already holds 2025 figures for 196 nations and 62 city
  regions (WorldMeasures, world-2025.json).
- The goal: "next to pass: <real city region> at N people", one step up the
  Rankings at a time, shown where a new player sees it (the builder finds the
  place, beside the advice box or the city's header). When it is passed, the
  next one shows.
- **Not** "beat the real growth of the place you founded": the game holds no
  growth history for a founded spot. That would be a data project, not this
  row.
- Checks: a harness with a fixture city between two regions. It shows the
  next region by name and figure, moves on when the city passes it, shows
  nothing wrong past the top, and reads its figures through WorldMeasures'
  getters, never a copy.
- Fits at 1536x864 and 1920x1080. Pictures on the laptop. A review only if it
  is UI-wide. Versioned, no 80. After TOUR1, which owns the advice box's
  wording.
