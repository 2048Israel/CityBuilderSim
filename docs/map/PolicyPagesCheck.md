# PolicyPagesCheck.java - 2,182 lines · 81 methods · 25 constants · harnesses

`ham/citybuildersim/PolicyPagesCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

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
>      policy has it; Unlink gives three dials, each its base Lever, and Link one; the refund alarm's figure is SalesTaxLedger.totalRefunded()
>      and it is absent when nothing is in refund; Who pays: paid - refunded = net, its rows' figures the ledger's getNet, the refund rows
>      exactly the sectors in refund, every tax carrying Icons.ofTax's path and every sector Icons.ofSector's; each old name (Everything,
>      Profit, Sales, Wage, Property, Fuel, Port dues) lands on its home.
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
>      follows Bank.leverageBinds(); Money > Bank rules lands on it.
> 
>   7. PROMISES (the sixth slice). One page, Policy > Promises, and its six sub-pages (today's Pensions, Out of work, Food, Health, Schools and
>      Subsidies, each starting from its outcome) in the panel at both windows in both cities with nothing cut; a switch, By whom and The
>      money, drawn one way whether chosen or not. By whom: six rows WORST FIRST by the level of the alarm the colour comes from (the hub's
>      own lines, CityNeeds), then by cost - CAUSED: price the town out of a basket and the hungry row is red and first, feed it and the
>      level and the order move - each row its words, the dial that keeps the promise with its value and its cost, which is PromisesFlow's
> ... (24 more lines in the source)

**Uses:** [Money](Money.md) (136), [PolicyBench](PolicyBench.md) (104), [PromisesFlow](PromisesFlow.md) (48), [ResearchView](ResearchView.md) (28), [CityNeeds](CityNeeds.md) (25), [BankRules](BankRules.md) (24), [TaxPolicy](TaxPolicy.md) (20), [MoneyBench](MoneyBench.md) (19), [DecisionLog](DecisionLog.md) (17), [ResearchCatalog](ResearchCatalog.md) (17), [Icons](Icons.md) (16), [Sector](Sector.md) (13), [FloorView](FloorView.md) (13), [Formats](Formats.md) (10), [Unemployment](Unemployment.md) (9), [Sectors](Sectors.md) (8), [Pieces](Pieces.md) (6), [CreditRules](CreditRules.md) (6), [GamePrefs](GamePrefs.md) (4), [RendererBench](RendererBench.md) (3), [LongPlaytest](LongPlaytest.md) (3), [BuildingManager](BuildingManager.md) (3), [BuildingsStacks](BuildingsStacks.md) (3), [MoneyPagesCheck](MoneyPagesCheck.md) (3), [BusinessDebtManager](BusinessDebtManager.md) (3), [PolicyPreview](PolicyPreview.md) (3), [LabourMarket](LabourMarket.md) (3), [SalesTaxLedger](SalesTaxLedger.md) (3), [ResearchViewCheck](ResearchViewCheck.md) (3), [Research](Research.md) (3)... and 14 more

## Sections

| line | section |
|---:|---|
| 322 | 1. every door |
| 423 | 2. it fits |
| 501 | 3. the hub |
| 807 | 4. Taxes |
| 1008 | 5. Wages |
| 1191 | 6. Credit |
| 1395 | 7. Promises |
| 1839 | 9. Who pays and a promise's page, docked beside the panel (UX23, slice 18) |
| 1949 | 8. Research |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 129 | `PolicyPagesCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 132 | `PolicyPagesCheck.MONTHS` | `14, MOST = 60` | How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). |
| 135 | `PolicyPagesCheck.SHOWN` | `4` | How many of a page's faults a failing line prints. |
| 138 | `PolicyPagesCheck.FIVE` | `List.of("Taxes", "Wages", "Credit", "Promises", "Research")` | The areas Policy ends with, in order: the hub's tiles and the head's chips. |
| 145 | `PolicyPagesCheck.NOT_YET_REDRAWN` | `Set.of()` | The areas whose pages are not yet redrawn for the panel (UX23 puts every area of the five in it): a slice of the batch redraws each and takes its area out of this list (Research was the last: none is left). |
| 148 | `PolicyPagesCheck.OLD_DOORS` | `List.of("Money")` | The areas that have no tile and are reachable only by their old doors until the batches that draw them elsewhere land: Money's (Zoning left for the Land office with UX21). |
| 151 | `PolicyPagesCheck.ZONING_AT` | `"Zoning/The ground"` | Where Zoning's two old names, the ground's and the forest law's, land since UX21, as PolicyBench.landAt() says: the Land office's Zoning tab on its ground (the forest law is on that page there). |
| 154 | `PolicyPagesCheck.TODAYS` | `List.of(new String[] { "Taxes", "Everything", "Profit", "Sales", "Wage", "Pro...` | TODAY's doors: every (area, page) name Policy had before UX23 (pagesOf on main), a row an area, its name first - the old doors' list, kept as it was. |
| 163 | `PolicyPagesCheck.MOVED_FROM` | `{ "Money", "Bank rules" }, MOVED_TO = { "Credit", "Bank rules" }` | The one name that has moved to another area: Money's Bank rules page, which is Credit's now. |
| 166 | `PolicyPagesCheck.TAX_HOMES` | `Map.of("Everything", new String[] { "Taxes", null }, "Profit", new String[] {...` | Taxes' old names and where each lands, as page and the tax Who pays opens on (null: none): the seven tabs are one page and its sub-pages. |
| 176 | `PolicyPagesCheck.PRICE_UP` | `20` | What a shelf's price is multiplied by to price the town out of a basket (HungerCheck's), and the most months the town is then played to be fed again. |
| 177 | `PolicyPagesCheck.MOST_MONTHS_FED` | `8` |  |
| 180 | `PolicyPagesCheck.BAN_MONTHS` | `12` | How many months a sector shut out of borrowing is shut for in the fixture (a default's ban). |
| 183 | `PolicyPagesCheck.EI_POSTS_LOST` | `100` | Insured posts closed by the native EI fixture, as in OutsideCheck's job-loss section. |
| 751 | `PolicyPagesCheck.POLICY_KINDS` | `Set.of(DecisionLog.TAX, DecisionLog.PROMISE, DecisionLog.CENTRAL_BANK, Decisi...` | The decision kinds the hub's card lists: the kinds Policy's own dials make. |
| 805 | `PolicyPagesCheck.HISTORY_AWAY` | `12` | How many months of the history's first year the chart is put to show before a decision's door is pressed. |
| 1398 | `PolicyPagesCheck.SUB_PAGES` | `{ { "Pensions", "THE PENSION COVER", "WHAT WORKERS PAY IN" }, { "Out of work"...` | Promises' six sub-pages by the names today's pages have, each with the heading of its outcome card and of the first card after it: the outcome comes first. |
| 1407 | `PolicyPagesCheck.ROW_ICONS` | `Map.of(PromisesFlow.HUNGRY, Icons.FOOD, PromisesFlow.SENIORS, Icons.CANE, Pro...` | The icon each promise's row wears. |
| 1412 | `PolicyPagesCheck.CODE` | `java.util.regex.Pattern.compile("\\(\\p{Upper}\\)\|\\bQ\\d+\\b")` | What a code looks like in player text: a letter in brackets, or a question number. |
| 1952 | `PolicyPagesCheck.FIELD_ICONS` | `Map.of(ResearchCatalog.Field.ENGINEERING, Icons.GEAR, ResearchCatalog.Field.M...` | The icon each field wears on its card: the icons that exist (none is new). |
| 1956 | `PolicyPagesCheck.ANY_CODE` | `java.util.regex.Pattern.compile("\\b[A-Z]{1,2}\\d{1,3}\\b\|\\(\\p{Upper}\\)")` | What a study's code looks like anywhere in the page's words: letters and a number ("M4", "PE12", "Q16") or a letter in brackets. |
| 1959 | `PolicyPagesCheck.CODE_NOTE` | `java.util.regex.Pattern.compile("\\s*\\([^()]*\\b[A-Z]{1,2}\\d+\\b[^()]*\\)")` | A parenthesis of research.json's notes that names a study's code: the words the page shows have it left out. |
| 1962 | `PolicyPagesCheck.SHUT_WHY` | `"until a school hosts the field"` | What a shut grant says under its dial, in the brief's words. |
| 1965 | `PolicyPagesCheck.MEDICINE_FIND` | `"PM2"` | The month's find the lane is caused by: insulin, a medicine entry that history dates in 1922 (the young town has no medicine find). |
| 1968 | `PolicyPagesCheck.YOUNG` | `"the young town", MILLIONS = "a city of millions", T1900 = "the town founded ...` | The town of one name for each city the page is drawn in: the young town is founded the default way, the 1900 town the way research is for. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 116 | `static int fails` |  |
| 117 | `static int asserted` |  |
| 118 | `static PrintStream out` |  |
| 185 | `static Game g` |  |
| 186 | `static PolicyBench b` |  |
| 189 | `static boolean grown` | Whether the town on show is the city of millions, and not the young town. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 114 | 2069 | **type** `public class PolicyPagesCheck` | The Policy tab holds in the window: every door lands where the thing is, every page fits, and the hub says what the model holds and no other (ui/PolicyScreen, ui/PolicyBench). |
| 120 | 1 | `static void check(String label, boolean ok)` |  |
| 122 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 191 | 20 | `public static void main(String[] args) throws Exception` |  |
| 212 | 4 | `static boolean runs(int section)` |  |
| 217 | 44 | `static void run() throws Exception` |  |
| 263 | 18 | `static void found(int months) throws Exception` | The playtest's young town, this many months on, in a window of its own. |
| 283 | 4 | `static void young() throws Exception` | The young town, founded again where there is none or it has grown. |
| 288 | 1 | **type** `interface Work` |  |
| 288 | 1 | `void run() throws Exception` _(in PolicyPagesCheck.Work)_ |  |
| 291 | 9 | `static void quietly(Work work) throws Exception` | What the model prints while a month is played is kept out of the check's. |
| 301 | 1 | `static void month() throws Exception` |  |
| 304 | 1 | `static void change(Runnable r) throws Exception` | The model changed by its own hand, and the page drawn. |
| 307 | 10 | `static String land(Work door) throws Exception` | Where Policy stands after a door is worked, or what the door threw. |
| 318 | 3 | `static void section(int n, String title)` |  |

### 1. every door (lines 322-422)

| line | len | member | says |
|---:|---:|---|---|
| 324 | 93 | `static void doors() throws Exception` |  |
| 419 | 3 | `static boolean pathOk(List<String> crumbs, String area, String page)` | The path line of an area: Policy, the area and, past the first page of Taxes, the page. |

### 2. it fits (lines 423-500)

| line | len | member | says |
|---:|---:|---|---|
| 426 | 8 | `static List<String[]> pages()` | Every Policy page the screen has: the hub (null, null), then each area's pages and each old door's. |
| 435 | 1 | `static String name(String[] page)` |  |
| 437 | 27 | `static void fits() throws Exception` |  |
| 466 | 25 | `static void passOver(String city, List<String[]> pages) throws Exception` | Every page at both window sizes, each opened by a door from a page scrolled down: its fit, and its scroll at the top. |
| 493 | 7 | `static boolean scrollAway() throws Exception` | The page on show scrolled half way down its run, where it has one; whether it stands off its top. |

### 3. the hub (lines 501-806)

| line | len | member | says |
|---:|---:|---|---|
| 504 | 3 | `static int rank(String tone)` | What a tone sorts by in the hub's list: bad first, then amber, then the rest. |
| 508 | 4 | `static NeedView find(List<NeedView> needs, String area, String sentenceStarts)` |  |
| 514 | 6 | `static int shutOut()` | How many of the sectors cannot borrow, as BusinessDebtManager says it. |
| 521 | 18 | `static void hub() throws Exception` |  |
| 541 | 18 | `static void order(String state, List<NeedView> needs)` | The rows before the quiet line's, bad before amber before the rest: the screen's own sort, and bad rows before amber. |
| 561 | 27 | `static void figures(String state) throws Exception` | Every figure the hub's rows say is what the getter says, called here; and the rows that the getters call for are there and no others. |
| 590 | 16 | `static void tileFigures(String state) throws Exception` | Each tile's headline figure is the getter's, called here, and drawn. |
| 608 | 12 | `static void badges(String state) throws Exception` | Each tile's badge counts the needs that name its area, in the worst one's colour, and the page draws it. |
| 622 | 46 | `static void food() throws Exception` | FOOD, caused from both sides: the shelf's price multiplied and no food help (hungry), and the price back with all the help (fed). |
| 670 | 43 | `static void shutOutOfBorrowing() throws Exception` | One sector shut out of borrowing makes the row with figure 1, two make it 2 as ONE row, none no row. |
| 715 | 15 | `static void creditRecordShown(String state, Map<String, Integer> record) throws Exception` | The real town's bans remain visible before and after a controlled zero/one/two-ban fixture. |
| 732 | 17 | `static void tilesMove() throws Exception` | The tiles' figures move with the getters: the floor moved by its setter and a promise by its, a month played. |
| 754 | 49 | `static void decisions() throws Exception` | The latest decisions: three made through the tray's Apply, a month apart, and one that is not Policy's after them. |

### 4. Taxes (lines 807-1007)

| line | len | member | says |
|---:|---:|---|---|
| 809 | 1 | `static TaxPolicy policy()` |  |
| 811 | 1 | `static SalesTaxLedger ledger()` |  |
| 814 | 4 | `static double[] booked()` | The four taxes last month, profit, sales, wage, property, as NationalAccounts booked them. |
| 819 | 1 | `static boolean near(double a, double c)` |  |
| 822 | 6 | `static List<Sector> inRefund()` | The sectors in refund on the sales tax, by the ledger. |
| 829 | 24 | `static void taxes() throws Exception` |  |
| 855 | 30 | `static void fitsTaxes(String city) throws Exception` | The one page and its sub-pages in the panel at both windows: nothing past its side, cut short or over other words. |
| 887 | 119 | `static void taxesPage(String city) throws Exception` | The head, the alarm, the take, the rates and the duties. |

### 5. Wages (lines 1008-1190)

| line | len | member | says |
|---:|---:|---|---|
| 1011 | 10 | `static void grow() throws Exception` | The city grown to millions (section 2's and 4's): the buildings multiplied and a month played. |
| 1023 | 10 | `static void fitsPanel(String city, String area, String page) throws Exception` | Wages' floor and Credit's page in the panel at both windows, nothing past its side, cut short or over other words. |
| 1034 | 11 | `static void wages() throws Exception` |  |
| 1052 | 37 | `static void oldDoors() throws Exception` | The ladder left Wages for Services > Education > After school (UX20), Money's Bank rules are Credit's, Money's policy rate and reform are The dials' (UX22), and Money's currency page is an old door still. |
| 1091 | 4 | `static PolicyBench.SliderView sliderOf(List<PolicyBench.SliderView> all, double min, double max, double step, double value)` | One slider of the page with these ends and this step, its reading and value. |
| 1096 | 4 | `static PolicyBench.LineView lineOf(List<PolicyBench.LineView> lines, String id)` |  |
| 1102 | 6 | `static boolean markIs(PolicyBench.LineView line, String starts, double value)` | A mark of a line read against its getter: its value, and its tick where the line's scale puts it (to a pixel). |
| 1109 | 81 | `static void wagesPage(String city) throws Exception` |  |

### 6. Credit (lines 1191-1394)

| line | len | member | says |
|---:|---:|---|---|
| 1193 | 11 | `static void credit() throws Exception` |  |
| 1206 | 4 | `static void dialOnPage(String city, String name, double min, double max, double step, double value, String reading) throws Exce...` | The dial's Ladder on the page: its ends, step and reading the dial's, standing where the model has the rule. |
| 1211 | 51 | `static void creditPage(String city) throws Exception` |  |
| 1264 | 24 | `static void bindingCaused() throws Exception` | CAUSED from both sides: move the laws on the scratch city and the amber follows Bank's own answer; a minimum far under the bank does nothing. |
| 1289 | 77 | `static void whoPays(String city) throws Exception` | Who pays on each tax. |
| 1368 | 26 | `static void refundCaused(String city) throws Exception` | The refund alarm caused from both sides through the ledger's own calls: its month cleared (no sector in refund), then one sector's input tax past its sales. |

### 7. Promises (lines 1395-1838)

| line | len | member | says |
|---:|---:|---|---|
| 1414 | 18 | `static void promises() throws Exception` |  |
| 1434 | 14 | `static void fitsPromises(String city) throws Exception` | The list's page and every sub-page in the panel at both windows, and the list again with the flow: nothing past its side, cut short or over other words. |
| 1450 | 42 | `static int expectedLevel(String key) throws Exception` | What the alarm that colours a promise's row says, from the model's own lines and not the row's. |
| 1494 | 8 | `static List<String> expectedOrder() throws Exception` | The order the model's own levels and costs make of the six, worst first. |
| 1504 | 66 | `static void promisesList(String city) throws Exception` | By whom: six rows worst first by the level of the alarm each is coloured by, each its words, dials and cost, each a door to its sub-page. |
| 1572 | 5 | `static int protectionAt(String words, String protection)` | Where the exact protection fragment begins: one protected sector cannot match the tail of eleven. |
| 1579 | 16 | `static void payslip(String city) throws Exception` | What a payslip loses: the card moved here from Taxes' Wage page, the wage tax and the three premiums, each a door. |
| 1597 | 16 | `static void subPages(String city) throws Exception` | Each sub-page: today's page kept, the outcome first, in the panel with no code in its words; each old name lands on it. |
| 1615 | 71 | `static void eiSaysWhich() throws Exception` | Checks to settle 6: the EI dial says it is today's claimants at today's cheque; the cover and the row say it is last month's books. |
| 1688 | 10 | `static Unemployment insuredLayoff(double lost, double wage, double rate)` | OutsideCheck's native job-loss cause: filled insured posts exist, then close; no cohort is assigned by hand. |
| 1700 | 53 | `static void promisesFlow(String city) throws Exception` | The money: the flow, last month's books; the nodes are the Sankey's, the zeros are on the line under it and have no node, the head is the three figures, every door opens its page. |
| 1755 | 52 | `static void hungerMovesTheOrder() throws Exception` | CAUSED: price the town out of a basket and the hungry row is red and first; feed it and its level and place move with the alarm. |
| 1809 | 29 | `static void premiumsRaised() throws Exception` | CAUSED: raise the pension contribution and the health premium to their tops and a month on the premiums are a node of the flow (the health premium pays care) and no longer a zero; what they raised past what their prom... |

### 9. Who pays and a promise's page, docked beside the panel (UX23, slice 18) (lines 1839-1948)

| line | len | member | says |
|---:|---:|---|---|
| 1841 | 8 | `static void docked() throws Exception` |  |
| 1850 | 6 | `static void dockedPages(String city) throws Exception` |  |
| 1858 | 42 | `static void whoPaysDocked(String city) throws Exception` | Who pays in the panel docks beside it; the × and Wide. |
| 1902 | 5 | `static void words(String label, String mode, String at, List<String> path, List<String> wanted) throws Exception` | A page laid wide: no dock, the path as given, and the words on the page. |
| 1909 | 39 | `static void promiseDocked(String city, String[] sub) throws Exception` | One promise's page in the panel: docked beside the list by whom with its row open, from the outcome; the ×; Wide. |

### 8. Research (lines 1949-2182)

| line | len | member | says |
|---:|---:|---|---|
| 1970 | 21 | `static void research() throws Exception` |  |
| 1993 | 13 | `static void foundResearch() throws Exception` | The town the page is about when research has something to find: ResearchViewCheck's 1900 town, in a window of its own (the next section founds the young town again). |
| 2008 | 4 | `static void fitsResearch(String city) throws Exception` | The page in the panel at both windows: nothing past its side, cut short or over other words. |
| 2014 | 10 | `static void oldNames(String city) throws Exception` | Each old name of the area's pages lands on the one page, Policy > Research. |
| 2026 | 3 | `static PolicyBench.FieldCard cardOf(String field) throws Exception` | The card of a field on the page on show, or null where it is not drawn. |
| 2031 | 3 | `static String touchesShown(Entry e)` | What a field's problem touches as the page words it: research.json's text with a study's code left out. |
| 2036 | 96 | `static void researchPage(String city) throws Exception` | The page as drawn against the model, the city as it stands: the alarm, the ways in, each field's problems and levers, the lanes. |
| 2138 | 44 | `static void researchCaused() throws Exception` | CAUSED, both sides, on the town founded the 1900 way (its founding faculty host engineering and medicine, no school hosts business or law): a grant set in a field no school hosts is drawn shut with its why, and a scho... |

