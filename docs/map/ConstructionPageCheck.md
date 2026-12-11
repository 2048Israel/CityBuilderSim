# ConstructionPageCheck.java - 1,092 lines · 37 methods · 9 constants · harnesses

`ham/citybuildersim/ConstructionPageCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The construction page holds in the window: the builders in four figures, the queue on a gauge with its two ticks, every site once in one
> list with its finish on one time line, whose a site is told by who pays for it, and Pull down (ui/ConstructionScreen, ui/ConstructionBench).
> 
> WHY (UX23, 2026-12-04). Construction was a page of two tabs that drew the same sites twice - Sites, with a tag that said "City" for a site
> the foreign crews alone were on while the Timeline drew it purple - and a Demolish tab; UX23 draws it again as one page in the panel (mockup
> 10): the builders on top, the queue its own gauge, one list with each site's finish a bar on a time line they share, and Pull down a level
> of its own. A tag that names the wrong payer, a bar drawn to the wrong month or on an axis of its own, a row in the group of the wrong
> owner, a door that lands on the old tab: none of them throws, and nothing else looks at them.
> 
> WHAT THIS HAS TO PROVE, in the playtest's young town and in the same town grown to a city of millions, in the real window:
> 
>   1. THE DOORS. The page by its own show(), by showSite(key), and by the old tab names Sites, Timeline and Demolish - each by showTab() and
>      each left in the screen's field as an old state is - lands on the list (Sites and Timeline) or on Pull down (Demolish) with the path
>      line Build > Construction (> Pull down), in the panel; the head's Pull down button opens Pull down and the crumb comes back; Wide is
>      the same page over the map.
> 
>   2. IT FITS. The page, Pull down and Pull down with a pick staged, at 1920 x 1080 and 1536 x 864: nothing past the panel's side, no label cut
>      short, no words over words (MoneyBench's measure), and the measure sees a cut label.
> 
>   3. THE FOUR FIGURES AND THE QUEUE'S GAUGE. Each figure is the getter's (the builders' month, what is owed on site and the sites and
>      buildings it is across, the queue in months, a point's premium and the foreign crews' share); the queue's figure is amber past the knee;
>      the gauge's two ticks stand at KNEE_MONTHS and the foreign crews' threshold (the second absent without foreign trade) and the now marker
>      at the queue, on a bar that runs past all three; the yard and the foreign crews' line say what the model holds.
> 
>   4. THE LIST. Every key of siteKeysOnSite() once; the city's group first in the order the plan serves them; the others after; the shells
>      last; each row's finish bar at its months (Game.sitePaceMonths()) on one axis that runs to the longest site, rounded up to a year,
>      no further than TIMELINE_MAX; the years written over the bars are that axis'.
> 
>   5. WHOSE IS A SITE (the study's CHECK 2). A site handed wholly to the foreign crews has no contract at home, so the tag, which read the
>      home contracts alone, said "City" for a business's site. BuildingsStacks.payers() names every payer, home and abroad; the tag, the
>      group and the colour all read it: a sector's site wholly abroad is its sector's, purple, in the others' group, with no arrows; the
>      city's own with the foreign crews alone is the City's, blue, at the end of the city's group, with no arrows and no rank; a site the
>      city and a landlord both pay for is theirs.
> 
>   6. PULL DOWN. The city's own kinds by count, the businesses' and landlords' bought out first, as demolishable(), isCitysToDemolish() and
>      isBuyOutable() say; the find box narrows them; a pick opens the staging card with its money and its buttons, and Discard puts the list back.
> 
>   7. KEPT. A month played keeps the list's rows as the same nodes and the page's scroll, and Pull down's find box keeps its node and what was typed.
> 
>   8. DOCKED BESIDE THE PANEL (UX23, slice 18; mockup 10). In the panel the list stays the page and Pull down docks beside it: its head "Construction ›
>      Pull down" and a ×, the pick-it-on-the-map line, the find box and the kinds; a pick puts the staging card in the dock in the list's place and Discard
>      brings the kinds back; the path line's button reads "× Pull down" while it is docked and puts it away; laid wide Pull down is the page as it was and
>      nothing docks; the map card's Pull down (pullDownOn) lands docked with the kind picked.
> 
> {@code -Dconstruction.only=1,3} runs the named sections alone.

**Uses:** [ConstructionBench](ConstructionBench.md) (47), [FollowBench](FollowBench.md) (27), [BuildingManager](BuildingManager.md) (19), [BuildingsStacks](BuildingsStacks.md) (19), [Game](Game.md) (15), [BuildersShort](BuildersShort.md) (11), [BuildingsTemplate](BuildingsTemplate.md) (10), [Sectors](Sectors.md) (7), [ConstructionControl](ConstructionControl.md) (4), [RendererBench](RendererBench.md) (3), [LongPlaytest](LongPlaytest.md) (3), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [KeptScrollReading](KeptScrollReading.md) (2), [FrameBench](FrameBench.md) (1), [MoneyPagesCheck](MoneyPagesCheck.md) (1), [LandParcel](LandParcel.md) (1), [Money](Money.md) (1), [Sector](Sector.md) (1)

**Used by (1):** [KeptCheck](KeptCheck.md)

## Sections

| line | section |
|---:|---|
| 228 | the fixtures: sites the city orders through the model, and other owners' put on by their contracts |
| 379 | 1. the doors |
| 463 | 2. it fits |
| 489 | 3. the four figures and the queue's gauge |
| 643 | 4. the list |
| 754 | 5. whose is a site (CHECK 2) |
| 858 | 6. Pull down |
| 976 | 8. Pull down docked beside the panel (UX23, slice 18) |
| 1031 | 7. kept |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 84 | `ConstructionPageCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 87 | `ConstructionPageCheck.MONTHS` | `14, MOST = 60` | How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). |
| 90 | `ConstructionPageCheck.SHOWN` | `4` | How many of a page's faults a failing line prints. |
| 93 | `ConstructionPageCheck.CITY_SITES` | `4` | The sites the city is put to ordering through the model for the list to have rows (the city's own, in the order they are ordered), and the kinds it orders. |
| 94 | `ConstructionPageCheck.CITY_KINDS` | `{ "Gravel Road", "Walk-in Clinic", "Paved Road", "Bus Network", "Elementary S...` |  |
| 98 | `ConstructionPageCheck.THEIR_KINDS` | `{ "Convenience Store", "Duplex", "Diner", "Boutique", "Bakery", "House" }` | The kinds the fixture puts other owners' sites on, one each: a sector's wholly abroad, a landlords' at home, one the city and a landlord both pay for, and the sector's at home. |
| 101 | `ConstructionPageCheck.MONTHS_NEAR` | `0.6` | How near two months read from the page and from the model are the same: a mark is a pixel or two on a bar of some hundreds. |
| 104 | `ConstructionPageCheck.PIXELS_NEAR` | `2` | How many pixels a bar may be off its months: it is cut to whole pixels, and a bar is never less than two. |
| 132 | `ConstructionPageCheck.YARDS` | `4` | The builders' yards section 6 stands in the young town, so that the last is the one Pull down keeps (PT1-M4). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 71 | `static int fails` |  |
| 72 | `static int asserted` |  |
| 73 | `static PrintStream out` |  |
| 106 | `static Game g` |  |
| 107 | `static ConstructionBench b` |  |
| 108 | `static boolean grown` |  |
| 231 | `static boolean placed` | What this city has been put to ordering, so that it is done once. |
| 232 | `static String sectorAbroadKey, cityAbroadKey, landlordsKey, mixedKey, sectorHomeKey` |  |
| 233 | `static String abroadHow` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 69 | 1024 | **type** `public class ConstructionPageCheck` | The construction page holds in the window: the builders in four figures, the queue on a gauge with its two ticks, every site once in one list with its finish on one time line, whose a site is told by who pays for it, ... |
| 75 | 1 | `static void check(String label, boolean ok)` |  |
| 77 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 110 | 20 | `public static void main(String[] args) throws Exception` |  |
| 134 | 4 | `static boolean runs(int section)` |  |
| 139 | 15 | `static void run() throws Exception` |  |
| 155 | 10 | `static void everySection(String city) throws Exception` |  |
| 167 | 19 | `static void found(int months) throws Exception` | The playtest's young town, this many months on, in a window of its own. |
| 188 | 8 | `static void grow() throws Exception` | The same town grown to a city of millions (MoneyPagesCheck's): every stack as many times over, and a month played. |
| 197 | 1 | **type** `interface Work` |  |
| 197 | 1 | `void run() throws Exception` _(in ConstructionPageCheck.Work)_ |  |
| 200 | 9 | `static void quietly(Work work) throws Exception` | What the model prints while a month is played is kept out of the check's. |
| 210 | 9 | `static<T> T quiet(Callable<T> call) throws Exception` |  |
| 220 | 3 | `static void section(int n, String title, String city)` |  |
| 224 | 1 | `static boolean near(double a, double c, double tol)` |  |
| 226 | 1 | `static BuildingManager bm()` |  |

### the fixtures: sites the city orders through the model, and other owners' put on by their contracts (lines 228-378)

| line | len | member | says |
|---:|---:|---|---|
| 236 | 60 | `static void placeSites() throws Exception` | Orders through the model's own hand until the city has CITY_SITES of its own on (borrowing and buying ground as the pages' own offers do), then puts other owners' sites on. |
| 298 | 11 | `static boolean standing() throws Exception` | Whether every site the fixture put on is still on: a month's work may have finished the small ones. |
| 311 | 16 | `static String role(BuildingManager bm, String had, String payer, String also, long n, boolean abroad, String...kinds)` | One role's site: the key it had where that site still stands, else a new one on the first of these kinds nothing is on site for (wholly abroad where `abroad`). |
| 329 | 13 | `static String theirSite(BuildingManager bm, String kind, String payer, String also, long n)` | A site of one payer's (and a second's, where given) on a template: the stack put on site, its contract booked and its points noted, as an order does. |
| 344 | 12 | `static boolean buyGround(BuildingsTemplate t) throws Exception` | The ground bought as the refusal page's Buy buys it, where a site has none: the cheapest parcel that covers the shortfall. |
| 358 | 9 | `static String pickable(boolean buyOut) throws Exception` | The first kind the city may pull down (buyOut false) or must buy out first (true) and has standing, by name; null when it has none. |
| 368 | 4 | `static String firstSite() throws Exception` |  |
| 373 | 5 | `static void open() throws Exception` |  |

### 1. the doors (lines 379-462)

| line | len | member | says |
|---:|---:|---|---|
| 381 | 81 | `static void doors(String city) throws Exception` |  |

### 2. it fits (lines 463-488)

| line | len | member | says |
|---:|---:|---|---|
| 465 | 23 | `static void fits(String city) throws Exception` |  |

### 3. the four figures and the queue's gauge (lines 489-642)

| line | len | member | says |
|---:|---:|---|---|
| 491 | 4 | `static String figureOf(List<String[]> figures, String label, int at)` |  |
| 496 | 4 | `static MarkView mark(GaugeView gauge, String name)` |  |
| 501 | 114 | `static void figures(String city) throws Exception` |  |
| 621 | 4 | `static double queueOf(BuildingManager bm)` | The queue the page's QUEUE and the Building chip say (UX23): the model's months queued at home, BuildingManager.monthsQueued(), NaN ("stalled") where the builders have no month or no crews (foreignTradeOn() false) or ... |
| 627 | 15 | `static Object[] pump(double months) throws Exception` | Orders put on site by the model's own bookkeeping until the queue is past this many months: how far it got. |

### 4. the list (lines 643-753)

| line | len | member | says |
|---:|---:|---|---|
| 645 | 108 | `static void list(String city) throws Exception` |  |

### 5. whose is a site (CHECK 2) (lines 754-857)

| line | len | member | says |
|---:|---:|---|---|
| 756 | 6 | `static List<String> payersOld(BuildingsStacks s)` |  |
| 763 | 5 | `static List<String> payersOf(java.util.Collection<BuildingsStacks.Contract> contracts)` |  |
| 769 | 80 | `static void whose(String city) throws Exception` |  |
| 851 | 6 | `static String payerLabel(String payer)` | A payer in the player's words, as the page says it. |

### 6. Pull down (lines 858-975)

| line | len | member | says |
|---:|---:|---|---|
| 860 | 115 | `static void pullDown(String city) throws Exception` |  |

### 8. Pull down docked beside the panel (UX23, slice 18) (lines 976-1030)

| line | len | member | says |
|---:|---:|---|---|
| 978 | 52 | `static void docked(String city) throws Exception` |  |

### 7. kept (lines 1031-1092)

| line | len | member | says |
|---:|---:|---|---|
| 1033 | 59 | `static void kept(String city) throws Exception` |  |

