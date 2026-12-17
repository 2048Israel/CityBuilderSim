# EquipmentForms.java - 239 lines · 21 methods · 0 constants · model

`ham/citybuildersim/EquipmentForms.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Sets R0c's 1900 forms from the buildings still without the equipment that ends them: the steam share of each sector, the farms' horse share
> and the carts' horse share, each the unfitted part of what it scales, and (R6b) Haulage's driven share of the depots, the part of their truck room still without the driverless kit.
> 
> WHY (R1, 2026-11-05; docs/queue/R1-notes.md calls 4 and 6). R0c built the forms as shares nobody set, off in every played city, and its
> call 3 said "R1 fits equipment building by building and sets the sector's share from its count; the forms read one number". This is that
> number's one writer. A stack keeps how many of its buildings lack each piece of equipment (BuildingsStacks.getUnfitted()), and a piece names the
> form it ends (Equipment.Form), so a form's share is the unfitted part of the sector, weighted by what the form scales: the steam share by each
> building's grid draw (its electricity), the farms' horses by their land, the carts by the depots' truck room. Fitting a piece (R1b) is then a
> count going down and nothing else.
> 
> SET ONLY WHERE A COUNT IS OR WAS (call 6). A share is written only while some stack has an unfitted building that ends its form, and once more
> when the last is fitted (to 0): a sector with no count, and none last time, is not touched, so the shares a harness sets by hand
> (Forms1900Check) stand and a played city's month calls nothing. Which shares this has driven is kept in memory and not saved: after a load the
> counts, which are saved, drive them again (Game's load path).
> 
> Called where the Policy hears the month (Game.policyHearsTheMonth(): the founding, the top of every month, a load), before anything is made,
> and once more in every month right after its sites advance (R1b; SimulationEngine.simulateMonth()), the last statement of the month that changes
> a stack's quantity or its counts and before everything the month derives from them, so that the shares a city rests in between two presses are
> its counts' at rest and not the month's top's: a save written there and the load that reads it hold the same shares and the same derived
> state. clear() forgets which shares were driven, where Game rebuilds its world (R1b), so a city founded or loaded into a Game that played
> another starts as a fresh process does.

**Uses:** [Equipment](Equipment.md) (22), [BuildingsTemplate](BuildingsTemplate.md) (9), [BuildingsStacks](BuildingsStacks.md) (7), [Game](Game.md) (6), [Sectors](Sectors.md) (5), [Sector](Sector.md) (3), [Agriculture](Agriculture.md) (2), [HydroSites](HydroSites.md) (1)

**Used by (6):** [BuildCard](BuildCard.md), [BusinessInvestment](BusinessInvestment.md), [FleetEconomics](FleetEconomics.md), [Game](Game.md), [Sector](Sector.md), [ServicesManager](ServicesManager.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `private final Set<String> driven` | The shares driven by the last apply(), each as the form's name and the sector's key ("STEAM:Industry"; "FARM_HORSES:Agriculture"; "CART_HORSES:Freight"): the ones a count that is gone still has to set back to 0. |
| 39 | `private Set<String> steamSectors` |  |
| 43 | `double total, off` |  |
| 55 | `private final Weight farm` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 35 | 205 | **type** `public final class EquipmentForms` | Sets R0c's 1900 forms from the buildings still without the equipment that ends them: the steam share of each sector, the farms' horse share and the carts' horse share, each the unfitted part of what it scales, and (R6... |
| 42 | 10 | **type** `static final class Weight` | What a form scales over a set of stacks: the whole, and the part of it that lacks the equipment. |
| 45 | 4 | `void add(double scale, long quantity, long unfitted)` _(in EquipmentForms.Weight)_ |  |
| 50 | 1 | `double share(double empty)` _(in EquipmentForms.Weight)_ |  |
| 54 | 22 | **type** `static final class Weights` | Physical weights shared by the live forms and the same city with a projected order. |
| 57 | 14 | `void add(Game game, BuildingsTemplate t, long n, ToLongFunction<String> missing)` _(in EquipmentForms.Weights)_ |  |
| 72 | 1 | `double driverShare()` _(in EquipmentForms.Weights)_ |  |
| 73 | 1 | `double operatedShare()` _(in EquipmentForms.Weights)_ |  |
| 74 | 1 | `double machines()` _(in EquipmentForms.Weights)_ |  |
| 77 | 7 | `double horseShare(Weights current, Weights before, boolean farm, double manual)` |  |
| 85 | 3 | `static void weighSteam(Weight weight, BuildingsTemplate t, long quantity, double draw, ToLongFunction<String> missing)` |  |
| 89 | 4 | `double steamShare(String sector, Weight current, Weight before, double live)` |  |
| 94 | 14 | `boolean canUseSteam(Game game, BuildingsTemplate t)` |  |
| 109 | 3 | `static double gridDraw(double draw, double steamShare)` |  |
| 113 | 4 | `static double steamCoal(double draw, double steamShare)` |  |
| 122 | 39 | `public void apply(Game game)` | Sets every form's share from the counts, and Freight's driven share of the depots (R6b) from them whatever they are. |
| 167 | 4 | `private static void tellTheGrid(Game game)` | Hands the utility the power the works with FE10's electrolysers no longer draw (R6d, REV-R6d P1): ServicesManager sizes and rations the grid on the draw of the buildings, so a saving the sector's bill takes off has to... |
| 177 | 13 | `private static void setElectrolysers(Game game, List<BuildingsStacks> stacks)` | THE ELECTROLYSERS (R6d, FE10: the Hydrogen Steel Works' piece ends ELECTROLYSERS). |
| 196 | 4 | `private static boolean known(Game game, BuildingsTemplate t, Equipment.Form form)` | Whether a template carries a piece that ends this form and the city knows it this month (Equipment.knownAt(), by history's month or the city's own find): a works with no count of a piece nobody knows yet is not one th... |
| 205 | 9 | `private double drive(Equipment.Form form, String sectorKey, Weight w)` | The share to set for one form of one sector, or -1 for none to set: set when some of it is unfitted or was last time (then to what the counts say, 0 when they are gone), and remembered as driven only while some is. |
| 216 | 4 | `private static long unfitted(BuildingsStacks stack, Equipment.Form form)` | How many of a stack's buildings lack a piece that ends this form: the pieces' counts added, never more than stand (a building lacking two such pieces is counted once). |
| 221 | 7 | `private static long unfitted(BuildingsTemplate t, long quantity, ToLongFunction<String> missing, Equipment.Form form)` |  |
| 230 | 4 | `public void clear()` | Forgets which shares were driven: for a harness. |
| 236 | 3 | `public Set<String> driven()` | The shares this has set and not yet set back to 0, as "FORM:sector key", sorted: for the harnesses. |

