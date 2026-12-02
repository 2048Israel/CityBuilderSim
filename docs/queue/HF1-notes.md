# HF1 — the families keep their own: a lost job, an eviction, the newcomers — notes

Built by a Claude session (Opus 5.5, headless, started by the orchestrator 2026-12-02 11:05) on `batch/HF1`, cut from
origin/main 4900d053f (0.9.254). Three rows, one cause in the families: **HF1** (docs/queue/HF1.md, from ASH4's
finding 16), **DRC1** (docs/queue/HO1-notes.md, "The merge of bundle C", 3) and **ORB1** (docs/queue/HO1-notes.md,
"The first dry run's 13 reds"; docs/queue/OX2-notes.md). ★ = a design call of mine.

## The design (decided at the start)

### HF1: the out of work stay where they live ★1
- Until now `FamilyModel.rebuild` took every out-of-work adult out of the families before the builder ran (2026-09-11),
  each a one-adult household looking for a door, with the city's share of the children (2026-09-15). So a layoff split
  households in the month the job went.
- Now the **housed** out of work (on EI and past it, `Unemployment.getHoused()`) are built into the families with
  everybody else. After the build, those who live **alone** (the city's share of the families' adults heading a household
  with no other adult: single adults and single parents) are taken out of those cells, household by household, their
  children with them: they are the out of work's own households (the `UnemployedHousehold` cells), keep the door they
  had, live on their EI and savings, and are evicted when broke, as before. The rest stay at their family's table.
- The record (`formed`) is struck before that split, so next month the same households are kept and only a change in
  who is out of work moves anybody: a lost job moves no household; a job found brings nobody "back".
- The unhoused out of work (evicted, stayed) and the students stay outside before the builder, at the city's rate, as
  they were (not this batch's).
- Money: an out-of-work adult at a family's table is not an earner at its tier. The tier's payroll is still split over
  its households by grown-ups (`HouseholdBalance.splitIncome`), and the out of work are spread over the families alike,
  so each family's share of its tier's payroll is its earners' wages; **the EI of those at the table is put on the
  tier rows** by the families' adults (`HouseholdAccounts.setOutsideMoney`), the alone's on the out-of-work row as before.
