# BondPremiumCheck.java - 1,386 lines · 53 methods · 16 constants · harnesses

`ham/citybuildersim/BondPremiumCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The bank's purchased bond premiums carried (BPM1): what the bank pays over face for the city's paper is its cost, carried and
> amortised over the paper's life by the interest method, and not a loss to its equity the month it buys.
> 
> WHY: until BPM1 the bank's book carried the city's paper at its face at most. Its own discount on a line was floored at nothing
> (Debt.settled()), so a reopening it bought at a premium past its own discount was re-struck as a loss to retained earnings the
> month of the settle (Game.restrikeBankDiscount()), and the desk booked a premium it paid the households, the businesses or the
> world as a loss on paper the day it bought (Bank.takePaperOntoTheBook()). Under ASH2's smoothed rate rule that floor doubled the
> default city's bank failures, all of them on a falling rate (docs/queue/ASH2-notes.md: AUTO2 seed 4's desk carried -80.6M), where
> a real bank books no loss for buying a bond at its market price: a premium is a yield adjustment amortised over the life by the
> interest method, to the first call on a callable bond (the OCC's Bank Accounting Advisory Series, 1A questions 16 and 17;
> docs/queue/BPM1-notes.md section 2).
> 
> WHAT THIS HAS TO PROVE
> 
>  1. The auction's path: a line reopened at a premium past the bank's own discount on it and settled. The bank's cash, face, the
>     line's coupon, the sale's yield and the bank's carrying amount either side of the settle: it carries what it took at what it
>     paid, its own discount below nothing by the premium past it.
>  2. No purchase-premium capital loss: that settle re-strikes nothing, and the month is bit for bit the twin's that books no
>     re-strike (the switch main's floor booked its loss through).
>  3. The later effective yield, lot by lot (a living town's leavers sell the desk a lot of the line every month): what the bank held
>     a month before yields last month's rate at last month's carrying and step, the whole carries that plus the lot at its cost, the
>     yield is under the coupon, and each month's step is the interest method's.
>  4. Maturity: a two-year line bought at a premium wears it off to nothing at its maturity, and the month it is paid books no loss.
>  5. The call: a callable line's premium (made at the desk: a callable never reopens over its face, the call caps its price) is
>     carried to its first call (faster than to its maturity), gone when the call opens, so a call at 100 books no loss; callable now,
>     the whole of it is the month's expense through income, not a re-strike; a steep premium two months from the call, its yield
>     under the treasury's floor, still priced by the interest method's yield, and the month before the call the remainder whole
>     (REV-BPM1's second finding).
>  6. Disposal: a buyback and a sale to the central bank book their gain or loss against what the bank carries, the premium in it, on
>     their own lines (the buyback's, the gains on paper): the losses that are real, named apart from any re-strike; with a premium
>     on one line and a discount on another, the discount line's own leaves whole, not the book's net (REV-BPM1's first finding).
>  7. The desk's path: the households, the businesses and the world selling their paper to the bank over its face, and the central
>     bank selling its own back: each at its cost, nothing booked the day it buys, the premium carried.
>  8. The equity bridge and the money audit to the cent, over the premium's settle and every month this harness plays.
>  9. Through a save: the signed discount crosses the save to the bit, and the reloaded city's month is the live one's.
> 10. The held pair: the bank's unearned discount as it carries it against the book's sum of its own on every line, after each of the
>     writers BPM1 adds or changes, with nothing re-struck between them (BD1's re-strike would hide a writer that forgot the bank).
> 11. The played finding: the ensemble's ZERO_HOT seed 1 (seed 4 was CBK3's solvency replay, m176's re-strike of -1,730.02), played past m176 on
>     the ensemble's own founding, every month's audit, equity bridge and re-strike held; its m176 and m200 printed as the ensemble's
>     columns, so the replay is matched to the runner's CSV and the box's.
> 12. The Bank tab's balance sheet (REV-BPM1's P2): a net premium where the sheet has it, on the discount line against what the bank
>     owes, read on the tab's own BankScreen.sheetSegments(): the owns bar's net is the sheet's assets, the owes bar drawn whole with
>     the premium the tick at its net, the sheet's liabilities and equity; the words say the sheet's totals, and a year ago the same.
> 
> Every section causes its condition on a fixture of its own, in GameFiles.scratch (never a player's slots); `BondPremiumCheck 7`
> runs section 7 alone.

**Uses:** [HoldersCheck](HoldersCheck.md) (50), [Game](Game.md) (49), [Debt](Debt.md) (31), [Bank](Bank.md) (30), [LongPlaytest](LongPlaytest.md) (29), [Pieces](Pieces.md) (14), [LongTermBond](LongTermBond.md) (12), [DebtManager](DebtManager.md) (10), [MoneyAudit](MoneyAudit.md) (9), [PriceLevel](PriceLevel.md) (8), [HouseholdBalance](HouseholdBalance.md) (7), [BuildingManager](BuildingManager.md) (3), [OutwardInvestment](OutwardInvestment.md) (3), [GameFiles](GameFiles.md) (3), [UserInterface](UserInterface.md) (3), [DebtQuote](DebtQuote.md) (2), [Auction](Auction.md) (2), [Buyback](Buyback.md) (2), [ShortSellingCheck](ShortSellingCheck.md) (2), [Sectors](Sectors.md) (2), [Founding](Founding.md) (2), [CentralBank](CentralBank.md) (2), [TreasuryFund](TreasuryFund.md) (2), [MediumTermBond](MediumTermBond.md) (1), [CapitalFlows](CapitalFlows.md) (1), [CallCheck](CallCheck.md) (1), [LandParcel](LandParcel.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1)

**Used by (1):** [CentralBankCostCheck](CentralBankCostCheck.md)

## Sections

| line | section |
|---:|---|
| 283 | 1. THE AUCTION'S PATH |
| 318 | 2. NO PURCHASE-PREMIUM CAPITAL LOSS |
| 343 | 3. THE LATER EFFECTIVE YIELD |
| 473 | 4. MATURITY |
| 525 | 5. THE CALL |
| 738 | 6. DISPOSAL |
| 861 | 7. THE DESK'S PATH |
| 1021 | 8. THE EQUITY BRIDGE AND THE MONEY AUDIT, TO THE CENT |
| 1059 | 9. THROUGH A SAVE |
| 1102 | 10. THE HELD PAIR |
| 1138 | 12. THE BANK TAB'S BALANCE SHEET |
| 1234 | 11. THE PLAYED FINDING: THE ENSEMBLE'S ZERO_HOT SEED 1 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 116 | `BondPremiumCheck.BANK` | `Debt.Holder.BANK` |  |
| 348 | `BondPremiumCheck.YIELD_MONTHS` | `12` | Months watched after the settle in section 3. |
| 351 | `BondPremiumCheck.YIELD_LEVEL` | `1e-10` | How far, as a rate, a re-solved yield may stand from the one it should equal: the solver's own reach (Debt.effectiveRateOf()). |
| 530 | `BondPremiumCheck.CALL_IN` | `6` | How many months ahead section 5 moves a callable line's first call (LongTermBond.moveFirstCallForTest()). |
| 536 | `BondPremiumCheck.CALL_DESK_RATIO` | `1.07` | The households' book a fixture stands over its face before they sell a tenth of it to the desk (section 5), as section 7's businesses' (theFirmsDesk()): the desk pays the one ratio for every line it takes, a callable'... |
| 539 | `BondPremiumCheck.CALL_SALE_SHARE` | `.1, CALL_HOUSEHOLDS_TAKE = 1.5` | The share of the households' purse section 5's callable sale asks for, and how many times the whole sale their appetite is set to take. |
| 651 | `BondPremiumCheck.CALL_DESK_RATIO_STEEP` | `1.25` | The desk's ratio section 5's steep fixture pays the households: a premium the bank carries two months from the first call at a yield under the treasury's floor (EFFECTIVE_RATE_FLOOR, -50% a year: about 110 a hundred o... |
| 654 | `BondPremiumCheck.CALL_IN_STEEP` | `2` | How many months ahead the steep fixture moves the first call. |
| 657 | `BondPremiumCheck.REVIEW_FACE` | `100, REVIEW_COUPON =.04, REVIEW_CARRIED = 107` | The review's own case (REV-BPM1, 2026-11-29): a hundred of face on a 4% coupon carried at 107, called at 100 next month. |
| 743 | `BondPremiumCheck.MIXED_YEARS` | `10` | The ten-year section 6's mixed book sells with the rates up, beside the twenty-year carried over its face. |
| 746 | `BondPremiumCheck.MIXED_DISCOUNT_OVER` | `2` | How many times the premium on the twenty-year the bank's discount on the ten-year is made: over it, so the book's net is over nothing. |
| 1143 | `BondPremiumCheck.SHEET_YEAR` | `13` | How many months section 12 plays past the premium's settle, so the sheet a year ago carries the premium too. |
| 1243 | `BondPremiumCheck.REPLAY_SEED` | `1, REPLAY_CROSSING = 176` | The seed played, and the month CBK3's replay crossed (docs/queue/BPM1.md: seed 4, m176, a re-strike of -1,730.02 on equity of 1,684.62). |
| 1245 | `BondPremiumCheck.REPLAY_END` | `REPLAY_CROSSING + 24` | Played to here: past the crossing by two years. |
| 1247 | `BondPremiumCheck.TARGET` | `.02` | The ensemble's ZERO_HOT (the runner in tools/ensemble/): the autopilot at TARGET, held at 0% from HOT_START for HOT_ZERO_MONTHS. |
| 1248 | `BondPremiumCheck.HOT_START` | `42, HOT_ZERO_MONTHS = 240` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 60 | `static int fails` |  |
| 61 | `static PrintStream out` |  |
| 62 | `static PrintStream quiet` |  |
| 119 | `static int monthsPlayed, auditBroken, bridgeBroken, restruckMonths` | The months this harness played, and how many of them broke the audit, the bank's equity bridge or re-struck anything (section 8). |
| 163 | `static double restruckRounding` | The largest re-strike any month booked, rounding included: reported, so the rounding the count leaves out is seen. |
| 1250 | `static boolean stuck` |  |
| 1251 | `static int premiumMonths` |  |
| 1252 | `static double mostCarried` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 58 | 1329 | **type** `public class BondPremiumCheck` | The bank's purchased bond premiums carried (BPM1): what the bank pays over face for the city's paper is its cost, carried and amortised over the paper's life by the interest method, and not a loss to its equity the mo... |
| 64 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 69 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 75 | 4 | `static boolean fixture(String label, boolean ok)` | A fixture's assertion that says whether it held, so a section stops where what follows would read nonsense (counted). |
| 80 | 5 | `static void close(String label, double actual, double expected, double tol)` |  |
| 87 | 5 | `static void bookedNothing(String label, double booked, double money, int lines)` | A purchase that books its price and its cost over this many lines: nothing, to an ulp of the money a line and two for the differences it is struck by. |
| 94 | 5 | `static int termPaper(Game city)` | The city's term paper, in pieces: the lines a desk's purchase can run over. |
| 101 | 3 | `static void closeRel(String label, double actual, double expected, double rel)` | Two of the model's figures agree to this much of the larger of them (or of one, for figures near nothing). |
| 105 | 4 | `static void quietly(Runnable r)` |  |
| 110 | 5 | `static boolean wanted(String[] args, int section)` |  |
| 126 | 4 | `static MoneyAudit.Result play(Game g)` | A month played and held to the three things a carried premium must not break: the money audit within its tolerance (a cent at the least, MoneyAudit.tolerance()), the bank's equity movement with nothing unexplained, an... |
| 131 | 25 | `static MoneyAudit.Result held(Game g)` |  |
| 158 | 3 | `static double restrikeRounding(Game g)` | How much of a re-strike is the rounding of the bank's book of the city's paper, a sum over every piece. |
| 169 | 4 | `static double deskPaid(Game g)` | What the desks paid this month so far, every holder's: the lots they took move the bank's book and its unearned discount alike by the face, so what the bank carries by what it paid (section 7). |
| 175 | 7 | **type** `record Position(double face, double own, double carrying, double yield, double share)` | The bank's position on one line: its face paid for, its own discount, what it carries the line at, and the yield that carries it. |
| 176 | 5 | `static Position of(Debt line)` _(in BondPremiumCheck.Position)_ |  |
| 183 | 5 | `static double[] slice(double[] flows, double share)` |  |
| 190 | 3 | `static double interestStep(Debt line, Position p)` | The interest method's month on the bank's position, struck independently of Debt.bankStep(): what it carries at its yield, less its coupon. |
| 195 | 3 | `static double coupon(Debt line)` | The coupon a line was sold at, a year. |
| 200 | 3 | `static double heldGap(Game g)` | The bank's unearned discount as it carries it, against the book's figure (DebtManager.bankUnearnedDiscount()): BK1's tolerance. |
| 204 | 3 | `static double heldTolerance(Game g)` |  |
| 209 | 4 | **type** `record Settled(Game city, Debt line, HoldersCheck.Premium sale, HoldersCheck.Edge in, HoldersCheck.Edge out...` | A line reopened at a premium and settled, the bank taking part of it: the fixture of sections 1 to 6, 8, 9 and 10, and its edges. |
| 211 | 1 | `double premium()` _(in BondPremiumCheck.Settled)_ |  |
| 219 | 14 | `static Settled premiumSettled(String label, boolean restrikeOff, int years, boolean callable) throws Exception` | HoldersCheck's reopening fixture (13a's town: a line sold with the rates PREMIUM_RISE up, a thousandth of the households' purse so the bank's own discount on it is small), the line reopened with the rates taken back d... |
| 235 | 8 | `static boolean premiumFixture(String what, Settled s)` | The fixture assertions every premium settle stands on: the same line reopened over its face, the bank taking part of it past its own discount. |
| 244 | 38 | `public static void main(String[] args) throws Exception` |  |

### 1. THE AUCTION'S PATH (lines 283-317)

| line | len | member | says |
|---:|---:|---|---|
| 287 | 30 | `static void theAuction() throws Exception` |  |

### 2. NO PURCHASE-PREMIUM CAPITAL LOSS (lines 318-342)

| line | len | member | says |
|---:|---:|---|---|
| 322 | 20 | `static void noCapitalLoss() throws Exception` |  |

### 3. THE LATER EFFECTIVE YIELD (lines 343-472)

| line | len | member | says |
|---:|---:|---|---|
| 353 | 119 | `static void theLaterYield() throws Exception` |  |

### 4. MATURITY (lines 473-524)

| line | len | member | says |
|---:|---:|---|---|
| 477 | 47 | `static void toMaturity() throws Exception` |  |

### 5. THE CALL (lines 525-737)

| line | len | member | says |
|---:|---:|---|---|
| 550 | 3 | `static LongTermBond callablePremium(Game[] cityOut, String label) throws Exception` | Section 5's fixture. |
| 555 | 24 | `static LongTermBond callablePremium(Game[] cityOut, String label, double deskRatio) throws Exception` | ...the desk paying this ratio for the households' book. |
| 580 | 65 | `static void toTheCall() throws Exception` |  |
| 660 | 5 | `static double presentValue(double[] flows, double rate)` | These monthly flows' present value at this annual rate, compounded monthly, the first a month out: Debt's convention, struck here. |
| 671 | 66 | `static void nearTheCall(Game[] made) throws Exception` | REV-BPM1's second finding: the yield solver's bounds were the treasury's, [-50%, 500%] a year, and a premium a month or two from the first call can need a yield under the floor; the floor's step left part of the premi... |

### 6. DISPOSAL (lines 738-860)

| line | len | member | says |
|---:|---:|---|---|
| 755 | 52 | `static void theMixedBook() throws Exception` | REV-BPM1's first finding: with a premium on one line and a discount on another, the book's unearned discount is their net, and the disposal of the discount line took off no more than that net (Bank.unearnedLeaving(), ... |
| 808 | 52 | `static void theDisposal() throws Exception` |  |

### 7. THE DESK'S PATH (lines 861-1020)

| line | len | member | says |
|---:|---:|---|---|
| 865 | 8 | `static void theDesk() throws Exception` |  |
| 875 | 10 | `static Game overFace(String label) throws Exception` | A city whose paper stands over its face: 13a's town, its line sold with the rates up, the rates then taken down and a month played. |
| 886 | 24 | `static void theHouseholdsDesk() throws Exception` |  |
| 912 | 33 | `static void theFirmsDesk()` | HoldersCheck's loose desk (its theFirmDeskSplit()): two pieces held by every holder, the businesses' bought back over face by the real desk. |
| 946 | 37 | `static void theWorldsDesk() throws Exception` |  |
| 984 | 36 | `static void theCentralBanksSale() throws Exception` |  |

### 8. THE EQUITY BRIDGE AND THE MONEY AUDIT, TO THE CENT (lines 1021-1058)

| line | len | member | says |
|---:|---:|---|---|
| 1025 | 22 | `static void theBridge() throws Exception` |  |
| 1049 | 9 | `static void everyMonth()` | ...and every month every section played (section 8's second half, after section 11). |

### 9. THROUGH A SAVE (lines 1059-1101)

| line | len | member | says |
|---:|---:|---|---|
| 1063 | 38 | `static void throughASave() throws Exception` |  |

### 10. THE HELD PAIR (lines 1102-1137)

| line | len | member | says |
|---:|---:|---|---|
| 1106 | 25 | `static void theHeldPair() throws Exception` |  |
| 1132 | 5 | `static void pair(String when, Game g)` |  |

### 12. THE BANK TAB'S BALANCE SHEET (lines 1138-1233)

| line | len | member | says |
|---:|---:|---|---|
| 1150 | 34 | **type** `record SheetBars(double owns, double owes, List<Pieces.Tick> ownsTicks, List<Pieces.Tick> owesTicks, String...` | The Bank tab's two bars as its own BankScreen.sheetSegments() works them out for a city, undrawn: a window bound to the city and never shown (UserInterface(Game), as BuildMenuCheck binds one), the screen's members rea... |
| 1153 | 18 | `static SheetBars of(Game g) throws Exception` _(in BondPremiumCheck.SheetBars)_ |  |
| 1172 | 5 | `static Object part(Object record, String name) throws Exception` _(in BondPremiumCheck.SheetBars)_ |  |
| 1179 | 4 | `static Pieces.Tick named(List<Pieces.Tick> ticks, String start)` _(in BondPremiumCheck.SheetBars)_ | The first tick whose name starts so (null: the year ago's, which has none), or null. |
| 1190 | 43 | `static void theSheetOnTheTab() throws Exception` | REV-BPM1's P2 (its second look, 2026-11-29): the premium drawn on the owns bar alone left both bars the premium past the totals their words and the key say. |

### 11. THE PLAYED FINDING: THE ENSEMBLE'S ZERO_HOT SEED 1 (lines 1234-1386)

| line | len | member | says |
|---:|---:|---|---|
| 1254 | 30 | `static void thePlayedFinding() throws Exception` |  |
| 1286 | 10 | `static void zeroHot(Game g)` | Ensemble.applyPolicy()'s ZERO_HOT: the Policy screen's own setters, for the month about to run. |
| 1297 | 19 | `static void run(Game g, int months)` |  |
| 1318 | 68 | `static void foundAndPlay(Game g)` | Ensemble.foundAndPlay(), line for line, with run() above in place of the driver's: keep it in step with the driver when that changes. |

