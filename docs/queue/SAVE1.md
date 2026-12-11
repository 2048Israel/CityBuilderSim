# SAVE1 - save conversion: from the launch build on, saves never break

Jerus, 2026-12-11, from the desk chat: "yes, at luanch saves must no longer
break, that means implementing save conversion". This is the "he says when" of
`docs/contract.md` section 1 ("Old saves need not load until the game is
published"). The game is published at the late-January 2027 Early Access
launch. It must ship before the launch build; it sits with CAP1 against the
dates.

## 1. The contract (this batch rewrites section 1's rule)

- Until the launch build, nothing changes: a format bump raises
  `GameVersion.OLDEST_LOADABLE_FORMAT`, as today.
- From the launch build on, `OLDEST_LOADABLE_FORMAT` never rises again. A
  change that would read an old save wrongly bumps `SAVE_FORMAT` and ships its
  converter in the same batch.
- The beta branch (daily builds, opt-in) may carry a format the default branch
  has not seen yet, but every format that reaches a public build gets its
  converter, so a beta save also loads later.

## 2. The converter

- A chain, one step per format, n to n+1, run at load, oldest first, until the
  save is current. Every step is plain code with its own test.
- The original file is kept before the first save that overwrites it (for
  example `slot.bak`), so a bad conversion costs nothing.
- A converted save says so in the log (`println`): from-format, to-format, and
  the steps run.
- **The floor at launch:** the launch build's floor is the format of the last
  free-demo build players have before launch, not the launch build's own. The
  launch note promises "your saves carry over to the full game if you buy it":
  a demo player who buys keeps their city, and the capped demo's saves (CAP1)
  load in every paid build after.

## 3. The harness

- It keeps real saves as fixtures: for each released default-branch format, at
  least one young city and one grown one, small enough to keep in the
  repository.
- It loads each in the newest build, runs it some months, and asserts it loads
  and its key figures come through: population, money, debts, the date.
- The ship step of each default-branch release adds that build's saves, so the
  set only grows (`ship.sh`, `ship-selftest.sh`; memory ship-selftest-copies-tools).
- A format bump without its converter is red.
- Cost proportional to content (`docs/contract.md` 1): the harness's time grows
  with the number of formats, so keep it proportional, for example full runs
  for the newest formats and load-only for the old ones.

## Pre-launch

No conversion is owed among the December-January demo builds; the launch note
tells players so (LN2). The floor in section 2 is the only pre-launch format
that must carry. WD1 (in flight) bumps `SAVE_FORMAT` to 69 before the launch:
that is a pre-launch bump under today's rule.

## Checks

A stranger's review at "mends at" (saves). Versioned. No 80 unless the month
moves. Saves on scratch only, never slots 1-9 or Jerus's saves folder; the
fixtures are made on scratch. Not this batch's: what goes live on Steam
(Jerus's clicks).
