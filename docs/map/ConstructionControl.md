# ConstructionControl.java - 1,057 lines · 77 methods · 11 constants · model

`ham/citybuildersim/ConstructionControl.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The player's hand on the construction queue (0.7.22): the order the
> city's own sites are served in, the sites it has put on overtime, the
> orders it has stopped and the shells they left, the buildings it is
> pulling down, what it paid to buy a business's buildings to do so, and
> since 0.7.70 the gravel roads it is paving (F).
> 
> WHY. Until 0.7.22 an order, once placed, was out of the player's hands:
> the builders' crews were shared by the rule (BuildingManager, EVERY
> BUILDING GETS THE CREW IT CAN USE), nothing could be stopped, and nothing
> the city owned could be taken down. Jerus, on the play-through of 0.7.19,
> asked for "not only repirotize and cancel but also destroy buildings, like
> you yourself destroy buildings", and chose the mechanics on 2026-09-30:
> priority "Both" (a free reorder of the city's own sites, and overtime
> paid for), cancel "Keep the half-built shell", demolish "City's, plus
> buy-outs". Each rule below names its source.
> 
> WHAT THIS CLASS HOLDS: the state, saved whole under one key
> (DataSave.constructionControl; a format-27 save has none of it and loads
> with none), and the arithmetic every rule is made of, as statics a
> harness can hold the game to. BuildingManager applies the crew rules in
> the month's advance; Game, THE PLAYER'S HAND ON THE QUEUE, moves the
> money. None of the rules runs unless the player has used it: engaged() is
> false in a city nobody has touched, and the advance then takes the path
> it always took, to the bit. (Each stack's run - the page's "done of
> total" and "paid" - is kept in every city, on every order, and saved with
> the rest; it is bookkeeping and moves nothing. A paving, F, rides on the
> Paved Road stack's own advance in every city, engaged or not.)
> 
> A SITE is what the model keeps on site: one stack per building type
> ("B" + its template id) - however many orders are on it - and, since
> this class, each demolition the city has ordered ("D" + its number). The
> CITY'S sites are the stacks whose every order on site is the city's, and
> the demolitions. A stack the city shares with an investor's order is not
> the city's to reorder, rush or stop: its progress is one pool, and the
> model cannot divide it by who paid for which building.

**Uses:** [SaveCopy](SaveCopy.md) (9), [BuildingsTemplate](BuildingsTemplate.md) (5), [BuildingsStacks](BuildingsStacks.md) (4), [BuildersShort](BuildersShort.md) (1)

**Used by (45):** [AdviceValueOracle](AdviceValueOracle.md), [AutoBuildCheck](AutoBuildCheck.md), [AutoBuilder](AutoBuilder.md), [BankCheck](BankCheck.md), [BridgeCheck](BridgeCheck.md), [BuildAdvice](BuildAdvice.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCard](BuildCard.md), [BuildScreen](BuildScreen.md), [BuildersFirstCheck](BuildersFirstCheck.md), [BuildingManager](BuildingManager.md), [BuildingStackCheck](BuildingStackCheck.md), [BuildingsTemplate](BuildingsTemplate.md), [BusinessInvestment](BusinessInvestment.md), [ChartCheck](ChartCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [ConstructionPageCheck](ConstructionPageCheck.md), [ConstructionScreen](ConstructionScreen.md), [ConstructionTrapCheck](ConstructionTrapCheck.md), [DataSave](DataSave.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [EssentialWorksCheck](EssentialWorksCheck.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FitoutCheck](FitoutCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [ForeignCrewsCheck](ForeignCrewsCheck.md), [Game](Game.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [Inbox](Inbox.md), [InvestCheck](InvestCheck.md), [LandmassCheck](LandmassCheck.md), [LongPlaytest](LongPlaytest.md), [NewUnitCheck](NewUnitCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [RoadCheck](RoadCheck.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [StackCrew](StackCrew.md), [TownGridCheck](TownGridCheck.md), [UserInterface](UserInterface.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterStaffCheck](WaterStaffCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [WorksValue](WorksValue.md)

## Sections

| line | section |
|---:|---|
| 42 | A. PRIORITY: THE CITY'S OWN SITES, IN THE ORDER THE PLAYER SETS |
| 74 | B. RUSH: PAID OVERTIME ON ONE OF THE CITY'S SITES |
| 166 | C. CANCEL: TERMINATION FOR CONVENIENCE, THE SHELL KEPT |
| 198 | D. DEMOLISH: THE CITY'S OWN BUILDINGS |
| 264 | E. BUY-OUTS: A BUSINESS'S OR A LANDLORD'S BUILDING, BY COMPULSORY |
| 303 | F. PAVE: A GRAVEL ROAD UPGRADED TO A PAVED ROAD (0.7.70) |
| 371 | G. ABROAD: A SITE HANDED TO THE FOREIGN CREWS (FC2b, 2026-11-24) |
| 398 | · THE STATE, as the save carries it |
| 689 | · the key of a site |
| 700 | · A. the order |
| 732 | · B. the rushes |
| 792 | · C. the cancels and the shells |
| 841 | · D. the demolitions |
| 878 | · E. the buy-outs |
| 884 | · F. the pavings |
| 925 | · G. the sites handed abroad |
| 967 | · each stack's run |
| 989 | · a reform |
| 1004 | · THE MONTH'S EVENTS, for Game to settle. A month's flows, read once. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 117 | `ConstructionControl.STANDARD_HOURS` | `40` | The normal working week the report measures against, in hours. |
| 120 | `ConstructionControl.OVERTIME_HOURS` | `50` | The week on overtime: the Business Roundtable's five tens (Report C-2, Figure 4). |
| 123 | `ConstructionControl.OVERTIME_RATE` | `1.5` | What an hour over the standard week is paid at: time and a half (Canada Labour Code, section 174). |
| 126 | `ConstructionControl.WEEKS_A_MONTH` | `52.0 / 12.0` | Weeks in a month for averaging the report's table: 52 / 12, the 4.33 the brief reads it at. |
| 129 | `ConstructionControl.OVERTIME_WEEKS_ENDING` | `{ 2, 4, 6, 8, 10 }` | Where each step of the report's 50-hour curve ends, in weeks on the schedule (Report C-2, Figure 4); the last step runs on. |
| 132 | `ConstructionControl.OVERTIME_PRODUCTIVITY` | `{ 0.926, 0.90, 0.87, 0.80, 0.752, 0.750 }` | Productivity on a 50-hour week against a 40-hour one, for each step above and beyond the last (Report C-2, Figure 4). |
| 135 | `ConstructionControl.OVERTIME_WAGE_BILL` | `(STANDARD_HOURS +(OVERTIME_HOURS - STANDARD_HOURS) * OVERTIME_RATE) / STANDAR...` | The crews' wage bill on overtime over their normal bill: (40 + 10 x 1.5) / 40 = 1.375. |
| 251 | `ConstructionControl.DEMOLITION_SHARE` | `0.05` | The share of a building's construction points its demolition is: Detroit's average demolition of July 2015, $14,855 (SIGTARP, 26 April 2017), over the average new single-family home of 2015, $289,415 (NAHB) - 5.1%, ta... |
| 262 | `ConstructionControl.SALVAGE_SHARE` | `0.25` | The share of a building's construction material its demolition recovers as material: 20 to 30 percent of building-related construction and demolition debris was recovered for processing and recycling in the United Sta... |
| 361 | `ConstructionControl.PAVE_FROM` | `"Gravel Road"` | The road that can be paved (0.7.70): a Gravel Road, and nothing else. |
| 364 | `ConstructionControl.PAVE_TO` | `"Paved Road"` | ...and what it is paved to: a Paved Road. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 404 | `public String key` |  |
| 406 | `public boolean on` | Whether the player has it on; off until the next month passes, so a stop and a restart between two presses keep the count. |
| 408 | `public int months` | Consecutive months worked on overtime so far. |
| 424 | `public int templateId` |  |
| 425 | `public String building` |  |
| 426 | `public long buildings` |  |
| 428 | `public double progress` | The points of work it holds. |
| 430 | `public double materialsOwed` | Units of material it has still to draw - what a restart quotes for. |
| 432 | `public double refunded` | What came back to the city when it stopped. |
| 434 | `public int month` | The month it stopped. |
| 440 | `public java.util.List<BuildingsStacks.Lot> lots` | The equipment its buildings' orders froze (R1e; BuildingsStacks' lots): the buildings that come without a piece, by the pieces; the rest are the whole template, as every building stopped before R1e is. |
| 460 | `public int id` |  |
| 461 | `public int templateId` |  |
| 462 | `public String building` |  |
| 463 | `public long buildings` |  |
| 465 | `public double points` | The points of work it is, all told: DEMOLITION_SHARE of the work it holds. |
| 466 | `public double progress` |  |
| 468 | `public double salvageUnits` | Units of construction material salvaged when it completes, as quoted: SALVAGE_SHARE of what the buildings hold since 0.7.106 (all of it until then). |
| 470 | `public double landSqFt` | The ground it holds until it completes, in square feet. |
| 472 | `public double paid` | What the city paid the builders for it. |
| 474 | `public double value` | ...and what of that they have still to earn. |
| 476 | `public String from` | "City" for the city's own, a sector's key for a building it bought, "Shell" for a stopped site. |
| 478 | `public int month` | The month it was ordered. |
| 480 | `public boolean closing` | True from the order until the month starts and the buildings close (Game.closeDemolished()): they still stand, and hold their own ground. |
| 482 | `public double groundPaid` | What the city paid a bought building's owner for its ground, for the demolition log; nothing for the city's own. |
| 506 | `public int month` |  |
| 507 | `public int templateId` |  |
| 508 | `public String building` |  |
| 509 | `public long buildings` |  |
| 510 | `public String sector` |  |
| 511 | `public double buildingValue` |  |
| 512 | `public double ground` |  |
| 513 | `public double businessLoss` |  |
| 515 | `public double months` | The months a replacement would have taken, which the business loss was paid for. |
| 532 | `public int templateId` |  |
| 533 | `public long built` |  |
| 534 | `public double billed` |  |
| 554 | `public long roads` |  |
| 556 | `public long ahead` | Paved Roads on the site ahead of this paving, which open first. |
| 558 | `public int month` | The month it was ordered. |
| 577 | `public String key` | The site's key: "B" and its template's id (keyOf()). |
| 578 | `public int templateId` |  |
| 579 | `public String building` |  |
| 581 | `public String payer` | Who handed it over: "City", or a sector's key (BuildingsStacks.Contract). |
| 583 | `public int month` | The month it was handed over. |
| 585 | `public double points` | The points of work handed over. |
| 587 | `public double owed` | ...and the points still owed abroad. |
| 589 | `public double materials` | The units of material the part still draws. |
| 591 | `public double pace` | The foreign crews' month on it, in points a month, struck at the handover (BuildersShort.sitePace()). |
| 593 | `public double pricePerPoint` | What the crews bill a point, in the city's money. |
| 595 | `public double paid` | The extra the payer paid to hand it over, with the builders' tax in it. |
| 597 | `public double monthsHome` | The months the part would have taken at home, and the months it takes abroad, at the handover: Double.MAX_VALUE for a wait that never ends (siteMonths()' never; the save's Gson writes no infinity, REV-FC2b-1). |
| 598 | `public double monthsAbroad` |  |
| 600 | `public double interestSaved` | What the months saved are worth the payer in interest (BuildersShort.interestSaved()), and in the earnings over it (broughtForward() less that). |
| 601 | `public double earningsForward` |  |
| 619 | `public boolean prioritySet` |  |
| 620 | `public java.util.List<String> order` |  |
| 621 | `public java.util.List<Rush> rushes` |  |
| 622 | `public java.util.List<String> cancelling` |  |
| 623 | `public java.util.List<Shell> shells` |  |
| 624 | `public java.util.List<Demolition> demolitions` |  |
| 625 | `public int nextDemolition` |  |
| 626 | `public java.util.List<Expropriation> expropriations` |  |
| 627 | `public java.util.List<Run> runs` |  |
| 629 | `public java.util.List<Paving> paving` | F. |
| 631 | `public java.util.List<Abroad> abroad` | G. |
| 658 | `private State state` |  |
| 1034 | `private final Demolition site` |  |
| 1035 | `private double unitsSold, paid` |  |
| 1050 | `public final java.util.List<Overtime> overtime` |  |
| 1051 | `public final java.util.List<Refund> refunds` |  |
| 1052 | `public final java.util.List<Completed> completed` |  |
| 1053 | `public final java.util.List<Paved> paved` |  |
| 1054 | `public double overtimePoints` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 40 | 1018 | **type** `public final class ConstructionControl` | The player's hand on the construction queue (0.7.22): the order the city's own sites are served in, the sites it has put on overtime, the orders it has stopped and the shells they left, the buildings it is pulling dow... |

### A. PRIORITY: THE CITY'S OWN SITES, IN THE ORDER THE PLAYER SETS (lines 42-73)

### B. RUSH: PAID OVERTIME ON ONE OF THE CITY'S SITES (lines 74-165)

| line | len | member | says |
|---:|---:|---|---|
| 143 | 12 | `public static double overtimeProductivity(int month)` | The report's productivity factor for the n-th consecutive month on overtime: its table averaged over that month's weeks, each week weighted by the part of it the month covers. |
| 157 | 3 | `public static double overtimeOutput(int month)` | A rushed site's month of work over a normal month's, in its n-th consecutive month on overtime: (50 / 40) x the month's factor. |
| 162 | 3 | `public static double premiumShare()` | What the city pays on a rushed site's crews, over their normal wage bill: 0.375. |

### C. CANCEL: TERMINATION FOR CONVENIENCE, THE SHELL KEPT (lines 166-197)

### D. DEMOLISH: THE CITY'S OWN BUILDINGS (lines 198-263)

### E. BUY-OUTS: A BUSINESS'S OR A LANDLORD'S BUILDING, BY COMPULSORY (lines 264-302)

### F. PAVE: A GRAVEL ROAD UPGRADED TO A PAVED ROAD (0.7.70) (lines 303-370)

| line | len | member | says |
|---:|---:|---|---|
| 367 | 3 | `public static boolean paves(BuildingsTemplate t)` | Whether a building is one the city can pave: a Gravel Road. |

### G. ABROAD: A SITE HANDED TO THE FOREIGN CREWS (FC2b, 2026-11-24) (lines 371-397)

### THE STATE, as the save carries it (lines 398-688)

| line | len | member | says |
|---:|---:|---|---|
| 403 | 18 | **type** `public static final class Rush implements Cloneable` | A site put on overtime, and how many months in a row it has been worked on it. |
| 409 | 1 | `public Rush()` _(in ConstructionControl.Rush)_ |  |
| 410 | 1 | `Rush(String key)` _(in ConstructionControl.Rush)_ |  |
| 413 | 7 | `Rush copy()` _(in ConstructionControl.Rush)_ | A copy that shares nothing with this one: the autosave's (UP1). |
| 423 | 34 | **type** `public static final class Shell implements Cloneable` | A stopped site: what an order cancelled left standing. |
| 441 | 1 | `public Shell()` _(in ConstructionControl.Shell)_ |  |
| 444 | 12 | `Shell copy()` _(in ConstructionControl.Shell)_ | A copy that shares nothing with this one: the autosave's (UP1). |
| 459 | 39 | **type** `public static final class Demolition implements Cloneable` | A demolition on site: the city's own building, a shell, or a building it bought. |
| 483 | 1 | `public Demolition()` _(in ConstructionControl.Demolition)_ |  |
| 486 | 7 | `Demolition copy()` _(in ConstructionControl.Demolition)_ | A copy that shares nothing with this one: the autosave's (UP1). |
| 494 | 1 | `public String key()` _(in ConstructionControl.Demolition)_ |  |
| 496 | 1 | `public double owed()` _(in ConstructionControl.Demolition)_ | Points still to do. |
| 505 | 24 | **type** `public static final class Expropriation implements Cloneable` | A compulsory purchase, as the city made it, kept and saved as its record. |
| 516 | 1 | `public Expropriation()` _(in ConstructionControl.Expropriation)_ |  |
| 519 | 7 | `Expropriation copy()` _(in ConstructionControl.Expropriation)_ | A copy that shares nothing with this one: the autosave's (UP1). |
| 527 | 1 | `public double total()` _(in ConstructionControl.Expropriation)_ |  |
| 531 | 15 | **type** `public static final class Run implements Cloneable` | One stack's run since it last stood empty: how many of it have opened, and what its orders cost. |
| 535 | 1 | `public Run()` _(in ConstructionControl.Run)_ |  |
| 538 | 7 | `Run copy()` _(in ConstructionControl.Run)_ | A copy that shares nothing with this one: the autosave's (UP1). |
| 553 | 17 | **type** `public static final class Paving implements Cloneable` | F. |
| 559 | 1 | `public Paving()` _(in ConstructionControl.Paving)_ |  |
| 562 | 7 | `Paving copy()` _(in ConstructionControl.Paving)_ | A copy that shares nothing with this one: the autosave's (UP1). |
| 575 | 41 | **type** `public static final class Abroad implements Cloneable` | G. |
| 602 | 1 | `public Abroad()` _(in ConstructionControl.Abroad)_ |  |
| 605 | 1 | `public double monthsLeft()` _(in ConstructionControl.Abroad)_ | The months the crews take on what is left, at their pace: nothing for nothing owed, endless for no pace (BuildersShort.monthsAbroad(); FC2b). |
| 608 | 7 | `Abroad copy()` _(in ConstructionControl.Abroad)_ | A copy that shares nothing with this one: the autosave's (UP1). |
| 618 | 39 | **type** `public static final class State implements Cloneable` | Everything above, under one key in the save. |
| 639 | 17 | `State copy()` _(in ConstructionControl.State)_ | A copy that shares nothing with this state (UP1, 2026-10-22): toState() hands out the live one, which the month and the player go on changing while the autosave is written. |
| 661 | 1 | `public State toState()` | The state as the save writes it. |
| 664 | 13 | `public void restore(State saved)` | ...and back, from a save; null - a format-27 save, or none - is a city nobody has touched. |
| 684 | 4 | `public boolean engaged()` | Whether the month's advance has anything of this class to apply: an order set, a rush, a cancel waiting for the month's end, or a demolition on site. |

### the key of a site (lines 689-699)

| line | len | member | says |
|---:|---:|---|---|
| 692 | 1 | `public static String keyOf(BuildingsTemplate t)` | A stack's key: "B" and its template's id. |
| 695 | 4 | `public static int templateIdOf(String key)` | The template id a stack's key names, or -1 for a key that is not a stack's. |

### A. the order (lines 700-731)

| line | len | member | says |
|---:|---:|---|---|
| 702 | 1 | `public boolean isPrioritySet()` |  |
| 705 | 1 | `public java.util.List<String> savedOrder()` | The order as the player left it, keys of sites that may since have gone included. |
| 712 | 7 | `public java.util.List<String> effectiveOrder(java.util.List<String> present)` | The order the city's sites are served in: the player's, with any of them it does not name - ordered since - after it in the order given, and none that has gone. |
| 721 | 4 | `public void setOrder(java.util.List<String> keys)` | Sets the order: the player's hand, from the panel's arrows. |
| 727 | 4 | `public void clearOrder()` | Back to the crews' rule, with no order of the city's own. |

### B. the rushes (lines 732-791)

| line | len | member | says |
|---:|---:|---|---|
| 734 | 4 | `public Rush rushOf(String key)` |  |
| 740 | 4 | `public boolean isRushed(String key)` | Whether the player has this site on overtime. |
| 746 | 4 | `public int monthsOnOvertime(String key)` | Months in a row this site has been worked on overtime so far. |
| 752 | 9 | `public void setRush(String key, boolean on)` | On or off, by the player's hand. |
| 763 | 1 | `public java.util.List<Rush> rushes()` | Every rush on record, on or waiting out its month off. |
| 771 | 20 | `void afterMonth(java.util.Set<String> workedOnOvertime, java.util.Set<String> present, java.util.List<String> cityPresent)` | The month's rush bookkeeping, after the advance: a site worked on overtime counts a month more; one that was not - stopped, finished, or given no crews - starts again from nothing, and a stopped one is forgotten. |

### C. the cancels and the shells (lines 792-840)

| line | len | member | says |
|---:|---:|---|---|
| 794 | 1 | `public boolean isCancelling(String key)` |  |
| 796 | 4 | `public void setCancelling(String key, boolean cancel)` |  |
| 801 | 1 | `java.util.List<String> cancelling()` |  |
| 804 | 1 | `void clearCancelling()` | Every cancel settled at the month's end, stopped or moot. |
| 806 | 1 | `public java.util.List<Shell> shells()` |  |
| 808 | 4 | `public Shell shellOf(int templateId)` |  |
| 814 | 3 | `Shell addShell(BuildingsTemplate t, long buildings, double progress, double materialsOwed, int month)` | A stopped order's buildings, onto the shell of that building - a second stop joins the first. |
| 819 | 19 | `Shell addShell(BuildingsTemplate t, long buildings, double progress, double materialsOwed, int month, java.util.List<BuildingsS...` | ...with the equipment their orders froze (R1e, BuildingsStacks.getLots()), joining the shell's; none for null or empty. |
| 839 | 1 | `void removeShell(Shell s)` |  |

### D. the demolitions (lines 841-877)

| line | len | member | says |
|---:|---:|---|---|
| 843 | 1 | `public java.util.List<Demolition> demolitions()` |  |
| 845 | 4 | `public Demolition demolitionOf(String key)` |  |
| 850 | 18 | `Demolition addDemolition(BuildingsTemplate t, long buildings, double points, double salvageUnits, double landSqFt, double paid,...` |  |
| 870 | 5 | `public long closingOf(int templateId)` | Buildings of this kind ordered demolished that still stand until the month starts. |
| 876 | 1 | `void removeDemolition(Demolition d)` |  |

### E. the buy-outs (lines 878-883)

| line | len | member | says |
|---:|---:|---|---|
| 880 | 1 | `public java.util.List<Expropriation> expropriations()` |  |
| 882 | 1 | `void recordExpropriation(Expropriation e)` |  |

### F. the pavings (lines 884-924)

| line | len | member | says |
|---:|---:|---|---|
| 886 | 1 | `public java.util.List<Paving> pavings()` |  |
| 889 | 5 | `public long paving()` | Gravel roads being paved: on the Paved Road site, standing until their paving opens. |
| 896 | 8 | `Paving addPaving(long roads, long ahead, int month)` | A paving of n roads, behind the `ahead` Paved Roads already on the site. |
| 910 | 14 | `long pavedOf(long finished)` | Of `finished` Paved Roads opening this month off the front of the site, the ones that are pavings', each paving moved up the site by them: the gravel roads to retire. |

### G. the sites handed abroad (lines 925-966)

| line | len | member | says |
|---:|---:|---|---|
| 928 | 4 | `public Abroad abroadOf(String key)` | A site's record of work handed to the foreign crews, null if none (FC2b). |
| 934 | 1 | `public java.util.List<Abroad> abroadSites()` | Every site handed to the foreign crews, in the order they went: an unmodifiable view. |
| 937 | 4 | `void addAbroad(Abroad a)` | Records a handover, replacing the site's own if it has one: a site has one while it stands. |
| 943 | 3 | `void endAbroad(String key)` | The part is built, or the site is empty: its record ends. |
| 948 | 4 | `public double abroadOwedOf(String key)` | The points still owed abroad on a site: nothing for a site with no record. |
| 954 | 5 | `public double abroadOwedTotal()` | ...and on every site. |
| 961 | 5 | `public double abroadMonth()` | The foreign crews' month on the sites handed them: the least of what each owes and its pace, summed. |

### each stack's run (lines 967-988)

| line | len | member | says |
|---:|---:|---|---|
| 970 | 4 | `public Run runOf(int templateId)` | A stack's run, null if none is on record. |
| 975 | 9 | `Run runFor(int templateId)` |  |
| 985 | 3 | `void endRun(int templateId)` |  |

### a reform (lines 989-1003)

| line | len | member | says |
|---:|---:|---|---|
| 992 | 11 | `public void redenominate(double scale)` | A currency reform: the money is money; the points, the units and the ground are not. |

### THE MONTH'S EVENTS, for Game to settle. A month's flows, read once. (lines 1004-1057)

| line | len | member | says |
|---:|---:|---|---|
| 1014 | 2 | **type** `public record Overtime(String key, String building, int month, double share, double work, double perPoint, ...` | A rushed site worked on overtime this month: its share, its work, the builders' wage bill a point it was struck at, the premium on its crews, before the tax, and the part of its share the city's own crews worked (FC1b... |
| 1024 | 2 | **type** `public record Refund(int templateId, String building, long buildings, double value, double allowance, doubl...` | An order stopped at the month's end: what comes back to the city, the material allowance in it, the points of work it was for, the shell it left, and whether it was a depot of the builders' served first (BuildingManag... |
| 1033 | 11 | **type** `public static final class Completed` | A demolition finished this month - and, once Game has sold it, its own sale: the units the builders bought and what they paid, which the inbox reads off the site rather than by its name (after the docs pass: two of on... |
| 1036 | 1 | `public Completed(Demolition site)` _(in ConstructionControl.Completed)_ |  |
| 1037 | 1 | `public Demolition site()` _(in ConstructionControl.Completed)_ |  |
| 1039 | 1 | `public double unitsSold()` _(in ConstructionControl.Completed)_ | Units of its material the builders bought. |
| 1041 | 1 | `public double paid()` _(in ConstructionControl.Completed)_ | ...and what they paid for them. |
| 1042 | 1 | `void sold(double units, double money)` _(in ConstructionControl.Completed)_ |  |
| 1046 | 1 | **type** `public record Paved(long roads, double landFreedSqFt)` | F. |
| 1049 | 8 | **type** `public static final class Events` | The month's events, as the advance left them. |
| 1055 | 1 | `public boolean isEmpty()` _(in ConstructionControl.Events)_ |  |

