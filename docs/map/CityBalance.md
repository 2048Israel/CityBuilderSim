# CityBalance.java - 89 lines · 10 methods · 0 constants · model

`ham/citybuildersim/CityBalance.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The city's own balance sheet, as Finances' hub draws it (UX22, docs/queue/UX22.md 1; mockups 9 and 10): what it
> owns - its treasury and its fund - against what it owes, the debt book as carried, by line or by holder.
> 
> WHY: the hub was the debt's dashboard and said what the city owes but never against what it holds, so a town
> owing 152% of its GDP with $435k in hand and a city owning $6.04T against $60.3B owed read alike. These are sums
> of figures the model already keeps (Game.getCash(), Game.fundValue(), BookDesk's lines) and the hub's only new
> arithmetic; the screen draws them and adds nothing.
> 
> Pure, beside BookDesk: of() reads the figures handed in and changes nothing.

**Uses:** [BookDesk](BookDesk.md) (4)

**Used by (3):** [FinancesPanelCheck](FinancesPanelCheck.md), [FinancesScreen](FinancesScreen.md), [Game](Game.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 24 | `CityBalance.Holder.HOUSEHOLDS` |  |
| 24 | `CityBalance.Holder.BANK` |  |
| 24 | `CityBalance.Holder.CENTRAL_BANK` |  |
| 24 | `CityBalance.Holder.FIRMS` |  |
| 25 | `CityBalance.Holder.WORLD` |  |
| 25 | `CityBalance.Holder.UNSETTLED` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 27 | `public final String label` |  |
| 35 | `private final double treasury, fundWorth, owes` |  |
| 36 | `private final List<Line> byLine` |  |
| 37 | `private final List<Held> byHolder` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 73 | **type** `public final class CityBalance` | The city's own balance sheet, as Finances' hub draws it (UX22, docs/queue/UX22.md 1; mockups 9 and 10): what it owns - its treasury and its fund - against what it owes, the debt book as carried, by line or by holder. |
| 20 | 1 | **type** `public record Line(BookDesk.Line line, double carried)` | One block of what it owes, by line: a piece of the book at what the books carry it. |
| 23 | 8 | **type** `public enum Holder` | Who holds what the city owes; UNSETTLED is a new issue's face its buyers have not paid for yet, held by nobody until it settles. |
| 29 | 1 | `Holder(String label)` _(in CityBalance.Holder)_ |  |
| 33 | 1 | **type** `public record Held(Holder holder, double carried)` | One block of what it owes, by holder: the carried value of the lines, each split by its holders' shares of its face. |
| 39 | 24 | `private CityBalance(double treasury, double fundWorth, BookDesk desk)` |  |
| 65 | 3 | `public static CityBalance of(double treasury, double fundWorth, BookDesk desk)` | The balance on these figures: the treasury's cash (Game.getCash()), the fund's worth (Game.fundValue()) and the debt desk (Game.bookDesk()). |
| 70 | 1 | `public double treasury()` | The treasury's cash: Game.getCash(). |
| 73 | 1 | `public double fundWorth()` | The fund's worth, all it holds and its cash: Game.fundValue(). |
| 76 | 1 | `public double owns()` | What the city owns: the treasury and the fund. |
| 79 | 1 | `public double owes()` | What it owes: the debt book as carried, BookDesk.carried() (DebtManager.getCarryingValue()). |
| 82 | 1 | `public double net()` | What it owns less what it owes: below nothing, the hole the hub draws in red. |
| 85 | 1 | `public List<Line> byLine()` | What it owes, a block a line, by when each falls due (BookDesk's order); the blocks add to owes(). |
| 88 | 1 | `public List<Held> byHolder()` | ...and by who holds it, every holder, UNSETTLED last; the blocks add to owes(). |

