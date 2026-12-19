# GovernmentView.java - 269 lines · 34 methods · 12 constants · model

`ham/citybuildersim/GovernmentView.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> What the government owns net of its paper, in years of its revenue, and
> the existing levers that can give an excess back (GV1, spec-wealth 3.2).
> 
> WHY. A surplus is a flow; it never says how large a stock has accumulated.
> The treasury, both fund books and the vault belong in that stock, valued
> in the city's money. This read changes no policy and reprices no market.

**Uses:** [Debt](Debt.md) (9), [Game](Game.md) (8), [TaxPolicy](TaxPolicy.md) (3), [PolicyPreview](PolicyPreview.md) (3), [HistorySave](HistorySave.md) (1), [NationalAccounts](NationalAccounts.md) (1), [BudgetLines](BudgetLines.md) (1), [EconomyManager](EconomyManager.md) (1), [Buyback](Buyback.md) (1)

**Used by (12):** [Alerts](Alerts.md), [AlertsCheck](AlertsCheck.md), [FirstHourCheck](FirstHourCheck.md), [FundCheck](FundCheck.md), [GovernmentPlayer](GovernmentPlayer.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [GovernmentScreen](GovernmentScreen.md), [GovernmentViewCheck](GovernmentViewCheck.md), [Inbox](Inbox.md), [InboxCheck](InboxCheck.md), [KeptCheck](KeptCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 42 | `GovernmentView.Band.BROKE` |  |
| 42 | `GovernmentView.Band.THIN` |  |
| 42 | `GovernmentView.Band.SOUND` |  |
| 42 | `GovernmentView.Band.RICH` |  |
| 42 | `GovernmentView.Band.HOARDING` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 19 | `GovernmentView.REVENUE_MONTHS` | `12` | A year of actual revenue is required; an unfinished year is not forecast as a full one. |
| 21 | `GovernmentView.THIN_MIN` | `.1` | Under a tenth of revenue is broke (spec-wealth's estimated treasury-buffer bands). |
| 23 | `GovernmentView.SOUND_MIN` | `.5` | Half a year's revenue is the sound band's bottom (spec-wealth 3.2, estimated). |
| 25 | `GovernmentView.RICH_MIN` | `2` | Two years is its top, beyond which the test player gives money back (spec-wealth 3.2). |
| 27 | `GovernmentView.HOARDING_MIN` | `5` | Over five years is hoarding (spec-wealth 3.2, estimated). |
| 29 | `GovernmentView.BAND_MARGIN` | `.1` | How far past a band's bound, as a share of that bound, the wealth must go before the band notice leaves the band: a tenth (GV1-R, estimated), so wealth that sits on a bound posts one notice, not one a month. |
| 31 | `GovernmentView.TAX_CUT_STEP` | `.01` | An illustrative tax cut on the advice card: one percentage point, not a policy change. |
| 33 | `GovernmentView.TRANSFER_RAISE_STEP` | `.05` | An illustrative transfer rise: the five-point step the brief gives its test player. |
| 36 | `GovernmentView.THIN_WORDS` | `"running low"` | What the THIN band is called wherever it is shown (TOUR1: it said "thin"); the band's saved name, which keys its notice, is unchanged. |
| 39 | `GovernmentView.HOARDING_WORDS` | `"idle cash"` | What the HOARDING band is called wherever it is shown (TOUR1: it said "hoarding"); the band's saved name, which keys its notice, is unchanged. |
| 231 | `GovernmentView.QUOTED` | `Collections.synchronizedMap(new WeakHashMap<>())` | The last buyback quote of each city and what it was struck on, so a redraw of the Government overview with nothing changed quotes nothing (GV1-R). |
| 232 | `GovernmentView.QUOTING_PASSES` | `new AtomicInteger()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 43 | `private final String label` |  |
| 48 | `private final Game game` |  |
| 49 | `private final double treasury, fundCash, fundHoldings, vault, paper, debt, annualRevenue, netWealth, wealth...` |  |
| 50 | `private Advice advice` |  |
| 152 | `Debt paper` |  |
| 153 | `double coupon` |  |
| 154 | `String taxName` |  |
| 155 | `double tax, cut, transfer, raise` |  |
| 207 | `final int month` |  |
| 208 | `final double cash, owed` |  |
| 209 | `final Debt[] pieces` |  |
| 210 | `final double[] principals, market` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 253 | **type** `public final class GovernmentView` | What the government owns net of its paper, in years of its revenue, and the existing levers that can give an excess back (GV1, spec-wealth 3.2). |
| 41 | 6 | **type** `public enum Band` |  |
| 44 | 1 | `Band(String label)` _(in GovernmentView.Band)_ |  |
| 45 | 1 | `public String label()` _(in GovernmentView.Band)_ |  |
| 52 | 15 | `private GovernmentView(Game game)` |  |
| 68 | 1 | `public static GovernmentView of(Game game)` |  |
| 69 | 1 | `public double treasury()` |  |
| 70 | 1 | `public double fundCash()` |  |
| 71 | 1 | `public double fundHoldings()` |  |
| 72 | 1 | `public double vault()` |  |
| 78 | 1 | `public double debt()` | What the government owes: its paper at face, the central bank's advances and the linked bonds' indexation past their face (GV1-R). |
| 80 | 1 | `public double paper()` | The government's paper alone, at face: what a buyback can buy (debt() adds the advances and the indexation, which no buyback retires; FB4's review). |
| 81 | 1 | `public double annualRevenue()` |  |
| 82 | 1 | `public double netWealth()` |  |
| 83 | 1 | `public double wealthYears()` |  |
| 84 | 1 | `public Band band()` |  |
| 90 | 4 | `public static String yearsWords(double years)` | Years of revenue as the sentence says them after "The government" (FWR1): "holds 3.2 years of its revenue", and for a government in debt "owes 12.6 years of its revenue", never "holds -12.6 years" (Jerus, 2026-12-14). |
| 96 | 8 | `public static Band bandFor(double years)` | Exact endpoints: 0.1 thin, 0.5 sound, 2 sound, 5 rich; unavailable is no band. |
| 111 | 11 | `public static Band bandFrom(Band held, double years)` | The band a notice holding {@code held} reports for {@code years}: the held band while the wealth lies within its range widened by BAND_MARGIN of each finite bound (a lower bound L to L x (1 - margin), an upper bound U... |
| 130 | 4 | `public double withoutNonTax()` | The month's result without what is not a tax (UX20, docs/queue/UX20.md 7, mockup 9's "without the lines that are not tax"): what the taxes took in (BudgetLines.taxes()) less everything paid out (NationalAccounts.getTo... |
| 135 | 1 | `public boolean buybackAvailable()` |  |
| 136 | 1 | `public Debt buybackDebt()` |  |
| 137 | 1 | `public double buybackMonthlySaving()` |  |
| 138 | 1 | `public String largestTaxName()` |  |
| 139 | 1 | `public double largestTaxMonthly()` |  |
| 140 | 1 | `public double taxCutMonthly()` |  |
| 141 | 1 | `public String transferName()` |  |
| 142 | 1 | `public double transferMonthly()` |  |
| 143 | 1 | `public double transferRaiseMonthly()` |  |
| 146 | 4 | `private Advice advice()` | Advice is only needed on screen, never paid for by the monthly notice or the test player. |
| 151 | 50 | **type** `private static final class Advice` |  |
| 157 | 43 | `Advice(Game g, double cash, double owed)` _(in GovernmentView.Advice)_ |  |
| 203 | 1 | **type** `private record Quote(Debt paper, double coupon)` | The piece worth buying back and the coupon that stops, as one quoting pass found them. |
| 206 | 23 | **type** `private static final class Stamp` | What a quote was struck on: the month, the cash, the debt, each piece and its principal, and the market's saved inputs. |
| 212 | 9 | `Stamp(Game g, double cash, double owed)` _(in GovernmentView.Stamp)_ |  |
| 222 | 6 | `boolean same(Stamp other)` _(in GovernmentView.Stamp)_ |  |
| 235 | 1 | `static int buybackQuotes()` | How many times a buyback quote has been struck over every piece of debt, for the check that a view with nothing changed reuses the last. |
| 237 | 8 | `private static Quote buyback(Game g, double cash, double owed)` |  |
| 246 | 23 | `private static Quote quoteEvery(Game g, double cash)` |  |

