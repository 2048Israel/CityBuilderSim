# WRD1 - few words on every screen, before the launch

Jerus's own row, back from `docs/queue/parked-2026-12-11.md` (WRD1, parked
2026-12-13: "Ya but also that means the game it way too wordy. Which later we
will be fixing"). On 2026-12-17 14:50 (desk chat), told that the rest waited
until after the launch: "Wist wait, bo wrd befor eluanch" (wait, no: WRD
before the launch). Why: "Launch is supposed to be a clean game". It takes no
place among the 12. WRD1-A (0.9.341 and 0.9.346) did the screens a new player
sees first; this row is every other screen.

## The rules

- WRD1-A's "How" (`docs/queue/WRD1-A.md`): a label and a figure instead of a
  sentence; say a thing once; never drop a figure, a warning or a cost the
  player needs; no long text moved into hovers to dodge the cut; no sentence
  glued from halves; the standard term ("Plain words", `docs/contract.md` 1).
- "Few words" (`docs/contract.md` 1, Jerus 2026-12-17): nothing in small type
  under a button, card, toggle or slider; an explanation goes in an (i)
  tooltip or nowhere. "Cause like be honest, games dont have that".

## The size

desk-chat's count on 0.9.321, outside harnesses, benches and tools: about
22,000 distinct pieces of text and 144,000 words. Pieces of ten words or more
are 25% of the pieces and 59% of the words. Ten screens hold 55%: Policy,
Finances, Bank, Sector, Trade, Build, Services, People, Fund and Government.
About 8,000 pieces are halves of sentences the code joins. The counters are
`strings.py` and `where.py` in `C:\Users\Jerus\cbs\studies\2026-12-13`.

## The parts (the orchestrator's sizing)

Each part is its own batch on its own screens, so two can run side by side.
- **WRD1-B, the money screens:** Policy, Finances, Bank and Fund, every fold.
  Not Finances > Borrow or Build > Funding: BRW1 rebuilds those.
- **WRD1-C:** Sector, Trade, Services, People and Government.
- **WRD1-D, the rest:** Build beyond WRD1-A's list and card, the map's other
  panels, the console and every screen left. Also one pass over WRD1-A's own
  screens (the launch note, the map's panels, Build's list and card, and
  Finances, Bank and Policy as first opened) for the few-words rule. It goes
  last and picks up after the rebuilds.
- **Not WRD1's:** founding and the starting policies (GLB1-B), the land office
  (LND1-B), the construction page (CON1) and the borrowing pages (BRW1). Each
  rebuild follows the rules itself. The main screen's polish is his own row.

## Each part

- Step 0: count the words each screen shows at 1280 x 720 in a quick-start
  city, every fold opened, and put the table in the notes. The ship file gives
  the same table after the cut.
- Pictures before and after on one main (memory
  `before-after-pictures-same-main`), outside the repository, mailed to
  desk-chat when the first screen is done. Nothing waits on his answer.
- Display only: no rule, figure or save changes. LongPlaytest's default
  trace stays byte-identical. No 80.
- A check that pinned the old words is restated. A check on a figure or a
  warning is never loosened. Gate on the pick. UI-wide review.
- Translation comes after the launch, rule-based; AI never writes a
  translated line (his, 2026-12-13). The cut only makes it easier.

## When

The launch build freezes about 19 January. All three parts fit before it at
the present pace. WRD1-B goes first, WRD1-C beside it or after, and WRD1-D
after BRW1, CON1 and LND1-B ship.
