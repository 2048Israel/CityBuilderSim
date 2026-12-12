# BNK1: the young towns' banks

Jerus, 2026-12-12 18:2x, desk chat, asked "Do you want the save fixes and the bank fixes added before launch? The list is closed, so I need your yes.": "And yes move them from parked to list". Neither was a parked row: both come from the desk studies of 2026-12-12.
This one is DS-BANK: the report is
`C:/Users/Jerus/cbs/studies/2026-12-12/DS-BANK.md`, the trial's diffs in
`.claude/worktrees/desk-studies/.studies/DS-BANK/` (`underwrite-Game.patch`,
`probe-stale200-model-Exchange.patch`, `probes/`).

## What

On 0.9.321, 15 of 16 new towns lost their bank 26 times by 1939. Two causes,
two mends:

- The bank lends several times its own capital for a sector's first Pulp Mill
  or Lime Kiln, and that plant's closing breaks it (12 failures). A
  processor's first plant: its bank loan is capped at the bank's own equity.
- `Exchange.mark` values the bank's shares at a trade up to decades old (14
  failures). The mark becomes min(cityMark(c), fair[c]), so an old trade no
  longer prices them.

Both together, the same 16 towns to month 480: failures 26 to 8, towns hit 15
to 5, median people 6,993 to 6,780. The report's "Did real towns do this?"
section is the reality check; read it before restating any harness.

## Order

It starts from SCH1's tree, since SCH1 moves the same young towns: once SCH1
has shipped, cut from that main. Step 0: run the study's 16 towns to month 480
on that main and count the bank failures; if SCH1 alone has changed how often
banks fail, mail the orchestrator before building more. It changes play: the
whole suite and one 80.
