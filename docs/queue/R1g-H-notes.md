# R1g-H - the 1900 home once mortgages exist: bought or rented (notes)

Builder: Claude (Opus), headless, branch `batch/R1g-H` cut from origin/main f079c3e1f (0.9.293, MED4).
Requirement: `QUEUE.md`'s R1g-H row (Jerus, 2026-11-20: "perhaps try once people mortgages exist? idk"), R1g's notes
section 6, and the orchestrator's brief: measure first, against the records; change the model only if the city is far off.
★ marks a design call of mine.

## 1. The record (sourced 2026-12-07; READ = the figure read in the source, RECALLED = not)

**Owner share of households, Canada.** The census asked tenure first in 1921.
- Harris & Hamnett, "The myth of the promised land: the social diffusion of home ownership in Britain and North America",
  *Annals of the AAG* 77(2), 1987, Tables 1-2 (jstor.org/stable/2562764), READ: Canada all areas / urban, 1921 58 / 49,
  1931 61 / 46, 1941 57 / 41, 1951 66 / 56. Before 1921, three Ontario cities: urban about 27-30% 1881-1901, about 45% in
  1911; Toronto 26% (1899), 47% (1911), 52% (1921); Hamilton 33% (1900), 51%, 55%.
- H.F. Greenway, *Housing in Canada*, Census Monograph No. 8 (1931 Census vol. XIII), DBS 1941, pp. 90-93
  (publications.gc.ca/collections/collection_2017/statcan/CS98-1931CM-8-eng.pdf), READ: 1931, 60.5% of 2,252,729
  households owned; rural 78.8%, urban 45.6%, cities over 30,000 37.2%. Cities 1921 to 1931 (families): Toronto 47 to 42,
  Montreal 15 to 14, Hamilton 50 to 44, Winnipeg 43 to 43, Vancouver 35 to 48.
- Eighth Census of Canada 1941, vol. IX, *Housing*, p. xxviii, READ: farm 81.1%, rural non-farm 67.0%, urban 41.2%.
  Canada Year Book 1974 p. 558: 56.7% (1941), 66.0% (1961).
- O.J. Firestone, *Residential Real Estate in Canada*, UTP/CMHC 1951, Table 1 and XVII
  (publications.gc.ca/collections/collection_2017/schl-cmhc/nh15/NH15-695-1951-eng.pdf), READ: dwellings 61.2% (1931),
  56.8% (1941); urban about 51% (1921), 47% (1931), 41% (1941).
- **By age of the head, 1931** (Greenway p. 98, Part II Table 15, READ): urban, under 25 6.8%, 25-34 18.8%, 35-44 38.4%,
  45-54 about 51% (the scan's figure is damaged), 55 and over 61.2%, all 42.6%; rural 37.5 / 64.4 / 72.6 / 82.1 / 85.7, all 74.0.
  Wage-earner families 1938: fathers about 30 owned 16.6%, about 60 56.5% (p. 125).

So the brief's "about 50-60% of households" is the national figure, farms in it. **A city's is lower: urban 46-49% in
1921-1931 and 41% in 1941; cities over 30,000 37% in 1931; the Ontario towns about 30% at 1901 and 45% at 1911.**

**The mortgage share of owners.**
- Canada, 1941 census (the first to ask), vol. IX Table 24 and p. xliv, READ: owner-occupied non-farm homes 31.2%
  mortgaged; urban 35.6%, cities over 30,000 46.4%, Ontario's cities 48.1%.
- U.S., owner-occupied non-farm homes mortgaged (Grebler, Blank & Winnick, *Capital Formation in Residential Real Estate*,
  NBER 1956, Tables 57-59, nber.org/chapters/c1330.pdf), READ: 1890 27.7%, 1900 31.7%, 1910 33.1%, 1920 39.7%, 1940 45.3%;
  the debt 39.8% of value in 1890, 42.6% in 1920.

**The terms, 1900-1930.**
- Toronto, early 1900s (Ross Paterson, "Housing Finance in Early 20th Century Suburban Toronto", *Urban History Review*
  20(2), 1991, doi.org/10.7202/1019255ar), READ: about 5 years, interest only, the whole balance due at the end; about
  50% of value, the buyer bringing the other half or a second mortgage; lenders mostly life-insurance and trust companies.
- Canada, the 1920s and early 1930s (Firestone 1951, about p. 481), READ: a first mortgage "seldom" over 60% of the
  lending value; rates "seldom" as low as 5%; amortization rarely over 10 years. Dominion Housing Act 1935: up to 80%
  (60 the lender's, 20 the government's) at 5%, amortized over at most 20 years; NHA 1938 the same, 90% under $2,500;
  NHA 1944 up to about 80%+ at 4.5% over up to 30 years.
- U.S. 1920-29 (J.E. Morton, *Urban Mortgage Lending*, NBER 1956, Tables C-5 to C-7, READ): life insurers 5.9-6.2%,
  6-7 years, 44-53% of value; commercial banks about 6.1%, 2-4 years, 48-54%; savings and loans 6.7-7.3%, about 11 years
  (amortized), 56-61%. Green & Wachter, *JEP* 19(4) 2005 pp. 94-95, READ: 5-10 years, principal due at the end, 50% of
  value or less; the HOLC (1933) refinanced about a million into 20-year fully amortized loans.
- Private individuals still held about half of Canada's residential mortgage debt in the early 1950s (Harris & Ragonetti,
  *JREFE* 16(2) 1998, abstract READ).

**The model's terms** (HomeLoan, held as CreditRules by the bank): 5% down at least, CMHC insurance under 20% down, 30
years' amortization, a 5-year term renewed, GDS 39 / TDS 44 at the contract rate + 2 points. Nothing in them is dated: a
1900 city lends on 2024's terms; only the rate follows the era, through the policy rate.

## 2. The measure (main f079c3e1f, 0.9.293; the playtest itself, 2,400 months, on this laptop)

`docs/studies/r1g-h/R1gHProbe.java` (compiled into `target/r1gh`, never into the jar) runs `LongPlaytest.main` as the gate
runs it, the 1900 city by default and today's under `-Dplaytest.founded=today`, and reads the city after every month
through `LongPlaytest.passiveObserver`: a CSV row a year, the stocks as the year ended and the flows summed over it. Nothing
in it writes to the city; both runs ended "All checks passed". The windows below are the means of the yearly rows.

- **owners**: households owning their home over all households (`HouseholdBalance.ownerHouseholds()` over the cells'
  households), and by stage, the young 18-34, the established 35-69, the retired;
- **mortgaged**: the owners' homes carrying a loan over the homes owned (positions with a balance);
- **owner cost**: what the owners were billed (`homeBillsBilled()`: principal, interest, tax, fees, upkeep) over the owners'
  take-home; **rent**: the renters' rent (`HouseholdAccounts.getRent()`, owners left out) over the renters' take-home, beside
  `getRentBurden()` as reported (rent over everyone's take-home);
- **P/I**: the month's mean trade price over a year of the mean household's take-home;
- **sold** homes a year (every seller); **listed** a month (Real Estate's listing, its RES5 exits in it); **put up** a year
  (exits and the cohorts who must sell); **unsold**, the exits' and cohorts' homes listed at the year's end.

**The 1900 city** (the playtest's own)

| window | years | households (end) | owners (young / est. / retired) | mortgaged | owner cost | renters' rent (reported) | P/I | sold/yr | listed/mo | put up/yr | unsold |
|---|---|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|
| m1-12 | 1900 | 102 | .004 (.004 / .007 / .000) | 1.00 | .185 | .240 (.232) | 5.5 | 0.4 | 0.3 | 0 | 0 |
| m13-120 | 1901-1909 | 1,110 | .014 (.013 / .021 / .003) | 1.00 | .451 | .515 (.522) | 8.8 | 3.3 | 2.8 | 4.7 | 4.5 |
| m121-372 | 1910-1930 | 776 | .056 (.048 / .085 / .038) | 1.00 | .354 | .234 (.207) | 1.1 | 3.1 | 565 | 35 | 583 |
| m373-600 | 1931-1949 | 1,508 | .072 (.052 / .097 / .069) | 1.00 | .296 | .239 (.210) | 0.0 | 4.7 | 740 | 6.0 | 749 |
| m601-1200 | 1950-1999 | 5,096 | .131 (.092 / .152 / .172) | 1.00 | .249 | .292 (.244) | 2.3 | 28 | 476 | 20 | 491 |
| m1201-1800 | 2000-2049 | 32,781 | .054 (.039 / .068 / .069) | 1.00 | .348 | .503 (.464) | 6.1 | 30 | 269 | 27 | 270 |
| m1801-2400 | 2050-2099 | 217,186 | .028 (.025 / .041 / .016) | 1.00 | .270 | .439 (.417) | 8.3 | 263 | 309 | 100 | 263 |

**Today's city** (`-Dplaytest.founded=today`, the same player)

| window | households (end) | owners (young / est. / retired) | mortgaged | owner cost | renters' rent (reported) | P/I | sold/yr | listed/mo | put up/yr | unsold |
|---|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|
| m1-12 | 79 | .006 (.005 / .011 / .000) | 1.00 | .165 | .257 (.220) | 5.5 | 0.5 | 0.2 | 0 | 0 |
| m13-120 | 2,633 | .020 (.019 / .030 / .005) | 1.00 | .344 | .289 (.292) | 7.1 | 4.6 | 0.7 | 0.1 | 0 |
| m121-372 | 8,692 | .014 (.010 / .022 / .009) | 1.00 | .525 | .417 (.413) | 6.5 | 10 | 1.2 | 1.7 | 0 |
| m373-600 | 82,990 | .011 (.008 / .019 / .007) | 1.00 | .352 | .428 (.421) | 9.3 | 19 | 5.8 | 5.9 | 0 |
| m601-1200 | 1,099,603 | .061 (.045 / .101 / .051) | 1.00 | .471 | .427 (.396) | 7.3 | 5,728 | 1,076 | 1,470 | 329 |
| m1201-1800 | 2,133,442 | .202 (.110 / .284 / .337) | 1.00 | .337 | .498 (.382) | 5.8 | 20,591 | 1,129 | 14,847 | 1,185 |
| m1801-2400 | 3,649,954 | .231 (.143 / .347 / .316) | 1.00 | .318 | .372 (.271) | 4.5 | 38,808 | 1,862 | 27,174 | 3,653 |

**Against the record.** The 1900 city's owner share is .004 to .131 by window, .056 over 1910-1930: the record for a
Canadian city is about .30 at 1901 (three Ontario towns), .45 at 1911, .46-.49 at 1921-1931 (urban), .37 in cities over
30,000 at 1931, and by age .07 / .19 / .38 / .51 / .61 for heads under 25 / 25-34 / 35-44 / 45-54 / 55+ (urban 1931). Today's
city reaches .20-.23 only past its 100th year, against Canada's 66-69% today. **Far off, in both cities, by a factor of five
to ten in the 1900 city's first half-century.** Every owner carries a loan (1.00), where the record has 31% (1941, non-farm)
to 46% (cities over 30,000) of owners mortgaged; the model has no way to own outright (a 30-year loan, and an owner who dies
or leaves sells). The 1900 town's Real Estate puts most of its stock up for sale from m121 (its RES5 exits: 565-749 homes
listed a month in a town of 776-1,508 households) and sells 3-5 a year of them.
