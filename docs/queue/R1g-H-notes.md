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

## 3. What stops a buyer: the tests, as HomeMarket.searches() strikes them

`-Dr1gh.tests=<months>` adds, at those months, the tests each cell that seeks (its wanted share over its owners, BUY_PACE a
year) would face, with the cell's Buyer struck as `searches()` strikes it (take-home, gross by the row's own ratio,
essentials = food + the fixed bills before rent, the leases' rent, other debt) and `HomeLoan.tiers()` / `regions()` at the
city's own rules and rate; the shares are seekers-weighted, each test alone and all of them (`target/r1gh-1900-tests.txt`).

| 1900 city | m12 | m36 | m60 | m120 | m240 | m372 | m600 | m900 | m1200 | m1800 |
|---|---|---|---|---|---|---|---|---|---|---|
| cheapest class, years of gross | 2.4 | 7.8 | 4.4 | 4.4 | 0.04 | 0 | 0 | 3.0 | 1.4 | 2.6 |
| pass the savings (5% down + closing tax) | .23 | .35 | .44 | .36 | .51 | 1.00 | 1.00 | .31 | .20 | .17 |
| pass GDS | .63 | .15 | .24 | .21 | .86 | .82 | .40 | .35 | .52 | .37 |
| pass TDS | .69 | .18 | .29 | .24 | .80 | .85 | .41 | .39 | .44 | .32 |
| **pass the cash test** | .54 | .18 | .18 | **.05** | **.09** | **.06** | **.06** | .25 | .28 | .30 |
| able to buy any class at any tier | .17 | .06 | .10 | .04 | .08 | .06 | .11 | .09 | .10 | .10 |

The cash test (`HomeLoan.cash`: essentials + the contract payment + tax + fee + upkeep within take-home) is what holds
the 1900 town's buyers from m60, and it holds them **at any price**: from m240 to m600 every class's quote has fallen to
nothing (the contract payment is 0) and still 91-95% fail it. By stage, every cell, a ratio of sums
(`target/r1gh-1900d-tests.txt`):

| 1900 city, working households | m12 | m36 | m60 | m120 | m240 | m600 | m900 |
|---|---|---|---|---|---|---|---|
| take-home per household (thousands, a month) | .057 | .040 | .050 | .034 | .028-.032 | .054-.064 | .29-.30 |
| food over take-home | .31-.34 | .49-.52 | .54-.57 | .81-.89 | .71-.95 | .66-.88 | .45-.55 |
| essentials (food + fixed bills before rent) | .33-.36 | .58-.60 | .62-.63 | 1.22-1.36 | 1.12-1.52 | .95-1.28 | .68-.83 |
| households whose food is over their take-home | 0 | .09-.15 | .12-.18 | .54-.59 | .33-.63 | .28-.59 | 0-.06 |
| pass the cash test at the cheapest class | .66-.69 | .29 | .29-.30 | .09-.10 | .11-.22 | .11-.15 | .28-.33 |

Today's city's working households keep food at .08-.29 of take-home over the same months and pass the cash test at
.42-.99 (`target/r1gh-todayd-tests.txt`); there GDS (.04-.29) and the savings (.18-.41) are what bind. The record for 1901:
food was 42.5% of a U.S. household's spending (BLS Report 991, *100 Years of U.S. Consumer Spending*, 2006; The Economics
Daily, bls.gov/opub/ted/2006/may/wk4/art05.htm, READ). **The 1900 town's working households run past their take-home from
about 1905 to about 1960**: their take-home falls by 40-50% from m12 to m120 while the food basket's cost per household
rises by about 60%, the fixed bills before rent (the cards' interest and minimum among them) grow to .3-.5 of take-home, and
the retired (no public pension before 1927) take home a fifth of a worker's.

## 4. The 1900 home by class: owning a free House costs more than renting it

The same months, by class, over the working households' mean take-home: the rent Real Estate asks, the owner's carry as
`HomeMarket.charge()` strikes it, and the 5%-down contract payment at the quote (`target/r1gh-1900e-tests.txt`). The
House (C02, H120: the village's 60 founding homes, 165 by m120):

| the House | m12 | m36 | m60 | m120 | m240 | m372 |
|---|---|---|---|---|---|---|
| quote, years of take-home | 3.85 | 7.28 | 7.38 | 7.58 | 0.05 | 0.00 |
| rent asked | .284 | .608 | .632 | .580 | .223 | .309 |
| owner's carry: tax + upkeep (+ heat, GDS only) | .207 (+0) | .271 (+0) | .601 (+.379) | .646 (+.334) | .518 (+.264) | .549 (+.270) |
| contract payment, 5% down | .261 | .484 | .538 | .545 | .003 | .000 |
| own (carry + payment) over rent | 1.65 | 1.24 | 1.80 | 2.05 | 2.34 | 1.78 |

The cottages (C01 H55), the duplexes (C04 D90), the terraces (C05 T100) and the walk-ups (C07) stand alike: from m240 to
m372 a home that costs nothing to buy costs its owner 1.05 to 3.0 times its rent in tax, fees and upkeep. The House's upkeep
to its owner is 2.4% of its price a year at m12 and 6.4% at m60 (the tax 3.0% and 1.7%), against about 1-2% for
repairs and 1-2% in tax (RECALLED, not read: an estimate); its heat, .33-.38 of take-home from m60, is several times what
fuel and light took of a 1901 budget (RECALLED: a few per cent). A Real Estate whose costs per home stand over its rents puts its homes up: from m121 its
RES5 exits list 565-749 homes a month in a town of 776-1,508 households, and every class's quote falls to nothing by m240.

## 5. The terms do not move it: two counterfactuals

`-Dr1gh.rules=minDown,months,stress,gds,tds` sets the city's credit rules (HO4's levers; the playtest's player never moves
them) before its first month. One run each, 1,200 months; the 1900 playtest is a chaotic path (the record-terms town grew
to 10,038 households by m600 against the baseline's 1,508), so read the owner share, not the growth.

| the 1900 city's owners | m60 | m120 | m240 | m360 | m480 | m600 | m720 | m840 |
|---|---|---|---|---|---|---|---|---|
| the rules as they are (5% down, 30 years, +2 points, GDS .39, TDS .44) | .011 | .025 | .056 | .069 | .075 | .065 | .134 | .141 |
| the record's, as near as the dials go (20% down, 15 years, no stress test, GDS .50, TDS .60) | .007 | .012 | .024 | .023 | .018 | .009 | .007 | .006 |
| the loosest the dials allow (5% down, 40 years, no stress test, GDS .50, TDS .60) | .013 | .032 | .065 | .085 | .084 | .074 | .136 | .140 |

The record's terms were harder still than the dials go (about 50% down, a 5-year interest-only loan, `MIN_DOWN` at most
.20 here and every loan amortized): they halve the share, the savings test binding harder. The loosest terms add a fifth.
Neither comes near .30-.49.

## 6. The row's question answered: should the 1900 home be bought rather than rented, and on what terms?

**By the record, yes, for about half of the households:** a Canadian city's households owned their home at about .30 in
1901 (three Ontario towns), .45 in 1911 and .46-.49 in 1921-1931; the young few (urban heads under 25 .07, 25-34 .19), the
old most (55 and over .61). Most owners owned outright: 31% of non-farm owners had a mortgage in 1941 (46% in cities over
30,000), 28-40% in the U.S. in 1890-1920. The loans were short and shallow: about half the price lent, for about five
years, interest only, the whole balance due at the end and renewed (60% of value at most in the 1920s, amortization rarely
over ten years); long amortized loans came with the Dominion Housing Act of 1935 and the NHA of 1938 and 1944.

**In the model, not yet, and not because of the terms.** The 1900 city's owner share is .004-.131 by window (.056 over
1910-1930), five to ten times under the record, and the measure says why: its working households cannot carry any home
past their food and their debts (the cash test fails 91-95% at any price from m120), and a home costs more to keep than
to rent. Neither is in the mortgage: the loosest terms the dials allow add a fifth to the share, the record's halve it.
So the 1900 home stays rented in the model for now; the cause is queued as **VB1** (`docs/queue/VB1.md`), and the 1900
terms wait on it: dated once the budget is near the record, if the share is still off then.

## 7. The calls (★ mine)

- ★ **No model change; the measure ships as a study.** The brief: "if it is far off, build the smallest change the measure
  shows". It is far off, but the measure shows the cause outside the home's tenure: no mortgage term moves it (section 5),
  and the brief's other example, owners at the founding's entry, would set a share for the village's first 100 households
  that the town's newcomers, who cannot buy, dilute within a decade (the town is 1,110 households at m120), and would need
  money the founding households do not hold (savings .15 a household at m12 against a House's price of 2-3). Building to
  the cause, the 1900 town's household budget and its homes' running costs, is a playtest mover across the month's flow
  (wages, the basket, the cards, Real Estate's costs), not the smallest change: it is queued as VB1 with the figures. The
  brief's own rule ("if the cause differs from the brief, build to the cause and say so") is met by the queued row, not
  here: the cause is two mechanisms in other owners' code, each needing its own trace.
- ★ **Measured on the playtest itself** (`LongPlaytest.main` with a passive observer), not on a harness's city: the brief
  asks for "the playtest's 1900 city and today's". The probe is a study's prototype in `docs/studies/r1g-h/`, compiled
  into `target/`, never into the jar; nothing in the game or the harnesses reads it.
- ★ **The cheapest class** is the tests' offer in section 3 (the most a buyer can do); section 4 gives every class.
- ★ **Today's city** is far off too (.20-.23 past its 100th year, .01-.06 before, against Canada's 66-69%), but there GDS
  and the down payment bind, every buyer is a first buyer and no owner carries equity into a trade: HO2's ground. A Pending
  row "For HO2" carries the figures to it.
- ★ **Every owner carries a loan** (the share of owning positions with a balance is 1.00 in every window; the positions
  are per cell and kind, so this counts a position with any loan in it: an upper bound). The record's owners mostly owned
  outright. Also HO2's (an owner who stays pays off; an estate sells): in the same Pending row.
- ★ **The RES5 exits' homes that stay unsold**: 260 homes listed from m1500 to m2400 in the 1900 run while the city grows
  to 600,000; not traced here (the asks are marked down to the tick, so a class nobody can carry is the likely reason).
  Noted for VB1, which reads the same exits.

## 8. Checks

- The two 2,400-month runs ended "All checks passed" (the playtest's own audit, the probe reading only).
- `./batch-check.sh --fast`: exit 0 (compile, maps regenerated, Stale 0 firm findings, tree unchanged).
- `sh tools/pick.sh origin/main HEAD`: NONE of 312 harnesses read what changed; review not needed (no money, saves or
  threading in the diff). No model change, so no 80 (nothing moves) and no dry run (the pick is not ALL).
- The probe, `docs/studies/r1g-h/R1gHProbe.java`, is the one non-.md file the branch puts on main; it compiles apart
  (`javac -d target/r1gh`), outside `src/`, and nothing in the build reads it.

## For the manual

Nothing in play changes. If the page speaks of owning a home in a city founded in 1900: few households own their home
there (a few in a hundred, against about half in a real Canadian city of 1911-1931), because the town's families spend
most of their pay on food and a home costs more to keep than to rent; the mortgage's terms are not what holds them.
