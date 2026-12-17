# FrameCheck.java - 1,130 lines · 25 methods · 19 constants · harnesses

`ham/citybuildersim/FrameCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The frame holds: the city's map is the window's ground, a rail button lays its page over it, and the path line, Esc,
> the number keys and the zoom do what UX2 says (ui/Frame).
> 
> WHY (UX2, 2026-11-29). Jerus, 2026-11-27: "having the map as the main focus and then just clicking stuff to go deeper
> while the map still visible in the background". The frame is the window's own layout, and every page now opens
> through it: a frame that loses the map under a page, moves a page off today's width, or leaves Esc to the menu while a
> page is up breaks every page at once, and no harness that holds one page still (UiSteadyCheck, KeptCheck) presses
> Back, Esc or a number key.
> 
> WHAT THIS HAS TO PROVE, on the playtest's young town in the real window at 1920x1080 (ui.FrameBench):
> 
>   1. THE CITY OPENS ON ITS MAP. No page over it, the map's canvas on the ground and filling it, the zoom in the
>      gutter, the map's key folded, and Esc the menu's.
> 
>   2. THE STRIP. One band of Palette.HEADER px: six figures - treasury, population, GDP, inflation, out of work, the
>      rate - each with its click and its tooltip and inside the band, then building, the rating, the inbox and Menu.
>      The rail is its buttons alone (no minimap, no Menu), nothing stands at the window's right edge, Menu opens the
>      game menu, and the building chip opens and folds the construction panel.
> 
>   3. A RAIL BUTTON OPENS ITS PAGE WIDE, at today's width: from the rail's edge to the gutter, under the strip, over
>      the dimmed map, its path line on top; a month keeps it there; the same button again puts it away.
> 
>   4. THE MAP KEEPS ITS PLACE AND ZOOM across a page opened and closed, and across a month.
> 
>   5. THE PATH LINE. Finances > The city's fund > a security's page is three crumbs (UX22: the position and the fund are one page each, so the path's third crumb is what is opened under one); the middle crumb lands on its level with
>      the scroll the page had there; Back steps up a level, and at the top closes onto the map. Sectors > The economy
>      (UX20) is two crumbs, reached by Government's door; its last crumb is no link, and Back and the Sectors crumb land on the list.
> 
>   6. ESC. A wide page with no narrow form folds onto the map; on the map Esc is the menu's; the land office's map
>      head (Expand) goes back to the office, whose hero takes the canvas, and the next page puts it back on the ground.
> 
>   7. THE KEYS. 1 to 9 and 0 press the first ten rail buttons, the same number again closes; Space runs and pauses.
> 
>   8. THE PANEL, on a fixture page given a narrow form (no page has one in UX2): it opens in the panel, PANEL_WIDTH
>      wide beside the rail with the map undimmed; Wide lays it wide, Esc folds it back; Esc steps a deeper level up,
>      and at the top closes onto the map.
> 
>   9. THE ZOOM AND THE KEY, at the gutter's foot: in and out move the view and come back, the key's door opens and
>      folds the key; the zoom goes on the game menu and in cinematic mode, and comes back after.
> 
>  10. THE STRIP AT THE LAPTOP'S WINDOW, 1536 x 864 (1920 x 1080 at Windows' 125%, Jerus's own): its parts fit the
>      window, the right block ending at its edge; and a month leaves Menu where it was,
>      so a click measured on it still lands on it (the replay's Follow measures the strip once and replays clicks).
> 
>  11. AN UNCHANGED REDRAW HOLDS THE FRAME STILL on pages that hold a fixed head over their scroller (Government,
>      Finances, a sector's list, Services): the ground and the sheet stay to half a pixel (UiSteadyCheck holds every
>      node of every page; this names the frame's own layers when they move).
> 
>  12. THE FRAME KEEPS UP (REV-UX2's three, 2026-11-29): a month on the map draws the map though its pump had stopped;
>      W held on the map and let go under a page a number key opened leaves the map still; a crumb's scroll is put on
>      its own page alone, not on a page opened in the same turn before it ran; and another city forgets the last
>      one's scrolls.
> 
>  13. A MONTH KEEPS THE WORDS IN VIEW (KAN1, restating F3/UX2): People a part down, a month that makes its page taller
>      or shorter, and one that changes its window, hold the visible anchor to half a pixel, clamped to available travel.
>      A page at its foot uses the same law; growth below its anchor does not pull the words away. The top stays the top.
>      A scroll the player makes between months stays theirs.
>      The same holds when the month's change lands a frame after its draw, the window and the foot (the second dry
>      run: a toast has the page give its corner up after that frame, the vehicles build page on the gate box).
>      A thumb pressed while the layout is still to land is not moved under the hand: the press lets the hold go, before
> ... (17 more lines in the source)

**Uses:** [FrameBench](FrameBench.md) (76), [GamePrefs](GamePrefs.md) (52), [Alerts](Alerts.md) (23), [Game](Game.md) (7), [KeptScrollReading](KeptScrollReading.md) (6), [GameFiles](GameFiles.md) (5), [AlertsCheck](AlertsCheck.md) (3), [FinancesBench](FinancesBench.md) (2), [FollowBench](FollowBench.md) (1), [LongPlaytest](LongPlaytest.md) (1), [CityCalendar](CityCalendar.md) (1), [GlobePicture](GlobePicture.md) (1)

**Used by (1):** [MapHooksCheck](MapHooksCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 107 | `FrameCheck.PX` | `1.5` | Two layout positions or sizes are the same to this (px): a layout's rounding. |
| 110 | `FrameCheck.SCROLL_PX` | `3` | The scroll a crumb brings back is the page's to this (px). |
| 113 | `FrameCheck.SCROLLED` | `240` | How far down a level's page is scrolled before it is left (px). |
| 116 | `FrameCheck.UNDER_FUND` | `"#security"` | The page below the fund in section 5's levels: a security of it, since the fund is one page (UX22). |
| 119 | `FrameCheck.LAPTOP_W` | `1536, LAPTOP_H = 864` | The laptop's window, in the toolkit's pixels: 1920 x 1080 at Windows' 125% scale. |
| 122 | `FrameCheck.STRIP_PAD` | `14` | The strip's padding at its ends (UserInterface's header: 12 px), with a pixel's rounding: how far from the window's edge its right block ends. |
| 125 | `FrameCheck.STILL_PX` | `0.5` | How far a node may move on an unchanged redraw (px): UiSteadyCheck's half a pixel. |
| 128 | `FrameCheck.IDLE_MS` | `5000` | How long the map on the ground is given to draw what it has and stop its pump (ms). |
| 131 | `FrameCheck.GROW_PX` | `60` | How much taller a month makes the page in section 13's fixture (px): a card's worth. |
| 134 | `FrameCheck.FOOT_GROW_PX` | `4 * GROW_PX` | How much taller a month makes the page at its foot in section 13 (px): more than a month of HF1's city took from People (68 px, so the page at its foot shrank under GROW_PX's 60). |
| 137 | `FrameCheck.HEAD_PX` | `30` | How much taller a month makes the path line over the page in section 13's fixture (px), so its window that much shorter: a line of a head. |
| 140 | `FrameCheck.TOAST_PLACES` | `8` | How many places down the page section 13's toast comes and goes at: the skin's own step is off by how the place falls on the pixel grid. |
| 143 | `FrameCheck.TOAST_STEP` | `2.125` | How far apart those places are (px): an eighth over a whole pixel, so they fall all over the grid. |
| 146 | `FrameCheck.TOAST_PX` | `0.1` | How far a toast may leave the place from where it was (px): the hold puts the pixel back, and the skin's own step is off by up to 0.8. |
| 149 | `FrameCheck.PAN_WAIT_MS` | `300` | How long the map is watched for a pan after W comes up (ms): a dozen of its frames. |
| 926 | `FrameCheck.ROW_MONTHS` | `6` | The months section 14 watches the row through. |
| 929 | `FrameCheck.ROW_WAIT` | `18` | The months section 14 may wait for one that changes no alert, past the first ROW_MONTHS. |
| 932 | `FrameCheck.MORE` | `List.of(Alerts.Kind.TREASURY, Alerts.Kind.POWER, Alerts.Kind.WATER, Alerts.Ki...` | Kinds that hold for as long as the fixture's city is drawn, beside LAND: enough to fold the row. |
| 1098 | `FrameCheck.HELD_MS` | `1_000, HELD_MOST_MS = 300, HELD_LIMIT_MS = 5_000` | Section 15's job: how long it waits (ms), the wait's old length under it, and the limit its never-ending one is held to (over twice the chained jobs' 1,800 ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 93 | `static int fails` |  |
| 94 | `static PrintStream out` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 91 | 1040 | **type** `public class FrameCheck` | The frame holds: the city's map is the window's ground, a rail button lays its page over it, and the path line, Esc, the number keys and the zoom do what UX2 says (ui/Frame). |
| 96 | 4 | `static void check(String label, boolean ok)` |  |
| 101 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 151 | 16 | `public static void main(String[] args) throws Exception` |  |
| 173 | 10 | `static void footFollows(FrameBench b, String what, double[] f0, FrameBench.WordBand words, double[] f1) throws Exception` | KAN1: a page at its foot holds the words in view while a month adds FOOT_GROW_PX below them. |
| 184 | 3 | `private static double footAbove(double[] f0, double under, double[] f1)` |  |
| 189 | 15 | `static void footOracleFixtures() throws Exception` | Oracle controls only: no city, month or production scroll hold. |
| 206 | 9 | `static void month(FrameBench b) throws Exception` | A month played, its report to the console kept out of the check's. |
| 217 | 5 | `static boolean within(double[] a, double[] b, double by)` | Two boxes the same to this much (px) in each of their four numbers. |
| 223 | 1 | `static boolean near(double a, double b, double by)` |  |
| 225 | 3 | `static String box(double[] b)` |  |
| 229 | 5 | `static boolean same(double[] a, double[] b)` |  |
| 236 | 83 | `static void consolePreferences(Game city) throws Exception` | The console is a way to read the city, never something the city saves (UX14). |
| 324 | 31 | `static void economyPath(FrameBench b) throws Exception` | UX20 (H-K2): Sectors' The economy on the path line. |
| 357 | 28 | `static void fittingBoundary(FrameBench b) throws Exception` | Appended native boundary law; no model month, content growth, or direct value placement. |
| 386 | 538 | `static void run() throws Exception` |  |
| 935 | 3 | `static List<String> kinds(List<String> marks)` |  |
| 939 | 145 | `static void alertRow(Game g, FrameBench b, double[] win, double railRight, double stripFoot) throws Exception` |  |
| 1090 | 6 | `static void waited(String what, FrameBench.Wait w)` | Section 15's two lines for one of Arrival's waits: the page's word as it ended, put there only by the work's last reply, and that reply's tick before the wait's end. |
| 1101 | 1 | **type** `interface Step` | A bench step whose own report is kept out of the check's. |
| 1101 | 1 | `void run() throws Exception` _(in FrameCheck.Step)_ |  |
| 1103 | 9 | `static void quietly(Step step) throws Exception` |  |
| 1113 | 1 | `static String px(double[] at)` |  |
| 1116 | 8 | `static String words(FrameBench.Press how)` | How the thumb is taken hold of, in the labels' words. |
| 1125 | 1 | `static String at(double[] at)` |  |
| 1127 | 1 | `static String run(double[] at)` |  |
| 1129 | 1 | `static String view(double[] at)` |  |

