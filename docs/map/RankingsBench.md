# RankingsBench.java - 241 lines · 34 methods · 0 constants · interface

`ham/citybuildersim/ui/RankingsBench.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The Rankings tab in the game's own window, for RankingsCheck's panel section: the tab opened by the screen's own door, the card and the
> tiles as the screen's pure methods say them, a tile, a chip or a line pressed as a player's hand presses it, and what does not fit on the
> page in the width it has.
> 
> <p>WHY. A card that says the wrong place, or a tile that does not pick its measure, throws nothing and fits as well as the right one, and
> KeptBench, which compares a page with itself, sees neither. The measure of a page is MoneyBench's (its faults(), which this bench holds
> and does not change) and the window is its FrameBench's, as PolicyBench's are; what is the model's is left to the check, which calls
> the model itself.

**Uses:** [FollowBench](FollowBench.md) (15), [FrameBench](FrameBench.md) (7), [RankingsScreen](RankingsScreen.md) (7), [PagePictures](PagePictures.md) (5), [MoneyBench](MoneyBench.md) (2), [Game](Game.md) (1), [Rankings](Rankings.md) (1), [Settings](Settings.md) (1), [WorldMeasures](WorldMeasures.md) (1), [Palette](Palette.md) (1)

**Used by (1):** [RankingsCheck](RankingsCheck.md)

## Sections

| line | section |
|---:|---|
| 41 | · where the window stands |
| 69 | · doors |
| 121 | · what the screen says |
| 161 | · hands |

## Fields (state)

| line | field | says |
|---:|---|---|
| 33 | `public final MoneyBench money` | The Bank's bench, held for its measure of a page (faults(), words()): its window is this bench's. |
| 34 | `public final FrameBench frame` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 23 | 219 | **type** `public final class RankingsBench` | The Rankings tab in the game's own window, for RankingsCheck's panel section: the tab opened by the screen's own door, the card and the tiles as the screen's pure methods say them, a tile, a chip or a line pressed as ... |
| 26 | 2 | **type** `public record CardView(String key, String name, int rank, int of, String figure, String aboveId, String abo...` | What the card says, as RankingsScreen.CardSays has it, copied out of the package: rank 0 where the board holds no place for the city. |
| 30 | 1 | **type** `public record TileView(String key, String name, int rank, int of, String why)` | What a pinned measure's tile says: its place of the count, 0 and the reason in `why` where the board holds none. |
| 36 | 4 | `public RankingsBench(Game g) throws Exception` |  |

### where the window stands (lines 41-68)

| line | len | member | says |
|---:|---:|---|---|
| 44 | 3 | `public boolean shown() throws Exception` | Whether the Rankings tab is the page on show. |
| 49 | 1 | `public String mode() throws Exception` | How the sheet is laid now: "panel", "wide", "ground" or "menu". |
| 52 | 1 | `public String measure() throws Exception` | The measure on the card, by its key. |
| 55 | 1 | `public String board() throws Exception` | The board the city is ranked on, by its name (Rankings.Board). |
| 58 | 1 | `public boolean settingsOpen() throws Exception` | Whether the settings are open under the line on top. |
| 61 | 1 | `public boolean browsing() throws Exception` | Whether Browse has the rest of the measures open. |
| 64 | 1 | `public static String nameOf(String name)` | A measure's name as a tile writes it. |
| 67 | 1 | `public static List<String> pinnedAtFirst()` | The measures the tab opens with pinned, in order. |

### doors (lines 69-120)

| line | len | member | says |
|---:|---:|---|---|
| 72 | 6 | `public void open() throws Exception` | The tab opened by the screen's own hand, as its rail button does (a press on the rail while it is open would close it). |
| 80 | 13 | `public void fresh() throws Exception` | The tab as a new city opens it: every choice back at the opening's. |
| 95 | 6 | `public void openOn(String placeId) throws Exception` | The nation's card on the map as the door in: the tab on that place's drawer. |
| 103 | 6 | `public void compare() throws Exception` | Compare on the main menu as the screen's own hand takes it: the saved cities' list, on the Your cities filter. |
| 111 | 1 | `public String filter() throws Exception` | The filter the wide list is on, by its name (RankingsScreen.Filter). |
| 114 | 3 | `public String gapIn(String key, double gap) throws Exception` | A gap as the screen writes it for a measure: money as money, a percent in points, any other figure with its unit. |
| 119 | 1 | `public String drawer() throws Exception` | The place whose drawer is open, or null. |

### what the screen says (lines 121-160)

| line | len | member | says |
|---:|---:|---|---|
| 124 | 7 | `public CardView card() throws Exception` | The card for the measure shown, as the screen's pure method has it. |
| 133 | 7 | `public List<TileView> tiles() throws Exception` | The tiles of the pinned measures, in the order they are pinned, as the screen's pure method has them. |
| 142 | 1 | `public List<String> words() throws Exception` | Every word on the page, in order. |
| 145 | 1 | `public List<String> faults() throws Exception` | What is wrong with the page in the width it has: what stands past its side, words cut short, words over words (MoneyBench's own measure). |
| 148 | 1 | `public List<String> faultsNarrowed() throws Exception` | ...the same with the page's first long words held to a letter's width: what the fault finder must see. |
| 151 | 1 | `public Object tileNode(String name) throws Exception` | The tiles on the page, by the measure each is for: the tile's own node, to see it kept. |
| 154 | 6 | `public boolean tileLit(String name) throws Exception` | The tile's look is the one a pressed tile wears: its edge in the accent. |

### hands (lines 161-241)

| line | len | member | says |
|---:|---:|---|---|
| 164 | 10 | `public boolean pressTile(String name) throws Exception` | A tile pressed: the whole tile is the door, so the press goes to the clickable box that holds the measure's name. |
| 175 | 8 | `private Node tileAt(String name)` |  |
| 185 | 10 | `public boolean pressChip(String words) throws Exception` | A chip pressed as its button is, by its words (the switch's two boards); false with none. |
| 197 | 9 | `public List<String> chips() throws Exception` | The chips on show, by their words. |
| 208 | 1 | `public boolean press(String starts) throws Exception` | The nearest clickable node at or above the words, pressed: Change, Browse, See the whole list. |
| 211 | 9 | `public boolean has(String starts) throws Exception` | A line of the page that is a door, by the first words of its label, found on the page: whether one is there. |
| 222 | 1 | `public void month() throws Exception` | A month played and the page drawn again, as the clock does. |
| 225 | 1 | `public void size(double width, double height) throws Exception` | The window made this size. |
| 228 | 1 | `public boolean hasNations() throws Exception` | Whether the game has nations of its own world, for the switch's second board. |
| 231 | 1 | `public void fold() throws Exception` | Esc: the wide sheet folds to the panel. |
| 233 | 7 | `private static List<String> labelsOf(Node under)` |  |

