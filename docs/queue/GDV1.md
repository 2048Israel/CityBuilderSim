# GDV1 - why the city's monthly GDP swings so much (a study)

Jerus's own row (2026-12-18, about 10:05, desk chat: "Yes, in the queue but
non urgent"). It takes no place among the 12 and sits at the bottom, behind
every row already queued.

## Where it came from

The first itch.io comment (remullian, 2026-12-18), on the build he played,
probably 0.9.280: "maybe the balancing between currencies, and demands and
such as it seems to be too volatile". Jerus: "its the investment portion of
gdp lol, in pretty sure thats what he meant".

## What the desk measured

From the 80-run ensemble CSVs on WD1's tree (2026-12-12,
`cl-WD1/target/ensemble/WD1`): the monthly standard deviation of log
changes, median over seeds, much the same under all five policies.

| series | years 1-3 | years 4-10 | years 11-50 |
|---|---|---|---|
| gdp_month | 150% | 46% | 28% |
| wanted (demand) | 9.9% | 2.4% | 2.7% |
| pop | 12% | 1.5% | 0.6% |

- **The exchange rate (fx)** is flat for ten years, then moves 4.0% a month. G10 floating currencies run 2.4% to 3.6%.
- **The price index** moves 0.6% to 0.9% a month.
- **Real economies:** no real economy's monthly GDP moves like this. Statistics Canada's monthly GDP moves a fraction of a percent.

## What the desk read in the code

NationalAccounts books construction as the work put in place each month
(`investmentConstruction = constructionWorkDone`), as real accounts do. The
swing more likely comes from `investmentInventories` (the change in stocks),
which is large next to a small city's monthly output. This is a guess: the
ensemble has no column for GDP by part. GDP1 (2026-11-12, "most probably
its timing, so just make it so its recorded in inventory no? that same
month") already moved unsold imports into the month's inventory. Read its
notes first (`docs/queue/GDP1.md`, `GDP1-notes.md`).

## The study (`docs/studies/`, check reality first)

1. Measure each GDP part's monthly swing on main, in played cities in their
   founding years and grown: consumption; investment split into
   construction, inventories and valuables; government; net exports.
2. Compare each with real monthly or quarterly national accounts, the way
   `research-notes.md` does for exchange rates. Cite the sources.
3. Name what drives the 28%. Propose the fix the way real statistical
   agencies handle it: what they book and when, and what they publish
   (monthly, quarterly, annualised, smoothed). Also say whether the
   founding years' swings in demand and population read as broken to a
   player, against a real new town.
4. Write a report and a proposed row. Nothing is built until Jerus decides.

## The batch

A study only: probes on scratch, no change to the model, the screens or the
saves. The ensemble's existing CSVs may be read. A new ensemble column
belongs to the build that follows, not to this study. Not this batch's:
building the fix, the manual, Steam. Queue no rows.
