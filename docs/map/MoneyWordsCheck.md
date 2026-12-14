# MoneyWordsCheck.java - 826 lines · 29 methods · 6 constants · harnesses

`ham/citybuildersim/MoneyWordsCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The words of every page, read off the nodes, in a city whose money is written after the figure (FM1). Not part of the game.
> 
> WHY THIS EXISTS. Jerus, 2026-11-02: the "$" was a literal in a hundred places, so a money with another sign ("2.6M kr") was
> right on the screens that asked the money for its sign and wrong on every one that typed the character. MoneySignCheck holds
> the writer; this holds the screens. It draws every page ui/KeptBench can draw - the rail's tabs and their pages, People, City
> History, the header, the rail and the three panels - for a city founded with the Krona (KRO, "kr", after the figure), reads every
> word off every node (a label's text and its graphic's, a text, a field's text and prompt, a tooltip, a tab, a choice) and says
> which of them still hold a "$" that is not the mark of a foreign money. What a canvas draws is not a node and is not read.
> 
> What it proves, a section each; every one a fixture that causes the condition:
> 
>   1. The fixture: the same pages of a "$" city show "$", and the Krona's show " kr" - a page that draws nothing would pass
>      section 2 without having been looked at.
>   2. On the Krona's city no string holds a "$" except inside a foreign mark (US$, C$, A$: ForeignAccounts.MONEY_MARK, and
>      Currency.FOREIGN_SYMBOL). Each string is printed once, with the page it was first read on, as one FAIL line.
>   3. HS3's household page names both adult stages and their own ledgers, two former tiers and an owner family; caused estates,
>      actual profitable fills and dividends show the public model's figures, kept equal to built new and through a real redraw.
> 
>   5. One way on every page (UX8): the city's sign is the one its figures carry, never the qualified one ("D$"); the minus is
>      before the sign; no figure is longer than its unit needs ("$14,155,161.0k") nor in a unit past T, and what is written
>      with every dollar from $10,000 to $1M is the price of one thing (pricesOfOne()) and no total; and the dollar's sign,
>      "US$", is on the pages where two moneys meet (MEETS) and on no other.
> 
>   6. Build's automatic order, the land office receipt and retained demolition proceeds read in the new unit after reform.
> 
> The city is the playtest's village founded by hand with the money (LongPlaytest.founding() and its first builds) and played
> MONTHS months, no more: the pages need figures, not a history.

**Uses:** [KeptBench](KeptBench.md) (29), [Currency](Currency.md) (23), [PayTier](PayTier.md) (19), [Game](Game.md) (17), [LongPlaytest](LongPlaytest.md) (14), [FamilyStructure](FamilyStructure.md) (11), [DebtStatistics](DebtStatistics.md) (9), [Household](Household.md) (8), [Money](Money.md) (7), [AdultStage](AdultStage.md) (6), [ExchangeCheck](ExchangeCheck.md) (5), [LandParcel](LandParcel.md) (4), [Exchange](Exchange.md) (4), [OrderBook](OrderBook.md) (4), [LandManager](LandManager.md) (3), [AutoBuilder](AutoBuilder.md) (3), [Founding](Founding.md) (2), [GameFiles](GameFiles.md) (2), [BuildCard](BuildCard.md) (2), [Good](Good.md) (2), [HouseholdBalance](HouseholdBalance.md) (2), [FamilyModel](FamilyModel.md) (2), [Equity](Equity.md) (2), [FundLedgerCheck](FundLedgerCheck.md) (2), [DemolitionLog](DemolitionLog.md) (2), [BuildAdvice](BuildAdvice.md) (2), [Formats](Formats.md) (2), [Sectors](Sectors.md) (1), [Sector](Sector.md) (1), [ForeignAccounts](ForeignAccounts.md) (1)... and 12 more

## Sections

| line | section |
|---:|---|
| 123 | · reading the words |
| 308 | · · 1 |
| 321 | · · 2 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 75 | `MoneyWordsCheck.MONTHS` | `24` | The months the two cities are played to before their pages are drawn: enough for a bank, a ledger and a trade, and for the pages to hold figures. |
| 78 | `MoneyWordsCheck.AT_LEAST` | `500` | The fewest distinct strings holding a city's own sign that its pages must show for the fixture to count as drawn: a page that drew nothing would pass section 2 unread. |
| 81 | `MoneyWordsCheck.PRINTED` | `60` | The most offending strings section 2 prints, each as a FAIL line; the rest are only counted. |
| 84 | `MoneyWordsCheck.AROUND` | `70` | How much of an offending string is printed round the "$": a window, so a long paragraph still says where. |
| 86 | `MoneyWordsCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 351 | `MoneyWordsCheck.MEETS` | `{ "Trade, ", "the land office", "Build, ", "Finances, ", "Policy, Money", "th...` | The pages on which a foreign sign may stand, by how their names start: what the city sells and buys abroad and for how much, the rate, the reserves, what it owes abroad, the ground bought with it (Build's "Buy the bes... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 64 | `private static int fails, checks` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 62 | 765 | **type** `public class MoneyWordsCheck` | The words of every page, read off the nodes, in a city whose money is written after the figure (FM1). |
| 66 | 1 | `static void check(String label, boolean ok)` |  |
| 68 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 88 | 5 | `static<T> T fx(Callable<T> c) throws Exception` |  |
| 95 | 1 | `static Currency krona()` | The Krona: the money of section 2's city, written "2.6M kr". |
| 98 | 24 | `static Game city(String label, Currency money)` | The playtest's village founded with `money` (the founding's own when null), its first builds and months played, the game's narration off. |

### reading the words (lines 123-826)

| line | len | member | says |
|---:|---:|---|---|
| 126 | 29 | `static void words(Node n, Set<String> out, Map<Node, Boolean> seen)` | Every word on a node and under it: a label's text and graphic, a text, a field's text and prompt, a tooltip, a tab, a choice. |
| 156 | 3 | `private static void add(Set<String> out, String s)` |  |
| 161 | 1 | **type** `record Named(String name, Callable<List<Node>> draw)` | A page: the name the lines call it, and how it is drawn - the nodes it left on the bench. |
| 164 | 8 | `static Named page(KeptBench bench, String name, KeptBench.Page p, Runnable after)` | One of KeptBench's pages, on the page it opens on and drawn from nothing kept: what `after` sets, then the nodes. |
| 174 | 49 | `static List<Named> pages(Game g, KeptBench bench)` | Every page KeptBench can draw, for the city it is built on. |
| 225 | 21 | `static Map<String, Set<String>> read(Game g, String label) throws Exception` | What a city's pages say, page by page: each page once, the strings in the order they were read; a page that cannot be drawn is told on its own line. |
| 248 | 5 | `static Set<String> distinct(Map<String, Set<String>> said)` | The distinct strings of every page. |
| 255 | 6 | `static List<String> foreignMarks()` | The foreign moneys' marks that hold a "$": the one a vault's figures are written with, and ForeignAccounts' others. |
| 263 | 11 | `static int stray(String s, List<String> marks)` | Where in the string a "$" is that is not inside a foreign mark, or -1. |
| 276 | 4 | `static String showing(String s, int at)` | A string for a line: where the stray sign is, a window of it, its newlines shown. |
| 281 | 16 | `public static void main(String[] args) throws Exception` |  |
| 298 | 47 | `static void run() throws Exception` |  |
| 354 | 43 | `static void oneWay(Game dollars, Map<String, Set<String>> dollarPages, Game krona, Map<String, Set<String>> kronaPages)` | 5. |
| 402 | 14 | `static void rounded(String whose, Map<String, Set<String>> pages)` | REV-UX8: each entry of a table in one unit is rounded by itself, so its sum's last digit may be off by it, as in any published statement: a page with such a head ("$ millions") says "rounded" beside one. |
| 418 | 24 | `static Set<String> pricesOfOne(Game g)` | What one of a thing costs in this city, as a page writes it: a building all in and its sticker, a plot on offer and a km² of its dry ground, a road paved, a unit of each good. |
| 444 | 12 | `static void none(String label, Map<String, Set<String>> pages, java.util.regex.Pattern p)` | Whether no string of any page holds the pattern; the first few that do are printed. |
| 462 | 15 | `static void buildersShortTyped() throws Exception` | REV-FC2b: the builders' tooltip (BuildScreen.buildersShortInfo(), the build card's line and the Construction page's gauge) names the city's money as an argument of its format. |
| 479 | 200 | `static void householdMoney() throws Exception` | HS3: initial census/stocks, then native estates, fills and dividends; no displayed result is assigned. |
| 680 | 5 | `static Set<String> pageWords(KeptBench bench)` |  |
| 687 | 69 | `static void autoLandMoney(Game g)` | MKT1: reuse the village after its other page checks, forcing a power shortage with no spare ground. |
| 758 | 29 | `static String landReceiptAfterReform(Game g, double scale)` | Buy two listed plots this month and work out how their receipt should read after the reform. |
| 788 | 5 | `static boolean demolitionMatches(Game game, DemolitionLog.Entry before, double proceeds)` |  |
| 795 | 16 | `static void autoLandWords(KeptBench bench, KeptBench.Page page, AutoBuilder.Entry order, String when, String price, String othe...` | Read the visible order and the tooltip installed on that same label. |
| 813 | 4 | `static void under(Node n, Set<Node> out)` | A node and everything under it. |
| 818 | 8 | `static boolean lineShows(KeptBench bench, String label, String amount)` |  |

