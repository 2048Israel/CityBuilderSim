# PolicyPagesCheck.java - 3,317 lines · 114 methods · 27 constants · harnesses

`ham/citybuildersim/PolicyPagesCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The Policy tab holds in the window: every door lands where the thing is, every page fits, and the hub says what the model holds and
> no other (ui/PolicyScreen, ui/PolicyBench).
> 
> WHY (UX23, 2026-12-04). Policy's hub was four area cards and a list of flags, and Money and Zoning were two of six areas. UX23 draws it
> again - what needs a decision, five areas as tiles, the latest three decisions - and moves what has moved (Money's Bank rules are
> Credit's; the rest of Money stays by its old door until the batch that draws it elsewhere lands, and Zoning is the Land office's since UX21). A door that lands on
> the wrong page, a page wider than its sheet, a row whose figure is not the model's, a badge that counts the wrong needs: none of
> them throws, and nothing else looks at them. Later slices of the batch redraw one Policy page each, and each adds a section here.
> 
> WHAT THIS HAS TO PROVE, on the playtest's young town in the real window (ui.PolicyBench):
> 
>   1. EVERY DOOR. Each of the five areas opens by its hub tile (pressed as a hand presses it) and by open(area, null), on its first
>      page, with the path line Policy > the area (> the page) and its first crumb a way back to the hub; the hub's "Moved:" links
>      open the old doors; every one of the (area, page) names Policy had before UX23 (TODAYS, the old doors' list) opened by
>      open(area, page) lands on homeOf's area and page and draws: all where they were but Money's Bank rules, which land on Credit, and
>      Money's policy rate, its reform and Money with no page, which land on Bank > Central bank > The dials at the rate's and the reform's
>      row (UX22: the Bank tab shown, its central page The dials, the row's card in the page's window), and Zoning's two (the ground, the
>      forest law) and the hub's "Zoning ›" link land on the Land office's Zoning tab, on its ground (UX21: PolicyBench.landAt, the office on show,
>      no Policy page drawn); only Money's currency page still draws by its old door.
> 
>   2. IT FITS. Every Policy page (the hub, each area's pages, each old door's) at 1920 x 1080 and at the laptop's 1536 x 864, in the
>      young town and in the city of millions (MoneyPagesCheck's, once): nothing stands past the page's side, no label is cut short
>      or lies over another (MoneyBench's own measure), the hub is in the panel (mockup 1 is the panel), and the page's scroll is at its top after a door, from a page scrolled down.
> 
>   3. THE HUB. needs(): the crises before the rest, bad before amber; every row's figure is the getter's (the hunger rate for Food,
>      the seniors for Pensions, the sectors shut out of borrowing for Credit's one row, the researchers at work for Research),
>      CAUSED from both sides: the food row is a crisis with food help at nothing and the town hungry, amber as the town stands, and
>      gone once the town is fed; one sector shut out of borrowing makes the row with figure 1, two make it 2, as ONE row, and none
>      none. Each tile's badge is the number of needs naming its area, in the worst one's colour. tiles(): each headline figure is the
>      getter's PolicyScreen's tile reads, and moves with it. The latest three decisions: after three are made through the tray's
>      Apply, the hub's three are those, newest first, and the card's own three are the ones the log's policy kinds say; pressing
>      one opens History with that month inside its chart's window.
> 
>   4. TAXES (the second slice of the redraws). The seven tabs are one page, Policy > Taxes, in the panel at both windows in both cities with
>      nothing cut (section 2's measure), and its sub-pages (Who pays, the fuel duty, the port dues, the capital gains) the same. The
>      together dial's ends, step and reading are the Lever's; staged it shows the staged value and the tray lists it until Apply, then the
>      policy has it. Taxes (TXS2): All three comes first, then a row for each tax with its revenue and city dial. All three
>      reads "three rates" once they part; each income tax's row stages its own base Lever alone, and one staged over the together move parts
>      it into the three. The refund alarm's figure is SalesTaxLedger.totalRefunded()
>      and it is absent when nothing is in refund; Who pays: paid - refunded = net, its rows' figures the ledger's getNet, the refund rows
>      exactly the sectors in refund. Each sector or band has a dial with a tick at the city rate. Each old name (Everything,
>      Profit, Sales, Wage, Property, Fuel, Port dues) lands on its home. The way to each tax (ownRate): the row’s "By sector ›" opens
>      Who pays on it and is marked open; the tax's city rate is on top; a sector's own dial reads the rate it gives - now, at its ends, staged,
>      in the tray's chip and the row's - with where it stands against the city's rate and "Reset"; Apply stores the move.
>      What is staged there is one list (stagedAcross, REV-TXS1-B): the tray names and Apply sets every move laid wide and with Who pays
>      on another tax; a row's door and the dock's × keep it; the three together read and step from the three's staged rates; a sector's
>      dial stops where its rate is 0%, its points line follows a drag, and a move held at 0% says its points; each share is of THE TAKE.
> 
>   5. WAGES (the third slice). The floor's one page in the panel at both windows in both cities with nothing cut: who the floor reaches
>      first (FloorView.nearTotal() and nearShare()), the floor as a knob on ONE line of the wages that judge it - each mark (one adult's
>      cost, where it starts to bind, the unskilled wage, the going rate, the average) at its getter's value on the line's scale to the pixel,
>      the knob at the floor and held at the line's end past it, the zones the model's thresholds - the floor's dial ONE slider with the
>      model's ends, a two-hundredth step and today's-money reading, staged until its Apply; what it pays for, the nations and the tie.
>      The ladder leaves: Wages > The ladder is an old-door page (PolicyScreen.oldDoorPage), reached by open(Wages, The ladder) and the
>      floor's line to it.
> 
>   6. CREDIT (the third slice). Money's Bank rules, redrawn in the panel at both windows in both cities: where the bank stands (Bank's
>      getters) and the rule that binds it; each BankRules dial and each CreditRules dial one slider with the dial's own ends, step and
>      reading; capital's and leverage's tracks with the bank today (green) and its own target (grey) at their getters' values on the
>      dial's scale; only the binding rule's track amber - CAUSED from both sides on the city of millions: move the laws and the amber
> ... (44 more lines in the source)

**Uses:** [Money](Money.md) (227), [PolicyBench](PolicyBench.md) (188), [PromisesFlow](PromisesFlow.md) (52), [TaxPolicy](TaxPolicy.md) (40), [FloorView](FloorView.md) (31), [CityNeeds](CityNeeds.md) (28), [ResearchView](ResearchView.md) (28), [BankRules](BankRules.md) (26), [Pieces](Pieces.md) (23), [Sector](Sector.md) (21), [MoneyBench](MoneyBench.md) (19), [DecisionLog](DecisionLog.md) (17), [ResearchCatalog](ResearchCatalog.md) (17), [Formats](Formats.md) (12), [Sectors](Sectors.md) (11), [PolicyPreview](PolicyPreview.md) (10), [WageBand](WageBand.md) (10), [Icons](Icons.md) (10), [Unemployment](Unemployment.md) (9), [LabourMarket](LabourMarket.md) (6), [CreditRules](CreditRules.md) (6), [GameFiles](GameFiles.md) (4), [GamePrefs](GamePrefs.md) (4), [SalesTaxLedger](SalesTaxLedger.md) (4), [RendererBench](RendererBench.md) (3), [FollowBench](FollowBench.md) (3), [LongPlaytest](LongPlaytest.md) (3), [BuildingManager](BuildingManager.md) (3), [BuildingsStacks](BuildingsStacks.md) (3), [MoneyPagesCheck](MoneyPagesCheck.md) (3)... and 18 more

## Sections

| line | section |
|---:|---|
| 373 | 1. every door |
| 474 | 2. it fits |
| 552 | 3. the hub |
| 865 | 4. Taxes |
| 1221 | 5. Wages |
| 1639 | 6. Credit |
| 2307 | 7. Transfers |
| 2786 | 9. Who pays and a promise's page, docked beside the panel (UX23, slice 18) |
| 2909 | 8. Research |
| 3145 | 10. the staged tray in the panel (TXS1-T) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 150 | `PolicyPagesCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 153 | `PolicyPagesCheck.SMALLEST` | `{ 1280, 720 }` | The smallest window the game is laid for: the panel is as wide (Frame's 560) and the window shorter, the wide sheet narrower (REV-TXS1-B: the tray was fitted at 1536 x 864 alone). |
| 156 | `PolicyPagesCheck.MONTHS` | `14, MOST = 60` | How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). |
| 159 | `PolicyPagesCheck.SHOWN` | `4` | How many of a page's faults a failing line prints. |
| 162 | `PolicyPagesCheck.FIVE` | `List.of("Taxes", "Wages", "Credit", "Transfers", "Research")` | The areas Policy ends with, in order: the hub's tiles and the head's chips. |
| 169 | `PolicyPagesCheck.NOT_YET_REDRAWN` | `Set.of()` | The areas whose pages are not yet redrawn for the panel (UX23 puts every area of the five in it): a slice of the batch redraws each and takes its area out of this list (Research was the last: none is left). |
| 172 | `PolicyPagesCheck.OLD_DOORS` | `List.of("Money")` | The areas that have no tile and are reachable only by their old doors until the batches that draw them elsewhere land: Money's (Zoning left for the Land office with UX21). |
| 175 | `PolicyPagesCheck.ZONING_AT` | `"Zoning/The ground"` | Where Zoning's two old names, the ground's and the forest law's, land since UX21, as PolicyBench.landAt() says: the Land office's Zoning tab on its ground (the forest law is on that page there). |
| 178 | `PolicyPagesCheck.TODAYS` | `List.of(new String[] { "Taxes", "Everything", "Profit", "Sales", "Wage", "Pro...` | TODAY's doors: every (area, page) name Policy had before UX23 (pagesOf on main), a row an area, its name first - the old doors' list, kept as it was. |
| 187 | `PolicyPagesCheck.MOVED_FROM` | `{ "Money", "Bank rules" }, MOVED_TO = { "Credit", "Bank rules" }` | The one name that has moved to another area: Money's Bank rules page, which is Credit's now. |
| 190 | `PolicyPagesCheck.TAX_HOMES` | `Map.of("Everything", new String[] { "Taxes", null }, "Profit", new String[] {...` | Taxes' old names and where each lands, as page and the tax Who pays opens on (null: none): the seven tabs are one page and its sub-pages. |
| 200 | `PolicyPagesCheck.PRICE_UP` | `20` | What a shelf's price is multiplied by to price the town out of a basket (HungerCheck's), and the most months the town is then played to be fed again. |
| 201 | `PolicyPagesCheck.MOST_MONTHS_FED` | `8` |  |
| 204 | `PolicyPagesCheck.BAN_MONTHS` | `12` | How many months a sector shut out of borrowing is shut for in the fixture (a default's ban). |
| 207 | `PolicyPagesCheck.EI_POSTS_LOST` | `100` | Insured posts closed by the native EI fixture, as in OutsideCheck's job-loss section. |
| 809 | `PolicyPagesCheck.POLICY_KINDS` | `Set.of(DecisionLog.TAX, DecisionLog.PROMISE, DecisionLog.CENTRAL_BANK, Decisi...` | The decision kinds the hub's card lists: the kinds Policy's own dials make. |
| 863 | `PolicyPagesCheck.HISTORY_AWAY` | `12` | How many months of the history's first year the chart is put to show before a decision's door is pressed. |
| 2310 | `PolicyPagesCheck.SUB_PAGES` | `{ { "Pensions", "PENSION COVERAGE", "PENSION CONTRIBUTION" }, { "Out of work"...` | Transfers' six sub-pages by the names today's pages have, each with the heading of its outcome card and of the first card after it: the outcome comes first. |
| 2319 | `PolicyPagesCheck.ROW_ICONS` | `Map.of(PromisesFlow.HUNGRY, Icons.FOOD, PromisesFlow.SENIORS, Icons.CANE, Pro...` | The icon each promise's row wears. |
| 2324 | `PolicyPagesCheck.CODE` | `java.util.regex.Pattern.compile("\\(\\p{Upper}\\)\|\\bQ\\d+\\b")` | What a code looks like in player text: a letter in brackets, or a question number. |
| 2912 | `PolicyPagesCheck.FIELD_ICONS` | `Map.of(ResearchCatalog.Field.ENGINEERING, Icons.GEAR, ResearchCatalog.Field.M...` | The icon each field wears on its card: the icons that exist (none is new). |
| 2916 | `PolicyPagesCheck.ANY_CODE` | `java.util.regex.Pattern.compile("\\b[A-Z]{1,2}\\d{1,3}\\b\|\\(\\p{Upper}\\)")` | What a study's code looks like anywhere in the page's words: letters and a number ("M4", "PE12", "Q16") or a letter in brackets. |
| 2919 | `PolicyPagesCheck.CODE_NOTE` | `java.util.regex.Pattern.compile("\\s*\\([^()]*\\b[A-Z]{1,2}\\d+\\b[^()]*\\)")` | A parenthesis of research.json's notes that names a study's code: the words the page shows have it left out. |
| 2922 | `PolicyPagesCheck.SHUT_WHY` | `"Grant unavailable.No school offers this field."` | What a shut grant says under its dial, in the brief's words. |
| 2925 | `PolicyPagesCheck.MEDICINE_FIND` | `"PM2"` | The month's find the lane is caused by: insulin, a medicine entry that history dates in 1922 (the young town has no medicine find). |
| 2928 | `PolicyPagesCheck.YOUNG` | `"the young town", MILLIONS = "a city of millions", T1900 = "the town founded ...` | The town of one name for each city the page is drawn in: the young town is founded the default way, the 1900 town the way research is for. |
| 3148 | `PolicyPagesCheck.NARROW_TRAY` | `800` | The width a wide sheet narrower than the tray's row gives it (REV-TXS1-T: an 800 px sheet left 208 px for a 245 px chip). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 137 | `static int fails` |  |
| 138 | `static int asserted` |  |
| 139 | `static PrintStream out` |  |
| 209 | `static Game g` |  |
| 210 | `static PolicyBench b` |  |
| 213 | `static boolean grown` | Whether the town on show is the city of millions, and not the young town. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 135 | 3183 | **type** `public class PolicyPagesCheck` | The Policy tab holds in the window: every door lands where the thing is, every page fits, and the hub says what the model holds and no other (ui/PolicyScreen, ui/PolicyBench). |
| 141 | 1 | `static void check(String label, boolean ok)` |  |
| 143 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 215 | 20 | `public static void main(String[] args) throws Exception` |  |
| 236 | 4 | `static boolean runs(int section)` |  |
| 241 | 49 | `static void run() throws Exception` |  |
| 292 | 8 | `static GameFiles windowedFiles()` | The same windowed, scratch-only profile for the played and unplayed cities. |
| 302 | 14 | `static void unmeasuredFood() throws Exception` | newGame has no retail reading. |
| 318 | 14 | `static void found(int months) throws Exception` | The playtest's young town, this many months on, in a window of its own. |
| 334 | 4 | `static void young() throws Exception` | The young town, founded again where there is none or it has grown. |
| 339 | 1 | **type** `interface Work` |  |
| 339 | 1 | `void run() throws Exception` _(in PolicyPagesCheck.Work)_ |  |
| 342 | 9 | `static void quietly(Work work) throws Exception` | What the model prints while a month is played is kept out of the check's. |
| 352 | 1 | `static void month() throws Exception` |  |
| 355 | 1 | `static void change(Runnable r) throws Exception` | The model changed by its own hand, and the page drawn. |
| 358 | 10 | `static String land(Work door) throws Exception` | Where Policy stands after a door is worked, or what the door threw. |
| 369 | 3 | `static void section(int n, String title)` |  |

### 1. every door (lines 373-473)

| line | len | member | says |
|---:|---:|---|---|
| 375 | 93 | `static void doors() throws Exception` |  |
| 470 | 3 | `static boolean pathOk(List<String> crumbs, String area, String page)` | The path line of an area: Policy, the area and, past the first page of Taxes, the page. |

### 2. it fits (lines 474-551)

| line | len | member | says |
|---:|---:|---|---|
| 477 | 8 | `static List<String[]> pages()` | Every Policy page the screen has: the hub (null, null), then each area's pages and each old door's. |
| 486 | 1 | `static String name(String[] page)` |  |
| 488 | 27 | `static void fits() throws Exception` |  |
| 517 | 25 | `static void passOver(String city, List<String[]> pages) throws Exception` | Every page at both window sizes, each opened by a door from a page scrolled down: its fit, and its scroll at the top. |
| 544 | 7 | `static boolean scrollAway() throws Exception` | The page on show scrolled half way down its run, where it has one; whether it stands off its top. |

### 3. the hub (lines 552-864)

| line | len | member | says |
|---:|---:|---|---|
| 555 | 3 | `static int rank(String tone)` | What a tone sorts by in the hub's list: bad first, then amber, then the rest. |
| 559 | 4 | `static NeedView find(List<NeedView> needs, String area, String sentenceStarts)` |  |
| 565 | 6 | `static int shutOut()` | How many of the sectors cannot borrow, as BusinessDebtManager says it. |
| 572 | 18 | `static void hub() throws Exception` |  |
| 592 | 18 | `static void order(String state, List<NeedView> needs)` | The rows before the quiet line's, bad before amber before the rest: the screen's own sort, and bad rows before amber. |
| 612 | 27 | `static void figures(String state) throws Exception` | Every figure the hub's rows say is what the getter says, called here; and the rows that the getters call for are there and no others. |
| 641 | 23 | `static void tileFigures(String state) throws Exception` | Each tile's headline figure is the getter's, called here, and drawn. |
| 666 | 12 | `static void badges(String state) throws Exception` | Each tile's badge counts the needs that name its area, in the worst one's colour, and the page draws it. |
| 680 | 46 | `static void food() throws Exception` | FOOD, caused from both sides: the shelf's price multiplied and no food help (hungry), and the price back with all the help (fed). |
| 728 | 43 | `static void shutOutOfBorrowing() throws Exception` | One sector shut out of borrowing makes the row with figure 1, two make it 2 as ONE row, none no row. |
| 773 | 15 | `static void creditRecordShown(String state, Map<String, Integer> record) throws Exception` | The real town's bans remain visible before and after a controlled zero/one/two-ban fixture. |
| 790 | 17 | `static void tilesMove() throws Exception` | The tiles' figures move with the getters: the floor moved by its setter and a promise by its, a month played. |
| 812 | 49 | `static void decisions() throws Exception` | The latest decisions: three made through the tray's Apply, a month apart, and one that is not Policy's after them. |

### 4. Taxes (lines 865-1220)

| line | len | member | says |
|---:|---:|---|---|
| 867 | 1 | `static TaxPolicy policy()` |  |
| 869 | 1 | `static SalesTaxLedger ledger()` |  |
| 872 | 4 | `static double[] booked()` | The four taxes last month, profit, sales, wage, property, as NationalAccounts booked them. |
| 878 | 4 | `static String readingOf(List<TaxRowView> rows, String tax)` | What a row of YOUR TAXES reads, by its tax, or null when it is not drawn. |
| 884 | 4 | `static TaxRowView rowOf(List<TaxRowView> rows, String tax)` | ...and that row itself. |
| 895 | 78 | `static void togetherKeepsGaps(String city, TaxPolicy policy) throws Exception` | WGB1, section 4 (Jerus, 2026-12-14, desk chat, three pictures: "see the bug where if you modify one then move all three?"): all three at one rate, Sales raised three steps, then + on the three together put all three a... |
| 975 | 11 | `static void checkTaxPreview(String what, TaxPolicy expected) throws Exception` | Read the actual figures beside each effect, independently of the chips, tray and reading. |
| 987 | 6 | `static void checkEffect(String what, String label, double amount) throws Exception` |  |
| 994 | 1 | `static boolean near(double a, double c)` |  |
| 997 | 6 | `static List<Sector> inRefund()` | The sectors in refund on the sales tax, by the ledger. |
| 1004 | 22 | `static void taxes() throws Exception` |  |
| 1028 | 32 | `static void fitsTaxes(String city) throws Exception` | The one page and its sub-pages in the panel at both windows: nothing past its side, cut short or over other words. |
| 1062 | 157 | `static void taxesPage(String city) throws Exception` | The head, the alarm, the take, the rates and the duties. |

### 5. Wages (lines 1221-1638)

| line | len | member | says |
|---:|---:|---|---|
| 1224 | 10 | `static void grow() throws Exception` | The city grown to millions (section 2's and 4's): the buildings multiplied and a month played. |
| 1236 | 10 | `static void fitsPanel(String city, String area, String page) throws Exception` | Wages' floor and Credit's page in the panel at both windows, nothing past its side, cut short or over other words. |
| 1247 | 14 | `static void wages() throws Exception` |  |
| 1263 | 7 | `static List<String> zoneNameFaults(List<PolicyBench.ZoneView> zones)` | Each zone whose name is cut, drawn past its zone or hidden with no tooltip of it (REV-WGB1): empty when every name is whole or tipped. |
| 1275 | 17 | `static void narrowZones() throws Exception` | A zone too narrow for its name (REV-WGB1): with the going rate the line's highest mark, the zone past it is a ninth of the line, under 60 px at 560, and "binds when hands are short" does not fit. |
| 1298 | 32 | `static void datedWages(String city) throws Exception` | Wages drawn where the floor as set and the floor the month strikes read apart (REV-WGB1): the floor tied to the average wage and applied at it, so the month strikes it at most MAX_TIE_SHARE of the average. |
| 1337 | 41 | `static void oldDoors() throws Exception` | The ladder left Wages for Services > Education > After school (UX20), Money's Bank rules are Credit's, Money's policy rate and reform are The dials' (UX22), and Money's currency page is an old door still. |
| 1380 | 4 | `static PolicyBench.SliderView sliderOf(List<PolicyBench.SliderView> all, double min, double max, double step, double value)` | One slider of the page with these ends and this step, its reading and value. |
| 1385 | 4 | `static PolicyBench.LineView lineOf(List<PolicyBench.LineView> lines, String id)` |  |
| 1391 | 6 | `static boolean markIs(PolicyBench.LineView line, String starts, double value)` | A mark of a line read against its getter: its value, and its tick where the line's scale puts it (to a pixel). |
| 1399 | 4 | `static boolean meet(PolicyBench.MarkView a, PolicyBench.MarkView b)` | Two names' boxes meet: they share some area (a row's foot touching the next row's head does not). |
| 1408 | 22 | `static List<String> nameFaults(List<PolicyBench.MarkView> marks)` | What is wrong with a line's names as laid out (WGB1), empty when nothing: two drawn names whose boxes meet, two in one row nearer than the line's gap, more rows than the line holds, a name not drawn that its tick's to... |
| 1432 | 5 | `static List<int[]> orders(int n)` | Every order of 0..n-1. |
| 1438 | 11 | `static void permute(int[] a, int k, List<int[]> out)` |  |
| 1451 | 4 | `static List<PolicyBench.MarkView> laid(String[] words, double[] at, int[] order, double max, double width) throws Exception` | The wage line's five names at these values, given in this order, laid on its own line at this width, the knob at the first given (REV-WGB1: as the page's lines carry one). |
| 1457 | 5 | `static double[] valuesIn(double[] at, int[] order)` | The values in this order, and the names the wage line gives them. |
| 1463 | 5 | `static String[] namesIn(String[] words, double[] at, int[] order)` |  |
| 1477 | 62 | `static void namesApart() throws Exception` | THE LINE'S NAMES APART (WGB1, Jerus's screenshot 2026-12-14: "unskilled $20" and "going rate $22" on top of each other). |
| 1540 | 98 | `static void wagesPage(String city) throws Exception` |  |

### 6. Credit (lines 1639-2306)

| line | len | member | says |
|---:|---:|---|---|
| 1641 | 11 | `static void credit() throws Exception` |  |
| 1654 | 4 | `static void dialOnPage(String city, String name, double min, double max, double step, double value, String reading) throws Exce...` | The dial's Ladder on the page: its ends, step and reading the dial's, standing where the model has the rule. |
| 1659 | 53 | `static void creditPage(String city) throws Exception` |  |
| 1714 | 24 | `static void bindingCaused() throws Exception` | CAUSED from both sides: move the laws on the scratch city and the amber follows Bank's own answer; a minimum far under the bank does nothing. |
| 1739 | 89 | `static void whoPays(String city) throws Exception` | Who pays on each tax. |
| 1836 | 81 | `static void ownRate(String city) throws Exception` | The way to each tax and its own rate (TXS1), in the panel: each row’s "By sector ›" opens Who pays on that tax and is marked while it is open; Who pays has the tax's city rate on top; a sector's own dial reads the rat... |
| 1924 | 186 | `static void stagedAcross(String city) throws Exception` | What is staged on a tax's two places is one list (REV-TXS1-B, five a player would meet): the tray names and Apply sets every move whether its row is drawn or not - the panel laid wide, Who pays switched to another tax... |
| 2112 | 4 | `static void openOwn(Sector s) throws Exception` | A sector's row on Who pays opened, if it is not open already (a press shuts an open one). |
| 2117 | 9 | `static void checkRefundAmounts(String city, List<RowView> rows, List<Sector> owed)` |  |
| 2128 | 30 | `static void billAndEstimate(String city) throws Exception` | Use the booked totals even after Apply changes the rate before the next month. |
| 2160 | 39 | `static void holdBandAcrossMonth() throws Exception` | Use the existing growth month. |
| 2200 | 20 | `static void checkBand(String when, WageBand band, double offset, boolean open) throws Exception` |  |
| 2222 | 47 | `static void changingGroups(String city) throws Exception` | A new ledger month puts one open row into refunds and a different, held dial into zero payments. |
| 2271 | 35 | `static void refundCaused(String city) throws Exception` | The refund alarm caused from both sides through the ledger's own calls: its month cleared (no sector in refund), then one sector's input tax past its sales. |

### 7. Transfers (lines 2307-2785)

| line | len | member | says |
|---:|---:|---|---|
| 2326 | 18 | `static void promises() throws Exception` |  |
| 2352 | 15 | `static void fitsPromises(String city, boolean subPages) throws Exception` | The list's page in the panel at both windows and, `subPages`, each of its six sub-pages docked beside it, and the list again with the flow: nothing past its side, cut short or over other words. |
| 2369 | 42 | `static int expectedLevel(String key) throws Exception` | What the alarm that colours a promise's row says, from the model's own lines and not the row's. |
| 2413 | 8 | `static List<String> expectedOrder() throws Exception` | The order the model's own levels and costs make of the six, worst first. |
| 2423 | 75 | `static void promisesList(String city) throws Exception` | By whom: six rows worst first by the level of the alarm each is coloured by, each its words, dials and cost, each a door to its sub-page. |
| 2500 | 5 | `static int protectionAt(String words, String protection)` | Where the exact protection fragment begins: one protected sector cannot match the tail of eleven. |
| 2507 | 17 | `static void payslip(String city) throws Exception` | What a payslip loses: the card moved here from Taxes' Wage page, the wage tax and the three premiums, each a door. |
| 2526 | 32 | `static void subPages(String city) throws Exception` | Each sub-page: today's page kept, the outcome first, in the panel with no code in its words; each old name lands on it. |
| 2560 | 71 | `static void eiSaysWhich() throws Exception` | Checks to settle 6: the EI dial says it is today's claimants at today's cheque; the cover and the row say it is last month's books. |
| 2633 | 10 | `static Unemployment insuredLayoff(double lost, double wage, double rate)` | OutsideCheck's native job-loss cause: filled insured posts exist, then close; no cohort is assigned by hand. |
| 2645 | 55 | `static void promisesFlow(String city) throws Exception` | The money: the flow, last month's books; the nodes are the Sankey's, the zeros are on the line under it and have no node, the head is the three figures, every door opens its page. |
| 2702 | 52 | `static void hungerMovesTheOrder() throws Exception` | CAUSED: price the town out of a basket and the hungry row is red and first; feed it and its level and place move with the alarm. |
| 2756 | 29 | `static void premiumsRaised() throws Exception` | CAUSED: raise the pension contribution and the health premium to their tops and a month on the premiums are a node of the flow (the health premium pays care) and no longer a zero; what they raised past what their prom... |

### 9. Who pays and a promise's page, docked beside the panel (UX23, slice 18) (lines 2786-2908)

| line | len | member | says |
|---:|---:|---|---|
| 2788 | 8 | `static void docked() throws Exception` |  |
| 2797 | 6 | `static void dockedPages(String city) throws Exception` |  |
| 2805 | 47 | `static void whoPaysDocked(String city) throws Exception` | Who pays in the panel docks beside it; the × and Wide. |
| 2854 | 5 | `static void words(String label, String mode, String at, List<String> path, List<String> wanted) throws Exception` | A page laid wide: no dock, the path as given, and the words on the page. |
| 2861 | 47 | `static void promiseDocked(String city, String[] sub) throws Exception` | One promise's page in the panel: docked beside the list by whom with its row open, from the outcome; the ×; Wide. |

### 8. Research (lines 2909-3144)

| line | len | member | says |
|---:|---:|---|---|
| 2930 | 21 | `static void research() throws Exception` |  |
| 2953 | 13 | `static void foundResearch() throws Exception` | The town the page is about when research has something to find: ResearchViewCheck's 1900 town, in a window of its own (the next section founds the young town again). |
| 2968 | 4 | `static void fitsResearch(String city) throws Exception` | The page in the panel at both windows: nothing past its side, cut short or over other words. |
| 2974 | 10 | `static void oldNames(String city) throws Exception` | Each old name of the area's pages lands on the one page, Policy > Research. |
| 2986 | 3 | `static PolicyBench.FieldCard cardOf(String field) throws Exception` | The card of a field on the page on show, or null where it is not drawn. |
| 2991 | 3 | `static String touchesShown(Entry e)` | What a field's problem touches as the page words it: research.json's text with a study's code left out. |
| 2996 | 96 | `static void researchPage(String city) throws Exception` | The page as drawn against the model, the city as it stands: the alarm, the ways in, each field's problems and levers, the lanes. |
| 3098 | 46 | `static void researchCaused() throws Exception` | CAUSED, both sides, on the town founded the 1900 way (its founding faculty host engineering and medicine, no school hosts business or law): a grant set in a field no school hosts is drawn shut with its why, and a scho... |

### 10. the staged tray in the panel (TXS1-T) (lines 3145-3317)

| line | len | member | says |
|---:|---:|---|---|
| 3157 | 16 | `static void trays() throws Exception` | One change staged on each page whose dials batch - Taxes, Transfers > Schools and a zone's page of the Land office's Zoning here, Research at section 8's end, where the 1900 town has a grant to stage - in the panel at... |
| 3179 | 18 | `static void trayOn(String name, String area, String page, boolean wideToo, double[] window) throws Exception` | One change staged on the page, in the panel at a window and, `wideToo`, laid wide: the tray lists it, and trayAsserts. |
| 3203 | 9 | `static void trayAsserts(String where, boolean stacked) throws Exception` | The tray as it stands: nothing of it or of its page column past either side (PolicyBench.trayFaults), none of its words cut short, no two of its parts - words, (i)s, chips, bars, buttons - over each other; THE BUDGET ... |
| 3218 | 38 | `static void trayOfMany() throws Exception` | Every sector's property rate staged a step on Who pays > Property, in the panel at the laptop's window: the tray shows the newest Pieces.TRAY_CHIPS_SHOWN and one chip for the earlier ones, and THE BUDGET, Apply and Di... |
| 3264 | 35 | `static void trayFold(String where, Map<String, Double> all) throws Exception` | The earlier changes' fold (REV-TXS1-T delta 2), on the pile staged: pressed, it opens on each of them in the order moved, the tray as trayAsserts has it with Apply in the window; scrolled to its foot, its last change ... |
| 3301 | 3 | `static List<String> trayWordsAsChips() throws Exception` | The tray's list of changes as its chips' words read (the bench's chip words, quotes aside). |
| 3306 | 11 | `static String stageOne() throws Exception` | The page's first dial with room for a step, staged a step up (down at its top); its key, or null with no such dial. |

