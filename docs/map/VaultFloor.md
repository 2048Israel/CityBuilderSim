# VaultFloor.java - 110 lines · 13 methods · 3 constants · model

`ham/citybuildersim/VaultFloor.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> A floor under the vault (UX22, docs/queue/UX22.md, "Two model changes"; mockup 15): a standing order for the
> treasury to keep N months of imports in reserves, off, 3 or 6, spending at most a share of its cash a month.
> 
> WHY: the vault was filled by hand only, on Trade's exchange, so a city whose imports grew watched its cover
> thin month by month until a shock found it empty. Three months of imports is the usual yardstick for reserve
> adequacy (ForeignAccounts.importCover()'s rule of thumb, the IMF's traditional metric); the share caps what a
> month's order may take from the treasury, so the floor is reached over months, never in one draining buy.
> 
> The rule is buy(), struck each month beside step 57 of docs/month-order.md (Game.buyToTheFloor(), after
> Game.settleTheEdge() has paid for the band's or the peg's dollars) through Game.payForReserves(), the money path
> the exchange's Buy takes without Buy's decision line (the order is the decision, logged when set); the dock's "this
> month it would buy" is Game.vaultFloorWouldBuy(), the same rule on
> today's figures. Off by default, a new city's and an older save's (a save with no "vaultFloor" key), so the
> month runs as it did before UX22.

**Used by (6):** [Game](Game.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [SaveFileCheck](SaveFileCheck.md), [TradeScreen](TradeScreen.md), [VaultMoneysCheck](VaultMoneysCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 22 | `VaultFloor.MONTHS_CHOICES` | `{ 0, 3, 6 }` | The floor's choices in months of imports: off, three (the usual rule of thumb), six; the first is off. |
| 25 | `VaultFloor.SHARE_CHOICES` | `{.005,.01,.02 }` | The most of the treasury's cash the order may spend a month, its three choices: half a percent, one, two. |
| 28 | `VaultFloor.DEFAULT_SHARE` | `.01` | A new city's and an older save's share, the middle choice: the floor's own default when it is turned on. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `private int months` |  |
| 31 | `private double share` |  |
| 33 | `private double boughtThisMonth` | What the order bought at the month's step, local money: a flow, so saved (a reloaded city cannot rebuild it). |
| 34 | `private double boughtLife` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 92 | **type** `public final class VaultFloor` | A floor under the vault (UX22, docs/queue/UX22.md, "Two model changes"; mockup 15): a standing order for the treasury to keep N months of imports in reserves, off, 3 or 6, spending at most a share of its cash a month. |
| 42 | 7 | `public static double buy(int months, double share, double monthlyImports, double vaultWorth, double treasuryCash)` | What the order buys this month, local money: what the vault lacks of `months` of imports, `months x monthlyImports - vaultWorth` (ForeignAccounts.importCover()'s two halves, at today's rate), held to `share` of the tr... |
| 51 | 1 | `public int getMonths()` | The floor in months of imports: 0 is off. |
| 53 | 1 | `public boolean isOn()` | True while the order stands. |
| 55 | 1 | `public double getShare()` | The most of the treasury's cash it spends a month. |
| 57 | 1 | `public double getBoughtThisMonth()` | What it bought this month, at the step. |
| 59 | 1 | `public double getBoughtLife()` | ...and since the city began. |
| 62 | 6 | `void set(int months, double share)` | Sets the order: the months held to the nearest choice at or under it (none under 0), the share to the nearest of SHARE_CHOICES. |
| 70 | 6 | `public static double nearestShare(double share)` | The choice of SHARE_CHOICES nearest a share; DEFAULT_SHARE for one that is not a number. |
| 78 | 1 | `void startMonth()` | The month's top: nothing bought yet. |
| 81 | 3 | `void noteBought(double local)` | What the step bought. |
| 90 | 4 | `void redenominate(double scale)` | A currency reform (Game.reformCurrency()): what it bought is local money, so it is in the new money as everything else is; the months and the share are not money. |
| 96 | 3 | `double[] toSaveArray()` | The order and its two figures, for DataSave: {months, share, bought this month, bought since the city began}. |
| 101 | 9 | `void restore(double[] s)` | ...and back: null (a save from before UX22) is the order off at the default share, nothing bought. |

