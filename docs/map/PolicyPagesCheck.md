# PolicyPagesCheck.java - 3,326 lines · 114 methods · 27 constants · harnesses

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
> ... (45 more lines in the source)

**Uses:** [Money](Money.md) (227), [PolicyBench](PolicyBench.md) (188), [PromisesFlow](PromisesFlow.md) (52), [TaxPolicy](TaxPolicy.md) (40), [ResearchView](ResearchView.md) (34), [FloorView](FloorView.md) (31), [CityNeeds](CityNeeds.md) (28), [BankRules](BankRules.md) (26), [Pieces](Pieces.md) (23), [Sector](Sector.md) (21), [MoneyBench](MoneyBench.md) (19), [DecisionLog](DecisionLog.md) (17), [ResearchCatalog](ResearchCatalog.md) (17), [Formats](Formats.md) (12), [Sectors](Sectors.md) (11), [PolicyPreview](PolicyPreview.md) (10), [WageBand](WageBand.md) (10), [Icons](Icons.md) (10), [Unemployment](Unemployment.md) (9), [LabourMarket](LabourMarket.md) (6), [CreditRules](CreditRules.md) (6), [GameFiles](GameFiles.md) (4), [GamePrefs](GamePrefs.md) (4), [SalesTaxLedger](SalesTaxLedger.md) (4), [RendererBench](RendererBench.md) (3), [FollowBench](FollowBench.md) (3), [LongPlaytest](LongPlaytest.md) (3), [BuildingManager](BuildingManager.md) (3), [BuildingsStacks](BuildingsStacks.md) (3), [MoneyPagesCheck](MoneyPagesCheck.md) (3)... and 18 more

## Sections

| line | section |
|---:|---|
| 374 | 1. every door |
| 475 | 2. it fits |
| 553 | 3. the hub |
| 866 | 4. Taxes |
| 1222 | 5. Wages |
| 1640 | 6. Credit |
| 2308 | 7. Transfers |
| 2787 | 9. Who pays and a promise's page, docked beside the panel (UX23, slice 18) |
| 2910 | 8. Research |
| 3154 | 10. the staged tray in the panel (TXS1-T) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 151 | `PolicyPagesCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 154 | `PolicyPagesCheck.SMALLEST` | `{ 1280, 720 }` | The smallest window the game is laid for: the panel is as wide (Frame's 560) and the window shorter, the wide sheet narrower (REV-TXS1-B: the tray was fitted at 1536 x 864 alone). |
| 157 | `PolicyPagesCheck.MONTHS` | `14, MOST = 60` | How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). |
| 160 | `PolicyPagesCheck.SHOWN` | `4` | How many of a page's faults a failing line prints. |
| 163 | `PolicyPagesCheck.FIVE` | `List.of("Taxes", "Wages", "Credit", "Transfers", "Research")` | The areas Policy ends with, in order: the hub's tiles and the head's chips. |
| 170 | `PolicyPagesCheck.NOT_YET_REDRAWN` | `Set.of()` | The areas whose pages are not yet redrawn for the panel (UX23 puts every area of the five in it): a slice of the batch redraws each and takes its area out of this list (Research was the last: none is left). |
| 173 | `PolicyPagesCheck.OLD_DOORS` | `List.of("Money")` | The areas that have no tile and are reachable only by their old doors until the batches that draw them elsewhere land: Money's (Zoning left for the Land office with UX21). |
| 176 | `PolicyPagesCheck.ZONING_AT` | `"Zoning/The ground"` | Where Zoning's two old names, the ground's and the forest law's, land since UX21, as PolicyBench.landAt() says: the Land office's Zoning tab on its ground (the forest law is on that page there). |
| 179 | `PolicyPagesCheck.TODAYS` | `List.of(new String[] { "Taxes", "Everything", "Profit", "Sales", "Wage", "Pro...` | TODAY's doors: every (area, page) name Policy had before UX23 (pagesOf on main), a row an area, its name first - the old doors' list, kept as it was. |
| 188 | `PolicyPagesCheck.MOVED_FROM` | `{ "Money", "Bank rules" }, MOVED_TO = { "Credit", "Bank rules" }` | The one name that has moved to another area: Money's Bank rules page, which is Credit's now. |
| 191 | `PolicyPagesCheck.TAX_HOMES` | `Map.of("Everything", new String[] { "Taxes", null }, "Profit", new String[] {...` | Taxes' old names and where each lands, as page and the tax Who pays opens on (null: none): the seven tabs are one page and its sub-pages. |
| 201 | `PolicyPagesCheck.PRICE_UP` | `20` | What a shelf's price is multiplied by to price the town out of a basket (HungerCheck's), and the most months the town is then played to be fed again. |
| 202 | `PolicyPagesCheck.MOST_MONTHS_FED` | `8` |  |
| 205 | `PolicyPagesCheck.BAN_MONTHS` | `12` | How many months a sector shut out of borrowing is shut for in the fixture (a default's ban). |
| 208 | `PolicyPagesCheck.EI_POSTS_LOST` | `100` | Insured posts closed by the native EI fixture, as in OutsideCheck's job-loss section. |
| 810 | `PolicyPagesCheck.POLICY_KINDS` | `Set.of(DecisionLog.TAX, DecisionLog.PROMISE, DecisionLog.CENTRAL_BANK, Decisi...` | The decision kinds the hub's card lists: the kinds Policy's own dials make. |
| 864 | `PolicyPagesCheck.HISTORY_AWAY` | `12` | How many months of the history's first year the chart is put to show before a decision's door is pressed. |
| 2311 | `PolicyPagesCheck.SUB_PAGES` | `{ { "Pensions", "PENSION COVERAGE", "PENSION CONTRIBUTION" }, { "Out of work"...` | Transfers' six sub-pages by the names today's pages have, each with the heading of its outcome card and of the first card after it: the outcome comes first. |
| 2320 | `PolicyPagesCheck.ROW_ICONS` | `Map.of(PromisesFlow.HUNGRY, Icons.FOOD, PromisesFlow.SENIORS, Icons.CANE, Pro...` | The icon each promise's row wears. |
| 2325 | `PolicyPagesCheck.CODE` | `java.util.regex.Pattern.compile("\\(\\p{Upper}\\)\|\\bQ\\d+\\b")` | What a code looks like in player text: a letter in brackets, or a question number. |
| 2913 | `PolicyPagesCheck.FIELD_ICONS` | `Map.of(ResearchCatalog.Field.ENGINEERING, Icons.GEAR, ResearchCatalog.Field.M...` | The icon each field wears on its card: the icons that exist (none is new). |
| 2917 | `PolicyPagesCheck.ANY_CODE` | `java.util.regex.Pattern.compile("\\b[A-Z]{1,2}\\d{1,3}\\b\|\\(\\p{Upper}\\)")` | What a study's code looks like anywhere in the page's words: letters and a number ("M4", "PE12", "Q16") or a letter in brackets. |
| 2920 | `PolicyPagesCheck.CODE_NOTE` | `java.util.regex.Pattern.compile("\\s*\\([^()]*\\b[A-Z]{1,2}\\d+\\b[^()]*\\)")` | A parenthesis of research.json's notes that names a study's code: the words the page shows have it left out. |
| 2923 | `PolicyPagesCheck.SHUT_WHY` | `"Grant unavailable.No school offers this field."` | What a shut grant says under its dial, in the brief's words. |
| 2926 | `PolicyPagesCheck.MEDICINE_FIND` | `"PM2"` | The month's find the lane is caused by: insulin, a medicine entry that history dates in 1922 (the young town has no medicine find). |
| 2929 | `PolicyPagesCheck.YOUNG` | `"the young town", MILLIONS = "a city of millions", T1900 = "the town founded ...` | The town of one name for each city the page is drawn in: the young town is founded the default way, the 1900 town the way research is for. |
| 3157 | `PolicyPagesCheck.NARROW_TRAY` | `800` | The width a wide sheet narrower than the tray's row gives it (REV-TXS1-T: an 800 px sheet left 208 px for a 245 px chip). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 138 | `static int fails` |  |
| 139 | `static int asserted` |  |
| 140 | `static PrintStream out` |  |
| 210 | `static Game g` |  |
| 211 | `static PolicyBench b` |  |
| 214 | `static boolean grown` | Whether the town on show is the city of millions, and not the young town. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 136 | 3191 | **type** `public class PolicyPagesCheck` | The Policy tab holds in the window: every door lands where the thing is, every page fits, and the hub says what the model holds and no other (ui/PolicyScreen, ui/PolicyBench). |
| 142 | 1 | `static void check(String label, boolean ok)` |  |
| 144 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 216 | 20 | `public static void main(String[] args) throws Exception` |  |
| 237 | 4 | `static boolean runs(int section)` |  |
| 242 | 49 | `static void run() throws Exception` |  |
| 293 | 8 | `static GameFiles windowedFiles()` | The same windowed, scratch-only profile for the played and unplayed cities. |
| 303 | 14 | `static void unmeasuredFood() throws Exception` | newGame has no retail reading. |
| 319 | 14 | `static void found(int months) throws Exception` | The playtest's young town, this many months on, in a window of its own. |
| 335 | 4 | `static void young() throws Exception` | The young town, founded again where there is none or it has grown. |
| 340 | 1 | **type** `interface Work` |  |
| 340 | 1 | `void run() throws Exception` _(in PolicyPagesCheck.Work)_ |  |
| 343 | 9 | `static void quietly(Work work) throws Exception` | What the model prints while a month is played is kept out of the check's. |
| 353 | 1 | `static void month() throws Exception` |  |
| 356 | 1 | `static void change(Runnable r) throws Exception` | The model changed by its own hand, and the page drawn. |
| 359 | 10 | `static String land(Work door) throws Exception` | Where Policy stands after a door is worked, or what the door threw. |
| 370 | 3 | `static void section(int n, String title)` |  |

### 1. every door (lines 374-474)

| line | len | member | says |
|---:|---:|---|---|
| 376 | 93 | `static void doors() throws Exception` |  |
| 471 | 3 | `static boolean pathOk(List<String> crumbs, String area, String page)` | The path line of an area: Policy, the area and, past the first page of Taxes, the page. |

### 2. it fits (lines 475-552)

| line | len | member | says |
|---:|---:|---|---|
| 478 | 8 | `static List<String[]> pages()` | Every Policy page the screen has: the hub (null, null), then each area's pages and each old door's. |
| 487 | 1 | `static String name(String[] page)` |  |
| 489 | 27 | `static void fits() throws Exception` |  |
| 518 | 25 | `static void passOver(String city, List<String[]> pages) throws Exception` | Every page at both window sizes, each opened by a door from a page scrolled down: its fit, and its scroll at the top. |
| 545 | 7 | `static boolean scrollAway() throws Exception` | The page on show scrolled half way down its run, where it has one; whether it stands off its top. |

### 3. the hub (lines 553-865)

| line | len | member | says |
|---:|---:|---|---|
| 556 | 3 | `static int rank(String tone)` | What a tone sorts by in the hub's list: bad first, then amber, then the rest. |
| 560 | 4 | `static NeedView find(List<NeedView> needs, String area, String sentenceStarts)` |  |
| 566 | 6 | `static int shutOut()` | How many of the sectors cannot borrow, as BusinessDebtManager says it. |
| 573 | 18 | `static void hub() throws Exception` |  |
| 593 | 18 | `static void order(String state, List<NeedView> needs)` | The rows before the quiet line's, bad before amber before the rest: the screen's own sort, and bad rows before amber. |
| 613 | 27 | `static void figures(String state) throws Exception` | Every figure the hub's rows say is what the getter says, called here; and the rows that the getters call for are there and no others. |
| 642 | 23 | `static void tileFigures(String state) throws Exception` | Each tile's headline figure is the getter's, called here, and drawn. |
| 667 | 12 | `static void badges(String state) throws Exception` | Each tile's badge counts the needs that name its area, in the worst one's colour, and the page draws it. |
| 681 | 46 | `static void food() throws Exception` | FOOD, caused from both sides: the shelf's price multiplied and no food help (hungry), and the price back with all the help (fed). |
| 729 | 43 | `static void shutOutOfBorrowing() throws Exception` | One sector shut out of borrowing makes the row with figure 1, two make it 2 as ONE row, none no row. |
| 774 | 15 | `static void creditRecordShown(String state, Map<String, Integer> record) throws Exception` | The real town's bans remain visible before and after a controlled zero/one/two-ban fixture. |
| 791 | 17 | `static void tilesMove() throws Exception` | The tiles' figures move with the getters: the floor moved by its setter and a promise by its, a month played. |
| 813 | 49 | `static void decisions() throws Exception` | The latest decisions: three made through the tray's Apply, a month apart, and one that is not Policy's after them. |

### 4. Taxes (lines 866-1221)

| line | len | member | says |
|---:|---:|---|---|
| 868 | 1 | `static TaxPolicy policy()` |  |
| 870 | 1 | `static SalesTaxLedger ledger()` |  |
| 873 | 4 | `static double[] booked()` | The four taxes last month, profit, sales, wage, property, as NationalAccounts booked them. |
| 879 | 4 | `static String readingOf(List<TaxRowView> rows, String tax)` | What a row of YOUR TAXES reads, by its tax, or null when it is not drawn. |
| 885 | 4 | `static TaxRowView rowOf(List<TaxRowView> rows, String tax)` | ...and that row itself. |
| 896 | 78 | `static void togetherKeepsGaps(String city, TaxPolicy policy) throws Exception` | WGB1, section 4 (Jerus, 2026-12-14, desk chat, three pictures: "see the bug where if you modify one then move all three?"): all three at one rate, Sales raised three steps, then + on the three together put all three a... |
| 976 | 11 | `static void checkTaxPreview(String what, TaxPolicy expected) throws Exception` | Read the actual figures beside each effect, independently of the chips, tray and reading. |
| 988 | 6 | `static void checkEffect(String what, String label, double amount) throws Exception` |  |
| 995 | 1 | `static boolean near(double a, double c)` |  |
| 998 | 6 | `static List<Sector> inRefund()` | The sectors in refund on the sales tax, by the ledger. |
| 1005 | 22 | `static void taxes() throws Exception` |  |
| 1029 | 32 | `static void fitsTaxes(String city) throws Exception` | The one page and its sub-pages in the panel at both windows: nothing past its side, cut short or over other words. |
| 1063 | 157 | `static void taxesPage(String city) throws Exception` | The head, the alarm, the take, the rates and the duties. |

### 5. Wages (lines 1222-1639)

| line | len | member | says |
|---:|---:|---|---|
| 1225 | 10 | `static void grow() throws Exception` | The city grown to millions (section 2's and 4's): the buildings multiplied and a month played. |
| 1237 | 10 | `static void fitsPanel(String city, String area, String page) throws Exception` | Wages' floor and Credit's page in the panel at both windows, nothing past its side, cut short or over other words. |
| 1248 | 14 | `static void wages() throws Exception` |  |
| 1264 | 7 | `static List<String> zoneNameFaults(List<PolicyBench.ZoneView> zones)` | Each zone whose name is cut, drawn past its zone or hidden with no tooltip of it (REV-WGB1): empty when every name is whole or tipped. |
| 1276 | 17 | `static void narrowZones() throws Exception` | A zone too narrow for its name (REV-WGB1): with the going rate the line's highest mark, the zone past it is a ninth of the line, under 60 px at 560, and "binds when hands are short" does not fit. |
| 1299 | 32 | `static void datedWages(String city) throws Exception` | Wages drawn where the floor as set and the floor the month strikes read apart (REV-WGB1): the floor tied to the average wage and applied at it, so the month strikes it at most MAX_TIE_SHARE of the average. |
| 1338 | 41 | `static void oldDoors() throws Exception` | The ladder left Wages for Services > Education > After school (UX20), Money's Bank rules are Credit's, Money's policy rate and reform are The dials' (UX22), and Money's currency page is an old door still. |
| 1381 | 4 | `static PolicyBench.SliderView sliderOf(List<PolicyBench.SliderView> all, double min, double max, double step, double value)` | One slider of the page with these ends and this step, its reading and value. |
| 1386 | 4 | `static PolicyBench.LineView lineOf(List<PolicyBench.LineView> lines, String id)` |  |
| 1392 | 6 | `static boolean markIs(PolicyBench.LineView line, String starts, double value)` | A mark of a line read against its getter: its value, and its tick where the line's scale puts it (to a pixel). |
| 1400 | 4 | `static boolean meet(PolicyBench.MarkView a, PolicyBench.MarkView b)` | Two names' boxes meet: they share some area (a row's foot touching the next row's head does not). |
| 1409 | 22 | `static List<String> nameFaults(List<PolicyBench.MarkView> marks)` | What is wrong with a line's names as laid out (WGB1), empty when nothing: two drawn names whose boxes meet, two in one row nearer than the line's gap, more rows than the line holds, a name not drawn that its tick's to... |
| 1433 | 5 | `static List<int[]> orders(int n)` | Every order of 0..n-1. |
| 1439 | 11 | `static void permute(int[] a, int k, List<int[]> out)` |  |
| 1452 | 4 | `static List<PolicyBench.MarkView> laid(String[] words, double[] at, int[] order, double max, double width) throws Exception` | The wage line's five names at these values, given in this order, laid on its own line at this width, the knob at the first given (REV-WGB1: as the page's lines carry one). |
| 1458 | 5 | `static double[] valuesIn(double[] at, int[] order)` | The values in this order, and the names the wage line gives them. |
| 1464 | 5 | `static String[] namesIn(String[] words, double[] at, int[] order)` |  |
| 1478 | 62 | `static void namesApart() throws Exception` | THE LINE'S NAMES APART (WGB1, Jerus's screenshot 2026-12-14: "unskilled $20" and "going rate $22" on top of each other). |
| 1541 | 98 | `static void wagesPage(String city) throws Exception` |  |

### 6. Credit (lines 1640-2307)

| line | len | member | says |
|---:|---:|---|---|
| 1642 | 11 | `static void credit() throws Exception` |  |
| 1655 | 4 | `static void dialOnPage(String city, String name, double min, double max, double step, double value, String reading) throws Exce...` | The dial's Ladder on the page: its ends, step and reading the dial's, standing where the model has the rule. |
| 1660 | 53 | `static void creditPage(String city) throws Exception` |  |
| 1715 | 24 | `static void bindingCaused() throws Exception` | CAUSED from both sides: move the laws on the scratch city and the amber follows Bank's own answer; a minimum far under the bank does nothing. |
| 1740 | 89 | `static void whoPays(String city) throws Exception` | Who pays on each tax. |
| 1837 | 81 | `static void ownRate(String city) throws Exception` | The way to each tax and its own rate (TXS1), in the panel: each row’s "By sector ›" opens Who pays on that tax and is marked while it is open; Who pays has the tax's city rate on top; a sector's own dial reads the rat... |
| 1925 | 186 | `static void stagedAcross(String city) throws Exception` | What is staged on a tax's two places is one list (REV-TXS1-B, five a player would meet): the tray names and Apply sets every move whether its row is drawn or not - the panel laid wide, Who pays switched to another tax... |
| 2113 | 4 | `static void openOwn(Sector s) throws Exception` | A sector's row on Who pays opened, if it is not open already (a press shuts an open one). |
| 2118 | 9 | `static void checkRefundAmounts(String city, List<RowView> rows, List<Sector> owed)` |  |
| 2129 | 30 | `static void billAndEstimate(String city) throws Exception` | Use the booked totals even after Apply changes the rate before the next month. |
| 2161 | 39 | `static void holdBandAcrossMonth() throws Exception` | Use the existing growth month. |
| 2201 | 20 | `static void checkBand(String when, WageBand band, double offset, boolean open) throws Exception` |  |
| 2223 | 47 | `static void changingGroups(String city) throws Exception` | A new ledger month puts one open row into refunds and a different, held dial into zero payments. |
| 2272 | 35 | `static void refundCaused(String city) throws Exception` | The refund alarm caused from both sides through the ledger's own calls: its month cleared (no sector in refund), then one sector's input tax past its sales. |

### 7. Transfers (lines 2308-2786)

| line | len | member | says |
|---:|---:|---|---|
| 2327 | 18 | `static void promises() throws Exception` |  |
| 2353 | 15 | `static void fitsPromises(String city, boolean subPages) throws Exception` | The list's page in the panel at both windows and, `subPages`, each of its six sub-pages docked beside it, and the list again with the flow: nothing past its side, cut short or over other words. |
| 2370 | 42 | `static int expectedLevel(String key) throws Exception` | What the alarm that colours a promise's row says, from the model's own lines and not the row's. |
| 2414 | 8 | `static List<String> expectedOrder() throws Exception` | The order the model's own levels and costs make of the six, worst first. |
| 2424 | 75 | `static void promisesList(String city) throws Exception` | By whom: six rows worst first by the level of the alarm each is coloured by, each its words, dials and cost, each a door to its sub-page. |
| 2501 | 5 | `static int protectionAt(String words, String protection)` | Where the exact protection fragment begins: one protected sector cannot match the tail of eleven. |
| 2508 | 17 | `static void payslip(String city) throws Exception` | What a payslip loses: the card moved here from Taxes' Wage page, the wage tax and the three premiums, each a door. |
| 2527 | 32 | `static void subPages(String city) throws Exception` | Each sub-page: today's page kept, the outcome first, in the panel with no code in its words; each old name lands on it. |
| 2561 | 71 | `static void eiSaysWhich() throws Exception` | Checks to settle 6: the EI dial says it is today's claimants at today's cheque; the cover and the row say it is last month's books. |
| 2634 | 10 | `static Unemployment insuredLayoff(double lost, double wage, double rate)` | OutsideCheck's native job-loss cause: filled insured posts exist, then close; no cohort is assigned by hand. |
| 2646 | 55 | `static void promisesFlow(String city) throws Exception` | The money: the flow, last month's books; the nodes are the Sankey's, the zeros are on the line under it and have no node, the head is the three figures, every door opens its page. |
| 2703 | 52 | `static void hungerMovesTheOrder() throws Exception` | CAUSED: price the town out of a basket and the hungry row is red and first; feed it and its level and place move with the alarm. |
| 2757 | 29 | `static void premiumsRaised() throws Exception` | CAUSED: raise the pension contribution and the health premium to their tops and a month on the premiums are a node of the flow (the health premium pays care) and no longer a zero; what they raised past what their prom... |

### 9. Who pays and a promise's page, docked beside the panel (UX23, slice 18) (lines 2787-2909)

| line | len | member | says |
|---:|---:|---|---|
| 2789 | 8 | `static void docked() throws Exception` |  |
| 2798 | 6 | `static void dockedPages(String city) throws Exception` |  |
| 2806 | 47 | `static void whoPaysDocked(String city) throws Exception` | Who pays in the panel docks beside it; the × and Wide. |
| 2855 | 5 | `static void words(String label, String mode, String at, List<String> path, List<String> wanted) throws Exception` | A page laid wide: no dock, the path as given, and the words on the page. |
| 2862 | 47 | `static void promiseDocked(String city, String[] sub) throws Exception` | One promise's page in the panel: docked beside the list by whom with its row open, from the outcome; the ×; Wide. |

### 8. Research (lines 2910-3153)

| line | len | member | says |
|---:|---:|---|---|
| 2931 | 21 | `static void research() throws Exception` |  |
| 2954 | 13 | `static void foundResearch() throws Exception` | The town the page is about when research has something to find: ResearchViewCheck's 1900 town, in a window of its own (the next section founds the young town again). |
| 2969 | 4 | `static void fitsResearch(String city) throws Exception` | The page in the panel at both windows: nothing past its side, cut short or over other words. |
| 2975 | 10 | `static void oldNames(String city) throws Exception` | Each old name of the area's pages lands on the one page, Policy > Research. |
| 2987 | 3 | `static PolicyBench.FieldCard cardOf(String field) throws Exception` | The card of a field on the page on show, or null where it is not drawn. |
| 2992 | 3 | `static String touchesShown(Entry e)` | What a field's problem touches as the page words it: research.json's text with a study's code left out. |
| 2997 | 104 | `static void researchPage(String city) throws Exception` | The page as drawn against the model, the city as it stands: the alarm, the ways in, each field's problems and levers, the lanes. |
| 3107 | 46 | `static void researchCaused() throws Exception` | CAUSED, both sides, on the town founded the 1900 way (its founding faculty host engineering and medicine, no school hosts business or law): a grant set in a field no school hosts is drawn shut with its why, and a scho... |

### 10. the staged tray in the panel (TXS1-T) (lines 3154-3326)

| line | len | member | says |
|---:|---:|---|---|
| 3166 | 16 | `static void trays() throws Exception` | One change staged on each page whose dials batch - Taxes, Transfers > Schools and a zone's page of the Land office's Zoning here, Research at section 8's end, where the 1900 town has a grant to stage - in the panel at... |
| 3188 | 18 | `static void trayOn(String name, String area, String page, boolean wideToo, double[] window) throws Exception` | One change staged on the page, in the panel at a window and, `wideToo`, laid wide: the tray lists it, and trayAsserts. |
| 3212 | 9 | `static void trayAsserts(String where, boolean stacked) throws Exception` | The tray as it stands: nothing of it or of its page column past either side (PolicyBench.trayFaults), none of its words cut short, no two of its parts - words, (i)s, chips, bars, buttons - over each other; THE BUDGET ... |
| 3227 | 38 | `static void trayOfMany() throws Exception` | Every sector's property rate staged a step on Who pays > Property, in the panel at the laptop's window: the tray shows the newest Pieces.TRAY_CHIPS_SHOWN and one chip for the earlier ones, and THE BUDGET, Apply and Di... |
| 3273 | 35 | `static void trayFold(String where, Map<String, Double> all) throws Exception` | The earlier changes' fold (REV-TXS1-T delta 2), on the pile staged: pressed, it opens on each of them in the order moved, the tray as trayAsserts has it with Apply in the window; scrolled to its foot, its last change ... |
| 3310 | 3 | `static List<String> trayWordsAsChips() throws Exception` | The tray's list of changes as its chips' words read (the bench's chip words, quotes aside). |
| 3315 | 11 | `static String stageOne() throws Exception` | The page's first dial with room for a step, staged a step up (down at its top); its key, or null with no such dial. |

