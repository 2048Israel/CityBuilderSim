# TimeSkipReport.java - 711 lines · 70 methods · 1 constants · model

`ham/citybuildersim/TimeSkipReport.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> What happened while you were not watching.
> 
> Fast-forwarding a hundred months is the normal way to play this game, and
> until now it told you nothing: the screen said "100 of 100 months simulated"
> and left you to work out what had changed by comparing numbers you had not
> written down. Worse, anything that reports itself for a while and then expires
> - the demolition log keeps entries for twenty-four months - could happen and
> disappear entirely inside a single skip.
> 
> So this takes a snapshot before the jump, samples every month during it, and
> diffs against a snapshot after.
> 
> TWO KINDS OF THING
> 
>   DELTAS come from the two snapshots: population, cash, output, debt, land,
>   what got built and what got demolished. Cheap and exact.
> 
>   EPISODES come from the monthly samples: how many months the city ran short
>   of power or water, how long it sat with no land, how many months its
>   households went short - and since 0.7.1 how many months the treasury
>   lived on the central bank's advances and how many of those at their
>   ceiling, which is what replaced the emergency debt this line once said it
>   counted (it never did; the note is gone since 0.7.0), and since 0.7.15
>   what those advances came to over the skip. These cannot be
>   reconstructed from the endpoints, because a
>   city that starves for fifty months and recovers looks identical at both
>   ends to one that never had a problem.
> 
> AND THE SALES NOBODY PRESSED (CD2, slice 6; D28 to D30). The rollover and
> automatic building sell the city's paper month after month inside a skip, each
> at its own cap, and a short one pays the maturity from the cash and the
> central bank's advances or keeps an ask open - none of which either end of
> the skip shows. sampleSales() takes each month's sales (AutoSale), and the
> report lists every one, its stop, its tail and where the rest of a short
> one came from (getAutoSaleLines()), with a line or two of headlines.
> 
> Nothing here computes anything the simulation does not already know. It reads
> finished figures and remembers them, so no screen built on it can move a
> single number in the game.

**Uses:** [DecisionLog](DecisionLog.md) (12), [CityCalendar](CityCalendar.md) (1), [Bank](Bank.md) (1)

**Used by (12):** [AskProceedsCheck](AskProceedsCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuilder](AutoBuilder.md), [DenominationCheck](DenominationCheck.md), [Game](Game.md), [HealthCheck](HealthCheck.md), [ReformPayments](ReformPayments.md), [ReformTwin](ReformTwin.md), [ReloadCheck](ReloadCheck.md), [SkipReportCheck](SkipReportCheck.md), [UserInterface](UserInterface.md), [Village1900Check](Village1900Check.md)

## Sections

| line | section |
|---:|---|
| 81 | · episodes |
| 147 | · capture |
| 284 | · the automatic sales (CD2, slice 6) |
| 438 | · deltas |
| 440 | · health, sampled |
| 531 | · buildings |
| 595 | · episodes |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 363 | `TimeSkipReport.AUTO_SALES_MOST` | `5000` | The most automatic sales a report keeps: a skip of centuries is not a ledger of them. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `int month` |  |
| 55 | `double cash` |  |
| 56 | `long population` |  |
| 57 | `long housing` |  |
| 58 | `long jobs` |  |
| 59 | `double monthlyGdp` |  |
| 60 | `double annualGdp` |  |
| 61 | `double cityDebt` |  |
| 62 | `double businessDebt` |  |
| 63 | `double landOwnedBlocks` |  |
| 64 | `double landUtilisation` |  |
| 65 | `double householdSavingRate` |  |
| 66 | `double householdRentBurden` |  |
| 67 | `double cumulativeWriteOffs` |  |
| 69 | `final Map<String, Long> buildings` |  |
| 72 | `private Snapshot before` |  |
| 73 | `private Snapshot after` |  |
| 75 | `private boolean complete` |  |
| 78 | `private int requested` | How many months were asked for, and how many actually ran. |
| 79 | `private int completed` |  |
| 82 | `private int monthsShortOfPower` |  |
| 83 | `private int monthsShortOfWater` |  |
| 93 | `private int monthsCongested` | Months the road network could not carry the traffic on it. |
| 94 | `private int monthsOutOfLand` |  |
| 95 | `private int monthsHouseholdsShort` |  |
| 96 | `private int monthsNothingBuilt` |  |
| 99 | `private int monthsOnAdvances` | Months the treasury owed the central bank advances at the month's end, and of those, months it owed them at the ceiling (0.7.1). |
| 100 | `private int monthsAtCeiling` |  |
| 108 | `private double advancedDuringSkip` | What the central bank advanced the treasury over the skip, and what the treasury owed it when the last month closed (0.7.15): a skip runs through an empty treasury on the advances since Jerus's "Skip runs too", so the... |
| 109 | `private double advancesOwedAtEnd` |  |
| 111 | `private double worstEnergyRatio` |  |
| 112 | `private double worstRoadRatio` |  |
| 113 | `private long peakPopulation` |  |
| 344 | `private final List<AutoSale> autoSales` |  |
| 442 | `private int outbreaks` |  |
| 443 | `private int monthsInOutbreak` |  |
| 444 | `private boolean wasOutbreak` |  |
| 445 | `private int monthsSick` |  |
| 446 | `private double worstWorkRatio` |  |
| 447 | `private double peakUnburied` |  |
| 535 | `public final String name` |  |
| 536 | `public final long change` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 49 | 663 | **type** `public class TimeSkipReport` | What happened while you were not watching. |
| 52 | 19 | **type** `private static class Snapshot` | A city, at one instant. |

### episodes (lines 81-146)

| line | len | member | says |
|---:|---:|---|---|
| 115 | 31 | `public void beginSkip(int requested)` |  |

### capture (lines 147-283)

| line | len | member | says |
|---:|---:|---|---|
| 157 | 37 | `public void snapshot(boolean atStart, int month, double cash, long population, long housing, long jobs, double monthlyGdp, doub...` | Records the state at one instant. |
| 203 | 6 | `public void sampleMonth(double energyRatio, double waterRatio, double landAvailableSqFt, boolean householdsShort, boolean anyth...` | One month of the skip, as it goes past. |
| 211 | 6 | `public void sampleMonth(double energyRatio, double waterRatio, double roadRatio, double landAvailableSqFt, boolean householdsSh...` |  |
| 232 | 29 | `public void sampleMonth(double energyRatio, double waterRatio, double roadRatio, double landAvailableSqFt, boolean householdsSh...` | The same, plus the month's health. |
| 268 | 4 | `public void sampleTreasury(boolean onAdvances, boolean atCeiling)` | The treasury's month with its central bank (0.7.1): whether it ended the month owing advances, and whether they stood at the ceiling. |
| 278 | 5 | `public void sampleTreasury(boolean onAdvances, boolean atCeiling, double advanced, double owed)` | ...and since 0.7.15 what the central bank advanced the treasury this month (CentralBank.getAdvancedToTreasury(), at the month's settle) and what the treasury owes it at the month's end. |

### the automatic sales (CD2, slice 6) (lines 284-437)

| line | len | member | says |
|---:|---:|---|---|
| 305 | 38 | **type** `public record AutoSale(String by, int month, String paper, double asked, double sold, double raised, double...` | One sale the player did not press (D28 to D30): a rollover issue or an automatic-building bond, sold at auction at the setting's own cap. |
| 310 | 26 | `public String line()` _(in TimeSkipReport.AutoSale)_ | The sale as a line of the report: when, who, what, the stop and the tail, and where the rest of a short one came from. |
| 338 | 4 | `AutoSale scaled(double scale)` _(in TimeSkipReport.AutoSale)_ | The sale in a unit a reform divided by: its money times the scale, its yields, cover and month as they were. |
| 351 | 10 | `public void redenominate(double scale)` | A reform during the skip (REV-CUR1 14; Game.reformCurrency()): the opening's money, the months' sums and the sales made before it go into the new unit with the city's, so every change, sum and sale reads one unit, tod... |
| 371 | 4 | `public void sampleSales(List<AutoSale> sales)` | ...the month's automatic sales (Game.getAutoSalesThisMonth()), sampled beside sampleMonth(): the rollover and automatic building sell month after month inside a skip with nobody at the button, and none of it can be re... |
| 377 | 1 | `public List<AutoSale> getAutoSales()` | Every automatic sale over the skip, in the order made. |
| 380 | 5 | `public List<String> getAutoSaleLines()` | ...as lines, one a sale: the stop, the tail, anything short and where the rest came from. |
| 393 | 37 | `private List<String> autoSaleHeadlines(String by, boolean worry)` | What one seller sold over the skip, for the headlines: with worry, only the line for the sales that came up short and where the rest came from (the headlines' worrying lines, before "nothing went wrong" is decided); w... |
| 431 | 1 | `public int getMonthsOnAdvances()` |  |
| 432 | 1 | `public int getMonthsAtCeiling()` |  |
| 434 | 1 | `public double getAdvancedDuringSkip()` | What the central bank advanced the treasury over the skip - printed for it. |
| 436 | 1 | `public double getAdvancesOwedAtEnd()` | ...and what the treasury owed it in advances when the skip's last month closed. |

### deltas (lines 438-439)

### health, sampled (lines 440-530)

| line | len | member | says |
|---:|---:|---|---|
| 450 | 1 | `public int getOutbreaks()` | How many separate epidemics started during the skip. |
| 451 | 1 | `public int getMonthsInOutbreak()` |  |
| 452 | 1 | `public int getMonthsSick()` |  |
| 454 | 1 | `public double getWorstWorkRatio()` | The worst single month, as a share of work done. |
| 455 | 1 | `public double getPeakUnburied()` |  |
| 457 | 1 | `public boolean isComplete()` |  |
| 458 | 1 | `public int getRequested()` |  |
| 459 | 1 | `public int getCompleted()` |  |
| 460 | 1 | `public boolean stoppedEarly()` |  |
| 462 | 1 | `public int getStartMonth()` |  |
| 463 | 1 | `public int getEndMonth()` |  |
| 465 | 1 | `public double getCashChange()` |  |
| 466 | 1 | `public double getPopulationChange()` |  |
| 467 | 1 | `public double getHousingChange()` |  |
| 468 | 1 | `public double getJobsChange()` |  |
| 469 | 1 | `public double getMonthlyGdpChange()` |  |
| 470 | 1 | `public double getAnnualGdpChange()` |  |
| 471 | 1 | `public double getCityDebtChange()` |  |
| 472 | 1 | `public double getBusinessDebtChange()` |  |
| 473 | 1 | `public double getLandBlocksBought()` |  |
| 475 | 1 | `public double getStartCash()` |  |
| 476 | 1 | `public double getEndCash()` |  |
| 477 | 1 | `public long getStartPopulation()` |  |
| 478 | 1 | `public long getEndPopulation()` |  |
| 479 | 1 | `public double getEndLandUtilisation()` |  |
| 480 | 1 | `public double getEndSavingRate()` |  |
| 481 | 1 | `public double getEndRentBurden()` |  |
| 482 | 1 | `public double getStartSavingRate()` |  |
| 485 | 3 | `public double getWriteOffsDuringSkip()` | Debt the lenders wrote off during the skip. |
| 498 | 5 | `public boolean defaultsWereNews()` | WHETHER THE SKIP'S DEFAULTS ARE NEWS (0.7.8). |
| 505 | 3 | `public double getCashPerMonth()` | Cash per month, which is the number that says whether this is sustainable. |
| 509 | 3 | `public double getPopulationPerMonth()` |  |
| 514 | 7 | `public double getPopulationGrowthRate()` | Population growth over the whole skip, annualised. |
| 522 | 1 | **type** `private interface Field` |  |
| 522 | 1 | `double of(Snapshot s)` _(in TimeSkipReport.Field)_ |  |
| 524 | 6 | `private double delta(Field f)` |  |

### buildings (lines 531-594)

| line | len | member | says |
|---:|---:|---|---|
| 534 | 11 | **type** `public static class BuildingChange` | A building type whose count moved, and by how much. |
| 538 | 4 | `BuildingChange(String name, long change)` _(in TimeSkipReport.BuildingChange)_ |  |
| 543 | 1 | `public boolean isGain()` _(in TimeSkipReport.BuildingChange)_ |  |
| 555 | 23 | `public List<BuildingChange> getBuildingChanges()` | Everything whose count moved, biggest change first. |
| 579 | 7 | `public long getBuildingsGained()` |  |
| 587 | 7 | `public long getBuildingsLost()` |  |

### episodes (lines 595-711)

| line | len | member | says |
|---:|---:|---|---|
| 597 | 1 | `public int getMonthsShortOfPower()` |  |
| 598 | 1 | `public int getMonthsShortOfWater()` |  |
| 599 | 1 | `public int getMonthsCongested()` |  |
| 600 | 1 | `public double getWorstRoadRatio()` |  |
| 601 | 1 | `public int getMonthsOutOfLand()` |  |
| 602 | 1 | `public int getMonthsHouseholdsShort()` |  |
| 603 | 1 | `public int getMonthsNothingBuilt()` |  |
| 604 | 1 | `public double getWorstEnergyRatio()` |  |
| 605 | 1 | `public long getPeakPopulation()` |  |
| 608 | 3 | `public boolean shrankFromPeak()` | True when the city ended smaller than its high-water mark. |
| 613 | 3 | `public double getIdleShare()` | Share of the skip spent with nothing on any building site. |
| 625 | 86 | `public List<String> getHeadlines()` | The things worth putting in front of the player, in plain sentences. |

