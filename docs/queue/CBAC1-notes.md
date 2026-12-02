# CBAC1 notes (with ASH2-N): the central bank's paper at amortised cost; the rule's own neutral rate

Builder: Claude (Opus), headless, batch/CBAC1 cut from origin/main 2323f9252 (0.9.256). Briefs: `docs/queue/BPM1-notes.md` (call 4,
section 2) and `docs/queue/ASH2-N.md`.

## Where it stands (16:20 12-02, laptop going offline until 21:30)

WIP commit, NOT COMPILED YET. The CBAC1 model is written; nothing run.

- `Debt`: the central bank's own discount renamed `centralBankCostDiscount` (old saves read nothing: carried at face, the figure
  they carried it at; no conversion), signed in `setDiscount`, `reopenForCentralBank`, `addOnForCentralBank`; `bankStep()` generalised
  to `holderStep(own, face)`; `centralBankAccrete()` steps it by the interest method (the straight-line line dropped from `accrete()`).
- `DebtManager`: `accretedForCentralBank` (struck beside the bank's in `processAllDebts()`), `centralBankUnearnedDiscount()`,
  `centralBankMarkGain()` against carrying.
- `CentralBank`: `paperDiscount` (signed, saved as the last slot), `buyPaper` books nothing, `sellPaper(price, face, own)` and
  `paperBoughtBack(price, face, own)` against carrying (2-arg overloads pro rata), `takeAccretion(step)` into `paperAccreted`
  (in `monthProfit()`), `Line.PAPER_ACCRETED` and `Sheet.PAPER_PREMIUM` appended, `totalAssets()` at carrying, redenominate.
- `Game`: the open-market operation and the households'/firms'/world's purchases through `Debt.sell()` at cost; the sale passes the
  central bank's own; `callLine` passes its own; `centralBank.takeAccretion(...)` after `bank.takeDiscount(...)`.
- `CentralBankStatements`: the accretion line and the premium line; `ui/CentralBankScreen` words (bookCard, sheetRatios) only.
- `HoldersCheck` 593 and `ScaleCheck` 2076: the renamed key.

## Next steps

1. Compile; reproduce on main first (a fixture: HoldersCheck.reopeningFixture, rates down PREMIUM_RISE, the dial up: the month's
   paperGains = -premium on main), then the new harness `CentralBankCostCheck` (sections planned: the purchase, the interest method,
   maturity at par, a sale, a discount and a call, the other purchase paths, money/audit, save and old save, the held pair, statements).
2. Restate the checks that assert the old mark (run CentralBankCheck last, ~70 min).
3. ASH2-N: the neutral real rate as a bounded, slow estimate (design not started; replays need the box on the orchestrator's go).
