# ER1Check.java - 458 lines · 16 methods · 2 constants · harnesses

`ham/citybuildersim/ER1Check.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The growth hold when a full city's treasury cannot buy a whole land offer, and its repair: the offer funded on the
> land office's bond while a sector waits on ground (FB11).
> 
> WHY: ER1's Rotterdam replay has willing private investors, no free plots,
> and a builder with no orders: the player kept ground ahead out of a tenth of
> its cash and bought no whole offer for hundreds of months. FB11 (ER1-F)
> funds that ground on the funding page's bond while a sector waits on it and
> the player's own test for borrowing carries it (LongPlaytest, GROUND FUNDED
> WHEN A SECTOR WAITS ON IT). This fixture consumes the free ground and
> removes the city's purchasing cash, then proves, on the actual private build
> path each month: with nothing waiting on ground the share alone decides; a
> city its own test will not lend to still holds its jobs every month; a city
> it will lend to buys the whole offer on the bond, its cash paying no more
> than the share, the sellers paid, the month's money audit closed, and the
> held order released; land paid from the vault is not the bond's; an
> overdrawn treasury's bond covers the overdraft with the offer and buys it
> (REV-FB11: a bond the size of the offer alone went to the overdraft and
> bought nothing, look after look); and restoring the cash still buys
> through the share. And, of the test itself (ARL1: it counted the interest alone, at the rate quoted for the next bond):
> a year of service is each piece's own average year of coupons and principal, read against its own schedule; the book's
> coupons do not move with the market's rate; the last bond lent and the first refused stand either side of a quarter of
> the revenue; the interest rule still lends the bond refused, and the refusal is counted; and a city with no revenue is
> lent nothing. The long replays'
> measurements belong in docs/queue/ER1-notes.md, docs/queue/FB11-notes.md and docs/queue/ARL1-notes.md.

**Uses:** [LongPlaytest](LongPlaytest.md) (94), [Game](Game.md) (32), [Debt](Debt.md) (10), [LandParcel](LandParcel.md) (7), [LandManager](LandManager.md) (6), [LandMarket](LandMarket.md) (5), [GameFiles](GameFiles.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (4), [DebtManager](DebtManager.md) (4), [BuildingManager](BuildingManager.md) (3), [JobType](JobType.md) (3), [Investor](Investor.md) (3), [BusinessInvestment](BusinessInvestment.md) (3), [BuildAdvice](BuildAdvice.md) (2), [ForeignAccounts](ForeignAccounts.md) (2), [FloatingRateNote](FloatingRateNote.md) (2), [MoneyAudit](MoneyAudit.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `ER1Check.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` | Suppresses the game's month narration while the fixture runs. |
| 102 | `ER1Check.HOMES_PLAYOUT_MONTHS` | `36` | The most months the homes the landlord left on site are played out for before the hold is tried: three years, over any home's build time. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 33 | `static int fails` |  |
| 34 | `static PrintStream out` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 32 | 427 | **type** `public class ER1Check` | The growth hold when a full city's treasury cannot buy a whole land offer, and its repair: the offer funded on the land office's bond while a sector waits on ground (FB11). |
| 38 | 4 | `static void check(String label, boolean ok)` |  |
| 43 | 5 | `static void quietly(Runnable action)` |  |
| 49 | 4 | `static long posts(BuildingManager buildings)` |  |
| 55 | 10 | `static Game fullCity(String label)` | A scratch city with its free ground consumed and no cash in its treasury, one month played. |
| 67 | 4 | `static void fundShop(Game g, BuildingsTemplate shop)` | The shop's private buyer given twice its whole quote, ground included. |
| 73 | 4 | `static boolean canPayWhole(Game g, Investor buyer, BuildingsTemplate shop)` | Whether the shop's private buyer holds its whole quote, ground included: what fundShop() gives it twice. |
| 79 | 3 | `static double gap(Game g, LandParcel offer)` | The part of the best offer for room a look's cash share cannot pay: its local price less a tenth of the cash. |
| 84 | 4 | `static boolean auditClosed(Game g)` | Whether the last month's money audit closed, by the ensemble's rule (tools/ensemble, auditResidual()): no residual past a cent and a part in ten million, no drift past a cent. |
| 89 | 11 | `public static void main(String[] args) throws Exception` |  |
| 105 | 131 | `static void held()` | The holds: nothing waiting on ground, then a city past its own test for borrowing; then the cash restored. |
| 238 | 68 | `static void funded()` | The repair: the same full city, its own test willing to lend, buys the demanded ground on the funding page's bond. |
| 308 | 42 | `static void overdrawn()` | An overdrawn treasury (REV-FB11): the funded look's bond covers the overdraft with the offer, as buyWhole()'s Game.landCashGap() counts it, and buys the offer. |
| 352 | 5 | `static Debt sold(Game g, java.util.Set<Debt> before)` | A new piece of the city's paper, or the line a sale reopened: what the last sale left whose year of service is asked. |
| 359 | 5 | `static double averageYear(Debt d)` | The average year of a piece's own schedule: everything it still pays over the years it was sold for, none less than one. |
| 366 | 84 | `static void servicing()` | The test player's own test for borrowing (ARL1): principal and interest at the book's own coupons, from both sides of the quarter. |
| 452 | 6 | `static double firstYear(Debt d)` | The first twelve payments of a piece, coupons and principal: a serial bond's average year, its slice and a year of its coupon. |

