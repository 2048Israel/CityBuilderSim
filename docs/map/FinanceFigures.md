# FinanceFigures.java - 271 lines · 25 methods · 2 constants · interface

`ham/citybuildersim/ui/FinanceFigures.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The figures at the head of each of Finances' pages (batch UX11): four or five a page, each a getter of the model's,
> worked out without drawing them, so the panel's row and the wide sheet's strip are one list and a check can ask that
> each is its getter and the row of the page it stands over.
> 
> <p>WHY. The same five tiles headed all fourteen pages, and the book's own six stood in a second strip under them:
> twelve figures before anything of the page. Debt service's headline was the dearer of two measures, so it was one
> thing in one city and another in the next (27.4% of the year's take, 0.7% of a month's). The city's borrowing rate
> was "THE RATE" under a console that says RATE for the policy rate: 2.37% and 2.36% under one name.
> 
> <p>THE NAMES. YOUR RATE is what the city borrows at; the POLICY RATE is the central bank's, and "the dial" is that
> rate and nothing else on these pages.

**Uses:** [Palette](Palette.md) (20), [Money](Money.md) (16), [Game](Game.md) (12), [FinancesScreen](FinancesScreen.md) (9), [FundView](FundView.md) (6), [FundScreen](FundScreen.md) (6), [FinanceSheets](FinanceSheets.md) (5), [CityCalendar](CityCalendar.md) (4), [DebtManager](DebtManager.md) (3), [NationalAccounts](NationalAccounts.md) (3), [CityNeeds](CityNeeds.md) (3), [Debt](Debt.md) (2), [BookDesk](BookDesk.md) (2), [BondMarket](BondMarket.md) (2), [BuildScreen](BuildScreen.md) (1), [InflationLinkedBond](InflationLinkedBond.md) (1), [FloatingRateNote](FloatingRateNote.md) (1), [CentralBank](CentralBank.md) (1), [CorporateBond](CorporateBond.md) (1)

**Used by (5):** [BottomConsole](BottomConsole.md), [ConsoleBench](ConsoleBench.md), [FinancesBench](FinancesBench.md), [FinancesPanel](FinancesPanel.md), [FinancesScreen](FinancesScreen.md)

## Sections

| line | section |
|---:|---|
| 68 | · the position |
| 100 | · the hub |
| 121 | · debt service |
| 143 | · the book |
| 157 | · a line |
| 178 | · money |
| 194 | · the bond market |
| 223 | · the city's fund |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 63 | `FinanceFigures.YOUR_RATE` | `"YOUR RATE"` | The label of the rate the city borrows at, on every page that says it. |
| 66 | `FinanceFigures.POLICY_RATE` | `"POLICY RATE"` | The label of the central bank's rate, on every page that says it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 23 | 249 | **type** `final class FinanceFigures` | The figures at the head of each of Finances' pages (batch UX11): four or five a page, each a getter of the model's, worked out without drawing them, so the panel's row and the wide sheet's strip are one list and a che... |
| 25 | 1 | `private FinanceFigures()` |  |
| 32 | 23 | **type** `record Fig(String id, String label, double raw, String value, String note, String tone, String tip, String ...` | One figure: what it is asked by, its label, the model's figure behind it, its words, its note, its colour, what hovering says, the page a click opens (area null: none), and its note in full where a fifth of the panel ... |
| 33 | 3 | `Fig(String id, String label, double raw, String value, String note, String tone, String tip, String area, String page)` _(in FinanceFigures.Fig)_ |  |
| 37 | 3 | `static Fig of(String id, String label, double raw, String value, String note)` _(in FinanceFigures.Fig)_ |  |
| 41 | 1 | `Fig in(String tone)` _(in FinanceFigures.Fig)_ |  |
| 43 | 1 | `Fig to(String tip, String area, String page)` _(in FinanceFigures.Fig)_ |  |
| 45 | 1 | `Fig tip(String tip)` _(in FinanceFigures.Fig)_ |  |
| 47 | 1 | `Fig inFull(String whole)` _(in FinanceFigures.Fig)_ |  |
| 50 | 1 | `String wideNote()` _(in FinanceFigures.Fig)_ | The note where there is room for it: the wide strip's. |
| 53 | 1 | `String panelTip()` _(in FinanceFigures.Fig)_ | What hovering says in the panel: the tip, or the whole note of one shortened there; null for neither. |
| 56 | 1 | `private static Fig money(String id, String label, double raw, String note)` |  |
| 58 | 1 | `private static Fig share(String id, String label, double raw, String note)` |  |
| 60 | 1 | `private static Fig rate(String id, String label, double raw, String note)` |  |

### the position (lines 68-99)

| line | len | member | says |
|---:|---:|---|---|
| 74 | 13 | `static List<Fig> position(Game g)` | THE POSITION's, one page since UX22 (mockup 3): the cash, what is owed at face with what the books carry it at, the net of the cash and the carried paper, and the debt against a year of output. |
| 89 | 5 | `static Fig yourRate(Game g)` | What the city borrows at: one figure, wherever it stands. |
| 96 | 3 | `static Fig policyRate(Game g)` | What the central bank's dial stands at: one figure, wherever it stands. |

### the hub (lines 100-120)

| line | len | member | says |
|---:|---:|---|---|
| 103 | 17 | `static List<Fig> hub(Game g, Debt soonest, String treasuryTone, String owedTone)` | THE HUB's five, each with the note that fits a fifth of the panel; the wide strip's are these with the whole note (FinancesScreen.kpis()). |

### debt service (lines 121-142)

| line | len | member | says |
|---:|---:|---|---|
| 127 | 15 | `static List<Fig> service(Game g)` | DEBT SERVICE's, the first the same measure in every city: what falls due in the next twelve months, coupons and principal, as a share of twelve months of the take. |

### the book (lines 143-156)

| line | len | member | says |
|---:|---:|---|---|
| 146 | 10 | `static List<Fig> book(Game g, BookDesk desk)` | THE BOOK's five (mockup 3): the desk's own, so each is the total of its column. |

### a line (lines 157-177)

| line | len | member | says |
|---:|---:|---|---|
| 165 | 12 | `static List<Fig> line(Game g, BookDesk.Line l)` | A LINE's, on its page and on Close it now: what is owed on it, what the books carry it at, what it is worth today, its coupon a month ("discount" for a line with none, a bill's) and its yield today: the real one for a... |

### money (lines 178-193)

| line | len | member | says |
|---:|---:|---|---|
| 181 | 12 | `static List<Fig> moneyPage(Game g)` | MONEY's: what the public holds, what the central bank has made, its equity, and what it has advanced the treasury. |

### the bond market (lines 194-222)

| line | len | member | says |
|---:|---:|---|---|
| 197 | 11 | `static List<Fig> bonds(Game g)` | The businesses' bonds: the face outstanding, its share of all they owe, the coupons by face, and how many businesses have one. |
| 210 | 12 | `static List<Fig> bond(Game g, CorporateBond b)` | One bond's book: what is owed on it, its coupon, what it is worth at the curve and its issuer's risk with the yield there, and its last trade. |

### the city's fund (lines 223-271)

| line | len | member | says |
|---:|---:|---|---|
| 226 | 17 | `static List<Fig> fund(Game g)` | The fund's: what it is worth, what it has made since it began, its cash, what came in last month and what it paid the treasury. |
| 245 | 20 | `static List<Fig> security(Game g, String key)` | A security's page: its price, what the fund holds of it at its mark, and what it has made on it. |
| 267 | 4 | `static Fig find(List<Fig> figs, String id)` | The figure of a list asked by its id; null for none. |

