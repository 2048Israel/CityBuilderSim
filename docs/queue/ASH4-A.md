# ASH4-A — one issue takes at most a quarter of a household's savings past its cushion

Jerus, 2026-11-29, answering the orchestrator's question (bus
20261129-015634-208): "Yes cap for now". The question was: should one bond
issue take at most a quarter of a household's savings past its cushion?

## The finding

ASH4 (0.9.223) mended the cushion: an owner family keeps three months of its
take-home or of its outgoings, whichever is greater, before it buys shares,
paper, bonds or money abroad. What is left is D32's appetite (Jerus,
2026-10-20): the households bid a fifth of an issue per point of spread over the
deposit rate, up to the issue, out of their spare. So one large city issue still
takes about 94% of a rentier family's balance past its cushion. On ASH4's
fixture town, the owners held 82.8% of the deposits and paid 96.1% of the
households' part. See docs/queue/ASH4-notes.md, "What is left, for Jerus (★2)"
and section 5.

Real portfolios do not put most of their liquid wealth into one 30-year issue
in a month.

## The rule

A household cell's bid for one issue is capped at a quarter of its spare, its
savings past the cushion. That spare is the one HouseholdBalance.cushion leaves.

- The cap is a dial, `static final`, with its sentence, set at 0.25.
- D32's fifth per point of spread stays as it is, under the cap.
- "For now" is his: the dial is where a later batch may restate it. Its notes
  say so.
- Check reality, and cite it in the notes, for the size: household bond
  holdings as a share of liquid wealth, and concentration limits in personal
  portfolios.

## What it has to prove

1. On ASH4's fixture town, caused on a fixture of its own: one large issue takes
   at most the cap's share of each cell's spare, where it took 94% on 0.9.223.
2. The rest of the issue falls to the bidders after the households, by the
   existing order (the firms by D33, the bank, the central bank's auction share),
   and the auction still clears or rolls as before. The money audit is exact to
   the cent.
3. A small issue under the cap reads as on main, to the bit.
4. The held figures: the households' bond orders and the auction's book are held
   (AP6, AP7), so the cap is a writer, and the holder raises on it. Compare the
   held answer with the bare reading to the bit, and show the section red with
   the invalidation removed.
5. The ensemble against the newest baseline, and its verdict in the notes; the
   trace moves.
