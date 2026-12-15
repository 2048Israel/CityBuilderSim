# CausesOfDeath.java - 1,805 lines · 78 methods · 115 constants · model

`ham/citybuildersim/CausesOfDeath.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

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
> 
> POLIO IS A CAUSE OF 1900'S KIND, ON CANADA'S OWN YEARS (MED4,
> docs/studies/health.md 5). WHY: polio's epidemics, 1937's and 1953's, were
> nowhere in the game, and the polio vaccine (M3) moved nothing. It is an
> excess above today's level, as the seven are, but its history is a figure a
> year (polioHistory()), its season July to November, and its deaths move up
> in age from 1926's pattern to 1953's (polioShift()). M3 is its step.

**Uses:** [AgeBand](AgeBand.md) (56), [MedicalRows](MedicalRows.md) (14), [CityCalendar](CityCalendar.md) (10), [Health](Health.md) (7), [KidneyPool](KidneyPool.md) (5), [CareType](CareType.md) (1), [Healthcare](Healthcare.md) (1), [PopulationCohorts](PopulationCohorts.md) (1), [Sickness](Sickness.md) (1)

**Used by (13):** [AlertsCheck](AlertsCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [DialysisCheck](DialysisCheck.md), [Game](Game.md), [Health](Health.md), [Inbox](Inbox.md), [LongPlaytest](LongPlaytest.md), [MedicineCheck](MedicineCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [ServicesScreen](ServicesScreen.md), [SicknessCheck](SicknessCheck.md)

## Sections

| line | section |
|---:|---|
| 96 | 1900's NUMBERS - all-ages rates, and who they fall on |
| 181 | SEASONS - each averages exactly 1 over a year |
| 210 | OUTBREAKS - Health's, the same ones |
| 244 | THE CITY'S CONDITIONS - est., each multiplies a cause above history's path |
| 271 | HISTORY - Canada's observed rates, as a factor of the 1900 rate |
| 374 | POLIO (MED4) - Canada's own years, and the deaths' move up in age |
| 513 | THE MEDICAL ROWS' STEPS (R2f) - history's, brought forward by a find |
| 789 | RATES AND SPLITS - what a cause was in 1900, band by band |
| 908 | TODAY'S CAUSES (MED2) - named shares of the base, with history's factor |
| 1341 | · state |
| 1386 | · the month |
| 1568 | · reading it |
| 1619 | · what belongs to the era (UX9, 2026-12-01) |
| 1692 | · saving |

## Enum constants

| line | constant | says |
|---:|---|---|
| 62 | `CausesOfDeath.Cause.TYPHOID` |  |
| 63 | `CausesOfDeath.Cause.DIARRHOEA` |  |
| 64 | `CausesOfDeath.Cause.OUTBREAK` |  |
| 65 | `CausesOfDeath.Cause.TB` |  |
| 66 | `CausesOfDeath.Cause.PNEUMONIA` |  |
| 67 | `CausesOfDeath.Cause.CHILDBIRTH` |  |
| 68 | `CausesOfDeath.Cause.INFLUENZA` |  |
| 69 | `CausesOfDeath.Cause.HEART` |  |
| 70 | `CausesOfDeath.Cause.STROKE` |  |
| 71 | `CausesOfDeath.Cause.CANCER` |  |
| 72 | `CausesOfDeath.Cause.DIABETES` |  |
| 73 | `CausesOfDeath.Cause.KIDNEY` |  |
| 74 | `CausesOfDeath.Cause.POLIO` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 86 | `CausesOfDeath.CAUSES` | `Cause.values()` |  |
| 87 | `CausesOfDeath.BANDS` | `AgeBand.values()` |  |
| 90 | `CausesOfDeath.OF_1900` | `List.of(Cause.TYPHOID, Cause.DIARRHOEA, Cause.OUTBREAK, Cause.TB, Cause.PNEUM...` | The causes of 1900's kind, each an excess above today's level: R0b's seven and polio (MED4), in the enum's order. |
| 94 | `CausesOfDeath.TODAYS` | `List.of(Cause.HEART, Cause.STROKE, Cause.CANCER, Cause.DIABETES, Cause.KIDNEY)` | Today's causes (MED2), in the enum's order. |
| 104 | `CausesOfDeath.PEOPLE_1901` | `{.143,.154,.102,.566,.032,.003 }` | Canada's 1901 people by band, in band order (est., from the census's five-year groups); it turns an all-ages rate into a band's. |
| 111 | `CausesOfDeath.POLIO_1900` | `.5` | Polio's death rate before Canada's own years begin in 1927, per 100,000 people a year, all ages: the low end of the ordinary years' 0.5 to 2.0 [PO-8] (est., health.md 5). |
| 123 | `CausesOfDeath.RATE_1900` | `{ 40.8, 155, 82, 180, 202, 0, 0, 0, 0, 0, 0, 0, POLIO_1900 }` | The 1900 death rate of each cause, per 100,000 people a year, all ages. |
| 131 | `CausesOfDeath.DEATH_SHARE` | `{ {.03,.12,.12,.68,.05, 0 }, {.85,.02, 0,.05,.06,.02 }, {.65,.32,.03, 0, 0, 0...` | The share of each cause's deaths that falls on each band, in band order (est.; each 1900 cause's row sums to 1, today's five have none): who died of it in 1900, judged from each disease's age pattern. |
| 151 | `CausesOfDeath.MOTHERS_1900` | `4.7` | Mothers dying in childbirth per 1,000 live births in 1900: Canada 1921's 4.7, the first figure there is, held back to 1900 [SC-B51]. |
| 154 | `CausesOfDeath.INFLUENZA_DEATHS` | `.006` | The 1918 influenza killed .6% of the people: about 50,000 Canadians [FLU-W]. |
| 157 | `CausesOfDeath.INFLUENZA_SICK` | `.25` | A quarter of the people were ill in the 1918 influenza (est.). |
| 160 | `CausesOfDeath.INFLUENZA_FIRST` | `monthOf(1918, 10)` | The first month of the influenza: October 1918. |
| 163 | `CausesOfDeath.INFLUENZA_LAST` | `monthOf(1920, 3)` | The last month of the influenza: March 1920, its third wave. |
| 172 | `CausesOfDeath.FLU_MONTHS` | `{ monthOf(1918, 10), monthOf(1918, 11), monthOf(1918, 12), monthOf(1919, 1), ...` | The three waves: October-December 1918 (.35, .35, .10 of the dead and the sick), January-April 1919 (.03 each), January-March 1920 (.08 between them). |
| 177 | `CausesOfDeath.FLU_SHARES` | `{.35,.35,.10,.03,.03,.03,.03,.08 / 3,.08 / 3,.08 / 3 }` |  |
| 186 | `CausesOfDeath.DIARRHOEA_SUMMER` | `2.5` | Summer diarrhoea in July, August and September is two and a half times a mean month's. |
| 189 | `CausesOfDeath.DIARRHOEA_REST` | `(12 - 3 * DIARRHOEA_SUMMER) / 9` | ...and in the other nine months, what makes the year average 1. |
| 192 | `CausesOfDeath.PNEUMONIA_WINTER` | `1.6` | Pneumonia in December, January, February and March is one and six-tenths a mean month's. |
| 195 | `CausesOfDeath.PNEUMONIA_REST` | `(12 - 4 * PNEUMONIA_WINTER) / 8` | ...and in the other eight months, what makes the year average 1. |
| 202 | `CausesOfDeath.POLIO_SEASON_SHARE` | `.938` | Polio's share of a year's deaths that falls from July to November [PO-8]: 93.8% of the cases, 1942-51, in the US divisions on Canada's border, East North Central and New England, each 93.8% [PO-32, Table 9]; no Canadi... |
| 205 | `CausesOfDeath.POLIO_SUMMER` | `12 * POLIO_SEASON_SHARE / 5` | Polio in July, August, September, October and November is this many times a mean month's... |
| 208 | `CausesOfDeath.POLIO_REST` | `(12 - 5 * POLIO_SUMMER) / 7` | ...and in the other seven months, what makes the year average 1. |
| 225 | `CausesOfDeath.OUTBREAK_MEAN_SEVERITY` | `meanOutbreakSeverity()` | The long-run mean of Health's unmitigated outbreakSeverity, so that the childhood outbreaks' rate, which is 1900's on average, rises and falls with the outbreaks the city actually has. |
| 249 | `CausesOfDeath.TB_HUNGER` | `2.0` | TB is 1 + 2 x the hungry share higher: hunger is what lets it take hold (est.). |
| 252 | `CausesOfDeath.DIARRHOEA_HUNGER` | `1.0` | Summer diarrhoea is 1 + 1 x the hungry share higher (est.). |
| 259 | `CausesOfDeath.UNCARED` | `.5` | TB, pneumonia and childbirth are 1 + .5 x the share with no general care higher (est.), for teenagers and over: babies' and children's care is childcare's, "one care type per band" (Healthcare). |
| 262 | `CausesOfDeath.CONDITION_CAP` | `3.0` | All the multipliers on one cause together never come to more than this (est.). |
| 269 | `CausesOfDeath.MAX_SPLIT` | `.9` | The splitting bands' causes never name more than this share of the swing's excess (est.): the children's shares sum to about 1.05 at the game's own rates, and a cause cannot take more than the swing holds. |
| 277 | `CausesOfDeath.KNOTS` | `{ { { 1900, 1 }, { 1910, 1 }, { 1915, 1 / 40.8 }, { 1950,.5 / 40.8 }, { 1980,...` | Each cause's knots: {decimal year, factor of the 1900 rate}. |
| 379 | `CausesOfDeath.POLIO_FIRST_YEAR` | `1927` | The first of Canada's own years of polio; before it the rate is POLIO_1900. |
| 386 | `CausesOfDeath.POLIO_CASES` | `{ 609, 787, 770, 1027, 1342, 956, 255, 520, 363, 978, 3905, 577, 359, 192, 18...` | Canada's polio, a year to a slot from 1927 to 1965 (health.md 5): PHAC's notified cases [PO-1], their rate per 100,000 people [PO-1], and the deaths where the DBS Year Books give them [PO-3 to PO-7], -1 where none was... |
| 392 | `CausesOfDeath.POLIO_CASE_RATE` | `{ 6.39, 8.09, 7.69, 10.07, 12.95, 9.11, 2.40, 4.85, 3.35, 8.94, 35.41, 5.18, ...` |  |
| 398 | `CausesOfDeath.POLIO_DEATHS` | `{ - 1, - 1, - 1, - 1, - 1, - 1, - 1, - 1, - 1, - 1, - 1, - 1, - 1, - 1, - 1, ...` |  |
| 410 | `CausesOfDeath.POLIO_ALL_CASES_TO` | `1948` | The last year PHAC's file counts every notified case: it agrees with Rutty's all-case series to 1946, and from 1949, when paralytic and non-paralytic cases were reported apart, it carries the paralytic only (the sheet... |
| 416 | `CausesOfDeath.POLIO_DEATHS_PER_NOTIFIED` | `481.0 / 8_736` | About one notified case in eighteen died: 481 of 1953's 8,736 cases in all, the Year Book's own pair [PO-3]; a year to POLIO_ALL_CASES_TO with no deaths found takes PHAC's all-case rate times this (est., REV-MED4). |
| 422 | `CausesOfDeath.POLIO_DEATHS_PER_PARALYTIC` | `481.0 / 4_963` | About one paralytic case in ten died: 481 of 1953's 4,963 paralytic cases, the Year Book's own pair [PO-3]; a later year with no deaths found (1949, 1954-56, 1961-62) takes PHAC's paralytic rate times this (est., heal... |
| 448 | `CausesOfDeath.POLIO_UNDER_15_1926` | `.70` | In 1926, 70% of polio's dead were children under fifteen [PO-3]... |
| 451 | `CausesOfDeath.POLIO_UNDER_15_1953` | `.30` | ...in 1953, 30% [PO-3]... |
| 454 | `CausesOfDeath.POLIO_OVER_20_1953` | `.609` | ...and in 1953, 60.9% were over twenty [PO-3]... |
| 457 | `CausesOfDeath.POLIO_OVER_20_1926` | `(1 - POLIO_UNDER_15_1926) * POLIO_OVER_20_1953 /(1 - POLIO_UNDER_15_1953)` | ...and in 1926 the fifteen-and-over split as in 1953 (est.: no figure for 1926 was found). |
| 460 | `CausesOfDeath.POLIO_UNDER_5` | `26` | Texas's 1952 polio deaths: 26% under five [PO-33]... |
| 463 | `CausesOfDeath.POLIO_5_TO_9` | `18` | ...18% at five to nine... |
| 466 | `CausesOfDeath.POLIO_10_TO_14` | `9` | ...and 9% at ten to fourteen: the one split of the under-fifteens' deaths by age found, taken for both years (est.). |
| 469 | `CausesOfDeath.POLIO_OLDEST` | `70` | The over-twenties' deaths are counted to seventy (est.): none was found by age past twenty, and polio took the young and the young adults [PO-2, PO-8]. |
| 472 | `CausesOfDeath.POLIO_AGES_FROM` | `1926, POLIO_AGES_TO = 1953` | The years of the two patterns: 1926's held back to 1900, 1953's held after it, linear between (est., health.md 5). |
| 532 | `CausesOfDeath.MILK_TB` | `.85` | Pasteurised milk (PM1) leaves TB at this factor: about 15% of TB cases came from dairy, c.1900 [MOH-MILK]. |
| 535 | `CausesOfDeath.MILK_FROM` | `1914 + 5 / 12.0` | The milk's step starts in history at Toronto's by-law, June 1914 [TOR-MILK]... |
| 538 | `CausesOfDeath.MILK_YEARS` | `1` | ...and takes this many years, a city's milk being pasteurised within a year of its by-law (est.). |
| 546 | `CausesOfDeath.TOXOID_OUTBREAK` | `1 -.9 * 40.3 / RATE_1900 [ Cause.OUTBREAK.ordinal() ]` | The diphtheria toxoid (PM3) leaves the childhood outbreaks at this factor: diphtheria killed 40.3 per 100,000 in the US in 1900 [MMWR99], of the outbreaks' RATE_1900, and three doses cut its cases at least 90% (Toront... |
| 549 | `CausesOfDeath.TOXOID_FROM` | `1925 + 8 / 12.0` | The toxoid's step starts in history with Connaught's trials, September 1925 [CON-D]... |
| 552 | `CausesOfDeath.TOXOID_YEARS` | `1931 - TOXOID_FROM` | ...and ends with Hamilton's 5 cases and no deaths in 1931 [CON-D]. |
| 555 | `CausesOfDeath.SULFA_PNEUMONIA` | `.75` | Sulfa (PM4) leaves pneumonia at this factor: deaths -17% to -32%, US 1937-43, -25% taken [JLS]; the PNEUMONIA knots' 1937 to 1940. |
| 558 | `CausesOfDeath.SULFA_CHILDBIRTH` | `.7` | Sulfa leaves mothers' deaths at this factor: -24% to -36%, -30% taken [JLS]; the CHILDBIRTH knots' 1937 to 1940. |
| 561 | `CausesOfDeath.SULFA_FROM` | `1937` | Sulfa's step starts in history in 1937, when Canada had it [SULF]... |
| 564 | `CausesOfDeath.SULFA_YEARS` | `3` | ...and takes the knots' three years. |
| 567 | `CausesOfDeath.PENICILLIN_CHILDBIRTH` | `2.8 /(5.8 *.7)` | Penicillin (PM5) leaves mothers' deaths at this factor: 2.8 per 1,000 births in 1944 against sulfa's 1940 level [SC-B51]; the CHILDBIRTH knots' 1940 to 1944. |
| 570 | `CausesOfDeath.PENICILLIN_FROM` | `1940` | Penicillin's step starts in history in 1940, the knot before 1944's... |
| 573 | `CausesOfDeath.PENICILLIN_YEARS` | `4` | ...and takes the knots' four years. |
| 576 | `CausesOfDeath.STREPTOMYCIN_TB` | `.26` | Streptomycin (PM6) leaves TB at this factor: deaths within six months 27% to 7% (MRC trial, 1946-48), .26 taken [STREP]; the TB knots' 1948 to 1952. |
| 579 | `CausesOfDeath.STREPTOMYCIN_FROM` | `1948` | Streptomycin's step starts in history in 1948, when Canada had it [R4]... |
| 582 | `CausesOfDeath.STREPTOMYCIN_YEARS` | `4` | ...and takes the knots' four years. |
| 606 | `CausesOfDeath.ISCHAEMIC_SHARE_2000` | `.77` | The share of heart deaths that were ischaemic heart disease in 2000, c: .77 (HD-1, 2011 standard; health.md 4). |
| 609 | `CausesOfDeath.ATTACK_SHARE_2004` | `.33` | The share of heart deaths that were heart attacks in 2004, a: .36 in 2000 falling to .21 in 2023 (HD-1), about .33 in 2004 (health.md 4). |
| 612 | `CausesOfDeath.ONTARIO_CORONARY_FALL` | `.35` | Ontario's coronary deaths at 25-84 fell 35%, 191 to 125 per 100,000, from 1994 to 2005; the treatments and risk factors below are shares of that fall [HD-24]. |
| 620 | `CausesOfDeath.INSULIN_TEEN` | `2.9 / 5.0` | Insulin (PM2) leaves the teens' diabetes at this factor: the US registration states' rate at 15-24, the ages the teens' H reads, fell from 5.0 in 1922 to 2.9 in 1925, -42% [DK-9]. |
| 623 | `CausesOfDeath.INSULIN_ADULT` | `1 -.15 *.46` | ...and the adults' at this factor (est.): the under-35s, about .15 of the band's diabetes deaths in 1921, fell 46% [DK-9]; the old did not improve (health.md 4). |
| 626 | `CausesOfDeath.INSULIN_FROM` | `1922` | Insulin's step starts in history in January 1922, Leonard Thompson's first injection [DK-15]... |
| 629 | `CausesOfDeath.INSULIN_YEARS` | `3` | ...and takes the three years over which the registration states' rates fell, 1922 to 1925 [DK-9]. |
| 632 | `CausesOfDeath.ANGIOPLASTY_HEART` | `1 -.08 * ONTARIO_CORONARY_FALL * ISCHAEMIC_SHARE_2000` | Angioplasty (M7) leaves heart disease at this factor (est.): the first treatment of a heart attack was 8% of Ontario's fall [HD-24], on the ischaemic share. |
| 635 | `CausesOfDeath.ANGIOPLASTY_FROM` | `1978` | Angioplasty's step starts in history in 1978, the year after Gruentzig's first, September 1977 [HD-41]... |
| 638 | `CausesOfDeath.ANGIOPLASTY_YEARS` | `22` | ...and takes until 2000 (health.md 4). |
| 641 | `CausesOfDeath.STATIN_HEART` | `1 -.23 * ONTARIO_CORONARY_FALL * ISCHAEMIC_SHARE_2000` | Statins (M10) leave heart disease at this factor (est.): cholesterol was 23% of Ontario's fall [HD-24], all of it given to statins though part was diet, on the ischaemic share. |
| 644 | `CausesOfDeath.STATIN_FROM` | `1988` | The statins' step starts in history in 1988, the year after the first (Sep 1987)... |
| 647 | `CausesOfDeath.STATIN_YEARS` | `17` | ...and takes until 2005 (health.md 4). |
| 650 | `CausesOfDeath.SMOKING_BAN_HEART` | `1 -(1 -.83) * ATTACK_SHARE_2004` | The workplace smoking ban (L6) leaves heart disease at this factor (est.): heart-attack admissions at a rate ratio of 0.83 a year after a law, pooled [HD-36], taken for deaths, on the heart-attack share. |
| 657 | `CausesOfDeath.SMOKING_BAN_FROM` | `2004 + 9 / 12.0` | The ban's step starts in history in October 2004, Manitoba's law and the row's own month (research.json L6; the provinces' laws ran 2003 to 2006) [HD-40], never before the row: a city that finds it early then takes th... |
| 660 | `CausesOfDeath.SMOKING_BAN_YEARS` | `2` | ...and takes two years. |
| 663 | `CausesOfDeath.IMATINIB_CANCER` | `1 - 203.0 / 62_672 *.5` | Imatinib (M13) leaves cancer at this factor: chronic myeloid leukaemia was 203 of 2000's 62,672 cancer deaths [CA-1] and about halved, 123 in 2024 (est., against an ageing population) [CA-20]. |
| 666 | `CausesOfDeath.IMATINIB_FROM` | `2001 + 4 / 12.0` | Imatinib's step starts in history in May 2001, its approval and the row's own month (research.json M13) [CA-23], so a find ahead takes it from nought... |
| 669 | `CausesOfDeath.IMATINIB_YEARS` | `5` | ...and takes five years (health.md 4). |
| 672 | `CausesOfDeath.CHECKPOINT_CANCER` | `1 -.0153 *(1 -.68)` | Checkpoint immunotherapy (M17) leaves cancer at this factor (est.): melanoma, 1.53% of cancer deaths, death hazard 0.68 [CA-22]; the other sites' trials were not gathered. |
| 675 | `CausesOfDeath.CHECKPOINT_FROM` | `2011 + 2 / 12.0` | Its step starts in history in March 2011, ipilimumab's approval and the row's own month (research.json M17) [CA-23], so a find ahead takes it from nought... |
| 678 | `CausesOfDeath.CHECKPOINT_YEARS` | `5` | ...and takes five years (health.md 4). |
| 681 | `CausesOfDeath.PCV7_PNEUMONIA` | `1 -.39` | The infants' pneumococcal vaccine (M11) leaves the babies' pneumonia at this factor: admissions under 2 -39% (22-52), US 2004 against 1997-99 [G-M9; health.md 4 has it as G-M8], taken for deaths. |
| 684 | `CausesOfDeath.PCV7_FROM` | `2002` | Its step starts in history in 2002, Canada's first programmes (Alberta, northern Quebec; NACI's statement of January 2002) [PO-25]... |
| 687 | `CausesOfDeath.PCV7_YEARS` | `4` | ...and takes until 2006, the last large provinces' programmes (Ontario's 2005) being in (est.). |
| 690 | `CausesOfDeath.ALL_BANDS` | `java.util.Collections.unmodifiableSet(java.util.EnumSet.allOf(AgeBand.class))` | Every band. |
| 693 | `CausesOfDeath.UNSWUNG` | `java.util.Collections.unmodifiableSet(java.util.EnumSet.of(AgeBand.TEEN, AgeB...` | The bands that are not swung, where today's causes hold a history: teenagers, adults, seniors, elders. |
| 697 | `CausesOfDeath.HEART_BANDS` | `java.util.Collections.unmodifiableSet(java.util.EnumSet.of(AgeBand.ADULT, Age...` | Ontario's ages, 25-84, the heart rows' bands: adults and seniors. |
| 727 | `CausesOfDeath.SALK_POLIO` | `1 -.997` | The polio vaccine (M3) leaves polio at this factor: US paralytic cases fell 99.7% in ten years (M3's row [M-M1a]; health.md 5). |
| 733 | `CausesOfDeath.SALK_FROM` | `1955 + 3 / 12.0` | Its step starts in history in April 1955, when Connaught's Salk vaccine went into Canadian arms (grades 1-3) and the row's own month (research.json M3) [PO-2, PO-3], so a find ahead takes it from nought... |
| 736 | `CausesOfDeath.SALK_YEARS` | `10` | ...and takes the ten years of the 99.7% (health.md 5). |
| 739 | `CausesOfDeath.STEPS` | `List.of(new Step("PM1", Cause.TB, MILK_TB, MILK_FROM, MILK_YEARS), new Step("...` | Every step, in the catalogue's order: R2f's and MED4's on the excess of 1900, then MED3's on today's base. |
| 814 | `CausesOfDeath.SPLIT` | `new double [ CAUSES.length ] [ BANDS.length ]` |  |
| 924 | `CausesOfDeath.RATE_2024` | `{ { 0, 0, 0, 0, 0, 0 }, {.123,.012, 0, 0, 0, 0 }, { 0, 0, 0, 0, 0, 0 }, { 0, ...` | Canada's 2024 death rate of each cause in each band, per 100,000 a year, [cause][band] in band order (docs/studies/health.md 3.1 and 3.7; Statistics Canada 13-10-0394-01, 13-10-0392-01 and 13-10-0933-01). |
| 946 | `CausesOfDeath.HEART_H` | `{ { 1900, 2.48 }, { 1910, 3.23 }, { 1920, 3.51 }, { 1930, 4.38 }, { 1940, 5.2...` | Heart disease's history factor, all ages: its age-standardized rate in a year over 2024's 114.5 (health.md 3.2): Canada's own series from 2000 [HD-1], Canada's circulatory ratio 1950-2000 chained onto it [HD-5], the U... |
| 954 | `CausesOfDeath.STROKE_H` | `{ { 1900, 9.02 }, { 1910, 8.81 }, { 1920, 8.81 }, { 1930, 7.53 }, { 1940, 6.5...` | Stroke's, all ages: Canada's 2000/2023 ratio, 2.25, times the US shape before 2000 [HD-1, HD-19] (est.). |
| 965 | `CausesOfDeath.CANCER_H` | `{ { 1900,.789 }, { 1910,.984 }, { 1920, 1.093 }, { 1930, 1.200 }, { 1940, 1.2...` | Cancer's, all ages, over 2024's 172.5 (health.md 3.3): Canada's own series from 2000 [CA-1], Canada's by-sex series 1950-2000 [CA-5], the US shape before [CA-12] (est.). |
| 978 | `CausesOfDeath.DIABETES_TEEN_H` | `{ { 1900, 4.2 /.185 }, { 1921, 4.8 /.185 }, { 1922, 5.0 /.185 }, { 1925, 2.9 ...` | Diabetes's, by band (health.md 3.4): the US registration states' rate at the band's ages over Canada's 2024 rate there before 1940 [DK-9 over DK-2], Canada's age-standardized series from 2000 [DK-1], linear between (e... |
| 982 | `CausesOfDeath.DIABETES_ADULT_H` | `{ { 1900, 2.7 }, { 1921, 4.2 }, { 1922,(26.2 / 6.0 + 73.7 / 15.4) / 2 }, { 19...` |  |
| 986 | `CausesOfDeath.DIABETES_SENIOR_H` | `{ { 1900, 1.1 }, { 1921, 2.0 }, { 1939, 3.5 }, { 2000, 32.0 / 16.5 }, { 2002,...` |  |
| 990 | `CausesOfDeath.DIABETES_ELDER_H` | `{ { 1900,.21 }, { 1921,.59 }, { 1939,.90 }, { 2000, 32.0 / 16.5 }, { 2002, 35...` |  |
| 996 | `CausesOfDeath.KIDNEY_H` | `{ { 2000, 15.5 / 9.9 }, { 2010, 14.0 / 9.9 }, { 2011, 11.6 / 9.9 }, { 2024, 1...` | Kidney failure's: Canada's own series from 2000 over 2024's 9.9, held at 2000's before it [DK-1] (est.: the old nephritis bin is in heart disease's and stroke's H already). |
| 1008 | `CausesOfDeath.PNEUMONIA_BABY_H` | `{ { PCV7_FROM, 1 / PCV7_PNEUMONIA }, { PCV7_FROM + PCV7_YEARS, 1 } }` | The babies' pneumonia's, named at today's level (MED3): today's over the infants' vaccine's factor before Canada's programmes, falling to today's by their end, so that history holds M11's step (health.md 4). |
| 1042 | `CausesOfDeath.ELDER_EXCESS_1981` | `0` | ...in 1981 none, the fit (the floor), held to 2024... |
| 1045 | `CausesOfDeath.ELDER_EXCESS_1951` | `0` | ...in 1951 none, the fit (the floor)... |
| 1048 | `CausesOfDeath.ELDER_EXCESS_1921` | `0` | ...and in 1921 none, the fit (the floor), held back to 1900. |
| 1050 | `CausesOfDeath.ELDER_EXCESS` | `{ { 1921.5, ELDER_EXCESS_1921 }, { 1951.5, ELDER_EXCESS_1951 }, { 1981.5, ELD...` |  |
| 1249 | `CausesOfDeath.DIALYSED_REST_SHARE` | `242_567.0 / 648_540` | The share of today's dialysed dying not coded to kidney failure that the certificate codes to causes the base keeps at today's level in every year: hypertensive kidney disease (I12), septicaemia, pneumonia and the res... |
| 1252 | `CausesOfDeath.CANADA_OVER_US_INCIDENCE` | `200.0 / 399` | Canada's treated incidence of kidney failure over the US's, all ages, 2023: 200 a million against 399 (USRDS 2025 ADR, chapter 11, DK-47). |
| 1343 | `CausesOfDeath.MONTHS` | `12` |  |
| 1622 | `CausesOfDeath.KILLED` | `.5` | The fewest dead in twelve months that say a cause has killed: half a person, the books being in fractions. |
| 1728 | `CausesOfDeath.BEFORE_MED2` | `7 + 7 + 7 * MONTHS + 1` | A state from before MED2: the seven causes of 1900's last month, totals and ring, and the TB sick. |
| 1731 | `CausesOfDeath.CAUSES_BEFORE_MED4` | `Cause.KIDNEY.ordinal() + 1` | The causes a save from MED2 to MED3 holds: the seven and today's five, no polio. |
| 1734 | `CausesOfDeath.BEFORE_MED4` | `stateLength(CAUSES_BEFORE_MED4)` | A state from MED2 to MED3: getState()'s layout for those twelve causes. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 76 | `private final String label` |  |
| 1346 | `private final double[] lastDeaths` | The dead of each cause booked last month. |
| 1349 | `private final double[] totals` | The dead of each cause since the city began. |
| 1352 | `private final double[][] ring` | The last twelve months' dead of each cause, one slot to a month, at month % 12. |
| 1355 | `private double lastTbSick` | The people sick of TB for a year or more: the long sick of TB, from the month's rates. |
| 1358 | `private final double[] lastExcess` | The dead of each cause of 1900 booked last month above today's level: the cohorts' fourth competing risk (R0b). |
| 1361 | `private final double[][] lastNamed` | The base's dead each cause named last month, [cause][band] (MED2). |
| 1364 | `private final double[] lastRest` | The base's dead no cause named last month, "other causes", by band. |
| 1367 | `private final double[] lastBase` | The base's dead last month by band, which the named and the rest split. |
| 1380 | `private boolean heldOff` | Held off: no cause kills, and the babies' and children's swing stays whole - the deaths of today, as before R0b. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 58 | 1748 | **type** `public class CausesOfDeath` | The causes of death of 1900, and how history and the city take them away. |
| 61 | 24 | **type** `public enum Cause` | The seven causes of 1900, today's five (MED2) and polio (MED4), each at the end in its turn (saves are indexed by the order), in the order every array here is indexed. |
| 78 | 1 | `Cause(String label)` _(in CausesOfDeath.Cause)_ |  |
| 80 | 1 | `public String label()` _(in CausesOfDeath.Cause)_ |  |
| 83 | 1 | `public boolean isToday()` _(in CausesOfDeath.Cause)_ | One of today's causes (MED2): a named share of the base with a history factor, and no 1900 rate of its own. |

### 1900's NUMBERS - all-ages rates, and who they fall on (lines 96-180)

| line | len | member | says |
|---:|---:|---|---|
| 166 | 3 | `private static int monthOf(int year, int monthOfYear)` | the game month of a calendar month: game month 1 is January 1900 |

### SEASONS - each averages exactly 1 over a year (lines 181-209)

### OUTBREAKS - Health's, the same ones (lines 210-243)

| line | len | member | says |
|---:|---:|---|---|
| 227 | 16 | `private static double meanOutbreakSeverity()` |  |

### THE CITY'S CONDITIONS - est., each multiplies a cause above history's path (lines 244-270)

### HISTORY - Canada's observed rates, as a factor of the 1900 rate (lines 271-373)

| line | len | member | says |
|---:|---:|---|---|
| 337 | 16 | `public static double history(Cause cause, int month)` | A cause's factor of its 1900 rate in a game month: the knots joined in a straight line over the decimal year, 1 before the first, and 0 from 1980 on. |
| 355 | 4 | `public static double influenzaShare(int month)` | The influenza's share of its dead and its sick that fell in this game month: 0 outside its ten. |
| 361 | 3 | `public static double influenzaSick(int month)` | The share of the people sick of the influenza this month: slice 2 puts it on Health's rate. |
| 366 | 7 | `public static double season(Cause cause, int month)` | A cause's season in a game month: its mean is 1 over a year, and it is 1 for every cause without one. |

### POLIO (MED4) - Canada's own years, and the deaths' move up in age (lines 374-512)

| line | len | member | says |
|---:|---:|---|---|
| 430 | 8 | `public static double polioPer100k(int year)` | Canada's polio deaths per 100,000 people in a calendar year: POLIO_1900 before 1927; from 1927 to 1965 the Year Books' deaths over the people PHAC's rate is of (its cases over its rate), or, where no deaths were found... |
| 440 | 1 | `public static int polioLastYear()` | The last of Canada's own years of polio: none die of it after. |
| 443 | 3 | `public static double polioHistory(int month)` | Polio's factor of POLIO_1900 in a game month: its calendar year's figure, the same in every month of the year (the season shapes the months). |
| 480 | 22 | `public static double[] polioShares(int year)` | The share of polio's dead in each band in a calendar year, in band order, summing to 1: the under-fifteens, the fifteen to nineteens and the over-twenties of the year's pattern, the under-fifteens split as Texas's 195... |
| 507 | 5 | `public static double polioShift(AgeBand band, int month)` | Polio's move up in age in a band and game month: the band's share of the year's dead over 1926's, which DEATH_SHARE holds and rate1900() reads; 1 before 1927 and in a band 1926's pattern gives none. |

### THE MEDICAL ROWS' STEPS (R2f) - history's, brought forward by a find (lines 513-788)

| line | len | member | says |
|---:|---:|---|---|
| 700 | 3 | `private static java.util.Set<AgeBand> only(AgeBand band)` |  |
| 710 | 12 | **type** `public record Step(String code, Cause cause, double factor, double from, double years, java.util.Set<AgeBan...` | One row's step on one cause: the row's code, the cause, the factor it leaves, history's ramp (its start, a decimal year, and its length in years), the bands it acts in, and whether it acts on the cause's named share o... |
| 713 | 3 | `public Step(String code, Cause cause, double factor, double from, double years)` _(in CausesOfDeath.Step)_ | R2f's: every band, on the excess of 1900. |
| 718 | 3 | `public boolean in(AgeBand band)` _(in CausesOfDeath.Step)_ | Whether the step acts in a band. |
| 765 | 3 | `public static double ahead(Cause cause, AgeBand band, int month, MedicalRows rows)` | What a city's finds ahead of the world make of a cause's excess of 1900 in a band and game month (R2f): the product over the cause's steps on the excess in the band of (1 - (1 - factor) x q) over (1 - (1 - factor) x p... |
| 770 | 3 | `public static double aheadNamed(Cause cause, AgeBand band, int month, MedicalRows rows)` | The same for the cause's named share of today's base (MED3): the steps that act on it. |
| 774 | 14 | `private static double ahead(Cause cause, AgeBand band, int month, MedicalRows rows, boolean named)` |  |

### RATES AND SPLITS - what a cause was in 1900, band by band (lines 789-907)

| line | len | member | says |
|---:|---:|---|---|
| 798 | 5 | `public static double rate1900(Cause cause, AgeBand band)` | A cause's annual chance of killing a person of a band at 1900's rate: the all-ages rate times the band's share of the dead, over the band's share of the people. |
| 805 | 3 | `public static boolean isSwung(AgeBand band)` | True for the bands childcare's swing sets (babies and children): the causes split their excess. |
| 810 | 3 | `private static boolean splits(Cause cause)` | the causes that split the swing's excess: childbirth and the influenza never do |
| 816 | 13 | `static { ... }` |  |
| 837 | 4 | `public static double share(Cause cause, AgeBand band)` | The share of a swung band's swing excess (its mortality above today's) that this cause takes at 1900: the cause's 1900 rate over the excess at the top of the swing, the band's shares scaled down together so they sum t... |
| 843 | 5 | `public static double split(AgeBand band)` | The share of a swung band's excess the causes name together; 0 for any other band. |
| 854 | 4 | `public static double keptFactor(AgeBand band, double f)` | The mortality factor the band keeps once the causes have taken their part of the swing: f less the causes' share of the excess above 1. |
| 867 | 7 | `public static double keptFactor(AgeBand band, double f, int month, MedicalRows rows)` | The same, with today's level of a swung band moved by its history and steps (todayLevel(), MED3: the babies' pneumonia): kept + (T - 1) where the band keeps today's level and more, kept x T where it keeps less, so onl... |
| 876 | 3 | `private static double keptBefore(double struck, double t)` | What a swung band kept before today's level moved it: the inverse of keptFactor(band, f, month, rows), at today's level t. |
| 887 | 9 | `public static double conditions(Cause cause, AgeBand band, double hungry, double generalCoverage)` | What the city's conditions make of a cause: hunger for TB and summer diarrhoea, and no general care for TB, pneumonia and childbirth in the bands whose care is general care (not the swung ones); the product never more... |
| 898 | 9 | `public static double[] bandTotals(double[][] rates)` | Each band's chance of death, the sum over causes of a [cause][band] array. |

### TODAY'S CAUSES (MED2) - named shares of the base, with history's factor (lines 908-1340)

| line | len | member | says |
|---:|---:|---|---|
| 1055 | 3 | `private static double decimalYear(int month)` | A game month as a decimal year, January 1900 being 1900.0. |
| 1060 | 10 | `private static double along(double[][] knots, double year)` | knots {year, value} joined in a straight line, the first's value before it and the last's after it; never negative |
| 1072 | 4 | `public static double todayShare(Cause cause, AgeBand band)` | A cause's rate today in a band as a share of the band's base, AgeBand's annual rate: RATE_2024 over it; 0 where it names none. |
| 1078 | 5 | `public static boolean namedToday(Cause cause)` | Whether a cause names a share of today's base in any band: today's five, and pneumonia, TB and children's diarrhoea (MED2). |
| 1092 | 20 | `public static double todayHistory(Cause cause, AgeBand band, int month)` | A cause's history factor in a band and game month, H: its rate then over today's, 1 from 2024 on. |
| 1121 | 4 | `public static double baseFactor(AgeBand band, int month, MedicalRows rows)` | The factor a band's base takes this month for today's causes' history, health.md 3.1: 1 + the sum over today's five of share x (H x ahead() - 1), less the rest's dialysed whom M4 does not yet serve (restUndialysed()). |
| 1135 | 11 | `public static double todayLevel(AgeBand band, int month, MedicalRows rows)` | The factor today's level of a band's base takes this month: 1 - restUndialysed() + the sum over the causes it names of share x (H x aheadNamed() - undialysed() - 1). |
| 1160 | 29 | `public static double[][] namedShares(int month, double[] factor, MedicalRows rows)` | The share of each band's base dead this month that each cause names, [cause][band]. |
| 1191 | 8 | `private static double namedHistory(Cause c, AgeBand b, int month, MedicalRows rows)` | A named cause's H times its named steps found ahead, less kidney failure's dialysed not yet dialysed (undialysed()), in a band and month: what todayLevel() sums. |
| 1213 | 5 | `public static double dialysedShare(AgeBand b)` | The part of a band's named kidney dead today, as a share of today's coded rate, that are the dialysed's: the band's treated incidence today, as Canada's (KidneyPool.INCIDENCE, the US's, at CANADA_OVER_US_INCIDENCE: th... |
| 1233 | 5 | `public static double undialysed(Cause c, AgeBand b, int month, MedicalRows rows)` | What a band's named history of a cause loses in a month because dialysis has not yet come: for kidney failure, dialysedShare() times one less M4's ramp (KidneyPool.ramp(), the city's rows), the dialysed whom nobody ye... |
| 1269 | 9 | `public static double restUndialysed(AgeBand b, int month, MedicalRows rows)` | What a band's base loses in a month, as a share of today's annual rate, because dialysis has not yet come for the dialysed whose dying today's base keeps under the rest: DIALYSED_REST_SHARE of the band's treated dying... |
| 1284 | 22 | `public static double[] restShares(int month, double[] factor, MedicalRows rows)` | The share of each band's base dead this month that no cause names, "other causes", in band order: worked from the shares directly, not as 1 less namedShares(), so that book()'s sum of the two to the base is a check. |
| 1312 | 9 | `public static double[] baseDeaths(PopulationCohorts cohorts)` | Each band's dead of its base rate last month, the cohorts' dying less those of illness, violence and the causes of 1900 (PopulationCohorts' own getters, which keep each part's share under the monthly cap). |
| 1330 | 10 | `public static double ratePer100k1900(Cause cause)` | A cause's death rate in 1900, per 100,000 people a year, all ages: RATE_1900 for the causes of 1900, and for today's five the model's own, each band's share of today's base times its H in January 1900, over 1901's peo... |

### state (lines 1341-1385)

| line | len | member | says |
|---:|---:|---|---|
| 1382 | 1 | `public void holdOff()` |  |
| 1384 | 1 | `public boolean isHeldOff()` |  |

### the month (lines 1386-1567)

| line | len | member | says |
|---:|---:|---|---|
| 1409 | 6 | `public double[][] rates(int month, double[] people, double[] mortalityFactor, double pipedWater, double hungry, double generalC...` | Each cause's MONTHLY chance of death in each band this month, [cause][band]: a rate to hand PopulationCohorts as a competing risk. |
| 1421 | 6 | `public double[][] rates(int month, double[] people, double[] mortalityFactor, double pipedWater, double hungry, double generalC...` | The same, with the medical rows the city found ahead of the world (R2f): each cause's history times ahead(), which is 1 exactly, and not applied, where the city found none of its rows ahead. |
| 1435 | 68 | `public double[][] rates(int month, double[] people, double[] mortalityFactor, double pipedWater, double hungry, double generalC...` | The same, with kidney failure's unserved (MED5): KidneyPool.month()'s monthly chance by band of dying of kidney failure with no dialysis, which is kidney failure's row of the fourth risk. |
| 1512 | 3 | `public void book(int month, double[][] rates, double[] causeDeathsByBand)` | Books the month's dead by cause. |
| 1527 | 40 | `public void book(int month, double[][] rates, double[] causeDeathsByBand, double[] baseDeathsByBand, double[] factor, MedicalRo...` | Books the month's dead by cause, the base's named too (MED2): the causes of 1900's excess as above, and each band's base dead split by namedShares() among the causes that name a share of it, the rest unnamed (restShar... |

### reading it (lines 1568-1618)

| line | len | member | says |
|---:|---:|---|---|
| 1571 | 1 | `public double getLastDeaths(Cause cause)` | The dead of one cause booked last month. |
| 1574 | 5 | `public double getLastDeaths()` | The dead of every cause booked last month. |
| 1581 | 5 | `public double getLastExcessDeaths()` | The dead of the causes of 1900 booked last month above today's level: the cohorts' cause dead (R0b's fourth competing risk). |
| 1588 | 1 | `public double getLastExcessDeaths(Cause cause)` | One cause's dead last month above today's level: its part of the cohorts' fourth competing risk. |
| 1591 | 3 | `public double getLastNamed(Cause cause, AgeBand band)` | The base's dead a cause named last month in one band (MED2). |
| 1596 | 1 | `public double getLastRest(AgeBand band)` | The base's dead no cause named last month in one band: "other causes". |
| 1599 | 5 | `public double getLastRest()` | The base's dead no cause named last month, every band. |
| 1606 | 1 | `public double getLastBase(AgeBand band)` | The base's dead last month in one band, which the named and the rest split. |
| 1609 | 6 | `public double getYearDeaths(Cause cause)` | The dead of one cause in the last twelve months. |
| 1617 | 1 | `public double getTotalDeaths(Cause cause)` | The dead of one cause since the city began. |

### what belongs to the era (UX9, 2026-12-01) (lines 1619-1691)

| line | len | member | says |
|---:|---:|---|---|
| 1629 | 3 | `public static boolean canKill(Cause cause, int month)` | Whether a cause can kill in this game month: it names a share of today's base (MED2: today's five, and pneumonia, TB and children's diarrhoea, in every year), or its history's factor is above nought, the influenza onl... |
| 1639 | 4 | `public static boolean killsAboveToday(Cause cause, int month)` | Whether a cause of 1900 can kill above today's level in this game month by its history: its excess, R0b's fourth risk, has a history above nought (the influenza only in its months). |
| 1650 | 6 | `public boolean diseasesOf1900Down(int month)` | Whether the diseases of 1900 are down to today's level in this game month: none can kill above it by its history (which takes each excess to nought by 1980), none did in the last month booked (the unpiped water's typh... |
| 1658 | 5 | `public static List<Cause> of1900StillKilling()` | The causes of 1900 that still kill once they are down: those that name a share of today's base, in the enum's order. |
| 1665 | 1 | `public boolean hasKilled(Cause cause)` | Whether a cause has killed in the last twelve months. |
| 1672 | 5 | `public List<Cause> belonging(int month)` | The causes that belong to this game month's era, in the enum's order: those that have killed in the last twelve months, and those that can kill now. |
| 1679 | 6 | `public List<Cause> killers()` | The causes that killed in the last twelve months, the one that killed most first. |
| 1690 | 1 | `public double getTbSick()` | The people sick of TB for a year or more, as of the last rates() call: the sick of TB's 1900 excess, so none once TB is down to today's level (killsAboveToday); today's TB, named in the base, has no sick of its own here. |

### saving (lines 1692-1805)

| line | len | member | says |
|---:|---:|---|---|
| 1695 | 3 | `private static int stateLength()` | the state's length: last month's dead, the totals, the ring, the TB sick; then (MED2) last month's excess, the named by band, the rest and the base |
| 1700 | 4 | `private static int stateLength(int n)` | the same for the first n causes of the enum: a save from before a cause was added at the end |
| 1713 | 13 | `public double[] getState()` | The state, in order: last month's dead, the totals, the ring (cause by cause), the TB sick; then (MED2) last month's excess of each cause, the base's named dead (cause by cause, band by band), the rest and the base by... |
| 1751 | 21 | `public boolean restore(double[] saved)` | Puts a saved state back. |
| 1774 | 12 | `private void read(double[] saved, int n)` | getState()'s layout for the first n causes of the enum, read into this |
| 1787 | 10 | `public void reset()` |  |
| 1798 | 3 | `private static double clean(double v)` |  |
| 1802 | 3 | `private static double clamp01(double v)` |  |

