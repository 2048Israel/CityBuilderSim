# WaterSettled.java - 84 lines · 5 methods · 1 constants · model

`ham/citybuildersim/WaterSettled.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The city's water as its last month settled it: what was asked and not
> served, and what one more works of each kind would treat (SW2; read by
> BuildingManager, THE WATER WORKS FIRST WHILE WATER IS SHORT).
> 
> WHY. Which of the city's works its crews serve first turns on the shortage,
> and the rule first read it off the utilities' own totals. Those move
> between two months: a load strikes them again, on the land the city owns
> then. A city whose fresh plants were held to its fresh water could buy a
> lake, save and load, and its crews' order changed with no month run; saved
> and not loaded, it did not (REV-SW2). So the month strikes this when its
> services have settled (Game.finalUpdateEconomy()), the save carries it to
> the bit, and nothing else moves it.

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (2), [Game](Game.md) (1), [UtilitiesHandler](UtilitiesHandler.md) (1), [BuildingManager](BuildingManager.md) (1), [BuildAdvice](BuildAdvice.md) (1), [NewUnit](NewUnit.md) (1)

**Used by (4):** [BuildingManager](BuildingManager.md), [Game](Game.md), [SaveFileCheck](SaveFileCheck.md), [WaterFirstCheck](WaterFirstCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 23 | `WaterSettled.NONE` | `new WaterSettled(0, 1, 0, Map.of())` | A city whose month has settled none short: a new one, before its first. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 26 | `public final double shortUnits` | Units a month asked and not served; 0 when all of it was. |
| 29 | `public final double served` | The share of the water asked that was served, unclamped. |
| 32 | `public final double freshLeft` | The fresh water left under the city's limit, units a month: what its fresh works on site could add between them. |
| 35 | `private final Map<Integer, Double> treats` | What one more building of a works' template would treat, by the template's id, before the fresh water's limit; empty while none is short. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 65 | **type** `public final class WaterSettled` | The city's water as its last month settled it: what was asked and not served, and what one more works of each kind would treat (SW2; read by BuildingManager, THE WATER WORKS FIRST WHILE WATER IS SHORT). |
| 37 | 8 | `public WaterSettled(double shortUnits, double served, double freshLeft, Map<Integer, Double> treats)` |  |
| 47 | 3 | `public double treats(BuildingsTemplate t)` | What one more building of t would treat, units a month, before the fresh water's limit; 0 for one that would treat none. |
| 52 | 9 | `static WaterSettled of(Game g)` | Struck of a city whose services have just settled (Game). |
| 63 | 12 | `double[] toState()` | For the save: what was short, the share served, the fresh water left, then each works' id and what one more would treat. |
| 77 | 7 | `static WaterSettled fromState(double[] s)` | Read back off a save, to the bit; null when it carries none (a save from before SW2) or not the whole of it, which the load strikes. |

