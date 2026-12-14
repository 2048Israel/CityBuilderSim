# PolicyPagesCheck.java - 2,378 lines · 88 methods · 26 constants · harnesses

`ham/citybuildersim/PolicyPagesCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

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
>   7. PROMISES (the sixth slice). One page, Policy > Promises, in the panel at both windows in both cities with nothing cut, and its six
>      sub-pages in the city of millions (the young town's are section 9's since TXS1-T); a switch, By whom and The
>      money, drawn one way whether chosen or not. By whom: six rows WORST FIRST by the level of the alarm the colour comes from (the hub's
>      own lines, CityNeeds), then by cost - CAUSED: price the town out of a basket and the hungry row is red and first, feed it and the
>      level and the order move - each row its words, the dial that keeps the promise with its value and its cost, which is PromisesFlow's
> ... (36 more lines in the source)

**Uses:** [Money](Money.md) (136), [PolicyBench](PolicyBench.md) (106), [PromisesFlow](PromisesFlow.md) (48), [ResearchView](ResearchView.md) (28), [CityNeeds](CityNeeds.md) (25), [BankRules](BankRules.md) (24), [Pieces](Pieces.md) (20), [TaxPolicy](TaxPolicy.md) (20), [MoneyBench](MoneyBench.md) (19), [DecisionLog](DecisionLog.md) (17), [ResearchCatalog](ResearchCatalog.md) (17), [Icons](Icons.md) (16), [Sector](Sector.md) (13), [FloorView](FloorView.md) (13), [Formats](Formats.md) (10), [Sectors](Sectors.md) (9), [Unemployment](Unemployment.md) (9), [CreditRules](CreditRules.md) (6), [GamePrefs](GamePrefs.md) (4), [RendererBench](RendererBench.md) (3), [LongPlaytest](LongPlaytest.md) (3), [BuildingManager](BuildingManager.md) (3), [BuildingsStacks](BuildingsStacks.md) (3), [MoneyPagesCheck](MoneyPagesCheck.md) (3), [BusinessDebtManager](BusinessDebtManager.md) (3), [PolicyPreview](PolicyPreview.md) (3), [LabourMarket](LabourMarket.md) (3), [SalesTaxLedger](SalesTaxLedger.md) (3), [ResearchViewCheck](ResearchViewCheck.md) (3), [Research](Research.md) (3)... and 15 more

## Sections

| line | section |
|---:|---|
| 338 | 1. every door |
| 439 | 2. it fits |
| 517 | 3. the hub |
| 823 | 4. Taxes |
| 1024 | 5. Wages |
| 1207 | 6. Credit |
| 1411 | 7. Promises |
| 1862 | 9. Who pays and a promise's page, docked beside the panel (UX23, slice 18) |
| 1972 | 8. Research |
| 2208 | 10. the staged tray in the panel (TXS1-T) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 141 | `PolicyPagesCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 144 | `PolicyPagesCheck.MONTHS` | `14, MOST = 60` | How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). |
| 147 | `PolicyPagesCheck.SHOWN` | `4` | How many of a page's faults a failing line prints. |
| 150 | `PolicyPagesCheck.FIVE` | `List.of("Taxes", "Wages", "Credit", "Promises", "Research")` | The areas Policy ends with, in order: the hub's tiles and the head's chips. |
| 157 | `PolicyPagesCheck.NOT_YET_REDRAWN` | `Set.of()` | The areas whose pages are not yet redrawn for the panel (UX23 puts every area of the five in it): a slice of the batch redraws each and takes its area out of this list (Research was the last: none is left). |
| 160 | `PolicyPagesCheck.OLD_DOORS` | `List.of("Money")` | The areas that have no tile and are reachable only by their old doors until the batches that draw them elsewhere land: Money's (Zoning left for the Land office with UX21). |
| 163 | `PolicyPagesCheck.ZONING_AT` | `"Zoning/The ground"` | Where Zoning's two old names, the ground's and the forest law's, land since UX21, as PolicyBench.landAt() says: the Land office's Zoning tab on its ground (the forest law is on that page there). |
| 166 | `PolicyPagesCheck.TODAYS` | `List.of(new String[] { "Taxes", "Everything", "Profit", "Sales", "Wage", "Pro...` | TODAY's doors: every (area, page) name Policy had before UX23 (pagesOf on main), a row an area, its name first - the old doors' list, kept as it was. |
| 175 | `PolicyPagesCheck.MOVED_FROM` | `{ "Money", "Bank rules" }, MOVED_TO = { "Credit", "Bank rules" }` | The one name that has moved to another area: Money's Bank rules page, which is Credit's now. |
| 178 | `PolicyPagesCheck.TAX_HOMES` | `Map.of("Everything", new String[] { "Taxes", null }, "Profit", new String[] {...` | Taxes' old names and where each lands, as page and the tax Who pays opens on (null: none): the seven tabs are one page and its sub-pages. |
| 188 | `PolicyPagesCheck.PRICE_UP` | `20` | What a shelf's price is multiplied by to price the town out of a basket (HungerCheck's), and the most months the town is then played to be fed again. |
| 189 | `PolicyPagesCheck.MOST_MONTHS_FED` | `8` |  |
| 192 | `PolicyPagesCheck.BAN_MONTHS` | `12` | How many months a sector shut out of borrowing is shut for in the fixture (a default's ban). |
| 195 | `PolicyPagesCheck.EI_POSTS_LOST` | `100` | Insured posts closed by the native EI fixture, as in OutsideCheck's job-loss section. |
| 767 | `PolicyPagesCheck.POLICY_KINDS` | `Set.of(DecisionLog.TAX, DecisionLog.PROMISE, DecisionLog.CENTRAL_BANK, Decisi...` | The decision kinds the hub's card lists: the kinds Policy's own dials make. |
| 821 | `PolicyPagesCheck.HISTORY_AWAY` | `12` | How many months of the history's first year the chart is put to show before a decision's door is pressed. |
| 1414 | `PolicyPagesCheck.SUB_PAGES` | `{ { "Pensions", "THE PENSION COVER", "WHAT WORKERS PAY IN" }, { "Out of work"...` | Promises' six sub-pages by the names today's pages have, each with the heading of its outcome card and of the first card after it: the outcome comes first. |
| 1423 | `PolicyPagesCheck.ROW_ICONS` | `Map.of(PromisesFlow.HUNGRY, Icons.FOOD, PromisesFlow.SENIORS, Icons.CANE, Pro...` | The icon each promise's row wears. |
| 1428 | `PolicyPagesCheck.CODE` | `java.util.regex.Pattern.compile("\\(\\p{Upper}\\)\|\\bQ\\d+\\b")` | What a code looks like in player text: a letter in brackets, or a question number. |
| 1975 | `PolicyPagesCheck.FIELD_ICONS` | `Map.of(ResearchCatalog.Field.ENGINEERING, Icons.GEAR, ResearchCatalog.Field.M...` | The icon each field wears on its card: the icons that exist (none is new). |
| 1979 | `PolicyPagesCheck.ANY_CODE` | `java.util.regex.Pattern.compile("\\b[A-Z]{1,2}\\d{1,3}\\b\|\\(\\p{Upper}\\)")` | What a study's code looks like anywhere in the page's words: letters and a number ("M4", "PE12", "Q16") or a letter in brackets. |
| 1982 | `PolicyPagesCheck.CODE_NOTE` | `java.util.regex.Pattern.compile("\\s*\\([^()]*\\b[A-Z]{1,2}\\d+\\b[^()]*\\)")` | A parenthesis of research.json's notes that names a study's code: the words the page shows have it left out. |
| 1985 | `PolicyPagesCheck.SHUT_WHY` | `"until a school hosts the field"` | What a shut grant says under its dial, in the brief's words. |
| 1988 | `PolicyPagesCheck.MEDICINE_FIND` | `"PM2"` | The month's find the lane is caused by: insulin, a medicine entry that history dates in 1922 (the young town has no medicine find). |
| 1991 | `PolicyPagesCheck.YOUNG` | `"the young town", MILLIONS = "a city of millions", T1900 = "the town founded ...` | The town of one name for each city the page is drawn in: the young town is founded the default way, the 1900 town the way research is for. |
| 2211 | `PolicyPagesCheck.NARROW_TRAY` | `800` | The width a wide sheet narrower than the tray's row gives it (REV-TXS1-T: an 800 px sheet left 208 px for a 245 px chip). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 128 | `static int fails` |  |
| 129 | `static int asserted` |  |
| 130 | `static PrintStream out` |  |
| 197 | `static Game g` |  |
| 198 | `static PolicyBench b` |  |
| 201 | `static boolean grown` | Whether the town on show is the city of millions, and not the young town. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 126 | 2253 | **type** `public class PolicyPagesCheck` | The Policy tab holds in the window: every door lands where the thing is, every page fits, and the hub says what the model holds and no other (ui/PolicyScreen, ui/PolicyBench). |
| 132 | 1 | `static void check(String label, boolean ok)` |  |
| 134 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 203 | 20 | `public static void main(String[] args) throws Exception` |  |
| 224 | 4 | `static boolean runs(int section)` |  |
| 229 | 48 | `static void run() throws Exception` |  |
| 279 | 18 | `static void found(int months) throws Exception` | The playtest's young town, this many months on, in a window of its own. |
| 299 | 4 | `static void young() throws Exception` | The young town, founded again where there is none or it has grown. |
| 304 | 1 | **type** `interface Work` |  |
| 304 | 1 | `void run() throws Exception` _(in PolicyPagesCheck.Work)_ |  |
| 307 | 9 | `static void quietly(Work work) throws Exception` | What the model prints while a month is played is kept out of the check's. |
| 317 | 1 | `static void month() throws Exception` |  |
| 320 | 1 | `static void change(Runnable r) throws Exception` | The model changed by its own hand, and the page drawn. |
| 323 | 10 | `static String land(Work door) throws Exception` | Where Policy stands after a door is worked, or what the door threw. |
| 334 | 3 | `static void section(int n, String title)` |  |

### 1. every door (lines 338-438)

| line | len | member | says |
|---:|---:|---|---|
| 340 | 93 | `static void doors() throws Exception` |  |
| 435 | 3 | `static boolean pathOk(List<String> crumbs, String area, String page)` | The path line of an area: Policy, the area and, past the first page of Taxes, the page. |

### 2. it fits (lines 439-516)

| line | len | member | says |
|---:|---:|---|---|
| 442 | 8 | `static List<String[]> pages()` | Every Policy page the screen has: the hub (null, null), then each area's pages and each old door's. |
| 451 | 1 | `static String name(String[] page)` |  |
| 453 | 27 | `static void fits() throws Exception` |  |
| 482 | 25 | `static void passOver(String city, List<String[]> pages) throws Exception` | Every page at both window sizes, each opened by a door from a page scrolled down: its fit, and its scroll at the top. |
| 509 | 7 | `static boolean scrollAway() throws Exception` | The page on show scrolled half way down its run, where it has one; whether it stands off its top. |

### 3. the hub (lines 517-822)

| line | len | member | says |
|---:|---:|---|---|
| 520 | 3 | `static int rank(String tone)` | What a tone sorts by in the hub's list: bad first, then amber, then the rest. |
| 524 | 4 | `static NeedView find(List<NeedView> needs, String area, String sentenceStarts)` |  |
| 530 | 6 | `static int shutOut()` | How many of the sectors cannot borrow, as BusinessDebtManager says it. |
| 537 | 18 | `static void hub() throws Exception` |  |
| 557 | 18 | `static void order(String state, List<NeedView> needs)` | The rows before the quiet line's, bad before amber before the rest: the screen's own sort, and bad rows before amber. |
| 577 | 27 | `static void figures(String state) throws Exception` | Every figure the hub's rows say is what the getter says, called here; and the rows that the getters call for are there and no others. |
| 606 | 16 | `static void tileFigures(String state) throws Exception` | Each tile's headline figure is the getter's, called here, and drawn. |
| 624 | 12 | `static void badges(String state) throws Exception` | Each tile's badge counts the needs that name its area, in the worst one's colour, and the page draws it. |
| 638 | 46 | `static void food() throws Exception` | FOOD, caused from both sides: the shelf's price multiplied and no food help (hungry), and the price back with all the help (fed). |
| 686 | 43 | `static void shutOutOfBorrowing() throws Exception` | One sector shut out of borrowing makes the row with figure 1, two make it 2 as ONE row, none no row. |
| 731 | 15 | `static void creditRecordShown(String state, Map<String, Integer> record) throws Exception` | The real town's bans remain visible before and after a controlled zero/one/two-ban fixture. |
| 748 | 17 | `static void tilesMove() throws Exception` | The tiles' figures move with the getters: the floor moved by its setter and a promise by its, a month played. |
| 770 | 49 | `static void decisions() throws Exception` | The latest decisions: three made through the tray's Apply, a month apart, and one that is not Policy's after them. |

### 4. Taxes (lines 823-1023)

| line | len | member | says |
|---:|---:|---|---|
| 825 | 1 | `static TaxPolicy policy()` |  |
| 827 | 1 | `static SalesTaxLedger ledger()` |  |
| 830 | 4 | `static double[] booked()` | The four taxes last month, profit, sales, wage, property, as NationalAccounts booked them. |
| 835 | 1 | `static boolean near(double a, double c)` |  |
| 838 | 6 | `static List<Sector> inRefund()` | The sectors in refund on the sales tax, by the ledger. |
| 845 | 24 | `static void taxes() throws Exception` |  |
| 871 | 30 | `static void fitsTaxes(String city) throws Exception` | The one page and its sub-pages in the panel at both windows: nothing past its side, cut short or over other words. |
| 903 | 119 | `static void taxesPage(String city) throws Exception` | The head, the alarm, the take, the rates and the duties. |

### 5. Wages (lines 1024-1206)

| line | len | member | says |
|---:|---:|---|---|
| 1027 | 10 | `static void grow() throws Exception` | The city grown to millions (section 2's and 4's): the buildings multiplied and a month played. |
| 1039 | 10 | `static void fitsPanel(String city, String area, String page) throws Exception` | Wages' floor and Credit's page in the panel at both windows, nothing past its side, cut short or over other words. |
| 1050 | 11 | `static void wages() throws Exception` |  |
| 1068 | 37 | `static void oldDoors() throws Exception` | The ladder left Wages for Services > Education > After school (UX20), Money's Bank rules are Credit's, Money's policy rate and reform are The dials' (UX22), and Money's currency page is an old door still. |
| 1107 | 4 | `static PolicyBench.SliderView sliderOf(List<PolicyBench.SliderView> all, double min, double max, double step, double value)` | One slider of the page with these ends and this step, its reading and value. |
| 1112 | 4 | `static PolicyBench.LineView lineOf(List<PolicyBench.LineView> lines, String id)` |  |
| 1118 | 6 | `static boolean markIs(PolicyBench.LineView line, String starts, double value)` | A mark of a line read against its getter: its value, and its tick where the line's scale puts it (to a pixel). |
| 1125 | 81 | `static void wagesPage(String city) throws Exception` |  |

### 6. Credit (lines 1207-1410)

| line | len | member | says |
|---:|---:|---|---|
| 1209 | 11 | `static void credit() throws Exception` |  |
| 1222 | 4 | `static void dialOnPage(String city, String name, double min, double max, double step, double value, String reading) throws Exce...` | The dial's Ladder on the page: its ends, step and reading the dial's, standing where the model has the rule. |
| 1227 | 51 | `static void creditPage(String city) throws Exception` |  |
| 1280 | 24 | `static void bindingCaused() throws Exception` | CAUSED from both sides: move the laws on the scratch city and the amber follows Bank's own answer; a minimum far under the bank does nothing. |
| 1305 | 77 | `static void whoPays(String city) throws Exception` | Who pays on each tax. |
| 1384 | 26 | `static void refundCaused(String city) throws Exception` | The refund alarm caused from both sides through the ledger's own calls: its month cleared (no sector in refund), then one sector's input tax past its sales. |

### 7. Promises (lines 1411-1861)

| line | len | member | says |
|---:|---:|---|---|
| 1430 | 18 | `static void promises() throws Exception` |  |
| 1456 | 15 | `static void fitsPromises(String city, boolean subPages) throws Exception` | The list's page in the panel at both windows and, `subPages`, each of its six sub-pages docked beside it, and the list again with the flow: nothing past its side, cut short or over other words. |
| 1473 | 42 | `static int expectedLevel(String key) throws Exception` | What the alarm that colours a promise's row says, from the model's own lines and not the row's. |
| 1517 | 8 | `static List<String> expectedOrder() throws Exception` | The order the model's own levels and costs make of the six, worst first. |
| 1527 | 66 | `static void promisesList(String city) throws Exception` | By whom: six rows worst first by the level of the alarm each is coloured by, each its words, dials and cost, each a door to its sub-page. |
| 1595 | 5 | `static int protectionAt(String words, String protection)` | Where the exact protection fragment begins: one protected sector cannot match the tail of eleven. |
| 1602 | 16 | `static void payslip(String city) throws Exception` | What a payslip loses: the card moved here from Taxes' Wage page, the wage tax and the three premiums, each a door. |
| 1620 | 16 | `static void subPages(String city) throws Exception` | Each sub-page: today's page kept, the outcome first, in the panel with no code in its words; each old name lands on it. |
| 1638 | 71 | `static void eiSaysWhich() throws Exception` | Checks to settle 6: the EI dial says it is today's claimants at today's cheque; the cover and the row say it is last month's books. |
| 1711 | 10 | `static Unemployment insuredLayoff(double lost, double wage, double rate)` | OutsideCheck's native job-loss cause: filled insured posts exist, then close; no cohort is assigned by hand. |
| 1723 | 53 | `static void promisesFlow(String city) throws Exception` | The money: the flow, last month's books; the nodes are the Sankey's, the zeros are on the line under it and have no node, the head is the three figures, every door opens its page. |
| 1778 | 52 | `static void hungerMovesTheOrder() throws Exception` | CAUSED: price the town out of a basket and the hungry row is red and first; feed it and its level and place move with the alarm. |
| 1832 | 29 | `static void premiumsRaised() throws Exception` | CAUSED: raise the pension contribution and the health premium to their tops and a month on the premiums are a node of the flow (the health premium pays care) and no longer a zero; what they raised past what their prom... |

### 9. Who pays and a promise's page, docked beside the panel (UX23, slice 18) (lines 1862-1971)

| line | len | member | says |
|---:|---:|---|---|
| 1864 | 8 | `static void docked() throws Exception` |  |
| 1873 | 6 | `static void dockedPages(String city) throws Exception` |  |
| 1881 | 42 | `static void whoPaysDocked(String city) throws Exception` | Who pays in the panel docks beside it; the × and Wide. |
| 1925 | 5 | `static void words(String label, String mode, String at, List<String> path, List<String> wanted) throws Exception` | A page laid wide: no dock, the path as given, and the words on the page. |
| 1932 | 39 | `static void promiseDocked(String city, String[] sub) throws Exception` | One promise's page in the panel: docked beside the list by whom with its row open, from the outcome; the ×; Wide. |

### 8. Research (lines 1972-2207)

| line | len | member | says |
|---:|---:|---|---|
| 1993 | 21 | `static void research() throws Exception` |  |
| 2016 | 13 | `static void foundResearch() throws Exception` | The town the page is about when research has something to find: ResearchViewCheck's 1900 town, in a window of its own (the next section founds the young town again). |
| 2031 | 4 | `static void fitsResearch(String city) throws Exception` | The page in the panel at both windows: nothing past its side, cut short or over other words. |
| 2037 | 10 | `static void oldNames(String city) throws Exception` | Each old name of the area's pages lands on the one page, Policy > Research. |
| 2049 | 3 | `static PolicyBench.FieldCard cardOf(String field) throws Exception` | The card of a field on the page on show, or null where it is not drawn. |
| 2054 | 3 | `static String touchesShown(Entry e)` | What a field's problem touches as the page words it: research.json's text with a study's code left out. |
| 2059 | 96 | `static void researchPage(String city) throws Exception` | The page as drawn against the model, the city as it stands: the alarm, the ways in, each field's problems and levers, the lanes. |
| 2161 | 46 | `static void researchCaused() throws Exception` | CAUSED, both sides, on the town founded the 1900 way (its founding faculty host engineering and medicine, no school hosts business or law): a grant set in a field no school hosts is drawn shut with its why, and a scho... |

### 10. the staged tray in the panel (TXS1-T) (lines 2208-2378)

| line | len | member | says |
|---:|---:|---|---|
| 2220 | 15 | `static void trays() throws Exception` | One change staged on each page whose dials batch - Taxes, Promises > Schools and a zone's page of the Land office's Zoning here, Research at section 8's end, where the 1900 town has a grant to stage - in the panel at ... |
| 2240 | 18 | `static void trayOn(String name, String area, String page, boolean wideToo) throws Exception` | One change staged on the page, in the panel at the laptop's window and, `wideToo`, laid wide: the tray lists it, and trayAsserts. |
| 2264 | 9 | `static void trayAsserts(String where, boolean stacked) throws Exception` | The tray as it stands: nothing of it or of its page column past either side (PolicyBench.trayFaults), none of its words cut short, no two of its parts - words, (i)s, chips, bars, buttons - over each other; THE BUDGET ... |
| 2279 | 38 | `static void trayOfMany() throws Exception` | Every sector's property rate staged a step on Who pays > Property, in the panel at the laptop's window: the tray shows the newest Pieces.TRAY_CHIPS_SHOWN and one chip for the earlier ones, and THE BUDGET, Apply and Di... |
| 2325 | 35 | `static void trayFold(String where, Map<String, Double> all) throws Exception` | The earlier changes' fold (REV-TXS1-T delta 2), on the pile staged: pressed, it opens on each of them in the order moved, the tray as trayAsserts has it with Apply in the window; scrolled to its foot, its last change ... |
| 2362 | 3 | `static List<String> trayWordsAsChips() throws Exception` | The tray's list of changes as its chips' words read (the bench's chip words, quotes aside). |
| 2367 | 11 | `static String stageOne() throws Exception` | The page's first dial with room for a step, staged a step up (down at its top); its key, or null with no such dial. |

