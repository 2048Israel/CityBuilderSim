# HomePower.java - 183 lines · 18 methods · 0 constants · model

`ham/citybuildersim/HomePower.java` - generated 2026-12-08 by CodeMap; line numbers are as of that run.

> What the households' homes pay the utility for their power (PW8): the kW the homes the households live in draw, cell by cell,
> the bill struck on it at the month's end, and the bill the settlement charged.
> 
> WHY: since RES3 the landlord paid every home's power out of a gross yield struck utilities-excluded, and the owners of a home paid it
> on to Real Estate, so the households had no power line, and a home lit by lamp oil paid for the grid through its rent. Now each cell
> pays its homes' draw at the struck price, the electrified share only (spec-electricity Q4, Jerus: "yes, its own batch").
> 
> The month goes in three steps: measure() reads the draw off the leases and the homes held (the economy asks it when it strikes the
> sectors' draw, which leaves these homes' draw out of Real Estate's), strike() prices it at the month's end, and settle() makes the
> struck bill the one the next settlement charges. Nothing here is a rate typed in: the draw is the building's own (Sector.powerBought()),
> shared by the dwellings' cost weights, and the price is the utility's (Sector.lowVoltageBill()).

**Uses:** [HousingRecipe](HousingRecipe.md) (2), [HousingChoice](HousingChoice.md) (2), [HouseholdBalance](HouseholdBalance.md) (2), [HousingInventory](HousingInventory.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (1)

**Used by (4):** [DataSave](DataSave.md), [Game](Game.md), [HomePowerCheck](HomePowerCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 26 | `private final Map<String, Double> pending` | What the struck month's bills will be, cell by cell: struck at the month's end, paid at the next settlement. |
| 28 | `private final Map<String, Double> settled` | What this month's settlement billed, cell by cell: the plan's restrike and the bill per household read it. |
| 30 | `private Map<String, Double> measured` | The last measure: the kW the homes of each cell draw, whatever their electrified share. |
| 31 | `private double measuredKw` |  |
| 135 | `String[] pendingCells, settledCells` |  |
| 136 | `double[] pendingBills, settledBills` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 23 | 161 | **type** `public final class HomePower` | What the households' homes pay the utility for their power (PW8): the kW the homes the households live in draw, cell by cell, the bill struck on it at the month's end, and the bill the settlement charged. |
| 37 | 12 | `public static double drawPerHome(BuildingsTemplate t, String dwelling, double buildingKw)` | The kW one home of a dwelling draws: its building's draw, shared by the dwellings' cost weights (the doors of one building add to its draw). |
| 57 | 24 | `public Map<String, Double> measure(List<HousingChoice.Lease> leases, List<HouseholdBalance.HeldHome> held, ToDoubleFunction<Hou...` | Reads the kW the households' homes draw, per cell: each lease at its count of homes, and each home a household holds and lives in (HouseholdBalance.homesLivedIn(): never a lost one, which the estate or the lender hold... |
| 83 | 1 | `public Map<String, Double> measured()` | The kW the homes of each cell drew at the last measure. |
| 86 | 1 | `public double measuredKw()` | The whole of the last measure, kW: what the economy leaves out of Real Estate's draw. |
| 92 | 8 | `public void strike(double electrified, DoubleUnaryOperator billOfKw)` | Strikes the month's bills off the last measure: each cell's kW, at the share of the homes the grid lights, priced by the utility's rule. |
| 102 | 5 | `public void settle()` | The settlement takes the struck bills as its own: what it billed is read until the next one, and nothing is left struck. |
| 109 | 5 | `public double billFor(String cell, double count)` | One household's share of a cell's settled bill, over the cell's households; 0 for none, or none to share it. |
| 116 | 1 | `public Map<String, Double> pending()` | The bills struck for the next settlement, by cell (an unmodifiable view). |
| 119 | 1 | `public Map<String, Double> settled()` | The bills the last settlement billed, by cell (an unmodifiable view). |
| 122 | 1 | `public double settledTotal()` | The whole of what the last settlement billed. |
| 125 | 1 | `public double pendingTotal()` | The whole of what is struck for the next settlement. |
| 127 | 5 | `private static double sum(Map<String, Double> m)` |  |
| 134 | 12 | **type** `public static final class State` | What a save carries: the struck bills and the settled ones, as keys and figures side by side (the measure is not saved: the next month reads it again). |
| 137 | 8 | `public State copy()` _(in HomePower.State)_ |  |
| 147 | 8 | `public State forSave()` |  |
| 156 | 6 | `private static double[] values(Map<String, Double> m)` |  |
| 164 | 7 | `public void restore(State saved)` | Puts a save's bills back; null (a save from before PW8) reads empty, so the first month after bills no power and nobody is charged twice. |
| 172 | 5 | `private static void fill(Map<String, Double> into, String[] cells, double[] bills)` |  |
| 179 | 4 | `public void redenominate(double scale)` | A currency reform: the bills are money, the kW are not. |

