# UX2 - the frame, before and after

Batch UX2, 2026-11-29 (the notes: `docs/queue/UX2-notes.md`). Three pages of the default playtest city at
month 2,406, 1920x1080, drawn by `ui.PagePictures playtest 2400 1` on main (7b41beaba) and on the branch,
saved as JPEG at quality 85. The full sets, 123 pages each of the playtest city and of a copy of slot 1
at month 115, are on the PC's scratch: `%TEMP%\cbs-UX2-scratch\pics\` (`main-playtest`, `branch-playtest`,
`main-slot`, `branch-slot`).

| | main | UX2 |
|---|---|---|
| The city as it opens: Build on main; its map, the ground, under UX2 (redrawn after the review's mends, see below) | ![](000-city--main.jpg) | ![](000-city--ux2.jpg) |
| A page three levels down, Services > Health > General care: the path line over it, Back, the crumbs, close | ![](026-services-health-general-care--main.jpg) | ![](026-services-health-general-care--ux2.jpg) |
| A wide page, Sectors: the sheet from the rail to the 44 px gutter, the page unchanged | ![](047-sectors--main.jpg) | ![](047-sectors--ux2.jpg) |

The strip is one 52 px band under UX2 (84 px on main): the figures in two rows with no sparkline, then
Needs you, Building, the rating, the inbox and Menu. The rail has lost the minimap and Menu.
No page opens in the 560 px panel yet: each page's narrow form is UX9-UX13's, so every page opens wide;
FrameCheck 8 shows the panel on a fixture page.

**The city's UX2 picture, redrawn (2026-11-29, after REV-UX2's mends).** The first one showed the
ground as bare grid with one tile of land. The picture tool had drawn it 400 ms after the load, before the
map had painted its tiles (`docs/queue/UX2-notes.md`, section 8). It is redrawn at a7f1d398e, once the
map's work was done. That is after the merge of ASH3 (0.9.224), so the playtest grows a different city
by month 2,406 (147,600 people; the main picture's, at 7b41beaba, has 276,853).
