# CausesOfDeath.java - 1,249 lines · 58 methods · 59 constants · model

`ham/citybuildersim/CausesOfDeath.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

> The causes of death of 1900, and how history and the city take them away.
> 
> WHY. The game's deaths had no causes. A city founded in 1900 lost its
> adults at AgeBand's 0.225% a year, roughly a third of what Canada lost in
> 1901, and its babies and children died only by childcare's swing
> (Healthcare.CHILDCARE_SWING); typhoid, the summer diarrhoea, the childhood
> outbreaks, TB, mothers at home births, pneumonia and the 1918 influenza were
> nowhere. So the catalogue of discoveries (R2: chlorination, the toxoid,
> sulfa, streptomycin, penicillin) had nothing to act on. Seven causes now
> each carry a death rate by band, and history and the city move them. See
> docs/queue/R0b-notes.md and docs/studies/research-1900.md, 2.7.
> 
> NOBODY DIES HERE EITHER. Like Sickness, this class says how likely each band
> is to die of each cause this month and remembers the dead it is told were
> booked; PopulationCohorts does the dying, off the same opening balance as the
> band's own rate, illness and violence (a fourth competing risk).
> 
> THE CAUSES ADD, EXCEPT WHERE THE SWING ALREADY HOLDS THEM. For teenagers,
> adults, seniors and elders the rate in AgeBand is today's, so the causes of
> 1900 are on top of it. For babies and children, whose unserved rate
> childcare's swing already sets at 1900's level, the causes SPLIT the swing's
> excess deaths (the rate above today's): each takes its 1900 share, history
> and the city move its part, and the factor the band keeps (keptFactor) is
> what the causes do not name. At 1900 conditions a baby's total is unchanged.
> 
> HISTORY IS THE PATH, THE CITY ONLY RAISES IT (R0b call 3). Each cause follows
> Canada's observed rate on its dates, each step named by the catalogue row
> that will later be the city's find; water short, hunger and no general care
> lift a cause above that path and never below it. Every cause runs to zero by
> 1980 (est.), so a city past it dies as AgeBand says it does today.
> 
> TODAY'S CAUSES ARE NAMED SHARES OF THE BASE (MED2, docs/studies/health.md
> 3.1). WHY: after 1980 every death came from AgeBand's base with no cause
> named, and the base was today's rate in every year from 1900, so heart
> disease's 1950s and cancer's 1988 were in the game unnamed and flat, and no
> row could move them. Heart disease, stroke, cancer, diabetes and kidney
> failure now each name Canada's 2024 rate in a band as a share of the band's
> base, and each carries a history factor H (its age-standardized rate in a
> year over today's), which moves the base by baseFactor(): 1 + the sum of
> share x (H x ahead() - 1), exactly 1 from 2024 on and for the bands the swing
> sets. Pneumonia, TB and children's diarrhoea name today's level the same way
> with H = 1 (R6-G-K call 2): their history is R0b's excess above. The base's
> dead are named by book(): each share of them, and the rest unnamed, "other
> causes", summing to the base by band.

**Uses:** [AgeBand](AgeBand.md) (25), [CityCalendar](CityCalendar.md) (8), [Health](Health.md) (7), [MedicalRows](MedicalRows.md) (6), [CareType](CareType.md) (1), [Healthcare](Healthcare.md) (1), [PopulationCohorts](PopulationCohorts.md) (1), [Sickness](Sickness.md) (1)

**Used by (11):** [CausesOfDeathCheck](CausesOfDeathCheck.md), [Game](Game.md), [Health](Health.md), [Inbox](Inbox.md), [LongPlaytest](LongPlaytest.md), [MedicineCheck](MedicineCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [ServicesScreen](ServicesScreen.md), [SicknessCheck](SicknessCheck.md)

## Sections

| line | section |
|---:|---|
| 88 | 1900's NUMBERS - all-ages rates, and who they fall on |
| 163 | SEASONS - each averages exactly 1 over a year |
| 179 | OUTBREAKS - Health's, the same ones |
| 213 | THE CITY'S CONDITIONS - est., each multiplies a cause above history's path |
| 240 | HISTORY - Canada's observed rates, as a factor of the 1900 rate |
| 339 | THE MEDICAL ROWS' STEPS (R2f) - history's, brought forward by a find |
| 445 | RATES AND SPLITS - what a cause was in 1900, band by band |
| 543 | TODAY'S CAUSES (MED2) - named shares of the base, with history's factor |
| 835 | · state |
| 880 | · the month |
| 1038 | · reading it |
| 1089 | · what belongs to the era (UX9, 2026-12-01) |
| 1162 | · saving |

## Enum constants

| line | constant | says |
|---:|---|---|
| 55 | `CausesOfDeath.Cause.TYPHOID` |  |
| 56 | `CausesOfDeath.Cause.DIARRHOEA` |  |
| 57 | `CausesOfDeath.Cause.OUTBREAK` |  |
| 58 | `CausesOfDeath.Cause.TB` |  |
| 59 | `CausesOfDeath.Cause.PNEUMONIA` |  |
| 60 | `CausesOfDeath.Cause.CHILDBIRTH` |  |
| 61 | `CausesOfDeath.Cause.INFLUENZA` |  |
| 62 | `CausesOfDeath.Cause.HEART` |  |
| 63 | `CausesOfDeath.Cause.STROKE` |  |
| 64 | `CausesOfDeath.Cause.CANCER` |  |
| 65 | `CausesOfDeath.Cause.DIABETES` |  |
| 66 | `CausesOfDeath.Cause.KIDNEY` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 78 | `CausesOfDeath.CAUSES` | `Cause.values()` |  |
| 79 | `CausesOfDeath.BANDS` | `AgeBand.values()` |  |
| 82 | `CausesOfDeath.OF_1900` | `List.of(Cause.TYPHOID, Cause.DIARRHOEA, Cause.OUTBREAK, Cause.TB, Cause.PNEUM...` | The causes of 1900 (R0b), in the enum's order. |
| 86 | `CausesOfDeath.TODAYS` | `List.of(Cause.HEART, Cause.STROKE, Cause.CANCER, Cause.DIABETES, Cause.KIDNEY)` | Today's causes (MED2), in the enum's order. |
| 96 | `CausesOfDeath.PEOPLE_1901` | `{.143,.154,.102,.566,.032,.003 }` | Canada's 1901 people by band, in band order (est., from the census's five-year groups); it turns an all-ages rate into a band's. |
| 107 | `CausesOfDeath.RATE_1900` | `{ 40.8, 155, 82, 180, 202, 0, 0, 0, 0, 0, 0, 0 }` | The 1900 death rate of each cause, per 100,000 people a year, all ages. |
| 114 | `CausesOfDeath.DEATH_SHARE` | `{ {.03,.12,.12,.68,.05, 0 }, {.85,.02, 0,.05,.06,.02 }, {.65,.32,.03, 0, 0, 0...` | The share of each cause's deaths that falls on each band, in band order (est.; each 1900 cause's row sums to 1, today's five have none): who died of it in 1900, judged from each disease's age pattern. |
| 133 | `CausesOfDeath.MOTHERS_1900` | `4.7` | Mothers dying in childbirth per 1,000 live births in 1900: Canada 1921's 4.7, the first figure there is, held back to 1900 [SC-B51]. |
| 136 | `CausesOfDeath.INFLUENZA_DEATHS` | `.006` | The 1918 influenza killed .6% of the people: about 50,000 Canadians [FLU-W]. |
| 139 | `CausesOfDeath.INFLUENZA_SICK` | `.25` | A quarter of the people were ill in the 1918 influenza (est.). |
| 142 | `CausesOfDeath.INFLUENZA_FIRST` | `monthOf(1918, 10)` | The first month of the influenza: October 1918. |
| 145 | `CausesOfDeath.INFLUENZA_LAST` | `monthOf(1920, 3)` | The last month of the influenza: March 1920, its third wave. |
| 154 | `CausesOfDeath.FLU_MONTHS` | `{ monthOf(1918, 10), monthOf(1918, 11), monthOf(1918, 12), monthOf(1919, 1), ...` | The three waves: October-December 1918 (.35, .35, .10 of the dead and the sick), January-April 1919 (.03 each), January-March 1920 (.08 between them). |
| 159 | `CausesOfDeath.FLU_SHARES` | `{.35,.35,.10,.03,.03,.03,.03,.08 / 3,.08 / 3,.08 / 3 }` |  |
| 168 | `CausesOfDeath.DIARRHOEA_SUMMER` | `2.5` | Summer diarrhoea in July, August and September is two and a half times a mean month's. |
| 171 | `CausesOfDeath.DIARRHOEA_REST` | `(12 - 3 * DIARRHOEA_SUMMER) / 9` | ...and in the other nine months, what makes the year average 1. |
| 174 | `CausesOfDeath.PNEUMONIA_WINTER` | `1.6` | Pneumonia in December, January, February and March is one and six-tenths a mean month's. |
| 177 | `CausesOfDeath.PNEUMONIA_REST` | `(12 - 4 * PNEUMONIA_WINTER) / 8` | ...and in the other eight months, what makes the year average 1. |
| 194 | `CausesOfDeath.OUTBREAK_MEAN_SEVERITY` | `meanOutbreakSeverity()` | The long-run mean of Health's unmitigated outbreakSeverity, so that the childhood outbreaks' rate, which is 1900's on average, rises and falls with the outbreaks the city actually has. |
| 218 | `CausesOfDeath.TB_HUNGER` | `2.0` | TB is 1 + 2 x the hungry share higher: hunger is what lets it take hold (est.). |
| 221 | `CausesOfDeath.DIARRHOEA_HUNGER` | `1.0` | Summer diarrhoea is 1 + 1 x the hungry share higher (est.). |
| 228 | `CausesOfDeath.UNCARED` | `.5` | TB, pneumonia and childbirth are 1 + .5 x the share with no general care higher (est.), for teenagers and over: babies' and children's care is childcare's, "one care type per band" (Healthcare). |
| 231 | `CausesOfDeath.CONDITION_CAP` | `3.0` | All the multipliers on one cause together never come to more than this (est.). |
| 238 | `CausesOfDeath.MAX_SPLIT` | `.9` | The splitting bands' causes never name more than this share of the swing's excess (est.): the children's shares sum to about 1.05 at the game's own rates, and a cause cannot take more than the swing holds. |
| 246 | `CausesOfDeath.KNOTS` | `{ { { 1900, 1 }, { 1910, 1 }, { 1915, 1 / 40.8 }, { 1950,.5 / 40.8 }, { 1980,...` | Each cause's knots: {decimal year, factor of the 1900 rate}. |
| 358 | `CausesOfDeath.MILK_TB` | `.85` | Pasteurised milk (PM1) leaves TB at this factor: about 15% of TB cases came from dairy, c.1900 [MOH-MILK]. |
| 361 | `CausesOfDeath.MILK_FROM` | `1914 + 5 / 12.0` | The milk's step starts in history at Toronto's by-law, June 1914 [TOR-MILK]... |
| 364 | `CausesOfDeath.MILK_YEARS` | `1` | ...and takes this many years, a city's milk being pasteurised within a year of its by-law (est.). |
| 372 | `CausesOfDeath.TOXOID_OUTBREAK` | `1 -.9 * 40.3 / RATE_1900 [ Cause.OUTBREAK.ordinal() ]` | The diphtheria toxoid (PM3) leaves the childhood outbreaks at this factor: diphtheria killed 40.3 per 100,000 in the US in 1900 [MMWR99], of the outbreaks' RATE_1900, and three doses cut its cases at least 90% (Toront... |
| 375 | `CausesOfDeath.TOXOID_FROM` | `1925 + 8 / 12.0` | The toxoid's step starts in history with Connaught's trials, September 1925 [CON-D]... |
| 378 | `CausesOfDeath.TOXOID_YEARS` | `1931 - TOXOID_FROM` | ...and ends with Hamilton's 5 cases and no deaths in 1931 [CON-D]. |
| 381 | `CausesOfDeath.SULFA_PNEUMONIA` | `.75` | Sulfa (PM4) leaves pneumonia at this factor: deaths -17% to -32%, US 1937-43, -25% taken [JLS]; the PNEUMONIA knots' 1937 to 1940. |
| 384 | `CausesOfDeath.SULFA_CHILDBIRTH` | `.7` | Sulfa leaves mothers' deaths at this factor: -24% to -36%, -30% taken [JLS]; the CHILDBIRTH knots' 1937 to 1940. |
| 387 | `CausesOfDeath.SULFA_FROM` | `1937` | Sulfa's step starts in history in 1937, when Canada had it [SULF]... |
| 390 | `CausesOfDeath.SULFA_YEARS` | `3` | ...and takes the knots' three years. |
| 393 | `CausesOfDeath.PENICILLIN_CHILDBIRTH` | `2.8 /(5.8 *.7)` | Penicillin (PM5) leaves mothers' deaths at this factor: 2.8 per 1,000 births in 1944 against sulfa's 1940 level [SC-B51]; the CHILDBIRTH knots' 1940 to 1944. |
| 396 | `CausesOfDeath.PENICILLIN_FROM` | `1940` | Penicillin's step starts in history in 1940, the knot before 1944's... |
| 399 | `CausesOfDeath.PENICILLIN_YEARS` | `4` | ...and takes the knots' four years. |
| 402 | `CausesOfDeath.STREPTOMYCIN_TB` | `.26` | Streptomycin (PM6) leaves TB at this factor: deaths within six months 27% to 7% (MRC trial, 1946-48), .26 taken [STREP]; the TB knots' 1948 to 1952. |
| 405 | `CausesOfDeath.STREPTOMYCIN_FROM` | `1948` | Streptomycin's step starts in history in 1948, when Canada had it [R4]... |
| 408 | `CausesOfDeath.STREPTOMYCIN_YEARS` | `4` | ...and takes the knots' four years. |
| 414 | `CausesOfDeath.STEPS` | `List.of(new Step("PM1", Cause.TB, MILK_TB, MILK_FROM, MILK_YEARS), new Step("...` | Every step, in the catalogue's order. |
| 470 | `CausesOfDeath.SPLIT` | `new double [ CAUSES.length ] [ BANDS.length ]` |  |
| 559 | `CausesOfDeath.RATE_2024` | `{ { 0, 0, 0, 0, 0, 0 }, {.123,.012, 0, 0, 0, 0 }, { 0, 0, 0, 0, 0, 0 }, { 0, ...` | Canada's 2024 death rate of each cause in each band, per 100,000 a year, [cause][band] in band order (docs/studies/health.md 3.1 and 3.7; Statistics Canada 13-10-0394-01, 13-10-0392-01 and 13-10-0933-01). |
| 580 | `CausesOfDeath.HEART_H` | `{ { 1900, 2.48 }, { 1910, 3.23 }, { 1920, 3.51 }, { 1930, 4.38 }, { 1940, 5.2...` | Heart disease's history factor, all ages: its age-standardized rate in a year over 2024's 114.5 (health.md 3.2): Canada's own series from 2000 [HD-1], Canada's circulatory ratio 1950-2000 chained onto it [HD-5], the U... |
| 588 | `CausesOfDeath.STROKE_H` | `{ { 1900, 9.02 }, { 1910, 8.81 }, { 1920, 8.81 }, { 1930, 7.53 }, { 1940, 6.5...` | Stroke's, all ages: Canada's 2000/2023 ratio, 2.25, times the US shape before 2000 [HD-1, HD-19] (est.). |
| 599 | `CausesOfDeath.CANCER_H` | `{ { 1900,.789 }, { 1910,.984 }, { 1920, 1.093 }, { 1930, 1.200 }, { 1940, 1.2...` | Cancer's, all ages, over 2024's 172.5 (health.md 3.3): Canada's own series from 2000 [CA-1], Canada's by-sex series 1950-2000 [CA-5], the US shape before [CA-12] (est.). |
| 609 | `CausesOfDeath.DIABETES_TEEN_H` | `{ { 1900, 4.2 /.185 }, { 1921, 4.8 /.185 }, { 1925, 2.9 /.185 }, { 1939, 2.3 ...` | Diabetes's, by band (health.md 3.4): the US registration states' rate at the band's ages over Canada's 2024 rate there before 1940 [DK-9 over DK-2], Canada's age-standardized series from 2000 [DK-1], linear between (e... |
| 613 | `CausesOfDeath.DIABETES_ADULT_H` | `{ { 1900, 2.7 }, { 1921, 4.2 }, { 1939, 4.9 }, { 2000, 32.0 / 16.5 }, { 2002,...` |  |
| 617 | `CausesOfDeath.DIABETES_SENIOR_H` | `{ { 1900, 1.1 }, { 1921, 2.0 }, { 1939, 3.5 }, { 2000, 32.0 / 16.5 }, { 2002,...` |  |
| 621 | `CausesOfDeath.DIABETES_ELDER_H` | `{ { 1900,.21 }, { 1921,.59 }, { 1939,.90 }, { 2000, 32.0 / 16.5 }, { 2002, 35...` |  |
| 627 | `CausesOfDeath.KIDNEY_H` | `{ { 2000, 15.5 / 9.9 }, { 2010, 14.0 / 9.9 }, { 2011, 11.6 / 9.9 }, { 2024, 1...` | Kidney failure's: Canada's own series from 2000 over 2024's 9.9, held at 2000's before it [DK-1] (est.: the old nephritis bin is in heart disease's and stroke's H already). |
| 661 | `CausesOfDeath.ELDER_EXCESS_1981` | `0` | ...in 1981 none, the fit (the floor), held to 2024... |
| 664 | `CausesOfDeath.ELDER_EXCESS_1951` | `0` | ...in 1951 none, the fit (the floor)... |
| 667 | `CausesOfDeath.ELDER_EXCESS_1921` | `0` | ...and in 1921 none, the fit (the floor), held back to 1900. |
| 669 | `CausesOfDeath.ELDER_EXCESS` | `{ { 1921.5, ELDER_EXCESS_1921 }, { 1951.5, ELDER_EXCESS_1951 }, { 1981.5, ELD...` |  |
| 837 | `CausesOfDeath.MONTHS` | `12` |  |
| 1092 | `CausesOfDeath.KILLED` | `.5` | The fewest dead in twelve months that say a cause has killed: half a person, the books being in fractions. |
| 1192 | `CausesOfDeath.BEFORE_MED2` | `7 + 7 + 7 * MONTHS + 1` | A state from before MED2: the seven causes of 1900's last month, totals and ring, and the TB sick. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 68 | `private final String label` |  |
| 840 | `private final double[] lastDeaths` | The dead of each cause booked last month. |
| 843 | `private final double[] totals` | The dead of each cause since the city began. |
| 846 | `private final double[][] ring` | The last twelve months' dead of each cause, one slot to a month, at month % 12. |
| 849 | `private double lastTbSick` | The people sick of TB for a year or more: the long sick of TB, from the month's rates. |
| 852 | `private final double[] lastExcess` | The dead of each cause of 1900 booked last month above today's level: the cohorts' fourth competing risk (R0b). |
| 855 | `private final double[][] lastNamed` | The base's dead each cause named last month, [cause][band] (MED2). |
| 858 | `private final double[] lastRest` | The base's dead no cause named last month, "other causes", by band. |
| 861 | `private final double[] lastBase` | The base's dead last month by band, which the named and the rest split. |
| 874 | `private boolean heldOff` | Held off: no cause kills, and the babies' and children's swing stays whole - the deaths of today, as before R0b. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 51 | 1199 | **type** `public class CausesOfDeath` | The causes of death of 1900, and how history and the city take them away. |
| 54 | 23 | **type** `public enum Cause` | The seven causes of 1900 and today's five (MED2, at the end: saves are indexed by the order), in the order every array here is indexed. |
| 70 | 1 | `Cause(String label)` _(in CausesOfDeath.Cause)_ |  |
| 72 | 1 | `public String label()` _(in CausesOfDeath.Cause)_ |  |
| 75 | 1 | `public boolean isToday()` _(in CausesOfDeath.Cause)_ | One of today's causes (MED2): a named share of the base with a history factor, and no 1900 rate of its own. |

### 1900's NUMBERS - all-ages rates, and who they fall on (lines 88-162)

| line | len | member | says |
|---:|---:|---|---|
| 148 | 3 | `private static int monthOf(int year, int monthOfYear)` | the game month of a calendar month: game month 1 is January 1900 |

### SEASONS - each averages exactly 1 over a year (lines 163-178)

### OUTBREAKS - Health's, the same ones (lines 179-212)

| line | len | member | says |
|---:|---:|---|---|
| 196 | 16 | `private static double meanOutbreakSeverity()` |  |

### THE CITY'S CONDITIONS - est., each multiplies a cause above history's path (lines 213-239)

### HISTORY - Canada's observed rates, as a factor of the 1900 rate (lines 240-338)

| line | len | member | says |
|---:|---:|---|---|
| 304 | 15 | `public static double history(Cause cause, int month)` | A cause's factor of its 1900 rate in a game month: the knots joined in a straight line over the decimal year, 1 before the first, and 0 from 1980 on. |
| 321 | 4 | `public static double influenzaShare(int month)` | The influenza's share of its dead and its sick that fell in this game month: 0 outside its ten. |
| 327 | 3 | `public static double influenzaSick(int month)` | The share of the people sick of the influenza this month: slice 2 puts it on Health's rate. |
| 332 | 6 | `public static double season(Cause cause, int month)` | A cause's season in a game month: its mean is 1 over a year, and it is 1 for every cause without one. |

### THE MEDICAL ROWS' STEPS (R2f) - history's, brought forward by a find (lines 339-444)

| line | len | member | says |
|---:|---:|---|---|
| 411 | 1 | **type** `public record Step(String code, Cause cause, double factor, double from, double years)` | One row's step on one cause: the row's code, the cause, the factor it leaves, and history's ramp (its start, a decimal year, and its length in years). |
| 430 | 14 | `public static double ahead(Cause cause, int month, MedicalRows rows)` | What a city's finds ahead of the world make of a cause's history in a game month: the product over the cause's steps of (1 - (1 - factor) x q) over (1 - (1 - factor) x p), p history's ramp and q the city's, which is h... |

### RATES AND SPLITS - what a cause was in 1900, band by band (lines 445-542)

| line | len | member | says |
|---:|---:|---|---|
| 454 | 5 | `public static double rate1900(Cause cause, AgeBand band)` | A cause's annual chance of killing a person of a band at 1900's rate: the all-ages rate times the band's share of the dead, over the band's share of the people. |
| 461 | 3 | `public static boolean isSwung(AgeBand band)` | True for the bands childcare's swing sets (babies and children): the causes split their excess. |
| 466 | 3 | `private static boolean splits(Cause cause)` | the causes that split the swing's excess: childbirth and the influenza never do |
| 472 | 13 | `static { ... }` |  |
| 493 | 4 | `public static double share(Cause cause, AgeBand band)` | The share of a swung band's swing excess (its mortality above today's) that this cause takes at 1900: the cause's 1900 rate over the excess at the top of the swing, the band's shares scaled down together so they sum t... |
| 499 | 5 | `public static double split(AgeBand band)` | The share of a swung band's excess the causes name together; 0 for any other band. |
| 510 | 4 | `public static double keptFactor(AgeBand band, double f)` | The mortality factor the band keeps once the causes have taken their part of the swing: f less the causes' share of the excess above 1. |
| 522 | 9 | `public static double conditions(Cause cause, AgeBand band, double hungry, double generalCoverage)` | What the city's conditions make of a cause: hunger for TB and summer diarrhoea, and no general care for TB, pneumonia and childbirth in the bands whose care is general care (not the swung ones); the product never more... |
| 533 | 9 | `public static double[] bandTotals(double[][] rates)` | Each band's chance of death, the sum over causes of a [cause][band] array. |

### TODAY'S CAUSES (MED2) - named shares of the base, with history's factor (lines 543-834)

| line | len | member | says |
|---:|---:|---|---|
| 674 | 3 | `private static double decimalYear(int month)` | A game month as a decimal year, January 1900 being 1900.0. |
| 679 | 10 | `private static double along(double[][] knots, double year)` | knots {year, value} joined in a straight line, the first's value before it and the last's after it; never negative |
| 691 | 4 | `public static double todayShare(Cause cause, AgeBand band)` | A cause's rate today in a band as a share of the band's base, AgeBand's annual rate: RATE_2024 over it; 0 where it names none. |
| 697 | 5 | `public static boolean namedToday(Cause cause)` | Whether a cause names a share of today's base in any band: today's five, and pneumonia, TB and children's diarrhoea (MED2). |
| 709 | 19 | `public static double todayHistory(Cause cause, AgeBand band, int month)` | A cause's history factor in a band and game month, H: its rate then over today's, 1 from 2024 on. |
| 735 | 13 | `public static double baseFactor(AgeBand band, int month, MedicalRows rows)` | The factor a band's base takes this month for today's causes' history, health.md 3.1: 1 + the sum over today's five of share x (H x ahead() - 1). |
| 759 | 24 | `public static double[][] namedShares(int month, double[] factor, MedicalRows rows)` | The share of each band's base dead this month that each cause names, [cause][band]. |
| 789 | 15 | `public static double[] restShares(int month, double[] factor, MedicalRows rows)` | The share of each band's base dead this month that no cause names, "other causes", in band order: worked from the shares directly, not as 1 less namedShares(), so that book()'s sum of the two to the base is a check. |
| 810 | 9 | `public static double[] baseDeaths(PopulationCohorts cohorts)` | Each band's dead of its base rate last month, the cohorts' dying less those of illness, violence and the causes of 1900 (PopulationCohorts' own getters, which keep each part's share under the monthly cap). |
| 825 | 9 | `public static double ratePer100k1900(Cause cause)` | A cause's death rate in 1900, per 100,000 people a year, all ages: RATE_1900 for the causes of 1900, and for today's five the model's own, each band's share of today's base times its H in January 1900, over 1901's peo... |

### state (lines 835-879)

| line | len | member | says |
|---:|---:|---|---|
| 876 | 1 | `public void holdOff()` |  |
| 878 | 1 | `public boolean isHeldOff()` |  |

### the month (lines 880-1037)

| line | len | member | says |
|---:|---:|---|---|
| 903 | 6 | `public double[][] rates(int month, double[] people, double[] mortalityFactor, double pipedWater, double hungry, double generalC...` | Each cause's MONTHLY chance of death in each band this month, [cause][band]: a rate to hand PopulationCohorts as a competing risk. |
| 915 | 58 | `public double[][] rates(int month, double[] people, double[] mortalityFactor, double pipedWater, double hungry, double generalC...` | The same, with the medical rows the city found ahead of the world (R2f): each cause's history times ahead(), which is 1 exactly, and not applied, where the city found none of its rows ahead. |
| 982 | 3 | `public void book(int month, double[][] rates, double[] causeDeathsByBand)` | Books the month's dead by cause. |
| 997 | 40 | `public void book(int month, double[][] rates, double[] causeDeathsByBand, double[] baseDeathsByBand, double[] factor, MedicalRo...` | Books the month's dead by cause, the base's named too (MED2): the causes of 1900's excess as above, and each band's base dead split by namedShares() among the causes that name a share of it, the rest unnamed (restShar... |

### reading it (lines 1038-1088)

| line | len | member | says |
|---:|---:|---|---|
| 1041 | 1 | `public double getLastDeaths(Cause cause)` | The dead of one cause booked last month. |
| 1044 | 5 | `public double getLastDeaths()` | The dead of every cause booked last month. |
| 1051 | 5 | `public double getLastExcessDeaths()` | The dead of the causes of 1900 booked last month above today's level: the cohorts' cause dead (R0b's fourth competing risk). |
| 1058 | 1 | `public double getLastExcessDeaths(Cause cause)` | One cause's dead last month above today's level: its part of the cohorts' fourth competing risk. |
| 1061 | 3 | `public double getLastNamed(Cause cause, AgeBand band)` | The base's dead a cause named last month in one band (MED2). |
| 1066 | 1 | `public double getLastRest(AgeBand band)` | The base's dead no cause named last month in one band: "other causes". |
| 1069 | 5 | `public double getLastRest()` | The base's dead no cause named last month, every band. |
| 1076 | 1 | `public double getLastBase(AgeBand band)` | The base's dead last month in one band, which the named and the rest split. |
| 1079 | 6 | `public double getYearDeaths(Cause cause)` | The dead of one cause in the last twelve months. |
| 1087 | 1 | `public double getTotalDeaths(Cause cause)` | The dead of one cause since the city began. |

### what belongs to the era (UX9, 2026-12-01) (lines 1089-1161)

| line | len | member | says |
|---:|---:|---|---|
| 1099 | 3 | `public static boolean canKill(Cause cause, int month)` | Whether a cause can kill in this game month: it names a share of today's base (MED2: today's five, and pneumonia, TB and children's diarrhoea, in every year), or its history's factor is above nought, the influenza onl... |
| 1109 | 4 | `public static boolean killsAboveToday(Cause cause, int month)` | Whether a cause of 1900 can kill above today's level in this game month by its history: its excess, R0b's fourth risk, has a history above nought (the influenza only in its months). |
| 1120 | 6 | `public boolean diseasesOf1900Down(int month)` | Whether the diseases of 1900 are down to today's level in this game month: none can kill above it by its history (which takes each excess to nought by 1980), none did in the last month booked (the unpiped water's typh... |
| 1128 | 5 | `public static List<Cause> of1900StillKilling()` | The causes of 1900 that still kill once they are down: those that name a share of today's base, in the enum's order. |
| 1135 | 1 | `public boolean hasKilled(Cause cause)` | Whether a cause has killed in the last twelve months. |
| 1142 | 5 | `public List<Cause> belonging(int month)` | The causes that belong to this game month's era, in the enum's order: those that have killed in the last twelve months, and those that can kill now. |
| 1149 | 6 | `public List<Cause> killers()` | The causes that killed in the last twelve months, the one that killed most first. |
| 1160 | 1 | `public double getTbSick()` | The people sick of TB for a year or more, as of the last rates() call: the sick of TB's 1900 excess, so none once TB is down to today's level (killsAboveToday); today's TB, named in the base, has no sick of its own here. |

### saving (lines 1162-1249)

| line | len | member | says |
|---:|---:|---|---|
| 1165 | 4 | `private static int stateLength()` | the state's length: last month's dead, the totals, the ring, the TB sick; then (MED2) last month's excess, the named by band, the rest and the base |
| 1177 | 13 | `public double[] getState()` | The state, in order: last month's dead, the totals, the ring (cause by cause), the TB sick; then (MED2) last month's excess of each cause, the base's named dead (cause by cause, band by band), the rest and the base by... |
| 1206 | 24 | `public boolean restore(double[] saved)` | Puts a saved state back. |
| 1231 | 10 | `public void reset()` |  |
| 1242 | 3 | `private static double clean(double v)` |  |
| 1246 | 3 | `private static double clamp01(double v)` |  |

