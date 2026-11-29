# BKH1 — the bank's stance holds across its minimum

Queued from ASH2's second dry run, 2026-11-29 (the orchestrator's call). This is main's;
ASH2 builds none of it. The evidence and the probe are in
[ASH2's notes](ASH2-notes.md).

**The finding.** `Bank.payoutStance()` is struck fresh each month from that month's
equity, `UNDER_MINIMUM` when equity is under `minimumEquity()` and `REBUILDING` when it
is between that and `targetEquity()`. Nothing holds it there. In KeptCheck's city
(Danzik, `LongPlaytest.probeTodayCity`, played under ASH2's rule), the stance swings
from one month to the next, with the city's capital offer
(`Game.isPreferredOfferPending()`) coming and going alongside:

| month | stance | offer |
|---|---|---|
| m2255 | UNDER_MINIMUM | pending |
| m2256 | REBUILDING | none |
| m2259 | UNDER_MINIMUM | pending |
| m2260 | REBUILDING | none |

`BankScreen.actionCards()` draws "It is under the minimum" and the offer at the head of
every bank page, central or commercial, about 615 px between them. A player therefore
sees two cards arrive and leave month by month. The central bank's Income statement page
goes from 1096 px to 469 px and back. KeptCheck section 106 met it twice (ASH2's dry runs
1 and 2).

**The reality.** A bank's capital status is not a reading that flips with each month's
equity. Supervisors judge capital at the quarterly report and act through a plan the
bank carries out. Under the US prompt corrective action law (12 U.S.C. 1831o), an
undercapitalized bank files a capital restoration plan and works to it. Under Basel's
capital conservation buffer, the limits on paying out scale with how deep into the
buffer the bank stands, rather than switching on and off at one line.

**What it has to prove.**

1. Equity that straddles the minimum, a fixture whose equity crosses under and over it in
   alternate months, gives one change of stance and holds it. The rule held is to be
   chosen and stated: a margin over the minimum, or months over it. The old rule, run
   through the same fixture, flickers, so the proof can fail.
2. A bank that is truly restored leaves UNDER_MINIMUM. One that falls truly under it
   enters at once; the hold never delays a real fall.
3. The city's capital offer follows the held stance, so the cards stand still.
4. The save carries whatever the hold needs. An old save starts it from that month's
   equity.
5. KeptCheck section 106 passes, and its pages no longer cross their window's edge from
   the cards in Danzik's months.
