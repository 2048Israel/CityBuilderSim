# HousingPicture.java - 578 lines · 44 methods · 15 constants · model

`ham/citybuildersim/HousingPicture.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The city's homes laid out as a picture, to scale (REU1): a row for each residential form standing or on site, its building's
> pictogram and its name, and one bar of its homes to the city's one scale, split by who holds them and whether anyone lives
> there, what of each part is listed for sale hatched inside it, and what is on site dashed after it; the shared parking bays
> as S = I + L + V beside the private bays and the cars with no bay; and a legend with every part's count. Under it the
> strip's cells (the market, who is left out, the books, the owners' bills, the common accounts, the parking, the site) and
> the table of every class of home, all as words.
> 
> WHY. Jerus asked for Real Estate to have the Industry picture's "pictograms and stuff" (★4, docs/studies/spec-real-estate.md
> section 8). A tile a home would be a hundred thousand tiles in a big city; the study's rule is aggregate pictograms,
> proportional and labelled with their counts, never a tile per home or person, with a precise legend. So a form is ONE
> pictogram and ONE bar whatever its size, every box's width is its count times the picture's scale, and every count it
> stands for is written beside it.
> 
> Pure: it lays out HousingView's figures and computes none (a sum for a scale's widest bar is the only arithmetic), as
> IndustryPicture does; ui/SectorScreen paints it with the materials' painter. HousingViewCheck holds both.

**Uses:** [IndustryPicture](IndustryPicture.md) (43), [HousingView](HousingView.md) (39), [RefineryView](RefineryView.md) (16), [IndustryView](IndustryView.md) (1)

**Used by (3):** [HousingViewCheck](HousingViewCheck.md), [ReformPanelTwin](ReformPanelTwin.md), [SectorScreen](SectorScreen.md)

## Sections

| line | section |
|---:|---|
| 39 | · the parts and their colours (the legend's order) |
| 96 | · the geometry |
| 256 | · the words |
| 340 | · the strip's cells |
| 516 | · the table of every class |
| 555 | · the listings |

## Enum constants

| line | constant | says |
|---:|---|---|
| 44 | `HousingPicture.Part.OWNER_LIVED` | Homes their owners live in (HousingInventory's HOUSEHOLD titles, occupied). |
| 46 | `HousingPicture.Part.OWNER_EMPTY` | Homes households own that stand empty. |
| 48 | `HousingPicture.Part.MUST_SELL` | Homes an estate or a leaver holds and must sell (the ESTATE and OUTBOUND titles). |
| 50 | `HousingPicture.Part.LET` | Real Estate's homes, let. |
| 52 | `HousingPicture.Part.EMPTY` | Real Estate's homes, empty. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 90 | `HousingPicture.ON_SITE` | `"#8a9bb0"` | The dashed outline of what is on site, and the hatching of what is listed (in each part's own colour). |
| 93 | `HousingPicture.INCLUDED` | `"#7e6bd6", LEASED = "#5b8def", FREE = "#3a4a63", UNSERVED = "#e0714f", PRIVAT...` | The parking bars' parts: S = I + L + V, then the cars with no bay; the private bays used and not. |
| 99 | `HousingPicture.ROW` | `30, BAR = 14, ICON = 22` | A form's row, px; its bar's height; its pictogram's size. |
| 102 | `HousingPicture.BAR_X` | `230, COUNT_ROOM = 170` | Where a row's bar starts (its pictogram and name stand left of it), and the room kept right of the widest bar for its count. |
| 105 | `HousingPicture.TOP` | `8, BOTTOM = 8, GAP = 14, LEGEND_LINE = 18` | The picture's top and bottom margins, the gap over the parking and over the legend, a legend line. |
| 108 | `HousingPicture.LEAST_WIDTH` | `BAR_X + COUNT_ROOM + 120` | The least the picture is drawn at: a bar needs some room right of the names. |
| 111 | `HousingPicture.NAME_SIZE` | `11, COUNT_SIZE = 10.5, LEGEND_SIZE = 10.5` | The words' size and the names' and the counts'. |
| 115 | `HousingPicture.PARKING` | `"parking"` |  |
| 231 | `HousingPicture.PARKING_HEAD` | `"PARKING · SHARED BAYS S = I + L + V, AND THE CARS WITH NONE"` | The heading over the parking's bars. |
| 343 | `HousingPicture.STRIP_HEAD` | `"THIS MONTH, BY WHO PAYS AND WHO WAITS"` | The strip's heading and its words. |
| 344 | `HousingPicture.STRIP_WORDS` | `"every figure the model's own; a bar's parts in the picture's colours"` |  |
| 346 | `HousingPicture.STRIP_ACROSS` | `4` | The strip's cells a row on the wide page: all eight in one row left each too narrow for its lines' words and figures. |
| 376 | `HousingPicture.SELLER_WORDS` | `{ "from Real Estate", "from estates", "from leavers", "from defaults", "spare...` | The sellers' words in HomeMarket's SELLERS order. |
| 519 | `HousingPicture.TABLE_HEADS` | `List.of("form · home", "homes", "on site", "owners'", "let", "empty", "listed...` | The table's columns. |
| 558 | `HousingPicture.LISTINGS_MOST` | `12` | The most rows of listings the page writes; the rest are summed in one line. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `public final String words, colour` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 35 | 544 | **type** `public final class HousingPicture` | The city's homes laid out as a picture, to scale (REU1): a row for each residential form standing or on site, its building's pictogram and its name, and one bar of its homes to the city's one scale, split by who holds... |
| 37 | 1 | `private HousingPicture()` |  |

### the parts and their colours (the legend's order) (lines 39-95)

| line | len | member | says |
|---:|---:|---|---|
| 42 | 46 | **type** `public enum Part` | The parts a form's bar is split into, in the order they are drawn, left to right. |
| 56 | 4 | `Part(String words, String colour)` _(in HousingPicture.Part)_ |  |
| 62 | 9 | `public double of(Tenure realEstate, Tenure household, Tenure mustSell)` _(in HousingPicture.Part)_ | The homes of this part in a holding's figures. |
| 73 | 9 | `public double listed(Tenure realEstate, Tenure household, Tenure mustSell)` _(in HousingPicture.Part)_ | ...and what of it is listed for sale: the occupied listings inside a lived-in or let part, the vacant ones inside an empty one. |
| 83 | 1 | `public double of(Form f)` _(in HousingPicture.Part)_ |  |
| 84 | 1 | `public double listed(Form f)` _(in HousingPicture.Part)_ |  |
| 85 | 1 | `public double of(View v)` _(in HousingPicture.Part)_ |  |
| 86 | 1 | `public double listed(View v)` _(in HousingPicture.Part)_ |  |

### the geometry (lines 96-255)

| line | len | member | says |
|---:|---:|---|---|
| 114 | 1 | `public static String formKey(int recipe)` | Keys: a form's pictogram ("form:" and its template id, which the screen draws by BuildingLook), the parking's ("parking"). |
| 118 | 1 | `public static String partKey(int recipe, Part p)` | A part's box of a form, by key (for a check to find): "part:<recipe>:<PART>", its listed share "listed:<recipe>:<PART>", what is on site "site:<recipe>". |
| 119 | 1 | `public static String listedKey(int recipe, Part p)` |  |
| 120 | 1 | `public static String siteKey(int recipe)` |  |
| 122 | 1 | `public static String baysKey(String part)` | The parking's boxes: "bays:I", "bays:L", "bays:V", "bays:unserved", "bays:private-used", "bays:private-free". |
| 125 | 104 | `public static IndustryPicture.Picture picture(View v, double width)` | The picture of `v` at a width (pure): its height is its own (a row a form, the parking's two, the legend's lines). |
| 233 | 8 | `private static double bays(List<Box> boxes, List<Place> places, double x, double top, double scale, double n, String colour, St...` |  |
| 243 | 1 | **type** `public record Legend(String colour, boolean hatched, boolean dashed, String words, double count)` | One line of the legend: a part's colour and how it is drawn, its words, and its count over the city. |
| 246 | 9 | `public static List<Legend> legend(View v)` | The legend: the five parts, what of them is listed, and what is on site, each with its city count. |

### the words (lines 256-339)

| line | len | member | says |
|---:|---:|---|---|
| 260 | 9 | `public static String count(double n)` | A count of homes, bays or households: whole with its thousands from ten up, to a tenth below ten, since the model trades and lists parts of a home; a part under a tenth reads as under a tenth, never as none. |
| 271 | 3 | `public static String money(double thousands)` | Money as the screens write it. |
| 276 | 6 | `public static String buildingsWords(Form f)` | A form's buildings: "31 buildings of 40 homes" (the doors one building holds), and those on site. |
| 284 | 10 | `public static String catalogueWords(Form f)` | What the catalogue says one building of a form takes (actual, not a quote): under the pointer over its name. |
| 296 | 4 | `public static String classWords(Home h)` | A class in words: "2 bedrooms, 78 m², quality 1.10, for 4". |
| 301 | 3 | `static String partTip(String form, Part p, double n, double listed)` |  |
| 305 | 4 | `static String siteTip(Form f)` |  |
| 311 | 4 | `public static String sharedWords(HousingView.Parked p)` | The shared bays' count: "S 1,200 = I 400 + L 600 + V 200", and the cars with no bay. |
| 317 | 3 | `public static String headWords(View v)` | The card's heading. |
| 322 | 5 | `public static String subWords(View v)` | Under the heading: the city's homes, buildings and what is on site, from the forms' sums. |
| 329 | 5 | `public static String scaleWords(IndustryPicture.Picture p)` | The scale: "1 px = 12 homes". |
| 336 | 3 | `public static String emptyWords(View v)` | Why nothing is drawn. |

### the strip's cells (lines 340-515)

| line | len | member | says |
|---:|---:|---|---|
| 349 | 12 | `public static List<IndustryPicture.Cell> strip(View v)` | The cells under the picture: the market, those left out, the landlord's books, the owners' bills, the common accounts, the parking, the site. |
| 362 | 1 | `static IndustryPicture.Row row(String label, String figure)` |  |
| 363 | 1 | `static IndustryPicture.Row hot(String label, String figure, boolean hot)` |  |
| 366 | 8 | `static List<IndustryPicture.Segment> bar(double[] n, String[] colour)` | Bar segments in proportion to their counts (no bar when they sum to nothing). |
| 378 | 15 | `static IndustryPicture.Cell marketCell(View v)` |  |
| 394 | 19 | `static IndustryPicture.Cell listingsCell(View v)` |  |
| 414 | 17 | `static IndustryPicture.Cell leftCell(View v)` |  |
| 432 | 19 | `static IndustryPicture.Cell booksCell(View v)` |  |
| 452 | 14 | `static IndustryPicture.Cell billsCell(View v)` |  |
| 467 | 19 | `static IndustryPicture.Cell commonCell(View v)` |  |
| 487 | 17 | `static IndustryPicture.Cell parkingCell(View v)` |  |
| 505 | 10 | `static IndustryPicture.Cell siteCell(View v)` |  |

### the table of every class (lines 516-554)

| line | len | member | says |
|---:|---:|---|---|
| 523 | 1 | **type** `public record TableLine(String key, boolean form, List<String> cells)` | A line of the table: a form's (its sums and its catalogue) or one of its classes'. |
| 526 | 10 | `public static List<TableLine> table(View v)` | Every form's line and its classes' under it. |
| 537 | 12 | `static TableLine classLine(Home h)` |  |
| 551 | 3 | `public static String staleWords(int months)` | "3 mo ago". |

### the listings (lines 555-578)

| line | len | member | says |
|---:|---:|---|---|
| 561 | 17 | `public static List<String> listingLines(View v)` | The listings as lines: seller, form and class, homes, ask and months listed; past LISTINGS_MOST one line sums the rest. |

