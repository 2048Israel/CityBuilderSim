# ReadPathCheck.java - 2,592 lines · 19 methods · 0 constants · harnesses

`ham/citybuildersim/ReadPathCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Reading the city must not change the city.
> 
> WHY THIS EXISTS
> 
> Three of the worst bugs this project has had were the same bug:
> 
>   printCommercialInfo()      banked a month of net income every time it ran,
>                              so opening the sector screen twice paid the
>                              shops twice
>   getIndustrialTaxIncome()   recomputed industry's month from live fields and
>                              rewrote two report figures doing it, so a
>                              reloaded city collected $0 where the live one
>                              collected $89,347
>   getStoreIncome()           assigned productsSold - uncapped by stock - on
>                              the tax path, and updateCommercialHandler() then
>                              took that quantity off the shelf
> 
> Each was found by hand, months apart, after it had already corrupted
> something. The backlog ends with a note recommending "a periodic sweep: any
> get*() on the tax or income path that assigns a field is a bug waiting for a
> save to expose it". This is that sweep, automated.
> 
> HOW IT WORKS
> 
> It does not inspect the code. It plays a real city into a state where every
> sector has money moving, fingerprints ~90 fields, then calls every read path
> the UI and the treasury use - repeatedly, in a jumbled order, the way a player
> clicking between screens would - and fingerprints again. Any field that moved
> is a getter that is not a getter, including ones that do not exist yet.
> 
> The repetition is the point. A read path that mutates ONCE and then settles
> would pass a before/after comparison; one that accumulates shows up as a field
> that drifts further the more the screens are opened.
> 
> FS17 (the flaky-suite sweep): "a city worth reading" is caused, not waited
> for. After its two played years the businesses' bond is issued by the bond
> desk's own call, the fund's hand buys half of what its biggest holder has of
> it and a share the world sells it, and an ask rests on the bond's book - so the
> fund's bond, its shares and the resting orders are not whatever the played
> months let the fund's rule and the holders reach. The reads' identities
> below are untouched.

**Uses:** [Game](Game.md) (37), [Good](Good.md) (33), [BuildAdvice](BuildAdvice.md) (31), [FundView](FundView.md) (24), [CityNeeds](CityNeeds.md) (23), [CityLand](CityLand.md) (22), [BuildCard](BuildCard.md) (20), [Bank](Bank.md) (18), [BuildingsTemplate](BuildingsTemplate.md) (16), [Ports](Ports.md) (16), [OrderBook](OrderBook.md) (15), [PolicyPreview](PolicyPreview.md) (14), [Resource](Resource.md) (14), [ForeignAccounts](ForeignAccounts.md) (13), [AgeBand](AgeBand.md) (13), [TrainSchedule](TrainSchedule.md) (12), [World](World.md) (11), [Sectors](Sectors.md) (10), [Founding](Founding.md) (10), [CausesOfDeath](CausesOfDeath.md) (10), [Equity](Equity.md) (9), [BondMarket](BondMarket.md) (9), [PriceLevel](PriceLevel.md) (9), [CorporateBond](CorporateBond.md) (8), [OldMetal](OldMetal.md) (8), [Sector](Sector.md) (8), [Retail](Retail.md) (7), [CareType](CareType.md) (7), [Refining](Refining.md) (7), [TaxPolicy](TaxPolicy.md) (6)... and 90 more

**Used by (4):** [LandCheck](LandCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [PowerViewCheck](PowerViewCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 1665 | · a city with money moving in every sector |
| 1803 | · the FIRST read, which is the hard one |
| 1880 | · read it, and read it again |
| 1911 | · and the specific one item 7 was about |
| 1979 | · the tax the city takes is the tax it shows |
| 1996 | · a rate change reaches the treasury at once |
| 2029 | · the build advice's reads, after a load (0.7.51) |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `static int fails` |  |
| 59 | `static PrintStream out` |  |
| 60 | `static PrintStream quiet` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 56 | 2537 | **type** `public class ReadPathCheck` | Reading the city must not change the city. |
| 62 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 67 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 79 | 195 | `static void bankPrint(Game g, Map<String, Double> into)` | The bank's own fields beside NewGameCheck's (0.7.7): its price is now struck from records it keeps, and a read that struck it again would move the price and nothing in the shared snapshot. |
| 276 | 5 | `static int restingOrders(BondMarket bm)` | What rests on every bond's book. |
| 290 | 1345 | `static void readEverything(Game g)` | Everything a screen can ask the game, called the way a player browsing would call it. |
| 1636 | 406 | `public static void main(String[] args) throws Exception` |  |
| 2044 | 25 | `static void acuteSicknessReads()` | R0h: cause acute sickness before exercising its readers; empty 1900 shares cannot catch a mutating read. |
| 2071 | 36 | `static Map<String, Double> adviceReads(Game g)` | The build advice's reads (0.7.51), each a figure: what readEverything() reads, and afterALoad() compares. |
| 2109 | 3 | `static long shallowOffers(LandMarket market)` | How many of a land office's offers standing hold shallow sea (ET1). |
| 2114 | 3 | `static double[] handRelief(double dry)` | A ground by relief given by hand (ET1): of `dry` km2 of dry ground, half flat, three tenths foothill, 15% steep and 5% very steep, and 0.004 km2 of shallow sea (a fiat figure: the fixture's world has no sea) - RELIEF_... |
| 2126 | 140 | `static void afterALoad(Game g, GameFiles files)` | THE BUILD ADVICE READS SAVED STATE (0.7.51): its new reads - the businesses' growth, the land office's price, the high schools' leavers (not getNewDiplomas(), this month's flow, NaN after a load), the higher schools' ... |
| 2275 | 64 | `static void onEarth(GameFiles files) throws Exception` | A CITY ON THE REAL EARTH (0.7.121, batch E4): reading its world - the founding card of its own spot, the hover's place and province, the sea's depth (the coast's distance, kept by plot), the founding's problem and rec... |
| 2347 | 57 | `static void onTheWorldMarket(Path root) throws Exception` | THE WORLD MARKET AND THE TRADE BY PARTNER (WN3): a city on the twelve-nation fixture world file (written beside the saves and named for the length of this section), played through a January, read fifty times over thro... |
| 2406 | 3 | `static boolean sameFigure(double a, double b)` | Two readings of one figure agree: equal, or both not a number. |
| 2411 | 55 | `static void readTheWorld(Game g)` | Everything a screen reads of the market, the trade by partner and the band the markets stand at. |
| 2468 | 18 | `static void exchangePrint(Game g, Map<String, Double> into)` | The exchange's fingerprint (EM2): each company's quote and last trade, the world's short of it and the collateral, who lends it and the month's fees, what the short paid at the dividends; the short's life. |
| 2488 | 94 | `static void worldPrint(Game g, Map<String, Double> into)` | The world's own fingerprint: the solved year, the prices and scales, the trade by partner's totals, every market's band. |
| 2583 | 1 | `private static double finiteOrMinusOne(double v)` |  |
| 2585 | 7 | `static void cleanUp(Path root)` |  |

