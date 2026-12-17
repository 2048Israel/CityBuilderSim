# Education.java - 1,302 lines · 77 methods · 22 constants · model

`ham/citybuildersim/Education.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Who the city teaches, what it costs, and why anybody bothers.
> 
> THE PROBLEM THIS SOLVES
> 
> Before schools existed, every skilled worker in the game had arrived from
> somewhere else. The labour market could make a doctor EXPENSIVE and it could
> not make a doctor, so a city's whole skill mix was a function of how many
> strangers it had persuaded to move in - and WageBand.arrivalCeiling() means
> a graduate arrives only where the city is paying over the going rate, and
> even then out of a world with few to spare. A city of eighty thousand cannot
> import two hundred doctors at any price. At some size it has to make its own
> or go without.
> 
> WHAT MAKES A PERSON GET EDUCATED
> 
> Three things, and they answer three different questions. Jerus picked all
> three, and the interesting part is that each one fails differently:
> 
>   CAN THEY GO?     Places. A school seats so many, and a course lasts so
>                    long, so a university of 2,000 seats and a four-year
>                    degree graduates forty a month. This is the cap.
> 
>   WOULD THEY?      The return. Nobody spends four years to earn what they
>                    already earn, so enrolment follows the gap between what
>                    the next band pays and what this one does - which the
>                    labour market is already computing every month for its
>                    own reasons.
> 
>   CAN THEY AFFORD IT?  Tuition against a wage. This is the one that bites,
>                    and it is the reason the subsidy dial exists: at no
>                    subsidy a university education costs a diploma-holder half
>                    their monthly income and almost nobody goes, so a city of
>                    poor unskilled workers CANNOT EDUCATE ITS WAY OUT. That is
>                    a real trap with three different fixes - build schools,
>                    raise wages, or pay the tuition - and it is the most
>                    interesting thing on this page.
> 
>                    That is the founding calibration, struck against the
>                    wages before the rebalance; against today's the
>                    founding price mostly lets them through. Since
>                    2026-09-21 the price is the player's own dial
>                    (TaxPolicy.getTuitionScale(), default 1, the founding
>                    table), and around three times it the trap is back as
>                    described - see foundingTuition().
> 
> TWO KINDS OF OUTPUT
> 
> The basic ladder and the colleges raise a person's BAND, which is a level.
> The four professional schools raise nobody's level; they license a job. See
> EducationType - a city with no medical school has graduates and no doctors.
> 
> THE PIPELINE IS ONLY AS WIDE AS ITS NARROWEST STAGE
> 
> Elementary and middle school serve CHILD, high school serves TEEN, and a
> child who never went to middle school does not turn up at high school. So the
> diploma rate is the MINIMUM of the three coverages and not their average: a
> city with elementary places for everybody and one high school produces as
> many diplomas as the high school can seat, and the People screen can say
> which stage is the bottleneck.

**Uses:** [EducationType](EducationType.md) (103), [WageBand](WageBand.md) (14), [LabourMarket](LabourMarket.md) (13), [PopulationCohorts](PopulationCohorts.md) (10), [AgeBand](AgeBand.md) (10), [FoundingSchools](FoundingSchools.md) (6), [TaxPolicy](TaxPolicy.md) (5), [AdultStage](AdultStage.md) (5), [DecisionLog](DecisionLog.md) (5), [JobType](JobType.md) (4), [PopulationManager](PopulationManager.md) (4), [SchoolingLadder](SchoolingLadder.md) (2), [PayTier](PayTier.md) (2), [SchoolAttendance](SchoolAttendance.md) (2), [PriceLevel](PriceLevel.md) (1), [Healthcare](Healthcare.md) (1)

**Used by (27):** [AutoBuildCheck](AutoBuildCheck.md), [BuildAdviceCheck](BuildAdviceCheck.md), [CityNeeds](CityNeeds.md), [EducationCheck](EducationCheck.md), [EssentialWorksCheck](EssentialWorksCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [FoundingSchools](FoundingSchools.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [Game](Game.md), [GovernmentScreen](GovernmentScreen.md), [HistorySave](HistorySave.md), [LongPlaytest](LongPlaytest.md), [MoneyAudit](MoneyAudit.md), [PanelPagesCheck](PanelPagesCheck.md), [PolicyScreen](PolicyScreen.md), [PriceLevelCheck](PriceLevelCheck.md), [PromisesFlow](PromisesFlow.md), [PromisesFlowCheck](PromisesFlowCheck.md), [SaveFileCheck](SaveFileCheck.md), [SchoolAttendance](SchoolAttendance.md), [SchoolAttendanceCheck](SchoolAttendanceCheck.md), [SchoolingLadder](SchoolingLadder.md), [SchoolingLadderCheck](SchoolingLadderCheck.md), [SchoolingPageCheck](SchoolingPageCheck.md), [ServicesScreen](ServicesScreen.md), [SummaryScreen](SummaryScreen.md), [Village1900Check](Village1900Check.md)

## Sections

| line | section |
|---:|---|
| 113 | THE DIAL |
| 130 | WHAT A COURSE COSTS, IN TODAY'S MONEY |
| 310 | THE FOUNDING SCHOOLS (EDU2; FoundingSchools, the endowment) |
| 416 | THE CURVE |
| 459 | STATE |
| 562 | THE MONTH |
| 637 | · · the basic ladder |
| 716 | · · adult study |
| 930 | READING |
| 969 | · the basic stages' ages (EDU3): this month's, NaN until a month has run since the founding or a load |
| 1099 | WHAT THE SCREEN NEEDS TO EXPLAIN AN EMPTY SCHOOL |
| 1176 | SAVE AND RESTORE |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 126 | `Education.DEFAULT_SUBSIDY` | `.60` | What share of tuition the city pays. |
| 176 | `Education.MIN_AFFORDABILITY_WAGE` | `1e-6` | The founding-money floor for the wage that tuition is compared against. |
| 308 | `Education.MAX_BURDEN` | `.60` | The share of a month's wage above which nobody enrols. |
| 341 | `Education.FOUNDING_ELEMENTARY` | `1` | Of today's elementary children, the share at school: all of them. |
| 344 | `Education.FOUNDING_MIDDLE` | `1` | Of today's middle-school children, the share at school: all of them. |
| 347 | `Education.FOUNDING_HIGH` | `.958` | Of today's teens, the share at high school: 95.8%, 16.7 million of the 17.4 million aged 14-17 (NCES Digest 2022, table 201.20, fall 2021). |
| 350 | `Education.FOUNDING_COLLEGE` | `.0050` | Of today's people, the share studying full time at a two-year college: .50%, 1,643,235 of 331.9 million (NCES Digest 2022, table 303.60, fall 2021; 4,682,596 are enrolled). |
| 353 | `Education.FOUNDING_UNIVERSITY` | `.0237` | Of today's people, the share studying full time for a first degree at a four-year institution: 2.37%, 7,856,529 of 331.9 million (NCES Digest 2022, table 303.60, fall 2021; of 13,977,255 enrolled, 2,909,295 study part... |
| 362 | `Education.FOUNDING_ELEMENTARY_1900` | `.719 / SchoolAttendance.COMMON_TODAY * FOUNDING_ELEMENTARY` | Of 1900's elementary children, the share at school, seated as today's town seats all of them (FOUNDING_ELEMENTARY): 71.9% of those aged 5-17 were enrolled in the public schools in 1899-1900 (NCES Digest 2007, table 32... |
| 365 | `Education.FOUNDING_MIDDLE_1900` | `.719 / SchoolAttendance.COMMON_TODAY * FOUNDING_MIDDLE` | Of 1900's children of the middle grades, the share at school: the same, the common school's upper grades teaching them (a junior high of its own came in 1909). |
| 368 | `Education.FOUNDING_HIGH_1900` | `.102` | Of 1900's teens, the share at high school: 10.2%, 630 thousand of the 6,152 thousand aged 14-17 in 1899-1900 (NCES Digest 2022, table 201.20), taught since a stage teaches the year's share of its age (EDU3, SchoolAtte... |
| 371 | `Education.FOUNDING_COLLEGE_1900` | `0` | Of 1900's people, the share with a college place in their town: none; the country's 977 colleges were one for 78,000 people (NCES Digest 2007, table 178). |
| 374 | `Education.FOUNDING_UNIVERSITY_1900` | `0` | Of 1900's people, the share with a university place in their town: none, as for a college. |
| 377 | `Education.FOUNDING_SCIENCE` | `2` | The scientists (UNIV_SCIENCE: engineering and medicine, a half each) of today's founding faculty: two, so that each field has one (a University's 44 for 2,000 places would give the founding's 28 less than one). |
| 380 | `Education.FOUNDING_POLICY` | `2` | The policy staff (UNIV_POLICY: business and law, a half each) of today's founding faculty: two, so that each field has one. |
| 383 | `Education.FOUNDING_SCIENCE_1900` | `2` | The scientists of a 1900 town's faculty: two, an experimental farm's (the Dominion's at Indian Head stood by a town of 768 in 1901 under one superintendent; the second est.). |
| 386 | `Education.FOUNDING_POLICY_1900` | `0` | The policy staff of a 1900 town's faculty: none; no small town then had a school of business or of law. |
| 427 | `Education.RETURN_ELASTICITY` | `1.3` | How hard the pay gap pulls people into a classroom. |
| 430 | `Education.MAX_PARTICIPATION` | `.90` | However good the return, this share of the eligible is the most that go. |
| 448 | `Education.ENROLMENT_RATE` | `1 / 60.0` | What fraction of the willing eligible pool starts a course in any month. |
| 457 | `Education.ELEMENTARY_SHARE` | `4 / 7.0` | Ages 6-10 out of the CHILD band's 6-13. |
| 1228 | `Education.MONTH_FIELDS` | `4` | Scalars appended to the state array on 2026-09-09. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 67 | `private transient TaxPolicy studyTax` | Live city context, never saved: policy and stages already have their own owners (WG3). |
| 68 | `private transient java.util.function.DoubleSupplier studyPolicyRate` |  |
| 69 | `private transient PopulationCohorts studyStages` |  |
| 86 | `private transient java.util.function.ToDoubleFunction<EducationType> attendanceOf` | The share of a basic stage's age who would go this month (EDU3), live and never saved: Game binds it beside the study finance, to SchoolAttendance.at() in a city founded the 1900 way and to one in every other. |
| 104 | `private transient DecisionLog decisions` | Where the player's change to the city's share of tuition is written (DecisionLog, 0.7.23); null for one no city holds. |
| 128 | `private double tuitionSubsidy` |  |
| 173 | `private final double[] tuition` |  |
| 177 | `private double minAffordabilityWage` |  |
| 178 | `private double fallbackWage` |  |
| 199 | `private final double[] tuitionScales` | The player's multiplier on the tuition table, one per school kind by EducationType ordinal (0.7.6), told to the schools by Game every month from TaxPolicy and after a load - a policy, so it is saved there and not here. |
| 463 | `private final double[] graduates` |  |
| 464 | `private final double[] licences` |  |
| 465 | `private final double[] coverage` |  |
| 466 | `private final double[] enrolled` |  |
| 473 | `private final double[] ageHeads` | THE BASIC STAGES' AGES THIS MONTH (EDU3): each stage's heads of its age, and of them the ones who would go at the year's attendance; enrolled[] is who was taught. |
| 474 | `private final double[] attending` |  |
| 482 | `private double tuitionCollected` |  |
| 483 | `private double citySubsidyPaid` |  |
| 484 | `private double payroll` |  |
| 485 | `private double upkeep` |  |
| 497 | `private final double[] feesOf` | THE MONTH BY SCHOOL KIND (0.7.6), for the Schools page's row per kind: the tuition collected from each kind's students - tuitionCollected, split by what was taught, added to by the same line in charge() - and what eac... |
| 498 | `private final double[] costOf` |  |
| 508 | `private double finished` | Adults who came out of a course this month, every course counted once: the gross flow out of the student body, where graduates[] is the net movement between bands. |
| 520 | `private double diplomasThisMonth` | The diplomas the school leavers took this month, gross (0.7.28): the first half of the DIPLOMA movement in graduates[], before the diploma-holders who finished college or university are taken off it (both take diploma... |
| 531 | `private final double[] everGraduated` | Everyone the city has ever put through school, by band. |
| 551 | `private final double[][] inFlight` | THE PIPELINE (2026-09-06). |
| 554 | `private final double[] studying` | Adults currently studying full time, by the band they came FROM. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 64 | 1239 | **type** `public class Education` | Who the city teaches, what it costs, and why anybody bothers. |
| 72 | 6 | `public void setStudyFinance(TaxPolicy tax, java.util.function.DoubleSupplier policyRate, PopulationCohorts stages)` | Game binds these live owners when it constructs Education, including on a load. |
| 80 | 1 | `public void setStudyStages(PopulationCohorts stages)` | Both HS2 adult stages may study; their remaining working lives differ. |
| 89 | 1 | `public void setAttendance(java.util.function.ToDoubleFunction<EducationType> of)` | Game binds the year's attendance when it constructs Education (buildWorld(), which a load keeps). |
| 92 | 4 | `public double attendance(EducationType type)` | The share of a basic stage's age who would take a seat this month, 0 to 1: one for an adult course, and one unbound. |
| 98 | 4 | `public SchoolingLadder.View schoolingLadder(LabourMarket market, AdultStage stage)` | The same pure comparison the ladder page draws, for one adult stage. |
| 107 | 1 | `public void recordTo(DecisionLog log)` | Wires this to its city's decision log (Game.buildWorld()). |
| 109 | 3 | `private void decided(String kind, String label)` |  |

### THE DIAL (lines 113-129)

### WHAT A COURSE COSTS, IN TODAY'S MONEY (lines 130-309)

| line | len | member | says |
|---:|---:|---|---|
| 180 | 4 | `void seedMoneyTolerance(double unit)` |  |
| 185 | 1 | `{ ... }` |  |
| 187 | 5 | `public void seedConstants(double unit)` |  |
| 200 | 1 | `{ ... }` |  |
| 203 | 3 | `public void setTuitionScale(double scale)` | Sets the multiplier every course fee is charged at this month, every kind at once. |
| 208 | 4 | `public void setTuitionScaleOf(EducationType type, double scale)` | Sets one kind's multiplier (0.7.6). |
| 214 | 1 | `public double getTuitionScale()` | The multiplier the tuition table is charged at: the first kind's, which is every kind's until they part (0.7.6). |
| 217 | 3 | `public double getTuitionScaleOf(EducationType type)` | One kind's multiplier (0.7.6). |
| 222 | 3 | `public double feeFor(EducationType type)` | What this city charges for the course today: the founding fee in today's money, at the player's scale for that kind. |
| 227 | 3 | `public double feeAtOne(EducationType type)` | The same fee at a scale of 1 - the founding table in today's money - so a screen can re-strike it at a staged scale. |
| 236 | 3 | `public double studentBodyTuition()` | What the whole adult student body is charged a month at today's price, before the subsidy: each course's students at its own fee. |
| 241 | 7 | `double studentBodyTuition(java.util.function.ToDoubleFunction<EducationType> scaleOf)` | Prices the current student body at the given policy scales without changing the school's rates. |
| 273 | 3 | `public static double foundingTuition(EducationType type)` | Tuition per student per month, before any subsidy. |
| 278 | 14 | `static double todaysTuition(EducationType type)` | The table as it is written, founding thousands a month at today's (2025's) price level; foundingTuition() prices it at the founding's (times PriceLevel.FACTOR, EP1). |

### THE FOUNDING SCHOOLS (EDU2; FoundingSchools, the endowment) (lines 310-415)

| line | len | member | says |
|---:|---:|---|---|
| 389 | 15 | `static double foundingPlaces(FoundingSchools schools, EducationType type)` | One endowment's founding places at a level; BuildingManager reads it times the endowments the city holds (FW9). |
| 406 | 9 | `static double foundingStaff(FoundingSchools schools, JobType type)` | One endowment's founding faculty of a university-band kind. |

### THE CURVE (lines 416-458)

### STATE (lines 459-561)

| line | len | member | says |
|---:|---:|---|---|
| 476 | 5 | `private static double[] nanOfEachType()` |  |
| 556 | 5 | `{ ... }` |  |

### THE MONTH (lines 562-929)

| line | len | member | says |
|---:|---:|---|---|
| 575 | 5 | `public void advanceMonth(double[] places, PopulationCohorts pyramid, PopulationManager people, LabourMarket market, double staf...` | Teaches everybody who can, will, and can afford to go. |
| 586 | 148 | `public void advanceMonth(double[] places, PopulationCohorts pyramid, PopulationManager people, LabourMarket market, double staf...` | month, so the students in flight thin at the same rate as the workforce they came from |
| 736 | 4 | `static double diplomas(double teens, double basic, double afford)` | The school leavers' diplomas a month: the teens ageing out, at the share of them the ladder taught (the year's attendance times its coverage since EDU3), who could afford the high school's fees. |
| 748 | 4 | `public double schoolLeavers(PopulationCohorts pyramid, LabourMarket market)` | The diplomas a month the high schools hand out at the ladder's saved coverage (0.7.51): advanceMonth()'s arithmetic (diplomas()) on these teens and these wages - on saved state, where getNewDiplomas() is this month's ... |
| 754 | 7 | `private void refreshStudying()` | Recounts who is in a lecture theatre, by the band they came from. |
| 763 | 5 | `public double studentBody(EducationType type)` | Everybody part way through this course. |
| 777 | 1 | `public double[] getStudying()` | Adults out of the labour supply this month because they are studying, by the band they hold NOW (the one they enrolled from). |
| 787 | 56 | `private void study(EducationType type, double[] places, double[] workforceByBand, LabourMarket market, PopulationManager people)` | One course, for adults who already have what it asks for. |
| 852 | 5 | `private double participation(EducationType type, LabourMarket market, WageBand from)` | What share of the eligible actually enrol: the return, times the money. |
| 867 | 14 | `private double returnOn(EducationType type, LabourMarket market, WageBand from)` | How much better off somebody is for having done it. |
| 883 | 8 | `private double bandWage(LabourMarket market, WageBand band)` | The best-paid job in a band, which is what a student is aiming at. |
| 901 | 11 | `private double affordability(EducationType type, LabourMarket market, WageBand from)` | What share of people could pay the un-subsidised part out of a month's pay. |
| 914 | 6 | `private void charge(EducationType type, double students)` | Bills the month's tuition, split between the household and the treasury. |
| 921 | 4 | `private static double cover(double have, double need)` |  |
| 926 | 3 | `private static double clamp(double v)` |  |

### READING (lines 930-968)

| line | len | member | says |
|---:|---:|---|---|
| 938 | 1 | `public double[] getGraduates()` | The month's movement between bands: positive where people arrived, negative where they left. |
| 947 | 5 | `public double gainedThisMonth()` | People who gained a qualification this month, at every level (A6, 0.7.46): the positive half of getGraduates(), the sum everGraduated accrues. |
| 954 | 1 | `public double[] getLicences()` | People who became able to hold a gated job this month. |
| 957 | 1 | `public double getNewDiplomas()` | The school leavers' diplomas this month, gross (0.7.28) - see diplomasThisMonth; NaN until a month has run since the founding or a load. |
| 959 | 1 | `public double getCoverage(EducationType type)` |  |
| 960 | 1 | `public double getEnrolled(EducationType type)` |  |
| 963 | 5 | `public double getTotalEnrolled()` | Everyone enrolled, every course together (UX23: Policy › Promises' students row reads it, so no screen sums the courses itself). |

### the basic stages' ages (EDU3): this month's, NaN until a month has run since the founding or a load (lines 969-1098)

| line | len | member | says |
|---:|---:|---|---|
| 972 | 1 | `public double getAgeHeads(EducationType type)` | A basic stage's heads of its age this month: the elementary years' share of the children, the middle years', or the teens. |
| 975 | 1 | `public double getAttending(EducationType type)` | ...of them, the ones the year sends: the age times attendance(). |
| 978 | 1 | `public double getUnseated(EducationType type)` | ...of the ones the year sends, those with no seat (the high school's include those an earlier stage's seats held back). |
| 981 | 1 | `public double getNotAttending(EducationType type)` | ...and those the year does not send: the age less the ones who would go. |
| 984 | 8 | `static double ageOfStage(EducationType type, double children, double teens)` | The heads of a basic stage's age in this pyramid, as advanceMonth() splits the children: the one split, so BuildAdvice and the month cannot disagree. |
| 994 | 4 | `public double basicNeed(EducationType type, PopulationCohorts pyramid)` | The heads a basic stage would seat in this pyramid at this month's attendance (EDU3): what the build advice sizes a school for. |
| 998 | 1 | `public double getTuitionSubsidy()` |  |
| 1000 | 7 | `public void setTuitionSubsidy(double value)` |  |
| 1038 | 1 | `public double getGrossCost()` | What leaves the treasury: staff and buildings. |
| 1039 | 1 | `public double getPayroll()` |  |
| 1040 | 1 | `public double getUpkeep()` |  |
| 1043 | 1 | `public double getSubsidy()` | Fees the city waived. |
| 1046 | 1 | `public double getFees()` | ...and what comes back from the households. |
| 1047 | 1 | `public double getNetCost()` |  |
| 1049 | 4 | `public double getCostRecovery()` |  |
| 1060 | 1 | `public double getCostOf(EducationType type)` | What one kind's standing buildings cost the treasury this month: staffed payroll plus upkeep (0.7.6). |
| 1063 | 1 | `public double getFeesOf(EducationType type)` | The tuition households paid for one kind this month (0.7.6); across the kinds, getFees(). |
| 1072 | 4 | `public void setCostOf(EducationType type, double payroll, double upkeep)` | Hands in one kind's cost for the month: its staffed payroll plus its upkeep, off BuildingManager.getSchoolPayroll() and getSchoolUpkeep(). |
| 1085 | 8 | `public double billedAt(java.util.function.ToDoubleFunction<EducationType> scaleOf)` | What this month's students would be billed at another set of scales, before the subsidy (0.7.6): each kind's enrolled at the founding fee in today's money times the scale asked for it. |
| 1094 | 1 | `public double[] getEverGraduated()` |  |
| 1097 | 1 | `public double getFinished()` | Adults who finished a course this month - the gross flow out of getStudying(). |

### WHAT THE SCREEN NEEDS TO EXPLAIN AN EMPTY SCHOOL (lines 1099-1175)

| line | len | member | says |
|---:|---:|---|---|
| 1111 | 3 | `public double[] cohortsInFlight(EducationType type)` | Everybody part way through this course, cohort by cohort, nearest first. |
| 1116 | 3 | `public double outOfPocket(EducationType type)` | What a household actually pays for a seat, after the subsidy. |
| 1121 | 3 | `public double studyReturn(EducationType type, LabourMarket market)` | How much better off somebody is for doing it - 0 means not worth it. |
| 1126 | 4 | `public double studyReturn(EducationType type, LabourMarket market, AdultStage stage)` | One stage's after-cost gain through the original return curve, with the original cap. |
| 1132 | 3 | `public double studyAffordability(EducationType type, LabourMarket market)` | What share of the eligible could pay the un-subsidised part. |
| 1137 | 3 | `public double willingShare(EducationType type, LabourMarket market)` | The two above, multiplied and capped: who actually enrols. |
| 1147 | 9 | `public double eligibleFor(EducationType type, PopulationManager people)` | The pool this course draws on, before anything else is applied. |
| 1163 | 8 | `public EducationType basicBottleneck()` | Which stage of the basic ladder is holding the rest up. |
| 1172 | 3 | `public double basicCoverage()` |  |

### SAVE AND RESTORE (lines 1176-1302)

| line | len | member | says |
|---:|---:|---|---|
| 1185 | 41 | `public double[] getState()` |  |
| 1236 | 51 | `public void restore(double[] saved)` | Refused whole on a length mismatch, never padded. |
| 1289 | 12 | `public void redenominate(double scale)` | Tuition and this month's bill, in the new unit. |

