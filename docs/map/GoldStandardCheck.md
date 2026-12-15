# GoldStandardCheck.java - 1,451 lines · 42 methods · 21 constants · harnesses

`ham/citybuildersim/GoldStandardCheck.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The gold standard (batch GD3; spec-gold-money 4.3): the D$ on Gold, a mint price that keeps its value when it is entered, the rate held inside the gold points of the
> centre that moves with gold, the sale paid in gold first and the purchase made into gold, the cover that breaks it, doubt that grows as the cover thins, the central bank
> defending the gold, the US$'s three dates that open a decision, the notice that stands while one is open, and the save that carries the mint.
> 
> WHY. Gold is the only regime whose centre is not a number the player typed: it is the mint price over a price the world moves every month, so the rate can be held
> where it was at a centre that is falling, and the vault that pays for it is the one thing the law counts. A mint struck a digit off would change the D$'s value on the
> day it is entered; a centre that did not move with gold would hold the rate to a price that is gone; a sale paid out of the dollars would leave the gold the law counts
> where it was; a cover floor read against the wrong side, or one that also stopped a purchase, would break a city for filling its vault; a doubt that did not thin with
> the cover would break a fully covered city or never break a bare one; and an answer to a date that did not reach the dial, the notice, the log and the save would be a
> button that did nothing. Each section says against which constant or getter it is judged, and a fixture CAUSES the condition it asserts: the trade that weakens or
> strengthens the shadow, the gold bought into the vault and forgotten as a set-up, the money base that puts the cover on the right side of the floor, and a town played
> to the month the dollar left gold.
> 
> What this has to prove:
>   1. ENTERING GOLD KEEPS THE D$'S VALUE: the mint price is the day's rate times gold's US$ price (D$20.6718 an ounce at a rate of 1.00), the mint rate and the centre
>      are the day's rate; refused where gold has no price; setMintPrice() moves the centre to the typed price over gold's; leaving Gold keeps the gold in the vault.
>   2. THE GOLD POINTS HOLD THE RATE; GOLD IS PAID FIRST AND BOUGHT: past the weak edge the rate is goldWeakEdge() and the sale comes out of the ounces, the US$ untouched;
>      past the strong edge it is goldStrongEdge() and the purchase goes into the ounces; inside the points nothing is dealt; a band of GOLD_POINTS deals the same dollars.
>   3. THE CENTRE MOVES WITH GOLD, FOLLOWING HOLDS IT: the centre each month is the mint price over that month's price, by February 1934 the March 1933 centre times
>      PAR_1900 / PAR_1934; following keeps it at the mint rate; staying leaves the mint price where it was.
>   4. THE COVER BREAKS IT: a sale that would leave the cover under COVER_RATIO (over M0 less the sale retired, since FB14) breaks the month (BreakCause.COVER, Float, where breakLanding() says, nothing sold) and one
>      that leaves it just over holds; a purchase under the floor holds; the vault's VAULT_FLOOR does not break Gold.
>   5. DOUBT IS SCALED BY THE COVER: goldHazard() is hazard() at the legal cover, none at a full cover, half way between at the midpoint; counted over seeded twins.
>   6. DEFEND THE GOLD SETS THE DIAL (a bare DebtManager): goldSpread(), goldRate() under each aim and the autopilot off, dropGoldAim() writing nothing, tiedRate().
>   7. A TOWN ON GOLD THROUGH 1933 AND 1934 (the full file only): one town with gold in its vault played to March 1933, saved, loaded three times to answer the US$'s
>      April 1933 date (stay, follow, leave). Its months on Gold are caused (FS10): the cover is held at HELD_COVER, a full one, by gold bought by name.
>   8. THE NOTICE: raised the month the date opens, standing while it is open, settled the month after it is answered; none in a city that is not on gold.
>   9. THE DIAL IN THE TOWN: goldRate() as Game struck it, at the cover the month's top holds still (HP1 item 1, FS10), the inflation rule under that aim, and a break that drops the aim without a decision line.
>  10. SAVED MID-GOLD: an event open and following the dollar, slots 152-155, the regime and the aim as they were, and the next twelve months to the bit.
>  11. GD2'S TWO FINDINGS: a price that is NaN is no throw in Game.priceOrNaN(); a money that is gold's code is none of the eight's, and gold gets no share of the trade.
>  12. LEAN IS THE DEFAULT: a new town has no mint, no event, no gold, and deals none.
>  13. THE GOLD'S SALES RETIRE M0 (FB14; GD3's review, item 6): in a town founded on gold, what a reprice sold of gold is due back (CentralBank.getGoldRedeemDue()), the
>      next month's top retires it from the reserves (getGoldRedeemed(), the audit's two lines), most of it retired and only what the reserves could not pay the bank's
>      equity spent (GD3 spent it all), the town on Gold all 120 months, the bank keeps nothing every month; and booked by hand, a sale lowers M0 by itself, and one
>      past the reserves retires them and spends the rest.
>  14. THE START-ON-GOLD BOX (FB14; GD3-F): through the founding model, not the screen - Standard, Lean and Wealthy put the whole vault into gold and found on Gold,
>      the cover held at month 1; a custom vault deeper than 40% of the treasury keeps the rest in dollars; the box off holds no gold; both doors (newGame() and a
>      new Game's run()); a 1900 founding leaves Canada's peg for it; and Insane, with no vault, founds on dollars. The box's line reads Founding's figures
>      (dollarsUsd(), goldShareOfTreasury(), goldCoversTheLaw(); REV-FB14): Standard's whole vault covers 25% of the treasury, not the law's 40%.
>  15. THE DATES PASS IT BY (FB14; REV-FB14): a 1900 box city on Standard stays on its own Gold through August 1914 (Canada's suspension) and July 1926 (its
>      return): neither date floats it nor pegs it, it is never on Canada's peg, and the cover each month reads M0 after the last sale's retirement.
> 
> Money is in thousands, as everywhere; gold is in thousands of ounces, as the vault keeps it.

**Uses:** [ForeignAccounts](ForeignAccounts.md) (136), [Game](Game.md) (47), [DebtManager](DebtManager.md) (46), [Founding](Founding.md) (30), [CurrencyRegimeCheck](CurrencyRegimeCheck.md) (29), [GoldPrice](GoldPrice.md) (28), [MoneyAudit](MoneyAudit.md) (23), [CentralBank](CentralBank.md) (19), [Bank](Bank.md) (8), [BankRules](BankRules.md) (7), [PolicyDates](PolicyDates.md) (5), [Nations](Nations.md) (4), [DecisionLog](DecisionLog.md) (3), [Notice](Notice.md) (3), [WorldEconomy](WorldEconomy.md) (3), [PegAnchorCheck](PegAnchorCheck.md) (2), [WorldMoneys](WorldMoneys.md) (2), [GameFiles](GameFiles.md) (2), [HouseholdBalance](HouseholdBalance.md) (1), [PriceLevel](PriceLevel.md) (1), [BankRulesCheck](BankRulesCheck.md) (1)

**Used by (3):** [ExchangeRateCheck](ExchangeRateCheck.md), [ReformFields](ReformFields.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 122 | THE FIXTURES |
| 162 | 1. ENTERING GOLD KEEPS THE D$'S VALUE |
| 248 | 2. THE GOLD POINTS HOLD THE RATE; GOLD IS PAID FIRST AND BOUGHT |
| 339 | 3. THE CENTRE MOVES WITH GOLD; FOLLOWING HOLDS IT |
| 406 | 4. THE COVER BREAKS IT |
| 478 | 5. DOUBT IS SCALED BY THE COVER |
| 542 | 6. DEFEND THE GOLD SETS THE DIAL |
| 612 | THE TOWN (7-10): one town played to March 1933, saved once, loaded for each |
| 897 | 11 and 12 |
| 939 | 13-14. FB14: THE GOLD'S OWN DEFENCE, AND THE START-ON-GOLD BOX |
| 1120 | 15 |
| 1313 | 16. GM1: NO MORE THAN IT MADE - the treasury's payments to a central |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 57 | `GoldStandardCheck.out` | `System.out` |  |
| 59 | `GoldStandardCheck.LEAN` | `ForeignAccounts.Regime.LEAN, FLOAT = ForeignAccounts.Regime.FLOAT, BAND = For...` |  |
| 61 | `GoldStandardCheck.LEFT_1933` | `ForeignAccounts.GoldEvent.LEFT_1933, PAR_1934 = ForeignAccounts.GoldEvent.PAR...` |  |
| 65 | `GoldStandardCheck.GOLD` | `ForeignAccounts.GOLD` | Gold's index in the vault, and the trade a quiet currency settles on, and a vault no fixture of these can empty. |
| 66 | `GoldStandardCheck.TRADE` | `CurrencyRegimeCheck.TRADE, DEEP = CurrencyRegimeCheck.DEEP` |  |
| 69 | `GoldStandardCheck.PRICE` | `GoldPrice.PAR_1900` | Gold's price while the statute fixes it at the first par, US$ an ounce: the price the bare currencies are handed unless a section moves it. |
| 344 | `GoldStandardCheck.FIRST` | `GoldPrice.FLOAT_START - 1, LAST = GoldPrice.FLOAT_START + GoldPrice.FLOAT_STEPS` | The months of the US$'s leaving gold: March 1933, the last month at the first par, to February 1934, the first at the second. |
| 483 | `GoldStandardCheck.SEEDS` | `100, MONTHS = 12` | How many seeded currencies and months the doubt is counted over. |
| 486 | `GoldStandardCheck.LEGAL` | `ForeignAccounts.COVER_RATIO * 1.001` | The legal cover a sale does not break: just over COVER_RATIO, by more than a month's sale of this deep a vault takes off it. |
| 617 | `GoldStandardCheck.SLOT` | `2` | The slot the shared town is saved to, in the harness's own scratch folder (GameFiles.scratch): never one of the nine. |
| 620 | `GoldStandardCheck.GOLD_LOCAL` | `40_000` | The founders' money put into gold by name, D$ thousands: with less the cover (gold at the mint price over M0) falls under the floor on the way to 1933 and the city is off gold before the dates. |
| 623 | `GoldStandardCheck.HELD_COVER` | `1` | The cover section 7 holds the town's gold at or over at every month's end on its way to 1933 (FS10): a full one, at which doubt has no chance (ForeignAccounts.goldHazard(gap, 1) is nothing, section 5). |
| 626 | `GoldStandardCheck.MIDWAY` | `(ForeignAccounts.COVER_RATIO + DebtManager.GOLD_DEFENCE_FROM) / 2` | The cover section 9 sets the town's gold to, between the floor and the defence's own: where the autopilot's spread is neither nothing nor the whole. |
| 629 | `GoldStandardCheck.QUIET_SLOT` | `4` | The slot section 9 saves its town to after the quiet month, in the same scratch folder as SLOT (and not section 10's). |
| 632 | `GoldStandardCheck.M0_FLOOR` | `5_000` | The base section 9 puts under the town when its own is less, D$ thousands: what the central bank held in March 1933 on the path without the builders' trade (4,964), so the gold the cover keeps outlasts the months' pay... |
| 954 | `GoldStandardCheck.REDEEM_MONTHS` | `120` | The months section 13 plays its town on Gold, looking for the gold's sales. |
| 957 | `GoldStandardCheck.RESERVES_BY_HAND` | `4` | The reserves section 13 has the bank borrow at the window before its sale by hand (ASH3), D$4k: four of its D$1k sales, so the reserves can pay one whatever its 120 months left of them. |
| 1050 | `GoldStandardCheck.DEEP_VAULT_USD` | `Game.FOUNDING_CASH` | A custom founding whose vault is the treasury's worth: deeper than the law's 40%, so the box keeps the rest in dollars. |
| 1319 | `GoldStandardCheck.MADE` | `100` | The overdraft the fixtures' bank made for the treasury, and the paper it bought in new money, D$k each: M0 twice this before the gold. |
| 1322 | `GoldStandardCheck.GOLD_TOOK` | `1.8 * MADE` | What the gold's sales took home of it before the payment, D$k (settleGoldRedeemed(), FB14): nine tenths, the reserves left a tenth. |
| 1366 | `GoldStandardCheck.FEW` | `0.09, ASKED = 0.45` | REV-GM1's case: reserves of 0.09 under a payment of 0.45, which issuing the lent 0.36 and retiring the 0.45 took to -2^-54. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 56 | `static int fails` |  |
| 634 | `static Game shared` |  |
| 635 | `static double entryRate, coverMarch1933, centreMarch1933` |  |
| 653 | `Game g` |  |
| 654 | `ForeignAccounts fx` |  |
| 655 | `boolean leftOpen, noticeStood, noticeResolved, parOpen, parNoticeStood, wordedAnswer, centreHeld` |  |
| 656 | `int raised, resolved, answeredIn, onGoldMonths` |  |
| 657 | `double centreFeb, rateFeb, worstOff` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 54 | 1398 | **type** `public class GoldStandardCheck` | The gold standard (batch GD3; spec-gold-money 4.3): the D$ on Gold, a mint price that keeps its value when it is entered, the rate held inside the gold points of the centre that moves with gold, the sale paid in gold ... |
| 71 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 77 | 5 | `static void same(String label, double actual, double expected)` | Equal to the bit (and so a -0.0 is not a 0.0). |
| 84 | 5 | `static void close(String label, double actual, double expected, double tol)` | Equal within a share of the expected. |
| 91 | 1 | `static boolean within(double actual, double expected, double tol)` | Whether a figure is within a share of another: the loops' accumulator. |
| 94 | 1 | `static void quietly(Runnable work)` | Runs a piece of work with the game's narration sent nowhere. |
| 96 | 25 | `public static void main(String[] args) throws Exception` |  |

### THE FIXTURES (lines 122-161)

| line | len | member | says |
|---:|---:|---|---|
| 127 | 6 | `static double[] rates(double goldUsd)` | The eight's rates (VaultMoneysCheck's cross rates) with gold at this price an ounce as the ninth. |
| 138 | 9 | `static ForeignAccounts onGold(double exports, double imports, double usdK, double goldK, long seed, double cover)` | A settled currency on this trade whose vault holds usdK in dollars and goldK in gold (bought by name at PAR_1900, then forgotten as a set-up and not a deal, as the vault of every fixture is), put on Gold at the rate o... |
| 149 | 4 | `static void month(ForeignAccounts fx, double goldUsd, double exports, double imports)` | One month of this trade with gold at this price handed first. |
| 155 | 6 | `static ForeignAccounts bandOfThePoints()` | A band of the gold points' width centred on the rate of the day, on a deep vault of dollars: the twin whose rule Gold's hold is. |

### 1. ENTERING GOLD KEEPS THE D$'S VALUE (lines 162-247)

| line | len | member | says |
|---:|---:|---|---|
| 166 | 81 | `static void enteringGoldKeepsTheValue()` |  |

### 2. THE GOLD POINTS HOLD THE RATE; GOLD IS PAID FIRST AND BOUGHT (lines 248-338)

| line | len | member | says |
|---:|---:|---|---|
| 252 | 86 | `static void theGoldPointsHoldTheRate()` |  |

### 3. THE CENTRE MOVES WITH GOLD; FOLLOWING HOLDS IT (lines 339-405)

| line | len | member | says |
|---:|---:|---|---|
| 346 | 59 | `static void theCentreMovesWithGold()` |  |

### 4. THE COVER BREAKS IT (lines 406-477)

| line | len | member | says |
|---:|---:|---|---|
| 410 | 67 | `static void theCoverBreaksIt()` |  |

### 5. DOUBT IS SCALED BY THE COVER (lines 478-541)

| line | len | member | says |
|---:|---:|---|---|
| 489 | 23 | `static double[] doubtRun(double cover)` | The doubt over SEEDS seeded gold currencies held at a gap of about a quarter above the centre, each kept at this cover: breaks by doubt, by cover, the expected and its sd, the months' hazard range. |
| 513 | 28 | `static void doubtIsScaledByTheCover()` |  |

### 6. DEFEND THE GOLD SETS THE DIAL (lines 542-611)

| line | len | member | says |
|---:|---:|---|---|
| 546 | 65 | `static void defendTheGoldSetsTheDial()` |  |

### THE TOWN (7-10): one town played to March 1933, saved once, loaded for each (lines 612-896)

| line | len | member | says |
|---:|---:|---|---|
| 637 | 5 | `static Game reload(Game from, int slot)` |  |
| 643 | 1 | `static int world(Game g)` |  |
| 645 | 5 | `static boolean said(Game g, int from, String text)` |  |
| 652 | 7 | **type** `static final class Run` | One answer's run from March 1933 to February 1934 (or the month the city came off gold). |
| 660 | 40 | `static Run through(Game from, ForeignAccounts.GoldChoice answer, String said)` |  |
| 701 | 72 | `static void aTownOnGoldThroughNineteenThirtyThreeAndFour()` |  |
| 774 | 81 | `static void theDialInTheTown()` |  |
| 856 | 34 | `static void savedMidGold()` |  |
| 891 | 1 | `static double[] figures(Game g)` |  |
| 893 | 1 | `static boolean sameBits(double[] a, double[] b)` |  |
| 895 | 1 | `static void play(Game g, int months)` |  |

### 11 and 12 (lines 897-938)

| line | len | member | says |
|---:|---:|---|---|
| 901 | 25 | `static void gdTwosTwoFindings()` |  |
| 927 | 11 | `static void leanIsTheDefault()` |  |

### 13-14. FB14: THE GOLD'S OWN DEFENCE, AND THE START-ON-GOLD BOX (lines 939-1119)

| line | len | member | says |
|---:|---:|---|---|
| 944 | 8 | `static Game founded(String label, Founding f)` | A city founded through newGame(), the founding screen's door (UserInterface.foundCity()), in the harness's own scratch folder. |
| 959 | 89 | `static void theGoldsSalesRetireMZero()` |  |
| 1052 | 67 | `static void theStartOnGoldBox()` |  |

### 15 (lines 1120-1312)

| line | len | member | says |
|---:|---:|---|---|
| 1124 | 52 | `static void theDatesPassItBy()` |  |
| 1178 | 72 | `static int[] playedWindowArrears(Game g)` | Continue the already played city after the fixed calendar proof; actual paper, vault, reserve and month operations cause arrears. |
| 1252 | 60 | `static void windowStillOwedAfterGold()` | Cause the RES3 condition by native gold retirement, without changing the calendar town or relying on an incidental default funding path. |

### 16. GM1: NO MORE THAN IT MADE - the treasury's payments to a central (lines 1313-1451)

| line | len | member | says |
|---:|---:|---|---|
| 1329 | 11 | `static CentralBank madeAndRetired(boolean deep)` | A bank that made MADE for the treasury's overdraft and MADE more for the city's paper, through its own calls as the month makes them, and, unless deep, whose gold's sales then retired GOLD_TOOK of it (goldPaidOut() at... |
| 1342 | 1 | **type** `interface TreasuryPayment` | One of the treasury's payments to the bank, as the month books it, returning what the bank took in money. |
| 1342 | 1 | `double pay(CentralBank cb, double x)` _(in GoldStandardCheck.TreasuryPayment)_ |  |
| 1344 | 20 | `static void noMoreThanItMade()` |  |
| 1369 | 16 | `static void toTheBit()` | Each payment past the reserves leaves M0 at nothing to the bit, not a rounding under it, which the cover would read as covered. |
| 1391 | 13 | `static void theRoomInTheMonthsOrder()` | REV-GM1 delta 2's first case: reserves of 1, gold of 0.7 and a buyback of 0.3 due at the top of the month. |
| 1406 | 8 | `static void theCutSumsItsPieces()` | REV-GM1's case for the sale's cut: par faces 0.75 and 1.25 cut to a room of 1, whose total scaled apart came out a ULP over its pieces. |
| 1420 | 31 | `static void pastTheReserves(String what, double x, boolean lends, TreasuryPayment payment)` | One treasury payment of x, on a bank whose reserves the gold took down under it and on a deep one: the treasury pays x on its line and is handed back what the bank lent it (Game.centralBankLentBack()), or, repaying, p... |

