# DiscoveryCheck.java - 1,397 lines · 45 methods · 4 constants · harnesses

`ham/citybuildersim/DiscoveryCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The city finds discoveries of its own, and a discovery found here is known here from the month it was found (R3, slice A: Research, and the
> seam in Recipe, Equipment, BuildingsTemplate, Recipes and EquipmentFit; docs/studies/research-design.md 1.8, 5.1, 5.2, 6.3).
> 
> WHY. Research is a mechanism and not a chance (5.2: "Nothing multiplies a chance"), so every claim about it is a statement about a month: a post
> costs this, a problem is open in that month and not the one before, a pile reached its size in the first month it could. A wrong dial or a step
> out of order moves a find by a year and no assertion elsewhere would see it, and the seam is the part a played city can get wrong silently
> (a recipe known in a month it should not be). So the figures are held to the study's, the rules to the study's model, the step to its
> invariants over whole runs, and the seam to "equal to history's in every city that found nothing".
> 
> What this has to prove:
> 
>   1. THE POST'S COST. Each field's post at today's wages is the study's D$ 18.2k, 23.8k, 12.2k and 16.0k, and at the game's wages it moves with
>      them; a wage that is not there or not a number gives no cost.
>   2. FACULTY AND ROOM. The five schools' university-band staff, read from buildings.json, split over the fields as the study says (University
>      22, 22, 6, 6; Institute 46; Medical 50; Business 30; Law 34); faculty and room are the dials' share of it; a school that is not one of
>      those hosts none.
>   3. POSTS. Never more than the room or the money buys; a post is the jobs the study says; a post nobody fills costs nothing and has no researcher;
>      the dials refuse what is not an amount.
>   4. THE WATER FILL. An even spread under the caps, a small cap filled and the rest spilt evenly, every cap full leaves the remainder idle, the
>      shares add to the people less the idle, and no problem has less than another unless it is full.
>   5. OPEN PROBLEMS. Not before its science exists, open inside the window, not once known (here or by history's month), not while a need is
>      unknown; the lags are the study's and the law's is the Policy gate's; the minimum years and the team caps are the study's.
>   6. THE HIDDEN SIZE. The same for the same seed and code, equal to the study's model's draw, mean 1 and the dial's spread over 20,000 seeds,
>      different for different codes.
>   7. NO RESEARCHERS, HISTORY'S DATES. Nothing is found and every discovery arrives abroad in history's month, once.
>   8. A FIND. With a great many researchers in a field, discoveries are found here before history's date, never before their science exists or
>      their needs are known, never faster than the team cap allows, in the first month the pile reached the size; and only in that field.
>   9. KNOWN IN THIS CITY. A recipe, a piece and a building whose code was found here is known from that month and history's reading is not; with no
>      research, or an empty one, every reading is history's; the planners' pure cores (canRun, best, judge) and the game layer agree.
>  10. REPRODUCIBLE. The same months, researchers and seed find the same codes in the same months; another seed does not; a run saved, restored
>      and continued finds what the uninterrupted one does; a malformed save entry is skipped.
>  11. A NEW GAME CLEARS IT. Grants, posts, piles and finds are gone after newGame(), the research the new city's own.
> 
> Slice B, the research in the city's month (Game.nextMonth() strikes the posts, getJobs() counts them, advanceDemographics() pays and works them,
> finalUpdateEconomy() settles the treasury's line; DataSave, Inbox; TaxPolicy.bringForward() until OP1); each section plays a village with a University:
> 
>  12. POSTS IN THE LABOUR MARKET. A grant buys the posts Research.posts() says at the strike's wages, never above the room; the city's jobs are
>      the buildings' plus Research.jobs() exactly; with every grant at 0 they are the buildings' alone.
>  13. THE BILL. The month's research payroll and costs are the sums of Research.payroll() and bill() at the month's wages and fill; the treasury's
>      line is a promise and the last of its constants; getExpenses() and the national accounts carry it; the month's money audit closes.
>  14. A CITY FOUNDED THE DEFAULT WAY. No grant, no change (no job, no bill, no notice); a grant buys posts that are paid, and every researcher is idle.
>  15. THE INBOX. A find raises one "found:" notice in its month and an arrival one "abroad:" notice, neither twice, none in the first month.
>  16. A LAW FIND OPENS NO LEVER (OP1; from R3 to OP1 it brought its lever up to four years forward). Every lever's entry key is a law row of
>      the catalogue, on Canada's month, and the row says the find opens nothing; a lever with no key (the policy rate, the Bank) has no row.
>      PolicyOpenCheck 5 finds PL3 in a 1900 city and holds every dial of the policy still.
>  17. THE SAVE. A city with research writes it and a load restores grants, posts, piles, finds, jobs and the bill, and plays on as the city saved;
>      a city with none writes no key.
>  18. A REFORM OF THE MONEY scales the grants and the bill and nothing else of the research.
> 
> R3b (the gate reviews of R3 and R4), on the same villages:
> 
>  19. A SCHOOL ORDERED DEMOLISHED gives no posts the month it closes: the strike follows the demolitions (nextMonth()), so the room it strikes
>      from is the standing schools'; a twin with no order strikes as before.
>  20. THE CITY'S OWN PAYROLL at a new floor counts the research posts (PolicyPreview.cityPayrollAt()), and the landlords' credit check counts every
>      post the city offers, the research posts' jobs included (RealEstate.latentHeadShortfall()), as plan() does.

**Uses:** [Research](Research.md) (221), [Recipes](Recipes.md) (36), [JobType](JobType.md) (30), [BuildingsTemplate](BuildingsTemplate.md) (26), [Game](Game.md) (24), [EquipmentFit](EquipmentFit.md) (17), [TreasuryLine](TreasuryLine.md) (11), [EducationType](EducationType.md) (9), [Notice](Notice.md) (9), [PolicyPreview](PolicyPreview.md) (6), [PayTier](PayTier.md) (5), [Recipe](Recipe.md) (5), [Equipment](Equipment.md) (5), [EconomyManager](EconomyManager.md) (5), [MoneyAudit](MoneyAudit.md) (5), [PolicyDates](PolicyDates.md) (5), [BuildingType](BuildingType.md) (4), [GameFiles](GameFiles.md) (3), [EquipmentCheck](EquipmentCheck.md) (3), [ResearchCatalog](ResearchCatalog.md) (2), [PriceLevel](PriceLevel.md) (2), [BuildingCatalog](BuildingCatalog.md) (2), [BusinessInvestment](BusinessInvestment.md) (2), [FittingCheck](FittingCheck.md) (2), [Founding](Founding.md) (2), [BuildingManager](BuildingManager.md) (2), [Good](Good.md) (1), [MaterialsCheck](MaterialsCheck.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [NationalAccounts](NationalAccounts.md) (1)... and 5 more

**Used by (6):** [DriverlessTruckCheck](DriverlessTruckCheck.md), [FieldOperatorsCheck](FieldOperatorsCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PrizeCheck](PrizeCheck.md), [ResearchViewCheck](ResearchViewCheck.md)

## Sections

| line | section |
|---:|---|
| 104 | · the specification, typed from the study |
| 181 | 1. the post's cost |
| 221 | 2. faculty and room |
| 280 | 3. posts |
| 369 | 4. the water fill |
| 425 | 5. open problems |
| 502 | 6. the hidden size |
| 537 | 7. no researchers: history's dates |
| 576 | 8. a find, 9. known in this city |
| 782 | 10. reproducible |
| 835 | 11. a new game clears it |
| 872 | R3 SLICE B: THE RESEARCH IN THE CITY'S MONTH (sections 12 to 18). A city founded the 1900 way, a University (and a La... |
| 959 | 12. the posts are jobs the labour market sees |
| 1009 | 13. the bill |
| 1070 | 14. a city founded the default way |
| 1121 | 15. the inbox |
| 1173 | 16. a law find opens no lever |
| 1192 | 17. the save |
| 1257 | 18. a reform of the money |
| 1287 | 19. a school ordered demolished (R3b) |
| 1322 | 20. the city's own payroll and the heads it houses (R3b) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 107 | `DiscoveryCheck.STUDY_POST` | `new EnumMap<>(Map.of(Field.ENGINEERING, 18.2, Field.MEDICINE, 23.8, Field.BUS...` | research-design 1.8: a post's cost at today's wages, D$ thousands a month, as the study prints it to a tenth (business's 12.25 is printed 12.2). |
| 110 | `DiscoveryCheck.STUDY_ROUNDING` | `0.06` | How far from the study's figure a post may be: the study's rounding to a tenth. |
| 113 | `DiscoveryCheck.STUDY_LAG_YEARS` | `new EnumMap<>(Map.of(Field.ENGINEERING, 7, Field.MEDICINE, 9, Field.BUSINESS,...` | research-design 1.8: how many years before history's date the science exists. |
| 115 | `DiscoveryCheck.CAT` | `ResearchCatalog.get()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 78 | `static int fails` |  |
| 79 | `static int passes` |  |
| 96 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 76 | 1322 | **type** `public class DiscoveryCheck` | The city finds discoveries of its own, and a discovery found here is known here from the month it was found (R3, slice A: Research, and the seam in Recipe, Equipment, BuildingsTemplate, Recipes and EquipmentFit; docs/... |
| 81 | 4 | `static void check(String label, boolean ok)` |  |
| 87 | 4 | `static void check(String label, boolean ok, String found)` | The same, with what was found printed under a failure. |
| 92 | 3 | `static void near(String label, double actual, double expected, double tolerance)` |  |
| 98 | 5 | `static void quietly(Runnable r)` |  |

### the specification, typed from the study (lines 104-180)

| line | len | member | says |
|---:|---:|---|---|
| 117 | 1 | `static Entry of(String code)` |  |
| 119 | 5 | `static int lastWorldMonth()` |  |
| 125 | 4 | `static BuildingsTemplate byName(List<BuildingsTemplate> templates, String name)` |  |
| 130 | 4 | `static BuildingsTemplate byId(List<BuildingsTemplate> templates, int id)` |  |
| 136 | 5 | `static double[] wages(boolean today)` | The wages by JobType ordinal: today's (before the founding's price level) or the game's (PayTier.getMonthlyWage()). |
| 143 | 5 | `static double[] staffOf(BuildingsTemplate t)` | A school's university-band staff by JobType ordinal, as buildings.json gives its jobs. |
| 150 | 5 | `static double universityStaff(double[] staff)` | All of a school's university-band staff (the job types Research.servedBy() gives a field). |
| 156 | 24 | `public static void main(String[] args) throws Exception` |  |

### 1. the post's cost (lines 181-220)

| line | len | member | says |
|---:|---:|---|---|
| 183 | 37 | `static void sectionOne()` |  |

### 2. faculty and room (lines 221-279)

| line | len | member | says |
|---:|---:|---|---|
| 223 | 56 | `static void sectionTwo()` |  |

### 3. posts (lines 280-368)

| line | len | member | says |
|---:|---:|---|---|
| 282 | 86 | `static void sectionThree()` |  |

### 4. the water fill (lines 369-424)

| line | len | member | says |
|---:|---:|---|---|
| 371 | 5 | `static boolean sameShares(Research.Fill fill, double...expected)` |  |
| 377 | 47 | `static void sectionFour()` |  |

### 5. open problems (lines 425-501)

| line | len | member | says |
|---:|---:|---|---|
| 427 | 74 | `static void sectionFive()` |  |

### 6. the hidden size (lines 502-536)

| line | len | member | says |
|---:|---:|---|---|
| 505 | 3 | `static void spot(String label, long seed, String code, double expected)` | hiddenSize()'s size over the work, from the study's model: research_model.py hidden_size(seed, id) with id the code's Java hash, computed there. |
| 509 | 27 | `static void sectionSix()` |  |

### 7. no researchers: history's dates (lines 537-575)

| line | len | member | says |
|---:|---:|---|---|
| 539 | 36 | `static void sectionSeven()` |  |

### 8. a find, 9. known in this city (lines 576-781)

| line | len | member | says |
|---:|---:|---|---|
| 579 | 1 | **type** `record Run(Research research, List<String> faults)` | One field staffed with a great many researchers from month 1 to the month after history's last: the Research, and everything that went wrong. |
| 581 | 35 | `static Run run(long seed, Field field, double people)` |  |
| 618 | 9 | `static Set<String> carried(List<BuildingsTemplate> shipped, boolean recipes, boolean equipment, boolean buildings)` | Whether a code is carried as a "since" by a recipe, a piece of equipment or a building of the shipped file. |
| 628 | 153 | `static void sectionEightAndNine()` |  |

### 10. reproducible (lines 782-834)

| line | len | member | says |
|---:|---:|---|---|
| 784 | 50 | `static void sectionTen()` |  |

### 11. a new game clears it (lines 835-871)

| line | len | member | says |
|---:|---:|---|---|
| 837 | 34 | `static void sectionEleven()` |  |

### R3 SLICE B: THE RESEARCH IN THE CITY'S MONTH (sections 12 to 18). A city founded the 1900 way, a University (and a La... (lines 872-958)

| line | len | member | says |
|---:|---:|---|---|
| 878 | 3 | `static void play(Game g, int months)` | One press of the clock, quietly (the player's button: the auto-builder's pass first). |
| 883 | 12 | `static Game cityWithSchools(String label, boolean the1900Way, boolean lawSchool)` | A village (FittingCheck.village) with a University standing, and a Law School if asked, and the staff handed; founded the 1900 way or the default way. |
| 897 | 9 | `static EnumMap<Field, Double> roomOf(Game g)` | The posts the standing schools and the founding faculty (EDU2) have room for in each field, written from each stack's template and quantity (Research.staffByField(), Research.room()). |
| 908 | 7 | `static EnumMap<Field, Double> foundingRoomOf(Game g)` | The posts the founding faculty alone have room for: their university-band staff, split as a University's (EDU2). |
| 917 | 5 | `static List<Notice> noticesKeyed(Game g, String prefix)` | The notices in a city's inbox whose key starts as given, in the order raised. |
| 924 | 3 | `static boolean same(long[] a, long[] b)` | Whether two long arrays are equal, entry by entry. |
| 929 | 4 | `static boolean noPosts(Research r)` | Whether a research holds no post in any field (it may hold work piled and finds: the faculty of a school research with no grant at all). |
| 935 | 5 | `static long[] plus(long[] buildings, long[] posts)` | The buildings' jobs plus the research posts' of a field, by JobType ordinal: what the labour market is to see. |
| 942 | 8 | `static double[] billOf(Research research, double[] wages, double[] fill)` | The money bill of a research the way the model prices it: the sums of Research.payroll() and Research.bill() over the fields at the wages and fill. |
| 952 | 6 | `static void pileJustUnder(Game g, Entry e)` | Sets a pile just under the size of an entry in a city's research (and keeps the rest), so that one month of researchers in its field finds it. |

### 12. the posts are jobs the labour market sees (lines 959-1008)

| line | len | member | says |
|---:|---:|---|---|
| 961 | 47 | `static void sectionTwelve()` |  |

### 13. the bill (lines 1009-1069)

| line | len | member | says |
|---:|---:|---|---|
| 1011 | 58 | `static void sectionThirteen()` |  |

### 14. a city founded the default way (lines 1070-1120)

| line | len | member | says |
|---:|---:|---|---|
| 1072 | 48 | `static void sectionFourteen()` |  |

### 15. the inbox (lines 1121-1172)

| line | len | member | says |
|---:|---:|---|---|
| 1123 | 49 | `static void sectionFifteen()` |  |

### 16. a law find opens no lever (lines 1173-1191)

| line | len | member | says |
|---:|---:|---|---|
| 1175 | 16 | `static void sectionSixteen()` |  |

### 17. the save (lines 1192-1256)

| line | len | member | says |
|---:|---:|---|---|
| 1194 | 62 | `static void sectionSeventeen() throws Exception` |  |

### 18. a reform of the money (lines 1257-1286)

| line | len | member | says |
|---:|---:|---|---|
| 1259 | 27 | `static void sectionEighteen()` |  |

### 19. a school ordered demolished (R3b) (lines 1287-1321)

| line | len | member | says |
|---:|---:|---|---|
| 1289 | 32 | `static void sectionNineteen()` |  |

### 20. the city's own payroll and the heads it houses (R3b) (lines 1322-1397)

| line | len | member | says |
|---:|---:|---|---|
| 1324 | 73 | `static void sectionTwenty()` |  |

