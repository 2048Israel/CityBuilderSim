# HHS1 - a household's books in a side screen

Jerus, 2026-12-13, desk chat, of People > Household money, shown the picture,
his answer "Yes do it". His words: "when you click on one, that happens, what
if that is a sidebar instead? ... a big sidebar such that all the info is in
one frame without having to scroll". A launch row among the 12, given a lane
at once (Claude).

Picture, outside the repository (a picture on main refuses the kept dry
runs): `C:\Users\Jerus\cbs\studies\2026-12-13\household-side-screen.png`, at
his window size, 1536 x 958.

His rule for every screen drawn for him: "Basically let the batch builder go
off of yours but obviously do whats correct". The picture is the starting
point, not law. Where the game says otherwise, check the source, do what is
correct, and list each change in the ship file. What he asked for himself
stays: a household's books beside the list, in one frame.

## What changes

- A cell of Household money opens its books docked beside the panel
  (`PageDock`, as Who pays does), wide: about 756 px there, from the panel to
  the Needs column.
- The list stays where it was scrolled, with the open cell outlined.
  - Another cell swaps the books.
  - Clicking the same cell again, or the x, closes them.
- Every kind of cell that opens today opens here too: families, the retired,
  outside the families, and a tier's head.
- Everything fits in one frame, with no scrolling, at 1536 x 958. At 1536 x
  864 too if it fits; otherwise the dock scrolls there.
- The layout, as in the picture: four figures on top, then the flow, then
  three columns.
- Every line that shows today is kept somewhere: shares, dividends, money
  abroad, the student loan lines, the statement half, the notes. The
  picture's family had none of the first three.
- The flow's labels must not cover each other. Today "Take-home" lies under
  "Fuel, fares and fees".
- The wide sheet keeps working as it is, or uses the same block.

## A wording to check

`PeopleScreen.basketBlock` prints `Household.want()` as "A full basket would
be". But `want` is what the household would like to spend: subsistence, plus
shares of income and wealth. `subsistence()` is the basket.

Also, "planned to spend $258" stands beside $81 of shopping in the flow, with
nothing between them. The picture says "Wanted to spend" and "Spent at the
shops".

The mend:
- Show the true source of each figure.
- Show what happened to the difference, if the model knows it.

## What must hold

- Display only: no rule, figure, saved field or save format changes.
- Screens draw through `Kept`. Model figures come through public getters,
  never recomputed in the screen.
- Off TXS1's files (ui/PolicyScreen, ui/Pieces' staged tray) and KAN1's
  (ui/Kept, ui/BottomConsole, KeptScrollReading, FrameBench). Merge
  origin/main when either ships.
- A new box on a screen can break the benches that take the page's first
  TextField (the memory first-textfield-benches).
- UI-wide: a stranger's review at each "mends at". Before and after pictures
  of People > Household money with a cell open, at 1536 x 958 and 1536 x 864,
  taken on the same main.
