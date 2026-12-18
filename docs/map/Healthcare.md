# Healthcare.java - 1,042 lines · 62 methods · 19 constants · model

`ham/citybuildersim/Healthcare.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The city's healthcare service: what it costs, what it collects, and what it
> does with the dead.
> 
> TWO CLASSES, AND THE DIFFERENCE MATTERS. {@link Health} is the EFFECT - how
> much of the workforce is off sick this month, which is a multiplier on output.
> This is the SERVICE - an employer with a payroll, a landlord with upkeep, a
> till that takes fees, and a cemetery with a finite number of plots. Health
> reads coverage; Healthcare pays for it.
> 
> WHY THIS EXISTS AT ALL
> 
> Because it did not, and the hole was the largest conservation break in the
> game. Every category of building with jobs is paid by some handler - shops by
> CommercialHandler, mills by IndustrialHandler, the grid and the water and the
> crews by ServicesManager. HEALTHCARE was paid by nobody, and it carries 2,128
> jobs across its fourteen templates, more than any other category. Its wages
> were counted in the city's wage bill, the city collected wage tax on them, the
> households received and spent them, and nothing debited the treasury. A
> General Hospital created $1.15M a month out of nothing; a Regional Medical
> Centre $3.25M.
> 
> `upkeep` had a matching hole of its own, and a wider one: getUpkeep() was read
> by a debug println and by BuildingDataCheck, and by nothing else, for ANY
> building in the game. It has always been a wish. Healthcare is the first thing
> that actually charges it, because healthcare is the first building category
> whose running cost is the whole point of it.
> 
> A NET DEFICIT BUSINESS AT THE FOUNDING FEES, per Jerus - "patients still pay,
> just not much". The fees below recover roughly a fifth to a quarter of what
> the service costs, and they are charged on people SERVED rather than on
> capacity built, so an empty ward is paid for and collects nothing.
> Overbuilding is meant to hurt. Since 2026-09-19 the player can scale those
> three fees from nothing to fifteen times them, so the deficit is the DEFAULT
> rather than the design - see the banner WHAT PATIENTS PAY.

**Uses:** [CareType](CareType.md) (71), [AgeBand](AgeBand.md) (14), [PriceLevel](PriceLevel.md) (5), [PopulationCohorts](PopulationCohorts.md) (4), [TaxPolicy](TaxPolicy.md) (2)

**Used by (36):** [AutoBuildCheck](AutoBuildCheck.md), [BuildAdvice](BuildAdvice.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCardCheck](BuildCardCheck.md), [BuildScreen](BuildScreen.md), [BuildingManager](BuildingManager.md), [CausesOfDeath](CausesOfDeath.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [ChildcareCheck](ChildcareCheck.md), [CityNeeds](CityNeeds.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [Education](Education.md), [EssentialWorksCheck](EssentialWorksCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [Game](Game.md), [GovernmentScreen](GovernmentScreen.md), [HealthCheck](HealthCheck.md), [Inbox](Inbox.md), [LongPlaytest](LongPlaytest.md), [MoneyAudit](MoneyAudit.md), [NeedsBarCheck](NeedsBarCheck.md), [OutsideCheck](OutsideCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [PolicyPreview](PolicyPreview.md), [PolicyScreen](PolicyScreen.md), [PopulationCheck](PopulationCheck.md), [PromisesFlow](PromisesFlow.md), [PromisesFlowCheck](PromisesFlowCheck.md), [SafetyType](SafetyType.md), [SaveFileCheck](SaveFileCheck.md), [SchoolAttendanceCheck](SchoolAttendanceCheck.md), [ServicesScreen](ServicesScreen.md), [SicknessCheck](SicknessCheck.md), [SummaryScreen](SummaryScreen.md)

## Sections

| line | section |
|---:|---|
| 41 | WHAT THE CITY WAS FOUNDED WITH |
| 109 | WHAT PATIENTS PAY |
| 168 | THE TWO WAYS TO BURY SOMEBODY |
| 285 | WHAT CARE DOES TO MORTALITY |
| 433 | · the month |
| 451 | · carried forward |
| 614 | · reading it |
| 792 | DEATH CARE AS A UTILITY |
| 887 | · saving |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 71 | `Healthcare.FOUNDING_CITY` | `1200` | How many residents the founding endowment was meant to serve. |
| 74 | `Healthcare.FOUNDING_PLOTS` | `2500` | Graves in the old churchyard. |
| 142 | `Healthcare.GENERAL_FEE` | `.010 * PriceLevel.FACTOR` | A general-care patient's fee a month, founding thousands. |
| 144 | `Healthcare.CHILDCARE_FEE` | `.150 * PriceLevel.FACTOR` | A childcare place's fee a month, founding thousands. |
| 146 | `Healthcare.SENIOR_FEE` | `.300 * PriceLevel.FACTOR` | A senior-care place's fee a month, founding thousands. |
| 184 | `Healthcare.BURIAL_FEE` | `3.000 * PriceLevel.FACTOR` | A burial's fee, founding thousands. |
| 186 | `Healthcare.CREMATION_FEE` | `.900 * PriceLevel.FACTOR` | A cremation's fee, founding thousands. |
| 264 | `Healthcare.BURIAL_SAVING_MONTHS` | `120` | How long a household is assumed to be putting money aside for a funeral. |
| 283 | `Healthcare.MAX_BACKLOG_MONTHS` | `24` | How far behind a city can get before it starts improvising. |
| 323 | `Healthcare.CHILDCARE_SWING` | `40` | Children, and it is enormous - per Jerus, "really really really". |
| 344 | `Healthcare.SENIOR_SWING` | `1.35` | Seniors, and it stays gentle. |
| 360 | `Healthcare.ELDER_SWING` | `1.80` | And what it is worth to the over-85s, which is more. |
| 371 | `Healthcare.CHILDCARE_BIRTH_BONUS` | `1.0` | How much more a city with childcare gives birth. |
| 863 | `Healthcare.STRAINED` | `.90` | Past this share of the ovens' throughput, say so. |
| 866 | `Healthcare.PLOT_WARNING_MONTHS` | `60` | Warn once the ground will not last this long at the current rate. |
| 957 | `Healthcare.STATE_BEFORE_FULL_BILL` | `12` | How many figures the state carried before the full-service bill was appended (2026-09-19). |
| 960 | `Healthcare.STATE_BEFORE_COVERAGE` | `13` | ...and before the three coverages were, the same day. |
| 963 | `Healthcare.STATE_BEFORE_SERVED` | `16` | ...and before the three kinds' served counts were (A3, 2026-10). |
| 966 | `Healthcare.STATE_BEFORE_WAIVER` | `STATE_BEFORE_SERVED + 3` | Before CFW1 the last entry was the number served in senior care. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 149 | `private double generalFee` | The same three, in today's money - reformed with every other price, and struck at the expected price level since 0.7.42 (seedConstants()). |
| 150 | `private double childcareFee` |  |
| 151 | `private double seniorFee` |  |
| 158 | `private double careFeeScale` | The player's multiplier on the three care fees, handed in by Game every month from TaxPolicy and after a load - a policy, so it is saved there and not here. |
| 189 | `private double burialFee` | The same two, in today's money. |
| 190 | `private double cremationFee` |  |
| 435 | `private double payroll` |  |
| 436 | `private double upkeep` |  |
| 437 | `private double fees` |  |
| 438 | `private double treatmentFees` |  |
| 439 | `private double funeralFees` |  |
| 441 | `private double deaths` |  |
| 442 | `private double burials` |  |
| 443 | `private double cremations` |  |
| 448 | `private double plotsBuilt` | What the city had to work with, kept so the screen can say how tight it was. |
| 449 | `private double cremationCapacity` |  |
| 461 | `private double plotsUsed` | Plots used, ever. |
| 470 | `private double unburied` | The dead nobody could deal with, accumulated. |
| 617 | `private final double[] served` | People treated this month, by kind of care. |
| 618 | `private final double[] eligiblePlaces` |  |
| 620 | `private double waiverScale` | Scale used for the completed month's waiver, or -1 for no waiver. |
| 635 | `private final double[] offered` | People the staffed beds could have treated this month, before the fee turned anybody away; the builder reads the shortfall next month. |
| 638 | `private final double[] affordable` | Of the people each kind of care would serve, the share whose household could pay its fee. |
| 665 | `private final double[] coverage` | The coverage the month's population step READ for each kind of care, by CareType.ordinal(): the staffed beds over the people, clamped, less the share of those people the fee turned away - the figure the mortality swin... |
| 719 | `private double treatmentFeesAtOne` | What the three care fees would raise at 1x on everybody the beds could take, in today's money. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 39 | 1004 | **type** `public class Healthcare` | The city's healthcare service: what it costs, what it collects, and what it does with the dead. |

### WHAT THE CITY WAS FOUNDED WITH (lines 41-108)

| line | len | member | says |
|---:|---:|---|---|
| 88 | 20 | `public static double foundingCapacity(CareType care)` | Capacity the city has before it builds anything. |

### WHAT PATIENTS PAY (lines 109-167)

| line | len | member | says |
|---:|---:|---|---|
| 161 | 3 | `public void setFeeScale(double scale)` | Sets the multiplier every care fee is charged at this month. |
| 166 | 1 | `public double getFeeScale()` | The multiplier the three care fees are charged at. |

### THE TWO WAYS TO BURY SOMEBODY (lines 168-284)

| line | len | member | says |
|---:|---:|---|---|
| 202 | 11 | `public static double feeFor(CareType care)` | The fee a care type charges, per head or per body. |
| 225 | 11 | `public double feeNow(CareType care)` | The same five fees, at what this city charges TODAY. |
| 243 | 9 | `public double feeAtOne(CareType care)` | The same five, in today's money and at 1x: what a staged scale previews against, so the screen multiplies a fee the service owns rather than deriving one. |

### WHAT CARE DOES TO MORTALITY (lines 285-432)

| line | len | member | says |
|---:|---:|---|---|
| 382 | 10 | `public static double mortalityFactor(AgeBand band, double childcareCoverage, double generalCoverage, double seniorCoverage)` | What this band's death rate is multiplied by, given the city's coverage. |
| 394 | 4 | `public static double mortalityFactor(AgeBand band, double childcareCoverage, double seniorCoverage)` | The two-argument form, for callers that only care about the extremes. |
| 400 | 4 | `private static double swing(double swing, double coverage)` | swing at no coverage, 1 at half, 1/swing at full. |
| 406 | 11 | `public static double[] mortalityFactors(double childcareCoverage, double generalCoverage, double seniorCoverage)` | The whole array, in band order, for PopulationCohorts.advanceMonth(). |
| 425 | 3 | `public static double birthFactor(double childcareCoverage)` | What the birth rate is multiplied by. |
| 429 | 3 | `private static double clamp(double v)` |  |

### the month (lines 433-450)

### carried forward (lines 451-613)

| line | len | member | says |
|---:|---:|---|---|
| 483 | 10 | `public void advanceMonth(double staffedPayroll, double upkeep, double[] served, double deaths, double burialShare, double plots...` | Settles the month. |
| 505 | 7 | `public void advanceMonth(double staffedPayroll, double upkeep, double[] offered, double[] affordable, double deaths, double bur...` | The same month, with the price at the door (2026-09-19). |
| 514 | 58 | `void advanceMonth(double staffedPayroll, double upkeep, double[] offered, double[] affordable, double[] eligible, boolean waive...` | Eligible shares are of all places offered, including those priced out while the waiver is off. |
| 573 | 4 | `private static double feeOn(double[] served, CareType care, double fee)` |  |
| 588 | 25 | `private void settleDeaths(double burialShare, double plotsBuilt, double cremationCapacity)` | Who gets buried, who gets burned, and who gets neither. |

### reading it (lines 614-791)

| line | len | member | says |
|---:|---:|---|---|
| 622 | 1 | `boolean waiverApplied()` |  |
| 625 | 5 | `public double waiverCostAt(double scale)` | Treatment fees the city would cover on this month's places at the proposed scale. |
| 632 | 1 | `public double getWaivedFees()` | Treatment fees covered by the city in the completed month. |
| 639 | 1 | `{ ... }` |  |
| 646 | 3 | `public double getServed(CareType care)` | How many this kind of care actually TREATED this month: the people the beds could take, less the ones the fee turned away (2026-09-19). |
| 651 | 4 | `public double feesFrom(CareType care)` | ...and what they were charged for it - the people who paid, at today's scaled fee. |
| 666 | 1 | `{ ... }` |  |
| 669 | 5 | `public void noteCoverage(double childcare, double general, double senior)` | Game tells the service what coverage the month read, once it has struck it. |
| 681 | 3 | `public double getCoverage(CareType care)` | The coverage the month read for this kind of care - see noteCoverage(): what the beds could do for the people, less whoever the fee turned away. |
| 686 | 3 | `public double getOffered(CareType care)` | How many this kind of care could have treated this month, had everybody been able to pay. |
| 691 | 3 | `public double getAffordability(CareType care)` | Of the people this kind of care would serve, the share whose household could pay the fee. |
| 696 | 3 | `public double getPricedOut(CareType care)` | The people this kind of care had a bed for and turned away at the door for want of the fee. |
| 701 | 7 | `public double getPricedOutTotal()` | ...and all of them, across the three kinds of care. |
| 727 | 1 | `public double fullTreatmentFees()` | What the treatment fees would have come to had everybody the beds could take been able to pay: the bill the households are measured against when they decide whether they can afford care. |
| 730 | 1 | `public double treatmentFeesAtOne()` | The same bill at 1x, whatever the dial says: what a staged scale previews against. |
| 733 | 1 | `public double getFullFees()` | ...and with the funerals, which is the whole bill the households see at full service. |
| 745 | 3 | `public double breakEvenScale()` | The fee scale at which this city's fees would meet its gross cost, with everybody the beds could take paying: gross cost over what the three fees raise at 1x on the people offered care. |
| 750 | 4 | `public double breakEvenScale(boolean waive)` | Fee scale needed to recover the service cost from patients under the selected policy. |
| 755 | 1 | `public double getPayroll()` |  |
| 756 | 1 | `public double getUpkeep()` |  |
| 759 | 1 | `public double getGrossCost()` | Everything the service costs the city before a penny comes back. |
| 761 | 1 | `public double getFees()` |  |
| 762 | 1 | `public double getTreatmentFees()` |  |
| 763 | 1 | `public double getFuneralFees()` |  |
| 772 | 1 | `public double getNetCost()` | The line that belongs on the city's expenditure list. |
| 775 | 4 | `public double getCostRecovery()` | Share of the gross cost the fees cover. |
| 780 | 1 | `public double getDeaths()` |  |
| 781 | 1 | `public double getBurials()` |  |
| 782 | 1 | `public double getCremations()` |  |
| 783 | 1 | `public double getPlotsUsed()` |  |
| 786 | 1 | `public double getUnburied()` | The dead the city has nowhere to put. |
| 788 | 3 | `public static double plotsRemaining(double plotsBuilt, double plotsUsed)` |  |

### DEATH CARE AS A UTILITY (lines 792-886)

| line | len | member | says |
|---:|---:|---|---|
| 811 | 5 | `public double getDeathCareRatio()` | How much of this month's demand the city actually dealt with. |
| 818 | 3 | `public double getCremationUtilisation()` | Share of the crematoria's monthly throughput that was used. |
| 823 | 3 | `public double getPlotUtilisation()` | Share of every plot ever built that is now occupied. |
| 827 | 1 | `public double getPlotsBuilt()` |  |
| 828 | 1 | `public double getCremationCapacity()` |  |
| 847 | 1 | `public boolean isOverwhelmed()` | True when the city dealt with fewer people than died. |
| 856 | 5 | `public boolean isStrained()` | True while there is still room and not much of it. |
| 869 | 6 | `public String getStatus()` | One line for the panel, in the grid's own vocabulary. |
| 882 | 4 | `public double monthsOfPlotsLeft(double plotsBuilt)` | Months of burials the city's remaining plots will take at this rate. |

### saving (lines 887-1042)

| line | len | member | says |
|---:|---:|---|---|
| 896 | 10 | `public double[] getAccessState()` | The month's access to care, offered then affordable for each kind of living care. |
| 908 | 9 | `public boolean restoreAccessState(double[] state)` | Restore the carried access figures whole; absent or malformed data leaves them alone. |
| 928 | 27 | `public double[] getState()` | The state, in order. |
| 976 | 43 | `public boolean restore(double[] state)` | Refused whole on a length mismatch, per the standing rule - the shapes from before the full-service bill and before the coverages (both 2026-09-19) and before the served counts (0.7.46) are the exceptions, and each re... |
| 1021 | 10 | `public void redenominate(double scale)` | The healthcare fees and this month's bill, in the new unit. |
| 1034 | 7 | `public void seedConstants(double unit)` | Re-seeds the money CONSTANTS at a given unit - since 0.7.42 the unit over the expected price level they are struck at, every month (Game.restrikeMoneyConstants()). |

