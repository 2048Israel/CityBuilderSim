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
