# UX19C - Finances, the Bank, the central bank and Trade, redone: the mockups

Study UX19, set C, 2026-12-02 (Jerus, 08:50 through the desk chat: "yes mockup first ... the ui can start implementing").
One of four sets (UX19A to UX19D) drawn on one frame. The implementation brief is `docs/queue/UX22.md`, written to
the starred picks; each pick has a letter, so his other choice swaps in by its letter.

Every screen here is redesigned the way UX7 redid Build and UX15 redid Borrow: groups, an icon per thing, cards, the
few figures that matter on top, the alarms where the eye goes, and new choices where they earn a place. It starts
from UX11's and UX12's panel forms (0.9.249 and 0.9.252), not from today's page narrowed, and it keeps UX12's danger
colours at the model's own lines (`ui/Danger`, `docs/queue/UX12-notes.md` 4). Borrow is UX15's and is drawn only
as its doors stand; nothing here places a building on the map (UX18).

The mockups are drawn in the game's own look over UX1's map grounds at 1920x1080. The white labels are the
mockup's, not the interface; the yellow one says which mockup it is and where its figures come from.

<!-- SCREENS -->

## Where the figures come from

Two cities, both drawn by `ui.PagePictures` on 0.9.253 (1ab71eed3) on 2026-12-02, Finances, Bank and Trade:

| city | how | month | people |
|---|---|---|---|
| the young town | a copy of slot 1 (Rotterdam) on scratch, `PagePictures <copy> 1 1 OUT finances bank trade` | 115, 1 July 1909 | 1,888 |
| the big city | the playtest's own city, `PagePictures playtest 2400 1 OUT finances bank trade` | 2,406, 1 June 2100 | 48,409 |

The playtest's city at month 2,406 is not UX1's (174,226 people) or UX15's (276,853): the batches since have moved
its path. Every figure in a mockup is one printed on today's page of the same city, unless its line says it is new;
the pictures used are in `pictures/`, named `NNN-page--young.png` or `--big.png`.

The map grounds are UX1's (`docs/studies/ux1/mockups/lib/ground-town.png`, `ground-city.png`), the town and a big
city of an earlier main: they are the ground only, and no figure is read off them.

## What is here

- `mock-NN-<screen>.html` and `.png`: the mockups.
- `lib/`: UX1's kit as UX15 copied it (`frame.css`, `frame.js`, the strip as UX2 builds it, with today's figures);
  `icons.js` read again from `ui/Icons.java` by UX1's `icons2js.py` (207 icons on 0.9.253); `set.css` and
  `set.js`, this set's pieces (the verdict, the head, the doors, the ladder, the standing orders, the docked card,
  the gauge, the list row).
- `pictures/`: today's pages used, from `ui.PagePictures`.
- To render one: Edge headless from PowerShell, `--headless=new --disable-gpu --hide-scrollbars
  --user-data-dir=<a scratch folder> --window-size=1920,1080 --screenshot=<png> file:///<html>`. Without its own
  profile Edge writes nothing; if a page has a script error Edge writes a blank page and does not exit (end it by
  its process id).

<!-- ICONS -->
