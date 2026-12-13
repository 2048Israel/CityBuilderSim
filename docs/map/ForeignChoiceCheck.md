# ForeignChoiceCheck.java - 1,817 lines · 60 methods · 35 constants · harnesses

`ham/citybuildersim/ForeignChoiceCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The choices that use the foreign crews (FC2b): a payer - a business by its own sum, the city from its card - hands its
> share of one site's remaining work to the foreign crews, who build it on that site at the pace and price struck then;
> held on the calm city of ConstructionTrapCheck (its landlords' Houses on site at 0.8 of the knee), the queue at home made
> long by standing Paved Roads, whose repairs take the sites' month.
> 
> WHY. Jerus, 2026-11-22 (docs/queue/FC2.md, "## FC2b"): "allowing businesses to even decide to pay more to finish sooner
> (for example, something finished in 20 months is better than something finished in 100 months, cause thats 80 more
> months of paying interest...)", and "also let the city itself do it, like per building, aka for example if roads are
> causing the issues then you could pay more to get just roads fixed". So the money spent already is sunk and only the work
> still to do moves; a business moves when the extra is under what the months saved are worth to it, and stays when it is
> over; the city pays from its treasury what its card shows and its site opens sooner; one order leaves a shared site and
> the others' progress is not touched; and every dollar is booked once. The model is BuildersShort (the arithmetic, THE
> CHOICE TO FINISH SOONER), BuildingsStacks (the home and abroad contracts of one stack), ConstructionControl (G. ABROAD),
> BuildingManager (abroadTermsOf(), handSiteAbroad(), advanceConstruction()), Game (investorsHandAbroad(), abroadPreview(),
> handSiteAbroad(), settleCrewsOnSites()) and sectors.Construction (payCrewsOnSites()). ForeignCrewsCheck holds FC2's own
> crews, the threshold and the pooled book; this holds what a payer chooses on top of them.
> 
> What this has to prove:
>   1. THE ARITHMETIC: sitePace() floors at the depot, caps at the points and at a finite build-time cap, and is the points
>      over the threshold's months otherwise; monthsAbroad() rounds up; broughtForward() is linear in its earnings, tends to
>      perMonth x (Wh - Wa) as the rate goes to nothing, is P / i x (1 + i)^-Wa for a home start endless, and is the sum of
>      the discounted months; and interestSaved(C) + broughtForward(P - C x i) is broughtForward(P): the two parts, no
>      double count.
>   2. A BUSINESS MOVES WHEN THE EXTRA IS UNDER ITS SAVING AND STAYS WHEN IT IS OVER: twin cities built the same, the
>      landlords' Houses on a long queue, differing in the exchange rate alone; the foreign crews would finish it sooner in
>      both, and the extra net of the tax recovered is under the saving at broughtForward() in the one that hands the site
>      to them and over it in the one that does not.
>   3. A HALF-BUILT SITE MOVES ON ITS REMAINING WORK ALONE: with months of work on it, a business's site and the city's
>      each hand over their payer's share of the points owed, not the points on site; the extra is struck on them; the
>      stack's progress and its finished buildings are what they were, and the record owes those points. A site FC2 holds
>      a claim on hands its share less that pooled claim (the terms alone: with his book busy the card is not open).
>   4. ONE ORDER'S BUILDINGS LEAVE A SHARED STACK AS SETTLED: the city's contract on a stack the landlords share is the same
>      at the handover, and then earned at the home part's fraction while the landlords' abroad one is earned at the abroad
>      part's, the earned dues summing to the stack's revenue due.
>   5. THE CITY'S SITE HANDED ABROAD FINISHES SOONER AT THE CARD'S PRICE: twins on a long queue, in one the card is open and
>      the handover is made; the treasury pays the card's extra, the site's last building opens sooner than in the twin,
>      the crews billed on it are its points at the card's price, and the card's months and interest saved are its getters'.
>   6. THE MONEY IS BOOKED ONCE: the payer's payment is in the builders' order book (unearned revenue up by the gross
>      extra) and is earned as the abroad part is built; the crews' bill is an import of the builders, the month after, in
>      the audit's TRADE scope and the national and foreign accounts; every month of it balanced.
>   7. THE SAVED CHOICE: a city with a record half done, saved and loaded, has the record and the abroad contracts it had
>      and plays on month for month as its live twin.
>   8. A WAIT AT HOME THAT NEVER ENDS CROSSES A SAVE (REV-FC2b-1): the terms of a site read at a wait output of nothing have an endless
>      wait at home; the record made of them keeps it as the greatest finite wait and every figure it keeps finite, so that DataSave's Gson,
>      which writes no infinity, saves the city; loaded, the record is the same field for field and plays on as its live twin. In the city's
>      own read no wait is endless: the contractor's month keeps orderWaitOutput() over nothing when the repairs take every point.
>   9. A PAVING HANDED ABROAD (ConstructionControl, F): the city's Paved Road site that paves its gravel roads is handed by its card; the
>      record owes the paving's whole work, nothing of it stays at home, and the gravel roads retire as the paved roads open, all of them in
>      fewer months than in the twin that keeps the paving at home.
>  10. THE PAYMENT'S TWO REFUSALS, BOTH SIDES EACH: a business that must borrow its extra moves when the bank lends it (its debt up by the
>      shortfall, its cash what the loan and the extra leave) and stays, nothing booked, when the bank will not (its borrowing barred); the
>      city moves when its treasury holds the card's extra and is refused, nothing booked, when it holds less (it cannot borrow).
>  11. A SHARE OF A CONTRACT (FC3): on a site his pooled book claims over nine tenths of, the points handed take their share of the payer's
>      contract - value, units, allowance and points - and the rest stays at home with the claim, so no month the home crews draw its material
>      has nothing to earn and the contract holds something while points are owed; over the site's life, the home crews last, the book earns
>      what was paid to the cent on both parts, the material drawn is the material owed, the builders' book keeps with the sites', the
>      accounts' construction is the builders' work, GDP the sum of its sides and the year's of its months, and no month's is negative.
>  12. ...handed a SECOND time when the first is built, by the city's card, with an order placed between them.
>  13. ...schools of it DEMOLISHED while the record stands, and the site CANCELLED when its part abroad is built: the refund is what the
>      contract held after the month's work. With a record standing a cancel is refused (section 12).
> ... (11 more lines in the source)

**Uses:** [BuildersShort](BuildersShort.md) (62), [Game](Game.md) (59), [ConstructionControl](ConstructionControl.md) (49), [BuildingsStacks](BuildingsStacks.md) (44), [BuildingManager](BuildingManager.md) (30), [BuildingsTemplate](BuildingsTemplate.md) (28), [ConstructionTrapCheck](ConstructionTrapCheck.md) (12), [ForeignCrewsCheck](ForeignCrewsCheck.md) (9), [Construction](Construction.md) (7), [MoneyAudit](MoneyAudit.md) (6), [EconomyManager](EconomyManager.md) (5), [JobType](JobType.md) (4), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (3), [BusinessDebtManager](BusinessDebtManager.md) (3), [DeathCareFirstCheck](DeathCareFirstCheck.md) (2), [Founding](Founding.md) (2), [Fitout](Fitout.md) (2), [TaxPolicy](TaxPolicy.md) (2), [Sector](Sector.md) (2), [GameFiles](GameFiles.md) (2), [TempDirs](TempDirs.md) (1), [InvestCheck](InvestCheck.md) (1), [ResearchCatalog](ResearchCatalog.md) (1), [Sectors](Sectors.md) (1), [NewUnit](NewUnit.md) (1), [BuildAdvice](BuildAdvice.md) (1), [LandManager](LandManager.md) (1), [NationalAccounts](NationalAccounts.md) (1)

## Sections

| line | section |
|---:|---|
| 219 | 1. THE ARITHMETIC |
| 324 | THE DECIDING QUANTITIES |
| 486 | 2. MOVE OR STAY |
| 558 | 3. A HALF-BUILT SITE |
| 628 | 4. A SHARED STACK |
| 726 | 5. THE CITY'S SITE |
| 820 | 6. THE MONEY |
| 905 | 7. THE SAVED CHOICE |
| 1000 | 8. A WAIT AT HOME THAT NEVER ENDS, SAVED |
| 1128 | 9. A PAVING HANDED ABROAD |
| 1216 | 10. THE PAYMENT'S TWO REFUSALS |
| 1308 | 11 - 17. A SHARE OF A CONTRACT (FC3) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 104 | `ForeignChoiceCheck.STRONG_SHARE_OF_CAP` | `0.125` | The first share of the foreign crews' excess at the strong D$ of section 2's mover (BuildersShort.capShare() over this many): the stayer keeps the city's own rate, the share the cap. |
| 107 | `ForeignChoiceCheck.SEARCH_FROM` | `12, SEARCH_STEP = 1` | The months queued at home at which the search for the twins' queue starts, and the step it takes: a month at a time, so the crossing is not stepped over. |
| 110 | `ForeignChoiceCheck.SEARCH_TO` | `60` | The months queued at home past which the search gives up: a premium past the crews' excess makes every move free, and there is no pair of rates to tell apart. |
| 113 | `ForeignChoiceCheck.PAYER_CASH_TIMES` | `100` | The landlords hold this many times the cost of their Houses on site in cash, so the extra is never borrowed: the saving is then judged at the loan rate of nothing borrowed. |
| 121 | `ForeignChoiceCheck.CROWD_STORES` | `200` | The crowd the town takes in before the landlords' Houses are ordered (RES3): this many Convenience Stores stand, their posts open, and this many people arrive. |
| 122 | `ForeignChoiceCheck.CROWD_PEOPLE` | `2500` |  |
| 125 | `ForeignChoiceCheck.HALF_BUILT_MONTHS` | `3` | Section 3's months worked on a site before it is handed: some of its buildings finished, one part built. |
| 128 | `ForeignChoiceCheck.CLAIM_SCHOOLS` | `6` | ...and the city's Middle Schools ordered past the threshold in its second case, so that FC2 keeps a claim on the site (REV-FC2). |
| 131 | `ForeignChoiceCheck.CITY_HOUSES` | `60` | Section 4's Houses the city orders on the landlords' site: a share of it. |
| 134 | `ForeignChoiceCheck.SCHOOL` | `"Middle School"` | Section 5's site: Middle Schools the city orders when the landlords' Houses are built, and the months queued at home it stands at: long, and under the point where the home premium passes the crews' excess. |
| 135 | `ForeignChoiceCheck.SCHOOLS` | `2` |  |
| 136 | `ForeignChoiceCheck.CITY_QUEUE_MONTHS` | `25` |  |
| 139 | `ForeignChoiceCheck.MOST_MONTHS` | `60` | The most months a site is played for to see its last building opened, and the months a record is followed. |
| 142 | `ForeignChoiceCheck.BEFORE_THE_SAVE` | `2, AFTER_THE_SAVE = 4` | The months played on before a save (the record half done), and after it, in both twins. |
| 145 | `ForeignChoiceCheck.PAVINGS` | `2` | Section 9's gravel roads the city orders paved: a pair, whose paving at 25 months queued at home still leaves the crews' excess over the home premium (the extra is something). |
| 148 | `ForeignChoiceCheck.SHORT_CASH_SHARE` | `0.5` | Section 10(a)'s landlords hold this share of the gross extra they would pay, so that they must borrow the rest. |
| 151 | `ForeignChoiceCheck.TREASURY_OVER` | `2, TREASURY_UNDER = 0.5` | Section 10(b)'s treasury holds this many times the card's extra when it can pay and this many when it cannot (the city never borrows: Game's government). |
| 154 | `ForeignChoiceCheck.SCRATCH_SLOT` | `ConstructionTrapCheck.SCRATCH_SLOT` | The slot the saved city is written to, in its own scratch folder. |
| 221 | `ForeignChoiceCheck.INF` | `Double.POSITIVE_INFINITY` |  |
| 561 | `ForeignChoiceCheck.A_POINT` | `1, HALF_TICK =.5` | A half-built site's figures differ by a point of work at the least (work is done in whole points); half a point is read as rounding, so 1,629 owed of 1,630 on site is told apart and a figure read off the site is not. |
| 1003 | `ForeignChoiceCheck.RECORD_FIGURES` | `{ "points", "owed", "materials", "pace", "pricePerPoint", "paid", "monthsHome...` | The figures a record keeps as numbers: the ones differ() compares. |
| 1311 | `ForeignChoiceCheck.CLAIMED_SITE_SCHOOLS` | `48` | Section 11's site: the city's Middle Schools, about 100,000 points, and the points of it the city's crews can be quoted: the rest is past the threshold, on FC2's pooled book. |
| 1312 | `ForeignChoiceCheck.CLAIMED_HOME_POINTS` | `5300` |  |
| 1315 | `ForeignChoiceCheck.CLAIMED_SHARE` | `0.94` | The least of the site's points his book claims there: the share the Pulp Mill of docs/queue/FC3.md had, 85,064 of 90,400. |
| 1318 | `ForeignChoiceCheck.CLAIMED_MOST_MONTHS` | `120, CLAIMED_BEFORE_THE_SAVE = 5` | The most months such a site is played to its end, and the months played before a save in the middle of a handover. |
| 1321 | `ForeignChoiceCheck.SECOND_SCHOOLS` | `2` | Section 12's schools ordered on the site when the first handover is built: with his book all the queue there is, they go on at home whole. |
| 1324 | `ForeignChoiceCheck.FAST_HOME_MONTH` | `20_000` | Section 14's site output: enough that the city's crews build the home part while the crews abroad are still on theirs. |
| 1327 | `ForeignChoiceCheck.FAILING_HOUSES` | `1500` | Section 15's landlords' Houses, past the threshold by most of them, and the hole their till is put in, in the cost of all of them. |
| 1328 | `ForeignChoiceCheck.FAILING_SHORT_OF_COST` | `2` |  |
| 1331 | `ForeignChoiceCheck.UNEQUAL_CITY_HOUSES` | `600` | Section 18's city Houses, and the part of their material its yard holds when they are ordered: the landlords', ordered with the yard empty, draw all of theirs. |
| 1332 | `ForeignChoiceCheck.UNEQUAL_YARD` | `0.9` |  |
| 1334 | `ForeignChoiceCheck.UNEQUAL_APART` | `0.1` | The least the two splits of the units part by, of the wider: a fixture whose payers were alike would not tell them. |
| 1337 | `ForeignChoiceCheck.SITES_MONTH` | `4500, HIS_MONTH = 4250` | Section 17's contractor: the sites' month, the points of it that are his, and his price in the site's own rate. |
| 1338 | `ForeignChoiceCheck.HIS_DEAR_PRICE` | `4` |  |
| 1341 | `ForeignChoiceCheck.A_CENT` | `1e-5` | A cent, in the city's money (thousands). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 157 | `static int checked` | The assertions made here. |
| 1372 | `final Game g` |  |
| 1373 | `final BuildingManager bm` |  |
| 1374 | `final BuildingsStacks s` |  |
| 1375 | `final String key` |  |
| 1376 | `final Construction c` |  |
| 1378 | `double paid, units` | What the site's payers have paid that was not earned, and the material owed, at the start and as more is ordered or paid. |
| 1379 | `double revenue, drawn, dues, recognised, accounts, refunded` |  |
| 1380 | `int months, played, unpaidDraws, emptyContracts, negativeGdp, firstUnpaid` |  |
| 1381 | `double worstBooks, worstContracts, worstGdp, worstLedger, worstUnits, worstDraw, unpaidUnits, leastGdp` |  |
| 1382 | `boolean annual` |  |
| 1383 | `final List<Double> gdps` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 101 | 1717 | **type** `public class ForeignChoiceCheck` | The choices that use the foreign crews (FC2b): a payer - a business by its own sum, the city from its card - hands its share of one site's remaining work to the foreign crews, who build it on that site at the pace and... |
| 160 | 5 | `static void check(String label, boolean ok)` | One assertion: the label reads as a sentence; a failing one prints FAIL, and `fails` (ConstructionTrapCheck's) is the exit code. |
| 167 | 5 | `static void check(String label, boolean ok, String shown)` | ...with what was read, printed whether or not it held. |
| 174 | 4 | `static void near(String label, double actual, double expected, double tol)` | Two figures within `tol` of each other, absolutely or of the expected, whichever is the larger. |
| 180 | 3 | `static void exact(String label, double actual, double expected)` | Two figures the same to the bit. |
| 184 | 34 | `public static void main(String[] args) throws Exception` |  |

### 1. THE ARITHMETIC (lines 219-323)

| line | len | member | says |
|---:|---:|---|---|
| 223 | 100 | `static void arithmetic()` |  |

### THE DECIDING QUANTITIES (lines 324-485)

| line | len | member | says |
|---:|---:|---|---|
| 332 | 2 | **type** `record Verdict(BuildingManager.AbroadTerms terms, double gross, double cost, double perMonth, double rate, ...` | What a business's test reads for its site (Game.investorsHandAbroad()), read the way it reads them and from the model's own getters: the terms a handover would strike, the extra grossed up for the builders' tax and ne... |
| 335 | 77 | `static void theGroceryLots() throws Exception` |  |
| 413 | 4 | `static BuildingsStacks.Contract contractOf(BuildingsStacks s, String payer)` |  |
| 418 | 17 | `static Verdict verdict(Game g, BuildingsTemplate t, String payer)` |  |
| 436 | 1 | `static boolean soonerAbroad(Verdict v)` |  |
| 444 | 36 | `static Game choiceCity(Path root, String name, int played, long cityHouses)` | A calm city with the landlords' Houses on site, rich in cash, the queue at home made long by standing roads until the landlords' sum can go either way on the exchange rate alone: at the strong D$ the extra they would ... |
| 482 | 1 | `static double strongRate(Game g)` | The rate a mover is struck at: the first share of the crews' excess the fixture's strong D$ gives. |
| 484 | 1 | `static String key(Game g, String building)` |  |

### 2. MOVE OR STAY (lines 486-557)

| line | len | member | says |
|---:|---:|---|---|
| 488 | 59 | `static void theTwins(Path root)` |  |
| 549 | 1 | `static double costOnSite(Game g, BuildingsTemplate t, Verdict v)` | The cost of the buildings a verdict's terms stand for, as the landlords' sum read it. |
| 551 | 6 | `static void printVerdict(String who, Verdict v)` |  |

### 3. A HALF-BUILT SITE (lines 558-627)

| line | len | member | says |
|---:|---:|---|---|
| 567 | 40 | `static void halfBuilt(String who, Game g, BuildingsTemplate t, String payer, boolean claimed, Runnable hand)` | One half-built site handed over: the terms read before it (its payer's share of the points owed less FC2's pooled claim, not its points on site; the extra struck on them), the handover made by {@code hand}, and the st... |
| 608 | 19 | `static void theHalfBuilt(Path root)` |  |

### 4. A SHARED STACK (lines 628-725)

| line | len | member | says |
|---:|---:|---|---|
| 631 | 7 | **type** `record Snap(double value, double units, double allowance, double points)` | One contract's figures. |
| 632 | 1 | `static Snap of(BuildingsStacks.Contract c)` _(in ForeignChoiceCheck.Snap)_ |  |
| 633 | 4 | `boolean same(Snap o)` _(in ForeignChoiceCheck.Snap)_ |  |
| 639 | 4 | `static BuildingsStacks.Contract abroadContractOf(BuildingsStacks s, String payer)` |  |
| 644 | 81 | `static void theSharedStack(Path root)` |  |

### 5. THE CITY'S SITE (lines 726-819)

| line | len | member | says |
|---:|---:|---|---|
| 732 | 12 | `static Game citySite(Path root, String name, long schools, int worked, double queueMonths)` | A calm city whose landlords' Houses are built (nothing else on site), the city's Middle Schools ordered, and the queue at home made long by standing roads to CITY_QUEUE_MONTHS; the city's cash given for the extra. |
| 745 | 74 | `static void theCitysSite(Path root)` |  |

### 6. THE MONEY (lines 820-904)

| line | len | member | says |
|---:|---:|---|---|
| 826 | 46 | `static void followTheMoney(String who, Game g, String key, double unearnedBefore)` | The money of one handed site, followed from the handover to its end and two months more: the bills as the builders' imports the month after, in the audit's TRADE scope and the accounts; the payment earned as the abroa... |
| 873 | 1 | `static boolean near2(double actual, double expected, double tol)` |  |
| 875 | 29 | `static void theMoney(Path root)` |  |

### 7. THE SAVED CHOICE (lines 905-999)

| line | len | member | says |
|---:|---:|---|---|
| 908 | 17 | `static List<String> differ(ConstructionControl.Abroad a, ConstructionControl.Abroad b)` | The fields of a record that differ between two, by name; every one compared to the bit. |
| 926 | 10 | `static boolean sameContracts(java.util.Collection<BuildingsStacks.Contract> a, java.util.Collection<BuildingsStacks.Contract> b)` |  |
| 937 | 62 | `static void theSave(Path root)` |  |

### 8. A WAIT AT HOME THAT NEVER ENDS, SAVED (lines 1000-1127)

| line | len | member | says |
|---:|---:|---|---|
| 1006 | 10 | `static String notFinite(ConstructionControl.Abroad r)` | The first of a record's figures that is not finite, or null when every one is. |
| 1021 | 20 | `static Game savedAndLoaded(Path root, String name, Game live, String slotName, String[] why)` | The city saved to the scratch slot of its own folder and loaded into a fresh Game over that folder, held as the live one is (a hold is a harness lever a save does not carry). |
| 1042 | 85 | `static void theEndlessWait(Path root)` |  |

### 9. A PAVING HANDED ABROAD (lines 1128-1215)

| line | len | member | says |
|---:|---:|---|---|
| 1134 | 17 | `static Game pavingCity(Path root, String name)` | A calm city whose landlords' Houses are built (nothing else on site), PAVINGS Gravel Roads standing and their paving ordered on the Paved Road's site, the queue at home made long by standing Paved Roads to CITY_QUEUE_... |
| 1152 | 63 | `static void thePaving(Path root)` |  |

### 10. THE PAYMENT'S TWO REFUSALS (lines 1216-1307)

| line | len | member | says |
|---:|---:|---|---|
| 1219 | 4 | `static double savingBorrowing(Game g, Verdict v, double borrowed)` | The saving the landlords' months saved are worth at the rate of a loan for the shortfall (Game.judged(): the loan's rate; a bond's cheaper coupon can only raise it). |
| 1225 | 8 | `static Game shortMover(Path root, String name)` | Section 2's mover at the strong D$, its landlords' cash cut to SHORT_CASH_SHARE of the gross extra they would pay: they must borrow the rest. |
| 1234 | 73 | `static void thePayment(Path root)` |  |

### 11 - 17. A SHARE OF A CONTRACT (FC3) (lines 1308-1817)

| line | len | member | says |
|---:|---:|---|---|
| 1347 | 7 | `static Game claimedSite(Path root, String name)` | A calm city whose landlords' Houses are built, its sites' month cut by standing roads to CLAIMED_HOME_POINTS over the threshold's months, and the city's schools ordered: their points past the threshold are on FC2's po... |
| 1356 | 7 | `static Game emptyOfHouses(Path root, String name)` | The calm city with the landlords' Houses built: nothing on site. |
| 1365 | 4 | `static void leaveAtHome(Game g, double points)` | Standing roads until the sites' month is at most {@code points} over the threshold's months: the points an order is quoted at home. |
| 1371 | 116 | **type** `static final class Life` | One site's life from the handover on, read after each month: what it drew and earned on both books, and what FC3's fault would show. |
| 1385 | 9 | `Life(Game g, BuildingsTemplate t)` _(in ForeignChoiceCheck.Life)_ |  |
| 1396 | 1 | `double apart()` _(in ForeignChoiceCheck.Life)_ | The builders' book against the sites': unearned revenue less what every site's contracts hold. |
| 1399 | 21 | `void played()` _(in ForeignChoiceCheck.Life)_ | A month of the city's, audited, read. |
| 1422 | 4 | `void advanced(int output)` _(in ForeignChoiceCheck.Life)_ | A month of the sites' alone, at this output: the manager's own advance, with no city's month round it. |
| 1427 | 29 | `void read()` _(in ForeignChoiceCheck.Life)_ |  |
| 1457 | 1 | `boolean done()` _(in ForeignChoiceCheck.Life)_ |  |
| 1460 | 1 | `void more(double value, double material)` _(in ForeignChoiceCheck.Life)_ | More on the site since: an order's contract and material, or what a payer paid over. |
| 1463 | 14 | `void holds(String who, boolean inTheCity)` _(in ForeignChoiceCheck.Life)_ | What holds of every site's life to its end, or to a cancel: the money and the material of it. |
| 1479 | 7 | `void earnsAsItDraws(String who)` _(in ForeignChoiceCheck.Life)_ | FC3's two: no month draws material with nothing to earn, and the contract holds something while points are owed. |
| 1489 | 46 | `static ConstructionControl.Abroad handShare(Life l, BuildingsTemplate t, String payer, boolean byCard)` | The handover of a payer's share of a claimed site, and what it must leave: the part of the contract the points handed are of its own, and the rest at home. |
| 1536 | 24 | `static void theClaimedSite(Path root)` |  |
| 1561 | 25 | `static void theSecondHandover(Path root)` |  |
| 1587 | 37 | `static void theCancelled(Path root)` |  |
| 1625 | 22 | `static void theCrewsAbroadLast(Path root)` |  |
| 1648 | 33 | `static void theFailingPayer(Path root)` |  |
| 1683 | 21 | `static void playOn(String who, Life live, Life back, double earnedBefore, double drawnBefore)` | The loaded city's site against the live one's, month by month to the end: what it drew, earned and holds, to the bit. |
| 1705 | 34 | `static void theLoads(Path root)` |  |
| 1740 | 40 | `static void theEarlyPremium(Path root)` |  |
| 1781 | 36 | `static void theUnequalPayers(Path root)` |  |

