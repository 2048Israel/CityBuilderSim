# EP1b - the world from 1900 (notes)

The batch's record beside its brief, `EP1b.md` (cut in two on 2026-12-13: EP1b-A,
own prices, real rates and the moneys from 1900; EP1b-B, people, output and the
1900 rulers). Built by Claude (Opus 5.5) in `cl-EP1b`, branch `batch/EP1b`; A ships
from `batch/EP1b-A`. A design call of mine is marked ★.

## 1. The account, reproduced on main (2722db74b, world-1.bin)

The desk chat's `WorldProbe` (copied to scratch, never committed), seed 48213:

- Historical 1900-1999: each bank's rate is the US's in 21% of months; correlation
  with the Fed's: USD 1.000, EUR 0.998, JPY 0.995, GBP 1.000, CNY 1.000,
  CAD 1.000, AUD 1.000, CHF 0.999.
- The Fed's January rate under the stand-in rule: 23% in 1920, 3.75% in 1950,
  16.75% in 1980 (history: the New York Reserve Bank's 4.75-7% in 1920, 1.5-1.75%
  in 1950; federal funds 13.8% in January 1980).
- 1999: 158 moneys, none moved since 1900 (JPY 105, EUR 0.987 a US$).
- Random, seeds 48213, 7 and 99: correlations -0.34 to +0.42; nothing wrong there.

The cause is the brief's: the stand-in gives every nation the US CPI
(`WorldData.pad`), the rule runs on Historical before 2000 (`PolicyRates`), and
the moneys are held at 2000-01's.

## 2. Sources fetched (each in its own folder under `Documents/world-sources`)

| source | what | fetched | licence |
|---|---|---|---|
| BIS, central bank policy rates (WS_CBPOL_csv_col.zip) | the eight, monthly and daily, from 1946-1996 | 2026-10-30 (WN0) | BIS terms: free reuse with attribution (LC1) |
| Bank of Canada, Valet V122530 (https://www.bankofcanada.ca/valet/observations/V122530/csv) | Bank Rate, monthly, from 1935-03 | 2026-12-13 | the data came free from the Bank's website; credited (https://www.bankofcanada.ca/terms/) |
| US Census Bureau, Historical Statistics of the United States, Colonial Times to 1970 (1975), ch. X and E (census.gov PDFs) | X 445 commercial paper, X 454-455 the FRBNY discount rate; E 135 the CPI | 2026-12-13 | US government work, public domain |
| Reserve Bank of Australia | the cash rate before 1990 | refused (access denied to a fetch) | CC BY 4.0, not reached |
| Bank of England statistical database | Bank Rate | reaches 1975 only; baserate.xls not under OGL | not used |
| BIS, long consumer prices (WS_LONG_CPI_csv_col.zip, `ep1b-bis-longcpi/`) | annual CPI indexes and changes, some from the 1800s | 2026-12-13 | BIS terms: free reuse with attribution |
| Clio Infra, Inflation (de Zwart, Reinhart, Rogoff), dataverse.nl doi:10.34894/MMUGQL (`ep1b-clio-infl/`) | annual % change, 1500-2015, by border period | 2026-12-13 | CC0 1.0 (the dataset's page) |
| Clio Infra, Exchange Rates to US Dollar, dataverse.nl doi:10.34894/NBIFGP (`ep1b-clio-xr/`) | annual averages in the money of the time, 1500-2015 | 2026-12-13 | CC0 1.0 (the dataset's page) |
| World Bank, GDP deflator NY.GDP.DEFL.ZS, the whole series (`ep1b-wdi-deflator-full/`) | annual, 1960 on (the file's copy began in 2000) | 2026-12-13 | CC BY 4.0 (the WDI's national accounts; never its CPI, LC1) |
| BIS XRU, PWT 11.0 | already in `world-sources` (WN0, LC3) | - | BIS terms; CC BY 4.0 |
| People's Bank of China's benchmark rates, Fujian Statistical Yearbook 2011 table 10-8 (https://tjj.fujian.gov.cn/tongjinianjian/dz2011/cn/html/1008.htm, `ep1b-pboc-lending/`) | the one-year lending rate at each change, 1978-2010 (dated from 1990-01-01, the 11.34% then in force) | 2026-12-13 | a state organ's decisions, facts (PRC Copyright Law, article 5); six changes transcribed into `policy_rates.py` |
| Guangdong Provincial Government Gazette 1982 no. 1 (Guofa [1981] 176) and 1985 no. 5 (Guofa [1985] 39), gd.gov.cn (`ep1b-pboc-gd1982/`, `ep1b-pboc-gd1985/`) | the State Council's notices approving the People's Bank's rate reports: working-capital loans 7.20% from the first quarter of 1982 (monthly 6.0 per mille, from 4.2), 7.92% from 1 April 1985 | 2026-12-14 | official documents of a state organ (PRC Copyright Law, article 5) |
| Hubei Provincial Government Gazette 1988 no. 10 pp. 34-35 and 1989 no. 6 p. 32, hubei.gov.cn (`ep1b-pboc-hubei1988/`, `ep1b-pboc-hubei1989/`) | the People's Bank's notices: the one-year working-capital rate 7.92% to 9% from 1 September 1988, 9% to 11.34% from 1 February 1989 | 2026-12-14 | official documents of a state organ (PRC Copyright Law, article 5) |
| Fujian Provincial Gazetteer, Finance Annals, part 4 ch. 4 (interest rates), online edition pages 340-344, data.fjdsfzw.org.cn (`ep1b-fj-finance-annals/`) | tables 4-18 to 4-23: the statutory rates 1950-1988 (state industry and commerce loans, deposits) and the benchmark rates 1985-1988, with the text between them | 2026-12-14 | the State Council's and the Bank's statutory decisions, facts (PRC Copyright Law, article 5); figures and dates transcribed, no text |
| Shandong Provincial Gazetteer, Finance annals, "the statutory rates of 1949-1979", shandong-chorography.org/database/a/section/54/article/308/ (`ep1b-sd-annals/308.html`) | the provincial bank's October-November 1949 rate table, the cuts to May 1950, the national schedules of 1953-1958 as Shandong applied them | 2026-12-14 | statutory decisions, facts (PRC Copyright Law, article 5); figures and dates transcribed, no text |
| People's Daily, 4 October 1955, page 2, cn.govopendata.com/renminribao/1955/10/04/2/ (`ep1b-rmrb-1955-10-04/2.html`) | the People's Bank's notice: state industry 4.8 per mille a month, state enterprises' new rates from January 1956 | 2026-12-14 | a state organ's decision, a fact (article 5); one figure and its date transcribed |

Chapter X of HSUS has no text layer; its table was rendered page by page through
Windows.Data.Pdf and transcribed by eye into `tools/history1900/hsus-x445-x455.tsv`
(its header carries the book's notes and footnotes).

## 3. The eight banks' rates from 1900 (call 8), done at 6a528046c

- ★ **The table begins with the calendar** (`PolicyRates.TABLE_FIRST_YEAR` =
  `Nations.FIRST_YEAR`): on Historical the table replays months 1 to 1,511 and no
  rule runs before January 2026, so the snap at January 2000 is gone (the trap):
  every month's move is the table's own. January 2000 now moves GBP +0.25 (the
  Bank's rise of 13 January) and CHF +1.25: the SNB's discount rate (0.5%, the
  BIS's reading to 1999) gives way to its three-month Libor target's middle
  (1.75%), the instrument it took on 1 January 2000. The other six move 0.
- ★ **Before a bank's records, its gap** (`PolicyRates.GAP_ANCHOR`, the study's
  call 8): CAD takes the US$'s before March 1935, AUD the pound's before April
  1976, CNY the US$'s before January 1982; EUR, JPY, GBP and CHF hold their first
  line (BIS 1946, the mark's July 1948) back to 1900. The handover steps, asserted:
  CAD +1.00, AUD -1.69, CNY -5.17 points (the People's Bank's 7.20% of the first
  quarter of 1982 under the Fed's 12.37%). Until the review CNY began at the BIS's
  January 1996 with +6.56, a step no decision made (section 7, finding 1, and
  section 8, delta 2's finding 1).
- **The US before 1954**: no central bank to November 1914, so New York's prime
  commercial paper, the year's average (X 445); then the FRBNY discount rate, the
  middle of the year's lowest and highest (X 454-455), the highest in 1942-1946
  (the lowest then was the preferential 0.5% on short government paper). The book
  prints no dates of change, so one line a year (est.). Federal funds from July
  1954 (the BIS): the month's mean of the daily series to December 1985 (an
  end-of-month overnight rate is noise: December 1974 ended at 3.87% against a
  month's 8.53%), and AUD's interbank cash rate the same to January 1990.
- **Japan, March to December 1999**: the BIS has no figure (the zero-rate policy
  of 12 February 1999); 0, the table's own reading of that policy from 2000.
- **Licence (c)**: Banking and Monetary Statistics 1943 has the Bank of England's,
  the Reichsbank's, the Bank of Japan's and the SNB's rates 1914-1941, but its
  only copy online is FRASER's. The question went to Jerus (orchestrator, 13:35);
  he answered at 16:04, "Option C is great": (c) is final, those four hold their
  1946 line back to 1900, and nothing of FRASER's is read.
- Checks: `InterestAbroadCheck` 1-3 restated (the table from 1900, the first own
  lines, the gap months, the handover steps, the replay with no rule and no snap,
  the Fed's 1920 rate the table's, not the rule's 23%); `AshbourneCheck`'s month
  line (January 1917 is replayed now; the 13% is Ashbourne's save's fixture).

## For the manual

- On the Historical path the eight central banks set their real rates from 1900:
  the Fed and its New York predecessors, the Bank of England, the Bank of Japan,
  the Swiss National Bank, the Bundesbank and the ECB, the Bank of Canada, the
  Reserve Bank of Australia and the People's Bank. Before a bank's records begin
  it follows its nearest money market (Canada and China New York's, Australia
  London's) or holds its first known rate. The game's own rule takes over in
  January 2026.
- On the Historical path every nation's prices and money move as they did from
  1900, each in its own money: the franc, the lira, the guilder and the other
  founders' moneys until the euro in 1999, every other nation in today's money
  chained back through its reforms (a 1900 rouble is a tiny fraction of
  today's). Where a nation has no price records, its prices follow its money;
  no nation's prices against its money stray more than tenfold from where they
  stood in 2000. Your world's rankings carry a nation through a change of money
  at the rate it changed.

## 4. The design for the rest of EP1b-A (decided 2026-12-13)

- ★ **Units: today's, chained** (the file's convention since WN0, the BIS's and
  PWT's: BIS XRU writes Argentina's 1940 peso as 9E-13 of today's). Every nominal
  figure, a money's rate and a nation's price level alike, is in today's unit of
  its money. The game reads only ratios across them (inflation, real rates, the
  parity), so the unit cancels; what shows is the level of a money that lost its
  zeros in a reform: the mark line runs about 2e-12 euro a US$ before 1924,
  chained through the paper mark. A rescale to 1900's units (each money's path
  times the powers of ten that bring 1900 to 0.1 or more) was weighed and
  refused: it would show the euro at about 9e11 a US$ in 2025 until CUR1's first
  shared date (January 2050 for a 1900 city), and CUR1's early drops are its
  builder's call, not made yet. For CUR1: on Historical the moneys that lost zeros
  in the century (the mark, the yuan, the peso, the lira, the real...) start tiny
  and end at today's figures; nothing grows past today's.
- ★ **Random keeps the year-2000 world** (main's): a Random path reads a
  stand-in view of the file (`WorldData`'s stand-in century built from the file's
  own 2000-on figures, exactly as EP1 built it), so a Random city opens at the
  same figures as on main. Historical reads the file as it is, from 1900.
  WHY: on the file from 1900 a Random world would open at 1900's moneys in
  today's units (the euro 2e-12, the yuan 5e-16) and walk from there for the
  whole game; and EP1b-B replays people and output on Historical only. The
  trap's fix follows from it: Random's base year is the calendar's
  (`WorldMarket.baseYearRead`), the year-2000 world moved to January 1900, not
  the file's first year less `standInYears`.
- ★ **The euro's founders get their own moneys before 1999** (call 6 (a)):
  ATS, BEF, FIM, FRF, IEP, ITL, LUF, NLG, PTE and ESP, each in its own unit
  (chained), switching to EUR in January 1999 at the conversion rate, as GRD
  already does in 2001. Germany stays on EUR, which before 1999 is the mark line
  divided by 1.95583 (the study's rec.; the vault's euro before the euro).
- Every other nation keeps its 2000 money code; before a money's first sourced
  figure it follows its anchor at the par of its first figure (the gap rule).
  The rulers' moneys and their code switches are EP1b-B's (call 7).
- The parity constant keeps its years, 2000-2025 (`WorldMoneys`), not the file's
  first year: the floating era, the same as main's.

## 5. The century's data, built (tools/history1900/, 2026-12-13)

Three makers write `target/ep1b/century/`, and `extend.py` writes them into a
copy of the world file: `anchors.py` (each nation's anchor by period),
`cpi_1900.py` (`cpi-1900.tsv`, every nation's price level 1900-2025, 8 s) and
`moneys_1900.py` (`moneys-1900.tsv`, every money's monthly rate 1900-01 to
2000-12, 10 s). Each writes a report beside its table.

- ★ **A nation's price level before its own data follows its anchor in force,
  not its 1900 ruler for all time** (`anchors.py`, CHANGES): Germany's 1923
  would otherwise land in Tanganyika, Namibia and Samoa, mandates by then. The
  periods follow the Versailles mandates, the Ottoman partition, the end of
  Austria-Hungary, the Baltic states, Korea, Mongolia, Libya and the rest. A
  nation that ruled itself in 1900 follows the United States, except the five
  inside a neighbour's money and customs (UNIONS_1900): Luxembourg on the mark,
  then Belgium's franc from 1921; Liechtenstein on the krone, then the Swiss
  franc from 1920; Monaco and Andorra on France; San Marino on Italy.
- **Prices**: each year's change from the first source with both years: the
  BIS's long CPI, Clio's inflation, the World Bank's deflator, PWT's price
  level; the US is `PriceLevel.US_CPI` exactly. 35 nations have a sourced
  change in 1900, 74 in 1950, 129 in 1960; the rest follow their anchor (est.).
  Not in the sources: Hungary's 1946 and China's 1949 hyperinflations.
- **Moneys**: per month, the BIS's monthly average, else a par of law (the
  eight's regimes, and the rupee's 15 a pound to 1917), else PWT's and Clio's
  annual figures spread geometrically between mid-years, else the gap rule:
  the money holds its par to its anchor's money, or (anchored on the US with
  own prices) moves by relative purchasing-power parity. Clio's contemporary
  units are chained to today's through the reforms (the Rentenmark's 10^12,
  the schilling, the pengo, the zloty, the drachma, the new franc, the markka),
  each break found where Clio's figures fall by its factor. 75,557 months are
  the BIS's (mark 3); the rest are estimates. Every money agrees with the world
  file in 2000 within 1% but Somalia's shilling (1.29 in December, both
  estimates: PWT's year spread against the file's held year).
- ★ **The BIS's own unit changes in mid-series are mended**, each by a row with
  its reason (`BIS_SCALE`, `BIS_BLEND`, `BIS_JOIN`): Zambia before 1972
  (x0.001, the 2013 rebasing not carried back), Laos before June 1976 and
  December 1979 (20 and 100 old kip), North Macedonia before May 1993 (100 old
  denars), Iraq before August 1971 and Liberia before July 1974 (the BIS's later
  stretch is the official peg times a factor, 6,441.5 and 46.44; the earlier
  stretch takes it), Cambodia before 1975 (the riel was abolished; the old
  riel joins PWT's figures by a factor). Moves the BIS publishes that happened
  are left: Bolivia's 1985 devaluation (x14.8), Nicaragua's 1988 (x75), Sudan's
  1992, Uganda's 1981, Suriname's 1994 (x100), Poland's switch to its
  commercial rate in December 1978 (x10).
- **A par outranks annual figures** in its months: the mark's Rentenmark parity
  holds from November 1923, the pound's return to gold from April 1925, the
  Bretton Woods parities, rather than a year's average smeared across months.
- **Known limits (est., mark 1)**: a hyperinflation's months come from annual
  averages, so Germany's paper mark rises smoothly through 1922-23 (October
  1923 is 0.49 of today's euro a dollar, the true month about 0.013) and stops
  at the Rentenmark's par in November; Hungary, Greece and Poland before 1950
  follow the gap rule only; the post-Soviet moneys jump where the BIS begins
  (1992-94) from PWT's annual figures.
- ★ **The file**: `extend.py` writes the century into the world file: paths
  from 1900 (cpi and rate from the tables, gdp_usd from them, people and the
  real output still held at 2000's until EP1b-B), the moneys from 1900-01, the
  founders' moneys added (168 moneys), the meta's count with them. Random's
  view of it is the year-2000 file exactly: 0 of 475,272 cells differ.
- **Checks restated for a file from 1900**: WorldDataCheck 8 and 9 (the file's
  own century; the view, its identity and its cut at 2000; the old stand-in's
  rules on the view; the founders on their moneys to 1998 and within 3% of the
  euro at the switch; the pad clamp's case, a cpi row whose first figure is
  2031's carried on usCpi(2025)), NationsCheck, WorldMoneysCheck, and
  WorldMarketCheck's base year (Random's is the table's less
  `RANDOM_LEAD_YEARS`; the file itself has no stand-in, so the old rule would
  read 2024).
- **The US's prices 1900-1912 against HSUS E 135** (EP1-H): page 211 of
  chapter E (1975), rendered and read: 25, 25, 26, 27, 27, 27, 27, 28, 27, 27,
  28, 28, 29 (1967 = 100), PriceLevel's 8.333 ... 9.667 exactly (each a third,
  the join at 1913's 9.9 over 29.7). Nothing to change.
- **A Historical city through 1923**: LongPlaytest founded in Berlin
  (`-Dplaytest.world=historical -Dplaytest.earth=52.52,13.40`, 372 months, on
  the century file): every month's audit closed, every reload matched, no NaN or
  infinity; NationsCheck's every-nation finiteness to 2300 is green on it too.
- **The picked harnesses on the century file** (`--here`, 2026-12-13): green
  but CopperRefiningCheck and DenominationCheck, main's known reds (FS8; the
  decade-on drift in `gate.txt`).
- ★ **A nation's prices and its money tell one story** (`extend.py`
  `mend_real_rate`, `REAL_BAND` 10). A probe of each nation's real rate (its
  cpi over its money a US$ over the US's cpi, against 2000's;
  `target/ep1b/probe_real.py`) found the two makers, built apart, had 39
  nations drifting tenfold or more: Montenegro's prices on the US's and its
  money on the mark's line (6E11 in 1913, so Rankings put it first among the
  world's economies), Indonesia's prices on the Netherlands' through the
  rupiah's collapse (3E3), Serbia's 1993 dinar chained by one source and not
  the other (1.5E-8 to 1992), Guinea-Bissau's peso inflation priced in the CFA
  franc it joined in 1997. The mend, walking back from 2000 with the rate
  chained into the 2000 money (a founder's conversion, Ecuador's sucres a
  dollar): (1) a year the cpi maker filled from another nation's prices outside
  the nation's own sources (`gap:`) changes as its money does times the US's
  prices (PPP through the money it used: 9,745 years in 159 nations); (2) no
  year's real rate stands more than tenfold from 2000's; beyond, it is brought
  to the edge (654 years in 14 nations: SRB, IDN, NIC, HRV, IRQ, DEU 1922 alone,
  GNB, GHA, UGA, POL, MMR, GIN, SUR, LAO). The dial is the Penn World Table's
  envelope: of the 158 nations with twenty years of pl_con (over the US's)
  1950-2000, every one stayed within tenfold of its 2000 level and 97% within
  fivefold, official rates and all (the widest Iran's, 7.9;
  `target/ep1b/probe_pwt_band.py`). The money is never moved. A seam rule
  (take out any one-year step beyond threefold, PPP holding in hyperinflations,
  Frenkel 1978) was tried and dropped: an official rate held while prices rose
  (Iran's to 1993, Suriname's, Italy's 1943-46) ends in one large step after
  many small ones, and taking out the step alone moved Iran's whole century from
  1.0 to 0.06. Germany's 1919-23 months are spread from annual figures (no
  monthly source under LC1's terms), so their annual means are not the sources'
  annual averages; only 1922 leaves the band, and Germany's 1900 level (0.31)
  stands.
- ★ **Rankings chains a nation's rates across a change of money**
  (`Rankings.World.rateInFirst`, `RealDollar.moneyChain`): market and
  priceLevel set a year's rate against 2015's, so a nation that changed money in
  between read a new money's rate against an old one's. A bug before this
  batch (Lithuania's 2012 output stood at a 3.45th of itself, Latvia's at a
  1.42nd, Croatia's before 2023 at a 7.53rd) that the founders' own moneys
  widened to the century (Italy's 1950 at a 1,936th). RankingsCheck 4 had the
  unchained formula as its want; restated chained, and a new tally: at each
  change of money on Historical a nation's market output moves less than x3 in
  the year (`MONEY_CHANGE_STEP`; unchained, eight of the eleven founders fail).
- **EP1b-B's series, built ahead** (`tools/history1900/people_output_1900.py`,
  `extend.py --people --output`, not used by A's file): people from WPP 1950 on
  and OWID's long-run series before (195 of 196; the 196 sum to 1.625 billion in
  1900 against OWID's world of 1.627); real output chained back from the file's
  2000 by growth only (WDI, PWT 11.0 rgdpna to 1950, Maddison 2023 before,
  Maddison's regions where a nation has none, the former state for the USSR's,
  Yugoslavia's and Czechoslovakia's successors). Real output 2000 over 1900:
  US 21.5, UK 6.6, Germany 11.3, Japan 40.9, China 43.4, India 11.1, Brazil
  93.7; the world's 18.4 (Maddison's own about 18.6). Five artifacts mended
  with a reason each (WDI breaks HUN 1965, KHM 1994, TZA 1970, TKM 1990;
  Romania's 1948-49 Maddison hump; Saudi Arabia's OWID-WPP seam at 1950).
  Ireland before 1921 is OWID's island times a border share (0.7376), Maddison's
  growth after; OWID's UK holds Ireland before 1922 too (3.3 million counted
  twice then, under the 30% screen). Sources: OWID population
  (`ep1b-owid-pop/`, CC BY, 2026-12-13), WDI NY.GDP.MKTP.KD 1960-2025
  (`ep1b-wdi-gdpkd-full/`, CC BY 4.0, 2026-12-13), Maddison 2023 and PWT 11.0
  (in `world-sources` already, CC BY 4.0).
- **Not in EP1b-A**: the goods' real prices (the file's prices layer) still
  begin in 2000 and hold their 2000 ratios before it (the stand-in's rule);
  `LandFactors.fileMove` reads people and gdp_2015usd, held at 2000's in A, so
  its factor is main's; when EP1b-B replays them from 1900 it must read the
  path's file (the view on Random).

## 6. The re-bake (after WD1 ships)

The brief's call 9: a new file name and release asset, the release Jerus's. The
century file becomes `world-2` (an itch.io build fetches the release `world-1`
against its own sha, so replacing that asset would break every build out
there): `extend.py --name world-2` on WD1's file, the fixture cut from it as
`world-2-fixture`, `WorldData.DATA_FILE` and `FIXTURE`, `tools/world/
world-2.sha256`, `get-earth.bat` and `Build EXE.bat`. Gate with `-Dcbs.world=`
the file; Jerus publishes the release (`gh release create world-2 ...
--latest=false`, as LC3's); the orchestrator copies it beside the game.

## 7. REV-EP1b's first pass (2026-12-13 22:07) and the mends

The orchestrator's rulings, each mended or placed:

1. **CNY's hand-over** (P1, mended): the BIS's series opens in January 1996 on
   the 12.06% the People's Bank set on 1 July 1995 (its own table, Fujian
   Statistical Yearbook 2011, 10-8), so the table jumped from the Fed's 5.5% to
   12.06% in a month no decision moved. ★ `policy_rates.py`'s PBOC block puts
   the Bank's seven changes from its table's first dated line, 1 January 1990
   (11.34, 10.08, 9.36, 8.64, 9.36, 10.98, 12.06) in front of the BIS's;
   before 1990 the table gives years and ranges, so the US$'s gap stays.
   InterestAbroadCheck asserts the record month by month (12.06% July 1995 to
   April 1996, 10.98% from May 1996), not the jump.
2. **Tiny rates rounded to 0** (P1, split): HistorySave's round4 is CUR1's. Here:
   `VaultView.move(double[])` and `unitsAUsd` (four significant figures under a
   ten-thousandth, so the euro's 1900 rate, about 2e-12, never prints 0.0000),
   VaultTable's chart label through it, PartnersCheck on both; WorldMoneysCheck
   10 now refuses a 0 for a rate above 0, in its own town and in a Historical
   town of 1900, where the euro stands at 2.1e-12 a US$ and the history keeps
   0.0: red on the file from 1900 until CUR1's mend lands (right: the history
   is what drops it), and CUR1 merges before the re-bake and EP1b-A's gate.
3. **gdp_usd in two moneys' units** (P1, mended): ★ `rate_chain` is the one chain
   across every change of money (a founder's conversion, Ecuador's 25,000
   sucres a dollar), read by `mend_real_rate` and the gdp_usd lead. Ecuador's
   100 lead years were 25,000 times low and were the only values that moved
   (its 1999 $17.0B against 2000's $17.5B now). WorldDataCheck 9 asserts every
   nation's 1999-to-2000 step within NOMINAL_SEAM_STEP (2); the widest is
   Ghana's 0.61, the cedi's real fall of 2000.
4. **December's money for every month** (P2, mended, older than EP1b):
   `Nations.moneyInMonth` reads the file's entry in force that month, and
   `WorldMoneys.rateOfNation` uses it: Ecuador on the sucre to August 2000,
   South Sudan on Sudan's pound to June 2011. WorldMoneysCheck's "the moneys it carries" asserts it
   month by month and names the four months. Game's own year-money reads (the
   land sellers' money, the real dollar's partners, which chain by the year)
   are left as they are.
5. **Japan's 1999 zero** (P2, kept): it is the Bank's zero-rate policy (the call
   rate about 0.02-0.03%). PolicyRates marks only the gap before a bank's first
   line, and a mark after it would be a parser column no caller reads, so the
   table's header says it: 1999-03 to 1999-12 is a gap the maker fills, not a
   sourced change.
6. **Old saves against the ten new codes** (P1, with the re-bake): SAVE_FORMAT and
   OLDEST_LOADABLE_FORMAT go one past whatever main has when the re-bake lands
   (WD1's branch takes 69, so 70 unless SAVE1 takes it first), with
   SaveFileCheck's one-below-the-floor pair at the old format.

## 8. REV-EP1b's delta 2 (2026-12-14 04:34) and the mends

1. **CNY's record still began on a rate in force** (P1, mended): the Bank's
   table's first line, 1 January 1990, is the 11.34% set on 1 February 1989
   (the Hubei Gazette 1989 no. 6, p. 32), so the eleven months before still
   followed the Fed. ★ The record goes back to the earliest dated change
   found (a research agent's pass over the State Council's and the Bank's
   notices in the Guangdong and Hubei gazettes, two quotes checked here against
   the saved pages): 7.20% from the first quarter of 1982 (Guofa [1981] 176
   gives the quarter, not the month: taken from January), 7.92% from 1 April
   1985, 9% from 1 September 1988, 11.34% from 1 February 1989, then the
   table's changes. No change in 1984 or 1986-87: the 1985 notice calls 7.2%
   the rate in force, the 1988 one 7.92%. Before 1982 the 5.04% (monthly 4.2
   per mille) in force in 1981 has no sourced start, so the months are a gap
   the header names, following the US$'s. InterestAbroadCheck tests every
   month from January 1982 to October 1997 against the change in force.
2. **The screens read December's money beside the month's rate** (P1,
   mended): ★ `NationsMap.MonthMoney` is the one reading of a nation's money
   in a month: the code (`WorldMoneys.moneyOfNation`, Nations.moneyInMonth at
   the moneys' own month), its units a US$ and its bank's policy rate, all of
   that one code. The map's card (MapView), the Partners table's rows and a
   nation's page (PartnersView) read it, so Ecuador shows the sucre at 25,000
   a US$ with no policy row to August 2000, then the dollar and the Fed's
   rate; South Sudan writes SDG to June 2011. WorldMoneysCheck's "the moneys
   it carries" now compares MonthMoney.of in every Historical nation-month to
   2025 with the file's own reader (WorldData.moneyAt), not the lookup with
   itself, and writes the card's rows (NationsMap.figureRows) on both sides of
   each named switch. The year-only card overloads (GlobeCheck's fixtures)
   read the year's money, as their javadoc says.

## 9. REV-EP1b's delta 3 (2026-12-14 09:28) and the mends

1. **CNY still followed the Fed before 1982** (P1, mended): the Fujian
   Finance Annals (part 4, chapter 4, section 1, the statutory rates; tables
   4-18 to 4-21 and the text between them, `ep1b-fj-finance-annals/`) give
   every change back to the start of 1950. ★ The record now begins in January
   1950, the lending rate to state industry (from 1985 the one-year
   working-capital rate), monthly per mille times 1.2, a range at its middle:
   216% in January 1950 (180 per mille, the text's figure for state industry
   and commerce at the start of 1950, the inflation's last months), 68.40% from
   April (the table gives industry only as "the commercial rate, reduced as
   fit": the commercial 42-72 read, an upper bound), 21.60% from October 1950,
   18% from April 1951, 17.10% from April 1952, 9% from June 1952, 9.54% from
   October 1953, 5.67% from October 1955, 7.20% from January 1958 (held, the
   text says, through 1966-1970), 5.04% from October 1971, 7.20% from 1982
   (the annals' column says April 1982; the State Council's notice the first
   quarter, kept as January). Before January 1950 a gap the header names: no
   record found of the Central Bank of China's rates (1928-1949) or the
   People's Bank's of 1949, so the months follow the US$'s. InterestAbroadCheck
   tests every month from January 1950 to October 1997.
   **No other bank follows the US by default before its own record:** of the
   eight, only CAD and CNY have the US$ as their gap anchor. Canada had no
   central bank before the Bank of Canada opened in March 1935, its first
   line. AUD takes the pound's, and EUR, JPY, GBP and CHF hold their first
   line (1946-1948) back. A code outside the eight reads NaN, not the Fed's
   (PolicyRates.rate).
2. **The land receipt read December's money** (P2, mended): ★
   `NationsMap.MonthMoney.codeOf` is the one reading of a nation's money in a
   month (the moneys' own month, else Nations.moneyInMonth). Game.moneyOf,
   the seller's money on the receipt and the reserves that pay it, reads it.
   The grep for a nation's money without a month found two more in Game, both
   moved to the month: the vault's MATCH_TRADE shares (tradeSharesByMoney now
   takes a month) and the real effective rate's partners, whose chain is by
   year: a month before its year's change takes the year before's chain
   (for Ecuador the figure is unchanged: the chain across 2000 is the 25,000
   sucres the dollar was fixed at, so only the code was December's).
   moneyAtFounding stays on the first year's money, the units the chain
   starts from. LandNationsCheck section 15 (an Ecuadorian seller in the sucre
   in March 2000, in the US$ in September) and RealDollarCheck section 7
   (Ecuador weighed in the sucre with 1999's chain in March 2000) check it.
3. **The evidence** (`target/ep1b/redbefore3.sh`, one-site, apart from the
   tree): bd47554b7's table ahead of the classes, InterestAbroadCheck 3
   FAILED (CNY's first own line month 984, not 600; the handover -0.0517,
   not +2.145; 190 of 574 months agree). Game.moneyOf as December's money of
   the moneys' month: LandNationsCheck red in March 2000 (USD). The partners'
   month code with the year's chain unmatched: RealDollarCheck red (6.25e8).
   The exact old lines: LandNationsCheck red in September (the old line read
   the game's year); RealDollarCheck red only in the last bits (the number
   was right, the code wrong). 44 harnesses that read the changed paths, on
   the century file: 39 green, main's known reds (HousingDoor, CreditCrunch,
   OrderDoor, Oil) and WorldMoneysCheck's line awaiting CUR1. The pick is
   ALL (Game.java); the box cannot take the century file, so the whole suite
   waits for the dry run after the re-bake.

## 10. REV-EP1b's delta 4 (2026-12-14) and the mends

The reviewer's bar for the next round: pre-1958 CNY rates within their
sourced ranges, each labelled est. or proxy, are right; a finer reading of
the same sources is a finding only if it moves a rate by more than a third,
or the vault's earnings by a figure a player would see.

1. **April 1950's commercial midpoint held through September** (P1, mended):
   68.40% paid the vault 5.7% a month all summer. Fujian's text has six cuts
   in the half year from April 1950, three of them in April, and its table
   4-18's note 1 says not every change is listed. ★ April is now 50.40% (est.:
   the commercial 42-72 at its low end, state industry below commerce), May
   36% (proxy: Shandong has the head office's 30 per mille ceiling reached by
   the end of May), June to September a straight line to October's 18 per
   mille, 2.4 a month (est.: 33.12%, 30.24%, 27.36%, 24.48%), October 21.60%.
2. **9.54% held through September 1955** (P1, mended): ★ January 1954 is
   5.58% (proxy: Shandong's 1 January 1954 schedule, state industry 4.65 per
   mille with no quota distinction; quota 4.5, above quota 4.8), January 1956
   5.76% (the People's Daily of 4 October 1955, page 2: state industry 4.8 per
   mille, the state enterprises' rates from January 1956; Shandong says the
   same). The October 1955 line (5.67%) is gone: Fujian's 1955-10 column,
   4.65-4.8, is the 1954 schedule still in force, since the 1955 decision
   reached state enterprises only in January 1956.
3. **The gap overstated** (P2, mended): ★ the record now begins in October
   1949, 108% (proxy: Shandong's provincial table for October and November
   1949, 90 per mille a month on state enterprises' and co-operatives' demand
   loans, time loans 90-120; Qingdao's 60-420 of December is one city's, for
   every borrower, not read). The header names every pre-1958 figure as a
   proxy or est. and explains Fujian's cutoff: its tables open in January
   1950 and list not every change. The gap is now before October 1949: no
   record found of the Central Bank of China's rates (1928-1949).
   InterestAbroadCheck: first own line October 1949, handover +106.50 (108%
   over the New York Reserve Bank's 1.5%), every month October 1949 to
   October 1997 against the record, and the -2%..22% bound's exception the
   twelve months October 1949 to September 1950.

Evidence. Red before, one site apart from the tree: b6c3e6538's
policy-rates.tsv ahead of the mended classes, InterestAbroadCheck 3 FAILED
(first own line month 600, the record's 597; handover +2.145, the record's
+1.065; 520 of 577 months agree, the 57 the three findings moved: October to
December 1949, April to September 1950, January 1954 to December 1957). On
the mended tree, on the century file (--here): compile, maps, Stale 0 firm;
the eight PolicyRates readers (Ashbourne, DebtMoneys, Globe, InterestAbroad,
Partners, ReadPath, SaveFile, WorldMoneys) green but WorldMoneysCheck's one
line awaiting CUR1, as in deltas 1-3.

REV-EP1b delta 5 on 61901a12c (2026-12-14 12:31): SHIP. The review is done.
EP1b's ship waits on WD1 (held for Codex pace): the re-bake, the format bump,
the --branch-gate dry run and the ensemble (section 6). Idle until the
orchestrator mails that WD1 has moved; no merge or rebase before then.
