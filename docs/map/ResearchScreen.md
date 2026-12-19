# ResearchScreen.java - 889 lines · 54 methods · 20 constants · interface

`ham/citybuildersim/ui/ResearchScreen.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Policy > Research (R5; redrawn for the panel by UX23, mockup 7): the fifth Policy area, ONE page where there were three (Overview, Funding and Found).
> 
> WHAT IT HOLDS, top to bottom. Three figures (the problems in reach, who is at work on them and what it costs a month, what was found here). The ALARM, up
> exactly when PolicyScreen.needs()' research row is (nobody at work on a problem in any field: nobodyAtResearch()), offers both ways in: a school (Build's
> education, the hub's own door) and a prize (the first prize line below). Then field by field, each with its icon: the problems in reach, each named and said
> for what it touches (research.json's words), and the prize and the grant of the field, one line each with its dial - the grant shut, greyed with its
> reason under it, until a school hosts the field (ResearchView.Funding.roomPosts(), the test the old Funding page made). Then what the city knows: the
> timeline, a lane for each field that has a find, and one line of what is in use. A field with nothing in reach is one row.
> 
> Every figure is ResearchView's, Research's or ResearchCatalog's. An older city founded with its earlier discoveries already known
> has nothing to find, and the page says so in one quiet card.
> 
> DRAWN KEPT (KP6's way): PolicyScreen's pool serves the page, each part is a scope, each field and each problem a scope keyed by what it shows, so a
> discovery that arrives hands nobody's node to a neighbour. The dials are Policy's Ladders (ladderOf()): staged through its set and tray, Apply the
> player's. The timeline is a pane that PLACES its children when it is laid out and not when it is drawn (Timeline): where a dot stands, how many dots stack
> and how tall a row is all depend on the width the pane is given, which a draw does not know, and a page drawn kept and the same page built new must agree
> to the pixel at the width they are laid out at.
> 
> GONE with the three pages: the found-here list, the recipes in use, the equipment fitted and the four charts of the Found page (the mockup keeps one line
> of them, inUse()), the by-school list of the Overview and the Funding cards' preview rows; the old names land on the page (PolicyScreen.homeOf).

**Uses:** [ResearchView](ResearchView.md) (53), [Kept](Kept.md) (53), [Palette](Palette.md) (50), [PolicyScreen](PolicyScreen.md) (35), [Icons](Icons.md) (11), [CityCalendar](CityCalendar.md) (6), [Ladder](Ladder.md) (4), [Research](Research.md) (3), [UserInterface](UserInterface.md) (2), [Game](Game.md) (2), [Money](Money.md) (2), [EquipmentFit](EquipmentFit.md) (2), [DecisionLog](DecisionLog.md) (2), [Pieces](Pieces.md) (2), [BuildAdvice](BuildAdvice.md) (1), [Denomination](Denomination.md) (1)

**Used by (6):** [BuildScreen](BuildScreen.md), [KeptBench](KeptBench.md), [PagePictures](PagePictures.md), [PolicyBench](PolicyBench.md), [PolicyScreen](PolicyScreen.md), [SingleEdgesBench](SingleEdgesBench.md)

## Sections

| line | section |
|---:|---|
| 75 | THE PAGES |
| 391 | THE FUNDING PAGE (R3b; mockup 1): a card a field, a grant and a prize, staged through Policy's set and tray |
| 502 | THE FOUND PAGE (mockup 3) |
| 508 | · the words |
| 556 | THE TIMELINE |

## Enum constants

| line | constant | says |
|---:|---|---|
| 628 | `ResearchScreen.Kind.LABEL` |  |
| 628 | `ResearchScreen.Kind.DOT` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 80 | `ResearchScreen.HOME` | `"Research"` | The area's one page (UX23, mockup 7), where a door to the area lands and where each of the three old names (Overview, Funding, Found) is taken (PolicyScreen.homeOf). |
| 83 | `ResearchScreen.PAGES` | `{ HOME }` | ...the area's pages: the one (a strip of one tab draws no tabs, and the panel draws none). |
| 86 | `ResearchScreen.PAGE_ICONS` | `{ Icons.FLASK }` | ...and its icon. |
| 89 | `ResearchScreen.AREA_INFO` | `"Grants fund research posts.Prizes attract labs and pay only for local discov...` | The area's (i). |
| 92 | `ResearchScreen.FIELDS_INFO` | `"Each project lists the buildings it affects."` | The page's one section's (i): the problems, then the two levers. |
| 98 | `ResearchScreen.FIELD_OF` | `"research.field", PROBLEM_OF = "research.problem", LEVER_OF = "research.lever...` | What the page's nodes carry in their properties, for the bench that reads the page as the player sees it (PolicyBench.researchPage()): a field's card its field, a problem's row its code, a lever's line its key, the al... |
| 102 | `ResearchScreen.SCHOOL_DOOR` | `new PolicyScreen.Door(PolicyScreen.BUILD, BuildAdvice.EDUCATION)` | The way in the alarm's school pill takes: Build's education, the door the hub's research row has beside it (PolicyScreen.needs()). |
| 219 | `ResearchScreen.LEGACY_DISCOVERIES` | `"Later discoveries are unavailable in this city."` | What older cities founded with earlier discoveries already known say about later discoveries. |
| 252 | `ResearchScreen.LEVER_W` | `330, LEVER_NAME_W = 92` | How wide a lever's dial is drawn beside its name in the panel, and how wide the name's cell is. |
| 307 | `ResearchScreen.CODE_NOTE` | `java.util.regex.Pattern.compile("\\s*\\([^()]*\\b[A-Z]{1,2}\\d+\\b[^()]*\\)")` | A note of the catalogue's that names a study's code in a parenthesis ("(as the first study's M4)", "(a new good, Q16)"): a code is not for the player. |
| 404 | `ResearchScreen.GRANT_INFO` | `"Each step funds one research post.Schools limit capacity.Vacant posts cost n...` |  |
| 406 | `ResearchScreen.PRIZE_INFO` | `"The mark shows the minimum prize to attract a lab.Only local discoveries ear...` |  |
| 408 | `ResearchScreen.TRAY_INFO` | `"Apply all grants and prizes together.The budget includes grants only.Leaving...` |  |
| 506 | `ResearchScreen.TIMELINE_INFO` | `"A line shows how many years a local discovery preceded its arrival from abro...` |  |
| 561 | `ResearchScreen.DOT` | `12, DOT_GAP = 3` | A dot's width, and the gap two dots of a row keep from each other before one stacks above the other. |
| 564 | `ResearchScreen.LEVEL` | `26` | How far a stacked dot stands above the one under it: the dot, the figure that sits over it and a margin. |
| 567 | `ResearchScreen.LABEL_W` | `150, PAD_R = 16, TICK_ROOM = 60` | The room a row's name takes at the left, the room kept at the right, and the least apart two year ticks stand. |
| 570 | `ResearchScreen.ROW_TOP` | `18, ROW_FOOT = 8, ROW_MIN = 46` | A row's room over its top dot (the figure "+1.5y"), under its bottom one, and its least height (its two lines of words). |
| 573 | `ResearchScreen.AXIS_H` | `20` | The room under the last row for the years' names. |
| 638 | `ResearchScreen.PLACE` | `"research.place"` | The key a timeline child carries its Place under. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 67 | `private final PolicyScreen policy` |  |
| 68 | `private final UserInterface ui` |  |
| 115 | `private Node prizeLine` | "the prize's line of the first field that has one": where the alarm's "Post a prize" scrolls to (set at every draw). |
| 703 | `final List<Word> drawnWords` |  |
| 705 | `private ObservableList<Node> stage` |  |
| 706 | `private final Canvas canvas` |  |
| 707 | `private int first` |  |
| 761 | `double x0, x1, rowsEnd, total` |  |
| 762 | `double[] top, height` |  |
| 763 | `final Map<String, Integer> level` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 65 | 825 | **type** `final class ResearchScreen` | Policy > Research (R5; redrawn for the panel by UX23, mockup 7): the fifth Policy area, ONE page where there were three (Overview, Funding and Found). |
| 70 | 4 | `ResearchScreen(PolicyScreen policy, UserInterface ui)` |  |

### THE PAGES (lines 75-390)

| line | len | member | says |
|---:|---:|---|---|
| 105 | 3 | `static boolean nobodyAtResearch(ResearchView.Overview ov)` | The least a person at work is: the test PolicyScreen.needs() makes for its research row, and the page's alarm with it (nobody is at work on a problem in any field). |
| 110 | 3 | `static boolean drawsLevers(ResearchView.FieldReach r, ResearchView.Funding fu)` | Whether a field draws the prize and the grant: a problem is in its reach, or one of them is set (a lever that is set stays where it can be taken back). |
| 118 | 39 | `void page(VBox page)` | The page: the figures, the alarm when nobody is at research, each field's problems and levers, and what the city knows. |
| 159 | 7 | `HBox figures(ResearchView.Overview ov)` | The three figures on top: the problems in reach, who is at work on them and what it costs a month, what was found here and what came from abroad. |
| 172 | 33 | `HBox alarm(ResearchView.Overview ov, boolean levers)` | The alarm, up exactly when PolicyScreen.needs()' research row is (nobodyAtResearch): the problems in reach and nobody on them (red, as the hub's row is, where there are some; amber where there are none), and the two w... |
| 207 | 10 | `private static void scrollTo(Node node)` | The page's scroller put where this node stands, near its top (a door to a part of the page). |
| 222 | 15 | `VBox defaultCard(ResearchView.Overview ov)` | What an older city says about research and its funding. |
| 239 | 3 | `static String researchersWords(double n)` | "412 researchers" - and "1 researcher". |
| 244 | 6 | `static String findsWords(ResearchView.FieldReach r)` | What a field has found and had come from abroad, in a few words: "2 found here, 8 from abroad". |
| 259 | 46 | `VBox fieldCard(ResearchView.FieldReach r, ResearchView.Funding fu, boolean researching)` | A field: its icon, name, schools and finds, how many problems are in its reach; each problem, named and said for what it touches; then, where a problem is in reach or a lever is set, the prize and the grant, one line ... |
| 310 | 3 | `static String touchesWords(String touches)` | What a problem touches as research.json words it, a parenthesis that names a study's code left out; empty where it names nothing. |
| 319 | 20 | `HBox problemRow(Entry e)` | One problem in reach: its icon, its name, and what it touches under it (research.json's words for it; none where it names nothing); at the right (RW2), when it arrives from abroad if the city does not find it first, a... |
| 341 | 10 | `HBox leverLine(String key, String name, Node dial)` | A lever's line: its name in a cell of its own and, beside it, its dial (the key it is staged under, for the bench). |
| 353 | 18 | `HBox inUse()` | What is in use: how many recipes and pieces of equipment the city's buildings run or have fitted, and the first piece that is not all fitted, with the sector's verdict on it. |
| 374 | 8 | `static String fieldIcon(Field f)` | A field's icon: the gear, the heart, the offices and the state (the mockup's cog, heart, briefcase and gavel). |
| 384 | 6 | `static String postsWords(List<ResearchView.SchoolPosts> posts)` | What a kind of school carries of the city's research posts, a field at a time ("Engineering: 12 filled, room for 40"), or null where it carries none. |

### THE FUNDING PAGE (R3b; mockup 1): a card a field, a grant and a prize, staged through Policy's set and tray (lines 391-501)

| line | len | member | says |
|---:|---:|---|---|
| 396 | 3 | `static String grantKey(Field f)` | The keys a field's grant and prize are staged under in Policy's set. |
| 400 | 3 | `static String prizeKey(Field f)` |  |
| 411 | 8 | `ResearchView.Staged stagedSet()` | What is staged on the page, as the model's preview takes it. |
| 421 | 5 | `Effect budgetEffect()` | THE BUDGET of the tray: the balance as the books have it, and with the staged grants' posts (ResearchView.budget()). |
| 428 | 7 | `private void setGrant(Field f, double v)` | A grant set at a dial, and logged as the other promises are. |
| 437 | 7 | `private void setPrize(Field f, double v)` | ...and a prize. |
| 446 | 5 | `static String grantSub(ResearchView.Funding fu)` | Under the grant dial: the room, and what a post costs. |
| 453 | 5 | `static String prizeSub(ResearchView.Funding fu, boolean researching)` | Under the prize dial: where labs come, and that it is paid only on a find. |
| 460 | 3 | `static String labsWords(long labs)` | "2 labs". |
| 465 | 36 | `static String sayWords(ResearchView.Card c)` | The sentence a card ends in, chosen among the cases the model's reads make (no arithmetic here): what holds the field back, or what the dials would do. |

### THE FOUND PAGE (mockup 3) (lines 502-507)

### the words (lines 508-555)

| line | len | member | says |
|---:|---:|---|---|
| 511 | 4 | `static String fieldName(Field f)` | A field as it is read: "Engineering". |
| 517 | 8 | `static String fieldColour(Field f)` | A field's colour: engineering the money blue, medicine the people teal, business the business violet, law the sand (the mockup's). |
| 527 | 5 | `static String whenWords(Discovery d)` | How the city came to know a discovery: "found here in June 1973, 4.6 years before the world" or "from abroad, June 1955", with the mark after it for a projected row ("from abroad, June 2028 (projected, 2027-2030)"). |
| 534 | 6 | `static String dotWords(Discovery d)` | A dot's tooltip: the name, its field and how the city came to know it, what it touches and what it does. |
| 542 | 3 | `static String aheadWords(Discovery d)` | "+1.5y": how many years before its arrival from abroad a find came (Discovery.yearsGained(): on today's dates, before the world), one decimal: the line's label (TIMELINE_INFO). |
| 547 | 8 | `static String verdictWords(EquipmentFit.Kind kind)` | The sector's verdict on a piece, in words. |

### THE TIMELINE (lines 556-889)

| line | len | member | says |
|---:|---:|---|---|
| 576 | 5 | `static double xOf(int month, int first, int last, double plotWidth)` | Where a month stands across a plot this wide, from its first month to its last: 0 at the first, the width at the last, a month outside them held at the nearer end. |
| 588 | 16 | `static int[] levels(int[] months, int first, int last, double plotWidth, double slot)` | How high each dot of a row stands (pure): 0 on the row's floor, 1 above it, and so on. |
| 606 | 20 | `static int[] yearTicks(int first, int last, double plotWidth)` | The months of the year ticks (pure): a January in every `step`th year, the smallest step that keeps two ticks TICK_ROOM apart, inside the axis. |
| 628 | 1 | **type** `private enum Kind` | What a timeline child is: a field's name at the left, or a dot. |
| 635 | 1 | **type** `private record Place(Kind kind, int row, int month, int to, String code, boolean here, String colour, Strin...` | Where a timeline child belongs, as the draw says it and layout places it: its row (a field's number); for a dot its month, the month its line ends at (its arrival from abroad, RW1.md's "end the line at A"; on today's ... |
| 640 | 3 | `private static Place placeOf(Node n)` |  |
| 645 | 14 | `VBox timelineCard(List<Discovery> timeline)` | The card with the timeline in it. |
| 661 | 12 | `VBox rowLabel(Field f, int lane)` | A field's name in its colour, and its school's words under it. |
| 675 | 16 | `Region dot(Discovery d, int row, int now)` | A discovery as a dot: hollow from abroad, filled found here; its words the tooltip. |
| 699 | 190 | **type** `static final class Timeline extends Pane implements Kept.Staging` | The timeline's pane: a row a field, its name at the left, a dot a discovery, the year ticks along the foot and each found-here dot's line to its arrival from abroad (the world's date, on today's dates). |
| 702 | 1 | **type** `record Word(String text, double dot, double x, double y, double width, double height)` _(in ResearchScreen.Timeline)_ | A lead-time word as the canvas drew it, read by the edge harness. |
| 709 | 5 | `Timeline()` _(in ResearchScreen.Timeline)_ |  |
| 716 | 8 | `List<Node> dots()` _(in ResearchScreen.Timeline)_ | The dots among its children, in the order they were drawn (the harness measures where layout put them). |
| 726 | 8 | `List<String> lanes()` _(in ResearchScreen.Timeline)_ | The lanes' names, top to bottom: the fields the timeline has a row for (the harness reads that they are the fields with finds). |
| 736 | 5 | `void set(int first, int last, int rows)` _(in ResearchScreen.Timeline)_ | The months the axis runs between and how many rows it has (set by every draw). |
| 742 | 3 | `public ObservableList<Node> getChildren()` _(in ResearchScreen.Timeline)_ |  |
| 746 | 4 | `public void stage()` _(in ResearchScreen.Timeline)_ |  |
| 751 | 7 | `public void commit()` _(in ResearchScreen.Timeline)_ |  |
| 760 | 5 | **type** `private static final class Geometry` _(in ResearchScreen.Timeline)_ | Where everything stands at a width: the rows' tops and heights, each dot's level, and the plot's left and right. |
| 766 | 32 | `private Geometry geometry(double width)` _(in ResearchScreen.Timeline)_ |  |
| 800 | 3 | `private static double centreY(Geometry g, Place p)` _(in ResearchScreen.Timeline)_ | The height of a dot's centre: its level up from the foot of its row. |
| 804 | 3 | `public Orientation getContentBias()` _(in ResearchScreen.Timeline)_ |  |
| 808 | 3 | `protected double computePrefWidth(double height)` _(in ResearchScreen.Timeline)_ |  |
| 812 | 4 | `protected double computePrefHeight(double width)` _(in ResearchScreen.Timeline)_ |  |
| 817 | 22 | `protected void layoutChildren()` _(in ResearchScreen.Timeline)_ |  |
| 841 | 47 | `private void paint(Geometry g, double width)` _(in ResearchScreen.Timeline)_ | The canvas: a rule under each row, the year ticks and their names, and the found-here dots' lines, their figures and the ends of those that run past now. |

