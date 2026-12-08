# Sources and boundaries

Read 2026-12-08. Source: U.S. Bureau of Economic Analysis, except the
wealth-effect papers. Dollar figures below are nominal, not real growth
or purchasing-power comparisons. No downloaded program is executed.

`real-functions.csv` contains BEA NIPA **2.5.5**, 2025, in billions of
dollars. The official [table selector](https://apps.bea.gov/iTable/?1903=74&1921=survey&isuri=1&reqid=19&step=3)
was checked; its live application did not yield a machine-readable table
on this laptop. The extract is from the Federal Reserve Bank of St.
Louis's [copy of that BEA table](https://fred.stlouisfed.org/release/tables?eid=44686&rid=53),
not an independently estimated FRED series. Download receipt:
`target/LQ3-function.html`, SHA-256
`2eb346ba8d010a62ae7ff4ea9f81942f22feda3edd8f36055212752f3eddb0e8`.
`extract_real.py` reproduces all 134 lines, checks their coverage and
refuses a changed PCE vintage without explicit review. The top-level
functions sum to $20,870.153bn versus reported $20,870.150bn; the $3m
difference is published component rounding, not an added category.

GDP **$30,861.292bn** and other-goods **$2,940.6bn** use the same 2025
vintage retained in [LQ1's extracts](../luxury-budget/real/sources.md):
NIPA 1.1.5 and 2.4.5U. PCE/GDP is about 67.63%, rounded to the brief's
**67.6%**. Other goods here exclude food at home, cars, fuel, medicine
and tobacco. This is a product grouping, not a household wealth MPC.

The BEA **71, 721 and 81** marks are the 2023–25 summed GDP-by-industry
tables 7 and 25 in [LS1's data](../labour-share/bea-va-gross-output.csv),
with [its extractor](../labour-share/bea.py). Their GDP denominator is
the corresponding $88,068.169bn summed NIPA GDP. Gross output, value
added, compensation and final household consumption are different
measures. These industry totals include sales to businesses, government
and visitors; they are generous scale marks, not a ready-made household
budget. A PCE recreation category also includes services outside NAICS
71, while NAICS 81 includes repairs and nonprofit activities. They are
not an exact industry/function crosswalk. Figures derived from the
stored industry rows, without using their four-decimal rounded ratios:

| industry | gross output / GDP | value added / GDP | compensation / value added |
|---|---:|---:|---:|
| 71, arts, entertainment and recreation | 1.9195% | 1.0283% | 55.84% |
| 721, accommodation | 1.3083% | 0.8399% | 43.52% |
| 81, other services except government | 3.6239% | 2.0669% | 71.48% |
| all three | 6.8517% | 3.9351% | 61.42% |

Use the [BEA PCE handbook, chapter 5](https://www.bea.gov/resources/methodologies/nipa-handbook/pdf/chapter-05.pdf),
pp. 5-2 to 5-3 and 5-45, for the boundary. PCE includes third-party
purchases on households' behalf and owner-occupied housing services.
It excludes services supplied directly at government-owned facilities,
dwelling purchases, household-to-household used-goods transfers, and
finance charges. Owner rent is imputed consumption and output, not a
cash bill or a wealth drain. The gross public-health/school/transit
bridge in this study is a sensitivity scenario; it is **not BEA PCE**.
Market household purchases from government enterprises can be PCE;
public ownership alone does not exclude a paid fare or fee.
Fees cannot be added to the gross output they finance a second time.
Foreign travel belongs in C and imports together; gross outward travel
is not net foreign travel after visitors' spending is subtracted.

BEA's [reproduction terms](https://www.bea.gov/help/faq/145) place its
information in the public domain unless otherwise marked and request
source attribution. These numeric extracts are evidence in a design
study; no BEA logo or copyrighted paper is distributed, and no data is
added to the game's runtime resources. The existing BEA/LS1 licence
record is [the licence study](../licences.md).

The wealth evidence is the Federal Reserve Board's Beach, Gamber and
Moran, [*Wealth Heterogeneity and Consumer Spending*](https://www.federalreserve.gov/econres/notes/feds-notes/wealth-heterogeneity-and-consumer-spending-20250805.html)
(2025-08-05), and Carroll, Otsuka and Slacalek,
[*How Large Are Housing and Financial Wealth Effects?*](https://www.ecb.europa.eu/pub/pdf/scpwps/ecbwp1283.pdf)
(ECB WP 1283, 2010; published 2011). The Fed's recent aggregate estimate
is about **2.7 cents** of annual consumption per dollar of wealth,
against 3.3–3.4 cents earlier; the income groups differ sharply (0.8
cents for the top fifth and 7.5 for the remainder). Its housing response
is about 5 cents and equity about 1 cent. The ECB paper finds a larger
eventual housing response than the immediate response and discusses the
older 3–5-cent rule of thumb. These are responses to changes in wealth,
with asset, household and horizon differences. They do not identify a
fixed proportion of the **level** of consumption as wealth-financed,
nor a 40% marginal allocation to other goods. The game's .0033 monthly
stock rule is a design rule (3.96% simple annual rate), not a direct
estimate from either paper. Its additional .5 meal term makes the
desired combined channel 5.94% a year before the rate factor and gates.
