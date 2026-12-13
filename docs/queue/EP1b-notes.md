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
  1976, CNY the US$'s before January 1996; EUR, JPY, GBP and CHF hold their first
  line (BIS 1946, the mark's July 1948) back to 1900. The handover steps, asserted:
  CAD +1.00, AUD -1.69, CNY +6.56 points. CNY's is large because the yuan's
  benchmark was 12.06% in 1996 against the Fed's 5.5%; the People's Bank's rates
  before 1996 have no source on LC1's list.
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
  with no answer, (c) ships: those four hold their 1946 line back to 1900.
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
