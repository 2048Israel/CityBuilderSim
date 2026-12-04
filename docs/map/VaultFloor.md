# VaultFloor.java - 99 lines · 12 methods · 3 constants · model

`ham/citybuildersim/VaultFloor.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> A floor under the vault (UX22, docs/queue/UX22.md, "Two model changes"; mockup 15): a standing order for the
> treasury to keep N months of imports in reserves, off, 3 or 6, spending at most a share of its cash a month.
> 
> WHY: the vault was filled by hand only, on Trade's exchange, so a city whose imports grew watched its cover
> thin month by month until a shock found it empty. Three months of imports is the usual yardstick for reserve
> adequacy (ForeignAccounts.importCover()'s rule of thumb, the IMF's traditional metric); the share caps what a
> month's order may take from the treasury, so the floor is reached over months, never in one draining buy.
> 
> The rule is buy(), struck each month beside step 57 of docs/month-order.md (Game.buyToTheFloor(), after
> Game.settleTheEdge() has paid for the band's or the peg's dollars) through Game.buyForeignCurrency(), the path
> the exchange's Buy takes; the dock's "this month it would buy" is Game.vaultFloorWouldBuy(), the same rule on
> today's figures. Off by default, a new city's and an older save's (a save with no "vaultFloor" key), so the
> month runs as it did before UX22.

**Used by (6):** [Game](Game.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [SaveFileCheck](SaveFileCheck.md), [TradeScreen](TradeScreen.md), [VaultMoneysCheck](VaultMoneysCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 21 | `VaultFloor.MONTHS_CHOICES` | `{ 0, 3, 6 }` | The floor's choices in months of imports: off, three (the usual rule of thumb), six; the first is off. |
| 24 | `VaultFloor.SHARE_CHOICES` | `{.005,.01,.02 }` | The most of the treasury's cash the order may spend a month, its three choices: half a percent, one, two. |
| 27 | `VaultFloor.DEFAULT_SHARE` | `.01` | A new city's and an older save's share, the middle choice: the floor's own default when it is turned on. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 29 | `private int months` |  |
| 30 | `private double share` |  |
| 32 | `private double boughtThisMonth` | What the order bought at the month's step, local money: a flow, so saved (a reloaded city cannot rebuild it). |
| 33 | `private double boughtLife` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 18 | 82 | **type** `public final class VaultFloor` | A floor under the vault (UX22, docs/queue/UX22.md, "Two model changes"; mockup 15): a standing order for the treasury to keep N months of imports in reserves, off, 3 or 6, spending at most a share of its cash a month. |
| 41 | 7 | `public static double buy(int months, double share, double monthlyImports, double vaultWorth, double treasuryCash)` | What the order buys this month, local money: what the vault lacks of `months` of imports, `months x monthlyImports - vaultWorth` (ForeignAccounts.importCover()'s two halves, at today's rate), held to `share` of the tr... |
| 50 | 1 | `public int getMonths()` | The floor in months of imports: 0 is off. |
| 52 | 1 | `public boolean isOn()` | True while the order stands. |
| 54 | 1 | `public double getShare()` | The most of the treasury's cash it spends a month. |
| 56 | 1 | `public double getBoughtThisMonth()` | What it bought this month, at the step. |
| 58 | 1 | `public double getBoughtLife()` | ...and since the city began. |
| 61 | 6 | `void set(int months, double share)` | Sets the order: the months held to the nearest choice at or under it (none under 0), the share to the nearest of SHARE_CHOICES. |
| 69 | 6 | `public static double nearestShare(double share)` | The choice of SHARE_CHOICES nearest a share; DEFAULT_SHARE for one that is not a number. |
| 77 | 1 | `void startMonth()` | The month's top: nothing bought yet. |
| 80 | 3 | `void noteBought(double local)` | What the step bought. |
| 85 | 3 | `double[] toSaveArray()` | The order and its two figures, for DataSave: {months, share, bought this month, bought since the city began}. |
| 90 | 9 | `void restore(double[] s)` | ...and back: null (a save from before UX22) is the order off at the default share, nothing bought. |

